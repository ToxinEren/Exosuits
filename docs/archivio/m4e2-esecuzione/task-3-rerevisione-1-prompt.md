You are re-reviewing one task's fix round. A previous review produced
findings; an implementer has attempted to fix them. Your job is to
verdict each finding and inspect the fix diff — nothing else.

## The Task

Read the task brief: /home/user/exosuits/.superpowers/sdd/2027-01-01-m4e2-la-tuta-che-si-apre/task-3-brief.md

## The Findings Under Verification

1. (Important) `tools/client/README.md:371-375`: the row of defect 1 (the bones written only when the suit is not at rest) comes from a superseded version of the sequence, and the README presents it as a proof of the delivered one: `task-3-prove/rosso-quattro-difetti.txt:7-14` expected at most 70 wrong pixels out of at least 6880 and "nell'elmo della propria tuta almeno 10", the delivered script has 10, 7820 and 520 (and 2660); `pesante-braccio` showed "cambiati nel telaio in vista 0". Remedy asked: plant defect 1 again with the delivered script, one run of `pose`, and update the evidence, the README and the report with the new measures.

The implementer did that, and says that one cause named in the finding was wrong (the mistake about S5 was not in that run any more): the 0 of "telaio in vista" is an effect of the defect itself, and the README now explains it. Judge that claim too, on the evidence he gives (`task-3-prove/rosso-quattro-difetti.txt`, `task-3-prove/difetto-1-braccio.png`, the fix section of the report).

## The Fix

Read the implementer's report (fix reports are appended at the end):
/home/user/exosuits/.superpowers/sdd/2027-01-01-m4e2-la-tuta-che-si-apre/task-3-report.md

**Fix base:** 64b8b1bd57290ccb8feaecf7d99c6250cea7e0e9 (the head the previous review saw)
**Head:** 010d7cfcf520ff56f46f23806b2d3b9e00661fd5
**Diff file:** /home/user/exosuits/.superpowers/sdd/2027-01-01-m4e2-la-tuta-che-si-apre/review-64b8b1b..010d7cf.diff

Read the diff file once — it contains the fix commits, a stat summary,
and the fix diff with surrounding context. Do not re-run git commands.
If the diff file is missing, fetch the diff yourself:
`git diff --stat 64b8b1bd57290ccb8feaecf7d99c6250cea7e0e9..010d7cfcf520ff56f46f23806b2d3b9e00661fd5` and
`git diff 64b8b1bd57290ccb8feaecf7d99c6250cea7e0e9..010d7cfcf520ff56f46f23806b2d3b9e00661fd5`.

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

Write the report, in Italian, to /home/user/exosuits/.superpowers/sdd/2027-01-01-m4e2-la-tuta-che-si-apre/task-3-rerevisione-1.md (the only file you may write) and reply with the same report. Repository: <scratchpad>/m4e2/cloni/pose, branch m4e2-pose. No names of AI models or vendors, no personal data, no third-party names in what you write. Send nothing to external services.
