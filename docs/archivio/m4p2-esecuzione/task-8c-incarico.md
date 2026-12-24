You are implementing Task 8c: "Rientrare, arrivare, riapparire", of the plan docs/superpowers/plans/2026-12-24-m4p2-fabbricarlo-e-la-stazione.md, for the Minecraft mod "Redstone Exoframes" (four variants: 1.20.1-forge, 1.20.1-fabric, 1.21.1-fabric, 1.21.1-neoforge).

## Task Description

Read your task brief first: /home/user/exosuits/.superpowers/sdd/2026-12-24-m4p2-fabbricarlo-e-la-stazione/task-8c-brief.md
It is your requirements, with the exact values to use verbatim. It opens with the plan header: its Global Constraints bind you, and its section "Nomi, numeri e testi comuni" holds the names, types, numbers, texts, steps and measures your task refers to. Your task is the Task 8c section after the last line of dashes. Read the plan's other tasks only if the brief points you to them.

## Context

- This task was added after a deep re-read of the finished code. The findings in full, each with a second reader's verdict and judgement of the remedy, are in /home/user/exosuits/.superpowers/sdd/2026-12-24-m4p2-fabbricarlo-e-la-stazione/onda/rilievi-codice.md (in Italian; bytecode offsets included). You fix partita-1 (step 1), partita-3 (step 2), client-1 (step 3), and write the test for partita-2 (step 4). mondo-1 and the rest of partita-2 stay as they are. Design §12.14 is the requirement; where the findings file proposes something else, §12.14 holds. The findings were read in the code, not seen in the game: check each premise before you rely on it, and say so in the report if one is wrong.
- **The machine.** When you start, a client run of the coordinator may still be finishing on 1.20.1-forge. Until the last line of <scratchpad>/m4p2/t9/corse/diario.txt says `1.20.1-forge fermato prima di ...` you must not change anything under `src/` in the checkout (that run compiles it) and must not start Gradle, a client or a server: read and prepare meanwhile. It should be over within a few minutes.
- **Others at work.** Another agent fixes `tools/client/` in a clone of its own, and a third writes docs/test-in-gioco/m4p2-pesante-banco-e-stazione.md, untracked in this checkout: never stage, move or edit that file, and never touch `tools/`. The coordinator may commit `docs/memoria/` and `docs/superpowers/` on this branch while you work: do not be surprised if HEAD moves by such a commit.
- Facts for step 1. `FrameEntry.stepOut` already has the condition (`SuitSize.standingBox(build, frame).contains(player.getEyePosition())`). The client sends the hit point relative to the entity's feet; with the eyes inside the box the game's hit point is the eyes themselves (`ProjectileUtil.getEntityHitResult`), so the test's click uses the eye position minus the frame's feet. `GameTestKit` has the click helpers; `exitInAShaftStaysInPlace` builds a shaft three blocks high, which is not enough for the heavy. A frame with no cell cannot be entered from outside, so the no-cell case takes the cell away while the frame is worn (or wears a record without one, as `wearFrameAt` allows).
- Facts for step 2. `dimensionChangeRestartsTheWindow` in `EnergyGameTests` changes level with `setServerLevel` inside one server tick, and puts it back in a `finally`. `player.getDimensions(Pose.SWIMMING)` exists on both game versions and already carries the suit's scale. The tick runs before the game's own tick of the player (`TickEvent.PLAYER_PRE`), which is where the pose is chosen again (`updatePlayerPose`). `ServerPlayer.teleportTo(ServerLevel, ...)` is what `FrameEntry` uses already; right after a portal the client has not confirmed the portal's own teleport yet, and two teleports in a row must not leave the player stuck or bounce him back: that is what trial (b) of step 5 is for, so look at the player's position again a few seconds after the arrival, and make him walk.
- Facts for step 3. `Entity.load` reads the UUID before it calls `readAdditionalSaveData` on the four jars. Structures can create entities on worldgen threads, where the registry must not be read: hence the thread check. The registry can now be read earlier than before, while the server prepares the spawn chunks: check that nothing in `FrameStateAccess.placed` depends on something set up later (server started events, config), and that is what trial (c) of step 5 is for. `CellGameTests` and `RepairGameTests` have comments on an entity being bare until its first tick: they talk about entities made with the constructor or by the tests; correct only what becomes false.
- **Throwaway client sequences.** `tools/client/client_shot.sh` and `tools/client/README.md` explain the steps (`@tieni`, `@click`, commands sent to the server, the logs it keeps); docs/memoria/trappole.md and docs/memoria/come-si-fa.md have the known traps of the client runs. Every command goes through `execute store success` and a result of 0 stops the run. The local server's log has the answers of `data get`. For the portal: fill the obsidian ring, then the inside with `minecraft:nether_portal[axis=x]`; in survival the trip takes 80 ticks inside, in creative 1; the first visit generates the Nether around the arrival, so wait long enough before reading the position. Keep your scripts and folders outside the repository, in your run folder.
- Keep the order: tests first, red seen, then the fix. One full `bash tools/run_gametests.sh <variant>` on one variant is enough for the red of the three world tests together; all four at the end.
- docs/compat.md: only the lines that this change makes false (for example a sentence saying that a frame read back from disk takes its look at the first tick, or the list of refusals when entering). New limits and player-facing notes are for a later task.
- The spec behind the plan is docs/superpowers/specs/2026-12-11-exoframe-pesante-design.md, §12 "Le decisioni della 4p-2" and §6.2 (with its block "Prove che con il difetto devono essere rosse"). Where §12 and an earlier section disagree, §12 holds. The reconnaissance docs/superpowers/specs/ricognizioni/2026-12-24-m4p2.md has the map of the code with file and line.
- Repository: /home/user/exosuits, branch m4p2-banco, BASE 679e2962810c55597eb664cc075cb4edd207cb0d. Work on that branch in that checkout; commit, but do not push (the coordinator pushes). Never amend: fix a commit with a new one.
- Counts, per variant: before this task 501 JUnit and 312 game tests; after it 502 JUnit and 315 game tests.
- Commit at clean points if the task is long, and keep your report file current as you go, so that a stopped task can be resumed from your commits and your report. Batch commands to keep your turns few.
- Real client and dedicated server: xdotool, glxinfo and the Mesa drivers are installed. For a run longer than about ten minutes, start it in the background with its output to a file and wait with `timeout 590 tail --pid=<PID> -f /dev/null`, repeated; never end your turn while a run is going. Stop only processes you started. Keep run folders under <scratchpad>/m4p2/t8c/, and put the evidence the report cites (verdict lines, measures, the shots a later task or the coordinator needs) in /home/user/exosuits/.superpowers/sdd/2026-12-24-m4p2-fabbricarlo-e-la-stazione/task-8c-prove/.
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

Write your full report, in Italian, to /home/user/exosuits/.superpowers/sdd/2026-12-24-m4p2-fabbricarlo-e-la-stazione/task-8c-report.md, early, and keep it current as you go: what you implemented; what you tested and the results; TDD evidence (RED: command and failing output, and why it was expected; GREEN: command and passing output); the end-of-task commands with their outputs (the JUnit count per variant, the four run_gametests.sh lines, the check scripts); files changed; self-review findings; issues or concerns.

Then reply with ONLY (under 15 lines): Status (DONE | DONE_WITH_CONCERNS | BLOCKED | NEEDS_CONTEXT); commits (short SHA and subject); a one-line test summary; your concerns, if any; the report path. If BLOCKED or NEEDS_CONTEXT, put the specifics in the reply itself.
