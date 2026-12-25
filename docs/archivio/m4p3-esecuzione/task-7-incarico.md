You are implementing Task 7: "La grafica nel gioco", of the plan docs/superpowers/plans/2026-12-24-m4p3-l-arte-del-pesante.md, for the Minecraft mod "Redstone Exoframes" (four variants: 1.20.1-forge, 1.20.1-fabric, 1.21.1-fabric, 1.21.1-neoforge).

## Task Description

Read your task brief first: /home/user/exosuits/.superpowers/sdd/2026-12-24-m4p3-l-arte-del-pesante/task-7-brief.md
It is your requirements, with the exact values to use verbatim. It opens with the plan header: its Global Constraints bind you, and its section "Nomi, numeri e testi comuni" holds the names, types, numbers, fingerprints and measures your task refers to. Your task is the Task 7 section after the last line of dashes. Read the plan's other tasks only if the brief points you to them.

## Context

- **One piece of what you need is still being written, in another clone: the checks of the generator.** That task creates `tools/art/heavy_design/checks.py` (with `SUIT_SCALE` and `PILOT_LIFT_PX`, one per line) and changes `tools/art/heavy.py`, `tools/art/selftest.py`, a few files of `tools/art/heavy_design/` and `tools/art/README.md`. The three files it writes do not change: same fingerprints. Everything else in your task does not wait for it. So:
  - Do first Step 1, Step 2 without `SuitScaleTest.heavyMatchesTheArtGenerator`, Step 3 (the files, the placeholder's script and test gone, `check_art.sh`), the reds on the real files, and Step 5, with the generator of your base. Until the checks are in your branch do not touch `SuitScaleTest`, `tools/art/README.md` nor the docstring of `tools/art/heavy.py`.
  - The checks arrive on the branch `m4p3-arte` of /home/user/exosuits. Look when you reach a natural pause: `git fetch -q /home/user/exosuits m4p3-arte && git cat-file -e FETCH_HEAD:tools/art/heavy_design/checks.py && echo there`. When they are there, `git merge --ff-only FETCH_HEAD` (you have no commit of your own yet, so it is a plain fast-forward, and your uncommitted changes stay; if git refuses because of a file you changed, `git stash`, merge, `git stash pop`). Write the new BASE in your report, full sha: the review starts from there.
  - Then the rest: `heavyMatchesTheArtGenerator` with its two reds, the sentences in `tools/art/`, and only then the end-of-task commands (Step 4) and the one commit.
  - If everything else is done and they are still not there, reply NEEDS_CONTEXT saying what is left: you will be resumed when they are in.
- Where this fits: until now the heavy frame wears a grey placeholder. The farther camera of the heavy (6 blocks instead of 4) and the code of the crouched pilot are already in the game: they came first because they do not depend on the art. The generator tools/art/heavy.py (earlier tasks of this part) writes the approved art; this task puts its three files in the game, removes the placeholder with its script and its test, and writes the Java test that guards the new geometry. The owner approved this art on 24 December, for intact pieces; the worn states were shown to them the same evening, they asked for a lighter broken state, were shown two versions and chose the one the generator writes ("Rotto A"): the art is approved in all four states.
- Read before you start: design §14.4, §14.5, §14.7, §14.14; RJ (codice.md) §1.1, §1.4, §2 whole, §3.2-§3.4; RV (controlli.md) §2.6 for the four boxes of the pilot and the exact rule of the window; RP (prove.md) §1.1 for what falls in m4p1 and why. The rules of RJ §2.4 carry the measured numbers of the real files.
- The files come from the generator, never from the package: `python3 -I tools/art/heavy.py --out <dir>`. The three fingerprints are those of gate step 6 in the brief's table; if they are not, stop and say so. The package's folder is not needed in this task.
- HeavyGeometryTest is written fresh in the style of ExoframeGeometryTest and of the test it replaces: same helpers where they fit, no exceptions left over from the placeholder. A rotated cube turns by (-rx, +ry, -rz) about its pivot in the file's coordinates: the two hand-written vertices are the only thing in the Java tests that sees a wrong sign, because every rotated cube turns about its own centre and its envelope stays the same either way. The mirror key rounds to 0.001: two cubes of the arms differ by 0.0001 in the approved file.
- brokenEyesAreNotRed uses the rule of the measure `luci` (tools/client/arm_measure.sh, lamp_mask): r over 0.2, g and b under 0.45 r, on the texels of the helmet's regions that are NOT in the mask. Its red comes AFTER Step 3, on the real files (with the placeholder's geometry no face of the helmet reaches those texels, and the test would stay green): write a throwaway atlas with BROKEN_EYE_RGB = (81, 13, 10) in your temporary folder, copy it over the resource, run the one test (its message names the texels (346, 898) and (347, 898)), put the right file back (git status short must show nothing unexpected).
- ExoframeGeometryTest, exo.py and the files of today's frame do not change by a byte. If you feel you must touch SuitRendererImpl beyond its Javadoc, SuitDraw, SuitBoneRules or GlowLayer, stop and say so: it would undo a decision about the final runs (§14.10).
- The Javadoc of SuitRendererImpl.UNLIT_COLOR (:231-234): the new numbers are in RJ §7 and §3.2 (a face turned up counts from R 239; the limits 0x39, 0x37, 0x34 up and 0x46 on a vertical face); keep it short, the colour stays 0x383838.
- The two client sequences (Step 5): run them one at a time, only when no other client, server or Gradle build is running (`pgrep -af 'exo.shot.tag|GradleWrapperMain|gradle-wrapper'`; never stop a process you did not start), with the shots in <scratchpad>/m4p3/corse/task7/<sequence>/1.21.1-neoforge/ (EXO_SHOT_DIR or what the sequence's header says). Leave that folder complete, with the logs: the next task takes its measured values from it. The expected KOs in m4p1 are six, and only those: sagoma, cella, criteri, mancino, which the art moves, and indossato and finestra, which already fall since the camera moved; the next task writes the constants of all six. `cella` sits on the edge of the rule (78 copper pixels of the forearms, computed; one colour level of rounding would make them 14 or 98): if it passes, say how many you measured, it is not a fault. Look at the shots the brief names, one by one, and say in the report what you see in each.
- What to look for by eye, besides the brief's list: no face that flickers between two shots of the same view, the cell lit behind its slats, the pilot's head in the window with its two bars, the hand with the fingers where the item sits, the arm in first person covering about the same part of the screen as before.
- One commit, with everything; the build, six JUnit tests more than at your base (514 if the base has 508), the jars and the game tests before it.
- Five of the thirteen new tests, and two of the three of Step 2, are green from birth: the brief names the defect that turns each one red. Plant them one at a time (with some defects a second test falls too: what counts is that the named one falls), quote the message, and put the files back with heavy.py --out (git diff must show nothing left).
- Sentences of the generator's own files that are true only while the placeholder is in the game, to correct in the commit that brings the art in: the docstring of tools/art/heavy.py ("I tre file del gioco sono ancora quelli di heavy_placeholder.py"), the paragraph of tools/art/README.md on the heavy's files (about lines 21-23 before the previous tasks), and "per ora e' un segnaposto" in tools/README.md (about line 70). Look for the others with `grep -rn "segnaposto\|heavy_placeholder" tools docs/compat.md src --include=*.md --include=*.py --include=*.sh --include=*.java`.
- One sentence of Javadoc to complete in the same commit, left by the review of the crouched pilot: `mixin/client/PlayerRendererMixin` (:16-23) speaks only of the raise and of "la traslazione"; `PilotPose.onScale` now applies two (the raise, and the shift of the crouched pilot of the heavy). Text only, no code.
- The spec behind the plan is docs/superpowers/specs/2026-12-11-exoframe-pesante-design.md, §14 "Le decisioni della 4p-3". Where §14 and an earlier section disagree, §14 holds. The studies the brief cites are in docs/superpowers/specs/ricognizioni/2026-12-24-m4p3/ of your checkout: RG is generatore.md, RV controlli.md, RS strumenti.md, RJ codice.md, RP prove.md, RC camera.md.
- Your checkout: <scratchpad>/m4p3/nel-gioco, branch m4p3-nel-gioco, BASE 04f51aa74070129ac39d7f3f1050b8f58dc3155d. Work on that branch in that checkout; commit, but do not push (the coordinator pushes). Never amend: fix a commit with a new one. If the shell's folder moves, use absolute paths.
- /home/user/exosuits is the checkout of the coordinator: never change anything there, except your report and your evidence folder under .superpowers/sdd/2026-12-24-m4p3-l-arte-del-pesante/.
- Counts, per variant: before this task 508 JUnit and 316 game tests; after it 514 JUnit (6 more) and 316 game tests.
- Commit at clean points if the task is long, and keep your report file current as you go, so that a stopped task can be resumed from your commits and your report. Batch commands to keep your turns few.
- Keep temporary files under <scratchpad>/m4p3/t7/, and put the evidence the report cites in /home/user/exosuits/.superpowers/sdd/2026-12-24-m4p3-l-arte-del-pesante/task-7-prove/.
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

Write your full report, in Italian, to /home/user/exosuits/.superpowers/sdd/2026-12-24-m4p3-l-arte-del-pesante/task-7-report.md, early, and keep it current as you go: what you implemented; what you tested and the results; TDD evidence (RED: command and failing output, and why it was expected; GREEN: command and passing output); the end-of-task commands with their outputs (the JUnit count per variant, the four run_gametests.sh lines, the check scripts); files changed; self-review findings; issues or concerns.

Then reply with ONLY (under 15 lines): Status (DONE | DONE_WITH_CONCERNS | BLOCKED | NEEDS_CONTEXT); commits (short SHA and subject); a one-line test summary; your concerns, if any; the report path. If BLOCKED or NEEDS_CONTEXT, put the specifics in the reply itself.
