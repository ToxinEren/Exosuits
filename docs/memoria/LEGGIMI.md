# Memoria dell'assistente

Regola del proprietario (3/12): la compattazione del contesto fa perdere i dettagli, quindi l'assistente tiene in questi file MD le regole, le conoscenze acquisite e lo stato del lavoro.

## Quando leggerla, quando scriverla

- **Dopo ogni compattazione** o a ogni ripresa del lavoro, prima di agire: questo file, poi `regole.md` (dove stanno anche le regole di sicurezza: limite, ore da `date -u`). `come-si-fa.md`, `trappole.md` e `mappa.md` quando servono.
- **Scrivere subito**, non alla fine: dopo ogni decisione o risposta del proprietario, ogni ruling, ogni trappola trovata, ogni fine task o parte. La compattazione arriva senza preavviso.
- **Solo ciò che non sta altrove.** Design, piani, README degli strumenti e registri hanno già il loro posto: qui si rimanda a loro.
- **Le regole hanno la data**; vale la più recente, quelle superate stanno in fondo a `regole.md`.
- **Commit** solo di questi file, con i percorsi espliciti (`git commit -F - -- docs/memoria/<file>`), poi il push. Prima del commit il controllo dei nomi di `regole.md` ("Cosa non scrivere") non deve trovare niente.

## Dove siamo (4/12, 05:47 UTC)

- Ramo `m4-stazione`, sul server. `main` è a `3133512`.
- **Parte in corso: M4, "4d luci"** (la terza unità della 4d, dopo "4d stazione" e "4d grafica"), lo strato luminoso della tuta (cella, spie e vetro della visiera accesi al buio).
- **Ultracode spento** dal riavvio delle 00:12 UTC del 4/12: revisioni e lavori con agenti singoli, i prompt in un file (`come-si-fa.md`).
  - Piano: `docs/superpowers/plans/2026-12-03-m4d-luci-della-tuta.md`.
  - Design: `docs/superpowers/specs/2026-11-19-m4-stazione-design.md`, §16 (decisioni dello strato) e §17 (riporti).
  - Registro: `.superpowers/sdd/2026-12-03-m4d-luci-della-tuta/progress.md`. È ignorato da git; nella cartella ci sono anche incarichi, rapporti e pacchetti di revisione. Fa fede il registro: l'id dell'implementatore in corso è lì.
- **Task 1** (misure `luci`/`chiari`, sequenza `tools/client/m4d_shots.sh`): chiuso. BASE `093c6cd`; commit `a4021d4`, `04b88de` e `ca0cdf3`; revisione pulita dopo un giro di correzione.
- **Task 2** (lo strato `GlowLayer`, `GlowMaskTest`, soglie, scatti di riferimento): chiuso. BASE `da5148d`; commit `36625d2` e `f3edbd2`; revisione pulita dopo un giro (una frase di `docs/compat.md`).
- **Task 3** (le sei sequenze di prima con lo strato, l'anteprima uguale al pixel, il server dedicato, la checklist PC `docs/test-in-gioco/m4d-grafica.md`): chiuso. BASE `f3edbd2`; commit `2dc8d54`, `2e310af`, `f31eb9d`, `ef5b001` e `70f7104`; revisione pulita dopo tre giri di correzione (le viste dei passi 8, 10 e 11 provate nel client vero; tutte le righe ERROR e WARN del log, perché sul PC il log di Fabric non ha il nome del logger).
- **Revisione finale** di tutto il ramo (05:10-05:43 UTC, rapporto `final-review.md`): "With fixes". Lo strato è giusto in ogni disegno; da sistemare gli indici del progetto (`README.md`, `tools/README.md`), una riga della checklist sulla Luminescenza, cinque Minor da correggere prima dell'unione e nove righe della checklist (ruling P25). Gli altri Minor vanno nel design, §18, scritto da chi coordina (bozza nel blocco appunti, `design-18.md`), da committare dopo l'ondata e da far guardare alla ri-revisione.
- **Ondata di correzioni** dalle 05:44 UTC: un agente nuovo, istruzioni `final-fix-brief.md`, FIX_BASE `a59f764`, rapporto `final-fix-report.md`; prima una corsa usa-e-getta del client vero (la Luminescenza, il solo ramo dello strato mai provato).
- **Poi**:
  1. Il §18 del design, poi la ri-revisione mirata dell'ondata e del §18.
  2. La verifica di chi coordina sull'HEAD esatto, la CI verde, poi l'avanti veloce di `main` e l'archivio dei fascicoli (`come-si-fa.md`, "Fine di una parte").
- **Dopo la 4d luci** (l'ordine si decide a fine parte; non è una sequenza):
  - la 4e, le animazioni (design M4 §6): prima uno spike da buttare, fuori dal "fatta quando" della M4;
  - l'exoframe pesante del proprietario (sagoma tenuta, nucleo di redstone acceso, vedi `regole.md`): viene dopo la M4, quindi dopo la 4b;
  - la 4b, che ha i valori "intanto" del design M4 §9; le risposte ancora aperte del proprietario (numeri e ricette, vignetta, rinforzato, messaggi della stazione) sono in `mappa.md`;
  - gli esiti delle checklist PC: da M1 non ne è arrivato nessuno (`mappa.md`).
- **Limite settimanale**: 0,50 alle 05:44 UTC del 4/12, azzeramento il 10/12 alle 16:00 UTC. Ci si ferma all'80% (`regole.md`).

## I file

- `regole.md`: le regole e le scelte del proprietario, con la data, e le regole di lavoro che ne vengono.
- `come-si-fa.md`: le procedure (sonda del limite, flusso di una parte, esecuzione e revisioni, fine di una parte, git, build e client vero, checklist PC, agenti e workflow).
- `trappole.md`: gli errori già fatti o visti, con il rimedio.
- `mappa.md`: dove stanno le cose (documenti, strumenti, rami, archivio, ciò che sta fuori dal repo), la storia delle parti e che cosa aspetta il proprietario.

## Dopo un riavvio o in un contenitore nuovo

Come distinguerli: se `/home/user/exosuits/.superpowers/sdd/` c'è ed è pieno, è lo stesso contenitore (riavvio); se il repo è un clone fresco su `main`, è un contenitore nuovo.

### Dopo un riavvio (stesso contenitore)

- Resta il disco: il checkout con i suoi rami, `.superpowers/sdd/` (registro, incarichi, rapporti), il blocco appunti, le cache di Gradle e Loom, il promemoria fuori dal repo in `/home/user`.
- Muoiono agenti, workflow, comandi in background e il demone Gradle. Non riprendono da soli.
- Che fare:
  1. Leggere questa cartella e il registro della parte in corso: dice chi era al lavoro e su che cosa.
  2. Confrontare `git log` del ramo con `git ls-remote origin <ramo>`: un commit fatto ma non pushato si controlla e si pusha.
  3. Gli agenti fermati: prima si prova a riprenderli con SendMessage al loro id (riprendono dalla loro trascrizione; da verificare dopo un riavvio). Se non rispondono, uno nuovo con lo stesso prompt, che sta nella cartella del registro, chiedendo di scrivere presto il suo file.
     - I file a metà di un implementatore fermato: `git status` e `git diff`, li si guarda e li si lascia al nuovo implementatore dicendoglielo, oppure `git stash` se non servono. Mai committarli da chi coordina.
  4. I risultati già pronti di un workflow interrotto si recuperano dal suo `journal.jsonl` (`trappole.md`).
- Un riavvio della macchina durante una pausa (pochi minuti di uptime) è lo stesso caso, non un contenitore nuovo.

### In un contenitore nuovo (repo clonato da capo)

- Si perdono:
  - `.superpowers/` (registro, incarichi, rapporti e pacchetti di revisione della parte in corso);
  - il blocco appunti: note di direzione, carte di M1-3b, script di verifica, immagini di riferimento, lo zip dell'exoframe pesante (`mappa.md`, "Fuori dal repo");
  - gli script e i diari dei workflow, i caricamenti della sessione, le cache di Gradle e Loom;
  - il promemoria fuori dal repo, con la legenda dei nomi neutri.
- Restano: il repo e i rami sul server, il ramo `archivio/m3c-fascicoli` (fascicoli dalla 3c in poi), la chat sonda (`come-si-fa.md`).
- **Il clone parte da `main`**, ma questa cartella e il piano in corso stanno sul ramo della parte finché non arriva l'avanti veloce (oggi `m4-stazione`).
  - `git ls-remote origin` mostra i rami; si prende quello più avanti di `main`: `git fetch -q origin <ramo>:refs/remotes/origin/<ramo>`, poi `git checkout -b <ramo> origin/<ramo>`. Funziona anche senza la refspec di fetch.
- Il promemoria va riscritto (il file di istruzioni che l'ambiente carica da solo da `/home/user`, `mappa.md`): leggere questa cartella dopo ogni compattazione, sul ramo della parte in corso (nominarlo), e la legenda. Senza legenda: il nome del modello grande è nella frase del proprietario del 17/11, che il riassunto della conversazione riporta alla lettera.
- Lo zip dell'exoframe pesante va chiesto di nuovo al proprietario.
- Finché la parte in corso non arriva su `main`, la memoria sta solo sul suo ramo: la strada per trovarla è il riassunto della conversazione, che resta anche in un contenitore nuovo, e `git ls-remote origin`.

### Ricostruire il registro della parte in corso

1. Si lavora sul ramo della parte (sopra). `origin/main` si allinea con `git fetch -q origin main:refs/remotes/origin/main`.
2. La parte in corso: `git log --format='%h %ad %s' --date=iso origin/main..HEAD` e il piano più recente in `docs/superpowers/plans/` del ramo. "Dove siamo" dice a che task si era.
3. La cartella: `sdd-workspace <piano>` (`come-si-fa.md`). `progress.md` lo scrive chi coordina: la prima riga `# SDD ledger — plan: <piano>`, la seconda il rimando a questa memoria.
4. Dai messaggi dei commit si separano quelli dei task da quelli di chi coordina (`docs:` su piano, design e memoria).
   - Una riga `Task N: complete (commits <base7>..<head7>, review clean)` solo per i task che "Dove siamo" dà chiusi.
   - Un task consegnato ma senza revisione chiusa si rifà dalla revisione.
   - Un task partito e non consegnato (i suoi commit non pushati e i suoi file sono persi): si rilancia da capo, con `task-brief`, BASE = la testa del ramo sul server, e l'incarico rifatto dal piano e dai riporti.
   - Le BASE dei task chiusi sono in "Dove siamo": non si ricavano dal genitore del primo commit, che può essere un commit di documenti di chi coordina.
5. `contesto-comune.md` si rigenera dal piano (il piano senza le sezioni dei task).
6. I ruling e i Minor rimandati della parte in corso sono persi. Ne restano la sostanza nel design (per la M4 §16 e §17) e le correzioni del piano. Lo si scrive nel registro; la revisione finale ritrova i Minor.
7. Le parti chiuse: `git ls-tree -r --name-only origin/archivio/m3c-fascicoli -- docs/archivio` e `git show origin/archivio/m3c-fascicoli:docs/archivio/<parte>-esecuzione/progress.md`.
