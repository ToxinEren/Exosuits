# Memoria dell'assistente

Regola del proprietario (3/12): la compattazione del contesto fa perdere i dettagli, quindi l'assistente tiene in questi file MD le regole, le conoscenze acquisite e lo stato del lavoro.

## Quando leggerla, quando scriverla

- **Dopo ogni compattazione** o a ogni ripresa del lavoro, prima di agire: questo file, poi `regole.md`. `come-si-fa.md` e `trappole.md` quando servono.
- **Scrivere subito**, non alla fine: dopo ogni decisione o risposta del proprietario, ogni ruling, ogni trappola trovata, ogni fine task o parte. La compattazione arriva senza preavviso.
- **Solo ciò che non sta altrove.** Design, piani, README degli strumenti e registri hanno già il loro posto: qui si rimanda a loro.
- **Le regole hanno la data**; vale la più recente, quelle superate stanno in fondo a `regole.md`.
- **Commit** solo di questi file, con i percorsi espliciti (`git commit -F - -- docs/memoria/<file>`), poi il push. Prima del commit il controllo dei nomi di `regole.md` ("Cosa non scrivere") non deve trovare niente.

## Dove siamo (4/12, 00:10 UTC)

- Ramo `m4-stazione`, sul server. `main` è a `3133512`.
- **Parte in corso: M4, 4d "il resto"**, lo strato luminoso della tuta (cella, spie e vetro della visiera accesi al buio).
  - Piano: `docs/superpowers/plans/2026-12-03-m4d-luci-della-tuta.md`.
  - Design: `docs/superpowers/specs/2026-11-19-m4-stazione-design.md`, §16 (decisioni dello strato) e §17 (riporti).
  - Registro: `.superpowers/sdd/2026-12-03-m4d-luci-della-tuta/progress.md`. È ignorato da git; nella cartella ci sono anche incarichi, rapporti e pacchetti di revisione. Fa fede il registro: l'id dell'implementatore in corso è lì.
- **Task 1** (misure `luci`/`chiari`, sequenza `tools/client/m4d_shots.sh`): chiuso. Commit `a4021d4`, `04b88de` e `ca0cdf3`; revisione pulita dopo un giro di correzione.
- **Task 2** (lo strato `GlowLayer` in `SuitRendererImpl`, `GlowMaskTest`, soglie misurate, scatti di riferimento): consegnato in `36625d2`.
  - Nove controlli ok sulle quattro varianti.
  - Tre osservazioni: notte 2745/2756, sotto i 2771 della scatola; telaio nudo 446-451; uno strato GeckoLib di un'altra mod aggiunto dopo il nostro fallirebbe.
  - Revisione in corso: workflow `wf_0de11477-84e`, pacchetto `review-da5148d..36625d2-task2.diff` nella cartella del registro.
- **Poi**:
  1. Task 3: le sei sequenze di prima, il server dedicato, la checklist PC `docs/test-in-gioco/m4d-grafica.md`.
  2. La revisione finale di tutto il ramo, con i Minor del registro da smistare.
  3. L'avanti veloce di `main` e l'archivio dei fascicoli.
- **Dopo la 4d**:
  - lo spike della 4e;
  - l'exoframe pesante del proprietario (sagoma tenuta, nucleo di redstone acceso, vedi `regole.md`);
  - la 4b, che aspetta risposte del proprietario (numeri e ricette, vignetta, rinforzato, messaggi della stazione);
  - l'esito delle checklist PC della 3c-1 e seguenti, che si aspetta ancora.
- **La memoria stessa**: un workflow (run `wf_3e93b4f4-d30`) la sta completando dai riassunti, dai registri e dall'archivio. Scrive in `<scratchpad>/memoria-bozza/`: indice, regole, procedure, trappole e il nuovo `mappa.md`. Al ritorno:
  1. confrontare la bozza con questi file;
  2. applicare quello che regge;
  3. controllo dei nomi, commit, push.
- **Limite settimanale**: 0,31 alle 23:00 UTC del 3/12, azzeramento il 10/12 alle 16:00 UTC. Ci si ferma all'80% (`regole.md`).

## I file

- `regole.md`: le regole e le scelte del proprietario, con la data, e le regole di lavoro che ne vengono.
- `come-si-fa.md`: le procedure (sonda del limite, flusso di una parte, revisioni, git, client vero, controlli).
- `trappole.md`: gli errori già fatti o visti, con il rimedio.

## Se il contenitore è nuovo

Il repo si clona da capo e la cartella `.superpowers/` non c'è più.

- Lo stato si ricostruisce da `git log` dei rami e dal ramo `archivio/m3c-fascicoli`, che ha i registri delle parti chiuse in `docs/archivio/<parte>-esecuzione/`.
- Il registro della parte in corso va ricreato dai commit: le righe "Task N: complete" si deducono dai messaggi.
