You are implementing Task 1: "Filmare, misurare, e vedere rosso il codice di oggi (il cancello)", of the plan docs/superpowers/plans/2026-12-25-m4e1-primo-istante.md, for the Minecraft mod "Redstone Exoframes" (four variants: 1.20.1-forge, 1.20.1-fabric, 1.21.1-fabric, 1.21.1-neoforge).

## Task Description

Read your task brief first: /home/user/exosuits/.superpowers/sdd/2026-12-25-m4e1-primo-istante/task-1-brief.md
It is your requirements, with the exact values to use verbatim. It opens with the plan header: its Global Constraints bind you, and its section "Nomi, numeri e firme comuni" holds the names, types, numbers, fingerprints and measures your task refers to. Your task is the Task 1 section after the last line of dashes. Read the plan's other tasks only if the brief points you to them.

## Context

- Where this fits: it is the gate of the part. Entering a frame today shows, for an instant, neither the frame nor the suit, and then the suit turned the wrong way; leaving it shows both. A still shot cannot catch that, so this task gives the client's script a step that films the screen, a script that measures the film frame by frame, and the sequence that enters and leaves six times with each of the two frames. If today's defects do not show in the films, the rest of the part does not start.
- `m4e_shots.sh` checks what the part promises (no empty frame, no "other" frame), so on today's code it must end red: that is the point. The gate reads the numbers it prints for each film. Write it so that the tasks after this one can use it as it is, and so that it can redo its checks on a folder that already has the films, as the other sequences do.
- Facts from the preparation, on drawings made with the real models and on real shots of the client (the scripts are in <scratchpad>/m4e/vp-strumenti/, read only; background, not requirements): the idle arms move the painted edges of a still suit by 8-10 pixels, with a period of 70 ticks; the horizontal centre of the lamp-red pixels of the back stays still, at 479 with the suit straight and at 459 with the suit turned by 12 degrees (479.5 and 469.5 for the heavy); seen from the front, a suit shows 177 of its 3396 light pixels (132-139 of 362 for the heavy). The empty instant and the double one last at most one frame of the client, which draws 30 a second, and are caught in 0.41-0.49 of the cases; within one run the phase between the two clocks stays the same, so six entries of one run can all miss it: that is why the gate looks at the sum and allows other runs.
- Order that saves time: Steps 1-3 without the game; then the run of the standard frame on 1.21.1-neoforge up to the film `fermo`, to confirm the thresholds (Step 5); only then the whole sequence and the gate.
- On this machine ffmpeg 6.1.1 with x11grab and ffv1, numpy, Pillow, ImageMagick and xdotool are installed; `xxd` is not. x11grab draws the X pointer unless told otherwise.
- Films are large (a lossless second can take tens of megabytes): keep the ones of the runs your report cites until the review is closed, and remove your own others. In the evidence folder put the .csv files, the printed lines, and as small PNG files the few frames that show each defect (an empty one, a turned suit, the frame and the suit together), not the films: the report says where the films are.
- Look at those frames yourself, at full size, before you trust the classes: a class that says "other" for the wrong reason would pass the gate without proving anything.
- Another implementer is working at the same time, in another clone, on `client/StationPaintPanel.java`, `tools/client/m4b_shots.sh` and the lines about it in `tools/client/README.md`. While your films are being recorded nothing heavy of theirs runs (the heavy slot), but their light commands do: if a film loses frames, look first at what else was running.
- This task does not touch `src/`: of the end-of-task commands, skip the ones the Global Constraints say, with `git diff --stat <BASE> -- src` empty.
- The spec behind the plan is docs/superpowers/specs/2026-11-19-m4-stazione-design.md, §23 "La 4e, Animazioni": for this part §23.1-§23.3 and §23.6-§23.8 (read the parts your task cites), with the earlier sections they refer to; and docs/superpowers/specs/2026-12-11-exoframe-pesante-design.md, §12.14 and §13. Where §23 and an earlier section or a study disagree, §23 holds. The studies the brief cites are in docs/superpowers/specs/ricognizioni/2026-12-25-m4e/ of your checkout: the numbered facts G are in gioco.md, D in disegno.md, A in pilota.md, L in libreria.md, T in prove.md, the choices N in proposta.md ("la proposta"); verifica-gioco.md and verifica-disegno.md correct them and win over them. Read of them only what the brief names.
- Your checkout: <scratchpad>/m4e1/cloni/strumenti, branch m4e-strumenti, BASE db465a4a5f0bae277e908e2fca2296be3ca33c51. Work on that branch in that checkout; commit, but do not push (the coordinator pushes). Never amend: fix a commit with a new one. If the shell's folder moves, use absolute paths.
- /home/user/exosuits is the checkout of the coordinator: never change anything there, except your report and your evidence folder under .superpowers/sdd/2026-12-25-m4e1-primo-istante/.
- Counts, per variant: before this task 589 JUnit, 353 in-world tests; after it 589 JUnit, 353 in-world tests (this task does not touch src/).
- **The heavy slot.** This machine (4 cores, 15 GB) takes one heavy job at a time, and another implementer may be working in another clone while you do. Every Gradle command (build, test, `tools/run_gametests.sh`), every real client run and every dedicated server goes through `bash /home/user/exosuits/.superpowers/sdd/2026-12-25-m4e1-primo-istante/modelli/posto.sh <command> [arguments...]`: it waits for its turn, runs the command, returns its exit code, and says on stderr when it takes and leaves the slot. Start it in the background with the output to a file and wait on that file; the turn itself can take half an hour to come, so write code, tests, texts and report meanwhile. Never stop a process you did not start. Commands that are not heavy (the check scripts, the selftests) need no slot; put `nice -n 19` in front of the ones that take more than a few seconds.
- Commit at clean points, and keep your report file current as you go, so that a stopped task can be resumed from your commits and your report. Batch commands to keep your turns few; do not read whole files when the brief gives you the lines.
- Keep temporary files under <scratchpad>/m4e1/t1/, and put the evidence the report cites in /home/user/exosuits/.superpowers/sdd/2026-12-25-m4e1-primo-istante/task-1-prove/.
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

Write your full report, in Italian, to /home/user/exosuits/.superpowers/sdd/2026-12-25-m4e1-primo-istante/task-1-report.md, early, and keep it current as you go: what you implemented; what you tested and the results; TDD evidence (RED: command and failing output, and why it was expected; GREEN: command and passing output); the end-of-task commands with their outputs (the JUnit count per variant, the four run_gametests.sh lines, the check scripts); files changed; self-review findings; issues or concerns.

Then reply with ONLY (under 15 lines): Status (DONE | DONE_WITH_CONCERNS | BLOCKED | NEEDS_CONTEXT); commits (short SHA and subject); a one-line test summary; your concerns, if any; the report path. If BLOCKED or NEEDS_CONTEXT, put the specifics in the reply itself.
