You are implementing Task 8d: "Tre difese negli script di prova", of the plan docs/superpowers/plans/2026-12-24-m4p2-fabbricarlo-e-la-stazione.md, for the Minecraft mod "Redstone Exoframes" (four variants: 1.20.1-forge, 1.20.1-fabric, 1.21.1-fabric, 1.21.1-neoforge).

## Task Description

Read your task brief first: /home/user/exosuits/.superpowers/sdd/2026-12-24-m4p2-fabbricarlo-e-la-stazione/task-8d-brief.md
It is your requirements, with the exact values to use verbatim. It opens with the plan header: its Global Constraints bind you, and its section "Nomi, numeri e testi comuni" holds the names, types, numbers, texts, steps and measures your task refers to. Your task is the Task 8d section after the last line of dashes. Read the plan's other tasks only if the brief points you to them.

## Context

- **Where you work.** Not in /home/user/exosuits, where another agent is changing `src/`, but in this clone, already on its own branch: <scratchpad>/m4p2/clone-strumenti, branch m4p2-strumenti, BASE as above. Commit there; do not push; the coordinator brings your commit over. Start your commands with `cd <scratchpad>/m4p2/clone-strumenti &&`: the shell's folder can flip back.
- **No Gradle, no client, no server in this task**, not even once: the machine belongs to the other agent. Your proofs are the self-tests and the "solo controlli" form of the sequences. Prefix the heavier commands with `nice -n 19`.
- The three points come from the final review of the test tools: read "Minor (Nice to Have)" in /home/user/exosuits/.superpowers/sdd/2026-12-24-m4p2-fabbricarlo-e-la-stazione/final-review-tools.md. It has code that was tried on copies: use it as a starting point, check it, and write it in the style of the file. Two things the plan asks beyond it: the number is mandatory in `run_checks`, and `client_shot.sh` removes the empty `log-check.txt` when `check_log.py` fails.
- `measure_lib.sh` is sourced by every sequence with `set -euo pipefail` or `set -uo pipefail` (check which): the new counters must hold with both, and with a sequence that calls `run_checks` when shots are missing (then the verdict is already a failure and the count must not add a second, misleading line, unless that is clearer: decide, say it in the report, and hold it with a case).
- The other five sequences (`m3a`, `m3b`, `m3c`, `m3c_rules`, `m3c2`) have no checks: see how they end (whether they go through `finish`), and make sure they still end with `OK` when nothing failed.
- The self-tests: `bash tools/client/measure_lib.sh --selftest`, `bash tools/client/arm_measure.sh --selftest`, `bash tools/client/client_shot.sh --selftest`. The reds of step 2 are seven broken copies, one helper at a time, outside the repository: write one small script that makes them all and prints one line each; keep its output as evidence.
- Step 4: the folders of the finished runs on 1.21.1-neoforge are in <scratchpad>/m4p2/t9/corse/1.21.1-neoforge/<sequence>/ and their logs next to them, `1.21.1-neoforge-<sequence>.log`. Never write in those folders: copy them under your run folder first. Compare the lines that start with `ok` before and after, not only their number.
- `tools/client/README.md`: the paragraph on the skeleton and on `run_checks`, and any line that becomes false. `docs/` is not yours.
- Counts: this task does not touch `src/`, so the JUnit and world-test counts in the "Context" above do not apply to you, and neither do the build, `check_jars.sh` and `run_gametests.sh`. The end-of-task commands for you: `bash tools/check_sources.sh`, `bash tools/check_data.sh`, `bash tools/check_art.sh` and the three self-tests.
- The spec behind the plan is docs/superpowers/specs/2026-12-11-exoframe-pesante-design.md, §12 "Le decisioni della 4p-2" and §6.2 (with its block "Prove che con il difetto devono essere rosse"). Where §12 and an earlier section disagree, §12 holds. The reconnaissance docs/superpowers/specs/ricognizioni/2026-12-24-m4p2.md has the map of the code with file and line.
- Repository: the clone <scratchpad>/m4p2/clone-strumenti, branch m4p2-strumenti, BASE 679e2962810c55597eb664cc075cb4edd207cb0d. Work on that branch in that checkout; commit, but do not push (the coordinator pushes). Never amend: fix a commit with a new one.
- Counts, per variant: before this task 501 JUnit and 312 game tests; after it 501 JUnit and 312 game tests.
- Commit at clean points if the task is long, and keep your report file current as you go, so that a stopped task can be resumed from your commits and your report. Batch commands to keep your turns few.
- Real client and dedicated server: xdotool, glxinfo and the Mesa drivers are installed. For a run longer than about ten minutes, start it in the background with its output to a file and wait with `timeout 590 tail --pid=<PID> -f /dev/null`, repeated; never end your turn while a run is going. Stop only processes you started. Keep run folders under <scratchpad>/m4p2/t8d/, and put the evidence the report cites (verdict lines, measures, the shots a later task or the coordinator needs) in /home/user/exosuits/.superpowers/sdd/2026-12-24-m4p2-fabbricarlo-e-la-stazione/task-8d-prove/.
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

Write your full report, in Italian, to /home/user/exosuits/.superpowers/sdd/2026-12-24-m4p2-fabbricarlo-e-la-stazione/task-8d-report.md, early, and keep it current as you go: what you implemented; what you tested and the results; TDD evidence (RED: command and failing output, and why it was expected; GREEN: command and passing output); the end-of-task commands with their outputs (the JUnit count per variant, the four run_gametests.sh lines, the check scripts); files changed; self-review findings; issues or concerns.

Then reply with ONLY (under 15 lines): Status (DONE | DONE_WITH_CONCERNS | BLOCKED | NEEDS_CONTEXT); commits (short SHA and subject); a one-line test summary; your concerns, if any; the report path. If BLOCKED or NEEDS_CONTEXT, put the specifics in the reply itself.
