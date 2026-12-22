# Task 6: l'oggetto in mano, il braccio in prima persona e la testa della tuta — rapporto

Stato: **NEEDS_CONTEXT**, fermo allo Step 6. BASE `69bb99d16fa39d844a7b4bd11550accddc85970c`, ramo `m4p1-pesante`.
Nessun commit: il lavoro fatto (Step 1-4, la prima esecuzione dello Step 5) e' nell'albero di lavoro, non committato
(elenco in fondo, "File cambiati").

**La domanda.** Nella prima esecuzione su 1.21.1-neoforge `barra` non e' 0 (804 pixel a destra, 792 nel mancino),
quindi tocca allo Step 6; ma le scatole che entrano nel rettangolo della barra sono quelle dei pezzi del braccio
nell'avambraccio (e due lastre di `p2` accanto al pollice e al polso), cioe' la zona che lo Step 6 dice di non
cambiare ("fuori dall'avambraccio e dalla mano (che non cambiano)"; design §4.5 mette "i pezzi in x -9,5..-5,75 e
z -2,75..2" nell'avambraccio). Fuori da mano e avambraccio, in prima persona, non c'e' nulla sullo schermo. Serve una
decisione di chi coordina: i numeri e le strade sono in "Lo Step 6: che cosa entra nella barra".

Le prove sono in `task-6-prove/` accanto a questo rapporto; le cartelle intere delle esecuzioni nel blocco appunti
della sessione, `<scratchpad>/t6/`.

## Orientamento

- La mano del segnaposto all'HEAD: i 12 cubi di `frameRightArm` (e lo specchio in `frameLeftArm`) sono quelli del
  design §4.5, senza rientri (i rientri di 0,05 px della regola di §4.5 sono nei soli `p2` dei pezzi del braccio,
  dal polso al gomito). Il taglio a y <= 14,25 prende 12 cubi (il primo escluso finisce a 17,75); il palmo
  x -8,5..-5,75, y 12,5..13,75, z -1,5..1,25, centro (-7,125; 13,125; -0,125), dal perno (-5, 22) (-2,125; 8,875;
  -0,125); il punto d'impugnatura (-6,75; 12; -1,25) nella base della terza colonna di dita (x -7..-6,5,
  y 11,75..12,5, z -1,5..0,25), a 0,25 dalle facce x, y in basso e z davanti. I valori del brief valgono all'HEAD
  senza differenze.

## TDD (JUnit)

- **RED** (`task-6-prove/tdd/red-compilazione.txt`): `./gradlew --console=plain :1.21.1-neoforge:test` ->
  `BUILD FAILED`, `16 errors` nella compilazione dei test, come atteso dallo Step 2: le forme con `BuildLook`
  (`PilotPose.handShiftPx(BuildLook, ...)`, `handOffsetPx(BuildLook, boolean)`, `FirstPersonArm.suitPalmPx(BuildLook,
  boolean)`, `pivotShiftPx(BuildLook, boolean)`) non esistono, e `SuitRendererImplTest` non puo' chiamare
  `applyBaseTransformations`, protetto in `GeoArmorRenderer` finche' `SuitRendererImpl` non lo ridefinisce
  (`has protected access in GeoArmorRenderer`). `HudLayoutTest.groupAvoidsTheHeavyArm` non dipende da codice nuovo
  (prova la disposizione dell'HUD con il riquadro del braccio del pesante): compila e passa da se'.
- **GREEN** (`task-6-prove/tdd/green-focalizzato.txt`): i cinque test di `client/` toccati e il nuovo, su
  1.21.1-neoforge -> `BUILD SUCCESSFUL`; `PilotPoseTest` 11, `FirstPersonArmTest` 8, `HudLayoutTest` 12,
  `SuitRendererImplTest` 3, `BuildLookTest` 2, nessun fallimento. Poi il comando dello Step 3,
  `./gradlew --console=plain :1.20.1-forge:build :1.21.1-neoforge:build` -> `BUILD SUCCESSFUL in 19s`, 474 JUnit su
  ciascuna, nessun avviso del compilatore (`task-6-prove/tdd/green-step3-build.txt`). `SuitRendererImplTest` sulle due
  Fabric (`:1.20.1-fabric:test :1.21.1-fabric:test --tests ...SuitRendererImplTest`) -> 3 su 3 su ciascuna
  (`task-6-prove/tdd/testa-fabric.txt`): il test che dipende dal classpath della variante (GeckoLib 4.8.4 e 4.9.3,
  `HumanoidModel` e `ModelPart` di 1.20.1 e 1.21.1) passa sulle quattro.
- **La chiamata al limite dimenticata** (design exoframe pesante §10.3; `task-6-prove/tdd/mutazione-solo-super.txt`):
  con la ridefinizione ridotta a `super.applyBaseTransformations(baseModel)` fallisce solo
  `heavyRendererHoldsTheHeadAtTwentyDegreesDown`, `pitch of the heavy head ==> expected: <-0.3490658503988659> but was:
  <-1.0471975803375244>` (la testa a 60 gradi invece di 20); gli altri due passano. File rimesso com'era (`cmp`).

## Che cosa ho fatto (Step 1-4)

- **`PilotPose`**: `handShiftPx(BuildLook, x, y, z)` (scala e sollevamento della tabella: ((S-1)x, (S-1)(y-24) +
  sollevamento, (S-1)z)), `handOffsetPx(BuildLook, boolean)` (fuori, lungo il braccio e la z dell'impugnatura),
  `beforeHandTransform(PoseStack, ModelPart, BuildLook)`, `afterHandTransform(PoseStack, boolean, BuildLook)` (scala
  `look.scale()`); le forme di oggi senza tabella restano e chiamano quelle nuove con `BuildLook.STANDARD` (stesse
  operazioni nello stesso ordine: uguali al bit, lo prova `heavyHandShiftUsesTheHeavyScaleAndRaise`). I punti
  d'ingresso `onBeforeHand` e `onAfterHand` prendono la vista una volta sola (`SuitLayer.suitView(player)`, non
  spettatore, vista non null, come gia' `onScale` e `onModelPrepared`) e passano `BuildLook.of(view.build())` (DEC-23).
  Tolto `applies(AbstractClientPlayer)`: lo chiamavano solo questi due punti d'ingresso, e con la vista presa una volta
  sarebbe rimasto senza chiamanti; il Javadoc di `onScale`, che lo citava, dice ora le condizioni per esteso. Javadoc:
  la classe (l'oggetto ingrandito della scala della corporatura, con l'impugnatura della sua mano), i metodi nuovi
  (design exoframe pesante §3.1, §3.5, §10.4).
- **`FirstPersonArm`**: `suitPalmPx(BuildLook, boolean)` (con la z del palmo), `pivotShiftPx(BuildLook, boolean)` (mano
  del gioco base - K * palmo + spostamento * direzione di lato, con K e spostamento della tabella); le forme di oggi
  restano (`suitPalmPx(boolean)` = la tabella di oggi; `pivotShiftPx(boolean, float, float)` con il palmo di oggi),
  e le due passano da un aiuto privato comune, cosi' `pivotShiftPx(STANDARD, ...)` e' uguale al bit a
  `pivotShiftPx(..., 1.3f, 4.5f)`. `onHandPrepared` prende la tabella dalla vista che ha gia' e scala di
  `look.armScale()`. Javadoc della classe ("Grandezza e posto": K, spostamento e palmo della corporatura) e dei metodi.
- **`SuitRendererImpl`**: `applyBaseTransformations` ridefinito: `super`, poi con un limite finito
  (`BuildLook.of(build).headDownLimitDeg()`) la rotX dell'osso `head` (il campo protetto di GeckoLib, con la guardia
  sul null) non sotto `-toRadians(limite)`; il modello di base non si tocca. Javadoc con design exoframe pesante §3.2 e
  §10.3. Il testo del log: `Suit geometry has no bones named {}: skipped (logged once per session and per build)`
  (il vecchio testo non compariva altrove: ne' in `tools/log_allowlist.txt`, ne' nei documenti, ne' nei test).
- **I test**: quelli del brief, otto in piu' (466 -> 474): `PilotPoseTest.heavyGripFallsInsideTheHeavyHand` e
  `heavyHandShiftUsesTheHeavyScaleAndRaise` (`handCubes` prende la geometria e il taglio; `GEO`/`HAND_CUT` 11,25 e
  `HEAVY_GEO`/`HEAVY_HAND_CUT` 14,25; il punto d'impugnatura e il conto dei cubi che lo contengono con un margine sono
  due aiuti); `FirstPersonArmTest.heavyPalmIsTheCentreOfTheHeavyPalmCube` e `heavyArmTakesItsScaleAndShift`
  (`palmCentre` prende geometria e taglio); `HudLayoutTest.groupAvoidsTheHeavyArm` (il corpo del test di oggi passa in
  un aiuto con i due numeri del braccio; `arm` e `vanilla` li prendono); `SuitRendererImplTest` (nuovo, nel package
  del renderer), i tre casi del brief, con `sun.misc.Unsafe` letto per nome (nessun avviso del compilatore) e i campi
  `head` e `build` per riflessione; nessuna direttiva Stonecutter, nessun `RenderUtil`/`RenderUtils`.
  - Il brief scrive `solo-tuta` come `uguali braccio-pesante base-prima base-senza`: ho usato l'ordine di
    `m3d_shots.sh`, `uguali base-prima braccio-pesante base-senza`, perche' solo cosi' la "sagoma" della riga e'
    quella del braccio del gioco ("al piu' un ventesimo della sagoma del braccio del gioco"); con l'altro ordine
    sarebbe la sagoma del braccio della tuta con HUD e vignetta.
- **`m4p1_shots.sh`** (Step 4): nell'esecuzione A, dopo il pilota, i passi 9 (braccio: base-prima, base-senza,
  braccio-pesante, tuta-senza, braccio-nudo, nudo-senza), 10 (mappa), 11 (pugno: pugno-retro, pugno-fronte,
  pugno-tre-quarti) e 12 (fine), con i comandi del brief; l'esecuzione B mancina (`run A ... && run B left true
  "$out/mancino" ...`), con la pulizia dei suoi scatti e del suo `log-check.txt` prima delle esecuzioni, e, con
  `M4P1_SOLO_CONTROLLI=1`, il controllo dei due `log-check.txt` (che manca o non e' vuoto); gli scatti mancanti delle
  due esecuzioni (25). I sette controlli del brief (`controllo`, `criteri`, `nudo`, `solo-tuta`, `mappa`,
  `mancino-controllo`, `mancino`) con gli aiuti di `m3d_shots.sh` copiati nello script (`criteria_bc`, `lower_right`,
  `lower_left`, `not_base_arm`: `measure_lib.sh` e `m3d_shots.sh` non sono fra i miei file). Commento di testa: le
  esecuzioni, i passi, i controlli con cio' che rifiutano, che cosa guardare, la frase del brief sull'oggetto nel pugno
  fra cio' che non si prova (deviazione da design §6.1), la testa (la prova il JUnit), le uscite.
  - **Una deviazione dal brief**: il brief vuole `$F1` subito dopo il pilota ("l'interfaccia di nuovo visibile") e
    sposta il `$F1` della fine prima del braccio. All'HEAD il passo del pilota finisce gia' con `"$F5" "$F1" "$W off"`
    (il Task 5 ha aggiunto le due F1 attorno alle viste di fronte): dopo il pilota l'interfaccia e' gia' visibile e la
    telecamera in prima persona, e un `$F1` in piu' la nasconderebbe, e con lei la mano (ogni controllo del braccio
    leggerebbe 0). Il braccio comincia quindi subito dopo il pilota, senza `$F1`; la fine non ha `$F1`. Ho seguito le
    F1/F5 nelle due esecuzioni: la A finisce in prima persona con l'interfaccia visibile, la B non le tocca.
  - `bash tools/client/client_shot.sh --selftest` -> `OK passi`; `EXO_SHOT_STEPS_ONLY=true bash
    tools/client/m4p1_shots.sh 1.21.1-neoforge <cartella>` -> `OK passi: 93` e `OK passi: 10` (le due esecuzioni).
- **`docs/compat.md`**: in "SuitRenderer" il limite della testa del pesante (la ridefinizione, perche' arriva al
  disegno e alle luci, il JUnit); nei paragrafi di `PlayerRendererMixin` (K, spostamento e palmo della corporatura) e
  di `ItemInHandLayerMixin` (scala, sollevamento e impugnatura della corporatura, e il pugno che si guarda negli
  scatti); una frase nella riga di `FirstPersonArm` (le costanti sono del telaio di oggi, quelle del pesante in
  `BuildLook.HEAVY`). `tools/client/README.md`: non ancora (aspetta le misure finali).

## Step 5, prima esecuzione su 1.21.1-neoforge

`EXO_ACCEPT_EULA=true bash tools/client/m4p1_shots.sh 1.21.1-neoforge <blocco appunti>/t6/m4p1/1.21.1-neoforge`
(315 s, le due esecuzioni; `log-check.txt` vuoto in tutte e due). Uscita e scatti in `task-6-prove/client/1.21.1-neoforge/`
(`controlli-prima-esecuzione.txt`). Righe dei controlli:

| Controllo | Esito | Misure |
|---|---|---|
| `sagoma` | ok | 25846 px, `154x226+403+120` (uguale al Task 5) |
| `indossato` | **KO**, poi ok | cima a 215 invece di 220: `288x308+336+215`, 22706 magenta, rapporto 1,33, fondo 522 (vedi sotto) |
| `cella` | ok | 600 e 600, `50x12+455+229` |
| `finestra` | ok | 8850 px in `91x121+434+314` |
| `torso` | ok | 0 (8105 nello scatto intero, le braccia) |
| `controllo` | ok | 18075 px, copertura 3,49, `161x149+677+391` (gli stessi di `m3d_shots.sh`) |
| `criteri` | **KO** | 30118 px, copertura 5,81, mirino 0, **barra 804**, HUD 0, `261x170+658+370` (la geometria vera: `231x170+670+370`, 4,61 %) |
| `nudo` | ok | magenta 0; 21177 px, copertura 4,09, barra 0, `190x170+670+370` (uguale alla geometria vera, `190x170+670+370`); uguali 0 su 18075 |
| `solo-tuta` | ok | uguali 0 su 18075 |
| `mappa` | ok | sinistra 15440 (`280x142+33+398`), destra 16527 (`285x148+637+392`) |
| `mancino-controllo` | ok | 18075 px in `161x149+122+391` |
| `mancino` | **KO** | 30106 px, 5,81, **barra 792**, `261x170+41+370` (specchiato `261x170+658+370`), magenta 23982, il 99 % del destro (24084) |

- **`indossato` e il limite della testa**: la cima del magenta del pesante indossato, da dietro con l'inclinazione 36,
  e' salita da 220 a 215, solo nelle colonne 449-511 (l'elmo): con il limite la testa della tuta si ferma a 20 gradi
  invece di seguire i 36 dell'inclinazione, e il suo bordo in alto sale (confronto con lo scatto del Task 5,
  `indossato-pesante-prima-del-limite.png`: riga 215-219 vuota prima, 278 pixel ora). E' l'effetto voluto del limite:
  ho riscritto `WORN_RECT=288x308+336+215` con il valore accanto e la ragione; `CONTROL_MIN=9030` (18075 / 2, alla
  decina). Con `M4P1_SOLO_CONTROLLI=1` sulla stessa cartella `indossato` e' ok; restano KO solo `criteri` e `mancino`
  (`solo-controlli-dopo-worn-rect.txt`).
- **Guardati**: `braccio-pesante` (il pugno grigio in alto, il blocco magenta dei pezzi dell'avambraccio che copre il
  bordo destro della barra degli oggetti: `ritagli/braccio-pesante-barra-x5.png`); `braccio-nudo` (pugno e
  avambraccio grigi, fuori dalla barra); `mappa` (le due braccia magenta ai lati della mappa, le mani agli angoli in
  basso); `pugno-fronte` (spada e piccone alle due mani, tagliati dal bordo in basso); `pugno-retro` e
  `pugno-tre-quarti`: da dietro il busto pieno del segnaposto copre quasi tutto il pugno, e dell'oggetto si vede poco
  (di tre quarti un pezzo scuro a sinistra), cosa che lo spike, sulla geometria vera, non aveva; `mancino/braccio-mancino`
  lo specchio di `braccio-pesante`, con lo stesso blocco magenta sulla barra a sinistra.

## Lo Step 6: che cosa entra nella barra

Gli 804 pixel della barra (380x100+290+440) sono tutti magenta, nelle colonne 658-669, dalla riga 440 al fondo
(`differenza braccio-pesante tuta-senza 380x100+290+440` e `magenta braccio-pesante 380x100+290+440`: tutti e due
`12x100+658+440`); il telaio nudo non ci entra (0). Non e' una riga di chat: nei log del client le righe `[CHAT]` sono
quella del `gamemode` dell'avvio (nelle due esecuzioni) e, nella A, l'avanzamento del piccone di ferro dato nel passo
del pugno, dopo l'ultimo scatto misurato (gli scatti del pugno hanno l'interfaccia nascosta); `debug wear` non ne
scrive. Sono i pezzi del braccio.

Per sapere quali scatole, ho proiettato la geometria con la catena della prima persona (`renderPlayerArm` senza colpo,
il perno del braccio con zRot 0,1, `FirstPersonArm` con il perno spostato di (1,7625; -3,5375; 0,1625) e K 1,3, la
mappa geo -> modello di GeckoLib `actuallyRender`, la proiezione con fovy 70 a 960x540), campionando le facce delle
scatole e tagliando sul piano vicino e sullo schermo (`task-6-prove/proiezione/proj.py`, uscite in
`proiezione.txt`). Validata sul braccio del gioco (la skin del giocatore di prova e' sottile: la scatola x -2..1 da'
`162x149+676+391`, misurato `161x149+677+391`) e sul pesante (nudo `192x171+669+369` contro `190x170+670+370`,
armato `263x171+656+369` contro `261x170+658+370`: la proiezione e' larga di 1-2 pixel per lato). Le scatole che
entrano nella barra:

| Osso | Scatola (geo) | Sullo schermo |
|---|---|---|
| `pieceRightArm_s0_p1` | x -8,5..-5,75, y 14,25..17,75, z -2,5..2 (l'avambraccio) | da x 656 |
| `pieceRightArm_s0_p2` | x -9,45..-5,8, y 14..17,8, z -2,25..1,95 (l'avambraccio, con i rientri) | da x 665 |
| `pieceRightArm_s0_p2` | x -6..-5,75, y 13,75..14, z -2,25..1,95 (la lastra al polso) | da x 665 |
| `pieceRightArm_s0_p2` | x -6..-5,75, y 12,75..13,75, z -2,25..-1,5 (accanto al pollice) | da x 665 |

Nessun'altra scatola entra; sopra il gomito (y > 17,8) nessuna scatola del braccio e' sullo schermo: in prima persona
si vedono solo la mano e l'avambraccio. La faccia che entra e' quella davanti (z minima): spostandola, nella proiezione
(con la stessa larghezza di 1-2 pixel in piu'):

- la faccia davanti dei pezzi sotto il gomito (p1, p2 e la zona `n`) a z -2,0: il braccio armato `250x171+669+369`, 0
  campioni nella barra (nel gioco, come il nudo, alla colonna 670: il margine della geometria vera e' zero, design
  §10.4); a z -1,75 lo stesso;
- solo il fianco interno di p1 a x -6,25: restano 49 campioni (p2); a x -6,5 p1 esce, ma p2 e le due lastre restano.

Sono numeri di design §4.5 ("l'avambraccio ... i pezzi in x -9,5..-5,75 e z -2,75..2"), che lo Step 6 dice di non
cambiare, quindi non ho toccato il generatore. Le strade che vedo, per chi coordina:

1. stringere davanti i pezzi sotto il gomito, a z -2,0 (lo spazio dei pezzi z -2..2 invece di -2,75..2): `p1` e `p2`
   dell'avambraccio e le due lastre di `p2` (spesse ancora 0,5 e 3,95 in z), e la zona `n` (z -2..-1,75, spessa 0,25,
   il minimo del generatore), che allora non tocca piu' il bordo z -2,75 del suo ingombro: e' l'osso che
   `everyBoneFillsItsEnvelopeExceptTheVoids` (il test che il brief chiama `everyBoneStaysInsideItsEnvelopeAndTouchesIt`)
   dovrebbe escludere per nome dal "tocca i bordi", insieme al predicato esatto del riempimento, che va cambiato anche
   lui; design §4.5 ("i pezzi in ... z -2,75..2", e "non e' piu' largo di quello vero, cosi' il braccio in prima
   persona non e' piu' grosso", che con le scatole piene non vale: 261 contro 231 pixel di larghezza) va aggiornato;
2. uno spostamento laterale per il pesante (`BuildLook.HEAVY.armShiftPx`, oggi 0: design §3.5 "K 1,3 senza
   spostamento"), una decisione di design (domanda 11);
3. altro che chi coordina preferisce.

## Che cosa resta, dopo la decisione

Lo Step 6 se tocca a me (con i tre ritocchi della revisione del Task 5 dell'incarico), poi lo Step 5 da capo: la
sequenza su 1.21.1-neoforge, `ARM_RECT`, `MAP_MIN_HALF` e le misure accanto alle soglie, i negativi su copie della
cartella per ogni controllo nuovo, le altre tre varianti (con i valori del pilota delle due Fabric nello script e nel
README), `m3d_shots.sh` sulle quattro; lo Step 7 (`tools/client/README.md`, i comandi di fine task, il commit).

## File cambiati (nell'albero di lavoro, non committati)

- `src/main/java/com/toxineren/exoframes/client/PilotPose.java`, `client/FirstPersonArm.java`,
  `compat/impl/client/SuitRendererImpl.java`
- `src/test/java/com/toxineren/exoframes/client/PilotPoseTest.java`, `FirstPersonArmTest.java`, `HudLayoutTest.java`;
  nuovo `src/test/java/com/toxineren/exoframes/compat/impl/client/SuitRendererImplTest.java`
- `tools/client/m4p1_shots.sh` (`ARM_RECT` vuoto e `MAP_MIN_HALF` provvisoria a 10: aspettano la geometria finale)
- `docs/compat.md`

Nulla in `graphify-out/` o in `.superpowers/` fuori da questa cartella delle prove; il grafo e' indietro rispetto al
codice (non l'ho aggiornato, come vuole l'incarico). I comandi di fine task non li ho ancora fatti: dopo lo Step 3 solo
`./gradlew --console=plain :1.20.1-forge:build :1.21.1-neoforge:build` (474 e 474) e il JUnit della testa sulle due
Fabric.

## Problemi e dubbi (per chi coordina)

1. **Lo Step 6** (sopra): `barra` 804 e 792 con il segnaposto; le scatole che entrano sono dei pezzi
   dell'avambraccio e due lastre di `p2` accanto alla mano, cioe' la zona che lo Step 6 dice di non toccare. La mia
   proposta e' la strada 1 (la faccia davanti dei pezzi sotto il gomito a z -2,0), ma cambia numeri di design §4.5 e
   un osso (`pieceRightArm_s<k>_n`) smette di toccare un bordo del suo ingombro: la decisione e' di chi coordina.
2. **I numeri di `HudLayoutTest`** (95 e 85, della geometria vera): con il segnaposto di oggi il riquadro del braccio
   comincia alla colonna 658, cioe' 89 nell'interfaccia (la riga in cima, 370, da' ancora 85). Il test del brief usa
   95 e 85 e passa; con la strada 1 il braccio tornerebbe alla colonna 670 (95).
3. **Gli scatti del pugno da dietro** (`pugno-retro`, `pugno-tre-quarti`): con il busto pieno del segnaposto il pugno e
   l'oggetto si vedono poco; di fronte (`pugno-fronte`) spada e piccone sono alle mani. Lo spike li vedeva sulla
   geometria vera.
4. **`indossato`**: il limite della testa sposta la cima del pesante indossato visto da dietro (220 -> 215); ho
   riscritto `WORN_RECT` con la ragione. Le altre tre varianti lo confermeranno nelle esecuzioni dopo la decisione.
5. **`applies` tolto da `PilotPose`** (sopra, in "Che cosa ho fatto"): era usato solo dai due punti d'ingresso che
   ora prendono la vista una volta sola.

## Ripresa (nuovo implementatore)

Stato della ripresa: **DONE_WITH_CONCERNS** (le sezioni qui sopra, dell'implementatore di prima, restano com'erano;
il loro "NEEDS_CONTEXT" e' superato dalla decisione di chi coordina sullo Step 6). Commit `6befe22`, `a7d487f`,
`a02680d`; 474 JUnit e 295 test in mondo per variante; `m4p1_shots.sh` OK e `m3d_shots.sh` 14 su 14 sulle quattro
varianti. Le preoccupazioni sono in fondo, "Problemi e dubbi (ripresa)".

Ripreso alle 09:28 UTC del 18/12 dall'albero di lavoro lasciato qui sopra (HEAD 69bb99d), con la decisione di chi
coordina sullo Step 6 (`task-6-ripresa.md`: la strada 1, la faccia davanti dei pezzi sotto il gomito stretta, K 1,3 e
nessuno spostamento).

### Il lavoro ereditato, controllato e committato

- Letto il diff dell'albero di lavoro contro 69bb99d e confrontato con gli Step 1-4 del brief: firme e numeri di
  `PilotPose`, `FirstPersonArm` e `SuitRendererImpl` come in Interfaces; i quattro JUnit con i nomi e i casi del brief
  (`SuitRendererImplTest` senza direttive Stonecutter e senza `RenderUtil`); `m4p1_shots.sh` con i passi 9-12, la B e i
  sette controlli; il controllo `nudo` e `solo-tuta` hanno la forma esatta di quelli di `m3d_shots.sh` (righe 278-288 di
  quello script: `uguali base-prima braccio-* base-senza`). `PilotPose.applies` non ha piu' chiamanti in nessun
  sorgente (all'HEAD lo chiamavano solo `onBeforeHand` e `onAfterHand`, `graphify callers applies`). Nessuna correzione.
- `./gradlew --console=plain :1.21.1-neoforge:test --rerun` -> `BUILD SUCCESSFUL`, 474 JUnit, nessun fallimento
  (`PilotPoseTest` 11, `FirstPersonArmTest` 8, `HudLayoutTest` 12, `SuitRendererImplTest` 3); `bash
  tools/check_sources.sh` -> `OK sources`.
- Commit `6befe22` (Step 1-4, con `m4p1_shots.sh` ancora con `ARM_RECT` vuoto e `MAP_MIN_HALF` provvisoria).

### Lo Step 6: la faccia davanti dei pezzi sotto il gomito

La strada 1 di chi coordina: K 1,3, `armShiftPx` 0, sopra il gomito, la mano e il telaio non cambiano; cambia solo la
faccia davanti (z minima) delle scatole dei pezzi del braccio sotto il gomito, a sinistra lo specchio.

- **Le facce scelte** (`tools/art/heavy_placeholder.py`): lo spazio dei pezzi sotto il gomito, `PIECE_FOREARM`, finisce
  davanti a z -2 invece di -2,75; ogni zona ha la sua faccia davanti, `FOREARM_FRONTS`, scalate nell'ordine del pacchetto
  (n davanti, poi p1, poi p2, come oggi -2,75/-2,5/-2,25):
  - `n` a z -2: e' l'unico valore possibile, perche' il suo dietro e' a -1,75 e lo spessore minimo e' 0,25 (spessa
    0,25: `(-9,5; 14,75; -2) -> (-7; 15,5; -1,75)`);
  - `p1` a z -1,95, `COPLANAR_INSET` dietro n (il rientro di design §4.5): `(-8,5; 14,25; -1,95) -> (-5,75; 17,75; 2)`;
  - `p2` a z -1,75, in tutte le scatole sotto il gomito, sopra e sotto il polso. Sotto il polso le lastre di p2 davanti
    al polso hanno il dietro a -1,75 (la faccia davanti del polso) e quelle davanti al palmo, accanto al pollice e sopra
    il pollice a -1,5: con una faccia fra -2 e -1,75 le prime sarebbero piu' sottili di 0,25 (il generatore si
    ferma con un errore), a -2 p2 starebbe sul piano di n dove si coprono, a -1,75 le due lastre davanti al polso
    (`x -8,5..-6,5` e `-6,5..-6`, `y 13,75..14`) non ci sono piu' (p2 passa da 15 a 13 scatole per stato) e le altre
    sono spesse 0,25. Le due lastre della tabella dello Step 6, al polso `(-6; 13,75; -1,75) -> (-5,75; 14; 1,95)` e
    accanto al pollice `(-6; 12,75; -1,75) -> (-5,75; 13,75; -1,5)`, sono fra queste; l'avambraccio
    `(-9,45; 14; -1,75) -> (-5,8; 17,8; 1,95)`.
  - Scartate: tutte e tre a -2 (n, p1 e p2 sullo stesso piano dove si coprono); lo scalino di oggi spostato indietro di
    0,75 (n -2, p1 -1,75, p2 -1,5: p2 sul piano della faccia davanti dell'avambraccio del telaio, -1,5, che sta dentro
    p1 e p2, e la lastra accanto al pollice sparirebbe); p2 a -2 sotto il polso e a -1,9 sopra (uno scalino di p2 al
    polso e un margine di 2 pixel invece di 4 nella proiezione).
- **La proiezione** (`task-6-prove/proiezione/proiezione-dopo.txt`, `proj.py heavy` sulla geometria generata):
  nessuna scatola nella barra; il braccio armato `250x171+669+369`, con il bordo sinistro del telaio nudo
  (`telaio 192x171+669+369`; prima `tutto 263x171+656+369`). **La colonna piu' a sinistra (669) e' del pollice del
  telaio**, il cubo `frameRightArm (-6,5; 11,75; -2,25) -> (-6; 13,25; -1,5)`, `32x55+669+404`; il pezzo piu' a sinistra
  e' p1 dell'avambraccio, dalla colonna 673 (prima 656), poi p2 dalla 678 (le lastre al polso e accanto al pollice,
  prima 665) e dalla 680 (l'avambraccio), n dalla 700.
- **Le facce sullo stesso piano** (`task-6-prove/coplanari/`, `*-prima.txt` e `*-dopo.txt`, con `python3 -I` da fuori
  dal repository; le uscite "prima" sono uguali a quelle della correzione del Task 5): `coplanar.py` uguale, nessuna
  coppia nuova e nessuna tolta. Cambia una sola coppia in `exposed.py` e `visible.py`, il gradino del gomito fra il
  telaio del braccio e p1 (`y min = 17,75`, una delle tre coppie "che non sono di p2" di design §4.5, visibile da
  sotto): esposta da 0,891 a 1,781 px², visibile (senza il torso) da 3,875 a 5,388 px², per braccio. Sotto il gomito
  p1 e p2 ora cominciano piu' indietro, e la striscia della faccia di sotto della parte sopra il gomito fra z -2,5 e
  -1,95 non ha piu' pezzi sotto; sopra il gomito non cambia nulla, come vuole la decisione. L'elenco di design §4.5 e'
  di chi coordina: i numeri nuovi sono questi.
- **Il test** (`HeavyPlaceholderGeometryTest`, nessun metodo nuovo):
  - `everyBoneFillsItsEnvelopeExceptTheVoids` esclude per nome (`SHRUNK_FRONT`, `piece(Right|Left)Arm_s[0-3]_n`) il
    lato "z min" della zona n e vuole che arrivi esattamente a z -2, la faccia davanti di `PIECE_FOREARM`, cosi'
    l'eccezione puo' fallire; il perche' nel Javadoc (design exoframe pesante §10.4: la scatola che entra nella barra si
    stringe, e K resta). p1 e p2 toccano ancora il loro davanti sopra il gomito.
  - Il predicato esatto del riempimento: n in `PIECE_FOREARM` (davanti a -2), p1 in `P1_FOREARM` (davanti a
    `P1_FOREARM_FRONT`, -2 + 0,05), p2 in `COPLANAR_FOREARM_SPACE` e `COPLANAR_HAND_SPACE` con il davanti a
    `P2_FOREARM_FRONT` (-1,75); `BEHIND_THE_WRIST` com'era. `forearmIsNoWiderThanTheRealOne` usa il nuovo
    `PIECE_FOREARM`, quindi fallisce se il taglio si toglie.
  - I tre ritocchi della revisione del Task 5: (a) il docstring di `boxes()` nomina il passo `inset_back()`; (b) la
    griglia di `assertFillsItsShape` ha anche l'ingombro con le facce di `COPLANAR_FACES` rientrate (un aiuto,
    `insetEnvelope`, che usa anche `wanted`) e i nuovi spazi dei pezzi; (c) le due righe oltre 120 colonne (175 e 566)
    sono a capo; nessuna riga del file supera 120 caratteri.
- **TDD**: RED `./gradlew --console=plain :1.21.1-neoforge:test --tests
  'com.toxineren.exoframes.art.HeavyPlaceholderGeometryTest'` sulla geometria di prima -> 2 su 9 falliti
  (`everyBoneFillsItsEnvelopeExceptTheVoids`: `pieceRightArm_s0_p1 at [-8.375, 15.0, -2.375]: cubes covering the
  point, where the placeholder wants none`; `forearmIsNoWiderThanTheRealOne`: `pieceRightArm_s0_p1 below the elbow is
  wider than [-9.5, -Infinity, -2.0, -5.75, 17.75, 2.0]`), come atteso (`task-6-prove/tdd/red-segnaposto.txt`). GREEN
  dopo `python3 -I tools/art/heavy_placeholder.py` (cambia solo il JSON della geometria, le due PNG uguali al byte) ->
  9 su 9 (`green-segnaposto.txt`); `bash tools/check_art.sh` -> `OK art`; `:1.21.1-neoforge:test` -> 474;
  `check_sources.sh` -> `OK sources`.
- Commit `a7d487f` (generatore, geometria, test).

### Lo Step 5 da capo, dopo lo Step 6

Scatti, uscite e `log-check.txt` (vuoti) in `task-6-prove/client/dopo-step6/<variante>/`; le cartelle intere nel blocco
appunti, `<scratchpad>/t6r/m4p1/<variante>/`.

- **1.21.1-neoforge** (A 216 s, B 86 s; `log-check.txt` vuoto nelle due): tutti ok tranne `criteri` e `mancino`,
  KO solo per `ARM_RECT` vuoto ("da misurare", il resto ok). Misure: `criteri` 28777 px, copertura 5,55, mirino 0,
  **barra 0**, HUD 0, **`249x170+670+370`** (la geometria vera `231x170+670+370`, design §10.4: stessa colonna a
  sinistra, la 670, e la stessa altezza; 18 pixel piu' largo verso destra, le scatole piene); `nudo` 21177 px, 4,09,
  barra 0, `190x170+670+370` (uguale a prima e alla geometria vera); `mancino` barra 0, `249x170+41+370`, specchiato
  `249x170+670+370` (lo specchio esatto), magenta 21863, il 100 % del destro; `mappa` 11542 a sinistra
  (`254x133+59+407`) e 12290 a destra (`260x139+637+401`); `controllo` e `mancino-controllo` 18075 come prima.
  Scritti `ARM_RECT=249x170+670+370` e `MAP_MIN_HALF=5770` (la meta' di 11542, la meta' con meno magenta, alla
  decina), con i valori accanto; `CONTROL_MIN=9030` c'era. `M4P1_SOLO_CONTROLLI=1` sulla stessa cartella ->
  `OK 1.21.1-neoforge` (`solo-controlli.txt`).
  - `indossato`: `294x308+332+215`, 22981 magenta, cima 215 e fondo 522, rapporto 1,33: la cima con il limite della
    testa, come nella prima esecuzione (`WORN_RECT=288x308+336+215`; il controllo legge solo cima e fondo).
  - `finestra` 8882 in `92x121+434+314`; `torso` 0.
  - **`HudLayoutTest`**: il braccio armato torna alla colonna 670 e alla riga 370, quindi 95 e 85 restano
    ((670 / 2) - 240 = 95, (540 - 370) / 2 = 85).
  - Guardati: `braccio-pesante` (il pugno grigio in alto, i pezzi magenta dell'avambraccio, la zona n scura, una
    striscia grigia, la faccia davanti del polso del telaio, che le lastre di p2 non coprono piu'; tutto a destra della
    barra, che non tocca); `mappa` (le due braccia ai lati, le mani agli angoli in basso); `pugno-fronte` (spada e
    piccone alle due mani, tagliati dal bordo in basso); `pugno-retro` e `pugno-tre-quarti` (come nella prima
    esecuzione: da dietro il busto pieno copre quasi tutto il pugno; di tre quarti un pezzo scuro dell'oggetto a
    sinistra); `mancino/braccio-mancino` (lo specchio, accanto alla barra a sinistra).
- **I negativi dei controlli nuovi** (`task-6-prove/client/dopo-step6/negativi-1.21.1-neoforge.txt`, ciascuno su una
  copia della cartella con uno scatto sostituito, `M4P1_SOLO_CONTROLLI=1`): `controllo` KO con `base-senza` al posto di
  `base-prima` (0 pixel); `criteri` KO con la coppia del braccio della prima esecuzione, il segnaposto con le scatole
  piene (barra 804, `261x170+658+370` fuori da `ARM_RECT`); `nudo` KO con la coppia del pesante dipinto al posto di
  quella del nudo (21863 magenta); `solo-tuta` KO con `base-prima` al posto di `braccio-pesante` (18075 uguali su
  18075); `mappa` KO con `braccio-pesante` al posto di `mappa` (sinistra 0); `mancino-controllo` KO con gli scatti
  della mano destra (riquadro `161x149+677+391`); `mancino` KO con la coppia del destro (HUD 8480, specchiato
  `249x170+41+370`). Ogni controllo nuovo puo' fallire.
- **1.20.1-forge** (A 258 s, B 95 s, log vuoti): `OK 1.20.1-forge`, le stesse misure al pixel di 1.21.1-neoforge nei
  controlli del braccio (`criteri` `249x170+670+370` 28777, `nudo`, `mappa` 11542 e 12290, `mancino` 21863);
  `sagoma` 25818, `indossato` `293x308+332+215` (cima 215, fondo 522), `finestra` 8869 in `92x121+434+314`, `torso` 0.
- **Lo scatto a due colori** (p1 `FF00FF`, p2 `00FF00`, `debug wear heavy scrap 0 FF00FF 00FF00`, in F come il passo
  del braccio; un'esecuzione di `client_shot.sh` a parte, fuori dalla sequenza): su 1.20.1-forge
  (`task-6-prove/bicolore/braccio-bicolore-1.20.1-forge.png`, ingrandito 16 volte in `...-x16.png`, il ritaglio
  `100x70+665+430`): i confini fra p1 (magenta), p2 (verde), la zona n (scura) e il polso del telaio (grigio) sono
  scalini netti, senza strisce alternate: nessuna faccia di p1 e p2 si contende la profondita'. La sottile riga verde
  fra il polso grigio e p1 e' la faccia davanti di p2 fra y 14 e 14,25, dove p1 non c'e'.
- **1.20.1-fabric** (A 213 s, B 87 s, log vuoti) e **1.21.1-fabric** (A 224 s, B 85 s, log vuoti): `OK 1.20.1-fabric`,
  `OK 1.21.1-fabric`. Il braccio, il nudo, la mappa e il mancino con le stesse misure al pixel delle altre due. **I
  controlli del pilota passano sulle due Fabric**: `finestra` 8870 in `91x121+434+314` su tutte e due, `torso` 0
  (nello scatto intero 9024 e 4670, le braccia); `indossato` `292x308+333+215` (22845) e `295x308+331+215` (22952),
  cima 215 e fondo 522; `cella` 600 (di giorno 601 su 1.20.1-fabric, il pixel della mano gia' noto). Scritti i valori
  delle due Fabric accanto a `WINDOW_RECT`, `TORSO_MAX` e `WORN_RECT` nello script e nelle righe `finestra`, `torso` e
  `indossato` del README. Guardati `braccio-pesante` e `finestra` delle due Fabric: uguali a quelli di 1.21.1-neoforge.
- **Lo scatto a due colori su 1.21.1-neoforge** (`task-6-prove/bicolore/braccio-bicolore-1.21.1-neoforge.png` e
  `-x16.png`): confini netti, nessuna striscia alternata fra p1 e p2, come su 1.20.1-forge. Confrontati i ritagli
  `300x170+660+370` delle due varianti: la maschera della faccia verde piu' chiara (0,176,0) e' identica (0 pixel
  diversi), alcune facce differiscono di un livello di colore (magenta 148 contro 147), e con `-fuzz 1%` restano 1065
  pixel diversi su 51000, quasi tutti dell'erba dello sfondo: stessa forma, non uguali al bit.
- Commit `a02680d`: `m4p1_shots.sh` (`ARM_RECT`, `MAP_MIN_HALF`, i valori delle Fabric, i tempi) e
  `tools/client/README.md` (il paragrafo della sequenza con il braccio, la mappa, il pugno e la B; le sette righe dei
  controlli nuovi con le immagini sbagliate che rifiutano, provate; `indossato` con `WORN_RECT` nuovo; le soglie; che
  cosa guardare e che cosa la sequenza non prova; i tempi).

### Le tre scelte dell'implementatore di prima, controllate

Le tengo tutte e tre.

1. **`WORN_RECT` rimisurato con il limite della testa** (`288x308+336+215`, prima `274x303+343+220`). Il controllo
   `indossato` legge solo la riga in cima e quella in fondo; con il limite la testa della tuta si ferma a 20 gradi in
   giu' invece di seguire i 36 dell'inclinazione della vista da dietro, e il bordo in alto dell'elmo sale. Nelle mie
   quattro esecuzioni la cima e' 215 e il fondo 522 su tutte le varianti (larghezze da 292 a 295, le braccia), il
   rapporto con il telaio di oggi 1,33 (308 / 231), dentro 1,26-1,45. E' l'effetto voluto del limite, non un
   allentamento: la tolleranza resta 2 pixel, e una testa senza limite tornerebbe a 220 (5 righe, fuori tolleranza).
2. **Nessun `$F1` in piu' dopo il pilota.** Ho seguito F1 e F5 nell'array dei passi: F1 nasconde l'interfaccia dopo
   l'attesa iniziale, la rimostra per le due viste della cella, la nasconde all'inizio del pilota e la rimostra alla fine
   del pilota (`"$F5" "$F1" "$W off"`), dove anche F5 torna alla prima persona. Il braccio comincia quindi con
   l'interfaccia visibile e in prima persona; un F1 in piu' la nasconderebbe, e con lei la mano (ogni controllo del
   braccio leggerebbe 0). Il brief scriveva quel F1 prima che il passo del pilota del Task 5 finisse con l'interfaccia
   visibile; la fine dell'esecuzione A resta in prima persona con l'interfaccia visibile (il pugno chiude con
   `"$F5" "$F5" "$F1"`), come vogliono i tre scatti di `client_shot.sh`.
3. **`PilotPose.applies` tolto.** All'HEAD lo chiamavano solo `onBeforeHand` e `onAfterHand` (`graphify callers
   applies`, che lo conferma con rg); ora i due punti d'ingresso prendono la vista una volta sola
   (`SuitLayer.suitView(player)`, non spettatore, vista non null) per la tabella della corporatura, come gia'
   `onScale` e `onModelPrepared`, e `applies` sarebbe rimasto senza chiamanti in tutti i sorgenti. Il Javadoc di
   `onScale`, che lo citava, dice le condizioni per esteso.

### Per chi coordina: design §4.5 e §10.4

- Design §4.5 dice ancora "i pezzi in x -9,5..-5,75 e z -2,75..2" per l'avambraccio e "non e' piu' largo di quello
  vero, cosi' il braccio in prima persona non e' piu' grosso". Con lo Step 6 lo spazio dei pezzi sotto il gomito e'
  z -2..2, con le facce davanti n -2, p1 -1,95, p2 -1,75. Il braccio armato comincia alla colonna 670 come la
  geometria vera e il telaio nudo, ma resta piu' largo della geometria vera verso destra, 249 contro 231 pixel (la
  colonna di destra 918 contro 900): nella proiezione la colonna di destra e' della scatola piena di p2
  dell'avambraccio, che arriva fuori fino a x -9,45. Il lato verso la barra coincide; la frase "non e' piu' grosso" vale per il bordo verso la barra, non per la larghezza intera.
- La coppia del gradino del gomito (telaio del braccio e p1, `y min 17,75`) cresce: esposta da 0,891 a 1,781 px², e
  senza torso visibile da 3,875 a 5,388 px², per braccio (sopra, "Le facce sullo stesso piano").
- `HudLayoutTest`: 95 e 85 restano, ora che il braccio armato comincia alla colonna 670 e alla riga 370 (design §10.4:
  "95 e 85 si rimisurano sul segnaposto": rimisurati, uguali).
- Due lastre di p2 davanti al polso non ci sono piu', e la faccia davanti del polso del telaio (grigia) si vede fra la
  mano e i pezzi, in prima persona come una striscia grigia sopra la zona n.
- **`m3d_shots.sh` sulle quattro varianti** (il braccio del telaio di oggi; `task-6-prove/m3d/<variante>.txt`): `OK`
  su tutte e quattro, i quattordici controlli ok com'erano: `criteri` 45442 px, 8,77, `286x205+674+335`; `nudo`
  40026, 7,72, `260x205+700+335`; `mappa` 23086 e 28977; `specchio` 39962 e 39962, scarti 0; `controllo` 18075.
  Esecuzioni A e B: 118 e 85 s su 1.21.1-neoforge, 126 e 89 s su 1.20.1-forge, 120 e 78 s su 1.20.1-fabric, 111 e
  77 s su 1.21.1-fabric. Le stesse misure della 3d e dello spike 4 (design §10.4).

### Lo Step 7: i documenti e i comandi di fine task

- **I documenti**: `tools/client/README.md` e i commenti di `m4p1_shots.sh` (commit `a02680d`, sopra);
  `docs/compat.md` era gia' fatto negli Step 1-4 (commit `6befe22`): ricontrollato, i numeri della corporatura nei
  paragrafi di `PlayerRendererMixin` e `ItemInHandLayerMixin` e il limite della testa in "SuitRenderer" sono quelli del
  codice. Il design (§4.5, §11) non l'ho toccato.
- **I comandi di fine task** (uscite in `task-6-prove/fine/`), all'HEAD `a02680d` con l'albero di lavoro pulito:
  - `./gradlew --console=plain :1.20.1-forge:build :1.20.1-fabric:build :1.21.1-fabric:build :1.21.1-neoforge:build
    :1.20.1-forge:collectJar :1.20.1-fabric:collectJar :1.21.1-fabric:collectJar :1.21.1-neoforge:collectJar` ->
    `BUILD SUCCESSFUL in 30s` (52 task, 32 eseguiti); nessun avviso del compilatore.
  - Il conto dei JUnit (il comando del brief), nessun fallimento ne' errore nei rapporti XML:

    ```
    1.20.1-forge 474
    1.20.1-fabric 474
    1.21.1-fabric 474
    1.21.1-neoforge 474
    ```

  - `bash tools/check_sources.sh` -> `OK sources`; `bash tools/check_jars.sh` -> `OK jars`; `bash tools/check_data.sh`
    -> `OK data`; `bash tools/check_art.sh` -> `OK art`; `bash tools/client/arm_measure.sh --selftest` ->
    `OK arm_measure`; `bash tools/client/client_shot.sh --selftest` -> `OK passi`.
  - `bash tools/run_gametests.sh` (uscita 0, 10:30:38-10:32:48 UTC):

    ```
    OK 1.20.1-forge: 295 test obbligatori passati, nessun avviso fuori elenco
    OK 1.20.1-fabric: 295 test obbligatori passati, nessun avviso fuori elenco
    OK 1.21.1-fabric: 295 test obbligatori passati, nessun avviso fuori elenco
    OK 1.21.1-neoforge: 295 test obbligatori passati, nessun avviso fuori elenco
    ```

### Commit e file cambiati (ripresa)

- `6befe22` client: l'oggetto nel pugno del pesante, il suo braccio in prima persona con K 1,3 e la testa della tuta al
  piu' 20 gradi in giu' (gli Step 1-4 ereditati: `PilotPose`, `FirstPersonArm`, `SuitRendererImpl`, i tre JUnit di
  `client/` e `SuitRendererImplTest`, `m4p1_shots.sh`, `docs/compat.md`).
- `a7d487f` art: il davanti dei pezzi dell'avambraccio del pesante stretto, fuori dalla barra in prima persona
  (`tools/art/heavy_placeholder.py`, `geo/exoframe_heavy.geo.json`, `HeavyPlaceholderGeometryTest`; le due PNG non
  cambiano).
- `a02680d` tools: il braccio del pesante misurato in `m4p1_shots.sh`, i valori del pilota su Fabric e il README
  della sequenza (`tools/client/m4p1_shots.sh`, `tools/client/README.md`).
- Rispetto a 69bb99d: 13 file, tutti nell'elenco del task (con lo Step 6). Nulla in `graphify-out/` o fuori da questa
  cartella in `.superpowers/`; nessun push, nessun amend. Il grafo e' indietro rispetto al codice (non l'ho
  aggiornato, come vuole l'incarico).

### Autorevisione (ripresa)

- Letto il diff da 69bb99d. Commenti e Javadoc in italiano con apostrofi ASCII, citano il design (§3.2, §3.5, §4.5,
  §10.3, §10.4), mai piano, task o revisione; identificatori, messaggi delle asserzioni e log in inglese; nessuna riga
  oltre 120 caratteri nei file toccati, salvo una di `PilotPose.java` (riga 51, 121 caratteri) che c'era gia'
  all'HEAD e non e' del task; `git diff --check` pulito.
- I controlli nuovi possono fallire, ciascuno provato su una copia degli scatti; l'esclusione per nome della zona n
  vuole il valore esatto (-2), quindi fallisce se il taglio cambia; `forearmIsNoWiderThanTheRealOne` fallisce se il
  taglio si toglie (il RED). Nessuna soglia allentata: `ROW_TOL` 2, `MIRROR_TOL` 12, i criteri (b) e (c) come in
  `m3d_shots.sh`; `ARM_RECT` e `MAP_MIN_HALF` dalle misure, con la regola della meta' alla decina.
- Margine zero (punto 5 della decisione): `barra` 0 con i pezzi e 0 nudo su tutte e quattro le varianti, il braccio
  armato dalla colonna 670 come il nudo; non ho dovuto stringere di piu'. Nella proiezione il pezzo piu' a sinistra
  (p1, colonna 673) sta 4 colonne a destra del pollice (669).

### Problemi e dubbi (ripresa, per chi coordina)

1. **Design §4.5 da aggiornare** (di chi coordina): lo spazio dei pezzi dell'avambraccio e' ora z -2..2 (n -2, p1
   -1,95, p2 -1,75); la coppia del gradino del gomito cresce (esposta 0,891 -> 1,781 px², visibile senza torso
   3,875 -> 5,388); "non e' piu' grosso" vale per il bordo verso la barra (colonna 670 come la geometria vera), non per
   la larghezza (249 contro 231 pixel: la scatola piena di p2 dell'avambraccio, fuori fino a x -9,45).
2. **Le due lastre di p2 davanti al polso non ci sono piu'**: con la faccia davanti di p2 a -1,75 coincidono con la
   faccia davanti del polso del telaio; in prima persona si vede una striscia grigia (il polso) fra la mano e i pezzi.
   Un'alternativa era p2 a -2 sotto il polso e a -1,9 sopra (le lastre spesse 0,25 restano), con uno scalino di p2 al
   polso e meno margine dalla barra nella proiezione (2 colonne invece di 4): l'ho scartata.
3. **Gli scatti del pugno da dietro** (`pugno-retro`, `pugno-tre-quarti`): come nella prima esecuzione, il busto pieno
   del segnaposto copre quasi tutto il pugno; di fronte spada e piccone sono alle mani. Non cambia con lo Step 6.
