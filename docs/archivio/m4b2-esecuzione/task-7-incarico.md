You are implementing Task 7: "Il file dei preset", of the plan docs/superpowers/plans/2026-12-25-m4b2-verniciare.md, for the Minecraft mod "Redstone Exoframes" (four variants: 1.20.1-forge, 1.20.1-fabric, 1.21.1-fabric, 1.21.1-neoforge).

## Task Description

Read your task brief first: /home/user/exosuits/.superpowers/sdd/2026-12-25-m4b2-verniciare/task-7-brief.md
It is your requirements, with the exact values to use verbatim. It opens with the plan header: its Global Constraints bind you, and its section "Nomi, numeri e firme comuni" holds the names, types, numbers, fingerprints and measures your task refers to. Your task is the Task 7 section after the last line of dashes. Read the plan's other tasks only if the brief points you to them.

## Context

- Where this fits: it is the seventh of the twelve tasks of the part that lets the player paint the frames at the station with the game's sixteen dyes, and it is built ahead of its turn, because it needs only the pure rules (`ColorPreset`, `Colors`), already on the branch. It gives the game a file of its own with three colour presets for each player. Nothing opens it in the game yet: saving and applying from the station come in a later task, so only its tests use it.
- **Counts.** The plan writes 584 JUnit and 341 in-world tests because it thinks of the tasks in order. Your base has 554 and 318: with your thirteen and your three you end at **567** and **321**. Where the brief says 584 or 341, read these.
- **Another implementer is working at the same time**, in another clone, on the count of the player's dyes. Both of you touch `compat/GameTests.java`, `compat/impl/GameTestsImpl.java`, `RedstoneExoframes.java` (the list of test classes) and `docs/compat.md` (:83-90). Put your additions in one block at the end of what is there, do not move or reformat the rest: the coordinator joins the two works. `gametest/GameTestKit.java` is theirs: if you need a helper that is not there, keep it private in `PresetGameTests`.
- The model to copy is `compat/impl/FrameStateSavedData` with `compat/impl/RegistryFile`: read `get` (:135-187), `afterUnreadFile` (:208-256), `readItself` (:258), `load` (:352-381), `isDirty` (:407), `save` and `write` (:455-545), and in `RegistryFile` `write` (:95-143), `recover` (:174-203), `keepAside` (:205-228). Design §21.7 wants two classes of the same form "senza una base comune": do not build a shared parent.
- The danger of this task is one: destroying the only good copy of what the players saved. `RegistryFile.write` copies the file in use over `_old`, and `recover` returns `UNREADABLE` with a `keptAs` both when the file was moved aside and when it could only be copied. The five cases of design §21.5, point 7 are the requirement; `start(Recovery)` decides them in one place, and the caller only acts on the answer.
- `RegistryFile` keeps serving the frame registry: its behaviour there must not change by a line of log. The tests of today on the registry are the guard.
- `tools/log_allowlist.txt`: in the lines of the registry the names between braces (`{TESTREG}`, `{STAMP}`, `{UUID}`) are expanded by `tools/check_log.py`; see how `{TESTREG}` is defined there and whether your temporary folder `exoframes-preset-test<number>` needs one of its own. That file is in your list of changes only for this reason: if `check_log.py` has to learn a name, say so in the report.
- **A cross-check with the tool that prepares this file for the client runs.** `preset_file.py` was just written by another task from the same section of the design (§21.5, point 5), and is not on the branch yet: it is in <scratchpad>/m4b2/cloni/strumenti/tools/client/preset_file.py (read-only for you; its header says how it is called). Once, by hand: a file written by your code is read by `preset_file.py read`, and a file written by `preset_file.py write` is read by your code with the same colours. Put the output in your evidence folder. If the two disagree, the design decides who is wrong: tell the coordinator, do not change the tool.
- The spec behind the plan is docs/superpowers/specs/2026-11-19-m4-stazione-design.md, §21 "La 4b-2, Verniciare" (read the parts your task cites, and §21.10 in any case), with the earlier sections it refers to. Where §21 and an earlier section or a study disagree, §21 holds. The studies the brief cites are in docs/superpowers/specs/ricognizioni/2026-12-25-m4b2/ of your checkout: RS is server.md, RC schermata.md, RD dati.md, RL colori.md, RP prove.md, RV design.md. Read of them only the sections the brief names.
- Your checkout: <scratchpad>/m4b2/cloni/preset, branch m4b2-preset, BASE 6048ab891e827438560fca9ecb7877c8e7b3c892. Work on that branch in that checkout; commit, but do not push (the coordinator pushes). Never amend: fix a commit with a new one. If the shell's folder moves, use absolute paths.
- /home/user/exosuits is the checkout of the coordinator: never change anything there, except your report and your evidence folder under .superpowers/sdd/2026-12-25-m4b2-verniciare/.
- Counts, per variant: before this task 554 JUnit, 318 in-world tests; after it 567 JUnit, 321 in-world tests.
- **The heavy slot.** This machine (4 cores, 15 GB) takes one heavy job at a time, and another implementer may be working in another clone while you do. Every Gradle command (build, test, `tools/run_gametests.sh`), every real client run and every dedicated server goes through `bash /home/user/exosuits/.superpowers/sdd/2026-12-25-m4b2-verniciare/modelli/posto.sh <command> [arguments...]`: it waits for its turn, runs the command, returns its exit code, and says on stderr when it takes and leaves the slot. Start it in the background with the output to a file and wait on that file; the turn itself can take half an hour to come, so write code, tests, texts and report meanwhile. Never stop a process you did not start. Commands that are not heavy (the check scripts, the selftests) need no slot; put `nice -n 19` in front of the ones that take more than a few seconds.
- Commit at clean points, and keep your report file current as you go, so that a stopped task can be resumed from your commits and your report. Batch commands to keep your turns few; do not read whole files when the brief gives you the lines.
- Keep temporary files under <scratchpad>/m4b2/t7/, and put the evidence the report cites in /home/user/exosuits/.superpowers/sdd/2026-12-25-m4b2-verniciare/task-7-prove/.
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

Write your full report, in Italian, to /home/user/exosuits/.superpowers/sdd/2026-12-25-m4b2-verniciare/task-7-report.md, early, and keep it current as you go: what you implemented; what you tested and the results; TDD evidence (RED: command and failing output, and why it was expected; GREEN: command and passing output); the end-of-task commands with their outputs (the JUnit count per variant, the four run_gametests.sh lines, the check scripts); files changed; self-review findings; issues or concerns.

Then reply with ONLY (under 15 lines): Status (DONE | DONE_WITH_CONCERNS | BLOCKED | NEEDS_CONTEXT); commits (short SHA and subject); a one-line test summary; your concerns, if any; the report path. If BLOCKED or NEEDS_CONTEXT, put the specifics in the reply itself.
