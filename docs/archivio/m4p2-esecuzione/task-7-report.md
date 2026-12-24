# Rapporto del Task 7: lo scheletro delle sequenze in `measure_lib.sh`

**Stato: FATTO.** Ramo `m4p2-banco`, BASE `4e977ed`, un commit, non mandato al remoto: `2594098` "tools: lo scheletro delle sequenze del client in un posto solo, con la sua prova".

Non provato: `m3d`, `m4b`, `m4c` e `m4d` nuove nel client vero (il Task 9), e le altre tre varianti. Per quelle quattro c'è il confronto con gli script della BASE, qui sotto.

Cartelle di lavoro in `<scratchpad>/m4p2/t7/` (`vecchi/` gli script della BASE, `buone/` le cartelle buone, `nuove/` le corse degli script nuovi, `log/` le uscite). Prove in `task-7-prove/`.

## Che cosa c'è di nuovo

- **`tools/client/measure_lib.sh`** tiene lo scheletro comune delle sei sequenze: `known_variant`, `fresh`, `run_shots`, `logs_read`, `want_shots`, `run_checks`, `finish`, con gli elenchi `problems` e `missing` accanto a `failed`; e gli aiuti `close`, `rect_of`, `near` e `judge`, spostati com'erano. `CRITERIA` si scrive da `COVER_MIN` e `COVER_MAX`. Eseguito con `--selftest` prova lo scheletro senza client (20 casi, 0,25 s).
- **Le sei sequenze** (`m3d`, `m4a`, `m4b`, `m4c`, `m4d`, `m4p1`) lo caricano in testa e perdono le loro copie. Passi, riquadri, soglie, controlli e variabili `EXO_SHOT_*` sono quelli della BASE.
- **`m3c_shots.sh`**: solo i testi su "moved wrongly".
- **`tools/client/README.md`**: l'uso, la voce di `measure_lib.sh`, le regole comuni nelle voci delle sequenze, la riga di `m3c_shots.sh`.

`src/` non è toccata.

## Le prove

### RED (Step 2)

`bash tools/client/measure_lib.sh --selftest`, con la sola prova e senza le funzioni: 19 casi `FAIL:` su 20, uscita 1, per esempio

```
FAIL: un'uscita con 3: uscita 127, attesa 1
  atteso:  controlli girati
  atteso:  stderr: FAIL 1.21.1-neoforge: client_shot.sh e' uscito con 3
  trovato: stderr: sequenza: line 5: run_shots: command not found
  ...
```

È il rosso atteso: le funzioni non c'erano (`known_variant`, `run_shots`, `logs_read`, `want_shots`, `run_checks`, `finish`, `close`, `rect_of`, `judge`: `command not found`). Il ventesimo caso, che la prova non parta quando il file si carica con `source`, passava già; l'ho visto rosso con un difetto apposta. Uscita intera in `task-7-prove/rosso-selftest.txt`.

### GREEN (Step 3)

`bash tools/client/measure_lib.sh --selftest` → `OK measure_lib`, uscita 0.

In più, 52 difetti messi uno alla volta in una copia della libreria (`task-7-prove/mutazioni.py`): il selftest li vede tutti (`mutazioni.txt`: `52 difetti, 0 non visti`).

### Le uscite sono le stesse (Step 5)

`task-7-prove/confronto_controlli.py`, in "solo controlli", script della BASE contro script nuovo, su copie delle cartelle buone di 1.21.1-neoforge: `50 confronti, 0 non attesi` (`confronto-controlli.txt`). Per ogni sequenza: la cartella buona; uno scatto tolto (uno per ogni sottocartella); uno scatto sostituito da un altro; un `log-check.txt` con una riga, nella prima cartella e in tutte; un `log-check.txt` che manca, nella prima cartella e in tutte; una variante sconosciuta, con e senza "solo controlli"; per `m4p1` anche `percorso/server.log` che manca. Codici e uscite, righe `ok`/`KO` comprese, sono uguali tranne le tre differenze volute:

| Differenza | Dove | Prima | Ora |
|---|---|---|---|
| il suffisso `(esecuzione saltata, solo i controlli)` | `m3d`, `m4c` | non c'era | c'è, come nelle altre |
| un `log-check.txt` non vuoto | `m3d`, `m4c` | `OK` | `FAIL … esecuzione A: avvisi del mod fuori elenco in …` |
| un `log-check.txt` che manca | `m3d`, `m4a`, `m4b`, `m4c`, `m4d` | `OK` | `FAIL … manca …, l'esecuzione non e' arrivata al controllo dei log` |

Una variante sconosciuta esce con 2 in tutte e sei, con e senza "solo controlli", e non tocca la cartella. Prima `m3d` e `m4c` uscivano con 1; in "solo controlli" stampavano addirittura `OK 1.19.2-forge`.

Il confronto in "solo controlli" non passa dal ramo delle esecuzioni, che è metà di ciò che si è spostato. Perciò, oltre al brief, `confronto_esecuzioni.py`: vecchio e nuovo contro un client finto che annota variante, cartella, passi e variabili `EXO_*` di ogni chiamata, con ogni esecuzione che fallisce in tre modi (uscita 3, avvisi, uscita subito), cartelle con i resti di una volta prima e variabili ereditate sbagliate: `49 confronti, 0 non attesi` (`confronto-esecuzioni.txt`). Le chiamate sono identiche. Una sola differenza, nei file e non nelle uscite: se l'esecuzione A di `m3d` esce subito, i suoi scatti di una volta prima ora vengono tolti, come nelle altre.

### Nel client vero (Step 6)

Su 1.21.1-neoforge, con gli script nuovi: `m4a_shots.sh` `OK`, 9 controlli, 169 s; `m4p1_shots.sh`, tre esecuzioni, `OK`, 15 controlli, 454 s; tutti i `log-check.txt` vuoti (`task-7-prove/client-vero.txt`). Contro le cartelle buone misurate con gli script della BASE: `m4a` uguale al pixel; in `m4p1` cambiano `indossato`, `finestra` e il conto nello scatto intero di `torso`, di 11-13 pixel i primi due (e un pixel di larghezza) e di 152 su 9 000 il terzo, che è solo informativo. Sono misure che dipendono dalla posa delle braccia e che il README dà già per variabili, tranne `torso`, dove la testata dello script parla delle braccia che oscillano.

Le cartelle buone (Step 1): `m4a`, `m4p1` e `m4d` copiate dai Task 1, 5b e 6b; `m3d` (219 s), `m4b` (190 s) e `m4c` (413 s) fatte con gli script della BASE, tutte `OK` con i `log-check.txt` vuoti.

### "moved wrongly" (Step 7)

`m3c_shots.sh` della BASE e nuovo con un `client_shot.sh` finto (`m3c-regola.txt`): senza la riga uscita 0; con la riga `ERRORE:` e uscita 1; con la riga e un client uscito con 3, uscita 3. Codici uguali, cambia solo il testo. Il client vero non l'ho rifatto per `m3c`.

Dopo le corse e i confronti ho cambiato solo un commento della libreria e una frase del README; il selftest e i 52 difetti sono rifatti dopo.

## Comandi di fine task

`git diff --stat 4e977ed -- src` è vuoto: per la Decisione 19 build, conto dei JUnit, `check_jars.sh` e test in gioco sono saltati, e i conti restano 497 e 312. Uscite in `task-7-prove/fine-task.txt`, tutte con codice 0:

| Comando | Uscita |
|---|---|
| `bash tools/check_sources.sh` | `OK sources` |
| `bash tools/check_data.sh` | `OK data` |
| `bash tools/check_art.sh` | `OK art` |
| `bash tools/client/arm_measure.sh --selftest` | `OK arm_measure` |
| `bash tools/client/client_shot.sh --selftest` | `OK passi` |
| `bash tools/client/measure_lib.sh --selftest` | `OK measure_lib` |
| `git diff --stat main -- tools/log_allowlist.txt ':(glob)**/*.mixins.json'` | vuota |

## File cambiati

In `tools/client/`: `measure_lib.sh`, `m3c_shots.sh`, `m3d_shots.sh`, `m4a_shots.sh`, `m4b_shots.sh`, `m4c_shots.sh`, `m4d_shots.sh`, `m4p1_shots.sh`, `README.md`. Nient'altro.

## Scelte e rilettura

- `m3d` e `m4p1` caricano il file dopo le soglie, le altre quattro subito dopo gli argomenti: `CRITERIA` e `SAME` si scrivono al caricamento e vogliono le soglie già impostate. Prima del caricamento ci sono solo assegnazioni.
- `m4d` chiama `logs_read ""` anche se ha due esecuzioni con un nome: così il testo degli avvisi in "solo controlli" resta quello della BASE, e il percorso dice già quale esecuzione è.
- `m4c` e `m4p1` tolgono da sé i file in più di una volta prima (le preferenze; `client.log` e `server.log` del percorso): sono solo loro.
- Eseguita senza `--selftest`, o con altri argomenti, la libreria scrive `ERRORE:` ed esce con 2.
- Ho riletto il diff delle sei sequenze riga per riga: nessun passo, riquadro, soglia o controllo vi compare.

## Per chi coordina

1. **`docs/test-in-gioco/m3c-giocarci.md:192`** dice ancora che nessun "moved wrongly" vuol dire "client e server d'accordo sul movimento": è l'errore che lo Step 7 corregge nello script. Fuori dai miei file.
2. **Il selftest nuovo non è in nessun elenco**: `docs/memoria/come-si-fa.md:102` e `:140` nominano solo quelli di `arm_measure.sh` e `client_shot.sh`, e la CI non esegue nessuno dei tre.
3. `tools/README.md:8` e `docs/memoria/come-si-fa.md:148` descrivono `measure_lib.sh` solo come aiuti e verdetti dei controlli.
4. **`CLIENT_SHOT` ereditata dall'ambiente** vale anche per le sequenze vere: chi la lascia impostata fa girare un altro script al posto del client. È il nome che il brief vuole; la testata e il README la dicono "per la prova".
5. Una cartella vecchia senza `log-check.txt` ora fallisce in "solo controlli" in tutte e sei: è voluto, ma chi rimisura scatti di parti passate deve aspettarselo.
6. Il grafo del codice è indietro rispetto al commit.
