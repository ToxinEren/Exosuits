You are implementing Task 8: "Checklist e documenti", of the plan docs/superpowers/plans/2027-01-01-m4e2-la-tuta-che-si-apre.md, for the Minecraft mod "Redstone Exoframes" (four variants: 1.20.1-forge, 1.20.1-fabric, 1.21.1-fabric, 1.21.1-neoforge).

## Task Description

Read your task brief first: /home/user/exosuits/.superpowers/sdd/2027-01-01-m4e2-la-tuta-che-si-apre/task-8-brief.md
It is your requirements, with the exact values to use verbatim. It opens with the plan header: its Global Constraints bind you, and its section "Nomi, numeri e firme comuni" holds the names, types, numbers, fingerprints and measures your task refers to. Your task is the Task 8 section after the last line of dashes. Read the plan's other tasks only if the brief points you to them.

## Context

- Where this fits: the last task of the piece. All the code is on the branch and reviewed; a single wave of small corrections (comments, one sound loop with its tests, the scripts under tools/client/ and their README) is made in another clone, and the sequences run on the four variants from a third one. You write what a person needs: the checklist for the assistant on the owner's PC, and every document that this piece made false or left short. No code, no script.
- **The numbers of the final runs are not there yet.** Write the texts now, with the numbers you can already prove (task reports, evidence folders), and put `@@` where a number of the final runs goes, with a list of those places in your report. The coordinator resumes you when the runs are done.
- The checklists follow docs/memoria/come-si-fa.md, section "Checklist PC": read it first. This one exists, `docs/test-in-gioco/m4e-animazioni.md`, written for the piece before (seventeen steps, still what the owner has not done): it becomes the checklist of both pieces, and someone who starts today does it once. At most thirty minutes for one variant, all told. The steps must work in the order of the page, each from the state the one before leaves. A view that a step promises is tried in the real client first, with a throwaway run of `tools/client/client_shot.sh`: it needs the heavy slot, which others are using, so group what you try in one or two runs. Then go through the page once more, step by step, naming for yourself the line of code that makes each expectation true.
- What the checklist asks, besides the list in your brief:
  - how to tell the jars of this piece from the ones before: `/exoframe debug opening` exists only now;
  - the step with two players (15) is still the one that matters, but it is no longer the first look: a trial with a fake player in a real client has seen it (task-6-report.md). Who watches stands in front or at three quarters: from the side the arms open towards him and only the helmet shows. The warning "nel cloud nessuna prova può mostrarlo" is no longer true; what the cloud cannot do is a second real player over a real network;
  - in single player, because in the cloud the server is always dedicated: Esc halfway (the opening stops, goes on when one comes back, and the closing sound falls once), dying and leaving halfway, going back into the world with the suit on (closed, no sound);
  - the closing sound: with subtitles on, the two candidates read the same (`subtitles.block.generic.place`), so they are compared by ear, with `playsound`;
  - `debug opening play` in first person lets the pilot's hand be seen for an instant: it restarts the count of the entry. It is not a defect. `debug opening` belongs to the player, not to the suit: after a held percentage, `off`;
  - things that look odd and are not defects: who dies with the suit open leaves it closed at once (the placed frame is always closed, §23.4); who is hurt right after entering takes a step (it is the game); with the head turned far, the helmet of today's frame can enter the shoulder plate while it opens (§23.8).
- Leftovers of the reviews, all texts, yours:
  1. `docs/compat.md`: the line that says the suit opens "per ora solo con la prova di `/exoframe debug opening`" (about :243) is false: the worn suit asks `SuitMotion.opening`, the placed frame only `DebugOpening.pose`. The limit "chi entra nuotando, o a carponi" goes away, and with it "Restano tre casi" and "Il primo caso si è visto nel client vero" (about :562-567). (The sentence about what another player sees, :47, is already right.)
  2. `README.md`: the list of the operators' commands (about :37) lacks `debug opening`; the sequence `m4e_shots.sh` (about :43) is still the one of the piece before: now still poses and films, 48 checks, about eleven minutes per variant (its own text is the head of the script and tools/client/README.md, which the other clone is correcting: do not touch them).
  3. The checklist, `m4e-animazioni.md`: line 43 names a test that has a new name (`announcedLocalPlayerStandsInPlaceAtOnce`); 46 describes the old sequence; 35 and 78 say that the different turn of the announcement is of Fabric 1.21.1 alone: now both Fabric variants run it after the rest of the bundle, always before drawing.
  4. Design M4: §23.3 (the local player moved "solo se stava cavalcando"), §23.7 ("da terra non si sposta") and §23.8 (the order "è lo stesso su tre varianti") are false since the entry travels in one bundle (§23.12); §23.8, first point: a fake player in the real client has been tried, and how it went; §23.5, S8, in one line; §23.5 and §23.7 wherever they give the number of a threshold that the films changed (task-5-report.md, "Dove mi scosto dal piano").
- Design M4 §23: a new section at the end, "La 4e-2, fatta: che cosa è andato diverso, e le misure", in the way §23.11 does it. From the reports: what the still poses measured (task-3-report.md), what the films measured (task-5-report.md), what who watches sees (task-6-report.md), the count before and after the single bundle (task-9-report.md); what went differently from the plan; what is left for later. Do not repeat what §23.4-§23.12 already say.
- The rulings of the coordinator are in progress.md, in the folder of your brief, lines that begin with "Ruling": a document that a ruling changed must say the new thing, never the ruling.
- The owner gave his yes to the numbers of version A (27 December). Which closing sound, and how loud, is still his choice: the checklist asks it, and no text says it is decided.
- The spec behind the plan is docs/superpowers/specs/2026-11-19-m4-stazione-design.md, §23 "La 4e, Animazioni": for this part §23.1, §23.4-§23.9, §23.11 and §23.12 (read the parts your task cites), with the earlier sections they refer to; for the heavy frame also docs/superpowers/specs/2026-12-11-exoframe-pesante-design.md, the sections the code comments cite. The numbers of the movement are in docs/superpowers/specs/anteprime/2026-12-25-m4e/README.md, rows "Oggi, A" and "Pesante, A" only. Where the plan's last section ("Decisioni del piano") departs from §23 it says why, and the plan holds; where §23 and an earlier section or a study disagree, §23 holds. The studies the brief cites are in docs/superpowers/specs/ricognizioni/2026-12-25-m4e/ of your checkout: the numbered facts G are in gioco.md, D in disegno.md, A in pilota.md, L in libreria.md, T in prove.md, the choices N in proposta.md ("la proposta"); verifica-gioco.md and verifica-disegno.md correct them and win over them. Read of them only what the brief names.
- Your checkout: <scratchpad>/m4e2/cloni/documenti, branch m4e2-documenti, BASE 06c9ca58221398b7b653bfd9615873be0e244539. Work on that branch in that checkout; commit, but do not push (the coordinator pushes). Never amend: fix a commit with a new one. If the shell's folder moves, use absolute paths.
- /home/user/exosuits is the checkout of the coordinator: never change anything there, except your report and your evidence folder under .superpowers/sdd/2027-01-01-m4e2-la-tuta-che-si-apre/.
- Counts, per variant: before this task 621 JUnit and 375 in-world tests; after it 621 JUnit and 375 in-world tests, unchanged: this task touches no code.
- **The heavy slot.** This machine (4 cores, 15 GB) takes one heavy job at a time, and another implementer may be working in another clone while you do. Every Gradle command (build, test, `tools/run_gametests.sh`), every real client run and every dedicated server goes through `bash /home/user/exosuits/.superpowers/sdd/2027-01-01-m4e2-la-tuta-che-si-apre/modelli/posto.sh <command> [arguments...]`: it waits for its turn, runs the command, returns its exit code, and says on stderr when it takes and leaves the slot. Start it in the background with the output to a file and wait on that file; the turn itself can take half an hour to come, so write code, tests, texts and report meanwhile. Never stop a process you did not start. Commands that are not heavy (the check scripts, the selftests) need no slot; put `nice -n 19` in front of the ones that take more than a few seconds.
- Commit at clean points, and keep your report file current as you go, so that a stopped task can be resumed from your commits and your report. Batch commands to keep your turns few; do not read whole files when the brief gives you the lines.
- Keep temporary files under <scratchpad>/m4e2/t8/, and put the evidence the report cites in /home/user/exosuits/.superpowers/sdd/2027-01-01-m4e2-la-tuta-che-si-apre/task-8-prove/.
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

Write your full report, in Italian, to /home/user/exosuits/.superpowers/sdd/2027-01-01-m4e2-la-tuta-che-si-apre/task-8-report.md, early, and keep it current as you go: what you implemented; what you tested and the results; TDD evidence (RED: command and failing output, and why it was expected; GREEN: command and passing output); the end-of-task commands with their outputs (the JUnit count per variant, the four run_gametests.sh lines, the check scripts); files changed; self-review findings; issues or concerns.

Then reply with ONLY (under 15 lines): Status (DONE | DONE_WITH_CONCERNS | BLOCKED | NEEDS_CONTEXT); commits (short SHA and subject); a one-line test summary; your concerns, if any; the report path. If BLOCKED or NEEDS_CONTEXT, put the specifics in the reply itself.
