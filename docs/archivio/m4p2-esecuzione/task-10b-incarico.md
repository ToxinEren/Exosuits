You are implementing Task 10b: "Note, README, documenti e riporti", of the plan docs/superpowers/plans/2026-12-24-m4p2-fabbricarlo-e-la-stazione.md, for the Minecraft mod "Redstone Exoframes" (four variants: 1.20.1-forge, 1.20.1-fabric, 1.21.1-fabric, 1.21.1-neoforge).

## Task Description

Read your task brief first: /home/user/exosuits/.superpowers/sdd/2026-12-24-m4p2-fabbricarlo-e-la-stazione/task-10b-brief.md
It is your requirements, with the exact values to use verbatim. It opens with the plan header: its Global Constraints bind you, and its section "Nomi, numeri e testi comuni" holds the names, types, numbers, texts, steps and measures your task refers to. Your task is the Task 10b section after the last line of dashes. Read the plan's other tasks only if the brief points you to them.

## Context

- **Where you work.** Not in /home/user/exosuits, where another agent is changing `src/`, but in this clone, already on its own branch: <scratchpad>/m4p2/clone-documenti, branch m4p2-documenti, BASE as above. Commit there; do not push; the coordinator brings your commits over and settles any conflict. Start your commands with `cd <scratchpad>/m4p2/clone-documenti &&`: the shell's folder can flip back. **No Gradle, no client, no server**: the machine belongs to the other agent.
- **Two stages.** Stage 1, now: everything that does not depend on the client runs of Task 9 (steps 1 to 4 of the brief, with the exceptions below), committed, with the report. Then stop and reply. Stage 2, when the coordinator resumes you: the values measured by the runs on the four variants, the sentences that are true only when the runs and the dedicated servers are done (`strumenti-7` below is one), the final counts, and the "coda" that the last review may add. In stage 1 write in the report the list of what stage 2 must fill in, with file and line; do not leave placeholders in the committed files: a sentence that is not true yet is simply not written yet.
- **The corrections are already found.** Six readers read every document of the piece against the code, and second readers checked each correction: /home/user/exosuits/.superpowers/sdd/2026-12-24-m4p2-fabbricarlo-e-la-stazione/onda/correzioni-documenti.md, 124 entries by file and line, with the sentence of today, the reason, the evidence and the text to use. It is your main input. Apply them; you are still the author: put them in the style and order of each file, join the parts of a note that the readers split, drop a repetition, and check in the code anything that looks wrong to you. In the report, list the entries you did not apply or changed in substance, with the reason. The files that no entry names were read too: you do not have to read them again, apart from what the next point changes.
- **What changed after that reading** (design §12.14, plan Tasks 8c and 8d; read §12.14 first). Another agent is writing the code now; write the documents for the game as it will be after it.
  - Counts: 502 JUnit and **315** game tests per variant. Wherever the brief or an entry says 312, write 315.
  - With an empty cell, or none, who has the eyes inside the frame's box gets back in with an empty-hand click; from outside the charged cell is still needed. Texts to look at: the rows of `m3c-giocarci.md` (around line 147) and `m3b-entrare-e-uscire.md` (around line 69) on entering without a charged cell, and any other place that says that the cell is always needed to enter (`README.md`, the M4 design).
  - From a portal one arrives with the feet on the floor. A placed frame read back from disk has its look at once.
  - A right click held for more than 0.2 seconds does two things on the frame (finding mondo-1 in /home/user/exosuits/.superpowers/sdd/2026-12-24-m4p2-fabbricarlo-e-la-stazione/onda/rilievi-codice.md): the code stays as it is. Add the frame to question 13 of `m3c-giocarci.md`, which today speaks only of the charger, and say "un clic breve" in the notes where a frame is placed while crouching.
  - Only on Fabric 1.20.1, only in the heavy, one cannot climb by jumping and placing full blocks under oneself (finding partita-2): `docs/compat.md`, next to the limits of the heavy's reach (around line 464), and §13; with the two ways that work, slabs and the side face of a neighbouring block.
  - The final review of the tools gave three small fixes, now Task 8d: the verdict of a sequence counts the checks it ran, and two missing logs no longer pass for clean. §13 has one line on it.
- **Not yours**: `tools/client/` as a whole (the agent of Task 8d corrects `tools/client/README.md`, entry `strumenti-15` included); the new checklist `m4p2-pesante-banco-e-stazione.md` (Task 10a, still a draft at /home/user/exosuits/docs/test-in-gioco/m4p2-pesante-banco-e-stazione.md: read it so that your notes and the README point to it correctly, do not copy it into the clone); in `docs/compat.md`, the sentences on when a frame read from disk takes its look and on the refusals when entering, which Task 8c corrects if it finds any.
- §13 also records, one line each: that a deep re-read of the finished code, with second readers, found the five points above, and what was done with each; the reference to §12.14 for the three that changed the game.
- End-of-task commands for you: `bash tools/check_sources.sh`, `bash tools/check_data.sh`, `bash tools/check_art.sh`, and the greps of the brief with 315 in place of 312. Not the builds, `check_jars.sh` and `run_gametests.sh`: `src/` does not change. The JUnit and game-test counts in the "Context" above are those of the piece, for the texts.
- This is the closing documents task of piece 4p-2 of the heavy exoframe ("il pesante"): notes on top of the earlier checklists, README, indexes, and §13 of the heavy design with what the piece carries over.
- Deferred minors and rulings to work into the notes and §13 (from the ledger):
  - Task 1: the station's view codec reads the body build with a ternary; with a third body build the round trip over `FrameBuild.values()` must be added to its JUnit (`StationViewCodec`, `StationViewCodecTest`): §13, among the places a third body build changes.
  - Task 1: step 24 of `m4p1-pesante-dentro-e-fuori.md`: the new `/give` does not say the message to expect in chat, unlike the other `/give` of the same step: add it.
  - Task 1: line 38 of the same checklist ("Cosa non c'è ancora") says that until 4p-2 the station draws the heavy like today's frame: the note on top of the checklist must say it is no longer so with the new jars.
  - Task 1: the preview's margin above the helmet is 3 screen rows (1.5 GUI pixels), measured on the placeholder at GUI scale 2: with the real art (4p-3) the gate is run again; §13.
  - Task 2: in `docs/compat.md` the `CompatItem` entry (around line 115) names only `CellGameTests` among the tests that call `tooltip`; `FrameItemGameTests` calls it too: correct it in the rereading of step 3.
  - Task 3: `docs/compat.md`, the entity's entry (around line 108) does not name `FramePlacement.framesTouching`, and the list of the item's proofs per body build (around line 408) lacks the three new placing tests: add them in the rereading of step 3.
  - Task 4: `docs/compat.md` (around line 281) lists by name the station view's tests of `StationMenuGameTests`, and lacks `heavyViewCarriesItsBuild`: add it in the rereading of step 3.
  - Task 5a: texts made old by the times-three, left to you: `README.md:11` ("le stesse regole di quello di oggi", said of the heavy); `docs/test-in-gioco/m4p1-pesante-dentro-e-fuori.md`, around lines 15, 36, 119, 258, 259 and 301.
  - Task 5b: `README.md:41` and `docs/test-in-gioco/m4p1-pesante-dentro-e-fuori.md:48` still put the two ceilings in the creative runs of `m4p1_shots.sh` and count fourteen checks: they are in the survival run now, and since Task 8b the checks are sixteen (`bordo` and `visuale` are the two new ones); the README's "circa sette minuti e mezzo" to be read against the measured times.
  - Task 6b: `README.md:41` also says that `m4d_shots.sh` has nine checks and takes about four minutes: it has eleven checks in two runs, and takes about six minutes (375 s measured on 1.21.1-neoforge, 376 s on 1.20.1-forge).
  - Task 6b: the GameTest world of 1.20.1-forge is now flat with seed 0 and no structures, like the other three; it still differs in survival mode, easy difficulty and mob spawning (`docs/compat.md` already says that a test sets its own game mode): nothing to do, unless §13 lists open points about the test worlds.
  - Task 7: `docs/test-in-gioco/m3c-giocarci.md:192` still says that no "moved wrongly" line means that client and server agree on the movement: the game writes that line only above 0.25 blocks of gap in a tick, so its absence proves nothing (`tools/client/m3c_shots.sh` and its README line already say it right); `tools/README.md:8` describes `measure_lib.sh` only as common helpers of the checks: since Task 7 it also has the common skeleton of the sequences, with its own `--selftest`.
  - Lights off, for the 4p-3 (§13): the placeholder heavy has only the cell in its mask, so nothing has ever seen the visor, the lamps and the red eyes of the heavy go off; the piece that brings the art looks at them, lit and unlit, from the front and at the height of the visor, by day and in the dark.
  - Task 8b (design §12.7, the view inside the heavy): §13 records that the answer came while the piece was in progress and what it changed (one client mixin common to the four variants; without a torso the leftover slowness is not counted, so on leaving today's exoframe the view widens at most two ticks earlier). `docs/test-in-gioco/m3c-giocarci.md:477` asks the owner whether the narrowed view of today's exoframe bothers them: that question stays open for today's exoframe only; the note on top of the file says that inside the heavy the view is no longer narrowed.
  - Task 8: `README.md:41` lists the client sequences without `m4p2_shots.sh`: add it with its checks and its time.
  - Task 8b, for §13: the measured values of the view (the multiplier the game applies, 1.0000 without a suit): heavy 1.0000 standing, walking and at 0 RE, 1.1500 running; today's exoframe 0.9250 with a charged cell, 1.0525 running. The check `visuale` leaves the heavy only once, and without the rule "no torso, no slowness" the jump showed in 2 exits out of 8: the sequence may miss that defect coming back (its header says so). `AimLog` writes a third line, `View fov=<value>`.
  - The final review of the code asked for one change, done before Task 8b: the flat GameTest world of 1.20.1-forge now has the void biome (`generator-settings`), so nothing spawns in it, like the other three. The item of Task 6b above ("it still differs in survival mode, easy difficulty and mob spawning") is therefore old on the spawning: game mode and difficulty still differ.
  - The heavy's art package is back since 24/12 (design §4.6 has the new fingerprints and the place): nothing in these documents should say that it is missing.
- The spec behind the plan is docs/superpowers/specs/2026-12-11-exoframe-pesante-design.md, §12 "Le decisioni della 4p-2" and §6.2 (with its block "Prove che con il difetto devono essere rosse"). Where §12 and an earlier section disagree, §12 holds. The reconnaissance docs/superpowers/specs/ricognizioni/2026-12-24-m4p2.md has the map of the code with file and line.
- Repository: the clone <scratchpad>/m4p2/clone-documenti, branch m4p2-documenti, BASE 679e2962810c55597eb664cc075cb4edd207cb0d. Work on that branch in that checkout; commit, but do not push (the coordinator pushes). Never amend: fix a commit with a new one.
- Counts, per variant: before this task 502 JUnit and 315 game tests; after it 502 JUnit and 315 game tests.
- Commit at clean points if the task is long, and keep your report file current as you go, so that a stopped task can be resumed from your commits and your report. Batch commands to keep your turns few.
- Real client and dedicated server: xdotool, glxinfo and the Mesa drivers are installed. For a run longer than about ten minutes, start it in the background with its output to a file and wait with `timeout 590 tail --pid=<PID> -f /dev/null`, repeated; never end your turn while a run is going. Stop only processes you started. Keep run folders under <scratchpad>/m4p2/t10b/, and put the evidence the report cites (verdict lines, measures, the shots a later task or the coordinator needs) in /home/user/exosuits/.superpowers/sdd/2026-12-24-m4p2-fabbricarlo-e-la-stazione/task-10b-prove/.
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

Write your full report, in Italian, to /home/user/exosuits/.superpowers/sdd/2026-12-24-m4p2-fabbricarlo-e-la-stazione/task-10b-report.md, early, and keep it current as you go: what you implemented; what you tested and the results; TDD evidence (RED: command and failing output, and why it was expected; GREEN: command and passing output); the end-of-task commands with their outputs (the JUnit count per variant, the four run_gametests.sh lines, the check scripts); files changed; self-review findings; issues or concerns.

Then reply with ONLY (under 15 lines): Status (DONE | DONE_WITH_CONCERNS | BLOCKED | NEEDS_CONTEXT); commits (short SHA and subject); a one-line test summary; your concerns, if any; the report path. If BLOCKED or NEEDS_CONTEXT, put the specifics in the reply itself.
