### Spec Compliance

- ✅ Spec compliant. Base `679e296`, head `b494746`: 13 file, tutti in `tools/client/`; nulla in `src/`, `docs/`, `graphify-out/`.
  - Step 1: `run_checks <funzione> <quanti>` obbligatorio e intero positivo (`measure_lib.sh:130-139`); `finish` confronta valutati e dichiarati (`measure_lib.sh:141`); caso dell'errore aritmetico (`measure_lib.sh:370-375`). Numeri ricontati sulle chiamate a `verdict`/`judge`: m3d 14, m4a 9, m4b 9, m4c 17, m4d 11, m4p1 16 (12 + 4), m4p2 6 (il ciclo giorno/buio vale 2). Tornano.
  - Step 2: due casi in `measure_lib.sh`, uno in `arm_measure.sh:321`; in `05-guasti-prova-nuova.txt` i sette guasti richiesti sono tutti visti.
  - Step 3: `m3c_shots.sh:139`, `client_shot.sh:782-789` (il `log-check.txt` vuoto si toglie).
  - Step 4: `13-solo-controlli-confronto.txt`, sette sequenze, righe `ok` uguali fra corsa, prima e dopo.
  - Aggiunte: `m4p1_shots.sh:915` (`-s`), ragione corretta nella testata di `m3c2_shots.sh` e nel README.
- ⚠️ Non verificabile senza il client vero: il comportamento di `client_shot.sh` e di `m3c_shots.sh` dentro una corsa reale (provati solo con programmi finti, `06-log-prima.txt` / `07-log-dopo.txt`). Lo proveranno le corse che seguono; una corsa sana non dovrebbe cambiare esito, perché `server.log` si copia alla chiusura di `client_shot.sh`, prima che `m3c` lo legga.

### Strengths

- Il conto sta in un posto solo (`verdict` conta, `finish` confronta) e copre le due direzioni, controlli in meno e in più; `run_checks` mai chiamato con controlli valutati fallisce (`expected=0`).
- Nessuna sequenza che prima finiva bene può ora fallire per il conto: nelle funzioni dei controlli non ci sono `return`, `exit` né rami su `$variant`, i cicli che contengono `verdict` girano su liste fisse, nessun `verdict`/`judge` sta in una sottoshell o in una pipeline, e `judge` chiama `verdict` anche con il riquadro vuoto (`measure_lib.sh:212-220`). Quindi il numero è lo stesso sulle quattro varianti.
- `set -u`: `expected` è sempre definito e `"${2:-}"` è protetto. Le sette sequenze usano solo `set -u`; `verdicts=$((verdicts + 1))` regge anche con `set -e`, con un caso che lo prova.
- `m4p1_shots.sh`: un errore dentro `course_checks` o i log mancanti abbassano il conto (12 su 16) anche se la ragione esplicita non si aggiunge.
- `m3a`, `m3b`, `m3c`, `m3c_rules`, `m3c2` non caricano `measure_lib.sh`: il conto non li tocca, le code finali sono quelle di prima salvo la nuova guardia di `m3c`.
- Testate e README seguono il comportamento nuovo, compreso "in fondo al controllo dei log".
- Rifatti qui nel clone: `OK measure_lib`, `OK arm_measure`, `OK passi`, `OK sources`, tutti con uscita pulita.

### Issues

#### Critical (Must Fix)

Nessuno.

#### Important (Should Fix)

Nessuno.

#### Minor (Nice to Have)

- `tools/client/client_shot.sh:782-789`: la redirezione crea `log-check.txt` vuoto prima che `check_log.py` abbia finito. Se lo script viene terminato o interrotto in quella finestra (pochi secondi), il file vuoto resta e una forma "solo controlli" lo legge come "log puliti". È preesistente e fuori dal testo del task (che chiede il caso del codice diverso da 0). Rimedio: scrivere in un file temporaneo e rinominarlo dopo che il codice è noto.
- `tools/client/client_shot.sh:785-786`: se `check_log.py` si ferma con una traccia (che `2>&1` scrive nel file), il messaggio dice "N righe del mod fuori dall'elenco". L'esito è giusto (FAIL), la ragione no. Preesistente; basterebbe distinguere in base a `$code` anche quando il file non è vuoto.
- `tools/client/client_shot.sh:787-789` e `tools/client/m3c_shots.sh:139`: nessuna prova nel repository tiene ferme le due guardie nuove; il rosso e il verde sono solo negli script di prova fuori dal repository. Il task non ne chiedeva una.

### Assessment

**Task quality:** Approved

**Reasoning:** I tre punti e le due aggiunte fanno ciò che è chiesto; non ho trovato modi nuovi per finire con `OK` saltando un controllo, né per far fallire una corsa sana. Restano solo rifiniture, due delle quali preesistenti.
