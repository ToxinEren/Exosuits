You are re-reviewing one task's fix round. A previous review produced
findings; an implementer has attempted to fix them. Your job is to
verdict each finding and inspect the fix diff — nothing else.

## The Task

Read the task brief: /home/user/exosuits/.superpowers/sdd/2026-12-25-m4e1-primo-istante/task-ondata-brief.md

## The Findings Under Verification

The findings come from the last review of the whole piece. Their full text, with the evidence, is in /home/user/exosuits/.superpowers/sdd/2026-12-25-m4e1-primo-istante/finale/revisione-strumenti.md (numbers 1-7) and, for number 9, in /home/user/exosuits/.superpowers/sdd/2026-12-25-m4e1-primo-istante/finale/revisione-codice.md ("Che cosa i test nuovi non vedrebbero"). What the coordinator decided on each, and so what must be there now:

1. (Important) `film.py` passes five wrong films. Wanted: 2 pixels where the frame stands alone (`prima` in the entries, `dopo` in the exits), 14 only for the suit; a `prima` after the first `dopo` counts as `altro`; the frame alone at the end of an exit within 2 pixels of the measured place (447/730, 412/751), written at the head of the script; the lamps count in the exits too; `dopo` in the entries wants at least nine tenths of the paint of the reference.
2. (Important) A right entry of the heavy frame can give `KO` because of the copper rings of the arms. Wanted: the lamps are counted only within 60 columns of the centre of the reference's; the two thresholds on the centre do not move.
3. (Important) The suit's arm that appears at once, entering in first person, passes. Wanted: not one magenta pixel in the rectangle of the arm from the first frame without the exoframe up to 200 ms.
4. (Important) Nobody checks that who enters stands in the frame's place. Wanted: a check on the server after each entry (within 0.1 blocks), and no sentence that promises more than the film can see.
5. (Minor) With checks only, a folder of another variant passes. Wanted: refused, for every sequence that uses `measure_lib.sh`, with its self-test case.
6. (Minor) An ffmpeg that cannot do what `film.py` asks is discovered after the two runs. Wanted: refused at the start, next to numpy; the `ERRORE:` line of `film.py` reaches the `KO` line.
7. (Minor) Wrong numbers in tools/client/README.md. Wanted: corrected from the films.
8. (Minor) `tools/client/m3b_shots.sh:18-20`: a sentence made false by this piece.
9. (Minor) Two gaps in the in-world tests. Wanted, inside methods that exist (the count stays 369): the clock does not survive a rebirth; a refused exit sends no `EQUIPMENT`.
10. (Part of the plan, Task 7, Step 1) One entry from a boat for each of the two builds, with the server checks (within 0.1 blocks, the boat empty), each check seen red once.

The coordinator accepts the five choices that the report lists under "Dove ho deciso io"; judge whether they keep the intent of the finding, not whether they follow its letter. The implementer declares one residue, the paint threshold left at nine tenths: say what you think of it, but it is the decided value.

## The Fix

Read the implementer's report (fix reports are appended at the end):
/home/user/exosuits/.superpowers/sdd/2026-12-25-m4e1-primo-istante/task-ondata-report.md

**Fix base:** 61c83e763776c4b144713a6a92b0c92534f66468 (the head the previous review saw)
**Head:** 71af68af317da728dae396b6b0c308dec41a59b6
**Diff file:** /home/user/exosuits/.superpowers/sdd/2026-12-25-m4e1-primo-istante/review-61c83e7..71af68a.diff

Read the diff file once — it contains the fix commits, a stat summary,
and the fix diff with surrounding context. Do not re-run git commands.
If the diff file is missing, fetch the diff yourself:
`git diff --stat 61c83e763776c4b144713a6a92b0c92534f66468..71af68af317da728dae396b6b0c308dec41a59b6` and
`git diff 61c83e763776c4b144713a6a92b0c92534f66468..71af68af317da728dae396b6b0c308dec41a59b6`.

Your review is read-only on this checkout. Do not mutate the working
tree, the index, HEAD, or branch state in any way.

## You Do Not Dispatch Subagents

Do all of this review yourself. Never spawn a subagent to review part
of the diff, and never spawn another reviewer for a second opinion.
This process already provides every review seat the work gets; a
reviewer you spawn duplicates one of them at full cost, and its
verdict counts for nothing. If the diff feels too large for one
pass, review it in passes yourself and say so in your report.

## Scope

Your scope is the findings list and the fix diff. Verdict every finding.
Inspect the fix diff for new problems the fix itself introduced. Do NOT
re-review code the fix did not touch: if you notice an issue entirely
outside the fix diff, report it under Out-of-Scope Observations — it
does not block this task and does not extend the loop. A broad
whole-branch review happens after all tasks are complete.

## Tests

The implementer re-ran the tests covering the amended code and appended
the results to the report file. Treat the report as unverified claims:
confirm the fix report names the covering tests and shows their output,
and verify the claims against the diff. Do not re-run the suite to
confirm their report. Run a test only when reading the code raises a
specific doubt that no existing run answers — and then a focused test,
never a package-wide suite.

## Output Format

Your final message is the report itself: begin directly with the first
finding's verdict. Every line is a verdict, a finding with file:line,
or a check you ran — no preamble, no process narration.

### Finding Verdicts

For each finding in The Findings Under Verification, in order:
- **[finding one-liner]** — ADDRESSED | NOT ADDRESSED, with file:line
  evidence. "Attempted" is not addressed: the specific defect must no
  longer exist.

### New Breakage in the Fix Diff

Anything the fix itself broke or introduced, with severity
(Critical/Important/Minor) and file:line. "None" if clean.

### Out-of-Scope Observations

Issues you noticed entirely outside the fix diff. Non-blocking; the
controller ledgers these for the final review. "None" if none.

### Verdict

**Fix round:** [All findings addressed, no new Critical/Important
breakage | Findings remain open] — list the open ones.

## Where the report goes

Write the report, in Italian, to /home/user/exosuits/.superpowers/sdd/2026-12-25-m4e1-primo-istante/task-ondata-rerevisione-1.md (the only file you may write) and reply with the same report. Repository: <scratchpad>/m4e1/cloni/ondata, branch m4e-ondata. No names of AI models or vendors, no personal data, no third-party names in what you write. Send nothing to external services.
