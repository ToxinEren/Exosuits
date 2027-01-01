# Ultima revisione degli strumenti della 4e-1

Pacchetto `finale/strumenti.diff`, letto per intero (`9e1bc38..97c6d34`, `tools/`). Nel checkout non ho cambiato nulla.

**In breve.** La ripresa (`@filma`) è solida. La misura, `film.py`, oggi sbaglia nei due versi: la sequenza intera dice `OK`, 28 controlli su 28, su una cartella con cinque film sbagliati fatti di fotogrammi veri, e un ingresso giusto del pesante su 37 circa darebbe `KO`. Sono quattro Importanti, da correggere prima delle corse del Task 7. I rimedi dei primi tre li ho provati sui film già girati: non serve rifilmare nulla.

I film citati stanno sotto `<scratchpad>/m4e1/`. Script, immagini e prototipo dei rimedi sono in `<scratchpad>/m4e1/finale-strumenti/` (`script/`, `fot/`, `rimedio/`). `script/cinque.sh <cartella nuova>` rifà i cinque film sbagliati: servono da rosso per le correzioni.

## Punti di forza

- In 282 film il salto più lungo fra due fotogrammi è 34 ms, cioè uno mancante, e un disegno del gioco sta in due.
- Un guasto ferma la corsa e lo dice: ffmpeg ucciso, in ritardo o con il disco pieno (provato: esce con 228), server o client caduti. Un Ctrl-C ferma tutto e la seconda esecuzione non parte (provato con un client finto).
- Un clic a vuoto, un telaio che non c'è, un film che manca, un controllo non valutato: nessuno passa per buono. Una cartella del Task 3 rifatta con i soli controlli dà `FAIL` e nomina i film che mancano.
- I numeri nelle teste e nei README tornano con le prove, salvo quelli del punto 7.

## Critici

Nessuno.

## Importanti

### 1. Un film sbagliato passa per giusto

`film.py:77`, `:163-179`, `:269`; `m4e_shots.sh:213`

| Che cosa si vede | Perché passa | Prova |
|---|---|---|
| Esco, e il telaio compare girato di circa 45 gradi | Nelle uscite `dopo` guarda solo i bordi, entro 14 pixel | È nel cancello: `t1/corse/neoforge-1/oggi/uscita-5`, fotogrammi 73-75, giudicato `ok` (`fot/t1u5.png`) |
| Entro, e per un disegno del gioco la tuta è di fianco con il braccio alzato | I suoi bordi stanno entro 14 pixel da quelli del telaio: vale `prima` | Fotogrammi 18-19 di `t2/corse/film-neoforge-1/oggi/ingresso-2`, montati in un film buono |
| Entro, si rivede il telaio vuoto, poi di nuovo la tuta | `whole` non guarda l'ordine | Montato |
| Esco, e telaio e tuta restano insieme fino in fondo | Il riferimento è l'ultimo fotogramma; dopo `uscita-6` nessun ingresso lo smentisce | Montato |
| Entro, e alla tuta mancano gambe ed elmo per tutto il film | `dopo` chiede solo un quarto della vernice | Disegnato: ne ha il 54-62 % (`fot/monca.png`) |

I primi quattro, con quello del punto 3, danno `OK 1.21.1-neoforge` e uscita 0 (`fot/cinque.png`).

**Quanto è largo il buco** [calcolo, con il disegnatore dei riferimenti, che ridà i numeri veri]. Nelle uscite un telaio di oggi girato da −14 a +47 gradi, o da 165 a 228, vale `dopo`: un terzo di tutte le imbardate. Negli ingressi vale `prima` una tuta di oggi girata di 70-84 gradi, da una parte o dall'altra. La testa dello script (:68-70) e il README (:356) dichiarano solo il pesante al contrario.

**Perché non basta scriverlo fra i limiti.** Il telaio da solo non si muove mai. In 108 ingressi la prima scena ha sempre gli stessi bordi (376/583; pesante 351/608), in 108 uscite l'ultima è sempre 447/730 (412/751), e nelle 84 uscite buone ogni `dopo` è a 0 pixel da lei. I 14 pixel servono solo dove c'è la tuta, che ondeggia.

**Rimedio:**
- 2 pixel dove c'è il telaio solo, cioè per `prima` negli ingressi e per `dopo` nelle uscite. Chiude anche il pesante al contrario, che sta a 12;
- un `prima` dopo il primo `dopo` vale `altro`;
- l'ultimo fotogramma di un'uscita entro 2 pixel da 447/730 o 412/751, scritti in testa allo script come `MIDDLE`;
- nelle uscite contano anche le luci, con la regola del punto 2: di sbagliato resta solo un telaio girato di 3 gradi al più;
- `dopo` negli ingressi con almeno nove decimi della vernice. Negli ingressi buoni non scende sotto 0,98.

Con i primi quattro rimedi cadono i primi quattro film della tabella, e i 144 buoni (60 ingressi, 84 uscite) restano verdi. L'ultimo, che serve alla tuta monca, l'ho controllato solo sui numeri dei `.csv`.

### 2. Un ingresso giusto del pesante può dare `KO`

`film.py:109-120`, `:175`; `m4e_shots.sh:129`

Entro nel pesante e la tuta è dritta e ferma. Nei primi disegni la telecamera è ancora bassa, e la regola delle luci prende anche gli anelli di rame delle braccia: da 0 a 33 pixel per lato, secondo l'ondeggiare, accanto ai 432 della schiena, che stanno fermi (`fot/anelli-t4-fab-4-2.png`). Quando un lato ne ha circa 26 più dell'altro il centro passa i 5 pixel, e il fotogramma è `altro`.

- **Misurato**: nei 30 ingressi buoni lo scarto è già arrivato a 4,1 su 5 (`t4/corse/m4e-fabric-20/pesante/ingresso-4`, fotogrammi 18-19).
- **Simulato**: su 440 ingressi giusti 12 passano i 5 pixel, il 2,7 % (fra 1,6 e 4,7). Nei 28 ingressi del pesante del Task 7, barca compresa, fa circa una probabilità su due di almeno un `KO`.
- **Per smentirmi** ho confrontato la tuta simulata con quella vera: stessi bordi e stesse colonne degli anelli, entro un pixel, stessi 33 pixel al più, e gli scarti dei 30 ingressi veri stanno nella stessa distribuzione. Tre fotogrammi giusti così, dati alla vera `class_of`, tornano `altro`.

Si perderebbero ore dietro a un difetto che non c'è, o si allargherebbe una soglia. Il rapporto del Task 3 ha visto lo scarto ma l'ha spiegato con le luci che calano: sono gli anelli.

**Rimedio, provato**: contare le luci solo entro 60 colonne dal centro di quelle del riferimento. Negli ingressi buoni lo scarto scende a 0,12 pixel (0,42 con il telaio di oggi), mentre una tuta storta di 12 gradi resta a 9,7-10,2 (18). Le soglie non si toccano.

### 3. Il braccio della tuta che compare di colpo, entrando, passa

`film.py:215`

`mani-ingresso` guarda da 100 ms dopo l'ingresso in poi. Se `FirstPersonArm.java:228` perde la chiamata a `SuitHands.gameHand`, al posto della mano che scende si vede per un attimo il braccio della tuta, e tutto resta verde: i JUnit provano la sola funzione pura, `onHandPrepared` non ha un test, e il film dà `giu=0`. È ciò che chiede il design §23.3 ("scende la mano, sale il braccio della tuta"), e lo script dice di rifiutarlo (:57-58; README:338).

**Prova**: con i primi 84 ms presi dal film del codice di prima (`t4/corse/rosso-mani`) la riga è `ok oggi/mani-ingresso: … giu=0`.

**Rimedio, provato**: la tuta è dipinta e la mano no. Dal primo fotogramma senza telaio fino a 200 ms, nemmeno un pixel magenta nel riquadro del braccio. Sono 0 in 38 ingressi buoni su 38, e 38 674 con il codice di prima.

### 4. "Al posto del telaio" non lo guarda nessuno

`m4e_shots.sh:5-6`, `:51`; README:327, :336

La telecamera parte dalla posizione del giocatore (`Camera.setup`, letto nel bytecode di 1.20.1-forge e 1.21.1-fabric), come la tuta. Sul proprio schermo una tuta a 1,3 blocchi dal suo posto è la stessa immagine: il film prova "dritta e in mezzo allo schermo". Lo script invece scrive che rifiuta una tuta fuori posto. Per gli ingressi normali non c'è nemmeno un controllo sul server: se chi entra restasse dove ha cliccato, girato nel verso giusto, la sequenza direbbe `OK`.

**Rimedio**:
- dopo l'attesa di ogni ingresso, `execute if entity @a[name=$u,x=0.5,y=-60,z=0.5,distance=..0.1]`, lo stesso controllo che il piano vuole per la barca;
- le due frasi corrette;
- se si vuole provare anche che ci arriva subito, `EXO_SHOT_AIM_LOG=true`: le righe `Move` di `client.log` dicono dov'è il giocatore a ogni tick.

## Minori

5. **`measure_lib.sh:122`, `logs_read`.** Con i soli controlli la variante non si confronta con la cartella: `m4e_shots.sh 1.20.1-forge` sulla cartella filmata con 1.20.1-fabric stampa `OK 1.20.1-forge` (provato). Vale per tutte le sequenze. Rimedio: cercare `:$variant:runClient` nel `gradle-client.log` della cartella.
6. **`m4e_shots.sh:113` e `:211`.** Con un ffmpeg di prima della 5.1, che non ha `-fps_mode`, le due esecuzioni girano, poi ogni controllo cade con `misura-non-riuscita`, senza una ragione (provato con un ffmpeg finto). Rimedio: provare l'opzione all'inizio, accanto a numpy, e portare nella riga `KO` l'`ERRORE:` di `film.py`, che oggi si butta.
7. **Numeri.** Con il punto 1 corretto, sul codice di prima le uscite del telaio di oggi hanno 15 `altri` in sette, non 12 in sei (README:349). I telai soli e girati sono 19 fotogrammi in otto uscite, non 16 in sette (README:352), e le uscite con il telaio girato 11 su 24, non 10 (design M4 :1322). In README:329 "in uno su ventinove", con l'ultima corsa, è due su trenta.

## Che cosa intralcia il Task 7

- Il punto 2, prima di tutto.
- **La barca va tolta appena finito il suo film**: prima della pietra, che va nello stesso posto, e prima dei film delle mani. Per `mani` la quercia è tutta braccio, e una barca di mangrovia conta anche fra le luci.
- A 1,3 blocchi la barca sta a un centimetro dal punto in cui spinge chi è nella tuta [calcolo]. Conviene metterla in M, a tre blocchi, da dove si entra già in `mani-ingresso`.
- `films`, `build_checks` e il conto di `run_checks` vanno aggiornati insieme. Se se ne dimentica uno la corsa fallisce, non passa.
- Per 1.20.1-forge e 1.21.1-fabric non ho trovato altro: dalla variante dipende solo la cella, che ha già le due forme, e 1.21.1-fabric ha già fatto i 26 film da dietro.

## Esaminati e lasciati fuori

- L'altezza della tuta, e una tuta storta di meno di 6 gradi: decisioni 3 e 1 del piano.
- Il passo in avanti di chi esce: decisione 8 del piano.
- Che cosa vede un altro giocatore: design §23.8, resta alla checklist.
- Le mani nel pesante, da mancini, con un oggetto nell'altra mano: dichiarate nello script.
- La fine a 200 ms della finestra delle mani: ruling P8. In due ingressi buoni su 38 il braccio ricompare proprio a 200, quindi il margine è un fotogramma.
- `velo-livello` vede che le due finestre cambiano, non che sia il velo: il README dice già di guardare lo scatto.
- Un TERM al solo `m4e_shots.sh` lascia finire l'esecuzione in corso (al più tre minuti). È lo scheletro di tutte le sequenze, da prima di questo pezzo, e `posto.sh` aspetta quei processi.
- I film di prima si cancellano anche se `client_shot.sh` poi si rifiuta di partire: è voluto, e scritto in `fresh`.

## I minori rimandati

| Minore | Che cosa farne |
|---|---|
| Task 1: nelle uscite le luci non contano | **Adesso**, nella misura e non a parole: punto 1. "Girato di poco" sono 47 gradi |
| Task 1: il riferimento di `uscita` e l'ordine | **Adesso**: punto 1 |
| Task 1: `film()` butta la riga `ERRORE` | **Adesso**: punto 6 |
| Task 1: il caso di `--selftest` senza ffmpeg mai visto rosso | Superato: l'ho visto rosso con due guasti, la richiesta tolta e la richiesta fatta a tutti |
| Task 1: `wait` senza limite in `end_film` | Può restare: anche con Xvfb caduto a metà ffmpeg finisce nei suoi secondi (provato). Riprende l'ultima immagine ferma ed esce con 0, ma il passo dopo non trova più lo schermo e ferma la corsa |
| Task 1: due commenti di `measure_lib.sh` | Superato (`d64d204`) |
| Task 2: il commento di `m3b_shots.sh:18-20` | **Adesso**: una frase, falsa dal Task 2 |
| Task 2: il Javadoc di `GameTestKit` | Superato: `SuitMotionGameTests` c'è |
| Task 6: il Javadoc di `FrameAttributes` | Superato (`b8239d8`) |
| Task 2, 3, 5 e 6: checklist, design, `compat.md` | Possono restare al Task 8 |
| Task 2 e 3: uscita rifiutata, conto dopo una rinascita | Fuori dal mio pacchetto: valgono le indicazioni della revisione del codice |

Dei ruling, il P4 regge. Il P8 regge per la fine della finestra; per l'inizio vale il punto 3.

## Verdetto

**Pronto per l'unione: con correzioni**, i punti 1-4, prima delle corse del Task 7. Nel codice degli script non c'è nulla che rompa il pezzo, ma così com'è la prova finale può dire `OK` su un difetto del primo istante e ha circa una probabilità su due di dire `KO` su un ingresso giusto.

Il prototipo in `rimedio/` ha i primi quattro rimedi del punto 1 e quelli dei punti 2 e 3. Non è rifinito, `uscita` vi prende anche `<centro>`, e il suo `--selftest` non è aggiornato.
