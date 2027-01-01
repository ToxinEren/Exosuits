You are re-reviewing one task's fix round. A previous review produced
findings; an implementer has attempted to fix them. Your job is to
verdict each finding and inspect the fix diff — nothing else.

## The Task

Read the task brief: /home/user/exosuits/.superpowers/sdd/2027-01-01-m4e2-la-tuta-che-si-apre/finale/ondata-incarico.md

## The Findings Under Verification

The ten points of the wave, as the coordinator decided them. The findings behind them, with their evidence, are in finale/revisione-strumenti.md (1-5 and the triage), finale/revisione-task-9.md (point 7) and finale/revisione-codice.md (points 8-10).

**The scripts**

1. **Finding 1, accepted** with its remedy: in `film.py` the time of the helmet counts from the first frame with the lamps of the back. In the `--selftest`, half a second of magenta screen before the suit.
2. **Finding 2, accepted**: one more value in the line, `braccia=<ms>`, from the first frame with the suit to the last `apre`, and every entry wants it not beyond the upper limit of its build. In the `--selftest`: the arms that stay open longer. What the films still cannot tell (when the arms begin to close) goes in "Non prova", and the sentence of the still poses that leaves it to the films is corrected.
3. **Finding 3, accepted**: after each entry, on the server, no frame left in F (the run stops if there is one), and the sentences that promise "mai tutti e due insieme" for the entries say what is really seen and who proves the rest.
4. **Finding 4, accepted**: what a tick earlier and a tick later do; what to think when one entry falls, or more than one; how a slow machine shows in the `.csv`.
5. **Finding 5, accepted**: the list of the places that hold, or come from, the numbers of the movement.
6. **From the triage**: `reference()` in `m4e_shots.sh` brings the `ERRORE:` line of `suit_reference.py` to the `KO` line, as `film()` does; `tools/client/README.md`, the measure against the approved previews was made once, with the drawer of `1d6f2a7`, and no script repeats it; one comment line on `pose/<c>-anteprima`; "le due esecuzioni" (about :510) are three.

**The code**

7. **`SuitMotion.accept`** (revisione-task-9.md, Minor 1): the local player is moved only if he is within 16 blocks of the announced place. Farther, the server has already sent him elsewhere, and the game's own position holds. Everything else of the announcement stays as it is, for him too. A named constant, with the reason in its Javadoc, and the paragraph of `accept` corrected. In the in-world tests: a local player far away stays where he is, and for the rest the announcement counts; another player is moved from any distance. `docs/compat.md` is written by another implementer, who knows it: do not touch it.
8. **`SuitClosing`**: the loop of `tick` becomes a pure method that takes the count of the tick before, or its absence, and the tick at which the suit closes, or its absence, and says whether the sound falls; `tick` only calls it. JUnit in `SuitClosingTest`: who is seen for the first time counts as infinite and does not sound; who has no suit does not sound; the cases of `closes` that are there stay.
9. **`OpeningBonesTest`**: every visual state of a plate has the same `Move` as its `_s0_p1`.
10. **Comments**: `SuitModelItem`, "la posa viene dal modello umanoide di base" no longer says everything (the opening is added at every draw); the Javadoc of `FrameSounds`, "tutti dal server", with a pointer to `client/SuitClosing`, the one that the client plays by itself; `NetImpl.sendBundled`, who receives a packet releases a copy of his own, not the shared buffer: say the true reason of one packet per player (nobody shares the same object), without changing the code.

Not to do: `debug opening` from the console, `swimAmount` in `check_jars.sh`, the long `selftest()` of `suit_reference.py`, `largo` without a red of its own: the reviewers say they can stay.

If a remedy turns out wrong or incomplete when you try it, do the smallest thing that keeps its intent and say so in the report. Do not widen any threshold.

## The Fix

Read the implementer's report (fix reports are appended at the end):
/home/user/exosuits/.superpowers/sdd/2027-01-01-m4e2-la-tuta-che-si-apre/finale/ondata-report.md

**Fix base:** 3cad9a8870bcdb02fcccfa108f5ba99aac8674a7 (the head the previous review saw)
**Head:** 078fddf6e134b1defd675c4bfd366fca28ea6849
**Diff file:** /home/user/exosuits/.superpowers/sdd/2027-01-01-m4e2-la-tuta-che-si-apre/review-3cad9a8..078fddf.diff

Read the diff file once — it contains the fix commits, a stat summary,
and the fix diff with surrounding context. Do not re-run git commands.
If the diff file is missing, fetch the diff yourself:
`git diff --stat 3cad9a8870bcdb02fcccfa108f5ba99aac8674a7..078fddf6e134b1defd675c4bfd366fca28ea6849` and
`git diff 3cad9a8870bcdb02fcccfa108f5ba99aac8674a7..078fddf6e134b1defd675c4bfd366fca28ea6849`.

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

Write the report, in Italian, to /home/user/exosuits/.superpowers/sdd/2027-01-01-m4e2-la-tuta-che-si-apre/finale/ondata-rerevisione.md (the only file you may write) and reply with the same report. Repository: <scratchpad>/m4e2/cloni/ondata, branch m4e2-ondata. No names of AI models or vendors, no personal data, no third-party names in what you write. Send nothing to external services.
