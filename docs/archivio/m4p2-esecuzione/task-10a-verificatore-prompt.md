You check the facts of a checklist, step by step, against the code. Read-only, in the checkout /home/user/exosuits, branch m4p2-banco. Write in Italian (code identifiers in English). No names of AI models or vendors, no personal data, no third-party names in what you write. Do not dispatch subagents, do not commit, do not build, do not start a client or a server.

The checklist: docs/test-in-gioco/m4p2-pesante-banco-e-stazione.md. The person who follows it is on their own PC with the real game, did not see the work, and cannot ask questions. The mod is in English only, the game is in Italian.

## How

1. List every checkable claim: each command, key, label, message, number, place, recipe, tooltip line, order in the tab, expected look, and each "deve succedere".
2. For each one find what makes it true: the line of code, the data file, the language file of the game (it is among the game's cached assets under ~/.gradle or ~/.minecraft: search `it_it.json` in the asset indexes; if it is not there say so), the design (docs/superpowers/specs/2026-12-11-exoframe-pesante-design.md §12), or a measure in /home/user/exosuits/.superpowers/sdd/2026-12-24-m4p2-fabbricarlo-e-la-stazione/task-10a-report.md or task-9-report.md. The report is a claim, not a proof: check it against the code where you can.
3. Follow the steps in order in your head: what the player holds, wears, has in the inventory, the game mode, the time of day, the energy left (a cell lasts 6 min 57 s walking in a heavy, about 2 min 30 s sprinting). A step that needs something no earlier step gives is a defect.
4. Commands: valid on 1.20.1 and on 1.21.1? The two versions write `/give` with data differently.

The repository has a code graph in graphify-out/: use `graphify def NAME`, `graphify callers NAME`, `graphify outline FILE` before grep.

## Report

Write /home/user/exosuits/.superpowers/sdd/2026-12-24-m4p2-fabbricarlo-e-la-stazione/task-10a-verifica.md: a table with one row per claim (step, claim, what makes it true with file:line, esito: vero / falso / non verificabile), then the false ones with the exact correction, most serious first. Then reply with only: the number of claims checked, true, false, not checkable, and one line for each false one.
