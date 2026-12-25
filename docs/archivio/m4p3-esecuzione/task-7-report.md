# Task 7 — La grafica nel gioco: rapporto

Checkout `<scratchpad>/m4p3/nel-gioco`, ramo `m4p3-nel-gioco`.
BASE di partenza: `04f51aa74070129ac39d7f3f1050b8f58dc3155d`.
**BASE nuova, da cui parte la revisione: `c1d6005668f4119e07273543d2a47295b5b6a026`** (`git merge --ff-only` di
`m4p3-arte`, con i commit fcf3c37, 23df0cd e c1d6005; nessuno dei miei file toccato). Con i controlli dentro, `heavy.py`
scrive tre file uguali byte per byte a quelli che avevo già messo nel gioco.

**Stato: finito.** Un commit solo, firmato, non spinto: `b022054c4c27d970759f59528a23a2d8fd9951d0`, "la grafica vera del
pesante nel gioco, al posto del segnaposto". 514 JUnit e 316 test in mondo su ognuna delle quattro varianti, tutti i
controlli verdi, `m4p2` tutto OK, in `m4p1` i sei KO annunciati e solo quelli.

Le prove citate stanno in `task-7-prove/`.

## 1. Che cosa c'è

- **I tre file del gioco**, scritti da `python3 -I tools/art/heavy.py --out src/main/resources/assets/redstone_exoframes`:
  `atlante 3f9fa27f174102e5`, `maschera 6de9c9050a11c682`, `ossa 084f9a230016c2fd`, cioè le impronte del passo 6.
- **Via il segnaposto**: `tools/art/heavy_placeholder.py` e `test/art/HeavyPlaceholderGeometryTest`.
- **`test/art/HeavyGeometryTest`** (nuovo): le tredici prove del brief, con i loro nomi.
- **`GlowMaskTest.brokenEyesAreNotRed`** (nuova), sulle due coppie atlante/maschera: nessun texel dell'elmo fuori dalla
  maschera è rosso per la regola di `luci`. Il messaggio elenca i texel.
- **`PilotPoseTest.heavyGripFallsInsideTheHeavyHand`**: l'aiuto `handCubes`, che è di tutte le prove sulla mano, rifiuta
  un cubo ruotato.
- **`tools/check_art.sh`**: un blocco solo per il pesante. Rifà i tre file con `heavy.py`, ne mostra sempre le tre
  impronte e li confronta con quelli committati. Le impronte scritte nello script non ci sono più.
- **`SuitScaleTest.heavyMatchesTheArtGenerator`** (nuova): `SUIT_SCALE` e `PILOT_LIFT_PX` di `heavy_design/checks.py`
  sono la scala e il sollevamento di `BuildLook.HEAVY`. Legge con la stessa espressione di `matchesTheArtGenerator`, ora
  in un aiuto comune, `constantIn`.
- **Testi**: `SuitRendererImpl` (solo il Javadoc di `UNLIT_COLOR`; il colore resta 0x383838), `PlayerRendererMixin`
  (solo Javadoc: le traslazioni sono due), `GlowMaskTest`, `PilotPoseTest`, `FirstPersonArmTest`, `docs/compat.md`,
  `tools/README.md`, `README.md`, la docstring di `tools/art/heavy.py` e `tools/art/README.md`: comandi, file generati,
  confronto, test, fasce dell'atlante, rotazioni, e "Telaio pesante" al posto della sezione sul segnaposto.

## 2. TDD

### Rosso sul segnaposto (Step 1)

`./gradlew --console=plain :1.21.1-neoforge:test --tests '*HeavyGeometryTest'` (con le altre tre classi) sui file del
segnaposto: cadono proprio le otto prove del brief, le altre cinque passano. `01-rosso-sul-segnaposto.txt`.

| Prova | Messaggio |
|---|---|
| `rotatedCubesTurnAboutTheirOwnCentre` | `rotated cubes of pieceHelmet_s0_p1 ==> expected: <2> but was: <0>` |
| `rotationSignMatchesTwoHandWrittenVertices` | `vertex of pieceTorso_s0_p2 7 in the file ==> … expected: <-6.5294> but was: <-1.75>` |
| `stateCopiesShareGeometryAndShiftTheUv` | `pieceHelmet_s1_p1 0 is not the cube of pieceHelmet_s0_p1 with its UV 192 rows lower` |
| `everyBoneFillsItsEnvelope` | `pieceTorso_s0_p2 does not touch the z min side of its envelope ==> expected: <-5.0> but was: <-4.95>` |
| `atlasRegionsHoldTheirOwnPatches` | `pieceHelmet_s0_p1 0 north Patch[…] leaves the rows 256..447 of its bone` |
| `cellFaceIsLitBehindTheSlats` | `no cube 22 in frameBody` |
| `handAndForearmKeepTheGripFree` | `lowest top above the hand of frameRightArm ==> expected: <14.5> but was: <17.75>` |
| `windowShowsThePilotUntilTheTorsoClosesIt` | `cubes of the frame in the window ==> expected: <[frameBody 0, … 3]> but was: <[]>` |

Era atteso: il segnaposto non ha cubi ruotati, stati con texel propri, sbarre, lamelle.

### Verde sui file veri

Stesso comando dopo lo Step 3: tutte verdi. `02-verde-sui-file-veri.txt`.

### Rossi sui file veri, un difetto alla volta

I file rimessi ogni volta con `heavy.py --out` e confrontati con `sha256sum` e `git status`. `03-rossi-sui-file-veri.txt`.

| Prova | Difetto | Messaggio |
|---|---|---|
| `bonesAreTheModsWithTheirPivotsAndNoRotation` | perno di `frameHead` +0,1 | `bone 1: name, parent, pivot ==> expected: <… [0.0, 24.0, 0.0]> but was: <… [0.0, 24.1, 0.0]>` |
| `atlasIs1024AndEveryUvStaysInside` | la faccia della cella a x 1020 | `u outside the atlas: frameBody 22 south Patch[u0=1020, v0=25, u1=1034, v1=31]` |
| `leftAndRightAreMirrored` | `pieceLeftArm_s0_p1` 0 spostato di 0,01 in x | `pieceRightArm_s0_p1 0 has no mirror image in pieceLeftArm_s0_p1` |
| `pilotBoxesStayClear` | `frameBody` 0 arretrato di 1,5 | `frameBody 0 enters the space of the pilot's head: [-2.25, 21.5, -1.75, 2.25, 22.25, -1.25]` |
| `lightStaysOffRotatedAndPaintedCubes` | acceso il texel (1001, 256), di `pieceTorso_s0_p2` | `alpha of texel u=1001, v=256 of pieceTorso_s0_p2 0 north … ==> expected: <0> but was: <255>` |
| `brokenEyesAreNotRed` | atlante di prova con `BROKEN_EYE_RGB = (81, 13, 10)` | `red texels (u, v) of the helmet that …exoframe_heavy_glowmask.png does not light ==> expected: <[]> but was: <[(346, 898), (347, 898)]>` |
| `heavyGripFallsInsideTheHeavyHand` | un dito, `frameRightArm` 16, girato di 10 gradi | `rotated cube in the hand of frameRightArm: {…}` |
| `rotationSignMatchesTwoHandWrittenVertices` (in più) | il segno di tutte e 116 le rotazioni al contrario | `the same vertex of pieceTorso_s0_p2 7, turned ==> … expected: <-6.75> but was: <-5.808811335506072>` |

L'ultimo rosso non lo chiede il brief: mostra che con le rotazioni al contrario cade solo quella prova, e tutte le altre
restano verdi. È ciò che l'incarico dice dei due vertici.

### La scala e il sollevamento

`./gradlew --console=plain :1.21.1-neoforge:test --rerun --tests '*SuitScaleTest'`: verde. Con un numero cambiato in
`checks.py` cade `heavyMatchesTheArtGenerator`, e poi il file torna com'era. `06-scala-del-pesante.txt`.

| Difetto | Messaggio |
|---|---|
| `SUIT_SCALE = 2.9` | `scale of the heavy suit ==> expected: <2.9> but was: <3.0>` |
| `PILOT_LIFT_PX = 35.0` | `raise of its pilot ==> expected: <35.0> but was: <36.0>` |

Serve `--rerun`: senza, Gradle non rifà la prova (§8, punto 1).

### `check_art.sh`

Verde: `OK art` in 71 s, con le tre impronte. Rosso, con un texel di `exoframe_heavy.png` cambiato a (500, 300): uscita 1 e
due righe `FAIL`, la seconda dice come rigenerare. `04-check_art.txt`.

## 3. Nel client vero, `m4p1_shots.sh` su 1.21.1-neoforge

`<scratchpad>/m4p3/corse/task7/m4p1/1.21.1-neoforge/` (e il `.log` accanto): completa, con i
log. 7 min 52 s. I tre `log-check.txt` sono vuoti. `05-m4p1.txt`.

**I KO sono i sei attesi e solo quelli**: `sagoma indossato cella finestra criteri mancino`. `oggi` (0 pixel sbagliati) e
`telecamera` (`6.0000 4.0000 6.0000 4.0000`) sono OK.

| Controllo | Misurato | Previsto dal piano |
|---|---|---|
| `sagoma` | 152x224+404+123, 20456 pixel | 152x224+404+123, 20458 |
| `indossato` | righe 234 e 459, rapporto 0,98 (203x226+378+234) | 234 e 459, fra 0,93 e 1,07 |
| `cella` | al buio 588 in 50x20+455+229; di giorno 666 in 234x78+363+229: **78 pixel color rame** | 586 e 664, 78 |
| `finestra` | 2432 in `WINDOW_RECT` di oggi; nel riquadro del piano, 66x73+447+304, 2440 in 58x65+451+308 | circa 2450 |
| `criteri` | 231x170+670+370, copertura 4,61 % (col segnaposto 5,55) | 231x170+670+370 |
| `mancino` | specchiato 231x170+670+370, magenta 100 % del destro | come `criteri` |
| `mappa` (OK) | magenta 8469 a sinistra, 10429 a destra | circa 8700 |

**Nessuna faccia che sfarfalla o fuori posto.** L'ho misurato con `suit_reference.py`, oltre a guardare: in
`piazzato-pesante` 20458 pixel e **0 sbagliati** contro la tuta disegnata dai tre file; in `cella-buio` 586 pixel di luce
attesi, 588 visti, 0 fuori e 0 mancanti.

Gli scatti, uno per uno:

- `piazzato-pesante`: la tuta delle immagini approvate, di fronte: elmo scuro con la fascia marrone, i due spallacci
  forati e inclinati, il petto con la spina scura, anelli color rame a gomiti, polsi e ginocchia, i pistoni chiari, le
  griglie sugli stinchi. Gli occhi rossi da qui non si vedono: chi guarda sta a terra e la mascella copre la fessura. Lo
  dice già `prove.md` (0-6 pixel fino a 12 blocchi) e torna con la geometria (18 gradi dal basso).
- `cella-giorno`: da dietro, la cella rossa dietro le sei lamelle, con la luce che si vede fra l'una e l'altra; le due
  griglie scure sulla schiena, la barra in alto con i tre nodi.
- `cella-buio`: accesa solo la cella, a strisce come di giorno; il resto è quasi nero.
- `finestra`: il telaio nudo, grigio. Il pilota si vede fra le due sbarre: la faccia intera nell'apertura alta, busto e
  braccia in quella bassa. Accesi i due sensori sulla testa e le due spie ai lati della finestra.
- `torso`: con i pezzi, dalla telecamera di fronte, all'altezza della visiera: gli occhi rossi sono accesi e il pilota
  non si vede (0 pixel di differenza nella finestra).
- `braccio-pesante`: l'avambraccio dipinto di magenta, l'anello color rame, la mano grigia con le quattro dita e il
  pollice, la piastra sulle nocche. Sta nello stesso posto di prima, (670, 370), alto uguale e più stretto di 18 pixel.
  In `mancino/braccio-mancino` è lo specchio.
- `mappa`: tenuta dai due lati, i pollici grigi sui bordi in basso, gli avambracci magenta.
- `pugno-fronte`, `pugno-retro`, `pugno-tre-quarti`: spada nella destra e piccone nella sinistra, che escono dai pugni;
  da dietro il corpo li copre quasi del tutto. Con la testa girata di tre quarti il piccone esce dal pugno in avanti.

**I pixel isolati**, che il design (§11, riga 714) chiede di cercare nella grafica vera. Li ho cercati in tutti gli
scatti: un pixel molto più chiaro di tutti e otto i suoi vicini. Uno è di sicuro quel difetto: (706, 496) di
`braccio-pesante`, sullo spigolo fra due facce del dado grigio dell'avambraccio (`pieceRightArm_s0_n` 1). La causa è
quella dedotta dal design: lo spigolo prende il texel della toppa accanto, che lì è quasi bianca (247-253). Un altro, più
incerto, è sulla punta di un pistone in `pugno-fronte`, (532, 394). La disposizione dell'atlante è quella approvata,
fissata dalle impronte: non l'ho toccata.

## 4. Nel client vero, `m4p2_shots.sh` su 1.21.1-neoforge

`<scratchpad>/m4p3/corse/task7/m4p2/1.21.1-neoforge/` (e il `.log` accanto): completa, con i
log. 3 min 58 s, uscita 0, `log-check.txt` vuoto. **Tutti e sei i controlli OK.** `07-m4p2.txt`.

| Controllo | Misurato | Previsto dal piano |
|---|---|---|
| `icona` | 912 pixel contro il posto vuoto, 772 contro l'icona di oggi | non cambia |
| `luci-giorno`, `luci-buio` | spento 0; fra acceso e spento 588 in 50x20+455+229 | 586 |
| `anteprima` | a 0, 21, 90 e 180 gradi 14146, 15905, 8009, 13120; la coppia che cambia meno, 0 e 180, 12007 | 14130, 15903, 7972, 13120; 12110 |
| `bordi` | nessun pixel sui quattro bordi, ai quattro angoli; a 0 gradi 147x217+614+77 | 146x217+615+77 |
| `scelta` | 972 nei pannelli, 0 nel ritaglio | non cambia |

Contro i file della grafica (`suit_reference.py lights`): in `acceso-buio` 586 pixel di luce attesi, 588 visti, 0 fuori e
0 mancanti; in `spento-buio` 0 e 0. Di giorno, accesa o spenta, i soliti 78 pixel color rame fuori dalla cella.

**Fra due scatti della stessa vista non cambia nulla che non debba cambiare**, quindi nessuna faccia sfarfalla: fra
`anteprima-0` e `anteprima-scelta` 0 pixel nel ritaglio; fra acceso e spento solo la cella; in `m4p1`, fra `torso` e
`torso-invisibile`, 0 nella finestra.

Gli scatti, uno per uno:

- `spento-giorno`, `acceso-giorno`: il telaio nudo da dietro, piastre grigie e anelli color rame. La cella dietro le
  lamelle è rosso scurissimo da spenta e rosso vivo da accesa; il resto è identico.
- `spento-buio`, `acceso-buio`: nella scatola chiusa non si vede nessuna luce, poi la sola cella, a strisce.
- `pesante-sulla-stazione`: di spalle, in piedi sulla metà principale, la cella scura. Fra le gambe, in fondo, il pesante
  del passo delle luci.
- `anteprima-0`: la tuta dipinta di magenta, intera nel ritaglio, di fronte; gli occhi rossi accesi nella fessura; pistoni
  e mani grigi, anelli color rame.
- `anteprima-scelta`: la stessa tuta, con il torso scelto nel pannello (bordo bianco, "Scrap Torso").
- `anteprima-21`: di tre quarti: lo spallaccio di lato, le dita dei piedi corazzati, gli occhi rossi nella fessura.
- `anteprima-90`: di fianco, stretta: il pistone del braccio e quello dello stinco, con i loro mozzi.
- `anteprima-180`: da dietro: la cella accesa dietro le lamelle in mezzo alle piastre dipinte, le due griglie tonde e i
  due pistoni sulla schiena, la barra dei sensori dietro la testa.
- `icona-pesante`: l'icona dell'oggetto, che resta il segnaposto di sempre (design §8).

**Per chi scrive le soglie.** Con la regola della metà del misurato, per difetto alla decina, tre valori calcolati del
piano si spostano: `PREVIEW_MIN` 4000 (da 8009; il piano 3980), `ROT_MIN` 6000 (da 12007; il piano 6050),
`MAP_MIN_HALF` 4230 (da 8469; il piano circa 4300). `CELL_MIN` 290 e `PILOT_MIN` 1220 tornano. `PREVIEW_RECT` è più
largo di una colonna a sinistra. Di `indossato` tornano le due righe che contano; i lati, 203x226+378+234 invece di
194x226+383+234, li spostano le braccia che oscillano.

## 5. I comandi di fine task

Uscite in `08-fine-task.txt`.

- **Build e jar**: `BUILD SUCCESSFUL in 53s`. Le quattro `test` sono state eseguite, nessuna presa dalla cache. Ogni jar
  cresce di circa 310 KB (ora 1,50-1,51 MB).
- **JUnit**: `1.20.1-forge 514`, `1.20.1-fabric 514`, `1.21.1-fabric 514`, `1.21.1-neoforge 514` (prima 508); nessuna
  saltata.
- **Test in mondo**:
  - `OK 1.20.1-forge: 316 test obbligatori passati, nessun avviso fuori elenco`
  - `OK 1.20.1-fabric: 316 test obbligatori passati, nessun avviso fuori elenco`
  - `OK 1.21.1-fabric: 316 test obbligatori passati, nessun avviso fuori elenco`
  - `OK 1.21.1-neoforge: 316 test obbligatori passati, nessun avviso fuori elenco`
- **Controlli**: `OK sources`, `OK jars`, `OK data`, `OK art` (con le tre impronte del passo 6), `OK arm_measure`,
  `OK passi`, `OK measure_lib`, `OK suit_reference: 49 casi`. Rifatti dopo l'ultima modifica ai testi. Prima, con i
  controlli del generatore appena uniti: `OK selftest: 42 difetti su 42 segnalati, premesse valide`.
- **Che cosa non cambia** (`git diff` dalla BASE, vuoto): `tools/log_allowlist.txt`, le configurazioni dei mixin,
  `exo.py`, `heavy_design/`, `ExoframeGeometryTest`, i tre file della grafica di oggi, `tools/client/`, `graphify-out/`.
  In `src/main/java` cambiano solo righe di Javadoc: la scelta delle corse finali ridotte (§14.10) regge.
- **Dal commit**: i tre file, rifatti con il generatore del commit in una cartella a parte, sono uguali byte per byte.
- **La ricerca finale** trova solo `tools/client/m4p1_shots.sh:204` e `tools/client/README.md:254`, che sono del Task 8.

## 6. File cambiati (18)

- Nuovo: `src/test/java/com/toxineren/exoframes/art/HeavyGeometryTest.java`.
- Tolti: `HeavyPlaceholderGeometryTest.java` (stessa cartella), `tools/art/heavy_placeholder.py`.
- Grafica, in `src/main/resources/assets/redstone_exoframes/`: `geo/exoframe_heavy.geo.json`,
  `textures/entity/exoframe_heavy.png`, `textures/entity/exoframe_heavy_glowmask.png`.
- Test: `art/GlowMaskTest`, `client/PilotPoseTest`, `client/SuitScaleTest`, `client/FirstPersonArmTest` (solo Javadoc).
- Solo Javadoc: `compat/impl/client/SuitRendererImpl`, `mixin/client/PlayerRendererMixin`.
- Strumenti e testi: `tools/check_art.sh`, `tools/art/heavy.py` (solo la docstring), `tools/art/README.md`,
  `tools/README.md`, `docs/compat.md`, `README.md`.

## 7. Autorevisione

Riletto tutto il diff. Trovato e corretto prima del commit:

- **La chiave dello specchio.** L'incarico dice di arrotondarla a 0,001. Sui file veri un cubo cade a metà, −0,3295, e
  finisce da due parti diverse: la prova dava un falso rosso. `HeavyGeometryTest` confronta le scatole entro 0,001, che è
  la regola del brief ("entro 0,001").
- **`docs/compat.md`**: avevo scritto che le facce accese scendono a 60 e 14 "con l'elmo rotto". Nel telaio di oggi le
  perde il torso: ora dice "con i pezzi rotti". Le facce le ho ricontate con un secondo script: 2672 e 2824, accese 64 e
  16, 60 e 14.
- **`tools/art/README.md`**: attribuiva al solo pesante la regola degli occhi rotti, che `GlowMaskTest` prova sulle due
  maschere; mancava la regola sulla luce fuori dalle zone dipinte.
- **Il Javadoc di `UNLIT_COLOR`** dice (56, 9, 7) per gli occhi e il design (55, 9, 7): il primo è il prodotto dei colori,
  il secondo conta anche la luce del giorno, 251/255. Va bene così.

## 8. Dubbi e cose da sapere

1. **Un buco nella build, che c'era già: Gradle non sa che alcuni test leggono file di `tools/art/`.** Sono
   `matchesTheArtGenerator` (`exo.py`), la nuova `heavyMatchesTheArtGenerator` (`checks.py`) e `GuiMapTest`
   (`gui_map.json`). Se un commit cambia solo uno di quei file, Gradle può riusare il risultato vecchio e la prova non
   gira. L'ho visto qui, con `SUIT_SCALE = 2.9` e `cleanTest`: `test FROM-CACHE`, `BUILD SUCCESSFUL`
   (`06-scala-del-pesante.txt`). Può succedere anche nella CI, che ha la stessa cache accesa (`org.gradle.caching=true` e
   `setup-gradle@v5`): questo è dedotto, non provato. Il rimedio è dichiarare i tre file come ingressi dei task `test` in
   `build.gradle.kts`, che non è fra i miei file: **non l'ho fatto, lo decide chi coordina**. I test sulla grafica non
   c'entrano: leggono le risorse, che Gradle segue.
2. **Un pixel chiaro isolato in prima persona**, (706, 496) di `braccio-pesante` (§3): è il difetto che il design (§11)
   chiedeva di cercare. Per toglierlo si cambierebbe l'atlante approvato, quindi l'ho lasciato.
3. **Il grafo in `graphify-out/` è indietro rispetto al codice**: il commit aggiunge una classe di test e toglie una
   classe e uno script.
4. **Restano al Task 8**, in `tools/client/`, le frasi sul segnaposto: oltre alle due della ricerca finale,
   `m4p1_shots.sh:7, 191, 195, 216, 322, 376, 439, 449, 451`, `m4p3_shots.sh:56, 118`, `suit_reference.py:478` e
   `README.md:245-256, 270, 299, 352`.
5. **`m4p3-arte` è andato avanti di due commit** dopo la mia BASE (930f617, il grafo; f97dcb3, la memoria). Non toccano
   nessuno dei miei file.
