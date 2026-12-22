You are implementing Task 1c: "Il cancello, la configurazione dei mixin solo di Fabric", of the plan docs/superpowers/plans/2026-12-11-m4p1-pesante-dentro-e-fuori.md, for the Minecraft mod "Redstone Exoframes" (four variants: 1.20.1-forge, 1.20.1-fabric, 1.21.1-fabric, 1.21.1-neoforge).

## Task Description

Read your task brief first: /home/user/exosuits/.superpowers/sdd/2026-12-11-m4p1-pesante-dentro-e-fuori/task-1c-brief.md
It opens with the plan header, whose Global Constraints bind you; the rest of the header is background. Your task is the Task 1c section after the line of dashes, with its full text from the plan, and the exact values to use verbatim. Read the plan's other tasks only if the brief points you to them; never read the whole plan for requirements.

## Context

- This is the third task of piece 4p-1 of the heavy exoframe ("il pesante"), decided in the design docs/superpowers/specs/2026-12-11-exoframe-pesante-design.md (§3.4, §6.1 and §10.2). The design's gate is split into four tasks: 1a (done, cafec5d: the build on the server and the second entity type), 1b (done, 3dcd7dc: drawing per build and the placeholder), 1c (this one: the Fabric-only mixin configuration, its packaging and the (e3) check of tools/check_jars.sh with its negative proofs, no real client), 1d (the gate in the real client). Nothing from 1d belongs here; the mixin's three hooks change nothing yet (their behaviour comes in a later task).
- Tasks 1a and 1b are committed: read their code at HEAD where you need it.
- One documentation finding from the review of Task 1b, to fix in this task because it touches docs/compat.md: docs/compat.md around line 208 and the Javadoc of compat/impl/client/SuitRendererImpl.java around line 55 say a missing bone is logged once per session; since there is one renderer per build, it is once per session and per build. Fix the sentence in docs/compat.md; the Javadoc line is in a file this task may touch only for that sentence.
- Repository: /home/user/exosuits, branch m4p1-pesante, BASE 9a0a97d17b4a119ddd6268ed6649389e5215f7a0. Work on that branch in that checkout; commit, but do not push (the coordinator pushes).
- Starting counts: 458 JUnit and 286 game tests per variant (after Task 1b); after this task the same 458 and 286, and `bash tools/check_jars.sh` → `OK jars` with the new (e3) check.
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

Write your full report, in Italian, to /home/user/exosuits/.superpowers/sdd/2026-12-11-m4p1-pesante-dentro-e-fuori/task-1c-report.md, early, and keep it current as you go: what you implemented; what you tested and the results; TDD evidence (RED: command and failing output, and why it was expected; GREEN: command and passing output); the end-of-task commands with their outputs (the JUnit count per variant, the four run_gametests.sh lines, the check scripts); files changed; self-review findings; issues or concerns.

Then reply with ONLY (under 15 lines): Status (DONE | DONE_WITH_CONCERNS | BLOCKED | NEEDS_CONTEXT); commits (short SHA and subject); a one-line test summary; your concerns, if any; the report path. If BLOCKED or NEEDS_CONTEXT, put the specifics in the reply itself.
