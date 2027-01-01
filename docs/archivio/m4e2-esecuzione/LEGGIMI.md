# Fascicoli dell'esecuzione della parte 4e-2 "La tuta che si apre"

Carte di lavoro del piano `docs/superpowers/plans/2027-01-01-m4e2-la-tuta-che-si-apre.md`, tenute solo per consultazione. Questo ramo non si unisce a `main`. La parte è arrivata su `main` il 1° gennaio 2027 (`50b983d`).

- `progress.md`: il registro dell'esecuzione, in ordine, con le ore in UTC. Le righe `Ruling` (P1-P6) sono le decisioni prese durante l'esecuzione, con il motivo e il costo se sbagliate; le righe "minor (deferred)" ciò che è rimasto per dopo.
- `verifica-piano-incarico.md` e i suoi esiti: la lettura del piano da parte di chi non lo aveva scritto, prima di cominciare.
- Per ciascun task (1, 2, 4, 3, 6, 5, 9, 8, nell'ordine in cui sono stati consegnati):
  - `task-N-brief.md`: il testo del piano; `task-N-contesto.md` e `task-N-incarico.md`: le aggiunte e le decisioni di chi coordina;
  - `task-N-report.md`: la relazione, con i giri di correzione in fondo;
  - `task-N-revisione-prompt.md` e `task-N-revisione.md`, con le ri-revisioni mirate.
- `finale/`: l'ultima revisione, in due (codice e strumenti), i ruling e i minori dati ai revisori, e l'ondata unica di correzioni con la sua ri-revisione.
- Il Task 6 è una prova che si butta: un giocatore finto nel mondo del client vero, per vedere che cosa vede chi guarda. La patch e gli strumenti sono in `docs/archivio/strumenti-di-lavoro/`, su questo ramo.
- Il Task 7 (le sequenze nel client vero, i server dedicati e gli scatti di riferimento) l'ha fatto chi coordina con `corse.sh`: gli esiti sono in `progress.md`, i numeri in `task-8-numeri-finali.md`.
- Le prove (cartelle `task-N-prove/`, filmati, scatti e log) e i pacchetti `.diff` non sono qui: gli scatti di riferimento sono in `docs/test-in-gioco/`, i pacchetti si rifanno da git, i filmati con `tools/client/m4e_shots.sh`. La ricognizione è in `docs/superpowers/specs/ricognizioni/2026-12-25-m4e/`, le anteprime in `docs/superpowers/specs/anteprime/2026-12-25-m4e/`.
- Nei file i percorsi del blocco appunti sono scritti `<scratchpad>` e gli identificativi delle sessioni `<sessione>`; il metodo del gioco `stop…UsingItem` ha i puntini perché il suo nome contiene per caso una parola che il controllo dei nomi rifiuta.
