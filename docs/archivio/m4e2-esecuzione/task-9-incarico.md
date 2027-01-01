You are implementing Task 9: "L'ingresso in un pacco solo", of the plan docs/superpowers/plans/2027-01-01-m4e2-la-tuta-che-si-apre.md, for the Minecraft mod "Redstone Exoframes" (four variants: 1.20.1-forge, 1.20.1-fabric, 1.21.1-fabric, 1.21.1-neoforge).

## Task Description

Read your task brief first: /home/user/exosuits/.superpowers/sdd/2027-01-01-m4e2-la-tuta-che-si-apre/task-9-brief.md
It is your requirements, with the exact values to use verbatim. It opens with the plan header: its Global Constraints bind you, and its section "Nomi, numeri e firme comuni" holds the names, types, numbers, fingerprints and measures your task refers to. Your task is the Task 9 section after the last line of dashes. Read the plan's other tasks only if the brief points you to them.

## Context

- Where this fits: the piece is nearly done. A throwaway trial with a fake player in a real client (task-6-report.md, "Il fotogramma in mezzo") found that about one entry in a hundred has one game frame drawn between the three packets of the entry. This task makes them travel as one. It changes no packet format and no drawing.
- Read first: design M4 §23.12 (yours) and §23.3 (what is there now), in `docs/superpowers/specs/2026-11-19-m4-stazione-design.md`; then task-6-report.md, in the folder of your brief, sections "Come si guarda", "Il fotogramma in mezzo" and "Per riusarla".
- Already checked, do not redo: `ClientPacketListener.handleBundlePacket` handles every packet of a bundle inside one task of the client's queue, on the four game jars [javap]. The network library of the two Fabric variants takes a mod message inside a bundle, on the client's own thread too [its sources, the exact versions this mod requires]. Architectury has `NetworkManager.toPacket` on both versions; it returns `Packet<?>`.
- Known differences: the constructor of `ClientboundBundlePacket` takes `Iterable<Packet<ClientGamePacketListener>>` on 1.20.1 and `Iterable<Packet<? super ClientGamePacketListener>>` on 1.21.1. On 1.20.1 a mod message is a buffer that the receiver reads and releases: one for each player, never shared. Where the client's handler is queued again (at least on 1.21.1-fabric), the announcement runs after the slots and the removal of the same bundle, still before the next frame: that is fine, and it is why `accept` must not depend on the order.
- `PacketRecorder` already opens bundles, but it does not know a mod message inside one, and `Sent` does not say what travelled together. Add the least that lets the test fail when the three travel apart.
- The count of step 4: `guarda.patch` was made on `27a1edf` and hooks `SuitMotion`, so it will not apply cleanly on your code: resolve it in a copy under <scratchpad>/m4e2/t9/, never in your clone. The switches that break things on purpose are not needed for the count. The trial never ran on 1.20.1-fabric: keep one strip of an entry into the heavy frame there, seen from three quarters.
- On 1.21.1-neoforge most of the bad frames fell in the first twenty seconds of a run: count from the first entry, and do not warm up.
- Not yours: anything under `tools/` (another implementer is working there now), and `client/SuitClosing`, `FrameSounds`, `SuitModelItem`, `OpeningBonesTest`, which a later round will touch.
- The heavy slot is shared with the implementer who films and with a chain of shots of the coordinator: you will wait. Disk: about 20 GB free for everyone; delete your own films once read.
- The spec behind the plan is docs/superpowers/specs/2026-11-19-m4-stazione-design.md, §23 "La 4e, Animazioni": for this part §23.1, §23.4-§23.9 and §23.11 (read the parts your task cites) (§23.11 comes with the documents of the piece before: until your checkout has it, read it in <scratchpad>/m4e1/cloni/documenti/), with the earlier sections they refer to; for the heavy frame also docs/superpowers/specs/2026-12-11-exoframe-pesante-design.md, the sections the code comments cite. The numbers of the movement are in docs/superpowers/specs/anteprime/2026-12-25-m4e/README.md, rows "Oggi, A" and "Pesante, A" only. Where the plan's last section ("Decisioni del piano") departs from §23 it says why, and the plan holds; where §23 and an earlier section or a study disagree, §23 holds. The studies the brief cites are in docs/superpowers/specs/ricognizioni/2026-12-25-m4e/ of your checkout: the numbered facts G are in gioco.md, D in disegno.md, A in pilota.md, L in libreria.md, T in prove.md, the choices N in proposta.md ("la proposta"); verifica-gioco.md and verifica-disegno.md correct them and win over them. Read of them only what the brief names.
- Your checkout: <scratchpad>/m4e2/cloni/pacco, branch m4e2-pacco, BASE 6e398ef329ac00854beba2f8b7f45949de1ceb3a. Work on that branch in that checkout; commit, but do not push (the coordinator pushes). Never amend: fix a commit with a new one. If the shell's folder moves, use absolute paths.
- /home/user/exosuits is the checkout of the coordinator: never change anything there, except your report and your evidence folder under .superpowers/sdd/2027-01-01-m4e2-la-tuta-che-si-apre/.
- Counts, per variant: before this task 621 JUnit / 375 in-world; after it 621 / 375 (say why if it changes).
- **The heavy slot.** This machine (4 cores, 15 GB) takes one heavy job at a time, and another implementer may be working in another clone while you do. Every Gradle command (build, test, `tools/run_gametests.sh`), every real client run and every dedicated server goes through `bash /home/user/exosuits/.superpowers/sdd/2027-01-01-m4e2-la-tuta-che-si-apre/modelli/posto.sh <command> [arguments...]`: it waits for its turn, runs the command, returns its exit code, and says on stderr when it takes and leaves the slot. Start it in the background with the output to a file and wait on that file; the turn itself can take half an hour to come, so write code, tests, texts and report meanwhile. Never stop a process you did not start. Commands that are not heavy (the check scripts, the selftests) need no slot; put `nice -n 19` in front of the ones that take more than a few seconds.
- Commit at clean points, and keep your report file current as you go, so that a stopped task can be resumed from your commits and your report. Batch commands to keep your turns few; do not read whole files when the brief gives you the lines.
- Keep temporary files under <scratchpad>/m4e2/t9/, and put the evidence the report cites in /home/user/exosuits/.superpowers/sdd/2027-01-01-m4e2-la-tuta-che-si-apre/task-9-prove/.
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

Write your full report, in Italian, to /home/user/exosuits/.superpowers/sdd/2027-01-01-m4e2-la-tuta-che-si-apre/task-9-report.md, early, and keep it current as you go: what you implemented; what you tested and the results; TDD evidence (RED: command and failing output, and why it was expected; GREEN: command and passing output); the end-of-task commands with their outputs (the JUnit count per variant, the four run_gametests.sh lines, the check scripts); files changed; self-review findings; issues or concerns.

Then reply with ONLY (under 15 lines): Status (DONE | DONE_WITH_CONCERNS | BLOCKED | NEEDS_CONTEXT); commits (short SHA and subject); a one-line test summary; your concerns, if any; the report path. If BLOCKED or NEEDS_CONTEXT, put the specifics in the reply itself.
