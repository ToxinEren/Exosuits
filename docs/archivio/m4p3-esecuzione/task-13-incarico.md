You are implementing Task 13: "Checklist, documenti, design", of the plan docs/superpowers/plans/2026-12-24-m4p3-l-arte-del-pesante.md, for the Minecraft mod "Redstone Exoframes" (four variants: 1.20.1-forge, 1.20.1-fabric, 1.21.1-fabric, 1.21.1-neoforge).

## Task Description

Read your task brief first: /home/user/exosuits/.superpowers/sdd/2026-12-24-m4p3-l-arte-del-pesante/task-13-brief.md
It is your requirements, with the exact values to use verbatim. It opens with the plan header: its Global Constraints bind you, and its section "Nomi, numeri e testi comuni" holds the names, types, numbers, fingerprints and measures your task refers to. Your task is the Task 13 section after the last line of dashes. Read the plan's other tasks only if the brief points you to them.

## Context

- Where this fits: this task writes what the owner needs to try the heavy's art on their PC, and puts the documents in agreement with what the game does. Nothing in src/ or tools/ changes, except a sentence that is wrong.
- **It starts before the last tasks are finished**, in a clone of its own, to save time. In your checkout: the art in the game, the camera at 6 blocks, the crouched pilot, `suit_reference.py`, `m4p3_shots.sh`, the thresholds of m4p1 and m4p2. Being written by others right now, and to be described as done: (a) the check `accovacciato` with its shots in run A of `m4p1_shots.sh` (Task 10 of the plan: 19 checks, 33 shots); (b) the reach of buckets, boats, lily pads, bottles and the brush inside the heavy on 1.20.1 (Task 14, design §14.15); (c) after them, one wave of small corrections, then the final runs on the four variants with the reference shots (Task 12 of the plan has their names and folders). For every number that only the final runs give (times, wrong pixels per variant, weight of the jars, number of runs) write the value measured so far, taken from the reports named below, and list it in your report in a table "Da ricontrollare dopo le corse finali": file, line, sentence, the source to look at. You will be resumed with the final numbers.
- The reports with the values measured so far are in /home/user/exosuits/.superpowers/sdd/2026-12-24-m4p3-l-arte-del-pesante/: task-7-report.md (the art in the game), task-8-report.md (the thresholds, on 1.21.1-neoforge), task-9-report.md (the camera), task-10-report.md (the crouched pilot, first half), task-11-report.md and task-11b-report.md (the row: 15 and 23 wrong pixels on 1.21.1-neoforge, 16 and 24 on 1.20.1-forge, `REF_MAX` 30 there and 20 in m4p1).
- Files that others are changing at the same time: `docs/compat.md` and `docs/test-in-gioco/m4p1-pesante-dentro-e-fuori.md` (:49 and step 24, by the reach task), `tools/client/README.md` and `tools/README.md` (by both). In `docs/compat.md` touch only what concerns the art, the camera and the pilot; in the m4p1 checklist only the note at its head; leave the two READMEs under `tools/` alone, and report what you find wrong in them. The coordinator merges by hand.
- The reach of buckets and the like has its trial in step 24 of the m4p1 checklist, written by the reach task: your checklist does not repeat it, it points there in one line, since it enters with this part.
- The points of view of the checklist that no sequence shows (the brief lists them) are tried in the real client first, with a throwaway sequence: a view computed on paper has been wrong before. Say in the report, step by step, what makes each expectation true.
- Readers: the owner and the assistant on their PC, who have the jars from the CI and no access to this machine. Every step says what to do, what must be seen, and where to look if it does not. Simple Italian, short sentences, the exact commands. Model: docs/test-in-gioco/m4p2-pesante-banco-e-stazione.md, the most recent checklist, with its headings.
- Sources: RP (prove.md) §4 whole and §10; design §14 whole; for the list of sentences to correct, RG (generatore.md) §12, RV (controlli.md) §8, RS (strumenti.md) §9, RJ (codice.md) §7, RP §10, RC (camera.md) §7. Check every sentence against the file as it is now: some have been corrected since, and the line numbers have moved, so look for them by their words. The studies in docs/superpowers/specs/ricognizioni/2026-12-24-m4p3/ stay as they are: they say what was true on their day.
- Numbers in the texts: only measured ones (see the second point) or those of the generator; a computed number says that it is computed.
- Four sentences of the heavy design to correct besides those lists: the eyes are 116 pixels from the front and 8 at 45 degrees; the cell from behind is 586 pixels in 50x20; crouched, before the remedy, the pilot's head came out of the neck, not "two strips"; the off colour that still counts as lit is 0x37 for the cell, 0x34 for the eyes and 0x39 for the lamps on a face turned up, 0x46 on a vertical one. The measured values of the final runs win over these.
- The data pack of the twenty frames is tried in the real client, on one variant per game version, before the checklist speaks of it. A function needs a player to place a frame (`exoframe debug place` refuses the console), so the trial goes through the client harness (tools/client/client_shot.sh starts a server and a client). The harness deletes the test world at every start: copy the pack into the world of the running server (after the line "server pronto", during an `@attendi` at the head of the steps), as the brief says, then `reload`, which finds new packs too and ends before it answers. On 1.21.1 a function that does not end with `return 1` gives no result, and the harness stops with "comando rifiutato" even when the frames are there. Three implementers share the machine, and only one heavy job (a Gradle build, a real client, a server) may run at a time: start each heavy command, in the background, through `bash /home/user/exosuits/.superpowers/sdd/2026-12-24-m4p3-l-arte-del-pesante/modelli/posto.sh <command> [arguments…]`, which waits for its turn (it can be many minutes: go on writing meanwhile), runs the command and returns its exit code. Prepare the throwaway sequence so that one run shows as many steps as possible. Never stop a process you did not start.
- Root README.md:43 lists the client tools: besides the new sequence and the nineteen checks of m4p1_shots.sh with its measured time, it must name suit_reference.py, and numpy among the needs of the two sequences that use it. Step 14 of RP §4.1 had its two views swapped until today: the sword is seen with the head at `270 -20`, the pickaxe at `90 -20`.
- For the owner to know, and to be said plainly in the checklist: from the ground the red eyes hardly ever show: nothing up to 5 blocks, ten pixels at most farther away, and twenty when the wearer looks down (20 degrees is the maximum); they show from the height of another heavy, from the front; at 6 blocks the heavy is as tall on the screen as today's frame at 4, and covers about half the area; next to today's frame, with the same colours, the heavy looks slightly darker (57 against 61 of mean brightness out of 255, measured on two shots of m4p1; the study codice.md §5 says 30 % lighter, and it is wrong: it averages the whole atlas).
- Sentences about the third-person camera that the game no longer makes true, found while the camera task was done: docs/test-in-gioco/m4p1-pesante-dentro-e-fuori.md:54 and :322, docs/test-in-gioco/m4p2-pesante-banco-e-stazione.md:30 (look for "4 blocchi" and "terza persona"). They belong to the notes at the head of those two checklists: the steps are not renumbered.
- One case no shot covers, to put in the step of the checklist about wear and lights: a **broken** helmet with a **charged** cell. By calculation only the four outer pieces of the eyes light up (74 pixels against 130 at 5 blocks), the red being dimmer than on a whole helmet: it is the approved art, not a defect. In the row of `m4p3_shots.sh` the broken heavy has an empty cell.
- The spec behind the plan is docs/superpowers/specs/2026-12-11-exoframe-pesante-design.md, §14 "Le decisioni della 4p-3". Where §14 and an earlier section disagree, §14 holds. The studies the brief cites are in docs/superpowers/specs/ricognizioni/2026-12-24-m4p3/ of your checkout: RG is generatore.md, RV controlli.md, RS strumenti.md, RJ codice.md, RP prove.md, RC camera.md.
- Your checkout: <scratchpad>/m4p3/carte, branch m4p3-carte, BASE cb60010186ec35de3c6dd24a24b318bb99f078d3. Work on that branch in that checkout; commit, but do not push (the coordinator pushes). Never amend: fix a commit with a new one. If the shell's folder moves, use absolute paths.
- /home/user/exosuits is the checkout of the coordinator: never change anything there, except your report and your evidence folder under .superpowers/sdd/2026-12-24-m4p3-l-arte-del-pesante/.
- Counts, per variant: before this task 514 JUnit and 316 game tests in this checkout; after it the same: this task does not touch tests (516 and 318 once the reach task lands: use these two in the texts).
- Commit at clean points if the task is long, and keep your report file current as you go, so that a stopped task can be resumed from your commits and your report. Batch commands to keep your turns few.
- Keep temporary files under <scratchpad>/m4p3/t13/, and put the evidence the report cites in /home/user/exosuits/.superpowers/sdd/2026-12-24-m4p3-l-arte-del-pesante/task-13-prove/.
- The repository has a code graph from graphify in graphify-out/, committed: for structural questions about the code use it before grep or raw reads (`graphify def NAME`, `graphify callers NAME`, `graphify outline FILE`, `graphify tests NAME`, `graphify query "..."`; `graphify section "<heading>"` for a document's section), run from your checkout. Do not run `graphify update .` and do not stage, commit or change anything under graphify-out/.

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

Write your full report, in Italian, to /home/user/exosuits/.superpowers/sdd/2026-12-24-m4p3-l-arte-del-pesante/task-13-report.md, early, and keep it current as you go: what you implemented; what you tested and the results; TDD evidence (RED: command and failing output, and why it was expected; GREEN: command and passing output); the end-of-task commands with their outputs (the JUnit count per variant, the four run_gametests.sh lines, the check scripts); files changed; self-review findings; issues or concerns.

Then reply with ONLY (under 15 lines): Status (DONE | DONE_WITH_CONCERNS | BLOCKED | NEEDS_CONTEXT); commits (short SHA and subject); a one-line test summary; your concerns, if any; the report path. If BLOCKED or NEEDS_CONTEXT, put the specifics in the reply itself.
