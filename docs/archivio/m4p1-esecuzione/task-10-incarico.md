You are implementing Task 10: "Testi, documenti, checklist e riporti", of the plan docs/superpowers/plans/2026-12-11-m4p1-pesante-dentro-e-fuori.md, for the Minecraft mod "Redstone Exoframes" (four variants: 1.20.1-forge, 1.20.1-fabric, 1.21.1-fabric, 1.21.1-neoforge).

## Task Description

Read your task brief first: /home/user/exosuits/.superpowers/sdd/2026-12-11-m4p1-pesante-dentro-e-fuori/task-10-brief.md
It opens with the plan header, whose Global Constraints bind you; the rest of the header is background. Your task is the Task 10 section after the line of dashes, with its full text from the plan, and the exact values to use verbatim where the decisions below do not change them. Read the plan's other tasks only if the brief points you to them; never read the whole plan for requirements.

## Context

- This is the last task of piece 4p-1 of the heavy exoframe ("il pesante"), decided in the design docs/superpowers/specs/2026-12-11-exoframe-pesante-design.md. The piece goes to `main` in two unions: the first half (Tasks 1a-4) is already there, with its checklist, README and §11 of the design written; the second half (Tasks 5-9, on this branch, to be merged after this task and the final review) added the full placeholder, the pilot in the window, the item in the heavy's fist, its first-person arm (K 1,3), the head limit (at most 20 degrees down), the reach (5.75 on blocks, 4.5 on entities), run C of `m4p1_shots.sh` (the reach course in survival) and new reference shots. So the files the brief says to create exist: this task updates them to the whole 4p-1. Read them at HEAD.
- **The owner answered the design's questions on 18/12** (design §3.12, in bold under each question; §11's last bullets). What changes for this task:
  - question 4 (the box): "you decide"; it stays 0.8 x 4.95 blocks. Not a question any more.
  - question 5 (the reach): 4.5 on entities (was 3.85), done in Task 7; blocks 5.75. So the low targets, a rabbit included, are hit standing: the checklist checks it on a real server, standing and crouched (design §11: on Fabric 1.20.1, in the ticks where client and server disagree on the pose and one of them crawls, the server may refuse a hit silently; the checklist can say it as something to note, not a failure).
  - question 6 (the pilot): visible in the window without the torso piece, as now.
  - question 9 (the third-person camera): farther for the heavy, in a later part: it goes in "Cosa non c'e' ancora", not among the questions.
  - question 11 (the first-person arm): stays as it is, K 1,3.
  - question 7 (how to get it): the recipe comes in a later part: six iron blocks, two copper blocks, one redstone block at the crafting table (`BCB` / `BRB` / `BCB`), confirmed by the owner on 18/12.
  So section 11 of the checklist ("Domande per il proprietario") no longer asks these questions; if a question remains (or none), write it as such, with the owner's answers noted where a step looks at their result.
- What the checklist must also cover, from earlier reviews: the wrist of the placed heavy seen from behind and the elbow step seen from below (design §4.5: the placeholder's faces on the same plane that remain); the pilot with the helmet or the arms but without the torso piece; the item in the heavy's fist seen from behind, from the front and from three quarters (the cloud shots on the placeholder show little of it); the grey strip of the wrist between the hand and the pieces in first person (expected, design §4.5). Lines 27 and 30 of the checklist today (the pilot rule and "no hand, cockpit or window yet") describe the first half: they change.
- Other small findings that land here (line numbers approximate):
  (a) the Javadoc of `src/main/java/com/toxineren/exoframes/client/AimLog.java` cites "DEC-39", a decision number that no committed document defines: remove the number and keep the reason in words (this file joins your list for this one change);
  (b) `docs/compat.md`, the entry on `GameRenderer.pick` and other mods' mixins: "a priorita' uguale il primo applicato" is stated as a Mixin rule but was measured only with the test configuration listed after the mod's own, in the same mod: mark it [dedotto] or narrow it to what was measured;
  (c) `docs/compat.md`, about line 312 ("moved wrongly"): still true for creative, but run C now checks it in survival; make it say both;
  (d) `tools/README.md`, about line 13, and the indices: bring them up to today's checks and sequences;
  (f) `tools/client/README.md` (it joins your list for these two values): the m3d inventory count (10782 written as the documented minimum, 10779 measured on both 1.21.1 variants on 22/12; it is not a threshold) and the m4c times in "Quanto dura" (343-375 s written, 433-492 s measured on 22/12): write what was measured;
  (e) an earlier note asked to reword "the line (b)" of design §11: there is no "(b)" there now; skip it unless you find it.
- Design §11 already has the facts of the first half and one bullet for each of Tasks 5-8. Step 6 completes it: the measured facts of the second half (the boxes and thresholds of `m4p1_shots.sh` fixed in Tasks 5-9 and the times of runs A, B and C, from `tools/client/m4p1_shots.sh`, tools/client/README.md and the reports of Tasks 8 and 9 in /home/user/exosuits/.superpowers/sdd/2026-12-11-m4p1-pesante-dentro-e-fuori/), and the second deviation from the letter of the design (Decision 13 of the plan, in the brief: the item in the fist is looked at in the shots at pitch 35 and not measured); the first deviation is already there. Add one line for a finding of Task 9: a dark pixel `#320032` at (354, 414) of `indossato-pesante` on 1.21.1-neoforge, seen once on 18/12 and gone in the four variants' shots of 22/12; the deduced cause (an edge of a face sampling the neighbouring patch in the placeholder's atlas) was not reproduced, so the real art (4p-3) must be looked at for it. Do not repeat what §11 or §4.5 already says; no other part of the design changes.
- The checklist is followed to the letter by the assistant on the owner's computer, who cannot ask questions (see `docs/memoria/come-si-fa.md`, "Checklist PC", for its rules and form); a reviewer will verify it step by step against the code after your task, so name in your report, for each expectation, the code line that makes it true.
- Repository: /home/user/exosuits, branch m4p1-pesante, BASE 0eb71bb82d046686710e7afd7ae6edd5e0fcee90. Work on that branch in that checkout; commit, but do not push (the coordinator pushes). Never amend: fix a commit with a new one.
- Counts: 481 JUnit and 296 game tests per variant, before and after this task (`README.md` states them).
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

Write your full report, in Italian, to /home/user/exosuits/.superpowers/sdd/2026-12-11-m4p1-pesante-dentro-e-fuori/task-10-report.md, early, and keep it current as you go: what you implemented; what you tested and the results; TDD evidence (RED: command and failing output, and why it was expected; GREEN: command and passing output); the end-of-task commands with their outputs (the JUnit count per variant, the four run_gametests.sh lines, the check scripts); files changed; self-review findings; issues or concerns.

Then reply with ONLY (under 15 lines): Status (DONE | DONE_WITH_CONCERNS | BLOCKED | NEEDS_CONTEXT); commits (short SHA and subject); a one-line test summary; your concerns, if any; the report path. If BLOCKED or NEEDS_CONTEXT, put the specifics in the reply itself.
