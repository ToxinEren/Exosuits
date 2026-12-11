# Fascicoli dell'esecuzione della parte 4b-1 "Riparare"

Carte di lavoro del piano `docs/superpowers/plans/2026-12-04-m4b1-riparare.md`, tenute solo per consultazione. Questo ramo non si unisce a `main`.

- `progress.md`: il registro.
  - Le righe `Ruling` sono le decisioni prese durante l'esecuzione, con il motivo e il costo se sbagliate: B1-B11 prima di cominciare (pre-flight), B12-B20 durante e alla fine, più tre senza numero sull'ondata finale.
  - Le righe `minor (deferred)` sono i rilievi minori, smistati dalla revisione finale.
  - Le ore sono UTC. Il lavoro si è fermato il 4 dicembre alle 16:58 per il limite settimanale ed è ripreso il 10 dicembre alle 16:02.
- `contesto-comune.md`: il piano senza le sezioni dei task, come lo leggevano i costruttori.
- `preflight-prompt.md` e `preflight.md`: il controllo dei conflitti del piano prima del Task 1.
- Per ciascuno dei dieci task (il Task 9 "Solo inglese" e il Task 10, le parole del comando di debug in inglese, aggiunti durante l'esecuzione):
  - `task-N-brief.md`: il testo dato al costruttore;
  - `task-N-dispatch.md`: le istruzioni aggiunte da chi coordina;
  - `task-N-report.md`: la relazione, con i giri di correzione in fondo.
- Le revisioni dei task:
  - `task-N-review.md`, oppure `task-N-review-A.md` e `task-N-review-B.md` (Task 1 e 3, due lenti), con i prompt dei revisori dove c'erano (`task-N-reviewer*-prompt.md`);
  - `task-7-fix1.md` (ruling B17 e B18, prima della revisione), `task-7-fix2.md` e `task-7-fix3.md`, `task-8-fix1.md`: i giri di correzione;
  - `task-N-rereview-*.md`, con i loro prompt: le ri-revisioni mirate.
- La revisione finale dell'intero intervallo da `dcbd1f4`, divisa per area fra due revisori in parallelo:
  - `final-review-A-prompt.md` e `final-review-A.md`: il codice;
  - `final-review-B-prompt.md` e `final-review-B.md`: strumenti e documenti;
  - `final-fix-wave.md` e `final-fix-wave-report.md`: l'unica ondata di correzioni (documenti, testi degli script, Javadoc);
  - `final-fix-rereview-prompt.md` e `final-fix-rereview.md`: il suo riesame.
- Gli scatti delle corse nel client vero (`task-6-shots/`, `task-7-shots/`) e i pacchetti `.diff` non sono qui: gli scatti di riferimento sono in `docs/test-in-gioco/m4b-screenshot/`, i pacchetti si rifanno da git.
- I riporti per le parti dopo sono nel design M4, §20; le domande nuove per il proprietario sono la 14, la 15 e la 16 di §9.
- Nei file i percorsi del blocco appunti sono scritti `<scratchpad>`, quelli delle skill `<skills>`.
