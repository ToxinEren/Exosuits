You are implementing Task 11: "La sequenza della fila, m4p3_shots.sh: prima metà (Step 1 fino al primo commit, sul segnaposto)", of the plan docs/superpowers/plans/2026-12-24-m4p3-l-arte-del-pesante.md, for the Minecraft mod "Redstone Exoframes" (four variants: 1.20.1-forge, 1.20.1-fabric, 1.21.1-fabric, 1.21.1-neoforge).

## Task Description

Read your task brief first: /home/user/exosuits/.superpowers/sdd/2026-12-24-m4p3-l-arte-del-pesante/task-11-brief.md
It is your requirements, with the exact values to use verbatim. It opens with the plan header: its Global Constraints bind you, and its section "Nomi, numeri e testi comuni" holds the names, types, numbers, fingerprints and measures your task refers to. Your task is the Task 11 section after the last line of dashes. Read the plan's other tasks only if the brief points you to them.

## Context

- **Two halves.** Step 1 up to its first commit (the script, tried on the grey placeholder) does not wait for the real art and comes first; the rest comes after the art is in the game. **This dispatch is the FIRST half**: Step 1 up to and including its first commit, on the placeholder; Steps 2 to 5, and the run "con la grafica nel gioco", are a later dispatch. On the placeholder `fronte` and `luci-retro` must pass, while `retro`, `luci-fronte` and `occhi` fall for the reasons the brief and RP §6.4 give (the placeholder has only the back cell lit, so in the last two there is no expected pixel): look at the shots and check that those are the reasons.
- Where this fits: this task adds the sequence that compares the real client with the reference computed from the art's files (tools/client/suit_reference.py, an earlier task of this part): four heavies in a row, from the front and from behind, by day and in the dark. It is the check that says "the game draws what the files say", on rotated cubes, worn pieces, lamps on and off.
- Read before you start: design §14.6 and §14.9; RP (prove.md) §2 whole: the scene, the steps in bash, the checks with what they refuse, the recipe. The steps of RP §2.3 were tried only on paper: run them first with EXO_SHOT_STEPS_ONLY=true and look at every shot before you write a check.
- Model for the script: tools/client/m4p2_shots.sh, the most recent sequence, with tools/client/measure_lib.sh (how a sequence asks for its shots, reads the log, runs its checks, how M4P2_SOLO_CONTROLLI works). Same structure, same header with the same headings, same messages in Italian. The command line of suit_reference.py is in the brief's common section and in its --help: use it as it is, and if something is missing say so in the report instead of writing a second reference inside the script.
- The pixels of the row that differ and why: slanted edges, at most a few pixels spread along them. A group of pixels, or a difference inside a face, is a fault of the drawing or of the reference: look for it. Do not raise REF_MAX to make a check pass; the brief says when it may go up, and only in this sequence: m4p1_shots.sh keeps 20, because today's frame has no rotated cube.
- An empty reference gives `pixel=0 sbagliati=0` and exit 0: that is why `fronte` and `retro` also want at least half of the row's pixels, and the measures of the lights at least one expected pixel. Without those minimums a sequence that draws nothing would say OK.
- suit_reference.py, only if you open it for this task: a UV beyond the atlas gives a Python traceback, a negative one wraps silently. The remedy is a `Failure` for a UV outside 0..width and 0..height, with its case in the self-test. If you do not open the script, leave it and say so.
- The red in the client (Step 4) needs a build with broken art. Write the broken files in your temporary folder with a small throwaway script, copy them over the three resources, build, run, then put the right files back with `git checkout -- <the three files>` and check `git status --short` before you run the checks alone.
- Real client runs of this half on 1.21.1-neoforge only. Another implementer is finishing real runs on this machine (another clone, the same rule): one at a time, only when no other client, server or Gradle build is running (`pgrep -af 'exo.shot.tag|GradleWrapperMain|gradle-wrapper'`; never stop a process you did not start). Shots in <scratchpad>/m4p3/corse/task11/<variant>/m4p3/.
- The README of the client tools: one row in the table of sequences, one in the table of checks, the time, "Cosa non copre". Present tense, no history.
- What changed in tools/client since the study was written, and is in your checkout: `client_shot.sh` stops with exit 1 when the server is gone before a step or a shot, or when the world cannot be saved after the three final shots, and it clears the old `latest.log` files at the start; a command that the game refuses stops the run, and so does a command that finds nothing to do (`fill` that changes nothing, `execute if` that finds nothing): the header of `client_shot.sh` and the README say which. `suit_reference.py` has its own section in tools/client/README.md and `--selftest`; `m4p1_shots.sh` already asks for numpy before starting the game: do it the same way.
- Two other branches are changing tools/client/README.md in these same hours (the third-person camera, and later the art): add your rows and your section, and do not reflow, renumber or move what is there.
- The end-of-task commands are those for tasks that do not touch `src/` (no Gradle build of yours but the one the sequence itself makes), plus `python3 -I tools/client/suit_reference.py --selftest`.
- The spec behind the plan is docs/superpowers/specs/2026-12-11-exoframe-pesante-design.md, §14 "Le decisioni della 4p-3". Where §14 and an earlier section disagree, §14 holds. The studies the brief cites are in docs/superpowers/specs/ricognizioni/2026-12-24-m4p3/ of your checkout: RG is generatore.md, RV controlli.md, RS strumenti.md, RJ codice.md, RP prove.md, RC camera.md.
- Your checkout: <scratchpad>/m4p3/fila, branch m4p3-fila, BASE a06f0135b2b972259d1649b5bb45e26b449fd629. Work on that branch in that checkout; commit, but do not push (the coordinator pushes). Never amend: fix a commit with a new one. If the shell's folder moves, use absolute paths.
- /home/user/exosuits is the checkout of the coordinator: never change anything there, except your report and your evidence folder under .superpowers/sdd/2026-12-24-m4p3-l-arte-del-pesante/.
- Counts, per variant: before this task 502 JUnit and 316 game tests; after it 502 JUnit and 316 game tests (nothing under src/ changes).
- Commit at clean points if the task is long, and keep your report file current as you go, so that a stopped task can be resumed from your commits and your report. Batch commands to keep your turns few.
- Keep temporary files under <scratchpad>/m4p3/t11/, and put the evidence the report cites in /home/user/exosuits/.superpowers/sdd/2026-12-24-m4p3-l-arte-del-pesante/task-11-prove/.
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

Write your full report, in Italian, to /home/user/exosuits/.superpowers/sdd/2026-12-24-m4p3-l-arte-del-pesante/task-11-report.md, early, and keep it current as you go: what you implemented; what you tested and the results; TDD evidence (RED: command and failing output, and why it was expected; GREEN: command and passing output); the end-of-task commands with their outputs (the JUnit count per variant, the four run_gametests.sh lines, the check scripts); files changed; self-review findings; issues or concerns.

Then reply with ONLY (under 15 lines): Status (DONE | DONE_WITH_CONCERNS | BLOCKED | NEEDS_CONTEXT); commits (short SHA and subject); a one-line test summary; your concerns, if any; the report path. If BLOCKED or NEEDS_CONTEXT, put the specifics in the reply itself.
