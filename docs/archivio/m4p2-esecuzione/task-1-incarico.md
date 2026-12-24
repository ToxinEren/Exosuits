You are implementing Task 1: "Il cancello: l'anteprima del pesante a 22 pixel per blocco", of the plan docs/superpowers/plans/2026-12-24-m4p2-fabbricarlo-e-la-stazione.md, for the Minecraft mod "Redstone Exoframes" (four variants: 1.20.1-forge, 1.20.1-fabric, 1.21.1-fabric, 1.21.1-neoforge).

## Task Description

Read your task brief first: /home/user/exosuits/.superpowers/sdd/2026-12-24-m4p2-fabbricarlo-e-la-stazione/task-1-brief.md
It is your requirements, with the exact values to use verbatim. It opens with the plan header: its Global Constraints bind you, and its section "Nomi, numeri e testi comuni" holds the names, types, numbers, texts, steps and measures your task refers to. Your task is the Task 1 section after the last line of dashes. Read the plan's other tasks only if the brief points you to them.

## Context

- This is the first task of piece 4p-2 of the heavy exoframe ("il pesante"): making it craftable and putting it at the maintenance station. Piece 4p-1, already on `main`, made the heavy wearable, placeable and drawn (a placeholder model, a second body build `FrameBuild.HEAVY` that travels with the frame's record). Your task carries the build into the station's view and draws the heavy's preview at 22 GUI pixels per block.
- **It is a gate.** The preview has 110 GUI pixels of height and the heavy at 22 is computed at 108.3: only the real client on the four variants can say whether it fits. If the gate does not pass on a variant, follow the brief's last paragraph (stop, commit as it says, report BLOCKED with the measures and the shots): the coordinator decides about the fallback of 20 pixels per block. Do not try other scales on your own beyond the negative run at 32.
- Later tasks need three things from your runs. Keep them in the task-1-prove/ folder named below, and give their paths in the report: `anteprima-0.png`, `anteprima-90.png` and the measures of each variant at 22; `anteprima-0.png` of the negative run at 32 on 1.21.1-neoforge; your throwaway gate script. Keep the whole run folder of `m4a_shots.sh` on 1.21.1-neoforge in the scratchpad folder named below (a later task compares scripts on it).
- The machine restarted a few hours ago and no Gradle daemon is running: the first build is slower.
- The spec behind the plan is docs/superpowers/specs/2026-12-11-exoframe-pesante-design.md, §12 "Le decisioni della 4p-2" and §6.2 (with its block "Prove che con il difetto devono essere rosse"). Where §12 and an earlier section disagree, §12 holds. The reconnaissance docs/superpowers/specs/ricognizioni/2026-12-24-m4p2.md has the map of the code with file and line.
- Repository: /home/user/exosuits, branch m4p2-banco, BASE 79d1da910061b96de48809672d63863135e2ef15. Work on that branch in that checkout; commit, but do not push (the coordinator pushes). Never amend: fix a commit with a new one.
- Counts, per variant: before this task 481 JUnit and 296 game tests; after it 484 JUnit and 296 game tests.
- Commit at clean points if the task is long, and keep your report file current as you go, so that a stopped task can be resumed from your commits and your report. Batch commands to keep your turns few.
- Real client and dedicated server: xdotool, glxinfo and the Mesa drivers are installed. For a run longer than about ten minutes, start it in the background with its output to a file and wait with `timeout 590 tail --pid=<PID> -f /dev/null`, repeated; never end your turn while a run is going. Stop only processes you started. Keep run folders under <scratchpad>/m4p2/t1/, and put the evidence the report cites (verdict lines, measures, the shots a later task or the coordinator needs) in /home/user/exosuits/.superpowers/sdd/2026-12-24-m4p2-fabbricarlo-e-la-stazione/task-1-prove/.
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

Write your full report, in Italian, to /home/user/exosuits/.superpowers/sdd/2026-12-24-m4p2-fabbricarlo-e-la-stazione/task-1-report.md, early, and keep it current as you go: what you implemented; what you tested and the results; TDD evidence (RED: command and failing output, and why it was expected; GREEN: command and passing output); the end-of-task commands with their outputs (the JUnit count per variant, the four run_gametests.sh lines, the check scripts); files changed; self-review findings; issues or concerns.

Then reply with ONLY (under 15 lines): Status (DONE | DONE_WITH_CONCERNS | BLOCKED | NEEDS_CONTEXT); commits (short SHA and subject); a one-line test summary; your concerns, if any; the report path. If BLOCKED or NEEDS_CONTEXT, put the specifics in the reply itself.
