You review Task 8 ("Checklist e documenti") of the plan docs/superpowers/plans/2027-01-01-m4e2-la-tuta-che-si-apre.md for the Minecraft mod "Redstone Exoframes" (checkout <scratchpad>/m4e2/cloni/documenti, branch m4e2-documenti; design docs/superpowers/specs/2026-11-19-m4-stazione-design.md, §23 (§23.4-§23.9 and §23.11 for this part); the studies it cites are in docs/superpowers/specs/ricognizioni/2026-12-25-m4e/). The repository has a code graph from graphify in graphify-out/: for a structural lookup outside the diff you may use it (graphify def/callers/outline) before grep; it reflects the code before this task; never run graphify update. Write the report in Italian (code identifiers in English), to /home/user/exosuits/.superpowers/sdd/2027-01-01-m4e2-la-tuta-che-si-apre/task-8-revisione.md. No names of AI models or vendors, no personal data, no third-party names in what you write.

You are reviewing one task's implementation: first whether it matches its
requirements, then whether it is well-built. This is a task-scoped gate,
not a merge review — a broad whole-branch review happens separately after
all tasks are complete.

## What Was Requested

Read the task brief: /home/user/exosuits/.superpowers/sdd/2027-01-01-m4e2-la-tuta-che-si-apre/task-8-brief.md
It opens with the plan header, whose Global Constraints and "Nomi, numeri e firme comuni" bind the task; the task itself is the Task 8 section after the last line of dashes. The coordinator's dispatch (/home/user/exosuits/.superpowers/sdd/2027-01-01-m4e2-la-tuta-che-si-apre/task-8-incarico.md, "Context") adds to it.

What is particular to this task:

- Only documents: no code, no script. The checklist is for a person (the assistant on the owner's PC, and the owner): they start from the page alone, in order, and every step must work from the state that the one before leaves.
- `@@` marks the numbers of the final runs, which are not there yet: a second round will write them. They are not a finding.
- The code of the single wave of corrections (the local player moved only within 16 blocks of the announced place; the loop of the closing sound in a pure method; `braccia` in the line of `film.py`) is being written in another clone: what the documents say of it is checked when it lands.
- What to look at with the most care: a promise of the checklist that the code does not keep (pick the ones that matter most and find the line that makes them true, as the report's table does for some); a step that cannot be done with the keys, the commands or the state it has; a sentence of design M4 §23, of docs/compat.md or of README.md that is false against the code of the branch, or that contradicts another sentence of the same file; something the plan's Task 8 asks that is not there.
- The report lists files outside the brief's list that were changed because they said the opposite of what the game now does: judge whether each change was needed.

Global constraints from the spec/design that bind this task: the Global Constraints section of the brief, verbatim. The ones every task of this plan touches:
- Only the numbers of the approved movement: rows "Oggi, A" and "Pesante, A" of docs/superpowers/specs/anteprime/2026-12-25-m4e/README.md, in tools/art/designs/suit_opening.json and in the constants of `SuitOpening`, with a JUnit that compares them.
- At rest not one pixel changes: the rest pose is made of exact positive zeros, and all 39 bones are written at every draw, zeros included, by the worn suit, the first-person arm, the station preview and the placed frames.
- The pose is an argument of the drawing, read once per draw by the caller: never a field of `SuitView`, never looked up by entity inside the renderer. The `armor*` bones, the torso and the legs are never moved.
- Under `src/main/resources*` only `en_us.json` changes, with the answers of the debug command; no new mixin class (an existing one may grow), no config key, no saved data, no `.geo.json`, texture, mask or animation file; `tools/log_allowlist.txt` does not change.
- Packet handlers never throw and trust nothing: a value out of range or an entity the client does not know do nothing.
- Nothing of the first piece changes: entry, announcement, armour slots, then the frame goes, in the same tick; no game packet is made up to move somebody.
- `core/` is plain Java, and each new type of it is named in a test; Stonecutter conditions only in `compat/impl/`, `platform/` and `compat/Ids.java`.
- Every threshold of a pixel count is half of what `1.21.1-neoforge` measured, rounded down to the ten, written at the head of the script with the measured value; every check says where it looks and can fail.
- No names of AI models or vendors, no personal data and no third-party names in files, paths, identifiers, comments and the text of commit messages; the project's rule excepts the attribution trailers that the environment adds at the end of a commit message.
- Every new check or test was seen red once, on the code before the change or with a planted defect that is gone from the diff; the report quotes the failing message.
- Counts after this task: 621 JUnit and 375 in-world tests, unchanged: this task touches no code per variant.
- Identifiers, exceptions, assertion messages and logs in English, but messages of scripts under tools/ in Italian; Javadoc and comments in Italian with ASCII apostrophes; comments cite the design, never the plan, a task, a ledger, a review or a ruling.
- graphify-out/ (the code graph) and docs/memoria/ are not part of any task: they must not appear in this diff.

## What the Implementer Claims They Built

Read the implementer's report: /home/user/exosuits/.superpowers/sdd/2027-01-01-m4e2-la-tuta-che-si-apre/task-8-report.md

## Diff Under Review

**Base:** 06c9ca5
**Head:** ca533bd
**Diff file:** /home/user/exosuits/.superpowers/sdd/2027-01-01-m4e2-la-tuta-che-si-apre/review-06c9ca5..ca533bd.diff

Read the diff file once — it contains the commit list, a stat summary,
and the full diff with surrounding context, and it is your view of the
change. The diff's context lines ARE the changed files: do not Read a
changed file separately unless a hunk you must judge is cut off
mid-function — and say so in your report. Do not re-run git commands.
If the diff file is missing, fetch the diff yourself:
`git diff --stat 06c9ca5..ca533bd` and `git diff 06c9ca5..ca533bd`.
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
