### Spec Compliance

- ❌ Issues found:
  - S10 (Step 3): i controlli `indossa`/`ritorno` lasciano passare una tuta che compare già aperta e si richiude (Importante 1).
  - Vincolo sulle soglie di pixel (metà del misurato su `1.21.1-neoforge`, arrotondata per difetto alla decina): `WIDE_TODAY=47` e `WIDE_HEAVY=31` (`tools/client/m4e_shots.sh:270-271`) vengono da valori calcolati e non arrotondati, e lo scostamento non è dichiarato (Minore 1).
  - Per il resto c'è tutto: classe `apre` e voci `apre`/`largo`/`ms` con i casi di selftest di Step 1; S7, S9, S10; quattro difetti nel client più un quinto; sequenza intera sulle due varianti (righe `OK` in entrambi i file `step5-sequenza-intera-*`). Il diff tocca solo `tools/client/`; niente `src/`, `graphify-out/`, `docs/memoria/`; conto 48 coerente (`m4e_shots.sh`, `count`).
- Sui due numeri cambiati dal coordinatore: **reggono**.
  - 490/470: con il codice giusto si misurano 533 (oggi) e 500/517 (pesante), quindi 540/520 davano un rosso falso (la prima corsa neoforge è caduta). La scomposizione 50+33+17 è coerente con i dati.
  - Che cosa passa in più: un'apertura di 10 tick può passare sul singolo ingresso. Stima mia, spostando di 100 ms la distribuzione di `step2-124-ingressi.txt`: circa due ingressi su tre, non "uno su tre" come dice il rapporto. Con 14 ingressi tutti da superare, la sequenza resta comunque rossa quasi sempre. I limiti di sopra non cambiano.
  - 450: non fa passare nulla di più negli ingressi, perché un `ms` fra 400 e 449 cadeva comunque sotto 470. In `indossa`/`ritorno` allarga di 50 ms la finestra cieca dell'elmo (parte di Importante 1).
- ⚠️ Non verificabile dal diff: le due varianti Fabric (non provate, Task 7); build e test in mondo non rifatti (il diff non tocca `src/`); non ho guardato film né PNG. `README.md` di radice e `docs/test-in-gioco/m4e-animazioni.md` descrivono ancora la sequenza vecchia, e il piano dice ancora 540/520: da portare al Task 8.

### Strengths

- `classes`/`may_open`/`ajar` (`film.py:238-282`) sono stretti: `apre` solo dopo un `dopo`, una volta sola, mai nell'ultimo mezzo secondo, con luci centrate, lati simmetrici e vernice proporzionata. Negli ingressi, dove si chiede `altri=0`, non ho trovato un modo per far passare una tuta girata, monca, riaperta o ancora aperta in fondo.
- `dopo` è diventato più severo (95 centesimi invece di nove decimi) e le uscite non cambiano, con una prova apposta.
- Prove del rosso solide: 15 casi su 133 prima del codice; 30 difetti su 30 presi in `film.py`; montaggi con fotogrammi veri; cinque difetti nel client, ciascuno con il messaggio che fallisce. L'unico buco noto dei montaggi (pesante senza elmo finché è aperto) è dichiarato.
- `largo` misurato dentro il film toglie l'ondeggio dello scatto; lo scostamento è dichiarato e motivato.

### Issues

#### Critical (Must Fix)

Nessuno.

#### Important (Should Fix)

1. **`tools/client/m4e_shots.sh:593-602` (`appears_check`): una tuta che compare aperta e si richiude passa.** In parte viene dal brief ("almeno un `dopo` e da lì in poi tutti `dopo`"), che però chiede anche che la tuta "non si muove".
   - Il controllo ignora tutto ciò che precede il primo `dopo` e non guarda `altri`. In `indossa`, se la tuta compare già aperta, quei fotogrammi sono `altro` (`apre` vuole un `dopo` prima); poi si chiude, e tutto è `dopo`.
   - `ms` non lo prende se la chiusura finisce entro 450 ms da quando compare: la cima si legge solo da lì, e resta `ms=0`. Per esempio, un conto avanti di 4 tick richiude in 400 ms.
   - Conseguenza: "Rifiuta la tuta che si apre addosso a chi non è appena entrato" vale solo se la si vede partire chiusa. Fra i cinque montaggi di `indossa` e fra i difetti nel client questo caso non c'è (l'ho dedotto leggendo il codice, non eseguito).
   - Rimedio: per `indossa` chiedere anche `altri=0`, perché prima della tuta c'è solo `vuoto` (in tutte le corse di prova `altri=0`, `vuoti=14-17`), e vederlo rosso con un montaggio "compare aperta e si richiude".
   - Per `ritorno` `altri=0` non si può chiedere (10-14 fotogrammi del Nether con il codice giusto): o un criterio apposta, o scriverlo fra ciò che i film non provano (testa dello script e README).

#### Minor (Nice to Have)

1. `m4e_shots.sh:270-271`: 47 e 31 non seguono la regola delle soglie, che lo script stesso applica (righe ~299 e ~312). Con la metà del misurato (100-103 e 75-77) arrotondata alla decina verrebbero 50 e 30; in alternativa dichiarare l'eccezione nel commento.
2. `m4e_shots.sh:599`: se `film.py` fallisce, `val "$m" ms` dà `-1`, che è "meno di 490". Con `M4E_SOLO_CONTROLLI=1` e un `.csv` rimasto da un giro prima, `uguali`/`diversi` vengono da quello e il controllo è `ok` su un film non misurato, contro ciò che dice il README ("un film che non si misura fa cadere il suo controllo"). Nella corsa intera non succede, perché i `.csv` si tolgono prima. Rimedio: aggiungere `[ "$(val "$m" ms)" -ge 0 ]`.
3. `m4e_shots.sh`, condizione `4 * largo >= 3 * wide` negli ingressi: non risulta un rosso in cui cada da sola (un'apertura ad ampiezza ridotta, simmetrica). In `step4` e `step2` cade sempre insieme ad `altri` o `ms`, e nel difetto `REST` è perfino vera (`wide=13`, `largo=16`).
4. `film.py:290`: in `ritorno` `appeared` è il primo fotogramma non `prima`/`vuoto`, che può essere la tuta vista nel Nether, quindi `ms` si conta da lì e non dalla comparsa nell'Overworld. Va verso il più severo, ma se il teletrasporto tardasse oltre 450 ms nel film potrebbe dare un rosso falso.

### Assessment

**Task quality:** Needs fixes

**Reasoning:** La misura degli ingressi è solida e i due numeri cambiati sono giustificati. Il controllo nuovo di chi compare già vestito ha però un falso verde proprio su una tuta che si muove, e si chiude con una condizione in più per `indossa` e una riga onesta per `ritorno`.

### Controlli fatti fuori dal diff

- Rischio "stato vecchio letto dopo una misura fallita": lette `film()`, `val`, `box`, `fresh` e la rimozione dei `.csv` (`m4e_shots.sh:523,533-540`; `measure_lib.sh`).
- Rischio "risultati dichiarati e non presenti": lette le prove in `task-5-prove/` (rosso, mutanti, montaggi, cinque difetti, 124 ingressi, fine task, sequenza intera; di forge solo righe di ingressi ed esito).
- Nessun selftest, film o sequenza eseguiti; diff letto per intero.
