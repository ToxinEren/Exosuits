You are implementing Task 4: "Uscita, morte, ingresso e raccolta per corporatura, con l'oggetto `heavy_exoframe`", of the plan docs/superpowers/plans/2026-12-11-m4p1-pesante-dentro-e-fuori.md, for the Minecraft mod "Redstone Exoframes" (four variants: 1.20.1-forge, 1.20.1-fabric, 1.21.1-fabric, 1.21.1-neoforge).

## Task Description

Read your task brief first: /home/user/exosuits/.superpowers/sdd/2026-12-11-m4p1-pesante-dentro-e-fuori/task-4-brief.md
It opens with the plan header, whose Global Constraints bind you; the rest of the header is background. Your task is the Task 4 section after the line of dashes, with its full text from the plan, and the exact values to use verbatim. Read the plan's other tasks only if the brief points you to them; never read the whole plan for requirements.

## Context

- This is the seventh task of piece 4p-1 of the heavy exoframe ("il pesante"), decided in the design docs/superpowers/specs/2026-12-11-exoframe-pesante-design.md (§2.2, §3.3 and §6 for this task). Committed before you: Tasks 1a-1d (the build on the server, the second entity type heavy_exoframe, drawing per build and the placeholder, the Fabric-only mixin configuration, the gate in the real client), Task 2 (the build in the registry codec) and Task 3 (the placed frame: its type at the first tick, the realignment, the placed box and culling per build, `debug place heavy bare|scrap`, FramePlacement.place with the build's box). Read their code at HEAD where you need it.
- This task is the last of the three that close the design's rule that a heavy never turns into today's frame (§6): exit, death, entry and pick-up with the build's box, and the `heavy_exoframe` item. After it the piece may be merged in two halves (the plan's "Se si divide in due unioni"): that is the coordinator's job, not yours. The heavy item's recipe, creative tab entry and icon belong to the next piece (4p-2): the item stays out of ModCreativeTabs.
- Repository: /home/user/exosuits, branch m4p1-pesante, BASE 4638590eca606d106aedbf94176793af885c1384. Work on that branch in that checkout; commit, but do not push (the coordinator pushes).
- Starting counts: 462 JUnit and 290 game tests per variant (after Task 3); after this task 462 JUnit and 295 game tests per variant, as the brief says.
- Three findings from the review of Task 3, to fix in this task because it touches those files (no change of behaviour for today's frame):
  1. `GameTestKit.frameWithStowedBoots` (GameTestKit.java around lines 356-366) always spawns today's entity type: since Task 3 an entity whose type is not the record's build discards itself at its first tick (design §2.7), so a HEAVY state passed there would vanish. Fix: `spawnFrame(level, frameId, feet, 0f, state.build())`. Today's six call sites pass today's states and keep working.
  2. No game test lets a heavy_exoframe of the right type live past its first tick: in `HeavyFrameGameTests.assertReplaced` (around line 602) give the recreated entity its tick (`back.tick()`) and assert it stays (`!back.isRemoved()` and `level.getEntity(frameId) == back`); it covers both directions on the four variants. The game-test count does not change.
  3. `HeavyFrameGameTests.java` lines 62-63: the class Javadoc wraps badly; reflow the paragraph.
- The mod's player-facing text is English only (lang/en_us.json; there is no other language file): the new line uses the text of the brief's "Testi" section.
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

Write your full report, in Italian, to /home/user/exosuits/.superpowers/sdd/2026-12-11-m4p1-pesante-dentro-e-fuori/task-4-report.md, early, and keep it current as you go: what you implemented; what you tested and the results; TDD evidence (RED: command and failing output, and why it was expected; GREEN: command and passing output); the end-of-task commands with their outputs (the JUnit count per variant, the four run_gametests.sh lines, the check scripts); files changed; self-review findings; issues or concerns.

Then reply with ONLY (under 15 lines): Status (DONE | DONE_WITH_CONCERNS | BLOCKED | NEEDS_CONTEXT); commits (short SHA and subject); a one-line test summary; your concerns, if any; the report path. If BLOCKED or NEEDS_CONTEXT, put the specifics in the reply itself.
