# Memoria dell'assistente

Regola del proprietario (3/12): la compattazione del contesto fa perdere i dettagli, quindi l'assistente tiene in questi file MD le regole, le conoscenze acquisite e lo stato del lavoro.

## Quando leggerla, quando scriverla

- **Dopo ogni compattazione** o a ogni ripresa del lavoro, prima di agire: questo file, poi `regole.md`. `come-si-fa.md` e `trappole.md` quando servono.
- **Scrivere subito**, non alla fine: dopo ogni decisione o risposta del proprietario, ogni ruling, ogni trappola trovata, ogni fine task o parte. La compattazione arriva senza preavviso.
- **Solo ciò che non sta altrove.** Design, piani, README degli strumenti e registri hanno già il loro posto: qui si rimanda a loro.
- **Le regole hanno la data**; vale la più recente, quelle superate stanno in fondo a `regole.md`.
- **Commit** solo di questi file, con i percorsi espliciti (`git commit -F - -- docs/memoria/<file>`), poi il push. Prima del commit il controllo dei nomi di `regole.md` ("Cosa non scrivere") non deve trovare niente.

## Dove siamo (3/12, 23:00 UTC)

- Ramo `m4-stazione`, testa `ca0cdf3`, sul server. `main` è a `3133512`.
- **Parte in corso: M4, 4d "il resto"**, lo strato luminoso della tuta (cella, spie e vetro della visiera accesi al buio).
  - Piano: `docs/superpowers/plans/2026-12-03-m4d-luci-della-tuta.md`.
  - Design: `docs/superpowers/specs/2026-11-19-m4-stazione-design.md`, §16 (decisioni dello strato) e §17 (riporti).
  - Registro: `.superpowers/sdd/2026-12-03-m4d-luci-della-tuta/progress.md` (ignorato da git, nella cartella ci sono anche incarichi, rapporti e pacchetti di revisione).
- **Task 1** (misure `luci`/`chiari`, sequenza `tools/client/m4d_shots.sh`): commit `a4021d4` e `04b88de`. Revisione a due lenti con le verifiche: un solo problema da correggere (B1). Giro di correzione 1 in `ca0cdf3`: `prima` guarda tutto lo schermo fuori dall'HUD della tuta. Ri-revisione in corso.
- **Poi**:
  1. riga del giro e riga di chiusura del Task 1 nel registro;
  2. BASE = HEAD e il Task 2 (lo strato `GlowLayer` in `SuitRendererImpl`, `GlowMaskTest`, soglie misurate, scatti di riferimento), con l'incarico già pronto in `task-2-dispatch.md` nella cartella del registro;
  3. Task 3 (le sei sequenze di prima, il server dedicato, la checklist PC `docs/test-in-gioco/m4d-grafica.md`);
  4. la revisione finale di tutto il ramo, l'avanti veloce di `main`, l'archivio dei fascicoli.
- **Dopo la 4d**:
  - lo spike della 4e;
  - l'exoframe pesante del proprietario (sagoma tenuta, nucleo di redstone acceso, vedi `regole.md`);
  - la 4b aspetta risposte del proprietario (numeri e ricette, vignetta, rinforzato, messaggi della stazione);
  - si aspetta l'esito delle checklist PC della 3c-1 e seguenti.
- **Limite settimanale**: 0,30 alle 22:45 UTC del 3/12, azzeramento il 10/12 alle 16:00 UTC. Ci si ferma all'80% (`regole.md`).

## I file

- `regole.md`: le regole e le scelte del proprietario, con la data, e le regole di lavoro che ne vengono.
- `come-si-fa.md`: le procedure (sonda del limite, flusso di una parte, revisioni, git, client vero, controlli).
- `trappole.md`: gli errori già fatti o visti, con il rimedio.

## Se il contenitore è nuovo

Il repo si clona da capo e la cartella `.superpowers/` non c'è più.

- Lo stato si ricostruisce da `git log` dei rami e dal ramo `archivio/m3c-fascicoli`, che ha i registri delle parti chiuse in `docs/archivio/<parte>-esecuzione/`.
- Il registro della parte in corso va ricreato dai commit: le righe "Task N: complete" si deducono dai messaggi.
