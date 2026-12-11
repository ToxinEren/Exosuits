You are implementing Task 8: texts, documents, the PC checklist and the riporti

## Task Description

Read your task brief first: /home/user/exosuits/.superpowers/sdd/2026-12-04-m4b1-riparare/task-8-brief.md
It contains the full task text from the plan.

## Context

Project: the Minecraft mod "Redstone Exoframes", four variants (1.20.1-forge, 1.20.1-fabric, 1.21.1-fabric, 1.21.1-neoforge), checkout /home/user/exosuits, branch m4-stazione (BASE 5420a4e). This is Task 8 (BASE d034712; checkout /home/user/exosuits, branch m4-stazione) of the plan docs/superpowers/plans/2026-12-04-m4b1-riparare.md, piece "4b-1, Riparare" of milestone M4; binding spec: design docs/superpowers/specs/2026-11-19-m4-stazione-design.md §19 (§19.1 item 8 for the m4a note and the READMEs; §19.5 "La checklist per il PC"; §19.6; §19.7 English only) and §15 "Per i prossimi piani". Done before you: Tasks 1-7 and 9-10 (the station's replies in the cost row, English only, debug words bare/scrap/off, RepairMaterial, RepairRule and Payment, repair at the station, the repair widgets, the field repair kit, m4b_shots.sh with the reference shots and the dedicated server; last commit d034712). Read also .superpowers/sdd/2026-12-04-m4b1-riparare/contesto-comune.md (the plan without the task sections) and Task 7's report .superpowers/sdd/2026-12-04-m4b1-riparare/task-8-report.md (its measured values go to §20). Never read the whole plan file. This task changes documents and, at most, en_us.json: no code.

Decisions already taken by the coordinator that touch this task (ledger rulings and deferred findings):
- English only (design §19.7, the owner's decision of 4/12): lang/it_it.json no longer exists and must not come back. Step 1 checks every key of the "Testi" table in en_us.json only (StationTexts.KEYS, RepairKitItem.TEXT_KEYS) with its English text; the brief's it_it.json grep becomes `test ! -e src/main/resources/assets/redstone_exoframes/lang/it_it.json`. The checklist quotes the mod's texts in English as en_us.json writes them ("Repair", "All: N", "All pieces", ...) and checks the replies in English only, plus one step with the game set to Italiano showing that the mod's texts stay English. The documents stay in Italian.
- B12: after this task 443 JUnit per variant (the brief says 445) and 281 game tests.
- B15: the checklist types the debug words bare, scrap, off (`/exoframe debug wear scrap 3` where the brief writes rottame).
- D2 (Task 10's review): in all eight checklists (note line / block head: m3a:13/:11, m3b:11/:9, m3c:26/:24, m3d:15/:13, m4a-stazione:13/:11, m4a1:21/:19, m4c:15/:13, m4d:11/:9) the older-jar line sits inside the block headed for 4b-1 jars. Give it a head note of its own, valid for every jar, for example "> **Le parole del comando di debug** (con ogni jar): i passi scrivono `bare`, `scrap`, `off`, le parole dei jar della parte 4b-1 e di dopo; se la chat risponde a una di queste con un errore di comando, i jar sono di prima: scrivi `nudo`, `rottame`, `via`." Point B of m4d-grafica.md keeps `rottame` (it uses the older jars). The new m4b1-riparare.md gets the same note.
- A1 = B3 (Task 1's review): README.md:38 (m4a_shots.sh "otto controlli", no replies) and docs/test-in-gioco/m4a-stazione.md lines 27, 30-31, 47, 101, 173, 178, 183 (replies on the action bar, the old failed text) and its header pointer: Step 3's head note must cover each of those lines (check them one by one); fix README.md:38.
- E1 (Task 2's review): tools/README.md:34-37 says every wanted warning of tools/log_allowlist.txt is exact; the client line for station.repairMaterialScrap with an unknown id is "at most once" (the default-config sequences write it 0 times; the dedicated-server step counts it once by itself). Say so in one sentence.
- E3 (Task 2's review, low priority): README.md's 4b-1 config sentence: a number or true/false in place of the material id is read as text and falls back to the default by itself, with its log line (an array or an object still resets the whole file).
- Task 6's report: README.md:11 says "otto ricette"; with the kit there are nine (count the recipes in the data).
- C2 (Task 9's review) and J5 (Task 5's review): docs/compat.md:252, 261, 267, 268, 386 quote the mod's texts in Italian ("Ripara", "Tutto: N", "Tutti", "Vuoto", "Custodisce un'armatura"): write the English text from en_us.json, or the key.
- J3 (Task 5's review): docs/compat.md:279 "La schermata la mostra nel pannello del telaio, nell'intestazione e nell'anteprima": add "e nei widget della riparazione".
- K3 (Task 6's review): docs/compat.md:434-435: the main-hand item with its own use (shield, bow, trident) sits in the cooldown bullet, while :434 says the off-hand kit repairs with "un'arma" in the main hand: move that sentence into :434 and write "un oggetto senza un uso suo (spada, blocco, bastone)".
- B3: the game's client skips Item.use while the kit is on cooldown and tries the other hand: in the checklist the shield step uses clicks more than a second apart, the held-key step has an empty off hand, the weapon step uses a sword; record it in §20.
- The kit's cases only a real client shows become checklist steps: the kit aimed at a bed inside the suit (may not start: accepted, §19.6); a shield, food or bow in the other hand; the key held down (one kit per second, the messages readable); the client/server cooldown lag.
- §20 also records: B6 (plan Decision 21: off without icon wins in creative with nothing to repair, over the letter of §19.4 choice 8, since choice 5 is the specific rule for the selection); J6 (in creative the tooltip shows "Free in creative" in place of the cost, so with a large config "All: 999+" shows the exact units nowhere: free wins, nothing is paid in creative); E4 (Task 2's review: SERVER_STARTED in place of SERVER_STARTING would prove the start hook on the four game-test servers; Fabric's game-test server does not fire SERVER_STARTING and uses the first-use fallback); B16 below; Task 7's measured values (thresholds, MESSAGE_RECT, FRAME_RECT, sequence durations).
- Task 7's report: README.md:40 still says "otto controlli" and tools/README.md:6 lacks m4b_shots.sh: add it to both; m4a-stazione.md's head note also says that the m4a reference shots were redone with the repair row. §20 records that FRAME_RECT is 960x406+0+0 (at the brief's camera the frame fills the view, so kit-telaio excludes only the bottom rows), the bone-meal check of kit-tuta (B17) and the off-hand sync after a station payment (B18).
- Task 7's fix round: design §19.5 still describes step 10 in creative, the old kit-tuta and seven checks: §20 records what changed (B17: step 10 in survival with bone meal in the off hand, the bone-meal assertions, kit-tuta's whole-shot accounting with the armor row, hotbar slot 0 and the hand; eight checks; B18 and the review's L1: after a station payment taken from the off hand, Payment.take sends the client that one inventory slot (a containerId -2 packet for slot 40; a broadcast of the whole inventory menu would mark armor slots as sent while the client drops them under the station), and the seconda-mano check proves it; L2: materiale also measures the number, with its own white threshold in NUMBER_RECT, so §19.5's materiale row needs that phrase; N1: after that send the inventory menu's record of the off hand is updated too, so the close re-sends it when it changed again, and the new check chiusura proves it: m4b_shots.sh has nine checks, not seven), and §19.5 gets a one-line pointer to §20 where it describes those; docs/compat.md:277 says that the off-hand slot is sent to the client after a payment with the station open (the -2 slot packet).
- B16: "Cost: 2 Iron Ingot" and "+90 points, 2 Iron Ingot" have no plural (the game's item names have none): in 4b-1 the texts stay as the design writes them (Task 7's reference shots show them); the form of a count before an item name (for example "2 × Iron Ingot") is for 4b-2, which rebuilds the cost row and its shots: a riporto for 4b-2 in §20.
- The checklist follows m4a1-banco.md's form and m4d-grafica.md's log rule (every ERROR and WARN line of each session, with its trace; the known harmless ones named). A view the checklist asks to look at must have been seen in the cloud's real client (the m4a and m4b shots are that proof; docs/memoria/come-si-fa.md, "checklist"), and every expectation names the code line that makes it true.

Working rules of this project: one Gradle build, real client or dedicated server at a time on this machine (4 cores, 15 GB); long commands in the foreground (a run close to the 600 s tool limit may use run_in_background, one at a time); EXO_ACCEPT_EULA=true accepts Minecraft's EULA for the local test server (the owner consented for cloud runs). Javadoc and comments in Italian with ASCII apostrophes; identifiers, exceptions and log text in English; comments cite the design ("design M4 §19"), never the plan, a task, a ledger, a review or a ruling. No names of AI models or vendors anywhere, no personal data ("il proprietario", "l'assistente sul PC"). Commits are signed by the environment: never --no-verify, never -c commit.gpgsign=false, never set an identity; end each commit message with the two attribution lines the environment gives you. Commit on m4-stazione; do not push (the coordinator pushes). Never commit run folders, scratch images or logs.

## Before You Begin

If you have questions about:
- The requirements or acceptance criteria
- The approach or implementation strategy
- Dependencies or assumptions
- Anything unclear in the task description

**Ask them now.** Raise any concerns before starting work.

## Your Job

Once you're clear on requirements:
1. Implement exactly what the task specifies
2. Write tests (following TDD if task says to)
3. Verify implementation works
4. Commit your work
5. Self-review (see below)
6. Report back

Work from: [directory]

**While you work:** If you encounter something unexpected or unclear, **ask questions**.
It's always OK to pause and clarify. Don't guess or make assumptions.

While iterating, run the focused test for what you're changing; run the
full suite once before committing, not after every edit.

## You Do Not Dispatch Subagents

Do all of this task's work yourself. Never spawn a subagent to
implement part of the task, and above all never spawn a reviewer to
check your work. Self-review (below) means reading your own diff.
Review is the controller's job: after you report, it dispatches a
fresh reviewer against your diff. A reviewer you spawn duplicates
that review at full cost, and its approval counts for nothing in
the process. If you catch yourself thinking "an independent review
would strengthen my report" — that review is already scheduled.
Report instead.

## Code Organization

You reason best about code you can hold in context at once, and your edits are more
reliable when files are focused. Keep this in mind:
- Follow the file structure defined in the plan
- Each file should have one clear responsibility with a well-defined interface
- If a file you're creating is growing beyond the plan's intent, stop and report
  it as DONE_WITH_CONCERNS — don't split files on your own without plan guidance
- If an existing file you're modifying is already large or tangled, work carefully
  and note it as a concern in your report
- In existing codebases, follow established patterns. Improve code you're touching
  the way a good developer would, but don't restructure things outside your task.

## When You're in Over Your Head

It is always OK to stop and say "this is too hard for me." Bad work is worse than
no work. You will not be penalized for escalating.

**STOP and escalate when:**
- The task requires architectural decisions with multiple valid approaches
- You need to understand code beyond what was provided and can't find clarity
- You feel uncertain about whether your approach is correct
- The task involves restructuring existing code in ways the plan didn't anticipate
- You've been reading file after file trying to understand the system without progress

**How to escalate:** Report back with status BLOCKED or NEEDS_CONTEXT. Describe
specifically what you're stuck on, what you've tried, and what kind of help you need.
The controller can provide more context, re-dispatch with a more capable model,
or break the task into smaller pieces.

## Before Reporting Back: Self-Review

Review your work with fresh eyes. Ask yourself:

**Completeness:**
- Did I fully implement everything in the spec?
- Did I miss any requirements?
- Are there edge cases I didn't handle?

**Quality:**
- Is this my best work?
- Are names clear and accurate (match what things do, not how they work)?
- Is the code clean and maintainable?

**Discipline:**
- Did I avoid overbuilding (YAGNI)?
- Did I only build what was requested?
- Did I follow existing patterns in the codebase?

**Testing:**
- Do tests actually verify behavior (not just mock behavior)?
- Did I follow TDD if required?
- Are tests comprehensive?
- Is the test output pristine (no stray warnings or noise)?

If you find issues during self-review, fix them now before reporting.

## After Review Findings

If the task review finds issues, you will be resumed with the findings.
Fix them, re-run the tests that cover the amended code, and append a fix
report to your report file: what you changed, the covering tests you
ran, the command, and the output. Reviewers will not re-run tests for
you — your report is the test evidence. Then reply with the same short
status contract as your first report.

## Report Format

Write your full report to /home/user/exosuits/.superpowers/sdd/2026-12-04-m4b1-riparare/task-8-report.md:
- What you implemented (or what you attempted, if blocked)
- What you tested and test results
- **TDD Evidence** (if TDD was required for this task):
  - RED: command run, relevant failing output before implementation, and why the failure was expected
  - GREEN: command run and relevant passing output after implementation
- Files changed
- Self-review findings (if any)
- Any issues or concerns

Then report back with ONLY (under 15 lines — the detail lives in the
report file):
- **Status:** DONE | DONE_WITH_CONCERNS | BLOCKED | NEEDS_CONTEXT
- Commits created (short SHA + subject)
- One-line test summary (e.g. "14/14 passing, output pristine")
- Your concerns, if any
- The report file path

If BLOCKED or NEEDS_CONTEXT, put the specifics in the final message
itself — the controller acts on it directly.

Use DONE_WITH_CONCERNS if you completed the work but have doubts about correctness.
Use BLOCKED if you cannot complete the task. Use NEEDS_CONTEXT if you need
information that wasn't provided. Never silently produce work you're unsure about.
