You are implementing Task 6: the field repair kit

## Task Description

Read your task brief first: /home/user/exosuits/.superpowers/sdd/2026-12-04-m4b1-riparare/task-6-brief.md
It contains the full task text from the plan.

## Context

Project: the Minecraft mod "Redstone Exoframes", four variants (1.20.1-forge, 1.20.1-fabric, 1.21.1-fabric, 1.21.1-neoforge), checkout /home/user/exosuits, branch m4-stazione (BASE 5420a4e). This is Task 6 (BASE 973db18; checkout /home/user/exosuits, branch m4-stazione) of the plan docs/superpowers/plans/2026-12-04-m4b1-riparare.md, piece "4b-1, Riparare" of milestone M4; binding spec: design docs/superpowers/specs/2026-11-19-m4-stazione-design.md §5.8 and §19 (§19.4 choices 5, 12 and 13 for the kit; §19.6; §19.7 English only). Done before you: Tasks 1-5 and 9-10 (the station's replies, English only, debug words bare/scrap/off, RepairMaterial, RepairRule and Payment, repair at the station, the repair widgets; last commit 973db18). Read also .superpowers/sdd/2026-12-04-m4b1-riparare/contesto-comune.md: the plan without the task sections. Never read the whole plan file.

Decisions already taken by the coordinator that touch this task (ledger rulings):
- B12: English only: new text keys (the kit's name, messages, tooltips) go to lang/en_us.json only. Counts are 2 lower than the plan's table from Task 9 on: after this task 443 JUnit per variant (the plan says 445) and 281 game tests.
- B15: where the plan or design write the debug command with rottame (for example "debug wear rottame 3"), type scrap; the debug words are bare, scrap and off.
- B2: kitInCreativeIsNotUsedUp ticks the player's cooldowns 20 times between the two uses (design §19.5 binds; fake players never tick their cooldowns).
- B3: the game's client skips Item.use while the kit is on cooldown and tries the other hand (javap, both versions): write it in docs/compat.md "Limiti noti".
- B10: fix in this task the ModCreativeTabs and DataGameTests Javadocs, the gen_data.py and gui.py docstrings, tools/art/README.md:47-48 ("nei posti del suo atlante" -> "dell'atlante della mod" if you touch it), and treat the four data files as Create; the recipe procedure in tools/README.md and the "otto" Javadoc lines in DataGameTests (plan conflict 9).
- Design §19.4 and §19.6 as corrected: the kit's use on the client returns success when the player's synced state shows a worn frame; a kit in the off hand clicked on a placed frame repairs that frame when the main hand gives nothing (one game test); on 1.21.1 the kit's use checks instabuild itself (creative counts are not restored after Item.use).
- B8: a step expecting a compile failure passes when compilation fails on any of the new symbols.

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

Write your full report to /home/user/exosuits/.superpowers/sdd/2026-12-04-m4b1-riparare/task-6-report.md:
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
