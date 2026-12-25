You are implementing Task 10: "Le sequenze", of the plan docs/superpowers/plans/2026-12-25-m4b2-verniciare.md, for the Minecraft mod "Redstone Exoframes" (four variants: 1.20.1-forge, 1.20.1-fabric, 1.21.1-fabric, 1.21.1-neoforge).

## Task Description

Read your task brief first: /home/user/exosuits/.superpowers/sdd/2026-12-25-m4b2-verniciare/task-10-brief.md
It is your requirements, with the exact values to use verbatim. It opens with the plan header: its Global Constraints bind you, and its section "Nomi, numeri e firme comuni" holds the names, types, numbers, fingerprints and measures your task refers to. Your task is the Task 10 section after the last line of dashes. Read the plan's other tasks only if the brief points you to them.

## Context

- Where this fits: it is the tenth of the twelve tasks of the part that lets the player paint the frames at the station with the game's sixteen dyes. Everything is built: the server paints, saves and applies presets, the screen draws the palette and the three rows. This task makes the real client's sequences prove it, with measured checks. After it the coordinator has the whole part reviewed, and then the sequences run on the four variants with the reference shots (the next task): do not add or change files in `docs/test-in-gioco/`.
- The steps 12-19 of RP§3.4 were already run, as single runs to be looked at, by the tasks that drew the screen: their whole commands are in task-6-report.md and task-9-report.md, in the folder of your brief. Start from those, and correct RP§3.4 where they differ: what ran wins over what was calculated.
- What the design decided after the study: a painting that succeeds writes no reply; "All: N" is now "Max: N" (the same point); the tier-colour button is drawn as lit even when there is nothing to paint, and the box of a slot a preset does not touch is dark (the owner has not chosen yet between two drawings: §21.11).
- The numbers in RP§3.5 are calculated on the art and the poses of the 25th of December. The rule of the house: the threshold is half of what 1.21.1-neoforge measures, and each check must refuse a wrong but plausible shot. If a measured value is far from the calculated one, understand why before writing the threshold.
- The magenta threshold is 0.30 everywhere since the first task: sixteen dyes are out of it, and `m4a_shots.sh`, `m4p2_shots.sh` passed with it.
- Small leftovers of the tools, yours because you work there (each with its case in the selftest or in `prova.sh`, seen red first):
  1. `client_shot.sh` (:413-418): an `EXO_SHOT_PRESET_FILE` that points to the run world's own file is deleted with the world before being copied. Refuse it, as it already refuses the shots' folder.
  2. The sequences `m*_shots.sh` start with whatever `EXO_SHOT_PRESET_FILE` the caller's shell has: they must unset it, as they do with the other variables of `client_shot.sh`, except where the sequence sets it itself.
  3. `tools/client/preset_file.py` has no `--selftest`, and every other script there has one: write, read back, refuse a damaged file, refuse a wrong colour.
  4. `tools/server/quattro.sh`: its exits 1 and 2 have no case in `prova.sh`.
  5. `tools/server/server.sh` (:271-272): when the config file changed, the KO shows the raw English text of `cmp`: say it in Italian, with the byte.
- Real client facts: `tools/client/README.md`. One client at a time through posto.sh, in the background, with the output to a file. A run of `m4b_shots.sh` takes four to five minutes; keep the folders of the good runs, the false shots of Step 3 are made on copies of them. The checks-only mode writes in the folder it checks: use it only on copies.
- Look at each new shot yourself, at full size, before writing its check.
- Facts from the sixth task (palette in the screen), measured on 1.21.1-neoforge with `task-6-prove/06-vernice.sh`; measures in `task-6-prove/04-misure-vernice.txt`:
  - The studies expect 0 lime pixels on the lime box in the shot `dipinto`: wrong. A dye that is already on every chosen region stays lit even with zero dyes (design §21.4, point 2), and the box gives 240 pixels of 80C71F. The 0 is there with "Secondary" chosen and no lime left (the shot `velo-prova`), and with the cell chosen.
  - Painted against trial, in the clip of the preview (184x232+596+74): 0 different pixels, for one piece and for all the pieces. Pointer moved away against pointer never there, on the whole screen (632x464+164+38): 0.
  - The red of the cost line is FF5555 in 260x38+518+448: 704 pixels when something is missing, 0 when it is not.
- The comments of `m4a_shots.sh` (44, 170) and `m4b_shots.sh` (4, 33, 40, 47, 108, 144, 322) still say "All: N": the button now says "Max: N". `m4b_shots.sh` was not run after the palette was drawn: run it here.
- Facts from the ninth task (the three preset rows), measured on 1.21.1-neoforge and 1.20.1-forge with `task-9-prove/03-preset.sh` (steps 14-20 are the new ones); measures in `task-9-prove/05-misure-scatti.txt`, equal on the two variants:
  - Row N (1-3): "apply" at 704,354+36·(N-1), "save" at 748,354+36·(N-1), the twelve boxes in `144x16+534+(346+36·(N-1))`.
  - A preset saved with six lime primaries: 960 pixels of 80C71F in 130x16+534+346, and 960 of 4A4F55 (the tier's secondary) in 130x16+546+346; both 0 before saving. A preset saved without the helmet: 800 and 800, and the helmet's two boxes show the dark ground 18191D (384 pixels in 24x16 at the start of the row).
  - In the clip of the preview: painted by hand, preset on trial, preset applied, trial with the cell chosen and zero dyes: 0 different pixels between them. Before painting against back to the tier colour: 0. Tier colour against preset on trial: 14747.
  - The tooltip of "apply" opens to the right of the pointer, under the preview: it does not touch the clip. A click on an "apply" that is off sends nothing.
  - `m4a_shots.sh`, `m4b_shots.sh` and `m4p2_shots.sh` have not run since the rows are drawn. `tools/client/README.md` (165, 181) already describes `stazione-aperta` with the rows, from the rules and not from a shot: check the sentence on your shot.
- Four things of those rows only JUnit has seen: the heavy frame, creative, read-only presets, a colour no dye makes. Look at them once in the real client, on 1.21.1-neoforge, with two short runs of your own: they stay in your proofs folder and are not committed, and the report says what each shot shows.
  1. The heavy on the station (`m4p2_shots.sh` shows how), and a preset file with preset 1 in two dyes on the six pieces and preset 2 with a colour no dye makes. In survival with no dyes: the pointer on "apply" 1 (twelve regions, in red) and on "apply" 2 ("The preset has a color no dye makes"). Then in creative: the pointer on "apply" 1 ("Free in creative"), and the click: the whole heavy changes, the legs' second colour too.
  2. A preset file with `schema: 2`: read-only for that session, with one ERROR in the log, which is expected there. "Apply" and "save" are off, and the tooltip of both says "Presets are read-only on this server".
  If one of them is wrong, stop at the evidence and report it: the code of the screen is not yours.
- The spec behind the plan is docs/superpowers/specs/2026-11-19-m4-stazione-design.md, §21 "La 4b-2, Verniciare" (read the parts your task cites, and §21.10 in any case), with the earlier sections it refers to. Where §21 and an earlier section or a study disagree, §21 holds. The studies the brief cites are in docs/superpowers/specs/ricognizioni/2026-12-25-m4b2/ of your checkout: RS is server.md, RC schermata.md, RD dati.md, RL colori.md, RP prove.md, RV design.md. Read of them only the sections the brief names.
- Your checkout: <scratchpad>/m4b2/cloni/sequenze, branch m4b2-sequenze, BASE 9ad5ca18c480e03d6393cb64b247284153bf0c20. Work on that branch in that checkout; commit, but do not push (the coordinator pushes). Never amend: fix a commit with a new one. If the shell's folder moves, use absolute paths.
- /home/user/exosuits is the checkout of the coordinator: never change anything there, except your report and your evidence folder under .superpowers/sdd/2026-12-25-m4b2-verniciare/.
- Counts, per variant: before this task 588 JUnit e 353 in mondo; after it 588 JUnit e 353 in mondo (questo task non aggiunge test Java).
- **The heavy slot.** This machine (4 cores, 15 GB) takes one heavy job at a time, and another implementer may be working in another clone while you do. Every Gradle command (build, test, `tools/run_gametests.sh`), every real client run and every dedicated server goes through `bash /home/user/exosuits/.superpowers/sdd/2026-12-25-m4b2-verniciare/modelli/posto.sh <command> [arguments...]`: it waits for its turn, runs the command, returns its exit code, and says on stderr when it takes and leaves the slot. Start it in the background with the output to a file and wait on that file; the turn itself can take half an hour to come, so write code, tests, texts and report meanwhile. Never stop a process you did not start. Commands that are not heavy (the check scripts, the selftests) need no slot; put `nice -n 19` in front of the ones that take more than a few seconds.
- Commit at clean points, and keep your report file current as you go, so that a stopped task can be resumed from your commits and your report. Batch commands to keep your turns few; do not read whole files when the brief gives you the lines.
- Keep temporary files under <scratchpad>/m4b2/t10/, and put the evidence the report cites in /home/user/exosuits/.superpowers/sdd/2026-12-25-m4b2-verniciare/task-10-prove/.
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

Write your full report, in Italian, to /home/user/exosuits/.superpowers/sdd/2026-12-25-m4b2-verniciare/task-10-report.md, early, and keep it current as you go: what you implemented; what you tested and the results; TDD evidence (RED: command and failing output, and why it was expected; GREEN: command and passing output); the end-of-task commands with their outputs (the JUnit count per variant, the four run_gametests.sh lines, the check scripts); files changed; self-review findings; issues or concerns.

Then reply with ONLY (under 15 lines): Status (DONE | DONE_WITH_CONCERNS | BLOCKED | NEEDS_CONTEXT); commits (short SHA and subject); a one-line test summary; your concerns, if any; the report path. If BLOCKED or NEEDS_CONTEXT, put the specifics in the reply itself.
