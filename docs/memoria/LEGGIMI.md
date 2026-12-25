# Memoria dell'assistente

Regola del proprietario (3/12): la compattazione del contesto fa perdere i dettagli, quindi l'assistente tiene in questi file MD le regole, le conoscenze acquisite e lo stato del lavoro.

## Quando leggerla, quando scriverla

- **Dopo ogni compattazione** o a ogni ripresa del lavoro, prima di agire: questo file, poi `regole.md` (dove stanno anche le regole di sicurezza: limite, ore da `date -u`). `come-si-fa.md`, `trappole.md` e `mappa.md` quando servono.
- **Scrivere subito**, non alla fine: dopo ogni decisione o risposta del proprietario, ogni ruling, ogni trappola trovata, ogni fine task o parte. La compattazione arriva senza preavviso.
- **Solo ciò che non sta altrove.** Design, piani, README degli strumenti e registri hanno già il loro posto: qui si rimanda a loro.
- **Le regole hanno la data**; vale la più recente, quelle superate stanno in fondo a `regole.md`.
- **Commit** solo di questi file, con i percorsi espliciti (`git commit -F - -- docs/memoria/<file>`), poi il push. Prima del commit il controllo dei nomi di `regole.md` ("Cosa non scrivere") non deve trovare niente.

## Dove siamo (25/12, 02:20 UTC)

**La 4p-3 "L'arte del pesante" è in corso**, sul ramo `m4p3-arte`: la memoria sta su questo ramo. L'ultima richiesta del proprietario è del 24/12, 16:17 UTC: "Procedi e lavora fino al 70% di uso". Si va avanti, senza aspettare, fino a circa 0,70 del contatore dei sette giorni.

- **Il piano**: `docs/superpowers/plans/2026-12-24-m4p3-l-arte-del-pesante.md` (quattordici task: il 14 aggiunto il 24/12 per i secchi). Il design: pesante §14, e §4, §6.3 dove §14 tace. La ricognizione: `docs/superpowers/specs/ricognizioni/2026-12-24-m4p3/`. Le anteprime, con le risposte del proprietario: `docs/superpowers/specs/anteprime/2026-12-24-m4p3/`.
- **Il registro**: `.superpowers/sdd/2026-12-24-m4p3-l-arte-del-pesante/progress.md` (fuori da git), i ruling in `final-review-rulings.md`, gli script di lavoro in `modelli/`; i ruling della preparazione (M4p3-…) in `.superpowers/sdd/m4p3-preparazione/registro.md`.
- **La grafica del pesante è approvata in tutti e quattro gli stati** ("Rotto A", 24/12, 20:11 UTC: `regole.md`): la sua unione a `main` aspetta solo le prove. La protezione resta per 3 ("lascia tripla la protezione", 24/12, 23:39 UTC: `regole.md`). Anche i secchi su Fabric 1.20.1 hanno la risposta: sì, lontani come gli altri clic (24/12, 23:41 UTC); è il Task 14 (design §14.15, con dentro anche il pennello, che ha lo stesso difetto), prima della lente `misure` e delle corse finali. Nessuna domanda aperta che fermi il lavoro.
- **Il ramo**: `m4p3-arte`, nato da `main` il 24/12 alle 20:40 UTC. Chi implementa lavora in un clone suo del blocco appunti (`<scratchpad>/m4p3/`), chi coordina porta qui i commit con un cherry-pick firmato: `esecuzione` (task 1 e 2, chiusi; il ramo `m4p3-generatore` sul server non serve più), `riferimento` (task 6, chiuso), `colori` (task 3, chiuso), `arte` (task 5, chiuso), `telecamera` (task 9, chiuso), `controlli-t4` (task 4, chiuso), `accovacciato` (task 10, prima metà, chiusa), `fila` (task 11, prima metà, chiusa), `nel-gioco` (task 7, chiuso), `misure` (task 8, chiuso), `fila-vera` (task 11, seconda metà, chiuso), `accovacciato-b` (task 10, seconda metà, chiusa), `secchi-clone` (task 14), `carte` (task 13), `corregge-generatore` (correzioni dell'ultima revisione, prima metà); `lettura-seconda` e `lettura-terza` sono cloni fermi per chi rilegge, `finali-clone` per le corse finali.
- **Stato dei task** (25/12, 02:20 UTC): chiusi, con revisione pulita, l'1 (`6bfd999`, il controllo dei nomi), il 2 (`48b9ce2`, `6403fc4`: il generatore ripulito), il 3 (`cce554a`..`5c092f6`: cella accesa, ombra uguale su ogni processore, occhi rossi, rotto più chiaro, nomi inglesi; `heavy.py` dà le impronte della grafica approvata e `check_art.sh` le vuole; la CI, su un'altra macchina, dà le stesse), il 4 (`fcf3c37`, `23df0cd`, `c1d6005`: `heavy_design/checks.py`, i controlli della forma e della pittura, e undici prove negative), il 5 (`a06f013`: le correzioni rimandate agli script), il 6 (`9c353ec`, `6f0afc7`: `suit_reference.py` e il controllo `oggi`) e il 9 (`48eb908`, la telecamera a 6 blocchi: 505 JUnit; in `m4p1` cadono solo `indossato` e `finestra`, che il Task 8 riscrive). Chiusa anche la prima metà dell'11 (`99f9f99`: `m4p3_shots.sh`, quattro pesanti in fila contro i file; sul segnaposto è `FAIL` con tre `KO` voluti, `retro`, `luci-fronte` e `occhi`). Chiuso il 10: la prima metà (`68ce28a`, il pilota accovacciato, solo Java: 508 JUnit) e la seconda (`8aeb419`, `fd2a079`: la prova nel client, controllo `accovacciato`, con cui `m4p1` arriva a 19 controlli e 33 scatti; visto rosso con i numeri a zero e con il segno cambiato, verde su 1.21.1-neoforge). Chiuso il 7 (`cb09c2c`, la grafica nel gioco: 514 JUnit e 316 test in mondo per variante, tredici prove sulla geometria, `check_art.sh` che rifà i tre file e li confronta con quelli committati; nel client vero su 1.21.1-neoforge il telaio parcheggiato dà 20458 pixel e 0 sbagliati; in `m4p1` cadono i sei controlli previsti, che l'8 rimisura); quattro scatti mandati al proprietario alle 22:32. Chiuso l'8 (`222f9ac`, le soglie delle due sequenze misurate sulla grafica vera: 18 e 6 controlli `ok` su 1.21.1-neoforge). Chiusa la seconda metà dell'11, e con lei l'11 (`b8a28f9`, `52fa9c2`: la fila con la grafica vera, cinque `ok` su 1.21.1-neoforge e su 1.20.1-forge, 15-24 pixel di arrotondamento spiegati uno per uno; `REF_MAX` a 30 nella sola `m4p3_shots.sh`, perché a 35 `fronte` non vedeva più gli occhi di una tuta spenta accesi; `vuota-retro` prima di `vuota-fronte`, per l'orizzonte della 1.20.1: `trappole.md`). Consegnati e sul ramo, in revisione, il 14 (`c27564f`, i secchi, le barche e il pennello: 516 JUnit e 318 test in mondo per variante, la barca posata nel client vero su 1.20.1-fabric e 1.21.1-neoforge) e il 13 (`44cb7fa`..`641537b`, la checklist `docs/test-in-gioco/m4p3-grafica-pesante.md`, il pacchetto dei venti telai, i documenti, il design con la §15; da riprendere con i numeri delle corse finali: `task-13-ripresa.md`). Partite le corse finali del 12 (ruling E21), dal clone `finali-clone`, in `…/corse/finali/`. Dalla rilettura a fondo, prima metà, finita (workflow `wf_46a8bf72-ed3`, giudizio in `onda/esiti-prima-meta.md`: la lente `gioco` non ha trovato difetti; `vista` nessuno nella grafica e una frase falsa nei documenti, corretta con `3f034cb` e `1be3351`; `generatore`: i tre file del gioco sono giusti e si rifanno identici, ma quattro controlli dello strumento restano verdi su un'aggiunta sbagliata, tutti confermati dal secondo lettore), la prima metà dell'ondata di correzioni: l'elenco è `final-fix-brief-generatore.md` nella cartella del registro, tocca solo `tools/art/`, fatta e portata sul ramo (`d7f34e5`, `5556516`, `5c66f9c`: le tre impronte ferme, `check_art.sh` verde), in ri-revisione (ruling E19; la seconda metà dopo le altre lenti: bozza dell'elenco in `final-fix-brief-resto-bozza.md`). La seconda metà della rilettura è cominciata con la lente `misure` (workflow `wf_090c680b-ac9`, 01:22 UTC, ruling E20); `portata` e `requisiti` sono partite alle 02:18 (`wf_090d33d4-7ae`, clone `lettura-terza`). I rapporti delle lenti stanno in `onda/finale-lente-*.md`, scritti da `modelli/lenti.py`. Il posto pesante si prende a turno con `modelli/posto.sh <comando>`. Poi la seconda metà dell'ondata di correzioni, i numeri delle corse finali nei documenti, la rilettura dei documenti (`onda/finale-documenti.js`) e la chiusura.
- **L'ordine** (ruling M4p3-30): un filo per la grafica, task 1-4; uno per strumenti e gioco, task 6, 5, 9, 10 passi 1 e 2, 11 passo 1. Si incontrano al 7 (la grafica nel gioco); poi 8, il resto del 10 e dell'11, la rilettura a fondo, 12, 13. Un solo lavoro pesante alla volta (Gradle, client, server), chiunque lo faccia.
- **Le riletture** del design §14 (`wf_dfbca1e5-ee2`) e del piano (`wf_1a80d8cf-69d`) sono finite; le correzioni stanno nei commit `45e796d`, `42885fa` e `f1b7772`.

**La 4p-2 "Fabbricarlo, e la stazione" è finita e sta su `main`** (`465d185`, 24/12, 20:39 UTC; CI verde alle 20:45, corsa 51663288651, con i jar).

- **Che cosa dà**: il pesante si fabbrica, si piazza anche sulla stazione, che lo mostra intero e ci lavora; protegge, consuma e rallenta per tre, con tre numeri nella config; dentro il pesante niente zoom della velocità; luci spente senza cella o a zero, per i due telai; si rientra a cella vuota e chi arriva da un'altra dimensione non resta nel pavimento. 502 JUnit e 316 test in mondo per variante, 48 sequenze nel client vero, 17 avvii di server dedicato.
- **Le carte**: `docs/archivio/m4p2-esecuzione/` sul ramo `archivio/m3c-fascicoli` (`bc13234`). La cartella del registro è cancellata; una copia sta nel blocco appunti (`registro-4p2-copia`). La checklist per il PC è `docs/test-in-gioco/m4p2-pesante-banco-e-stazione.md`.
- **I rami**: `m4p2-banco` si ferma all'unione; da `main` è nato `m4p3-arte`.

**La 4p-1 "Dentro e fuori dal pesante" è finita e sta su `main`** (`383a0e4`, 22/12 alle 20:05 UTC, con il permesso del 17/12; la prima metà era arrivata a `8594e14` il 18/12).

- **Che cosa dà**: il pesante (0,8 x 4,95 blocchi) che si indossa, si parcheggia, si raccoglie e si ritrova morendo; il pilota nella finestra; l'oggetto nel pugno e il braccio in prima persona (K 1,3); la testa al più 20 gradi in giù; la portata 5,75 sui blocchi e 4,5 sulle entità (le risposte del proprietario del 18/12). La grafica è un segnaposto. 481 JUnit e 296 test in mondo per variante.
- **Le carte**: archiviate in `docs/archivio/m4p1-esecuzione/` sul ramo `archivio/m3c-fascicoli` (`76ba73b`): registro con tutti i ruling e i Minor rimandati, brief, incarichi, rapporti, revisioni. La cartella `.superpowers/sdd/2026-12-11-m4p1-pesante-dentro-e-fuori/` è cancellata; una copia sta nel blocco appunti (`registro-4p1-copia`).
- **I rami**: `m4p1-pesante` si ferma a `43b0e26` (`main` più i commit di memoria scritti dopo l'unione); da lì è nato `m4p2-banco`. `m4-stazione` resta a `2de7530`.
- **Da mettere in ordine dopo la 4p-2**:
  - le altre **risposte del proprietario del 18/12** (design del pesante §3.12 e §11, design M4 §9): la telecamera più lontana (entra con la 4p-3), l'etichetta di uno dei due pulsanti "All" (con la 4b-2); prima della pubblicazione, la provenienza del modello del pesante;
  - la domanda del 22/12 sui secchi di Fabric 1.20.1: risposta sì il 24/12, è il Task 14 della 4p-3 (sopra);
  - dopo la 4p-3, la 4b-2 "Verniciare" e la 4e, che il proprietario ha messo dopo il pesante.
- **Rimandi aperti dalla 4p-1**: li ha chiusi la 4p-2, salvo quelli per la 4p-3 e per le parti dopo, che stanno in design del pesante §13. I tre metodi di `PilotPose` senza chiamanti li toglie il Task 10 della 4p-3.
- **Cose di prima che servono ancora**: l'ultima parte prima del pesante è la 4b-1 (`docs/archivio/m4b1-esecuzione/`, riporti nel design M4 §20); gli esiti degli spike del pesante sono nel design §10; il grafo in `graphify-out/` lo aggiorna e lo committa chi coordina dopo ogni task, a parte (file di istruzioni alla radice del repo).
- **Aspettano il proprietario**: gli esiti delle checklist PC (nessuno da M1; le nuove sono `m4d-grafica.md`, `m4b1-riparare.md`, `m4p1-pesante-dentro-e-fuori.md` e `m4p2-pesante-banco-e-stazione.md`, con i jar della CI di `main`), le domande più vecchie di `mappa.md`.
- **Limite**: tetto 0,70 ("Procedi e lavora fino al 70% di uso", 24/12, 16:17 UTC, `regole.md`; prima era 0,95); azzerato il 24/12 alle 16:00 UTC, 0 alle 16:01 (sonda piccola, senza la finestra di cinque ore), 0,26 alle 20:03, 0,32 alle 20:56, 0,35 alle 21:48, 0,37 alle 22:32, 0,41 alle 23:40, 0,44 alle 00:06, 0,45 alle 00:31, 0,47 alle 01:10 e 0,50 alle 02:04 del 25/12; il prossimo azzeramento il 31/12 alle 16:00 UTC.

## I file

- `regole.md`: le regole e le scelte del proprietario, con la data, e le regole di lavoro che ne vengono.
- `come-si-fa.md`: le procedure (sonda del limite, flusso di una parte, esecuzione e revisioni, fine di una parte, git, build e client vero, checklist PC, agenti e workflow).
- `trappole.md`: gli errori già fatti o visti, con il rimedio.
- `mappa.md`: dove stanno le cose (documenti, strumenti, rami, archivio, ciò che sta fuori dal repo), la storia delle parti e che cosa aspetta il proprietario.

## Dopo un riavvio o in un contenitore nuovo

Come distinguerli: se `/home/user/exosuits/.superpowers/sdd/` c'è ed è pieno, è lo stesso contenitore (riavvio); se il repo è un clone fresco su `main`, è un contenitore nuovo.

### Dopo un riavvio (stesso contenitore)

- Resta il disco: il checkout con i suoi rami, `.superpowers/sdd/` (registro, incarichi, rapporti), il blocco appunti, le cache di Gradle e Loom.
- Muoiono agenti, workflow, comandi in background e il demone Gradle. Non riprendono da soli.
- Che fare:
  1. Leggere questa cartella e il registro della parte in corso: dice chi era al lavoro e su che cosa.
  2. Confrontare `git log` del ramo con `git ls-remote origin <ramo>`: un commit fatto ma non pushato si controlla e si pusha.
  3. Prima si guarda se il file di uscita di ogni agente cresce ancora: il 10/12 alle 23:49 due agenti hanno continuato da soli (`trappole.md`). Gli agenti fermati: prima si prova a riprenderli con SendMessage al loro id (riprendono dalla loro trascrizione; da verificare dopo un riavvio). Se non rispondono, uno nuovo con lo stesso prompt, che sta nella cartella del registro, chiedendo di scrivere presto il suo file.
     - I file a metà di un implementatore fermato: `git status` e `git diff`, li si guarda e li si lascia al nuovo implementatore dicendoglielo, oppure `git stash` se non servono. Mai committarli da chi coordina.
  4. I risultati già pronti di un workflow interrotto si recuperano dal suo `journal.jsonl` (`trappole.md`).
- Un riavvio della macchina durante una pausa (pochi minuti di uptime) è lo stesso caso, non un contenitore nuovo.

### In un contenitore nuovo (repo clonato da capo)

- Si perdono:
  - `.superpowers/` (registro, incarichi, rapporti e pacchetti di revisione della parte in corso);
  - il blocco appunti: note di direzione, carte di M1-3b, script di verifica, immagini di riferimento, l'estratto dello zip del pesante (lo zip resta nel Drive del proprietario: `mappa.md`, "Fuori dal repo");
  - gli script e i diari dei workflow, i caricamenti della sessione, le cache di Gradle e Loom.
- Restano: il repo e i rami sul server, il ramo `archivio/m3c-fascicoli` (fascicoli dalla 3c in poi), la chat sonda (`come-si-fa.md`).
- **Il clone parte da `main`**, ma questa cartella può essere più avanti sul ramo della parte in corso o dell'ultima parte (oggi `m4p3-arte`).
  - `git ls-remote origin` mostra i rami; si prende quello più avanti di `main`: `git fetch -q origin <ramo>:refs/remotes/origin/<ramo>`, poi `git checkout -b <ramo> origin/<ramo>`. Funziona anche senza la refspec di fetch.
- Le istruzioni per chi riparte stanno nel file alla radice del repo, che l'ambiente carica da solo: manda a questa cartella, sul ramo della parte in corso. Il promemoria che stava in `/home/user` non c'è più, e con lui la legenda dei nomi neutri: il nome del modello grande è nella frase del proprietario del 17/11, che il riassunto della conversazione riporta alla lettera.
- Lo zip dell'exoframe pesante si riprende dalla cartella `exosuits` del Drive del proprietario (tre parti; le impronte in design del pesante §4.6; come si scarica: `come-si-fa.md`, "File nel Drive del proprietario").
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
