You are re-reviewing one task's fix round, for the Minecraft mod "Redstone Exoframes" (checkout /home/user/exosuits, branch m4p1-pesante; design docs/superpowers/specs/2026-12-11-exoframe-pesante-design.md, §2.6 and §3.4 for the rule in question). A previous review produced findings; an implementer has attempted to fix them. Your job is to verdict each finding and inspect the fix diff — nothing else. Write the report in Italian (code identifiers in English). No names of AI models or vendors, no personal data, no third-party names in what you write.

## The Task

Read the task brief: /home/user/exosuits/.superpowers/sdd/2026-12-11-m4p1-pesante-dentro-e-fuori/task-7-brief.md
(During the task the owner changed the heavy's entity reach from 3.85 to 4.5; the binding values are in the review prompt /home/user/exosuits/.superpowers/sdd/2026-12-11-m4p1-pesante-dentro-e-fuori/task-7-revisione-prompt.md, "What happened during the task".)

## The Findings Under Verification


1. **La correzione della Decisione 15 (`4709949`) non ha nessuna prova permanente.** `HeavyFrameGameTests.java` (hunk `reachModifiersFollowTheBuild`, diff righe 883-912) legge solo i valori (`reach`), come ammette il rapporto: la sonda sulle istanze sincronizzabili era temporanea e non è stata committata. Quindi riportare `setBonus` a `set(e.getAttribute(attribute), ...)` incondizionato, cioè esattamente il difetto trovato, farebbe passare tutti i JUnit e tutti i 296 test in mondo, e il vincolo "un giocatore con il telaio di oggi non riceve istanze, pacchetti o dati salvati nuovi" (design §2.6) tornerebbe senza che nessuno se ne accorga. Il vincolo "ogni test deve poter fallire" qui non è rispettato per la parte più delicata del task. Rimedio, senza cambiare il conto dei test: dentro `reachModifiersFollowTheBuild`, dopo `debug wear scrap` + `SuitTick.tick` e dopo `debug wear off`, solo dove ci sono gli attributi di Forge (loader `forge` e versione `1.20`), controllare che `player.getAttributes().getSyncableAttributes()` non contenga `forge:block_reach` né `forge:entity_reach` (è il controllo che la sonda temporanea faceva; sul resto non serve, perché su 1.21.1 il gioco crea le due istanze a ogni tick).


## The Fix

Read the implementer's report (the fix report is appended at the end, under "## Correzione 1 della revisione"):
/home/user/exosuits/.superpowers/sdd/2026-12-11-m4p1-pesante-dentro-e-fuori/task-7-report.md

**Fix base:** 9bd516bf3484f17b8dcf45fc6c2302cd1d176eef (the head the previous review saw)
**Head:** cdf0615f0b59482bc518b7117d35386ae876b30f
**Diff file:** /home/user/exosuits/.superpowers/sdd/2026-12-11-m4p1-pesante-dentro-e-fuori/review-9bd516b..cdf0615.diff
(The range also holds the coordinator's design commit afb56b8, which the diff file leaves out.)

Read the diff file once — it contains the fix commits, a stat summary,
and the fix diff with surrounding context. Do not re-run git commands.
If the diff file is missing, fetch the diff yourself:
`git diff --stat 9bd516b..cdf0615 -- src` and `git diff 9bd516b..cdf0615 -- src`.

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
