You are implementing Task 8: "Il percorso nel client vero", of the plan docs/superpowers/plans/2026-12-11-m4p1-pesante-dentro-e-fuori.md, for the Minecraft mod "Redstone Exoframes" (four variants: 1.20.1-forge, 1.20.1-fabric, 1.21.1-fabric, 1.21.1-neoforge).

## Task Description

Read your task brief first: /home/user/exosuits/.superpowers/sdd/2026-12-11-m4p1-pesante-dentro-e-fuori/task-8-brief.md
It opens with the plan header, whose Global Constraints bind you; the rest of the header is background. Your task is the Task 8 section after the line of dashes, with its full text from the plan, and the exact values to use verbatim. Read the plan's other tasks only if the brief points you to them; never read the whole plan for requirements.

## Context

- This is the fourth task of the second half of piece 4p-1 of the heavy exoframe ("il pesante"), decided in the design docs/superpowers/specs/2026-12-11-exoframe-pesante-design.md (§3.4 and §10.2, "Il percorso", for this task). Tasks 5-7, just before you, built the full placeholder, the pilot, the item in the heavy's fist, its first-person arm, the head limit and the reach. Read the code at HEAD where you need it.
- **The reach changed during Task 7.** The owner answered design question 5: the heavy's reach is 5.75 on blocks (unchanged) and **4.5 on entities** (was 3.85); design §2.5, §3.4, §3.12 item 5 and §11 say so, while the numbers of spike 2 in §10.2 stay as history at 3.85. On Fabric 1.20.1 there is no discard for entity hits: the 1.20.1 server measures from the eyes of its own pose to the nearest point of the target's box and accepts under 6. The course of design §10.2 ("Il percorso", the table with the rabbit and the armor stand) was computed with 3.85 on entities: recompute the expected outcome and the expected `Aim` line of every entity target from its distance in that table (for example the rabbit seen standing, at 4,241 from the eyes, is now within reach), use the recomputed values, and list every change against the plan's text in your report. Block targets and their outcomes do not change; if a block outcome or an aim differs from design §10.2, Step 4's rule holds: stop and report with `rcon.log` and the `Aim` lines.
- `tools/client/m4p1_shots.sh` today has runs A and B (Tasks 4u, 5 and 6), the checks-only mode `M4P1_SOLO_CONTROLLI=1` (where a missing log-check.txt is a problem), and no `mosso` check (in creative the game never writes "moved wrongly"); keep all of that. Every check you add must be able to fail in the runs it is used in (the plan's rule): prove each new one fails on a copy of the run folder with a plausible wrong input, and say how in the report. The arm-measure helpers that `m4p1_shots.sh` copied from `m3d_shots.sh` stay where they are: a later task moves them to `measure_lib.sh`.
- Three small findings of the Task 6 review land here, because this task opens `m4p1_shots.sh` and `tools/client/README.md` (line numbers approximate):
  (a) the sentence that the sequence does not prove the heavy's head limit (m4p1_shots.sh about 174-176, README about 257) is no longer true: `indossato`, with the top of `WORN_RECT` at 215 and `ROW_TOL` 2, rejects a head without the limit (top row 220); write that among what `indossato` rejects and narrow the sentence (the sequence sees the limit at 36 degrees of pitch; the 60-degree proof stays with the JUnit);
  (b) the head comment of `criteri` (about 128-130) names a rejection that no run tried ("the heavy's arm with today's numbers"); write the one that was tried (the placeholder with full boxes: barra 804, `261x170+658+370`) and mark the other as an estimate, like the script's other estimates;
  (c) the silhouette counts next to `SIL_RECT` (about 231-233) and in the README (about 242) are from before Task 6's Step 6 (25846 and 25842); the four variants now measure 25822, 25818, 25818 and 25822.
- The real client: xdotool, glxinfo and the Mesa drivers are installed (if one is missing: `apt-get install -y xdotool mesa-utils libgl1-mesa-dri`). The machine restarted today: the first Gradle build is slower. For a run longer than about ten minutes, start it in the background with its output to a file and wait with `timeout 590 tail --pid=<PID> -f /dev/null`, repeated; never end your turn while a run is going. Keep run folders in the session scratchpad, and put the evidence the report cites (logs, rcon.log extracts, the `Aim` lines, the negative runs) in /home/user/exosuits/.superpowers/sdd/2026-12-11-m4p1-pesante-dentro-e-fuori/task-8-prove/.
- Step 5's composition test runs in a throwaway worktree in the scratchpad, as the brief says; remove it with `git worktree remove` when done, and commit nothing from it.
- Repository: /home/user/exosuits, branch m4p1-pesante, BASE 7c9b72fb8912b36b4e8efd6b545017f0d9437e2c. Work on that branch in that checkout; commit, but do not push (the coordinator pushes). Never amend: fix a commit with a new one.
- Starting counts: 480 JUnit and 296 game tests per variant; after this task 481 JUnit and 296 game tests per variant.
- Commit early: this session runs under a tight usage limit that can stop you mid-task. Commit when Steps 1-2 are green (the JUnit and the build), again when run C passes on the first two variants, and at the end; keep your report file current as you go, so that a stopped task can be resumed from your commits and your report. Batch commands to keep your turns few.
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

Write your full report, in Italian, to /home/user/exosuits/.superpowers/sdd/2026-12-11-m4p1-pesante-dentro-e-fuori/task-8-report.md, early, and keep it current as you go: what you implemented; what you tested and the results; TDD evidence (RED: command and failing output, and why it was expected; GREEN: command and passing output); the end-of-task commands with their outputs (the JUnit count per variant, the four run_gametests.sh lines, the check scripts); files changed; self-review findings; issues or concerns.

Then reply with ONLY (under 15 lines): Status (DONE | DONE_WITH_CONCERNS | BLOCKED | NEEDS_CONTEXT); commits (short SHA and subject); a one-line test summary; your concerns, if any; the report path. If BLOCKED or NEEDS_CONTEXT, put the specifics in the reply itself.
