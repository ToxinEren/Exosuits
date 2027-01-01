### Finding Verdicts

- **1. Tuta che compare aperta e si richiude: passava** — ADDRESSED. `tools/client/m4e_shots.sh`, `appears_check`: `muove` conta ogni fotogramma non `dopo`, anche prima del primo `dopo`, con almeno la metà delle luci della schiena del primo `dopo` (`$7` è la colonna delle luci, `$NF` la classe); `indossa` chiede anche `altri=0`. Vale anche per `ritorno`, quindi non serve il ripiego "scriverlo fra ciò che non si prova".
  - Rosso con fotogrammi veri sulle due varianti (`task-5-prove/giro1-montaggi.txt`): con lo script di `58f9a59` "compare aperta" (di quattro tick o tutta) passa in `indossa` sulle due varianti e in `ritorno` su forge, e "braccia che si chiudono" passa dappertutto; con quello nuovo cadono con `muove` 13-17 e 4-5.
  - Verde sulle due corse intere: 48 su 48 (`giro1-corse-intere.txt`), `indossa` e `ritorno` con `muove=0`.
  - La soglia regge: ho riletto i `.csv` rimasti di `indossa` e `ritorno`; nelle corse giuste `muove=0`, e il massimo sotto soglia in `ritorno` è 56, contro 3258-3354 luci della tuta, come dice il commento.
  - Resta fuori il solo elmo nei primi 450 ms; è scritto in testa allo script e nel README.
- **2. `WIDE_TODAY=47`, `WIDE_HEAVY=31`** — ADDRESSED. Ora 50 e 30 in `m4e_shots.sh`, con la regola nel commento: metà di 100 e di 75 (minimi misurati su `1.21.1-neoforge`), per difetto alla decina. Anche con 103 e 76 si ottiene lo stesso. I film delle due corse passano (`aperta piu' larga di` 103/76 e 91/67).
- **3. Misura fallita che dava `ok`** — ADDRESSED, e il rilievo non era un buco reale: **l'implementatore ha ragione**. `verdict` (`tools/client/measure_lib.sh:228`) mette KO ogni riga che contiene `misura-non-riuscita`, e `appears_check` gli passava `"$m, $after"`. Il montaggio "un film che non si misura, con accanto il `.csv` di una misura riuscita" è già `KO` con lo script di `58f9a59`, sulle due varianti. Il revisore precedente aveva guardato la condizione interna (`-1 < 490`) senza `verdict`. Adesso la condizione cade anche da sé, perché `val "$m" dopo` dà `-1`.

**Il conto dei dieci tick: l'implementatore ha ragione.** In `step2-124-ingressi.txt`, accorciando di 100 ms e applicando le soglie 490/470 ai dizionari `ms`, ho rifatto la somma: passano 14 su 62 di oggi e 23 su 62 del pesante, cioè 37 su 124 (30%). Sugli elenchi fra parentesi quadre (un fotogramma più in là) passano 47 e 32, cioè 79 su 124 (64%): è il "due su tre" della prima revisione. `course` in `film.py` prende l'inizio dell'ultimo fotogramma, quindi la misura è la prima. Che l'elenco fosse etichettato `ms` nella versione precedente del file non lo posso vedere; la coincidenza dei numeri lo rende credibile.

### New Breakage in the Fix Diff

None. Un `.csv` mancante lascia `seen` vuoto e il controllo cade; un film senza alcun `dopo` cade per `dopo < 60`; `altri=0` in `indossa` è verde in tutte le corse giuste che ho riletto. `src/` non cambia e il fine task su `5b7f040` è riportato `OK` (`giro1-fine-task.txt`).

### Out-of-Scope Observations

None.

### Controlli fatti

Letti il diff, la sezione delle correzioni, `giro1-*.txt`, `step2-124-ingressi.txt`, `verdict`/`val`, `film()`, `classes`/`course` di `film.py`; `awk` sui `.csv` di `indossa`/`ritorno` già presenti. Nessun film, client, server, Gradle o selftest eseguito.

### Verdict

**Fix round:** All findings addressed, no new Critical/Important breakage.
