You are implementing Task 6: "Regioni, tavolozza, predefinito, colore in prova e costi nella schermata", of the plan docs/superpowers/plans/2026-12-25-m4b2-verniciare.md, for the Minecraft mod "Redstone Exoframes" (four variants: 1.20.1-forge, 1.20.1-fabric, 1.21.1-fabric, 1.21.1-neoforge).

## Task Description

Read your task brief first: /home/user/exosuits/.superpowers/sdd/2026-12-25-m4b2-verniciare/task-6-brief.md
It is your requirements, with the exact values to use verbatim. It opens with the plan header: its Global Constraints bind you, and its section "Nomi, numeri e firme comuni" holds the names, types, numbers, fingerprints and measures your task refers to. Your task is the Task 6 section after the last line of dashes. Read the plan's other tasks only if the brief points you to them.

## Context

- Where this fits: it is the sixth of the twelve tasks of the part that lets the player paint the frames at the station with the game's sixteen dyes. The server paints (buttons 32-48 and 64-80), and the rules of the screen are written and tested without the game (`StationTarget`, `StationPaintRules`). This task draws them: regions, palette, tier colour, the colours on trial and the cost row. The three preset rows come later, in their own task: their band of the background stays as it is today.
- What the owner has not answered yet: the design's §21.11 has two drawings, A or B. **Build with B.** Here it touches one thing only: with nothing to paint (the cell, an empty slot, "All" without pieces) the tier-colour button is drawn as lit, without the ring, and a click sends nothing; the dyes have their veil. No other sign, no new drawing.
- The screen decides nothing: what is under the mouse, whether it is lit, what a click sends, the trial colours and the two cost lines come from `StationTarget` and `StationPaintRules`. If a rule seems missing or wrong there, say so in the report; add it there with its test, never in the drawing code.
- `SuitDraw`, `SuitRendererImpl` and `SuitBoneRules` stay as they are (design §21.4, point 7): the approved reference shots depend on them.
- Texts: `message.redstone_exoframes.station.missing` was changed by the server's task; `gui.redstone_exoframes.station.missing` and the other keys of §21.8 that change (`repair_all`, `cost`, `holds_armor`) are yours, with whoever checks the old texts (JUnit, `tools/client/`, `docs/`): look for them first. "×" is only in the language file.
- Real client facts: `tools/client/README.md` explains the runs and the steps' file. Coordinates at 960x540: a point (x, y) of the screen's texture is at (2(82+x), 2(19+y)). Put `@attendi 1` after a `/setblock` or a `/give` before clicking, or the click may be lost. Run one client at a time through posto.sh, in the background, with the output to a file. The runs of the sequences take minutes: do not run more than the brief asks.
- The shots of Step 5 go as PNG in your evidence folder, named by what they show; look at them yourself, at full size, before writing that they are right. Nothing of them is committed.
- What the rules' task left for you, from its report (task-5-report.md in the folder of your brief, §6):
  - `StationPaintRules.repairCost` gives only the second line ("Cost: 2, you have 5"): the material's name, the first line, is yours to put.
  - With the cell or an empty slot `region(...)` says `PRIMARY` while both regions are off: draw a region from `regionOn` first, then from `region`.
  - `costLines` gives no line for "Repair" and "Max": ask `repairCost` for those two targets.
  - `tooltip` gives only the line of "Secondary" when it is off; the tooltips of the older widgets stay with their panels.
  - `StationLayout` already has every rectangle, presets included, plus `COST_X`, `COST_WIDTH`, `COST_TOP_NAME`, `COST_TOP_COST`, `TEXT_MISSING` and `fitLine`. `StationLayoutTest.RESERVED_4B` and `GuiMapTest.BACKGROUND_ONLY` still list regions, palette, tier colour and presets: you take out what you draw, the presets stay.
  - `docs/compat.md` does not name `StationTarget`, `StationPaintRules` and `StationPaintPanel`: add them where it lists the client's classes of the station, if it lists them.
- The server's text `message.redstone_exoframes.station.missing` already says "You need: %s × %s"; `gui.redstone_exoframes.station.missing` still says "You need: %s %s" and is yours. The paint buttons work on the server: in your client run a click on a dye really paints.
- Another task works in parallel in its own checkout on the presets' server side. You share `StationTexts.java`, `en_us.json` and `docs/compat.md` with it: change only the lines you need, do not reorder or reflow what is there.
- The spec behind the plan is docs/superpowers/specs/2026-11-19-m4-stazione-design.md, §21 "La 4b-2, Verniciare" (read the parts your task cites, and §21.10 in any case), with the earlier sections it refers to. Where §21 and an earlier section or a study disagree, §21 holds. The studies the brief cites are in docs/superpowers/specs/ricognizioni/2026-12-25-m4b2/ of your checkout: RS is server.md, RC schermata.md, RD dati.md, RL colori.md, RP prove.md, RV design.md. Read of them only the sections the brief names.
- Your checkout: <scratchpad>/m4b2/cloni/schermata, branch m4b2-schermata, BASE dec21ee71524cd05fc5ab057696463c44744a3d6. Work on that branch in that checkout; commit, but do not push (the coordinator pushes). Never amend: fix a commit with a new one. If the shell's folder moves, use absolute paths.
- /home/user/exosuits is the checkout of the coordinator: never change anything there, except your report and your evidence folder under .superpowers/sdd/2026-12-25-m4b2-verniciare/.
- Counts, per variant: before this task 584 JUnit, 341 in world; after it 584 JUnit, 341 in world.
- **The heavy slot.** This machine (4 cores, 15 GB) takes one heavy job at a time, and another implementer may be working in another clone while you do. Every Gradle command (build, test, `tools/run_gametests.sh`), every real client run and every dedicated server goes through `bash /home/user/exosuits/.superpowers/sdd/2026-12-25-m4b2-verniciare/modelli/posto.sh <command> [arguments...]`: it waits for its turn, runs the command, returns its exit code, and says on stderr when it takes and leaves the slot. Start it in the background with the output to a file and wait on that file; the turn itself can take half an hour to come, so write code, tests, texts and report meanwhile. Never stop a process you did not start. Commands that are not heavy (the check scripts, the selftests) need no slot; put `nice -n 19` in front of the ones that take more than a few seconds.
- Commit at clean points, and keep your report file current as you go, so that a stopped task can be resumed from your commits and your report. Batch commands to keep your turns few; do not read whole files when the brief gives you the lines.
- Keep temporary files under <scratchpad>/m4b2/t6/, and put the evidence the report cites in /home/user/exosuits/.superpowers/sdd/2026-12-25-m4b2-verniciare/task-6-prove/.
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

Write your full report, in Italian, to /home/user/exosuits/.superpowers/sdd/2026-12-25-m4b2-verniciare/task-6-report.md, early, and keep it current as you go: what you implemented; what you tested and the results; TDD evidence (RED: command and failing output, and why it was expected; GREEN: command and passing output); the end-of-task commands with their outputs (the JUnit count per variant, the four run_gametests.sh lines, the check scripts); files changed; self-review findings; issues or concerns.

Then reply with ONLY (under 15 lines): Status (DONE | DONE_WITH_CONCERNS | BLOCKED | NEEDS_CONTEXT); commits (short SHA and subject); a one-line test summary; your concerns, if any; the report path. If BLOCKED or NEEDS_CONTEXT, put the specifics in the reply itself.
