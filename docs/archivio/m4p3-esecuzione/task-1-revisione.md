### Spec Compliance

- ✅ Conforme. I quattro file della lista hanno il loro hunk: `tools/art/names.py` (nuovo), `tools/check_art.sh:41-47` (il blocco del brief alla lettera, dopo `selftest.py` e prima di `build.py`; intestazione aggiornata, :2-7), `tools/README.md:16`, `tools/art/README.md:19-25` e `:129-145`. Niente sotto `src/`, `graphify-out/` o `docs/memoria/`.
  - Elenco: 21 alternative, uguali e nello stesso ordine a quelle di `docs/memoria/regole.md` (confronto in memoria, senza stampare parole: True).
  - Contratto: uscite 0/1/2, solo `file:riga` o la cartella, mai il testo (`names.py:93-127`); byte 0 = binario; salta `node_modules`, `out`, `__pycache__` (:67, :106).
  - "1 vince su 2" quando c'è sia un nome sia un percorso che manca (:127): scelta lasciata aperta, dichiarata nella docstring (:13-15) e provata (:178).
  - Aggiunte oltre il brief (nomi delle cartelle, `***` nei percorsi stampati): piccole, servono a non scrivere un nome in un registro pubblico.
  - `OK names: 47 casi` compare nell'uscita di `check_art.sh`: viene dal blocco imposto dal brief; "nessuna riga" va letto come nessun `file:riga`.
- ⚠️ Non verificabile dal diff: `OK art` e gli altri comandi di fine task (non rifatti, per il limite di CPU; `task-1-prove/07` e `08` riportano le uscite attese); 502/316 invariati perché `src/` non cambia. Restano a chi coordina: far chiamare lo script da `docs/memoria/regole.md`, aggiornare il grafo.

### Strengths

- La prova confronta esattamente (uscita, righe, numero di errori) (`names.py:139-160`) e di un caso fallito non stampa ciò che è uscito (:145-146): non può far trapelare un nome nella CI.
- Percorsi come byte, ricerca senza decodifica (:93-116): Latin-1 coperto. Cartella assente, vuota, file illeggibile e collegamento rotto non passano per puliti (:108-122, :176-180).
- Rosso visto davvero: `task-1-prove/01` (46 casi falliti su 47) e `06` (il nome piantato esce come `tools/art/swing.py:38`, senza testo).
- README veri e con i limiti dello strumento scritti (`tools/art/README.md:135-136`).
- Controlli rifatti qui: `--selftest` → `OK names: 47 casi`, uscita 0; ricerca sulle quattro cartelle → nessuna riga, uscita 0; ricerca su rapporto e `task-1-prove/` → nessuna riga, uscita 0. `names.py` entro 120 colonne.

### Issues

#### Critical (Must Fix)
Nessuno.

#### Important (Should Fix)
Nessuno.

#### Minor (Nice to Have)

1. `tools/art/names.py:7-8` e `:114` (imposto dal piano: "un byte 0 vuol dire binario"): un file di testo in UTF-16 è pieno di byte 0, quindi il suo contenuto non viene guardato. Verificato: un file UTF-16 con un nome dell'elenco dà uscita 0, in silenzio. La docstring dice "la codifica non conta": è falso per UTF-16/32. Conta perché su un PC Windows certi strumenti scrivono UTF-16 da soli. Rimedio: se il file comincia con un BOM UTF-16/32, decodificarlo, oppure almeno correggere la frase della docstring e quella di `tools/art/README.md:133-134`.
2. `tools/art/names.py:147-188`: la prova ricava le parole dall'elenco stesso, quindi non protegge il suo contenuto. Togliendo un'alternativa in memoria, `selftest()` resta verde con `OK names: 45 casi`, e nulla pretende 47 (né lo script né `check_art.sh`). Il README (:141) dice "21 espressioni". Rimedio possibile: un caso che pretende `len(ALTERNATIVES) >= 21`.
3. `tools/check_art.sh:46-48` (testo imposto dal brief): se fallisce la prova dello script, o lo script si rompe, il messaggio finale parla comunque di "un nome dell'elenco (file e riga sopra)". Le righe `FAIL names:` o la traccia sopra permettono di capire; il messaggio però manda fuori strada.
4. `tools/art/names.py:162` usa `contextlib.chdir`, che esiste da Python 3.11; la riga di `check_art.sh` in `tools/README.md:16` non lo dice. In CI (3.12) e con il numpy fissato in `requirements.txt` non succede nulla; con un Python più vecchio la prova cade e, per il punto 3, sembra un nome trovato.

### Assessment

**Task quality:** Approved

**Reasoning:** Lo script, il passo di `check_art.sh` e i documenti fanno quanto chiesto, con una prova precisa e un rosso documentato; restano solo limiti minori, il principale (UTF-16) ereditato dalla regola del piano.
