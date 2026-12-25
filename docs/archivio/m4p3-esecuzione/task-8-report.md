# Task 8: le misure della grafica nelle due sequenze. Rapporto

**Stato: fatto.** Commit `3dda925` sul ramo `m4p3-misure` (BASE `cb09c2c`), firmato, non spinto.

Checkout `<scratchpad>/m4p3/misure`. Le prove sono citate per numero: stanno in `task-8-prove/`, accanto a questo file. File temporanei: `<scratchpad>/m4p3/t8/` (copie di scatti e script di misura; non serve più a nulla).

Scatti, sempre misurati su copie; gli originali sono intatti (`sha256sum -c` alla fine, 80 e 78 file):

- **nuovi** (grafica vera, telecamera a 6 blocchi, 1.21.1-neoforge): `<scratchpad>/m4p3/corse/task7/m4p1/1.21.1-neoforge/` e `.../m4p2/1.21.1-neoforge/`;
- **della 4p-2** (segnaposto, telecamera a 4), per il rosso: `<scratchpad>/m4p2/t9/corse-3/1.21.1-neoforge/m4p1` e `.../m4p2`.

## Che cosa è cambiato

1. **`cella`** di `m4p1_shots.sh`: di giorno le luci si contano in `CELL_RECT`, al buio su tutto lo scatto. La riga del controllo dice `cella-giorno in CELL_RECT`. Con `CELL_RECT` vuoto misura tutto lo scatto e resta `KO` "da misurare", con il riquadro giusto da copiare (prova 18).
2. **Le costanti** della tabella del piano, misurate di nuovo, con il valore accanto.
3. **I testi** attorno: le due testate, i commenti accanto alle costanti, il README, il commento di `RED` nelle prove di `suit_reference.py`.

Fuori dai commenti il diff cambia solo le costanti qui sotto e le due righe di `cella`.

| Costante | Prima | Ora | Misurato sugli scatti nuovi | Conto |
|---|---|---|---|---|
| `SIL_RECT` | 154x226+403+120 | 152x224+404+123 | 152x224+404+123, 20456 pixel | il riquadro |
| `WORN_RECT` | 288x308+336+215 | 203x226+378+234 | 203x226+378+234, 21605 pixel | il riquadro (contano le righe 234 e 459) |
| `WORN_RATIO_MIN`, `_MAX` | 126, 145 | 93, 107 | 226 / 231 = 0,98 | quelli della tabella |
| `CELL_RECT`, nei due script | 66x28+447+221 | 66x36+447+221 | 50x20+455+229 | +8 per lato |
| `CELL_MIN`, nei due script | 300 | 290 | 588 | 588 / 2 = 294 |
| `WINDOW_RECT` | 99x129+430+310 | 66x73+447+304 | 58x65+451+308 | +4 per lato, dentro le colonne 435-524 |
| `PILOT_MIN` | 4430 | 1220 | 2440 | 2440 / 2 = 1220 |
| `ARM_RECT` | 249x170+670+370 | 231x170+670+370 | 231x170+670+370, 23893 pixel, 4,61 % | il riquadro |
| `MAP_MIN_HALF` | 5770 | 4230 | 8469 a sinistra, 10429 a destra | 8469 / 2 = 4234 |
| `PREVIEW_MIN` | 3410 | 4000 | 14146, 15905, 8009, 13120 | 8009 / 2 = 4004 |
| `ROT_MIN` | 4970 | 6000 | la coppia più vicina, 0 e 180: 12007 | 12007 / 2 = 6003 |
| `PREVIEW_RECT` | 146x216+615+77 | 147x217+614+77 | 147x217+614+77 | il riquadro |

`TORSO_RECT` ne segue: 66x377+447+0. `SAME_FACTOR` resta 20, con il commento riscritto.

**Contro i numeri calcolati nel piano**, tutto torna:

- `WORN_RECT` è largo 203 colonne e non 194: sono le braccia che oscillano (il mio conto dà da 194 a 204 secondo l'oscillazione, prova 03). Le righe, che sono ciò che il controllo legge, sono le stesse.
- `PREVIEW_RECT` è di una colonna più a sinistra e una più largo; la mappa è il 2,7 % sotto (8469 contro circa 8700); gli altri conti stanno entro l'1 %.
- Il pilota nella finestra sta in due aperture, righe 308-339 e 350-372, con in mezzo la traversa bassa della gabbia (prova 19).

**`SAME_FACTOR`**: dei 18075 pixel del braccio del gioco se ne ammettono 903 uguali. Fuori dalla sagoma della tuta ne restano 432 con i pezzi e 1819 nuda. Quindi un braccio disegnato **dietro** la tuta `solo-tuta` non lo vede, e lo ferma `nudo`: composto sugli scatti veri, il primo è `ok` e il secondo `KO` (prove 08 e 15). I testi lo dicono.

## Il rosso e il verde

**Rosso di partenza**: gli script di `cb09c2c` sugli scatti nuovi, `M4P1_SOLO_CONTROLLI=1 bash tools/client/m4p1_shots.sh 1.21.1-neoforge <copia>` (prova 01):

```
FAIL 1.21.1-neoforge: controlli falliti: sagoma indossato cella finestra criteri mancino
```

Sono i sei previsti: le costanti erano del segnaposto e della telecamera a 4. `m4p2` era `OK` già prima (prova 02).

**Verde**: gli stessi scatti con gli script finiti (prove 11 e 12):

```
OK 1.21.1-neoforge: scatti in .../t8/finali/verde1 (esecuzione saltata, solo i controlli)      18 ok
OK 1.21.1-neoforge: scatti in .../t8/finali/verde2 (esecuzione saltata, solo i controlli)       6 ok
```

**Rosso con gli scatti della 4p-2** (prove 13 e 14): l'elenco è quello del brief.

```
FAIL 1.21.1-neoforge: controlli falliti: sagoma indossato criteri mancino visuale telecamera
OK 1.21.1-neoforge: scatti in .../t8/finali/rosso2 (esecuzione saltata, solo i controlli)
```

- `sagoma`: 154x226+403+120, la cima a 120 contro 123; `indossato`: righe 215 e 522, rapporto 1,33.
- `criteri` e `mancino`: 249x170, 18 colonne in più.
- `visuale` e `telecamera`: i log di quella corsa sono di prima di quelle misure.
- `cella` (600 e 600) e `finestra` (3474) passano, come previsto.

## I controlli possono ancora cadere

Sedici copie guastate degli scatti nuovi, ciascuna con l'elenco dei `KO` scritto prima di girarla: tutte come atteso (prove 15 e 16).

| Guasto | Chi lo rifiuta |
|---|---|
| il telaio di oggi al posto del pesante | `sagoma` (1,00); `indossato` per le sole righe, 221 e 451: il rapporto 1,00 sta nei limiti nuovi |
| il pesante a 2,75 | `sagoma` (1,45), `indossato` (0,87) |
| la testa senza il limite dei 20 gradi | `indossato`, per la sola cima (238) |
| la telecamera a 4 e a 5,75 blocchi | `indossato` (righe 217 e 522; righe 233 e 465) |
| i piedi sul bordo dello scatto | `indossato` (fondo 539) |
| pesante spento, cella nera, maschera di oggi, cella 10 pixel più in basso | `cella` (0; 0; 268 e 588 fuori posto) |
| finestra chiusa; pilota visibile con il torso | `finestra` (0); `torso` (2440) |
| braccio nudo dipinto; un braccio solo con la mappa; il destro al posto del sinistro | `nudo`; `mappa`; `mancino` |
| il braccio del gioco davanti alla tuta | `solo-tuta`, `criteri` |
| cella sempre accesa, che non riaccende, pesante che non c'è, spostato di 3 pixel | `luci-giorno` e, per le prime due, `luci-buio` |
| angoli ripetuti, anteprima vuota, magenta fuori dal ritaglio | `anteprima` |
| tuta a 32 pixel per blocco, parte non dipinta su ciascuno dei quattro lati | `bordi` |
| clic che non sceglie nulla; telaio di oggi dopo il clic | `scelta` |

**Che cosa questo non prova:**

- Sono caduti tutti i controlli di cui è cambiata una costante o la misura. **Non** ho provato a far cadere `oggi`, `controllo`, `mancino-controllo`, `mira`, `mosso`, `bordo` e `icona`: questo task non ne tocca né soglie né codice (di `oggi` solo il testo).
- Il pesante a 2,75, la testa libera, le altre distanze e la maschera di oggi **non sono scatti del gioco**: li disegna il calcolo di `suit_reference.py`, che ridà le righe dello scatto vero (234 e 459, prova 03). Nei testi sono segnati `[calcolo]`.
- Il modo di guastare le copie l'ho provato sugli scatti della 4p-2, dove ridà i numeri che erano scritti (prova 17). Solo i conti dei bordi a 32 pixel per blocco se ne scostano di 1-2 pixel, perché ingrandisco la tuta dello scatto: il README lo dice.

## Testi falsi che il brief non elencava

- **I colori al buio.** "Senza interfaccia lo scatto ha 21 colori e `client_shot.sh` lo rifiuta" non è più vero: `cella-buio` ne ha 423, e 173 fuori dall'interfaccia (`spento-buio` di `m4p2` 341 e 128; ne servono 64). Il testo ora dice che l'interfaccia resta per avere più colori.
- **La cella e il mirino.** Il centro della cella sta a circa 20 gradi, non 22, e a −20 il mirino ne coprirebbe 50 pixel, non 56 [calcolo] (prova 05).
- **"Sulle quattro varianti".** Tolto dai numeri del pesante: con la grafica vera è misurata solo 1.21.1-neoforge. Resta dove il numero non dipende dal pesante (il telaio di oggi, l'icona, la scelta).

## Fine task

Prova 21, tutti con `nice -n 19`, tutti con uscita 0:

```
bash tools/check_sources.sh                               OK sources
bash tools/check_data.sh                                  OK data
bash tools/check_art.sh                                   OK art
bash tools/client/arm_measure.sh --selftest               OK arm_measure
bash tools/client/client_shot.sh --selftest               OK passi
bash tools/client/measure_lib.sh --selftest               OK measure_lib
python3 -I tools/client/suit_reference.py --selftest      OK suit_reference: 49 casi
git diff --stat cb09c2c -- src                            (vuoto)
```

`src/` non è toccato: build, JUnit (514), `check_jars.sh` e test in mondo (316) non sono stati rifatti.

`grep -n -i 'segnaposto\|HeavyPlaceholder'` sui file del passo 4 trova solo:

- gli slot dell'armatura: `m3b_shots.sh:32`, `:36`, `:65`, `m4p1_shots.sh:5`, README 94 e 245;
- la vignetta della 4c (`m4c_shots.sh:253`, README 215) e README 397, che non parlano del pesante;
- i posti di `m4p3_shots.sh` che non sono miei: `:56`, `:118` e README 299.

**File cambiati**: `tools/client/m4p1_shots.sh`, `tools/client/m4p2_shots.sh`, `tools/client/suit_reference.py` (un commento), `tools/client/README.md` (nessuna riga aggiunta o tolta; toccate 245, 249-254, 256-259, 261, 268, 270, 277-281, 283, 285, 352, 394).

## Rilettura del diff

- Struttura di `m4p1_shots.sh` invariata: stessi passi, 18 controlli, nello stesso ordine. Nessuna riga oltre i 120 caratteri.
- Ho rimesso com'era una frase su `TORSO_RECT` che avevo precisato senza bisogno.

## Da sapere

- **Le altre tre varianti** con la grafica vera non sono misurate: lo farà la corsa finale. Le soglie dei conti sono metà del misurato, i riquadri ammettono 2 pixel di scarto.
- **Unione a mano**: README 394 ("Cosa non copre") nomina anche `m4p3_shots.sh`. Ho solo aggiunto in fondo la frase su `oggi`; se l'altro ramo cambia quella riga, lì c'è un conflitto.
- **Notato e non toccato**: README 312 dice "i quattro di `m4p1_shots.sh` sui log", ma sono cinque (`mira`, `mosso`, `bordo`, `visuale`, `telecamera`). La frase sui 64 colori sta anche in `m4p3_shots.sh:60` e nel README 287: chi le riscrive può volerla ricontrollare.
- **Il grafo è indietro**: `graphify def HeavyGeometryTest` non trova la classe, che c'è da `cb09c2c`.
- **Una cancellazione rifiutata**: per rifare quattro mie copie di scatti (`t8/verde1`, `verde2`, `rosso1`, `rosso2`) avevo scritto un `rm -rf` su un percorso fatto di variabili, e il controllo dell'ambiente l'ha fermato. Non è stato eseguito: le copie vecchie sono ancora lì, quelle finali stanno in `t8/finali/` e `t8/guasti-finali/`, e ho tolto la cancellazione anche dallo script dei guasti.
