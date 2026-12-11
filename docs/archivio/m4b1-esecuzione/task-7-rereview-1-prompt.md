You are re-reviewing one task's fix round. A previous review produced findings; an implementer has attempted to fix them. Your job is to verdict each finding and inspect the fix diff, nothing else. Project: the Minecraft mod "Redstone Exoframes", checkout /home/user/exosuits, branch m4-stazione, four variants (1.20.1-forge, 1.20.1-fabric, 1.21.1-fabric, 1.21.1-neoforge). No names of AI models or vendors and no personal data in your report.

## The Task

Read the task brief: /home/user/exosuits/.superpowers/sdd/2026-12-04-m4b1-riparare/task-7-brief.md (Task 7: m4b_shots.sh, the reference shots and the dedicated server; with the coordinator's rulings B17 and B18 in task-7-fix1.md: the kit in the suit with bone meal in the off hand, and the off-hand slot shown on the client at once after a station payment). The previous review: task-7-review.md (same folder).

## The Findings Under Verification

- L1 (Critical): `frame/Payment.java:78`. The inventory-menu broadcast marks armor slots 5-8 as sent while the client drops those packets under the station (checked with javap on the four jars). An armor change during the station session, followed by a paid repair, leaves a ghost armor slot or a stale suit placeholder after the station closes. Fix: send one containerId -2 packet for inventory slot 40, only when the off hand was paid from, and correct the Javadoc at `:49-53`.
- L2 (Important): `tools/client/m4b_shots.sh:228-232` and `:363-369`. With `BRIGHT_MIN` 430, `materiale` passes without the "1" (lit box with no number: 812) and with an unlit box (620), yet the header, the README and §19.5 say it proves "l'icona e il numero". Fix: add a measure of the number's white pixels in `12x16+350+162` (48 measured against 0, threshold 24), or correct the four texts.

## The Fix

Read the implementer's report (fix reports are appended at the end; the last section is "Fix round 2 (review L1, L2)"): /home/user/exosuits/.superpowers/sdd/2026-12-04-m4b1-riparare/task-7-report.md

Fix base: 2f810c5 (the head the previous review saw). Head: 586cdd1. Diff file: /home/user/exosuits/.superpowers/sdd/2026-12-04-m4b1-riparare/review-2f810c5..586cdd1-task7-fix.diff (the task's commits 24f66ac and 586cdd1; the coordinator's docs commits in the range are excluded). Read the diff file once. Your review is read-only on this checkout: do not mutate the working tree, the index, HEAD or branch state. javap on the jars in the Gradle caches is fine; you may rerun the shot checks with M4B_SOLO_CONTROLLI=1 on the implementer's run folders (.superpowers/sdd/2026-12-04-m4b1-riparare/task-7-shots/), which only read images. No Gradle, client or server runs.

## You Do Not Dispatch Subagents

Do all of this review yourself.

## Scope

Your scope is the findings list and the fix diff. Verdict every finding. Inspect the fix diff for new problems the fix itself introduced (for L1: the -2 packet's handling on both versions' clients, when it is sent, what the server's inventory menu then still sends after the station closes, any slot other than the off hand; for L2: the new measure, its rectangle and threshold against the measured values on the four variants). Do NOT re-review code the fix did not touch: report such issues under Out-of-Scope Observations.

## Tests

Treat the report as unverified claims: confirm the fix report names the covering tests and shows their output, and verify the claims against the diff. Do not re-run the suite.

## Output Format

Write the report to /home/user/exosuits/.superpowers/sdd/2026-12-04-m4b1-riparare/task-7-rereview-1.md, then reply with the same text. Begin directly with the first finding's verdict; no preamble.

### Finding Verdicts
For each finding, in order: **[finding one-liner]** — ADDRESSED | NOT ADDRESSED, with file:line evidence. "Attempted" is not addressed: the specific defect must no longer exist.

### New Breakage in the Fix Diff
Anything the fix itself broke or introduced, with severity (Critical/Important/Minor) and file:line. "None" if clean.

### Out-of-Scope Observations
Issues entirely outside the fix diff. "None" if none.

### Verdict
**Fix round:** [All findings addressed, no new Critical/Important breakage | Findings remain open] — list the open ones.
