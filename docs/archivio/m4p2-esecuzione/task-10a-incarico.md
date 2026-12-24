You are implementing Task 10a: "La checklist", of the plan docs/superpowers/plans/2026-12-24-m4p2-fabbricarlo-e-la-stazione.md, for the Minecraft mod "Redstone Exoframes" (four variants: 1.20.1-forge, 1.20.1-fabric, 1.21.1-fabric, 1.21.1-neoforge).

## Task Description

Read your task brief first: /home/user/exosuits/.superpowers/sdd/2026-12-24-m4p2-fabbricarlo-e-la-stazione/task-10a-brief.md
It is your requirements, with the exact values to use verbatim. It opens with the plan header: its Global Constraints bind you, and its section "Nomi, numeri e testi comuni" holds the names, types, numbers, texts, steps and measures your task refers to. Your task is the Task 10a section after the last line of dashes. Read the plan's other tasks only if the brief points you to them.

## Context

- This is a documents-only task of piece 4p-2 of the heavy exoframe ("il pesante"): the checklist for the assistant on the owner's PC, who did not follow the work and cannot ask questions. The model to follow for form and tone is `docs/test-in-gioco/m4p1-pesante-dentro-e-fuori.md`.
- Every promise of the checklist is checked in the real client with a throwaway sequence before it is written; the measures and the shots already made by the previous tasks count, if you name them in the report.
- **You work in two stages, because the machine is busy now.** The coordinator's real-client runs (forty-eight, one after the other, about three hours and a half) use this same checkout.
  - *Stage 1, now*: no Gradle build, no client, no server, and no change to anything but your new file (in particular nothing under `tools/`: bash reads the sequences while they run). Write the whole checklist, checked against the code, the data, the language files and the evidence that exists. In your report keep a table with one row per promise: step, promise, what proves it (file and line, an existing shot or measure with its path, or "to try"). For every row "to try" write now the throwaway sequence of `client_shot.sh` that will prove it, in your evidence folder, as few runs as possible, ready to start with the variant as its argument. Commit the draft; the commit message says that the trials in the client are still missing. Then report "stage 1 done".
  - *Stage 2, later*: the coordinator resumes you when the machine is free. You run the prepared sequences, correct what they contradict, commit, and close the report.
- The reports of the tasks before this one say what the real client has already shown, with the shots in their `task-N-prove/` folders next to your brief: Task 1 (the station's preview on the four variants), 5a (steps, energy, damage), 6a and 6b (the lights off and on), 8 (`m4p2_shots.sh`: icon, lights by day and in the dark, placing on the ground and on the station, the preview at four angles, the recipe unlocked, all the pieces taken off by hand from the ground in survival, helmet included), 8b (the view).
- The game's Italian texts: ~/.gradle/caches/fabric-loom/assets/objects/9a/9a07b41ffeda89590e902b023c1f9dc0ceceed84 is `it_it.json`, the same file for 1.20.1 and 1.21.1.
- **The placeholder heavy has only the cell lit** (seen in the client on 24/12, worn, from the front, by day and in the dark: no visor glass, no eyes, no lamps; the design's §4.5). So for the heavy the checklist asks for the cell, on and off; the eyes and the visor come with the art (4p-3) and must not be asked for now. Today's suit has the cell, the lamps and the visor glass.
- What no shot of this piece has seen so far, and the checklist must therefore ask for by eye: today's **placed** frame with the lights off (only a game test covers its data); the lights off in the inventory drawing, in the station's preview and on the first-person arm. Today's worn suit with the lights off is seen from behind (`m4d_shots.sh`, run B) and, in a throwaway run of Task 6a, from the front on 1.21.1-neoforge and 1.20.1-forge. If the report of Task 8 or 9 names a shot of one of these, use it instead.
- **The view inside the heavy** (design §12.7) changed while the piece was in progress: on 24/12 the owner answered question 12 ("Togli lo zoom"). Inside the heavy the slowness of the suit no longer narrows the view: standing, walking and with an empty cell it is the view of a player without a suit, and running widens it as usual; today's exoframe still narrows it, more with an empty cell. The checklist lets the owner see it: the same spot looked at without a suit, in the heavy (also at 0 RE), and in today's exoframe. With the game's "FOV Effects" at 0 nothing of this shows: the step says to look at that option first. Measured in the client (the multiplier the game applies to the field of view, 1.0000 without a suit): in the heavy 1.0000 standing, walking and at 0 RE, 1.1500 running; in today's exoframe 0.9250 walking or standing with a charged cell, 1.0525 running.
- The spec behind the plan is docs/superpowers/specs/2026-12-11-exoframe-pesante-design.md, §12 "Le decisioni della 4p-2" and §6.2 (with its block "Prove che con il difetto devono essere rosse"). Where §12 and an earlier section disagree, §12 holds. The reconnaissance docs/superpowers/specs/ricognizioni/2026-12-24-m4p2.md has the map of the code with file and line.
- Repository: /home/user/exosuits, branch m4p2-banco, BASE defac98c517126cb76ba8f9b2356aee6a09f752f. Work on that branch in that checkout; commit, but do not push (the coordinator pushes). Never amend: fix a commit with a new one.
- Counts, per variant: before this task 501 JUnit and 312 game tests; after it 501 JUnit and 312 game tests.
- Commit at clean points if the task is long, and keep your report file current as you go, so that a stopped task can be resumed from your commits and your report. Batch commands to keep your turns few.
- Real client and dedicated server: xdotool, glxinfo and the Mesa drivers are installed. For a run longer than about ten minutes, start it in the background with its output to a file and wait with `timeout 590 tail --pid=<PID> -f /dev/null`, repeated; never end your turn while a run is going. Stop only processes you started. Keep run folders under <scratchpad>/m4p2/t10a/, and put the evidence the report cites (verdict lines, measures, the shots a later task or the coordinator needs) in /home/user/exosuits/.superpowers/sdd/2026-12-24-m4p2-fabbricarlo-e-la-stazione/task-10a-prove/.
- The repository has a code graph from graphify in graphify-out/, committed: for structural questions about the code use it before grep or raw reads (`graphify def NAME`, `graphify callers NAME`, `graphify outline FILE`, `graphify tests NAME`, `graphify query "..."`; `graphify section "<heading>"` for a document's section). Do not run `graphify update .` and do not stage, commit or change anything under graphify-out/: the coordinator refreshes the graph after each task. The graph reflects HEAD before your changes.

## Rules that bind you (besides the brief's Global Constraints)

- One Gradle build, real client or dedicated server at a time on this machine (4 cores, 15 GB). Long commands in the foreground with the longest timeout (600000 ms) and output to a file whose tail you read; past ten minutes, in the background with output to a file, polled. EXO_ACCEPT_EULA=true accepts Minecraft's EULA for the local test server (the owner consented for cloud runs).
- Commits are signed by the environment: never --no-verify, never -c commit.gpgsign=false, never an identity set by hand. Stage files with explicit paths. End the commit message with the attribution lines your environment gives you.
- Code comments and Javadoc in Italian with ASCII apostrophes; identifiers, exceptions, assertion messages and log text in English; comments cite the design ("design exoframe pesante §2.3"), never the plan, a task, a ledger, a review or a ruling.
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

Write your full report, in Italian, to /home/user/exosuits/.superpowers/sdd/2026-12-24-m4p2-fabbricarlo-e-la-stazione/task-10a-report.md, early, and keep it current as you go: what you implemented; what you tested and the results; TDD evidence (RED: command and failing output, and why it was expected; GREEN: command and passing output); the end-of-task commands with their outputs (the JUnit count per variant, the four run_gametests.sh lines, the check scripts); files changed; self-review findings; issues or concerns.

Then reply with ONLY (under 15 lines): Status (DONE | DONE_WITH_CONCERNS | BLOCKED | NEEDS_CONTEXT); commits (short SHA and subject); a one-line test summary; your concerns, if any; the report path. If BLOCKED or NEEDS_CONTEXT, put the specifics in the reply itself.
