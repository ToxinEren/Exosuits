You review Task 1 ("Gli strumenti prima della tavolozza (il cancello)") of the plan docs/superpowers/plans/2026-12-25-m4b2-verniciare.md for the Minecraft mod "Redstone Exoframes" (checkout <scratchpad>/m4b2/cloni/strumenti, branch m4b2-strumenti; design docs/superpowers/specs/2026-11-19-m4-stazione-design.md, §21; the studies it cites are in docs/superpowers/specs/ricognizioni/2026-12-25-m4b2/). The repository has a code graph from graphify in graphify-out/: for a structural lookup outside the diff you may use it (graphify def/callers/outline) before grep; it reflects the code before this task; never run graphify update. Write the report in Italian (code identifiers in English), to /home/user/exosuits/.superpowers/sdd/2026-12-25-m4b2-verniciare/task-1-revisione.md. No names of AI models or vendors, no personal data, no third-party names in what you write.

You are reviewing one task's implementation: first whether it matches its
requirements, then whether it is well-built. This is a task-scoped gate,
not a merge review — a broad whole-branch review happens separately after
all tasks are complete.

## What Was Requested

Read the task brief: /home/user/exosuits/.superpowers/sdd/2026-12-25-m4b2-verniciare/task-1-brief.md
It opens with the plan header, whose Global Constraints and "Nomi, numeri e firme comuni" bind the task; the task itself is the Task 1 section after the last line of dashes. The coordinator's dispatch (/home/user/exosuits/.superpowers/sdd/2026-12-25-m4b2-verniciare/task-1-incarico.md, "Context") adds to it.


## Two Pieces, Two Diff Files

This task was delivered in four commits of its own, with another task's commit in between:

- 77ff706, 1fbec0a, 17ef188: Steps 1-8 of the brief. Diff file: /home/user/exosuits/.superpowers/sdd/2026-12-25-m4b2-verniciare/review-a243f64..17ef188.diff
- 7e38ef9: a copy of another task's commit (two new config keys, and the pure Java rules), reviewed on its own. It is not under review.
- b93d81d: a fourth piece the coordinator added by message. Diff file: /home/user/exosuits/.superpowers/sdd/2026-12-25-m4b2-verniciare/review-7e38ef9..b93d81d.diff

Read both diff files. The fourth piece's requirements, as the coordinator gave them:

1. From another task's text, verbatim: "`config_vecchia.py` toglie anche le due chiavi: file nuovo meno loro = `config-4p3.json`, quello meno `heavy` = `config-4b1.json`, byte per byte; `bash tools/server/prova.sh <cartella>` → `OK server.sh`." The keys are `station.paintDyesPerRegion` and `station.presetDyesPerRegion`, ints, default 1, after `repairUnitFraction` (design M4 §21.6). Both equalities must be checked by something that runs, not only the last one.
2. The fake server of prova.sh writes a new file with the two keys; new cases see each new check red: at least a new file without the two keys, or with only one of them.
3. One real run of server.sh on 1.21.1-neoforge on the final state.
4. One commit of its own; the end-of-task commands once, on the final state; a section "Le due chiavi in config_vecchia.py" in the report.

Because of 7e38ef9 the counts on the final state are 554 JUnit per variant (516 on the first three commits) and 318 in-world tests. The files of the server scripts came from earlier parts of this project, where they were already reviewed; what is new here is their place in the repository, their names, their comments, and what the brief asks to change.


Global constraints from the spec/design that bind this task: the Global Constraints section of the brief, verbatim. The ones every task of this plan touches:
- What changes, what it costs and whether it can be done is said only by `PaintPlan`; which regions a piece has only by `PaintRegions`; which dyes exist only by `DyePalette`: no other file compares a build with a slot, counts dyes per region or writes one of the sixteen colours (`DyePaletteTest` excepted).
- One `updatePlaced` per click, with the plan computed before it; dyes are taken only after it succeeded, and never from the cursor. Free is `getAbilities().instabuild`, never `isCreative()`.
- The view is compared with `equals` every tick: only copied lists and maps in its records, never an array. The saved format of the frames does not change by a byte, and `NbtKeys` only grows.
- The trial view keeps the build and the lights of the real one: never `new SuitView(pieces)`.
- Today's art, `tools/art/` (apart from the magenta threshold) and the suit's drawing classes do not change.
- No names of AI models or vendors, no personal data and no third-party names in files, paths, identifiers, comments and the text of commit messages; the project's rule excepts the attribution trailers that the environment adds at the end of a commit message.
- Every new check or test was seen red once, on the code before the change or with a planted defect that is gone from the diff; the report quotes the failing message.
- Counts after this task: 554 JUnit, 318 in-world tests per variant.
- Identifiers, exceptions, assertion messages and logs in English, but messages of scripts under tools/ in Italian; Javadoc and comments in Italian with ASCII apostrophes; comments cite the design, never the plan, a task, a ledger, a review or a ruling.
- graphify-out/ (the code graph) and docs/memoria/ are not part of any task: they must not appear in this diff.

## What the Implementer Claims They Built

Read the implementer's report: /home/user/exosuits/.superpowers/sdd/2026-12-25-m4b2-verniciare/task-1-report.md

## Diff Under Review

**Base:** a243f64c53afb688dd953dade030535bed6a832a
**Head:** b93d81dc8a893d41abcfa1e2117dca565a6404ef
**Diff file:** the two files named above (review-a243f64..17ef188.diff and review-7e38ef9..b93d81d.diff, in /home/user/exosuits/.superpowers/sdd/2026-12-25-m4b2-verniciare/)

Read the diff file once — it contains the commit list, a stat summary,
and the full diff with surrounding context, and it is your view of the
change. The diff's context lines ARE the changed files: do not Read a
changed file separately unless a hunk you must judge is cut off
mid-function — and say so in your report. Do not re-run git commands.
If the diff file is missing, fetch the diff yourself:
`git diff --stat a243f64c53afb688dd953dade030535bed6a832a..b93d81dc8a893d41abcfa1e2117dca565a6404ef` and `git diff a243f64c53afb688dd953dade030535bed6a832a..b93d81dc8a893d41abcfa1e2117dca565a6404ef`.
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
