# Memoria dell'assistente

Regola del proprietario (3/12): la compattazione del contesto fa perdere i dettagli, quindi l'assistente tiene in questi file MD le regole, le conoscenze acquisite e lo stato del lavoro.

## Quando leggerla, quando scriverla

- **Dopo ogni compattazione** o a ogni ripresa del lavoro, prima di agire: questo file, poi `regole.md` (dove stanno anche le regole di sicurezza: limite, ore da `date -u`). `come-si-fa.md`, `trappole.md` e `mappa.md` quando servono.
- **Scrivere subito**, non alla fine: dopo ogni decisione o risposta del proprietario, ogni ruling, ogni trappola trovata, ogni fine task o parte. La compattazione arriva senza preavviso.
- **Solo ciò che non sta altrove.** Design, piani, README degli strumenti e registri hanno già il loro posto: qui si rimanda a loro.
- **Le regole hanno la data**; vale la più recente, quelle superate stanno in fondo a `regole.md`.
- **Commit** solo di questi file, con i percorsi espliciti (`git commit -F - -- docs/memoria/<file>`), poi il push. Prima del commit il controllo dei nomi di `regole.md` ("Cosa non scrivere") non deve trovare niente.

## Dove siamo (1/1/2027, 00:40 UTC)

**In corso: la 4e-1 "Il primo istante"**, sul ramo `m4e-primo-istante` (nato da `m4b2-verniciare` a `db465a4`). Il proprietario ha scritto "riprendi" il 31/12 verso le 17:10 UTC.

- Registro: `.superpowers/sdd/2026-12-25-m4e1-primo-istante/progress.md`, con gli script e i modelli di incarico in `modelli/`. I cloni di lavoro sono in `<scratchpad>/m4e1/cloni/`.
- **Tutto il codice è sul ramo**: i Task 9 (il velo della stazione), 1 (filmare e misurare: **il cancello è passato**), 6 (chi arriva da un portale), 2 (slot nello stesso tick, telaio che nasce dritto), 5 (smontare da dentro: Ruling P6), 3 (annuncio, gestore, clic) e 4 (mani e braccio del pilota), fino a `97c6d34`; 600 JUnit e 369 test in mondo. Nei filmati 36 ingressi e 36 uscite senza un fotogramma sbagliato, su tre varianti. Riletto da due revisori finali: il codice è pronto per l'unione, gli strumenti con quattro correzioni alla misura dei filmati. L'ondata unica di correzioni è sul ramo (`67e3677..e960372`) e ri-revisionata, pulita: la misura dei filmati rifiuta ciò che passava, e c'è l'ingresso da una barca. **In corso** le corse del Task 7 sulle quattro varianti (cloni `corse` e `corse-m4e`, diario `<scratchpad>/m4e1/corse/diario.txt`): finite 1.21.1-neoforge e 1.20.1-forge, tutte a 0; poi `m4e` sulle quattro e il resto su 1.21.1-fabric e 1.20.1-fabric (`modelli/corse-4e1.sh`). Dalle 23:53 del 31/12 c'è anche il primo giro del Task 8 (checklist `m4e-animazioni.md` e documenti; clone `documenti`, ramo `m4e-documenti`, mancano i numeri delle corse, segnati `@@`). Poi i tre scatti di riferimento della 3b (`modelli/scatti-m3b.sh`), il secondo giro del Task 8 con la sua revisione, `main`. I minori rimandati, con il task a cui vanno, sono nel registro.
- **Preparata intanto la 4e-2 "La tuta che si apre"**: il piano è `docs/superpowers/plans/2027-01-01-m4e2-la-tuta-che-si-apre.md` (`a21f465`, corretto in `1d6f2a7` dopo che un verificatore vi ha trovato sedici punti sbagliati, quattro dei quali avrebbero fermato l'esecuzione), otto task; il registro `.superpowers/sdd/2027-01-01-m4e2-la-tuta-che-si-apre/`, con i modelli già adattati. La prova da buttare del design §23.5 non si butta: le sue dieci prove sono i cancelli del codice vero (piano, "Decisioni del piano", 1). Dalle 00:40 UTC ci lavorano due implementatori: Task 1 (numeri e disegnatore dei riferimenti, clone `numeri`) e Task 2 (la posa nel disegno, clone `posa`), in `<scratchpad>/m4e2/cloni/`. Il ramo `m4e-tuta-che-si-apre` nasce quando la 4e-1 è su `main`; prima del Task 3 servono gli scatti del codice di prima (li fanno le macchine).
- Ultracode è spento (27/12): agenti singoli, niente Workflow senza una richiesta del proprietario.

**La 4b-2 "Verniciare" è finita e sta su `main`** (`9e1bc38`, 25/12, 16:25 UTC; CI verde, corsa 51814202414, con i jar). L'ultima richiesta di lavoro del proprietario è del 25/12, 09:21 UTC: "Lavora fino al 80% sta settimana".

- **Che cosa dà**: alla stazione si dipinge con le sedici tinte, colore primario o secondario, un pezzo o tutti; con il mouse su una tinta l'anteprima mostra il colore in prova; una tinta per ogni regione che cambia, gratis tornare al colore del livello; tre preset di colori per giocatore, salvati sul server, gratis da salvare; due chiavi di config per i costi; il pulsante "Max: N" al posto del secondo "All". 589 JUnit e 353 test in mondo per variante, dodici sequenze nel client vero e il server dedicato vero sulle quattro varianti, sull'ultimo codice.
- **Le carte**: il progetto è il §21 del design M4, i riporti per dopo il §22; il piano `docs/superpowers/plans/2026-12-25-m4b2-verniciare.md`; la ricognizione e le anteprime nelle cartelle `2026-12-25-m4b2/`; i fascicoli, con i Ruling P1-P15 e i minori rimandati, in `docs/archivio/m4b2-esecuzione/` sul ramo `archivio/m3c-fascicoli` (`92f3048`). La cartella del registro è cancellata; una copia, con gli script di lavoro in `modelli/`, sta nel blocco appunti (`registro-4b2-copia`). La checklist per il PC è `docs/test-in-gioco/m4b-riparare-verniciare.md`.
- **I rami**: `m4b2-verniciare` va avanti di qualche commit di memoria e di grafo dopo l'unione; da lì nasce il ramo della 4e.
- **Le risposte del 27/12** (`regole.md`; scritte in progetti e piani in `f69c654`): il servizio esterno del modello del pesante non si cita; alla stazione il velo sul colore del livello quando non c'è niente da dipingere (Task 9 della 4e-1), le caselle dei preset scure com'erano; l'ingresso animato nella versione A, sobria, per i due telai; dal 31/12 lavora prima l'altro suo progetto, fino al suo 40%. Dal proprietario non si aspetta più niente, salvo le prove sul PC e le domande vecchie di `mappa.md`.
- **La 4e "Animazioni"**, cominciata il 31/12 (qui sopra):
  - È preparata: la ricognizione è in `docs/superpowers/specs/ricognizioni/2026-12-25-m4e/`, con l'indice, il giudizio di chi coordina e la proposta (`proposta.md`: la posa la calcola la mod, niente controllori della libreria). Le anteprime in movimento sono in `docs/superpowers/specs/anteprime/2026-12-25-m4e/`. Gli script che le fanno stanno in `.superpowers/sdd/m4e-preparazione/script/` (fuori dal repo).
  - **Il progetto è scritto** (design M4 §23: bozza in `1a04e45`, corretto in `d28b361` dopo che tre verificatori l'hanno riletto contro codice, jar e documenti). Due pezzi: la **4e-1**, il primo istante dell'ingresso e dell'uscita, senza grafica nuova, che va su `main` da sola e non aspetta risposte; la **4e-2**, la tuta che si apre, che comincia con una prova da buttare; il sì alle anteprime è del 27/12, per la versione A e basta.
  - **Il piano della 4e-1 è scritto** (`docs/superpowers/plans/2026-12-25-m4e1-primo-istante.md`, `f94c3b2`, nove task: il nono, il velo della stazione, non dipende dagli altri e conviene farlo per primo) e corretto in `3a92bf1` e `ba3af6c`: due verificatori l'hanno provato contro codice, jar e scatti veri (quindici rilievi, quattro dei quali avrebbero fermato l'esecuzione) e un ri-revisore ha chiuso i quindici e trovato altri quattro passi sbagliati nella sequenza dei filmati. Tutti accettati. Alla ripresa si comincia dal ramo `m4e-primo-istante`, dalla testa di `m4b2-verniciare`, dalla cartella dell'esecuzione (gli script di lavoro si copiano da `<scratchpad>/registro-4b2-copia/modelli/`, cambiando ramo, piano e registro dove c'è scritto; in un contenitore nuovo si rimettono prima dall'archivio, sotto) e dal Task 1; il controllo preliminare del piano è questo, già fatto. I disegni da cui vengono le soglie sono in `<scratchpad>/m4e/vp-strumenti/`, salvati anche loro. Il Task 1 è un cancello: se i difetti di oggi non si vedono nei filmati, il resto non parte.
  - L'ordine: la 4e-1, la prova da buttare, la 4e-2. Nel gioco entra solo il movimento approvato, la A.
  - La 4e-1 porta con sé i rimedi rimandati della 4p-2 (design del pesante §13, "chi riapre"): l'attimo senza tuta all'ingresso, `Handouts`, `PortalArrival` (Ruling P7); e il braccio del pilota che oggi manca con il suo pezzo montato e il torso no.

**La 4p-3 "L'arte del pesante" è finita e sta su `main`** (`ee948df`, 25/12, 04:42 UTC; CI verde, corsa 51726383779, con i jar).

- **Che cosa dà**: il pesante ha la grafica vera nei quattro stati d'usura, con gli occhi rossi e la cella accesi; la telecamera da fuori sta a 6 blocchi; il pilota si accovaccia con la tuta; su 1.20.1 secchi, barche, ninfee, bottiglie e pennello arrivano a 5,75 blocchi come gli altri clic. 516 JUnit e 318 test in mondo per variante. I controlli nuovi: `check_art.sh` con le impronte approvate, `tools/art/names.py`, `suit_reference.py`, `m4p3_shots.sh`.
- **Le carte**: `docs/archivio/m4p3-esecuzione/` sul ramo `archivio/m3c-fascicoli` (`a7b279c`); una copia del registro sta nel blocco appunti (`registro-4p3-copia`). La checklist per il PC è `docs/test-in-gioco/m4p3-grafica-pesante.md`.
- **I rami**: `m4p3-arte` si ferma a `f8059f6`; da lì è nato `m4b2-verniciare`.

**La 4p-2 "Fabbricarlo, e la stazione" è finita e sta su `main`** (`465d185`, 24/12, 20:39 UTC; CI verde alle 20:45, corsa 51663288651, con i jar).

- **Che cosa dà**: il pesante si fabbrica, si piazza anche sulla stazione, che lo mostra intero e ci lavora; protegge, consuma e rallenta per tre, con tre numeri nella config; dentro il pesante niente zoom della velocità; luci spente senza cella o a zero, per i due telai; si rientra a cella vuota e chi arriva da un'altra dimensione non resta nel pavimento. 502 JUnit e 316 test in mondo per variante, 48 sequenze nel client vero, 17 avvii di server dedicato.
- **Le carte**: `docs/archivio/m4p2-esecuzione/` sul ramo `archivio/m3c-fascicoli` (`bc13234`). La cartella del registro è cancellata; una copia sta nel blocco appunti (`registro-4p2-copia`). La checklist per il PC è `docs/test-in-gioco/m4p2-pesante-banco-e-stazione.md`.
- **I rami**: `m4p2-banco` si ferma all'unione; da `main` è nato `m4p3-arte`, della 4p-3.

**La 4p-1 "Dentro e fuori dal pesante" è finita e sta su `main`** (`383a0e4`, 22/12 alle 20:05 UTC, con il permesso del 17/12; la prima metà era arrivata a `8594e14` il 18/12).

- **Che cosa dà**: il pesante (0,8 x 4,95 blocchi) che si indossa, si parcheggia, si raccoglie e si ritrova morendo; il pilota nella finestra; l'oggetto nel pugno e il braccio in prima persona (K 1,3); la testa al più 20 gradi in giù; la portata 5,75 sui blocchi e 4,5 sulle entità (le risposte del proprietario del 18/12). La grafica era un segnaposto. 481 JUnit e 296 test in mondo per variante.
- **Le carte**: archiviate in `docs/archivio/m4p1-esecuzione/` sul ramo `archivio/m3c-fascicoli` (`76ba73b`): registro con tutti i ruling e i Minor rimandati, brief, incarichi, rapporti, revisioni. La cartella `.superpowers/sdd/2026-12-11-m4p1-pesante-dentro-e-fuori/` è cancellata; una copia sta nel blocco appunti (`registro-4p1-copia`).
- **I rami**: `m4p1-pesante` si ferma a `43b0e26` (`main` più i commit di memoria scritti dopo l'unione); da lì è nato `m4p2-banco`. `m4-stazione` resta a `2de7530`.
- **Rimandi aperti dalla 4p-1**: li hanno chiusi la 4p-2 e la 4p-3, salvo quelli per le parti dopo, che stanno in design del pesante §13 e §15.
- **Cose di prima che servono ancora**: l'ultima parte prima del pesante è la 4b-1 (`docs/archivio/m4b1-esecuzione/`, riporti nel design M4 §20); gli esiti degli spike del pesante sono nel design §10; il grafo in `graphify-out/` lo aggiorna e lo committa chi coordina dopo ogni task, a parte (file di istruzioni alla radice del repo).
- **Aspettano il proprietario**: gli esiti delle checklist PC (nessuno da M1; le nuove sono `m4d-grafica.md`, `m4b-riparare-verniciare.md`, `m4p1-pesante-dentro-e-fuori.md`, `m4p2-pesante-banco-e-stazione.md` e `m4p3-grafica-pesante.md`, con i jar della CI di `main`), le domande più vecchie di `mappa.md`.
- **Limite**: tetto 0,80 del contatore dei sette giorni (regola del 27/11, vale dopo ogni azzeramento; implementatori nuovi fino a circa 0,75). Azzerato il 31/12 alle 16:00 UTC, il prossimo azzeramento il 7/1 alle 16:00 UTC. Letto 0,04 alle 17:11 del 31/12, 0,30 alle 23:54 e 0,31 alle 00:39 dell'1/1. La settimana prima è finita a circa 0,79. L'altro progetto del proprietario usa lo stesso contatore e si ferma da sé al 40%. Con gli agenti costa circa 0,02-0,05 all'ora, 0,01 quando lavorano solo le macchine.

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
- **Gli strumenti di lavoro si rimettono dall'archivio** (dal 25/12, `11720db`): gli script e i modelli di incarico di chi coordina, le verifiche a più agenti, i disegni della 4e. `git fetch -q origin archivio/m3c-fascicoli:refs/remotes/origin/archivio/m3c-fascicoli`, `git archive origin/archivio/m3c-fascicoli docs/archivio/strumenti-di-lavoro | tar x -C <cartella vuota>`, poi `ripristina.py` come dice il `LEGGIMI.md` della cartella.
- **Il clone parte da `main`**, ma questa cartella può essere più avanti sul ramo della parte in corso o dell'ultima parte (oggi `m4b2-verniciare`).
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
