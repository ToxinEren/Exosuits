You review Task 8 ("Il percorso nel client vero") of the plan docs/superpowers/plans/2026-12-11-m4p1-pesante-dentro-e-fuori.md for the Minecraft mod "Redstone Exoframes" (checkout /home/user/exosuits, branch m4p1-pesante; design docs/superpowers/specs/2026-12-11-exoframe-pesante-design.md). The repository has a code graph from graphify in graphify-out/: for a structural lookup outside the diff you may use it (graphify def/callers/outline) before grep; it reflects the code before this task. Write the report in Italian (code identifiers in English). No names of AI models or vendors, no personal data, no third-party names in what you write.

You are reviewing one task's implementation: first whether it matches its
requirements, then whether it is well-built. This is a task-scoped gate,
not a merge review — a broad whole-branch review happens separately after
all tasks are complete.

## What Was Requested

Read the task brief: /home/user/exosuits/.superpowers/sdd/2026-12-11-m4p1-pesante-dentro-e-fuori/task-8-brief.md

The coordinator's dispatch (/home/user/exosuits/.superpowers/sdd/2026-12-11-m4p1-pesante-dentro-e-fuori/task-8-incarico.md, "Context") added, in short:
1. The heavy's reach on entities is 4.5 since Task 7 (the owner's answer to design question 5; design §2.5, §3.4, §3.12 item 5 and §11), while the course of design §10.2 was computed with 3.85: the implementer had to recompute the expected outcome and `Aim` line of every entity target from its distance in the §10.2 table, and list every change against the plan's text. Block targets do not change.
2. `tools/client/m4p1_shots.sh` keeps runs A and B, the checks-only mode `M4P1_SOLO_CONTROLLI=1` (a missing log-check.txt is a problem) and no `mosso` check in creative; every new check must be able to fail, with a negative run on a copy of a run folder; the arm-measure helpers copied from `m3d_shots.sh` stay where they are (a later task moves them).
3. Three small findings of an earlier review, in files this task opens: (a) the sentence that the sequence does not prove the head limit, no longer true since `indossato` rejects a head without the limit; (b) the head comment of `criteri` naming a rejection never tried, to be replaced by the tried one (barra 804, `261x170+658+370`); (c) the silhouette counts next to `SIL_RECT` and in tools/client/README.md, now 25822, 25818, 25818 and 25822.
4. Step 5's composition test runs in a throwaway worktree, removed afterwards, with nothing committed from it.
5. Counts from 480 JUnit and 296 game tests to 481 and 296 per variant; commit early because of the usage limit.

What happened during the task: the implementer stopped for the usage limit after `56e0eed` (run C green on 1.20.1-fabric and 1.21.1-neoforge) and was resumed the next day; the work went in over four commits instead of the brief's single commit (`8c14ab5` in the middle is the coordinator's memory commit, left out of the diff file). Its report lists the differences from the plan's text under "### Le differenze dal testo del piano (da guardare nella revisione)" and the concerns at the end: the rabbit standing is now hit and its health is put back afterwards; the crawl case uses two `tp`; `mosso` is weak in run C; a `@ModifyVariable` of another mod on the same local, applied after the mod's own, silently replaces the heavy's block reach on 1.20.1-fabric (written in docs/compat.md as a known incompatibility); the server checks of run C were not made to fail in the client.

The implementer's evidence (run outputs, `rcon.log` extracts, the `Aim` lines, the negative runs, the composition runs) is in /home/user/exosuits/.superpowers/sdd/2026-12-11-m4p1-pesante-dentro-e-fuori/task-8-prove/.

Global constraints from the spec/design that bind this task:
The Global Constraints section at the head of the brief binds this task, verbatim. The ones this task touches most:
- Every check of a real-client sequence must be able to fail (the plan's rule): a check whose condition cannot be false in the runs it is used in is a finding.
- Design §10.2, "Il percorso": the places, rotations, targets and server outcomes of the course, with the entity reach of item 1; if a block outcome or an aim differed from §10.2, the task had to stop and report.
- `AimLog` runs only with the development property `redstone_exoframes.aim_log` (no effect in normal play), registered on the client tick as the brief says; `client_shot.sh` keeps its defaults (`EXO_SHOT_SPAWN_ANIMALS` and `EXO_SHOT_AIM_LOG` false), and any other value stops it with exit code 2.
- "Il telaio di oggi resta com'è" (design §2.6): today's ten sequences change only by the brief's `unset` line and keep their thresholds; today's JUnit and game tests keep their expectations.
- Counts after this task: 481 JUnit and 296 game tests per variant. Any new WARN or ERROR log line naming the mod fails the task.
- Comments and Javadoc in Italian with ASCII apostrophes, identifiers, exceptions, assertion messages and log text in English; comments and scripts cite the design, never the plan, a task, a ledger, a review or a ruling. No names of AI models or vendors, no personal data, no third-party names.
- graphify-out/ (the code graph) is not part of any task: it must not appear in this diff.
## What the Implementer Claims They Built

Read the implementer's report: /home/user/exosuits/.superpowers/sdd/2026-12-11-m4p1-pesante-dentro-e-fuori/task-8-report.md

## Diff Under Review

**Base:** 7c9b72fb8912b36b4e8efd6b545017f0d9437e2c
**Head:** e65ee3b047e491030eb7147f339e464a3f8e4914
**Diff file:** /home/user/exosuits/.superpowers/sdd/2026-12-11-m4p1-pesante-dentro-e-fuori/review-7c9b72f..e65ee3b.diff

Read the diff file once — it contains the commit list, a stat summary,
and the full diff with surrounding context, and it is your view of the
change. The diff's context lines ARE the changed files: do not Read a
changed file separately unless a hunk you must judge is cut off
mid-function — and say so in your report. Do not re-run git commands.
If the diff file is missing, fetch the diff yourself:
`git diff --stat 7c9b72fb8912b36b4e8efd6b545017f0d9437e2c..e65ee3b047e491030eb7147f339e464a3f8e4914` and `git diff 7c9b72fb8912b36b4e8efd6b545017f0d9437e2c..e65ee3b047e491030eb7147f339e464a3f8e4914`.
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
