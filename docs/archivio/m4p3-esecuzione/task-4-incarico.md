You are implementing Task 4: "I controlli della forma e della pittura, con le prove negative", of the plan docs/superpowers/plans/2026-12-24-m4p3-l-arte-del-pesante.md, for the Minecraft mod "Redstone Exoframes" (four variants: 1.20.1-forge, 1.20.1-fabric, 1.21.1-fabric, 1.21.1-neoforge).

## Task Description

Read your task brief first: /home/user/exosuits/.superpowers/sdd/2026-12-24-m4p3-l-arte-del-pesante/task-4-brief.md
It is your requirements, with the exact values to use verbatim. It opens with the plan header: its Global Constraints bind you, and its section "Nomi, numeri e testi comuni" holds the names, types, numbers, fingerprints and measures your task refers to. Your task is the Task 4 section after the last line of dashes. Read the plan's other tasks only if the brief points you to them.

## Context

- Where this fits: the generator of the heavy frame's art (tools/art/heavy.py, heavy_design/) now writes the approved art. The package it came from had its own checks, tied to its own design; this task writes the ones the mod needs, inside the generator, and eleven negative tests that prove each check can fail. After it, a wrong shape stops the generator before any file is written.
- **First, three leftovers of the generator's review**, in one commit of their own before the tests ("tools: ..." with a message that says what changed), fingerprints unchanged, because the checks you write lean on them:
  1. `heavy_design/__init__.py` re-exports the function `paint` over the submodule of the same name, so `import heavy_design.paint` gives the function: stop re-exporting it, import it from the module in heavy.py, and correct the docstring that explains the trap. `build` stays in the package.
  2. the number of worn states is written in three places with nothing that ties them (`STATES` in export.py, the keys of `LEVELS` in wear.py, the bands of atlas.py): one constant, in atlas.py, that the others use, so that your check of the bands and of the wear reads it too.
  3. three details (`knee`, `louver` and `sensor` in details.py; each detail word is now the name of the function that paints it) fail with an `IndexError` on a face one texel high or wide, so heavy.py ends with a traceback instead of a `FAIL:` line: a `ValueError` that says which detail, on which cube and how large the face is. No face of the model is that small today: show the red with a planted cube, and give the refusal its case next to those of test 31.
- The exact rules and the counts next to each negative test come from RV (controlli.md) §2.2-§2.6, measured there on the package's model with prototypes; read it in full, together with design §14.6. The prototypes are in <scratchpad>/m4p3/controlli/ : you may read them to understand a rule or to compare a count, but the code in the repository is written fresh, and nothing from the package's own checking scripts is copied.
- Two places of the brief name a cube by its package name (`pettorale bombatura`, `cilindro schiena`). The cube names in the tests are the English ones of the previous task: the full table, old and new, is in /home/user/exosuits/.superpowers/sdd/2026-12-24-m4p3-l-arte-del-pesante/task-3-report.md. RV names the cubes in Italian: translate with that table.
- A count that does not come out as in the table is a fact to understand, not a number to adjust: first check that your defect is the one described (which cube, which direction, which amount), then the rule. If it still differs, say so in the report with both numbers and what you found, and pin the test to the value you can explain.
- The mirrored cubes: Model.cubes holds the drawn cubes and their mirrored copies; RV says for each rule on which set it runs. The two counts of test 37 for the knob and the back disc are for one side only: move the named cube, not its mirrored twin.
- Three traps measured after the first draft of the study: the head of the suit touches the pilot only when it tilts DOWN (up or sideways, from 0 to 90 degrees, never), so a check or a test with the wrong sign passes always: the 25-degree red is what tells you the sign is right; the three overlap detectors of the package together report some pairs twice, so overlaps() keeps one line per pair of faces: it already does, and test 35 holds it there; paint.check_wear cannot be called on this model (its boxes have other fields): write the same rule on the heavy's regions, 192 rows per state.
- Tests work on the geometry only: painting costs seconds. The wear test (39) paints a fake 1024x1024 array, one grey per state: the heavy's atlas in the repository is still the placeholder's, with other rectangles, and gives 11 problems before any defect. Imports stay inside each test, as the other tests of selftest.py do. The whole selftest may grow by about 15 seconds of CPU at most: one rule per case, on the cubes it needs (measured: about 9 s for the 49 cases of the table).
- heavy.py must never write a file when a check fails: order is build (which already culls and packs), check, paint, check_paint, write. The fingerprints of gate step 6 must not move.
- upper.py already has a WINDOW and a COCKPIT, the holes cut in the plating: the window is the same opening but reaches z -4.75. The two named openings of test 36 are the thin plugs of the brief: say in one line, next to them, how they differ from those.
- SUIT_SCALE = 3.0 and PILOT_LIFT_PX = 36.0 stand each alone on its line, because a Java test will read them with a regular expression.
- One line of tools/art/README.md to straighten while you are in that file, from the review of the previous task: line 30, "temporanea e confronta: le tre impronte di heavy.py e "OK art"", reads as if the fingerprints and `OK art` were the things compared. For instance: "... e confronta; stampa le tre impronte di heavy.py e "OK art"".
- `bash tools/check_art.sh` runs the selftest and, since the previous task, also `heavy.py` with the three fingerprints of gate step 6: it takes a little more than a minute on this busy machine. `heavy.py` alone takes about 5 seconds of CPU.
- The spec behind the plan is docs/superpowers/specs/2026-12-11-exoframe-pesante-design.md, §14 "Le decisioni della 4p-3". Where §14 and an earlier section disagree, §14 holds. The studies the brief cites are in docs/superpowers/specs/ricognizioni/2026-12-24-m4p3/ of your checkout: RG is generatore.md, RV controlli.md, RS strumenti.md, RJ codice.md, RP prove.md, RC camera.md.
- Your checkout: <scratchpad>/m4p3/controlli-t4, branch m4p3-controlli, BASE 5c092f6389a627bd92ac903854a60ed2c7a86aab. Work on that branch in that checkout; commit, but do not push (the coordinator pushes). Never amend: fix a commit with a new one. If the shell's folder moves, use absolute paths.
- /home/user/exosuits is the checkout of the coordinator: never change anything there, except your report and your evidence folder under .superpowers/sdd/2026-12-24-m4p3-l-arte-del-pesante/.
- Counts, per variant: before this task 505 JUnit and 316 game tests; after it the same (nothing under src/ changes).
- Commit at clean points if the task is long, and keep your report file current as you go, so that a stopped task can be resumed from your commits and your report. Batch commands to keep your turns few.
- Keep temporary files under <scratchpad>/m4p3/t4/, and put the evidence the report cites in /home/user/exosuits/.superpowers/sdd/2026-12-24-m4p3-l-arte-del-pesante/task-4-prove/.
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

Write your full report, in Italian, to /home/user/exosuits/.superpowers/sdd/2026-12-24-m4p3-l-arte-del-pesante/task-4-report.md, early, and keep it current as you go: what you implemented; what you tested and the results; TDD evidence (RED: command and failing output, and why it was expected; GREEN: command and passing output); the end-of-task commands with their outputs (the JUnit count per variant, the four run_gametests.sh lines, the check scripts); files changed; self-review findings; issues or concerns.

Then reply with ONLY (under 15 lines): Status (DONE | DONE_WITH_CONCERNS | BLOCKED | NEEDS_CONTEXT); commits (short SHA and subject); a one-line test summary; your concerns, if any; the report path. If BLOCKED or NEEDS_CONTEXT, put the specifics in the reply itself.
