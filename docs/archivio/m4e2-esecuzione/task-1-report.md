# Task 1 — I numeri in un file, e il disegnatore dei riferimenti con la posa: rapporto

**Finito.** Ramo `m4e2-numeri`, clone `<scratchpad>/m4e2/cloni/numeri`, BASE `1d6f2a7`, HEAD `16221dc`, non mandato. Nulla in `src/`, quindi i conti restano 600 JUnit e 369 test in mondo. Le prove citate stanno in `task-1-prove/`, con gli script che le hanno fatte.

## Che cosa c'è

| Commit | Che cosa |
|---|---|
| `fd14031` | `tools/art/designs/suit_opening.json`, da solo: uguale al byte al blocco del piano, e i suoi numeri sono quelli delle righe "Oggi, A" e "Pesante, A" |
| `b382592` | `suit_reference.py`: l'apertura, i pezzi che mancano, il lettore dei numeri, il `--selftest` |
| `16221dc` | i due README; due prove in più, trovate con i difetti messi apposta |

Una tuta si scrive adesso `<heavy|standard>:X,Y,Z:IMBARDATA:<bare|armed[-<pezzo>]...>:<stato 0-3>:<on|off>[:<apertura 0-100>]`, in `compare` e in `lights`. Per il Task 3: `armed:0:on:100`, `armed-helmet:0:on:50`, `armed:2:on:50`, `bare:0:on:100`.

- **Ogni faccia porta il nome e il perno del suo osso** (`Model.bone`, `Model.hinge`, letti dalla geometria). `opened` gira e sposta vertici, lati e normali delle facce che si muovono, al tick `fully_open · percentuale / 100`, su una copia: il modello è di tutte le tute di quella corporatura. Chiusa (0, o senza il campo) è il modello com'era, al bit.
- **`LIFT` dopo la posa**: sta già nei vertici, quindi si alzano di altrettanto anche i perni. È la stessa cosa.
- **La formula è quella intera**, anche la corsa che chiude, che con i numeri di oggi nessuna percentuale raggiunge: la prova il `--selftest`, con conti esatti.
- **Il lettore rifiuta** (uscita 2, riga `ERRORE:`) una voce che manca (`ticks`, `whole_arms`, `snap`, la cerniera se l'elmo va indietro), una che non conosce (un canale che non è uno dei quattro), un tipo sbagliato, corse che non stanno in fila fra 0 e `ticks`, `fully_open` fuori da 0-`ticks`. Lo fa a ogni avvio, anche se nessuna tuta è aperta.
- **Un pezzo nominato** toglie le ossa `piece<Pezzo>_*` e mai quelle del telaio; ognuno al più una volta, in qualunque ordine.

## Il confronto con ciò che il proprietario ha visto (Step 4)

`passo4-anteprime.txt`. Gli script delle anteprime (`curve.py`, `scena.py`, `posed.py`) copiati nella mia cartella, con i soli percorsi cambiati e con il `suit_reference.py` della BASE, contro il campo nuovo:

| | % | facce mosse | le stesse | vertice più lontano |
|---|---|---|---|---|
| oggi | 33 / 66 / 100 | 668 | sì | 0,0000 / 0,0024 / 0,0033 px |
| pesante | 33 / 66 / 100 | 2480 | sì | 0,0026 / 0,0064 / 0,0069 px |

Sotto 0,01 px ovunque. I quattro canali sono uguali a `curve.py` con scarto 0 a ogni ventesimo di tick, da −2 a 14; le normali sono identiche. Lo scarto che resta è tutto `LIFT`: se lo giro anch'io, come facevano le anteprime, diventa **esattamente 0**. I disegni nelle due viste delle anteprime: `aperture-oggi.png`, `aperture-pesante.png`; contro quelli degli script, da 0 a 10 pixel sbagliati su 43-73 mila (`foglio.txt`).

## Una tuta senza il campo dà quello che dava

`prima-e-dopo.txt`, lo script della BASE contro quello nuovo:

- 200 scene sulle due geometrie vere (13 710 facce; pezzi, stati, luci, imbardate, viste; senza il campo e con `:0`): pixel, distanze, colori e luci **uguali al bit**;
- le 28 righe che `m4p1_shots.sh` (`oggi`) e `m4p3_shots.sh` (la fila) chiedono, sugli scatti veri archiviati delle quattro varianti: identiche (`oggi` 12762 pixel e 0 sbagliati, la fila 15-16 e 23-24).

## TDD

Prima del codice ho scritto i colori attesi con un calcolatore a parte (un raggio per pixel in Python puro, nulla di `suit_reference.py`), controllato sui punti che il `--selftest` conosceva già.

| | Rosso | Verde |
|---|---|---|
| I pezzi | `rosso-1-pezzi.txt`: `meno.png non si disegna: ERRORE: tuta '…armed-helmet…': si scrive …` (la forma non c'era) | `verde-1-pezzi.txt`, 57 casi |
| La posa | `rosso-2a-posa.txt`: il campo non c'è; `rosso-2b-posa.txt`: il campo si legge e non si usa, **11 casi** cadono uno per uno (i punti, i vertici, la corsa, le luci) | `verde-2-posa.txt`, 77 casi, al primo giro |
| I numeri | `rosso-3-numeri.txt`: il lettore che non rifiuta nulla, **13 casi** cadono uno per uno, poi un file che non è JSON ferma lo script invece di dirlo | `verde-3-numeri.txt`, 93 casi |

Comando, sempre: `python3 -I tools/client/suit_reference.py --selftest`. Adesso sono **96 casi** (erano 49, tutti con gli attesi di prima).

**Un difetto alla volta** (`guasti.txt`, sul commit finale): 57 difetti messi in una copia dello script (segni, perni, ordine, `LIFT`, normali, quali ossa, la corsa, la percentuale, il modello in comune, i nomi dei pezzi, ogni rifiuto del lettore), **57 presi**. Due buchi li ho trovati così, e sono chiusi:

- al primo giro (`guasti-primo-giro.txt`, 54 difetti) ne passava uno, gamba destra e sinistra scambiate nei nomi dei pezzi, perché la prova le toglieva insieme. Adesso i sei nomi si provano uno alla volta;
- nell'elenco mancava la posa messa dopo l'imbardata: tutte le tute aperte delle prove guardavano dritto, dove il corpo non gira. C'è una scena girata di 30 gradi, ed è la sola che prende quel difetto.

## Comandi di fine task

`fine-task.txt`, tutti con uscita 0, sul commit finale e con la cartella pulita:

| Comando | Uscita |
|---|---|
| `check_sources.sh` | `OK sources` |
| `check_data.sh` | `OK data` |
| `check_art.sh` | `OK art`, con le tre impronte del pesante invariate |
| `arm_measure.sh --selftest` | `OK arm_measure` |
| `client_shot.sh --selftest` | `OK passi` |
| `measure_lib.sh --selftest` | `OK measure_lib` |
| `suit_reference.py --selftest` | `OK suit_reference: 96 casi` |
| `film.py --selftest` | `OK film` |
| `git diff --stat 1d6f2a7 -- src` | vuoto |

Build, JUnit, `check_jars.sh`, `run_gametests.sh`, client e server non si fanno: il task non tocca `src/`. La riga di comando vera, con i valori sbagliati e con quelli nuovi su uno scatto archiviato: `riga-di-comando.txt`.

## File cambiati

`tools/art/designs/suit_opening.json` (nuovo), `tools/client/suit_reference.py`, `tools/client/README.md`, `tools/art/README.md`.

## Auto-revisione

- Un mio commento nelle prove diceva il falso (quali pixel dell'occhio aperto si vedono): ricontato con il calcolatore e corretto.
- `shoot`, nel `--selftest`, ignorava un disegno non riuscito e lasciava lo scatto di prima con lo stesso nome: adesso ferma la prova. Gli attesi dei 49 casi di prima non sono cambiati.
- Il `--selftest` dura circa il doppio (13-18 s con il client in misura sulla stessa macchina; prima 6): il README dice una quindicina di secondi.
- Il lettore dei numeri, con le sue due funzioni d'aiuto, è di 44 righe: è il prezzo di rifiutare ogni file che disegnerebbe ferma una tuta che si muove.

## Da sapere

- `tools/art/README.md` dice che nel gioco i numeri sono costanti di `core/frame/SuitOpening` e che un JUnit li confronta: diventa vero con il Task 2 (`numbersMatchTheDesignFile`). L'ho scritto adesso perché nessun altro task tocca quel file.
- Gli script delle anteprime chiamano `draw` con un modello loro: con lo script nuovo non girano più. Chi li riprende per un movimento nuovo usa il `suit_reference.py` di `1d6f2a7`, come ho fatto per lo Step 4, oppure aggiunge al suo modello il nome dell'osso.
- Il grafo è indietro per `tools/client/suit_reference.py`.
