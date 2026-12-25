You are implementing Task 1: "Gli strumenti prima della tavolozza (il cancello)", of the plan docs/superpowers/plans/2026-12-25-m4b2-verniciare.md, for the Minecraft mod "Redstone Exoframes" (four variants: 1.20.1-forge, 1.20.1-fabric, 1.21.1-fabric, 1.21.1-neoforge).

## Task Description

Read your task brief first: /home/user/exosuits/.superpowers/sdd/2026-12-25-m4b2-verniciare/task-1-brief.md
It is your requirements, with the exact values to use verbatim. It opens with the plan header: its Global Constraints bind you, and its section "Nomi, numeri e firme comuni" holds the names, types, numbers, fingerprints and measures your task refers to. Your task is the Task 1 section after the last line of dashes. Read the plan's other tasks only if the brief points you to them.

## Context

- Where this fits: it is the first of the twelve tasks of the part that lets the player paint the frames at the station with the game's sixteen dyes. It touches no code of the game. Two of its three pieces unblock what comes after: with today's threshold two dyes of the palette count as "magenta" in the checks of the real client, and four existing checks would fall at the first commit that draws the palette; and the sequences of a later task want to put a prepared presets file in the world before the server starts, which nobody has tried yet.
- **The scripts for Step 1** are in /home/user/exosuits/.superpowers/sdd/2026-12-25-m4b2-verniciare/materiale/ (copy them, never change that folder). They were written in the two parts before this one, reviewed, and used on the four variants on 24 and 25 December: `server/server.sh`, `server/telai.py`, `server/server-quattro.sh` (becomes `quattro.sh`), `server/config-vecchia.py` (becomes `config_vecchia.py`), `server/config-22-12.json` (becomes `config-4b1.json`: the file written by the code of 22 December, before the heavy frame), `server/config-nuova.json` (becomes `config-4p3.json`: the file today's code writes, with `heavy`), `finti/prova.sh` and `finti/server_finto.py`.
- What has to change in them, besides the names in the brief: `EXO_SERVER_ROOT` defaults to the repository the script is in; `EXO_SERVER_PROVE` has no default any more, because a run must never write its evidence inside the repository: without it `server.sh` stops with exit 2 and says so. Their comments speak of the task and of the plan they were born in: say what is proved and cite the design instead. `prova.sh` finds everything next to itself. The cases of `prova.sh` stay the ones it has (plus the missing `EXO_SERVER_PROVE`), and it must still leave no process behind.
- In this task the config of the game does not have the two new keys yet: `config_vecchia.py` takes away `heavy` alone, as today. Another implementer adds the keys to the game at this same time, in another clone; the script learns them after both works are on the branch. So keep in `config_vecchia.py` the list of what it takes away in one place, easy to extend.
- `telai.py` paints the two frames it writes in the registry. The registry's format is in `compat/impl/FrameStateCodec` and `PieceTags` (`color_primary` and `color_secondary` are ints, absent when the colour is the tier's); the check that the server gives back the same record after a restart is already there.
- **The archived runs for Step 5**: <scratchpad>/m4p3/corse/finali/<variant>/<m4d|m4p1|m4p2|m4p3>/, sixteen folders of the last real runs, all green on 25 December. The checks-only mode writes in the folder it checks: work on a copy under your temporary folder, never on the originals. The header of each `tools/client/m4*_shots.sh` says how the mode is called.
- For Step 7 read the header of `tools/client/client_shot.sh` (:1-130), its options (:344-385), where it removes and prepares the world (:385-420) and where it saves and copies back (:770-800). Without steps it takes its three final shots, and that is enough here.
- On 1.20.1 and on 1.21.1 a file of saved data is a gzip-compressed NBT compound with `DataVersion` and `data` at the root.
- The build is needed for Step 5 (three test classes change), so the end-of-task commands are all of them. `docs/memoria/` names the old place of the script in two lines: they are the coordinator's, not yours.
- Commit Steps 1-3, then 4-6, then 7-8, as the brief says: another task waits for the first of the three.
- The spec behind the plan is docs/superpowers/specs/2026-11-19-m4-stazione-design.md, §21 "La 4b-2, Verniciare" (read the parts your task cites, and §21.10 in any case), with the earlier sections it refers to. Where §21 and an earlier section or a study disagree, §21 holds. The studies the brief cites are in docs/superpowers/specs/ricognizioni/2026-12-25-m4b2/ of your checkout: RS is server.md, RC schermata.md, RD dati.md, RL colori.md, RP prove.md, RV design.md. Read of them only the sections the brief names.
- Your checkout: <scratchpad>/m4b2/cloni/strumenti, branch m4b2-strumenti, BASE a243f64c53afb688dd953dade030535bed6a832a. Work on that branch in that checkout; commit, but do not push (the coordinator pushes). Never amend: fix a commit with a new one. If the shell's folder moves, use absolute paths.
- /home/user/exosuits is the checkout of the coordinator: never change anything there, except your report and your evidence folder under .superpowers/sdd/2026-12-25-m4b2-verniciare/.
- Counts, per variant: before this task 516 JUnit, 318 in-world tests; after it 516 JUnit, 318 in-world tests.
- **The heavy slot.** This machine (4 cores, 15 GB) takes one heavy job at a time, and another implementer may be working in another clone while you do. Every Gradle command (build, test, `tools/run_gametests.sh`), every real client run and every dedicated server goes through `bash /home/user/exosuits/.superpowers/sdd/2026-12-25-m4b2-verniciare/modelli/posto.sh <command> [arguments...]`: it waits for its turn, runs the command, returns its exit code, and says on stderr when it takes and leaves the slot. Start it in the background with the output to a file and wait on that file; the turn itself can take half an hour to come, so write code, tests, texts and report meanwhile. Never stop a process you did not start. Commands that are not heavy (the check scripts, the selftests) need no slot; put `nice -n 19` in front of the ones that take more than a few seconds.
- Commit at clean points, and keep your report file current as you go, so that a stopped task can be resumed from your commits and your report. Batch commands to keep your turns few; do not read whole files when the brief gives you the lines.
- Keep temporary files under <scratchpad>/m4b2/t1/, and put the evidence the report cites in /home/user/exosuits/.superpowers/sdd/2026-12-25-m4b2-verniciare/task-1-prove/.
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

Write your full report, in Italian, to /home/user/exosuits/.superpowers/sdd/2026-12-25-m4b2-verniciare/task-1-report.md, early, and keep it current as you go: what you implemented; what you tested and the results; TDD evidence (RED: command and failing output, and why it was expected; GREEN: command and passing output); the end-of-task commands with their outputs (the JUnit count per variant, the four run_gametests.sh lines, the check scripts); files changed; self-review findings; issues or concerns.

Then reply with ONLY (under 15 lines): Status (DONE | DONE_WITH_CONCERNS | BLOCKED | NEEDS_CONTEXT); commits (short SHA and subject); a one-line test summary; your concerns, if any; the report path. If BLOCKED or NEEDS_CONTEXT, put the specifics in the reply itself.
