You are implementing Task 6: "L'oggetto in mano, il braccio in prima persona e la testa della tuta", of the plan docs/superpowers/plans/2026-12-11-m4p1-pesante-dentro-e-fuori.md, for the Minecraft mod "Redstone Exoframes" (four variants: 1.20.1-forge, 1.20.1-fabric, 1.21.1-fabric, 1.21.1-neoforge).

## Task Description

Read your task brief first: /home/user/exosuits/.superpowers/sdd/2026-12-11-m4p1-pesante-dentro-e-fuori/task-6-brief.md
It opens with the plan header, whose Global Constraints bind you; the rest of the header is background. Your task is the Task 6 section after the line of dashes, with its full text from the plan, and the exact values to use verbatim. Read the plan's other tasks only if the brief points you to them; never read the whole plan for requirements.

## Context

- This is the second task of the second half of piece 4p-1 of the heavy exoframe ("il pesante"), decided in the design docs/superpowers/specs/2026-12-11-exoframe-pesante-design.md (§3.2, §3.5, §6.1, §10.3 and §10.4 for this task). The first half is on `main`; Task 5 (just before you) built the full placeholder of the heavy (hand, forearm, cockpit, window) in tools/art/heavy_placeholder.py and the three generated files, and made `PilotPose.hiddenParts` follow the build of the `SuitView`. Read the code at HEAD where you need it.
- What Task 5 changed that the brief cannot know:
  - The hand has the design's numbers. The forearm's `p2` boxes are inset by 0.05 px on three faces from the wrist to the elbow (design §4.5, the inset rule; `COPLANAR_FOREARM` in the generator, named in `HeavyPlaceholderGeometryTest`): the inner side at x -5.8 instead of -5.75, the back at z 1.95 instead of 2, the elbow step at y 17.8 instead of 17.75 (mirrored on the left arm). Below the wrist `p2` keeps the design's limits. If a value the brief gives for the hand (the 12 cubes the cut at 14.25 takes, the palm centre, the grip point at least 0.25 from every face) differs at HEAD, check whether the difference comes only from those insets: if it does, use the value at HEAD and give both numbers and the reason in your report; if it does not, stop and report NEEDS_CONTEXT with the numbers you found. Never change the geometry to match a test value.
  - `tools/client/m4p1_shots.sh` run A now has the pilot step (`WINDOW_RECT`, `TORSO_RECT`, `PILOT_MIN`), proven on 1.21.1-neoforge and 1.20.1-forge only; its measured values for the two Fabric variants are missing next to the boxes. Your Step 5 runs the sequence on all four variants: if the pilot checks fail on a Fabric variant, report the numbers with your diagnosis and do not loosen a threshold to make it pass; when they pass, write the Fabric values next to the pilot boxes in the script's comments and in tools/client/README.md, like the values already there.
  - The sequence has no `mosso` check (in creative the game never writes "moved wrongly"), and with `M4P1_SOLO_CONTROLLI=1` a missing log-check.txt is a problem. Keep both. Every check you add must be able to fail in the runs it is used in (the plan's rule); say in the report how each new check fails (the brief names what each one rejects).
- One minor finding of an earlier review lands here because this task opens `SuitRendererImpl`: the log text at `compat/impl/client/SuitRendererImpl.java:153`, "Suit geometry has no bones named {}: skipped (logged once per session)", becomes "... skipped (logged once per session and per build)", as the class Javadoc (lines 55-56) already says. Same commit, no test needed. The three exhaustive switches on the build for the file names (`SuitModel.java:26-33` and `SuitRendererImpl.java:88-92`) stay as they are: `SuitModel` is not in your file list.
- Only if your Step 6 runs (it opens `tools/art/heavy_placeholder.py` and `HeavyPlaceholderGeometryTest`), three small findings of the Task 5 review land with it: (a) the docstring of `boxes()` lists the `inset_back()` step the code does; (b) the grid of `assertFillsItsShape` includes the inset planes of `COPLANAR_FACES` (add the inset envelope to its bounds), so that its Javadoc's claim that the grid alone is exact holds; (c) the two lines over 120 columns at `HeavyPlaceholderGeometryTest.java:175` and `:566` are wrapped. Any box you shrink keeps the inset rule of design §4.5 (rewritten after Task 5: read it before Step 6). If Step 6 does not run, leave these files alone.
- The mixin entry points take the build table from the player's view (`BuildLook.of(SuitLayer.suitView(player).build())`, DEC-23): the client never reads the build from its own state or config. No new mixin, no new event (the brief's Global Constraints).
- Repository: /home/user/exosuits, branch m4p1-pesante, BASE 69bb99d16fa39d844a7b4bd11550accddc85970c. Work on that branch in that checkout; commit, but do not push (the coordinator pushes). Never amend: fix a commit with a new one.
- Starting counts: 466 JUnit and 295 game tests per variant; after this task 474 JUnit and 295 game tests per variant, as the brief says.
- Step 5 runs the real client: `m4p1_shots.sh` on the four variants (runs A and B), then `m3d_shots.sh` on the four variants. xdotool, glxinfo and the Mesa drivers are installed in this container; if one is missing: `apt-get install -y xdotool mesa-utils libgl1-mesa-dri`. For a run longer than about ten minutes, start it in the background with its output to a file and wait with `timeout 590 tail --pid=<PID> -f /dev/null`, repeated; never end your turn while a run is going. Keep run folders in the session scratchpad, and put the evidence the report cites (the shots the brief asks you to look at, the measured boxes, the check outputs, the logs of the checks) in /home/user/exosuits/.superpowers/sdd/2026-12-11-m4p1-pesante-dentro-e-fuori/task-6-prove/.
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

Write your full report, in Italian, to /home/user/exosuits/.superpowers/sdd/2026-12-11-m4p1-pesante-dentro-e-fuori/task-6-report.md, early, and keep it current as you go: what you implemented; what you tested and the results; TDD evidence (RED: command and failing output, and why it was expected; GREEN: command and passing output); the end-of-task commands with their outputs (the JUnit count per variant, the four run_gametests.sh lines, the check scripts); files changed; self-review findings; issues or concerns.

Then reply with ONLY (under 15 lines): Status (DONE | DONE_WITH_CONCERNS | BLOCKED | NEEDS_CONTEXT); commits (short SHA and subject); a one-line test summary; your concerns, if any; the report path. If BLOCKED or NEEDS_CONTEXT, put the specifics in the reply itself.
