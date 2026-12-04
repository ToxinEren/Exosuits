You are implementing Task 3: Le sequenze di prima sulle quattro varianti, il server dedicato e la checklist della 4d

## Task Description

Read your task brief first: /home/user/exosuits/.superpowers/sdd/2026-12-03-m4d-luci-della-tuta/task-3-brief.md
It contains the full task text from the plan: it is your requirements, with the exact values to use verbatim.

The brief refers to shared sections of the plan. Read them in /home/user/exosuits/.superpowers/sdd/2026-12-03-m4d-luci-della-tuta/contesto-comune.md:
- "Global Constraints" (they bind every task);
- "Review Focus";
- "Le misure della prova";
- "La sequenza `tools/client/m4d_shots.sh`";
- "Decisioni del piano".
Do not read the whole plan file. The design is docs/superpowers/specs/2026-11-19-m4-stazione-design.md; §16 is the binding authority, §17 lists what is deferred, §5.19 gives the form of the PC checklists.

## Context

Minecraft mod "Redstone Exoframes", four variants: 1.20.1-forge, 1.20.1-fabric, 1.21.1-fabric, 1.21.1-neoforge.

Part 4d, three tasks:
- Task 1 (done, reviewed): the measures `luci` and `chiari` in tools/client/arm_measure.sh and the real-client sequence tools/client/m4d_shots.sh, nine checks.
- Task 2 (done, reviewed): the glow layer (`GlowLayer`, nested in compat/impl/client/SuitRendererImpl.java), `GlowMaskTest`, the thresholds, and twelve reference shots in docs/test-in-gioco/m4d-screenshot/ (six per variant for 1.20.1-forge and 1.21.1-neoforge: buio-retro, buio-fronte, buio-fronte-rotto, buio-fronte-nudo, buio-telaio, notte-retro). m4d_shots.sh gives nine ok on all four variants.
- Task 3 (you): the six earlier sequences with the layer, the station preview equal to the pixel, the dedicated server, and the PC checklist docs/test-in-gioco/m4d-grafica.md.

What Tasks 1 and 2 measured, for the checklist and the report:
- m4d on the four variants: the back of the intact suit 2771 lamp pixels; the front 209; state 3 160; the bare frame 446-451 (it moves by a few pixels between runs); the placed frame 72; `prima` 32 on the whole shot and 32 inside the suit HUD (the HUD's cell icon), so no lamp red outside the HUD; night 2745 on both 1.21.1 and 2756 on both 1.20.1 (a little below the box's 2771: edge pixels of the lit area under the night sky).
- In the dark shots vanilla's vignette (fancy graphics) makes the lamps up to 9% darker near the bottom of the cell. It is not the layer. Say so in the checklist where the assistant on the PC compares with the reference shots, so a slightly darker lamp near the edge of the screen is not reported as a defect.
- docs/compat.md ("Passata delle luci" and "Limiti delle luci") says what the sequence proves and what the checklist must look at: the inventory, the station preview, the forearm lamp, other graphics mods. The checklist must cover each of those, and name the suit in the inventory explicitly, both in "Cosa c'e' da vedere" and in the step that looks at it (compat.md relies on it). Your Step 2 (the preview equal to the pixel) is what compat.md calls "al pixel".
- ImmediatelyFast keeps the suit-then-lamps order according to its main-branch source only; its 1.20.1 and 1.21.1 builds are unverified: step 15 (the owner's graphics mods) covers it.

Decisions already taken that are easy to miss:
- **Stop rule.** A check of an earlier sequence that changes outcome, or a number that changes by more than rounding between two runs, stops the task: report it with the shots and the log. Removing the layer from a variant is the coordinator's decision (design §16, decision 5), never yours.
- **One at a time.** 24 real-client runs (six sequences on four variants) plus four servers: strictly one Gradle build, client or server at a time. Long commands in the foreground.
- **The README** changes only if a number of the earlier sequences changes (the brief's Files).
- **Comments and docs** in Italian with ASCII apostrophes in code; documents cite the design, never the plan, a task, a ledger or a review. No AI model or vendor names, no personal data ("il proprietario", "l'assistente sul PC").
- **The coordinator's docs commits** (docs/memoria/ and others) may appear on the branch while you work: they are not yours, leave them alone.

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

Work from: /home/user/exosuits (branch m4-stazione; do not push: the coordinator pushes).

Practical rules of this machine:
- **One at a time.** Only one Gradle build or real-client run at a time (4 cores, 15 GB). Long commands run in the foreground. Run `./gradlew --stop` between a client run and a build if memory runs short.
- **EULA.** `EXO_ACCEPT_EULA=true` means accepting Minecraft's EULA for the local test server; the owner consented for cloud runs.
- **Commits.** Commits are signed by the environment. Never `--no-verify`, never `-c commit.gpgsign=false`, never set a git identity. End the commit message with exactly these two lines:
  (prima riga di attribuzione dell'ambiente)
  (seconda riga di attribuzione dell'ambiente)
- **Commit scope.** Commit only the files of the brief. Leave out run folders, scratch images and logs. Reference shots go only to docs/test-in-gioco/m4d-screenshot/.
- **Content.** No AI model or vendor names in code or docs. No personal data.

**While you work:** If you encounter something unexpected or unclear, **ask questions**. It's always OK to pause and clarify. Don't guess or make assumptions.

While iterating, run the focused test for what you're changing; run the full suite once before committing, not after every edit.

## You Do Not Dispatch Subagents

Do all of this task's work yourself. Never spawn a subagent to implement part of the task, and above all never spawn a reviewer to check your work. Self-review (below) means reading your own diff. Review is the controller's job: after you report, it dispatches a fresh reviewer against your diff. A reviewer you spawn duplicates that review at full cost, and its approval counts for nothing in the process. If you catch yourself thinking "an independent review would strengthen my report" — that review is already scheduled. Report instead.

## Code Organization

You reason best about code you can hold in context at once, and your edits are more reliable when files are focused. Keep this in mind:
- Follow the file structure defined in the plan
- Each file should have one clear responsibility with a well-defined interface
- If a file you're creating is growing beyond the plan's intent, stop and report it as DONE_WITH_CONCERNS — don't split files on your own without plan guidance
- If an existing file you're modifying is already large or tangled, work carefully and note it as a concern in your report
- In existing codebases, follow established patterns. Improve code you're touching the way a good developer would, but don't restructure things outside your task.

## When You're in Over Your Head

It is always OK to stop and say "this is too hard for me." Bad work is worse than no work. You will not be penalized for escalating.

**STOP and escalate when:**
- The task requires architectural decisions with multiple valid approaches
- You need to understand code beyond what was provided and can't find clarity
- You feel uncertain about whether your approach is correct
- The task involves restructuring existing code in ways the plan didn't anticipate
- You've been reading file after file trying to understand the system without progress

**How to escalate:** Report back with status BLOCKED or NEEDS_CONTEXT. Describe specifically what you're stuck on, what you've tried, and what kind of help you need. The controller can provide more context, re-dispatch with a more capable model, or break the task into smaller pieces.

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

If the task review finds issues, you will be resumed with the findings. Fix them, re-run the tests that cover the amended code, and append a fix report to your report file: what you changed, the covering tests you ran, the command, and the output. Reviewers will not re-run tests for you — your report is the test evidence. Then reply with the same short status contract as your first report.

## Report Format

Write your full report to /home/user/exosuits/.superpowers/sdd/2026-12-03-m4d-luci-della-tuta/task-3-report.md:
- What you implemented (or what you attempted, if blocked)
- What you ran and the results: for each of the six sequences on each variant the summary line and every check that is not ok, the eight preview comparisons, the four servers, and the folders of the runs
- **Evidence:** this task writes no code; its proof is the six earlier sequences green on the four variants with the layer, the preview equal to the pixel, and the dedicated server clean. Give each command and its last lines.
- Files changed
- Self-review findings (if any)
- Any issues or concerns

Then report back with ONLY (under 15 lines — the detail lives in the report file):
- **Status:** DONE | DONE_WITH_CONCERNS | BLOCKED | NEEDS_CONTEXT
- Commits created (short SHA + subject)
- One-line test summary (e.g. "14/14 passing, output pristine")
- Your concerns, if any
- The report file path

If BLOCKED or NEEDS_CONTEXT, put the specifics in the final message itself — the controller acts on it directly.

Use DONE_WITH_CONCERNS if you completed the work but have doubts about correctness. Use BLOCKED if you cannot complete the task. Use NEEDS_CONTEXT if you need information that wasn't provided. Never silently produce work you're unsure about.
