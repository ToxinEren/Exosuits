# Come si fa

Procedure provate in questo progetto. Per i dettagli di build, controlli e client vero fanno fede i README in `tools/` e i Global Constraints del piano in corso. `<scratchpad>` è il blocco appunti della sessione (il percorso è nel prompt di sistema): non sopravvive a un contenitore nuovo. Quello di una sessione di prima, nello stesso contenitore, sta nella stessa cartella dei blocchi appunti, sotto il suo id.

## Sonda del limite settimanale

1. Con lo strumento remoto `send_message` si manda "ok" alla chat sonda `session_018Fcbc2w3geFEp2F8dzNvnF` (titolo "Sonda del limite (piccola)", creata il 22/12 con `create_session`; le sonde di prima, "sonda uso 2" e "sonda uso 3", non si usano più). Se il proprietario chiede che cos'è, una riga: serve a leggere il limite.
   - **La sonda consuma limite, e il suo contesto cresce a ogni messaggio.** "sonda uso 3" era arrivata a circa 514 mila token, e ogni sonda dopo più di un'ora li riscriveva tutti in cache solo per rispondere "ok": con il piano ridotto una sonda ha portato la finestra di cinque ore da 0,18 a 0,31 in tre secondi (19/12, 12:03 UTC). Quella nuova (modello piccolo, un `append_system_prompt` che le dice di rispondere solo "ok") costa circa 80 volte meno; se il suo contesto cresce, se ne fa un'altra. Gli eventi della propria sessione non si leggono (`elevated_session_untrusted_device`), e di `list_events` si chiede solo `rate_limit_event`: il tipo `result` riempie il contesto di chi coordina.
2. Si legge l'ultimo evento con `list_events(session_id=<quella>, kinds=["rate_limit_event"], limit=100)`:
   - `unifiedWindows.seven_day.utilization` è l'uso (0,30 = 30%);
   - `resetsAt` è l'azzeramento in secondi epoch (1796918400 = 10/12 alle 16:00 UTC);
   - `five_hour.utilization`, quando c'è, è la finestra di cinque ore (`trappole.md`);
   - `usageScopes.others.<id>.utilization`, con `at_limit`, è un secondo contatore settimanale, che il 18/12 è salito da 0,69 (07:03 UTC, generale 0,63) a 0,78 (08:31, generale 0,70) e poi è rimasto a 0,78 fino alle 10:33, mentre il generale passava da 0,70 a 0,74 con il lavoro di questa sessione: sembra contare consumi fuori da questa sessione (dedotto). Il tetto del proprietario resta sul generale; ma se questo contatore arriva a 1 il lavoro può fermarsi comunque, anche a metà di un task: chi coordina non fa partire un implementatore che lo porterebbe vicino a 1 (stima: un task costa sul generale da 0,05 a 0,10).
  - Dopo il cambio di piano del 18/12 (lettura delle 12:50 UTC) l'evento è di tipo `five_hour`: `unifiedWindows.five_hour.utilization` (la finestra di cinque ore, con il suo `resetsAt`) e `unifiedWindows.seven_day.utilization`, ripartito da 0; niente `fastWeeklyPace`, `usageScopes.others` vuoto. Si leggono tutte e due le finestre. L'ultimo evento con il piano di prima (12:00:33 UTC) era `allowed_warning`, con `surpassedThreshold` 0,75.
3. Con `kinds` il filtro si applica dopo aver letto la pagina, quindi serve `limit=100`: con 12 o 30 la pagina può non avere eventi. Subito dopo l'invio l'evento nuovo può non esserci ancora; si rilegge dopo un'altra azione.
   - Un evento nuovo esce al massimo ogni 5 minuti circa: prima si legge, e se l'ultimo ha al massimo 6 minuti si usa quello. L'ora dell'evento è il suo `created_at`, in UTC; il 4/12 gli eventi mostrano solo `seven_day`.
4. Quando sondare: prima di ogni nuovo implementatore, di un workflow e di un gruppo di agenti lanciati insieme. Il valore va scritto nel registro (`Budget probe: 0.31 at 23:00 UTC.`). Ogni "ok" dopo una pausa costa: mai a raffica.
5. Una parte costa circa 0,25-0,30 del limite (stime del 27/11 e del 3/12).
6. Una sonda archiviata, anche da altri, non risponde: `unarchive_session`, oppure una nuova con `create_session` e un prompt minimo; poi si aggiorna l'id qui.

## Una parte, dall'inizio alla fine

1. **Ricognizioni e verifica dei fatti**: un agente in sola lettura fa la mappa del codice, un altro prova in un clone a parte. Rapporti e patch di prova in `docs/superpowers/specs/ricognizioni/`; le patch non si uniscono.
2. **L'aggiunta al design** in `docs/superpowers/specs/`. Per la M4: un progettista, poi il controllo da costruttore (`builder-check-prompt.md` della skill brainstorming).
   - Se la strada non è mai stata provata, prima uno spike nel client vero: controllo negativo su `main`, la prova su 1.20.1-forge e 1.21.1-neoforge, la sequenza della parte prima per vedere che niente si rompe.
   - Lo spike poi si annulla (`git checkout -- <file>`, `rm` dei file nuovi, `git status` pulito). Restano solo i risultati, nel design.
   - L'aggiunta si verifica con tre agenti in sola lettura: "fatti" (ogni affermazione contro sorgenti, javap e scatti), "scettico" (come può rompersi), "costruttore" (le domande di chi costruisce dal piano). I risultati entrano con commit nuovi.
3. **Il piano** in `docs/superpowers/plans/`, in italiano, con la skill writing-plans. Si copia la testata del piano prima (forma in `mappa.md`).
   - Se lo scrive un agente: bozza in `.superpowers/sdd/<parte>-bozza/`. Chi coordina la legge tutta, a pezzi, la sposta in `plans/` e la committa con i percorsi.
   - L'incarico al pianificatore: solo l'ambito della parte, il primo task come cancello, i conti di partenza dei test, una build o un client alla volta, `EXO_ACCEPT_EULA=true`, niente nomi personali o di modelli, niente sotto-agenti.
   - La sua risposta: percorso e commit, un task per riga, i conti finali attesi, i conflitti col design con i ruling proposti.
   - Il primo task di una parte con cuciture mai provate è un cancello nel client vero (sotto).
   - Il piano si verifica come il progetto, prima di costruire (25/12, 4e): due agenti in sola lettura, uno sul codice e uno sugli strumenti e la copertura, con le affermazioni del piano numerate da smentire contro codice, jar e scatti veri. Quindici rilievi veri, quattro dei quali avrebbero fermato l'esecuzione, per circa un centesimo di contatore. Vale anche come controllo preliminare.
4. **Esecuzione** con la skill subagent-driven-development, come sotto.
5. **Gli ultimi task**: le sequenze del client e gli scatti di riferimento sulle quattro varianti, il server dedicato sulle quattro varianti, la checklist PC, le note in testa alle checklist vecchie.
6. **Fine della parte**: sezione "Fine di una parte".

## Esecuzione di un piano (subagent-driven-development)

- **Script e testi**: la cartella della skill si trova con `find / -type d -path '*subagent-driven-development/scripts' 2>/dev/null`.
  - Script: `sdd-workspace PLAN`, che crea la cartella del registro (solo con `plan-path`) e ne stampa il percorso; `task-brief PLAN N`; `review-package PLAN BASE HEAD [OUTFILE]`. Questi tre accettano `-C DIR`. `sdd-repo` stampa la radice del repo che usano.
  - `task-brief` stampa una frase (`wrote <file>: N lines`), non il solo percorso: il brief è `task-N-brief.md` nella cartella del registro.
  - **Il titolo del piano non comincia con "Milestone N"**, "Parte N" in inglese o simili ("Phase", "Part", "Stage"…): `task-brief` lo prende per un gruppo di task e lascia fuori dal brief tutta la testata, vincoli compresi, senza dirlo (visto il 25/12). Si guarda sempre che il brief abbia "Global Constraints".
  - Testi accanto: `implementer-prompt.md`, `task-reviewer-prompt.md`, `re-review-prompt.md`.
  - In `references/`: `fix-loop.md` (va riletto prima di ogni giro), `handling-reports.md`, `cannot-verify.md`, `final-review.md`, `preflight.md`, `resuming.md`, `batching.md`.
- **La cartella del registro** è `.superpowers/sdd/<piano>/`, ignorata da git. Contiene:
  - `progress.md`, il registro, scritto da chi coordina: prima riga `# SDD ledger — plan: <piano>`, seconda il rimando a questa memoria;
  - `contesto-comune.md`, il piano senza le sezioni dei task, da rigenerare a ogni modifica del piano (lo scrive chi coordina);
  - `task-N-brief.md`, `task-N-report.md`, `task-N-dispatch.md`;
  - i pacchetti di revisione.
- **Pre-flight** (`preflight.md`), prima del Task 1: nel registro una tabella con una riga per ogni coppia di task che condividono un file o un'interfaccia, e una per task sulla sua coerenza. Ogni conflitto diventa un ruling prima del Task 1; la tabella si rifà dopo ogni correzione del piano.
- **Prima di ogni implementatore**:
  - si ricontrolla il brief contro il codice e il design;
  - la sonda del limite, poi BASE = `git rev-parse HEAD`, scritto nel registro. Mai ricavarla dopo come HEAD~1: un task può fare più commit.
  - L'incarico completo si prepara in `task-N-dispatch.md` mentre gira la revisione del task prima.
- **L'implementatore** (uno alla volta):
  - legge solo il suo brief e `contesto-comune.md`, mai il piano intero; lavora sul ramo, committa e non pusha; rapporto completo nel file, risposta breve;
  - lascia veri i documenti: le righe che descrivono il comportamento vecchio si correggono nello stesso task, anche fuori dai suoi file (ruling P16 e P18 della 4a-1);
  - a un passo del brief che non può funzionare come scritto dà la correzione più piccola che ne tiene l'intento, scritta nel rapporto sotto "Scostamenti dal brief".
  - Mentre lavora, una correzione che tocca i suoi file gli arriva con SendMessage al suo id: la riceve in coda.
- **Alla consegna**, prima del push: firma (`gpgsig` = 1), identità dell'ambiente, le due righe di attribuzione, albero pulito, PNG senza chunk di testo e di data (`tEXt`, `iTXt`, `zTXt`, `eXIf`, `tIME`), nessun nome vietato né dato personale nelle righe aggiunte. Poi il push, subito.
- **Rapporto non DONE** (`handling-reports.md`): le preoccupazioni di correttezza si correggono prima della revisione, dallo stesso implementatore (SendMessage al suo id) e con un ruling. Le osservazioni vanno al revisore.
- **Task a cancello** nel client vero: se un controllo fallisce, l'implementatore si ferma e committa con "client: <cosa> NON passata su <varianti>: in attesa di una decisione". Chi coordina guarda le prove e decide con un ruling.
- **Revisione di un task**:
  - Due lenti indipendenti, per esempio spec e qualità, e misure e rischi.
  - Poi due confutatori per ogni problema Critical o Important. Eccezione: un problema di documentazione che chi coordina può confermare da sé confrontando due testi si conferma senza confutatori, scrivendolo nel registro (4d luci, Task 2, B1).
  - Ogni revisore riceve brief, rapporto, pacchetto, i Global Constraints copiati alla lettera e i ruling che lo riguardano. Sola lettura, niente sotto-agenti, niente suite rifatte.
  - Il pacchetto si costruisce solo sui file del task (`-- tools/` o i percorsi del task), senza i commit di documenti di chi coordina. `review-package` non prende percorsi: lo si fa a mano con le sue tre parti, `git log --oneline`, `git diff --stat` e `git diff -U10` su `BASE..HEAD -- <percorsi>`.
  - Con il Workflow spento le lenti sono agenti singoli in background, con il prompt in un file (`task-N-reviewer-A-prompt.md`, `-B-`).
- **Smistamento** (fix-loop.md):
  - I Minor vanno nel registro come `Task N: minor (deferred): …` e non entrano nel giro di correzione. Li smista la revisione finale.
  - Un problema in conflitto col testo del piano lo decide chi coordina, con un ruling nel registro prima di agire. Si corregge il piano per i task ancora da fare e si rigenera `contesto-comune.md` (così dalla 4d luci, ruling P17 e P18; nella 4c il piano non si toccava). Il testo di un task già eseguito non si ritocca.
  - Il design si corregge subito: è il riferimento dei revisori.
  - Ogni voce "non si può verificare dal diff" si chiude da sé o entra nel giro.
- **Giro di correzione**:
  - Giri 1-3: si riprende lo stesso implementatore (SendMessage all'id) con i problemi copiati alla lettera, sempre con `file:riga`. Non si escludono intere categorie di file.
  - Giri 4-5: un implementatore nuovo sullo stesso modello, il grande, allo sforzo più alto, con "ora è tuo" (ruling della 3c-1).
  - Un giro di molti turni brevi può andare a un implementatore nuovo se quello originale ha un contesto enorme (ruling G8 della 4d grafica).
  - Ogni giro finisce con una ri-revisione mirata, con il pacchetto da FIX_BASE, la testa vista dalla revisione prima.
  - Al quinto giro si decide da sé, con un ruling per ogni voce aperta.
- **Righe fisse del registro**:
  - `Ruling Pnn: <cosa> — <perché> — <costo se sbagliato>`
  - `Task N: dispatched <data> ~<ora> UTC (BASE <sha7>, implementer on the large model, …)`
  - `Task N: minor (deferred): <una riga>`
  - `Task N: fix round R/5 (<X> addressed, <Y> open — …; commits a..b)`
  - `Task N: complete (commits <base7>..<head7>, review clean)`
  - `Task N: implementer id <id> (resume it for fix rounds 1-3)`, subito dopo il lancio
  - `Task N: implementer returned <stato> <ora> UTC (commit <sha7>, …)` e `Task N: review dispatched/returned …`
  - `Budget probe: <valore> at <hh:mm> UTC` (l'ora del `created_at` dell'evento)
  - L'ora si scrive dopo il fatto, presa da `date -u` o da `gh run list`. Il ritorno di un agente: `date -u` appena arriva la notifica, oppure l'ora del lancio più il `duration_ms` della notifica; mai a stima.
- **Note per i task dopo**: si scrivono subito nel registro e si copiano nell'incarico quando quel task parte.
- **Il grafo di graphify** (dal 17/12, `regole.md`): dopo ogni task chiuso chi coordina lo rifà con `graphify update .` e lo committa a parte (solo i file tracciati di `graphify-out/`), prima di fissare la BASE del task dopo. Se nel checkout ci sono file a metà, lo costruisce in una copia pulita del ramo in una cartella chiamata `exosuits` (il resoconto porta il nome della cartella e la data) e copia i file. Nell'incarico di ogni implementatore: non lanciare `graphify update .` e non toccare `graphify-out/`.
- **Unità senza piano** (anteprime, un'integrazione di un solo task): la cartella si crea a mano, `.superpowers/sdd/<unità>/` con `progress.md` e il brief. La revisione del task vale anche come revisione finale. A `review-package` si passa un piano esistente e l'OUTFILE nella cartella dell'unità.

## Fine di una parte

1. **Revisione finale** di tutto il ramo:
   - pacchetto da MERGE_BASE (`git merge-base origin/main HEAD`, con `origin/main` allineato) a HEAD, senza `docs/superpowers` e senza PNG;
   - modello grande, testo `requesting-code-review/code-reviewer.md` (`find / -path '*requesting-code-review/code-reviewer.md' 2>/dev/null`);
   - istruzioni in `final-review-dispatch.md`, con le righe "minor (deferred)" e i ruling. Per ogni Minor il revisore dice "fix before merge", "can stay" o "obsolete".
   - Con un pacchetto oltre circa 1 MB (la 4b-1 ne aveva 1,25), due revisori in parallelo per area, ognuno col suo pacchetto: il codice; strumenti e documenti. Ha funzionato: nessun doppione, ognuno ha smistato i Minor della sua area.
   - Dalla 4b-2 la rilettura di codice e strumenti e l'ondata vengono **prima** delle corse finali: un difetto in `src/` le farebbe rifare tutte. Le stesse corse fatte in anticipo, con le macchine ferme, trovano presto i guasti degli script. Con il contatore vicino al tetto l'ultima lettura dei documenti la fa il revisore dell'ultimo task (Ruling P15).
   - Un rilievo si verifica prima di correggere, anche se minore: nella 4b-2 una durata data per sbagliata era giusta ("fatto in N s" è solo `client_shot.sh`; la sequenza intera va da "posto preso" a "posto lasciato").
2. **L'elenco deciso** è un ruling e va in `final-fix-brief.md`. Un'ondata sola, a un agente nuovo con tutto l'elenco, poi una ri-revisione mirata. I Minor nati dall'ondata vanno al primo task della parte dopo.
3. **Verifica di chi coordina** sull'HEAD esatto, in background, in un solo log:
   - build e `collectJar` delle quattro varianti, conti JUnit, `check_sources`, `check_jars`, `check_data`, `check_art`, i selftest di `arm_measure.sh`, `client_shot.sh` e `measure_lib.sh`, `run_gametests.sh`;
   - albero pulito, nessuna modifica a `tools/log_allowlist.txt` e ai mixin rispetto a `main`, oltre a quelle che il piano nomina.
   - Si guardano le uscite (tutte 0) e le quattro righe `OK <variante>: N test obbligatori passati, nessun avviso fuori elenco`, non la coda del log.
   - Client e server si rifanno solo se dall'ultima corsa sulle quattro varianti è cambiato codice che disegna.
   - **Le corse finali si confrontano con quelle del codice di prima**, fatte apposta prima di cominciare la parte: `modelli/confronta.py <dopo> <prima...> --fogli <cartella>` dice quanti pixel cambiano, scatto per scatto, e mette prima, dopo e differenza uno accanto all'altro (`trappole.md`, "Gli scatti che cambiano da soli"). Una variante intera (undici sequenze e il server) dura 50-55 minuti da sola, e sta in un comando in background (`corse.sh`), che vive al più due ore contando anche l'attesa del posto.
   - Gli script stanno nella cartella `modelli/` del registro (copia dell'ultima parte in `<scratchpad>/registro-4e2-copia/`): `corse.sh` fa le sequenze e i server uno dietro l'altro, con un diario; `scatti-riferimento.sh` copia nel repo gli scatti delle corse, senza metadati (poi si guardano); `verifica-finale.sh` fa tutto l'elenco in circa tre minuti e mezzo; `testa-finale.sh <sha verificato>`, se dopo sono cambiati solo testi, rifà i controlli leggeri sulla testa e prova che nient'altro è cambiato (un minuto e mezzo).
4. **CI verde** sull'HEAD (sezione "Build, controlli, client vero").
5. **Avanti veloce di `main`**: `git merge-base --is-ancestor origin/main HEAD`; `git push origin <sha>:refs/heads/main`, con qualche tentativo; `git fetch -q origin main:refs/remotes/origin/main` e controllo che `origin/main` sia `<sha>`; poi `git branch -f main origin/main` per il main locale.
6. **Archivio dei fascicoli** sul ramo `archivio/m3c-fascicoli`, che non si unisce mai a `main` (dalla 4p-2 lo fa `modelli/manda-archivio.sh`, prima senza `spingi` come prova):
   - `git fetch -q origin archivio/m3c-fascicoli:refs/remotes/origin/archivio/m3c-fascicoli`, poi `git worktree add --detach <scratchpad>/archivio-wt origin/archivio/m3c-fascicoli`.
   - In `docs/archivio/<parte>-esecuzione/`: `progress.md`, `contesto-comune.md` se c'è, brief, rapporti e revisioni dei task, i file `final-*`. Non i pacchetti `.diff`: si rifanno da git.
   - Un `LEGGIMI.md`: di quale piano sono le carte, "Questo ramo non si unisce a `main`", che cosa c'è. Modello: `docs/archivio/m4a2-esecuzione/LEGGIMI.md`.
   - Prima si ripuliscono il nome del proprietario in ogni sua forma, i nomi dei modelli e dei fornitori, il nome dell'assistente sul PC, i percorsi del blocco appunti e i link delle sessioni. Le righe di attribuzione diventano "(prima riga di attribuzione dell'ambiente)" e "(seconda riga di attribuzione dell'ambiente)".
   - Dopo le sostituzioni con sed si rilegge attorno alle righe cambiate; poi il grep dei nomi vietati.
   - Commit "archivio: fascicoli dell'esecuzione della parte <x> (<nome>)", `git push origin HEAD:refs/heads/archivio/m3c-fascicoli`, `git worktree remove`, e il ramo locale allineato (`trappole.md`).
   - Se gli script di `modelli/` sono cambiati si rinnova anche `docs/archivio/strumenti-di-lavoro/`, sullo stesso ramo, con `modelli/prepara-strumenti.py`: è l'unica copia che sopravvive al contenitore. Percorsi, attribuzioni e nomi vi stanno come segnaposti, e la prova è che `ripristina.py` ridia i file di partenza.
   - Poi si cancella la cartella del registro, tenendone una copia nel blocco appunti.
   - Il nome della cartella non deve esserci già (`git ls-tree --name-only origin/archivio/m3c-fascicoli docs/archivio/`): per la 4e `m4e-esecuzione`.
   - Prima del commit `git diff --cached --check`: le righe vuote in fondo ai brief e gli spazi prima di un tab nelle tracce di log citate lo fanno fallire; si tolgono, e il `&&` della riga del commit non deve far passare oltre un controllo fallito.
7. **Messaggio al proprietario**, in italiano:
   - che cosa fa ora il gioco, il commit su `main`, come è stato verificato, la checklist da provare sul PC;
   - tutte le decisioni prese: le righe Ruling, ognuna col costo se sbagliata, anche quelle sulle voci non verificabili. Si raccolgono prima di cancellare la cartella;
   - i limiti accettati, le domande aperte, il passo dopo.

## Git in questo ambiente

- **Avviso del server**: il push stampa "This repository moved" (il repo ha cambiato maiuscole). È innocuo.
- **Push**: `git push origin <sha>:refs/heads/<ramo>` (o `HEAD:refs/heads/<ramo>`), poi la verifica con `git ls-remote origin refs/heads/<ramo>`.
- **Riferimento locale vecchio**: il remote non ha la refspec di fetch, quindi dopo un push `origin/<ramo>` resta vecchio e l'hook di stop dice "unpushed commits".
  - Controllo: `git ls-remote origin <ramo>`.
  - Allineamento: `git fetch -q origin <ramo>:refs/remotes/origin/<ramo>`, che confronta anche col server; oppure `git update-ref refs/remotes/origin/<ramo> <sha>`.
  - Un semplice `git fetch origin <ramo>` non aggiorna il riferimento.
- **Firma**: `git log --format=%G?` dà N, perché manca `allowedSignersFile`. Si guarda l'intestazione: `git cat-file -p <sha> | grep -c ^gpgsig` deve dare 1.
- **Documenti di chi coordina** (piani, design, memoria): commit con i percorsi espliciti, `git commit -F - -- <percorsi>`, mai `git add -A`.

## Build, controlli, client vero

- **Fine di ogni task**: i comandi esatti sono nei Global Constraints del piano. In breve:
  - la build e il `collectJar` delle quattro varianti con `./gradlew --console=plain`;
  - il conto dei JUnit, uguale sulle quattro varianti: `cat versions/<v>/build/test-results/test/TEST-*.xml | grep -o '<testsuite [^>]*' | sed -E 's/.* tests="([0-9]+)".*/\1/' | paste -sd+ | bc`. Il piano lo scrive come N₀+k, con N₀ misurato alla BASE del Task 1;
  - `tools/check_sources.sh`, `check_jars.sh`, `check_data.sh`, `check_art.sh`;
  - i selftest di `tools/client/arm_measure.sh`, `client_shot.sh` e `measure_lib.sh` (la CI non li esegue);
  - `tools/run_gametests.sh` (il conto, come quello dei JUnit, lo dice la tabella del piano).
  - Un'esecuzione dei test è fresca se l'ora degli XML JUnit cade poco prima del commit.
- **Le quattro varianti**: 1.20.1-forge, 1.20.1-fabric, 1.21.1-fabric, 1.21.1-neoforge.
  - GeckoLib 4.8.4 su 1.20.1, 4.9.3 su 1.21.1.
  - Stonecutter: condizioni solo in `compat/impl/`, `platform/` e `compat/Ids.java`, nella forma `//? if >=1.21 {` … `//?} else {` `/*…*/` `*///?}`. Nei sorgenti è attivo il ramo `>=1.21`; il codice di 1.20.1 sta nell'else, commentato.
- **Client vero**:
  - Lo pilota `tools/client/client_shot.sh` con passi come `@attendi N`, `@scatto nome`, `@tieni w 0.8`, `F`, `F5`, `F3+t`.
  - Le sequenze `m3a…m4d_shots.sh` fanno scatti e controlli; le misure sono in `arm_measure.sh`, i verdetti e lo scheletro comune delle sequenze (esecuzione, avvisi, scatti, uscita) in `measure_lib.sh`. Una cartella vecchia senza `log-check.txt` ora fallisce anche in solo controlli.
  - Finestra 960×540, scala 2, `EXO_ACCEPT_EULA=true`. Quanto dura ogni sequenza: `tools/client/README.md`, "Quanto dura".
  - `M4D_SOLO_CONTROLLI=1` rifà i controlli su una cartella che ha già gli scatti. Così i controlli di una sequenza nuova si provano senza client, su copie di una cartella buona e di una sbagliata.
- **Il giocatore singolo e i suoni, nel cloud** (1/1/2027): si provano. Un mondo con il solo `level.dat` di un server di prova già girato (`mondo.py` lo mette in creativa con i comandi), il client avviato con `--quickPlaySingleplayer`, e OpenAL che scrive in un file invece di cercare una scheda audio (`ALSOFT_CONF` con `drivers = wave`). `solo2.py` lo pilota e scrive accanto a ogni passo il secondo dell'audio, `audio.py` trova gli attacchi dei suoni. Così si contano i suoni, si prova la pausa e si fa un video con l'audio. Fuori dal repo: `<scratchpad>/m4e2/t8/`, e dalla fine della 4e-2 nell'archivio degli strumenti.
- **Che cosa vede un altro giocatore** (1/1/2027): una patch da buttare mette nel mondo del client vero un giocatore finto che entra, esce, nuota e muore con un copione, e scrive a ogni fotogramma che cosa si disegna; `conta9.py` conta i fotogrammi fra un pacchetto e l'altro. Il clic del finto deve cadere a volte prima e a volte dopo il tick, altrimenti i difetti non si vedono. Nello stesso archivio.
- **Soglie degli scatti**: la metà del valore misurato su 1.21.1-neoforge, arrotondata per difetto alla decina e mai sotto 10. Va scritta in testa allo script con il valore misurato accanto, e ogni controllo dice il riquadro.
  - Ogni controllo deve rifiutare un'immagine sbagliata ma plausibile, non solo accettare quella giusta.
- **Scatti di riferimento**: nel repo solo questi, in `docs/test-in-gioco/<parte>-screenshot/<variante>-<scatto>.png`. Gli altri restano nel blocco appunti.
  - Senza metadati: `convert <sorgente>.png -strip -define png:exclude-chunks=date,time <destinazione>.png`, poi il controllo Python dei chunk del piano della 3d (Task 3, Step 2). Nessuno strumento in `tools/` lo fa.
  - Quando cambia una grafica che le parti vecchie mostrano, si rifanno i loro scatti di riferimento e si mette una nota in testa alle loro checklist.
- **I jar del gioco per `javap`** nascono con la prima build. Forge e NeoForge: `~/.gradle/caches/fabric-loom/minecraftMaven/net/minecraft/{forge,neoforge}-*-minecraft-merged/`; Fabric: `.gradle/loom-cache/minecraftMaven/net/minecraft/minecraft-merged-*/`, una cartella per versione. Conviene un collegamento per variante, `<scratchpad>/jar/<variante>.jar`. Prima di `javap`: `unset JAVA_TOOL_OPTIONS _JAVA_OPTIONS`.
- **Server dedicato** sulle quattro varianti: `EXO_ACCEPT_EULA=true bash tools/server/quattro.sh <cartella delle prove>`, 2-4 minuti per variante, dietro il posto pesante; una sola con `tools/server/server.sh`. `bash tools/server/prova.sh <cartella che non esiste>` prova lo script contro un server finto. Quando la config guadagna una chiave si aggiunge un passo a `VERSIONI` in `config_vecchia.py` e il file della versione di prima.
- **CI** (`.github/workflows/build.yml`): gira a ogni push, anche dei commit di sola memoria. JUnit, build e `collectJar`, GameTest, i controlli, e l'artefatto `redstone-exoframes-jars`.
  - Si legge con `gh run list -L 3` dalla cartella del repo, o `gh run list --branch <ramo>`, poi `gh run view <id> --json status,conclusion` a intervalli.
  - Su `main` si unisce solo con la CI verde.

## File nel Drive del proprietario

- La regola (che cosa si salva, quando) è in `regole.md`; l'id della cartella `exosuits` si trova cercandola per nome, e nel repo non si scrive.
- **Scaricare**: `download_file_content` con l'id del file. Un file binario finisce sul disco, nella cartella dei risultati degli strumenti, e la risposta ne dà il percorso: non passa dal contesto (provato il 24/12 con 4,1 MB). Poi lo si copia in una cartella nuova del blocco appunti e si controlla l'impronta prima di estrarlo.
- **Copiare** da un'altra sua cartella: `copy_file` con `parentId` e `title`; l'originale non si tocca. Si rilegge la cartella con `search_files` (`parentId = '<id>'`): nomi e `fileSize`.
- **Caricare** dal disco: `create_file` con `base64Content` uguale a `sha256:<impronta>:<percorso assoluto>`, `parentId` e `disableConversionToGoogleType`. Non ancora provato.

## Checklist PC

- Sono per l'assistente sul PC, che non ha seguito il lavoro, le segue alla lettera e non può fare domande. Dicono il ramo; i jar vengono dall'artefatto `redstone-exoframes-jars` dell'ultima corsa verde della CI su quel ramo.
- Sezioni: "Cosa c'è da vedere", "Cosa non c'è ancora (non è un errore)", "Già verificato nella sessione cloud", passi numerati con le caselle, "Cosa riportare", "Domande per il proprietario". Modello: l'ultima in `docs/test-in-gioco/`.
- Ogni passo va provato o ragionato: per ogni passo e ogni attesa si nomina la riga di codice che lo rende vero (design M4 §15, "Per i prossimi piani"). Scritta la checklist, un verificatore la controlla passo per passo sul codice.
- **I passi si provano anche nell'ordine della pagina**, ognuno dallo stato in cui lo lascia quello prima: tuta addosso o no, ora, posto, quante volte F1 e F5. Nella 4p-3 provati a gruppi, in un altro ordine, erano tutti giusti, e tre di fila guardavano nel posto sbagliato perché quello prima finiva con il pesante addosso (occhi a 4,455 invece di 1,62). La corsa in ordine dura tre minuti.
- Ciò che il cloud non può provare (il clic tenuto premuto, un'esplosione vera, i jar di produzione, una GPU vera) diventa un passo esplicito, che dice che nel client non è stato visto.
- Una vista promessa da un punto (che cosa si vede dopo un `/tp`, in terza persona, con un effetto, da spettatore) si prova nel client vero del cloud con una sequenza usa-e-getta prima di scriverla: calcolata a mente sbaglia (la tuta copre ciò che sta dietro di lei sull'asse della camera, la nebbia della cecità finisce a 5 blocchi e la camera in terza persona sta a 4). Dalla revisione del Task 3 della 4d luci.
- Le parole del gioco si prendono dal file della lingua, mai a memoria:
  - del gioco base: `/root/.gradle/caches/fabric-loom/assets/objects/9a/9a07b41ffeda89590e902b023c1f9dc0ceceed84`, cioè `minecraft/lang/it_it.json` negli indici `assets/indexes/1.20.1-5.json` e `1.21.1-17.json` (stesso hash il 4/12; con un'altra Loom indici e hash cambiano). Si legge con `python3 -I` e json;
  - della mod: non ci sono più. Dal 4/12 la mod è solo in inglese (`regole.md`, design M4 §19.7): una checklist cita le scritte della mod come stanno in `src/main/resources/assets/redstone_exoframes/lang/en_us.json`, e solo quelle del gioco base in italiano.
  - Le ricerche nel log prendono solo le righe della mod.
- Quando una parte cambia un passo di una checklist già scritta: una nota in testa a quella checklist con i passi che cambiano. I passi non si rinumerano.
- Se una checklist cambia nome, al vecchio percorso resta un file di poche righe che rimanda alla nuova (`m3c1-consumare.md` → `m3c-giocarci.md`).
- Le domande nuove per il proprietario vanno nel design (per la M4 in §9, col valore "intanto") e in fondo alla checklist della parte.

## Agenti e workflow

- **Comandi lunghi negli agenti**: in primo piano col timeout più lungo (600000 ms), con l'uscita in un file di cui si legge la coda. Oltre i dieci minuti: in background con l'uscita in un file, e in primo piano `timeout 590 tail --pid=<PID> -f /dev/null`, ripetuto. Mai chiudere il turno con un lavoro in corso.
- **Aspettare**: la notifica di fine dell'agente; niente `sleep` in primo piano. Per svegliarsi più tardi: un comando Bash in background che dorme e torna. I promemoria programmati (`send_later`) fallivano dal 14 al 19/11, e il 18/12 quello delle 22:01 UTC è partito ma è fallito (`ROUTINE_RUN_FAILURE_REASON_ACCESS_DENIED`), restando acceso per il giorno dopo (disattivato con `update_trigger`; il 25/12 trovato e spento anche uno dell'11/12, che falliva ogni giorno): non svegliano questa sessione. Il 2/1/2027 lo dice lo strumento stesso, appena creato il promemoria (i promemoria non svegliano una sessione riservata ai dispositivi fidati dell'utente): non riprovare, e dirlo al proprietario. Un'attesa in background dura al più due ore. Per ripartire dopo l'azzeramento di una finestra serve un messaggio del proprietario.
- **Con il Workflow spento**: agenti singoli (Agent, modello grande, in background), con i prompt lunghi scritti in un file che l'agente legge.
- **Un agente fermato dall'app non si riprende**: SendMessage risponde "was stopped and won't be resumed" (18/12: il proprietario l'aveva interrotto per sbaglio, "per sbaglio ho interrotto la task 6 riprendila"). Parte un implementatore nuovo con un file di ripresa (`task-6-ripresa.md` nel registro della 4p-1): lo stato ereditato nell'albero di lavoro, prima la verifica e il commit di ciò che è già verde, poi il resto; stesso rapporto, in coda. Il Task 6 ripreso così (65 minuti) è costato circa 0,02 del limite.
- **Un agente finito si riprende** con SendMessage al suo id anche dopo un riavvio della macchina (18/12: il Task 7 ripreso per la portata a 4,5, 10 minuti, e per il giro di correzioni, 6), e per un cambio piccolo costa poco. Un revisore sul modello intermedio ha impiegato circa 100 secondi per un task di codice e 20 per una ri-revisione.
- **Workflow**:
  - Prima di uno script lungo: `node --check` su un file vero, poi una prova a secco.
  - Lo script salvato e il diario stanno nella cartella del progetto della sessione: `workflows/scripts/<nome>-<run>.js` e `subagents/workflows/<run>/journal.jsonl`. Si trovano con `find / -path '*workflows/scripts/*.js' 2>/dev/null` e si riusano come modelli.
  - Uno fermato (riavvio, TaskStop) si riprende con `resumeFromRunId` (da verificare): la cache è per prompt e opzioni.
  - Il risultato arriva in un file `.output`, un JSON con `summary`, `agentCount`, `logs` e `result`: il valore dello script sta sotto `result` (dai riassunti del 16/11).
  - Gli agenti di un workflow non ricevono notifiche: nei loro prompt, "mai fermarsi ad aspettare, chiamare strumenti fino alla fine".
- **Rilettura a fondo del codice finito** (con ultracode, provata il 24/12 sulla 4p-2, dopo la revisione finale del codice, che era pulita): cinque lettori insieme, ognuno con una lente (i numeri; il mondo e gli oggetti; ciò che si vede; versioni, dati e salvataggi; la partita com'è giocata), poi un secondo lettore per gruppo che prova a smentire e giudica il rimedio. Cinque rilievi, tutti veri, uno importante che né i revisori dei task né la revisione finale avevano visto: lo ha trovato la lente della partita, chiedendosi che cosa fa un giocatore da solo in sopravvivenza. Con la passata sui documenti dello stesso giorno (altri agenti) è costata 0,09 del limite dei sette giorni, misurati con la sonda (da 0,25 a 0,34).
  - **Si fa prima delle corse nel client vero, non mentre girano**: un difetto in `src/` le fa ripartire da capo (il 24/12, tredici corse, più di un'ora di macchina).
  - Lo stesso schema per i documenti (sei lettori sui file, poi i secondi lettori): 124 frasi vecchie con il testo pronto, che uno scrittore solo applica.
  - Ai lettori si danno il codice, il design e i jar del gioco estratti (per `javap`), non i rapporti e nemmeno i sospetti di chi coordina; ogni rilievo vuole lo scenario passo per passo, la prova con file e riga e che cosa si è fatto per smentirlo.
- **Messaggi all'assistente sul PC**: `send_message` alla sua sessione, con l'approvazione di fiducia del proprietario (data il 12/11). Il suo id non è scritto qui: si cerca con `list_sessions` (da verificare). Col PC spento i messaggi restano in coda e le risposte possono non arrivare (dai riassunti del 12/11, da verificare).
- **Arrivati al limite**, a un confine di task: fermare workflow e agenti (TaskStop; dopo, un agente si riprende con SendMessage al suo id, da verificare: quello fermato dall'app il 18/12 non si è ripreso; un workflow si rilancia), commit e push del lavoro finito, lo stato scritto in questa cartella, poi il messaggio al proprietario.

## Parlare col proprietario

- In italiano, frasi brevi, senza gergo. Prima la cosa importante.
- Le domande con scelte (AskUserQuestion) hanno l'opzione consigliata per prima. Si chiede solo quello che spetta a lui.
- I file da guardare (immagini, video, modelli) si mandano con SendUserFile, senza workflow.
- Quando un avviso di sistema dice che il proprietario non ha notizie da un po': una riga di stato breve.
- A fine parte: il messaggio della sezione "Fine di una parte".
