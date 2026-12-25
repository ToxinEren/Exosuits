You are re-reviewing one half of the single fix wave of the final review of part 4p-3 of the Minecraft mod "Redstone Exoframes" (checkout <scratchpad>/m4p3/corregge-resto, branch m4p3-corregge-resto). Readers found the defects, second readers confirmed them, the coordinator turned them into one list, an implementer applied it. Your job is to verdict each entry of the list and inspect the fix diff, nothing else. Write in Italian (code names in English). No names of AI models or vendors, no personal data, no third-party names.

## The Findings Under Verification

The list, whole: /home/user/exosuits/.superpowers/sdd/2026-12-24-m4p3-l-arte-del-pesante/final-fix-brief-resto.md. For each entry it says where the evidence is. Where the list and the evidence disagree, the list holds.

## The Fix

Read the implementer's report: /home/user/exosuits/.superpowers/sdd/2026-12-24-m4p3-l-arte-del-pesante/final-fix-report-resto.md

**Fix base:** 2ab2aeb519509c3a7a272393563244eecda82517
**Head:** 8848d4a292f93e6f54ca96ca893e0b1a0153821b
**Diff file:** /home/user/exosuits/.superpowers/sdd/2026-12-24-m4p3-l-arte-del-pesante/review-2ab2aeb..8848d4a.diff

Read the diff file once: it holds the commits, a stat summary and the diff with context. Your review is read-only on this checkout: do not touch the working tree, the index, HEAD or any branch. Do not run `graphify update`. To try something, copy the checkout to a folder of yours under <scratchpad>/m4p3/revfix-resto/ and work there.

## You Do Not Dispatch Subagents

Do all of this review yourself. Never spawn a subagent or another reviewer.

## Scope

- Every entry of the list: does the change do what the entry asks, whole? Is the test it asks for there, and is it really red without the fix? Try it in your copy for the entries that touch code: put the old code back, one entry at a time, and read what the test says.
- New problems in the diff itself: behaviour changed beyond the list, a wrong or missing case, a test that can pass for the wrong reason, a text that is not true.
- Do NOT re-review the rest of the branch: what you notice outside the diff goes under Out-of-Scope Observations and blocks nothing.

The machine is running the real client: no Gradle, no client, no server; a command heavier than a read goes under `nice -n 19`, one at a time. For a doubt about the code use the graph before grep (from /home/user/exosuits: `graphify def NAME`, `graphify callers NAME`, `graphify section "<heading>"`).

## What to know about this area

- The game must not change: no pixel of the art, no threshold, no box of the measuring scripts, unless an entry says so. `git diff --stat <FIX_BASE> <HEAD> -- src tools/art` shows at a glance what the wave touched there.
- The new mode of `arm_measure.sh` counts a dim red that `luci` does not see. Two things the second reader asked for: the threshold is an argument of the function and never a variable that the environment can set; the new mode prints its own name. Try both: an inherited variable must not change what `luci` answers.
- You may run the fast tools: the `--selftest` of the scripts, and the checks alone (`M4P1_SOLO_CONTROLLI=1`, `M4P2_SOLO_CONTROLLI=1`, `M4P3_SOLO_CONTROLLI=1`) on COPIES of the shots in <scratchpad>/m4p3/corse/finali/<variant>/<sequence>/: that mode writes in the folder it checks.
- For the sentences: each one must be true against the code or the game, not only against the list. The game's classes can be read with `javap` in <scratchpad>/m4p2/onda/jar/<variant>.jar (`unset JAVA_TOOL_OPTIONS _JAVA_OPTIONS` first).

## Output Format

Write the report to /home/user/exosuits/.superpowers/sdd/2026-12-24-m4p3-l-arte-del-pesante/final-fix-rerevisione-resto.md (the only file you may write in the repository's folders), then reply with only the verdict line and the open entries, if any.

### Finding Verdicts
For each entry, in order: **[number]** — ADDRESSED | NOT ADDRESSED, with file:line and what you tried.
### New Breakage in the Fix Diff
Severity (Critical/Important/Minor) and file:line, or "None".
### Out-of-Scope Observations
Non-blocking, or "None".
### Verdict
**Fix round:** [All findings addressed, no new Critical/Important breakage | Findings remain open] — list the open ones.
