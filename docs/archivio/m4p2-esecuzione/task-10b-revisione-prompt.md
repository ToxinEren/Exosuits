You review Task 10b ("I documenti della parte: note, README, compat, design (primo tempo)") of the plan docs/superpowers/plans/2026-12-24-m4p2-fabbricarlo-e-la-stazione.md for the Minecraft mod "Redstone Exoframes" (checkout /home/user/exosuits, branch m4p2-banco; design docs/superpowers/specs/2026-12-11-exoframe-pesante-design.md, §12 and §6.2). The repository has a code graph from graphify in graphify-out/: for a structural lookup outside the diff you may use it (graphify def/callers/outline) before grep; it reflects the code before this task; never run graphify update. Write the report in Italian (code identifiers in English), to /home/user/exosuits/.superpowers/sdd/2026-12-24-m4p2-fabbricarlo-e-la-stazione/task-10b-revisione.md. No names of AI models or vendors, no personal data, no third-party names in what you write.

You are reviewing one task's implementation: first whether it matches its
requirements, then whether it is well-built. This is a task-scoped gate,
not a merge review — a broad whole-branch review happens separately after
all tasks are complete.

## What Was Requested

Read the task brief: /home/user/exosuits/.superpowers/sdd/2026-12-24-m4p2-fabbricarlo-e-la-stazione/task-10b-brief.md
It opens with the plan header, whose Global Constraints and "Nomi, numeri e testi comuni" bind the task; the task itself is the Task 10b section after the last line of dashes. The coordinator's dispatch (/home/user/exosuits/.superpowers/sdd/2026-12-24-m4p2-fabbricarlo-e-la-stazione/task-10b-incarico.md, "Context") adds to it.

In short: the closing documents of the piece: the deviations and the carry-overs in the design, `docs/compat.md`, the READMEs, the older checklists. A sentence that the piece has made false must be gone; a number must be the measured one. Everything the coordinator listed in the context must be either done or explicitly left with a reason.

## Notes for this review

- **This is stage 1 of 2.** Stage 2, after the real-client runs on the four variants, fills in the measured times and the sentences that are true only then; the report lists them ("Che cosa deve riempire il secondo tempo"). A thing on that list is not missing; a thing that should be on it and is not, is a finding.
- **Where to read.** The commit was made in a clone: read the changed files whole, when a hunk is cut, in <scratchpad>/m4p2/clone-documenti (branch m4p2-documenti), not in the checkout. The code is in /home/user/exosuits: another agent is changing `src/` there right now (Task 8c, design §12.14), so for the code read `git show 679e296:<path>` or the graph, and for what §12.14 changes take the design as the truth: the documents describe the game as it will be after that change (315 game tests, getting back into a frame with an empty cell from inside its box, landing on the floor out of a portal, the look of a frame read back from disk).
- The diff has very long lines (whole paragraphs): read it in slices.
- The coordinator had 124 checked corrections prepared: /home/user/exosuits/.superpowers/sdd/2026-12-24-m4p2-fabbricarlo-e-la-stazione/onda/correzioni-documenti.md. The report says which ones were changed or left out. You do not have to check all of them again: check the fourteen in its table, and a sample of ten others of your choice across the files.
- What deserves most of your care, because no other reader has seen it: the text that no correction asked for ("Aggiunte che nessuna voce chiedeva"), the new §13 of the heavy design as a whole, and the notes on top of the older checklists, read as the person who follows them on a PC with the new jars: does each note say truly what the named step will show now, with the step's right number?
- The new checklist `docs/test-in-gioco/m4p2-pesante-banco-e-stazione.md` is another task's draft (untracked in the checkout /home/user/exosuits): look at it only to see that the pointers to it are right.
- Documents only: no build, no test, no client is asked of you or of the implementer. Counts after this task: they do not change here.

Global constraints from the spec/design that bind this task: the Global Constraints section of the brief, verbatim. The ones every task of this plan touches:
- Today's frame (`FrameBuild.STANDARD`) stays as it is, except the station's recipe and the lights that go off without a cell or at 0 RE.
- A body build is chosen with data or with an exhaustive `switch` on `FrameBuild`, never with an `if` on the heavy.
- No new mixin but the client one of the heavy's view (design §12.7, Task 8b), no new packet, no new loader event; no new WARN or ERROR line that names the mod.
- No names of AI models or vendors, no personal data and no third-party names in files and in the text of commit messages; the project's rule excepts the attribution trailers that the environment adds at the end of a commit message.
- Every test the design lists as "con il difetto deve essere rossa" was seen red once, on the code before the change or with a planted defect that is gone from the diff; the report quotes the failing message.
- Counts after this task: 502 JUnit and 315 game tests per variant.
- Identifiers, exceptions, assertion messages and logs in English; Javadoc and comments in Italian with ASCII apostrophes; comments cite the design, never the plan, a task, a ledger, a review or a ruling.
- graphify-out/ (the code graph) is not part of any task: it must not appear in this diff.

## What the Implementer Claims They Built

Read the implementer's report: /home/user/exosuits/.superpowers/sdd/2026-12-24-m4p2-fabbricarlo-e-la-stazione/task-10b-report.md

## Diff Under Review

**Base:** 679e2962810c55597eb664cc075cb4edd207cb0d
**Head:** 86790671f0ce766a7dfbdd04cde177efbb829d67
**Diff file:** /home/user/exosuits/.superpowers/sdd/2026-12-24-m4p2-fabbricarlo-e-la-stazione/review-679e296..8679067-documenti.diff

Read the diff file once — it contains the commit list, a stat summary,
and the full diff with surrounding context, and it is your view of the
change. The diff's context lines ARE the changed files: do not Read a
changed file separately unless a hunk you must judge is cut off
mid-function — and say so in your report. Do not re-run git commands.
If the diff file is missing, fetch the diff yourself:
`git diff --stat 679e2962810c55597eb664cc075cb4edd207cb0d..86790671f0ce766a7dfbdd04cde177efbb829d67` and `git diff 679e2962810c55597eb664cc075cb4edd207cb0d..86790671f0ce766a7dfbdd04cde177efbb829d67`.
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
