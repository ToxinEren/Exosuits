You are implementing Task 6: "Il riferimento calcolato, e il telaio di oggi confrontato pixel per pixel", of the plan docs/superpowers/plans/2026-12-24-m4p3-l-arte-del-pesante.md, for the Minecraft mod "Redstone Exoframes" (four variants: 1.20.1-forge, 1.20.1-fabric, 1.21.1-fabric, 1.21.1-neoforge).

## Task Description

Read your task brief first: /home/user/exosuits/.superpowers/sdd/2026-12-24-m4p3-l-arte-del-pesante/task-6-brief.md
It is your requirements, with the exact values to use verbatim. It opens with the plan header: its Global Constraints bind you, and its section "Nomi, numeri e testi comuni" holds the names, types, numbers, fingerprints and measures your task refers to. Your task is the Task 6 section after the last line of dashes. Read the plan's other tasks only if the brief points you to them.

## Context

- Where this fits: this part replaces the heavy frame's placeholder with its real art. suit_reference.py draws the scene from the repository's files the way the game draws it and counts the pixels that differ from a shot of the real client. It is built first on what is already known to match (today's frame and the placeholder, which is what the files of your checkout hold now); later tasks use it for the real art, so its interface in the brief is binding.
- It runs in parallel with Tasks 1-4 of the plan (tools/art/, in another clone). The only file you share with them is tools/README.md: touch only the lines about the client tools. The task before yours in the plan (Task 5) is not done yet and does not concern you.
- The saved shots of the final runs of the part before, read-only: <scratchpad>/m4p2/t9/corse-3/<variant>/m4p1/ for 1.20.1-forge, 1.20.1-fabric and 1.21.1-fabric (each with vuoto.png, piazzato-oggi.png, piazzato-pesante.png, the logs and the three runs of the sequence). For 1.21.1-neoforge the same folder is being written right now by a running client: use it only when <scratchpad>/m4p2/t9/corse-3/diario.txt has the line "1.21.1-neoforge m4p1 esce 0" (expected about 19:55 UTC); until then use corse-2/1.21.1-neoforge/m4p1 of the same parent folder, same art. M4P1_SOLO_CONTROLLI=1 writes in the folder it checks: copy a folder under your temporary directory and work on the copy, never on the original.
- Working prototypes exist and gave 0 wrong pixels: <scratchpad>/m4p3/prove/script/ (ras.py, oggi_identita.py, identita.py, fila4.py, negative.py, scarto.py, ordine_conta.py) and <scratchpad>/m4p3/fatti-b/s/ (ras.py, luce251.py). They are notes of the study, written for one use each: read them to settle a doubt about the recipe, then write the tool properly, as a script of this repository, in the style of tools/client/arm_measure.sh and tools/art/compare_png.py (exit codes, name=value lines, messages in Italian). The recipe is RP §2.6, with the faults of §2.4 and the reason in §0-§2: read those sections of docs/superpowers/specs/ricognizioni/2026-12-24-m4p3/prove.md, and §14.9 of the design.
- The tints of the pieces (primary and secondary of the Rottame material) come from client/TierPalette.java; say in a comment where each constant comes from. For the lit texels, the unlit factor is 56/255 (design §12.8).
- m4p1_shots.sh and tools/client/README.md are also about to receive small text changes from the last task of the part before (measured values, run times). Keep your changes there minimal and local: do not reflow paragraphs, do not reorder, do not renumber what you do not need to. What the brief asks of the header of m4p1_shots.sh (the number of checks, what the new one looks at) is needed.
- Two commits are fine and preferred: first the script with its selftest and tools/README.md, then the check "oggi" in m4p1_shots.sh with tools/client/README.md. The end-of-task commands include python3 -I tools/client/suit_reference.py --selftest → OK suit_reference.
- Speed: a comparison of one 960x540 view should take a few seconds and the selftest well under a minute, with numpy vectorised; the sequences call it several times.
- The spec behind the plan is docs/superpowers/specs/2026-12-11-exoframe-pesante-design.md, §14 "Le decisioni della 4p-3". Where §14 and an earlier section disagree, §14 holds. The studies the brief cites are in docs/superpowers/specs/ricognizioni/2026-12-24-m4p3/ of your checkout: RG is generatore.md, RV controlli.md, RS strumenti.md, RJ codice.md, RP prove.md, RC camera.md.
- Your checkout: <scratchpad>/m4p3/riferimento, branch m4p3-riferimento, BASE 6f5b1f07154dc8232fc2cba9053d2adad0294146. Work on that branch in that checkout; commit, but do not push (the coordinator pushes). Never amend: fix a commit with a new one. If the shell's folder moves, use absolute paths.
- /home/user/exosuits is another checkout, where real client runs of the part before are going on: never change anything there, except your report and your evidence folder under .superpowers/sdd/2026-12-24-m4p3-l-arte-del-pesante/.
- Counts, per variant: before this task 502 JUnit and 316 game tests; after it the same (no src/ change).
- Commit at clean points if the task is long, and keep your report file current as you go, so that a stopped task can be resumed from your commits and your report. Batch commands to keep your turns few.
- Keep temporary files under <scratchpad>/m4p3/t6/, and put the evidence the report cites in /home/user/exosuits/.superpowers/sdd/2026-12-24-m4p3-l-arte-del-pesante/task-6-prove/.
- The repository has a code graph from graphify in graphify-out/, committed: for structural questions about the code use it before grep or raw reads (`graphify def NAME`, `graphify callers NAME`, `graphify outline FILE`, `graphify tests NAME`, `graphify query "..."`; `graphify section "<heading>"` for a document's section), run from your checkout. Do not run `graphify update .` and do not stage, commit or change anything under graphify-out/.
- This task touches only scripts and documents. While you work, a real Minecraft client is being measured on this same machine (4 cores), so: NO Gradle, NO client, NO dedicated server, and `nice -n 19` in front of every command heavier than a grep, one heavy process at a time. The end-of-task commands of the Global Constraints that apply to you are the ones for tasks that do not touch `src/`: check_sources.sh, check_data.sh, check_art.sh, `arm_measure.sh --selftest`, `client_shot.sh --selftest`, `measure_lib.sh --selftest`, with `git diff --stat <BASE> -- src` empty.

## Rules that bind you (besides the brief's Global Constraints)

- One Gradle build, real client or dedicated server at a time on this machine (4 cores, 15 GB). Long commands in the foreground with the longest timeout (600000 ms) and output to a file whose tail you read; past ten minutes, in the background with output to a file, polled. EXO_ACCEPT_EULA=true accepts Minecraft's EULA for the local test server (the owner consented for cloud runs).
- Commits are signed by the environment: never --no-verify, never -c commit.gpgsign=false, never an identity set by hand. Stage files with explicit paths. End the commit message with the attribution lines your environment gives you.
- Code comments and Javadoc in Italian with ASCII apostrophes; identifiers, exceptions, assertion messages and log text in English (but under tools/ the messages of scripts are in Italian, like those already there); comments cite the design ("design exoframe pesante §2.3"), never the plan, a task, a ledger, a review or a ruling.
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

Write your full report, in Italian, to /home/user/exosuits/.superpowers/sdd/2026-12-24-m4p3-l-arte-del-pesante/task-6-report.md, early, and keep it current as you go: what you implemented; what you tested and the results; TDD evidence (RED: command and failing output, and why it was expected; GREEN: command and passing output); the end-of-task commands with their outputs (the JUnit count per variant, the four run_gametests.sh lines, the check scripts); files changed; self-review findings; issues or concerns.

Then reply with ONLY (under 15 lines): Status (DONE | DONE_WITH_CONCERNS | BLOCKED | NEEDS_CONTEXT); commits (short SHA and subject); a one-line test summary; your concerns, if any; the report path. If BLOCKED or NEEDS_CONTEXT, put the specifics in the reply itself.
