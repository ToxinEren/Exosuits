### Spec Compliance

- ✅ Conforme. Diff `9ad5ca1..b79b401`, confrontato voce per voce:
  - `m4b_shots.sh`: passi 2 bis e 11-22 uguali ai comandi di RP§3.4; 19 scatti e 20 controlli (`run_checks checks 20`, `tools/client/m4b_shots.sh:718`), con `preset-file` come nello Step 1 (:714); il mondo nasce con il preset 3 blu (:517).
  - Soglie: ognuna e' la meta' arrotondata per difetto alla decina del misurato (14747→7370, 6293→3140, 3926→1960, 1060→530, 960→480, 7341→3670, 9168→4580, 2519→1250, 240→120); `COST_HEIGHT_MIN` 30 viene da RP§3.5.
  - `m4a_shots.sh`: misura lime dentro `anteprima` (:396). `m4p2_shots.sh`: scatto e controllo `prova-pesante` (:420), 7 controlli.
  - `tools/client/README.md` aggiornato; "All: N" sparito da `tools/`.
  - Cinque resti dell'incarico, ognuno con il suo caso: `client_shot.sh:428-433` (caso :198-213), `unset` nelle 12 sequenze (`measure_lib.sh:422-441`), `preset_file.py --selftest` (:123), casi di `quattro.sh` in `prova.sh` (`quattro.sh:22`), `stato_config` in `server.sh:241` (casi `config-*`).
  - Scarto dal testo di RP§3.5, motivato e giusto: lo zero di `tavolozza` si guarda in `colore-livello` (design §21.4, punto 2), con il falso cambiato di conseguenza.
  - Nel diff niente `src/`, `tools/art/`, `docs/test-in-gioco/`, `docs/memoria/`, `graphify-out/`; nelle righe aggiunte nessun rimando a piano o task e nessun nome vietato (le righe di attribuzione dei commit sono l'eccezione prevista).
  - File fuori dall'elenco del brief (le altre `m*_shots.sh`, `client_shot.sh`, `measure_lib.sh`, `preset_file.py`, `tools/server/`, `tools/README.md`): tutti chiesti dai resti dell'incarico o dalla regola sui documenti.
- ⚠️ Non verificabile dal diff:
  - Le sequenze sulle due varianti Fabric: le corre il task dopo; le frasi "su 1.21.1-neoforge e 1.20.1-forge" andranno aggiornate li'.
  - `docs/test-in-gioco/m4b-riparare-verniciare.md`, citata da `m4b_shots.sh` e dal README, non c'e' ancora (Task 12).
  - RP§3.5 (`prove.md`, riga `tavolozza`) resta con lo 0 in `dipinto`: se lo studio va corretto, tocca a chi coordina.

### Strengths

- Ogni controllo nuovo ha il suo scatto falso, e in piu' dieci casi per le meta' dei controlli; in `task-10-prove/falsi-m4b.txt` e `falsi-m4a-m4p2.txt` cade sempre il controllo nominato, e la copia buona da' 20, 9 e 7 `ok`.
- I rossi sul codice di prima sono quelli attesi (`fine-task.txt`: `cp: cannot stat` per il file nel mondo, dodici `FAIL` per le sequenze, uso di `preset_file.py`).
- Le prove reggono: i log delle sei corse finiscono in `OK`; le righe dei controlli di vernice di `m4b` sono identiche fra neoforge e forge (confrontate); `preset-salvato` e `preset-applicato` differiscono per 0 pixel, come dice il commento di testa; guardati `rotto`, `preset-prova`, `prova-pesante`, `applica-2-sopravvivenza`, `sola-lettura-salva`: mostrano cio' che il rapporto dice.
- Il confronto al pixel fra prova, dipinto e preset applicato prova "si compra cio' che si vede" senza soglie.
- `measure_lib.sh --selftest` fa partire le sequenze vere: vale anche per quelle che verranno.
- `preset_file.py --selftest` controlla la forma del file contro nomi e UUID scritti a mano, non contro le costanti dello script.

### Issues

#### Critical (Must Fix)

Nessuno.

#### Important (Should Fix)

Nessuno.

#### Minor (Nice to Have)

1. `tools/client/m4b_shots.sh:662` (`costo`) e :654 (`regioni`): `costo` guarda solo quanti pixel cambiano e l'altezza, `regioni` solo quanti pixel. Una riga dei costi in rosso ("you lack") con sei tinte in mano, o un secondario provato nel colore sbagliato, passerebbero. Sono le misure chieste da RP§3.5; per chiudere basta aggiungere a `costo` "0 pixel FF5555 in `COST_RECT`" (la misura del rosso c'e' gia', `task-6-prove`).
2. `tools/client/measure_lib.sh:430-434`: il giro delle sequenze vere eredita le `<SEQUENZA>_SOLO_CONTROLLI` di chi lancia il selftest. Con `M4B_SOLO_CONTROLLI=1` nell'ambiente la sequenza salta il client e il selftest dice `FAIL: m4b_shots.sh non chiama client_shot.sh` (dedotto dalla lettura, non provato). Toglierle prima del ciclo.

Fuori dal diff, gia' detto nel rapporto dell'implementatore (punto 4): `EXO_SHOT_SERVER_CONFIG` ed `EXO_SHOT_CLIENT_PREFS` che puntano dentro le cartelle `config/` di esecuzione hanno lo stesso difetto del file dei preset. Non e' di questo task; da decidere se farne uno.

### Assessment

**Task quality:** Approved

**Reasoning:** Le tre sequenze e i cinque resti fanno cio' che brief e incarico chiedono, con soglie coerenti con le misure e ogni controllo visto cadere. Restano due rifiniture che non toccano l'affidabilita' delle corse fatte.

---

Come e' stata fatta: diff letto a passate (le righe aggiunte del README oltre i 1500 caratteri non lette per intero); fuori dal diff solo RP§3.4-3.5 (rischio: passi o falsi diversi dallo studio), le prove e gli scatti del task (rischio: evidenza dichiarata e assente), la riga `rm -rf "$sdir/world"` di `client_shot.sh` (rischio: un altro posto svuotato oltre ai due rifiutati) e le durate nei log (rischio: tempi scritti nei commenti senza riscontro). Nessuna prova rilanciata.
