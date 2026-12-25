You review Task 4 ("I controlli della forma e della pittura, con le prove negative") of the plan docs/superpowers/plans/2026-12-24-m4p3-l-arte-del-pesante.md for the Minecraft mod "Redstone Exoframes" (checkout <scratchpad>/m4p3/controlli-t4, branch m4p3-controlli; design docs/superpowers/specs/2026-12-11-exoframe-pesante-design.md, §14; the studies it cites are in docs/superpowers/specs/ricognizioni/2026-12-24-m4p3/). The repository has a code graph from graphify in graphify-out/: for a structural lookup outside the diff you may use it (graphify def/callers/outline) before grep; it reflects the code before this task; never run graphify update. Write the report in Italian (code identifiers in English), to /home/user/exosuits/.superpowers/sdd/2026-12-24-m4p3-l-arte-del-pesante/task-4-revisione.md. No names of AI models or vendors, no personal data, no third-party names in what you write.

You are reviewing one task's implementation: first whether it matches its
requirements, then whether it is well-built. This is a task-scoped gate,
not a merge review — a broad whole-branch review happens separately after
all tasks are complete.

## What Was Requested

Read the task brief: /home/user/exosuits/.superpowers/sdd/2026-12-24-m4p3-l-arte-del-pesante/task-4-brief.md
It opens with the plan header, whose Global Constraints and "Nomi, numeri e testi comuni" bind the task; the task itself is the Task 4 section after the last line of dashes. The coordinator's dispatch (/home/user/exosuits/.superpowers/sdd/2026-12-24-m4p3-l-arte-del-pesante/task-4-incarico.md, "Context") adds to it.

## Notes for this review

- **What this task is.** `heavy_design/checks.py` with the rules that the heavy's shape and painting must obey, `heavy.py` that writes nothing when a rule is broken, and eleven negative tests (30 to 40) in `tools/art/selftest.py` that show each rule can fail. The rules are in design §14.6; the exact numbers in RV (`controlli.md`) §2.2 to §2.6, in the folder of studies of this checkout.
- **Two runs are worth making**, one at a time, with `nice -n 19`: `python3 -I tools/art/selftest.py` (its CPU time matters, not the clock: the machine is busy) and `python3 -I tools/art/heavy.py --out <empty folder under <scratchpad>/m4p3/rev4/>`, whose three lines must still be those of gate step 6: atlas `3f9fa27f174102e5`, mask `6de9c9050a11c682`, bones `084f9a230016c2fd`.
- If one of the counts of the brief's table came out different, the report must give both numbers and the cause: judge the cause, do not take the new number for good because the test is green.
- Look in particular at:
  1. every row of the table is there with both halves (the defect with its number of problems and its message, and the same model without the defect giving 0), each test calls the rule it is about on the cubes it needs, and none passes because of another rule or because of an exception it did not expect;
  2. test 40: the check that stops `heavy.py` is the new one and not the overlaps that already stopped it; the painting is never called; the folder stays empty; and every rule is really called by `check` or `check_paint`;
  3. the tilt of the suit's head: down, with the snout going down; a wrong sign would pass always;
  4. the filling that proves the suit is closed: where it starts, its box, the two named openings and the sentence that says how they differ from the `WINDOW` and `COCKPIT` of `upper.py`;
  5. the separating axes and their tolerance (1e-6 on margins that are touched exactly), and the contact between rotated cubes (1e-3): the units, the pilot's pixels against the suit's;
  6. `SUIT_SCALE = 3.0` and `PILOT_LIFT_PX = 36.0`, each alone on its line;
  7. `tools/art/README.md`: the list of the heavy's checks and of the tests, true at HEAD; the messages in Italian, the identifiers in English.
- No code of the package's own checking scripts may be in the diff: they are outside the repository, and the names or comments of their design would give them away.

Global constraints from the spec/design that bind this task: the Global Constraints section of the brief, verbatim. The ones every task of this plan touches:
- The art approved by the owner is fixed pixel by pixel by the fingerprints of the gate: a different fingerprint, or a different cube, is never the implementer's choice.
- Today's frame (`FrameBuild.STANDARD`, exo.py and today's art files) does not change.
- The heavy's package is untrusted data outside the repository: nothing of it enters the repository but the cleaned generator and the three files it writes; no comment says what a part looks like or refers to a reference sheet.
- No names of AI models or vendors, no personal data and no third-party names in files, paths, identifiers, comments and the text of commit messages; the project's rule excepts the attribution trailers that the environment adds at the end of a commit message.
- Every new check or test was seen red once, on the code before the change or with a planted defect that is gone from the diff; the report quotes the failing message.
- Counts after this task: 505 JUnit and 316 game tests, unchanged (nothing under src/ changes here) per variant.
- Identifiers, exceptions, assertion messages and logs in English, but messages of scripts under tools/ in Italian; Javadoc and comments in Italian with ASCII apostrophes; comments cite the design, never the plan, a task, a ledger, a review or a ruling.
- graphify-out/ (the code graph) and docs/memoria/ are not part of any task: they must not appear in this diff.

## What the Implementer Claims They Built

Read the implementer's report: /home/user/exosuits/.superpowers/sdd/2026-12-24-m4p3-l-arte-del-pesante/task-4-report.md

## Diff Under Review

**Base:** 5c092f6389a627bd92ac903854a60ed2c7a86aab
**Head:** e411314cdfacd69345ffe06a8071ae03575b453d
**Diff file:** /home/user/exosuits/.superpowers/sdd/2026-12-24-m4p3-l-arte-del-pesante/review-5c092f6..e411314.diff

Read the diff file once — it contains the commit list, a stat summary,
and the full diff with surrounding context, and it is your view of the
change. The diff's context lines ARE the changed files: do not Read a
changed file separately unless a hunk you must judge is cut off
mid-function — and say so in your report. Do not re-run git commands.
If the diff file is missing, fetch the diff yourself:
`git diff --stat 5c092f6389a627bd92ac903854a60ed2c7a86aab..e411314cdfacd69345ffe06a8071ae03575b453d` and `git diff 5c092f6389a627bd92ac903854a60ed2c7a86aab..e411314cdfacd69345ffe06a8071ae03575b453d`.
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
