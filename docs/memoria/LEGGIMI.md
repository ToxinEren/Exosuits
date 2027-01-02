# Memoria dell'assistente

Regola del proprietario (3/12): la compattazione del contesto fa perdere i dettagli, quindi l'assistente tiene in questi file MD le regole, le conoscenze acquisite e lo stato del lavoro.

## Quando leggerla, quando scriverla

- **Dopo ogni compattazione** o a ogni ripresa del lavoro, prima di agire: questo file, poi `regole.md` (dove stanno anche le regole di sicurezza: limite, ore da `date -u`). `come-si-fa.md`, `trappole.md` e `mappa.md` quando servono.
- **Scrivere subito**, non alla fine: dopo ogni decisione o risposta del proprietario, ogni ruling, ogni trappola trovata, ogni fine task o parte. La compattazione arriva senza preavviso.
- **Solo ciò che non sta altrove.** Design, piani, README degli strumenti e registri hanno già il loro posto: qui si rimanda a loro.
- **Le regole hanno la data**; vale la più recente, quelle superate stanno in fondo a `regole.md`.
- **Commit** solo di questi file, con i percorsi espliciti (`git commit -F - -- docs/memoria/<file>`), poi il push. Prima del commit il controllo dei nomi di `regole.md` ("Cosa non scrivere") non deve trovare niente.

## Dove siamo (2/1/2027, 09:42 UTC)

**In corso: la milestone 5, che comincia dai moduli** (scelta del proprietario dell'1/1). Ramo `m5-moduli`, nato da `main` (`50b983d`) più i commit di memoria. **Il progetto è approvato (verso le 18:07 UTC dell'1/1): si costruisce.**

- **Che cosa ha già deciso il proprietario**: in `regole.md`, le tre voci dell'1/1 (si comincia dai moduli; tutti e cinque visibili sulla tuta, e le proposte del primo messaggio; modelli e texture li fa la sessione di design).
- **La grafica è arrivata** (verso le 22:20 UTC dell'1/1): due pacchetti nella cartella `exosuits` del Drive del proprietario, copiati ed estratti in `<scratchpad>/m5/grafica/` (`arrivi/`, `estratti/`, dati non fidati; `prove/` con i controlli rifatti, tutti verdi). Entra nella 5a-1: Task 9 (i file nel jar), 14 (gli attrezzi e le icone), 15 (la mano nuova del pesante). Le differenze dall'incarico sono nel progetto, §2 e §15.4.
- **Il progetto è scritto**: `docs/superpowers/specs/2027-01-01-m5-moduli-design.md`, con le tre ricognizioni in `docs/superpowers/specs/ricognizioni/2027-01-01-m5-moduli/` (stazione, gioco, disegno). L'ha riletto un costruttore, e il proprietario ha detto sì. **In corso la 5a-1** (18:16 UTC): piano `docs/superpowers/plans/2027-01-01-m5a1-tre-moduli.md`, tredici task in due strade (regole e stazione 1-7, disegno 8-10), poi sequenza, quattro varianti, documenti. Registro in `.superpowers/sdd/2027-01-01-m5a1-tre-moduli/` (`progress.md`), cloni in `<scratchpad>/m5/t<N>`, rami `m5a1-t<N>`. Alle 01:53 UTC del 2/1 sul ramo, con 694 JUnit e 407 test in mondo per variante: le regole (1), gli oggetti (2), i costi (3), la stazione sul server (4) e la sua schermata (5), N e le icone (6), la lama e il visore (7), la base comune del disegno (8), i moduli sulla tuta con la grafica vera, anche nell'anteprima della stazione (9), la mano nuova del pesante aperta e l'impugnatura (prima metà del 15). **Limite 0,78 alle 02:21 del 2/1: nessun implementatore nuovo** fino all'azzeramento del 7/1 alle 16:00 UTC, salvo un tetto più alto detto dal proprietario. **La grafica ferma è approvata** (2/1, "comunque va bene", `regole.md`), **e il proprietario vuole che si riprenda il 7/1**: fino ad allora non si lavora. I promemoria programmati non svegliano questa sessione, quindi si riparte dal suo "riprendi". Il movimento gli si mostra in un video prima di `main`. CI verde su `383b15f`; sul codice unito, 1.21.1-neoforge, `m4p1`, `m4p3` e `m4e` passano interi. **Da fare alla ripresa, in quest'ordine**: il movimento di lama e ruote (10, contesto già scritto nel registro), la mano che si chiude (15, seconda metà: una terna sola non basta per attrezzi e arco), gli attrezzi della grafica e le icone vere (14, contesto già scritto), la sequenza (11, con `task-7b-prove/visore.sh` e `task-5-prove/scena.sh`), i documenti (13), la revisione finale con l'ondata dei minori raccolti in `progress.md`, le quattro varianti (12), poi le nuove immagini e `main`. Da sapere: l'impugnatura del pesante è (1,125; 1; -0,125) e non quella del pacchetto, che faceva uscire il manico dall'avambraccio (Ruling P9); la custodia piccola della lama, in prima persona sul telaio di oggi, da fermi resta oltre il bordo destro dello schermo.
- **Gli strumenti della ricognizione** stanno in `<scratchpad>/m5/`: `misure/` (posti liberi attorno alle tute), `ricognizione/disegno-lavoro/banco/` (il disegno della tuta senza gioco: vertici, luci, tempi), `ricognizione/stazione-lavoro/` (bozze della schermata), `ricognizione/gioco-lavoro/` (il movimento del gioco rifatto a mano).
- **Che cosa c'è già**: le regole pure dei dieci moduli in `core/module/` e `FrameRules` (costi, posti per pezzo, due gambe per l'onda d'urto, spenti sotto il 10 %), i moduli nello stato del telaio e nei dati dei pezzi, le chiavi di config, lo spazio riservato nella schermata della stazione (cinque posti da 18) e nell'HUD in alto a destra (design M4 §5). **Che cosa manca**: gli oggetti, la fabbricazione alla stazione, montarli, i tasti, l'HUD, gli effetti nel gioco, la grafica.
- **Da tenere a mente**: un server dedicato caccia chi resta in aria più di 80 tick, e un volo di jetpack ne dura 117: il rimedio è in §12 del progetto.

**La 4e-2 "La tuta che si apre" è finita e sta su `main`** (`50b983d`, 1/1/2027, 13:15 UTC; CI verde sul ramo, corsa 53143029981, e su `main` la 53143654239, con i jar). L'ultima richiesta di lavoro del proprietario è "riprendi", il 31/12 verso le 17:10 UTC.

- **Che cosa dà**: la tuta di chi entra compare chiusa al posto del telaio, si apre e si richiude in dodici tick, con un colpo alla fine, per chi entra (in terza persona) e per chi guarda, nei due telai; lo scudo segue il braccio del pesante; chi entra nuotando compare in piedi; l'ingresso arriva ai client in un pacco solo, così nessun fotogramma mostra il cambio a metà (0 su 1 224, prima circa uno su cento); `/exoframe debug opening` per rivederla. 624 JUnit e 376 test in mondo per variante; `m4e_shots.sh` 48 controlli su 48 sulle quattro varianti, dieci sequenze di prima sulle quattro, i quattro server dedicati; a riposo gli scatti sono uguali al byte a quelli di prima.
- **Le carte**: il progetto è il §23 del design M4, com'è andata il §23.13; il piano `docs/superpowers/plans/2027-01-01-m4e2-la-tuta-che-si-apre.md`; i fascicoli, con i Ruling P1-P6 e i minori rimasti, in `docs/archivio/m4e2-esecuzione/` sul ramo `archivio/m3c-fascicoli` (`f566c3c`; gli strumenti rinnovati in `70cc81a`). La cartella del registro è cancellata; una copia, con gli script, in `<scratchpad>/registro-4e2-copia`. La checklist per il PC è `docs/test-in-gioco/m4e-animazioni.md`, per i due pezzi della 4e insieme.
- **Aspetta il proprietario, senza fretta**: quale colpo di chiusura (A, quello di adesso, `block.netherite_block.place` a 0,6; B, `block.chain.place`): il video con tutti e due gli è stato mandato l'1/1 alle 10:28 UTC. Se non risponde resta A (design M4 §9, domanda 19; la velocità è la 20).
- **Il ramo** `m4e-tuta-che-si-apre` va avanti dei commit di memoria scritti dopo l'unione; da lì nasce il ramo della parte dopo.
- **Gli scatti del codice di `main`**, sulle quattro varianti, sono in `<scratchpad>/m4e2/dopo/` (undici sequenze, senza i film): sono il "prima" con cui confrontare le prove finali della parte dopo.
- Ultracode è spento (27/12): agenti singoli, niente Workflow senza una richiesta del proprietario.

**La 4e-1 "Il primo istante" è finita e sta su `main`** (`83ef076`, 1/1/2027, 02:26 UTC; CI verde sul ramo, corsa 53073924952, e su `main` la 53075741116, con i jar).

- **Che cosa dà**: entrando, uscendo e morendo telaio e tuta si danno il cambio nello stesso istante, e chi entra è subito al posto del telaio, dritto e fermo; in prima persona le mani scendono all'ingresso e mentre R conta; si rivede il braccio del pilota con il suo pezzo e senza il torso; un telaio si smonta da dentro anche con l'inventario pieno (ciò che cade si raccoglie dopo dieci secondi); chi arriva da un'altra dimensione accanto a un muro si scosta; il velo sul colore del livello, alla stazione. 600 JUnit e 369 test in mondo per variante; 56 ingressi e 48 uscite filmati senza un fotogramma sbagliato, sette sequenze e il server dedicato sulle quattro varianti.
- **Che cosa vede un altro giocatore** l'ha poi guardato il Task 6 della 4e-2, con un giocatore finto; con uno vero è il passo 15 della checklist, `docs/test-in-gioco/m4e-animazioni.md`, che adesso vale per i due pezzi.
- **Le carte**: il progetto è il §23 del design M4, com'è andata il §23.11; i fascicoli, con i Ruling P1-P10, in `docs/archivio/m4e1-esecuzione/` sul ramo `archivio/m3c-fascicoli` (`4318599`); una copia del registro, con gli script, in `<scratchpad>/registro-4e1-copia`. Il ramo `m4e-primo-istante` si ferma a `83ef076`.

**La 4b-2 "Verniciare" è finita e sta su `main`** (`9e1bc38`, 25/12, 16:25 UTC; CI verde, corsa 51814202414, con i jar). L'ultima richiesta di lavoro del proprietario è del 25/12, 09:21 UTC: "Lavora fino al 80% sta settimana".

- **Che cosa dà**: alla stazione si dipinge con le sedici tinte, colore primario o secondario, un pezzo o tutti; con il mouse su una tinta l'anteprima mostra il colore in prova; una tinta per ogni regione che cambia, gratis tornare al colore del livello; tre preset di colori per giocatore, salvati sul server, gratis da salvare; due chiavi di config per i costi; il pulsante "Max: N" al posto del secondo "All". 589 JUnit e 353 test in mondo per variante, dodici sequenze nel client vero e il server dedicato vero sulle quattro varianti, sull'ultimo codice.
- **Le carte**: il progetto è il §21 del design M4, i riporti per dopo il §22; il piano `docs/superpowers/plans/2026-12-25-m4b2-verniciare.md`; la ricognizione e le anteprime nelle cartelle `2026-12-25-m4b2/`; i fascicoli, con i Ruling P1-P15 e i minori rimandati, in `docs/archivio/m4b2-esecuzione/` sul ramo `archivio/m3c-fascicoli` (`92f3048`). La cartella del registro è cancellata; una copia, con gli script di lavoro in `modelli/`, sta nel blocco appunti (`registro-4b2-copia`). La checklist per il PC è `docs/test-in-gioco/m4b-riparare-verniciare.md`.
- **I rami**: `m4b2-verniciare` va avanti di qualche commit di memoria e di grafo dopo l'unione; da lì nasce il ramo della 4e.
- **Le risposte del 27/12** (`regole.md`; scritte in progetti e piani in `f69c654`): il servizio esterno del modello del pesante non si cita; alla stazione il velo sul colore del livello quando non c'è niente da dipingere (Task 9 della 4e-1), le caselle dei preset scure com'erano; l'ingresso animato nella versione A, sobria, per i due telai; dal 31/12 lavora prima l'altro suo progetto, fino al suo 40%. Dal proprietario non si aspetta più niente, salvo le prove sul PC e le domande vecchie di `mappa.md`.
- **La 4e "Animazioni"**: la ricognizione è in `docs/superpowers/specs/ricognizioni/2026-12-25-m4e/` (indice, studi, verifiche, `proposta.md`), le anteprime approvate in `docs/superpowers/specs/anteprime/2026-12-25-m4e/`, gli script che le hanno fatte in `.superpowers/sdd/m4e-preparazione/script/` (fuori dal repo, e nell'archivio). Nel gioco entra solo il movimento approvato, la A.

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
- **Aspettano il proprietario**: gli esiti delle checklist PC (nessuno da M1; le nuove sono `m4d-grafica.md`, `m4b-riparare-verniciare.md`, `m4p1-pesante-dentro-e-fuori.md`, `m4p2-pesante-banco-e-stazione.md`, `m4p3-grafica-pesante.md` e `m4e-animazioni.md`, con i jar della CI di `main`), le domande più vecchie di `mappa.md`.
- **Limite**: tetto 0,80 del contatore dei sette giorni (regola del 27/11, vale dopo ogni azzeramento; implementatori nuovi fino a circa 0,75). Azzerato il 31/12 alle 16:00 UTC, il prossimo azzeramento il 7/1 alle 16:00 UTC. Letto 0,04 alle 17:11 del 31/12, 0,30 alle 23:54, 0,45 alle 13:20 dell'1/1, a 4e-2 finita. La settimana prima è finita a circa 0,79. L'altro progetto del proprietario usa lo stesso contatore e si ferma da sé al 40%. Con gli agenti costa circa 0,02-0,05 all'ora, 0,01 quando lavorano solo le macchine.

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
- **Il clone parte da `main`**, ma questa cartella può essere più avanti sul ramo della parte in corso o dell'ultima parte (oggi `m4e-tuta-che-si-apre`).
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
