# Task 11, seconda metà: la fila dei quattro pesanti sulla grafica vera

Clone `<scratchpad>/m4p3/fila-vera`, ramo `m4p3-fila-vera`, base `cb09c2c`, non inviato.
Le prove citate stanno in `task-11b-prove/`, accanto a questo file; gli script usa e getta in `task-11b-prove/script/`.

**Stato: finito.** Due commit firmati, albero pulito:

- `094a8ba` tools, client: la fila dei pesanti sulla grafica vera, con la soglia degli arrotondamenti a 35
- `a80fe13` tools, client: la fila dei quattro pesanti provata sulla grafica vera

## In breve

- Con la grafica vera i cinque controlli sono `ok` su `1.21.1-neoforge` e su `1.20.1-forge`.
- Ci sono voluti due cambiamenti alla sequenza, tutti e due per una causa trovata e misurata:
  1. **`REF_MAX` è 30**, non 20: i pixel in più sono arrotondamenti della scheda video. Nel primo commit l'avevo messo a 35, il
     massimo che il brief ammette; era troppo, perché `fronte` non vedeva più gli occhi di C accesi. Il secondo commit corregge.
  2. **`vuota-retro` si scatta prima di `vuota-fronte`**: sulla 1.20.1, nell'ordine di prima, lo sfondo di fronte perdeva un
     pezzo di orizzonte e `fronte` cadeva.
- La fila intera non è stata rifatta sul commit finale: dopo le due esecuzioni verdi sono cambiati solo la soglia e i testi. I
  passi sono gli stessi (confrontati uno per uno), e i soli controlli con la soglia finale sono `ok` sugli stessi scatti.

## Che cosa ho fatto

1. La sequenza con la grafica vera su `1.21.1-neoforge` (fine dello Step 1).
2. La causa di ogni pixel diverso, e la soglia (Step 2).
3. I dieci guasti di RP §2.4 contro gli scatti veri (Step 3).
4. Il rosso nel client con la grafica rotta, una volta (Step 4).
5. `1.20.1-forge`: un `KO` con una causa vera, la correzione, il verde (Step 5).
6. I due rilievi della revisione: la voce "Da guardare, non misurati:" in testa allo script; Z, altezza e imbardata della fila
   dette una volta sola (`ROW_Y`, `ROW_Z`, `ROW_YAW`).
7. Via i testi veri solo con il segnaposto, da script e README; tempi e conti rimisurati.

## La prima esecuzione: `KO retro`, 23 pixel contro i 20 ammessi

`01-corsa-neoforge.log`. Quattro controlli `ok`, `retro` no:

| Controllo | Atteso | Misurato |
|---|---|---|
| `fronte` | 99980 pixel, al più 20 sbagliati | 99980, **15** sbagliati |
| `retro` | 96592 pixel, al più 20 sbagliati | 96592, **23** sbagliati |
| `luci-fronte` | 82 attese (A 51, B 31), C e D 0 | 82 attese, 83 viste, 0 fuori, 0 mancanti; C e D 0 |
| `luci-retro` | 230 attese (A 89, B 141), C e D 0 | 230 attese, 231 viste, 0 fuori, 0 mancanti; C e D 0 |
| `occhi` | 184 in 56x14+452+275 | 184 in 56x14+452+275, viste tutte e sole, di giorno e al buio |

Tuta per tuta le attese sono quelle del brief, con gli stessi riquadri (`10-luci-tuta-per-tuta.txt`).

## Perché 15 e 23, pixel per pixel

Sono arrotondamenti della scheda video. Le prove:

- **Nessun gruppo.** I 38 pixel sono sparsi sugli spigoli di tutte e quattro le tute, e nessuno ha un altro pixel sbagliato fra
  gli otto attorno (`02-mappe-pixel-sbagliati.png`, in alto davanti, in basso dietro).
- **Ognuno ha la sua ragione** (`03-pixel-uno-per-uno.txt`). In 36 il centro del pixel sta a non più di 0,51/256 di pixel dal
  bordo di una faccia, e il colore dello scatto è quello che lì dà la faccia accanto, il texel appena fuori dalla toppa o, se quel
  texel è trasparente, ciò che sta dietro. Negli altri 2, (189;381) e il suo specchio (770;381), due facce si incrociano e distano
  0,47 gradini della z in 24 bit: vince l'ultima disegnata.
- **La scheda rifatta a calcolo dà quasi lo stesso conto** (`04-la-scheda-rifatta.txt`): vertici su una griglia di 1/256 di pixel,
  z in 24 bit, facce nell'ordine di GeckoLib. Su 518400 pixel ne restano 15 davanti e 13 dietro che distano dallo scatto più di un
  livello di colore; contro il riferimento la scheda ne sbaglia 16 e 18, quasi tutti gli stessi.
- **La luce in più** in ognuna delle due viste al buio è dello stesso tipo: (585;209), il bordo di un occhio di B, e (184;273), un
  pari di z sulla cella di A. Sono entro la tolleranza (`fuori=0`).
- **Lo studio ne aspettava 6 e 5** perché portava i vertici sulla griglia e basta. Togliendo alla mia scheda un effetto alla volta
  (`11-arrotondamenti-possibili.txt`) si vede che cosa gli mancava: il texel letto fuori dalla toppa (senza, 3 davanti e 9 dietro) e,
  meno, la z in 24 bit (senza, 15 e 14). Senza tutti e due la scheda ne dà 4 e 6.
- Su `1.20.1-forge` sono **16 e 24**, tutti isolati e dello stesso tipo (`19-pixel-uno-per-uno-forge.txt`: al più 0,66/256 di pixel
  dal bordo, più gli stessi due pari di z).

### La soglia: 30

Il design (§14.9) e RP §9 la lasciano salire fino a 35 proprio in questo caso. Il valore l'ho deciso fra due misure:

- **Sopra gli arrotondamenti.** In 200 prove per vista con altri arrotondamenti possibili i pixel sbagliati vanno da 11 a 27
  davanti e da 10 a 30 dietro, e ogni pixel dello scatto vero compare in almeno una (`11-arrotondamenti-possibili.txt`).
- **Sotto il guasto più piccolo che `fronte` dice di rifiutare**, una tuta spenta con le luci accese
  (`12-una-tuta-spenta-accesa.txt`). C accesa dà davanti 35 pixel su `1.21.1-neoforge` e 36 su `1.20.1-forge`: gli arrotondamenti più
  i 20 dei suoi occhi. **Con 35 `fronte` diceva `ok`** sulla 1.21.1; la sequenza la fermavano comunque `retro`, `luci-fronte` e
  `luci-retro`. Con 30 cadono tutti e quattro, sulle due varianti.

Che cosa si perde fra i cubi (`05-un-cubo-alla-volta.txt`), girandone uno alla volta dalla parte sbagliata: dei 20 del telaio
nessuno passa, il meno visibile dà 143 pixel. Dei 48 dei pezzi negli stati 0 e 3 passano 11 piastrine dell'elmo, che da questa fila
non si vedono o cambiano al più 5 pixel; il primo che non passa ne dà 52, quindi fra 30 e 35 non cambia nulla.

In `m4p1_shots.sh` la soglia resta 20: non l'ho toccata.

## I dieci riferimenti guasti (Step 3)

`06-dieci-guasti-del-riferimento.txt`, con `M4P3_SOLO_CONTROLLI=1` e la soglia finale. Ognuno fa cadere ciò che dice la tabella di
RP §2.4:

| Guasto | davanti | dietro | Cadono |
|---|---|---|---|
| angoli dei cubi con il segno opposto | 10985 | 11321 | `fronte`, `retro` |
| solo l'asse z opposto | 3938 | 5744 | `fronte`, `retro` |
| gambe a 2 e non a 1,9 | 512 | 450 | `fronte`, `retro` |
| atlante spostato di un texel | 22436 | 17499 | `fronte`, `retro` |
| primario e secondario scambiati | 34333 | 31527 | `fronte`, `retro` |
| nessuna passata delle luci | 93 | 254 | tutti e cinque |
| luci spente non scurite | 93 | 254 | tutti tranne `occhi` |
| scala 2,95 e non 3 | 28236 | 27845 | tutti e cinque |
| stato 3 disegnato come stato 0 | 20168 | 17802 | `fronte`, `retro` |
| occhi bianco-azzurri | 67 | 23 | `fronte`, `luci-fronte`, `occhi` |

I numeri non sono quelli dello studio: qui ci sono anche gli arrotondamenti dello scatto, lo sfondo è il prato e non un colore piatto,
e qualche texel è cambiato dopo (`07-perche-i-numeri-dello-studio-sono-altri.txt`). Inoltre: con gli occhi cambiati nel solo atlante tutto resta `ok`, come dice il
brief; con la fila fuori vista cadono tutti e cinque; gli scatti presi con il segnaposto, contro la grafica vera, fanno cadere tutti
e cinque (`09-segnaposto-contro-grafica-vera.txt`); quattordici guasti fatti negli scatti fanno cadere ciascuno i controlli giusti e nessun
altro (`08-guasti-negli-scatti.txt`).

## Il rosso nel client (Step 4)

`13-rosso-nel-client.txt`, `scatti-rosso/`. Su `1.21.1-neoforge`, con gli angoli dei cubi opposti e gli occhi bianco-azzurri nell'atlante e
nella maschera:

- con i file rotti ancora al loro posto cade **solo `occhi`** (il riferimento non aspetta più nessuna luce lì, e il controllo ne
  vuole almeno una). Il brief diceva che la sequenza avrebbe detto `OK`: il README riporta ciò che succede davvero;
- rimessi i file giusti (`git checkout`, `git status` vuoto, impronte uguali), i soli controlli: `fronte` 11048, `retro` 11327,
  `luci-fronte` (31 mancanti) e `occhi` (184 mancanti, di giorno e al buio) `KO`; `luci-retro` `ok`. È l'esito atteso.

## 1.20.1-forge (Step 5): un `KO` vero, e la correzione

`14-orizzonte-forge.txt`, `15-orizzonte.png` (dall'alto: forge senza fila, forge con la fila, neoforge senza, neoforge con).

**Che cosa era.** `fronte` cadeva con 130 pixel: 16 arrotondamenti e 114 di orizzonte. In `vuota-fronte` mancava un pezzo dell'ultima
riga di chunk (z 80-95), che in `fila-fronte` c'era: il riferimento disegnava la fila su uno sfondo diverso.

**Perché.** La 1.20.1 non disegna una sezione finché non ha tutti i chunk vicini, e vicino al bordo della distanza visiva non ci
riprova (`LevelRenderer.updateRenderChunks`). Chi arriva davanti direttamente dal punto di nascita non ha ancora la riga dopo, e
l'ultima resta fuori. Misurato:

- aspettare non serve: da 1 a 15 s dopo un arrivo diretto la riga manca sempre;
- passando prima dal posto dietro, un chunk più a sud, c'è sempre: sei soste, da 0 a 3 s;
- la 1.21.1 non ha il problema.

**La correzione.** `vuota-retro` prima di `vuota-fronte`: nessun passo in più, nessuna attesa più lunga. Non dipende da dove nasce il
giocatore, che cambia a ogni esecuzione: da ognuno dei quattro chunk possibili le due viste senza tute sono identiche a quelle prese
dopo la strada della fila, 0 pixel diversi su 8 confronti. Su `1.21.1-neoforge` i cinque scatti di giorno sono identici a quelli
dell'ordine di prima (`17-fra-le-corse.txt`).

## Rosso e verde

| | Comando | Esito |
|---|---|---|
| rosso, soglia 20 | `m4p3_shots.sh 1.21.1-neoforge` | `FAIL … retro`, 23 pixel: arrotondamenti, spiegati sopra |
| rosso, grafica rotta | la stessa, con i tre file rotti; poi i soli controlli con i giusti | `FAIL … fronte retro luci-fronte occhi`, atteso |
| rosso, orizzonte | `m4p3_shots.sh 1.20.1-forge`, ordine di prima | `FAIL … fronte`, 130 pixel |
| rosso, C accesa con la soglia a 35 | i soli controlli, scatti con C accesa | `fronte` `ok` su `1.21.1-neoforge`: non la vedeva |
| verde, C accesa con la soglia a 30 | la stessa | `FAIL … fronte retro luci-fronte luci-retro`, sulle due varianti |
| **verde** | `m4p3_shots.sh 1.21.1-neoforge` | `OK`, uscita 0, 15 e 23 pixel, 144 s |
| **verde** | `m4p3_shots.sh 1.20.1-forge` | `OK`, uscita 0, 16 e 24 pixel, 149 s |
| **verde**, soglia finale | i soli controlli sugli scatti delle due esecuzioni | `OK` tutte e due (`16-corse-verdi.txt`) |

Ho guardato gli scatti delle due varianti (`scatti-neoforge/`, `scatti-forge/`): quattro tute intere, C con i pezzi rovinati accanto a B
integro, occhi rossi su A e B, C e D spente; al buio si leggono gli occhi di B, le spie di A e le celle dietro le lamelle.

## Comandi di fine compito

`18-fine-compito.txt`, sui file del commit finale:

| Comando | Esito |
|---|---|
| `bash tools/check_sources.sh` | `OK sources` |
| `bash tools/check_data.sh` | `OK data` |
| `bash tools/check_art.sh` | `OK art` (i tre file della grafica sono quelli giusti) |
| `bash tools/client/arm_measure.sh --selftest` | `OK arm_measure` |
| `bash tools/client/client_shot.sh --selftest` | `OK passi` |
| `bash tools/client/measure_lib.sh --selftest` | `OK measure_lib` |
| `python3 -I tools/client/suit_reference.py --selftest` | `OK suit_reference: 49 casi` |
| i passi con `EXO_SHOT_STEPS_ONLY=true`, sulle quattro varianti | `OK passi: 26` |

**JUnit, `check_jars.sh` e `run_gametests.sh` non li ho rifatti**: sotto `src/` non è cambiato nulla dalla base. I conti (514 JUnit e
316 test in gioco per variante) sono quelli dell'incarico, non una mia misura.

## File cambiati

- `tools/client/m4p3_shots.sh`: ordine delle due viste senza tute, `REF_MAX`, `ROW_Y`/`ROW_Z`/`ROW_YAW`, testata e commenti.
- `tools/client/README.md`: solo ciò che parla di `m4p3_shots.sh` (passi, righe dei controlli, il rosso nel client, tempi).
- `tools/README.md` e `tools/client/measure_lib.sh` nominavano già la sequenza: nessun cambiamento.

## Autorevisione

Rileggendo il mio lavoro ho corretto tre cose, tutte prima del commit finale:

- la soglia a 35, che toglieva a `fronte` un guasto che i testi gli attribuivano;
- la frase della testata "acceso, farebbe cadere retro e luci-retro", vera con il segnaposto: con la grafica vera C accesa fa cadere
  tutti i controlli tranne `occhi`;
- la mia spiegazione di perché lo studio aspettasse meno pixel: davo la colpa alla z, ed è soprattutto il texel fuori dalla toppa.

## Da sapere

- **`1.20.1-fabric` e `1.21.1-fabric` non sono state provate nel client** (l'incarico ne chiedeva due): solo i passi.
- **`suit_reference.py` non l'ho aperto**, quindi resta il limite sulle UV: oltre l'atlante dà un traceback, negative si riavvolgono
  senza dirlo.
- **Il titolo di `094a8ba` dice 35**, il valore finale è 30: non ho riscritto il commit, come da regole.
- **La tabella comune del piano dice ancora 20** per le due sequenze: per `m4p3_shots.sh` adesso è 30.
- **L'orizzonte della 1.20.1 vale per ogni sequenza** che confronti tutto lo scatto con uno sfondo preso subito dopo un tp lontano. Non
  ho controllato le altre, e non ho aggiunto la regola a quelle generali del README, che non parlano solo di questa.
- **Il grafo del codice è indietro**: non conosce i cambiamenti di questi due commit.
