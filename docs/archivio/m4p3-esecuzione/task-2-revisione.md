### Spec Compliance

- ✅ Spec compliant (diff `f84af80..ab9d9aa`: solo i 16 file sotto `tools/`, nulla in `src/`, `graphify-out/`, `docs/memoria/`).
  - Passo 1 del cancello, corsa rifatta qui (`heavy.py --out`, 17 s, una sola volta, sul checkout a `ab9d9aa`): `atlante 5caac925c04597d7`, `maschera a180d51b711839c5`, `ossa 084f9a230016c2fd`. `python3 -I tools/art/names.py tools`: nessuna riga, uscita 0.
  - `--out` mancante: uscita 2. Ripetibile nello stesso processo: due `build()` + `paint()` danno modelli nuovi (576 cubi), stessa geometria e stesse impronte; `paint` ripetuta sullo stesso modello e `cull` + `pack` ripetuti non cambiano nulla.
  - Rami d'errore: i 5 `assert` del generatore di partenza sono 5 `raise ValueError` (`shapes.py:51`, `:54`, `:56`, `:79`; `paint.py:64-65`, che può ancora fallire perché `owner` parte da -1); atlante pieno e parola sconosciuta sono `ValueError` (`atlas.py:32`, `details.py:29`). Nessun `assert` nei file nuovi. `heavy.py:58-60` li prende e non scrive nulla. Ho confrontato come testo i tre rilevatori con l'origine: stessa regola sugli occultanti e sullo stesso verso; l'unificazione in `exposed` chiede in più che il punto dietro il piano stia nei due cubi, quindi non allenta il controllo sui modelli validi.
  - Confini e dettagli richiesti: identificatore, limiti visibili, `cubes: []` (`export.py:56-81`); `child_bones` spostata e importata da `heavy_placeholder.py`; cella spenta, occhi del pacchetto, nomi dei cubi italiani.
  - Commenti: nessuno rimanda a tavole o immagini o racconta la storia del cambio (ricerca per parole più lettura di tutti i moduli). Ho verificato a mano alcune misure dichiarate (guida del pistone entro 19-22,5 fino a 30 gradi, dischi a x 5,25, decalcomanie 0,25 davanti alla piastra, dieci fori): tornano.
- ⚠️ Non verificabile dal diff, o non rifatto:
  - il confronto a 0 texel con il pacchetto e le due corse byte per byte: valgono `task-2-prove/verde.txt` (le mie tre impronte coincidono);
  - `check_art.sh` con il segnaposto che scrive ancora gli stessi tre file: `fine-task.txt` riporta `OK art`; non l'ho rilanciato. Dal diff, di `heavy_placeholder.py` cambiano solo la provenienza di `child_bones` e il docstring;
  - 502 JUnit e 316 test in mondo non rieseguiti (`src/` non cambia);
  - nessun controllo automatico esegue ancora `heavy.py`: chi coordina verifichi che un task successivo lo metta in `check_art.sh`, altrimenti un cambio dei pixel lo vede solo chi lancia il generatore a mano.

### Strengths

- I moduli seguono RG§10.2 con responsabilità chiare. Il flusso casuale è creato in un solo punto, dentro `paint()` (`paint.py:48-52`), e lo usano solo la base delle facce, la cella e l'usura; i dettagli non estraggono nulla.
- Nessuno stato globale mutabile: `CUBES` è diventato `Model.cubes`; `DETAILS` è un registro riempito all'import. `cull` e `pack` ripartono da capo e lo dicono (`surfaces.py`, `atlas.py`).
- `heavy.py` calcola tutto prima di scrivere e controlla le sovrapposizioni prima di dipingere.
- Prove rosse solide (`rossi.txt`: difetti per modulo, uscite 1 senza file, difetti sui pixel). Il secondo commit corregge commenti falsi ereditati.
- README: l'eccezione a "Stesso input, stessi byte" è detta con la sua ragione e con la dipendenza dalle FMA; le frasi sul segnaposto restano vere.

### Issues

#### Critical (Must Fix)

Nessuno.

#### Important (Should Fix)

Nessuno.

#### Minor (Nice to Have)

1. `tools/art/heavy_design/__init__.py:20`: `from heavy_design.paint import paint` copre il sottomodulo con la funzione, quindi `import heavy_design.paint as m` dà la funzione. Il docstring (`:15-16`) lo dice e il nome `paint` viene dal piano, ma è una trappola per chi scriverà controlli e prove (`EYE_RGB`, `SEED`). Rimedio possibile: non riesportare `paint` e importarla dal modulo in `heavy.py`.
2. `export.py:8` (`STATES = 4`), `wear.py:24` (`LEVELS`, stati 1-3) e `atlas.py:14-15` (fasce fino alla riga 1023) dicono il numero degli stati in tre posti senza un legame: chi ne cambia uno non ha un errore chiaro. Basterebbe una costante sola in `atlas.py`.
3. `details.py:200`, `:277`, `:453` (`knee`, `louver`, `sensor`): su una faccia alta o larga un texel danno `IndexError` (provato qui con `draw` su facce da 1 a 4 texel). `heavy.py` allora esce con la traccia invece che con `FAIL:`, senza scrivere file. Comportamento ereditato, oggi nessuna faccia lo tocca; conta per chi cambia i cubi.
4. `heavy.py:9`: "I tre file del gioco sono ancora quelli di heavy_placeholder.py" diventa falsa quando la grafica entra nel gioco; il task che lo fa deve toglierla, insieme alle frasi analoghe di `tools/art/README.md:21-23` e `:73-74` ("per ora").
5. `details.py` è di 459 righe contro le circa 300 stimate. È un registro di funzioni indipendenti con una responsabilità sola e si cambia bene una alla volta: non chiedo di dividerlo.

### Assessment

**Task quality:** Approved

**Reasoning:** Il generatore diviso ridà le impronte del passo 1, gli errori continuano a fermarlo e i moduli si possono cambiare da parte di altri. I punti rimasti sono piccoli e nessuno blocca il task seguente.
