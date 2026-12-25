# Task 4 — I controlli della forma e della pittura, con le prove negative: rapporto

**Stato: finito.** Ramo `m4p3-controlli`, BASE `5c092f6`, nel checkout `controlli-t4` dell'incarico. Non ho fatto push. Le prove citate stanno in `task-4-prove/`, accanto a questo file.

| Commit | Oggetto |
|---|---|
| `d7d81f0` | tools: tre debolezze del generatore del pesante, impronte uguali |
| `53b3dcc` | tools: i controlli della forma e della pittura del pesante, con undici prove negative |
| `e411314` | tools: che cosa vede il controllo del telaio collegato, detto giusto (solo un commento e una voce del README) |

In breve:

- Tutti i conti della tabella del brief sono usciti uguali al primo colpo. Non ne ho cambiato nessuno.
- Le tre impronte sono quelle del passo 6, e i tre file sono identici byte per byte a quelli di BASE.
- Una forma sbagliata ferma `heavy.py` in **1,07 s di CPU** (§14.6 ne vuole meno di 5), senza dipingere e senza scrivere.
- `selftest.py` costa circa **5 s di CPU in più** (al più 15).

## Che cosa c'è di nuovo

**I tre avanzi della revisione** (`d7d81f0`):

1. `heavy_design` non riporta più la funzione `paint`: `heavy.py` la prende dal modulo, `build` resta nel pacchetto. La docstring non descrive più una trappola: dice perché `paint` non è riportata lì.
2. Il numero degli stati sta solo in `atlas.py` (`STATES`). Lo leggono `export.py`, `wear.py` e adesso anche i controlli.
3. Un dettaglio che non sta sulla sua faccia lancia un `ValueError` che dice quale dettaglio, quale faccia, quale cubo e quanti texel. Per poterlo dire, `details.draw` ora riceve il cubo e la faccia e dipinge tutti i dettagli di quella faccia. La chiama solo `paint.py`.

**I controlli** (`53b3dcc`):

- `heavy_design/checks.py` (249 righe): una funzione per regola, più `check(model)` e `check_paint(model, atlas)` che le chiamano tutte. Le facce sovrapposte restano in `surfaces.overlaps`, che ora chiama `check` e non più `heavy.py`.
- `heavy.py`: costruisce, controlla, dipinge, controlla la pittura, scrive. Una riga `FAIL:` per problema su stderr e uscita 1, anche quando a fermarsi è `build()`.
- `selftest.py`: le prove 30-40, e l'elenco in testa.
- `README.md` di `tools/art`: i controlli del pesante, le prove 30-40, la riga 30 raddrizzata, le due voci di "Struttura".

## Il rosso e il verde

**Avanzi** (`avanzi.sh`, uscite in `avanzi-rosso.txt` e `avanzi-verde.txt`):

| | Prima | Dopo |
|---|---|---|
| `import heavy_design.paint` | la funzione, senza `EYE_RGB` | il modulo |
| cinque stati | uscita 0, tre file scritti, ossa `403ad4d2c387257e` | uscita 1, nessun file |
| `knee`, `louver`, `sensor` su un texel | traccia di un `IndexError` | `FAIL: dettaglio "knee" sulla faccia north di head "selftest": in 1x1 texel non ci sta` |

**Prove 30-40, rosso** (`python3 -B corri_prove.py <tools/art> 30 … 40` prima di `checks.py`, `rosso-30-40.txt`), come lo prevede il brief:

- 30-34 e 36-39: `ImportError: cannot import name 'checks' from 'heavy_design'`, perché il modulo non c'era.
- 40: `un cubo nella testa del pilota: heavy.py e' uscito con 0 invece di 1 e ha scritto 3 file`, perché dipingeva e scriveva lo stesso.
- 35: verde da subito, perché `surfaces.overlaps` c'era già. Il suo rosso l'ho visto togliendo uno dei tre rilevatori alla volta. Lo stesso per `atlas.pack` nella 38 (una delle due condizioni di `Shelf.put`) e per i rifiuti della 31.

**Verde**: `verde-30-40.txt`, 11 su 11 in 3,8 s di CPU. `python3 -I tools/art/selftest.py` → `OK selftest: 42 difetti su 42 segnalati, premesse valide`.

| Prova | Problemi misurati, uguali a quelli del brief |
|---|---|
| 30 | 1, 1, 1, 2, 1; senza difetto 0 |
| 31 | 1, 1 e i cinque rifiuti; 0 |
| 32 | 1; 0 |
| 33 | sollevato di 35 → 3, 37 → 1, 48 → 38; cubo a 45 gradi 1; dritto 0; lastra sullo spigolo della testa 0 |
| 34 | 25 gradi → 1, 32 → 1; 20 → 0 |
| 35 | 2, 1, 1; 4, 4, 4; 1; 1; cubo di 0,625 → 0 |
| 36 | i tre casi aperti 1 ciascuno; 8088 celle armato, 7656 nudo |
| 37 | 1, 4, 34, 18; un gruppo solo di 257 |
| 38 | i due rifiuti di `atlas.pack`; una faccia nel posto di un'altra 1; 0 |
| 39 | 1; 0 |
| 40 | 1 riga, pittura mai chiamata; 11 righe; cartella vuota tutte e due le volte; chiamate tutte e 10 le regole |

**Righe aggiunte alla tabella**, ognuna perché senza di lei un guasto del controllo passava, o perché la chiedeva l'incarico:

- 31: `knee` e `louver` alti un texel, `sensor` largo un texel (terzo avanzo).
- 33: un cubo dentro il margine di 1e-7 → 0, e di 1e-5 → 1: tengono ferma la tolleranza di 1e-6.
- 36: nudo con la finestra non tappata e armato con la fessura non tappata → si esce (sono in RV§2.3).
- 37: due cubi ruotati a 0,096 uno dall'altro, spigolo contro spigolo → 1. È il solo caso che ha bisogno dei prodotti degli spigoli.
- 38: una faccia del telaio fuori dalla sua fascia → 1; cinque stati dei pezzi → 1.

## Prove in più, oltre a quelle chieste

- **Ogni prova sa fallire** (`guasti.py`, `guasti.txt`): tolgo o cambio una riga alla volta del generatore, in una copia, e guardo quali prove cadono. Sono 55 guasti e **tutti e 55 fanno cadere almeno una prova**. Al primo giro 4 passavano inosservati: da lì vengono i casi aggiunti alla 33, alla 37 e alla 38. Il primo caso che avevo scritto per gli spigoli non provava nulla, perché i due cubi li separavano già le scatole dritte che li contengono. L'ho rifatto, e la distanza di 0,096 l'ho verificata con un altro metodo.
- **Lo studio e questo codice sono d'accordo** (`togli_uno.py`, `togli-uno.txt`): togliendo un cubo del busto alla volta, `closed()` se ne accorge per 42 su 113 nel nudo e 19 su 211 nell'armato, gli stessi numeri di RV§2.3.
- **`check()` intero** su un difetto per regola (`interi.py`, `interi.txt`): ogni regola riceve i cubi giusti. Costa 0,6-1 s di CPU.
- **`heavy.py` vero su una copia guasta** (`forma_sbagliata.sh`, `forma-sbagliata.txt`): quattro difetti, sempre uscita 1 e zero file. CPU: 1,07 s senza `cockpit floor`, 0,45 e 0,48 s quando si ferma `build()`, 6,8 s quando sbaglia la pittura.
- **Il Python della CI** (`python312.txt`): con Python 3.12.3 e numpy 2.5.3, stesse impronte, stessi file, 42 prove su 42. Questa macchina ha la 3.13.
- **CPU a turno con BASE** (`cpu.txt`): `selftest.py` 27,1 / 26,0 / 26,8 s prima e 32,8 / 32,5 / 29,4 s adesso. `heavy.py` 8,3 / 5,5 / 5,3 s prima e 6,5 / 5,6 / 5,6 s adesso.

## I comandi di fine task

`comandi-finali.txt`: tutti prima di `53b3dcc`; `check_art.sh` e `check_sources.sh` di nuovo su `e411314`.

| Comando | Esito |
|---|---|
| `bash tools/check_sources.sh` | `OK sources` |
| `bash tools/check_data.sh` | `OK data` |
| `bash tools/check_art.sh` | `OK names: 47 casi`, `atlante 3f9fa27f174102e5`, `maschera 6de9c9050a11c682`, `ossa 084f9a230016c2fd`, `OK art` |
| `bash tools/client/arm_measure.sh --selftest` | `OK arm_measure` |
| `bash tools/client/client_shot.sh --selftest` | `OK passi` |
| `bash tools/client/measure_lib.sh --selftest` | `OK measure_lib` |
| `python3 -I tools/client/suit_reference.py --selftest` | `OK suit_reference: 49 casi` |
| `git diff --stat 5c092f6 -- src` | vuoto |
| `git status --short` | vuoto |

Build, conto dei JUnit, `check_jars.sh` e test in mondo non li ho eseguiti: sotto `src/` non cambia nulla, e l'incarico li esclude.

## File cambiati

Tutti in `tools/art/`: `README.md`, `heavy.py`, `selftest.py`, e in `heavy_design/` `checks.py` (nuovo), `__init__.py`, `atlas.py`, `details.py`, `export.py`, `paint.py`, `wear.py`. Gli ultimi cinque solo nel primo commit.

## Che cosa ho trovato rileggendo

- Avevo scritto che `connected()` si accorge di *una* rotazione con il segno sbagliato. L'ho misurato (`rotazioni.py`, `rotazioni.txt`) ed era troppo: vedi il primo punto qui sotto. Corretto in `e411314`.
- Un messaggio diceva "esce dalle righe" anche di un rettangolo che esce di lato: ora dice "fuori dalle sue righe".

## Da sapere

1. **Una rotazione sola con il segno sbagliato può passare i controlli.** Con tutte al contrario i cubi staccati sono 18, come dice §14.6. Girandone uno alla volta la regola ne vede 12 dei 20 del telaio, e nessuno dei 24 dei pezzi, che non guarda. Per uno solo resta di guardia l'impronta `ossa` in `check_art.sh`. Non ho aggiunto regole: il design vuole questa.
2. **Un numero di stati diverso da 4** ferma `heavy.py` già all'`import`, con la traccia di un `ValueError` e non con una riga `FAIL:`: `wear.py` pretende un livello di usura per stato. Uscita 1 e nessun file.
3. **`heavy.py` ora legge `geo/exoframe.geo.json`** del gioco, per confrontare le ossa. Una copia della sola `tools/art` non basta più.
4. **Il grafo è indietro**: non ha `checks.py`, crede che `overlaps` la chiami `heavy.py`, e `details.draw` ha altri argomenti.
5. `flake8` segnala le righe vuote prima di `selftest.py:487` (E303, E302): c'erano già in BASE, alla 465.
