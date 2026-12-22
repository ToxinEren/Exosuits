You review Task 1c of the plan docs/superpowers/plans/2026-12-11-m4p1-pesante-dentro-e-fuori.md for the Minecraft mod "Redstone Exoframes" (checkout /home/user/exosuits, branch m4p1-pesante; design docs/superpowers/specs/2026-12-11-exoframe-pesante-design.md). The repository has a code graph from graphify in graphify-out/: for a structural lookup outside the diff you may use it (graphify def/callers/outline) before grep. Write the report in Italian (code identifiers in English). No names of AI models or vendors, no personal data, no third-party names in what you write.

You are reviewing one task's implementation: first whether it matches its
requirements, then whether it is well-built. This is a task-scoped gate,
not a merge review — a broad whole-branch review happens separately after
all tasks are complete.

## What Was Requested

Read the task brief: /home/user/exosuits/.superpowers/sdd/2026-12-11-m4p1-pesante-dentro-e-fuori/task-1c-brief.md

Global constraints from the spec/design that bind this task:
The Global Constraints section at the head of the brief binds this task, verbatim. The ones this task touches most:
- One new mixin only (design exoframe pesante §1.4, §3.4): mixin/client/fabric/GameRendererReachMixin, in the configuration redstone_exoframes.fabric.mixins.json, listed only by fabric.mod.json, full on 1.20.1 and empty on 1.21.1; the class exists only in the 1.20.1-fabric jar and the configuration is missing from the Forge and NeoForge jars (build.gradle.kts, check (e3) of tools/check_jars.sh). Today's configuration and its check (e2) do not change. `defaultRequire` 1, as the project's policy.
- The hooks (design §10.2, javap): target GameRenderer.pick(F)V (class_757.method_3190(F)V in intermediary); @ModifyVariable on the first double local's STORE (ordinal 0) that comes from getPickRange()F; @ModifyConstant on the single 9.0 constant; @Inject at TAIL for the discards. In this task the three entry points of client/HeavyReach return the game's value and discard nothing: no behaviour change yet. After remapJar the annotations carry intermediary names, no Mojang names.
- (e3) checks (design §10.2): presence and listing in fabric.mod.json, `required`, `defaultRequire` 1, `compatibilityLevel`, package and sections; the class only on 1.20.1-fabric with Lnet/minecraft/class_757; and method_3190(F)V and no Mojang names; no configuration nor class in the Forge and NeoForge jars nor in their metadata; on 1.21.1-fabric also `required`, `defaultRequire` 1, `compatibilityLevel` JAVA_21 and the same package; each of the six planted defects of §10.2 must make it fail.
- Client code only in the client packages (check_sources rules 7 and 8): hence mixin/client/fabric/. No new packets, no new loader events.
- Counts after this task: 458 JUnit and 286 game tests per variant, unchanged; `bash tools/check_jars.sh` gives `OK jars` with (e3).
- Comments and Javadoc in Italian with ASCII apostrophes, identifiers and messages in English; comments cite the design, never the plan, a task, a ledger, a review or a ruling. No names of AI models or vendors, no personal data, no third-party names.
- graphify-out/ (the code graph) is not part of any task: it must not appear in this diff.
- One documentation finding from the previous task's review was assigned to this task: docs/compat.md and the Javadoc of compat/impl/client/SuitRendererImpl.java say a missing bone is logged once per session; it is once per session and per build (one renderer per build). The task may touch SuitRendererImpl.java only for that sentence.

## What the Implementer Claims They Built

Read the implementer's report: /home/user/exosuits/.superpowers/sdd/2026-12-11-m4p1-pesante-dentro-e-fuori/task-1c-report.md

## Diff Under Review

**Base:** 9a0a97d17b4a119ddd6268ed6649389e5215f7a0
**Head:** 35dd0bcb547bb77726ece6a1691f794e9e9df1b4
**Diff file:** /home/user/exosuits/.superpowers/sdd/2026-12-11-m4p1-pesante-dentro-e-fuori/review-9a0a97d..35dd0bc.diff

Read the diff file once — it contains the commit list, a stat summary,
and the full diff with surrounding context, and it is your view of the
change. The diff's context lines ARE the changed files: do not Read a
changed file separately unless a hunk you must judge is cut off
mid-function — and say so in your report. Do not re-run git commands.
If the diff file is missing, fetch the diff yourself:
`git diff --stat 9a0a97d17b4a119ddd6268ed6649389e5215f7a0..35dd0bcb547bb77726ece6a1691f794e9e9df1b4` and `git diff 9a0a97d17b4a119ddd6268ed6649389e5215f7a0..35dd0bcb547bb77726ece6a1691f794e9e9df1b4`.
Do not crawl the broader codebase. Inspect code outside the diff only
to evaluate a concrete risk you can name — one focused check per named
risk, and name both the risk and what you checked in your report.
Cross-cutting changes are legitimate named risks: if the diff changes
lock ordering, a function or API contract, or shared mutable state,
checking the call sites is the right method.

Your review is read-only on this checkout. Do not mutate the working
tree, the index, HEAD, or branch state in any way.

## You Do Not Dispatch Subagents

Do all of this review yourself. Never spawn a subagent to review part
of the diff, and never spawn another reviewer for a second opinion.
This process already provides every review seat the work gets; a
reviewer you spawn duplicates one of them at full cost, and its
verdict counts for nothing. If the diff feels too large for one
pass, review it in passes yourself and say so in your report.

## Do Not Trust the Report

Treat the implementer's report as unverified claims about the code. It
may be incomplete, inaccurate, or optimistic. Verify the claims against
the diff. Design rationales in the report are claims too: "left it per
YAGNI," "kept it simple deliberately," or any other justification is the
implementer grading their own work. Judge the code on its merits — a
stated rationale never downgrades a finding's severity.

## Tests

The implementer already ran the tests and reported results with TDD
evidence for exactly this code. Do not re-run the suite to confirm their
report. Run a test only when reading the code raises a specific doubt
that no existing run answers — and then a focused test, never a
package-wide suite, race detector run, or repeated/high-count loop. If
heavy validation seems warranted, recommend it in your report instead of
running it. If you cannot run commands in this environment, name the
test you would run.

Warnings or other noise in the implementer's reported test output are
findings — test output should be pristine.

Evidence you cannot see is not evidence that doesn't exist. If the
report or its test evidence looks truncated, or you cannot locate the
results it claims, re-read the file at its stated path — and if it is
genuinely missing or garbled, report that as a gap for the controller.
Re-running the suite to regenerate what you failed to read is not
verification; illegibility of the evidence is not invalidation of it.

## Part 1: Spec Compliance

Compare the diff against What Was Requested:

- **Missing:** requirements they skipped, missed, or claimed without
  implementing
- **Extra:** features that weren't requested, over-engineering, unneeded
  "nice to haves"
- **Misunderstood:** right feature built the wrong way, wrong problem
  solved

If the brief lists several files each with its own change (a batched
dispatch), check the diff against that list file by file: every listed
file must have its corresponding hunk. A listed file the diff never
touches is a Missing finding, no matter how clean the rest of the
batch looks.

If a requirement cannot be verified from this diff alone (it lives in
unchanged code or spans tasks), report it as a ⚠️ item instead of
broadening your search.

## Part 2: Code Quality

**Code quality:**
- Clean separation of concerns?
- Proper error handling?
- DRY without premature abstraction?
- Edge cases handled?

**Tests:**
- Do the new and changed tests verify real behavior, not mocks?
- Are the task's edge cases covered?

**Structure:**
- Does each file have one clear responsibility with a well-defined interface?
- Are units decomposed so they can be understood and tested independently?
- Is the implementation following the file structure from the plan?
- Did this change create new files that are already large, or
  significantly grow existing files? (Don't flag pre-existing file
  sizes — focus on what this change contributed.)

Your report should point at evidence: file:line references for every
finding and for any check you would otherwise answer with a bare
"yes." A tight report that cites lines gives the controller everything
it needs.

Your final message is the report itself: begin directly with the
spec-compliance verdict. Every line is a verdict, a finding with
file:line, or a check you ran — no preamble, no process narration,
no closing summary.

## Calibration

Categorize issues by actual severity. Not everything is Critical.
Important means this task cannot be trusted until it is fixed: incorrect
or fragile behavior, a missed requirement, or maintainability damage you
would block a merge over — verbatim duplication of a logic block,
swallowed errors, tests that assert nothing. "Coverage could be broader"
and polish suggestions are Minor.
If the plan or brief explicitly mandates something this rubric calls a
defect (a test that asserts nothing, verbatim duplication of a logic
block), that IS a finding — report it as Important, labeled
plan-mandated. The plan's authorship does not grade its own work; the
human decides.
Acknowledge what was done well before listing issues — accurate praise
helps the implementer trust the rest of the feedback.

## Output Format

### Spec Compliance

- ✅ Spec compliant | ❌ Issues found: [what's missing/extra/misunderstood,
  with file:line references]
- ⚠️ Cannot verify from diff: [requirements you could not verify from the
  diff alone, and what the controller should check — report alongside the
  ✅/❌ verdict for everything you could verify]

### Strengths
[What's well done? Be specific.]

### Issues

#### Critical (Must Fix)
#### Important (Should Fix)
#### Minor (Nice to Have)

For each issue: file:line, what's wrong, why it matters, how to fix
(if not obvious).

### Assessment

**Task quality:** [Approved | Needs fixes]

**Reasoning:** [1-2 sentence technical assessment]
