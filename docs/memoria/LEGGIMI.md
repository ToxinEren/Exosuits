# Memoria dell'assistente

Regola del proprietario (3/12): la compattazione del contesto fa perdere i dettagli, quindi l'assistente tiene in questi file MD le regole, le conoscenze acquisite e lo stato del lavoro.

## Quando leggerla, quando scriverla

- **Dopo ogni compattazione** o a ogni ripresa del lavoro, prima di agire: questo file, poi `regole.md` (dove stanno anche le regole di sicurezza: limite, ore da `date -u`). `come-si-fa.md`, `trappole.md` e `mappa.md` quando servono.
- **Scrivere subito**, non alla fine: dopo ogni decisione o risposta del proprietario, ogni ruling, ogni trappola trovata, ogni fine task o parte. La compattazione arriva senza preavviso.
- **Solo ciò che non sta altrove.** Design, piani, README degli strumenti e registri hanno già il loro posto: qui si rimanda a loro.
- **Le regole hanno la data**; vale la più recente, quelle superate stanno in fondo a `regole.md`.
- **Commit** solo di questi file, con i percorsi espliciti (`git commit -F - -- docs/memoria/<file>`), poi il push. Prima del commit il controllo dei nomi di `regole.md` ("Cosa non scrivere") non deve trovare niente.

## Dove siamo (24/12, 20:12 UTC)

**La 4p-2 "Fabbricarlo, e la stazione" è alla fine**, sul ramo `m4p2-banco` (nato il 23/12 da `43b0e26`): la memoria sta su questo ramo. L'ultima richiesta del proprietario è del 24/12, 16:17 UTC: "Procedi e lavora fino al 70% di uso". Quindi si finisce la 4p-2 e si va avanti con la 4p-3, senza aspettare, fino a circa 0,70 del contatore dei sette giorni.

- **Il piano**: `docs/superpowers/plans/2026-12-24-m4p2-fabbricarlo-e-la-stazione.md` (diciassette task: 1, 2, 3, 4, 5a, 5b, 6a, 6b, 7, 8, 8b, 8c, 8d, 8e, 9, 10a, 10b). Il design: pesante §12, §6.2 e §13. La ricognizione: `docs/superpowers/specs/ricognizioni/2026-12-24-m4p2.md`.
- **Il registro**: `.superpowers/sdd/2026-12-24-m4p2-fabbricarlo-e-la-stazione/progress.md` (fuori da git), con i ruling e i minori rimandati in `final-review-rulings.md` e gli script di lavoro in `modelli/`.
- **Task chiusi, con la revisione pulita**: tutti tranne il 9 (le quattro varianti: valori misurati, scatti, server) e l'ultima metà del 10b (i documenti che aspettano quei valori). Il codice è finito con l'8e (`644ba24`): 502 JUnit e 316 test in mondo per variante; `src/` lo riapre solo un difetto critico o importante, un minore va nei riporti.
- **L'ultima revisione è chiusa** (codice e strumenti, checklist, compatibilità, design e altri documenti, arrivi da un'altra dimensione): nessun rilievo critico o importante nel codice. L'ondata unica sui documenti è `48e6719` (44 voci), la sua ri-revisione è pulita e la CI verde (18:46 UTC).
  - Restano otto voci di soli testi negli strumenti (`onda/correzioni_strumenti.py`, nella cartella del registro): le applica il Task 9 a corse finite, **dopo** i suoi posti, che vanno per numero di riga.
  - `src/` resta chiuso: tre difetti piccoli degli script di prova si correggono con la 4p-3.
- **Le quarantotto corse sul codice finale** (`t9/corse-3/` nel blocco appunti: `esiti.txt`, `diario.txt`, `server.txt`): 1.20.1-forge dodici su dodici (17:12 UTC), i riavvii dei quattro server a posto (17:16), 1.20.1-fabric dodici su dodici (18:09), 1.21.1-fabric dodici su dodici (19:02), 1.21.1-neoforge dodici su dodici (19:58). **Quarantotto su quarantotto, nessuna fallita**, e i controlli a mano a posto su tutte e quattro.
- **La verifica finale è verde** su `0bf3899` (19:59-20:04 UTC, uscita in `verifica/esito-4p2.txt` nel blocco appunti): build, 502 JUnit e 316 test in mondo per variante, sorgenti, jar, dati, grafica, i tre selftest, nessun avviso fuori elenco. I commit che arrivano dopo toccano solo testi e scatti: alla testa finale si rifanno i controlli leggeri e si guarda che `src/` e i file di Gradle non siano cambiati.
- **Poi**: Task 9, tempo 2 sull'ultima variante e tempo 3 vero, nel clone `m4p2/clone-tempo3` (in corso dalle 19:59, BASE `0bf3899`; lo porta sul ramo chi coordina); l'ultima metà del 10b, con `task-10b-prove/osservazioni.md` (in corso dalle 20:07, in parallelo, nel clone `m4p2/clone-documenti`, ramo `m4p2-ultima-meta`); la CI verde sulla testa; l'avanti veloce di `main`; l'archivio; il messaggio con tutti i ruling e i minori rimandati.
- **La 4p-3 "L'arte del pesante" è cominciata** (24/12, 19:15 UTC), perché il sì alla grafica c'è (18:56 UTC, `regole.md`: "Mi piacciono le immagini del pesante con gli occhi rossi", sulle sei immagini delle 17:39) e i primi task toccano solo gli strumenti.
  - **Ramo `m4p3-generatore`** (nato da `0007205`, la testa di `m4p2-banco`; sul server): le letture (`docs/superpowers/specs/ricognizioni/2026-12-24-m4p3/`), le anteprime con la risposta del proprietario, il design con la sezione 14, il piano `docs/superpowers/plans/2026-12-24-m4p3-l-arte-del-pesante.md` (tredici task). Il ramo `m4p3-preparazione` (`25786e1`) è superato da questo.
  - **Il registro**: `.superpowers/sdd/2026-12-24-m4p3-l-arte-del-pesante/` (fuori da git) con gli script in `modelli/` e i contesti dei task 3-13 già scritti (`task-<N>-contesto.md`); i ruling della preparazione, M4p3-1…29, in `.superpowers/sdd/m4p3-preparazione/registro.md`.
  - **Si lavora in cloni del blocco appunti**, non nel checkout, che è della 4p-2 finché non è su `main`: `m4p3/esecuzione` (task 1-4, il generatore) e `m4p3/riferimento` (task 6, ramo locale `m4p3-riferimento`). Chiuso il Task 1 (`232497f`, il controllo dei nomi in `check_art.sh`; CI verde su `f84af80`). In corso dalle 19:45 il Task 2 (il generatore ripulito) e il Task 6 (`suit_reference.py`). Dal Task 5 in poi servono Gradle e il gioco: dopo l'unione della 4p-2, su un ramo che nasce da `main`.
  - Rileggono ancora la sezione 14 tre agenti (workflow `wf_dfbca1e5-ee2`) e il piano otto (`wf_1a80d8cf-69d`). Le correzioni si scrivono nelle bozze della cartella di preparazione (`design-14-bozza.md`, `piano-bozza.md`, i tre studi `generatore`, `controlli`, `strumenti`) ed entrano con un commit nuovo fra un task e l'altro: quelle del controllo dei fatti (19:49) vanno sul ramo fra il Task 2 e il Task 3.
  - La telecamera più lontana, risposta 9 del proprietario, entra con la 4p-3 (6 blocchi invece di 4). Gli occhi interni spenti dell'elmo rotto, diversi da quelli del pacchetto, li ha visti nelle immagini delle 19:32 UTC. Il rotto più chiaro è un passo in più del cancello (il sesto), un commit suo nel Task 3.
- **Domande in attesa di risposta**, dal resoconto delle 07:59 UTC: protezione per 3 o per 2, i secchi su Fabric 1.20.1. Sulla grafica del pesante non manca più nulla: "Rotto A" (24/12, 20:11 UTC, `regole.md`), quindi è approvata in tutti e quattro gli stati e la sua unione a `main` aspetta solo le prove.
- **Lo zip del pesante è tornato** (24/12) e sta nella cartella `exosuits` del Drive del proprietario, con le impronte del design del pesante §4.6: serve alla 4p-3 (`mappa.md`, "Fuori dal repo").
- **Il repo è pubblico e resta pubblico** (risposta del proprietario del 24/12, `regole.md`): ciò che si committa lo legge chiunque.

**La 4p-1 "Dentro e fuori dal pesante" è finita e sta su `main`** (`383a0e4`, 22/12 alle 20:05 UTC, con il permesso del 17/12; la prima metà era arrivata a `8594e14` il 18/12).

- **Che cosa dà**: il pesante (0,8 x 4,95 blocchi) che si indossa, si parcheggia, si raccoglie e si ritrova morendo; il pilota nella finestra; l'oggetto nel pugno e il braccio in prima persona (K 1,3); la testa al più 20 gradi in giù; la portata 5,75 sui blocchi e 4,5 sulle entità (le risposte del proprietario del 18/12). La grafica è un segnaposto. 481 JUnit e 296 test in mondo per variante.
- **Le carte**: archiviate in `docs/archivio/m4p1-esecuzione/` sul ramo `archivio/m3c-fascicoli` (`76ba73b`): registro con tutti i ruling e i Minor rimandati, brief, incarichi, rapporti, revisioni. La cartella `.superpowers/sdd/2026-12-11-m4p1-pesante-dentro-e-fuori/` è cancellata; una copia sta nel blocco appunti (`registro-4p1-copia`).
- **I rami**: `m4p1-pesante` si ferma a `43b0e26` (`main` più i commit di memoria scritti dopo l'unione); da lì è nato `m4p2-banco`. `m4-stazione` resta a `2de7530`.
- **Dopo la 4p-2, da mettere in ordine**:
  - le altre **risposte del proprietario del 18/12** (design del pesante §3.12 e §11, design M4 §9): la telecamera più lontana (entra con la 4p-3), l'etichetta di uno dei due pulsanti "All" (con la 4b-2); prima della pubblicazione, la provenienza del modello del pesante;
  - la **domanda del 22/12** ancora aperta: se su Fabric 1.20.1 i secchi, le barche, le ninfee e le bottiglie devono arrivare lontano come la mira (un secondo mixin comune ai due lati);
  - la **4p-3**, l'arte del pesante: il sì alle anteprime con gli occhi rossi c'è (24/12) e c'è di nuovo il pacchetto; e la 4b-2 "Verniciare" e la 4e, che il proprietario ha messo dopo il pesante.
- **Rimandi aperti dalla 4p-1**: li ha chiusi la 4p-2, salvo quelli per la 4p-3 e per le parti dopo, che stanno in design del pesante §13. Qui ne resta uno, se si riapre `PilotPose`: `raise(PoseStack)`, e `beforeHandTransform` e `afterHandTransform` senza `BuildLook`, non hanno chiamanti.
- **Cose di prima che servono ancora**: l'ultima parte prima del pesante è la 4b-1 (`docs/archivio/m4b1-esecuzione/`, riporti nel design M4 §20); gli esiti degli spike del pesante sono nel design §10; il grafo in `graphify-out/` lo aggiorna e lo committa chi coordina dopo ogni task, a parte (file di istruzioni alla radice del repo).
- **Aspettano il proprietario**: gli esiti delle checklist PC (nessuno da M1; le nuove sono `m4d-grafica.md`, `m4b1-riparare.md`, `m4p1-pesante-dentro-e-fuori.md` e, con l'unione della 4p-2, `m4p2-pesante-banco-e-stazione.md`, con i jar della CI di `main`), la domanda sui secchi, le domande più vecchie di `mappa.md`.
- **Limite**: tetto 0,70 ("Procedi e lavora fino al 70% di uso", 24/12, 16:17 UTC, `regole.md`; prima era 0,95); azzerato il 24/12 alle 16:00 UTC, 0 alle 16:01 (sonda piccola, senza la finestra di cinque ore); il prossimo azzeramento il 31/12 alle 16:00 UTC.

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
- **Il clone parte da `main`**, ma questa cartella può essere più avanti sul ramo della parte in corso o dell'ultima parte (oggi `m4p2-banco`).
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
