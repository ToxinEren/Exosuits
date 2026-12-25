You are implementing Task 12: "Checklist e documenti", of the plan docs/superpowers/plans/2026-12-25-m4b2-verniciare.md, for the Minecraft mod "Redstone Exoframes" (four variants: 1.20.1-forge, 1.20.1-fabric, 1.21.1-fabric, 1.21.1-neoforge).

## Task Description

Read your task brief first: /home/user/exosuits/.superpowers/sdd/2026-12-25-m4b2-verniciare/task-12-brief.md
It is your requirements, with the exact values to use verbatim. It opens with the plan header: its Global Constraints bind you, and its section "Nomi, numeri e firme comuni" holds the names, types, numbers, fingerprints and measures your task refers to. Your task is the Task 12 section after the last line of dashes. Read the plan's other tasks only if the brief points you to them.

## Context

- Where this fits: it is the last of the twelve tasks of the part that lets the player paint the frames at the station with the game's sixteen dyes: the checklist the owner follows on a computer, and the documents. No code.
- Who reads the checklist: a player, not a programmer. Short steps, one action and one expected result each, with the texts of the game exactly as they are in `src/main/resources/assets/redstone_exoframes/lang/en_us.json` (the mod is English only, the checklist is in Italian). The model is the latest one, `docs/test-in-gioco/m4p3-grafica-pesante.md`, for tone and for the notes on top.
- Every step 26-52 must be true in the code of your checkout, not in the study: read the line that makes it true, and write in the report the pair step - file:line. Where the study (RP§5.2) and the code differ, the code wins, and you say so.
- The reports of the earlier tasks (task-N-report.md in the folder of your brief) say what changed on the way; the results and the times of the runs are in task-11-report.md.
- Limits to declare, besides the plan's: two quick clicks on two dyes can lose one of them (without paying it); on a far server, if the pointer leaves the dye right after the click, the old colour can show again for an instant.
- The owner has not answered yet about two drawings (design §21.11, B is built): the checklist describes what is built, and does not ask the question again.
- Privacy, more than elsewhere: no names of people, no personal data; write "il proprietario" and "l'assistente sul PC".
- Old texts that the server's task found and left to you (task-4-report.md, §6, point 5): `docs/test-in-gioco/m4b1-riparare.md` (lines 32, 135 and 142) and the table of design §19.3 (line 844) still have "You need: 1 Iron Ingot"; now it reads "You need: 1 × Iron Ingot". In the old checklist add a note, do not renumber its steps. `README.md` still says 318 tests in world: write the real number of the end of the part.
- From the sixth task (palette in the screen): `docs/test-in-gioco/m4a-stazione.md`, `m4b1-riparare.md` and `m4p2-pesante-banco-e-stazione.md` still show the old texts ("All: N", "Holds armour", "Cost: N name" without the times sign): correct them to what the screen says now.
- Two things that no test and no run has seen, for the new checklist: the trial colour disappears while the suit is being rotated, even if the pointer passes over the palette; the chosen region ("Primary" or "Secondary") stays the same after the window is resized.
- Design §21.10 (`:1254`) lists what must be declared in `docs/compat.md`, "Limiti noti e rinvii" (`:484`): no task has done it so far (the screen works with the mouse only, the icon of a painted piece does not show its colours, and the others of that line). Do it here, all of them.
- From the ninth task (the three preset rows): the sentence of `tools/art/README.md:674-676` about the rectangles the screen does not draw yet is already corrected, and `docs/compat.md` already has the preset rows in the station's paragraphs: check that they are still true, do not write them again.
- For the preset steps of the checklist, what the screen really does: the strip shows what is saved, the same on the two frames; the two boxes of a piece the preset does not have stay dark; "apply" and "save" do not look at the chosen piece; with the pointer on an "apply" that is off because dyes are missing the trial and the cost are there all the same; with a colour no dye makes there is the trial but no cost, and the tooltip says why; with an empty preset or read-only presets neither; when the colours are already those, the cost row says "Nothing to change".
- **You work at the same time as others.** The wave of fixes on the tools (branch `m4b2-ondata`) is being finished in another clone, and the runs on the four variants with the reference shots (the eleventh task) come after it. So: `src/` and `tools/` are not yours to change (only the two or three sentences of `tools/README.md` or `tools/art/README.md` that RP§6 gives you, if still false; never `tools/client/README.md` nor `tools/server/README.md`, which others are writing), and `docs/test-in-gioco/*-screenshot/` neither. Write everything else now. The numbers that only those runs give (the times of the sequences, how many checks each one has at the end, what the reference shots are called) you do not know yet: leave them for last, list in the report each file and line that waits for one, and report. You are resumed later with the numbers, for a short second round.
- Known already: 589 JUnit and 353 tests in world per variant at the end of the part. The names of the new reference shots are those of RP§3.8 (`tinta-prova`, `dipinto`, `preset-salvato`, `dipinto-nel-mondo` in `docs/test-in-gioco/m4b-screenshot/`, for `1.20.1-forge` and `1.21.1-neoforge`): the checklist can point to them.
- What the wave has changed since the reports: a widget's tooltip never covers the two lines of cost any more (design §21.4, point 6; `StationLayout.tooltipY`), so when dyes are missing the number can always be read, also with the pointer on "apply" of the third row. A step of the checklist can look at it with a preset of three or more colours.
- What only the real client has shown until now, on 1.21.1-neoforge (shots in /home/user/exosuits/.superpowers/sdd/2026-12-25-m4b2-verniciare/task-10-prove/scatti/, `occhiata-pesante` and `occhiata-sola-lettura`): the heavy frame painted whole by a preset, legs included; creative ("Free in creative"); a colour no dye makes ("The preset has a color no dye makes", trial yes, cost no); read-only presets. Open them, and the ones of the sequence beside them: the checklist must promise what they show.
- The checklists carry steps for a person with one computer: a step that needs two says so in its first words, and nothing after it depends on it.
- The spec behind the plan is docs/superpowers/specs/2026-11-19-m4-stazione-design.md, §21 "La 4b-2, Verniciare" (read the parts your task cites, and §21.10 in any case), with the earlier sections it refers to. Where §21 and an earlier section or a study disagree, §21 holds. The studies the brief cites are in docs/superpowers/specs/ricognizioni/2026-12-25-m4b2/ of your checkout: RS is server.md, RC schermata.md, RD dati.md, RL colori.md, RP prove.md, RV design.md. Read of them only the sections the brief names.
- Your checkout: <scratchpad>/m4b2/cloni/documenti, branch m4b2-documenti, BASE c0cd44720ece09652fb52d4debcc9e271436fa0a. Work on that branch in that checkout; commit, but do not push (the coordinator pushes). Never amend: fix a commit with a new one. If the shell's folder moves, use absolute paths.
- /home/user/exosuits is the checkout of the coordinator: never change anything there, except your report and your evidence folder under .superpowers/sdd/2026-12-25-m4b2-verniciare/.
- Counts, per variant: before this task 589 JUnit e 353 in mondo; after it 589 JUnit e 353 in mondo (nessun codice).
- **The heavy slot.** This machine (4 cores, 15 GB) takes one heavy job at a time, and another implementer may be working in another clone while you do. Every Gradle command (build, test, `tools/run_gametests.sh`), every real client run and every dedicated server goes through `bash /home/user/exosuits/.superpowers/sdd/2026-12-25-m4b2-verniciare/modelli/posto.sh <command> [arguments...]`: it waits for its turn, runs the command, returns its exit code, and says on stderr when it takes and leaves the slot. Start it in the background with the output to a file and wait on that file; the turn itself can take half an hour to come, so write code, tests, texts and report meanwhile. Never stop a process you did not start. Commands that are not heavy (the check scripts, the selftests) need no slot; put `nice -n 19` in front of the ones that take more than a few seconds.
- Commit at clean points, and keep your report file current as you go, so that a stopped task can be resumed from your commits and your report. Batch commands to keep your turns few; do not read whole files when the brief gives you the lines.
- Keep temporary files under <scratchpad>/m4b2/t12/, and put the evidence the report cites in /home/user/exosuits/.superpowers/sdd/2026-12-25-m4b2-verniciare/task-12-prove/.
- The repository has a code graph from graphify in graphify-out/, committed: for structural questions about the code use it before grep or raw reads (`graphify def NAME`, `graphify callers NAME`, `graphify outline FILE`, `graphify tests NAME`, `graphify query "..."`; `graphify section "<heading>"` for a document's section), run from your checkout. Do not run `graphify update .` and do not stage, commit or change anything under graphify-out/.
- This task touches only scripts and documents. While you work, a real Minecraft client is being measured on this same machine (4 cores), so: NO Gradle, NO client, NO dedicated server, and `nice -n 19` in front of every command heavier than a grep, one heavy process at a time. The end-of-task commands of the Global Constraints that apply to you are the ones for tasks that do not touch `src/`: check_sources.sh, check_data.sh, check_art.sh, `arm_measure.sh --selftest`, `client_shot.sh --selftest`, `measure_lib.sh --selftest`, with `git diff --stat <BASE> -- src` empty.

## Rules that bind you (besides the brief's Global Constraints)

- One Gradle build, real client or dedicated server at a time on this machine (4 cores, 15 GB). Long commands in the foreground with the longest timeout (600000 ms) and output to a file whose tail you read; past ten minutes, in the background with output to a file, polled. EXO_ACCEPT_EULA=true accepts Minecraft's EULA for the local test server (the owner consented for cloud runs).
- Commits are signed by the environment: never --no-verify, never -c commit.gpgsign=false, never an identity set by hand. Stage files with explicit paths. End the commit message with the attribution lines your environment gives you.
- Code comments and Javadoc in Italian with ASCII apostrophes; identifiers, exceptions, assertion messages and log text in English (but under tools/ the messages of scripts are in Italian, like those already there); comments cite the design ("design M4 §21.3"), never the plan, a task, a ledger, a review or a ruling.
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

Write your full report, in Italian, to /home/user/exosuits/.superpowers/sdd/2026-12-25-m4b2-verniciare/task-12-report.md, early, and keep it current as you go: what you implemented; what you tested and the results; TDD evidence (RED: command and failing output, and why it was expected; GREEN: command and passing output); the end-of-task commands with their outputs (the JUnit count per variant, the four run_gametests.sh lines, the check scripts); files changed; self-review findings; issues or concerns.

Then reply with ONLY (under 15 lines): Status (DONE | DONE_WITH_CONCERNS | BLOCKED | NEEDS_CONTEXT); commits (short SHA and subject); a one-line test summary; your concerns, if any; the report path. If BLOCKED or NEEDS_CONTEXT, put the specifics in the reply itself.
