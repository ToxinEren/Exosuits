You are implementing Task 8: "Le misure della grafica nelle due sequenze", of the plan docs/superpowers/plans/2026-12-24-m4p3-l-arte-del-pesante.md, for the Minecraft mod "Redstone Exoframes" (four variants: 1.20.1-forge, 1.20.1-fabric, 1.21.1-fabric, 1.21.1-neoforge).

## Task Description

Read your task brief first: /home/user/exosuits/.superpowers/sdd/2026-12-24-m4p3-l-arte-del-pesante/task-8-brief.md
It is your requirements, with the exact values to use verbatim. It opens with the plan header: its Global Constraints bind you, and its section "Nomi, numeri e testi comuni" holds the names, types, numbers, fingerprints and measures your task refers to. Your task is the Task 8 section after the last line of dashes. Read the plan's other tasks only if the brief points you to them.

## Context

- Where this fits: the previous task put the heavy's real art in the game, and some tasks before it the third-person camera of the heavy moved from 4 to 6 blocks. Six checks of tools/client/m4p1_shots.sh fall, as foreseen (five if `cella` passes by a hair), because their constants were measured on the grey placeholder and with the old camera. This task measures them again on the real art, in m4p1_shots.sh and m4p2_shots.sh, with the texts around them. Nothing in src/, no new client run.
- The shots to measure: <scratchpad>/m4p3/corse/task7/m4p1/1.21.1-neoforge/ and <scratchpad>/m4p3/corse/task7/m4p2/1.21.1-neoforge/, read-only: a review reads them too. Copy a folder before running M4P1_SOLO_CONTROLLI=1 or M4P2_SOLO_CONTROLLI=1 on it: those modes write in the folder they check. The shots with the placeholder, for the red, are in <scratchpad>/m4p2/t9/corse-3/1.21.1-neoforge/m4p1 and .../m4p2, read-only: copy them too.
- Read RP (prove.md) §1 whole, RS §5.5 and design §14.9. The rule for every threshold is in the brief's Global Constraints (half of the value measured on 1.21.1-neoforge, rounded down to ten, written with the measured value next to it).
- The constants that the camera moves (WORN_RECT, WORN_RATIO_*, WINDOW_RECT, PILOT_MIN) are yours too, with the texts around them (the header of m4p1_shots.sh, the entry `indossato`, the comments next to the constants, the README): RC (camera.md) §5.4 has their table; the last column (6 blocks, real art) is what to expect. TORSO_RECT follows from WINDOW_RECT.
- The checks alone on the old shots, with your new constants: in m4p1 `sagoma`, `criteri`, `mancino`, `indossato`, `telecamera` and `visuale` fall; `finestra` and `cella` pass, because they look only inside a rectangle; in m4p2 all six pass. This is what the last plan reading measured: a different list is a fact to explain, six OK in m4p2 is not a fault.
- The entry of `oggi` (header of m4p1_shots.sh, the same row of the README, "Cosa non copre") says that it refuses a change in the common drawing. It is too wide: it looks at one view, from the front, by day, state 0, so it does not see a light pass that is missing nor the back of the frame. Say so in those places.
- `SAME_FACTOR` stays 20: the brief says how to rewrite its comment. The grep of Step 4 looks at the Python files too: the comment next to `RED` in the self-test of suit_reference.py still speaks of the placeholder.
- A measured number far from the computed one (more than two rows or columns, more than 5 % of a count) is a fact to explain before you write it.
- The texts: say what the check sees now and why the number is what it is, in the present tense, without telling the story of the placeholder; the measured values of the placeholder go away with it.
- One more sentence of the camera at 4 blocks, found by the review of the camera task: the step of the fist, in the header of m4p1_shots.sh (:73-74, "con 15 i pugni del pesante starebbero sul bordo in basso dello scatto") and in tools/client/README.md (:244, the same words). At 6 blocks, with pitch 15, a point 1.2 blocks above the ground falls about 25 degrees below the centre, inside the shot (half the field is 35) [the reviewer's sum, not tried]. Give it the form used for the twin sentence on the pitch 36: the 35 is from when the camera stood at 4 blocks. No reflowing.
- The pilot in the window, measured with the placeholder and the camera at 6 blocks: 3406 pixels (1.21.1-neoforge) and 3360 (1.20.1-forge) inside 64x82+448+296, in 58x75+451+298, where the study computed about 3670. With the real art the bars and the walls of the window change the number again: what counts is what you measure, but a gap of more than 5 % from the study is a fact to explain, so look at where the missing pixels are.
- What the previous task already measured on those shots, in /home/user/exosuits/.superpowers/sdd/2026-12-24-m4p3-l-arte-del-pesante/task-7-report.md, sections 3 and 4 (measure again, do not copy): `sagoma` 152x224+404+123, 20456 pixels; `indossato` rows 234 and 459, ratio 0.98 (203x226+378+234: the arms swing, only the two rows count); `cella` 588 in 50x20+455+229 in the dark, 666 in 234x78+363+229 by day (78 copper pixels); `finestra` 2440 in 58x65+451+308 inside 66x73+447+304; `criteri` 231x170+670+370, coverage 4.61 %; `mancino` mirrored, 100 %; `mappa` 8469 left, 10429 right; `anteprima` 14146, 15905, 8009, 13120 at 0, 21, 90, 180 degrees, 12007 between 0 and 180; `bordi` 147x217+614+77. With the rule of the half, three thresholds move from the plan's computed ones: `PREVIEW_MIN` 4000, `ROT_MIN` 6000, `MAP_MIN_HALF` 4230. The measured value wins over the plan's.
- Where the placeholder is still named, besides the lines of the brief (from the same report, section 8.4): m4p1_shots.sh:7, 191, 195, 216, 322, 376, 439, 449, 451; suit_reference.py:478; README.md:245-256, 270, 299, 352. m4p3_shots.sh:56 and :118 and the README's rows about m4p3_shots.sh are NOT yours: another implementer is rewriting them right now, in another clone, together with that script. In the README touch only the rows of m4p1 and m4p2 and the general sentences the brief names, without reflowing: the two diffs will be merged by hand.
- Another implementer is using the real client in the meantime: run nothing heavy (no Gradle, no client, no server), and put `nice -n 19` in front of the checks.
- The next task that opens m4p1_shots.sh adds two shots' worth of steps and a nineteenth check: leave the structure as it is.
- The spec behind the plan is docs/superpowers/specs/2026-12-11-exoframe-pesante-design.md, §14 "Le decisioni della 4p-3". Where §14 and an earlier section disagree, §14 holds. The studies the brief cites are in docs/superpowers/specs/ricognizioni/2026-12-24-m4p3/ of your checkout: RG is generatore.md, RV controlli.md, RS strumenti.md, RJ codice.md, RP prove.md, RC camera.md.
- Your checkout: <scratchpad>/m4p3/misure, branch m4p3-misure, BASE cb09c2cefeaf8fb9f852391f73ec88711bc5000d. Work on that branch in that checkout; commit, but do not push (the coordinator pushes). Never amend: fix a commit with a new one. If the shell's folder moves, use absolute paths.
- /home/user/exosuits is the checkout of the coordinator: never change anything there, except your report and your evidence folder under .superpowers/sdd/2026-12-24-m4p3-l-arte-del-pesante/.
- Counts, per variant: before this task 514 JUnit and 316 game tests; after it 514 JUnit and 316 game tests.
- Commit at clean points if the task is long, and keep your report file current as you go, so that a stopped task can be resumed from your commits and your report. Batch commands to keep your turns few.
- Keep temporary files under <scratchpad>/m4p3/t8/, and put the evidence the report cites in /home/user/exosuits/.superpowers/sdd/2026-12-24-m4p3-l-arte-del-pesante/task-8-prove/.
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

Write your full report, in Italian, to /home/user/exosuits/.superpowers/sdd/2026-12-24-m4p3-l-arte-del-pesante/task-8-report.md, early, and keep it current as you go: what you implemented; what you tested and the results; TDD evidence (RED: command and failing output, and why it was expected; GREEN: command and passing output); the end-of-task commands with their outputs (the JUnit count per variant, the four run_gametests.sh lines, the check scripts); files changed; self-review findings; issues or concerns.

Then reply with ONLY (under 15 lines): Status (DONE | DONE_WITH_CONCERNS | BLOCKED | NEEDS_CONTEXT); commits (short SHA and subject); a one-line test summary; your concerns, if any; the report path. If BLOCKED or NEEDS_CONTEXT, put the specifics in the reply itself.
