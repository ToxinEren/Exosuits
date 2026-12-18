# Memoria dell'assistente

Regola del proprietario (3/12): la compattazione del contesto fa perdere i dettagli, quindi l'assistente tiene in questi file MD le regole, le conoscenze acquisite e lo stato del lavoro.

## Quando leggerla, quando scriverla

- **Dopo ogni compattazione** o a ogni ripresa del lavoro, prima di agire: questo file, poi `regole.md` (dove stanno anche le regole di sicurezza: limite, ore da `date -u`). `come-si-fa.md`, `trappole.md` e `mappa.md` quando servono.
- **Scrivere subito**, non alla fine: dopo ogni decisione o risposta del proprietario, ogni ruling, ogni trappola trovata, ogni fine task o parte. La compattazione arriva senza preavviso.
- **Solo ciò che non sta altrove.** Design, piani, README degli strumenti e registri hanno già il loro posto: qui si rimanda a loro.
- **Le regole hanno la data**; vale la più recente, quelle superate stanno in fondo a `regole.md`.
- **Commit** solo di questi file, con i percorsi espliciti (`git commit -F - -- docs/memoria/<file>`), poi il push. Prima del commit il controllo dei nomi di `regole.md` ("Cosa non scrivere") non deve trovare niente.

## Dove siamo (18/12, 08:31 UTC)

**Ripreso il 17/12 dopo l'azzeramento** ("riprendi" del proprietario alle 16:03 UTC; limite a 0 alle 16:04, prossimo azzeramento il 24/12 alle 16:00 UTC). Il contenitore del 16/12 c'è ancora (il ramo locale, il blocco appunti), ma `.superpowers/` è perso.

- **Graphify fatto** (`regole.md`, 16/12 e 17/12): la skill di progetto, gli hook e il file di istruzioni alla radice del repo (`b476a32`, `4dccb09`); il grafo committato su richiesta del proprietario (`97f41a2`), senza cache, manifesto e stato della build; lo script di setup lo costruisce solo se manca. Il file di istruzioni del repo dice anche dove sta questa memoria, e che il grafo lo aggiorna chi coordina dopo ogni task.
- **`main` è avanzato a `b8316ee`** il 17/12 (prima `a8d1235`): solo documenti, graphify e il grafo, nessun file di codice, con il permesso del proprietario per quel comando preciso (il classificatore l'aveva fermato due volte, `trappole.md`). Così ogni sessione cloud e il pull del proprietario hanno graphify, il grafo e questa memoria. La 4p-1 arriverà su `main` con l'avanti veloce a fine parte, come sempre.
- **Task 1a, 1b e 1c chiusi** (`d8372b4..cafec5d`, `650848b..3dcd7dc`, `9a0a97d..35dd0bc`; revisioni pulite; i Minor rimandati e i ruling sono nel registro). Il grafo si aggiorna dopo ogni task.
- **Task 1d chiuso** (`6f3bb47..381e2ff`; revisione: spec ✅, Approved, un Important imposto dal piano tenuto con il ruling T1d-3, cinque Minor rimandati; il grafo aggiornato, `5e93b16`): il cancello del pesante passa nel client vero sulle quattro varianti, dopo le decisioni D1-D5 di chi coordina (registro; testo intero in `task-1d-decisioni.md`): gli scatti della cella con l'interfaccia, quelli indossati a beccheggio 36, la sagoma con i piedi entro 4, il rientro di 0,05 px del segnaposto contro lo sfarfallio (design §4.5, `a3167ea` e `07107e3`). I riporti per i task dopo (5, 9, 10, revisione finale) sono in fondo al registro. **Task 2 chiuso** (`39d0ba6..fa23eca`, 462/287; revisione pulita, quattro Minor rimandati, ruling T2-1 nel registro). **Task 3 chiuso** (`00b5380..961e957`, 462/290). **Task 4 chiuso** (`4638590..9b04077`, 462/295; revisione pulita, due Minor alla revisione finale). **La prima unione** (ruling U-0 e U-1 nel registro): due task in più, 4u-a (m4p1_shots.sh e le dieci sequenze sulle quattro varianti, il server dedicato, otto scatti di riferimento; circa tre ore) e 4u-b (la prima checklist, le checklist vecchie, README e tools/README, §11 del design), con una revisione sola; poi la revisione finale in due per area, un'ondata di correzioni, la verifica di chi coordina, la CI e l'avanti veloce di `main` (permesso del proprietario). Brief e incarichi nella cartella del registro. **La prima metà della 4p-1 è su `main`** (18/12, 06:13 UTC: avanti veloce da `b8316ee` a `8594e14`, con il permesso del proprietario del 17/12; il classificatore non l'ha fermato). Verificata: le revisioni dei task, quella dei 4u e la finale in due per area, un'ondata di correzioni (`52caa32`, `8c3dada`) con la ri-revisione pulita; la verifica di chi coordina sull'HEAD (462 JUnit e 295 test in mondo sulle quattro varianti, i controlli); la CI verde; le dieci sequenze, `m4p1_shots.sh` e il server dedicato sulle quattro varianti (4u-a). Checklist PC nuova: `docs/test-in-gioco/m4p1-pesante-dentro-e-fuori.md`. I ruling (D1-D5, T1a..T2, U-0..U-7) e i Minor rimandati alla seconda metà sono nel registro; i riporti per le parti dopo in design §11. **Prossimo: la seconda metà, Task 5-10** (il segnaposto intero e il pilota, l'oggetto in mano e il braccio in prima persona, la portata, il percorso nel client vero, sequenze e scatti, testi e checklist), poi la seconda unione con lo stesso permesso. Tetto di questa settimana 0,90 (nessun implementatore nuovo sopra circa 0,85). **Task 5 chiuso** (`9212c74..ae96826`, 466/295; revisione: un Important, le strisce al polso del pesante piazzato visto da dietro, corretto in un giro, `97e0eab`, con la ri-revisione pulita; ruling T5-1..T5-4 e Minor rimandati nel registro; design §4.5 riscritto da chi coordina, `77f3153`: i sette piani rientrati e le coppie che restano; grafo `ed4fe57`). **Task 6 in partenza** (l'oggetto in mano, il braccio in prima persona e la testa della tuta; BASE il commit di questa memoria; incarico `task-6-incarico.md`). Limite 0,70 alle 08:31 UTC; il secondo contatore degli eventi a 0,78, cresce più in fretta del generale (`come-si-fa.md`, sonda): dopo il Task 6 si decide se ne sta un altro.

**16/12, 15:40 UTC: contenitore nuovo, limite a 0,94** (sopra l'80%: consumi della settimana fuori da questa sessione). Il proprietario ha chiesto graphify nel repo (`regole.md`, 16/12) e ha scelto di farlo **dopo l'azzeramento**.
- Fatti già raccolti: il pacchetto PyPI è `graphifyy` (due y), versione 0.9.130 del 13/12/2026, 296 versioni dall'aprile 2026, sorgente `Graphify-Labs/graphify` su GitHub; vuole Python 3.11.5 o più (qui 3.13). Installato senza errori in un venv di prova.
- Il comando `graphify`: `install [--platform P]`, `update <path>` (rifà il grafo del solo codice, senza IA), `hook install` (un hook git dopo ogni commit), `cluster-only --no-label` (senza nomi delle comunità fatti dall'IA). Documenti e immagini li legge l'IA: si fa il grafo del solo codice (`src/`, `tools/`). Da verificare prima: i flag di `install` per la skill di progetto e che cosa scrive il comando di graphify che lo collega all'assistente (una sezione nel file di istruzioni alla radice del repo e un hook nelle impostazioni del progetto: i nomi esatti sono nelle istruzioni dell'altra chat, nella conversazione del 16/12), il comando esatto per lo script di setup (provato qui, poi proposto con lo strumento dell'ambiente, che il proprietario approva), il contenuto di `graphify-out/` (niente percorsi personali) prima del commit.
- `.superpowers/` di prima è perso: il registro della 4p-1 si ricrea come qui sotto.

**Se alla ripresa la cartella `.superpowers/` non c'è** (contenitore nuovo):
- Il pre-flight è chiuso a `68406f7` e non si rifà: i 21 rilievi della revisione sono già nel piano (la revisione è costata circa 0,03 del limite). I ruling stanno nelle "Decisioni del piano", in fondo al piano, e nel design del pesante §10; quelli della preparazione degli spike sono riassunti in §10.
- `progress.md` si ricrea con la prima riga `# SDD ledger — plan: docs/superpowers/plans/2026-12-11-m4p1-pesante-dentro-e-fuori.md`, la seconda il rimando a questa memoria, e una riga che dice che i ruling P1-P15 (del pianificatore) e R1-R2 (della revisione) sono già nel piano.
- `contesto-comune.md` è il piano senza le sezioni dei task: a `68406f7` le righe 1-202 e 598-fine.
- Si perdono anche l'albero degli spike nel blocco appunti e il pacchetto: lo spike 5 allora non si fa, basta il cancello della 4p-2 (design §5.5); il prompt dello spike 5 va riscritto solo se il proprietario ricarica il pacchetto.
- `task-brief` funziona con i numeri con la lettera (`1a`, `1d`: provato l'11/12).

- Ramo `m4p1-pesante`, sul server: il pezzo 4p-1 del pesante, nato l'11/12 da `m4-stazione` a `2de7530` (cioè `main` più soli commit di documenti). Da qui la memoria sta su questo ramo, finché la 4p-1 non arriva su `main`. `m4-stazione` resta a `2de7530`: la 4b-2 lo riprende allineato a `main` (design del pesante §6.4). `main` è a `a8d1235` (avanti veloce della 4b-1, 11/12 alle 05:55 UTC, CI verde).
- **Ultima parte chiusa: M4 "4b-1, Riparare"**: riparare alla stazione ("Repair", "All: N", pagando con il ferro da barra, inventario e seconda mano), le risposte della stazione nella sua schermata (riga dei costi), il kit di riparazione da campo, la mod solo in inglese, le parole del comando di debug in inglese (`bare`, `scrap`, `off`).
  - Dieci task (il 9 e il 10 aggiunti durante); 443 JUnit e 281 test in mondo per variante; `m4a_shots.sh` e `m4b_shots.sh` (nove controlli ciascuno) e il server dedicato sulle quattro varianti; checklist PC `docs/test-in-gioco/m4b1-riparare.md` (25 passi).
  - Revisione finale in due per area (codice; strumenti e documenti), un'ondata di correzioni, il suo riesame; ruling B1-B20 e tre sull'ondata finale nel registro archiviato: `docs/archivio/m4b1-esecuzione/` sul ramo `archivio/m3c-fascicoli` (`3ec0454`).
  - Riporti nel design M4 §20; domande nuove 14, 15 e 16 in §9.
  - Rilievi minori rimandati al primo task che tocca quei file: ruling B20 e le righe `minor (deferred)` del registro archiviato (fra gli altri K1 e K2 per la 4b-2).
  - La cartella del registro è cancellata; una copia sta nel blocco appunti (`registro-4b1-copia`).
- **Ultracode spento** dal riavvio delle 00:12 UTC del 4/12: revisioni e lavori con agenti singoli, i prompt in un file (`come-si-fa.md`).
- **Prossima parte: l'exoframe pesante** (decisione del proprietario del 10/12, "Anticipalo", `regole.md`); dopo, la 4b-2 "Verniciare" (tavolozza, verniciatura, preset, costi nella riga dei costi, anteprima dei colori) e la 4e, dietro il suo spike.
  - Ricognizione `docs/superpowers/specs/ricognizioni/2026-12-10-pesante.md` (`c76318a`). Anteprime con la cella accesa in `docs/superpowers/specs/anteprime/2026-12-11-pesante/` (`232e882`), mandate l'11/12 alle 00:14 UTC: la grafica entra solo dopo il sì.
  - Design `docs/superpowers/specs/2026-12-11-exoframe-pesante-design.md`, verificato da tre agenti e corretto (`6bfecc6`): corporatura `FrameBuild` nello stato del telaio; il ciclo di un pesante piazzato già nel 4p-1; tre pezzi (4p-1 addosso, 4p-2 nel mondo, 4p-3 l'arte dopo il sì); cinque spike nel client vero prima del piano (il sesto solo se il proprietario chiede la telecamera più lontana).
  - Registro, prompt e rapporti della preparazione in `.superpowers/sdd/pesante-preparazione/` (`registro.md`).
  - Prossimo passo: gli spike, uno alla volta, in un clone a parte nel blocco appunti (`regole.md`, `come-si-fa.md`), poi il piano del 4p-1, con un ramo nuovo da `main` (`mappa.md`).
  - Spike 1 (GeckoLib disegna il modello del pacchetto): **passa** (11/12, 07:12 UTC). Risultati nel design §10.1 (`777c25e`); rapporto `.superpowers/sdd/pesante-preparazione/spike-1.md`, scatti in `<scratchpad>/spike-pesante-runs/`.
    - Il suo clone `<scratchpad>/spike-pesante` (staccato a `a8d1235`, mai committato) resta per gli spike 3, 4 e 5: ha S 3, il sollevamento 36 e i file del pacchetto con la cella accesa, gli strumenti non tracciati `tools/spike1/` e tre opzioni in più in `tools/client/client_shot.sh` (niente ombre, niente ondeggiamento della vista, niente effetti sul campo visivo). Un controllo "su `main`" lì si fa togliendo quelle tre righe, o da un checkout intatto.
  - Spike 2 (ingombro, occhi e portata, quattro varianti, l'esito letto sul server con RCON): **passa** (tornato l'11/12 alle 08:28 UTC). Risultati nel design §10.2 (`debea82`), con §3.4, §5.2 e §6.1 corretti; rapporto `spike-2.md`, corse in `<scratchpad>/spike-pesante-2-runs/`; il suo clone `<scratchpad>/spike-pesante-2` non serve agli altri spike. Ruling nel registro della preparazione: gli scarti di Fabric 1.20.1 misurano anche dagli occhi della posa corrente del client (a carponi il server misura da 1,10); il percorso dello spike sostituisce le distanze di §5.2.
  - Spike 3 (pilota nell'abitacolo e testa della tuta): **passa** (tornato l'11/12 alle 10:03 UTC). Risultati nel design §10.3 (`052fbb6`); rapporto `spike-3.md`, scatti in `<scratchpad>/spike-pesante-3-runs/`. Ha dato all'albero dello spike 1 la grandezza del pesante (`HEIGHT_SCALE` 2,75, `CULLING_MARGIN` 0,8), la regola del pesante, il limite della testa e i suoi interruttori (spenti per predefinito); ha creato `<scratchpad>/spike-main`, intatto a `a8d1235`, per i controlli su `main`. Quattro ruling nel registro della preparazione (S3-1..S3-4).
  - Spike 4 (braccio in prima persona e oggetto in mano): **passa** (tornato l'11/12 alle 11:03 UTC). Risultati nel design §10.4 (`2de7530`): impugnatura (0,75; 0; +0,75), K 1,3 senza spostamento, scelto come valore "intanto" con la domanda 11 nuova (il braccio è metà di quello di oggi). Rapporto `spike-4.md`, scatti in `<scratchpad>/spike-pesante-4-runs/`.
  - **Lo spike 5 è rimandato** a prima del piano della 4p-2 (design §5.5 e §6.4): serve solo alla 4p-2, il suo cancello rifà la prova sul segnaposto, e il limite va alla 4p-1. Il prompt `spike-5-prompt.md` resta pronto; l'albero dello spike 1 nel blocco appunti serve ancora a lui.
  - **Il piano della 4p-1**: `docs/superpowers/plans/2026-12-11-m4p1-pesante-dentro-e-fuori.md`, committato l'11/12 (`e4c7aef`) dalla bozza del pianificatore. Dieci task; si divide in due unioni dopo il Task 4; conti 443/281 → 481/296. Registro in `.superpowers/sdd/2026-12-11-m4p1-pesante-dentro-e-fuori/progress.md`, con i 15 ruling del pianificatore accettati (P1-P15).
  - Una revisione indipendente del piano (pre-flight in `preflight-tabella.md`, rilievi in `revisione-piano.md`, stessa cartella) ha trovato 21 rilievi, tutti accettati e applicati (`correzioni-piano.md`): piano corretto in `68406f7`, 635 righe. Il Task 1 è diviso in **1a** (corporatura sul server e tipo di entità), **1b** (disegno per corporatura e segnaposto), **1c** (configurazione dei mixin solo di Fabric), **1d** (il cancello nel client vero, sulle quattro varianti); conti 448/286, 458/286, 458/286, 458/286, poi i Task 2-10 come prima (481/296 alla fine). `contesto-comune.md` rigenerato. Il pre-flight è chiuso.
  - Ruling della revisione (registro, R1-R2): tutto accettato; `tools/log_allowlist.txt` cambia di due righe nel Task 1a (`No data fixer registered for heavy_exoframe`, solo su Fabric), con l'eccezione nel controllo di fine parte, come il mixin.
  - **Prossimo: il Task 1a**, dopo l'azzeramento: BASE la testa del ramo sul server allora, brief con `task-brief`, rapporto `task-1a-report.md`. I task 1a-1d non stavano prima dell'80% (un'ora di agente costa circa 0,04).
- **Aspettano il proprietario**: gli esiti delle checklist PC (da M1 non ne è arrivato nessuno; le nuove sono `m4d-grafica.md` e `m4b1-riparare.md`); le risposte aperte (`mappa.md`), con le domande 14, 15 e 16 del design M4 §9; il sì alle anteprime dell'exoframe pesante (11/12, 00:14 UTC), con le dieci domande del suo design (§3.12, mandate l'11/12): cella, occhi, aspetto, ingombro, portata, pilota dalla finestra, come si ottiene, quanto vale, telecamera, fonte del servizio esterno; e l'undicesima, aggiunta l'11/12 con le immagini dello spike 4: il braccio in prima persona (intanto K 1,3, metà di quello di oggi).
- **Limite settimanale**: 0,67 alle 13:29 UTC dell'11/12 (0,54 alle 08:29, 0,58 alle 10:07, 0,62 alle 11:10, 0,64 alle 12:03: con il lavoro di chi coordina un'ora di un agente costa circa 0,04). L'11/12 alle 14:00 UTC il lavoro si ferma: il Task 1a non sarebbe finito prima dell'80%; prossimo azzeramento il 17/12 alle 16:00 UTC. Ci si ferma all'80% (`regole.md`).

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
- **Il clone parte da `main`**, ma questa cartella e il piano in corso stanno sul ramo della parte finché non arriva l'avanti veloce (oggi `m4p1-pesante`).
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
