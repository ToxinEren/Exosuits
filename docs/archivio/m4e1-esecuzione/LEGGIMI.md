# Fascicoli dell'esecuzione della parte 4e-1 "Il primo istante"

Carte di lavoro del piano `docs/superpowers/plans/2026-12-25-m4e1-primo-istante.md`, tenute solo per consultazione. Questo ramo non si unisce a `main`. La parte è arrivata su `main` il 1° gennaio 2027 (`83ef076`).

- `progress.md`: il registro dell'esecuzione, in ordine, con le ore in UTC. Le righe `Ruling` (P1-P10) sono le decisioni prese durante l'esecuzione, con il motivo e il costo se sbagliate; le righe "minor (deferred)" ciò che è rimasto per dopo.
- Per ciascun task (9, 1, 6, 2, 5, 3, 4, 8, nell'ordine in cui sono stati fatti):
  - `task-N-brief.md`: il testo del piano; `task-N-contesto.md` e `task-N-incarico.md`: le aggiunte e le decisioni di chi coordina;
  - `task-N-report.md`: la relazione, con i giri di correzione in fondo;
  - `task-N-revisione-prompt.md` e `task-N-revisione.md`, con le ri-revisioni mirate.
- `finale/`: l'ultima revisione, in due (codice e strumenti), i ruling e i minori dati ai revisori, e l'ondata unica di correzioni (`ondata-incarico.md`, `ondata-report.md`) con la sua ri-revisione.
- Il Task 7 (sette sequenze nel client vero e il server dedicato, sulle quattro varianti, e gli scatti di riferimento) l'ha fatto chi coordina con `corse-4e1.sh`: gli esiti sono in `progress.md`.
- Le prove (cartelle `task-N-prove/`, filmati, scatti e log) e i pacchetti `.diff` non sono qui: gli scatti di riferimento sono in `docs/test-in-gioco/`, i pacchetti si rifanno da git, i filmati con `tools/client/m4e_shots.sh`. La ricognizione è in `docs/superpowers/specs/ricognizioni/2026-12-25-m4e/`, le anteprime in `docs/superpowers/specs/anteprime/2026-12-25-m4e/`.
- Nei file i percorsi del blocco appunti sono scritti `<scratchpad>` e gli identificativi delle sessioni `<sessione>`; il metodo del gioco `stop…UsingItem` ha i puntini perché il suo nome contiene per caso una parola che il controllo dei nomi rifiuta.
