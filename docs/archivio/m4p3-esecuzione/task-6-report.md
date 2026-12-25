# Task 6: il riferimento calcolato, e il telaio di oggi confrontato pixel per pixel

Checkout `<scratchpad>/m4p3/riferimento`, ramo `m4p3-riferimento`, BASE `6f5b1f07154dc8232fc2cba9053d2adad0294146`.
Prove citate qui: `task-6-prove/`, accanto a questo file. File temporanei: `<scratchpad>/m4p3/t6/`.

**Stato: finito.** Prima di chiudere il task vanno letti i primi due punti di "Da sapere": il segnaposto ha 11 pixel sbagliati e non 0, e `oggi` non vede un cambio nei file.

| Commit | Che cosa |
|---|---|
| `f048631` | tools, client: le tute disegnate dai file del repository, contro uno scatto del client (`tools/client/suit_reference.py`, `tools/README.md`) |
| `2d13b20` | tools, client: un riferimento calcolato, e il telaio di oggi confrontato pixel per pixel (`tools/client/m4p1_shots.sh`, `tools/client/README.md`) |

Non spinti. Nessuna modifica in `src/` né in `graphify-out/`. Il grafo è indietro di `suit_reference.py`: lo aggiorna chi coordina.

## Che cosa c'è

**`tools/client/suit_reference.py`** (761 righe, di cui 272 di prove), con l'interfaccia del brief alla lettera:

- `compare <scatto> <sfondo> --camera … --suit <tuta>… [--rect …] [--out <png>]` → `pixel=… sbagliati=… riquadro=…`;
- `lights <scatto> --camera … --suit <tuta>… [--rect …]` → `attesi=… luci=… fuori=… mancanti=…`;
- `--selftest` → `OK suit_reference: 49 casi`;
- uscite di `arm_measure.sh`: 0 misurato; 2 argomenti, file illeggibile, numpy o `convert` che mancano, con il comando per installare numpy; 1 un riferimento che non si scrive o il selftest rosso.

La ricetta è RP§2.6 punto per punto. Ogni costante ha accanto il posto da cui viene (le tinte da `client/TierPalette`, la luce spenta 56/255 da `SuitRendererImpl`, design §12.8). `pixel` conta i pixel del riferimento diversi dallo sfondo di più del 4 %, cioè quelli che `arm_measure.sh differenza` conta su uno scatto giusto: è la definizione che dà i numeri del brief, 25 818 e 25 822 compresi. Ciò che lo script non sa disegnare (un `inflate`, un osso che non è della mod) lo rifiuta con uscita 2, invece di disegnarlo sbagliato.

**Il controllo `oggi`** in `m4p1_shots.sh`, subito dopo `sagoma`: `piazzato-oggi` contro il riferimento sullo scatto intero, al più `REF_MAX=20` sbagliati su almeno `REF_SUIT_MIN=10000` pixel della tuta. I controlli sono 17. Se numpy manca la sequenza esce con 2 prima di avviare il gioco, anche con `M4P1_SOLO_CONTROLLI=1`.

## Le prove, rosso e verde

**Rosso delle prove.** `python3 -I tools/client/suit_reference.py --selftest` con `compare` e `lights` che rispondono sempre 0: uscita 1.

- `rosso-1.txt`, prima dello script: 33 casi su 43, i dieci guasti compresi;
- `rosso-2.txt`, rifatto sulle prove finali: 24 su 49, ancora con tutti e dieci i guasti. Era atteso: uno strumento che dice sempre 0 non vede nessun guasto.

```
selftest: angoli dei cubi con il segno opposto
  atteso:  piu' di 20 pixel sbagliati
  trovato: 0 pixel sbagliati
…
selftest: occhi di un altro colore
  atteso:  piu' di 20 pixel sbagliati
  trovato: 0 pixel sbagliati
```

**Verde.** Lo stesso comando: `OK suit_reference: 49 casi`, 9-18 s secondo quanto è occupata la macchina, circa 7 s di processore. I casi:

- 12 viste con i colori calcolati a mano in punti noti, che non passano dal disegno dello script;
- una tuta dietro la camera, e la scena giusta contro sé stessa (0);
- i dieci guasti di RP§2.4, ognuno sopra `REF_MAX`;
- 8 casi sulle tolleranze e sul rettangolo, 8 sulle luci, 9 sugli errori con la loro uscita.

Quanti pixel dà ogni guasto sulla tuta piccola (`guasti-delle-prove.txt`):

| Guasto | Pixel | Guasto | Pixel |
|---|---|---|---|
| angoli opposti | 5203 | nessuna passata delle luci | 493 |
| solo z opposto | 2690 | luci spente non scurite | 493 |
| gambe a ±2 | 1224 | scala 2,95 | 1801 |
| atlante spostato di un texel | 22438 | stato 3 come stato 0 | 615 |
| tinte scambiate | 2599 | occhi di un altro colore | 462 |

**Guasti nello script.** 62 errori messi uno alla volta in `suit_reference.py`, sulla versione committata, ciascuno con un giro delle prove: cadono tutti e 62 (`mutanti.txt`, `mutanti.py`; 734 s). Dove si poteva sbagliare l'ho scelto io, quindi dice che le prove guardano questi punti, non che non ce ne siano altri.

## Contro il gioco (passo 3)

Scatti di `corse-3` delle quattro varianti (il diario ha "1.21.1-neoforge m4p1 esce 0"), camera e tute del brief, versione committata. Uscita in `scatti-veri.txt`.

| Scatto | Varianti | `pixel` | `sbagliati` | Diversi anche di un solo livello di colore |
|---|---|---|---|---|
| `piazzato-oggi` | tutte e quattro | 12762 | **0** | 0 |
| `piazzato-pesante` | 1.20.1-forge, 1.20.1-fabric | 25818 | **11**, `11x1+413+202` | gli stessi 11, al più di 20 livelli |
| `piazzato-pesante` | 1.21.1-fabric, 1.21.1-neoforge | 25822 | **11**, `11x1+413+202` | gli stessi 11, al più di 20 livelli |

`lights` su 24 scatti della cella (`cella-*` di `m4p1`, `acceso-*` e `spento-*` di `m4p2`; `luci-sugli-scatti-veri.txt`): accesa 600 attese, 600 viste, `fuori` e `mancanti` 0; spenta tutto 0. Di giorno su 1.20.1-fabric c'è 1 `fuori`, il pixel del bordo della mano che si conosceva già. `luci` è sempre uguale ad `arm_measure.sh luci`.

Altri riscontri, indipendenti dal disegno dello script:

- le facce contro `tools/art/preview/geo.js`, sulle tre geometrie (oggi 6347, segnaposto 1710, grafica vera 7363) e su cubi girati sui tre assi: vertici, normali e UV uguali, scarto massimo 2e-14 (`geometria-contro-geojs.txt`);
- la tabella dei guasti di RP§2.4 rifatta sulla grafica vera, nella copia dello studio: 18 numeri su 20 uguali a quelli dello studio (`tabella-guasti-grafica-vera.txt`). I due diversi sono spiegati sotto.

## Il controllo `oggi` (passi 4 e 5)

**Verde**, `m4p1-verde.txt`: `M4P1_SOLO_CONTROLLI=1 bash tools/client/m4p1_shots.sh <variante> <copia>` sulle copie delle quattro cartelle: quattro volte `OK`, 17 righe `ok` ciascuna, uscita 0, 27-45 s.

```
ok oggi: piazzato-oggi contro il riferimento pixel=12762 sbagliati=0 riquadro=0x0+0+0
OK 1.20.1-forge: scatti in … (esecuzione saltata, solo i controlli)
```

**Rosso**, `m4p1-rosso.txt`: `textures/entity/exoframe.png` spostato di un texel (`convert -roll +1+0`), non committato. Su tutte e quattro cade solo `oggi`, gli altri sedici restano `ok`, `sagoma` con gli stessi numeri:

```
KO oggi: piazzato-oggi contro il riferimento pixel=12762 sbagliati=3984 riquadro=118x141+421+204 (atteso almeno 10000 pixel della tuta, al piu' 20 sbagliati)
FAIL 1.20.1-forge: controlli falliti: oggi
```

L'atlante è stato rimesso (stessa impronta SHA-256, `git status` pulito in `src/`) e la corsa verde qui sopra è quella dopo il ripristino.

Altri guasti provati su `piazzato-oggi` (`oggi-altri-guasti.txt`), scatti disegnati con un numero cambiato sopra il `vuoto` vero:

| Scatto sbagliato | `sbagliati` | Scatto sbagliato | `sbagliati` |
|---|---|---|---|
| tinte scambiate | 9055 | gambe a 2 | 83 |
| primario un poco più chiaro | 1525 | luci spente | 121 |
| scala 1,64 | 477 | spostato di un decimo di blocco | 7186 |
| usura 3 | 9603 | girato di 5 gradi | 3224 |
| senza pezzi | 9541 | il pesante al suo posto | 26026 |

Fino a oggi `piazzato-oggi` lo leggeva solo `sagoma`: a conti fatti con le sue soglie (rapporto 154-168, righe in fondo entro 4), di questi dieci ne rifiuterebbe uno, il pesante al suo posto. Con la sequenza vera ho provato le tinte scambiate (`ok sagoma`, `KO oggi`) e uno scatto illeggibile (`KO … misura-non-riuscita` su tutti e due). Uno scatto vuoto dà 12762 sbagliati.

**Numpy che manca** (`errori.txt`): lo script, la sequenza e la sequenza con i soli controlli escono con 2 e una riga che dice come installarlo; una variante sconosciuta vince su numpy.

## Comandi di fine task

`fine-task.txt`, su `2d13b20`, con `nice -n 19`:

```
$ bash tools/check_sources.sh                                 OK sources
$ bash tools/check_data.sh                                    OK data
$ bash tools/check_art.sh                                     OK art
$ bash tools/client/arm_measure.sh --selftest                 OK arm_measure
$ bash tools/client/client_shot.sh --selftest                 OK passi
$ bash tools/client/measure_lib.sh --selftest                 OK measure_lib
$ python3 -I tools/client/suit_reference.py --selftest        OK suit_reference: 49 casi
$ git diff --stat 6f5b1f0 -- src                              (vuoto)
$ git status --short                                          (vuoto)
```

Tutti con uscita 0. JUnit e game test **non eseguiti**, come dice l'incarico (niente Gradle mentre gira il client): `src/` non cambia, quindi restano 502 e 316 per variante, ma non li ho rimisurati. La sequenza `m4p1` intera, con il client, **non è stata eseguita**: il controllo nuovo ha girato solo sugli scatti salvati.

Durata: una misura 0,4 s (0,5 s di processore), con il client acceso fino a 3,7 s.

## Da sapere

**1. Il segnaposto ha 11 pixel sbagliati, il brief ne attendeva 0.** Sono una riga sola sotto un braccio, uguale sulle quattro varianti, dove il fondo di una scatola del telaio e quello della scatola del pezzo stanno sullo stesso piano (y 17,75). La ricetta dice "niente ordine di disegno, la faccia più vicina vince": alla stessa distanza non decide. Nessuna regola sull'ordine del file dà 0 (`chi-vince.txt`):

| Chi vince a parità | Da davanti | Da dietro, `cella-giorno` (le quattro varianti) |
|---|---|---|
| la prima del file (scelta) | 11 | 117, 117, 250, 250 |
| l'ultima del file | 11 | 723, 723, 581, 581 |
| l'ultima nell'ordine di GeckoLib | 0 | 437, 437, 506, 506 |

Ho tenuto la regola semplice e la soglia dov'era. Nel telaio di oggi l'ordine delle facce non cambia nessun pixel, davanti e dietro. Nelle viste della fila di RP§2 (davanti, dietro, quattro stati) la grafica vera non ne ha nessuno che cambi un pixel; da vicino (`-1.5,-57,26.5,0,0`) ne ha 6, sullo spigolo di due scatole delle gambe, fuori dal riquadro del controllo `occhi` (`pareggi.txt`). Quindi la cosa finisce con il segnaposto. L'alternativa, se si vuole 0 anche lì, è accettare uno qualunque dei due colori dove due facce pareggiano: poche righe, ma nasconderebbe uno sfarfallio vero fra due facce. La scelta è di chi coordina.

**2. `oggi` non vede un cambio nei file.** La tabella del brief gli fa rifiutare "un cambio nel disegno comune, nei file o nei colori". Il riferimento legge gli stessi file del gioco, quindi se cambiano i file e poi si rifanno gli scatti i due vanno d'accordo. Lo vede solo con scatti fatti con altri file, come nel passo 5. La guardia ai file è `check_art.sh`. L'ho scritto così nella testata e nel README, invece di ripetere la frase della tabella.

**3. Due numeri di RP§2.4 non tornano con i miei.** Nessuno dei due tocca una soglia:

- atlante spostato, davanti: 21784 e non 21783. Gli 8 pixel che cambiano fra i due disegni hanno tutti due facce alla stessa distanza (`atlante-spostato-pareggi.txt`);
- occhi bianco-azzurri, davanti: 51 e non 62. Il prototipo dello studio, rilanciato adesso, dà 51 anche lui, con immagini identiche alle mie (`occhi-51-e-62.txt`): il 62 di RP non è quello che dà il suo script. Non so da dove venga.

**4. Due aggiunte piccole che il brief non nomina.** `REF_SUIT_MIN` è il nome che ho dato ai 10 000 pixel della tabella. `compare` e `lights` accettano `--suit` con più tute di seguito o ripetuto.

**5. Il `README.md` in radice non nomina `suit_reference.py`.** Alla riga 43 elenca gli strumenti del client e le loro prove. Non è fra i file del task, quindi non l'ho toccato.

**6. Pulizia.** Il primo giro degli errori nello script l'ho fermato per il nome del file (`pkill -f t6/mutanti.py`), non per il numero di processo: corrispondeva solo al mio script, nella mia cartella. Aveva lasciato una cartella temporanea in `/tmp`, che ho tolto. Non resta in esecuzione niente di mio.

## Revisione del mio diff

- Trovato e corretto durante il lavoro: nove guasti dello script che le prime 45 prove non vedevano (scala di oggi, soglia dell'alfa, x delle luci a specchio, ordine delle tute, facce dietro la camera, centro del pixel, attesi senza texel acceso, `pixel` contato sullo scatto). Ho aggiunto o stretto i casi; per l'alfa la prova usava la costante dello script e la seguiva, ora ha i numeri 26 e 25.
- I nomi di classi e costanti citati nei commenti esistono tutti, controllati uno per uno.
- Nei file del repository nessun riferimento al piano, a task o a revisioni; i commenti citano il design.
- `m4p1_shots.sh` e `tools/client/README.md`: aggiunte e parole cambiate sul posto, nessun paragrafo riscritto o spostato, per i ritocchi in arrivo dall'altra parte.
- Dimensione: 761 righe, 489 senza le prove. È un file solo perché il piano lo vuole così; è della taglia di `client_shot.sh` (793).
