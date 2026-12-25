You are implementing Task 5: "Le correzioni rimandate agli script di prova", of the plan docs/superpowers/plans/2026-12-24-m4p3-l-arte-del-pesante.md, for the Minecraft mod "Redstone Exoframes" (four variants: 1.20.1-forge, 1.20.1-fabric, 1.21.1-fabric, 1.21.1-neoforge).

## Task Description

Read your task brief first: /home/user/exosuits/.superpowers/sdd/2026-12-24-m4p3-l-arte-del-pesante/task-5-brief.md
It is your requirements, with the exact values to use verbatim. It opens with the plan header: its Global Constraints bind you, and its section "Nomi, numeri e testi comuni" holds the names, types, numbers, fingerprints and measures your task refers to. Your task is the Task 5 section after the last line of dashes. Read the plan's other tasks only if the brief points you to them.

## Context

- Where this fits: the last review of the part before found three small faults in the scripts that try the mod in the real client; all of them existed before that part and none changed what its runs proved. This task mends them, before the sequences are touched again for the real art. Nothing in src/ changes.
- The sentences that describe the three faults as known limits are in tools/client/README.md since the end of the part before: look for them by content, not by the line numbers of the brief ("server.log e client.log li copia se ...", "Il server, invece, dopo l'ultimo comando non lo guarda nessuno", "Va data solo a client_shot.sh: rimasta esportata ...", the entry "La chiusura." under "Cosa non copre"). One more sentence of that README is false already today, and goes with yours: it says that a command with result 0 stops the run. The harness stops on a command that the game refuses with an error (a `fill` that changes nothing, a target that is not there); a command of the mod that answers with an error message and returns 0 (`exoframe debug place` without room, `energy` without a suit) counts as done: check it in `checked` of client_shot.sh and say it right. Each of the sentences on the three faults becomes false with your change, except this part of the last: nobody looks at the player leaving and at the server stopping after the log check. The entry "tre difetti degli script di prova" in section 13 of the heavy design closes with your commit: say there what was done, in one or two sentences, keep what is still true.
- EXO_SHOT_STEPS_ONLY=true left in the environment, no EULA, tried on 24/12 in a throwaway copy of tools/: m3a, m3b, m3c_rules and m3c2 say OK and exit with 0 in a second or two; m3c exits with 1 (a log is missing); m3d, m4a, m4b, m4c, m4d, m4p1 and m4p2 exit with 1 ("mancano gli scatti"), so they never pass for good. The variable goes into the unset of the first four and of m3c (design section 13); the others stay as they are. After the fix the five exit with 2 without starting anything.
- Working fakes exist, as notes of the review that found the faults, read-only for you: <scratchpad>/m4p2/onda/finale/strumenti/ (chiusura_finta.sh, the mod's error at the closing and the dead server; rimedio.sh, the save before the log check; log_vecchio.sh, the build that fails). They were written for one use: copy the idea, write your own in your temporary folder, with the checkout's client_shot.sh copied into a throwaway tree. Nothing of them enters the repository.
- The shape of the fix in alive() is the one already at the other kill -0 "$spid" of the same script. After it, a stopped server must be reported before the client's own disconnection message: check which of the two tests fires first when both are true, and that the message names the right log.
- save-all flush: read what checked does with an answer that says the save failed and with a server that does not answer; on the four variants the wording of the answer differs (vanilla text, see rcon.log of any run). The two real runs of Step 4 are the first time the command goes through checked.
- The two real runs are heavy jobs: before each one look at `pgrep -af 'exo.shot.tag|GradleWrapperMain|gradle-wrapper'`; if a client, a server or a Gradle build of somebody else is running, work on something else and look again in some minutes. Never stop a process you did not start.
- One commit is right for this task.
- The spec behind the plan is docs/superpowers/specs/2026-12-11-exoframe-pesante-design.md, §14 "Le decisioni della 4p-3". Where §14 and an earlier section disagree, §14 holds. The studies the brief cites are in docs/superpowers/specs/ricognizioni/2026-12-24-m4p3/ of your checkout: RG is generatore.md, RV controlli.md, RS strumenti.md, RJ codice.md, RP prove.md, RC camera.md.
- Your checkout: <scratchpad>/m4p3/arte, branch m4p3-arte, BASE 6ac731e4e089910059e6c51a99075ee3638a94a9. Work on that branch in that checkout; commit, but do not push (the coordinator pushes). Never amend: fix a commit with a new one. If the shell's folder moves, use absolute paths.
- /home/user/exosuits is another checkout, where real client runs of the part before are going on: never change anything there, except your report and your evidence folder under .superpowers/sdd/2026-12-24-m4p3-l-arte-del-pesante/.
- Counts, per variant: before this task 502 JUnit e 316 test in mondo per variante; after it 502 JUnit e 316 test in mondo per variante (questo task non ne aggiunge).
- Commit at clean points if the task is long, and keep your report file current as you go, so that a stopped task can be resumed from your commits and your report. Batch commands to keep your turns few.
- Keep temporary files under <scratchpad>/m4p3/t5/, and put the evidence the report cites in /home/user/exosuits/.superpowers/sdd/2026-12-24-m4p3-l-arte-del-pesante/task-5-prove/.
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

Write your full report, in Italian, to /home/user/exosuits/.superpowers/sdd/2026-12-24-m4p3-l-arte-del-pesante/task-5-report.md, early, and keep it current as you go: what you implemented; what you tested and the results; TDD evidence (RED: command and failing output, and why it was expected; GREEN: command and passing output); the end-of-task commands with their outputs (the JUnit count per variant, the four run_gametests.sh lines, the check scripts); files changed; self-review findings; issues or concerns.

Then reply with ONLY (under 15 lines): Status (DONE | DONE_WITH_CONCERNS | BLOCKED | NEEDS_CONTEXT); commits (short SHA and subject); a one-line test summary; your concerns, if any; the report path. If BLOCKED or NEEDS_CONTEXT, put the specifics in the reply itself.
