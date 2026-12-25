You are implementing Task 3: "Cella, ombra, occhi, rotto più chiaro, nomi in inglese (cancello, passi 2-6)", of the plan docs/superpowers/plans/2026-12-24-m4p3-l-arte-del-pesante.md, for the Minecraft mod "Redstone Exoframes" (four variants: 1.20.1-forge, 1.20.1-fabric, 1.21.1-fabric, 1.21.1-neoforge).

## Task Description

Read your task brief first: /home/user/exosuits/.superpowers/sdd/2026-12-24-m4p3-l-arte-del-pesante/task-3-brief.md
It is your requirements, with the exact values to use verbatim. It opens with the plan header: its Global Constraints bind you, and its section "Nomi, numeri e testi comuni" holds the names, types, numbers, fingerprints and measures your task refers to. Your task is the Task 3 section after the last line of dashes. Read the plan's other tasks only if the brief points you to them.

## Context

- Where this fits: the previous task brought the heavy frame's art generator into tools/art/ (heavy.py and the package heavy_design/) and proved that it redraws the package's pixels. This task makes the six changes to the pixels and to the names that the owner approved or asked for, or that the design decided, one commit each, and each commit is pinned by the SHA-256 of the decoded pixels. After it the generator writes the art that will enter the game; the three files of the game itself do not change here (that is a later task, together with the Java tests).
- The gate table in the brief's common section is the authority for the fingerprints and for the order of the steps. The study RG (generatore.md) §10.5 has a table with another order and another red, (230, 50, 30): that was a trial; ignore its numbers. The bones fingerprint stays 084f9a230016c2fd in every step, also after the names are translated, because cube names never reach the geometry file.
- Read before you start: RG §3-§7 and §10.6, RS §3.2-§3.3 (docs/superpowers/specs/ricognizioni/2026-12-24-m4p3/ in your checkout), design §14.2-§14.4 and §14.6, and §4.4 for the colour of the lit cell (Step 1).
- Reference images you may compare against, produced by the study from a copy of the package (each folder has the atlas, the mask and the geometry under the package's file names): <scratchpad>/m4p3/impronte/ombra is gate step 3, .../acceso is step 4, .../rotti is step 5, <scratchpad>/m4p3/usura2/m46 is step 6; <scratchpad>/m4p3/anteprime/generatore/prima is step 2. When a fingerprint does not come back, diff the decoded pixels against the folder of that step: which texels differ says which draw or which expression moved. Do not copy code from the generators in those folders: they are the package's, with third-party names in the comments.
- The shadow (Step 2): only the shadow of shade.py (`rays`, `occlusion`; bake_ao in the studies) depends on the processor. Written by components, with math.sqrt for the norm, it gives the same file with three simulated processors; the far cubes are discarded per face by the length of the rays (`REACH`; AO_RAGGIO in the studies). Do not round the rays: that moves hundreds of counts (RG §5).
- The eyes (Step 4): the value changes, the flag that marks them lit does not, and the one draw of their base face stays even though its values are not used. The same holds for the broken eyes (Step 5): the two texels that wear switches off get the colour, nothing else is drawn. If you make the eyes "not lit" the wear picks other texels, by the thousand.
- The lighter broken state (Step 6): the owner looked at the worn states and answered "Rotto meno scuro" (24 December): damaged and critical stay as they are, the broken one gets lighter. It is one number, the multiplier of state 3, `dim` in the `LEVELS` table of wear.py (WEAR and `mul` in the studies), 0.34 -> 0.46; the neutral zone and the lit eyes follow it by themselves, and the random stream does not move, so only the band of state 3 changes (40,871 texels, rows 832-898) with three texels of the mask. The owner was shown two versions, this one (A) and 0.54 (B), and chose: "Rotto A" (24 December, 20:11 UTC). No other number of the table changes.
- The names (Step 7): two sets of Italian identifiers are translated. (1) The cube names: 148 written by hand, the prefix "elmo ", 24 formats with numbers or tags and 4 names passed to `disc_x`, which in the model become 298 distinct names (RS §3.1). The table in the brief fixes ten of them; choose the others by the same rule. (2) The 40 detail words attached to the faces, plus the one Italian argument, `anello` of `disco`: they are what chooses the drawing of a face (the `@detail` registry in details.py, which stops with a ValueError on a word it does not know; a forgotten `anello` only changes texels), so translate them where they are declared and in details.py together. The cube names choose nothing: no drawing, no exception of the overlap check goes by a cube's name; they are used in messages, and for the two decals, whose names pieceTorso_decal and pieceLeftArm_decal are bone names and stay as they are.
- What proves what: the fingerprints prove the detail words (a forgotten one stops the generator, a swapped one changes texels). They prove nothing about the cube names: for those write the throwaway comparison the brief asks for (same number of cubes, same order, a one-to-one map old name -> new name, 298 distinct on both sides without the asterisk of the mirrored twins, no Italian name left) and put the whole table, old and new, in your report: the negative tests of the next task find their cubes by name.
- check_art.sh (Step 8): the script shows a generator's output only when it fails; for heavy.py it must always print the three lines, because the first CI run (Python 3.12, another processor) is where we learn whether the atlas is the same there. Until the three files of the game come from heavy.py (a later task), this step also compares the three lines with the expected ones of gate step 6, written next to the command, and on a mismatch says which it expected: it is the only guard on the atlas while the next task rewrites heavy.py. Two reds to show: a raise put in heavy.py, and EYE_RGB changed by one. Run the whole check_art.sh before the commit.
- What the previous task left for you, checked on its code:
  - `tools/art/README.md` says that the painted shadow uses numpy's matrix product "per ora" and that without the FMA instructions a few texels differ: Step 2 makes that false, so it leaves the README with the commit of Step 2, together with whatever else the README and the comment of shade.py say about it.
  - `heavy_design.paint`, imported from the package, is the function: take the constants with `from heavy_design.paint import EYE_RGB`. The two texels of the broken eyes are the `*= 0.45` of `wear()` in wear.py (state 3). After changing cubes, `surfaces.cull(model)` and `atlas.pack(model)` have to run again.
  - A throwaway comparison you can reuse: `python3 -I <W>/task-2-prove/confronta.py <a reference folder> <your --out folder>`, where <W> is the folder of this assignment. It decodes the PNGs with Pillow, says how many texels differ, where, and by how much, and compares the bones one by one. The "(pacchetto ...)" it prints is the reference folder's fingerprint. Its reference folders are the five listed above.
  - Every comment with a measure in heavy_design/ was checked on the model by `commenti.py` in the same folder: if a step changes what a comment says (the unlit cell, the shadow, the wear table, a cube named in a comment), change the comment in the same commit.
- The generator takes 20-30 s of CPU before Step 2 and 5-8 s after it (look at `user`, not at the clock: the machine is busy); keep one run at a time, with nice -n 19. No __pycache__ may be committed.
- The spec behind the plan is docs/superpowers/specs/2026-12-11-exoframe-pesante-design.md, §14 "Le decisioni della 4p-3". Where §14 and an earlier section disagree, §14 holds. The studies the brief cites are in docs/superpowers/specs/ricognizioni/2026-12-24-m4p3/ of your checkout: RG is generatore.md, RV controlli.md, RS strumenti.md, RJ codice.md, RP prove.md, RC camera.md.
- Your checkout: <scratchpad>/m4p3/colori, branch m4p3-colori, BASE 6403fc4e1187cf914af6fef79dd5c456fa29b424. Work on that branch in that checkout; commit, but do not push (the coordinator pushes). Never amend: fix a commit with a new one. If the shell's folder moves, use absolute paths.
- /home/user/exosuits is the checkout of the coordinator: never change anything there, except your report and your evidence folder under .superpowers/sdd/2026-12-24-m4p3-l-arte-del-pesante/.
- Counts, per variant: before this task 502 JUnit and 316 game tests; after it 502 JUnit and 316 game tests.
- Commit at clean points if the task is long, and keep your report file current as you go, so that a stopped task can be resumed from your commits and your report. Batch commands to keep your turns few.
- Keep temporary files under <scratchpad>/m4p3/t3/, and put the evidence the report cites in /home/user/exosuits/.superpowers/sdd/2026-12-24-m4p3-l-arte-del-pesante/task-3-prove/.
- The repository has a code graph from graphify in graphify-out/, committed: for structural questions about the code use it before grep or raw reads (`graphify def NAME`, `graphify callers NAME`, `graphify outline FILE`, `graphify tests NAME`, `graphify query "..."`; `graphify section "<heading>"` for a document's section), run from your checkout. Do not run `graphify update .` and do not stage, commit or change anything under graphify-out/.
- This task touches only scripts and documents. While you work, a real Minecraft client is being measured on this same machine (4 cores), so: NO Gradle, NO client, NO dedicated server, and `nice -n 19` in front of every command heavier than a grep, one heavy process at a time. The end-of-task commands of the Global Constraints that apply to you are the ones for tasks that do not touch `src/`: check_sources.sh, check_data.sh, check_art.sh, `arm_measure.sh --selftest`, `client_shot.sh --selftest`, `measure_lib.sh --selftest`, with `git diff --stat <BASE> -- src` empty.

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

Write your full report, in Italian, to /home/user/exosuits/.superpowers/sdd/2026-12-24-m4p3-l-arte-del-pesante/task-3-report.md, early, and keep it current as you go: what you implemented; what you tested and the results; TDD evidence (RED: command and failing output, and why it was expected; GREEN: command and passing output); the end-of-task commands with their outputs (the JUnit count per variant, the four run_gametests.sh lines, the check scripts); files changed; self-review findings; issues or concerns.

Then reply with ONLY (under 15 lines): Status (DONE | DONE_WITH_CONCERNS | BLOCKED | NEEDS_CONTEXT); commits (short SHA and subject); a one-line test summary; your concerns, if any; the report path. If BLOCKED or NEEDS_CONTEXT, put the specifics in the reply itself.
