You are re-reviewing one task's fix round. A previous review produced
findings; an implementer has attempted to fix them. Your job is to
verdict each finding and inspect the fix diff — nothing else.

## The Task

Read the task brief: /home/user/exosuits/.superpowers/sdd/2026-12-24-m4p3-l-arte-del-pesante/task-13-brief.md

## The Findings Under Verification

1. **Important** (task review). `docs/test-in-gioco/m4p3-grafica-pesante.md`, step 20, "La testa che esce dalla schiena": `/tp <secondo> 0.5 -60 26.5 0 -20` makes the second player look 20 degrees UP, and right after that the heavy raises their eyes to 4.455 blocks. From four blocks away the bottom edge of their screen then shows only what is higher than about 3.4 blocks, while the crouched pilot's head is between 2.9 and 3.3: they cannot see what the step asks them to look at, and the person would write "not seen". Wanted: `0 20`, and the rest of the step re-read with that view.
2. **Minor** (task review). Steps 19 and 20 did not say, in their own text, that the cloud never tried them.
3. **Minor** (task review). The table "Da ricontrollare dopo le corse finali" of the report lacked the numbers of the design's §15 about `oggi` (0 wrong pixels out of 20 458 and out of 12 762 on the four variants) and those of §14.13 about the crouched pilot (1499, 288, `65x80`).
4. **Minor** (task review). Same checklist, the line on the debug commands: "`place …` lascia lo stesso telaio", said right after "con la cella carica", is not true for `place bare` and `place heavy bare`, which put no cell.
5. **`portata-1`** (last review, minor, accepted). The two checklists sent the bucket to each other: `m4p1-pesante-dentro-e-fuori.md` said that the steps already done with older jars stay valid and did not name step 24; `m4p3-grafica-pesante.md` said that the bucket is tried by step 24 and "qui non si rifà". Wanted: the note of the first says that the bucket part of step 24 is new and is to be done with these jars even if step 24 had been done before, starting from the beginning of the step (survival, the heavy on), because in creative on 1.20.1-fabric the ray stays 5.0 and the target is at 5.37; where to write the result; and the second says the same and only what is true: step 24 tries the bucket, not the boat, the lily pad, the bottle or the brush.
6. **`requisiti-1`** (last review, minor, accepted), the part in the three checklists. "la vedi intera, piedi compresi" is false when looking straight: from behind, the feet are cut by the lower edge of the screen (whole only from about 14 degrees down). To be removed from the three sentences that tell old jars from new ones (`m4p3-grafica-pesante.md`, `m4p1-pesante-dentro-e-fuori.md`, `m4p2-pesante-banco-e-stazione.md`), and corrected in the first checklist's bullet on the camera.
7. **Coordinator**. The design (`docs/superpowers/specs/2026-12-11-exoframe-pesante-design.md`) lacked, in §14.6, the generator's new rule on the words of a cube (`checks.known_words()`) and the fact that a cube and its mirrored copy count like the others (a face is dropped only if both sides cover it); in §15, a line on the deep re-reading, one on the last review, one on the race between a `setblock` and the click that follows it.
8. **Coordinator**. The note of `m4p1-pesante-dentro-e-fuori.md` that tells the steps of `m4p1_shots.sh` had to say the second of waiting that Task 14 added between a block put back and the right click.

Context for the re-review, not findings:
- The numbers of the final runs are not part of this round: they come with another small pass, from the table of the report. A number that a later run will change is not a finding.
- Two sentences of §15 (the `braci` measure and the entry of `docs/compat.md` on signs and menus very high up) describe work of the other half of the correction wave, on the branch `m4p3-corregge-resto` (clone `<scratchpad>/m4p3/corregge-resto`, to be read only): say whether they match what is there.
- The coordinator's list for this round, with the evidence, is `task-13-ripresa.md` in the same folder as the report; the section to check in the report is "Giro di correzioni 1".

## The Fix

Read the implementer's report (fix reports are appended at the end):
/home/user/exosuits/.superpowers/sdd/2026-12-24-m4p3-l-arte-del-pesante/task-13-report.md

**Fix base:** 54165cd7ce592e74522b221bec90aaf9858b7885 (the head the previous review saw)
**Head:** 334f7a1d9d764eeb2f69d84701ccd5d4028308d2
**Diff file:** /home/user/exosuits/.superpowers/sdd/2026-12-24-m4p3-l-arte-del-pesante/review-54165cd..334f7a1.diff

Read the diff file once — it contains the fix commits, a stat summary,
and the fix diff with surrounding context. Do not re-run git commands.
If the diff file is missing, fetch the diff yourself:
`git diff --stat 54165cd7ce592e74522b221bec90aaf9858b7885..334f7a1d9d764eeb2f69d84701ccd5d4028308d2` and
`git diff 54165cd7ce592e74522b221bec90aaf9858b7885..334f7a1d9d764eeb2f69d84701ccd5d4028308d2`.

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

Write the report, in Italian, to /home/user/exosuits/.superpowers/sdd/2026-12-24-m4p3-l-arte-del-pesante/task-13-rerevisione-1.md (the only file you may write) and reply with the same report. Repository: <scratchpad>/m4p3/carte, branch m4p3-carte-b. No names of AI models or vendors, no personal data, no third-party names in what you write. Send nothing to external services.
