You review Task 2 ("Il generatore ripulito (cancello, passo 1)") of the plan docs/superpowers/plans/2026-12-24-m4p3-l-arte-del-pesante.md for the Minecraft mod "Redstone Exoframes" (checkout <scratchpad>/m4p3/esecuzione, branch m4p3-generatore; design docs/superpowers/specs/2026-12-11-exoframe-pesante-design.md, §14; the studies it cites are in docs/superpowers/specs/ricognizioni/2026-12-24-m4p3/). The repository has a code graph from graphify in graphify-out/: for a structural lookup outside the diff you may use it (graphify def/callers/outline) before grep; it reflects the code before this task; never run graphify update. Write the report in Italian (code identifiers in English), to /home/user/exosuits/.superpowers/sdd/2026-12-24-m4p3-l-arte-del-pesante/task-2-revisione.md. No names of AI models or vendors, no personal data, no third-party names in what you write.

You are reviewing one task's implementation: first whether it matches its
requirements, then whether it is well-built. This is a task-scoped gate,
not a merge review — a broad whole-branch review happens separately after
all tasks are complete.

## What Was Requested

Read the task brief: /home/user/exosuits/.superpowers/sdd/2026-12-24-m4p3-l-arte-del-pesante/task-2-brief.md
It opens with the plan header, whose Global Constraints and "Nomi, numeri e testi comuni" bind the task; the task itself is the Task 2 section after the last line of dashes. The coordinator's dispatch (/home/user/exosuits/.superpowers/sdd/2026-12-24-m4p3-l-arte-del-pesante/task-2-incarico.md, "Context") adds to it.

## Notes for this review

- **What this task is.** The generator of the heavy's art, written for a package outside the repository, enters `tools/art/` cleaned and split into modules, and must give the same pixels as before: step 1 of the gate (the table in the brief's common section). The cell stays unlit, the eyes keep the package's colour and the cube names stay Italian on purpose: the next task changes them, one commit and one fingerprint each.
- **One run is worth making**, because everything after rests on it: `nice -n 19 python3 -I tools/art/heavy.py --out <an empty folder under <scratchpad>/m4p3/rev2/>` (about half a minute of CPU). The three lines it prints must be those of step 1 of the gate and the bones fingerprint. Do not run it more than twice; run nothing of the package.
- The studies that hold the detail: RG (`generatore.md`) §8 to §11 (what each block does, which comments must not enter, what dies, the modules with their line ranges, the error branches that must survive) and RS (`strumenti.md`) §3, in the folder of studies of this checkout. The package itself (untrusted, read-only) is not needed for this review; if you want to compare a function with its origin, the path is in the dispatch: read it as text, never run it, and do not copy its comments or names into your report.
- Look in particular at:
  1. the error branches listed in RG §10.1 and in Step 3 of the brief: an `assert` that became nothing, or a check that can no longer fail, is a missed requirement;
  2. comments that say what a part looks like, refer to a sheet or an image, or tell the history of the change; `python3 -I tools/art/names.py tools` says nothing about those;
  3. the boundaries between modules (who draws from the random stream, who knows the atlas layout), hidden module state, and whether a second `build()` in the same process gives the same result as the first;
  4. sentences of `tools/art/README.md` and `tools/README.md` that this change makes false, and what they say about the same input giving the same bytes;
  5. `heavy_placeholder.py` still writes the same three files, and `check_art.sh` still compares them.
- The diff is long. Read the new modules one by one; you do not need to retrace the arithmetic, which the fingerprint proves, but you do need to judge whether somebody else can change this code.


Global constraints from the spec/design that bind this task: the Global Constraints section of the brief, verbatim. The ones every task of this plan touches:
- The art approved by the owner is fixed pixel by pixel by the fingerprints of the gate: a different fingerprint, or a different cube, is never the implementer's choice.
- Today's frame (`FrameBuild.STANDARD`, exo.py and today's art files) does not change.
- The heavy's package is untrusted data outside the repository: nothing of it enters the repository but the cleaned generator and the three files it writes; no comment says what a part looks like or refers to a reference sheet.
- No names of AI models or vendors, no personal data and no third-party names in files, paths, identifiers, comments and the text of commit messages; the project's rule excepts the attribution trailers that the environment adds at the end of a commit message.
- Every new check or test was seen red once, on the code before the change or with a planted defect that is gone from the diff; the report quotes the failing message.
- Counts after this task: 502 JUnit and 316 game tests, unchanged (nothing under src/ changes here) per variant.
- Identifiers, exceptions, assertion messages and logs in English, but messages of scripts under tools/ in Italian; Javadoc and comments in Italian with ASCII apostrophes; comments cite the design, never the plan, a task, a ledger, a review or a ruling.
- graphify-out/ (the code graph) and docs/memoria/ are not part of any task: they must not appear in this diff.

## What the Implementer Claims They Built

Read the implementer's report: /home/user/exosuits/.superpowers/sdd/2026-12-24-m4p3-l-arte-del-pesante/task-2-report.md

## Diff Under Review

**Base:** f84af80d5963dca0c33e31eb7e6df24737109064
**Head:** ab9d9aad9b503775d77d81ba765496ed61729884
**Diff file:** /home/user/exosuits/.superpowers/sdd/2026-12-24-m4p3-l-arte-del-pesante/review-f84af80..ab9d9aa.diff

Read the diff file once — it contains the commit list, a stat summary,
and the full diff with surrounding context, and it is your view of the
change. The diff's context lines ARE the changed files: do not Read a
changed file separately unless a hunk you must judge is cut off
mid-function — and say so in your report. Do not re-run git commands.
If the diff file is missing, fetch the diff yourself:
`git diff --stat f84af80d5963dca0c33e31eb7e6df24737109064..ab9d9aad9b503775d77d81ba765496ed61729884` and `git diff f84af80d5963dca0c33e31eb7e6df24737109064..ab9d9aad9b503775d77d81ba765496ed61729884`.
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
