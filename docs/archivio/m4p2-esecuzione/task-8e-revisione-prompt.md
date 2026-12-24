You review Task 8e ("I ritocchi dopo la seconda rilettura: l'arrivo dal portale precisato e lo smontaggio da dentro il riquadro") of the plan docs/superpowers/plans/2026-12-24-m4p2-fabbricarlo-e-la-stazione.md for the Minecraft mod "Redstone Exoframes" (checkout /home/user/exosuits, branch m4p2-banco; design docs/superpowers/specs/2026-12-11-exoframe-pesante-design.md, §12 and §6.2). The repository has a code graph from graphify in graphify-out/: for a structural lookup outside the diff you may use it (graphify def/callers/outline) before grep; it reflects the code before this task; never run graphify update. Write the report in Italian (code identifiers in English), to /home/user/exosuits/.superpowers/sdd/2026-12-24-m4p2-fabbricarlo-e-la-stazione/task-8e-revisione.md. No names of AI models or vendors, no personal data, no third-party names in what you write.

You are reviewing one task's implementation: first whether it matches its
requirements, then whether it is well-built. This is a task-scoped gate,
not a merge review — a broad whole-branch review happens separately after
all tasks are complete.

## What Was Requested

Read the task brief: /home/user/exosuits/.superpowers/sdd/2026-12-24-m4p2-fabbricarlo-e-la-stazione/task-8e-brief.md
It opens with the plan header, whose Global Constraints and "Nomi, numeri e testi comuni" bind the task; the task itself is the Task 8e section after the last line of dashes. The coordinator's dispatch (/home/user/exosuits/.superpowers/sdd/2026-12-24-m4p2-fabbricarlo-e-la-stazione/task-8e-incarico.md, "Context") adds to it.

## Notes for this review

- The brief is task-8e-brief.md; the requirement is design §12.14 as committed in `eeb36b0` ("Arrivare da un portale con i piedi sul pavimento", from "La regola" on, and the item "Smontare un telaio da dentro il suo riquadro"), with its tests in §6.2, "Dalla rilettura del codice".
- After the brief was sent, the coordinator changed two details by message: the first height tried is `Math.floor(feet.y) + 1.0` (not `Math.ceil(feet.y)`), and in the test the tick in the Nether happens some blocks away for every case except the one that proves the "same coordinates" rule, because at the arrival point the negative cases would pass without ever calling `settle`.
- The findings behind the four corrections, with the second readers' verdicts: onda/rilievi-8c.md.
- Points where a defect would hurt most, to read in the code: `settle` still never moves someone whose crawling box is free, nor a spectator, nor a player who is still at the coordinates of the tick before, and moves by the three heights of the design at most; the pose is set only on somebody who was moved; the crouched click from inside the box gives something only where it used to end mute (stowed armour, band, cell and the empty frame come first, in the same order), only after the permission check, and nothing is lost or given twice; from outside the box nothing changed.
- The real-client trials are throwaway: their evidence is in task-8e-prove/.
- This is the last change to src/ in the piece: forty-eight client runs start on it. Say plainly if something in it is not ready for that.
- The machine is busy with client runs from this same checkout: no Gradle, no client, no server, change nothing; the test evidence is in the report and in task-8e-prove/.

Global constraints from the spec/design that bind this task: the Global Constraints section of the brief, verbatim. The ones every task of this plan touches:
- Today's frame (`FrameBuild.STANDARD`) stays as it is, except the station's recipe and the lights that go off without a cell or at 0 RE.
- A body build is chosen with data or with an exhaustive `switch` on `FrameBuild`, never with an `if` on the heavy.
- No new mixin but the client one of the heavy's view (design §12.7, Task 8b), no new packet, no new loader event; no new WARN or ERROR line that names the mod.
- No names of AI models or vendors, no personal data and no third-party names in files and in the text of commit messages; the project's rule excepts the attribution trailers that the environment adds at the end of a commit message.
- Every test the design lists as "con il difetto deve essere rossa" was seen red once, on the code before the change or with a planted defect that is gone from the diff; the report quotes the failing message.
- Counts after this task: 502 JUnit and 316 game tests per variant.
- Identifiers, exceptions, assertion messages and logs in English; Javadoc and comments in Italian with ASCII apostrophes; comments cite the design, never the plan, a task, a ledger, a review or a ruling.
- graphify-out/ (the code graph) is not part of any task: it must not appear in this diff.

## What the Implementer Claims They Built

Read the implementer's report: /home/user/exosuits/.superpowers/sdd/2026-12-24-m4p2-fabbricarlo-e-la-stazione/task-8e-report.md

## Diff Under Review

**Base:** eeb36b0dd01f26ae9f9a322189af74b829264532
**Head:** 644ba247e1c5e63976f35963db2ae8418ee926bd
**Diff file:** /home/user/exosuits/.superpowers/sdd/2026-12-24-m4p2-fabbricarlo-e-la-stazione/review-eeb36b0..644ba24.diff

Read the diff file once — it contains the commit list, a stat summary,
and the full diff with surrounding context, and it is your view of the
change. The diff's context lines ARE the changed files: do not Read a
changed file separately unless a hunk you must judge is cut off
mid-function — and say so in your report. Do not re-run git commands.
If the diff file is missing, fetch the diff yourself:
`git diff --stat eeb36b0dd01f26ae9f9a322189af74b829264532..644ba247e1c5e63976f35963db2ae8418ee926bd` and `git diff eeb36b0dd01f26ae9f9a322189af74b829264532..644ba247e1c5e63976f35963db2ae8418ee926bd`.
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
