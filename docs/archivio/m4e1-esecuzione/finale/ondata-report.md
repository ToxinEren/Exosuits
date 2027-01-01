# Ondata finale della 4e-1: rapporto

**Stato: finito.** Clone `<scratchpad>/m4e1/cloni/ondata`, ramo `m4e-ondata`, BASE
`61c83e763776c4b144713a6a92b0c92534f66468`, non spinto. Prove in `ondata-prove/`; film in
`<scratchpad>/m4e1/ondata/corse/` (`m4e-neoforge`, `m4e-fabric`, 1,3 GB l'una).

| Commit | |
|---|---|
| `b0079ec` | tools: con i soli controlli la cartella dev'essere della variante chiesta |
| `6213a45` | tools: i film del primo istante rifiutano cio' che passava, e un ingresso dalla barca |
| `ea6b303` | test: chi rinasce non eredita il conto dell'ingresso, e un'uscita rifiutata non manda slot |
| `71af68a` | tools: m3b_shots.sh, subito dopo il clic non si vede piu' il giocatore senza tuta |

`m4e_shots.sh` intera, nel client vero: **30 controlli su 30** su 1.21.1-neoforge e su 1.20.1-fabric, 30 film senza un
fotogramma perso, e dopo ognuno dei quindici ingressi il posto giusto sul server. **Dura 349 s su tutte e due** (161-164 s la
prima esecuzione, 137-140 s la seconda, il resto i controlli), quattro secondi più di prima. Il README è corretto.

## I dieci punti

| Punto | Che cosa c'è ora | Rosso, poi verde |
|---|---|---|
| 1 | `film.py`: 2 pixel dove il telaio sta solo, 14 per la tuta; un `prima` dopo il primo `dopo` vale `altro`; uscendo, il telaio al posto misurato (447/730, 412/751, in testa allo script) e con le luci; entrando, almeno nove decimi della vernice | i cinque film di `cinque.sh` e la tuta monca: prima `OK`, uscita 0; ora cadono tutti e sei, e gli altri 24 controlli restano `ok` (`film-sbagliati-prima.txt`, `-dopo.txt`) |
| 2 | le luci contano solo entro 60 colonne dal centro di quelle del riferimento; soglie ferme | 1500 fotogrammi disegnati di un pesante giusto, con la telecamera ancora bassa: la misura di prima ne boccia 17, la nuova nessuno, scarto massimo 0,12 su 5 [calcolo] (`falsi-ko.txt`) |
| 3 | `film.py mani ... ingresso` dice anche `vernice`, che dev'essere 0 dal primo fotogramma senza telaio a 200 ms (esclusi) | il braccio della tuta nei soli primi 84 ms: prima `ok`, ora `KO` con `vernice=33533` |
| 4 | dopo ogni ingresso, sul server, il giocatore entro 0,1 blocchi da F; corrette le frasi che promettevano di più, nello script, in `film.py` e nel README | difetto messo apposta, chi entra resta dove ha cliccato, girato nel verso giusto: il film da solo dà `prima=14 dopo=166 vuoti=0 altri=0`, e il comando ferma la corsa (`client-rosso.txt`) |
| 5 | `logs_read`: con i soli controlli `gradle-client.log` deve nominare `:<variante>:runClient`; vale per tutte e nove le sequenze | due casi nuovi del `--selftest`, rossi prima del codice; e a mano, una cartella di 1.21.1-neoforge chiesta per 1.20.1-forge (`punti-5-e-6.txt`) |
| 6 | `film.py --programmi`, la prima cosa che `m4e_shots.sh` fa; la riga `ERRORE:` arriva nella riga `KO` | un ffmpeg finto senza `-fps_mode`: prima partivano le due esecuzioni, ora uscita 2 e la ragione (`punti-5-e-6.txt`) |
| 7 | i numeri del README, ricontati dai film e non copiati | vedi sotto |
| 8 | tolta la frase falsa di `m3b_shots.sh`; resta il caso dello scatto prima della risposta del server | — |
| 9 | dentro `announcedPlayerStandsStraightInTheFrame` la rinascita, dentro `exitSendsTheFrameBeforeTheSlots` l'uscita rifiutata: 369 come prima | due difetti messi apposta insieme (una mappa che confronta per uguaglianza; gli slot mandati prima del rifiuto): due rossi su 369, `the reborn player entered 0.0 ticks ago, expected never` e `the watcher was sent EQUIPMENT of ..., expected none` (`mondo-rosso.txt`) |
| 10 | un ingresso dalla barca per corporatura, dopo i sei giri: barca di quercia in M, girata verso il telaio, `ride`, film, il posto e la barca vuota sul server, via la barca, poi V | sul codice di prima (clone `strumenti` con gli script nuovi) cade nelle due: `dopo=0`, 162 e 163 `altri` su 180, due vuoti; il controllo della barca vuota chiesto con il giocatore a bordo ferma la corsa (`client-rosso.txt`; i fotogrammi in `barca-ingressi.jpg`) |

## TDD

- **`film.py --selftest`**. Rosso con le prove nuove e la misura di prima: `47 casi su 100 diversi dagli attesi`
  (`film-selftest-rosso.txt`), fra cui `il telaio che si rivede dopo la tuta`, `gli anelli delle braccia non spostano il centro
  delle luci`, `il bordo sinistro del telaio di fronte a 3`, `meno di nove decimi, per un pixel`, `che compare di colpo e poi
  scende`, `un ffmpeg vecchio`; le uscite tutte, perché ora vogliono `<centro> <sinistra> <destra>`. Verde: `OK film`, 100 casi,
  19-23 s. Poi **36 difetti uno alla volta** (`film-guasti.txt`): i limiti spostati da una parte e dall'altra, ogni regola nuova tolta. Cadono
  tutti; uno, il riferimento senza luci accettato, con un'eccezione invece che con un caso.
- **`measure_lib.sh --selftest`**. Rosso: due `FAIL:` (`uscita 0, attesa 1`). Verde: `OK measure_lib`, meno di tre secondi.
- **I film già girati** (`film-gia-girati.txt`): con la misura nuova i 60 ingressi giusti, le 84 uscite giuste e i 18 `fermo`
  restano verdi; i 48 ingressi storti e le 16 uscite con un difetto cadono. Il telaio da solo è a 0 pixel dal suo posto in ogni
  fotogramma di 108 ingressi e 84 uscite.
- **Altri film sbagliati** (`film-sbagliati-altri.txt`), perché il README ne elenca più di sei: il vuoto in mezzo, la tuta storta
  alla fine, il clic a vuoto, il film senza la scena di prima, telaio e tuta insieme per un fotogramma, l'uscita che non c'è, il
  film rotto, il `fermo` che si muove: ognuno fa cadere il suo controllo e basta. Il riferimento storto fa cadere `fermo` e tutti
  gli ingressi di quella corporatura.

## Dove ho deciso io

1. **Il posto del telaio solo lo prende `film.py`**, come `<sinistra> <destra>` di `uscita`, e vale per ogni `dopo`, non solo per
   l'ultimo fotogramma: è più stretto della decisione (2 pixel dal posto misurato, non 2 dall'ultimo fotogramma che a sua volta sta
   entro 2), sta dentro il `--selftest` e lascia il conto e il `.csv` quando il film finisce male.
2. **`film.py --programmi`** invece di una seconda prova di ffmpeg in bash: chi filma e chi misura chiedono la stessa cosa.
3. **La barca vuota si legge dal giocatore**, `execute unless data entity $u RootVehicle`: fra i `Passengers` di un veicolo il
   gioco un giocatore non lo scrive [javap, 1.20.1 e 1.21.1], e quel controllo non sarebbe mai potuto cadere.
4. **Il comando sul posto anche dopo l'ingresso in prima persona** (`mani-ingresso`): quindici, uno per ingresso.
5. **La barca dopo i sei giri**, così non incontra mai la pietra; l'uscita dopo di lei non si filma.

## Che cosa cambia nei limiti dichiarati

Calcolato con il disegnatore dei riferimenti (che ridà i numeri veri) e scritto in testa allo script e nel README:

- il pesante al contrario per un istante **non passa più**, e nessuna tuta girata vale più `prima`;
- una tuta storta passa fino a **7 gradi** (prima ne dichiaravamo 6), nel pesante sotto i **10** (9): con la finestra delle 60 colonne
  12 gradi spostano il centro di 18 pixel e non di 20. Le soglie, 10 e 5, sono quelle di prima;
- un telaio che nasce girato passa fino a 3 gradi e mezzo, uno e mezzo nel pesante;
- **nove decimi della vernice non vedono un pezzo piccolo da solo**: un braccio nel telaio di oggi ne ha il 9 %, l'elmo del pesante
  l'1-4 %. Negli ingressi buoni la vernice non scende sotto 0,985: 0,95 prenderebbe il braccio. Non ho toccato la soglia decisa.

## I numeri del README (punto 7)

Ricontati sui film del codice di prima: ingressi, `altri` 151-162 (erano 156-164) e 156-165; uscite, 15 in sette e 21 in nove;
telai soli e girati 19 fotogrammi in otto uscite; centro in fondo a un ingresso 460,7 (469,3-469,7). La mano già sparita nel primo
fotogramma senza telaio: tre film su trentatré, con i miei tre. I controlli sono trenta, quattordici per corporatura.

## Comandi di fine task

Sull'albero dei commit, prima di committare (`fine-task.txt`):

- build e `collectJar` delle quattro varianti: `BUILD SUCCESSFUL`; JUnit **600** su ognuna, 0 falliti, in errore o saltati.
- `bash tools/run_gametests.sh`: `OK 1.20.1-forge: 369 test obbligatori passati, nessun avviso fuori elenco`, e le stesse righe per
  1.20.1-fabric, 1.21.1-fabric e 1.21.1-neoforge.
- `OK sources`, `OK jars`, `OK data`, `OK art`, `OK arm_measure`, `OK passi`, `OK measure_lib`, `OK suit_reference: 49 casi`,
  `OK film`.

Le due corse intere sono venute prima dei comandi di fine task, da una copia con gli stessi file; dopo, negli script è cambiato
solo testo di commento (`m4e-1.21.1-neoforge.txt`, `m4e-1.20.1-fabric.txt`).

## File cambiati

`tools/client/film.py`, `tools/client/m4e_shots.sh`, `tools/client/measure_lib.sh`, `tools/client/m3b_shots.sh` (un commento),
`tools/client/README.md`, `gametest/SuitMotionGameTests.java`. Nulla in `graphify-out/`, nelle risorse, in `log_allowlist.txt`.

## Autorevisione

Riletto tutto il diff. Trovati e corretti prima di consegnare: una prova del `--selftest` con troppi pixel di anelli nel
riferimento, che non era un caso vero; un commento di `measure_lib.sh` che diceva una cosa falsa del log di Gradle; due frasi del
README e dello script che dicevano più o meno di ciò che il controllo guarda.

## Da sapere

- **Le altre due varianti**: non mi erano chieste, ma 1.20.1-forge non l'aveva ancora filmata nessuno e una seconda ondata non c'è: le ho
  provate con un giro solo (fermo, un ingresso, un'uscita, la barca, le mani). Pulite, 10 controlli su 10 su tutte e due
  (`m4e-breve-*.txt`), e su 1.20.1-forge il telaio da solo è a 447/730 e 412/751 al pixel. Le corse intere restano del Task 7.
- Il design §23.7 elenca che cosa provano i test in mondo: le due aggiunte del punto 9 non ci sono ancora.
- **Il grafo è indietro**: in `film.py` `class_of` non c'è più, ci sono `classes`, `lit`, `programs` e `pixels`.
- Se `mani-ingresso` cade per pochi pixel a 183 ms è un client in ritardo (ruling P8), non la mod: il `.csv` dice a che istante.
