You are implementing Task 9: "Le quattro varianti: sequenze, server dedicati, scatti", of the plan docs/superpowers/plans/2026-12-24-m4p2-fabbricarlo-e-la-stazione.md, for the Minecraft mod "Redstone Exoframes" (four variants: 1.20.1-forge, 1.20.1-fabric, 1.21.1-fabric, 1.21.1-neoforge).

## Task Description

Read your task brief first: /home/user/exosuits/.superpowers/sdd/2026-12-24-m4p2-fabbricarlo-e-la-stazione/task-9-brief.md
It is your requirements, with the exact values to use verbatim. It opens with the plan header: its Global Constraints bind you, and its section "Nomi, numeri e testi comuni" holds the names, types, numbers, texts, steps and measures your task refers to. Your task is the Task 9 section after the last line of dashes. Read the plan's other tasks only if the brief points you to them.

## Context

- This is the measurement task of piece 4p-2 of the heavy exoframe ("il pesante"): everything the cloud can prove, on the last code, on the four variants. No source of the mod changes. The coordinator launches the forty-eight client runs, one background command per variant, and hands you the results (`esiti.txt`, the run folders and the logs); you do the rest: the values next to the thresholds, the dedicated servers, the reference shots, the commit. The paths are named below by the coordinator.
- One heavy program at a time: while the client runs are going, do not start a build, a server or another client.
- **You work in three stages, because the machine belongs to somebody else now** (Task 8e is building and testing in this same checkout; after it come the checklist's client trials and the forty-eight runs).
  - *Stage 1, now, without the machine*: no Gradle, no client, no server, and no change to any tracked file (bash reads the sequences while they run, and Task 8e is editing src/ and docs/compat.md). Prepare, in your evidence folder task-9-prove/, whatever makes the other two stages short:
    (a) `server.sh <variant>`: step 3 on one variant, ready to start, with the old config file, and with one thing more than the plan asks (see "From Tasks 8c and 8e" below): after the first `Done (` it puts a placed frame in the spawn chunks (one of today's build and one heavy, with parts and a cell, by the mod's command or by `summon`, whichever the code really allows from the console), saves, stops, starts again on the same world, checks from the console that both frames are there, and stops. It fails by itself on: a `Config file` line, a config file whose sha256 changed, any line `tools/check_log.py` refuses in latest.log or (Forge, NeoForge) on the console, a frame that is missing after the restart, a server that does not get to `Done (` in a stated time. It touches only `versions/<v>/run/` and stops only the server it started. The previous piece's script is a good start: <scratchpad>/registro-4p1-copia/task-9-report.md, step 3, and the folder task-9-prove/server/ beside it. Try every branch of it with fakes, not with a real server. The old config file: step 3 makes it from a new one; write a small script for it, and say where the old text comes from (`git show` of the code before Task 5a, if you want to check it by hand).
    (b) `tabella.sh <runs folder>`: reads `esiti.txt`, `diario.txt` and the logs, and prints for each variant and sequence the exit code, the seconds, the number of `ok` lines against the declared one, and every measured value that the scripts or the README quote. Try it on <scratchpad>/m4p2/t9/corse-2/ (one complete variant, 1.21.1-neoforge).
    (c) `scatti.sh <runs folder> <output folder>`: step 4, with the chunk check. Try it on the same folder, writing into the scratchpad, and look at the nine shots of that variant, enlarged: say now if one of them does not show what its name promises.
    (d) `dove.md`: the list of every place that stage 3 changes (file, line, the text of today, what replaces it), from `m4p1_shots.sh`, `m4p2_shots.sh`, `m4d_shots.sh` and `tools/client/README.md`, so that stage 3 is a matter of numbers.
    Then report "stage 1 done".
  - *Stage 2, when the coordinator says so (before the forty-eight runs)*: the dedicated servers on the four variants with `server.sh`, on the last code. A defect found here costs less than after the runs.
  - *Stage 3, after the runs*: steps 2, 4 and 5, the commit and the report. The coordinator gives you the BASE for the empty-`src` check then: the commit just before your own.
- From Task 5a's report: the informative range of `torso` written in `tools/client/m4p1_shots.sh` and `tools/client/README.md` ("da 4540 a 9376 pixel" in the whole shot) does not include that task's run on 1.21.1-neoforge (4527): step 2 rewrites it from the four variants' runs. The durations written there after Task 5a and 5b are of 1.21.1-neoforge only.
- From Task 5b: the same range now says "da 5263 a 8986" (the two runs of that task), so 4527 is outside it again; `bordo` and the durations are measured on 1.21.1-neoforge and 1.20.1-fabric only.
- From Task 6b: the unlit check of `m4d_shots.sh` measures below the horizon, in `960x240+0+200`, because on 1.20.1-forge a row of pixels at the horizon counts as `luci` whatever the suit does. If another variant shows a similar row, say so in the README beside the value.
- From Task 6b: `giorno` in `m4d_shots.sh` also wants the glass reflection, `colore luce-fronte 36545A 80x12+440+266` at least 10; its comment and the README say this threshold and run B are measured only on 1.21.1-neoforge and 1.20.1-forge. This task's forty-eight runs include the two Fabric variants: once you have their values, bring the comment and the README up to date with them, as the other thresholds already are.
- From Task 8: `m4p2_shots.sh` has run on 1.21.1-neoforge and 1.20.1-fabric only, with the same thresholds: the forty-eight runs give 1.20.1-forge and 1.21.1-fabric for the first time. The reach from the ground (the three click bands from outside the suit) was seen only on those two as well.
- From Task 8b (the view inside the heavy, which came in after this plan was started): `m4p1_shots.sh` has one more check, `visuale`, in its third run, and that run is a few seconds longer. The task ran the whole script on 1.21.1-neoforge only; the values and the durations of the other three come from the forty-eight runs. The counts of the piece are 502 JUnit and 316 game tests per variant (Task 8c added one and three, Task 8e one game test).
- **The runs you use** are only those in <scratchpad>/m4p2/t9/corse-3/ (`esiti.txt`: one line per sequence, variant, name, exit code; `diario.txt`: times and seconds; `<variant>/<sequence>/`: shots and logs; `<variant>-<sequence>.log`: the output with the `ok` lines). They were made on the last code, after Tasks 8c, 8d and 8e. Two older folders hold runs on earlier code: `corse/` (thirteen, before 8c and 8d) and `corse-2/` (the twelve of 1.21.1-neoforge, after 8c and 8d, before 8e). Do not quote them, except to compare a value that surprises you: 8e touches only the arrival from another dimension and the crouched click from inside a frame's box, so a different measure there has another cause.
- From Task 8d: a sequence now declares how many checks it has, and fails if it ran fewer: 14 in m3d, 9 in m4a, 9 in m4b, 17 in m4c, 11 in m4d, 16 in m4p1, 6 in m4p2. Check that every log of these has that many `ok` lines.
- From Tasks 8c and 8e: the corrections of design §12.14, proved by game tests and by throwaway client runs. The dedicated servers of step 3 now also read the registry while a chunk's entities are loaded: in the restart with a placed frame in the spawn chunks look for any WARN or ERROR of the mod, on the four variants.
- The spec behind the plan is docs/superpowers/specs/2026-12-11-exoframe-pesante-design.md, §12 "Le decisioni della 4p-2" and §6.2 (with its block "Prove che con il difetto devono essere rosse"). Where §12 and an earlier section disagree, §12 holds. The reconnaissance docs/superpowers/specs/ricognizioni/2026-12-24-m4p2.md has the map of the code with file and line.
- Repository: /home/user/exosuits, branch m4p2-banco, BASE (given by the coordinator at stage 3; the branch is at 27c8252 now, and Task 8e is about to land). Work on that branch in that checkout; commit, but do not push (the coordinator pushes). Never amend: fix a commit with a new one.
- Counts, per variant: before this task 502 JUnit and 316 game tests (once Task 8e is in); after it the same: no source changes.
- Commit at clean points if the task is long, and keep your report file current as you go, so that a stopped task can be resumed from your commits and your report. Batch commands to keep your turns few.
- Real client and dedicated server: xdotool, glxinfo and the Mesa drivers are installed. For a run longer than about ten minutes, start it in the background with its output to a file and wait with `timeout 590 tail --pid=<PID> -f /dev/null`, repeated; never end your turn while a run is going. Stop only processes you started. Keep run folders under <scratchpad>/m4p2/t9/, and put the evidence the report cites (verdict lines, measures, the shots a later task or the coordinator needs) in /home/user/exosuits/.superpowers/sdd/2026-12-24-m4p2-fabbricarlo-e-la-stazione/task-9-prove/.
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

Write your full report, in Italian, to /home/user/exosuits/.superpowers/sdd/2026-12-24-m4p2-fabbricarlo-e-la-stazione/task-9-report.md, early, and keep it current as you go: what you implemented; what you tested and the results; TDD evidence (RED: command and failing output, and why it was expected; GREEN: command and passing output); the end-of-task commands with their outputs (the JUnit count per variant, the four run_gametests.sh lines, the check scripts); files changed; self-review findings; issues or concerns.

Then reply with ONLY (under 15 lines): Status (DONE | DONE_WITH_CONCERNS | BLOCKED | NEEDS_CONTEXT); commits (short SHA and subject); a one-line test summary; your concerns, if any; the report path. If BLOCKED or NEEDS_CONTEXT, put the specifics in the reply itself.
