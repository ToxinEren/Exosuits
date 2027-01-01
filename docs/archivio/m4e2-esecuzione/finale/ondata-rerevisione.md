### Verdetti sui rilievi

Percorsi dal clone `<scratchpad>/m4e2/cloni/ondata`.

1. **Il tempo dell'elmo parte dalle luci della schiena**: ADDRESSED. `tools/client/film.py:243` (`from_behind`) e `:302` (`appeared`). Il caso con mezzo secondo di magenta è a `:612`; con il difetto di prima dà `ms=700` invece di 0 (`ondata-prove/film-difetti-selftest.txt`).
2. **`braccia=<ms>` e il suo limite**: ADDRESSED. Conto a `film.py:306`, caso delle braccia aperte otto tick in più a `:599`; controllo a `m4e_shots.sh:607-612` (se la voce manca vale -1 e il controllo cade). "Non prova" (`:183`, `README.md:404`) dice che i film non vedono quando le braccia cominciano a richiudersi, e la frase delle pose ferme è corretta. Con 300 ms in più cadono le due corporature (`braccia-montate.txt`).
3. **Nessun telaio rimasto in F dopo un ingresso**: ADDRESSED. `gone` a `m4e_shots.sh:355`, usato nei sei giri (`:395`), dalla barca (`:401`) e nelle mani (`:410`), con il tipo giusto per corporatura (`:378`). La prova rossa ferma la corsa con i due telai mentre `film.py` dà l'ingresso per giusto (`telaio-rimasto.txt`). "Mai tutti e due insieme" è detto delle sole uscite (`m4e_shots.sh:5`, `README.md:330`, `film.py:57-58`).
4. **Un tick prima o dopo, uno o più KO, macchina lenta**: ADDRESSED. `README.md:372-377`, `m4e_shots.sh:147-148`; i numeri tornano con `ondata-prove/conti.txt`.
5. **L'elenco dei posti dei numeri del movimento**: ADDRESSED. `tools/art/README.md:749-760`. Ho cercato con grep chi usa `SuitOpening` e `openingMargin` e non ho trovato un posto con numeri scritti a mano che manchi (l'`OptionalInt.of(12)` di `SuitClosingTest` è un valore di prova, non dipende dal file).
6. **Dal triage**: ADDRESSED. `reference()` passa per `said_by` (`m4e_shots.sh:556-558`) e la riga `KO` porta l'`ERRORE:` (`osso-sconosciuto.txt`, "sequenza dopo"); chi legge la riga trova -1 e il controllo cade come prima. La misura contro le anteprime fatta una volta con `1d6f2a7` è detta (`README.md:458`), c'è il commento su `pose/<c>-anteprima` (`m4e_shots.sh:169`, `README.md:388`), e ora sono "le tre esecuzioni" (`README.md:515`).
7. **`SuitMotion.accept` entro 16 blocchi**: ADDRESSED. Costante con la ragione nel Javadoc (`SuitMotion.java:54`), condizione a `:159`, paragrafo corretto (`:141`). Il resto dell'annuncio vale anche per il giocatore locale. Il test nuovo (`SuitMotionGameTests.java:403`) guarda 15,9, 16,1 e 3 000 blocchi, per il locale e per un altro; visto rosso a 16,1 (`java-rosso.txt`).
8. **`SuitClosing` con il metodo puro**: ADDRESSED. `sounds` a `SuitClosing.java:61`, `tick` lo chiama soltanto (`:75`), `LAST` si aggiorna a ogni tick come prima. Due JUnit nuovi (`SuitClosingTest.java:62`, `:72`), quelli di `closes` restano; visti rossi.
9. **Ogni stato visivo come `_s0_p1`**: ADDRESSED. `OpeningBonesTest.java:87`, a 50 e a 100 per le due corporature; visto rosso con il difetto di `java-difetti-apposta.diff`.
10. **I tre commenti**: ADDRESSED. `SuitModelItem.java:44`, `FrameSounds.java:20` con il rimando a `client/SuitClosing`, `NetImpl.java:121`; in `NetImpl` il codice non cambia.

### Nuovi guasti nel diff

Nessuno.

### Osservazioni fuori ambito

Nessuna.

### Controlli fatti

- Letti il diff delle correzioni e, dove serviva, i file del clone; nessun test rilanciato, niente Gradle, client, server o self-test.
- `ondata-report.md` è ancora "in corso": non riporta le uscite dei comandi, che ho letto in `finale/ondata-prove/`. `fine-task.txt` dà 624 JUnit e 376 test in mondo sulle quattro varianti, `check_jars.sh` e i controlli leggeri a 0, `film.py --selftest` OK in 36 s. È stata fatta alle 09:31 sull'albero di lavoro con 12 file cambiati (tanti quanti quelli del diff), prima dei commit delle 09:36.
- Le due corse vere di `m4e_shots.sh` e le righe di `docs/compat.md` e del design sui 16 blocchi non sono giudicate, come da incarico.

### Verdetto

**Giro di correzioni:** tutti i dieci punti chiusi, nessun nuovo guasto Critico o Importante. Nessun punto aperto.
