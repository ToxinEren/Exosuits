# Il codice Java e i test che conoscono la geometria del pesante (ricognizione per la 4p-3, 24/12)

**Che cosa c'è qui.** Ogni classe, costante e test legati al modello, all'atlante e alla maschera del pesante; che cosa cambia quando i tre file del segnaposto diventano quelli veri; le luci spente texel per texel; il costo; gli stati, le decalcomanie e le zone di colore; che cosa è in comune con il telaio di oggi.

**I tre file** sono `geo/exoframe_heavy.geo.json`, `textures/entity/exoframe_heavy.png` e `textures/entity/exoframe_heavy_glowmask.png`. "Vero" vuol dire `pacchetto:exoframe-pesante-completo.geo.json` con `pacchetto:exoframe-pesante.png` e la sua maschera, con la cella accesa rifatta dalla formula del pacchetto (la cella spenta rifatta allo stesso modo è identica all'atlante del pacchetto, quindi le 84 estrazioni sono quelle giuste).

**Come si leggono i fatti.** [letto `file:riga`], [bytecode], [misurato: script], [calcolato: somma], [dedotto]. I percorsi Java partono da `src/main/java/com/toxineren/exoframes/`, quelli con `test:` da `src/test/java/com/toxineren/exoframes/`, quelli con `pacchetto:` dalla radice del pacchetto. Gli script stanno in `<scratchpad>/m4p3/codice/` e si lanciano `nice -n 19 python3 -I <script> <cartella> <geometria> <atlante> <maschera>`; quelli segnati `fatti-b:` stanno in `<scratchpad>/m4p3/fatti-b/s/` e si lanciano senza argomenti. Codice e test al commit `2955447`.

**Le misure sullo schermo sono calcolate, non scattate**: la tuta ridisegnata faccia per faccia con la camera e la luce del gioco (960x540, campo visivo 70, scala 3 attorno a `FEET_Y` 1,501, che la porta 0,0028 blocchi più in alto dei piedi: 0,001 × 3 × 0,9375). Con lo stesso conto il segnaposto e il telaio di oggi tornano agli scatti veri, pixel per pixel, su 1.20.1 e su 1.21.1 [misurato: `fatti-b:prova1.py`, `prova2.py`, `prova3.py`]. La luce del posto non arriva mai a 1: di giorno all'aperto vale 251/255, la luce piena 252/255 [calcolato dal bytecode di `LightTexture`; misurato: con 251 i colori di `piazzato-oggi` tornano tutti uguali, `fatti-b:luce251.py`]. I numeri dello spike 1 (cella vera 588 pixel in 50x21, occhi 108) sono di un disegno senza quei 0,0028 blocchi: rifatti senza, tornano tutti e due, la cella con il beccheggio −10 [calcolato: `fatti-b:resti.py`].

## 0. In breve

- **Nessun numero Java cambia.** `BuildLook.HEAVY`, `FrameBuild.HEAVY`, i colori del Rottame e i percorsi dei file valgono già per la geometria vera: il segnaposto ha lo stesso ingombro, la stessa mano e la stessa cella. Nel codice cambia un Javadoc; nei test, uno intero e qualche commento.
- **Una sola classe di test fallisce: `HeavyPlaceholderGeometryTest`** (otto prove su nove; tutte e nove se l'identificatore resta quello del pacchetto). Gli altri test che leggono i file del pesante passano così come sono: `GlowMaskTest`, `PilotPoseTest`, `FirstPersonArmTest`.
- **Una trappola per il test nuovo**: tutti i 116 cubi ruotati girano attorno al proprio centro, quindi l'ingombro di un osso è lo stesso con l'angolo del segno sbagliato. Il controllo dell'ingombro non vede quell'errore: servono valori scritti (§2.4).
- **Luci spente (0x383838)**: negli scatti la misura `luci` non ne conta nessuna, qualunque sia il rosso, perché le facce accese sono verticali (R 255 scende a 41, il primo valore contato è 52). Conta solo una faccia girata verso l'alto, e solo da R 239 in su di giorno, da 238 accanto a una luce piena. Quindi: spie e sensore (R 230, che scende a 50) mai; della cella un texel (R 239), con la schiena in su di almeno 38 gradi; gli occhi del rosso scelto, (255, 40, 32), quando chi porta la tuta guarda in su di almeno 30 gradi.
- **Gli occhi rotti dello stato 3 sono la sorpresa.** Il generatore spegne due occhi su sei dipingendoli a ×0,45 e togliendoli dalla maschera. Con il rosso scelto diventano (81, 13, 10): il doppio degli occhi sani a luci spente (39, 6, 5), e contano per `luci` anche senza cella.
- **Il controllo `cella` di `m4p1_shots.sh` fallirà per un motivo che nessuno aspetta**: di giorno la misura `luci` conta come rossi anche 78 pixel degli anelli color rame degli avambracci, che non sono luci. La cella vera, alta 20 righe invece di 12, sta ancora in `CELL_RECT`, ma senza margine: 586 pixel in 50x20+455+229, fino alla riga 248, l'ultima del riquadro.
- **Da terra gli occhi non si vedono**: 0 pixel fino a 5 blocchi, al più una decina più lontano, perché stanno in fondo a una fessura; se chi porta la tuta guarda in giù di 20 gradi, da 18 a 44 pixel fra 5 e 8 blocchi. Le spie non si vedono mai su una tuta armata. Un'anteprima al proprietario con gli occhi rossi deve dire da dove si vedono.
- **Costo**: +5,7 % di facce per tuta rispetto al telaio di oggi (5648 contro 5344, con la passata delle luci); +306 KB in ogni jar (+25,8 %); memoria video uguale a quella che il segnaposto usa già. Saltare nella passata delle luci i cubi spenti toglie il 49 % delle facce e costa circa 75 righe: §4.4.

## 1. Le classi e le costanti

### 1.1 `BuildLook.HEAVY` (`client/BuildLook.java:49-50`)

Il valore è `new BuildLook(3f, 36f, 2.125f, 8.875f, -0.125f, 0.75f, 0f, 0.75f, 1.3f, 0f, 20f, 22f, false)` [letto].

| Campo | Valore | Da dove viene | Con i file veri | Chi se ne accorgerebbe |
|---|---|---|---|---|
| `scale` | 3 | scelta (§3.1) | uguale: ingombro identico, 28 px armato e 26,75 nudo, cioè 4,92 e 4,70 blocchi [calcolato: y × 3 × 0,9375 / 16] | `test:client/BuildLookTest:40-57`; `SIL_RECT` e il rapporto 1,60 di `m4p1_shots.sh` |
| `pilotRaisePx` | 36 | 12 × la scala (§3.1) | uguale | `test:client/SuitScaleTest:50-58`; `WINDOW_RECT` |
| `palmOutPx`, `palmDownPx`, `palmZPx` | 2,125; 8,875; −0,125 | centro del cubo del palmo (−7,125; 13,125; −0,125) meno il perno (−5, 22, 0) | uguale: nel file vero il cubo più grande della mano è lo stesso, [−8,5; 12,5; −1,5] .. [−5,75; 13,75; 1,25], volume 9,45 contro 2,19 del secondo [misurato: `junit_vera.py`] | `test:client/FirstPersonArmTest:53-63` |
| `gripOutPx`, `gripDownPx`, `gripZPx` | 0,75; 0; 0,75 | spike 4 (§10.4) | uguale: il punto (∓6,75; 12; −1,25) sta in un solo cubo della mano, con margine 0,25 esatto [misurato] | `test:client/PilotPoseTest:208-230` |
| `armScale`, `armShiftPx` | 1,3; 0 | spike 4, misurato sulla geometria vera | uguale. Il riquadro del braccio torna `231x170+670+370`, copertura 4,61 %, dal `249x170` e 5,55 % del segnaposto [letto design §10.4, §11] | `criteri` e `nudo` di `m4p1_shots.sh`; `ARM_RECT` va rimisurato |
| `headDownLimitDeg` | 20 | §3.2 | uguale: a 20 gradi il collo vero ha 0,34 px sopra la testa del pilota [letto design §10.3] | `test:compat/impl/client/SuitRendererImplTest` (prova la regola, non il margine) |
| `previewPxPerBlock` | 22 | §12.11 | uguale: 28 × 0,17578 × 22 = 108,3 dei 110 pixel, come il segnaposto; nessuna inclinazione nell'anteprima, quindi conta solo l'altezza [calcolato; letto `client/SuitPreview.java:66-88`] | `bordi` di `m4p2_shots.sh` |
| `slownessNarrowsView` | falso | §12.7 | non riguarda la geometria | `test:client/SuitFovTest` |

Lettori: `compat/impl/client/SuitRendererImpl.java:177`, `client/SuitDraw.java:82`, `client/SuitLayer.java:54`, `client/SuitPreview.java:74`, `client/SuitFov.java:63`, `client/FirstPersonArm.java:148`, `:238`, `client/PilotPose.java:113-286` [letto]. Il Javadoc (`:41-48`) resta vero.

### 1.2 Le altre costanti

| Dove | Valore | Con i file veri | Come si saprebbe |
|---|---|---|---|
| `core/frame/FrameBuild.java:31` | fattore 2,75; largo 0,8; culling 0,8; portata 5,75 e 4,5; gambe sotto 2,1; testa da 4,2 | uguale. Vengono dal modello: anca a 12 px = 2,11 blocchi, testa a 23,5 px = 4,13; gli occhi veri stanno fra 25,25 e 26 px = 4,439 e 4,570, la fessura 4,44-4,57 del design [calcolato] | `test:core/frame/FrameBuildTest:48-80`, `ClickZonesTest:58-75`: numeri scritti, non leggono il file. Una geometria più alta non li farebbe fallire |
| `client/SuitScale.java:18`, `:24` | 1,65; 15,6 | solo il telaio di oggi | `SuitScaleTest` |
| `client/PilotPose.java:48`, `:55`, `:58` | impugnatura di oggi 3,75 e 4; piedi a 24 px | solo il telaio di oggi | `PilotPoseTest` |
| `client/PilotPose.java:81-106` (`hiddenParts`) | nel pesante testa, busto e braccia si nascondono solo con il torso | regola, non numero. Con il torso montato la finestra vera è chiusa del tutto dall'unione dei cubi del torso [misurato: `abitacolo.py`], quindi la regola regge | `PilotPoseTest:107-119`; `TORSO_MAX` di `m4p1_shots.sh` |
| `client/FirstPersonArm.java:77-114` | K 1,3; spostamento 4,5; mano del gioco 1 e 8; palmo di oggi 4,75 e 12,625 | solo il telaio di oggi | `FirstPersonArmTest` |
| `client/SuitDraw.java:27` | `FEET_Y` 1,501 | non cambia, comune | `SIL_BOTTOM_TOL` |
| `client/SuitPreview.java:29`, `:33`, `:39` | 32 px per blocco (oggi); margine 6; 0,9375 | non cambia; il commento "circa 108 dei 110" (`:25-27`) resta vero | `anteprima` e `bordi` di `m4p2_shots.sh` |
| `client/StationLayout.java:82-84`, `:337`, `:421-428` | pannello 94x118, ritaglio 92x116, 1,5 gradi per pixel; vista dalla corporatura, luci solo con la cella sopra 0 | non cambia: la mezza larghezza vera è quella del segnaposto (stesso ingombro), al più 39,3 su 46 [letto design :894] | `test:client/StationLayoutTest:266-294` |
| `client/HudLayout.java:288-297` | rettangoli stilizzati | non legati alla geometria. In `test:client/HudLayoutTest:74-75` i due numeri del braccio del pesante, 95 e 85, sono già quelli della geometria vera | `groupAvoidsTheHeavyArm` `:129` |
| `client/TierPalette.java:13`, `:15` | 0x8A6F52 e 0x4A4F55 | uguali alle tinte "rottame" con cui il pacchetto ha fatto l'anteprima [letto `pacchetto:strumenti/genera.py:1897-1900`] | `test:client/TierPaletteTest` |
| `client/ExoframeEntityRenderer.java:39`, `:41` | ombra 0,5; `TEXTURE` è sempre `exoframe.png` | l'ombra è uguale per le due corporature. `TEXTURE` serve solo a `getTextureLocation` (`:78-80`), che il disegno della tuta (`:63-75`) non usa: per il pesante è la texture sbagliata, ma senza effetto [letto] | nessun test |
| `compat/impl/client/SuitModel.java:20`, `:26-33` | geometria e atlante per corporatura; animazione comune | percorsi uguali: il contenuto cambia, il codice no | il client non trova il file e scrive nel log |
| `compat/impl/client/SuitRendererImpl.java:92-97` (`glowTexture`) | maschera per corporatura | uguale | `test:art/GlowMaskTest` |
| `compat/impl/client/SuitRendererImpl.java:236` (`UNLIT_COLOR`) | 0x383838, uno per le due corporature | resta, ma i numeri del Javadoc `:231-234` non valgono più per il pesante: §3.2 | `luci-giorno` e `luci-buio` di `m4p2_shots.sh` |
| `compat/client/SuitBoneRules.java:46-158`, `compat/SuitBones.java:26-80` | 86 nomi di ossa; stati, regioni, decalcomanie | le 86 ossa vere hanno gli stessi nomi, padri, perni e ordine [misurato: `regole.py`] | `SuitBonesTest`, `SuitBoneRulesTest`; un osso mancante nel gioco si salta e si avvisa una volta (`SuitRendererImpl.java:150-160`) |
| `frame/SuitSize.java:145-154` (culling) | 0,8 per lato oltre il riquadro | uguale: stesso ingombro | test in mondo |

I mixin della mod (dimensioni, visuale, mano, culling, corsa, disegno del giocatore) non leggono la geometria [letto].

### 1.3 Quello che nessuno legge

`identifier` e i tre `visible_bounds_*` del JSON non li legge né GeckoLib 4.8.4 né 4.9.3, che prendono solo `texture_width` e `texture_height` [bytecode, `BakedModelFactory$Builtin`]. Nella mod l'identificatore lo leggono due test (`test:art/HeavyPlaceholderGeometryTest:220`, `test:art/ExoframeGeometryTest:100`). Il pacchetto scrive `geometry.exoframe_pesante` e limiti 3/3/[0; 1,25; 0]; il segnaposto `geometry.exoframe_heavy` e 4/6/[0; 3; 0].

### 1.4 Testi che dicono "segnaposto" e diventano falsi

- Javadoc: `compat/impl/client/SuitRendererImpl.java:231-234`; `test:art/GlowMaskTest:19` e `:37` (nome dello script); `test:client/PilotPoseTest:38` e `:202`; `test:client/FirstPersonArmTest:49`.
- Strumenti: `tools/check_art.sh:7`, `:61-65`; `tools/README.md:4`, `:16`, `:69`; `tools/art/README.md:359-391`; `tools/client/m4p1_shots.sh:7`, `:189` (cita `HeavyPlaceholderGeometryTest` per nome), `:350`, `:407-416`; `tools/client/README.md:242-253`.
- Documenti: `README.md:31` (nomina `heavy_placeholder.py`); `docs/compat.md:210` (dice che nel segnaposto si accende la sola faccia dietro della cella) e `:217` (2672 facce e 64 accese: §4.3); `docs/arte/README.md`, che non ha ancora una sezione sul pesante.

## 2. I test

### 2.1 La geometria vera in numeri

| | Telaio di oggi | Segnaposto | Vera |
|---|---|---|---|
| cubi nel file (telaio / per stato / decalcomanie) | 1238 (276/240/2) | 287 (45/60/2) | 1527 (257/317/2) |
| facce nel file (telaio / per stato / decalcomanie) | 6349 (1447/1225/2) | 1722 (270/360/12) | 7365 (1311/1513/2) |
| cubi ruotati | 0 | 0 | 116: 20 nel telaio, 24 per stato |
| identificatore | `geometry.exoframe` | `geometry.exoframe_heavy` | `geometry.exoframe_pesante` |

[misurato: `regole.py`, `formato.py`]

- **I cubi ruotati**, per osso: `frameBody` 4, ogni braccio del telaio 4, ogni gamba del telaio 4; per stato: `pieceHelmet_p1` 2, `pieceHelmet_p2` 6, `pieceTorso_p2` 6, ogni gamba `p2` 5. Ognuno gira su un solo asse (60 su x, 56 su z), nessun osso è ruotato, e **ognuno ha il perno nel proprio centro**, con scarto massimo 0,00005 px [misurato: `perni.py`].
- **Stati**: i quattro stati di un pezzo hanno gli stessi cubi, e ogni faccia dello stato k è quella dello stato 0 spostata di 192k righe: 4539 facce su 4539. Nel telaio di oggi vale lo stesso con 96k: 3675 su 3675.
- **Ingombro con le rotazioni applicate**: uguale alla tabella di §4.5 (`ENVELOPES`, `test:art/HeavyPlaceholderGeometryTest:63-86`) entro 0,001 px, per ogni osso e ogni stato.
- **Specchio**: 27 coppie d'ossa su 28 combaciano entro 0,0001. Nella ventottesima, `frameRightArm` e `frameLeftArm`, i cubi ruotati 26 e 27 differiscono di 0,0001 px per l'arrotondamento del file.
- Quattro cubi non hanno facce: `pieceTorso_s*_p1` numero 15, del tutto sepolto. GeckoLib li legge senza errori sulle due versioni [misurato: caricamento fuori dal gioco, `java/Cottura.java`].
- Lato delle toppe: 4 texel per pixel del modello, arrotondati. Fanno eccezione le due decalcomanie (14 texel su 2 e 2,25 px).

### 2.2 `HeavyPlaceholderGeometryTest`, prova per prova

Risultato delle stesse regole, trascritte in Python, sui file veri [misurato: `junit_vera.py`].

| Prova | Esito | Numeri veri | Che cosa diventa |
|---|---|---|---|
| caricamento della classe `:220` | **cade tutta** se l'identificatore resta quello del pacchetto | | il generatore scrive `geometry.exoframe_heavy` |
| `bonesAreTheModsWithTheirPivotsAndNoRotation` `:233` | cade: 116 cubi ruotati | 86 ossa giuste, nessuna ruotata | resta per le ossa; per i cubi, regola nuova (§2.4) |
| `atlasIs1024AndEveryUvStaysInside` `:247` | passa | | resta |
| `stateCopiesShareGeometry` `:279` | cade: 48 ossa, perché confronta anche le UV | cubi uguali 54 su 54; UV +192 righe per stato | regola nuova: stessi cubi, UV spostate di 192k |
| `leftAndRightAreMirrored` `:300` | cade: 1 coppia, 0,0001 px | 27 su 28 | la chiave arrotonda a 0,001 invece di 0,0001 (`:725-731`) |
| `everyBoneFillsItsEnvelopeExceptTheVoids` `:338` | cade: 32 scatole fuori e 30 lati non toccati, se si ignorano le rotazioni | con le rotazioni tutto torna entro 0,001 | l'ingombro resta, con le rotazioni; sparisce la regola "le scatole riempiono tutto", con le eccezioni del segnaposto (`:99-105`, `:149-203`, `:208`) |
| `cellFaceIsLitAndOpenFromBehind` `:388` | cade: dietro la cella ci sono sei lamelle | cubo della cella `frameBody` 22, faccia a (357, 25) 14x6, 84 texel accesi su 84 | resta, e ammette solo le sei lamelle: x ±0,25..0,5, ±0,75..1, ±1,25..1,5, y 17,5..19, z 3..3,25 (cubi 23-28) |
| `handIsTheTwelveCubesOfThePackage` `:431` | cade per un pezzo che tocca la mano | i 12 cubi sono quelli, nessuno ruotato. `pieceRightArm_s*_p2` numero 6, [−8,5; 12,75; −1,75] .. [−5,75; 13,75; −1,5], entra nel cubo del pollice | resta per i 12 cubi; la regola sui pezzi ammette quel cubo, in ogni stato e a specchio |
| `forearmIsNoWiderThanTheRealOne` `:480` | cade per due cubi `n` | [−9,5; 14,75; −2,75] .. [−8,75; 15,5; −1,75] e [−7,5; 15; −2,25] .. [−7; 15,5; −2] | il davanti dei pezzi torna a z −2,75 e l'eccezione su `n` sparisce |
| `cockpitIsEmptyAndTheWindowOpen` `:520` | cade nelle due metà | sotto | regole nuove |

- **L'abitacolo.** Senza rotazioni cadono 16 cubi; con le rotazioni ne restano 8, `pieceTorso_s*_p2` numeri 11 e 12, che entrano di 0,147 px negli angoli in alto. Con il soffitto a 22,75 invece di 23, o con la mezza larghezza a 2,4, non entra nulla [misurato: `abitacolo.py`].
- **La finestra.** La attraversano quattro cubi di `frameBody`: la barra 0 (y 21,5..22,25), la barra 1 (y 18,25..19), i montanti 2 e 3 (x ±1,75..2,25, y 19..21,5). Guardando dritto, a telaio nudo restano liberi 17,75 px² contro i 27,0 del segnaposto (66 %). Con il torso è chiusa del tutto, dall'unione dei cubi e non da uno solo: la regola "un cubo di `p1` copre tutta la finestra" cade. Non bastano nemmeno tutti i cubi di `p1`: ne resta aperta una striscia di 2,25 px² (y 16,5..17), che chiudono quelli di `p2`.

### 2.3 Gli altri test

**Leggono i file del pesante, e passano senza toccarli** [misurato: `junit_vera.py`]:

- `GlowMaskTest`: è già per corporatura (`PAIRS` `:36-37`). Con la cella 128 texel accesi, alfa solo 0 o 255, colori uguali all'atlante, che sotto è opaco. Cambia solo il nome dello script.
- `PilotPoseTest:208-230`: il taglio a y 14,25 prende esattamente i 12 cubi (il primo escluso finisce a 14,5). `handCubes` (`:263-291`) ignora le rotazioni, ma nella mano non ce ne sono; un'asserzione che lo dica eviterebbe un falso verde se il generatore un giorno ruotasse un dito.
- `FirstPersonArmTest:53-63`.

**Leggono solo il telaio di oggi**: `ExoframeGeometryTest` (`:41-42`) e `SuitScaleTest` (`:27`). Nessun effetto. `ExoframeGeometryTest` vieta i cubi ruotati nel telaio (`:152`) e vuole l'atlante a 512 (`:400-401`): sono giusti per il telaio di oggi e possono restare così.

**Hanno solo numeri scritti, e non si accorgono di nulla**: `BuildLookTest`, `FrameBuildTest`, `ClickZonesTest`, `HeavyReachTest`, `SuitFovTest`, `HudLayoutTest`, `StationLayoutTest`, `TierPaletteTest`, `SuitViewTest`, `SuitRendererImplTest`. Buono a sapersi: nessun test lega l'altezza del modello ai 4,95 del riquadro né gli occhi del modello ai 4,455 della visuale. Con la geometria vera i numeri tornano (28 px = 4,92; fessura 4,439-4,570), ma lo dice solo questo conto.

### 2.4 Le regole della geometria vera, con i numeri

Quelle che oggi valgono solo per il telaio (`ExoframeGeometryTest`) e che il pesante deve avere sono segnate con (*).

1. **Ossa**: 86, stessi nomi, padri, perni e ordine del telaio di oggi; nessuna ruotata.
2. **Cubi ruotati**: solo nelle ossa di §2.1 e con quei numeri; un asse solo; perno al centro del cubo (0,001); fra destra e sinistra l'angolo su x è uguale e quello su z è opposto.
3. **Il segno dell'angolo.** L'ingombro non lo prova: con i segni invertiti tutti gli scarti sono 0 [misurato: `segno.py`]. Nelle coordinate del file un cubo gira di (−rx, +ry, −rz) attorno al perno. Nel test vanno quindi due *vertici* scritti a mano, uno per asse, che col segno sbagliato cadono [misurato: `vertici.py`]:

   | Cubo | Rotazione | Vertice nel file (x min, y max, z min) | Dove va | Col segno sbagliato |
   |---|---|---|---|---|
   | `pieceTorso_s0_p2` 7 | [0; 0; −28,0725] | (−6,5294; 24,3676; −4,125) | (−6,75; 23,25; −4,125) | (−5,8088; 25,25; −4,125) |
   | `frameRightArm` 32 | [150,6422; 0; 0] | (−9,25; 23,1621; 1,2563) | (−9,25; 20,6161; 1,3394) | (−9,25; 20,9838; 2,5769) |

   Il primo dice in numeri che la spalla scende verso l'esterno.
4. **Ingombro**: la tabella `ENVELOPES`, con le rotazioni, tolleranza 0,001.
5. **Stati**: stessi cubi; UV dello stato k = stato 0 + 192k righe. (*) nel telaio di oggi il confronto è solo sui cubi.
6. **Regioni dell'atlante** (*): telaio righe 0-223 (usate 0-44), decalcomanie 224-255 (usate 224-237), stato s dalle righe 256 + 192s (usate le prime 67). È la disposizione di oggi raddoppiata.
7. **Toppe** (*): ogni rettangolo è di una faccia sola o di una coppia specchiata, e nessuno si sovrappone a un altro. Sul file vero: 4763 toppe, 2602 usate due volte e 2161 una; area 191 483 texel, uguale ai texel coperti [misurato: `atlante.py`, `varie.py`].
8. **Decalcomanie** (*): spesse 0,25, tutte trasparenti, 14x14 texel a (0, 224) e (14, 224). Torso: origine [−2,5; 20,25; −5,25], lati [2; 2; 0,25]. Braccio sinistro: [8; 20,25; −1,5], [0,25; 2,25; 2,25].
9. **Cella, mano, avambraccio, abitacolo, finestra**: §2.2.
10. **Dove sta la luce**: nessun texel acceso su cubi ruotati, su ossa `p1`, `p2` o `decal`. Vero sul file del pacchetto; è la forma permanente della scoperta dello spike 1 (0 su 128).

## 3. Le luci

### 3.1 Che cosa è acceso

128 texel nella maschera: 44 del pacchetto (26 di spie e sensore, 18 di occhi nei quattro stati) più 84 della cella. Su una tuta armata sono 128 anche quelli disegnati, per caso: 84 della cella, 34 di spie e sensore e 10 degli occhi, perché le coppie specchiate usano la stessa toppa [misurato: `accese.py`].

| Luce | Osso, cubo, faccia | Texel per faccia | Colore | Si vede, tuta armata | Si vede, telaio nudo |
|---|---|---|---|---|---|
| cella | `frameBody` 22, dietro | 84 | R 159-239, G 24-73, B 14-35, media (199, 48, 25) | 48 su 84, fra le lamelle | 48 su 84 |
| occhi | `pieceHelmet_s*_n` 0-5, davanti | 2, 2 e 1 per lato; stato 3: 2 e 1 | bianco-azzurro (225, 240, 255); stati 1-3 ×0,91, 0,82, 0,70 | tutti e 10, ma dentro una fessura | non ci sono |
| sensore | `frameHead` 1, davanti | 2 | (230, 50, 30) | no: coperto dagli occhi 2 e 3 | sì |
| spie del petto | `frameBody` 77 e 78, davanti | 4 e 4 | (215, 47, 28)..(230, 50, 30) | no: coperte da `pieceTorso_p1` 39 | sì |
| spie delle spalle | `frameBody` 71 e 72, ai lati | 4 e 4 | (186, 40, 24) | mai | mai: coperte dai cubi 5 e 4 dello stesso osso |
| spie dei gomiti | `frame…Arm` 11, fuori | 4 e 4 | (143, 31, 19) | mai | mai: coperte dal cubo 10 dello stesso osso |
| spie delle gambe | `frame…Leg` 20, fuori | 4 e 4 | (201, 44, 26)..(220, 48, 29) | no: coperte da `piece…Leg_p1` 23 | sì |

La visibilità è un tracciato da 45 direzioni [misurato: `dove.py`]. La faccia del sensore sta sullo stesso piano (z −2) di quattro cubi `p2` dell'elmo: se gli occhi non le stessero davanti di 0,25 px, la passata delle luci la ridisegnerebbe sopra l'elmo [misurato: `complanari.py`]. Chi sposta gli occhi lo tenga presente.

### 3.2 Quanto diventano scure

Pixel spento = texel × 56/255 × luce della faccia × luce del posto. La luce della faccia vale 1 su una faccia orizzontale in su, 0,74 davanti e dietro, 0,50 di lato, al più 0,83 nell'interfaccia [bytecode, `Lighting` e `light.glsl`; calcolato]. La luce del posto è 251/255 di giorno all'aperto e al più 252/255. Nel client si è misurato 0,73 di giorno, cioè 0,74 × 251/255: (200, 30, 20) → (146, 22, 15).
`luci` conta un pixel se R > 0,2 (cioè da 52), G < 0,45 R e B < 0,45 R [letto `tools/client/arm_measure.sh:133-136`].

| Texel accesi | Spenti, faccia in su, luce piena | Spenti, dietro o davanti di giorno | Contano accesi | Contano spenti |
|---|---|---|---|---|
| spie, sensore: (143, 31, 19) .. (230, 50, 30) | (31, 7, 4) .. (50, 11, 7) | (23, 5, 3) .. (37, 8, 5) | 26 su 26 | **0** |
| cella: (159, 24, 14) .. (239, 73, 35) | (35, 5, 3) .. (52, 16, 8) | (25, 4, 2) .. (38, 12, 6) | 84 su 84 | **1** in su (R 239), **0** sulla faccia verticale |
| occhi del pacchetto, stati 0-3 | (49, 52, 55) .. (35, 37, 39) | (36, 38, 41) .. (25, 27, 29) | 0 | 0; per la misura `chiari` quelli degli stati 0-2 contano ancora, su una faccia in su |
| occhi rossi (255, 40, 32), stati 0-3 | (55, 9, 7), (50, 8, 6), (45, 7, 6), (39, 6, 5) | (41, 6, 5), (37, 6, 5), (33, 5, 4), (29, 4, 4) | 18 su 18 | in su i **5** dello stato 0, **0** sulla faccia verticale |

[calcolato: `fatti-b:limiti.py`, `fatti-b:tabelle.py`]

- **Quando un rosso spento conta.** 51 non conta, 52 sì. Su una faccia verticale mai, nemmeno R 255 (41). Su una faccia rivolta del tutto in su, da R 239 di giorno e da 238 con la luce piena [calcolato: 239 × 56/255 × 251/255 = 51,7]. Un rosso con R 230 non conta mai; R 255 conta se la faccia riceve almeno 0,93, cioè se chi porta la tuta guarda in su di 30 gradi o più.
- **Fin dove si può schiarire il colore spento** con zero texel contati su una faccia in su: 0x39 per le spie, 0x37 per la cella, 0x34 per gli occhi (255, 40, 32). Sulla faccia verticale, quella degli scatti: 0x4E, 0x4B e 0x46. Con 0x3A e la luce piena contano, in su, 6 texel di spie, 3 di cella e 10 di occhi. Il design dice che si può arrivare a 0x3A: vale solo per la maschera del segnaposto e del telaio di oggi (§7).
- La cella con la faccia in su si ha solo a nuoto o carponi [dedotto]. Accovacciati il busto si piega di 28,6 gradi, la luce della faccia è al più 0,93 e non conta nessun texel [calcolato].

### 3.3 Gli occhi rossi

- **Il rosso** è (255, 40, 32) (ruling M4p3-5), più netto di quello delle spie e del sensore, (230, 50, 30). Conta acceso in ogni stato, e spento solo nello stato 0 con la testa in su di almeno 30 gradi (§3.2).
- **Gli occhi rotti.** Nello stato 3 il generatore prende la prima metà dei texel degli occhi, li moltiplica per 0,45 e li toglie dalla maschera [letto `pacchetto:strumenti/genera.py:1881-1891`]. Sono i texel (346, 898) e (347, 898), cioè i cubi 0 e 1: due occhi su sei.
  - Nel pacchetto sono (71, 76, 81). In rosso diventano (81, 13, 10): 255 × 0,703 × 0,45.
  - Non stando nella maschera non si spengono: la passata scura non li tocca. A luci spente un occhio sano vale (39, 6, 5) e uno rotto (81, 13, 10): il rotto brilla il doppio.
  - `luci` li conta di giorno e nell'anteprima, con o senza cella: 56 pixel in `22x4+469+271` all'altezza della visiera a 5 blocchi, 72 a 4.
  - Il telaio di oggi ha già la risposta: la spia morta è (48, 18, 14) [letto `tools/art/paint.py:508`], sotto la soglia e scura quanto una spenta.
- **Da dove si vedono** (testa dritta, a 5 blocchi, mirando gli occhi, in pixel) [calcolato: `fatti-b:tabelle.py`]:

  | Altezza degli occhi di chi guarda | 3,0 | 3,5 | 4,0 | 4,5 | 5,0 | 5,5 | 6,0 | 7,0 |
  |---|---|---|---|---|---|---|---|---|
  | pixel | 0 | 36 | 88 | 116 | 116 | 94 | 44 | 30 |

  I conti vanno a scatti con il beccheggio di chi guarda: a 3,5 blocchi sono 36 o 48, a 5 sono 102 o 116. Da terra: 0 fino a 5 blocchi, da 0 a 10 fra 6 e 32, anche questi a scatti; con la testa della tuta in giù di 20 gradi 18 a 5 blocchi, 38 a 6, 44 a 8, 26 a 10. Girando attorno alla testa, all'altezza della visiera: 116 di fronte, 81-89 a 15 gradi, 23 a 30, 8 a 45, nulla da 60.

### 3.4 Gli anelli color rame

Il telaio vero ha due anelli arancioni in ogni avambraccio, `frame…Arm` 13 (polso, y 13,75) e 14 (gomito, y 18), più un texel del cubo 7. Diciannove texel, 18 degli anelli e quello del cubo 7, per esempio (150, 66, 0) e (139, 62, 0), rispettano la regola di `luci` senza essere luci [misurato: `rossi.py`]. Nel telaio di oggi i texel così sono 0.

- Dalla camera degli scatti `cella-*`, di giorno, `luci` ne conta **78** in `234x58+363+249`, uguali a luci accese e spente, e gli stessi su 1.20.1 e 1.21.1: è il conto con la luce misurata di giorno, 251/255 [calcolato: `fatti-b:rame2.py`]. Il numero sta sul filo: con un livello di arrotondamento in più o in meno andrebbe da 14 a 98.
- Di fronte, all'altezza della visiera a 5 blocchi: da 58 a 132 secondo dove si mira. Di fianco: 24.
- Al buio sono neri e non contano.

### 3.5 Che cosa succede ai controlli del client

| Controllo | Con la grafica vera | Rimedio |
|---|---|---|
| `cella` (`m4p1_shots.sh:728-742`), riquadro | al buio 586 pixel in **50x20**+455+229: l'ultima riga è la 248, l'ultima di `CELL_RECT` `66x28+447+221`. Passa, senza margine | rimisurare: allargato di 8 per lato viene `66x36+447+221`; la metà di 586 è 290 (`CELL_MIN`, oggi 300, passa) |
| `cella`, buio contro giorno | **cade**: giorno 586 + 78 di rame = 664 in `234x78+363+229`; scarto 78 contro 33 ammessi (giorno / 20) | misurare `luci` di giorno dentro `CELL_RECT`, che lo strumento sa già fare; al buio resta su tutto lo scatto, così prova anche che non si accende altro |
| `luci-giorno`, `luci-buio` (`m4p2_shots.sh:324-332`) | passano: spento 0 in `CELL_RECT`; acceso 586, con il riquadro senza margine come sopra | il nuovo `CELL_RECT`; il rame non cambia fra acceso e spento |
| occhi (da scrivere, `m4p3_shots.sh`) | da un osservatore con gli occhi a 4,5, a 5 blocchi: 116 pixel in `44x11+458+264`; stato 3: 60 in `44x7+458+264` | contare in un riquadro sulla testa, non su tutto lo scatto: di giorno il rame aggiunge da 58 a 132 pixel |
| spie (da scrivere) | sulla tuta armata 0. Telaio nudo da terra a 5 blocchi: di fronte 99-144 pixel secondo la mira (sensore 18-24, petto 81-120), di fianco 39-52 (gamba) | si guardano solo sul telaio nudo |

La cella vista a 45 gradi, a 5 blocchi: una cinquantina di pixel (circa 88 con il segnaposto).

Altre soglie da rimisurare, tutte tarate sul segnaposto: `SIL_RECT`, `WORN_RECT`, `WINDOW_RECT`, `ARM_RECT` e `SAME_FACTOR` in `m4p1_shots.sh`; `PREVIEW_RECT`, `PREVIEW_MIN` e `ROT_MIN` in `m4p2_shots.sh`. `PILOT_MIN` (4430) regge solo con la telecamera a 4 blocchi, dove il pilota dalla finestra vera fa circa 6230 pixel (6166 nello spike 3, design §10.3); con quella a 6 di `camera.md` ne fa circa 2450, e va rimisurato [calcolato: `fatti-b:finestra.py`]. I valori attesi stanno in `prove.md` §1.

## 4. Il costo

### 4.1 Byte

| File | Byte | Nel jar (compresso) |
|---|---|---|
| geometria di oggi | 596 554 | 46 105 |
| geometria del segnaposto | 157 468 | 3 477 |
| geometria vera, com'è nel pacchetto | 1 367 062 | 68 445 |
| **geometria vera, scritta da `exo.dumps_json`** | **711 702** (16 923 righe) | **52 620** |
| la stessa su una riga sola | 395 869 | 42 475 |
| atlante vero, scritto da `exo.write_png` | 264 704 | 256 407 |
| maschera vera con la cella | 4 609 | 627 |

[misurato: `pesi.py`. La compressione è la stessa di Gradle: per i file di oggi ridà i byte del jar.] La geometria riscritta e riletta è uguale a quella del pacchetto.

- I tre file del pesante nel jar passano da 3 778 a 309 654 byte: **+305 876 per jar, +25,8 %** di 1 184 915 (1.20.1-fabric; gli altri tre jar sono entro l'1,1 %).
- La PNG del pacchetto, copiata com'è, fallirebbe `tools/art/compare_png.py` contro quella scritta da `exo.write_png`: ha filtri misti, e il confronto è sui dati decompressi, che comprendono il byte del filtro. I suoi cinque blocchi IDAT invece sono ammessi [letto `tools/art/compare_png.py:60-67`]. Va riscritta.
- Memoria video: 4 194 304 byte per l'atlante e altrettanti per la maschera, contro 1 048 576 e 1 048 576 del telaio di oggi [calcolato: lato² × 4]. Non è un costo nuovo: il segnaposto è già a 1024.

### 4.2 Caricamento

Tempo di processore, un nucleo, le classi vere di GeckoLib fuori dal gioco: prima volta / a regime, in millisecondi [misurato: `java/Cottura.java`].

| | Oggi | Segnaposto | Vera | File del pacchetto |
|---|---|---|---|---|
| 4.8.4 | 436 / 15,1 | 357 / 3,8 | 415 / 18,2 | 399 / 17,1 |
| 4.9.3 | 440 / 16,7 | 379 / 5,7 | 458 / 21,4 | 566 / 25,5 |

Cioè come la geometria di oggi, circa 15 ms in più del segnaposto. GeckoLib legge e prepara le geometrie sui thread di fondo del ricaricamento, e sul thread del gioco mette solo le mappe [bytecode]. L'atlante si decodifica e si carica al primo disegno [dedotto, non misurato].

### 4.3 Facce disegnate per tuta armata

| | Oggi | Segnaposto | Vera |
|---|---|---|---|
| facce della tuta (cubi) | 2672 (516) | 630 (105) | 2824 (574) |
| facce con texel accesi | 64 | 1 | 16 (14 nello stato 3) |
| tuta più passata delle luci | 5344 | 1260 | **5648 (+5,7 % su oggi)** |
| telaio nudo, tuta più luci | 2894 | 540 | 2622 |

[misurato: `pesi.py`] La mappa della memoria e il design M4 §16 danno la soglia: se con venti telai i fotogrammi calano di almeno un quinto, il filtro dei cubi è il primo compito della parte dopo. Il risultato di quella misura sul PC del proprietario non è scritto in nessun documento.

### 4.4 Saltare i cubi senza texel accesi (decisione 6 di M4 §16)

| Passata delle luci | Oggi | Vera |
|---|---|---|
| tutto, come ora | 2672 | 2824 |
| solo le ossa con una luce | 971 | 1317 |
| **solo i cubi con una luce** | **64** | **64** (62 nello stato 3) |
| tuta più luci, con l'ultima riga | 2736 (−48,8 %) | 2888 (−48,9 %) |

- **Dove.** In `SuitRendererImpl`, non nello strato: `GlowLayer.render` chiama `reRender`, che ripassa per `renderCubesOfBone` e `renderCube` del renderer. `GeoArmorRenderer` non ridefinisce nessuno dei due; `DyeableGeoArmorRenderer` ridefinisce solo `renderCubesOfBone`, per moltiplicare il colore [bytecode].
- **Come.** Un campo `Set<GeoCube> only` (nullo = tutti); una ridefinizione di `renderCube` che chiama `super` solo se `only` è nullo o contiene il cubo; `GlowLayer.render` lo riempie prima di `reRender` e lo azzera in un `finally`. Mai con `setHidden`, come vuole M4 §16.
- **Una differenza fra le versioni**, quindi una condizione di Stonecutter: `renderCube` finisce con quattro `float` in 4.8.4 e con un `int` in 4.9.3 [bytecode].
- **L'insieme** si calcola una volta per modello caricato: per ogni quadrilatero si guarda se nel suo rettangolo la maschera ha un texel opaco. Meglio un insieme per identità (`Collections.newSetFromMap(new IdentityHashMap<>())`): `GeoCube` è un record con dentro un array, quindi l'uguaglianza è già per istanza, ma il suo `hashCode` rifarebbe il conto su tutti i campi a ogni cubo di ogni fotogramma [bytecode]. Si rifà quando il ricaricamento delle risorse dà un modello nuovo. Se la lettura della maschera fallisce si avvisa una volta e si disegna tutto.
- **Quanto.** Circa 75 righe di codice, 110 con i Javadoc, più un JUnit di circa 60 che prepara i file committati fuori dal gioco. Un prototipo fuori dal repository trova 24 cubi su 1238 oggi, 1 su 287 nel segnaposto e 32 su 1527 nella geometria vera, in 14-45 ms, una volta per ricaricamento.

## 5. Gli stati, le decalcomanie, le due zone di colore

- **Stati.** Ogni pezzo ha tre ossa per stato, `piece<Slot>_s<0-3>_<p1|p2|n>`. `SuitView.visualState` (`compat/client/SuitView.java:72-79`) dà 0 integro, 1 danneggiato, 2 critico, 3 rotto; `SuitBoneRules.visible` (`:89-103`) mostra solo le ossa dello stato del pezzo montato. Il gioco non mescola e non dipinge nulla: **l'usura è tutta nell'atlante**.
- **Le due zone.** `SuitBoneRules.rgb` (`:147-158`) dà il colore primario alle ossa `p1`, il secondario alle `p2`, bianco a `n` e al telaio; GeckoLib moltiplica i texel per quel colore. Quindi `p1` e `p2` devono essere grigi.
- **Decalcomanie.** `pieceTorso_decal` e `pieceLeftArm_decal`, sempre nascoste (`SuitBoneRules.visible`), trasparenti nell'atlante, riservate a M5.

**L'atlante vero ha già tutto quello che serve** [misurato: `zone.py`]:

| Luminosità media, stati 0 / 1 / 2 / 3 | Vera | Oggi |
|---|---|---|
| `p1` | 168 / 134 / 100 / 56 | 131 / 102 / 74 / 40 |
| `p2` | 178 / 142 / 106 / 59 | 137 / 105 / 76 / 41 |
| `n` | 48 / 43 / 39 / 33 | 56 / 44 / 34 / 26 |

- I grigi veri sono (g, g, g − 2) in ogni texel di `p1` e `p2`; quelli di oggi hanno scarti fino a 7. La luminosità cala a ogni stato, come vuole la regola di `tools/art/README.md:215-240`. Alfa solo 0 o 255.
- **Con gli stessi colori il pesante è più chiaro di circa il 30 %** del telaio di oggi (168 contro 131 e 178 contro 137). Accanto si vedrà. È l'aspetto dell'anteprima "rottame" approvata, che usa le stesse due tinte.
- Le zone non hanno le stesse proporzioni: texel per stato `p1` 27 659, `p2` 12 531, `n` 684 (oggi 15 724, 2 442, 566). **Le gambe del pesante hanno cubi `p2`** (20 per gamba), quelle di oggi no: serve alla 4b-2, che decide le regioni da dipingere (design :524).
- Che cosa cambia rispetto al pacchetto: la cella accesa (atlante e maschera), gli occhi rossi nei quattro stati, gli occhi rotti (§3.3). Nient'altro.

## 6. Che cosa è in comune con il telaio di oggi, e chi lo guarda

| In comune | Che cosa si romperebbe per il telaio di oggi | Chi se ne accorge |
|---|---|---|
| `SuitRendererImpl`, `GlowLayer`, `UNLIT_COLOR` | luci, visibilità, colori | `SuitRendererImplTest` (3 prove, solo la testa); `m4d_shots.sh`; `luci-*` di `m4p2_shots.sh` |
| `SuitBoneRules`, `SuitBones` | stati, zone, prima persona | `SuitBonesTest`, `SuitBoneRulesTest` (86 ossa, stati, colori, braccio), `ExoframeGeometryTest:163` |
| `SuitView`, `SuitModel`, `SuitModelItem` | corporatura sbagliata | `SuitViewTest` |
| `SuitDraw`, `SuitPreview`, `SuitLayer`, `ExoframeEntityRenderer` | grandezza e posizione | `BuildLookTest`, `SuitScaleTest`; le sequenze del client |
| `PilotPose`, `FirstPersonArm` | pilota, oggetto in mano, braccio | `PilotPoseTest`, `FirstPersonArmTest`, `m3d_shots.sh` |
| `TierPalette` | colori di tutte e due | `TierPaletteTest` |
| `tools/art/exo.py` (`dumps_json`, `write_png`, `write_text`) | **i byte dei file di oggi** | `tools/check_art.sh`, nella CI |
| `arm_measure.sh`, `measure_lib.sh` | ogni sequenza | il `selftest` dello strumento |

- La sostituzione dei tre file non tocca nulla di questa tabella, tranne `exo.py` se il generatore del pesante ci aggiunge le rotazioni. In quel caso `check_art.sh` è la guardia: i file di oggi devono restare uguali byte per byte.
- `ExoframeGeometryTest` resta com'è. Un `HeavyGeometryTest` nuovo, al posto di `HeavyPlaceholderGeometryTest`, tiene le regole di §2.4 senza aprire eccezioni nel test del telaio di oggi.
- Il filtro dei cubi (§4.4) sarebbe invece codice comune: chiederebbe di rifare le sequenze di oggi.

## 7. Frasi sbagliate o vecchie

Design del pesante (`docs/superpowers/specs/2026-12-11-exoframe-pesante-design.md`):

- **:856** "fino a 0,23 la misura `luci` … non conta più acceso nessun texel delle due maschere", e **:956** "Nessun texel delle due maschere conta acceso fino a 0x3C … può arrivare a 0x3A". Vero per il segnaposto e il telaio di oggi. Con la maschera vera il limite su una faccia in su è 0x39 per le spie, 0x37 per la cella e 0x34 per gli occhi (255, 40, 32); su una faccia verticale 0x46. A 0x38 contano un texel della cella e i cinque degli occhi dello stato 0, solo su una faccia girata in su. Lo stesso vale per il Javadoc `SuitRendererImpl.java:231-234` ("Da 0,24 in su").
- **:956** "la cella del pesante piazzato 600": è il segnaposto. Vera: 586 in 50x20 dalla stessa camera.
- **:578** la cella vera 588 pixel in 50x21, e **:585** gli occhi "108 pixel di fronte, 3 a 45 gradi": sono del disegno dello spike, senza i 0,0028 blocchi di oggi. Con quelli 560 in 50x20 dalla stessa camera, 116 e 8 (§3.3).
- **:347** "la 4p-3 cambia solo i tre file e gli scatti di riferimento": cambiano anche un test intero, i testi di §1.4, `check_art.sh` e le soglie delle sequenze (lo dice già :527).
- **:501** "le luci al buio (la cella da dietro, gli occhi, le spie…)": sulla tuta armata le spie sono tutte coperte, e 16 texel su 34 (spalle e gomiti) non si vedono mai, nemmeno a telaio nudo.
- **:226** "Le luci sono sempre accese": superata da §12.8 (l'elenco delle sezioni superate, :746, la copre).
- **:224** occhi bianco-azzurri: superata dalla risposta a :239.
- **:218, :431, :499** `GlowMaskTest` "diventa per corporatura": lo è già (`:36-37`). E la regola del 512 legge solo il file di oggi: non deve diventare nulla.
- **:342** l'eccezione su `n` nell'avambraccio finisce con la grafica vera: i due cubi `n` arrivano a z −2,75.

Ricognizione del 10/12 (`docs/superpowers/specs/ricognizioni/2026-12-10-pesante.md`):

- **:38** "Nel codice la corporatura non c'è", con tutta la §3 su come portarla: c'è dalla 4p-1. I numeri di riga di §2.3 e §3.1 sono di prima.
- **:257** un solo strato luminoso con la maschera di oggi: ora ce n'è uno per corporatura.
- **:106** "Nelle PNG ci sono solo i blocchi IHDR, IDAT, IEND": vero, ma i filtri misti bastano a far fallire il confronto se il file si copia (§4.1).
- **:111-112** i 44 texel e i loro colori sono giusti; manca che 34 su 34 texel di spie e sensore sono coperti sulla tuta armata.

M4, `2026-11-19-m4-stazione-design.md:732`, e `docs/compat.md:217`: 2672 facce e 64 accese sono del solo telaio di oggi. Il pesante vero ne ha 2824 e 16.

## 8. Scelte per chi progetta

1. **Identificatore**: il generatore scrive `geometry.exoframe_heavy` e i limiti visibili del segnaposto. Il primo lo leggono solo i test, i secondi nessuno, e il cancello ammette già la differenza dell'identificatore (:498); quella dei limiti va aggiunta alla sua eccezione.
2. **Formato dei file**: `exo.dumps_json` ed `exo.write_png`, non la copia dei file del pacchetto. Metà dei byte, differenze leggibili, e `check_art.sh` confronta con quello che il generatore riscrive.
3. **Rosso degli occhi**: (255, 40, 32) (ruling M4p3-5). Contano accesi; da spenti contano solo con la testa in su di almeno 30 gradi, che nessuno scatto guarda. Fino a R 237 non conterebbero mai.
4. **Occhi rotti**: (48, 18, 14), la spia morta del telaio di oggi, non il rosso × 0,45. Altrimenti a luci spente l'occhio rotto è più acceso di quello sano. Si mostra nella stessa anteprima.
5. **Colore spento**: resta 0x383838. Non si schiarisce più: su una faccia girata in su il margine è già finito. Si riscrivono i numeri del Javadoc.
6. **Test della geometria**: `HeavyGeometryTest` al posto di `HeavyPlaceholderGeometryTest`, con le regole di §2.4; `ExoframeGeometryTest` non si tocca. Le eccezioni del segnaposto spariscono invece di moltiplicarsi.
7. **Specchio**: tolleranza 0,001 nella chiave, e non un ritocco della geometria, perché il cancello la vuole uguale al pacchetto cubo per cubo.
8. **Abitacolo**: soffitto della prova a 22,75. I due cubi che entrano di 0,147 px stanno negli angoli, lontani dalla testa del pilota; ritoccarli cambierebbe la forma approvata.
9. **Controllo `cella`**: di giorno `luci` si misura dentro `CELL_RECT`. Gli anelli di rame sono la pittura approvata, non un difetto da togliere.
10. **Occhi e spie negli scatti**: occhi da un osservatore con gli occhi a 4,5, a 5 blocchi, in un riquadro sulla testa; spie solo sul telaio nudo.
11. **Filtro dei cubi**: non in questa parte. Il pesante costa il 5,7 % di facce più del telaio di oggi; si fa solo se la misura con venti telai sul PC del proprietario passa la soglia. È codice comune e chiederebbe di rifare le sequenze di oggi.
12. **Le spie che non si vedono mai** (spalle e gomiti): restano. Toglierle non cambia nulla di visibile e fa differire l'atlante dal pacchetto.

## 9. Rischi

- `cella` cade appena entrano i file, per il rame, finché la misura di giorno resta su tutto lo scatto; `luci-giorno` e `luci-buio` passano, ma il fondo della cella è l'ultima riga di `CELL_RECT`. Con `cella` cadono `sagoma`, `criteri` e `mancino`, e con la telecamera a 6 blocchi anche `indossato` e `finestra` (`prove.md` §1.1).
- Un errore di segno nelle rotazioni passa tutti i controlli d'ingombro (§2.4, punto 3). Lo prende il confronto cubo per cubo con il pacchetto, ma solo finché il pacchetto c'è.
- Il proprietario ha chiesto gli occhi rossi, e da terra vicino alla tuta non li vedrà. Meglio dirglielo con l'anteprima.
- Accanto al telaio di oggi, con gli stessi colori, il pesante è circa il 30 % più chiaro.
- Ogni jar cresce di un quarto. L'atlante si decodifica al primo disegno, e ora sono 265 KB di PNG invece di 4: un possibile scatto la prima volta che si vede un pesante [dedotto].
- Venti pesanti sono 112 960 facce per fotogramma contro 106 880 di venti telai di oggi, e nemmeno quella misura ha un risultato scritto.

## 10. Non risolto

| Che cosa | L'osservazione che lo risolve |
|---|---|
| I fotogrammi al secondo con venti pesanti su una scheda video vera | la checklist sul PC del proprietario, prima con venti telai di oggi e poi con venti pesanti, stesso punto |
| Come si vedono gli occhi rossi e le spie spenti, di giorno e al buio (il conto dice che non contano, non che sembrano spenti) | due scatti nel client all'altezza della visiera, acceso e spento, con la maschera vera |
| Quanti pixel di rame conta davvero `luci` di giorno: attesi 78, e 664 in tutto lo scatto | `arm_measure.sh luci` sul primo `cella-giorno` con la grafica vera |
| Se nel client da terra si vedono gli occhi quando chi indossa la tuta guarda in giù di 20 gradi: attesi 18 pixel a 5 blocchi, 44 a 8 | uno scatto da terra a 8 blocchi, con chi indossa il pesante a beccheggio 20 |
| Quanto dura il primo caricamento dell'atlante da 1024 | il tempo del primo fotogramma con un pesante, nel client di sviluppo |
