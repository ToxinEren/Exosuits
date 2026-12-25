### Spec Compliance

- ✅ Spec compliant. I punti del brief e la richiesta aggiunta dopo sono tutti nel diff; nulla in più.
  - Salvataggio prima di `check_log.py`: `tools/client/client_shot.sh:787-793`, comando e messaggio verbatim, con `sleep 1` e la ragione (60-110 ms, come in `prove.md:424`).
  - Server vivo in `alive`: `client_shot.sh:655`. Rimozione dei due `latest.log`: `client_shot.sh:392-394`.
  - `EXO_SHOT_STEPS_ONLY` nell'`unset` di `m3a:33`, `m3b:51`, `m3c:59`, `m3c_rules:80`, `m3c2:47`, con la ragione in mezza riga; le altre sette non sono toccate.
  - Cause dell'uscita 1 nei due posti (`client_shot.sh:210-212`, README "Errori"): tutti e due nominano il server fermo prima di un passo o di uno scatto e il mondo che non si salva.
  - README e design §13: nel presente, nessuno dei tre difetti è più descritto come limite noto. `src/`, `tools/log_allowlist.txt`, `graphify-out/` e `docs/memoria/` non sono nel diff. Nessun paragrafo del README spostato o rinumerato; nella testata dello script si rimpaginano solo i due paragrafi che ricevono testo (righe 179-185 e 207-213).
- ⚠️ Cannot verify from diff: nulla resta a carico di chi coordina per questo task. Fabric non ha corso dal vero il salvataggio nuovo (il brief chiedeva una variante per versione del gioco): lo diranno le prossime sequenze.

### Controlli fatti

- **Ordine in coda allo script** (rischio: un fallimento che non arriva a `fail`). Lo script è `set -u`, senza `set -e` (`client_shot.sh:126`). `checked "save-all flush" || fail ...` (:791) esce con 1 sia se `rc` non ha risposta sia se il punteggio non è `#exo has 1` (:629-637). `fail` esce (:536) e la trap EXIT copia comunque `server.log` e `client.log` (:528-529); gli scatti sono già nella cartella. In "solo controlli" il `log-check.txt` che manca resta un problema (`measure_lib.sh`, `logs_read`), quindi una cartella con il salvataggio fallito non passa per buona.
- **`alive`** (:654-660): il server si guarda per primo, poi il client, poi il giocatore; il messaggio nomina `gradle-server.log`. Le chiamate sono in `shot` (:663) e `run_step` (:681), cioè ogni scatto e ogni passo. Il caso con tutti e due chiusi è rosso prima e verde dopo (`finte/banco-prima.txt`, `banco-dopo.txt`), e i mutanti con l'ordine invertito cadono.
- **Rimozione dei log**: sta dopo il lucchetto e prima dell'avvio di server e client; `cleanup` copia i log della stessa esecuzione. Una sequenza che avvia il client più volte non ne perde: ogni esecuzione copia i suoi nella propria cartella, e nessuna sequenza legge `versions/<variante>/run-shot-*` (grep su `m3*.sh`, `m4*.sh`).
- **`unset`**: nelle cinque sta prima della chiamata a `client_shot.sh`, sola lettrice della variabile. Prove: `finte/variabile-prima.txt` / `variabile-dopo.txt` (uscite 0/0/1/0/0 prima, 2 in tutte e cinque dopo).
- **Corse vere**: in `vere/m3c2-*/rcon.log:303-308`, su 1.21.1-neoforge e 1.20.1-forge, `Saving the game (this may take a moment!)`, `Saved the game`, `#exo has 1`; `OK <variante>` e `log-check.txt` di 0 byte.
- **Frase sui comandi che fermano una corsa**: coerente con `checked` (punteggio) e con il codice: gli errori della mod con `sendFailure` + `return 0` (`ExoframeCommand.java:272-278, 473-474`) danno punteggio 1 (`domande.txt`: `energy` senza tuta e `place scrap` senza posto = 1); il colore non valido lancia `INVALID_COLOR` (:487), quindi resta fra i rifiutati; `fill` vuoto e `execute if` = 0, `execute as` senza bersagli = -1.
- **Prove rosse**: i quattro casi del brief si vedono rossi prima e verdi dopo; il `sleep 1` ha la sua prova ripetuta (`finte/senza-il-secondo.txt`: 12 su 12 sfugge senza). Nessuna corsa mia: le prove lasciate non danno dubbi.

### Strengths

- Il banco finge il server che parla RCON e tiene il vero `rcon.py`: `checked` si prova davvero, anche con il rifiuto in parole non riconosciute e con il server appeso.
- L'ordine in `alive` è motivato nel commento (`client_shot.sh:652-653`) e tenuto da due mutanti.
- Il limite trovato (il file del giocatore che non si salva dà solo un avviso senza il nome della mod) è verificato con `check_log.py` e scritto in README e §13 invece di lasciare la promessa più larga di prima.
- Modifiche piccole, sul posto: poco attrito per il ramo che tocca gli stessi file.

### Issues

#### Critical (Must Fix)
Nessuno.

#### Important (Should Fix)
Nessuno.

#### Minor (Nice to Have)
- `tools/client/client_shot.sh:791` (testo dato dal brief): il messaggio non dice dove guardare, a differenza degli altri `fail`. In quel caso `log-check.txt` non viene scritto, e la ragione sta in `rcon.log` o in `gradle-server.log`. Rimedio, se chi coordina vuole scostarsi dal testo del brief: aggiungere `(risposta in $out/rcon.log, log del server in $out/gradle-server.log)`.

### Assessment

**Task quality:** Approved

**Reasoning:** I tre difetti sono chiusi con controlli che si sono visti fallire per il motivo giusto e passare in due corse vere; i testi corrispondono al codice. Resta solo un messaggio d'errore che potrebbe indicare il log.
