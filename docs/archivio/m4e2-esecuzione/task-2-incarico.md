You are implementing Task 2: "La posa nel disegno, e il comando di prova", of the plan docs/superpowers/plans/2027-01-01-m4e2-la-tuta-che-si-apre.md, for the Minecraft mod "Redstone Exoframes" (four variants: 1.20.1-forge, 1.20.1-fabric, 1.21.1-fabric, 1.21.1-neoforge).

## Task Description

Read your task brief first: /home/user/exosuits/.superpowers/sdd/2027-01-01-m4e2-la-tuta-che-si-apre/task-2-brief.md
It is your requirements, with the exact values to use verbatim. It opens with the plan header: its Global Constraints bind you, and its section "Nomi, numeri e firme comuni" holds the names, types, numbers, fingerprints and measures your task refers to. Your task is the Task 2 section after the last line of dashes. Read the plan's other tasks only if the brief points you to them.

## Context

- Where this fits: the heart of the piece. The suit can be drawn in the pose of the opening; only a debug command makes it move, for now. The true entry is switched on by Task 4, and the real client is measured by Task 3, which other implementers do after you.
- The bones are shared by all the suits of one build, and the library keeps what you wrote on them: that is why all 39 are written at every draw, zeros included (facts L30, L32, A28 and D11 of the studies; the bench of then is the reason of `aStillSuitAfterAnOpenOneIsAtRest`). A test that draws one suit only does not find this defect.
- What the studies say of the library (read the lines named, they save hours): `libreria.md` L29-L37, `verifica-disegno.md` on L30, L32, L36, D10, `disegno.md` D8, D9, D16, D18, `proposta.md` §4 "Segni per chi scrive". The sources of both versions of the library are in <scratchpad>/m4e/lib-src/; the game's jars with readable names, for `javap` (first `unset JAVA_TOOL_OPTIONS _JAVA_OPTIONS`), in <scratchpad>/m4p2/onda/jar/<variant>.jar.
- `SuitRendererImplTest` builds the renderer without its constructor: `getGeoModel()` is null there. Your tests must go through the real `applyBaseTransformations` and see the child bones; how, is yours to find (a model field set by reflection, as the head bone is set today, is fine), and the production code must not grow a branch only for the test. A way tried on both versions of the library (the trial is in <scratchpad>/m4e2/verifica-piano/ossaprova/): put `new SuitModel(build)` in the field `model` of `GeoArmorRenderer` by reflection, and register the parent bone with its children through `getAnimationProcessor().registerGeoBone(...)`. The three tests of today need the same preparation.
- The data file `tools/art/designs/suit_opening.json` comes from Task 1, at work now in another clone: the coordinator brings you its commit as soon as it exists. If you need it earlier, write it identical to the plan and tell me in the report.
- `SuitMotion.RANGE` and the loop of `announce` already say who hears a message: share the loop rather than copy it.
- On 1.20.1 the test server prints only the name of a failed in-world test, not its message: write and debug on 1.21.1 first. In-world tests of one batch run together, close to each other: look only at your own test's frames and players, and mind that "the nearest frame within 8 blocks" can see a neighbour test's frame: place yours so that it cannot.
- The final runs of the piece before are going through the same heavy slot while you work: a turn can take ten minutes to come. Write tests, code and texts meanwhile.
- Checked before you, with the library's own matrices on both versions: `preRender` calls `applyBaseTransformations` in both passes and before the animation step; the right arm opens with a positive `rotZ`, the left with a negative one, the x of a shift is inverted, the helmet goes back with a positive `rotX`; the hinge of the heavy helmet can be done with a shift and a rotation (error 0.000002 px). The numbers and the formula of the JSON are those of the approved previews.
- The spec behind the plan is docs/superpowers/specs/2026-11-19-m4-stazione-design.md, §23 "La 4e, Animazioni": for this part §23.1, §23.4-§23.9 and §23.11 (read the parts your task cites) (§23.11 comes with the documents of the piece before: until your checkout has it, read it in <scratchpad>/m4e1/cloni/documenti/), with the earlier sections they refer to; for the heavy frame also docs/superpowers/specs/2026-12-11-exoframe-pesante-design.md, the sections the code comments cite. The numbers of the movement are in docs/superpowers/specs/anteprime/2026-12-25-m4e/README.md, rows "Oggi, A" and "Pesante, A" only. Where the plan's last section ("Decisioni del piano") departs from §23 it says why, and the plan holds; where §23 and an earlier section or a study disagree, §23 holds. The studies the brief cites are in docs/superpowers/specs/ricognizioni/2026-12-25-m4e/ of your checkout: the numbered facts G are in gioco.md, D in disegno.md, A in pilota.md, L in libreria.md, T in prove.md, the choices N in proposta.md ("la proposta"); verifica-gioco.md and verifica-disegno.md correct them and win over them. Read of them only what the brief names.
- Your checkout: <scratchpad>/m4e2/cloni/posa, branch m4e2-posa, BASE 1d6f2a7968a2605c9f461ced9db5029d4307669d. Work on that branch in that checkout; commit, but do not push (the coordinator pushes). Never amend: fix a commit with a new one. If the shell's folder moves, use absolute paths.
- /home/user/exosuits is the checkout of the coordinator: never change anything there, except your report and your evidence folder under .superpowers/sdd/2027-01-01-m4e2-la-tuta-che-si-apre/.
- Counts, per variant: before this task 600 JUnit / 369 in-world; after it 613 / 374.
- **The heavy slot.** This machine (4 cores, 15 GB) takes one heavy job at a time, and another implementer may be working in another clone while you do. Every Gradle command (build, test, `tools/run_gametests.sh`), every real client run and every dedicated server goes through `bash /home/user/exosuits/.superpowers/sdd/2027-01-01-m4e2-la-tuta-che-si-apre/modelli/posto.sh <command> [arguments...]`: it waits for its turn, runs the command, returns its exit code, and says on stderr when it takes and leaves the slot. Start it in the background with the output to a file and wait on that file; the turn itself can take half an hour to come, so write code, tests, texts and report meanwhile. Never stop a process you did not start. Commands that are not heavy (the check scripts, the selftests) need no slot; put `nice -n 19` in front of the ones that take more than a few seconds.
- Commit at clean points, and keep your report file current as you go, so that a stopped task can be resumed from your commits and your report. Batch commands to keep your turns few; do not read whole files when the brief gives you the lines.
- Keep temporary files under <scratchpad>/m4e2/t2/, and put the evidence the report cites in /home/user/exosuits/.superpowers/sdd/2027-01-01-m4e2-la-tuta-che-si-apre/task-2-prove/.
- The repository has a code graph from graphify in graphify-out/, committed: for structural questions about the code use it before grep or raw reads (`graphify def NAME`, `graphify callers NAME`, `graphify outline FILE`, `graphify tests NAME`, `graphify query "..."`; `graphify section "<heading>"` for a document's section), run from your checkout. Do not run `graphify update .` and do not stage, commit or change anything under graphify-out/.

## Rules that bind you (besides the brief's Global Constraints)

- One Gradle build, real client or dedicated server at a time on this machine (4 cores, 15 GB). Long commands in the foreground with the longest timeout (600000 ms) and output to a file whose tail you read; past ten minutes, in the background with output to a file, polled. EXO_ACCEPT_EULA=true accepts Minecraft's EULA for the local test server (the owner consented for cloud runs).
- Commits are signed by the environment: never --no-verify, never -c commit.gpgsign=false, never an identity set by hand. Stage files with explicit paths. End the commit message with the attribution lines your environment gives you.
- Code comments and Javadoc in Italian with ASCII apostrophes; identifiers, exceptions, assertion messages and log text in English (but under tools/ the messages of scripts are in Italian, like those already there); comments cite the design ("design M4 §23.3"), never the plan, a task, a ledger, a review or a ruling.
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

Write your full report, in Italian, to /home/user/exosuits/.superpowers/sdd/2027-01-01-m4e2-la-tuta-che-si-apre/task-2-report.md, early, and keep it current as you go: what you implemented; what you tested and the results; TDD evidence (RED: command and failing output, and why it was expected; GREEN: command and passing output); the end-of-task commands with their outputs (the JUnit count per variant, the four run_gametests.sh lines, the check scripts); files changed; self-review findings; issues or concerns.

Then reply with ONLY (under 15 lines): Status (DONE | DONE_WITH_CONCERNS | BLOCKED | NEEDS_CONTEXT); commits (short SHA and subject); a one-line test summary; your concerns, if any; the report path. If BLOCKED or NEEDS_CONTEXT, put the specifics in the reply itself.
