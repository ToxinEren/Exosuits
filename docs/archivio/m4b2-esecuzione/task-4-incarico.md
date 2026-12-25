You are implementing Task 4: "Dipingere sul server", of the plan docs/superpowers/plans/2026-12-25-m4b2-verniciare.md, for the Minecraft mod "Redstone Exoframes" (four variants: 1.20.1-forge, 1.20.1-fabric, 1.21.1-fabric, 1.21.1-neoforge).

## Task Description

Read your task brief first: /home/user/exosuits/.superpowers/sdd/2026-12-25-m4b2-verniciare/task-4-brief.md
It is your requirements, with the exact values to use verbatim. It opens with the plan header: its Global Constraints bind you, and its section "Nomi, numeri e firme comuni" holds the names, types, numbers, fingerprints and measures your task refers to. Your task is the Task 4 section after the last line of dashes. Read the plan's other tasks only if the brief points you to them.

## Context

- Where this fits: it is the fourth of the twelve tasks of the part that lets the player paint the frames at the station with the game's sixteen dyes. The pure rules (`PaintPlan` and the types around it) and the count of the player's dyes in the view exist; this task makes the buttons 32-48 and 64-80 paint for real, on the server. The screen does not press them yet: that is a later task, being prepared by another implementer at this same time.
- What earlier tasks decided and the brief cannot know:
  - `PaintPlan.check` and `PaintPlan.firstMissing` always want exactly sixteen non-negative counts, creative included, and throw otherwise: give them `DyeStacks.count(player)` in every case.
  - The plan is computed before `updatePlaced`, on the state just read, on the same thread. `PaintPlan.mounted(frame.state())` gives it the colours, the state the build.
  - `Colors.over(Appearance)` rebuilds the appearance keeping the decals.
- `carryOut` handles the four answers of `check`. `NOT_A_DYE` cannot happen yet: a click on the palette asks only for one of the sixteen dyes or for the tier's colour. Its reply (`not_a_dye`) and its text come with the presets, two tasks from now: until then that case is an `IllegalStateException` with an English message, and the Javadoc says why.
- The model to follow is `repair` in the same class (`StationActions`:162-207): same order, same style, `free` from `getAbilities().instabuild`. The outcome `FAILED` gets its reply in `press`, not in `carryOut`.
- `handled` (:240) stays until the presets arrive: it now leaves out only `APPLY_PRESET` and `SAVE_PRESET`.
- `message.redstone_exoframes.station.missing` is used by the repair too: its text changes from what it is to "You need: %s × %s" (design §21.8), so look for who checks the old one (JUnit, in-world tests, `tools/`, `docs/`) before changing it. The "×" is in the language file, never in an argument: arguments are ASCII.
- `StationTexts.java` and `en_us.json` are being extended by the other implementer too (the screen's texts, `gui.` keys). Touch only your lines, do not reorder the lists: the coordinator joins the two works.
- In-world tests share one server and run together in a batch: a test that opens a menu, presses and counts must use its own `Bench` and its own mock player, as `RepairGameTests` does; the helpers it needs are in `GameTestKit` since the task before.
- The checkout already holds the presets' file too (`Compat.presets()`, `PresetGameTests`, written by a parallel task): that is why the counts to start from are **573 JUnit and 323 in-world tests** per variant, and yours end at **573 and 341**. The brief's own totals (338 in world) do not count it. Nothing in the game calls `Compat.presets()` yet, and you do not either: `StationPaint.info` still sends three empty, writable presets.
- What the count's task left ready for you: `DyeStacks.dyeOf(stack)` and `DyeStacks.count(player)`; in `GameTestKit` `paintButton(region, dye)`, `assertColours(...)` (record and entity together), `assertAfter` (takes the item paid with), `assertDurabilities`, `scrapAt`, `reply` (with its arguments) and `countPayable`. `assertColours` and `paintButton` have no caller yet: you are the first. In `PaintGameTests` there are `LIME`, `BLUE` and `renamed(...)`.
- On 1.20.1 the test server prints only the name of a failed in-world test, not its message: to read why, run 1.21.1 first.
- One leftover from the count's task, yours because you use these helpers: the Javadoc of `GameTestKit` (:113-114) says that `RepairGameTests` uses `modMessages`, and it no longer does. Make that sentence say who uses what after your tests.
- The spec behind the plan is docs/superpowers/specs/2026-11-19-m4-stazione-design.md, §21 "La 4b-2, Verniciare" (read the parts your task cites, and §21.10 in any case), with the earlier sections it refers to. Where §21 and an earlier section or a study disagree, §21 holds. The studies the brief cites are in docs/superpowers/specs/ricognizioni/2026-12-25-m4b2/ of your checkout: RS is server.md, RC schermata.md, RD dati.md, RL colori.md, RP prove.md, RV design.md. Read of them only the sections the brief names.
- Your checkout: <scratchpad>/m4b2/cloni/server, branch m4b2-server, BASE 08ffc3c405879f31e789c27eeecfee0cbb2dc340. Work on that branch in that checkout; commit, but do not push (the coordinator pushes). Never amend: fix a commit with a new one. If the shell's folder moves, use absolute paths.
- /home/user/exosuits is the checkout of the coordinator: never change anything there, except your report and your evidence folder under .superpowers/sdd/2026-12-25-m4b2-verniciare/.
- Counts, per variant: before this task 573 JUnit, 323 in-world tests; after it 573 JUnit, 341 in-world tests.
- **The heavy slot.** This machine (4 cores, 15 GB) takes one heavy job at a time, and another implementer may be working in another clone while you do. Every Gradle command (build, test, `tools/run_gametests.sh`), every real client run and every dedicated server goes through `bash /home/user/exosuits/.superpowers/sdd/2026-12-25-m4b2-verniciare/modelli/posto.sh <command> [arguments...]`: it waits for its turn, runs the command, returns its exit code, and says on stderr when it takes and leaves the slot. Start it in the background with the output to a file and wait on that file; the turn itself can take half an hour to come, so write code, tests, texts and report meanwhile. Never stop a process you did not start. Commands that are not heavy (the check scripts, the selftests) need no slot; put `nice -n 19` in front of the ones that take more than a few seconds.
- Commit at clean points, and keep your report file current as you go, so that a stopped task can be resumed from your commits and your report. Batch commands to keep your turns few; do not read whole files when the brief gives you the lines.
- Keep temporary files under <scratchpad>/m4b2/t4/, and put the evidence the report cites in /home/user/exosuits/.superpowers/sdd/2026-12-25-m4b2-verniciare/task-4-prove/.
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

Write your full report, in Italian, to /home/user/exosuits/.superpowers/sdd/2026-12-25-m4b2-verniciare/task-4-report.md, early, and keep it current as you go: what you implemented; what you tested and the results; TDD evidence (RED: command and failing output, and why it was expected; GREEN: command and passing output); the end-of-task commands with their outputs (the JUnit count per variant, the four run_gametests.sh lines, the check scripts); files changed; self-review findings; issues or concerns.

Then reply with ONLY (under 15 lines): Status (DONE | DONE_WITH_CONCERNS | BLOCKED | NEEDS_CONTEXT); commits (short SHA and subject); a one-line test summary; your concerns, if any; the report path. If BLOCKED or NEEDS_CONTEXT, put the specifics in the reply itself.
