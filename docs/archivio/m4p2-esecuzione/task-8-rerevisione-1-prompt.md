You are re-reviewing one task's fix round. A previous review produced
findings; an implementer has attempted to fix them. Your job is to
verdict each finding and inspect the fix diff — nothing else.

## The Task

Read the task brief: /home/user/exosuits/.superpowers/sdd/2026-12-24-m4p2-fabbricarlo-e-la-stazione/task-8-brief.md

## The Findings Under Verification

1. **Important — Se i trascinamenti non girano l'anteprima, la sequenza dà `OK`** (plan-mandated: la tabella dei tre controlli non ha un controllo di rotazione). `tools/client/m4p2_shots.sh:250-252` (i tre `@trascina`), `:326-344` (`anteprima`), `:346-366` (`bordi`). `anteprima` chiede a 21, 90 e 180 gradi solo `magenta >= PREVIEW_MIN` e lo stesso numero nella schermata, il riquadro solo a 0; `bordi` chiede solo che non si tocchino le strisce; `scelta` usa solo `anteprima-0`. Prova fatta: copia degli scatti buoni con `anteprima-0` al posto di `anteprima-21`, `-90` e `-180`, `M4P2_SOLO_CONTROLLI=1` → sei `ok` e `OK 1.21.1-neoforge`, uscita 0, con `magenta=15916` e `146x216+615+77` a tutti e quattro. Un trascinamento ignorato (regressione della vista del pesante, passo che non arriva) lascia non guardati il lato più largo e il fianco, cioè quello che `bordi` dice di rifiutare ("una parte grigia che girando tocca il bordo"), senza che nulla lo dica: la rotazione è l'unico passo senza una condizione che fermi o bocci. Come correggere: in `anteprima` (o in `bordi`) volere che ogni angolo differisca nel ritaglio da quello prima di almeno una soglia misurata, come `rotazione` di `m4a_shots.sh`, o almeno il riquadro a 90 gradi molto più stretto di quello a 0 (misurati 75 contro 146); poi il rosso con `anteprima-0` al posto di `anteprima-90`, e la riga nella testata e nella tabella del README.

   Ruling di chi coordina: accolto. Il piano non lo chiedeva, il design sì (§6.2: un controllo deve poter fallire per lo scatto sbagliato ma plausibile). La forma: dentro `anteprima`, ogni angolo contro quello prima, nel ritaglio, almeno una soglia misurata; il nome e il numero dei controlli restano quelli (sei).

## The Fix

Read the implementer's report (fix reports are appended at the end):
/home/user/exosuits/.superpowers/sdd/2026-12-24-m4p2-fabbricarlo-e-la-stazione/task-8-report.md

**Fix base:** 9d6eaf757ab15632467a78b8df05bac26a1a81f9 (the head the previous review saw)
**Head:** be96dd861fd07d20a4644fbc1f6c0d8bd1a905fe
**Diff file:** /home/user/exosuits/.superpowers/sdd/2026-12-24-m4p2-fabbricarlo-e-la-stazione/review-9d6eaf7..be96dd8.diff

Read the diff file once — it contains the fix commits, a stat summary,
and the fix diff with surrounding context. Do not re-run git commands.
If the diff file is missing, fetch the diff yourself:
`git diff --stat 9d6eaf757ab15632467a78b8df05bac26a1a81f9..be96dd861fd07d20a4644fbc1f6c0d8bd1a905fe` and
`git diff 9d6eaf757ab15632467a78b8df05bac26a1a81f9..be96dd861fd07d20a4644fbc1f6c0d8bd1a905fe`.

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

Write the report to /home/user/exosuits/.superpowers/sdd/2026-12-24-m4p2-fabbricarlo-e-la-stazione/task-8-rerevisione-1.md (the only file you may write) and reply with the same report. Repository: /home/user/exosuits, branch m4p2-banco. Send nothing to external services.
