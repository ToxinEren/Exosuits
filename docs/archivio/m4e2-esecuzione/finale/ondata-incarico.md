You make the single wave of corrections that follows the last review of piece 4e-2 ("La tuta che si apre") of the Minecraft mod "Redstone Exoframes" (four variants: 1.20.1-forge, 1.20.1-fabric, 1.21.1-fabric, 1.21.1-neoforge). There will be no second wave: after you, one scoped re-review, then the last runs on the four variants with the code and the scripts as you leave them.

Below, W is /home/user/exosuits/.superpowers/sdd/2027-01-01-m4e2-la-tuta-che-si-apre and S is <scratchpad>/m4e2.

## Read first

1. W/finale/revisione-strumenti.md, in full: the findings on the scripts, numbered 1-5, with their evidence, and the triage.
2. W/finale/revisione-task-9.md: "Minori", 1, and the first line of "Non giudicato".
3. W/finale/revisione-codice.md: "Che cosa le prove non vedrebbero" (rows `OpeningBones` and `SuitClosing.tick`) and the triage of the minors.
4. The header of the plan, docs/superpowers/plans/2027-01-01-m4e2-la-tuta-che-si-apre.md ("Global Constraints" bind you); design docs/superpowers/specs/2026-11-19-m4-stazione-design.md, §23.4, §23.7 and §23.12.
5. Then the files you change: tools/client/film.py, m4e_shots.sh, tools/client/README.md and tools/art/README.md where they speak of them; frame/SuitMotion.java (`accept`), client/SuitClosing.java, frame/FrameSounds.java, compat/impl/SuitModelItem.java, compat/impl/NetImpl.java (one comment), and their tests.

## What to do: the coordinator's decision on every finding

**The scripts**

1. **Finding 1, accepted** with its remedy: in `film.py` the time of the helmet counts from the first frame with the lamps of the back. In the `--selftest`, half a second of magenta screen before the suit.
2. **Finding 2, accepted**: one more value in the line, `braccia=<ms>`, from the first frame with the suit to the last `apre`, and every entry wants it not beyond the upper limit of its build. In the `--selftest`: the arms that stay open longer. What the films still cannot tell (when the arms begin to close) goes in "Non prova", and the sentence of the still poses that leaves it to the films is corrected.
3. **Finding 3, accepted**: after each entry, on the server, no frame left in F (the run stops if there is one), and the sentences that promise "mai tutti e due insieme" for the entries say what is really seen and who proves the rest.
4. **Finding 4, accepted**: what a tick earlier and a tick later do; what to think when one entry falls, or more than one; how a slow machine shows in the `.csv`.
5. **Finding 5, accepted**: the list of the places that hold, or come from, the numbers of the movement.
6. **From the triage**: `reference()` in `m4e_shots.sh` brings the `ERRORE:` line of `suit_reference.py` to the `KO` line, as `film()` does; `tools/client/README.md`, the measure against the approved previews was made once, with the drawer of `1d6f2a7`, and no script repeats it; one comment line on `pose/<c>-anteprima`; "le due esecuzioni" (about :510) are three.

**The code**

7. **`SuitMotion.accept`** (revisione-task-9.md, Minor 1): the local player is moved only if he is within 16 blocks of the announced place. Farther, the server has already sent him elsewhere, and the game's own position holds. Everything else of the announcement stays as it is, for him too. A named constant, with the reason in its Javadoc, and the paragraph of `accept` corrected. In the in-world tests: a local player far away stays where he is, and for the rest the announcement counts; another player is moved from any distance. `docs/compat.md` is written by another implementer, who knows it: do not touch it.
8. **`SuitClosing`**: the loop of `tick` becomes a pure method that takes the count of the tick before, or its absence, and the tick at which the suit closes, or its absence, and says whether the sound falls; `tick` only calls it. JUnit in `SuitClosingTest`: who is seen for the first time counts as infinite and does not sound; who has no suit does not sound; the cases of `closes` that are there stay.
9. **`OpeningBonesTest`**: every visual state of a plate has the same `Move` as its `_s0_p1`.
10. **Comments**: `SuitModelItem`, "la posa viene dal modello umanoide di base" no longer says everything (the opening is added at every draw); the Javadoc of `FrameSounds`, "tutti dal server", with a pointer to `client/SuitClosing`, the one that the client plays by itself; `NetImpl.sendBundled`, who receives a packet releases a copy of his own, not the shared buffer: say the true reason of one packet per player (nobody shares the same object), without changing the code.

Not to do: `debug opening` from the console, `swimAmount` in `check_jars.sh`, the long `selftest()` of `suit_reference.py`, `largo` without a red of its own: the reviewers say they can stay.

If a remedy turns out wrong or incomplete when you try it, do the smallest thing that keeps its intent and say so in the report. Do not widen any threshold.

## Red and green

- The films already made are in S/t5/intera/ (two whole runs, right), S/t5/rosso/ (wrong ones, one planted defect each); S/t5/strumenti/montati.py and compare.py build wrong films out of right frames; the reviewer's scripts are in S/finale-strumenti/ (`rifai.py` makes the classes again from the .csv of the 124 right entries, in seconds). Work on copies, or read-only: `film.py` writes a .csv next to the film.
- Every new rule has its cases in `film.py --selftest`, seen red with a planted defect or on the code of before. The self-test stays under a minute.
- The tests of points 7, 8 and 9 are seen red once, on the code of before or with a planted defect that you then remove.
- At the end: the full end-of-task commands on the four variants (build, JUnit, `check_jars.sh`, in-world tests, the light checks), and the whole `m4e_shots.sh` for real on 1.21.1-fabric and 1.21.1-neoforge (about eleven minutes each): `OK`, every check. 1.21.1-fabric has never run it: if something falls there, look at the frames before touching anything.
- Counts now, per variant: 621 JUnit and 375 in-world tests. Say the new ones.

## Your checkout

<scratchpad>/m4e2/cloni/ondata, branch m4e2-ondata, BASE 3cad9a8870bcdb02fcccfa108f5ba99aac8674a7. Work there; commit, but do not push. Never amend. Use absolute paths. /home/user/exosuits is the coordinator's checkout: change nothing there except your report and your evidence, under W/finale/.

- Commits: as the work divides itself (the scripts, the announcement, the sound, the comments); explicit paths.
- **The heavy slot**: every Gradle command, real client run and server goes through `bash /home/user/exosuits/.superpowers/sdd/2027-01-01-m4e2-la-tuta-che-si-apre/modelli/posto.sh <command> [arguments...]`. The coordinator is running other sequences through the same slot while you work, one at a time: start yours in the background with the output to a file and wait on that file; a turn can take ten minutes to come. Commands that are not heavy need no slot: `nice -n 19` in front of the ones that take more than a few seconds.
- Temporary files under S/ondata/, evidence that the report cites under W/finale/ondata-prove/ (printed lines, .csv, small pictures; not films).
- The repository has a code graph from graphify in graphify-out/: for structural questions about the code use it before grep or raw reads (`graphify def NAME`, `graphify callers NAME`, `graphify outline FILE`, `graphify tests NAME`), from your checkout. Do not run `graphify update .` and do not touch graphify-out/.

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

Write your full report, in Italian, to /home/user/exosuits/.superpowers/sdd/2027-01-01-m4e2-la-tuta-che-si-apre/finale/ondata-report.md, early, and keep it current as you go: what you implemented; what you tested and the results; TDD evidence (RED: command and failing output, and why it was expected; GREEN: command and passing output); the end-of-task commands with their outputs (the JUnit count per variant, the four run_gametests.sh lines, the check scripts); files changed; self-review findings; issues or concerns.

Then reply with ONLY (under 15 lines): Status (DONE | DONE_WITH_CONCERNS | BLOCKED | NEEDS_CONTEXT); commits (short SHA and subject); a one-line test summary; your concerns, if any; the report path. If BLOCKED or NEEDS_CONTEXT, put the specifics in the reply itself.
