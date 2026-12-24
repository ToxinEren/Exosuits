You are implementing Task 8: "m4p2_shots.sh", of the plan docs/superpowers/plans/2026-12-24-m4p2-fabbricarlo-e-la-stazione.md, for the Minecraft mod "Redstone Exoframes" (four variants: 1.20.1-forge, 1.20.1-fabric, 1.21.1-fabric, 1.21.1-neoforge).

## Task Description

Read your task brief first: /home/user/exosuits/.superpowers/sdd/2026-12-24-m4p2-fabbricarlo-e-la-stazione/task-8-brief.md
It is your requirements, with the exact values to use verbatim. It opens with the plan header: its Global Constraints bind you, and its section "Nomi, numeri e testi comuni" holds the names, types, numbers, texts, steps and measures your task refers to. Your task is the Task 8 section after the last line of dashes. Read the plan's other tasks only if the brief points you to them.

## Context

- This is a tools-only task of piece 4p-2 of the heavy exoframe ("il pesante"): the real-client sequence of the piece, on the common skeleton that the task before you moved into `tools/client/measure_lib.sh`. It proves what no game test sees, because they call the click without its reach and draw nothing: the preview at 22 pixels per block, the icon, the lights of the heavy off and on, placing on the station while crouched, taking a placed heavy apart from the ground.
- The throwaway gate script and the shots of Task 1 (with `anteprima-0-a-32.png`, the preview at 32) are in task-1-prove/ next to this file; its report has the measures of the four variants.
- From Task 1's report: `bordi`, as the plan writes it, compares each angle with `anteprima-0`, so an unpainted part of the suit that touched the border at **every** angle, 0 included, would not be seen. Task 1 closed the hole by comparing every angle with a shot of the bare background too. In the sequence do the same with a shot of the open station's preview area without a suit (for example the station opened with no frame on it, if the preview box's background is the same there; check that it is, and say so), or with the fixed background colours of the four strips. The check must be able to fail for that case: prove it on a spoiled copy.
- `PREVIEW_MIN` is half of the smallest of the four angles (6835 at 90 degrees, so 3410), because the threshold holds for all four.
- **Two rulings from the shots of Task 6a.** The unlit lamps stay a dark redraw (0x383838) by day too, so `luci-giorno` is done. In `luci-giorno` and `luci-buio` measure `differenza` between the unlit and the lit twin in the heavy's area, `400x400+280+100`, not in the whole scene: for about 20 s after the dark box is removed the game's vignette keeps the corners darker, and the whole scene gave 24561 different pixels, against exactly 600, all in the cell (`50x12+455+229`), inside that area. `luci` in `CELL_RECT` is not touched by the vignette.
- From Task 7, which made the skeleton you build on: the functions of `tools/client/measure_lib.sh` are `known_variant`, `fresh`, `run_shots`, `logs_read`, `want_shots`, `run_checks`, `finish`, with the lists `problems`, `missing` and `failed`, and the helpers `close`, `rect_of`, `near`, `judge`; its header says how a sequence uses them, and the six sequences are the examples (`m4p1_shots.sh` is the nearest to yours). `CRITERIA` and `SAME` are written when the file is loaded and want the thresholds they quote already set: a sequence that changes them sets them before `source`. `CLIENT_SHOT` is only for the selftest.
- Good folders of 1.21.1-neoforge made with the scripts of today: `m4a` in <scratchpad>/m4p2/t7/nuove/m4a and `m4p1` in <scratchpad>/m4p2/t7/nuove/m4p1 (for the spoiled copies of step 4: `stazione-aperta` and `scelta-torso` of `m4a_shots.sh`). Work on copies, never inside them.
- From Task 4's report: the reach from the ground (4.27 blocks for a crouched player in survival) has been proven by no test: your step with the three bands and the helmet, read in the inventory on the server, is its only proof.
- **A small fix first, in a commit of its own** (a leftover of Task 7, whose file is `tools/client/measure_lib.sh`): a `CLIENT_SHOT` left in the environment replaces `client_shot.sh` in the real sequences too, without a word, while the sequences drop the inherited `EXO_SHOT_*` on purpose. Drop the inherited `CLIENT_SHOT` when the file is loaded, and let its selftest set it after the `source`; the selftest gets a case that is red without the fix. Correct the header and the README line that speak of it if they need it. Message: `tools: una CLIENT_SHOT ereditata non cambia piu' il client delle sequenze`.
- The spec behind the plan is docs/superpowers/specs/2026-12-11-exoframe-pesante-design.md, §12 "Le decisioni della 4p-2" and §6.2 (with its block "Prove che con il difetto devono essere rosse"). Where §12 and an earlier section disagree, §12 holds. The reconnaissance docs/superpowers/specs/ricognizioni/2026-12-24-m4p2.md has the map of the code with file and line.
- Repository: /home/user/exosuits, branch m4p2-banco, BASE 9334e0c91a1f51c8d4ab55c78b1b94652573fb3e. Work on that branch in that checkout; commit, but do not push (the coordinator pushes). Never amend: fix a commit with a new one.
- Counts, per variant: before this task 497 JUnit and 312 game tests; after it 497 JUnit and 312 game tests.
- Commit at clean points if the task is long, and keep your report file current as you go, so that a stopped task can be resumed from your commits and your report. Batch commands to keep your turns few.
- Real client and dedicated server: xdotool, glxinfo and the Mesa drivers are installed. For a run longer than about ten minutes, start it in the background with its output to a file and wait with `timeout 590 tail --pid=<PID> -f /dev/null`, repeated; never end your turn while a run is going. Stop only processes you started. Keep run folders under <scratchpad>/m4p2/t8/, and put the evidence the report cites (verdict lines, measures, the shots a later task or the coordinator needs) in /home/user/exosuits/.superpowers/sdd/2026-12-24-m4p2-fabbricarlo-e-la-stazione/task-8-prove/.
- The repository has a code graph from graphify in graphify-out/, committed: for structural questions about the code use it before grep or raw reads (`graphify def NAME`, `graphify callers NAME`, `graphify outline FILE`, `graphify tests NAME`, `graphify query "..."`; `graphify section "<heading>"` for a document's section). Do not run `graphify update .` and do not stage, commit or change anything under graphify-out/: the coordinator refreshes the graph after each task. The graph reflects HEAD before your changes.

## Rules that bind you (besides the brief's Global Constraints)

- One Gradle build, real client or dedicated server at a time on this machine (4 cores, 15 GB). Long commands in the foreground with the longest timeout (600000 ms) and output to a file whose tail you read; past ten minutes, in the background with output to a file, polled. EXO_ACCEPT_EULA=true accepts Minecraft's EULA for the local test server (the owner consented for cloud runs).
- Commits are signed by the environment: never --no-verify, never -c commit.gpgsign=false, never an identity set by hand. Stage files with explicit paths. End the commit message with the attribution lines your environment gives you.
- Code comments and Javadoc in Italian with ASCII apostrophes; identifiers, exceptions, assertion messages and log text in English; comments cite the design ("design exoframe pesante §2.3"), never the plan, a task, a ledger, a review or a ruling.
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

Write your full report, in Italian, to /home/user/exosuits/.superpowers/sdd/2026-12-24-m4p2-fabbricarlo-e-la-stazione/task-8-report.md, early, and keep it current as you go: what you implemented; what you tested and the results; TDD evidence (RED: command and failing output, and why it was expected; GREEN: command and passing output); the end-of-task commands with their outputs (the JUnit count per variant, the four run_gametests.sh lines, the check scripts); files changed; self-review findings; issues or concerns.

Then reply with ONLY (under 15 lines): Status (DONE | DONE_WITH_CONCERNS | BLOCKED | NEEDS_CONTEXT); commits (short SHA and subject); a one-line test summary; your concerns, if any; the report path. If BLOCKED or NEEDS_CONTEXT, put the specifics in the reply itself.
