You are implementing Task 3: "Il telaio piazzato", of the plan docs/superpowers/plans/2026-12-11-m4p1-pesante-dentro-e-fuori.md, for the Minecraft mod "Redstone Exoframes" (four variants: 1.20.1-forge, 1.20.1-fabric, 1.21.1-fabric, 1.21.1-neoforge).

## Task Description

Read your task brief first: /home/user/exosuits/.superpowers/sdd/2026-12-11-m4p1-pesante-dentro-e-fuori/task-3-brief.md
It opens with the plan header, whose Global Constraints bind you; the rest of the header is background. Your task is the Task 3 section after the line of dashes, with its full text from the plan, and the exact values to use verbatim. Read the plan's other tasks only if the brief points you to them; never read the whole plan for requirements.

## Context

- This is the sixth task of piece 4p-1 of the heavy exoframe ("il pesante"), decided in the design docs/superpowers/specs/2026-12-11-exoframe-pesante-design.md (§2.7, §3.3 and §6 for this task). Committed before you: Tasks 1a-1d (the build on the server, the second entity type heavy_exoframe, drawing per build and the placeholder, the Fabric-only mixin configuration, the gate in the real client with tools/client/m4p1_shots.sh) and Task 2 (the build in the registry codec, NbtKeys.BUILD). Read their code at HEAD where you need it.
- This task is the second of the three that close the design's rule that a heavy never turns into today's frame (§6): here, the placed frame's entity type follows the record's build at the first tick (an entity of the wrong type is discarded and the realignment recreates the right one), the placed box and culling per build, and `debug place heavy bare|scrap`. Exit, death, entry and pick-up per build are Task 4: nothing of it belongs here.
- Repository: /home/user/exosuits, branch m4p1-pesante, BASE 00b5380b587ae306f4470382cd0be130b6e7b426. Work on that branch in that checkout; commit, but do not push (the coordinator pushes).
- Starting counts: 462 JUnit and 287 game tests per variant (after Task 2); after this task 462 JUnit and 290 game tests per variant, as the brief says.
- One documentation finding from the review of Task 2, to fix in this task because it touches HeavyFrameGameTests: in `heavyRecordIsSavedAndReadBack` (HeavyFrameGameTests.java around lines 341, 358, 408, 417 and 428: the assertion labels and the Javadoc) "in the file" names what is checked through `GameTests.registryContents`, i.e. the tag the save writes in memory, not the file on disk; say "as saved" (or read the file's NBT, if you prefer to keep the words). The test's behaviour does not change.
- Step 5 runs the real client once (tools/client/client_shot.sh on 1.21.1-neoforge). xdotool, glxinfo and the Mesa drivers were installed in this container by an earlier task; if one is missing: `apt-get install -y xdotool mesa-utils libgl1-mesa-dri`.
- The mod's player-facing text is English only (lang/en_us.json; there is no other language file): the two new lines use the texts of the brief's "Testi" section.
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

Write your full report, in Italian, to /home/user/exosuits/.superpowers/sdd/2026-12-11-m4p1-pesante-dentro-e-fuori/task-3-report.md, early, and keep it current as you go: what you implemented; what you tested and the results; TDD evidence (RED: command and failing output, and why it was expected; GREEN: command and passing output); the end-of-task commands with their outputs (the JUnit count per variant, the four run_gametests.sh lines, the check scripts); files changed; self-review findings; issues or concerns.

Then reply with ONLY (under 15 lines): Status (DONE | DONE_WITH_CONCERNS | BLOCKED | NEEDS_CONTEXT); commits (short SHA and subject); a one-line test summary; your concerns, if any; the report path. If BLOCKED or NEEDS_CONTEXT, put the specifics in the reply itself.
