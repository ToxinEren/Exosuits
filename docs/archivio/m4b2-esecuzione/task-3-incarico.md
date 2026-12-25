You are implementing Task 3: "Il conto delle tinte e i dati della vernice nella vista", of the plan docs/superpowers/plans/2026-12-25-m4b2-verniciare.md, for the Minecraft mod "Redstone Exoframes" (four variants: 1.20.1-forge, 1.20.1-fabric, 1.21.1-fabric, 1.21.1-neoforge).

## Task Description

Read your task brief first: /home/user/exosuits/.superpowers/sdd/2026-12-25-m4b2-verniciare/task-3-brief.md
It is your requirements, with the exact values to use verbatim. It opens with the plan header: its Global Constraints bind you, and its section "Nomi, numeri e firme comuni" holds the names, types, numbers, fingerprints and measures your task refers to. Your task is the Task 3 section after the last line of dashes. Read the plan's other tasks only if the brief points you to them.

## Context

- Where this fits: it is the third of the twelve tasks of the part that lets the player paint the frames at the station with the game's sixteen dyes. The pure rules exist (`core/station/`: `DyePalette`, `PaintRegion`, `PaintRegions`, `Colors`, `ColorPreset`, `PaintPlan`, and the two config keys); this task makes the server count the player's dyes and send them, with the two costs and three (for now empty) presets, inside the station's view. Nothing on the screen uses them yet. The click that paints is the next task, the presets file a later one.
- What earlier tasks decided and the brief cannot know:
  - `PaintPlan.check` and `PaintPlan.firstMissing` always want exactly sixteen non-negative counts, creative included, and throw otherwise. So `DyeStacks.count` always gives sixteen, and `PaintInfo` refuses any other number: that is the same rule seen from two sides.
  - `Colors.checkColor` (package-private, `core/station/`) refuses a colour that is neither an RGB nor `UNPAINTED`, with the very message that `StationView.PieceInfo.checkColor` repeats in a private copy. You change `StationView` anyway: use the one in `Colors` there and delete the copy (same message, so today's tests stay green). `Appearance` keeps its own: it is in another package.
  - `PaintPlan.mounted(FrameState)` gives the colours of the mounted pieces from the record; `StationView.colours()` gives the same map from the view's `PieceInfo`s. A test that compares the two on one frame is welcome if it costs a line, not required.
- `StationView`'s constructors: thirteen components today, plus the shorter ones that the tests use. The new component `paint` is the fourteenth, after `build`; the thirteen-argument constructor stays and puts `PaintInfo.NONE`. The calls are all in `StationView` (:285, :298, :310), `StationViewCodec` (:142), `StationMenuGameTests` (:932) and the JUnit classes.
- The view is compared with `equals` at every tick to decide whether to send it: `PaintInfo` copies its lists (`List.copyOf`), and no array may be a component.
- `DyeItem` and `DyeColor` are the same calls on the four variants for what the brief asks; if one is not, the difference goes in `compat/`, never in a version condition in `station/`.
- The two in-world tests go in the new class `PaintGameTests`, registered in `RedstoneExoframes.java` like the other classes; the exact place is next to `RepairGameTests`. The private helpers of `RepairGameTests` that you need move to `GameTestKit` instead of being copied; say in the report which ones.
- The spec behind the plan is docs/superpowers/specs/2026-11-19-m4-stazione-design.md, §21 "La 4b-2, Verniciare" (read the parts your task cites, and §21.10 in any case), with the earlier sections it refers to. Where §21 and an earlier section or a study disagree, §21 holds. The studies the brief cites are in docs/superpowers/specs/ricognizioni/2026-12-25-m4b2/ of your checkout: RS is server.md, RC schermata.md, RD dati.md, RL colori.md, RP prove.md, RV design.md. Read of them only the sections the brief names.
- Your checkout: <scratchpad>/m4b2/cloni/vista, branch m4b2-vista, BASE 6048ab891e827438560fca9ecb7877c8e7b3c892. Work on that branch in that checkout; commit, but do not push (the coordinator pushes). Never amend: fix a commit with a new one. If the shell's folder moves, use absolute paths.
- /home/user/exosuits is the checkout of the coordinator: never change anything there, except your report and your evidence folder under .superpowers/sdd/2026-12-25-m4b2-verniciare/.
- Counts, per variant: before this task 554 JUnit, 318 in-world tests; after it 560 JUnit, 320 in-world tests.
- **The heavy slot.** This machine (4 cores, 15 GB) takes one heavy job at a time, and another implementer may be working in another clone while you do. Every Gradle command (build, test, `tools/run_gametests.sh`), every real client run and every dedicated server goes through `bash /home/user/exosuits/.superpowers/sdd/2026-12-25-m4b2-verniciare/modelli/posto.sh <command> [arguments...]`: it waits for its turn, runs the command, returns its exit code, and says on stderr when it takes and leaves the slot. Start it in the background with the output to a file and wait on that file; the turn itself can take half an hour to come, so write code, tests, texts and report meanwhile. Never stop a process you did not start. Commands that are not heavy (the check scripts, the selftests) need no slot; put `nice -n 19` in front of the ones that take more than a few seconds.
- Commit at clean points, and keep your report file current as you go, so that a stopped task can be resumed from your commits and your report. Batch commands to keep your turns few; do not read whole files when the brief gives you the lines.
- Keep temporary files under <scratchpad>/m4b2/t3/, and put the evidence the report cites in /home/user/exosuits/.superpowers/sdd/2026-12-25-m4b2-verniciare/task-3-prove/.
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

Write your full report, in Italian, to /home/user/exosuits/.superpowers/sdd/2026-12-25-m4b2-verniciare/task-3-report.md, early, and keep it current as you go: what you implemented; what you tested and the results; TDD evidence (RED: command and failing output, and why it was expected; GREEN: command and passing output); the end-of-task commands with their outputs (the JUnit count per variant, the four run_gametests.sh lines, the check scripts); files changed; self-review findings; issues or concerns.

Then reply with ONLY (under 15 lines): Status (DONE | DONE_WITH_CONCERNS | BLOCKED | NEEDS_CONTEXT); commits (short SHA and subject); a one-line test summary; your concerns, if any; the report path. If BLOCKED or NEEDS_CONTEXT, put the specifics in the reply itself.
