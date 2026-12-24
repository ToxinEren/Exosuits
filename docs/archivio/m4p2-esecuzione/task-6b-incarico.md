You are implementing Task 6b: "Le luci spente, provate in mondo e nel client vero", of the plan docs/superpowers/plans/2026-12-24-m4p2-fabbricarlo-e-la-stazione.md, for the Minecraft mod "Redstone Exoframes" (four variants: 1.20.1-forge, 1.20.1-fabric, 1.21.1-fabric, 1.21.1-neoforge).

## Task Description

Read your task brief first: /home/user/exosuits/.superpowers/sdd/2026-12-24-m4p2-fabbricarlo-e-la-stazione/task-6b-brief.md
It is your requirements, with the exact values to use verbatim. It opens with the plan header: its Global Constraints bind you, and its section "Nomi, numeri e testi comuni" holds the names, types, numbers, texts, steps and measures your task refers to. Your task is the Task 6b section after the last line of dashes. Read the plan's other tasks only if the brief points you to them.

## Context

- This is the second half of the lights' task of piece 4p-2 of the heavy exoframe ("il pesante"): the game tests, the sequence `m4d_shots.sh` with an unlit and a lit twin of each shot, the selftest of `arm_measure.sh`, and the documents. The first half (6a) wrote the data (`SuitSummary.lit()`, the `unlit` key, `SuitView.lit()`) and the dark redraw of the glow mask.
- **The look is decided: the dark redraw at 0x383838 stays**, by day and in the dark. Do everything in the brief, `spenta-giorno` included.
- **One value of the brief changes by the coordinator's ruling.** `spenta-giorno` and `spenta-buio` measure `luci` and `magenta` in `960x240+0+200` (the scene from y 200 to 439), not in the whole `SCENE_RECT`. Measured in Task 6a: on 1.20.1-forge a one-pixel row at the horizon (y 192) counts 25 as `luci` with the suit off and with the suit on alike; below it the unlit suit gives 0 on both variants, and the lit one keeps its count (2247 from behind). Name the rectangle as a constant beside the others, with that reason in one line. Today's checks keep `SCENE_RECT`.
- **Measured already with the flat view** (your thresholds can start from these): suit of today from behind, lit 2247 `luci`, unlit 0, by day and in the dark, on 1.21.1-neoforge and 1.20.1-forge; from the front lit 185, unlit 0. The runs' steps are in `/home/user/exosuits/.superpowers/sdd/2026-12-24-m4p2-fabbricarlo-e-la-stazione/task-6a-prove/sguardo.sh`, the shots beside it. After the dark box is removed, the game's vignette takes about 20 s to come back: it does not touch `luci` in the middle of the picture, but it darkens the corners, so do not compare whole scenes taken sooner than that.
- **Two comments to make true, in this task's commit** (left by 6a, whose file list did not hold them):
  - `src/main/java/com/toxineren/exoframes/compat/client/SuitRenderer.java`, the Javadoc of `render` (around line 23): it says that the cell, the lamps and the visor glass are lit in the dark too; true only for a view with the lights on.
  - `src/main/java/com/toxineren/exoframes/frame/DebugWear.java` (around line 39): "il riassunto dello stato sia esattamente `summary`" holds only for a summary with the lights on, because the cell it puts in is always charged.
- **One more fix, in a commit of its own, before the rest: the test world of 1.20.1-forge.** Task 6a saw three hopper tests red on 1.20.1-forge because of the world, not of the code: rails and a torch on the ground near the hopper.
  - The cause, read in the game's code: on Forge 1.20.1 the entry point starts the GameTest server on a normal world made from `server.properties` in the run folder (`DedicatedServerProperties.worldOptions` and `createDimensions`), so with a random seed, noise terrain and structures on, and the tests run at y −60 inside the rock, where an abandoned mineshaft can cross them. The other three variants use the game's own test world: flat, seed 0, no structures. The evidence is in `…/task-6a-prove/forge120-seme-del-mondo.txt` (the bad seed is −1534502362290643702: BASE fails with it too).
  - The fix: in `build.gradle.kts`, beside `cleanGameTestWorld` (whose comment already says that Forge 1.20.1 uses the folder's normal world), have the task also write `run-gametest/server.properties` for the variant whose loader is `forge`, with `level-type=minecraft\:flat`, `level-seed=0` and `generate-structures=false`: the same world as the other three. Update the comment and the task's `description`. `client_shot.sh` line 400 already writes such a file for its own server. Write the comment about the game, not about a task or a review.
  - Prove it on 1.20.1-forge: put the bad seed in the file by hand first if you want to see the red again (it is enough to show that the old way reads it), then with the fix run `bash tools/run_gametests.sh 1.20.1-forge` twice, green both times, and read from `run-gametest/world/level.dat` that the seed is 0, the overworld generator is flat and the structures are off. Check that the other three variants still pass in the end-of-task commands.
  - One line where the docs describe the test server's world, if one does (`docs/compat.md` or `tools/README.md`: search with `graphify query` or `grep` for `cleanGameTestWorld` and "mondo"); none needed if none does.
  - Message of that commit: `build: il mondo dei test di Forge 1.20.1 piatto e con il seme fisso, come sulle altre varianti`.
- The spec behind the plan is docs/superpowers/specs/2026-12-11-exoframe-pesante-design.md, §12 "Le decisioni della 4p-2" and §6.2 (with its block "Prove che con il difetto devono essere rosse"). Where §12 and an earlier section disagree, §12 holds. The reconnaissance docs/superpowers/specs/ricognizioni/2026-12-24-m4p2.md has the map of the code with file and line.
- Repository: /home/user/exosuits, branch m4p2-banco, BASE d74d163bc597233b77f5cd0ad1d2d6805733757a. Work on that branch in that checkout; commit, but do not push (the coordinator pushes). Never amend: fix a commit with a new one.
- Counts, per variant: before this task 497 JUnit and 310 game tests; after it 497 JUnit and 312 game tests.
- Commit at clean points if the task is long, and keep your report file current as you go, so that a stopped task can be resumed from your commits and your report. Batch commands to keep your turns few.
- Real client and dedicated server: xdotool, glxinfo and the Mesa drivers are installed. For a run longer than about ten minutes, start it in the background with its output to a file and wait with `timeout 590 tail --pid=<PID> -f /dev/null`, repeated; never end your turn while a run is going. Stop only processes you started. Keep run folders under <scratchpad>/m4p2/t6b/, and put the evidence the report cites (verdict lines, measures, the shots a later task or the coordinator needs) in /home/user/exosuits/.superpowers/sdd/2026-12-24-m4p2-fabbricarlo-e-la-stazione/task-6b-prove/.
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

Write your full report, in Italian, to /home/user/exosuits/.superpowers/sdd/2026-12-24-m4p2-fabbricarlo-e-la-stazione/task-6b-report.md, early, and keep it current as you go: what you implemented; what you tested and the results; TDD evidence (RED: command and failing output, and why it was expected; GREEN: command and passing output); the end-of-task commands with their outputs (the JUnit count per variant, the four run_gametests.sh lines, the check scripts); files changed; self-review findings; issues or concerns.

Then reply with ONLY (under 15 lines): Status (DONE | DONE_WITH_CONCERNS | BLOCKED | NEEDS_CONTEXT); commits (short SHA and subject); a one-line test summary; your concerns, if any; the report path. If BLOCKED or NEEDS_CONTEXT, put the specifics in the reply itself.
