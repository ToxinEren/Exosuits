### Verdetto sui rilievi

Clone a `71af68a`; le righe citate sono di quel punto.

1. **`film.py` dà per giusti cinque film sbagliati** — RISOLTO. `tools/client/film.py:92-93` (14 per la tuta, 2 per il telaio da solo), `:215-240` (`classes`: `prima` negli ingressi e `dopo` nelle uscite entro 2; un `prima` dopo il primo `dopo` vale `altro`; le luci contano anche uscendo; entrando `10 * magenta >= 9 * riferimento`), `tools/client/m4e_shots.sh:155-156` (447/730 e 412/751, con la provenienza sopra). I cinque film e la tuta monca davano `OK` 28 su 28 (`film-sbagliati-prima.txt`) e ora cadono i sei controlli giusti (`film-sbagliati-dopo.txt`). Ogni limite ha i casi dai due lati nel `--selftest`, visti rossi (`film-guasti.txt`).
2. **Un ingresso giusto del pesante può dare `KO` per gli anelli** — RISOLTO. `film.py:94` e `:127-134` (`lit`), `:339-340` (attorno al centro del riferimento, applicata a riferimento e fotogrammi). `CENTRE_TODAY=10` e `CENTRE_HEAVY=5` invariati. `falsi-ko.txt`: 17 bocciati su 1500 prima, 0 dopo, scarto massimo 0,12. Il limite delle 60 colonne è provato dai due lati (colonne 99/100 e 219/220 nel caso del `.csv`).
3. **Il braccio della tuta che compare di colpo passa** — RISOLTO. `film.py:274` (da `gone` a `gone + 199`), `:304` (`vernice`, il massimo dei magenta nel riquadro del braccio), `m4e_shots.sh:296` (`vernice` dev'essere 0). Rosso con `vernice=33533` e `giu=0`; verde `vernice=0` nelle corse intere su 1.21.1-neoforge e 1.20.1-fabric.
4. **Nessuno guarda che chi entra stia al posto del telaio** — RISOLTO. `m4e_shots.sh:171`, dopo ogni ingresso (`:199`, `:206`, `:215`). Visto rosso con un difetto messo apposta, con il film di quell'ingresso giusto (`client-rosso.txt`, punto 2). Le frasi di testa dello script, di `film.py` e del README ora dicono che cosa il film non vede, e che il server lo dice solo a film finito.
5. **Con i soli controlli passa la cartella di un'altra variante** — RISOLTO. `tools/client/measure_lib.sh:131-133`, con due casi nel `--selftest` (`:388-397`). Ho controllato i due presupposti: tutte le sequenze passano a `logs_read` la stessa cartella che passano a `run_shots` (anche quelle con più esecuzioni), e nei `gradle-client.log` veri di tutte e quattro le varianti c'è la riga `> Task :<variante>:runClient`.
6. **Un ffmpeg inadatto si scopre dopo le due corse** — RISOLTO. `film.py:171-182` (`programs` prova il comando vero su un fotogramma), `m4e_shots.sh:130`, `:246-253` (la riga `ERRORE:` entra nella riga `KO`). Rosso e verde in `punti-5-e-6.txt`.
7. **Numeri sbagliati nel README** — RISOLTO. Ricalcolati da `film-gia-girati.txt` sulle corse del codice di prima: ingressi `altri` 151-162 e 156-165, `vuoti` 3 in due e 2 in uno, uscite 15 in sette e 21 in nove. Tornano anche i 5,9 e 0,12 pixel. I limiti nuovi (7 gradi, sotto i 10 nel pesante, 3,5 e 1,5 per il telaio girato) li ho ricalcolati rifacendo girare il calcolo dell'implementatore contro il `film.py` del clone: tornano (il pesante passa fino a 9,5 gradi, non in modo continuo).
8. **Frase falsa in `m3b_shots.sh`** — RISOLTO. `tools/client/m3b_shots.sh:18-19`: tolta la frase sugli slot al tick dopo, resta lo scatto preso prima della risposta del server.
9. **Due buchi nei test in mondo** — RISOLTO. `SuitMotionGameTests.java:331-336` (dopo la rinascita `sinceEntry` è infinito, con la premessa stesso id e oggetto nuovo) e `:141-145` (uscita rifiutata: `assertNothingAbout` controlla `MOD` ed `EQUIPMENT` a chi esce e a chi guarda). Dentro metodi che c'erano, 369 su ognuna delle quattro (`fine-task.txt`); tutti e due visti rossi (`mondo-rosso.txt`).
10. **Ingresso dalla barca (Task 7, Step 1)** — RISOLTO. `m4e_shots.sh:205-206`: barca in M a tre blocchi, girata verso il telaio, `ride`, film, posto entro 0,1, giocatore non più a bordo, barca tolta prima delle mani (nessuna pietra dopo di lei); giudicato come gli altri ingressi, una volta per corporatura. Rossi visti: il film sul codice di prima (nelle due corporature), il controllo del posto con il difetto messo apposta (su un ingresso normale: la stringa è la stessa), il controllo della barca con il giocatore a bordo.

**Le cinque scelte di «Dove ho deciso io»** tengono tutte l'intento. La 1 (ogni `dopo` di un'uscita al posto misurato, non solo l'ultimo) è più stretta della decisione e le 84 uscite giuste restano verdi. La 2 evita due prove diverse di ffmpeg. La 3 (`unless data entity ... RootVehicle`) controlla che il giocatore sia sceso, che è ciò che «barca vuota» voleva dire. La 4 aggiunge un controllo senza toglierne. La 5 rispetta «prima della pietra e delle mani».

**Il residuo dei nove decimi.** È dichiarato in modo corretto nello script e nel README: un pezzo piccolo da solo (un braccio del telaio di oggi, circa 9 %; l'elmo del pesante, 1-4 %) non si vede. Con la vernice mai sotto 0,985 negli ingressi buoni, 0,95 lascerebbe margine e prenderebbe il braccio, non l'elmo. Resta il valore deciso e non blocca. Di conseguenza «intera» e «monca» nelle tabelle del README valgono solo entro quel limite, scritto più sotto.

### Rotture nuove nel diff della correzione

Nessuna Critica, Importante o Minore.

### Osservazioni fuori ambito

- Il design M4 §23.7, nell'elenco di ciò che provano i test in mondo, non ha le due aggiunte del punto 9 (lo dice già il rapporto).
- Il grafo è indietro rispetto a `film.py` (lo dice già il rapporto).

### Controlli fatti

- Letti il diff della correzione, i due rapporti di revisione per le parti citate e le prove in `finale/ondata-prove/`.
- Eseguito, con `nice -n 19`, solo il calcolo degli angoli (disegno in Python, senza Gradle, client o server; circa 5 minuti).
- Non ho rifatto girare le suite né i `--selftest`: le uscite sono in `fine-task.txt` (600 JUnit e 369 test in mondo per variante, `OK film` in 20 s, `OK measure_lib`) e nessun dubbio dalla lettura lo richiedeva. Le corse intere sono venute prima degli ultimi ritocchi, che il rapporto dice di solo testo di commento: questo non l'ho potuto verificare; le corse finali sulle quattro varianti lo coprono.

### Verdetto

**Giro di correzioni:** tutti i rilievi risolti, nessuna rottura nuova Critica o Importante. Nessuno resta aperto.
