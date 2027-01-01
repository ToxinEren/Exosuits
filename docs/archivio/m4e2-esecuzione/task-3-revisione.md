### Spec Compliance

- ✅ Conforme. Il diff tocca i due soli file del task (`tools/client/m4e_shots.sh`, `tools/client/README.md`): niente in `src/`, `graphify-out/`, `docs/memoria/`.
  - S1: nelle due `s1-*.txt` `fila-fronte`, `fila-retro`, `piazzato-oggi`, `piazzato-pesante` e `stazione-aperta` sono uguali al byte, sulle due varianti.
  - S2 e S3: `row_check` (da `m4e_shots.sh:556`) fa riposo, 0/100, scambiati, 33/66 e pezzi (senza elmo e stato 2 a 50, nudo a 100) nelle due corporature; `OPEN_MAX=10` (`:261`) è il doppio del massimo (5 e 4 nelle righe di `sequenza-intera-*.txt`), sotto 70.
  - S4: nei due buio `fuori=0 mancanti=0`, 30 e 29 `attesi` negli occhi di B e di C, soglia 10 (`:269`).
  - S5 e S6: `own_check` (da `:594`), 0 pixel nel braccio e nell'anteprima, nelle due corporature.
  - Soglie `SUIT_MIN`, `ARM_MIN`, `PREVIEW_MIN`, `DOCKED_MIN`, `OWN_MIN`, `EYES_MIN`: ricalcolate, ognuna è la metà della misura scritta accanto, per difetto alla decina.
  - Conto dei controlli: 30 + 16 = 46, come dichiarato a `run_checks` e come in testa allo script.
- ⚠️ Non verificabile dal diff:
  - L'attribuzione, in S1, delle differenze al giocatore che ondeggia e alla vignetta: letti solo i testi, nessuna immagine aperta né misurata.
  - I difetti messi apposta e gli scatti falsati: visti solo nelle uscite testuali (`rosso-quattro-difetti.txt`, `scatti-falsati.txt`), non rieseguiti.
  - Le due varianti Fabric: non provate (dichiarato; tocca al Task 7).
  - JUnit e test in mondo non rifatti: `src/` non cambia (`fine-task.txt`), il conto resta 613 / 374.

### Strengths

- Gli zeri non passano a vuoto per S5: lo stesso controllo vuole il braccio dipinto, il telaio in vista aperto e l'elmo della propria tuta cambiato (`m4e_shots.sh:594-607`).
- Le quattro strisce coprono tutto lo scatto: nessun pixel della fila resta fuori dal conto.
- Una misura fallita fa cadere il controllo (`val` rende -1, `verdict` riconosce `misura-non-riuscita`).
- `M4E_SOLO_POSE=1` non tocca le cartelle dei film; il `rm` dei film è protetto con `${out:?}`.
- L'errore di S5 passato a vuoto è stato trovato, corretto (`:416`) e dichiarato, con la soglia `OWN_MIN` che lo fa cadere.

### Issues

#### Critical (Must Fix)

Nessuno.

#### Important (Should Fix)

1. `tools/client/README.md:371-375`: la riga del difetto 1 (le ossa scritte solo a tuta non a riposo) viene da una versione superata della sequenza, e il README la presenta come prova di quella consegnata.
   - `task-3-prove/rosso-quattro-difetti.txt:7-14` attende al più 70 sbagliati su almeno 6880 e «nell'elmo della propria tuta almeno 10»; lo script consegnato ha 10, 7820 e 520 (e 2660). I difetti 2, 3 e 4 portano invece le soglie nuove.
   - In quella corsa c'era ancora l'errore di S5: `pesante-braccio` ha «cambiati nel telaio in vista 0», quindi cadeva anche senza il difetto, e i «47 552 pixel nel braccio» sono misurati con lo scatto a riposo già falsato.
   - Perché conta: è il rosso del difetto principale che il cancello deve vedere (cade S2, e secondo il README anche il braccio nel pesante), e «ogni volta sono caduti i controlli che dovevano, e nessun altro» non è provato per lo script finale. Le cadute di S2 (`fermo pixel` 4982-10 926) non dipendono dalle soglie e restano valide.
   - Rimedio: rifare il difetto 1 con lo script finale (una corsa di `pose`, circa tre minuti e mezzo), aggiornare la prova, il README e il rapporto con le misure nuove.

#### Minor (Nice to Have)

1. `tools/client/m4e_shots.sh:608-610`: `pose/<c>-anteprima` da solo non prova che le due prove fossero in corso (telaio a 100, propria tuta a 50); lo dice solo `pose/<c>-braccio`, sugli scatti vicini. Basta scriverlo nel commento del controllo, o pretendere anche lì il cambiamento del telaio e dell'elmo.
2. `tools/client/m4e_shots.sh:547`: `reference()` butta lo stderr di `suit_reference.py`; un KO dice `misura-non-riuscita` senza il perché, mentre `film()` (da `:484`) riporta la riga `ERRORE:`.
3. `tools/client/measure_lib.sh:4`: la testata dice ancora che `m4e_shots.sh` controlla i film; ora misura anche scatti. Fuori dai file del task, segnalato dall'implementatore: lo decide chi coordina.

### Assessment

**Task quality:** Needs fixes

**Reasoning:** La sequenza fa ciò che il task chiede, con controlli che possono cadere e soglie coerenti con le misure. Resta da rifare il rosso del difetto 1 sullo script consegnato, perché il README ne riporta misure prese con una versione precedente e in parte falsata.

Controlli fatti fuori dal diff: `measure_lib.sh` (`val`, `verdict`, `finish`: rischio che una misura fallita passi per buona, o che il suffisso dato a `finish` rompa l'uscita; nessuno dei due) e le uscite in `task-3-prove/` (rischio che le misure citate non corrispondano; corrispondono, salvo il punto Important).
