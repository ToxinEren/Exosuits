# I numeri delle prove finali, per i posti dove c'e' `@@`

Tutto dal codice dell'ondata (`078fddf` nel clone di chi l'ha scritta, `e98b03d` sul ramo: lo stesso `src/`, gli stessi script), salvo dove e' detto.

## Build e test (1 gennaio 2027)

- **624 JUnit** e **376 test in mondo** per variante, sulle quattro; prima della parte 4e 589 e 353, dopo la 4e-1 600 e 369, prima dell'ondata 621 e 375. Tutti i controlli di `tools/` OK.
- I JUnit nuovi dell'ondata: due in `SuitClosingTest` (`whoIsSeenForTheFirstTimeMakesNoSound`, `whoHasNoSuitMakesNoSound`), uno in `OpeningBonesTest` (`everyStateOfAPieceMovesTheSame`). Il test in mondo nuovo: `announcedLocalPlayerFarAwayStaysThere`, in `SuitMotionGameTests`.

## `m4e_shots.sh` intera, sulle quattro varianti, 1 gennaio 2027

| | 1.21.1-neoforge | 1.21.1-fabric | 1.20.1-forge | 1.20.1-fabric |
|---|---|---|---|---|
| controlli | 48 su 48 | 48 su 48 | 48 su 48 | 48 su 48 |
| `ms`, telaio di oggi | 550-583 | 550-633 | 566-633 | 566-583 |
| `ms`, pesante | 533-584 | 500-584 | 516-583 | 533-583 |
| `largo`, telaio di oggi | 89-107 | 90-106 | 89-107 | 91-106 |
| `largo`, pesante | 65-76 | 64-78 | 66-78 | 63-77 |
| pose ferme, pixel sbagliati | al piu' 5 | al piu' 5 | al piu' 4 | al piu' 4 |
| durata | 601 s | 606 s | circa 11 minuti con l'attesa | 607 s |

In tutto 56 ingressi e 48 uscite (14 e 12 per variante), senza un fotogramma vuoto ne' sbagliato. Con quelli di prima sono 180 ingressi giusti.

## A riposo, uguale al byte al codice di prima

Su tutte e quattro: la fila dei pesanti di giorno da davanti e da dietro (`m4p3`: `fila-fronte`, `fila-retro`, e `occhi-giorno`), il telaio piazzato al buio (`m4d`: `buio-telaio`), la stazione aperta e quindici scatti della sua schermata (`m4a`), le quattro anteprime girate e le icone (`m4p2`). Negli altri scatti, guardati uno per uno dove cambiavano, cambia cio' che cambiava gia': il dondolio delle braccia di chi indossa la tuta, il punto della corsa, l'acqua, gli slime, l'icona che gira nell'avviso delle ricette.

## Le sequenze di prima che mostrano la tuta

- `m3b`, `m3c`, `m3c_rules`, `m3d`, `m4a`, `m4b`, `m4d`, `m4p1`, `m4p2`, `m4p3` sulle **quattro** varianti, e `m3a` su 1.21.1-neoforge: tutte passate, nessun avviso della mod nei log. Su 1.21.1-neoforge, salvo `m3a` e `m3b`, sono girate sul codice di subito prima dell'ondata, che non tocca niente di cio' che mostrano.
- **Il server dedicato** sulle quattro varianti: passato (34 controlli su 1.20.1-forge, la prima della serie, e 28 sulle altre tre).
