# Task 2 — Il generatore ripulito (cancello, passo 1): rapporto

**Stato: DONE**, con un punto da giudicare: `details.py` è di 459 righe, contro le circa 300 stimate dallo studio (vedi "Da sapere"). Ramo `m4p3-generatore`, BASE `f84af80`, due commit firmati, non pushati, `git status --short` vuoto:

- `abaf2f1` tools: il generatore della grafica del pesante, ripulito, rifa' i pixel approvati
- `ab9d9aa` tools: i commenti del generatore del pesante dicono solo misure vere

`tools/art/heavy.py` disegna **gli stessi pixel** del pacchetto: atlante `5caac925c04597d7`, maschera `a180d51b711839c5`, 0 texel diversi. Ossa e cubi sono gli stessi (`084f9a230016c2fd`).

Qui e nelle prove `<checkout>` e `<scratchpad>` stanno per i percorsi veri. Le prove citate sono in `task-2-prove/`.

## Che cosa ho fatto

| File | Righe | Che cosa |
|---|---|---|
| `tools/art/heavy.py` | 73 | ingresso: `--out` obbligatorio, controlla, dipinge, scrive i tre file, stampa `atlante`, `maschera`, `ossa` |
| `heavy_design/__init__.py` | 41 | `build()`, e `paint` riesportata |
| `…/shapes.py` | 255 | cubo, modello, forme composte |
| `…/upper.py`, `…/limbs.py` | 252, 212 | testa, busto, decalcomanie; braccia, gambe |
| `…/surfaces.py` | 204 | `cull`, i tre rilevatori, `overlaps(model)` |
| `…/atlas.py`, `…/export.py` | 77, 81 | rettangoli e UV; ossa, `child_bones`, `geometry(model)` |
| `…/materials.py`, `…/details.py` | 160, 459 | base delle facce; i 40 dettagli |
| `…/shade.py`, `…/paint.py`, `…/wear.py` | 119, 73, 89 | ombra e tono; atlante e maschera; stati 1-3 |
| `tools/art/heavy_placeholder.py` | | prende `child_bones` da `heavy_design/export.py`; la sua uscita non cambia (`OK art`) |
| `tools/art/README.md`, `tools/README.md` | | comando, struttura, l'eccezione a "Stesso input, stessi byte"; il segnaposto resta la grafica del gioco |

**Differenze volute dal pacchetto:** i nomi dei file e l'identificatore, i limiti visibili, otto elenchi `cubes` vuoti (design §14.5). La cella è ancora spenta e gli occhi hanno ancora il colore del pacchetto.

**Che cosa è morto**, oltre all'elenco di RG §10.1: 8 delle 48 parole dei dettagli, mai disegnate; i rami grigi mai usati di sei parole; gli argomenti predefiniti mai usati; due guardie inutili nell'usura (con zero elementi non si estrae nulla: lo prova lo stato finale del flusso, uguale). I rami che segnalano gli errori sono vivi, ora come `ValueError`.

**Restano del pacchetto, per il task dopo:** i nomi dei cubi (298 diversi), le 40 parole dei dettagli e l'argomento `'anello'`, in italiano. Chiavi dei materiali, funzioni e identificatori sono già in inglese.

## TDD

**Rosso** (`rosso-senza-heavy.txt`), atteso perché `heavy.py` non c'era ancora:

```
$ python3 -I tools/art/heavy.py --out <scratchpad>/m4p3/t2/uscita
python3: can't open file '<checkout>/tools/art/heavy.py': [Errno 2] No such file or directory
$ python3 -I confronta.py <pacchetto> <uscita>
manca uscita/geo/exoframe_heavy.geo.json   (e le due texture)          uscita 2
```

**Verde** (`verde.txt`), sullo stato di `ab9d9aa`:

```
atlante 5caac925c04597d7 (pacchetto 5caac925c04597d7): 0 texel diversi
maschera a180d51b711839c5 (pacchetto a180d51b711839c5): 0 texel diversi
ossa 084f9a230016c2fd (pacchetto bbc83fe5f6c50ea1): 0 differenze; 86 ossa, 1527 cubi, 116 ruotati, 7365 facce, 8 elenchi vuoti
```

L'impronta delle ossa è diversa da quella del file del pacchetto per i soli otto elenchi vuoti; il confronto osso per osso dà 0 differenze.

- **Ripetibile:** due corse, dalla radice e da un'altra cartella: i tre file sono uguali byte per byte.
- **Senza `--out`:** uscita 2.
- **Tempo e memoria:** 18-19 s, 18 di CPU, 119 MiB. Il pacchetto, sulla stessa macchina: 22 s di CPU, 242 MiB.
- **Da un'esportazione pulita** di `abaf2f1` (`git archive`): stesse impronte. Il secondo commit cambia solo commenti, docstring e README (albero sintattico uguale senza docstring, nove file su nove).
- **Modulo per modulo** (`passi.py`, `passi-verde.txt`): forme, facce nascoste, rilevatori (anche su 400 modelli a caso e su 10 modelli alterati apposta), atlante, ossa, materiali, dettagli, ombra, tono, usura e stato finale del flusso casuale sono uguali a quelli del pacchetto.

**I controlli sanno fallire** (`rossi.py`, `rossi.txt`; eseguiti sul codice di `abaf2f1`, identico): 22 difetti messi uno per volta in una copia, tutti visti.

- 15 nei moduli, visti da `passi.py`.
- 5 su `heavy.py`: facce sovrapposte, cubo troppo largo per l'atlante, parola sconosciuta e cubo senza volume danno uscita 1; senza `--out` uscita 2. Sempre 0 file scritti, al massimo 1 s.
- 2 sui pixel, visti da `confronta.py`: un'estrazione in più (116 110 texel) e un cubo alzato (139 403 texel, 11 differenze nelle ossa).

## Comandi di fine task (`fine-task.txt`)

| Comando | Uscita |
|---|---|
| `bash tools/check_sources.sh` | `OK sources` |
| `bash tools/check_data.sh` | `OK data` |
| `bash tools/check_art.sh` | `OK names: 47 casi`, `OK art` |
| `bash tools/client/arm_measure.sh --selftest` | `OK arm_measure` |
| `bash tools/client/client_shot.sh --selftest` | `OK passi` |
| `bash tools/client/measure_lib.sh --selftest` | `OK measure_lib` |
| `python3 -I tools/art/names.py tools` | nessuna riga, 0 |
| `git diff --stat f84af80 -- src` | vuoto |

Niente Gradle, come da incarico: JUnit (502) e game test (316 per variante) **non rieseguiti**, `src/` non è cambiato.

## I commenti riscritti

Righe di `genera.py` → commento nuovo. Tutti riletti a mano, blocco per blocco; `names.py` non trova nulla.

| Pacchetto | Nuovo |
|---|---|
| 3, 9, 14-19 | `heavy.py:2-19`, `__init__.py:1-17` |
| 37, 40, 41 | nessuno: le opzioni non ci sono più |
| 291-293 | `upper.py:5-11` |
| 308-323 | `upper.py:14`, `:32-34` |
| 335-338 | `upper.py:45-49` |
| 369-373 | `upper.py:69-70`, `:84-85` |
| 427 | `upper.py:128-131` |
| 460, 478 | `upper.py:166-167`, `:182-183` |
| 503-505 | `upper.py:208-210` |
| 558 | `limbs.py:19` |
| 582, 585 | `limbs.py:48-50` |
| 598 | `limbs.py:59-60` |
| 613 | `limbs.py:71-72` |
| 639 | `limbs.py:96-99` |
| 663 | `limbs.py:118-119` |
| 682 | `limbs.py:140-141` |
| 698 | `limbs.py:150-151` |
| 717, 732, 742 | `limbs.py:172-174` |
| 750 | `limbs.py:200-201` |
| 769, 771 | `upper.py:246-247`, `:250` |
| 1234-1235, 1243 | `materials.py:106`, `:117-118` |
| 1481, 1569 | `details.py:194`, `:230` |
| 1528 | nessuno: basta il nome della funzione, `details.py:397` |
| 1725 | nessuno: il ramo non c'è più |
| 1736 | `paint.py:20` |
| 1752-1755 | `shade.py:19-20` |
| 1801 | nessuno: quel segno non c'è più; `upper.py:246-247` dice che l'emblema lo mette il gioco |

Le tre funzioni che tagliano gli spigoli restano, con commenti nuovi (`shapes.py:91`, `:97-98`, `:110`), come dice RG §9.

## Che cosa ho trovato rileggendomi

- **Nel primo commit c'erano commenti falsi, corretti nel secondo.** Li avevo ripresi dal senso di quelli del pacchetto senza misurarli. Il più netto: "nessun piano in comune" fra nucleo e corazza del busto, dove 1414 coppie di facce stanno sullo stesso piano (`piani.py`, `piani.txt`); a non sovrapporsi sono le facce che si vedono. Sbagliati anche la portata dei raggi dell'ombra e la misura dei tappi dell'elmo. Ora 31 affermazioni con una misura sono provate sul modello (`commenti.py`, `commenti.txt`), e il controllo diventa rosso su copie alterate.
- `overlaps()` dava 8 righe per un cubo ruotato raddoppiato, perché i rilevatori ne trovano i capi più volte. Ora dà una riga per coppia di facce (4); i rilevatori restano quelli del pacchetto.
- **Righe mai eseguite in una corsa** (`copertura.txt`): solo i rami d'errore e di guardia, e la rotazione attorno a y, che nessun cubo usa.

## Da sapere

1. **`details.py` è di 459 righe, contro circa 300 stimate** (RG §10.2); in tutto 2095, contro 1850-1950. Le righe di codice sono 272: il resto è la cornice di 40 funzioni separate al posto di una sola (98 righe vuote, 44 di docstring, 40 `@detail`). La responsabilità è una sola, quindi non l'ho diviso.
2. **Su un processore senza FMA 4 texel dell'atlante sono diversi**, al massimo di 12 livelli (`nehalem.txt`, misurato con `OPENBLAS_CORETYPE=Nehalem`). Viene dal prodotto di matrici dell'ombra, lasciato com'è per rifare gli stessi pixel. Il README lo dice "per ora": **chi fa il Task 3 toglie quella frase**.
3. **`check_art.sh` non esegue ancora `heavy.py`**: oggi una modifica che cambia i pixel la vede solo chi lancia il generatore e guarda le impronte.
4. **Il grafo del codice è indietro**: mancano `heavy.py` e `heavy_design/`, e `child_bones` ha cambiato file. Non l'ho aggiornato, come da regola.
5. `ruff` e `flake8` sono puliti sui file nuovi. In `heavy_placeholder.py` restano 3 E741 su righe che c'erano già.

**Per chi continua:**

- Dopo aver cambiato i cubi si richiamano `surfaces.cull(model)` e `atlas.pack(model)`.
- `heavy_design.paint` è la funzione: le costanti si prendono con `from heavy_design.paint import EYE_RGB`.
- `BROKEN_EYE_RGB` va in `wear.py:59-64`, dove metà dei texel degli occhi si spegne.
