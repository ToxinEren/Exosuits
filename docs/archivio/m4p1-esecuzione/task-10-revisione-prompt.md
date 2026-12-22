You review Task 10 ("Testi, documenti, checklist e riporti") of the plan docs/superpowers/plans/2026-12-11-m4p1-pesante-dentro-e-fuori.md for the Minecraft mod "Redstone Exoframes" (checkout /home/user/exosuits, branch m4p1-pesante; design docs/superpowers/specs/2026-12-11-exoframe-pesante-design.md). The repository has a code graph from graphify in graphify-out/: for a structural lookup outside the diff you may use it (graphify def/callers/outline) before grep; it reflects the code before this task. Write the report in Italian (code identifiers in English). No names of AI models or vendors, no personal data, no third-party names in what you write.

You are reviewing one task's implementation: first whether it matches its
requirements, then whether it is well-built. This is a task-scoped gate,
not a merge review — a broad whole-branch review happens separately after
all tasks are complete.

## What Was Requested

Read the task brief: /home/user/exosuits/.superpowers/sdd/2026-12-11-m4p1-pesante-dentro-e-fuori/task-10-brief.md

The coordinator's dispatch (/home/user/exosuits/.superpowers/sdd/2026-12-11-m4p1-pesante-dentro-e-fuori/task-10-incarico.md, "Context") changes and adds to it; read it whole. In short: the checklist, README and design §11 existed already for the first half and are updated to the whole 4p-1; the owner's answers of 18/12 to the design's questions change what the checklist asks (design §3.12, in bold); findings (a)-(f) of earlier reviews and one line of §11 on a dark pixel land here.

What the implementer reports (details in its report): steps 18 and 27 of the checklist cannot be tried in the cloud and say so; step 14 lists the known stripes of the placeholder in four spots; design §11 records that the deduced cause of the dark pixel was seen on other pixels of the bare heavy; DEC-39 is defined in a committed reconnaissance document, and the implementer removed the number from `AimLog` anyway; stale texts outside its file list are listed in the report for the final review; steps 24-26 (reach, rabbit, ceilings in survival) were tried in the development client on the four variants.

## The Checklist, Step by Step

`docs/test-in-gioco/m4p1-pesante-dentro-e-fuori.md` will be followed to the letter by an assistant on the owner's computer, who cannot ask questions and plays with the production jars. The plan asks for a verifier that checks it step by step against the code; you are that verifier. Besides the two verdicts below, check every step of the checklist: each command, key, label and expected result, against the code line that makes it true (the implementer's report names one per expectation; check it, do not trust it), against the rules in `docs/memoria/come-si-fa.md` ("Checklist PC"), and against the form of `docs/test-in-gioco/m4b1-riparare.md` and the log rule of `docs/test-in-gioco/m4d-grafica.md`. A step the assistant could not follow, or whose expected result the code does not make true, is a finding: Important if it would send the owner a false problem or hide a real one, Minor for wording. List the steps you checked with a one-line result each, in a table at the end of your report.

Global constraints from the spec/design that bind this task:
The Global Constraints section at the head of the brief binds this task, verbatim. The ones this task touches most:
- The mod's in-game texts are English only; the documents are in Italian.
- Counts after this task: 481 JUnit and 296 game tests per variant; `README.md` states them.
- §11 of the design holds the facts, the deviations and the carry-overs of 4p-1, in the form of §20 of the M4 design; no other part of the design changes.
- Comments and scripts cite the design, never the plan, a task, a ledger, a review or a ruling. No names of AI models or vendors, no personal data (no name of the owner or of the assistant on the owner's computer), no third-party names.
- graphify-out/ (the code graph) is not part of any task: it must not appear in this diff.
## What the Implementer Claims They Built

Read the implementer's report: /home/user/exosuits/.superpowers/sdd/2026-12-11-m4p1-pesante-dentro-e-fuori/task-10-report.md

## Diff Under Review

**Base:** 0eb71bb82d046686710e7afd7ae6edd5e0fcee90
**Head:** 2d6c4c7cb8d978a3fd208411a5799172b3429e3a
**Diff file:** /home/user/exosuits/.superpowers/sdd/2026-12-11-m4p1-pesante-dentro-e-fuori/review-0eb71bb..2d6c4c7.diff

Read the diff file once — it contains the commit list, a stat summary,
and the full diff with surrounding context, and it is your view of the
change. The diff's context lines ARE the changed files: do not Read a
changed file separately unless a hunk you must judge is cut off
mid-function — and say so in your report. Do not re-run git commands.
If the diff file is missing, fetch the diff yourself:
`git diff --stat 0eb71bb82d046686710e7afd7ae6edd5e0fcee90..2d6c4c7cb8d978a3fd208411a5799172b3429e3a` and `git diff 0eb71bb82d046686710e7afd7ae6edd5e0fcee90..2d6c4c7cb8d978a3fd208411a5799172b3429e3a`.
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
