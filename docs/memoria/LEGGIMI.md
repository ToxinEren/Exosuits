# Memoria dell'assistente

Regola del proprietario (3/12): la compattazione del contesto fa perdere i dettagli, quindi l'assistente tiene in questi file MD le regole, le conoscenze acquisite e lo stato del lavoro.

## Quando leggerla, quando scriverla

- **Dopo ogni compattazione** o a ogni ripresa del lavoro, prima di agire: questo file, poi `regole.md` (dove stanno anche le regole di sicurezza: limite, ore da `date -u`). `come-si-fa.md`, `trappole.md` e `mappa.md` quando servono.
- **Scrivere subito**, non alla fine: dopo ogni decisione o risposta del proprietario, ogni ruling, ogni trappola trovata, ogni fine task o parte. La compattazione arriva senza preavviso.
- **Solo ciò che non sta altrove.** Design, piani, README degli strumenti e registri hanno già il loro posto: qui si rimanda a loro.
- **Le regole hanno la data**; vale la più recente, quelle superate stanno in fondo a `regole.md`.
- **Commit** solo di questi file, con i percorsi espliciti (`git commit -F - -- docs/memoria/<file>`), poi il push. Prima del commit il controllo dei nomi di `regole.md` ("Cosa non scrivere") non deve trovare niente.

## Dove siamo (10/12, 21:39 UTC)

- Ramo `m4-stazione`, sul server: è il ramo di tutta la M4. `main` è a `dcbd1f4` (avanti veloce della 4d luci, 4/12 alle 06:48 UTC). I commit della memoria venuti dopo stanno solo sul ramo, finché la parte dopo non arriva su `main`.
- **Ultima parte chiusa: M4 "4d luci"**, lo strato luminoso della tuta: cella, spie e vetro della visiera accesi al buio.
  - Con lei è finita la 4d.
  - Fascicoli: ramo `archivio/m3c-fascicoli`, cartella `docs/archivio/m4d-luci-esecuzione/` (`9c5ff39`).
  - Riporti nel design M4 §18.
  - La cartella del registro è cancellata; una copia sta nel blocco appunti (`registro-4d-luci-copia`).
- **Ultracode spento** dal riavvio delle 00:12 UTC del 4/12: revisioni e lavori con agenti singoli, i prompt in un file (`come-si-fa.md`).
- **Prossima parte: la 4b**, "Riparare e verniciare" (design M4 §6, riga 4b; valori "intanto" in §9). **Ordine nuovo** (10/12, "Anticipalo", `regole.md`): dopo la 4b-1 viene l'exoframe pesante (aggiunta al design, anteprime con la cella della schiena accesa, piano: `mappa.md`), poi la 4b-2 e la 4e, dietro il suo spike. La ricognizione dell'exoframe pesante è fatta (`docs/superpowers/specs/ricognizioni/2026-12-10-pesante.md`, `c76318a`): il pacchetto usa le 86 ossa della mod; armato è alto 4,92 blocchi a S 3 (il telaio di oggi 3,09); 116 cubi ruotati, che `tools/art` e il test della geometria oggi non ammettono; la corporatura nel codice non c'è; prima del piano sei spike nel client vero. Le anteprime con la cella accesa sono fatte con il visore della mod e mandate al proprietario l'11/12 alle 00:14 UTC (`docs/superpowers/specs/anteprime/2026-12-11-pesante/`, `232e882`); la grafica entra solo dopo il suo sì. Design scritto (bozza `docs/superpowers/specs/2026-12-11-exoframe-pesante-design.md`, `ce9a648`): la corporatura `FrameBuild` nello stato del telaio, un segnaposto del torso e un tipo di entità in più, un renderer per corporatura, l'arte dal generatore del pacchetto ripulito, sei spike, tre pezzi (4p-1 addosso, 4p-2 nel mondo, 4p-3 l'arte dopo il sì). Verificato (fatti, scettico, costruttore) e corretto con le decisioni C1-C15 di chi coordina (`6bfecc6`; registro, prompt e rapporti in `.superpowers/sdd/pesante-preparazione/`): il ciclo di un pesante piazzato (tipo di entità, uscita, morte, entrata, raccolta) sta già nel 4p-1; la corporatura viaggia in un bit libero di `station_view`; su Fabric 1.20.1 le due regole del server sulla portata. Prossimo: cinque spike nel client vero (il sesto solo se il proprietario chiede la telecamera più lontana), uno alla volta e non insieme ai lavori della 4b-1, poi il piano del 4p-1; col limite di questa settimana probabilmente dopo l'azzeramento del 17/12.
  - Primo task della 4b: le risposte della stazione coperte dalla sua schermata (design M4 §15).
  - Della 4b sono cotti nello sfondo della schermata (stile A approvato) solo i sei riquadri di `GuiMapTest.BACKGROUND_ONLY`; il riquadro del materiale, "Ripara" e "Tutto" li disegna il codice (ricognizione della 4b-1).
  - La 4b è grande: si divide in pezzi secondo il limite rimasto, ognuno con piano, revisione e unione propri (`regole.md`).
  - Si comincia da `come-si-fa.md`, "Una parte, dall'inizio alla fine".
  - **Cominciata il 4/12 alle 10:28 UTC**. Ricognizione fatta (`918b726`); aggiunta al design §19 con la domanda 14 di §9 (dove la stazione mostra le sue risposte: intanto nella riga dei costi), commit `193ab58` e `738cedf`. Verifiche di §19 fatte (rapporti `verifica-*.md` in `.superpowers/sdd/m4b-preparazione/`) e corrette (`12a4c24`, `2872b66`). **Piano**: `docs/superpowers/plans/2026-12-04-m4b1-riparare.md` (`1d9df8a`, `9b51c24`), otto task, conti finali 445 JUnit e 281 test in mondo. Registro: `.superpowers/sdd/2026-12-04-m4b1-riparare/progress.md`. Pre-flight fatto (50 righe, 11 ruling B1-B11 nel registro, che viaggiano negli incarichi dei task). **Task 1 chiuso** (le risposte della stazione nella riga dei costi, cancello nel client vero passato sulle quattro varianti): BASE `5420a4e`, commit `d12ac68` e `7364a08`, revisione pulita (due revisori, solo Minor). Conti: 418 JUnit e 257 test in mondo per variante. **Task 9 "Solo inglese"** (decisione del proprietario del 4/12, `regole.md`, design §19.7): BASE `91511f7`, commit `68dccff`, `55e4e3e`, `51e546a` (descrizione della mod in inglese) e `c22f660` (argomenti del comando di debug in inglese); revisione pulita dopo un giro di correzione: **Task 9 chiuso**. Conti: 416 JUnit e 257 test in mondo per variante. Ruling B12: da qui le chiavi nuove solo in `en_us.json`, JUnit 416 dopo il Task 9 e 443 alla fine. Ruling B14: le parole `nudo`, `rottame`, `via` del comando di debug diventano inglesi in un Task 10 da aggiungere al piano. Ferma dal 4/12 alle 16:58 UTC per il limite; **ripresa il 10/12 alle 16:02 UTC** (dopo un riavvio della macchina, stesso contenitore). **Task 10 chiuso** (`e4e046d` nel piano; commit `c3e1531` e `4645d56`: i comandi di debug sono `wear bare|scrap|off` e `place bare|scrap`; il punto B della checklist della 4d scrive ancora `rottame`, perché usa i jar di prima). **Task 2 chiuso** (commit `f758ba8`, revisione pulita; 421 JUnit e 258 test in mondo). **Task 3 chiuso** (commit `f6036db`, due revisori, solo Minor; 439 JUnit e 260 test in mondo). **Task 4 chiuso** (commit `e174972`, revisione pulita; 439 JUnit e 271 test in mondo). **Task 5 chiuso** (commit `973db18`, revisione pulita, sette Minor; 443 JUnit e 271 test in mondo; un ritaglio della schermata mandato al proprietario). **Task 6 chiuso** (il kit da campo: commit `d96e5fb` e `07d5a8c`, revisione pulita, tre Minor; 443 JUnit e 281 test in mondo). **Task 7** (gli scatti nel client vero sulle quattro varianti e il server dedicato) partito alle 21:39 UTC (BASE `01689b0`, il commit della memoria sopra `07d5a8c`), consegnato alle 22:51 (`6cce674`: sette controlli ok sulle quattro varianti, server dedicato a posto) e in un giro di correzione dalle 22:54: ruling B17 (il kit dentro la tuta con la farina d'ossa nella seconda mano, che lo stesso clic non deve usare) e B18 (l'icona della seconda mano sotto la schermata della stazione, che restava vecchia dopo il pagamento). Il giro è consegnato alle 23:46 (`779e3e1` e `2f810c5`: otto controlli ok sulle quattro varianti); la revisione (00:23 dell'11/12) ha chiesto un giro: L1 grave (la trasmissione del menu dell'inventario segnava come mandate anche le caselle dell'armatura, che il client sotto la stazione scarta: va mandata solo la casella della seconda mano) e L2 (il controllo `materiale` passava senza il numero); dopo due giri (`24f66ac` e `586cdd1`; poi `a53eec7` e `0c0f6d5` per N1, il ricordo della seconda mano nel menu dell'inventario, con il controllo `chiusura`) e due revisioni mirate il **Task 7 è chiuso** (nove controlli di `m4b_shots.sh` sulle quattro varianti; i Minor L3, L4, N2, N3 vanno all'ondata finale). **Task 8** (testi, documenti, checklist PC `m4b1-riparare.md`, riporti in §20) partito verso le 02:19 UTC dell'11/12 (BASE `d034712`, il commit della memoria che lo annuncia), consegnato alle 03:09 (`259590a`: la checklist `m4b1-riparare.md` di 25 passi, le note in testa alle checklist vecchie, i README, `compat.md`, §20) e chiuso dopo un giro (`957dc09`: il letto del passo 21 a portata con la tuta). **Tutti e dieci i task chiusi.** La revisione finale della 4b-1 è partita alle 04:08 UTC dell'11/12 in due, in parallelo (A il codice, B strumenti e documenti; prompt, pacchetti e rapporti `final-review-*` nella cartella del registro). Poi un'ondata di correzioni, la sua revisione mirata, l'avanti veloce di `main`, l'archivio `m4b1-esecuzione` e il messaggio al proprietario con i ruling. Le note per i task dopo sono nel registro: Task 7 (B1 del Task 1, J7 del Task 5, ruling B5, B15), Task 8 (A1 = B3 del Task 1, C2 del Task 9, E1 ed E3 del Task 2, J3, J5 e J6 del Task 5, D2 del Task 10, K3 del Task 6 e i casi del kit che vede solo un client vero, ruling B3, B6); per l'ondata finale K1 e K2 del Task 6. All'inizio: la ricognizione del codice per il primo pezzo, "4b-1 Riparare" (risposte della stazione nella schermata, chiavi della riparazione, riparare alla stazione, kit da campo). Il secondo pezzo, "4b-2 Verniciare", avrà tavolozza, verniciatura, preset, riga dei costi e anteprima dei colori. Un agente in sola lettura; prompt in `.superpowers/sdd/m4b-preparazione/`; rapporto in `docs/superpowers/specs/ricognizioni/2026-12-04-m4b1-codice.md`, da committare.
- **Aspettano il proprietario**: gli esiti delle checklist PC (da M1 non ne è arrivato nessuno; la nuova è `m4d-grafica.md`), le risposte aperte (`mappa.md`) e il sì alle anteprime dell'exoframe pesante (11/12, 00:14 UTC), con le dieci domande del suo design (§3.12, mandate l'11/12): le prime tre sono quelle delle anteprime (cella, occhi, aspetto), poi ingombro, portata, pilota dalla finestra, come si ottiene, quanto vale, telecamera, fonte del servizio esterno.
- **Limite settimanale**: 0,48 alle 02:19 UTC dell'11/12 (0,01 alle 16:03 del 10/12; da 0,05 a 0,07 l'ora con i lavori in corso); prossimo azzeramento il 17/12 alle 16:00 UTC. Ci si ferma all'80% (`regole.md`).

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
