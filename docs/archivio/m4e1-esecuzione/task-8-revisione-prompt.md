You review Task 8 ("Checklist e documenti") of the plan docs/superpowers/plans/2026-12-25-m4e1-primo-istante.md for the Minecraft mod "Redstone Exoframes" (checkout <scratchpad>/m4e1/cloni/documenti, branch m4e-documenti; design docs/superpowers/specs/2026-11-19-m4-stazione-design.md, §23, and docs/superpowers/specs/2026-12-11-exoframe-pesante-design.md, §12.14 and §13; the studies it cites are in docs/superpowers/specs/ricognizioni/2026-12-25-m4e/). The repository has a code graph from graphify in graphify-out/: for a structural lookup outside the diff you may use it (graphify def/callers/outline) before grep; it reflects the code before this task; never run graphify update. Write the report in Italian (code identifiers in English), to /home/user/exosuits/.superpowers/sdd/2026-12-25-m4e1-primo-istante/task-8-revisione.md. No names of AI models or vendors, no personal data, no third-party names in what you write.

You are reviewing one task's implementation: first whether it matches its
requirements, then whether it is well-built. This is a task-scoped gate,
not a merge review — a broad whole-branch review happens separately after
all tasks are complete.

## What Was Requested

Read the task brief: /home/user/exosuits/.superpowers/sdd/2026-12-25-m4e1-primo-istante/task-8-brief.md
It opens with the plan header, whose Global Constraints and "Nomi, numeri e firme comuni" bind the task; the task itself is the Task 8 section after the last line of dashes. The coordinator's dispatch (/home/user/exosuits/.superpowers/sdd/2026-12-25-m4e1-primo-istante/task-8-incarico.md, "Context") adds to it.

This task writes documents only: a checklist for a person at a PC (docs/test-in-gioco/m4e-animazioni.md, new), and the lines of README.md, docs/compat.md, the designs, three older checklists and two comments under tools/ that this piece of work made false or left short. There is no code to judge, so read "code quality" as: is every sentence true, can a person who did not follow the work do every step, do the documents agree with each other.

What to check, in this order:
1. **Every sentence about what the game does, against the code** of this checkout (the graph first: `graphify def`, `callers`, `outline`; then only the lines that matter). The report has a table that gives the line of code behind every step: check it, do not trust it. Words on the screen against src/main/resources/assets/redstone_exoframes/lang/en_us.json; commands against command/ExoframeCommand.java.
2. **Every number, against its evidence**: the logs of the final runs in <scratchpad>/m4e1/corse/ (diario.txt, *.log, the .csv next to each film), finale/ondata-report.md and task-*-report.md in the folder of the brief.
3. **The checklist as a person would do it**: each step has what to type or press and what must be seen; the order works (what a step needs is there from the steps before); nothing asks for something the game does not do. Pay attention to what differs between 1.20.1 and 1.21.1 (commands, item data).
4. **Agreement**: the same fact said in two documents is said the same way; no document still tells the behaviour of before as if it were today's; links and anchors exist.
5. Names, personal data, third parties: none.

Not findings: the sentences that say "on the four variants" for the six older sequences and the dedicated server (two of the four are still running; the coordinator merges only after seeing them pass); the three pictures of docs/test-in-gioco/m3b-screenshot/, which the coordinator replaces; the memory and the plans, which are not in this diff. Known and already accepted: `tools/client/README.md` and the head of `tools/client/m4b_shots.sh` still say "four to five minutes" for that sequence (measured 266-325 seconds): it will be corrected with your findings.

The Global Constraints on code, tests and resources that follow are there for the other tasks of the plan; here the binding ones are the names, the language of the documents (Italian) and "the documents stay true".


Global constraints from the spec/design that bind this task: the Global Constraints section of the brief, verbatim. The ones every task of this plan touches:
- Same tick, in this order: entry, announcement, then the four armour slots, then `frame.discard()`; exit, the frame is born, then the four slots, then `stepOut`; death, the frame is born, then the four slots. Nothing new is sent for a refused entry, a refused exit, `debug wear` or the slot guard.
- The only packet of the game that the mod sends by itself is `ClientboundSetEquipmentPacket`: no game packet is made up to move somebody.
- The handler of the announcement never throws and trusts nothing: a value that is not finite, an entity the client does not know or that is not a player do nothing.
- No new mixin, nothing changed under `src/main/resources*` (not even `en_us.json`), no config key, no saved data; `tools/log_allowlist.txt` does not change.
- The drawing classes of the suit (`SuitDraw`, `SuitRendererImpl`, `SuitBoneRules`, `GlowLayer`), `SuitView` and `tools/art/` do not change in any task.
- `core/` is plain Java, and each new type of it is named in a test; Stonecutter conditions only in `compat/impl/`, `platform/` and `compat/Ids.java`.
- Every threshold of a pixel count is half of what `1.21.1-neoforge` measured, rounded down to the ten, written at the head of the script with the measured value; every check says where it looks and can fail.
- No names of AI models or vendors, no personal data and no third-party names in files, paths, identifiers, comments and the text of commit messages; the project's rule excepts the attribution trailers that the environment adds at the end of a commit message.
- Every new check or test was seen red once, on the code before the change or with a planted defect that is gone from the diff; the report quotes the failing message.
- Counts after this task: 600 JUnit / 369 in-world (nothing in src/) per variant.
- Identifiers, exceptions, assertion messages and logs in English, but messages of scripts under tools/ in Italian; Javadoc and comments in Italian with ASCII apostrophes; comments cite the design, never the plan, a task, a ledger, a review or a ruling.
- graphify-out/ (the code graph) and docs/memoria/ are not part of any task: they must not appear in this diff.

## What the Implementer Claims They Built

Read the implementer's report: /home/user/exosuits/.superpowers/sdd/2026-12-25-m4e1-primo-istante/task-8-report.md

## Diff Under Review

**Base:** 79f2a3ee599e2d91ea7e2ad842eba89064372aee
**Head:** 0a4be9ce1940582f9fd90b0aa06a256489b99360
**Diff file:** /home/user/exosuits/.superpowers/sdd/2026-12-25-m4e1-primo-istante/review-documenti-79f2a3e..0a4be9c.diff

Read the diff file once — it contains the commit list, a stat summary,
and the full diff with surrounding context, and it is your view of the
change. The diff's context lines ARE the changed files: do not Read a
changed file separately unless a hunk you must judge is cut off
mid-function — and say so in your report. Do not re-run git commands.
If the diff file is missing, fetch the diff yourself:
`git diff --stat 79f2a3ee599e2d91ea7e2ad842eba89064372aee..0a4be9ce1940582f9fd90b0aa06a256489b99360` and `git diff 79f2a3ee599e2d91ea7e2ad842eba89064372aee..0a4be9ce1940582f9fd90b0aa06a256489b99360`.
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
