You review Task 6b ("Le luci spente, provate in mondo e nel client vero") of the plan docs/superpowers/plans/2026-12-24-m4p2-fabbricarlo-e-la-stazione.md for the Minecraft mod "Redstone Exoframes" (checkout /home/user/exosuits, branch m4p2-banco; design docs/superpowers/specs/2026-12-11-exoframe-pesante-design.md, §12 and §6.2). The repository has a code graph from graphify in graphify-out/: for a structural lookup outside the diff you may use it (graphify def/callers/outline) before grep; it reflects the code before this task; never run graphify update. Write the report in Italian (code identifiers in English), to /home/user/exosuits/.superpowers/sdd/2026-12-24-m4p2-fabbricarlo-e-la-stazione/task-6b-revisione.md. No names of AI models or vendors, no personal data, no third-party names in what you write.

You are reviewing one task's implementation: first whether it matches its
requirements, then whether it is well-built. This is a task-scoped gate,
not a merge review — a broad whole-branch review happens separately after
all tasks are complete.

## What Was Requested

Read the task brief: /home/user/exosuits/.superpowers/sdd/2026-12-24-m4p2-fabbricarlo-e-la-stazione/task-6b-brief.md
It opens with the plan header, whose Global Constraints and "Nomi, numeri e testi comuni" bind the task; the task itself is the Task 6b section after the last line of dashes. The coordinator's dispatch (/home/user/exosuits/.superpowers/sdd/2026-12-24-m4p2-fabbricarlo-e-la-stazione/task-6b-incarico.md, "Context") adds to it.

In short: the proofs of "lights off without a cell or at 0 energy" in the world and in the real client, on the data and the drawing that the previous task wrote, and the documents of the tools. A lit suit must look exactly as today: the thresholds of `m4d_shots.sh` do not move.
Four things differ from the brief by the coordinator's ruling, made before this review: the check `giorno` also wants the visor's glass itself (`colore luce-fronte 36545A VISOR_RECT` of at least 10), because the bright pixels the brief asks for are mostly the helmet around it; `spenta-giorno` and `spenta-buio` measure in `960x240+0+200` instead of the whole scene (on 1.20.1-forge a row of pixels at the horizon counts 25 with the lights off too); two stale comments left by the previous task are corrected here (`compat/client/SuitRenderer.java`, `frame/DebugWear.java`); and a separate commit makes the GameTest world of 1.20.1-forge flat, with seed 0 and no structures, as on the other three variants (`build.gradle.kts`), because random mineshafts made three hopper tests fail now and then.

Global constraints from the spec/design that bind this task: the Global Constraints section of the brief, verbatim. The ones every task of this plan touches:
- Today's frame (`FrameBuild.STANDARD`) stays as it is, except the station's recipe and the lights that go off without a cell or at 0 RE.
- A body build is chosen with data or with an exhaustive `switch` on `FrameBuild`, never with an `if` on the heavy.
- No new mixin, no new packet, no new loader event; no new WARN or ERROR line that names the mod.
- No names of AI models or vendors, no personal data and no third-party names in files and in the text of commit messages; the project's rule excepts the attribution trailers that the environment adds at the end of a commit message.
- Every test the design lists as "con il difetto deve essere rossa" was seen red once, on the code before the change or with a planted defect that is gone from the diff; the report quotes the failing message.
- Counts after this task: 497 JUnit and 312 game tests per variant.
- Identifiers, exceptions, assertion messages and logs in English; Javadoc and comments in Italian with ASCII apostrophes; comments cite the design, never the plan, a task, a ledger, a review or a ruling.
- graphify-out/ (the code graph) is not part of any task: it must not appear in this diff.

## What the Implementer Claims They Built

Read the implementer's report: /home/user/exosuits/.superpowers/sdd/2026-12-24-m4p2-fabbricarlo-e-la-stazione/task-6b-report.md

## Diff Under Review

**Base:** d74d163bc597233b77f5cd0ad1d2d6805733757a
**Head:** 634ab6d1798faa312ed1459d2b9816fa262c79f4
**Diff file:** /home/user/exosuits/.superpowers/sdd/2026-12-24-m4p2-fabbricarlo-e-la-stazione/review-d74d163..634ab6d.diff

Read the diff file once — it contains the commit list, a stat summary,
and the full diff with surrounding context, and it is your view of the
change. The diff's context lines ARE the changed files: do not Read a
changed file separately unless a hunk you must judge is cut off
mid-function — and say so in your report. Do not re-run git commands.
If the diff file is missing, fetch the diff yourself:
`git diff --stat d74d163bc597233b77f5cd0ad1d2d6805733757a..634ab6d1798faa312ed1459d2b9816fa262c79f4` and `git diff d74d163bc597233b77f5cd0ad1d2d6805733757a..634ab6d1798faa312ed1459d2b9816fa262c79f4`.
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
