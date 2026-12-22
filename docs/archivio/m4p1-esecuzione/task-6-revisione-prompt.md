You review Task 6 ("L'oggetto in mano, il braccio in prima persona e la testa della tuta") of the plan docs/superpowers/plans/2026-12-11-m4p1-pesante-dentro-e-fuori.md for the Minecraft mod "Redstone Exoframes" (checkout /home/user/exosuits, branch m4p1-pesante; design docs/superpowers/specs/2026-12-11-exoframe-pesante-design.md). The repository has a code graph from graphify in graphify-out/: for a structural lookup outside the diff you may use it (graphify def/callers/outline) before grep; it reflects the code before this task. Write the report in Italian (code identifiers in English). No names of AI models or vendors, no personal data, no third-party names in what you write.

You are reviewing one task's implementation: first whether it matches its
requirements, then whether it is well-built. This is a task-scoped gate,
not a merge review — a broad whole-branch review happens separately after
all tasks are complete.

## What Was Requested

Read the task brief: /home/user/exosuits/.superpowers/sdd/2026-12-11-m4p1-pesante-dentro-e-fuori/task-6-brief.md

The coordinator's dispatch added these items to the brief (the implementer got them in these terms; the full dispatch is /home/user/exosuits/.superpowers/sdd/2026-12-11-m4p1-pesante-dentro-e-fuori/task-6-incarico.md):
1. Task 5 inset the forearm `p2` boxes by 0.05 px on three faces (design §4.5, the inset rule). If a hand value of the brief differs at HEAD only because of those insets, the HEAD value holds.
2. `tools/client/m4p1_shots.sh` run A has the pilot step of Task 5, proven then on 1.21.1-neoforge and 1.20.1-forge only; Step 5 runs the four variants, and the measured Fabric values go next to the pilot boxes in the script's comments and in tools/client/README.md, without loosening a threshold. The sequence keeps no `mosso` check, and with `M4P1_SOLO_CONTROLLI=1` a missing log-check.txt stays a problem. Every new check must be able to fail in the runs it is used in, and the report must say how each one fails.
3. The log text at `compat/impl/client/SuitRendererImpl.java` (line 153 at BASE), "Suit geometry has no bones named {}: skipped (logged once per session)", becomes "... skipped (logged once per session and per build)", as the class Javadoc says. The three exhaustive switches on the build for the file names (`SuitModel.java` and `SuitRendererImpl.java`) were left as they are; `SuitModel` is not in the task's file list.
4. If Step 6 runs (it did), three small items come with it: (a) the docstring of `boxes()` in tools/art/heavy_placeholder.py lists the `inset_back()` step; (b) the grid of `assertFillsItsShape` in `HeavyPlaceholderGeometryTest` includes the inset planes of `COPLANAR_FACES`, so that its Javadoc's claim that the grid alone is exact holds; (c) the lines over 120 columns in that test are wrapped.
5. The mixin entry points take the build from the player's view (DEC-23: `SuitLayer.suitView(player)`), never from the client's own state or config. No new mixin and no new event.

The coordinator's decision on Step 6 (the first implementer stopped there: with K 1.3 and no shift the placeholder's forearm piece boxes entered the hotbar rectangle in first person, `barra` 804 px). The decision, given to the implementer as binding:
- Shrink the front (-z) of the piece boxes below the elbow (p1, p2, the `n` zone of `pieceRightArm_s<k>`, the two p2 slabs at the wrist and beside the thumb, mirrored on the left arm); nothing above the elbow changes; K stays 1.3 and `armShiftPx` stays 0. Reason: design §10.4 (quoted below) wants K 1.3 without a shift and says a placeholder box that enters the bar is shrunk; the frame forearm and the 12 hand cubes do not change.
- The left edge of the armed arm in first person must come from the bare frame (the hand), not from a piece box, so that `barra` with pieces equals `barra` of the bare frame on every variant; if `barra` with pieces were above 0 while `nudo` is 0, shrink more, never loosen a threshold.
- No new coplanar fronts: n, p1 and p2 never share a front plane where their footprints overlap (a stagger or the 0.05 px inset), every box at least `MIN_THICKNESS` (0.25) thick; the three coplanar scripts re-run (coplanar.py and exposed.py in task-1d-prove/dopo-D4/, visible.py in task-5-prove/coplanari/), and one extra first-person shot with p1 FF00FF and p2 00FF00 on 1.21.1-neoforge and one other variant, looked at magnified.
- In `HeavyPlaceholderGeometryTest`, the envelope test excludes by name each bone that no longer touches its envelope (`pieceRightArm_s<k>_n` at z -2.75 and its mirror), with the reason in the Javadoc citing design §10.4; the exact-fill predicate gets the new forearm front.
- `HudLayoutTest` keeps 95 and 85 if the armed arm comes back to column 670, otherwise the re-measured numbers.
- The design (§4.5 and §11) belongs to the coordinator, who updates it when the task closes: the forearm piece space, the sentence on the first-person arm, the list of pairs that stay coplanar. The implementer did not touch it.

The first implementer made three choices the brief did not foresee; the second implementer kept them and gives the reasons in the report ("Le tre scelte dell'implementatore di prima, controllate"). Check each against the code and the evidence: `WORN_RECT` re-measured with the head limit (288x308+336+215, before 274x303+343+220); no extra `$F1` after the pilot step in m4p1_shots.sh, which the brief wrote; `PilotPose.applies` removed.

History you need to read the report: the first implementer did Steps 1-4 and a first Step 5 run on 1.21.1-neoforge, then stopped with NEEDS_CONTEXT; it was stopped before committing, and a second implementer checked and committed its work (`6befe22`), then did Step 6 (`a7d487f`), Step 5 on the four variants, `m3d_shots.sh` on the four variants and Step 7 (`a02680d`). The report has both parts; the second starts at "## Ripresa (nuovo implementatore)" and supersedes the first where they differ.

The implementers' evidence (TDD logs, the projection script and its outputs, the coplanar outputs before and after, the real-client shots and logs of the four variants after Step 6, the two-colour shots and their 16x crops, the negative runs of each new check, the m3d outputs, the end-of-task outputs) is in /home/user/exosuits/.superpowers/sdd/2026-12-11-m4p1-pesante-dentro-e-fuori/task-6-prove/; you can open the PNG files there with Read when a claim about what the client draws matters to a finding.

The diff is large mostly because of `src/main/resources/assets/redstone_exoframes/geo/exoframe_heavy.geo.json`, the output of `tools/art/heavy_placeholder.py`; `bash tools/check_art.sh` regenerates it and compares it byte for byte. Review the generator and the tests as the source of the shape; read the JSON hunks only where you need to check a specific box or face.

Global constraints from the spec/design that bind this task:
The Global Constraints section at the head of the brief binds this task, verbatim. The ones this task touches most:
- "Il telaio di oggi resta com'è" (design §2.6): every STANDARD number is today's constant, computed with the same expression (the constants of `SuitSize`, `SuitScale`, `PilotPose`, `FirstPersonArm` do not change for STANDARD); registry, packets, summary, placeholder, entity type, items, geometry, atlas and mask of today stay byte for byte; today's JUnit and game tests keep their expectations; today's callers do not change; `m3d_shots.sh` (today's arm) still passes with today's measures.
- "Il client non valuta regole con la propria config" (DEC-23): the client reads the build only from the torso placeholder (`SuitSize.build`) and from the entity type (`ExoframeEntity.build`), never from its own state; the numbers are code constants, not config (design §2.4).
- Design §3.2 (verbatim, line 157): "**La testa della tuta** ruota verso il basso al più di 20 gradi nel pesante; verso l'alto e di lato com'è." and line 158: the JUnit calls the renderer's real method, not only the limit function.
- Design §10.4 (verbatim, line 646): "**Le misure sono della geometria vera.** La 4p-1 disegna il segnaposto di §4.5, che ha gli stessi 12 cubi della mano ma scatole piene per l'avambraccio e i pezzi. Scelta del coordinatore: anche con il segnaposto `m4p1_shots.sh` vuole mirino, barra e HUD a 0 con K 1,3 senza spostamento; se una scatola del segnaposto entra nel rettangolo della barra, si stringe la scatola e K resta. Riquadro, copertura, 95 e 85 si rimisurano sul segnaposto per le soglie della 4p-1, e di nuovo con la grafica vera nella 4p-3."
- Design §10.4 (line 626): the grip is 0.75 out, 0 along the arm, +0.75 in z, and the grip point falls inside a hand cube at least 0.25 from every face.
- Design §4.5 (verbatim, line 318, first sentence): "Le scatole del segnaposto, per ogni osso, stanno dentro il suo ingombro e ne toccano i bordi, così grandezza, ritaglio dell'anteprima e culling sono quelli veri." and the 0.05 px inset rule that follows it.
- Every check of a real-client sequence must be able to fail (the plan's rule): a check whose condition cannot be false in the runs it is used in is a finding.
- Counts after this task: 474 JUnit and 295 game tests per variant. Any new WARN or ERROR log line naming the mod fails the task.
- Comments and Javadoc in Italian with ASCII apostrophes, identifiers, exceptions, assertion messages and log text in English; comments and scripts cite the design, never the plan, a task, a ledger, a review or a ruling. No names of AI models or vendors, no personal data, no third-party names.
- graphify-out/ (the code graph) is not part of any task: it must not appear in this diff.
## What the Implementer Claims They Built

Read the implementer's report: /home/user/exosuits/.superpowers/sdd/2026-12-11-m4p1-pesante-dentro-e-fuori/task-6-report.md

## Diff Under Review

**Base:** 69bb99d16fa39d844a7b4bd11550accddc85970c
**Head:** a02680d3d1c74b64aade75911c3b8f085b6f0c7d
**Diff file:** /home/user/exosuits/.superpowers/sdd/2026-12-11-m4p1-pesante-dentro-e-fuori/review-69bb99d..a02680d.diff

Read the diff file once — it contains the commit list, a stat summary,
and the full diff with surrounding context, and it is your view of the
change. The diff's context lines ARE the changed files: do not Read a
changed file separately unless a hunk you must judge is cut off
mid-function — and say so in your report. Do not re-run git commands.
If the diff file is missing, fetch the diff yourself:
`git diff --stat 69bb99d16fa39d844a7b4bd11550accddc85970c..a02680d3d1c74b64aade75911c3b8f085b6f0c7d` and `git diff 69bb99d16fa39d844a7b4bd11550accddc85970c..a02680d3d1c74b64aade75911c3b8f085b6f0c7d`.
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
