You are implementing Task 4: "Le mani, e il braccio del pilota", of the plan docs/superpowers/plans/2026-12-25-m4e1-primo-istante.md, for the Minecraft mod "Redstone Exoframes" (four variants: 1.20.1-forge, 1.20.1-fabric, 1.21.1-fabric, 1.21.1-neoforge).

## Task Description

Read your task brief first: /home/user/exosuits/.superpowers/sdd/2026-12-25-m4e1-primo-istante/task-4-brief.md
It is your requirements, with the exact values to use verbatim. It opens with the plan header: its Global Constraints bind you, and its section "Nomi, numeri e firme comuni" holds the names, types, numbers, fingerprints and measures your task refers to. Your task is the Task 4 section after the last line of dashes. Read the plan's other tasks only if the brief points you to them.

## Context

- Where this fits: the last piece of the first instant, in first person. On entry the game's hand goes down and the suit's arm comes up; while R counts the hands stay down as long as the percentage shows. It uses the game's own gesture (`ItemInHandRenderer.itemUsed`), not a new drawing. The second half, in a commit of its own, is an old defect of the pilot's arm that has nothing to do with the hands.
- The tasks before left you `SuitMotion.sinceEntry` and clean films of twelve entries and twelve exits: they must stay clean.
- The two films in first person need the interface visible: F1 also hides the hand and the action bar. They need the pitch at 15, like `m3d_shots.sh`: at 0 the rectangle of the arm takes the sky. The player of `m4e_shots.sh` is `Comparsa`, not `Exo`: the numbers of the plan for the game's bare arm (18 075) were measured on `Exo`'s skin, so read the first frame before trusting them. `m3c_shots.sh` (the steps around `set_energy` and the R key) shows how a fuller cell gets into the backpack and how the swap is checked on the server.
- "Down" is read as zero pixels of the arm in a rectangle. If a few rows stay at the bottom, the plan and §23.8 already say what to do: do not widen a threshold.
- `PilotPose`: the four cases of `PilotPoseTest` that change are named by the plan. If any other line of that test changes, stop and say so.
- In `m3b_shots.sh` the shots `09-dentro-davanti` and `10-uscita-tasto-tenuto` have a helmet and one arm without the torso: look at them at full size. Do not replace pictures in docs/test-in-gioco/: the reference shots are of the final runs.
- Your base is the branch plus the code of the task before (the commit "frame: chi entra sta subito al posto del telaio, dritto e fermo"), taken while its films are still being recorded: rely on `SuitMotion.sinceEntry` as it is. If its review changes that commit, the coordinator tells you.
- `film.py`, `m4e_shots.sh` and `measure_lib.sh` are nobody else's while you work.
- The spec behind the plan is docs/superpowers/specs/2026-11-19-m4-stazione-design.md, §23 "La 4e, Animazioni": for this part §23.1-§23.3 and §23.6-§23.8 (read the parts your task cites), with the earlier sections they refer to; and docs/superpowers/specs/2026-12-11-exoframe-pesante-design.md, §12.14 and §13. Where §23 and an earlier section or a study disagree, §23 holds. The studies the brief cites are in docs/superpowers/specs/ricognizioni/2026-12-25-m4e/ of your checkout: the numbered facts G are in gioco.md, D in disegno.md, A in pilota.md, L in libreria.md, T in prove.md, the choices N in proposta.md ("la proposta"); verifica-gioco.md and verifica-disegno.md correct them and win over them. Read of them only what the brief names.
- Your checkout: <scratchpad>/m4e1/cloni/mani, branch m4e-mani, BASE f3abfe8cb252e2a02f7b61d8af573801d13c4589. Work on that branch in that checkout; commit, but do not push (the coordinator pushes). Never amend: fix a commit with a new one. If the shell's folder moves, use absolute paths.
- /home/user/exosuits is the checkout of the coordinator: never change anything there, except your report and your evidence folder under .superpowers/sdd/2026-12-25-m4e1-primo-istante/.
- Counts, per variant: before this task 596 JUnit, 369 in-world tests; after it 600 JUnit (+4), 369 in-world tests.
- **The heavy slot.** This machine (4 cores, 15 GB) takes one heavy job at a time, and another implementer may be working in another clone while you do. Every Gradle command (build, test, `tools/run_gametests.sh`), every real client run and every dedicated server goes through `bash /home/user/exosuits/.superpowers/sdd/2026-12-25-m4e1-primo-istante/modelli/posto.sh <command> [arguments...]`: it waits for its turn, runs the command, returns its exit code, and says on stderr when it takes and leaves the slot. Start it in the background with the output to a file and wait on that file; the turn itself can take half an hour to come, so write code, tests, texts and report meanwhile. Never stop a process you did not start. Commands that are not heavy (the check scripts, the selftests) need no slot; put `nice -n 19` in front of the ones that take more than a few seconds.
- Commit at clean points, and keep your report file current as you go, so that a stopped task can be resumed from your commits and your report. Batch commands to keep your turns few; do not read whole files when the brief gives you the lines.
- Keep temporary files under <scratchpad>/m4e1/t4/, and put the evidence the report cites in /home/user/exosuits/.superpowers/sdd/2026-12-25-m4e1-primo-istante/task-4-prove/.
- The repository has a code graph from graphify in graphify-out/, committed: for structural questions about the code use it before grep or raw reads (`graphify def NAME`, `graphify callers NAME`, `graphify outline FILE`, `graphify tests NAME`, `graphify query "..."`; `graphify section "<heading>"` for a document's section), run from your checkout. Do not run `graphify update .` and do not stage, commit or change anything under graphify-out/.

## Rules that bind you (besides the brief's Global Constraints)

- One Gradle build, real client or dedicated server at a time on this machine (4 cores, 15 GB). Long commands in the foreground with the longest timeout (600000 ms) and output to a file whose tail you read; past ten minutes, in the background with output to a file, polled. EXO_ACCEPT_EULA=true accepts Minecraft's EULA for the local test server (the owner consented for cloud runs).
- Commits are signed by the environment: never --no-verify, never -c commit.gpgsign=false, never an identity set by hand. Stage files with explicit paths. End the commit message with the attribution lines your environment gives you.
- Code comments and Javadoc in Italian with ASCII apostrophes; identifiers, exceptions, assertion messages and log text in English (but under tools/ the messages of scripts are in Italian, like those already there); comments cite the design ("design M4 §23.3"), never the plan, a task, a ledger, a review or a ruling.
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

Write your full report, in Italian, to /home/user/exosuits/.superpowers/sdd/2026-12-25-m4e1-primo-istante/task-4-report.md, early, and keep it current as you go: what you implemented; what you tested and the results; TDD evidence (RED: command and failing output, and why it was expected; GREEN: command and passing output); the end-of-task commands with their outputs (the JUnit count per variant, the four run_gametests.sh lines, the check scripts); files changed; self-review findings; issues or concerns.

Then reply with ONLY (under 15 lines): Status (DONE | DONE_WITH_CONCERNS | BLOCKED | NEEDS_CONTEXT); commits (short SHA and subject); a one-line test summary; your concerns, if any; the report path. If BLOCKED or NEEDS_CONTEXT, put the specifics in the reply itself.
