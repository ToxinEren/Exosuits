# Task 3 — Cella, ombra, occhi, rotto più chiaro, nomi in inglese (cancello, passi 2-6): rapporto

**Stato: FATTO.** Ramo `m4p3-colori`, da `6403fc4` a `79df2ed`: sei commit firmati, non inviati. `src/` non cambia e l'albero è pulito. Le prove citate stanno in `task-3-prove/`.

## I sei commit

| Step del brief | Commit | Atlante / maschera (ossa sempre `084f9a230016c2fd`) | Texel cambiati |
|---|---|---|---|
| partenza (BASE, passo 1) | `6403fc4` | `5caac925c04597d7` / `a180d51b711839c5`, rifatte qui | – |
| 1, la cella (passo 2) | `06e64b2` | `dfbf02ca0efba0f3` / `db28a252c3489267` | 84 e 84 |
| 2 e 3, l'ombra (passo 3) | `9429017` | `ca9360f48acdb0c0` / `db28a252c3489267` | 4 e 0 |
| 4, gli occhi (passo 4) | `98f9b66` | `5740dc08cda5e78f` / `016865452245d9c5` | 20 e 18 |
| 5, gli occhi rotti (passo 5) | `b71962d` | `91c13e01dd6a9ac4` / `016865452245d9c5` | 2 e 0 |
| 6, il rotto (passo 6) | `34c1e6e` | `3f9fa27f174102e5` / `6de9c9050a11c682` | 40.871 e 3 |
| 7 e 8, i nomi e `check_art.sh` | `79df2ed` | le stesse del passo 6 | 0 e 0 |

Tutte le impronte sono quelle della tabella del cancello, e a ogni passo il confronto con la cartella di riferimento dà 0 texel diversi e 0 differenze nelle ossa.

## Che cosa ho fatto

1. **La cella.** `paint_cell` dipinge (150 + 100t, 18 + 62t, 12 + 26t) con il `t` che aveva già, e gli 84 texel della faccia sud sono accesi. Le 84 estrazioni restano al loro posto: prima della cella il generatore è all'uscita 11 019, dopo alla 11 103 (`flusso.txt`).
2. **L'ombra.** In `shade.py` i prodotti di matrici sono scritti per componenti (`turn`), la norma usa `math.sqrt`, e per ogni faccia si scartano i cubi più lontani di `REACH` (`within_reach`). Il generatore passa da 15,9 a 5,8 secondi di CPU. La frase del README che diceva "per ora" il prodotto di matrici è uscita con questo commit.
3. **Gli occhi.** `EYE_RGB = (255, 40, 32)`. Il segno che li dice accesi e le estrazioni della loro base non cambiano.
4. **Gli occhi rotti.** `BROKEN_EYE_RGB = (48, 18, 14)` in `wear.py`, accanto a `LEVELS`: lo prendono i due texel che l'usura spegne, senza estrazioni in più.
5. **Il rotto.** `LEVELS[3]` ha `dim=0.46`. Nessun altro numero della tabella cambia.
6. **I nomi e `check_art.sh`.**
   - I 298 nomi dei cubi e le 40 parole dei dettagli sono in inglese, con `anello` che diventa `ring`. I dieci nomi fissati dal piano sono quelli della sua tabella.
   - Ogni parola di dettaglio è il nome della funzione che la dipinge in `details.py`.
   - `check_art.sh` esegue `heavy.py` in `$tmp/heavy-art`, mostra sempre le tre righe e vuole quelle del passo 6, scritte accanto al comando. L'errore standard di `heavy.py` non passa da un file: si vede sempre, e un avviso di Python non falsa il confronto.
   - Aggiornati la testata dello script, la sua riga in `tools/README.md` e `tools/art/README.md`.

## Rosso e verde

Ogni passo: `bash passo.sh <checkout> <uscita> <riferimento>`, che esegue `heavy.py` e il `confronta.py` del Task 2. Il rosso è il codice di prima contro il riferimento del passo nuovo.

| Passo | Rosso | Verde |
|---|---|---|
| 2 | 84 e 84 texel diversi, tutti in x 357-370, y 25-30; uscita 1 | 0 e 0; texel accesi da 44 a 128 |
| 3 | con il codice dello Step 1 l'atlante è `dfbf02ca0efba0f3` qui e con `Haswell`, `ca9360f48acdb0c0` con `Nehalem` e `Sandybridge` | `ca9360f48acdb0c0` su tutte; cambiano le righe 317, 509, 701 e 893, colonna 873 |
| 4 | 20 e 18 texel diversi | 0 e 0; nessun texel cambiato fuori dalle facce degli occhi |
| 5 | 2 e 0 texel diversi, (346, 898) e (347, 898) | 0 e 0 |
| 6 | 40.871 e 3 texel diversi, righe 832-898 | 0 e 0; ogni zona di ogni pezzo resta più scura da rotta che da critica, di almeno il 6,7 % |

**I nomi** (`nomi.py`, che confronta i 576 cubi uno per uno e nello stesso ordine; 17 controlli):
- Rosso, prima della traduzione (`nomi-rosso.txt`): cadono 5 controlli, fra cui `296 nomi con parole di prima` (i 298 meno i due nomi di ossa) e `40 parole come prima`; uscita 1.
- Verde (`nomi-verde.txt`): `OK nomi`. A nome uguale corrisponde nome uguale nei due versi, i nomi distinti sono 298 prima e dopo, nessuno ha ancora una parola italiana, numeri e sigle sono com'erano.
- Con un difetto alla volta in una copia (due nomi fusi, uno rimasto in italiano, un numero cambiato, un nome dato a un altro cubo, uno dei dieci fissati diverso) cade ogni volta il controllo giusto (`nomi-difetti.txt`).

**Le parole dei dettagli** (`parole-difetti.txt`, in copie):
- una parola dimenticata ferma il generatore: `FAIL: dettaglio sconosciuto: "ugello"`, uscita 1, nessun file scritto;
- `anello` dimenticato cambia 288 texel;
- una parola scambiata (`fan` con `two_rings`) ne cambia 1.116.

**`check_art.sh`** (`passo8-rosso.txt`, `passo8-verde.txt`; i rossi in copie dell'albero):
- prima del passo nuovo, con `EYE_RGB` cambiato di uno: `OK art`, uscita 0. È il buco che il passo chiude.
- `raise` in `heavy.py`: la traccia, poi `FAIL: tools/art/heavy.py non e' riuscito`, uscita 1.
- `EYE_RGB` cambiato di uno: le tre righe trovate (`atlante 8df041f98d980486`, `maschera c78ac1d5e9af49ca`), poi `FAIL: tools/art/heavy.py non da' la grafica approvata: le impronte sono quelle sopra, invece di` e le tre attese, uscita 1.
- in più, `export.py` che non scrive gli elenchi vuoti dei cubi: cambia la sola riga delle ossa, in `bbc83fe5f6c50ea1` come dice il design §14.3, e il passo cade.
- verde: le tre righe del passo 6 e `OK art`.

## Altre prove

- **L'ombra** (`ombra.txt`): scartare i cubi lontani non cambia nessun conteggio, bit per bit, su 1.803 facce (tenuti 28.633 cubi su 184.469; 4,3 secondi invece di 17,0). Contro il prodotto di matrici cambia una faccia sola, la piastra del piede: 4 raggi fermati su 9 invece di 3, e sono i 4 texel del passo. Con una distanza più corta di `REACH` la prova cade.
- **Altre macchine, sul codice finale** (`macchine-finale.txt`): sette processori simulati, compreso uno senza le istruzioni FMA anche nella libreria C, danno tre file identici. Lo stesso con Python 3.12.3, la versione della CI, e numpy 2.5.3.
- **I commenti con una misura** (`commenti-dopo.txt`): i 31 del Task 2 sono ancora tutti veri sul codice finale. `commenti.py` cerca i cubi con i nomi italiani, quindi da ora si esegue con `commenti_dopo.py`, che glieli rende.

## Comandi di fine task (`fine.txt`, su `79df2ed`)

| Comando | Uscita |
|---|---|
| `bash tools/check_sources.sh` | `OK sources` |
| `bash tools/check_data.sh` | `OK data` |
| `bash tools/check_art.sh` | le tre righe del passo 6 e `OK art` |
| `bash tools/client/arm_measure.sh --selftest` | `OK arm_measure` |
| `bash tools/client/client_shot.sh --selftest` | `OK passi` |
| `bash tools/client/measure_lib.sh --selftest` | `OK measure_lib` |
| `python3 -I tools/client/suit_reference.py --selftest` | `OK suit_reference: 49 casi` |
| `git diff --stat 6403fc4 -- src` | vuoto |
| `git status --short` | vuoto |

Build, JUnit (502), `check_jars.sh` e test in mondo (316) non sono stati eseguiti: `src/` non cambia, e l'incarico li esclude.

## File cambiati

`tools/check_art.sh`, `tools/README.md`, `tools/art/README.md` e, in `tools/art/heavy_design/`, `paint.py`, `shade.py`, `wear.py`, `shapes.py`, `upper.py`, `limbs.py`, `details.py`.

## Auto-revisione

- `98f9b66` contiene una riga di commento di 121 caratteri: il commit era partito nonostante il controllo dello stile. L'ho corretta nel commit dopo, `b71962d`, senza riscrivere la storia. Alla fine `ruff` e `flake8` a 120 colonne passano.
- Riletto tutto il diff: nessun commento descrive ancora la cella spenta o l'ombra di prima, e nei sorgenti l'italiano resta solo nei commenti e nei messaggi.

## Da sapere

1. **La prima corsa in CI va guardata.** I processori qui sono simulati: cambiano il codice scelto da BLAS, da numpy e dalla libreria C, non la macchina. Se lì le tre righe non tornano, la causa si cerca (§14.3).
2. **Il grafo del codice è indietro**: non contiene `heavy.py` né `heavy_design/`. Non l'ho toccato.
3. **`README.md` alla radice** dice che `check_art.sh` controlla "tutti e cinque i gruppi" dei file committati. È ancora vero, ma non nomina il passo di `heavy.py`; è un file del Task 13.

## Per il Task 4: i nomi

I suffissi li aggiungono le forme, e non sono cambiati: ` M`, ` F1`, ` F2`, ` B1`, ` B2` nelle fette a otto lati, ` K1` e ` K2` nei dischi, ` B` nella seconda scatola di un blocco. La copia specchiata ha lo stesso nome con un asterisco in fondo, che la tabella non mostra; la colonna "Cubi" conta anche le copie. Un nome può valere per più cubi, per esempio `helmet`.

### I 298 nomi dei cubi e le 40 parole dei dettagli

| N. | Prima | Dopo | Parte | Zona | Cubi |
|---|---|---|---|---|---|
| 1 | `collo` | `neck` | head | frame | 1 |
| 2 | `testa telaio` | `frame head` | head | frame | 1 |
| 3 | `elmo` | `helmet` | head | p2 | 19 |
| 4 | `elmo sopra` | `helmet top` | head | p2 | 1 |
| 5 | `smusso elmo` | `helmet chamfer` | head | p2 | 2 |
| 6 | `elmo tappo davanti` | `helmet front cap` | head | p2 | 2 |
| 7 | `elmo tappo dietro` | `helmet back cap` | head | p2 | 2 |
| 8 | `cresta` | `crest` | head | p1 | 1 |
| 9 | `cresta sopra` | `crest top` | head | p1 | 1 |
| 10 | `cresta nuca` | `crest back` | head | p1 | 1 |
| 11 | `cresta piega fronte` | `crest front fold` | head | p1 | 1 |
| 12 | `cresta piega nuca` | `crest back fold` | head | p1 | 1 |
| 13 | `faccia bassa` | `lower face` | head | p2 | 1 |
| 14 | `faccia ponte` | `face bridge` | head | p2 | 1 |
| 15 | `faccia occhio 1` | `face beside eye 1` | head | p2 | 2 |
| 16 | `faccia centro` | `face center` | head | p2 | 1 |
| 17 | `faccia occhio 2` | `face beside eye 2` | head | p2 | 2 |
| 18 | `faccia sopra occhi` | `face above eyes` | head | p2 | 1 |
| 19 | `faccia alta` | `upper face` | head | p2 | 1 |
| 20 | `occhio interno` | `inner eye` | head | n | 2 |
| 21 | `occhio esterno` | `outer eye` | head | n | 2 |
| 22 | `occhio coda` | `eye tail` | head | n | 2 |
| 23 | `mento` | `chin` | head | p1 | 1 |
| 24 | `maschera` | `mask` | head | p1 | 2 |
| 25 | `maschera esterna` | `outer mask` | head | p1 | 2 |
| 26 | `guancia` | `cheek` | head | p1 | 2 |
| 27 | `costola alta davanti` | `upper front rib` | body | frame | 1 |
| 28 | `costola bassa davanti` | `lower front rib` | body | frame | 1 |
| 29 | `montante davanti` | `front post` | body | frame | 2 |
| 30 | `presa spalla` | `shoulder socket` | body | frame | 2 |
| 31 | `barra antenna` | `antenna bar` | body | frame | 1 |
| 32 | `pomello antenna` | `antenna knob` | body | frame | 2 |
| 33 | `giunto antenna` | `antenna joint` | body | frame | 1 |
| 34 | `palo antenna` | `antenna pole` | body | frame | 1 |
| 35 | `stelo schiena` | `back rod` | body | frame | 2 |
| 36 | `cilindro schiena` | `back cylinder` | body | frame | 2 |
| 37 | `disco spalla` | `shoulder disc` | body | frame | 2 |
| 38 | `disco schiena` | `back disc` | body | frame | 2 |
| 39 | `attacco pistone schiena` | `back piston mount` | body | frame | 2 |
| 40 | `alloggio cella` | `cell housing` | body | frame | 1 |
| 41 | `cella` | `cell` | body | frame | 1 |
| 42 | `lamella 0.25` | `cell slat 0.25` | body | frame | 2 |
| 43 | `lamella 0.75` | `cell slat 0.75` | body | frame | 2 |
| 44 | `lamella 1.25` | `cell slat 1.25` | body | frame | 2 |
| 45 | `vita` | `waist` | body | frame | 1 |
| 46 | `nucleo busto 15.75 M` | `torso core 15.75 M` | body | frame | 2 |
| 47 | `nucleo busto 15.75 F1` | `torso core 15.75 F1` | body | frame | 1 |
| 48 | `nucleo busto 15.75 F2` | `torso core 15.75 F2` | body | frame | 1 |
| 49 | `nucleo busto 15.75 B2` | `torso core 15.75 B2` | body | frame | 1 |
| 50 | `nucleo busto 17.25 M` | `torso core 17.25 M` | body | frame | 4 |
| 51 | `nucleo busto 17.25 F1` | `torso core 17.25 F1` | body | frame | 2 |
| 52 | `nucleo busto 17.25 B2` | `torso core 17.25 B2` | body | frame | 1 |
| 53 | `nucleo busto 17.75 M` | `torso core 17.75 M` | body | frame | 4 |
| 54 | `nucleo busto 17.75 F1` | `torso core 17.75 F1` | body | frame | 2 |
| 55 | `nucleo busto 17.75 B1` | `torso core 17.75 B1` | body | frame | 3 |
| 56 | `nucleo busto 18.25 M` | `torso core 18.25 M` | body | frame | 4 |
| 57 | `nucleo busto 18.25 F1` | `torso core 18.25 F1` | body | frame | 2 |
| 58 | `nucleo busto 18.25 B1` | `torso core 18.25 B1` | body | frame | 3 |
| 59 | `nucleo busto 18.75 M` | `torso core 18.75 M` | body | frame | 5 |
| 60 | `nucleo busto 18.75 F1` | `torso core 18.75 F1` | body | frame | 2 |
| 61 | `nucleo busto 18.75 B1` | `torso core 18.75 B1` | body | frame | 2 |
| 62 | `nucleo busto 18.75 B2` | `torso core 18.75 B2` | body | frame | 2 |
| 63 | `nucleo busto 19.25 M` | `torso core 19.25 M` | body | frame | 6 |
| 64 | `nucleo busto 19.25 F1` | `torso core 19.25 F1` | body | frame | 3 |
| 65 | `nucleo busto 19.25 F2` | `torso core 19.25 F2` | body | frame | 1 |
| 66 | `nucleo busto 19.25 B1` | `torso core 19.25 B1` | body | frame | 1 |
| 67 | `nucleo busto 19.25 B2` | `torso core 19.25 B2` | body | frame | 1 |
| 68 | `nucleo busto 22.75 M` | `torso core 22.75 M` | body | frame | 5 |
| 69 | `nucleo busto 22.75 F1` | `torso core 22.75 F1` | body | frame | 1 |
| 70 | `nucleo busto 22.75 F2` | `torso core 22.75 F2` | body | frame | 1 |
| 71 | `nucleo busto 22.75 B1` | `torso core 22.75 B1` | body | frame | 1 |
| 72 | `nucleo busto 22.75 B2` | `torso core 22.75 B2` | body | frame | 1 |
| 73 | `nucleo busto 23.25 M` | `torso core 23.25 M` | body | frame | 1 |
| 74 | `nucleo busto 23.25 F1` | `torso core 23.25 F1` | body | frame | 1 |
| 75 | `nucleo busto 23.25 F2` | `torso core 23.25 F2` | body | frame | 1 |
| 76 | `nucleo busto 23.25 B1` | `torso core 23.25 B1` | body | frame | 1 |
| 77 | `nucleo busto 23.25 B2` | `torso core 23.25 B2` | body | frame | 1 |
| 78 | `spigolo abitacolo dietro` | `cockpit back corner` | body | frame | 10 |
| 79 | `spigolo abitacolo davanti` | `cockpit front corner` | body | frame | 2 |
| 80 | `pavimento abitacolo` | `cockpit floor` | body | frame | 1 |
| 81 | `trave anche` | `hip beam` | body | frame | 1 |
| 82 | `meccanica inguine` | `groin mechanism` | body | frame | 2 |
| 83 | `botte 17.0 M` | `barrel 17.0 M` | body | p1 | 3 |
| 84 | `botte 17.0 F1` | `barrel 17.0 F1` | body | p1 | 1 |
| 85 | `botte 17.0 F2` | `barrel 17.0 F2` | body | p1 | 1 |
| 86 | `botte 17.0 B1` | `barrel 17.0 B1` | body | p1 | 1 |
| 87 | `botte 17.0 B2` | `barrel 17.0 B2` | body | p1 | 1 |
| 88 | `botte 17.5 M` | `barrel 17.5 M` | body | p1 | 3 |
| 89 | `botte 17.5 F1` | `barrel 17.5 F1` | body | p1 | 1 |
| 90 | `botte 17.5 F2` | `barrel 17.5 F2` | body | p1 | 1 |
| 91 | `botte 17.5 B1` | `barrel 17.5 B1` | body | p1 | 1 |
| 92 | `botte 17.5 B2` | `barrel 17.5 B2` | body | p1 | 3 |
| 93 | `botte 18.0 M` | `barrel 18.0 M` | body | p1 | 3 |
| 94 | `botte 18.0 F1` | `barrel 18.0 F1` | body | p1 | 1 |
| 95 | `botte 18.0 F2` | `barrel 18.0 F2` | body | p1 | 1 |
| 96 | `botte 18.0 B1` | `barrel 18.0 B1` | body | p1 | 1 |
| 97 | `botte 18.0 B2` | `barrel 18.0 B2` | body | p1 | 2 |
| 98 | `botte 18.5 M` | `barrel 18.5 M` | body | p1 | 4 |
| 99 | `botte 18.5 F1` | `barrel 18.5 F1` | body | p1 | 1 |
| 100 | `botte 18.5 F2` | `barrel 18.5 F2` | body | p1 | 1 |
| 101 | `botte 18.5 B1` | `barrel 18.5 B1` | body | p1 | 3 |
| 102 | `botte 18.5 B2` | `barrel 18.5 B2` | body | p1 | 2 |
| 103 | `botte 19.0 M` | `barrel 19.0 M` | body | p1 | 4 |
| 104 | `botte 19.0 F1` | `barrel 19.0 F1` | body | p1 | 1 |
| 105 | `botte 19.0 F2` | `barrel 19.0 F2` | body | p1 | 1 |
| 106 | `botte 19.0 B1` | `barrel 19.0 B1` | body | p1 | 1 |
| 107 | `botte 19.0 B2` | `barrel 19.0 B2` | body | p1 | 1 |
| 108 | `botte 23.0 M` | `barrel 23.0 M` | body | p1 | 5 |
| 109 | `botte 23.0 F1` | `barrel 23.0 F1` | body | p1 | 1 |
| 110 | `botte 23.0 F2` | `barrel 23.0 F2` | body | p1 | 1 |
| 111 | `botte 23.0 B1` | `barrel 23.0 B1` | body | p1 | 1 |
| 112 | `botte 23.0 B2` | `barrel 23.0 B2` | body | p1 | 1 |
| 113 | `botte 23.5 M` | `barrel 23.5 M` | body | p1 | 1 |
| 114 | `botte 23.5 F1` | `barrel 23.5 F1` | body | p1 | 1 |
| 115 | `botte 23.5 F2` | `barrel 23.5 F2` | body | p1 | 1 |
| 116 | `botte 23.5 B1` | `barrel 23.5 B1` | body | p1 | 1 |
| 117 | `botte 23.5 B2` | `barrel 23.5 B2` | body | p1 | 1 |
| 118 | `colletto` | `collar` | body | n | 1 |
| 119 | `pettorale` | `pectoral` | body | p1 | 2 |
| 120 | `pettorale esterno` | `outer pectoral` | body | p1 | 2 |
| 121 | `pettorale bombatura` | `pectoral bulge` | body | p1 | 2 |
| 122 | `barra petto` | `chest bar` | body | p2 | 1 |
| 123 | `giunto Y` | `Y joint` | body | p2 | 1 |
| 124 | `staffa pistone spalla` | `shoulder piston bracket` | body | p2 | 2 |
| 125 | `clavicola bassa` | `lower collarbone` | body | p1 | 2 |
| 126 | `clavicola` | `collarbone` | body | p1 | 2 |
| 127 | `sorriso` | `smile plate` | body | p2 | 1 |
| 128 | `pancia` | `belly` | body | p1 | 1 |
| 129 | `borchia pancia` | `belly stud` | body | p2 | 2 |
| 130 | `spallaccio` | `pauldron` | body | p2 | 2 |
| 131 | `spallaccio piastra` | `pauldron plate` | body | p2 | 2 |
| 132 | `spallaccio muso` | `pauldron nose` | body | p2 | 2 |
| 133 | `dorsale basso` | `lower spine` | body | p2 | 1 |
| 134 | `dorsale alto` | `upper spine` | body | p2 | 1 |
| 135 | `turbina` | `turbine` | body | p2 | 2 |
| 136 | `mozzo turbina` | `turbine hub` | body | p2 | 2 |
| 137 | `cintura` | `belt` | body | p2 | 4 |
| 138 | `cintura B` | `belt B` | body | p2 | 2 |
| 139 | `conchiglia` | `groin plate` | body | p1 | 1 |
| 140 | `conchiglia fondo` | `groin plate bottom` | body | p1 | 1 |
| 141 | `piastra posteriore` | `rear plate` | body | p1 | 1 |
| 142 | `borchia posteriore` | `rear stud` | body | p2 | 1 |
| 143 | `sfera spalla` | `shoulder ball` | rarm e larm | frame | 2 |
| 144 | `omero` | `upper arm` | rarm e larm | frame | 2 |
| 145 | `nucleo spalla` | `shoulder core` | rarm e larm | frame | 2 |
| 146 | `nucleo omero` | `upper arm core` | rarm e larm | frame | 2 |
| 147 | `asse gomito` | `elbow axle` | rarm e larm | frame | 2 |
| 148 | `gomito interno` | `inner elbow` | rarm e larm | frame | 2 |
| 149 | `disco gomito K1` | `elbow disc K1` | rarm e larm | frame | 2 |
| 150 | `disco gomito K2` | `elbow disc K2` | rarm e larm | frame | 2 |
| 151 | `perno gomito` | `elbow pin` | rarm e larm | frame | 2 |
| 152 | `montante avambraccio int` | `inner forearm post` | rarm e larm | frame | 2 |
| 153 | `montante avambraccio est` | `outer forearm post` | rarm e larm | frame | 2 |
| 154 | `nucleo avambraccio` | `forearm core` | rarm e larm | frame | 2 |
| 155 | `fascia polso` | `wrist band` | rarm e larm | frame | 2 |
| 156 | `polso` | `wrist ring` | rarm e larm | frame | 2 |
| 157 | `anello gomito` | `elbow ring` | rarm e larm | frame | 2 |
| 158 | `palmo` | `palm` | rarm e larm | frame | 2 |
| 159 | `dito 0 alto` | `finger 0 upper` | rarm e larm | frame | 2 |
| 160 | `dito 0 basso` | `finger 0 lower` | rarm e larm | frame | 2 |
| 161 | `dito 1 alto` | `finger 1 upper` | rarm e larm | frame | 2 |
| 162 | `dito 1 basso` | `finger 1 lower` | rarm e larm | frame | 2 |
| 163 | `dito 2 alto` | `finger 2 upper` | rarm e larm | frame | 2 |
| 164 | `dito 2 basso` | `finger 2 lower` | rarm e larm | frame | 2 |
| 165 | `dito 3 alto` | `finger 3 upper` | rarm e larm | frame | 2 |
| 166 | `dito 3 basso` | `finger 3 lower` | rarm e larm | frame | 2 |
| 167 | `pollice` | `thumb` | rarm e larm | frame | 2 |
| 168 | `punta pollice` | `thumb tip` | rarm e larm | frame | 2 |
| 169 | `cilindro spalla` | `shoulder cylinder` | rarm e larm | frame | 2 |
| 170 | `stelo spalla` | `shoulder rod` | rarm e larm | frame | 2 |
| 171 | `presa pistone spalla` | `shoulder piston socket` | rarm e larm | frame | 2 |
| 172 | `supporto presa spalla` | `shoulder piston support` | rarm e larm | frame | 2 |
| 173 | `disco esterno alto` | `upper outer disc` | rarm e larm | frame | 2 |
| 174 | `staffa esterna` | `outer bracket` | rarm e larm | frame | 2 |
| 175 | `cilindro esterno` | `outer cylinder` | rarm e larm | frame | 2 |
| 176 | `stelo esterno` | `outer rod` | rarm e larm | frame | 2 |
| 177 | `cupola 20.25 M` | `shoulder dome 20.25 M` | rarm e larm | p1 | 2 |
| 178 | `cupola 20.25 F1` | `shoulder dome 20.25 F1` | rarm e larm | p1 | 2 |
| 179 | `cupola 20.25 F2` | `shoulder dome 20.25 F2` | rarm e larm | p1 | 2 |
| 180 | `cupola 20.25 B1` | `shoulder dome 20.25 B1` | rarm e larm | p1 | 2 |
| 181 | `cupola 20.25 B2` | `shoulder dome 20.25 B2` | rarm e larm | p1 | 2 |
| 182 | `cupola 22.5 M` | `shoulder dome 22.5 M` | rarm e larm | p1 | 2 |
| 183 | `cupola 22.5 F1` | `shoulder dome 22.5 F1` | rarm e larm | p1 | 2 |
| 184 | `cupola 22.5 F2` | `shoulder dome 22.5 F2` | rarm e larm | p1 | 2 |
| 185 | `cupola 22.5 B1` | `shoulder dome 22.5 B1` | rarm e larm | p1 | 2 |
| 186 | `cupola 22.5 B2` | `shoulder dome 22.5 B2` | rarm e larm | p1 | 2 |
| 187 | `cupola 23.0 M` | `shoulder dome 23.0 M` | rarm e larm | p1 | 2 |
| 188 | `cupola 23.0 F1` | `shoulder dome 23.0 F1` | rarm e larm | p1 | 2 |
| 189 | `cupola 23.0 F2` | `shoulder dome 23.0 F2` | rarm e larm | p1 | 2 |
| 190 | `cupola 23.0 B1` | `shoulder dome 23.0 B1` | rarm e larm | p1 | 2 |
| 191 | `cupola 23.0 B2` | `shoulder dome 23.0 B2` | rarm e larm | p1 | 2 |
| 192 | `anello braccio 1 M` | `arm ring 1 M` | rarm e larm | p2 | 2 |
| 193 | `anello braccio 1 F1` | `arm ring 1 F1` | rarm e larm | p2 | 2 |
| 194 | `anello braccio 1 F2` | `arm ring 1 F2` | rarm e larm | p2 | 2 |
| 195 | `anello braccio 1 B1` | `arm ring 1 B1` | rarm e larm | p2 | 2 |
| 196 | `anello braccio 1 B2` | `arm ring 1 B2` | rarm e larm | p2 | 2 |
| 197 | `anello braccio 2 M` | `arm ring 2 M` | rarm e larm | p1 | 2 |
| 198 | `anello braccio 2 F1` | `arm ring 2 F1` | rarm e larm | p1 | 2 |
| 199 | `anello braccio 2 F2` | `arm ring 2 F2` | rarm e larm | p1 | 2 |
| 200 | `anello braccio 2 B1` | `arm ring 2 B1` | rarm e larm | p1 | 2 |
| 201 | `anello braccio 2 B2` | `arm ring 2 B2` | rarm e larm | p1 | 2 |
| 202 | `avambraccio` | `forearm` | rarm e larm | p1 | 2 |
| 203 | `avambraccio B` | `forearm B` | rarm e larm | p1 | 2 |
| 204 | `cassetta` | `forearm box` | rarm e larm | p2 | 2 |
| 205 | `canna` | `muzzle` | rarm e larm | n | 2 |
| 206 | `lente` | `lens` | rarm e larm | n | 2 |
| 207 | `paranocche` | `knuckle guard` | rarm e larm | p2 | 2 |
| 208 | `perno anca` | `hip pin` | rleg e lleg | frame | 2 |
| 209 | `anello anca` | `hip ring` | rleg e lleg | frame | 2 |
| 210 | `disco anca K1` | `hip disc K1` | rleg e lleg | frame | 2 |
| 211 | `disco anca K2` | `hip disc K2` | rleg e lleg | frame | 2 |
| 212 | `montante coscia int` | `inner thigh post` | rleg e lleg | frame | 2 |
| 213 | `montante coscia est` | `outer thigh post` | rleg e lleg | frame | 2 |
| 214 | `anca` | `hip` | rleg e lleg | frame | 2 |
| 215 | `nucleo coscia` | `thigh core` | rleg e lleg | frame | 2 |
| 216 | `cilindro coscia` | `thigh cylinder` | rleg e lleg | frame | 2 |
| 217 | `stelo coscia` | `thigh rod` | rleg e lleg | frame | 2 |
| 218 | `cerniera ginocchio` | `knee hinge` | rleg e lleg | frame | 2 |
| 219 | `cerniera ginocchio fasce` | `knee hinge bands` | rleg e lleg | frame | 2 |
| 220 | `anello ginocchio` | `knee ring` | rleg e lleg | frame | 2 |
| 221 | `ruota ginocchio K1` | `knee wheel K1` | rleg e lleg | frame | 2 |
| 222 | `ruota ginocchio K2` | `knee wheel K2` | rleg e lleg | frame | 2 |
| 223 | `tappo ginocchio` | `knee plug` | rleg e lleg | frame | 2 |
| 224 | `attacco basso coscia` | `lower thigh mount` | rleg e lleg | frame | 2 |
| 225 | `montante stinco int` | `inner shin post` | rleg e lleg | frame | 2 |
| 226 | `montante stinco est` | `outer shin post` | rleg e lleg | frame | 2 |
| 227 | `stinco telaio` | `frame shin` | rleg e lleg | frame | 2 |
| 228 | `nucleo stinco` | `shin core` | rleg e lleg | frame | 2 |
| 229 | `nucleo stinco croce` | `shin core cross` | rleg e lleg | frame | 2 |
| 230 | `cilindro stinco` | `shin cylinder` | rleg e lleg | frame | 2 |
| 231 | `stelo stinco` | `shin rod` | rleg e lleg | frame | 2 |
| 232 | `attacco alto stinco` | `upper shin mount` | rleg e lleg | frame | 2 |
| 233 | `snodo caviglia K1` | `ankle joint K1` | rleg e lleg | frame | 2 |
| 234 | `snodo caviglia K2` | `ankle joint K2` | rleg e lleg | frame | 2 |
| 235 | `attacco snodo caviglia` | `ankle joint mount` | rleg e lleg | frame | 2 |
| 236 | `caviglia` | `ankle` | rleg e lleg | frame | 2 |
| 237 | `tirante tallone` | `heel tie` | rleg e lleg | frame | 2 |
| 238 | `montante tallone int` | `inner heel post` | rleg e lleg | frame | 2 |
| 239 | `montante tallone est` | `outer heel post` | rleg e lleg | frame | 2 |
| 240 | `staffa triangolo` | `ankle triangle bracket` | rleg e lleg | frame | 2 |
| 241 | `suola` | `sole` | rleg e lleg | frame | 2 |
| 242 | `perno suola` | `sole pin` | rleg e lleg | frame | 2 |
| 243 | `appoggio punta` | `toe support` | rleg e lleg | frame | 2 |
| 244 | `appoggio tallone` | `heel support` | rleg e lleg | frame | 2 |
| 245 | `coscia 14.5 M` | `thigh 14.5 M` | rleg e lleg | p1 | 2 |
| 246 | `coscia 14.5 F1` | `thigh 14.5 F1` | rleg e lleg | p1 | 2 |
| 247 | `coscia 14.5 F2` | `thigh 14.5 F2` | rleg e lleg | p1 | 2 |
| 248 | `coscia 14.5 B1` | `thigh 14.5 B1` | rleg e lleg | p1 | 2 |
| 249 | `coscia 14.5 B2` | `thigh 14.5 B2` | rleg e lleg | p1 | 2 |
| 250 | `coscia 11.0 M` | `thigh 11.0 M` | rleg e lleg | p1 | 2 |
| 251 | `coscia 11.0 F1` | `thigh 11.0 F1` | rleg e lleg | p1 | 2 |
| 252 | `coscia 11.0 F2` | `thigh 11.0 F2` | rleg e lleg | p1 | 2 |
| 253 | `coscia 11.0 B1` | `thigh 11.0 B1` | rleg e lleg | p1 | 2 |
| 254 | `coscia 11.0 B2` | `thigh 11.0 B2` | rleg e lleg | p1 | 2 |
| 255 | `coscia 10.25 M` | `thigh 10.25 M` | rleg e lleg | p1 | 2 |
| 256 | `coscia 10.25 F1` | `thigh 10.25 F1` | rleg e lleg | p1 | 2 |
| 257 | `coscia 10.25 F2` | `thigh 10.25 F2` | rleg e lleg | p1 | 2 |
| 258 | `coscia 10.25 B1` | `thigh 10.25 B1` | rleg e lleg | p1 | 2 |
| 259 | `coscia 10.25 B2` | `thigh 10.25 B2` | rleg e lleg | p1 | 2 |
| 260 | `stinco alto M` | `upper shin M` | rleg e lleg | p1 | 2 |
| 261 | `stinco alto F1` | `upper shin F1` | rleg e lleg | p1 | 2 |
| 262 | `stinco alto F2` | `upper shin F2` | rleg e lleg | p1 | 2 |
| 263 | `stinco alto B1` | `upper shin B1` | rleg e lleg | p1 | 2 |
| 264 | `stinco alto B2` | `upper shin B2` | rleg e lleg | p1 | 2 |
| 265 | `ala stinco int` | `inner shin wing` | rleg e lleg | p1 | 2 |
| 266 | `ala stinco est` | `outer shin wing` | rleg e lleg | p1 | 2 |
| 267 | `stinco alto dietro` | `upper shin back` | rleg e lleg | p1 | 2 |
| 268 | `stinco M` | `shin M` | rleg e lleg | p1 | 2 |
| 269 | `stinco F1` | `shin F1` | rleg e lleg | p1 | 2 |
| 270 | `stinco F2` | `shin F2` | rleg e lleg | p1 | 2 |
| 271 | `stinco B1` | `shin B1` | rleg e lleg | p1 | 2 |
| 272 | `stinco B2` | `shin B2` | rleg e lleg | p1 | 2 |
| 273 | `stinco labbro` | `shin lip` | rleg e lleg | p1 | 2 |
| 274 | `ginocchiera` | `knee pad` | rleg e lleg | p2 | 2 |
| 275 | `costola ginocchiera 1` | `knee pad rib 1` | rleg e lleg | p2 | 2 |
| 276 | `costola ginocchiera 2` | `knee pad rib 2` | rleg e lleg | p2 | 2 |
| 277 | `costola ginocchiera 3` | `knee pad rib 3` | rleg e lleg | p2 | 2 |
| 278 | `griglia stinco` | `shin grille` | rleg e lleg | p2 | 2 |
| 279 | `sperone` | `knee spur` | rleg e lleg | p2 | 2 |
| 280 | `aletta stinco` | `shin fin` | rleg e lleg | p1 | 2 |
| 281 | `polpaccio` | `calf` | rleg e lleg | p1 | 2 |
| 282 | `triangolo caviglia 1` | `ankle triangle 1` | rleg e lleg | p2 | 2 |
| 283 | `triangolo caviglia 2` | `ankle triangle 2` | rleg e lleg | p2 | 2 |
| 284 | `piastra piede` | `foot plate` | rleg e lleg | p1 | 2 |
| 285 | `punta int` | `inner toe` | rleg e lleg | p2 | 2 |
| 286 | `punta int riempimento` | `inner toe filler` | rleg e lleg | p2 | 2 |
| 287 | `punta int pendenza` | `inner toe slope` | rleg e lleg | p2 | 2 |
| 288 | `tallone int` | `inner heel` | rleg e lleg | p2 | 2 |
| 289 | `tallone int riempimento` | `inner heel filler` | rleg e lleg | p2 | 2 |
| 290 | `tallone int pendenza` | `inner heel slope` | rleg e lleg | p2 | 2 |
| 291 | `punta est` | `outer toe` | rleg e lleg | p2 | 2 |
| 292 | `punta est riempimento` | `outer toe filler` | rleg e lleg | p2 | 2 |
| 293 | `punta est pendenza` | `outer toe slope` | rleg e lleg | p2 | 2 |
| 294 | `tallone est` | `outer heel` | rleg e lleg | p2 | 2 |
| 295 | `tallone est riempimento` | `outer heel filler` | rleg e lleg | p2 | 2 |
| 296 | `tallone est pendenza` | `outer heel slope` | rleg e lleg | p2 | 2 |
| 297 | `pieceTorso_decal` | `pieceTorso_decal` | body | decal | 1 |
| 298 | `pieceLeftArm_decal` | `pieceLeftArm_decal` | larm | decal | 1 |

| Prima | Dopo | Facce |
|---|---|---|
| `solco` | `groove` | 20 |
| `solchi_h` | `two_grooves` | 1 |
| `costole_polpaccio` | `four_grooves` | 2 |
| `nervature` | `ribs` | 14 |
| `cost_v` | `fine_ribs` | 44 |
| `diag` | `diagonal` | 2 |
| `sorriso` | `two_arcs` | 1 |
| `pannello` | `panel` | 59 |
| `pannelli_schiena` | `back_panels` | 1 |
| `pannelli_lato` | `side_panels` | 2 |
| `pettorale` | `chest` | 4 |
| `coscia` | `thigh` | 6 |
| `ginocchiera` | `knee` | 2 |
| `schiniere` | `shin` | 2 |
| `polpaccio` | `calf` | 2 |
| `piastra_telaio` | `frame_plate` | 83 |
| `fori` | `hole_grid` | 10 |
| `ugello` | `nozzle` | 2 |
| `feritoie` | `slots` | 2 |
| `lamelle` | `louver` | 2 |
| `fessura` | `slit` | 38 |
| `guida` | `rail` | 2 |
| `bullone` | `center_bolt` | 24 |
| `bulloni_v` | `bolt_column` | 4 |
| `rivetti` | `rivets_on_top` | 1 |
| `rivetti_fila` | `rivet_row` | 18 |
| `disco` | `disc` | 24 |
| `anelli` | `two_rings` | 5 |
| `lente` | `lens` | 2 |
| `mozzo_ottone` | `brass_hub` | 2 |
| `turbina` | `fan` | 2 |
| `oblo` | `portholes` | 1 |
| `scuro` | `shift_tone` | 146 |
| `bombatura` | `bulge` | 2 |
| `cresta` | `crest` | 1 |
| `fasce` | `bands` | 16 |
| `nocche` | `knuckles` | 4 |
| `falange` | `finger_joint` | 16 |
| `spia` | `lamp` | 9 |
| `sensore` | `sensor` | 1 |

L'argomento `anello` di `disco` è `ring` di `disc`.
