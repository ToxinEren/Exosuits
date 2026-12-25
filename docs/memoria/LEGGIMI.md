# Memoria dell'assistente

Regola del proprietario (3/12): la compattazione del contesto fa perdere i dettagli, quindi l'assistente tiene in questi file MD le regole, le conoscenze acquisite e lo stato del lavoro.

## Quando leggerla, quando scriverla

- **Dopo ogni compattazione** o a ogni ripresa del lavoro, prima di agire: questo file, poi `regole.md` (dove stanno anche le regole di sicurezza: limite, ore da `date -u`). `come-si-fa.md`, `trappole.md` e `mappa.md` quando servono.
- **Scrivere subito**, non alla fine: dopo ogni decisione o risposta del proprietario, ogni ruling, ogni trappola trovata, ogni fine task o parte. La compattazione arriva senza preavviso.
- **Solo ciò che non sta altrove.** Design, piani, README degli strumenti e registri hanno già il loro posto: qui si rimanda a loro.
- **Le regole hanno la data**; vale la più recente, quelle superate stanno in fondo a `regole.md`.
- **Commit** solo di questi file, con i percorsi espliciti (`git commit -F - -- docs/memoria/<file>`), poi il push. Prima del commit il controllo dei nomi di `regole.md` ("Cosa non scrivere") non deve trovare niente.

## Dove siamo (25/12, 16:16 UTC)

**La 4p-3 "L'arte del pesante" è finita e sta su `main`** (`ee948df`, 25/12, 04:42 UTC; CI verde, corsa 51726383779, con i jar). L'ultima richiesta di lavoro del proprietario è del 25/12, 09:21 UTC: "Lavora fino al 80% sta settimana" (quella di prima, del 24/12: "Procedi e lavora fino al 70% di uso").

- **Che cosa dà**: il pesante ha la grafica vera nei quattro stati d'usura, con gli occhi rossi e la cella accesi; la telecamera da fuori sta a 6 blocchi; il pilota si accovaccia con la tuta; su 1.20.1 secchi, barche, ninfee, bottiglie e pennello arrivano a 5,75 blocchi come gli altri clic. 516 JUnit e 318 test in mondo per variante, 16 sequenze nel client vero, 13 avvii di server dedicato. I controlli nuovi: `check_art.sh` con le impronte approvate, `tools/art/names.py`, `suit_reference.py`, `m4p3_shots.sh`.
- **Le carte**: `docs/archivio/m4p3-esecuzione/` sul ramo `archivio/m3c-fascicoli` (`a7b279c`), con i ruling M4p3-1…30 ed E1 e seguenti. La cartella del registro è cancellata; una copia sta nel blocco appunti (`registro-4p3-copia`). La checklist per il PC è `docs/test-in-gioco/m4p3-grafica-pesante.md`.
- **I rami**: `m4p3-arte` si ferma a `f8059f6` (`main` più i commit di memoria e di grafo dopo l'unione); da lì è nato il 25/12 `m4b2-verniciare`, il ramo della parte in corso.
- **Aspetta il proprietario, senza fermare niente** (25/12), queste domande (`mappa.md`, "Che cosa aspetta il proprietario"): con quale piano del servizio esterno è nato il modello da cui vengono l'elmo e altri dettagli del pesante; i due disegni della stazione, "1 A o B, 2 A o B" (consigliate A e A). Dalle 11:35 UTC anche le tre sull'ingresso animato (sotto, la 4e).
- **La parte in corso: la 4b-2 "Verniciare"**, sul ramo `m4b2-verniciare` (poi la 4e). Il progetto è il **§21 del design M4** (`5362a79`, corretto in `f68557e`, 25/12, 07:12 UTC): chi coordina ha accettato tutte le decisioni V1-V48 della ricognizione, e ha corretto le righe vecchie del design. Il **piano** è `docs/superpowers/plans/2026-12-25-m4b2-verniciare.md` (`55936b5`), dodici task.
  - La ricognizione (cinque letture e due verifiche) è nel repo, `docs/superpowers/specs/ricognizioni/2026-12-25-m4b2/` (`ac9a7ac`): `design.md` ha le decisioni, `prove.md` le tabelle dei test e degli scatti che il piano userà.
  - Le anteprime (`002d495`, `docs/superpowers/specs/anteprime/2026-12-25-m4b2/`) sono andate al proprietario il 25/12 alle 06:17 UTC, con due scelte: il velo sul predefinito quando non c'è nulla da dipingere (1 A) o nessun velo (1 B); il tratteggio nella casella di uno slot che il preset non tocca (2 A) o il fondo scuro (2 B). Finché non risponde si costruisce con la B in tutti e due i casi.
  - Tre lettori indipendenti hanno controllato il §21 (32 rilievi, tutti accolti o già a posto nel piano). Il più serio: un file dei preset rovinato che non si può spostare, con la copia precedente buona, avrebbe fatto ripartire da vuoto e sovrascrivere la copia. Ora i cinque casi stanno in una tabella (§21.5, punto 7).
  - Il registro dell'esecuzione sta in `.superpowers/sdd/2026-12-25-m4b2-verniciare/progress.md` (fuori dal repo): che cosa è partito, i ruling, i commit.
  - **I Task da 1 a 10 sono chiusi**, tutti con la revisione pulita: 1 strumenti (`95681c7`, `be227fd`, `467bc4f`, `db1d0d3`), 2 core (`45da7ce`), 7 file dei preset (`144071b`), 3 conto delle tinte e vista (`08ffc3c`), 5 regole della schermata (`512d6fb`), 4 dipingere sul server (`dec21ee`), 6 tavolozza e colore in prova (`0e8ffcb`), 8 preset sul server (`565d5ed`), 9 righe dei preset (`c6e276f`, `ec62269`), 10 sequenze nel client vero (`8ea605b`, `50cc038`, `b17e08a`, `d7c6029`). Adesso 588 JUnit e 353 test in mondo per variante. Le note minori e i ruling sono in `final-review-rulings.md`, accanto al registro.
  - **L'ondata unica di correzioni è chiusa** (`c4e697d`..`0b3b3dd`, undici commit; ri-revisione pulita, nove rilievi su nove). Nel codice un minore solo: il suggerimento di "applica" copriva il numero delle tinte che mancano. Negli strumenti il rilievo serio: mezza tuta non dipinta passava tutti i controlli; adesso la vernice si misura pezzo per pezzo. 589 JUnit e 353 test in mondo; `m4b_shots.sh` ha 21 scatti e 22 controlli.
  - **Il Task 12 è chiuso** (`8c930b2`..`dbc73c9`): la checklist `docs/test-in-gioco/m4b-riparare-verniciare.md` (52 passi, i nuovi dal 26), README, compatibilità, grafica e design §22. La revisione ha fatto anche da ultima lettura dei documenti (Ruling P15): nessun rilievo critico o importante, due minori di parole, che entrano con il commit degli scatti.
  - **Il Task 11 è chiuso** (`aa0dafc`, 16:14 UTC): dodici sequenze nel client vero, due scatti con i colori suoi e quattro server dedicati, tutti con uscita 0, nessun controllo fallito e nessun avviso nei log. Gli scatti di riferimento della stazione sono rifatti (ventiquattro) e otto sono nuovi, guardati da chi coordina: fuori dalla parte nuova della schermata non cambia niente.
  - **Adesso la chiusura** (§"Fine del pezzo" del piano, `come-si-fa.md` "Fine di una parte"): verifica finale sulla testa del ramo, CI verde, avanti veloce di `main`, memoria, archivio, messaggio al proprietario. Se la compattazione arriva a metà, il registro dice a che punto è.
  - **La 4e "Animazioni" è preparata** (25/12): la ricognizione è nel repo (`bca4042`), `docs/superpowers/specs/ricognizioni/2026-12-25-m4e/`, con l'indice, il giudizio di chi coordina e la proposta (`proposta.md`: la posa la calcola la mod, niente controllori della libreria). Le anteprime in movimento (`docs/superpowers/specs/anteprime/2026-12-25-m4e/`) sono andate al proprietario alle 11:35 UTC, con tre domande: telaio di oggi A o B, pesante A o B, se si muove anche l'uscita. Il movimento non entra nel gioco senza il suo sì. La prova da buttare parte dopo l'azzeramento del 31/12 (Ruling P8 e P15). Il primo task porta con sé i rimedi rimandati della 4p-2 (design del pesante §13, "chi riapre"): l'attimo senza tuta all'ingresso, `Handouts`, `PortalArrival` (Ruling P7). Gli script delle anteprime stanno in `.superpowers/sdd/m4e-preparazione/script/` (fuori dal repo).
  - Gli script di lavoro stanno in `modelli/`, accanto al registro; `verifica.sh <checkout> <log> <JUnit> <in mondo>` prova una copia intera sulle quattro varianti, in circa tre minuti. Lo script del server dedicato adesso è nel repo, in `tools/server/`.
  - Due task con le loro revisioni costano circa 0,01 del contatore: si aprono implementatori nuovi fino a circa 0,78 (Ruling P6), e ci si ferma vicino a 0,80.

**La 4p-2 "Fabbricarlo, e la stazione" è finita e sta su `main`** (`465d185`, 24/12, 20:39 UTC; CI verde alle 20:45, corsa 51663288651, con i jar).

- **Che cosa dà**: il pesante si fabbrica, si piazza anche sulla stazione, che lo mostra intero e ci lavora; protegge, consuma e rallenta per tre, con tre numeri nella config; dentro il pesante niente zoom della velocità; luci spente senza cella o a zero, per i due telai; si rientra a cella vuota e chi arriva da un'altra dimensione non resta nel pavimento. 502 JUnit e 316 test in mondo per variante, 48 sequenze nel client vero, 17 avvii di server dedicato.
- **Le carte**: `docs/archivio/m4p2-esecuzione/` sul ramo `archivio/m3c-fascicoli` (`bc13234`). La cartella del registro è cancellata; una copia sta nel blocco appunti (`registro-4p2-copia`). La checklist per il PC è `docs/test-in-gioco/m4p2-pesante-banco-e-stazione.md`.
- **I rami**: `m4p2-banco` si ferma all'unione; da `main` è nato `m4p3-arte`, della 4p-3.

**La 4p-1 "Dentro e fuori dal pesante" è finita e sta su `main`** (`383a0e4`, 22/12 alle 20:05 UTC, con il permesso del 17/12; la prima metà era arrivata a `8594e14` il 18/12).

- **Che cosa dà**: il pesante (0,8 x 4,95 blocchi) che si indossa, si parcheggia, si raccoglie e si ritrova morendo; il pilota nella finestra; l'oggetto nel pugno e il braccio in prima persona (K 1,3); la testa al più 20 gradi in giù; la portata 5,75 sui blocchi e 4,5 sulle entità (le risposte del proprietario del 18/12). La grafica era un segnaposto. 481 JUnit e 296 test in mondo per variante.
- **Le carte**: archiviate in `docs/archivio/m4p1-esecuzione/` sul ramo `archivio/m3c-fascicoli` (`76ba73b`): registro con tutti i ruling e i Minor rimandati, brief, incarichi, rapporti, revisioni. La cartella `.superpowers/sdd/2026-12-11-m4p1-pesante-dentro-e-fuori/` è cancellata; una copia sta nel blocco appunti (`registro-4p1-copia`).
- **I rami**: `m4p1-pesante` si ferma a `43b0e26` (`main` più i commit di memoria scritti dopo l'unione); da lì è nato `m4p2-banco`. `m4-stazione` resta a `2de7530`.
- **Da mettere in ordine dopo la 4p-3**:
  - l'ultima delle **risposte del proprietario del 18/12** (design M4 §9): l'etichetta di uno dei due pulsanti "All", con la 4b-2;
  - la 4b-2 "Verniciare" e la 4e, che il proprietario ha messo dopo il pesante.
- **Rimandi aperti dalla 4p-1**: li hanno chiusi la 4p-2 e la 4p-3, salvo quelli per le parti dopo, che stanno in design del pesante §13 e §15.
- **Cose di prima che servono ancora**: l'ultima parte prima del pesante è la 4b-1 (`docs/archivio/m4b1-esecuzione/`, riporti nel design M4 §20); gli esiti degli spike del pesante sono nel design §10; il grafo in `graphify-out/` lo aggiorna e lo committa chi coordina dopo ogni task, a parte (file di istruzioni alla radice del repo).
- **Aspettano il proprietario**: gli esiti delle checklist PC (nessuno da M1; le nuove sono `m4d-grafica.md`, `m4b-riparare-verniciare.md`, `m4p1-pesante-dentro-e-fuori.md`, `m4p2-pesante-banco-e-stazione.md` e `m4p3-grafica-pesante.md`, con i jar della CI di `main`), le domande più vecchie di `mappa.md`.
- **Limite**: tetto 0,80 ("Lavora fino al 80% sta settimana", 25/12, 09:21 UTC, `regole.md`; prima 0,70, del 24/12); azzerato il 24/12 alle 16:00 UTC, 0 alle 16:01 (sonda piccola, senza la finestra di cinque ore), 0,26 alle 20:03, 0,32 alle 20:56, 0,35 alle 21:48, 0,37 alle 22:32, 0,41 alle 23:40, 0,44 alle 00:06, 0,45 alle 00:31, 0,47 alle 01:10, 0,50 alle 02:04, 0,53 alle 02:38, 0,55 alle 03:23, 0,56 alle 03:52, 0,57 alle 04:04, 0,60 alle 04:38, 0,62 alle 06:10, 0,63 alle 06:43, 0,64 alle 07:13, 0,65 alle 07:53, 0,66 alle 09:00 0,67 alle 09:34, 0,69 alle 10:05, 0,70 alle 11:02, 0,71 alle 11:36, 0,72 alle 12:23, 0,74 alle 14:03, 0,76 alle 14:46 e alle 15:21, 0,77 alle 16:13 del 25/12 (nella 4b-2 circa 0,01-0,02 all'ora); il prossimo azzeramento il 31/12 alle 16:00 UTC.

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
