You are implementing Task 9: "Le sequenze, gli scatti di riferimento e il server dedicato", of the plan docs/superpowers/plans/2026-12-11-m4p1-pesante-dentro-e-fuori.md, for the Minecraft mod "Redstone Exoframes" (four variants: 1.20.1-forge, 1.20.1-fabric, 1.21.1-fabric, 1.21.1-neoforge).

## Task Description

Read your task brief first: /home/user/exosuits/.superpowers/sdd/2026-12-11-m4p1-pesante-dentro-e-fuori/task-9-brief.md
It opens with the plan header, whose Global Constraints bind you; the rest of the header is background. Your task is the Task 9 section after the line of dashes, with its full text from the plan, and the exact values to use verbatim. Read the plan's other tasks only if the brief points you to them; never read the whole plan for requirements.

## Context

- This is the fifth task of the second half of piece 4p-1 of the heavy exoframe ("il pesante"), decided in the design docs/superpowers/specs/2026-12-11-exoframe-pesante-design.md. Tasks 5-8, just before you, built the full placeholder, the pilot, the item in the fist, the first-person arm, the head limit, the reach (5.75 on blocks, 4.5 on entities since the owner's answer to design question 5) and run C of `m4p1_shots.sh` (the reach course). `m4p1_shots.sh` today has runs A, B and C, fifteen checks, the checks-only mode `M4P1_SOLO_CONTROLLI=1`; read it and tools/client/README.md at HEAD.
- **First, before Step 1** (a decision of the coordinator on an earlier review): `tools/client/m4p1_shots.sh` copied byte for byte from `tools/client/m3d_shots.sh` the arm-measure helpers `criteria_bc`, `lower_right`, `lower_left`, `not_base_arm` and the strings `CRITERIA`, `RIGHT`, `LEFT`, `SAME`. Move them into `tools/client/measure_lib.sh` (the library both sequences already load, already in your file list for its head comment) and remove them from both sequences; `m3d_shots.sh` joins your file list for this. Your own runs then prove the move with no extra client round: Step 1 (`m4p1_shots.sh` on the four variants, all checks ok with the same measures as before) and Step 2 (`m3d_shots.sh` among today's sequences, 14 ok with today's measures, design §10.4: `286x205+674+335` and `260x205+700+335`). The other sequences that load `measure_lib.sh` must keep working (Step 2 runs them all). Change no threshold and no behaviour: a move only.
- Small findings of earlier reviews that land here (line numbers approximate):
  (a) re-shoot the reference shots `*-piazzato-pesante.png` and `*-indossato-pesante.png` (Step 4 makes all reference shots anew);
  (b) a dark pixel `#320032` at (354, 414) of `indossato-pesante` on 1.21.1-neoforge in an earlier run: look at the new shot, say whether it is still there and what it is;
  (c) the comment about the head next to `WORN_RECT` in `m4p1_shots.sh` must match the values and the reason of today (WORN_RECT re-measured with the head limit: top row 215, `indossato` rejects a head without the limit);
  (d) in tools/client/README.md, the `indossato` row misses a comma between "provato)" and "un pesante tagliato".
- The real client and the dedicated server: xdotool, glxinfo and the Mesa drivers are installed (if one is missing: `apt-get install -y xdotool mesa-utils libgl1-mesa-dri`). The machine restarted recently: the first Gradle build is slower. One Gradle build, real client or dedicated server at a time. For a run longer than about ten minutes, start it in the background with its output to a file and wait with `timeout 590 tail --pid=<PID> -f /dev/null`, repeated; never end your turn while a run is going. Keep run folders in the session scratchpad, and put the evidence the report cites (each sequence's verdict line and log check, the server's check_log output, the reference shots' chunk check) in /home/user/exosuits/.superpowers/sdd/2026-12-11-m4p1-pesante-dentro-e-fuori/task-9-prove/.
- Repository: /home/user/exosuits, branch m4p1-pesante, BASE 3cbcdb9a5b6a7fc7225f5160d25ec6728d69a8fb. Work on that branch in that checkout; commit, but do not push (the coordinator pushes). Never amend: fix a commit with a new one.
- Counts: 481 JUnit and 296 game tests per variant, before and after this task.
- Commit at clean points, because a usage limit can stop you mid-task: after the helper move with Step 1 green, after Step 2, after Step 3 if it changes a file, after Step 4, and at the end; keep your report file current as you go, so that a stopped task can be resumed from your commits and your report. Batch commands to keep your turns few.
- The repository has a code graph from graphify in graphify-out/, committed: for structural questions about the code use it before grep or raw reads (`graphify def NAME`, `graphify callers NAME`, `graphify outline FILE`, `graphify query "..."`). Do not run `graphify update .` and do not stage, commit or change anything under graphify-out/: the coordinator refreshes the graph after each task. The graph reflects HEAD before your changes.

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

Write your full report, in Italian, to /home/user/exosuits/.superpowers/sdd/2026-12-11-m4p1-pesante-dentro-e-fuori/task-9-report.md, early, and keep it current as you go: what you implemented; what you tested and the results; TDD evidence (RED: command and failing output, and why it was expected; GREEN: command and passing output); the end-of-task commands with their outputs (the JUnit count per variant, the four run_gametests.sh lines, the check scripts); files changed; self-review findings; issues or concerns.

Then reply with ONLY (under 15 lines): Status (DONE | DONE_WITH_CONCERNS | BLOCKED | NEEDS_CONTEXT); commits (short SHA and subject); a one-line test summary; your concerns, if any; the report path. If BLOCKED or NEEDS_CONTEXT, put the specifics in the reply itself.
