# Le sequenze del client, gli scatti di riferimento e le checklist (ricognizione per la 4p-3, 24/12)

**Che cosa c'è qui.** Ogni costante delle sequenze che disegnano il pesante e che cosa ne fa la grafica vera; che cosa deve contenere `m4p3_shots.sh`, scena per scena, con comandi, controlli e prove negative; quali scatti di riferimento si rifanno; che cosa deve chiedere la checklist nuova e quali note vogliono le vecchie; i riporti di §11 e §13 del design; quanto durano le corse finali e che cosa si può saltare.

**Come si leggono i fatti.** [letto `file:riga`], [bytecode], [misurato], [calcolato], [dedotto]. Codice e strumenti al commit `e0ea0cb`; i percorsi senza cartella sono in `tools/client/`. "Vero" vuol dire geometria e atlante del pacchetto con la cella accesa; "D" è `docs/superpowers/specs/2026-12-11-exoframe-pesante-design.md`. Finestra 960x540, scala 2, campo visivo 70.

**I numeri [calcolato] vengono da un rasterizzatore che ridà gli scatti veri**, sulle quattro varianti [misurato: `identita.py`, `oggi_identita.py`, `luci_identiche.py`]:

- il segnaposto (`piazzato-pesante`): 25 822 pixel di sagoma sulle due 1.21.1 e 25 818 sulle due 1.20.1, **0 diversi** con l'ordine di disegno di GeckoLib; lo strumento del repository, dove a pari distanza vince la prima faccia del file, ne dà 11, in una riga sola dove due scatole del segnaposto stanno sullo stesso piano;
- il telaio di oggi, che è dipinto (`piazzato-oggi`): 12 762 pixel, **0 diversi**, e con la luce di giorno vera, 251/255, anche i colori sono tutti uguali (§2.6);
- la cella del segnaposto accesa e spenta, di giorno e al buio: gli stessi 600 pixel, uno a uno.

Nessun client è stato avviato per questo rapporto.

## 0. In breve

- **Solo due sequenze disegnano il pesante**: `m4p1_shots.sh` e `m4p2_shots.sh`. Delle altre dieci nessuna [misurato: `grep -il heavy` su `*_shots.sh`].
- **Cambiano 10 costanti su 30 in `m4p1`** e 5 su 18 in `m4p2`; le altre misurano il braccio del gioco, l'icona, la schermata, la portata o la telecamera di oggi. I valori attesi stanno al §1.
- **`cella` di `m4p1` fallisce anche con le luci giuste.** Di giorno la misura `luci` conta come rossi 78 pixel degli anelli color rame degli avambracci. Va misurata, di giorno, dentro `CELL_RECT`.
- **Un confronto al pixel con un riferimento calcolato si può fare e conviene**: circa 150 righe di Python con numpy (già richiesto dalla grafica), 1-7 s per vista, 0 pixel diversi sul segnaposto e sul telaio di oggi. Vede forme, UV, colori, stati, facce nascoste e luci; le regioni marcate vogliono un pacchetto di risorse in più e vedono solo le sagome dei cubi ruotati.
- **La scena di `m4p3`**: quattro pesanti in fila (nudo acceso, armato acceso, stato 3 spento, nudo spento), guardati da un pilastro alto 3 blocchi davanti e dietro, di giorno e al buio, più gli occhi da vicino. Otto scatti, cinque controlli, 180-200 s per variante. **Nessuna costante da rimisurare**: i valori attesi escono dai file della grafica.
- **Pilota, torso, braccio, mancino, mappa e cella restano in `m4p1` e `m4p2`**, che li provano già: D:501 li mette in `m4p3`, ma sarebbero doppioni.
- **La telecamera a 6 blocchi deve entrare prima delle misure**: sposta `WORN_RECT`, `WORN_RATIO_*`, `WINDOW_RECT`, `PILOT_MIN` e 12 scatti di riferimento, che la grafica rifà comunque.
- **Da terra gli occhi rossi non si vedono** (0-6 pixel fino a 12 blocchi); all'altezza della visiera sì (184 pixel a 4 blocchi). Le spie si vedono solo sul telaio nudo.
- **Le facce sullo stesso piano sono finite**: 0 coppie esposte nella geometria vera, contro 58 nel segnaposto. Diventa un test automatico, e sul PC basta un'occhiata.
- **Corse finali**: tredici sequenze su quattro varianti sono circa 4 ore; le tre del pesante su quattro varianti circa un'ora. Se cambiano solo i file della grafica e la telecamera, le altre dieci non provano nulla di nuovo, ma saltarle vuole un ruling (D:135). Al loro posto, senza un secondo di client in più, il telaio di oggi confrontato al pixel con il riferimento in `m4p1` (§6.2).
- **Nessun esito delle checklist PC è mai arrivato dalla M1** (`docs/memoria/LEGGIMI.md`, "Aspettano il proprietario"), quindi manca ogni numero di partenza per i fotogrammi al secondo: la checklist nuova deve misurare anche il telaio di oggi.

## 1. Le costanti

### 1.1 `m4p1_shots.sh` (25 scatti, 16 controlli)

"Cambia" dice se la grafica vera sposta il valore. Dove la telecamera conta ci sono due valori: a 4 blocchi (oggi) e a 6 (la proposta di `camera.md`).

| Riga | Costante, oggi | Che cosa misura | Cambia | Atteso con la grafica vera [calcolato] | Scatto |
|---|---|---|---|---|---|
| 352 | `SIL_RECT` 154x226+403+120 | sagoma del pesante piazzato, da 9 blocchi | **sì** | **152x224+404+123**, 20 458 pixel (nudo 138x211+411+132, 15 384) | `piazzato-pesante`, `vuoto` |
| 361 | `WORN_RECT` 288x308+336+215 | contano solo la riga in cima e quella in fondo del magenta, da dietro | **sì** | a 4: 276x306+342+217, righe 217 e 522; **a 6: 194x226+383+234, righe 234 e 459** | `indossato-pesante` |
| 364 | `CELL_RECT` 66x28+447+221 | dove sta la cella accesa, con 8 pixel di margine | **sì** | cella 50x20+455+229, quindi **66x36+447+221** | `cella-buio` |
| 368 | `CELL_MIN` 300 | metà dei pixel accesi | sì, poco | **290** (586 pixel) | `cella-buio` |
| 373-374 | `SIL_RATIO_MIN` 154, `_MAX` 168 | altezza del pesante su quella di oggi | no | 224/141 = 1,59 | `piazzato-*` |
| 375-376 | `WORN_RATIO_MIN` 126, `_MAX` 145 | lo stesso, indossati | solo con la telecamera | a 4: 306/231 = 1,32, vale; **a 6: 0,98, quindi 93 e 107** | `indossato-*` |
| 379 | `WORN_BOTTOM_MAX` 537 | i piedi dentro lo scatto | no | 522 a 4, 459 a 6: vero, non stringe più | `indossato-pesante` |
| 381 | `SIL_BOTTOM_TOL` 4 | stessi piedi per i due telai | no | righe 346 e 344 | `piazzato-*` |
| 388 | `WINDOW_RECT` 99x129+430+310 | il pilota alla finestra, con 4 pixel di margine | **sì** | a 4: 100x113+430+326 (pilota 92x105+434+330); **a 6: 66x73+447+304** (pilota 58x65+451+308) | `finestra`, `finestra-invisibile` |
| 391 | `PILOT_MIN` 4430 | metà dei pixel del pilota | **sì** | a 4: circa 6230 pixel, 3080 (spike 3: 6166); **a 6: circa 2450, 1220** | gli stessi |
| derivata | `TORSO_RECT` 99x439+430+0 | le colonne di `WINDOW_RECT`, dalla riga 0 | con la prima | a 6: 66x377+447+0; le braccia della tuta lasciano libere le colonne 435-524 | `torso*` |
| 396 | `TORSO_MAX` 8 | il pilota nascosto dal torso | no | 0 | `torso`, `torso-invisibile` |
| 401 | `CONTROL_MIN` 9030 | il braccio **del gioco** (18 075) | no | | `base-prima`, `base-senza` |
| 403-404 | `COVER_MIN` 300, `COVER_MAX` 1400 | copertura del braccio, fra 3 e 14 % | no | 4,61 % (nudo 3,96) | `braccio-*` |
| 410 | `SAME_FACTOR` 20 | quanti pixel del braccio del gioco restano uguali | forse | il guasto si vedrà meglio di oggi (976 pixel contro 903 ammessi): il braccio vero copre meno; nudo erano 7003 | `braccio-pesante`, `base-*` |
| 414 | `MAP_MIN_HALF` 5770 | metà del magenta del braccio meno visibile con la mappa | **sì** | circa 8700 pixel a sinistra e 10 300 a destra, quindi circa **4300**; il valore di oggi non cade [calcolato: `fatti-b/s/mappa2.py`] | `mappa` |
| 420 | `ARM_RECT` 249x170+670+370 | il braccio in prima persona | **sì** | **231x170+670+370**, già misurato dallo spike 4 (D §10.4) | `braccio-pesante`, `tuta-senza` |
| 423-425 | `MIRROR_MIN_PCT` 80, `_MAX_PCT` 120, `MIRROR_TOL` 12 | il mancino è lo specchio | no | 231x170+59+370 | `mancino/*` |
| 427 | `ROW_TOL` 2 | tolleranza dei riquadri | no | | |
| 433-436 | `EDGE_START`, `EDGE_MIN` 23.59, `EDGE_MAX` 23.61, `EDGE_Y` | il client contro i tappeti | no | posizioni, non pixel | log della C |
| 439 | `VIEWS` 1.0000 0.9250 1.0000 | il fattore del campo visivo | no | | log della C |
| 441 | `FIRST_WAIT` 12 | attesa dopo il primo passo | no | | |
| 635 | `AIM_TARGETS`, 14 mire | la portata | no | | log della C |

- **Entra anche una costante nuova con la telecamera**: le distanze attese `6.0000 4.0000` del controllo `telecamera` (`camera.md` §5.3); i controlli passano da 16 a 17.
- **Che cosa fallirà appena entrano i tre file**, a 4 blocchi: `sagoma` (cima 3 righe più in basso, `ROW_TOL` è 2), `cella` (giorno contro buio, §1.3), `criteri` e `mancino` (`ARM_RECT`: 18 pixel di larghezza, 2 e 12 ammessi). `indossato` passa sul filo (217 contro 215). Con la telecamera a 6 cadono anche `indossato` e `finestra`. Un KO diverso da questi è un difetto da capire [calcolato].
- **`indossato` a 6 blocchi rifiuta ancora i suoi guasti** con la geometria vera: testa senza il limite dei 20 gradi, cima a 238 invece di 234; scala 2,75, cima a 256 e rapporto 0,87; distanza 5,75, righe 233 e 465; distanza 6,25, righe 236 e 454 [calcolato: `testa6.py`]. Sono i numeri dell'ultima colonna di `camera.md` §5.4.
- **Le prove negative delle costanti nuove non costano client.** Gli scatti della 4p-2 già salvati, con le costanti nuove e `M4P1_SOLO_CONTROLLI=1`, devono cadere in `sagoma` (cima a 120 contro 123), `indossato` (215 contro 234), `criteri` (18 pixel più largo, 2 ammessi) e `mancino` (18 contro 12) [calcolato]. `finestra` e `cella` passerebbero, perché guardano solo dentro un riquadro: la loro prova resta il guasto vero, la finestra chiusa dal torso e il telaio senza cella, come nella 4p-1 e nella 4p-2.

### 1.2 `m4p2_shots.sh` (13 scatti, 6 controlli)

| Riga | Costante, oggi | Che cosa misura | Cambia | Atteso [calcolato] | Scatto |
|---|---|---|---|---|---|
| 160, 163, 164 | `SLOT1_RECT`, `ICON_MIN` 450, `ICON_DIFF_MIN` 380 | l'icona dell'oggetto, che resta un segnaposto | no | | `icona-*` |
| 168 | `HEAVY_RECT` 400x400+280+100 | l'area in cui acceso e spento si confrontano | no | | `acceso-*`, `spento-*` |
| 169-170 | `CELL_RECT`, `CELL_MIN` | come in `m4p1` | **sì** | 66x36+447+221 e 290 | `acceso-*` |
| 173-179 | `SCREEN_RECT`, `CLIP_RECT`, `PANELS_RECT`, `INSIDE_RECT`, `STRIPS` | la disposizione della schermata | no | | `anteprima-*` |
| 182 | `PREVIEW_MIN` 3410 | metà dell'angolo che mostra meno | **sì** | **3980** (7972 a 90 gradi; 14 130 a 0, 15 903 a 21, 13 120 a 180) | `anteprima-90` |
| 187 | `ROT_MIN` 4970 | metà della coppia di angoli che cambia meno | **sì** | **6050** (12 110 fra 0 e 180) | `anteprima-0`, `-180` |
| 190 | `PREVIEW_RECT` 146x216+615+77 | il riquadro a 0 gradi | di una riga | 146x217+615+77 | `anteprima-0` |
| 193, 195, 197, 199 | `SEL_MIN` 480, `ROW_TOL`, `GUI_TEXTURE`, `FIRST_WAIT` | scelta, tolleranza, schermata, attesa | no | | |

I valori vecchi di `PREVIEW_MIN`, `ROT_MIN` e `PREVIEW_RECT` reggono anche con la grafica vera: si riscrivono perché restino la metà del misurato, non perché falliscano. Lo stesso vale per `luci-giorno` e `luci-buio`: la cella vera finisce alla riga 248, l'ultima di `CELL_RECT` di oggi.

### 1.3 La cella: un controllo da correggere

- **`cella` (`m4p1_shots.sh:728-742`)** misura `luci` su tutto lo scatto al buio e di giorno, e vuole lo scarto entro un ventesimo. Con la grafica vera, di giorno, conta anche 78 pixel fuori dalla cella, in 234x58+363+249: gli anelli color rame dei due avambracci, visti da sotto. Quindi 664 contro 586: 78 di scarto, 33 ammessi. **Rimedio**: di giorno `take_measure luci "$out/cella-giorno.png" "$CELL_RECT"`, come già fa `luci-giorno` in `m4p2`; al buio resta su tutto lo scatto, così prova anche che non si accende altro. I pixel di rame sono 78 con la luce di giorno misurata, 251/255, e stanno sul filo: un livello di arrotondamento li porterebbe a 14 o a 98 [calcolato: `fatti-b/s/rame2.py`]. Con 78 il controllo cade, con 14 passerebbe: una ragione in più per misurare nel riquadro.
- **La cella vera ha 586 pixel in 50x20.** Il gioco disegna la tuta 0,0028 blocchi più in alto (i piedi a 1,501 e non a 1,5, `client/SuitDraw.java:27`, per la scala). Con quello scarto il segnaposto torna al pixel (0 diversi); senza, il riferimento ha una riga in più (110 pixel) [misurato: `scarto.py`], e la cella verrebbe 616 in 50x21. I due riquadri stanno comunque nel `CELL_RECT` proposto.

### 1.4 Testi da cambiare insieme ai numeri

- `m4p1_shots.sh`: righe 6-7 (il segnaposto), 189 (`HeavyPlaceholderGeometryTest`, che sparisce), 265-270 (il pesante "grigio e intero"), 345-351, 356-363, 383-392, 407-409 e 415-419 (misure e ragioni del segnaposto); con la telecamera anche 47-50.
- `README.md` dei client: la tabella di `m4p1` (246-253) e di `m4p2` (266-273), i due paragrafi "OK non dice che il pesante si veda bene" (il busto pieno, la visiera che nessuna misura vede), i tempi (350), "Cosa non copre" (352-362).
- `measure_lib.sh:3` e la frase del README che elenca le sequenze che lo caricano: aggiungere `m4p3_shots.sh`. Lo stesso in `tools/README.md` e in `README.md:41` della radice.

## 2. `m4p3_shots.sh`

### 2.1 Riferimento calcolato, regioni marcate o sagome (D §10.1)

| | Riferimento calcolato | Regioni marcate | Sola sagoma |
|---|---|---|---|
| Che cosa serve | uno script che legge geometria, atlante e maschera del repository e disegna la scena; il confronto con lo scatto | atlante e maschera con le facce ruotate in magenta, in un pacchetto di risorse rifatto a ogni cambio, un ricaricamento o un'esecuzione in più, e comunque un calcolo di dove deve stare il magenta | una sottrazione |
| Che cosa vede | forme, posto, UV, colori dei pezzi, stati, ordine di profondità, luci accese e spente | dove stanno le facce dei cubi ruotati | il contorno |
| Cubi ruotati su 44 che, girati da soli con l'angolo sbagliato, si vedono (almeno 10 pixel, stato 0) | da S 31, con il retro 38, con due viste di tre quarti 40, in dieci viste 40; **nella fila del §2.2, con tolleranza e soglia, 39**: tutti i 20 del telaio | da S 14, con il retro 19, in dieci viste 33 | 17, 28, 34 |
| Costo nel client | nessuno in più | 10-90 s | nessuno |

[calcolato: `potere.py`, `potere_fila.py`] **Consiglio: il riferimento calcolato.** Dà più garanzie e costa meno. I quattro cubi che nessuna vista vede sono le piastrine dell'elmo `p2` (0,707 x 0,75 x 0,0625 pixel del modello): il loro angolo lo tengono solo il confronto cubo per cubo del generatore e il JUnit con i vertici scritti (`codice.md` §2.4, punto 3). Al client basta provare che il gioco applica la stessa convenzione a tutti.

**Perché ci si può fidare.** Il telaio di oggi, dipinto come la grafica vera, torna al pixel sulle quattro varianti. Resta la rotazione dei cubi, che né lui né il segnaposto hanno:

- la geometria del riferimento è uguale a quella del visore del repository (`tools/art/preview/geo.js`), faccia per faccia: 7365 facce vere, 696 di cubi ruotati, scarto massimo 3,6 · 10⁻¹⁵ pixel del modello, UV e normali uguali [misurato: `dump.mjs`, `confronta_geojs.py`];
- lo spike 1 ha già visto quel visore uguale al gioco sulla grafica vera, con 0 pixel solo nel gioco e al più 6 solo nel riferimento (D:578).

**Tolleranza.** Un pixel è sbagliato solo se nessuno dei nove pixel vicini del riferimento ha il suo colore entro il 4 % (la soglia di `arm_measure.sh`), e al contrario. Serve per gli arrotondamenti ai bordi inclinati. Sulla fila intera, davanti e dietro: 6 e 5 pixel con i vertici portati a 1/256 di pixel, come fa un rasterizzatore a virgola fissa (41 e 33 senza tolleranza); 0 e 1 con la camera spostata di 0,00001 blocchi; 43 e 13 di 0,0001 [calcolato: `rumore_fila.py`]. **Soglia: 20 pixel**, da rileggere alla prima corsa: il guasto più piccolo del §2.4 ne dà 62, un cubo del telaio girato da solo almeno 40.

### 2.2 La scena

Tutti i pesanti in z 30,5, rivolti a nord, di Rottame:

| | X | Che cosa | Come |
|---|---|---|---|
| A | −5,5 | telaio nudo, luci accese | `debug wear heavy bare`, poi V (il comando `wear` mette sempre una cella carica) |
| B | −1,5 | armato, stato 0, accese | `debug place heavy scrap` |
| C | 2,5 | armato, stato 3, spente | `debug wear heavy scrap 3`, `debug energy 0`, poi V |
| D | 6,5 | telaio nudo, spente | `debug place heavy bare` (senza cella) |

[letto `command/ExoframeCommand.java`: `place … bare` non ha cella, `place … scrap` e `wear …` l'hanno carica, `energy` vale solo sul telaio addosso]

Chi guarda sta su un pilastro di pietra alto 3, occhi a 4,62, cioè alla visiera (4,44-4,57), a 8 blocchi: davanti `tp 0.5 -57 22.5 0 10`, dietro `tp 0.5 -57 38.5 180 10`. Davanti la fila sta in 744x247+108+186 (99 980 pixel), dietro in 790x240+85+187 (96 592). **Otto blocchi e beccheggio 10 non sono a caso**: da 7, da 9 o da terra gli anelli color rame danno 22-50 pixel di `luci` falsi di giorno; da qui nessuno, nemmeno con un livello di arrotondamento in più o in meno [calcolato: `fila4.py`, `rame_esatto.py`].

Pixel accesi attesi:

| | A | B | C | D |
|---|---|---|---|---|
| davanti | 51 in 97x156+717+207 (sensore, petto, gambe) | 31 in 26x7+570+204 (gli occhi) | 0 | 0 |
| dietro (la cella) | 89 in 33x13+159+268 | 141 in 31x11+363+270 | 0 | 0 |

Gli occhi da vicino: pilastro in z 26, `tp -1.5 -57 26.5 0 0`, a 4 blocchi da B: 184 pixel in 56x14+452+275 (con 3 blocchi, 346 in 78x19+441+277). Nella stessa inquadratura, a destra, le spie di A.

### 2.3 I passi e il tempo

`EXO_SHOT_PLAIN_VIEW=true` (senza, le ombre sotto i piedi cambiano lo sfondo), `EXO_SHOT_MAIN_HAND=right`, `EXO_SHOT_SPAWN_ANIMALS=false`, `EXO_SHOT_AIM_LOG=false`, come `m4p2`. `$u` è il giocatore.

```bash
W="execute as $u run exoframe debug wear heavy"; P="execute as $u run exoframe debug place heavy"
F1="@tieni F1 0.2"; ESCI=("@attendi 2" "@tieni v 2" "@attendi 1")
FRONTE="tp $u 0.5 -57 22.5 0 10"; RETRO="tp $u 0.5 -57 38.5 180 10"
steps=(
    "@attendi 12" "$F1"
    "fill 0 -60 22 0 -58 22 minecraft:stone" "fill 0 -60 38 0 -58 38 minecraft:stone"
    "$FRONTE" "@attendi 3" "@scatto vuota-fronte" "$RETRO" "@attendi 3" "@scatto vuota-retro"
    "tp $u -5.5 -60 30.5 180 0" "$W bare" "${ESCI[@]}"
    "tp $u -1.5 -60 30.5 180 0" "$P scrap"
    "tp $u 2.5 -60 30.5 180 0" "$W scrap 3" "execute as $u run exoframe debug energy 0" "${ESCI[@]}"
    "tp $u 6.5 -60 30.5 180 0" "$P bare"
    # quattro volte, una per X: execute if entity @e[type=redstone_exoframes:heavy_exoframe,x=<X>,y=-60,z=30.5,distance=..0.2]
    "$FRONTE" "@attendi 3" "@scatto fila-fronte" "$RETRO" "@attendi 3" "@scatto fila-retro"
    "fill -2 -60 26 -2 -58 26 minecraft:stone" "tp $u -1.5 -57 26.5 0 0" "@attendi 3" "@scatto occhi-giorno"
    "$F1" "fill -9 -61 20 10 -54 40 minecraft:stone outline" "@attendi 8" "@scatto occhi-buio"
    "$FRONTE" "fill -2 -60 26 -2 -58 26 minecraft:air" "@attendi 3" "@scatto buio-fronte"
    "$RETRO" "@attendi 3" "@scatto buio-retro"
    "tp $u 0.5 -60 -5.5 0 15" "fill -9 -60 20 10 -54 40 minecraft:air" "@attendi 4"
)
```

- **`outline` e non `hollow`**: `hollow` svuota l'interno e toglie i pilastri [bytecode: i cinque modi di `FillCommand` ci sono in tutte e due le versioni].
- Il pilastro degli occhi coprirebbe B dalla vista davanti: si mette dopo `fila-fronte` e si toglie prima di `buio-fronte`.
- Al buio l'interfaccia resta visibile, perché `client_shot.sh` rifiuta uno scatto con meno di 64 colori (`m4p1_shots.sh:277-280`).
- **Nessuno scatto di giorno dopo la scatola**, tranne i tre finali, che nessuno misura: la vignetta del buio impiega circa 20 s a sparire.
- **Tempo**: 95 s fissi (46 per entrare, 28 per i tre scatti finali, 21 per chiudere e per i controlli della corsa: misurati su `m4p2` del 24/12), 70-75 di passi, 15-20 di confronti. **180-200 s per variante, 12-13 minuti sulle quattro.**

### 2.4 I controlli, e che cosa rifiutano

| Controllo | Deve valere |
|---|---|
| `fronte`, `retro` | `fila-*` contro il riferimento posato sopra `vuota-*`, su tutto lo scatto: al più 20 pixel senza un vicino uguale, nei due versi |
| `luci-fronte`, `luci-retro` | in `buio-*` la misura `luci` cade solo dove il riferimento ha texel accesi, e li copre tutti (82 davanti, 230 dietro), con la stessa tolleranza dei nove vicini; C e D a zero |
| `occhi` | in `occhi-buio` come sopra; in `occhi-giorno` la misura presa nel riquadro degli occhi allargato di 8 (72x30+444+267), perché di giorno, fuori, conta gli anelli color rame (256-290 pixel); almeno un pixel atteso, se no KO: una maschera vuota non deve passare |

Prove negative, tutte senza client: si guasta il riferimento o lo scatto e si rifà il controllo (`M4P3_SOLO_CONTROLLI=1`); le stesse, su una scena piccola, stanno nel `--selftest` dello script. Pixel sbagliati, davanti e dietro [calcolato: `negative.py`]:

| Guasto | davanti | dietro |
|---|---|---|
| angoli dei cubi con il segno opposto | 10 674 | 11 039 |
| solo l'asse z opposto | 3 798 | 5 584 |
| gambe a ±2 e non a ±1,9 (D:587) | 366 | 330 |
| atlante spostato di un texel | 21 784 | 17 115 |
| primario e secondario scambiati | 30 719 | 28 084 |
| nessuna passata delle luci | 78 | 230 |
| luci spente non scurite | 78 | 230 |
| scala 2,95 e non 3 | 27 391 | 27 157 |
| stato 3 disegnato come stato 0 | 20 585 | 18 148 |
| occhi bianco-azzurri | 51 | |

Senza la passata delle luci cadono solo le due tute spente, C e D: di giorno i texel accesi hanno nella maschera e nell'atlante lo stesso colore, e su A e B l'immagine cambia al più di un livello. Che le luci accese si disegnino davvero lo provano gli scatti al buio.

Più **una corsa vera** su 1.21.1-neoforge: si costruisce con la geometria a segni invertiti e gli occhi bianco-azzurri, si scatta, **si rimettono i file giusti** e si rifanno i soli controlli: `fronte`, `retro`, `luci-fronte` e `occhi` devono cadere. Con i file guasti ancora al loro posto il riferimento li leggerebbe e direbbe OK. Una seconda prova non costa nulla: gli scatti presi con il segnaposto, prima che entri la grafica, contro il riferimento della grafica vera.

**Che cosa non vede**: un errore nei file della grafica stessa, perché il riferimento li legge. Quello è del generatore, dei JUnit e di `check_art.sh`.

### 2.5 Che cosa può stare nelle due sequenze di oggi

| Voce di D:501 | Dove | Perché |
|---|---|---|
| cubi ruotati come nel visore | `m4p3`, `fronte` e `retro`. In alternativa lo stesso confronto su `piazzato-pesante` e `cella-giorno` di `m4p1`: nessun secondo di client in più, 38 cubi su 44 | la fila vede anche nudo, stato 3 e luci spente |
| la cella da dietro al buio | `m4p1` `cella`, `m4p2` `luci-*`, come oggi | già scritta |
| gli occhi alla visiera, accesi e spenti | `m4p3` | nessuna sequenza di oggi li guarda da lì; `torso` di `m4p1` li mostra accesi (90 pixel a 6 blocchi) ma non li misura |
| il telaio di oggi com'era | `m4p1`, un controllo nuovo `oggi`: `piazzato-oggi`, che c'è già, contro il riferimento dei file di oggi (scala 1,65) | 0 pixel diversi sulle quattro varianti [misurato]: prova che il disegno comune non è cambiato, senza un secondo di client in più |
| le spie | `m4p3`, sul telaio nudo | sulla tuta armata le coprono i pezzi; quelle di spalle e gomiti (16 texel) non si vedono mai |
| il pilota dalla finestra | `m4p1` `finestra` e `torso` | già provato, con le sue prove negative (§1.1): cambiano solo riquadro e soglia |
| il braccio rimisurato | `m4p1` `criteri`, `nudo`, `solo-tuta`, `mappa`, `mancino` | come sopra |
| l'oggetto nel pugno | `m4p1`, scatti `pugno-*`, da guardare | le braccia oscillano da ferme: non si misura (D:717). Aggiungere due scatti di fronte, corpo allineato a `180 0` e poi `tp … 90 -20` e `tp … 270 -20`: mostrano gli oggetti interi, quelli a 35 quasi nulla |

Tutto dentro `m4p2` (la fila al posto del pesante solo) risparmierebbe circa 95 s per variante, 6 minuti a giro. **Consiglio: sequenza a parte.** Mentre la grafica si aggiusta si rifà in tre minuti invece di quattro più otto, e non ha soglie che un ritocco dell'arte rompe.

### 2.6 La ricetta del riferimento

Per `tools/client/suit_reference.py`, per le due corporature (stampa `nome=valore` come `arm_measure.sh`, con un suo `--selftest`). Numpy è già fissato in `tools/art/requirements.txt`; i PNG si leggono con `convert <file> rgba:-`.

1. **Cubi**: origine x = −(x + larghezza), perno con x negata, angoli (−rx, −ry, rz) applicati nell'ordine Z·Y·X attorno al perno, come `tools/art/preview/geo.js`. Le UV: u e u + larghezza scambiate, come lì.
2. **Posa**: le due gambe 0,1 pixel del modello verso il centro (±1,9 e non ±2). Le ossa dei pezzi dello stato chiesto; mai le decalcomanie.
3. **Mondo**: S · 0,9375 / 16 blocchi per pixel del modello, con S 3 per il pesante e 1,65 per il telaio di oggi; tutto più in alto di 0,001 · S · 0,9375 (0,0028 blocchi con S 3); girato di 180 − imbardata.
4. **Camera**: f = 270 / tan 35° = 385,6 pixel; occhio a 1,62 dai piedi di chi guarda; avanti (−sin y · cos p, −sin p, cos y · cos p), destra (−cos y, 0, −sin y).
5. **Disegno**: un raggio per il centro di ogni pixel, facce viste dai due lati, scartati i texel con alfa sotto 26, la faccia più vicina. **L'ordine di disegno non conta** con la geometria vera: provati quello di GeckoLib, quello del file e il contrario, 0 pixel senza un vicino uguale [misurato: `ordine_conta.py`]. Nemmeno per il telaio di oggi (0 pixel); per il segnaposto sì, da dietro, per le sue facce sullo stesso piano (147 pixel).
6. **Luce**: min(1, 0,4 + 0,6 · (max(0, n·L0) + max(0, n·L1))), L0 = (0,2; 1; −0,7) e L1 = (−0,2; 1; 0,7) normalizzati. Fronte e retro 0,74, fianchi 0,50, sopra 1, sotto 0,4. Il gioco tiene la normale in tre byte troncati, nello spazio del mondo su 1.21.1 e in quello della vista su 1.20.1: sui cubi ruotati al più 2 livelli su 255 [bytecode, calcolato: `normali.py`]. Tutto poi per la luce del posto: **251/255** di giorno all'aperto, **252/255** la luce piena, cioè quella della passata accesa (0,96 + 0,04 · 0,75, per 255) [bytecode: `LightTexture`]. Con questi due numeri i colori del telaio di oggi tornano **tutti uguali** su 1.20.1 e 1.21.1 (0 canali diversi su 38 178, più i 108 accesi); con 252 dappertutto 5465 canali sono di un livello più bassi, con 1 lo scarto arriva a 4 [misurato: `fatti-b/s/luce251.py`, `colore_esatto.py`].
7. **Colore**: texel × tinta dell'osso (`_p1` 0x8A6F52, `_p2` 0x4A4F55) × luce. Dove la maschera ha alfa sopra 25: texel della maschera × luce, e a luci spente anche × 56/255. Nella scatola chiusa la maschera accesa ha gli stessi colori del giorno, e il resto scende a circa un decimo (mediana 8 su 255, contro i 52 che `luci` vuole) [misurato: `buio.py`].
8. **Fila**: un disegno per pesante, il più vicino vince.

Costo qui, con la macchina carica: 1-2,5 s per pesante armato, 2,7-6,6 per una vista della fila [misurato].

## 3. Gli scatti di riferimento

| Cartella (`docs/test-in-gioco/`) | File | Chi li fa | Da rifare |
|---|---|---|---|
| `m4p1-screenshot/` | 24: dodici nomi per `1.20.1-forge` e `1.21.1-neoforge` | `m4p1_shots.sh` | **22**: `braccio-mancino`, `braccio-pesante`, `cella-buio`, `finestra`, `indossato-pesante`, `mappa`, `piazzato-pesante`, `pugno-fronte`, `pugno-retro`, `pugno-tre-quarti`, `torso`. Restano i due `piazzato-oggi` |
| `m4p2-screenshot/` | 18: nove nomi per le stesse due (arrivano con il Task 9 della 4p-2, non ancora nel repository) | `m4p2_shots.sh`; i due `oggi-*` da `m4d_shots.sh` | **12**: `pesante-sulla-stazione`, `anteprima-0`, `anteprima-90`, `spento-giorno`, `acceso-giorno`, `acceso-buio`. Restano `icona-pesante`, `oggi-spenta-giorno`, `oggi-accesa-giorno` |
| `m4p3-screenshot/` (nuova) | 12: `fila-fronte`, `fila-retro`, `occhi-giorno`, `occhi-buio`, `buio-fronte`, `buio-retro` per le due | `m4p3_shots.sh` | |
| `m4p1-screenshot/`, aggiunte | 4: `pugno-spada`, `pugno-piccone` | i due scatti nuovi del §2.5 | |
| `m3*`, `m4a`, `m4c`, `m4d` | solo il telaio di oggi | | nessuno (D:135) |
| `docs/superpowers/specs/anteprime/2026-12-11-pesante/` | le anteprime del design, con gli occhi bianco-azzurri | il visore, non il client | con gli occhi rossi, prima del sì del proprietario |

- 12 dei 22 di `m4p1` dipendono anche dalla telecamera (`camera.md` §5.4): farli prima vuol dire farli due volte.
- Si prendono dalle corse finali del commit che si unisce: `convert <scatto>.png -strip -define png:exclude-chunks=date,time <variante>-<nome>.png`.

## 4. Le checklist

### 4.1 `m4p3-grafica-pesante.md`

Preparazione A-F come in `m4p2-pesante-banco-e-stazione.md:72-97` (jar della CI, `bash tools/check_jars.sh`, quattro istanze, opzioni annotate, mondo piatto creativo `prova-4p3`, comandi attivi). **Che cosa vede solo il PC**: il jar di produzione con il mixin della telecamera; la scheda video vera (arrotondamenti ai bordi, fluidità, il primo disegno di un atlante da 265 KB); le animazioni in movimento, che nessuna sequenza guarda; altre finestre, scale e grafiche; mod di grafica; un secondo giocatore.

| Passo | Che cosa si fa | Che cosa si deve vedere |
|---|---|---|
| 1. Avvio | menu e mondo; `Select-String -Path logs\latest.log -Pattern 'Suit rendering failed','Suit geometry has no bones'` | nessun crash, nessuna riga |
| 2. Telecamera all'aperto | `/tp @s 0.5 -60 0.5 180 20`, W per un attimo, di nuovo il `/tp`, `/exoframe debug wear heavy scrap`, F5; poi `/exoframe debug wear scrap` | il pesante intero, piedi compresi (a 4 blocchi restavano fuori), alto sullo schermo circa come il telaio di oggi. La domanda 9 al proprietario |
| 3. Telecamera al chiuso e nei passaggi | `/fill 16 -55 -8 25 -55 8 minecraft:stone`, `/tp @s 20.5 -60 0.5 180 10`, F5; V e clic destro in terza persona, all'aperto; se c'è un secondo giocatore, guardarlo da spettatore | sotto il tetto si avvicina come nel gioco, senza vedere dentro i blocchi; entrando e uscendo un salto solo, insieme alla tuta |
| 4. Piazzati, armato e nudo | `/tp @s 40.5 -60 0.5 180 0`, `/exoframe debug place heavy scrap`; `/tp @s 44.5 -60 0.5 180 0`, `/exoframe debug wear heavy bare`, V; viste `/tp @s 42.5 -60 -7.5 0 0`, `/tp @s 42.5 -60 8.5 180 0`, `/tp @s 49.5 -60 -5.5 45 0` | come `fila-fronte` e `fila-retro`: pistoni, spallacci inclinati, smussi dell'elmo; niente magenta e nero, niente pezzi staccati |
| 5. Usura e colori | `/exoframe debug wear heavy scrap 1`, `2`, `3`, F5; `/exoframe debug wear heavy scrap 0 A03020 303030` | più scuro e più rovinato a ogni stato; le due zone di colore giuste |
| 6. Strisce | `/tp @s 70.5 -60 0.5 180 0`, `/exoframe debug place heavy scrap`, i sei punti di vista di `m4p1` passo 14 | **nessuna striscia in nessun posto** (i quattro posti noti erano del segnaposto); annotare i puntini isolati, soprattutto rossi |
| 7. Occhi | `/fill 40 -60 -4 40 -58 -4 minecraft:stone`, `/tp @s 40.5 -57 -3.5 0 0`; poi da terra, davanti al pilastro, `/tp @s 40.5 -60 -2.5 0 -45` | rossi, nella fessura, alla visiera; **da terra non si vedono, ed è giusto** (§5.1) |
| 8. Notte e scatola buia | `/time set midnight`; `/fill 34 -61 -10 50 -54 10 minecraft:stone outline` con il pilastro dentro, viste del passo 4 e del 7; poi `/fill 34 -60 -10 50 -54 10 minecraft:air` | accesi solo occhi e cella sull'armato, sensore, petto, gambe e cella sul nudo |
| 9. Accese e spente | addosso, F5 due volte: `/exoframe debug energy 0`, poi `/exoframe debug energy 10000`; di giorno e di notte; lo stesso con `wear heavy bare` | spente: rosso scurissimo di giorno, nere al buio; gli occhi rotti dello stato 3 mai più chiari di quelli sani |
| 10. Stazione | un pesante armato sulla stazione (`m4p2` passi 8 e 10), anteprima trascinata per un giro | intero a ogni angolo, l'elmo non tocca il bordo; le luci cambiano togliendo e rimettendo la cella |
| 11. Inventario | sopravvivenza, E | come `m4p1` passo 17: non ci sta, è noto |
| 12. Pilota | `m4p1` passi 19 e 20 | alla finestra dietro due barre; accovacciati, in F5, davanti, di lato e da dietro, la testa del pilota si vede solo dalla finestra (§5, seconda riga); con il torso nulla |
| 13. Braccio | `m4p1` passo 21: fermo, colpo, mappa, mano sinistra | più stretto di prima verso destra, non tocca la barra |
| 14. Pugno | `m4p1` passo 22, con le due viste `270 -20` (la spada) e `90 -20` (il piccone) | gli oggetti nel palmo, come `pugno-spada` e `pugno-piccone` |
| 15. In movimento | camminare, correre, saltare, accovacciarsi, strisciare (sotto un soffitto di 1,5), nuotare, in F5 | nessun pezzo che si stacca; annotare pistoni e piastre che si attraversano e quanto si nota |
| 16. Effetti | sott'acqua, `/effect give @s minecraft:blindness 20`, `darkness 20`, `invisibility 20`, `glowing 20` | con la cecità il proprio pesante è quasi nero (la nebbia chiude a 5 blocchi, la telecamera sta a 6): è il gioco |
| 17. Opzioni | grafica Veloce, Sofisticata, Favolosa; scale 2, 3, 4 | niente cambia nel disegno |
| 18. **Venti pesanti** | §4.2 | |
| 19. Mod di grafica | come `m4d` passo 15, senza shader | le luci accese e spente giuste |
| 20. Secondo giocatore | `m4p1` passo 18 | lui vede il pesante vero, e i suoi occhi quando guarda in giù (a 5-8 blocchi) |
| 21. Fine | righe `ERROR` e `WARN` del log, opzioni rimesse | |

Domande al proprietario, dal design: 1 (la cella, grande com'è), 2 (gli occhi, con il fatto che da terra non si vedono), 3 (i colori), 9 (la distanza della telecamera), 10 (la fonte del modello, prima di pubblicare).

### 4.2 Venti pesanti e i fotogrammi al secondo

**La soglia** (M4 §16, decisione 6, `2026-11-19-m4-stazione-design.md:732`): un calo di un quinto o più fa del filtro dei cubi spenti nella passata delle luci il primo compito della parte dopo. Là il confronto è fra jar senza e con le luci. Per il pesante quei jar non esistono: le ha dalla nascita. **Consiglio: stessi jar, venti pesanti contro venti telai di oggi**, dallo stesso punto. Le facce sono quasi le stesse (20 x 2824 contro 20 x 2672, più la passata delle luci: +5,7 %), quindi un quinto in meno direbbe che costa altro (l'atlante da 1024, la superficie più grande sullo schermo). Confrontare i jar della 4p-2 con quelli nuovi misurerebbe tutta la grafica, non le luci.

**Comandi, uguali su 1.20.1 e 1.21.1.** Mondo nuovo `pesanti-4p3`: Creativa, comandi attivi ("Allow Cheats: ON" su 1.20.1, "Allow Commands: ON" su 1.21.1), Superflat, senza strutture. Opzioni: limite dei fotogrammi al massimo ("Unlimited"), VSync no, luminosità predefinita, campo visivo 70; annotare grafica, distanza di rendering, finestra.

```
/difficulty peaceful
/gamerule doMobSpawning false
/kill @e[type=!minecraft:player]
/gamerule doDaylightCycle false
/gamerule doWeatherCycle false
/weather clear
/time set midnight
```

Il posto vuoto, a X 2000: `/tp @s 2000.5 -60 -14.5 0 0`, due secondi, `/fill 2000 -60 -12 2000 -51 -12 minecraft:stone`, `/tp @s 2000.5 -50 -11.5 0 32`.

I venti telai di oggi, a X 0: per ogni X in −7.5, −3.5, 0.5, 4.5, 8.5 e ogni Z in 0.5, 4.5, 8.5, 12.5

```
/tp @s <X> -60 <Z> 0 0
/exoframe debug place scrap
```

poi `/fill 0 -60 -12 0 -51 -12 minecraft:stone` e `/tp @s 0.5 -50 -11.5 0 32`.

I venti pesanti, a X 1000: prima `/tp @s 1000.5 -60 -14.5 0 0` e due secondi, poi per X in 992.5, 996.5, 1000.5, 1004.5, 1008.5 e gli stessi Z

```
/tp @s <X> -60 <Z> 0 0
/exoframe debug place heavy scrap
```

poi `/fill 1000 -60 -12 1000 -51 -12 minecraft:stone` e `/tp @s 1000.5 -50 -11.5 0 32`.

**La misura**, in ognuno dei tre posti: F3 aperto, contare le venti celle rosse, un minuto fermi, tre letture della riga `<n> fps` a 5 secondi, uno screenshot. Alla fine ripetere il posto vuoto: se è cambiato di oltre un decimo, la misura non vale. Il conto: calo = 1 − media dei pesanti / media dei telai di oggi; **0,20 o più si riporta in evidenza**. Il costo di venti tute in millisecondi è 1000 / fps con le tute − 1000 / fps nel posto vuoto.

- I venti pesanti stanno tutti nello schermo da quel punto: a 960x540 in x 209-751, y 155-364; ci stanno anche a 1920x1080, 16:10 e 4:3 [calcolato: `venti.py`].
- `/kill` si dà solo all'inizio: i telai piazzati tornano da soli in una decina di secondi, spostati nel tempo della misura.
- Basta una variante per versione del gioco.
- **Per non scrivere 80 comandi**: un pacchetto di dati solo per le due versioni, in `<mondo>/datapacks/venti/`. `pack.mcmeta`: `{"pack":{"pack_format":15,"supported_formats":[15,48],"description":"venti telai"}}`; le stesse funzioni in `data/venti/functions/` (1.20.1) e in `data/venti/function/` (1.21.1), righe senza la barra; `/reload`, poi `/function venti:oggi` e `/function venti:pesanti` [bytecode: `PackMetadataSection`, `ServerFunctionLibrary`; una funzione tiene il giocatore e il livello 2, che bastano a `exoframe debug`]. Prima di `venti:pesanti` si va sul posto e si aspettano due secondi, perché i chunk ci siano.
- Se il proprietario non ha ancora fatto il punto B e il passo 13 di `m4d-grafica.md`, sono la sola misura di quanto costano le luci in sé: conviene farli nella stessa seduta.

### 4.3 Le note in testa alle checklist vecchie

Nella forma già in uso ("> **Con i jar della parte 4p-3 e di dopo** … vale quanto segue").

**`m4p1-pesante-dentro-e-fuori.md`** (righe al commit di sopra):

1. Il disegno (:44, :60): non è più un segnaposto. Dove un passo dice "grigio", "piastra marrone", "blocco marrone in cima" si guarda la forma, non il colore. Gli scatti di riferimento sono quelli nuovi.
2. La telecamera (:54 e la risposta 9, :322): 6 blocchi. Passi 3, 19, 20, 22, 23: la tuta sullo schermo è più piccola e intera.
3. Passo 3: nella fessura della cella non ci sono più strisce; davanti alla cella ci sono sei lamelle.
4. Passi 5 e 11: il petto lo chiudono più piastre, non una sola.
5. Passo 14: **i quattro posti noti non ci sono più**. Gli stessi sei punti di vista, e ogni striscia è un difetto.
6. Passo 15: la cella è una griglia rossa fra le lamelle, circa 50x20 pixel a 960x540; accesa non c'è altro, visto da dietro.
7. Passi 19 e 20: davanti al pilota ci sono due barre orizzontali e due montanti; accovacciati la testa si vede solo dalla finestra.
8. Passo 21: il braccio armato è più stretto; nudo com'era.
9. Passo 22: gli scatti nuovi delle due viste di fronte.
10. Passi 18 e 23: a chinarsi è l'elmo; la faccia di sopra non è di un colore solo. Vale ancora la regola: a 45 e 70 gradi se ne vede sempre di più.

**`m4p2-pesante-banco-e-stazione.md`**:

1. Le luci (:22) e "Cosa non c'è ancora" (:29, :30): il pesante ha gli occhi rossi e, sul telaio nudo, sensore e spie. Il vetro della visiera acceso è solo del telaio di oggi.
2. Passo 7: il telaio nudo vero. Passo 12: la cella spenta si vede scura fra le lamelle.
3. Passi 8, 10 e 22: l'anteprima mostra la grafica vera; di fronte gli occhi si accendono con la cella.
4. Passo 20, ultima riga: "di fronte il pesante non ha nessuna luce" non vale più. In terza persona di fronte (la telecamera sta all'altezza degli occhi) si accendono gli occhi, con `wear heavy bare` sensore e spie.
5. Passo 21: da terra, di fronte, un pesante armato non mostra luci fino a una decina di blocchi. Per guardarle: `/setblock 234 -58 -4 minecraft:stone`, `/tp @s 234.5 -57 -3.5 0 0`.
6. Passo 23: con le mod di grafica guardare anche gli occhi.

**`m4d-grafica.md`**: una riga che rimanda al passo 18 della checklist nuova. Le altre checklist nominano il pesante solo nelle note in testa e fra le cose che mancano: nessuna ne descrive il disegno [letto]. `README.md:63` della radice: aggiungere la checklist nuova.

## 5. I riporti di §11 e §13

| Riporto | Con la grafica vera | Come si prova |
|---|---|---|
| Facce sullo stesso piano (D:726) | 0 coppie esposte entro 0,03 pixel del modello negli stati 0-3, misti e nudo; la distanza più piccola fra due facce esposte è 0,0625 pixel, 0,011 blocchi. Il segnaposto ne aveva 58 [calcolato: `complanari2.py`] | **automatico**: una regola nel JUnit della geometria o fra i controlli del generatore, con il segnaposto come prova negativa (deve trovarne 58). Sul PC il passo 6 |
| Le due strisce alla testa (D:655, :727) | **sono molto di più di due strisce.** Accovacciati e senza torso la testa del pilota esce dal collo della tuta: 92 pixel sono solo la vista di fronte guardando 15 gradi in giù (52 dritto, circa 1000 a 30); attorno, a 4 blocchi, arriva a circa 650 guardando dritto e 810 a 15 gradi, da 48 e 51 viste su 72, e da dietro a 612 guardando 30 gradi in giù [calcolato: `fatti-b/s/chino.py`, uguale a `controlli.md` §5.2] | il rimedio è il pilota rigido con il busto della tuta (`controlli.md` §5.3): poi, guardando dritto o in giù, la testa si vede solo dalla finestra. **Automatico**: un JUnit sulla posa, e in `m4p1` uno scatto accovacciato da dietro **guardando 30 gradi in giù**, con il pilota visibile e poi invisibile: con la telecamera a 6 blocchi 288 pixel di testa senza il rimedio (392 se la skin ha il secondo strato), tutti dentro `TORSO_RECT`, 0 con; nessun altro pixel del pilota si vede da lì, e l'oscillazione delle braccia della tuta fra i due scatti resta fuori dal riquadro. L'inclinazione conta: senza il rimedio sono 0 fino a 15 gradi, 72 a 20, 202 a 36, 20 a 45. E vuole la grafica vera: sul segnaposto da dietro sono 0 in ogni caso, quindi lì il controllo passa anche senza il rimedio [calcolato: `fatti-b/s/chino6.py`, `chino7.py`, `chino8.py`]. A occhio il passo 12 della checklist |
| Gli scatti del pugno (D:728) | a beccheggio 35 si vede poco | **a occhio**: le due viste di fronte del §2.5; il posto della mano lo prova `PilotPoseTest` |
| `ARM_RECT`, copertura, 95 e 85 (D:729) | 231x170+670+370 e 4,61 %. **95 e 85 sono già quelli della geometria vera** (`HudLayoutTest.java:74-75`): non si toccano | **automatico**: `criteri`, `nudo`, `mancino`; il controllo negativo è la 4p-2, dove `ARM_RECT` nuovo rifiuta il segnaposto |
| Il pixel isolato (D:714) | 48 facce del pesante hanno un texel acceso accanto alla loro toppa (455 nel telaio di oggi, 0 nel segnaposto): sui bordi visti di taglio può uscire un puntino [calcolato: `bordi_atlante.py`]. Non si è più ripetuto dal 18/12 | nessun controllo apposta: `fronte` e `retro` ne ammettono 20 in tutto. A occhio nel passo 6 |
| 1,5 pixel sopra l'elmo nell'anteprima (D:992) | cima alla riga 77, ritaglio dalla 74: **uguale al segnaposto**, che ha la stessa altezza | **automatico**: `bordi` di `m4p2`, ai quattro angoli. Il ripiego a 20 non dovrebbe servire |
| Il colore spento sulla maschera vera (D:992) | nessun pixel conta per `luci` negli scatti: le facce accese sono verticali, il massimo è 255 · 0,22 · 0,74 = 41, soglia 52. Contano solo rivolti in su: un texel della cella con la schiena in su (a nuoto), gli occhi guardando in su di almeno 30 gradi (`codice.md` §3.2) | **automatico**: C e D a zero in `luci-*` di `m4p3`, `luci-giorno` e `luci-buio` di `m4p2`. A occhio il passo 9 |

### 5.1 Da dove si vedono gli occhi

Pixel a 960x540, pesante armato, stato 0 [calcolato: `luci_viste.py`, `occhi_da_terra.py`]:

| Chi guarda | 3 blocchi | 4 | 5 | 6 | 8 | 10 | 12 | 16 |
|---|---|---|---|---|---|---|---|---|
| alla visiera (occhi a 4,62) | 352 | 202 | 130 | 90 | 44 | | | |
| da terra, testa della tuta dritta | 0 | 0 | 0 | 0 | 2 | 0 | 6 | 10 |
| da terra, testa in giù di 20 gradi | 0 | 0 | 18 | 38 | 44 | 26 | 22 | 10 |

Girando attorno a 5 blocchi: 116 di fronte, 57 a 20 gradi, 18 a 30, 8 a 45, poi nulla. I numeri vanno a scatti con il beccheggio: a 4 blocchi 202 guardando gli occhi (1,7 gradi in giù) e 184 guardando dritto (§2.2), a 5 fra 108 e 130. Un compagno alto un giocatore vede quindi gli occhi rossi solo se chi indossa il pesante guarda in giù. **Va detto al proprietario insieme all'anteprima.**

### 5.2 Gli occhi rotti

Nello stato 3 due occhi su sei sono spenti e fuori dalla maschera. Se il generatore li dipinge come oggi, a 0,45 del loro colore, restano più chiari degli occhi sani a luci spente e la misura `luci` li conta di giorno: 11 pixel da 8 blocchi, 72 da 4. Con il rosso scelto, (255, 40, 32), vengono (81, 13, 10), con (230, 50, 30) (73, 16, 9), e i conti sono gli stessi [calcolato: `occhi_rotti.py`, `fatti-b/s/rotti.py`]. Con (48, 18, 14), la spia morta del telaio di oggi, 0. È la scelta 4 di `codice.md`. Il riferimento calcolato non la vedrebbe, perché legge l'atlante: serve una regola in `GlowMaskTest`, "nessun texel dell'elmo fuori dalla maschera è rosso per `luci`".

### 5.3 L'elenco dei controlli rimasti a occhio

Animazioni, oggetti nel pugno, quanto "sembrano spente" le luci, come sta la grafica nell'insieme: di queste nessuna sequenza dice OK. Chi coordina le guarda negli scatti, il proprietario sul PC.

## 6. Le corse finali

### 6.1 Quanto durano

Secondi misurati il 24/12 sulle quattro varianti, 1.21.1-neoforge due volte. Le prime tre sequenze di 1.20.1-forge sono gonfie: insieme giravano altri lavori che `nice` non rallentava (`docs/memoria/trappole.md:22`).

| | m3a | m3b | m3c | m3c_rules | m3c2 | m3d | m4a | m4b | m4c | m4d | m4p1 | m4p2 | somma |
|---|---|---|---|---|---|---|---|---|---|---|---|---|---|
| neoforge | 587, 564 | 129, 130 | 127, 128 | 102, 104 | 105, 95 | 268, 245 | 190, 182 | 219, 220 | 456, 474 | 380, 396 | 493, 482 | 247, 243 | 3303, 3263 |
| forge | 662 | 257 | 250 | 123 | 116 | 285 | 196 | 236 | 484 | 410 | 507 | 251 | 3777 |
| fabric 1.20.1 | 572 | 135 | 124 | 95 | 89 | 239 | 181 | 194 | 450 | 383 | 466 | 246 | 3174 |
| fabric 1.21.1 | 584 | 129 | 116 | 94 | 88 | 234 | 173 | 195 | 434 | 392 | 483 | 250 | 3172 |

| Insieme | Per variante | Quattro varianti |
|---|---|---|
| tredici sequenze (con `m4p3` a 190 s) | 56-58 min, 66 con la macchina carica | **3 h 45 - 4 h 25** (3 h 56 con questi tempi), 52 esecuzioni |
| le tre del pesante | 15-16 min | **circa 1 h** |
| `m4d` | 6,5-7 min | 26 min |
| server dedicato | | circa 10 min |

### 6.2 Che cosa si può saltare

D:135 vuole le dieci di oggi sulle quattro varianti per "ogni pezzo che tocca codice che disegna"; `docs/memoria/come-si-fa.md:105` le rifà "solo se … è cambiato codice che disegna". La 4p-3 porta file della grafica del pesante e, se la telecamera entra, un mixin su `Camera.setup`, che vale per tutti.

- **Con i soli file della grafica** nessuna delle dieci può dare un risultato diverso: non disegnano il pesante, e l'arte di oggi la confronta `check_art.sh`.
- **Il controllo `oggi`** (§2.5) dà gratis, a ogni corsa di `m4p1`, ciò che le dieci danno a misure e a riquadri: il telaio di oggi piazzato, acceso, di giorno, uguale ai suoi file pixel per pixel, sulle quattro varianti. Non vede il telaio indossato, il braccio e il buio: quelli restano a `m4d` e al resto di `m4p1`.
- **Con la telecamera** la garanzia che il telaio di oggi e il giocatore restino a 4 blocchi la danno il JUnit (valore uguale al bit), `telecamera` (`6.0000 4.0000`) e `indossato-oggi` (231 pixel) in `m4p1`, sulle quattro varianti. Delle dieci, solo `m4d` misura la tuta di oggi in terza persona, accesa e spenta. Gli scatti in terza persona di `m3a` e `m3b` non li misura nessuno.
- **Se invece cambia codice comune** (`SuitRendererImpl`, `GlowLayer`, il filtro dei cubi, il modello), si rifanno tutte: tre ore in più. È una ragione per tenere il filtro fuori da questa parte.

**Consiglio**: le tre del pesante sulle quattro varianti, con il controllo `oggi` in `m4p1`, e `m4d` sulle due di riferimento: circa 75 minuti e 14 esecuzioni. D:501 vuole `m4d` "com'era": tenerla sulle quattro costa altri 13 minuti. In tutti e due i casi serve un ruling, perché è meno di ciò che dice D:135.

### 6.3 In che ordine

1. 1.21.1-neoforge: `m4p3`, poi `m4p1` e `m4p2`; si scrivono le soglie nuove, si rifanno le due per conferma, si fanno le prove negative vere.
2. 1.20.1-forge, che ha l'altra versione del gioco, di GeckoLib e di Mixin: `m4p3` per prima, perché dice in tre minuti se la grafica è giusta.
3. Le due Fabric.
4. Su ogni variante le tre del pesante prima, poi `m4d`; se servono le altre, dalla più corta alla più lunga, `m3a` per ultima.
5. Gli scatti di riferimento dalle corse dell'ultimo commit. Durante le corse gli script non si toccano: bash li legge mentre girano.

### 6.4 Che cosa si può provare già sul segnaposto

Il riferimento, il controllo `oggi`, `m4p3_shots.sh`, la correzione di `cella` e la telecamera non dipendono dalla grafica: si scrivono e si provano sul segnaposto. Lì `oggi` e `fronte` devono passare; `retro` cade per le strisce dell'incavo e `occhi` perché la maschera non ha occhi: sono attesi.

## 7. Le correzioni rimandate agli script (ruling M4p3-4)

Il primo compito che apre gli script le porta con sé, a corse ferme:

- `client_shot.sh:782`, prima di `check_log.py`: `checked "save-all flush" || fail "dopo gli scatti il server non risponde o non riesce a salvare il mondo"`, poi `sleep 1`. Il secondo serve: la riga di un errore nel salvare arriva nel log 60-110 ms dopo.
- `client_shot.sh:648-653`, in `alive`: `kill -0 "$spid" 2>/dev/null || fail "il server si e' fermato prima di $1 …"`, come già alla riga 614, così uno scatto con il server morto non si salva.
- `client_shot.sh:389`, accanto alla pulizia iniziale: `rm -f "$sdir/logs/latest.log" "$cdir/logs/latest.log"`.
- `m3a`, `m3b`, `m3c`, `m3c_rules`, `m3c2`: `EXO_SHOT_STEPS_ONLY` nell'`unset` che hanno già. Prova: lanciate con la variabile e senza EULA devono uscire con 2.
- **I testi che la 4p-2 sta per scrivere su questi limiti**, e che dopo le correzioni sono falsi: `README.md` dei client ai punti di oggi :60 (il `server.log` vecchio), :328 (la variabile che dà OK in zero secondi), :344 (il server che nessuno guarda), :360 (la chiusura: resta vera per l'uscita del giocatore e l'arresto, non per il salvataggio del mondo), e la voce di D §13 a cui rimandano (`onda/correzioni-strumenti.md`, voci S4-S7).

Costano circa due secondi a esecuzione. Le prove: i due casi finti del rilievo (errore nel salvare, server morto) e una corsa vera per versione del gioco, perché `save-all flush` non è mai passato dagli script. Le corse vere sono le tre sequenze del pesante: non serve rifare le altre dieci.

## 8. Scelte per chi progetta

1. **Il confronto**: riferimento calcolato, tolleranza 3x3, soglia 20. Più garanzie delle regioni marcate, nessun secondo di client in più, nessuna costante da rimisurare.
2. **Dove sta lo script**: `tools/client/suit_reference.py`, numpy, per le due corporature, accanto alle sequenze. Non una camera prospettica nel visore: vorrebbe un browser in ogni corsa.
3. **`m4p3_shots.sh` a parte**, con la fila di quattro. Dentro `m4p2` si risparmiano 6 minuti a giro, ma non si può più rifare da sola mentre la grafica cambia.
4. **Pilota, torso, braccio e cella restano dove sono**: D:501 si legge "rimisurati in `m4p1` e `m4p2`".
5. **`cella` di giorno dentro `CELL_RECT`**; gli anelli color rame sono la pittura approvata.
6. **Telecamera prima delle misure**, in un commit suo, come propone `camera.md`: altrimenti cinque valori e 12 scatti si rifanno due volte.
7. **Colore spento**: resta 0x383838. Si corregge il Javadoc, che ragiona sulle maschere vecchie.
8. **Occhi rotti** (48, 18, 14), con una regola in `GlowMaskTest`.
9. **Facce sullo stesso piano**: regola automatica nella geometria.
10. **Fotogrammi al secondo**: pesanti contro telai di oggi, stessi jar, più il posto vuoto; il pacchetto di dati pronto nel repository.
11. **Corse finali ridotte**: tre sequenze per quattro varianti, con il controllo nuovo `oggi` in `m4p1` (il telaio di oggi al pixel), più `m4d` su due, con un ruling che dica perché.
12. **Il pugno** si guarda, non si misura. **La testa del pilota accovacciato** non è una scelta del proprietario ma un difetto con il suo rimedio (§5, seconda riga).

## 9. Rischi

- **Il rosso degli occhi.** Troppo scuro o poco rosso, non conta per `luci` e `occhi` cade: dopo la luce della faccia vuole R almeno 52, G e B sotto 0,45 R. I due rossi in gioco, (230, 50, 30) e (255, 40, 32), quello scelto (ruling M4p3-5), danno gli stessi conti: accesi 31 pixel nella fila e 184 da vicino, spenti 0, con il canale più alto a 41 [calcolato: `altro_rosso.py`]. Con R da 238 in su un occhio spento conterebbe solo con la faccia girata in su (`codice.md` §3.2), e nessuno scatto la guarda così.
- **I cubi ruotati al pixel** contro il gioco sono provati per passaggi (visore uguale al riferimento, sagoma del gioco uguale al visore), non ancora in un colpo solo: i loro colori li vede per primo `fronte`. Se la prima corsa dà più di 20 pixel sparsi sui bordi e nessun gruppo, è arrotondamento, e la soglia può salire fino a 35 senza perdere un cubo del telaio.
- **La ricetta** sta al §2.6 perché gli script di questa ricognizione sono in una cartella che può sparire.
- **Un contenitore nuovo senza numpy**: `check_art.sh` lo chiede già, le sequenze no. `m4p3_shots.sh` deve dirlo subito, prima di avviare il gioco.
- **La scatola con `hollow`** al posto di `outline` toglie i pilastri: chi guarda cade e gli scatti al buio sono sbagliati, ma non falliscono da soli se non per `luci-*`.
- **Soglie misurate due volte** se la telecamera arriva dopo la grafica.
- **Nessun esito dal PC**: con venti pesanti si può scoprire che le luci pesano senza sapere da quando.
- **Con altri lavori sulla macchina** le sequenze corte raddoppiano (`m3b` e `m3c` da 130 a 250 s): nessun controllo dipende dal tempo, ma i conti del §6 sì.

## 10. Frasi sbagliate o vecchie

| Dove | Che cosa dice | La verità |
|---|---|---|
| D:501 | pilota, braccio e cella in `m4p3_shots.sh` | li provano già `m4p1` e `m4p2`; e la telecamera non è nominata |
| D:501 | "gli occhi, le spie" al buio | sulla tuta armata le spie sono coperte: si guardano sul telaio nudo |
| D:588 | per i cubi ruotati "servono regioni marcate o un confronto per cubo" | basta l'identità dell'immagine: 39 cubi su 44 nella fila di `m4p3`, 40 con più viste; gli altri 4 non li vede nessuna vista |
| D:578 | cella vera da dietro a 5 blocchi, 588 pixel in 50x21 | con il disegno di oggi 586 in 50x20 dalla camera di `cella-*`; i 588 in 50x21 sono di un disegno senza lo scarto di 0,0028 blocchi, con il beccheggio −10 |
| D:729 | la 4p-3 rimisura i due numeri di `HudLayoutTest` | sono già 95 e 85, quelli della geometria vera |
| D:856, D:956; piano della 4p-2 :427; `SuitRendererImpl.java:233` | colore spento fino a 0,23, 0x3A, 0x3C | vale per le due maschere vecchie. Con la vera, su una faccia in su, 0x37 per la cella, 0x39 per le spie e 0x34 per gli occhi (255, 40, 32); su una faccia verticale 0x46 |
| D:853, D:992 | il "vetro della visiera" del pesante, acceso e spento | nella sua maschera non c'è: 84 texel di cella, 26 di spie e sensore, 18 di occhi |
| D:992 | l'anteprima è a rischio "con un modello poco più alto del segnaposto" | ha la stessa altezza: la cima resta alla riga 77 |
| D:706, README dei client :350 | da 80 s (`m3c2`) a 550 (`m3a`); `m4p1` 466 | il 24/12: `m3c2` 88-116, `m3a` 564-662, `m3d` 234-285, `m4c` 434-484, `m4d` 380-410, `m4p1` 466-507 |
| Ricognizione del 10/12, :487, :531, :540 | portata 3,85, atlante 512, occhi bianco-azzurri | 4,5, 1024, rossi (D §3.12) |
| Ricognizione del 10/12, :493, :495 | impugnatura 1,125 e 0, spostamento 4,5 | 0,75, 0 e 0,75; spostamento 0 (D §10.4) |
| `docs/compat.md:217` | la passata ridisegna 2672 facce, 64 accese | è il telaio di oggi; il pesante vero 2824 e 16 |

## 11. Non risolto

| Che cosa | L'osservazione che lo chiude |
|---|---|
| Il valore vero di `MAP_MIN_HALF` (atteso circa 4300) e il margine di `SAME_FACTOR` con il braccio vero | `mappa` e `braccio-pesante` della prima corsa di `m4p1` con la grafica |
| Riferimento e gioco uguali anche sui cubi ruotati, colore compreso | `fronte` della prima corsa di `m4p3`: attesi 0-20 pixel |
| Gli occhi rossi accesi nel client (il sì del proprietario c'è, ruling M4p3-18) | `occhi-buio` della prima corsa, attesi 184 pixel |
| Quanto si nota la differenza fra acceso e spento, a occhio | `fila-fronte` guardato da chi coordina: B e C a 4 blocchi l'uno dall'altro |
| Il rimedio per il pilota accovacciato nel client: mai visto | uno scatto accovacciati, telaio nudo, di lato e da dietro, con la grafica vera |
| Se la testa che esce dalla schiena **guardando in su** è accettata anche da accovacciati. Con il rimedio, a 4 blocchi e da dietro: 0 pixel a 30 gradi in su, 66 a 60, 530 a 85; in piedi 0 a 60, 100 a 75, 208 a 85 [calcolato: `fatti-b/s/rigido.py`] | una riga nel design; nella checklist il passo 12 con lo sguardo in su |
| I fotogrammi al secondo | il passo 18 sul PC |
| Quanto si vedono pistoni e piastre che si attraversano in movimento | il passo 15 sul PC |

## 12. Rifare i conti

Script in `<scratchpad>/m4p3/prove/script/`, da lanciare con `nice -n 19 python3 -I <script>`: `ras.py` (il rasterizzatore, base di `suit_reference.py`), `identita.py`, `oggi_identita.py`, `colore_esatto.py` e `luci_identiche.py` (contro gli scatti del client), `scarto.py` (lo scarto di 0,0028), `confronta_geojs.py` (contro il visore), `fila4.py`, `dieci.py`, `negative.py`, `potere.py`, `potere_fila.py`, `rumore_fila.py`, `rame_esatto.py`, `normali.py`, `ordine_conta.py`, `ordine_altri.py` (la scena di `m4p3`), `buio.py`, `cella_vera.py`, `testa6.py`, `sei.py`, `anteprima.py`, `finestra.py` (le costanti), `luci_viste.py`, `occhi_da_terra.py`, `occhi_rotti.py`, `altro_rosso.py` (le luci), `complanari2.py`, `bordi_atlante.py` (i riporti), `venti.py` (i venti pesanti). I conti segnati `fatti-b/s/` stanno in `<scratchpad>/m4p3/fatti-b/s/`, si lanciano allo stesso modo, e rifanno questi numeri con un rasterizzatore scritto a parte.
