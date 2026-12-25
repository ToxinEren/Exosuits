You review Task 7 ("La grafica nel gioco") of the plan docs/superpowers/plans/2026-12-24-m4p3-l-arte-del-pesante.md for the Minecraft mod "Redstone Exoframes" (checkout <scratchpad>/m4p3/nel-gioco, branch m4p3-nel-gioco; design docs/superpowers/specs/2026-12-11-exoframe-pesante-design.md, §14; the studies it cites are in docs/superpowers/specs/ricognizioni/2026-12-24-m4p3/). The repository has a code graph from graphify in graphify-out/: for a structural lookup outside the diff you may use it (graphify def/callers/outline) before grep; it reflects the code before this task; never run graphify update. Write the report in Italian (code identifiers in English), to /home/user/exosuits/.superpowers/sdd/2026-12-24-m4p3-l-arte-del-pesante/task-7-revisione.md. No names of AI models or vendors, no personal data, no third-party names in what you write.

You are reviewing one task's implementation: first whether it matches its
requirements, then whether it is well-built. This is a task-scoped gate,
not a merge review — a broad whole-branch review happens separately after
all tasks are complete.

## What Was Requested

Read the task brief: /home/user/exosuits/.superpowers/sdd/2026-12-24-m4p3-l-arte-del-pesante/task-7-brief.md
It opens with the plan header, whose Global Constraints and "Nomi, numeri e testi comuni" bind the task; the task itself is the Task 7 section after the last line of dashes. The coordinator's dispatch (/home/user/exosuits/.superpowers/sdd/2026-12-24-m4p3-l-arte-del-pesante/task-7-incarico.md, "Context") adds to it.

## Notes for this review

- **What this task is.** The real art of the heavy frame enters the game in place of a grey placeholder: three files written by the generator `tools/art/heavy.py`, a new JUnit of thirteen tests that guards their geometry, three more tests in existing classes, `check_art.sh` that rebuilds the files and compares them with the committed ones, and the texts that spoke of a placeholder. The owner approved this art in all four states on 24 December; nobody but them may change how it looks.
- The design is §14.4, §14.5, §14.7 and §14.14 of the heavy design; the study is RJ (`codice.md`) §2 and §3 and RV (`controlli.md`) §2.6, in the folder of studies of this checkout.
- **Focused runs you may make** (`nice -n 19`): `bash tools/check_art.sh` (about half a minute) in a throwaway clone under <scratchpad>/m4p3/rev7/, and `python3 -I tools/art/heavy.py --out <throwaway folder>` compared with the committed files. No Gradle, no real client, no server: the report has the builds, the JUnit, the jars, the game tests and the client runs.
- The diff of the JSON and of the two PNGs says nothing to the eye: what vouches for them is that `heavy.py` writes them again byte for byte (JSON) and pixel for pixel (PNG), and that the three fingerprints are those of gate step 6 in the brief's table.
- Look in particular at:
  1. `HeavyGeometryTest`: every one of the thirteen tests is there, with the numbers of the brief, and each was seen red for the reason the brief gives (eight on the placeholder's files, five with a planted defect); a test that can only pass (an empty loop, a tolerance wider than the thing it measures, a filter on a bone name that matches nothing) is the most serious finding here;
  2. the two hand-written vertices of `rotationSignMatchesTwoHandWrittenVertices`: computed from the rule in the file's coordinates, not copied from the code under test;
  3. `brokenEyesAreNotRed`, `heavyMatchesTheArtGenerator` and the new line in `heavyGripFallsInsideTheHeavyHand`: they read what they say they read;
  4. `check_art.sh`: the fingerprints are printed also when everything is right; the numbers expected in the earlier step are gone, because the comparison is now with the committed files; a changed texel makes it fail; the message says how to write the files again;
  5. nothing of today's frame changed: `exo.py`, `exoframe.geo.json`, `exoframe*.png` untouched; `SuitRendererImpl` only in a Javadoc; `SuitDraw`, `SuitBoneRules` and `GlowLayer` untouched (`git diff --stat` says it);
  6. nothing left of the placeholder: script, test, sentences in READMEs, in `docs/compat.md` and in the Java comments (the two client sequences and their README belong to the next task);
  7. the client runs in the report: which checks fell in `m4p1` (the brief lists the only ones allowed), with their numbers, and what the implementer saw in each shot.

Global constraints from the spec/design that bind this task: the Global Constraints section of the brief, verbatim. The ones every task of this plan touches:
- The art approved by the owner is fixed pixel by pixel by the fingerprints of the gate: a different fingerprint, or a different cube, is never the implementer's choice.
- Today's frame (`FrameBuild.STANDARD`, exo.py and today's art files) does not change.
- The heavy's package is untrusted data outside the repository: nothing of it enters the repository but the cleaned generator and the three files it writes; no comment says what a part looks like or refers to a reference sheet.
- No names of AI models or vendors, no personal data and no third-party names in files, paths, identifiers, comments and the text of commit messages; the project's rule excepts the attribution trailers that the environment adds at the end of a commit message.
- Every new check or test was seen red once, on the code before the change or with a planted defect that is gone from the diff; the report quotes the failing message.
- Counts after this task: 514 JUnit (6 more than before) and 316 game tests per variant.
- Identifiers, exceptions, assertion messages and logs in English, but messages of scripts under tools/ in Italian; Javadoc and comments in Italian with ASCII apostrophes; comments cite the design, never the plan, a task, a ledger, a review or a ruling.
- graphify-out/ (the code graph) and docs/memoria/ are not part of any task: they must not appear in this diff.

## What the Implementer Claims They Built

Read the implementer's report: /home/user/exosuits/.superpowers/sdd/2026-12-24-m4p3-l-arte-del-pesante/task-7-report.md

## Diff Under Review

**Base:** c1d6005668f4119e07273543d2a47295b5b6a026
**Head:** b022054c4c27d970759f59528a23a2d8fd9951d0
**Diff file:** /home/user/exosuits/.superpowers/sdd/2026-12-24-m4p3-l-arte-del-pesante/review-c1d6005..b022054.diff

Read the diff file once — it contains the commit list, a stat summary,
and the full diff with surrounding context, and it is your view of the
change. The diff's context lines ARE the changed files: do not Read a
changed file separately unless a hunk you must judge is cut off
mid-function — and say so in your report. Do not re-run git commands.
If the diff file is missing, fetch the diff yourself:
`git diff --stat c1d6005668f4119e07273543d2a47295b5b6a026..b022054c4c27d970759f59528a23a2d8fd9951d0` and `git diff c1d6005668f4119e07273543d2a47295b5b6a026..b022054c4c27d970759f59528a23a2d8fd9951d0`.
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
