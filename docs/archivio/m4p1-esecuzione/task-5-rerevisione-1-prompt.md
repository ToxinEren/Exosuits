You are re-reviewing one task's fix round, for the Minecraft mod "Redstone Exoframes" (checkout /home/user/exosuits, branch m4p1-pesante; design docs/superpowers/specs/2026-12-11-exoframe-pesante-design.md, §4.5 for the rule in question). A previous review produced findings; an implementer has attempted to fix them. Your job is to verdict each finding and inspect the fix diff — nothing else. Write the report in Italian (code identifiers in English). No names of AI models or vendors, no personal data, no third-party names in what you write.

## The Task

Read the task brief: /home/user/exosuits/.superpowers/sdd/2026-12-11-m4p1-pesante-dentro-e-fuori/task-5-brief.md

## The Findings Under Verification


1. **La faccia dietro di `p2` sotto il polso non rientra, e nel client vero fa le strisce che la regola di design
   §4.5 esiste per evitare.**
   - Dove: `tools/art/heavy_placeholder.py:240-245` (zona fino al polso di `arm()`) e `:124-128`; nella geometria i
     cubi di `pieceRightArm_s<k>_p2` che finiscono a z 2 sotto y 14 (fra gli altri `[-6,12.75,1.25]->[-5.75,13.75,2]`,
     `[-6,13.75,-2.25]->[-5.75,14,2]`, `[-6.5,12.75,1.25]->[-6,13.25,2]`, `[-6.5,13.25,1.25]->[-6,13.75,2]`,
     `[-6.5,13.75,1.75]->[-6,14,2]`; a sinistra lo specchio); il test che la fissa, `HeavyPlaceholderGeometryTest.java:584-589`.
   - Che cosa: per x -6,25..-5,75 e y 12,75..14 la faccia di `p2` e quella di `frameRightLeg` stanno sullo stesso
     piano z 2 con la stessa normale. Prova nel client vero, 1.21.1-neoforge, `cella-giorno.png` e `cella-buio.png`
     (il pesante piazzato, a riposo, da dietro): alla mano destra, colonne 563-566, righe 305-319, le righe alternano il
     grigio del telaio della gamba (`#505050`) e il grigio scuro di `p2` (`#26292C`) (scure le righe 307, 312,
     316-318, grigie le altre): il pettine di due facce che si contendono la profondita', uguale nei due scatti (stessa
     telecamera). Subito sopra (righe 298-301, y 14..14,25, dove `p2` e' rientrato a z 1,95) il bordo e' netto, e
     alle righe 296-297 comincia il marrone di `p1` (y da 14,25): la posizione combacia con la sola zona non rientrata.
     Su 1.20.1-forge lo stesso punto ha un bordo netto (la profondita' decide uguale su ogni riga), a sinistra anche
     su 1.21.1-neoforge; nello scatto di riferimento del cancello
     (`docs/test-in-gioco/m4p1-screenshot/1.21.1-neoforge-cella-buio.png`) lo stesso riquadro e' uniforme: e' nuovo.
     Per rifarlo: `convert <cartella>/cella-giorno.png -crop 30x36+548+292 +repage -filter point -resize 1600% z.png`.
     Il "nessuna striscia nuova" del rapporto non vale per questa vista: le viste guardate per l'avambraccio sono
     `piazzato-pesante`, `torso` e `indossato-pesante`, non la mano da dietro a riposo.
   - Perche' conta: e' il difetto che la regola previene, in uno scatto che la sequenza fa gia', e a riposo stanno il
     telaio piazzato e l'anteprima della stazione; l'incarico chiedeva di rientrare le facce di `p2` che la regola
     copre e di riportare le altre. Il conflitto con `MIN_THICKNESS` riguarda solo lo spessore dietro il polso: dietro
     il palmo `p2` e' spesso 0,75 (z 1,25..2) e accanto al polso, per x -6..-5,75, e' pieno (z -2,25..2). Lo scalino
     di 0,05 px al polso (problema 4 del rapporto, la riga chiara in `indossato-pesante`) e' un effetto dello stesso
     rientro a meta'.
   - Come: rientrare a z 1,95 anche la zona sotto il polso, tranne le due scatole spesse 0,25 dietro il polso
     (`[-8.5,13.75,1.75]->[-6.5,14,2]` e `[-6.5,13.75,1.75]->[-6,14,2]`), che restano a z 2: la coppia scende a
     0,0625 px² (x -6,25..-6, y 13,75..14) e lo scalino in z al polso resta solo li'; poi allargare `COPLANAR_FOREARM_SPACE`
     / `inPieceForearm` alla nuova forma e riguardare lo scatto. In alternativa, se chi coordina accetta la coppia,
     nominarla in design §4.5 con la ragione, come il tunnel.


Context from the coordinator (decided before this round, not under verification): the implementer was told to fix the finding as its "Come" says, keeping on the plane only what an inset would make thinner than MIN_THICKNESS, and to name what remains in the test; the other coplanar pairs that are not p2 faces stay as they are, and design §4.5 is rewritten by the coordinator after this round. The previous review's three Minor findings are recorded for later and are not part of this round.

## The Fix

Read the implementer's report (fix reports are appended at the end, under "## Correzione 1"):
/home/user/exosuits/.superpowers/sdd/2026-12-11-m4p1-pesante-dentro-e-fuori/task-5-report.md
The fix's evidence (coplanar scripts and outputs, before/after crops of the real-client shots) is in /home/user/exosuits/.superpowers/sdd/2026-12-11-m4p1-pesante-dentro-e-fuori/task-5-prove/; you can open the PNG files with Read.

**Fix base:** e1c7a9e38d6cee0846c26a179cb1fe0c3c335b08 (the head the previous review saw)
**Head:** ae968264b4f24df4b9dc5cf7cb5213a04d67b0dd
**Diff file:** /home/user/exosuits/.superpowers/sdd/2026-12-11-m4p1-pesante-dentro-e-fuori/review-e1c7a9e..ae96826.diff

Read the diff file once — it contains the fix commits, a stat summary,
and the fix diff with surrounding context. Do not re-run git commands.
If the diff file is missing, fetch the diff yourself:
`git diff --stat e1c7a9e38d6cee0846c26a179cb1fe0c3c335b08..ae968264b4f24df4b9dc5cf7cb5213a04d67b0dd` and
`git diff e1c7a9e38d6cee0846c26a179cb1fe0c3c335b08..ae968264b4f24df4b9dc5cf7cb5213a04d67b0dd`.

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
