You make the single wave of corrections that follows the last review of piece 4e-1 ("Il primo istante") of the Minecraft mod "Redstone Exoframes" (four variants: 1.20.1-forge, 1.20.1-fabric, 1.21.1-fabric, 1.21.1-neoforge). There will be no second wave: after you, one scoped re-review, then the final runs on the four variants with the scripts as you leave them.

Below, W is /home/user/exosuits/.superpowers/sdd/2026-12-25-m4e1-primo-istante and S is <scratchpad>/m4e1.

## Read first, in full

1. W/finale/revisione-strumenti.md: the findings on the tools, numbered 1-7, with their evidence, and "Che cosa intralcia il Task 7". It is your main list.
2. W/finale/revisione-codice.md: only "Che cosa i test nuovi non vedrebbero" and "I minori rimandati".
3. The header of the plan, docs/superpowers/plans/2026-12-25-m4e1-primo-istante.md ("Global Constraints" bind you) and its Task 7, Step 1; design docs/superpowers/specs/2026-11-19-m4-stazione-design.md, §23.3 and §23.7.
4. Then the files you change: tools/client/film.py, m4e_shots.sh, measure_lib.sh (`logs_read` and its self-test), the parts of tools/client/README.md about them, gametest/SuitMotionGameTests.java.

## What to do: the coordinator's decision on every finding

1. **Accepted, all five remedies**: 2 pixels where the frame stands alone (`prima` in the entries, `dopo` in the exits), 14 only where the suit is; a `prima` after the first `dopo` counts as `altro`; the last frame of an exit within 2 pixels of the measured place of the frame alone, 447/730 and 412/751, written at the head of the script with where they come from; the lamps count in the exits too, with the rule of finding 2; `dopo` in the entries wants at least nine tenths of the paint of the reference.
2. **Accepted**: the lamps are counted only within 60 columns of the centre of the reference's. The two thresholds on the centre do not move.
3. **Accepted**: from the first frame without the exoframe up to 200 ms, not one magenta pixel in the rectangle of the arm.
4. **Accepted, the check on the server** after each entry (the player within 0.1 blocks of the frame's place), and the sentences that promised more than the film can see. The `Move` lines of the aim log: not needed.
5. **Accepted**: with checks only, the variant asked for must be the one of the folder, for every sequence that uses `measure_lib.sh`, with its case in the self-test.
6. **Accepted**: an ffmpeg that cannot do what `film.py` asks is refused at the start, next to numpy; and the `ERRORE:` line of `film.py` reaches the `KO` line.
7. **Accepted**: the numbers of the README; the design is already corrected.
8. `tools/client/m3b_shots.sh:18-20`: the sentence on the slots that arrive a tick later is false since this piece; keep the case of a shot taken before the server answers.
9. In-world tests, inside methods that exist (the count stays 369): in `announcedPlayerStandsStraightInTheFrame`, after `accept`, a rebirth (`GameTests.respawn`): `sinceEntry` of the new object is infinite; and, for an exit that is refused, no `EQUIPMENT` to the player nor to the watcher. Both seen red once, with a planted defect that you then remove.
10. **What is missing in the sequence (plan, Task 7, Step 1)**: one entry from a boat for each of the two builds. The boat faces the frame, because who gets in takes its look, and stands three blocks away, where `mani-ingresso` already clicks from (the reviewer says why 1.3 is too close); `ride <player> mount <boat>` after the teleport; the click from the boat; the film, judged like the other entries; on the server the player within 0.1 blocks of the frame's place and the boat empty. The boat goes away as soon as its film is over, before the stone and before the films of the hands. Its checks are seen red once: the code of before this piece is in the clone S/cloni/strumenti (same scripts, old `src/`), if you need it.

If a remedy turns out wrong or incomplete when you try it, do the smallest thing that keeps its intent and say so in the report. Do not widen any threshold.

## Red and green, without filming again

- The films already made are in S/t1/corse (old code), S/t2/corse (exits right, entries not), S/t3/corse and S/t4/corse (right). They are one gigabyte per run: work on copies of the ones you need, in your own folder, or point `film.py` at them read-only (it writes a .csv next to the film: copy the film if that would overwrite one).
- S/finale-strumenti/script/cinque.sh <new folder> rebuilds the five wrong films of finding 1 and 3: they are your red. S/finale-strumenti/rimedio/ is the reviewer's prototype: not finished, its self-test not brought up to date, and there `uscita` also takes the centre. Use what is good of it; the code you commit is yours.
- Every new rule has its cases in `film.py --selftest`, from both sides of each limit, seen red with a planted defect. The self-test must stay under a minute.
- At the end, the whole `m4e_shots.sh` for real on 1.21.1-neoforge and 1.20.1-fabric: `OK`, every check. If one falls, look at the frame that its .csv names before touching anything.
- Say in the report how long the sequence now takes, and correct the README.

## Your checkout

S/cloni/ondata, branch m4e-ondata, BASE 61c83e763776c4b144713a6a92b0c92534f66468. Work there; commit, but do not push. Never amend. Use absolute paths. /home/user/exosuits is the coordinator's checkout: change nothing there except your report and your evidence, under W/finale/.

- Commits: one for `film.py` and the sequence, one for `measure_lib.sh`, one for the in-world tests, or as the work divides itself; explicit paths.
- **The heavy slot**: every Gradle command, real client run and server goes through `bash W/modelli/posto.sh <command> [arguments...]` (write the path of W out). The coordinator is running other sequences through the same slot while you work: start yours in the background with the output to a file and wait on that file; a turn can take a few minutes to come. Commands that are not heavy need no slot: `nice -n 19` in front of the ones that take more than a few seconds.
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

Write your full report, in Italian, to /home/user/exosuits/.superpowers/sdd/2026-12-25-m4e1-primo-istante/finale/ondata-report.md, early, and keep it current as you go: what you implemented; what you tested and the results; TDD evidence (RED: command and failing output, and why it was expected; GREEN: command and passing output); the end-of-task commands with their outputs (the JUnit count per variant, the four run_gametests.sh lines, the check scripts); files changed; self-review findings; issues or concerns.

Then reply with ONLY (under 15 lines): Status (DONE | DONE_WITH_CONCERNS | BLOCKED | NEEDS_CONTEXT); commits (short SHA and subject); a one-line test summary; your concerns, if any; the report path. If BLOCKED or NEEDS_CONTEXT, put the specifics in the reply itself.
