You are implementing Task 5: "Il segnaposto intero e il pilota nell'abitacolo", of the plan docs/superpowers/plans/2026-12-11-m4p1-pesante-dentro-e-fuori.md, for the Minecraft mod "Redstone Exoframes" (four variants: 1.20.1-forge, 1.20.1-fabric, 1.21.1-fabric, 1.21.1-neoforge).

## Task Description

Read your task brief first: /home/user/exosuits/.superpowers/sdd/2026-12-11-m4p1-pesante-dentro-e-fuori/task-5-brief.md
It opens with the plan header, whose Global Constraints bind you; the rest of the header is background. Your task is the Task 5 section after the line of dashes, with its full text from the plan, and the exact values to use verbatim. Read the plan's other tasks only if the brief points you to them; never read the whole plan for requirements.

## Context

- This is the first task of the second half of piece 4p-1 of the heavy exoframe ("il pesante"), decided in the design docs/superpowers/specs/2026-12-11-exoframe-pesante-design.md (§2.5, §3.2, §4.5, §6.1 and §10.3 for this task). The first half (Tasks 1a-1d, 2-4 and the first merge) is on `main`: the build on both sides, the heavy_exoframe type, the generated placeholder (tools/art/heavy_placeholder.py), m4p1_shots.sh run A, the codec, the placed frame, exit/death/entry/pick-up and the item. Read the code at HEAD where you need it.
- Since the plan was written, the first merge changed two things you build on: (1) design §4.5 now says that where a face of a `p2` box lies on the same plane as a face of another bone drawn together with it and overlaps it, that `p2` face is inset by exactly 0.05 px (four planes today, named in `COPLANAR_FACES` of the generator and in `HeavyPlaceholderGeometryTest`; the cell tunnel walls stay coplanar, design §4.5 says why). The full shape keeps that rule: after you build it, look for NEW overlapping coplanar faces between bones drawn together (the scripts the gate used are in /home/user/exosuits/.superpowers/sdd/2026-12-11-m4p1-pesante-dentro-e-fuori/task-1d-prove/dopo-D4/: coplanar.py and exposed.py; run them with `python3 -I` from outside the repository), inset the `p2` faces the rule covers, and extend the named exception in the test; report any other overlapping coplanar pair you find. (2) tools/client/m4p1_shots.sh no longer has the `mosso` check (in creative the game never writes "moved wrongly"), and in "checks only" mode a missing log-check.txt is a problem.
- Two minor findings of an earlier review land here because this task rewrites HeavyPlaceholderGeometryTest: (a) a test that the cubes of each bone fill its envelope except the voids of design §4.5 (the cell tunnel and, from this task, the hand, forearm, cockpit and window rules), if it can be written exactly from the generator's tables; if not, say why in the report; (b) static final collections filled in a @BeforeAll method in HeavyPlaceholderGeometryTest: build them once, immutable, without mutable static state. (GlowMaskTest has the same pattern but is not in your file list: leave it.)
- The client reads the build only from the torso placeholder (`SuitSize.build`) and from the entity type (`ExoframeEntity.build`), never from its own state (DEC-23 of the plan): `PilotPose.hiddenParts` takes it from the `SuitView` it is given.
- Repository: /home/user/exosuits, branch m4p1-pesante, BASE 9212c74610f5e45ed9219ae18fc460f42fcaa499. Work on that branch in that checkout; commit, but do not push (the coordinator pushes). Never amend: fix a commit with a new one.
- Starting counts: 462 JUnit and 295 game tests per variant; after this task 466 JUnit and 295 game tests per variant, as the brief says.
- Steps 4-5 run the real client (m4p1_shots.sh on 1.21.1-neoforge, then 1.20.1-forge; m3a_shots.sh on 1.21.1-neoforge). xdotool, glxinfo and the Mesa drivers are installed in this container; if one is missing: `apt-get install -y xdotool mesa-utils libgl1-mesa-dri`. For a run longer than about ten minutes, start it in the background with its output to a file and wait with `timeout 590 tail --pid=<PID> -f /dev/null`, repeated; never end your turn while a run is going. Keep run folders in the session scratchpad.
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

Write your full report, in Italian, to /home/user/exosuits/.superpowers/sdd/2026-12-11-m4p1-pesante-dentro-e-fuori/task-5-report.md, early, and keep it current as you go: what you implemented; what you tested and the results; TDD evidence (RED: command and failing output, and why it was expected; GREEN: command and passing output); the end-of-task commands with their outputs (the JUnit count per variant, the four run_gametests.sh lines, the check scripts); files changed; self-review findings; issues or concerns.

Then reply with ONLY (under 15 lines): Status (DONE | DONE_WITH_CONCERNS | BLOCKED | NEEDS_CONTEXT); commits (short SHA and subject); a one-line test summary; your concerns, if any; the report path. If BLOCKED or NEEDS_CONTEXT, put the specifics in the reply itself.
