You are implementing Task 2: Lo strato luminoso sulle quattro varianti

## Task Description

Read your task brief first: /home/user/exosuits/.superpowers/sdd/2026-12-03-m4d-luci-della-tuta/task-2-brief.md
It contains the full task text from the plan: it is your requirements, with the exact values to use verbatim.

The brief refers to shared sections of the plan. Read them in /home/user/exosuits/.superpowers/sdd/2026-12-03-m4d-luci-della-tuta/contesto-comune.md:
- "Global Constraints" (they bind every task);
- "Review Focus";
- "Fatti di GeckoLib e del gioco" (the exact signatures you need);
- "Le misure della prova";
- "La sequenza `tools/client/m4d_shots.sh`";
- "Decisioni del piano".
Do not read the whole plan file. The design is docs/superpowers/specs/2026-11-19-m4-stazione-design.md; §16 is the binding authority for this task, and §17 lists what is deferred.

## Context

Minecraft mod "Redstone Exoframes", four variants: 1.20.1-forge, 1.20.1-fabric, 1.21.1-fabric, 1.21.1-neoforge. GeckoLib is 4.8.4 on 1.20.1 and 4.9.3 on 1.21.1.

Part 4d, three tasks:
- Task 1 (done, reviewed) built the measures `luci` and `chiari` in tools/client/arm_measure.sh and the real-client sequence tools/client/m4d_shots.sh. The sequence fails on this branch today because there is no layer yet.
- Task 2 (you) adds the glow layer. Then the sequence passes on all four variants, its thresholds come from your 1.21.1-neoforge run, and the reference shots go into the repo.
- Task 3 re-runs the earlier sequences and writes the PC checklist.

What Task 1 left you (commits a4021d4, 04b88de and ca0cdf3 on m4-stazione; the branch also has the coordinator's docs commits, among them docs/memoria/, which is not yours to touch):
- **The thresholds.** The top of tools/client/m4d_shots.sh has SCENE_RECT, VISOR_RECT, HUD_RECT and the five thresholds. Each has its provisional value and the spike value beside it: LUCI_RETRO_MIN 1380 (2771), LUCI_FRONTE_MIN 100 (209), NUDO_MIN 220 (449), TELAIO_MIN 30 (72), OSSA_MIN 10 (30). Step 5 rewrites them from your measured values with the rule in Global Constraints, and writes the measured value beside each.
- **Checks only.** `M4D_SOLO_CONTROLLI=1 bash tools/client/m4d_shots.sh <variante> <cartella>` re-runs the checks on a folder that already has the shots.
- **The `prima` check changed after Task 1's review** (plan amended in a2c2a31; contesto-comune.md has the new table row and decision 7). It measures `luci` of buio-prima on the whole shot and in HUD_RECT (176x70+4+466, the suit HUD with the right hand) and wants the difference to be 0: no lamp red anywhere on the screen outside the suit HUD. On 1.21.1-neoforge both numbers are 32 (the HUD cell icon, box 4x8+142+486), with and without the layer. Report both numbers on each variant. Lamp red outside HUD_RECT on any variant is a failing run: stop and report with the shot.
- **The spike folders.** The second try of design §16 left two folders of shots: /home/user/exosuits/.superpowers/sdd/2026-12-03-m4d-luci-della-tuta/prova-con-strato (with a layer) and .../prova-senza-strato (without). Step 5's "misure uguali a quelle della prova" compares your run with the first one. Neither folder has notte-retro.png.
- **The night shot is new since the spike.** Before the shot the player walks a step (`@tieni w 0.8`), then the same tp: this keeps the body square from behind after the 180-degree turn. Without the layer, notte-retro counts 48 dim-red pixels, rgb(67,11,12), in box 152x2+404+310. With the layer nobody has measured it yet. Expect about the back count (2771) plus at most a few dozen dim-red pixels. Report the number. If `notte` fails on 1.21.1-neoforge, stop and report with the shot.
- **Known harmless log lines.** The vanilla WARN "Shader rendertype_entity_translucent_emissive could not find sampler named Sampler2" appears twice per run on both versions: at start-up and after F3+T. tools/client/README.md lists it under harmless messages. The mod's log check ignores it. Any other new WARN or ERROR naming the mod fails the task.
- **Timing.** One m4d run took 243 s on 1.21.1-neoforge.

Decisions already taken that the brief states but are easy to miss:
- **Render type and colour.** Take them from the renderer, as the brief's Step 3 says (`getRenderType` with the mask, `getRenderColor`). Do not hard-code `armorCutoutNoCull` or white. Then call `endBatch(glow)`, only when the buffer is a `MultiBufferSource.BufferSource`. GlowLayer is the last layer. Never use `AutoGlowingGeoLayer` or `AutoGlowingTexture`.
- **Version difference.** The colour arguments of `reRender` are the only Stonecutter condition you add. Use `argbInt()` on `>=1.21`; on 4.8 use the four floats `getRedFloat()`, `getGreenFloat()`, `getBlueFloat()`, `getAlphaFloat()` in the commented branch. Write it in the file's form: `//? if >=1.21 {` … `//?} else {` then the old line commented with `/*…*/`, then `*///?}`. Look at the existing imports block and the `prepForRender` call in the same file for the pattern.
- **Stop rule.** If a variant fails the sequence, stop and report with the shots and the log. Removing the layer from a variant is the coordinator's decision (design §16, decision 5), never yours. The same goes for a measured value far from the spike's.
- **One README sentence to fix while you rewrite the m4d paragraph (Step 8).** Today it says that without the layer the box shots have "0 luci e 0 pixel chiari in ogni scatto". That holds only in third person, in SCENE_RECT and VISOR_RECT: in first person the crosshair keeps 260 bright pixels and the suit HUD 32 lamp pixels. Keep that qualifier when you rewrite the sentence (a Minor from Task 1's review).
- **Comments.** Javadoc and comments in Italian with ASCII apostrophes. Cite the design (for example "design M4 §16"), never the plan, a task, a ledger or a review.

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

Write your full report to /home/user/exosuits/.superpowers/sdd/2026-12-03-m4d-luci-della-tuta/task-2-report.md:
- What you implemented (or what you attempted, if blocked)
- What you tested and test results, with the measured numbers of the nine checks on each variant and the folders of the runs
- **TDD Evidence:** the failing proof of this part is m4d_shots.sh on this branch before your change (Task 1 ran it: seven KO). Give the GREEN run's command and output for each variant.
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
