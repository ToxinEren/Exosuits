### Spec Compliance

- **Conforme alla specifica.** Nessun requisito mancante, in più o frainteso.
- **Non verificabile qui:** la prima corsa in CI (Python 3.12, altra macchina): la guarda chi coordina (Step 8 del brief). Le firme: i sei commit hanno l'intestazione `gpgsig`, ma qui manca `allowedSignersFile` e non si possono verificare. Non ho rifatto le impronte dei passi 2-5 una per una (stanno nei corpi dei commit e in `task-3-prove/passo*-verde.txt`), né i rossi di `check_art.sh` (letti in `passo8-rosso.txt`), né Haswell e Sandybridge.

Controlli fatti:

- **Due corse** di `heavy.py` in cartelle vuote sotto `rev3/`, normale e con `OPENBLAS_CORETYPE=Nehalem`: uscita 0, le tre righe `3f9fa27f174102e5` / `6de9c9050a11c682` / `084f9a230016c2fd` in tutte e due, i tre file identici byte per byte.
- **Sei commit** (`git show --stat`): uno per cambio, ognuno con le sue impronte nel corpo. `98f9b66` cambia solo `paint.py`, `34c1e6e` solo `wear.py`, `9429017` `shade.py` e la frase del README.
- **Nomi:** la tabella del rapporto ha 298 righe, 298 nomi distinti vecchi e 298 nuovi; i nomi nuovi sono esattamente quelli che `build()` dà a HEAD (576 cubi, nessuno in più o in meno); i dieci fissati dal brief sono scritti così. Nel diff di `limbs.py` e `upper.py` le chiamate cambiano sul posto, senza spostamenti. `nomi.py` confronta davvero i 576 cubi nello stesso ordine (parte, zona, misure, rotazione, materiale, pila, gemello) e `nomi-verde.txt` dà `OK nomi`.
- **Parole dei dettagli:** 40 dichiarate, tutte usate, ognuna uguale al nome della sua funzione; nessuna parola usata e non dichiarata; `details.py:28-29` ferma ancora una parola sconosciuta con `ValueError` (rosso in `parole-difetti.txt`); l'unico argomento, `ring`, è tradotto in `limbs.py` e in `disc`.
- **Ombra** (`shade.py`): `turn` scrive i prodotti per componenti, `rays` usa `math.sqrt` senza arrotondare, `within_reach` scarta con `REACH + EPS`, senza numeri scritti a mano; lo scarto è corretto anche nello spazio dei cubi ruotati, e gli insiemi vuoti passano da `reshape(-1, 3)`.
- **BLAS, rischio nominato:** `surfaces.py:64, 80, 117, 123, 184` usa ancora `@`. Ho controllato che non stia sulla strada dei pixel: `cull()` considera i soli cubi dritti e non chiama `corners` né `inside`, `shade.py` importa da lì solo `EPS` e `side`, e quelle righe servono a `overlaps()`, il controllo. Nessun `@`, `dot`, `einsum` o `linalg` sulla strada dei pixel.
- **`check_art.sh`:** le tre righe si stampano sempre; un'uscita diversa da 0 ferma lo script e l'errore di `heavy.py` va su stderr, quindi non si perde; se le righe non tornano dice quali aspettava; il confronto dei tre file con il segnaposto non è toccato.
- **Commenti e README:** veri a HEAD (cella accesa, ombra senza prodotto di matrici, `0.55 + 0.45 * dim`, `(48, 18, 14)` come in `tools/art/paint.py:508`, elenco dei passi in `tools/README.md`); nessuno racconta la storia del cambio; non resta il "per ora" del prodotto di matrici.
- Nel diff non ci sono `src/`, `graphify-out/` né `docs/memoria/`.

### Strengths

- Il passo di `check_art.sh` è breve, con le impronte attese accanto al comando, e chiude un buco mostrato: prima un occhio di un altro colore dava `OK art` (`passo8-rosso.txt`). C'è anche un terzo rosso, sulla sola riga delle ossa.
- `turn` e `within_reach` (`shade.py`) sono due funzioni piccole con il perché nel docstring; il ramo speciale per "nessun vicino" è sparito senza casi nuovi.
- I nomi sono leggibili e coerenti (`face beside eye 1`, `inner toe slope`, `knee pad rib 2`): da soli dicono quale parte è.
- Le 84 estrazioni della cella e quella della base degli occhi restano dove sono; gli occhi rotti non ne aggiungono.

### Issues

#### Critical (Must Fix)

Nessuno.

#### Important (Should Fix)

Nessuno.

#### Minor (Nice to Have)

- `tools/art/README.md:30`: "temporanea e confronta: le tre impronte di heavy.py e "OK art"" si legge come se le impronte e `OK art` fossero le cose confrontate. Meglio per esempio: `... e confronta; stampa le tre impronte di heavy.py e "OK art"`.

### Assessment

**Task quality:** Approved

**Reasoning:** I sei cambi fanno ciò che il brief chiede, con le impronte del cancello confermate qui sul codice finale anche con un altro nucleo di BLAS, e la tabella dei nomi corrisponde al modello. Resta un solo ritocco di forma a una riga di README, che non blocca.
