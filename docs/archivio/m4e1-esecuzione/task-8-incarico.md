You are implementing Task 8: "Checklist e documenti", of the plan docs/superpowers/plans/2026-12-25-m4e1-primo-istante.md, for the Minecraft mod "Redstone Exoframes" (four variants: 1.20.1-forge, 1.20.1-fabric, 1.21.1-fabric, 1.21.1-neoforge).

## Task Description

Read your task brief first: /home/user/exosuits/.superpowers/sdd/2026-12-25-m4e1-primo-istante/task-8-brief.md
It is your requirements, with the exact values to use verbatim. It opens with the plan header: its Global Constraints bind you, and its section "Nomi, numeri e firme comuni" holds the names, types, numbers, fingerprints and measures your task refers to. Your task is the Task 8 section after the last line of dashes. Read the plan's other tasks only if the brief points you to them.

## Context

- Where this fits: the last task of the part. All the code is on the branch and reviewed; a single wave of corrections to the measuring scripts is being made in another clone, and the sequences are running on the four variants from a third one. You write what a person needs: the checklist for the assistant on the owner's PC, and every document that this part made false or left short. No code, no script.
- **The numbers of the final runs are not there yet.** Write the texts now, with the numbers you can already prove (task reports, evidence folders), and put `@@` where a number of the final runs goes, with a list of those places in your report. The coordinator resumes you when the runs are done.
- The checklists follow docs/memoria/come-si-fa.md, section "Checklist PC": read it first. Model of form: the most recent ones in docs/test-in-gioco/ (m4b-riparare-verniciare.md, m4p3-grafica-pesante.md). At most twenty minutes for one variant. The steps must work in the order of the page, each from the state the one before leaves. A view that a step promises is tried in the real client first, with a throwaway run of `tools/client/client_shot.sh`: it needs the heavy slot, which others are using, so group what you try in one or two runs. Then go through the page once more, step by step, naming for yourself the line of code that makes each expectation true.
- What the checklist asks, besides the list in your brief:
  - the two hands on entry with a shield or a torch in the other hand (the films had it empty), and that they come back up if a screen is opened, or the player dies, while R counts;
  - entering while swimming towards a frame on the bottom of a lake: the suit appears lying down and stands up in about half a second. It is a known limit (design M4 §23.8), corrected by the next part: the step says so, and asks only whether it is as described;
  - taking a frame apart from inside with a full inventory: short clicks, and then once with the button held, which must be let go when the frame is in the hand; what falls cannot be picked up for ten seconds;
  - arriving with `/tp` in another dimension next to a wall with the suit on;
  - the station: with the cell chosen, the big square of the tier's colour is veiled like the dyes;
  - what another player sees is the most important step: nobody has seen it yet, and no test in the cloud can.
- Leftovers of the task reviews, all texts, yours:
  1. `docs/test-in-gioco/m4p2-pesante-banco-e-stazione.md` (:54), heavy design §12.14 ("Ora ci finisce solo dove di lato non c'è posto") and `docs/compat.md` ("Restano due casi"): on a carpet or a layer of snow one does go up by 1/16, even with room at the side. The same entry of that checklist opens describing the old behaviour in the present: open with the jars it is about. The 0.4 is per axis: in a corner the step can be longer (§12.14 and the checklist). Heavy design §13, "Nel gioco lo provano i test in mondo … con gli stessi numeri": name the cases tried (column, wall, carpet, sunk, boat).
  2. `docs/compat.md`, the entry on taking a frame apart from inside: what stays on the ground disappears after five minutes, and with a full inventory up to ten things now stay at the player's feet; in creative, after the ten seconds the first goes to the hand and the others are deleted when walked on; "chi ha la tuta addosso" should be "chi non può indossarlo", because it is true on foot too, with the slot taken.
  3. `docs/compat.md`, one entry only, "Il primo istante: che cosa resta": who enters swimming or crawling appears lying down for about 0.65 seconds (design M4 §23.8); on a dedicated server with `entity-broadcast-range-percentage` above 100, beyond 160 blocks the frame is seen but the announcement does not arrive, and who enters slides as before; on 1.21.1-fabric, when a hiccup of the network delivers several ticks together (design M4 §23.8).
  4. `README.md:11` still says that eight free slots are needed, hand included.
  5. `docs/test-in-gioco/m3b-entrare-e-uscire.md`, lines 83, 93 and 126, step 14 and its table; heavy design :35, 525 and 1001; the lines of the M3 design in your brief (two of them were already corrected with the hands).
- Design M4 §23: what went differently, with the true measures, in the way §21 does it at its end ("Che cosa è andato diverso" or the like): the newborn frame drawn turned, found by the films; the player called `Comparsa`; the ten seconds; the window of the hands; what the last review found in the measure (W/finale/revisione-strumenti.md, W being the folder of your brief) and how the wave changed it: for this last point leave a `@@` with one sentence, and write it when you are resumed.
- The rulings of the coordinator are in progress.md, in the folder of your brief, lines that begin with "Ruling": a document that a ruling changed must say the new thing, never the ruling.
- The spec behind the plan is docs/superpowers/specs/2026-11-19-m4-stazione-design.md, §23 "La 4e, Animazioni": for this part §23.1-§23.3 and §23.6-§23.8 (read the parts your task cites), with the earlier sections they refer to; and docs/superpowers/specs/2026-12-11-exoframe-pesante-design.md, §12.14 and §13. Where §23 and an earlier section or a study disagree, §23 holds. The studies the brief cites are in docs/superpowers/specs/ricognizioni/2026-12-25-m4e/ of your checkout: the numbered facts G are in gioco.md, D in disegno.md, A in pilota.md, L in libreria.md, T in prove.md, the choices N in proposta.md ("la proposta"); verifica-gioco.md and verifica-disegno.md correct them and win over them. Read of them only what the brief names.
- Your checkout: <scratchpad>/m4e1/cloni/documenti, branch m4e-documenti, BASE 2bb744b0ab8a815020e4e2b411fa649f85cd7ec3. Work on that branch in that checkout; commit, but do not push (the coordinator pushes). Never amend: fix a commit with a new one. If the shell's folder moves, use absolute paths.
- /home/user/exosuits is the checkout of the coordinator: never change anything there, except your report and your evidence folder under .superpowers/sdd/2026-12-25-m4e1-primo-istante/.
- Counts, per variant: before this task 600 JUnit, 369 in-world tests; after it 600 JUnit, 369 in-world tests (this task does not touch src/ nor tools/).
- **The heavy slot.** This machine (4 cores, 15 GB) takes one heavy job at a time, and another implementer may be working in another clone while you do. Every Gradle command (build, test, `tools/run_gametests.sh`), every real client run and every dedicated server goes through `bash /home/user/exosuits/.superpowers/sdd/2026-12-25-m4e1-primo-istante/modelli/posto.sh <command> [arguments...]`: it waits for its turn, runs the command, returns its exit code, and says on stderr when it takes and leaves the slot. Start it in the background with the output to a file and wait on that file; the turn itself can take half an hour to come, so write code, tests, texts and report meanwhile. Never stop a process you did not start. Commands that are not heavy (the check scripts, the selftests) need no slot; put `nice -n 19` in front of the ones that take more than a few seconds.
- Commit at clean points, and keep your report file current as you go, so that a stopped task can be resumed from your commits and your report. Batch commands to keep your turns few; do not read whole files when the brief gives you the lines.
- Keep temporary files under <scratchpad>/m4e1/t8/, and put the evidence the report cites in /home/user/exosuits/.superpowers/sdd/2026-12-25-m4e1-primo-istante/task-8-prove/.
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

Write your full report, in Italian, to /home/user/exosuits/.superpowers/sdd/2026-12-25-m4e1-primo-istante/task-8-report.md, early, and keep it current as you go: what you implemented; what you tested and the results; TDD evidence (RED: command and failing output, and why it was expected; GREEN: command and passing output); the end-of-task commands with their outputs (the JUnit count per variant, the four run_gametests.sh lines, the check scripts); files changed; self-review findings; issues or concerns.

Then reply with ONLY (under 15 lines): Status (DONE | DONE_WITH_CONCERNS | BLOCKED | NEEDS_CONTEXT); commits (short SHA and subject); a one-line test summary; your concerns, if any; the report path. If BLOCKED or NEEDS_CONTEXT, put the specifics in the reply itself.
