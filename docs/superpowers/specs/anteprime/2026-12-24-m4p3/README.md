# Anteprime dell'exoframe pesante con gli occhi rossi

24 dicembre 2026. Anteprime per il proprietario: il 18/12 ha detto sì alle immagini dell'11/12 (`docs/superpowers/specs/anteprime/2026-12-11-pesante/README.md`) con un solo cambio, gli occhi: "falli rossi". La grafica del pesante entra nel gioco solo dopo un suo sì esplicito a queste immagini, e il silenzio non vale come sì (`docs/memoria/regole.md`). **Il sì è arrivato il 24/12 alle 18:56 UTC** (in fondo).

Rispetto all'11/12 cambia il colore degli occhi, da bianco-azzurro a rosso. Forma, atlante e cella accesa sono quelli a cui ha detto sì. Qui il pesante ha i colori del Rottame, quelli che avrà nel gioco senza vernice.

## Le immagini

| File | Che cosa mostra |
|---|---|
| `occhi-rossi.png` | Il pesante armato (telaio e sei pezzi integri, stato 0) da davanti, di giorno e al buio. Sotto, l'elmo da vicino, dall'altezza della visiera. Il pilota non si disegna: con tutti i pezzi montati è nascosto. |
| `prima-e-adesso.png` | Lo stesso primo piano dell'elmo con gli occhi bianco-azzurri (a sinistra) e con quelli rossi (a destra), di giorno e al buio. Fra le due colonne cambiano solo gli occhi (controllato pixel per pixel). |
| `luci-davanti.png` | Mezzo busto da davanti con le luci accese e spente, di giorno e al buio. Le luci si spengono quando manca la cella o la cella è a 0 RE. Da davanti le sole luci che si vedono sono gli occhi. |
| `luci-dietro.png` | Lo stesso da dietro: la sola luce è la cella della schiena. |
| `quattro-viste.png` | Il pesante armato nelle quattro viste dell'11/12, di giorno: davanti, dietro, lato destro, tre quarti. |
| `usura-davanti.png` | Aggiunta la sera del 24/12: il pesante armato da davanti, di giorno, con i pezzi integri, danneggiati, critici e rotti (stati 0-3); sotto, l'elmo integro e quello rotto da vicino, di giorno e al buio. |
| `usura-dietro.png` | Lo stesso da dietro: i quattro stati, di giorno. Il telaio e la cella non si consumano. |
| `rotto-scelta-davanti.png` | Aggiunta dopo la sua risposta sull'usura: il pesante armato da davanti, di giorno, con i pezzi critici, con i pezzi rotti com'erano, e con due versioni più chiare del rotto, A e B. Nel gioco entra la A. |
| `rotto-scelta-dietro.png` | Lo stesso da dietro. |
| `telecamera.png` | Non riguarda gli occhi: il pesante visto in terza persona, da dietro, con la telecamera a 4 blocchi (il gioco di oggi) e a 6 (la proposta per la 4p-3). |

## Da dove si vedono gli occhi

Stanno in fondo a una fessura, fra 4,44 e 4,57 blocchi da terra: è la forma del modello, ed era così anche con gli occhi bianco-azzurri.

- **Da terra**, un giocatore in piedi davanti alla tuta non li vede fino a 8 blocchi di distanza, perché li copre la parte bassa dell'elmo. Comincia a vederli da 9; a 15 ne vede circa il 40%, a 20 poco più di metà. Sullo schermo è comunque poco: con la prospettiva del gioco, nulla fino a 5 blocchi e al più una decina di pixel più lontano, in una finestra di 960x540, salvo quando chi porta la tuta guarda in giù (`docs/superpowers/specs/ricognizioni/2026-12-24-m4p3/prove.md`, §5.1).
- **All'altezza della visiera** si vedono per intero da davanti, per metà girando di 20 gradi, appena a 45 gradi (`quattro-viste.png`, tre quarti).
- **Dall'alto** se ne vede circa metà a 15 gradi e nulla a 45.

Sono misure del visore, senza prospettiva. Tornano con quelle prese nel gioco l'11/12, a 5 blocchi: da terra nessun pixel, all'altezza della visiera 108 da davanti e 3 a 45 gradi (`docs/superpowers/specs/2026-12-11-exoframe-pesante-design.md`, §10.1).

## Scale

- Pesante, S 3: alto 4,92 blocchi armato, largo 3,34 con le braccia. Pavimento a quadrati di un blocco.
- Gli occhi: tre pezzi per parte, 0,22 x 0,13 blocchi per occhio; un texel è 0,044 blocchi.
- Camera ortografica, senza prospettiva. Le viste intere hanno la camera e la scala dell'11/12: 9 gradi sopra l'orizzonte, un blocco ogni 189 pixel circa. Controllo: la vista di fronte rifatta con le tinte e le luci dell'11/12 è uguale, pixel per pixel, al suo riquadro in `armato.png`.
- Il mezzo busto ha la scala delle viste da vicino dell'11/12, un blocco ogni 322 pixel circa; l'elmo da vicino uno ogni 602 circa. In questi due la camera guarda dritto, senza angolo.

## Come sono fatte

- **Il visore della mod**, `tools/art/preview/shot.js` con `scene.html`, su una copia non modificata, con viste a piacere (`--jobs`). Le didascalie le mette uno script a parte.
- **Il generatore del pacchetto** (`pacchetto:strumenti/genera.py`), letto per intero e poi eseguito su una copia, senza rete. Così com'è ridà i sette file del pacchetto byte per byte. Per queste immagini cambiano due righe: la cella accesa (`CELLA_ROSSA = True`) e il colore degli occhi. La geometria resta identica; nell'atlante gli occhi sono 5 texel per ogni stato dell'elmo, usati dai due lati.
- **La cella** ora la dipinge il generatore, non più lo script dell'11/12: stessi 84 texel e stessa formula, cambia solo la grana.
- **Il rosso degli occhi**: (255, 40, 32). Ne sono stati provati quattro, guardati di giorno e al buio, da vicino e a figura intera:
  - (214, 36, 24), il rosso delle spie e della cella del telaio di oggi, e (230, 50, 30), quello delle spie del pesante: di giorno, accanto al marrone del Rottame, sembrano mattone o ruggine;
  - (255, 84, 60): il più chiaro, ma va verso l'arancio delle strisce della tuta;
  - (255, 40, 32), quello scelto: il più acceso fra i rossi pieni. Resta rosso accanto al marrone e non è il colore di nessuna spia.
- **Gli elmi danneggiati** hanno occhi via via più scuri, come fa il generatore con le altre luci: (232, 36, 29), (209, 33, 26), (179, 28, 22), quest'ultimo (193, 30, 24) nel rotto più chiaro; nell'elmo rotto i due pezzi interni sono spenti. Si vedono in `usura-davanti.png`; nelle altre c'è solo l'elmo integro.
- **L'usura** è quella del pacchetto (un texel d'ombra per stato cambia di pochi livelli), salvo i due occhi spenti dell'elmo rotto: lì il pacchetto li fa più chiari, qui sono (48, 18, 14), come le spie morte del telaio di oggi. L'atlante di `usura-davanti.png` e `usura-dietro.png` è quello del passo 5 del cancello (design, §14.3); nel gioco entra quello del passo 6, che ha il rotto più chiaro. Ogni stato è più scuro di quello prima: le piastre del torso, senza vernice, hanno luminosità media 172, 137, 102 e 57 su 255; con i colori del Rottame lo stato rotto è quasi nero, e il proprietario l'ha voluto meno scuro. Nella vista al buio dell'elmo rotto due righe rosse sottili stanno al bordo interno dei due occhi spenti: le fa il visore, che proprio sul bordo della faccia prende il texel acceso accanto, dell'occhio vicino nell'atlante; nel disegno i due texel di quegli occhi, gli stessi per i due lati, sono spenti e fuori dalla maschera.
- **Il rotto più chiaro**: nel generatore ogni stato moltiplica la luce delle piastre per un numero, 0,80 da danneggiato, 0,60 da critico e 0,34 da rotto. `rotto-scelta-*.png` cambiano solo l'ultimo: 0,46 in A, 0,54 in B. Crepe, ammaccature e bruciature sono le stesse, e ogni zona di ogni pezzo resta più scura che da critica. La luminosità media della zona `p1`, senza vernice, è 99 da critico, 55 da rotto com'era, 75 in A e 88 in B. Camera, scala e luci sono quelle di `usura-*.png`.
- **Colori del Rottame**: `p1` #8A6F52 e `p2` #4A4F55, da `client/TierPalette.java` (percorso relativo al package della mod).
- **Al buio**: come l'11/12, una copia dell'atlante con i colori moltiplicati per 0,22, sfondo e pavimento scuri. Il visore ha una luce di contorno fissa, quindi è una notte e non il nero.
- **Fuori dal repository**: gli script, le copie del generatore, gli atlanti e il pacchetto. Nessuna immagine usa materiale escluso del pacchetto.
- Metadati tolti: nelle PNG ci sono solo i blocchi IHDR, IDAT e IEND.

## Le luci nelle immagini

- **Accese, sono chiare come nel gioco, quindi meno che nelle immagini dell'11/12.** Allora il visore sommava la maschera luminosa alla luce della scena, e al buio dava il colore pieno dei texel. Nel gioco una luce accesa su una faccia vista da davanti o da dietro si vede al 73% del colore dipinto, uguale di giorno e al buio: misurato il 24/12 nel client vero, su 1.20.1 e su 1.21.1, sulle spie del telaio di oggi e sulla cella del segnaposto.
  - Gli occhi rossi, dipinti (255, 40, 32), al buio sono (186, 29, 23) nelle immagini, il valore calcolato per il gioco; di giorno (182, 24, 18).
  - Per lo stesso motivo gli occhi bianco-azzurri di `prima-e-adesso.png` sono meno bianchi di come si vedevano l'11/12: la luce è la stessa per le due colonne.
- **Spente**, come le disegna il gioco (stesso design, §12.8): i texel accesi moltiplicati per il colore scuro `0x383838` e con la luce del posto. Di giorno restano un rosso quasi nero, al buio spariscono.
- **Quando la tuta guarda a est o a ovest** il gioco scurisce di più le facce davanti e dietro, luci comprese: lì gli occhi scendono a circa (125, 20, 16). È un calcolo, non uno scatto; succede già alle spie del telaio di oggi.

## La telecamera

- Il proprietario l'ha chiesta "più lontana" per il pesante il 18/12 (domanda 9 del design, §3.12), senza un numero. A 6 blocchi il pesante è alto sullo schermo circa quanto il telaio di oggi a 4 (`docs/superpowers/specs/ricognizioni/2026-12-24-m4p3/camera.md`, §3).
- `telecamera.png` è fatta con una copia del visore a cui è stata data una telecamera in prospettiva come quella del gioco: occhi a 4,455 blocchi, campo visivo 70, finestra 960x540. Le due figure per terra sono giocatori alla misura normale, per confronto.
- Non aspetta una risposta: senza una parola del proprietario vale 6, e cambiarla dopo è un numero solo.

## Domanda per il proprietario, e la sua risposta

Mandate al proprietario il 24 dicembre 2026 alle 17:39 UTC.

1. **Gli occhi rossi vanno bene così?** Con un sì la grafica del pesante entra nel gioco come in queste immagini (`occhi-rossi.png`, `prima-e-adesso.png`).

**Risposta** (24 dicembre 2026, 18:56 UTC): "Mi piacciono le immagini del pesante con gli occhi rossi". È un sì a ciò che queste immagini mostrano: la grafica entra nel gioco con la 4p-3. Sulla fessura dell'elmo e sulla telecamera non ha detto nulla: la fessura resta com'è, la telecamera va a 6 blocchi.

2. **L'usura va bene così?** Le due immagini `usura-*.png` gli sono state mandate il 24 dicembre 2026 alle 19:32 UTC: le altre mostrano solo pezzi integri.

**Risposta** (24 dicembre 2026, 19:56 UTC): "Rotto meno scuro". Gli altri due stati, danneggiato e critico, non li ha toccati e restano come sono.

3. **Quale rotto, A o B?** Le due immagini `rotto-scelta-*.png` gli sono state mandate il 24 dicembre 2026 alle 20:00 UTC.

**Risposta** (24 dicembre 2026, 20:11 UTC): "Rotto A". Con questo la grafica del pesante è approvata in tutti e quattro gli stati.
