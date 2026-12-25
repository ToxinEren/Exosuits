You are implementing Task 9: "La telecamera piu' lontana", of the plan docs/superpowers/plans/2026-12-24-m4p3-l-arte-del-pesante.md, for the Minecraft mod "Redstone Exoframes" (four variants: 1.20.1-forge, 1.20.1-fabric, 1.21.1-fabric, 1.21.1-neoforge).

## Task Description

Read your task brief first: /home/user/exosuits/.superpowers/sdd/2026-12-24-m4p3-l-arte-del-pesante/task-9-brief.md
It is your requirements, with the exact values to use verbatim. It opens with the plan header: its Global Constraints bind you, and its section "Nomi, numeri e testi comuni" holds the names, types, numbers, fingerprints and measures your task refers to. Your task is the Task 9 section after the last line of dashes. Read the plan's other tasks only if the brief points you to them.

## Context

- Where this fits: the owner asked for a farther third-person camera in the heavy frame (answer 9 of 18 December). The design decided a factor of 1.5 on the distance the game asks for, before the rays that shorten it in tight places: 4 becomes 6. For everybody else, and for today's frame, nothing changes, not by a bit. The heavy's real art is not in the game yet, unless your base says otherwise: the checkout holds the grey placeholder, and this task does not depend on it.
- Read design §14.8 whole and RC (camera.md) §1-§3, §5 and §7: the hook, its descriptors on the four variants, what else calls near it, the texts that change (RC §2.5). SuitFov (client/) with its two uses and its test is the model to follow for SuitCamera: a decision by the entity followed, a pure function that the JUnit tests, a RuntimeException logged once with the game's number kept.
- The two mixins are the only new ones of this part. Method and target descriptors are written in full in the brief; there is no `index` in @ModifyArg: getMaxZoom takes one argument and Mixin finds it by its type, also when another mod has replaced the call, where `index = 0` would fail on Forge's Mixin 0.8.5 (RC §2.1). The class of the other game version stays out of the compilation, as otherSizeMixin does in build.gradle.kts, and out of that variant's mixin configuration.
- The entity comes from Camera.getEntity(): setup stores it before asking for the distance. Whoever watches from outside through the wearer's eyes (a spectator) gets the wearer's distance; a wearer who watches a mob gets the game's.
- check_jars.sh (e2): the names of the targets in the four jars are in the brief; the red is an entry removed from the 1.20.1 configuration. That script also has a list of the client classes it expects: read (e2) and (e3) before touching it.
- m4p1_shots.sh: steps and check are in the brief. The measured constants of the worn suit in third person (WORN_RECT, WORN_RATIO_*, WINDOW_RECT, PILOT_MIN) are NOT yours: a later task measures them once, on the real art. So `indossato` and `finestra` fall in your runs, and only those two; with the placeholder the worn suit should span rows 232 to 459: read the measure, compare it, and write in the report what you got. `oggi`, `torso` and every check with the camera of a placed frame must give the same numbers as before your change: compare them with <scratchpad>/m4p2/t9/corse-3/<variant>/m4p1 (read-only; `oggi` with the report of the task that made it) and say so.
- Real client runs, in the order: 1.21.1-neoforge, 1.20.1-forge, then the red on 1.21.1-neoforge. One at a time, only when no other client, server or Gradle build is running (`pgrep -af 'exo.shot.tag|GradleWrapperMain|gradle-wrapper'`; never stop a process you did not start). Shots in <scratchpad>/m4p3/corse/task9/<variant>/m4p1/.
- A camera that jumps for one frame when you mount or dismount in third person is accepted and written in §14.8; do not smooth it.
- The spec behind the plan is docs/superpowers/specs/2026-12-11-exoframe-pesante-design.md, §14 "Le decisioni della 4p-3". Where §14 and an earlier section disagree, §14 holds. The studies the brief cites are in docs/superpowers/specs/ricognizioni/2026-12-24-m4p3/ of your checkout: RG is generatore.md, RV controlli.md, RS strumenti.md, RJ codice.md, RP prove.md, RC camera.md.
- Your checkout: <scratchpad>/m4p3/telecamera, branch m4p3-telecamera, BASE 6ac731e4e089910059e6c51a99075ee3638a94a9. Work on that branch in that checkout; commit, but do not push (the coordinator pushes). Never amend: fix a commit with a new one. If the shell's folder moves, use absolute paths.
- /home/user/exosuits is another checkout (the branch of the part before, being closed): never change anything there, except your report and your evidence folder under .superpowers/sdd/2026-12-24-m4p3-l-arte-del-pesante/. In <scratchpad>/m4p3/arte another implementer is working at the same time on tools/client/client_shot.sh, five older sequences and their README: you share only the machine's heavy slot (check before every Gradle, client or server start, as said) and the README, where you touch only your own sentences.
- Counts, per variant: before this task 502 JUnit e 316 test in mondo per variante; after it 505 JUnit (+3) e 316 test in mondo per variante.
- Commit at clean points if the task is long, and keep your report file current as you go, so that a stopped task can be resumed from your commits and your report. Batch commands to keep your turns few.
- Keep temporary files under <scratchpad>/m4p3/t9/, and put the evidence the report cites in /home/user/exosuits/.superpowers/sdd/2026-12-24-m4p3-l-arte-del-pesante/task-9-prove/.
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

Write your full report, in Italian, to /home/user/exosuits/.superpowers/sdd/2026-12-24-m4p3-l-arte-del-pesante/task-9-report.md, early, and keep it current as you go: what you implemented; what you tested and the results; TDD evidence (RED: command and failing output, and why it was expected; GREEN: command and passing output); the end-of-task commands with their outputs (the JUnit count per variant, the four run_gametests.sh lines, the check scripts); files changed; self-review findings; issues or concerns.

Then reply with ONLY (under 15 lines): Status (DONE | DONE_WITH_CONCERNS | BLOCKED | NEEDS_CONTEXT); commits (short SHA and subject); a one-line test summary; your concerns, if any; the report path. If BLOCKED or NEEDS_CONTEXT, put the specifics in the reply itself.
