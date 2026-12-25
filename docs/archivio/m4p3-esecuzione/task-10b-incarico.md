You are implementing Task 10: "Il pilota accovacciato scende con la tuta, seconda metà", of the plan docs/superpowers/plans/2026-12-24-m4p3-l-arte-del-pesante.md, for the Minecraft mod "Redstone Exoframes" (four variants: 1.20.1-forge, 1.20.1-fabric, 1.21.1-fabric, 1.21.1-neoforge).

## Task Description

Read your task brief first: /home/user/exosuits/.superpowers/sdd/2026-12-24-m4p3-l-arte-del-pesante/task-10b-brief.md
It is your requirements, with the exact values to use verbatim. It opens with the plan header: its Global Constraints bind you, and its section "Nomi, numeri e testi comuni" holds the names, types, numbers, fingerprints and measures your task refers to. Your task is the Task 10 section after the last line of dashes. Read the plan's other tasks only if the brief points you to them.

## Context

- **Two halves.** Steps 1 and 2 (the Java, with its tests, the lines of docs/compat.md and its commit) do not wait for the real art and come first; Steps 3 to 5 (the check `accovacciato` in the real client) come after the art is in the game and its thresholds are measured. **This dispatch is the SECOND half**: Steps 3 to 5. The first half is done and is in your checkout (`crouchDownPx` and `crouchBackPx` in `client/BuildLook`, the four methods of `client/PilotPose`, `SuitLayer`), with its report in /home/user/exosuits/.superpowers/sdd/2026-12-24-m4p3-l-arte-del-pesante/task-10-report.md. Nothing in src/ changes for good in this half: the red run needs the two numbers at zero for one build, then `git checkout -- <the file>`.
- Where this fits: crouching, the suit is drawn three times larger than the player, so its bust comes down three times as much; the pilot inside does not, and with the real art their head comes out of the suit's neck. The remedy of design §14.13: while crouching the pilot moves rigidly with the suit's bust, 4.931 pixels down and 5.753 towards the back, in the player model's space. Today's frame has both numbers at zero and must not change by a bit.
- Read design §14.13 and RV (controlli.md) §5 whole; RP (prove.md) §5 for the two views of the check. client/PilotPose with its test is where the raise of the pilot already lives; SuitLayer draws the suit inside the player's render, so what is applied to the pilot's pose stack must be undone for the suit, and the item in the hand must stay in the suit's fist (handShiftPx).
- The order of the calls: onScale raises the pilot, then applies the crouch; SuitLayer.render undoes it around SuitDraw.draw with its own push and pop; onBeforeHand carries the item. SuitDraw is not touched. isCrouching() is what the game itself uses to pick the crouching pose of the model: check that the three places read the same condition, also for a player seen by somebody else.
- With `STANDARD`, crouched or not, and with `HEAVY` standing, no method may call anything on the PoseStack: the test wants the matrix equal to the bit.
- The two methods of PilotPose without callers (raise(PoseStack), and beforeHandTransform/afterHandTransform without a BuildLook) go away here; confirm with `graphify callers` that nothing calls them.
- m4p1_shots.sh: the steps, the names of the shots and the numbers of the two reds are in the brief. CROUCH_RECT is computed (50x47+455+306): take the measured one on 1.21.1-neoforge if it is within ROW_TOL, and explain a larger distance. Measure both views inside TORSO_RECT: outside it the arms of the suit, which swing from shot to shot, would widen the box even with the right remedy. The player of the runs has thin arms and an empty second layer on the head: without the remedy 288 pixels from behind (never 392), zero to eight with it. A pilot that only goes down, without moving back, may still pass the front view: PilotPoseTest is what stops it.
- Real client runs on 1.21.1-neoforge only: the red with both numbers at zero, the red with the sign of crouchBackPx changed, then the green. Shots in <scratchpad>/m4p3/corse/task10/. Three implementers share the machine, and only one heavy job (a Gradle build, a real client, a server) may run at a time: start each heavy command, in the background, through `bash /home/user/exosuits/.superpowers/sdd/2026-12-24-m4p3-l-arte-del-pesante/modelli/posto.sh <command> [arguments…]`, which waits for its turn, runs the command and returns its exit code. Never stop a process you did not start.
- Accepted, not to be fixed: without the torso and looking up from 35 degrees, crouched, the pilot's head comes out of the suit's back; another player behind sees it, and so does the wearer in third person from behind when they stand still and turn the look, because the body stays back (§14.13, last point).
- **One shot more than the brief says, decided by the coordinator**: `china-pugno`, the heavy crouched with the sword in the right hand and the pickaxe in the left, looked at and not measured. Nothing else shows the third place that asks `isCrouching()` (`PilotPose.onBeforeHand`, the item in the fist): if it were wrong the items would hang 4.931 pixels below the fists and 5.753 behind them. Take it at the end of step 10 of run A, next to `china-oggi` and before `$W scrap`, with the heavy still on, from a point of view where both fists are seen (`pugno-fronte` is the nearest one: try it with the feet and the look of that step, crouched with `@tieni shift 4 china-pugno 3`), and look at it next to `pugno-fronte`. So the names to add to `shots_a` are eight, and the shots of m4p1 go from 25 to 33.
- The reports of the first half and of the row sequence say what the real client showed on the placeholder; the art is in the game now, and the thresholds of m4p1 are those that the task on the measures wrote. `TORSO_RECT` follows from the new `WINDOW_RECT` and is 66x377+447+0, the same rectangle the study used for its numbers.
- At the same time, in another clone, another implementer adds one step to run C of the same script (a boat placed at the edge of the heavy's reach) and one line to the table of the expected `Aim` lines, with the sentences that describe them; a third one is finishing `m4p3_shots.sh` and its rows of the README. The coordinator merges the three by hand: keep to run A, to your check and to the sentences this task makes false, and do not reflow or move anything else.
- The spec behind the plan is docs/superpowers/specs/2026-12-11-exoframe-pesante-design.md, §14 "Le decisioni della 4p-3". Where §14 and an earlier section disagree, §14 holds. The studies the brief cites are in docs/superpowers/specs/ricognizioni/2026-12-24-m4p3/ of your checkout: RG is generatore.md, RV controlli.md, RS strumenti.md, RJ codice.md, RP prove.md, RC camera.md.
- Your checkout: <scratchpad>/m4p3/accovacciato-b, branch m4p3-accovacciato-b, BASE b969fcc352bbb0d589f199f73b34e5ce0c41eead. Work on that branch in that checkout; commit, but do not push (the coordinator pushes). Never amend: fix a commit with a new one. If the shell's folder moves, use absolute paths.
- /home/user/exosuits is the checkout of the coordinator: never change anything there, except your report and your evidence folder under .superpowers/sdd/2026-12-24-m4p3-l-arte-del-pesante/.
- Counts, per variant: before this task 514 JUnit and 316 game tests; after it 514 JUnit and 316 game tests.
- Commit at clean points if the task is long, and keep your report file current as you go, so that a stopped task can be resumed from your commits and your report. Batch commands to keep your turns few.
- Keep temporary files under <scratchpad>/m4p3/t10b/, and put the evidence the report cites in /home/user/exosuits/.superpowers/sdd/2026-12-24-m4p3-l-arte-del-pesante/task-10b-prove/.
- The repository has a code graph from graphify in graphify-out/, committed: for structural questions about the code use it before grep or raw reads (`graphify def NAME`, `graphify callers NAME`, `graphify outline FILE`, `graphify tests NAME`, `graphify query "..."`; `graphify section "<heading>"` for a document's section), run from your checkout. Do not run `graphify update .` and do not stage, commit or change anything under graphify-out/.

## Rules that bind you (besides the brief's Global Constraints)

- One Gradle build, real client or dedicated server at a time on this machine (4 cores, 15 GB). Long commands in the foreground with the longest timeout (600000 ms) and output to a file whose tail you read; past ten minutes, in the background with output to a file, polled. EXO_ACCEPT_EULA=true accepts Minecraft's EULA for the local test server (the owner consented for cloud runs).
- Commits are signed by the environment: never --no-verify, never -c commit.gpgsign=false, never an identity set by hand. Stage files with explicit paths. End the commit message with the attribution lines your environment gives you.
- Code comments and Javadoc in Italian with ASCII apostrophes; identifiers, exceptions, assertion messages and log text in English (but under tools/ the messages of scripts are in Italian, like those already there); comments cite the design ("design exoframe pesante §2.3"), never the plan, a task, a ledger, a review or a ruling.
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

Write your full report, in Italian, to /home/user/exosuits/.superpowers/sdd/2026-12-24-m4p3-l-arte-del-pesante/task-10b-report.md, early, and keep it current as you go: what you implemented; what you tested and the results; TDD evidence (RED: command and failing output, and why it was expected; GREEN: command and passing output); the end-of-task commands with their outputs (the JUnit count per variant, the four run_gametests.sh lines, the check scripts); files changed; self-review findings; issues or concerns.

Then reply with ONLY (under 15 lines): Status (DONE | DONE_WITH_CONCERNS | BLOCKED | NEEDS_CONTEXT); commits (short SHA and subject); a one-line test summary; your concerns, if any; the report path. If BLOCKED or NEEDS_CONTEXT, put the specifics in the reply itself.
