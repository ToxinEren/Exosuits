### Spec Compliance

- ✅ Conforme. Controllati nel diff, contro il brief:
  - Funzioni della tabella "Lo scheletro delle sequenze", con `problems`, `missing`, `failed`: `tools/client/measure_lib.sh:78-133`; `close`, `rect_of`, `near`, `judge` spostate com'erano; `CRITERIA` scritto da `COVER_MIN`/`COVER_MAX` (`measure_lib.sh:223-226`), con 300 e 1400 il testo resta quello di prima; `--selftest` solo da eseguito (`measure_lib.sh:234`).
  - Step 2: i casi del brief ci sono tutti nel selftest (`measure_lib.sh:295-355`), sia le uscite sia i codici confrontati per intero.
  - Step 4: le sei sequenze caricano il file prima di avviare qualunque cosa e perdono le copie. Passi, riquadri, soglie e controlli non compaiono nel diff; le variabili `EXO_SHOT_*` di ogni chiamata sono quelle di prima (diff, e le righe in fondo a `confronto-esecuzioni.txt`).
  - Step 5: il confronto copre davvero le sei sequenze, su cartelle buone e guastate. Ho letto `confronto_controlli.py` e la sua uscita: per ciascuna la buona, uno scatto tolto per ogni sottocartella, uno scatto scambiato che fa fallire controlli nominati, un `log-check.txt` con una riga e uno che manca (nella prima cartella e in tutte), la variante sconosciuta con e senza "solo controlli". L'attesa si calcola dall'uscita della BASE e si confronta per intero, con il codice; le sole differenze sono le tre volute più il codice 2. 50 confronti, 0 non attesi.
  - In più, `confronto_esecuzioni.py` copre il ramo delle esecuzioni, che "solo controlli" non attraversa: stesse chiamate, stesse uscite; 49 confronti, 0 non attesi. L'unica differenza nei file (`m3d`, A uscita subito: ora toglie anche i suoi scatti vecchi) è quella che `fresh` vuole.
  - Step 6: `task-7-prove/client-vero.txt`, `m4a` e `m4p1` `OK` su 1.21.1-neoforge. Step 7: `m3c_shots.sh` cambia solo testi, la regola e i codici restano (`m3c-regola.txt`). Step 8: `tools/client/README.md` aggiornato.
  - `src/` e `graphify-out/` non sono nel diff (9 file, tutti in `tools/client/`); comandi di fine task in `fine-task.txt`, tutti 0, senza avvisi; conti 497/312 invariati per la Decisione 19.
- ⚠️ Non verificabile dal diff, per chi coordina:
  - `m3d`, `m4b`, `m4c`, `m4d` nuove non sono passate dal client vero, e le altre tre varianti nemmeno: è il Task 9 per le sequenze.
  - `docs/test-in-gioco/m3c-giocarci.md:192` dice ancora che nessun "moved wrongly" vale "client e server d'accordo sul movimento": è la lettura che lo Step 7 corregge nello script. È fuori dai file del task.

### Strengths

- La libreria è piccola e ogni funzione fa una cosa; le sequenze si riducono a `fresh`/`run_shots`/`logs_read` e `want_shots`/`run_checks`/`finish`, e tengono per sé solo ciò che è loro (preferenze di `m4c`, log del percorso di `m4p1`).
- Il selftest guarda uscita, stderr e codice di sequenze finte in shell separate, senza client; il rosso è riportato (19 casi su 20) e 52 difetti messi apposta sono tutti visti (`mutazioni.txt`).
- Le prove del prima e dopo vanno oltre il brief (il ramo delle esecuzioni, le variabili ereditate).
- Nessun conflitto di nomi fra la libreria, ora caricata in testa, e le sequenze: controllato con grep su definizioni di funzione, elenchi e variabili `CRITERIA`/`RIGHT`/`LEFT`/`SAME`/`measure`/`here`; `bash -n` sui sette file passa.

### Issues

#### Critical (Must Fix)
Nessuno.

#### Important (Should Fix)
Nessuno.

#### Minor (Nice to Have)

1. `tools/client/measure_lib.sh:94`: un `CLIENT_SHOT` ereditato dall'ambiente sostituisce `client_shot.sh` anche nelle sequenze vere, senza dirlo, mentre le sequenze tolgono apposta le `EXO_SHOT_*` ereditate. Il nome è del brief ("per la prova") e l'implementatore lo segnala. Rimedio piccolo: `unset CLIENT_SHOT` al caricamento, e nel selftest assegnarlo in `start` dopo il `source`.
2. `tools/README.md:8`: `measure_lib.sh` è ancora descritto solo come "gli aiuti comuni dei controlli". Non è falso, ma ora è lo scheletro delle sequenze: basta mezza riga.

### Assessment

**Task quality:** Approved

**Reasoning:** Il rifacimento tiene misure, soglie, codici e ultima riga, con le sole differenze volute, e il confronto prima/dopo lo mostra per tutte e sei le sequenze su cartelle buone e guastate. Restano due rifiniture.

Controlli fatti: diff letto in più parti, per intero; fuori dal diff solo i grep sui conflitti di nomi, l'intestazione "Uscita" di `m4p1_shots.sh` (righe 294-308, dice già la regola comune), `tools/README.md:8`, la riga 192 della checklist `m3c` e le prove in `task-7-prove/`. Nessun test rifatto: nessun dubbio che le uscite riportate non risolvano.
