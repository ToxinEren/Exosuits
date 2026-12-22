You are implementing Task 1d: "Il cancello nel client vero", of the plan docs/superpowers/plans/2026-12-11-m4p1-pesante-dentro-e-fuori.md, for the Minecraft mod "Redstone Exoframes" (four variants: 1.20.1-forge, 1.20.1-fabric, 1.21.1-fabric, 1.21.1-neoforge).

## Task Description

Read your task brief first: /home/user/exosuits/.superpowers/sdd/2026-12-11-m4p1-pesante-dentro-e-fuori/task-1d-brief.md
It opens with the plan header, whose Global Constraints bind you; the rest of the header is background. Your task is the Task 1d section after the line of dashes, with its full text from the plan, and the exact values to use verbatim. Read the plan's other tasks only if the brief points you to them; never read the whole plan for requirements.

## Context

- This is the fourth task of piece 4p-1 of the heavy exoframe ("il pesante"), decided in the design docs/superpowers/specs/2026-12-11-exoframe-pesante-design.md (§6.1, with §10.1-§10.4 for the rules of the real client). It is the gate of design §6.1: the seams of Tasks 1a (cafec5d: the build on the server and the heavy_exoframe type), 1b (3dcd7dc: drawing per build and the placeholder) and 1c (35dd0bc: the Fabric-only mixin configuration with three hooks that change nothing yet), never seen running, now in the real client on the four variants, with run A of tools/client/m4p1_shots.sh, then m3a_shots.sh and m4d_shots.sh as they were. If the gate does not pass on a variant, follow the brief's stop rule and report BLOCKED with the evidence: do not fix the seams yourself.
- Read the client tools' README (tools/client/README.md) and the existing sequences you copy from before writing m4p1_shots.sh. One real client, Gradle build or dedicated server at a time.
- Intermediate states that the plan leaves to later tasks are not defects of this task and must not fail your checks: the pilot's hidden parts still follow today's rule (Task 5); the held item, the first-person arm numbers and the head limit are today's for the heavy (Task 6); the reach is the game's (Task 7); the station preview draws the heavy as today's frame (4p-2); after a world reload or a pickup a heavy may still become today's frame (Tasks 2-4).
- One extra check the coordinator asks for (the review of Task 1b): the placeholder has coplanar faces between bones drawn together, which may flicker in the real client: the front of the torso at z = -5 (pieceTorso p1 and p2, primary and secondary colours), the back of the body at z = 4,75 (frameBody and pieceTorso p2), the outer side of each arm at x = +-9,5 (frame arm and piece arm p2), the soles at y = 0 (frame leg and piece leg p2). On the placed heavy (still, no arm sway), on 1.21.1-neoforge, take two shots of the same view a second or more apart, from the front, the back and one side, and compare them pixel by pixel; also look at them. Report in a separate section whether flicker shows on those planes (the differing pixels, where, and the shot paths). Do not change the placeholder: the coordinator decides. This check is not part of m4p1_shots.sh unless the brief already asks for it.
- Repository: /home/user/exosuits, branch m4p1-pesante, BASE 6f3bb47fcc108b21cc889d767e45d326e69f38da. Work on that branch in that checkout; commit, but do not push (the coordinator pushes).
- Starting counts: 458 JUnit and 286 game tests per variant; after this task the same 458 and 286 (this task adds tools and runs, no JUnit or game tests).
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

Write your full report, in Italian, to /home/user/exosuits/.superpowers/sdd/2026-12-11-m4p1-pesante-dentro-e-fuori/task-1d-report.md, early, and keep it current as you go: what you implemented; what you tested and the results; TDD evidence (RED: command and failing output, and why it was expected; GREEN: command and passing output); the end-of-task commands with their outputs (the JUnit count per variant, the four run_gametests.sh lines, the check scripts); files changed; self-review findings; issues or concerns.

Then reply with ONLY (under 15 lines): Status (DONE | DONE_WITH_CONCERNS | BLOCKED | NEEDS_CONTEXT); commits (short SHA and subject); a one-line test summary; your concerns, if any; the report path. If BLOCKED or NEEDS_CONTEXT, put the specifics in the reply itself.
