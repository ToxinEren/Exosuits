You review Task 9 ("Le sequenze, gli scatti di riferimento e il server dedicato") of the plan docs/superpowers/plans/2026-12-11-m4p1-pesante-dentro-e-fuori.md for the Minecraft mod "Redstone Exoframes" (checkout /home/user/exosuits, branch m4p1-pesante; design docs/superpowers/specs/2026-12-11-exoframe-pesante-design.md). The repository has a code graph from graphify in graphify-out/: for a structural lookup outside the diff you may use it (graphify def/callers/outline) before grep; it reflects the code before this task. Write the report in Italian (code identifiers in English). No names of AI models or vendors, no personal data, no third-party names in what you write.

You are reviewing one task's implementation: first whether it matches its
requirements, then whether it is well-built. This is a task-scoped gate,
not a merge review — a broad whole-branch review happens separately after
all tasks are complete.

## What Was Requested

Read the task brief: /home/user/exosuits/.superpowers/sdd/2026-12-11-m4p1-pesante-dentro-e-fuori/task-9-brief.md

The coordinator's dispatch (/home/user/exosuits/.superpowers/sdd/2026-12-11-m4p1-pesante-dentro-e-fuori/task-9-incarico.md, "Context") added, in short:
1. Before Step 1, the arm-measure helpers that `tools/client/m4p1_shots.sh` had copied byte for byte from `tools/client/m3d_shots.sh` (`criteria_bc`, `lower_right`, `lower_left`, `not_base_arm` and the strings `CRITERIA`, `RIGHT`, `LEFT`, `SAME`) move into `tools/client/measure_lib.sh` and leave both sequences; `m3d_shots.sh` joined the task's file list for this. A move only: no threshold and no behaviour changes, the other sequences that load the library keep working.
2. Findings of earlier reviews: (a) the reference shots `*-piazzato-pesante.png` and `*-indossato-pesante.png` re-shot; (b) a dark pixel `#320032` at (354, 414) of `indossato-pesante` on 1.21.1-neoforge in an earlier run: say whether it is still there and what it is; (c) the comment about the head next to `WORN_RECT` matches today's values and reason (top row 215, the head limit); (d) a missing comma in the `indossato` row of tools/client/README.md.
3. Counts stay 481 JUnit and 296 game tests per variant.

What the implementer reports (read the report for the details): the move needed one change, `SAME` defined only when `SAME_FACTOR` is set, because copied as-is it stopped other sequences at `source`; the first m4d run on 1.20.1-forge failed with an xdotool display error before anything started, and a rerun passed; two documented values in other sequences drifted and were left as they are (the m3d inventory count on 1.21.1, the m4c times); `m4p1_shots.sh` has 14 checks, not 15 as an earlier report said; the `#320032` pixel is gone, with an inferred explanation.

The implementer's evidence (each sequence's verdict and log check, the byte-for-byte comparison of the checks before and after the move, the negative runs, the server's check_log outputs, the shots' chunk check) is in /home/user/exosuits/.superpowers/sdd/2026-12-11-m4p1-pesante-dentro-e-fuori/task-9-prove/; you can open the PNG files in docs/test-in-gioco/m4p1-screenshot/ and there with Read when a claim about what the client draws matters to a finding.

Global constraints from the spec/design that bind this task:
The Global Constraints section at the head of the brief binds this task, verbatim. The ones this task touches most:
- "Il telaio di oggi resta com'è" (design §2.6): today's ten sequences keep their thresholds and pass; their reference shots are not redone.
- Every check of a real-client sequence must be able to fail (the plan's rule), and a threshold changes only with the reason and the shots in the report.
- The reference shots carry no metadata (only the image chunks) and no personal data.
- Counts after this task: 481 JUnit and 296 game tests per variant. Any new WARN or ERROR log line naming the mod fails the task.
- Comments and scripts cite the design, never the plan, a task, a ledger, a review or a ruling; comments in Italian with ASCII apostrophes, log and assertion text in English. No names of AI models or vendors, no personal data, no third-party names.
- graphify-out/ (the code graph) is not part of any task: it must not appear in this diff.
## What the Implementer Claims They Built

Read the implementer's report: /home/user/exosuits/.superpowers/sdd/2026-12-11-m4p1-pesante-dentro-e-fuori/task-9-report.md

## Diff Under Review

**Base:** 3cbcdb9a5b6a7fc7225f5160d25ec6728d69a8fb
**Head:** 6d34b7b9c000f583ab555bce1a4ad8fe72f3f356
**Diff file:** /home/user/exosuits/.superpowers/sdd/2026-12-11-m4p1-pesante-dentro-e-fuori/review-3cbcdb9..6d34b7b.diff

Read the diff file once — it contains the commit list, a stat summary,
and the full diff with surrounding context, and it is your view of the
change. The diff's context lines ARE the changed files: do not Read a
changed file separately unless a hunk you must judge is cut off
mid-function — and say so in your report. Do not re-run git commands.
If the diff file is missing, fetch the diff yourself:
`git diff --stat 3cbcdb9a5b6a7fc7225f5160d25ec6728d69a8fb..6d34b7b9c000f583ab555bce1a4ad8fe72f3f356` and `git diff 3cbcdb9a5b6a7fc7225f5160d25ec6728d69a8fb..6d34b7b9c000f583ab555bce1a4ad8fe72f3f356`.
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
