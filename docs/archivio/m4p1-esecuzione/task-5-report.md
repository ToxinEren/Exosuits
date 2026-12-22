# Task 5: il segnaposto intero e il pilota nell'abitacolo — rapporto

Stato: DONE_WITH_CONCERNS. Due commit sul ramo, firmati dall'ambiente, non pushati:

- `fda5f15` art, client: il segnaposto intero del pesante (mano, avambraccio, abitacolo, finestra) e il pilota
  visibile solo senza torso (il lavoro del task, con i file del brief);
- `e1c7a9e` tools, docs: che cosa provano i controlli del pilota di m4p1_shots.sh, e i conti del segnaposto intero
  (solo testi, dopo la mia rilettura finale: vedi "Autorevisione").

Dopo la revisione (Important 1), due commit in piu', in fondo in "Correzione 1": `97e0eab` e `ae96826`.

BASE `9212c74610f5e45ed9219ae18fc460f42fcaa499`, ramo `m4p1-pesante`. Le prove sono in `task-5-prove/` accanto a
questo rapporto: `tdd/` (RED, GREEN, le tre mutazioni), `coplanari/` (gli script e le loro uscite), `client/` (gli
scatti del pilota e del pesante delle due varianti, i log delle esecuzioni, le maschere di differenza e gli
ingrandimenti, i due negativi, i solo-controlli finali), `m3a/`, `fine/` (lo script e le uscite dei comandi di fine
task). Le cartelle intere delle esecuzioni sono nel blocco appunti della sessione,
`<scratchpad>/m4p1/` e `<scratchpad>/m3a/`.

## Che cosa ho fatto

- **Il segnaposto intero** (`tools/art/heavy_placeholder.py`, design exoframe pesante §4.5). Oltre al tunnel della
  cella: l'abitacolo (x ±2,75, y 15,75..23, z ±1,5), tolto da ogni osso; la finestra (x ±2,25, y 16,5..22,5,
  z −4..−1,5), tolta dal solo `frameBody`, mentre i pezzi del torso la tengono piena e la chiudono davanti; nel braccio,
  le zone del design: sopra il gomito (y 17,75) l'ingombro; sotto, nel telaio l'avambraccio (x −8,25..−6,25,
  z −1,5..1,5, dal polso a y 14 al gomito) e i 12 cubi della mano del pacchetto, dritti; nei pezzi l'ingombro dentro
  lo spazio dell'avambraccio (x −9,5..−5,75, z −2,75..2) e fuori dalla mano. Le funzioni nuove: `clip` (la parte di una
  scatola dentro un'altra), `arm` (le zone del braccio) e `voids` (i vuoti di un osso, nell'ordine: abitacolo,
  finestra, tunnel, mano). L'abitacolo si toglie prima del tunnel, cosi' p1 del torso ha un cubo intero davanti
  all'abitacolo che chiude la finestra. Le tre uscite rigenerate: cambia solo la geometria (303 cubi, prima 109); le
  due PNG sono uguali byte per byte. `bash tools/check_art.sh` -> `OK art`.
- **Il rientro di 0,05 px della regola di design §4.5 nella forma intera** (vedi "Facce complanari"): dal polso al
  gomito le facce di p2 dell'avambraccio sullo stesso piano di quelle di p1 rientrano (il fianco interno x −5,75 ->
  −5,8; il dietro z 2 -> 1,95; il gradino del gomito y 17,75 -> 17,8), in ogni stato, a sinistra lo specchio
  (`COPLANAR_FOREARM` nel generatore e nel test). Sotto il polso no: accanto al pollice e al polso p2 e' spesso
  proprio 0,25 px (`MIN_THICKNESS`), e con il rientro diventerebbe 0,2 (provato: `ValueError ... scatola
  (-8.5, 13.75, 1.75) -> (-6.5, 14, 1.95) piu' sottile di 0.25 px`, e per x `(-6, 13.75, -2.25) -> (-5.8, 14, 2)`).
  Per lo stesso motivo il braccio si divide in zone prima di tagliarlo: tagliare con una sottrazione "prima x" un
  vuoto che copre solo y >= 14 lascerebbe una lastra di 0,05 px sotto il polso.
- **`PilotPose.hiddenParts`** con la regola della corporatura della vista (`SuitView.build()`, letta dal segnaposto
  del torso, DEC-23): oggi invariata; nel pesante le gambe sempre e testa, busto e le due braccia solo con il torso
  (design exoframe pesante §3.2, domanda 6). Uno switch esaustivo, come gli altri sulla corporatura: una terza
  corporatura non compila finche' non ha la sua regola. Javadoc del metodo e della classe aggiornati.
- **`HeavyPlaceholderGeometryTest`**: i tre test nuovi del piano (`handIsTheTwelveCubesOfThePackage`,
  `forearmIsNoWiderThanTheRealOne`, `cockpitIsEmptyAndTheWindowOpen`); i due Minor del 1b:
  - (b) niente stato statico che cambia: la geometria, la descrizione e le ossa sono `static final` costruite una
    volta al caricamento della classe, in collezioni che non si modificano (`Stream.toList()`,
    `Collections.unmodifiableMap`), e anche `ENVELOPES` (prima una `LinkedHashMap` riempita in un blocco statico);
    niente piu' `@BeforeAll`. L'identificatore si controlla nel caricamento, ora anche quello della geometria di oggi.
  - (a) la prova del riempimento, scritta esatta dalle tabelle: `everyBoneStaysInsideItsEnvelopeAndTouchesIt` diventa
    `everyBoneFillsItsEnvelopeExceptTheVoids` (stesso conto dei test) e, oltre al contenimento e al contatto con i sei
    lati, vuole che i cubi di ogni osso riempiano esattamente la forma del segnaposto, senza sovrapporsi: un predicato
    indipendente (`wanted`: l'ingombro con le facce di `COPLANAR_FACES` rientrate, meno abitacolo, finestra e tunnel,
    con la cella, la mano, l'avambraccio del telaio, lo spazio dei pezzi e l'eccezione `COPLANAR_FOREARM`), provato
    al centro di ogni cella della griglia fatta da tutte le coordinate (dei cubi, dell'ingombro e delle scatole dei
    vuoti): ogni cella e' tutta dentro o tutta fuori da ogni scatola, quindi la prova e' esatta. Le coordinate uguali a
    meno di 1e-6 si fondono (il file arrotonda a quattro decimali).
- **`PilotPoseTest`**: `heavyHidesTheHeadBodyAndArmsOnlyWithTheTorso`, come nel piano.
- **`m4p1_shots.sh`**: nell'esecuzione A, dopo la cella, il passo 8 "pilota" in P; i controlli `finestra` e `torso`;
  `WINDOW_RECT`, `PILOT_MIN` e `TORSO_MAX` in testa con i valori misurati; `TORSO_RECT` calcolato da `WINDOW_RECT`.
  Al passo del piano ho aggiunto `$F1` prima delle due F5 e dopo l'ultima: le viste in terza persona vogliono
  l'interfaccia nascosta (Global Constraints, "Le viste in terza persona e da osservatore stanno fra due
  `@tieni F1 0.2`"), e dopo la cella l'interfaccia e' visibile. Undici scatti; commento di testa aggiornato (i passi,
  il posto P, i controlli con le immagini che rifiutano, che cosa guardare, che cosa non prova).
- **Documenti**: `tools/art/README.md` (il segnaposto intero), `tools/client/README.md` (la sequenza, i due
  controlli, i tempi), `docs/compat.md` ("Disegno del giocatore": la regola del pesante, in due frasi).

## TDD

- Prima del RED, il Minor 4 del 1b (stato statico) da solo: la classe ancora 6 test verdi, `PilotPoseTest` 8.
- **RED** (`task-5-prove/tdd/red.txt`): `./gradlew --console=plain :1.21.1-neoforge:test --tests
  'com.toxineren.exoframes.art.HeavyPlaceholderGeometryTest' --tests 'com.toxineren.exoframes.client.PilotPoseTest'`
  -> `18 tests completed, 4 failed`, `BUILD FAILED`: esattamente i quattro nuovi, per la ragione attesa:
  - `forearmIsNoWiderThanTheRealOne`: `frameRightArm below the elbow is wider than the forearm [...]:
    [-9.5, 10.75, -3.625, -3.547, 23.5, 2.75]` (il braccio del cancello e' il suo ingombro intero);
  - `handIsTheTwelveCubesOfThePackage`: `cubes of frameRightArm ending at y <= 14.25 ==> expected: <12> but was: <0>`;
  - `cockpitIsEmptyAndTheWindowOpen`: `frameBody enters the cockpit: [-5.25, 13.5, -4.0, -1.75, 26.0, 4.75]`;
  - `heavyHidesTheHeadBodyAndArmsOnlyWithTheTorso`: `heavy frame with the helmet and both arms, without the torso
    ==> expected: <[LEGS]> but was: <[HEAD, LEFT_ARM, RIGHT_ARM, LEGS]>` (la regola di oggi applicata al pesante).
- **GREEN** (`task-5-prove/tdd/green.txt`): lo stesso comando -> `BUILD SUCCESSFUL`,
  `HeavyPlaceholderGeometryTest tests=9 failures=0 errors=0`, `PilotPoseTest tests=9 failures=0 errors=0`;
  `bash tools/check_art.sh` -> `OK art`; `./gradlew --console=plain :1.21.1-neoforge:build` -> `BUILD SUCCESSFUL`,
  466 JUnit.
- **La prova del riempimento**, aggiunta dopo il GREEN e provata rompendo il generatore (tre copie modificate nel blocco
  appunti, che scrivono nelle risorse; poi rigenerato con quello vero, `OK art`; `task-5-prove/tdd/mutazione-*.txt`).
  Ogni volta fallisce solo `everyBoneFillsItsEnvelopeExceptTheVoids`, gli altri otto test passano:
  - (a) senza il rientro dell'avambraccio (`COPLANAR_FOREARM = None`): `pieceRightArm_s0_p2 at [-8.975, 14.875,
    1.975]: cubes covering the point, where the placeholder wants none ==> expected: <0> but was: <1>`: togliere
    l'eccezione nominata fa fallire;
  - (b) un buco non voluto in `frameHead` (il Minor 3 del 1b): `frameHead at [0.0, 24.5, -0.5]: ... wants one ==>
    expected: <1> but was: <0>`;
  - (c) la cella scritta due volte: `frameBody at [0.0, 17.625, 2.875]: ... wants one ==> expected: <1> but was: <2>`.

## Facce complanari della forma intera (design §4.5, la regola del rientro)

Strumenti (nel blocco appunti, fuori dal repository, lanciati con `python3 -I`): gli script del cancello
`task-1d-prove/dopo-D4/coplanar.py` (coppie di facce con la stessa normale sullo stesso piano e sovrapposte, fra le
ossa dello stato 0, sepolte comprese) ed `exposed.py` (la parte non dentro un'altra scatola, con tutti i pezzi
montati); e uno mio, `task-5-prove/coplanari/visible.py`, che per ogni coppia conta la parte della sovrapposizione
davanti a cui c'e' aria collegata all'esterno (riempimento dall'esterno su una griglia delle coordinate delle scatole,
esatto) con disegnati solo i telai e i pezzi delle due ossa: cosi' una faccia sepolta in un pezzo che puo' mancare
conta, e una faccia dentro un vuoto chiuso no. Uscite in `task-5-prove/coplanari/`: `*-dopo.txt` sulla forma finale,
`visible-forma-del-design-senza-rientri.txt` sulla forma del design senza i rientri nuovi.

Coppie nuove, aree per braccio o per lato (visibile con `visible.py`; fra parentesi `exposed.py`):

| Piano | Ossa | Forma del design | Dopo | Che cosa ho fatto |
|---|---|---|---|---|
| x -5,75, il fianco interno dell'avambraccio | p1 / p2 del braccio | 11,69 (0: con tutti i pezzi lo copre il torso) | 0 | p2 rientra a -5,8, dal polso al gomito |
| z 2, il dietro dell'avambraccio | p1 / p2 del braccio | 9,63 (6,83) | 0 | p2 rientra a 1,95, dal polso al gomito |
| y 17,75, il gradino del gomito | p1 / p2; telaio / p2 | 2,94; 3,18 | 0 | il gradino di p2 sale a 17,8 |
| z 2 | p2 del braccio / telaio della gamba | 1,13 | 0,63 | rientrato dal polso in su; sotto il polso no (sotto) |
| y 17,75, il gradino del gomito | telaio del braccio / p1 | 3,88 (0,89) | 3,88 | nulla: non e' p2 |
| z 2 | p1 del braccio / telaio della gamba | 0,38 | 0,38 | nulla: non e' p2 |
| x ±6,25 | la quarta colonna di dita / il fianco del telaio della gamba | 3,06 | 3,06 | nulla: telaio contro telaio |
| y 15 | telaio della gamba / p1 della gamba (coppia di prima) | 1,31 | 1,31 | nulla: non e' p2 |
| x ±2,75, y 15,75 e 23, z ±1,5: le pareti dell'abitacolo | frameBody / p1 / p2 del torso | 0 (da 12,9 a 39,9) | 0 (uguale) | nulla, come il tunnel |

- **Il rientro dell'avambraccio** (`COPLANAR_FOREARM`): le tre facce di p2 che starebbero sul piano di quelle di p1
  (e del gradino del telaio) dal polso al gomito; e' la regola di design §4.5 applicata alla forma intera, con
  l'eccezione nominata nel test e provata dalla mutazione (a). Sotto il polso p2 resta sui limiti del design: li' il
  fianco interno non ha compagni (p1 comincia a 14,25, il palmo gli sta accanto, non sopra), e il dietro con il
  rientro lascerebbe scatole di 0,2 px dietro il polso e accanto al pollice (`MIN_THICKNESS`, provato).
- **Restano, e chi coordina decide** (preoccupazione 1):
  - le pareti dell'abitacolo fra frameBody, p1 e p2: `exposed.py` le conta (l'abitacolo e' aria), ma con il torso
    montato la finestra e' chiusa e l'abitacolo e' una cavita' chiusa, quindi non si vedono mai (`visible.py`: 0);
    senza torso le ha il solo frameBody. Rientrare solo p2 non separerebbe frameBody e p1, come nel tunnel;
  - il gradino del gomito fra il telaio del braccio e p1 (3,88 px² per braccio senza torso, 0,89 con tutti i pezzi),
    visibile da sotto il gomito: p1 non e' coperto dalla regola;
  - fra braccio e gamba, a riposo: p2 sotto il polso (0,63) e p1 (0,38) contro il dietro del telaio della gamba a
    z 2. Sono complanari solo nella posa di riposo (il telaio piazzato, l'anteprima della stazione); indossato le
    braccia oscillano;
  - la quarta colonna di dita contro il fianco del telaio della gamba a x ±6,25 (3,06): nel file si', nel gioco no,
    perche' GeckoLib sposta le gambe di 0,1 px in x (`GeoArmorRenderer.applyBaseTransformations`:
    `rightLeg.updatePosition(rightLegPart.x + 2, ...)` con `x` = -1,9 a riposo; sorgenti 4.9.3, righe 624-625). A
    riposo la mano entra in parte nell'ingombro del telaio della gamba (la quarta colonna e il palmo fino a
    x -6,25): sono i numeri del design, non li ho toccati;
  - la cima del telaio della gamba contro quella di p1 a y 15 (1,31): una coppia di prima, che a riposo copriva il
    braccio largo del cancello e che l'avambraccio stretto scopre (camminando era gia' scoperta).
- **Sparita**: la coppia di 0,75 px² per braccio a x ±9,5 fra il telaio del braccio e la zona `n` (sotto il gomito il
  telaio del braccio non arriva piu' a x -9,5).
- **Design §4.5 da aggiornare** (non e' fra i miei file): "in quattro piani" (ora anche i tre dell'avambraccio),
  "0,75 px² per braccio a x ±9,5 contro il telaio" (sparita), e le coppie che restano qui sopra.
- **Nel client vero**: nessuna striscia sull'avambraccio nelle viste prese (piazzato-pesante e torso di fronte,
  indossato-pesante da dietro); l'incavo della cella da dietro e' mescolato come prima (stesso aspetto negli scatti
  di riferimento della prima unione: e' l'eccezione del tunnel). Una cosa nuova: in `indossato-pesante` (da dietro,
  dall'alto) una riga chiara sottile al polso, il gradino di 0,05 px fra la zona della mano di p2 (z fino a 2) e
  quella dell'avambraccio (z fino a 1,95), la cui faccia di sopra prende la luce. Non e' uno sfarfallio.

## Client vero

Esecuzioni nel blocco appunti (`<scratchpad>/m4p1/<variante>`, `<scratchpad>/m3a/1.21.1-neoforge`), una alla volta.

- `EXO_ACCEPT_EULA=true bash tools/client/m4p1_shots.sh 1.21.1-neoforge <cartella>`, prima esecuzione (188 s, di cui
  182 di `client_shot.sh` con la compilazione della variante): ogni `execute` riuscito, `log-check.txt` vuoto ("nessun
  avviso o errore del mod fuori dall'elenco"); `ok sagoma`, `ok indossato`, `ok cella`; `KO finestra` e `KO torso` "da
  misurare" (WINDOW_RECT vuoto): la differenza dello scatto intero 16768 pixel in `436x264+264+276` (il pilota e le
  braccia) e 4540 in `453x262+255+278` (solo le braccia, "il resto del controllo KO", com'e' giusto senza riquadro).
- **Le misure** (`arm_measure.sh differenza` e le colonne delle maschere di differenza): nella differenza `finestra` -
  `finestra-invisibile` le braccia finiscono alla colonna 369 e cominciano alla 590 (al bordo del busto: di fronte il
  busto, a z -4, copre il braccio, che comincia a x ±3,55 ma sta dietro, a z -3,625; per questo le colonne interne dei
  bracci misurate sono quelle del busto, piu' larghe dei ±3,55 del modello); fra la 370 e la 589 c'e' solo il pilota:
  8871 pixel in `91x121+434+314`, gli stessi con 12 pixel di margine per lato (0,6 px del modello, l'oscillazione da
  ferma all'altezza della finestra). Le braccia non possono entrare in quelle colonne: senza torso le copre il busto,
  con il torso il pezzo del torso (x ±6,75; nella coppia `torso` le braccia stanno nelle colonne 255-336 e 623-707).
  Scritti `WINDOW_RECT=99x129+430+310` (il riquadro allargato di 4 per lato), `PILOT_MIN=4430` (8871 / 2, alla decina
  sotto), `TORSO_MAX=8`; `TORSO_RECT` = `99x439+430+0`, calcolato dallo script: 0 pixel diversi (nello scatto intero
  4540, tutti nelle braccia: il riquadro le esclude).
- `M4P1_SOLO_CONTROLLI=1` sulla stessa cartella -> `OK 1.21.1-neoforge ... (esecuzione saltata, solo i controlli)`.
- **I controlli possono fallire** (copie della cartella, solo i controlli): con `finestra-invisibile` al posto di
  `finestra` (la finestra chiusa, o un pilota nascosto senza torso) `KO finestra: finestra pixel=0` e `FAIL`; con la
  coppia della finestra al posto di quella del torso (un pilota visibile con il torso) `KO torso: torso pixel=8871` e
  `FAIL`, uscita 1 tutte e due.
- `EXO_ACCEPT_EULA=true bash tools/client/m4p1_shots.sh 1.20.1-forge <cartella>` (196 s, di cui 189 di
  `client_shot.sh` con la compilazione) -> `OK 1.20.1-forge`: `finestra pixel=8765` nello stesso riquadro
  `91x121+434+314`, `torso pixel=0` (nello scatto intero 5985, le braccia), `log-check.txt` vuoto.
- Dopo gli ultimi ritocchi dello script (solo commenti e la parola "braccia comprese" nella riga del torso),
  `M4P1_SOLO_CONTROLLI=1` sulle due cartelle -> `OK` tutte e due.
- I tre controlli di prima tengono, con i conti spostati dalla forma intera (stessi riquadri e rapporti):

  | | 1.21.1-neoforge prima (cancello) | 1.21.1-neoforge ora | 1.20.1-forge prima | 1.20.1-forge ora |
  |---|---|---|---|---|
  | `sagoma` | 26430 px, `154x226+403+120`, 1,60 | 25846 px, stesso riquadro, 1,60 | 26426 | 25842, stesso riquadro, 1,60 |
  | `indossato` | 20321 magenta, `274x303+343+220`, 1,31 | 22382, `295x303+331+220`, 1,31, righe 220 e 522 | 20361 | 21932, `285x303+338+220`, 1,31 |
  | `cella` | 600 e 600 | 600 e 600, `50x12+455+229` | 600 e 600 | 600 e 600 |

  Il magenta da dietro cresce perche' sotto il gomito il telaio del braccio e' stretto (z fino a 1,5) e il dietro dei
  pezzi (z 2 e 1,95) ora si vede; la sagoma piazzata cala perche' la mano e l'avambraccio sono piu' sottili.
- **Guardati**: `finestra` (il busto, la testa e un poco delle braccia del pilota nella finestra del telaio nudo),
  `finestra-invisibile` (la finestra vuota, l'abitacolo grigio), `torso` (il torso Rottame chiuso, l'elmo, nessun
  pezzo del pilota fuori), `piazzato-pesante` (di fronte, intero; le mani con le dita e l'avambraccio dei pezzi),
  `indossato-pesante` (da dietro, magenta); nessuna striscia nuova (vedi "Facce complanari").
- `EXO_ACCEPT_EULA=true bash tools/client/m3a_shots.sh 1.21.1-neoforge <cartella>` -> otto su otto `OK` (01-nudo,
  02-05 rottame s0-s3, 06-colori, 07-mani, 08-sdraiato), 546 s.
- `bash tools/client/client_shot.sh --selftest` -> `OK passi` (anche prima del client, Step 4).

## Comandi di fine task

Da uno script (`task-5-prove/fine/fine.sh`), uno dopo l'altro (una sola esecuzione di Gradle alla volta), dalle
07:10:12 alle 07:14:10 UTC, dopo l'ultimo cambio di tutti i file del primo commit. I ritocchi di `m4p1_shots.sh`
fatti dopo le esecuzioni del client (commenti e una parola della riga del torso) sono di prima di questi comandi, e i
controlli dello script li ho rifatti con `M4P1_SOLO_CONTROLLI=1` sulle due cartelle. Il secondo commit cambia solo
testi (commenti di `m4p1_shots.sh`, `tools/client/README.md`, `docs/compat.md`), nessun file che si compila o che va
nei jar: build e test in mondo non li ho rifatti; dopo, `bash -n tools/client/m4p1_shots.sh`, `M4P1_SOLO_CONTROLLI=1`
sulle due cartelle (`OK` tutte e due, `task-5-prove/client/*/solo-controlli-finale.txt`), `bash
tools/check_sources.sh` -> `OK sources`, `bash tools/client/client_shot.sh --selftest` -> `OK passi`, `git diff
--check` pulito.

- `./gradlew --console=plain :1.20.1-forge:build :1.20.1-fabric:build :1.21.1-fabric:build :1.21.1-neoforge:build
  :1.20.1-forge:collectJar :1.20.1-fabric:collectJar :1.21.1-fabric:collectJar :1.21.1-neoforge:collectJar` ->
  `BUILD SUCCESSFUL in 36s` (52 task, 38 eseguiti); nessun avviso del compilatore nel log.
- Il conto dei JUnit (il comando del brief), nessun fallimento ne' errore nei rapporti XML:

  ```
  1.20.1-forge 466
  1.20.1-fabric 466
  1.21.1-fabric 466
  1.21.1-neoforge 466
  ```

- `bash tools/check_sources.sh` -> `OK sources`; `bash tools/check_jars.sh` -> `OK jars`; `bash tools/check_data.sh`
  -> `OK data`; `bash tools/check_art.sh` -> `OK art`; `bash tools/client/arm_measure.sh --selftest` ->
  `OK arm_measure`; `bash tools/client/client_shot.sh --selftest` -> `OK passi`.
- `bash tools/run_gametests.sh` (uscita 0):

  ```
  OK 1.20.1-forge: 295 test obbligatori passati, nessun avviso fuori elenco
  OK 1.20.1-fabric: 295 test obbligatori passati, nessun avviso fuori elenco
  OK 1.21.1-fabric: 295 test obbligatori passati, nessun avviso fuori elenco
  OK 1.21.1-neoforge: 295 test obbligatori passati, nessun avviso fuori elenco
  ```

- Commit `fda5f15` con i file per nome, come nel brief (le due PNG nell'elenco non cambiano: `git add` non le
  tocca), corpo come i commit di prima e le righe di attribuzione dell'ambiente in fondo; firmato (`gpgsig` nel
  commit). Poi `e1c7a9e` (tre file di testo, per nome), firmato. `git status` pulito; nulla in `graphify-out/` o in
  `.superpowers/` e' entrato.

## File cambiati

- `tools/art/heavy_placeholder.py`, `tools/art/README.md`
- `src/main/resources/assets/redstone_exoframes/geo/exoframe_heavy.geo.json` (rigenerato; le due PNG uguali)
- `src/main/java/com/toxineren/exoframes/client/PilotPose.java`
- `src/test/java/com/toxineren/exoframes/art/HeavyPlaceholderGeometryTest.java`,
  `src/test/java/com/toxineren/exoframes/client/PilotPoseTest.java`
- `tools/client/m4p1_shots.sh`, `tools/client/README.md`, `docs/compat.md`

Il grafo in `graphify-out/` e' indietro rispetto al codice (le funzioni nuove del generatore e del test, lo switch di
`hiddenParts`): non l'ho aggiornato, come vuole l'incarico.

## Autorevisione

- Completezza: i quattro test del piano, i due Minor del 1b (riempimento esatto; niente stato statico che cambia), la
  regola del rientro sulla forma intera con l'eccezione nominata e provata, la regola del pilota per corporatura con
  quella di oggi invariata (i test di oggi di `PilotPoseTest` passano senza modifiche), il passo del pilota con i due
  controlli, le misure, le prove negative, i documenti del brief. 466 e 295 sulle quattro varianti.
- DEC-23: `hiddenParts` legge la corporatura solo da `view.build()`; la vista viene da `SuitLayer.suitView`, che la
  prende dal segnaposto del torso.
- Stile: commenti e Javadoc in italiano con apostrofi ASCII, messaggi delle asserzioni in inglese, citazioni del
  design e mai del piano; nessun nome di fornitori o di terzi (cercato nelle righe aggiunte); `git diff --check`
  pulito; righe entro 120 colonne (la riga 4 di `m4p1_shots.sh`, di 121, e' di prima).
- Il test cresce (da 433 a 745 righe): tabelle della forma (abitacolo, finestra, mano, avambraccio) che servono ai
  test nuovi e al predicato del riempimento; non ho spezzato la classe.
- Al passo del piano ho aggiunto le due F1 (vedi sopra): senza, chat e avvisi sarebbero nelle colonne della finestra.
- Rilettura finale, corretta nel secondo commit: (1) `docs/compat.md` diceva che `m4p1_shots.sh` prova anche "con
  l'elmo e le braccia montati", ma la sequenza veste solo `heavy bare` e `heavy scrap`, due casi in cui la regola del
  pesante e quella di oggi nascondono le stesse parti: ora dice che le due regole le prova `PilotPoseTest`; (2) il
  "rifiuta" del controllo `torso` (testa dello script e riga del README): con tutti i pezzi la regola nasconde tutto
  il pilota, quindi il controllo rifiuta una parte del pilota, o il secondo strato della skin, che resta disegnata e
  si vede (fuori dal torso o dalla testa della tuta, o da una finestra che il torso non chiude); la finestra chiusa da
  sola la prova `HeavyPlaceholderGeometryTest`; (3) accanto a `SIL_RECT` e `WORN_RECT`, e nelle righe di `sagoma` e
  `indossato` del README, i conti misurati con il segnaposto intero sulle due varianti (riquadri e soglie invariati).

## Problemi e dubbi (per chi coordina)

1. **Facce complanari che restano** (dettaglio in "Facce complanari"): le pareti dell'abitacolo fra frameBody, p1 e
   p2 (mai visibili: con il torso l'abitacolo e' chiuso; rientrare solo p2 non basterebbe, come nel tunnel); il
   gradino del gomito fra telaio del braccio e p1 (3,88 px² per braccio, visibile da sotto, senza torso); fra braccio
   e gamba a riposo, a z 2, p2 sotto il polso (0,63: il rientro vi lascerebbe scatole di 0,2 px) e p1 (0,38); la
   quarta colonna di dita contro il fianco del telaio della gamba (3,06, solo nel file: nel gioco le gambe sono
   spostate di 0,1 px), con la mano che a riposo entra in parte nell'ingombro della gamba; la cima del telaio della
   gamba contro p1 (1,31, coppia di prima scoperta dall'avambraccio stretto). Sparita la coppia di 0,75 px² a x ±9,5.
   Design §4.5 ("quattro piani", "0,75 px² per braccio a x ±9,5") e la checklist PC vanno aggiornati da chi coordina.
2. **Gli scatti di riferimento** `docs/test-in-gioco/m4p1-screenshot/*-piazzato-pesante.png` e
   `*-indossato-pesante.png` mostrano il segnaposto del cancello: con la forma intera sono vecchi (non li ho toccati;
   la sequenza li rifa' a fine parte). I conti accanto ai riquadri dello script e nel README li ho completati con i
   valori della forma intera sulle due varianti provate; quelli delle due Fabric mancano.
3. **`m4p1_shots.sh` provato su due varianti** (1.21.1-neoforge e 1.20.1-forge, come vuole il piano); le due Fabric
   non ancora con il passo del pilota.
4. **Il gradino al polso**: il rientro dell'avambraccio comincia al polso e lascia una cornice di 0,05 px sopra la zona
   della mano di p2; da dietro e dall'alto (`indossato-pesante`) si vede come una riga chiara sottile. Non e' uno
   sfarfallio.
5. **La sequenza non distingue la regola del pesante da quella di oggi**: con il telaio nudo e con tutti i pezzi
   nascondono le stesse parti, e `debug wear heavy` veste solo `bare` o `scrap`. Lo fa solo `PilotPoseTest`; nel
   client vero il caso che le distingue (l'elmo o le braccia senza torso: con la regola di oggi un pilota senza testa
   dalla finestra, design exoframe pesante §10.3) resta alla checklist PC.
6. **Testi vecchi fuori dai miei file**: la checklist `docs/test-in-gioco/m4p1-pesante-dentro-e-fuori.md` alle righe
   27 ("Il pilota segue ancora la regola del telaio di oggi...") e 30 ("Il segnaposto non ha ancora la mano,
   l'abitacolo e la finestra"), e design §4.5 (vedi il punto 1). Non li ho toccati.

## Correzione 1 (Important 1 della revisione)

**Il rilievo.** Sotto il polso la faccia dietro (z 2) di p2 del braccio non rientrava e stava sullo stesso piano del
dietro del telaio della gamba (x -6,25..-5,75, y 12,75..14: 0,625 px² per braccio); nel client vero, il pesante
piazzato visto da dietro (`cella-giorno`, `cella-buio`) su 1.21.1-neoforge mostrava alla mano destra il pettine di due
facce che si contendono la profondita'. Chi coordina: rientrare anche li', tranne le scatole che il rientro
lascerebbe sotto `MIN_THICKNESS`, e nominare cio' che resta nel test.

**Che cosa ho cambiato** (`97e0eab`, piu' `ae96826` che riporta a capo tre Javadoc nuovi entro 120 colonne):

- `tools/art/heavy_placeholder.py`: `inset_back(box)`, applicata dopo i vuoti alle scatole di `COPLANAR_FOREARM`:
  la scatola che finisce sul dietro dello spazio dei pezzi (z 2) rientra a z 1,95 se resta spessa almeno
  `MIN_THICKNESS`, con lo stesso confronto della guardia di `boxes()`; altrimenti resta com'e'. Una regola sola per
  tutto il dietro sotto il gomito: in `arm()` la zona dal polso al gomito non toglie piu' 0,05 in z (lo fa
  `inset_back`), e tiene il rientro del fianco interno e del gradino del gomito. Il fianco interno sotto il polso
  (x -5,75) resta: nessuna faccia sul suo piano (lo dicono anche gli script). Commento di `COPLANAR_FOREARM` e
  docstring di `arm()` riscritti. Risultato, `pieceRightArm_s*_p2` (e lo specchio): delle otto scatole che finivano a
  z 2 sei finiscono a 1,95; restano a z 2 solo `[-8.5,13.75,1.75]->[-6.5,14,2]` e `[-6.5,13.75,1.75]->[-6,14,2]`,
  la lastra dietro il polso spessa 0,25 px (rientrando sarebbe 0,2). La scatola dal polso al gomito e' la stessa di
  prima. 86 ossa e 303 cubi come prima; nel JSON cambiano solo le `size` di 48 cubi (6 per 8 ossa); le PNG uguali.
- `HeavyPlaceholderGeometryTest`: l'eccezione dell'avambraccio nomina anche il dietro: `COPLANAR_HAND_SPACE` (p2 sotto
  il polso: x fino a -5,75, z fino a 1,95) e `BEHIND_THE_WRIST` (`{-8.5, 13.75, 1.75, -6, 14, 2}`, definita dalla
  geometria: fra la faccia dietro del polso e il dietro dello spazio dei pezzi, con il Javadoc di che cosa resta
  complanare: 0,0625 px² per braccio contro il telaio della gamba); `inPieceForearm` per p2 vuole
  `COPLANAR_FOREARM_SPACE`, `COPLANAR_HAND_SPACE` o `BEHIND_THE_WRIST`; le due scatole nuove entrano nei confini della
  griglia del riempimento. Nessun `@Test` nuovo (466).
- `tools/art/README.md`: la frase dei rientri dice il dietro sotto il gomito, tranne la lastra dietro il polso.
- `tools/client/m4p1_shots.sh` e `tools/client/README.md`: accanto a `WORN_RECT`, `WINDOW_RECT` e `TORSO_MAX`, e nelle
  righe di `indossato`, `finestra` e `torso`, i conti delle esecuzioni nuove (variano con le braccia); riquadri e
  soglie invariati.

**TDD e controlli** (log in `task-5-prove/correzione-1/`):

- RED, prima del generatore: `./gradlew --console=plain :1.21.1-neoforge:test --tests
  'com.toxineren.exoframes.art.HeavyPlaceholderGeometryTest'` -> `9 tests completed, 1 failed`, `BUILD FAILED`:
  solo `everyBoneFillsItsEnvelopeExceptTheVoids`, `pieceRightArm_s0_p2 at [-8.975, 13.0, 1.975]: cubes covering the
  point, where the placeholder wants none ==> expected: <0> but was: <1>` (p2 arriva ancora a z 2 sotto il polso).
- GREEN: `python3 -I tools/art/heavy_placeholder.py` -> `86 ossa, 303 cubi`; lo stesso comando di test ->
  `BUILD SUCCESSFUL`, `tests=9 failures=0 errors=0` (rifatto dopo `ae96826`: uguale);
  `./gradlew --console=plain :1.21.1-neoforge:build` -> `BUILD SUCCESSFUL in 7s`, 466 JUnit, nessun fallimento, e
  di nuovo all'HEAD `ae96826` -> `BUILD SUCCESSFUL in 1s`, 466, nessun fallimento (le classi dei test sono le stesse:
  `ae96826` cambia solo commenti, e il task dei test esce dalla cache con i risultati di quelle classi);
  `bash tools/check_art.sh` -> `OK art`; `bash tools/check_sources.sh` -> `OK sources`;
  `bash tools/client/client_shot.sh --selftest` -> `OK passi`; `git diff --check` pulito.
- Le facce complanari, rifatte con i tre script sulla forma nuova (`task-5-prove/coplanari/*-correzione-1.txt`,
  accanto ai `*-dopo.txt`): con `diff`, in tutti e tre cambia una riga per lato e nient'altro, la coppia di p2 contro
  il telaio della gamba a z 2: da 0,625 a 0,0625 px² (stampata `0.062`), sovrapposta, esposta e visibile. Nessuna
  coppia nuova.
- Client vero, in cartelle nuove (`<scratchpad>/m4p1-fix1/<variante>`):
  - `EXO_ACCEPT_EULA=true bash tools/client/m4p1_shots.sh 1.21.1-neoforge <cartella>` -> `OK 1.21.1-neoforge`
    (179 s, `client_shot.sh` 174 s, `log-check.txt` vuoto): `sagoma` 25846 px in `154x226+403+120` (uguale a prima),
    `indossato` 22051 magenta in `289x303+335+220`, righe 220 e 522, rapporto 1,31; `cella` 600 e 600;
    `finestra` 8780 px in `92x121+434+314`; `torso` 0 (nello scatto intero 4756).
  - lo stesso su 1.20.1-forge -> `OK 1.20.1-forge` (189 s, `client_shot.sh` 183 s, `log-check.txt` vuoto):
    `sagoma` 25842 (uguale), `indossato` 22296 in `294x303+332+220`, `cella` 600 e 600, `finestra` 8881 in
    `92x121+434+314`, `torso` 0 (nello scatto intero 8574).
  - dopo gli ultimi ritocchi dei commenti, `M4P1_SOLO_CONTROLLI=1` sulle due cartelle -> `OK` tutte e due.
  - Il pilota cambia di qualche decina di pixel e di una colonna fra un'esecuzione e l'altra (le sue braccia
    oscillano), dentro `WINDOW_RECT` e sopra `PILOT_MIN` con largo margine: soglie e riquadri restano.

**Le mani da dietro, prima e dopo** (il ritaglio della revisione, `-crop 30x36+548+292`, e il suo specchio a sinistra,
`30x36+382+292`, ingranditi 16 volte; in `task-5-prove/client/ritagli/`: `prima-*`, `dopo-*` e `confronto-*`, prima a
sinistra e dopo a destra; gli scatti interi in `task-5-prove/client/prima/` e `dopo-correzione-1/`). I pixel, letti
in tutti gli otto casi (due varianti, `cella-giorno` e `cella-buio`, due mani), sono in
`task-5-prove/client/pixel-mani.txt`: colonne 560-569 a destra e lo specchio 390-399 a sinistra, righe 294-321,
prima | dopo. Il grigio scuro di p2 e' `26292C` (`26282B` su 1.20.1-forge), il grigio del telaio della gamba `505050`;
al buio `040404` e `080808`.

- **Prima**: solo la mano destra su 1.21.1-neoforge ha il pettine del rilievo (righe 305-319: le colonne 567-569
  sempre scure, le 563-566 scure solo sulle righe 307, 312 e 316-318), giorno e buio. Le altre tre mani (la sinistra
  su 1.21.1-neoforge, le due su 1.20.1-forge) non hanno pettine, ma p2 vi sta davanti alla gamba su tutta la
  sovrapposizione, a ogni riga (da 6 a 7 colonne scure per riga: 563/564-569 a destra, 390-395/396 a sinistra): la
  profondita' decide uguale su ogni riga, ma per la faccia sbagliata.
- **Dopo**, in tutti gli otto casi, uguale sulle due varianti e speculare sulle due mani: nelle righe 305-317 e'
  scura solo la colonna di p2 fuori dalla gamba (569 a destra, 390 a sinistra), e il resto e' il grigio della gamba,
  che sta 0,05 px piu' vicino. Il bordo scuro di p2 si sposta di 5-6 colonne sulle tre mani dove p2 vinceva su
  tutta la sovrapposizione, e di 2 colonne (567 -> 569) sulla mano col pettine, dove il pettine sparisce.
- **La lastra che resta** (0,0625 px², x -6,25..-6, y 13,75..14), in questi scatti: le righe 302-304, colonne
  566-568 a destra e 391-393 a sinistra, dove p2 e' disegnato (scuro) a ogni riga, uguale sulle due varianti, senza
  pettine di giorno (al buio quelle tre righe sono scure anche per altre facce, e non distinguono). E' una coppia
  ancora complanare: un'altra telecamera puo' mostrarla diversa.
- `indossato-pesante` (da dietro e dall'alto), il polso: la riga chiara sottile del problema 4 si accorcia a un tratto
  solo per braccio (`B100B1`, a sinistra riga 411, colonne 354-358), la cima della lastra dietro il polso che sporge
  ancora di 0,05 px (`confronto-1.21.1-neoforge-indossato-polso-*.png`); prima erano due tratti per braccio. Dopo,
  tre righe sotto l'inizio del tratto di sinistra, in (354, 414), c'e' un pixel magenta scuro (`320032`) che prima
  non c'era. E' un pixel solo, al bordo della lastra che sporge; non so dire con certezza che cosa sia (un fianco
  della lastra, o una fessura fra le facce da cui si vede una faccia dietro). Il confronto non e' a pari posa: le
  braccia si muovono fra le due esecuzioni (il tratto era alle righe 413-414 e ora alla 411).

**Correggo il rapporto.** "Nessuna striscia nuova" non valeva: per l'avambraccio avevo guardato `piazzato-pesante` e
`torso` (di fronte) e `indossato-pesante` (da dietro, in movimento), non le mani da dietro a riposo; li' c'era il
pettine trovato dalla revisione. Ora ho letto pixel per pixel `cella-giorno` e `cella-buio` sulle due mani e sulle
due varianti, prima e dopo (`pixel-mani.txt`), e il polso di sinistra in `indossato-pesante`; il polso di destra
l'ho solo guardato ingrandito. Anche "righe entro 120 colonne" non valeva
per il test: ne restano due di `fda5f15` (righe 175 e 566, 122 e 121 caratteri, il Minor 3 della revisione); le
quattro lunghe scritte in questa correzione le ho riportate entro 120 (`ae96826`).

**Le coppie complanari che restano** (aree visibili con `visible.py`, per braccio o per lato; nessuna e' una faccia di
p2 che il rientro possa togliere senza scendere sotto `MIN_THICKNESS`):

| Piano | Ossa | Area |
|---|---|---|
| z 2 | la lastra di p2 dietro il polso / il dietro del telaio della gamba | 0,0625 (l'eccezione nominata nel test) |
| y 17,75, il gradino del gomito | telaio del braccio / p1 | 3,875 (0,891 con tutti i pezzi) |
| z 2 | p1 del braccio / telaio della gamba | 0,375 |
| x ±6,25 | quarta colonna di dita / fianco del telaio della gamba | 3,062 (nel file; nel gioco le gambe sono spostate di 0,1 px) |
| y 15 | cima del telaio della gamba / cima di p1 della gamba | 1,312 |
| pareti del tunnel della cella | frameBody / p1 / p2 del torso | da 1,875 a 5,950 per coppia (come prima) |
| pareti dell'abitacolo | frameBody / p1 / p2 del torso | 0 visibili (`exposed.py` da 12,9 a 39,9: la cavita' e' chiusa dal torso) |

**Non toccati in questo giro**, come deciso da chi coordina: i tre Minor della revisione (il controllo `torso` che
fallisce solo con due guasti insieme; la griglia del riempimento senza i piani rientrati di `COPLANAR_FACES`, che
ferma l'asserzione dei sei lati; le due righe lunghe di `fda5f15`), design §4.5 e la checklist.
