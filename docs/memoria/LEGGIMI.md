# Memoria dell'assistente

Regola del proprietario (3/12): la compattazione del contesto fa perdere i dettagli, quindi l'assistente tiene in questi file MD le regole, le conoscenze acquisite e lo stato del lavoro.

## Quando leggerla, quando scriverla

- **Dopo ogni compattazione** o a ogni ripresa del lavoro, prima di agire: questo file, poi `regole.md` (dove stanno anche le regole di sicurezza: limite, ore da `date -u`). `come-si-fa.md`, `trappole.md` e `mappa.md` quando servono.
- **Scrivere subito**, non alla fine: dopo ogni decisione o risposta del proprietario, ogni ruling, ogni trappola trovata, ogni fine task o parte. La compattazione arriva senza preavviso.
- **Solo ciò che non sta altrove.** Design, piani, README degli strumenti e registri hanno già il loro posto: qui si rimanda a loro.
- **Le regole hanno la data**; vale la più recente, quelle superate stanno in fondo a `regole.md`.
- **Commit** solo di questi file, con i percorsi espliciti (`git commit -F - -- docs/memoria/<file>`), poi il push. Prima del commit il controllo dei nomi di `regole.md` ("Cosa non scrivere") non deve trovare niente.

## Dove siamo (24/12, 16:18 UTC)

**La 4p-2 "Fabbricarlo, e la stazione" è in esecuzione** sul ramo `m4p2-banco` (nato il 23/12 da `43b0e26`): da qui la memoria sta su questo ramo. Il proprietario, il 23/12 alle 22:44 UTC: "limite resettato riparti lavora tutta la notte e domani mattina alle 9 fammi un resoconto", cioè il resoconto il 24/12 alle 08:00 UTC (mandato alle 07:59 UTC, con le domande qui sotto).

- **Il piano**: `docs/superpowers/plans/2026-12-24-m4p2-fabbricarlo-e-la-stazione.md` (tredici task, rivisto: 0 Critical, 3 Important, 5 Minor, tutti applicati; con l'8b, l'8c, l'8d e l'8e, aggiunti il 24/12, sono diciassette: 1, 2, 3, 4, 5a, 5b, 6a, 6b, 7, 8, 8b, 8c, 8d, 8e, 9, 10a, 10b). Si può dividere in due unioni dopo il 5b. Il design: pesante §12 e §6.2 (`25a64bc`). La ricognizione: `docs/superpowers/specs/ricognizioni/2026-12-24-m4p2.md`.
- **Il registro**: `.superpowers/sdd/2026-12-24-m4p2-fabbricarlo-e-la-stazione/progress.md` (fuori da git), con la tabella dei conflitti; i modelli degli incarichi in `modelli/`. Le dieci decisioni di chi coordina ("Ruling 4p2-1" a "4p2-10") in `.superpowers/sdd/m4p2-preparazione/registro.md` e nel design §12.
- **Detto al proprietario nel resoconto delle 07:59 UTC**: la protezione per 3 con il massimo del gioco (30 punti), con il rovescio (il torso rotto non si vede) e l'alternativa per 2; i tre moltiplicatori nella config (sezione `heavy`); l'elmo in coda alla fascia di mezzo; le luci spente nella 4p-2, di giorno e di notte; il campo visivo a 54 gradi. **Risposto** (24/12, 08:41 UTC, domanda 12): "Togli lo zoom", solo per il pesante; fatto come task in più, l'8b (design del pesante §12.7, `5b2eec3`). **Domande in attesa di risposta**: protezione per 3 o per 2; i secchi su Fabric 1.20.1.
- **Lo zip del pesante è tornato** (24/12): il proprietario l'ha ripassato dal suo Drive, in tre parti messe lì alle 09:55 UTC, con "Non c'è niente da fare subito: finisci prima quello che stai facendo". Copiato nella cartella `exosuits` alle 09:59 UTC; le impronte delle parti e quella dei 54 file estratti sono quelle del design del pesante §4.6. Serve alla 4p-3: `mappa.md`, "Fuori dal repo".
- **Il repo è pubblico e resta pubblico** (risposta del proprietario del 24/12, `regole.md`): ciò che si committa lo legge chiunque.
- **Task chiusi**: 1 (anteprima a 22 px, il cancello passa sulle quattro varianti), 2 (ricette, scheda, icona), 3 (piazzarlo dall'oggetto, ricerca dall'alto), 4 (stazione con un pesante, fasce del clic), 5a (il per 3), 5b (riquadro del client in movimento), 6a (luci spente: dati e disegno), 6b (le luci spente provate in mondo e nel client vero), 7 (lo scheletro delle sequenze in `measure_lib.sh`, con il suo selftest), 8 (`m4p2_shots.sh`, il pesante al banco e alla stazione nel client vero, con un giro di correzioni: `be96dd8`), 8b (nel pesante la lentezza non stringe più la visuale, `5b2eec3`, con la correzione della revisione del codice in un commit suo, `1cfced5`), tutti con la revisione pulita; poi 8c (`37ad3c6`: si rientra dal riquadro del telaio a cella vuota, dal portale si arriva sul pavimento, il telaio riletto ha subito il suo aspetto; revisione pulita), 8d (`8c6b198`, `27830d4`) e il 10b primo tempo (`5fe2572`), portati sul ramo con cherry-pick firmati; grafo `db692f8`. Le dodici corse di 1.21.1-neoforge sul codice dell'8c sono passate (14:13 UTC). **La rilettura a fondo dell'8c** non ha trovato nulla di critico o importante, ma quattro minori: tre nell'arrivo dal portale, e un altro modo di restare chiusi (con un telaio addosso sopra un altro telaio, in un pozzo largo uno). Corretti nell'**8e** (`644ba24`, consegnato alle 15:04 UTC; design del pesante §12.14, piano `eeb36b0`), l'ultima volta che `src/` si apre per cose minori: dopo, un minore va nei riporti, e solo un difetto critico o importante lo riapre. Conti finali: 502 JUnit e 316 test in mondo. Sul ramo anche la prima metà del secondo tempo del 10b (`fba2373`, le note alle checklist vecchie e §13) e il grafo (`5b8b580`). **Alle 16:18 UTC**: le revisioni dell'8e e del 10b (seconda parte) sono pulite. La rilettura a fondo dell'8e ha dato quattro minori (`onda/rilievi-8e.md`), nessuno corretto nel codice: vanno nei limiti di `docs/compat.md` e in §13 con il rimedio già pronto (10b, terza parte, in un clone). Il 10a ha consegnato la checklist per il PC (`30dd841`, `efd5c08`, `9228bf9`), con le sue otto corse nel client vero passate senza difetti del gioco; revisione pulita, con quattro minori (28-31 in `final-review-rulings.md`). **I server dedicati sono a posto sulle quattro varianti** (16:09 UTC, `modelli/server-task9.sh`, 118 controlli: config di prima, avvio, due telai riletti dal disco). **La macchina, dalle 16:09 UTC**: le quarantotto corse sul codice finale (`modelli/corse-task9.sh <variante> <cartella>`, circa 55 minuti a variante: 1.20.1-forge, 1.20.1-fabric, 1.21.1-fabric, 1.21.1-neoforge), tutto in `t9/corse-3/` nel blocco appunti (`server.txt`, `esiti.txt`, `diario.txt`), da `9228bf9`. Finché girano niente Gradle, client o server, e nessuna modifica in `src/` e `tools/`. **Intanto** l'ultima revisione, in due workflow con più lettori (`onda/regole-finale.md`): codice e strumenti dalle 16:11 UTC (`wf_0f4c0721-cef`); checklist, compatibilità e design (`onda/finale-lente-*.md`) appena la terza parte del 10b è sul ramo. Un'ondata sola di correzioni, poi la ri-revisione. **Poi**: il 9, tempo 3 (i valori misurati, i diciotto scatti; le due risposte alle sue domande sono nel registro); l'ultima metà del 10b; la verifica finale; l'avanti veloce di `main`; l'archivio; il messaggio con tutti i ruling e i minori rimandati.
- **Perché l'8c e l'8d** (24/12): con ultracode riacceso, una rilettura a fondo del codice finito (cinque lettori, poi secondi lettori) ha trovato cinque rilievi, tutti confermati, uno importante: a cella vuota, in un pozzo largo uno, chi usciva con V restava chiuso nel telaio. L'8c corregge i tre che cambiano il gioco (design del pesante §12.14), l'8d i tre Minor della revisione degli strumenti; gli altri due vanno nei documenti. Le tredici corse già passate (tutte quelle di 1.21.1-neoforge e `m3a` di 1.20.1-forge, sul codice di prima) si rifanno. Conti dopo l'8c: 502 JUnit e 315 test in mondo. I risultati delle due letture in `onda/` nella cartella del registro.
- **La revisione finale del codice si fa prima delle quarantotto corse** (ruling del 24/12): `src/` è finito con il 6b, quindi l'area del codice si rivede in parallelo al Task 8 e le correzioni entrano prima del Task 9; l'area di strumenti e documenti alla fine.
- **Il ridisegno scuro delle luci spente si tiene** (0x383838, deciso dopo il 6a): di giorno sembra vetro scuro, al buio sparisce.
- **Il mondo dei test di Forge 1.20.1 non e' piu' casuale** (6b): prima prendeva il mondo da `server.properties` senza sovrascriverlo, e una miniera abbandonata vicino allo spawn faceva fallire a volte tre test della tramoggia; ora piatto, seme 0, niente strutture, come le altre tre varianti, e dal `1cfced5` con il bioma del vuoto, dove non nasce nulla (`build.gradle.kts`, task `cleanGameTestWorld`).

**La 4p-1 "Dentro e fuori dal pesante" è finita e sta su `main`** (`383a0e4`, 22/12 alle 20:05 UTC, con il permesso del 17/12; la prima metà era arrivata a `8594e14` il 18/12).

- **Che cosa dà**: il pesante (0,8 x 4,95 blocchi) che si indossa, si parcheggia, si raccoglie e si ritrova morendo; il pilota nella finestra; l'oggetto nel pugno e il braccio in prima persona (K 1,3); la testa al più 20 gradi in giù; la portata 5,75 sui blocchi e 4,5 sulle entità (le risposte del proprietario del 18/12). La grafica è un segnaposto. 481 JUnit e 296 test in mondo per variante.
- **Le carte**: archiviate in `docs/archivio/m4p1-esecuzione/` sul ramo `archivio/m3c-fascicoli` (`76ba73b`): registro con tutti i ruling e i Minor rimandati, brief, incarichi, rapporti, revisioni. La cartella `.superpowers/sdd/2026-12-11-m4p1-pesante-dentro-e-fuori/` è cancellata; una copia sta nel blocco appunti (`registro-4p1-copia`).
- **I rami**: `m4p1-pesante` si ferma a `43b0e26` (`main` più i commit di memoria scritti dopo l'unione); da lì è nato `m4p2-banco`. `m4-stazione` resta a `2de7530`.
- **Dopo la 4p-2, da mettere in ordine**:
  - le altre **risposte del proprietario del 18/12** (design del pesante §3.12 e §11, design M4 §9): la telecamera più lontana (lo spike 6), l'etichetta di uno dei due pulsanti "All" (con la 4b-2); prima della pubblicazione, la provenienza del modello del pesante;
  - la **domanda del 22/12** ancora aperta: se su Fabric 1.20.1 i secchi, le barche, le ninfee e le bottiglie devono arrivare lontano come la mira (un secondo mixin comune ai due lati);
  - la **4p-3**, l'arte del pesante: il sì alle anteprime c'è, con gli occhi rossi, da mostrare in un'anteprima prima che la grafica entri, e dal 24/12 c'è di nuovo il pacchetto; e la 4b-2 "Verniciare" e la 4e, che il proprietario ha messo dopo il pesante.
- **Rimandi aperti dalla 4p-1** (dettagli nel registro archiviato e in design del pesante §11): il primo task della parte dopo corregge l'esempio del secchio al passo 24 della checklist (punta a un blocco già scavato); chi riapre le sequenze sistema i tempi di `m4p1_shots.sh` scritti (498-584 s misurati), l'intervallo informativo del controllo `torso`, i testi di `m3c` sulla riga "moved wrongly", `CRITERIA` con le soglie a mano e lo scheletro delle sequenze in `measure_lib.sh`; chi riapre i test sposta `pickUp`, `removeFramesAndDrops` e `sixScrapPieces` in `GameTestKit` e prova il riquadro del passo fuori (`FrameEntry.java`); `PilotPose.beforeHandTransform`, `afterHandTransform` e `raise` senza chiamanti.
- **Cose di prima che servono ancora**: l'ultima parte prima del pesante è la 4b-1 (`docs/archivio/m4b1-esecuzione/`, riporti nel design M4 §20); gli esiti degli spike del pesante sono nel design §10; il grafo in `graphify-out/` lo aggiorna e lo committa chi coordina dopo ogni task, a parte (file di istruzioni alla radice del repo).
- **Aspettano il proprietario**: gli esiti delle checklist PC (nessuno da M1; le nuove sono `m4d-grafica.md`, `m4b1-riparare.md` e `m4p1-pesante-dentro-e-fuori.md`, con i jar della CI di `main`), la domanda sui secchi, le domande più vecchie di `mappa.md`.
- **Limite**: tetto 0,70 ("Procedi e lavora fino al 70% di uso", 24/12, 16:17 UTC, `regole.md`; prima era 0,95); azzerato il 24/12 alle 16:00 UTC, 0 alle 16:01 (sonda piccola, senza la finestra di cinque ore); il prossimo azzeramento il 31/12 alle 16:00 UTC.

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
  3. Prima si guarda se il file di uscita di ogni agente cresce ancora: il 10/12 alle 23:49 due agenti hanno continuato da soli (`trappole.md`). Gli agenti fermati: prima si prova a riprenderli con SendMessage al loro id (riprendono dalla loro trascrizione; da verificare dopo un riavvio). Se non rispondono, uno nuovo con lo stesso prompt, che sta nella cartella del registro, chiedendo di scrivere presto il suo file.
     - I file a metà di un implementatore fermato: `git status` e `git diff`, li si guarda e li si lascia al nuovo implementatore dicendoglielo, oppure `git stash` se non servono. Mai committarli da chi coordina.
  4. I risultati già pronti di un workflow interrotto si recuperano dal suo `journal.jsonl` (`trappole.md`).
- Un riavvio della macchina durante una pausa (pochi minuti di uptime) è lo stesso caso, non un contenitore nuovo.

### In un contenitore nuovo (repo clonato da capo)

- Si perdono:
  - `.superpowers/` (registro, incarichi, rapporti e pacchetti di revisione della parte in corso);
  - il blocco appunti: note di direzione, carte di M1-3b, script di verifica, immagini di riferimento, l'estratto dello zip del pesante (lo zip resta nel Drive del proprietario: `mappa.md`, "Fuori dal repo");
  - gli script e i diari dei workflow, i caricamenti della sessione, le cache di Gradle e Loom;
  - il promemoria fuori dal repo, con la legenda dei nomi neutri.
- Restano: il repo e i rami sul server, il ramo `archivio/m3c-fascicoli` (fascicoli dalla 3c in poi), la chat sonda (`come-si-fa.md`).
- **Il clone parte da `main`**, ma questa cartella può essere più avanti sul ramo della parte in corso o dell'ultima parte (oggi `m4p2-banco`).
  - `git ls-remote origin` mostra i rami; si prende quello più avanti di `main`: `git fetch -q origin <ramo>:refs/remotes/origin/<ramo>`, poi `git checkout -b <ramo> origin/<ramo>`. Funziona anche senza la refspec di fetch.
- Il promemoria va riscritto (il file di istruzioni che l'ambiente carica da solo da `/home/user`, `mappa.md`): leggere questa cartella dopo ogni compattazione, sul ramo della parte in corso (nominarlo), e la legenda. Senza legenda: il nome del modello grande è nella frase del proprietario del 17/11, che il riassunto della conversazione riporta alla lettera.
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
