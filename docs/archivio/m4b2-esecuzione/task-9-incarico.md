You are implementing Task 9: "Le tre righe dei preset nella schermata", of the plan docs/superpowers/plans/2026-12-25-m4b2-verniciare.md, for the Minecraft mod "Redstone Exoframes" (four variants: 1.20.1-forge, 1.20.1-fabric, 1.21.1-fabric, 1.21.1-neoforge).

## Task Description

Read your task brief first: /home/user/exosuits/.superpowers/sdd/2026-12-25-m4b2-verniciare/task-9-brief.md
It is your requirements, with the exact values to use verbatim. It opens with the plan header: its Global Constraints bind you, and its section "Nomi, numeri e firme comuni" holds the names, types, numbers, fingerprints and measures your task refers to. Your task is the Task 9 section after the last line of dashes. Read the plan's other tasks only if the brief points you to them.

## Context

- Where this fits: it is the ninth of the twelve tasks of the part that lets the player paint the frames at the station with the game's sixteen dyes. The palette is drawn and works, and the server saves and applies the three colour presets of each player (buttons 96-98 and 100-102). This task draws the three rows and gives them their rules, tooltips and costs.
- What the owner has not answered yet: the design's §21.11 has two drawings, A or B. **Build with B.** Here it touches one thing only: in the strip of a saved preset, the box of a slot the preset does not touch shows the strip's dark background, with nothing over it.
- The rules live in `StationTarget` and `StationPaintRules`, extended here with `APPLY` and `SAVE`; the panel draws and asks. `StationPaintPanel` is the model for the panel's shape, and the same `PaintPlan` makes the trial colours, the cost line, the tooltip and whether the button is lit.
- The numbers of dyes in the lines and in the tooltip come from `PaintPlan`'s costs and the view's own counts; `PaintPlan.check` and `firstMissing` want sixteen non-negative counts, creative included.
- Real client facts: `tools/client/README.md` explains the runs. Coordinates at 960x540: a point (x, y) of the screen's texture is at (2(82+x), 2(19+y)). Put `@attendi 1` after a `/setblock` or a `/give` before clicking. Run one client at a time through posto.sh, in the background, with the output to a file. The command of the sixth task's run is in its report, task-6-report.md in the folder of your brief.
- The four shots of Step 3 go as PNG in your evidence folder, named by what they show; look at them yourself, at full size, before writing that they are right. Nothing of them is committed.
- The rectangles of the presets are already in `StationLayout` (`PRESETS_LABEL`, `presetNumber`, `presetStrip`, `presetBox`, `presetApply`, `presetSave`), with their test: use them, do not write the numbers again. `presetNumber` is 6x8, as `numero` in `tools/art/gui_layout.py`.
- `StationLayoutTest.RESERVED_4B` and `GuiMapTest.BACKGROUND_ONLY` still list the presets until you draw them: take them out.
- Two leftovers from the review of the rules' task, both in files you change anyway; do them first, in the same commit:
  - `StationPaintRulesTest`: the cost line is tested only with Primary chosen, so `costLines` could ignore the region and stay green. Add a case with Secondary: "All" on today's frame with four blue dyes gives "Cost: 4, you have 4", not red (Primary would say 6, in red). See it red with that defect planted.
  - `StationPaintRules.selected` repeats the predicate "the selection covers this slot" of `PaintPlan.paint`. Give `PaintPlan` one small public method that says which mounted slots a selection covers, in `PieceSlot` order, use it in both places, and change nothing else: the existing tests stay as they are and stay green.
- How the screen of the sixth task is made, to extend and not to rewrite:
  - `StationScreen.renderBg` takes the target under the mouse once per frame, `hover` (null outside the widgets and while the suit is being rotated). The lit widget, the trial colours (`previewSuit`), the cost row (`drawCostRow`) and the tooltip all look at it. The presets do the same: no second hit test.
  - `previewSuit` and `drawCostRow` already ask `StationPaintRules.plan` and `costLines` for any target: once the rules know `APPLY` and `SAVE`, those two methods should need nothing, or one line.
  - `act` is a `switch` on `Widget` with no default: the two new constants do not compile until they have a branch.
  - `StationPaintPanel.draw(graphics, left, top, view, chosen, pressed, hover)` and `.tooltip(view, chosen, hover)`: the preset panel has the same two methods. `StationRepairPanel.drawButton` is static, for a button with its label; `StationScreen.text(key, args)` turns a `Line` into a `Component`.
  - A widget that would do nothing does not light up under the mouse, and a veiled or off button sends nothing: same rule for "apply" and "save".
- The run of the sixth task is ready to be lengthened: `task-6-prove/06-vernice.sh` in the folder of your brief (144 s on 1.21.1-neoforge). Copy it in your evidence folder and add the steps there; do not change the original.
- Three more leftovers, from the review of the sixth task, in files you change anyway; first of all, in the same commit:
  - The rule "with nothing to paint no dye and no tier colour lights up under the mouse" is written in `StationPaintPanel.draw` (`ring = regionOn(view, PRIMARY) ? hover : null`). Move it to `StationPaintRules`, a small method that says whether the selection has anything to paint, with its case in `StationPaintRulesTest` (a piece, the cell, an empty slot, "All" without pieces). The panel only asks.
  - `TIER_COLOUR_BAR = 11` and the `switch` that gives a region its drawing for each state live in `StationPaintPanel`, where no JUnit sees them: move them to `StationLayout`, next to the similar ones (`lockSprite` is the model), and cover them in `StationLayoutTest`.
  - The Javadocs that still write the button's label as "Tutto: N" must say "Max: N", what the screen shows: `StationRepairPanel` (:30), `StationLayout` (:81, :244-250, :627, :823, :830), `StationScreen` (:42), `StationLayoutTest` (:785). "Tutto" without the N is the design's name of the button: leave it.
- What the server does now with the presets, so that the screen shows the same thing (`station/StationPaint`):
  - `StationView.PaintInfo.presets()` carries the three real presets of whoever has the screen open, `EMPTY` where nothing is saved, and `presetsReadOnly()`; read-only presets are empty for everybody.
  - "Apply" goes through the same plan as the paint, with `presetDyesPerRegion`; nothing to change is refused without a reply; a color no dye makes is refused with the reply `not_a_dye` ("The preset has a color no dye makes", 190 pixels: the reply goes on two lines and fits), and in creative it is applied. "Save" replaces the whole preset with the colours of the mounted pieces, costs nothing, sends no reply, and is refused with no pieces or read-only. The saved preset comes back with the next view.
  - Both take the write turn: one of them per tick per menu.
- One Javadoc is behind: `StationMenu.clickMenuButton` says it gives true "per un telaio cambiato", and now a saved preset gives true as well. Correct that sentence here.
- The leftovers above open files that the brief does not list: `core/station/PaintPlan.java`, `client/StationPaintPanel.java`, `client/StationLayout.java`, `client/StationRepairPanel.java` and `station/StationMenu.java` (the last two for comments only). They are part of this task. Put their checks as cases inside tests that already exist, so that the count stays 588; if a new test method is really clearer, add it and say the new number in the report.
- The commit order is yours: the leftovers may be a first commit of their own, which makes the review easier.
- The spec behind the plan is docs/superpowers/specs/2026-11-19-m4-stazione-design.md, §21 "La 4b-2, Verniciare" (read the parts your task cites, and §21.10 in any case), with the earlier sections it refers to. Where §21 and an earlier section or a study disagree, §21 holds. The studies the brief cites are in docs/superpowers/specs/ricognizioni/2026-12-25-m4b2/ of your checkout: RS is server.md, RC schermata.md, RD dati.md, RL colori.md, RP prove.md, RV design.md. Read of them only the sections the brief names.
- Your checkout: <scratchpad>/m4b2/cloni/preset-schermata, branch m4b2-preset-schermata, BASE 565d5ed92d9c5c3bd436061ecacc3a83a723b848. Work on that branch in that checkout; commit, but do not push (the coordinator pushes). Never amend: fix a commit with a new one. If the shell's folder moves, use absolute paths.
- /home/user/exosuits is the checkout of the coordinator: never change anything there, except your report and your evidence folder under .superpowers/sdd/2026-12-25-m4b2-verniciare/.
- Counts, per variant: before this task 584 JUnit, 353 in world; after it 588 JUnit, 353 in world.
- **The heavy slot.** This machine (4 cores, 15 GB) takes one heavy job at a time, and another implementer may be working in another clone while you do. Every Gradle command (build, test, `tools/run_gametests.sh`), every real client run and every dedicated server goes through `bash /home/user/exosuits/.superpowers/sdd/2026-12-25-m4b2-verniciare/modelli/posto.sh <command> [arguments...]`: it waits for its turn, runs the command, returns its exit code, and says on stderr when it takes and leaves the slot. Start it in the background with the output to a file and wait on that file; the turn itself can take half an hour to come, so write code, tests, texts and report meanwhile. Never stop a process you did not start. Commands that are not heavy (the check scripts, the selftests) need no slot; put `nice -n 19` in front of the ones that take more than a few seconds.
- Commit at clean points, and keep your report file current as you go, so that a stopped task can be resumed from your commits and your report. Batch commands to keep your turns few; do not read whole files when the brief gives you the lines.
- Keep temporary files under <scratchpad>/m4b2/t9/, and put the evidence the report cites in /home/user/exosuits/.superpowers/sdd/2026-12-25-m4b2-verniciare/task-9-prove/.
- The repository has a code graph from graphify in graphify-out/, committed: for structural questions about the code use it before grep or raw reads (`graphify def NAME`, `graphify callers NAME`, `graphify outline FILE`, `graphify tests NAME`, `graphify query "..."`; `graphify section "<heading>"` for a document's section), run from your checkout. Do not run `graphify update .` and do not stage, commit or change anything under graphify-out/.

## Rules that bind you (besides the brief's Global Constraints)

- One Gradle build, real client or dedicated server at a time on this machine (4 cores, 15 GB). Long commands in the foreground with the longest timeout (600000 ms) and output to a file whose tail you read; past ten minutes, in the background with output to a file, polled. EXO_ACCEPT_EULA=true accepts Minecraft's EULA for the local test server (the owner consented for cloud runs).
- Commits are signed by the environment: never --no-verify, never -c commit.gpgsign=false, never an identity set by hand. Stage files with explicit paths. End the commit message with the attribution lines your environment gives you.
- Code comments and Javadoc in Italian with ASCII apostrophes; identifiers, exceptions, assertion messages and log text in English (but under tools/ the messages of scripts are in Italian, like those already there); comments cite the design ("design M4 §21.3"), never the plan, a task, a ledger, a review or a ruling.
- No names of AI models or vendors, no personal data, no third-party names in anything you write.
- Do not change files outside the task's list, and never commit files under graphify-out/ or .superpowers/.

## Before You Begin

If you have questions about the requirements, the approach, dependencies or anything unclear in the brief, ask them now, before starting.

## Your Job

Once you're clear on requirements: implement exactly what the task specifies, write the tests first as its steps say (TDD), verify, commit, self-review, report. While iterating, run the focused test for what you're changing; run the full end-of-task commands once before committing.

If you encounter something unexpected or unclear, ask. Don't guess.

## You Do Not Dispatch Subagents

Do all of this task's work yourself. Never spawn a subagent to implement part of the task, and never spawn a reviewer to check your work: self-review means reading your own diff. After you report, the coordinator dispatches a fresh reviewer against your diff.

## Code Organization

Follow the file structure the plan defines; each file one clear responsibility. If a file you create grows beyond the plan's intent, stop and report DONE_WITH_CONCERNS. In existing code, follow established patterns and don't restructure outside your task.

## When You're in Over Your Head

It is always OK to stop and say "this is too hard". Report BLOCKED or NEEDS_CONTEXT when the task needs an architectural decision with several valid approaches, when you cannot understand the code you need, when you are unsure your approach is right, or when the code needs restructuring the plan did not foresee: say what you are stuck on, what you tried, and what help you need.

## Before Reporting Back: Self-Review

Completeness (everything in the task, the edge cases), quality (names, clarity), discipline (no overbuilding, existing patterns), testing (tests verify behaviour, TDD followed, output pristine). Fix what you find before reporting.

## After Review Findings

If the review finds issues you will be resumed with them: fix, re-run the covering tests, and append a fix report (what changed, the tests, the command, the output) to your report file; then reply with the same short contract.

## Report Format

Write your full report, in Italian, to /home/user/exosuits/.superpowers/sdd/2026-12-25-m4b2-verniciare/task-9-report.md, early, and keep it current as you go: what you implemented; what you tested and the results; TDD evidence (RED: command and failing output, and why it was expected; GREEN: command and passing output); the end-of-task commands with their outputs (the JUnit count per variant, the four run_gametests.sh lines, the check scripts); files changed; self-review findings; issues or concerns.

Then reply with ONLY (under 15 lines): Status (DONE | DONE_WITH_CONCERNS | BLOCKED | NEEDS_CONTEXT); commits (short SHA and subject); a one-line test summary; your concerns, if any; the report path. If BLOCKED or NEEDS_CONTEXT, put the specifics in the reply itself.
