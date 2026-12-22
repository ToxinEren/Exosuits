# Task 1d: rapporto dell'implementatore

Stato: **DONE_WITH_CONCERNS**. Il cancello di design §6.1 passa sulle quattro varianti dopo le decisioni D1-D5 di chi
coordina: `OK` di `m4p1_shots.sh` su 1.21.1-neoforge, 1.20.1-fabric, 1.20.1-forge e 1.21.1-fabric; la configurazione
dei mixin solo di Fabric applicata nel client di 1.20.1-fabric; `m3a_shots.sh` e `m4d_shots.sh` come prima sulle
quattro; 458 JUnit e 286 test in mondo per variante, controlli OK. Le preoccupazioni, in fondo: facce complanari che
la decisione D4 non nomina (pareti del tunnel della cella, zona `n` del braccio), non viste a strisce.

## Punto di partenza

- Ramo `m4p1-pesante`, BASE `6f3bb47fcc108b21cc889d767e45d326e69f38da`. Commit sopra la BASE: `c1e0731` (mio, la
  prima consegna, il blocco), `a3167ea` (di chi coordina: design §4.5, l'eccezione delle facce complanari), `defcdd6`
  (mio, D4), `381e2ff` (mio, gli strumenti e i documenti).
- Attesi: 458 JUnit e 286 test in mondo per variante, come dopo il Task 1c.
- Non ho lanciato `graphify update .` e non ho toccato `graphify-out/`. Il grafo e' indietro per cio' che i commit
  cambiano fuori dagli script e dai documenti: `tools/art/heavy_placeholder.py` (la funzione `inset`, le tabelle
  `COPLANAR_FACES` e `COPLANAR_INSET`) e `HeavyPlaceholderGeometryTest` (le costanti `COPLANAR_FACES` e
  `COPLANAR_INSET`, il metodo privato `coplanarFaces`).
- Nel contenitore mancavano `xdotool` e `glxinfo`: installati con `apt-get install -y xdotool mesa-utils
  libgl1-mesa-dri`.

## Commit

- `c1e0731` client: il cancello del pesante NON passato su 1.21.1-neoforge: in attesa di una decisione (prima consegna:
  `EXO_SHOT_PLAIN_VIEW`, le dieci sequenze, `m4p1_shots.sh` della forma del piano). Non toccato.
- `defcdd6` art: il segnaposto del pesante senza facce complanari fra ossa disegnate insieme (D4).
- `381e2ff` tools: m4p1_shots.sh e il cancello del pesante nel client vero sulle quattro varianti (D1-D3, i valori
  misurati, lo Step 4).

Tutti firmati dall'ambiente (intestazione `gpgsig`), file aggiunti per nome. Non pushati.

## Che cosa ho fatto

- **Step 1** (`c1e0731`): `EXO_SHOT_PLAIN_VIEW` in `tools/client/client_shot.sh` (`true` o `false`, predefinito `false`;
  un altro valore -> `ERRORE: EXO_SHOT_PLAIN_VIEW: si scrive true oppure false, non '<valore>'` e uscita 2, prima di
  creare cartelle o avviare qualunque cosa); con `true` in fondo a `options.txt` `entityShadows:false`,
  `bobView:false`, `fovEffectScale:0.0`; commento di testa, elenco delle variabili con il perche', uscite 2, commento
  accanto al codice, con design exoframe pesante §10.1. Nelle dieci sequenze di oggi `# Le opzioni di prima: un
  EXO_SHOT_PLAIN_VIEW ereditato cambierebbe gli scatti.` e `unset EXO_SHOT_PLAIN_VIEW`, dopo l'ultimo `unset`, e in
  `m3c_rules_shots.sh` subito prima della chiamata a `client_shot.sh`; nessun'altra riga.
- **D4** (`defcdd6`): in `tools/art/heavy_placeholder.py` le facce di `p2` sullo stesso piano di un altro osso disegnato
  insieme rientrano di 0,05 px, in ogni stato del pezzo: il davanti del torso (z -5, con p1), il dietro del torso
  (z 4,75, con frameBody), il fianco esterno del braccio (x -9,5 a destra, +9,5 a sinistra per specchio, con il telaio
  del braccio), la suola della gamba (y 0, con il telaio della gamba): tabella `COPLANAR_FACES`, `COPLANAR_INSET` =
  0,05, funzione `inset` applicata all'ingombro prima di togliere il tunnel della cella (che resta quello di design
  §4.5). La geometria rigenerata con `python3 -I tools/art/heavy_placeholder.py` (68 righe cambiate, per esempio il
  torso p2 da `origin [-6.75, 15, -5]`, `size [5, 10.311, 9.75]` a `[-6.75, 15, -4.95]`, `[5, 10.311, 9.65]`); atlante
  e maschera uguali byte per byte. In `HeavyPlaceholderGeometryTest` l'eccezione con nome (`COPLANAR_FACES`,
  `COPLANAR_INSET`, il lato sinistro con x min e x max scambiati) dentro `everyBoneStaysInsideItsEnvelopeAndTouchesIt`:
  per quelle facce vuole il rientro di esattamente 0,05 px, per le altre il contatto di prima. Commenti e Javadoc con
  design exoframe pesante §4.5. I test della classe restano 6.
- **Step 2 e D1-D3**: `tools/client/m4p1_shots.sh`, nella forma di `m3d_shots.sh` e `m4a_shots.sh`. L'esecuzione A con
  i passi del piano, e in piu' le decisioni: i due scatti indossati con l'inclinazione 36 (D2); i due scatti della cella
  con l'interfaccia visibile (F1 prima del `tp`), l'inclinazione -15 e `@attendi 8` prima di `cella-giorno` (D1); il
  passo finale senza F1. Controlli: `sagoma` (righe in fondo entro `SIL_BOTTOM_TOL` 4, D3; rapporto 1,54-1,68; lati
  entro 2 da `SIL_RECT`), `indossato` (rapporto 1,26-1,45 e riga in fondo al piu' 537, D2; cima e fondo entro 2 da
  `WORN_RECT`), `cella` (luci al buio almeno `CELL_MIN`, lontane da quelle di giorno al piu' un ventesimo, riquadro
  dentro `CELL_RECT`), `mosso` (0 righe `moved wrongly` in `server.log`). I riquadri e `CELL_MIN` misurati su
  1.21.1-neoforge, con il valore accanto; nel commento di testa posti, passi, controlli con l'immagine sbagliata che
  ciascuno rifiuta, perche' la cella ha l'interfaccia visibile, che cosa non prova, quanto dura, uscite.
  `M4P1_SOLO_CONTROLLI=1`; variante sconosciuta -> 2 prima di tutto; `EXO_SHOT_SERVER_CONFIG` ed
  `EXO_SHOT_CLIENT_PREFS` tolte, `EXO_SHOT_MAIN_HAND=right` ed `EXO_SHOT_PLAIN_VIEW=true` passate all'esecuzione
  (`EXO_SHOT_SPAWN_ANIMALS` ed `EXO_SHOT_AIM_LOG` non esistono ancora: le aggiunge il Task 8). Le righe in cima e in
  fondo stampate sono indici di riga (fondo = Y + A - 1). Un riquadro vuoto da' KO "da misurare" con il riquadro
  misurato e lo stato del resto del controllo.
- **Step 4**: `tools/client/README.md`: la riga d'uso; il paragrafo di `m4p1_shots.sh` con la tabella dei controlli e
  i valori misurati sulle quattro varianti, le uscite, che cosa guardare e che cosa non prova; la riga di
  `EXO_SHOT_PLAIN_VIEW` nella tabella delle variabili, con le dieci sequenze che la tolgono; `m4p1_shots.sh` aggiunto
  dove le righe di `EXO_SHOT_SERVER_CONFIG`, `EXO_SHOT_CLIENT_PREFS` ed `EXO_SHOT_MAIN_HAND` elencano chi le toglie o
  le imposta, nel paragrafo di `measure_lib.sh` (chi lo carica), in "Errori" (`EXO_SHOT_PLAIN_VIEW` che non e' `true`
  ne' `false`) e in "Quanto dura". `tools/README.md`: `m4p1_shots.sh` fra le sequenze, `heavy_placeholder.py`
  nell'introduzione e nella riga di `check_art.sh`, il controllo (e3) nella riga di `check_jars.sh`.

## Prove

### TDD

- **Step 1, RED**: `EXO_SHOT_PLAIN_VIEW=forse EXO_ACCEPT_EULA=true timeout -s INT 12 bash tools/client/client_shot.sh
  1.21.1-neoforge <scratchpad>/red/pv "@attendi 1"` prima della modifica: `[0s] schermo :0 960x540, llvmpipe ...`,
  `[0s] avvio del server 1.21.1-neoforge sulla porta 25601`, `interrotto (Ctrl-C), chiusura in corso`. Atteso: la
  variabile non esisteva, lo script la ignorava, creava la cartella e avviava Xvfb e il server.
- **Step 1, GREEN**: `bash tools/client/client_shot.sh --selftest` -> `OK passi`;
  `EXO_SHOT_PLAIN_VIEW=forse EXO_ACCEPT_EULA=true bash tools/client/client_shot.sh 1.21.1-neoforge <scratchpad>/pv
  "@attendi 1"; echo $?` -> `ERRORE: EXO_SHOT_PLAIN_VIEW: si scrive true oppure false, non 'forse'` e `2`, nessuna
  cartella, nessun processo. Con `true` le tre righe in fondo a `versions/<variante>/run-shot-client/options.txt`
  (controllato). Per le dieci sequenze la riga `unset` toglie un valore ereditato in tutte e dieci; `bash -n` pulito.
- **Step 2, RED**: `M4P1_SOLO_CONTROLLI=1 bash tools/client/m4p1_shots.sh 1.21.1-neoforge <cartella vuota>` e `bash
  tools/client/m4p1_shots.sh 1.21.1-nonsense <cartella>` -> `No such file or directory`, uscita 127 (lo script non
  c'era).
- **Step 2, GREEN** (rifatto alla fine): `bash tools/client/client_shot.sh --selftest` -> `OK passi`; il primo ->
  `FAIL 1.21.1-neoforge: mancano gli scatti: vuoto piazzato-pesante piazzato-oggi indossato-pesante indossato-oggi
  cella-giorno cella-buio`, uscita 1; il secondo -> `ERRORE: variante sconosciuta '1.21.1-nonsense' (...)`, uscita 2,
  cartella non creata (anche con `M4P1_SOLO_CONTROLLI=1`); senza argomenti -> la riga d'uso, uscita 2.
- **D4, RED**: prima la regola nuova del test, poi il generatore. `./gradlew --console=plain :1.21.1-neoforge:test
  --tests 'com.toxineren.exoframes.art.HeavyPlaceholderGeometryTest'` ->

      HeavyPlaceholderGeometryTest > everyBoneStaysInsideItsEnvelopeAndTouchesIt() FAILED
          org.opentest4j.AssertionFailedError: pieceTorso_s0_p2 does not inset its z min face by 0.05 px, where it
          would be coplanar with another bone ==> expected: <-4.95> but was: <-5.0>
      6 tests completed, 1 failed

  Atteso: la geometria committata aveva ancora la faccia sul piano di p1 (e la prova dice che senza la correzione il
  test fallisce).
- **D4, GREEN**: dopo il generatore e la rigenerazione, lo stesso comando con anche `GlowMaskTest`: `BUILD
  SUCCESSFUL`, `HeavyPlaceholderGeometryTest tests=6 failures=0 errors=0`, `GlowMaskTest tests=4 failures=0
  errors=0`, e lo stesso sulle altre tre varianti; `bash tools/check_art.sh` -> `OK art`.
- **D4, le facce rimaste** (`task-1d-prove/dopo-D4/coplanar.py` ed `exposed.py`, sulle scatole del generatore: le
  coppie di facce con la stessa normale sullo stesso piano, fra le ossa disegnate insieme, e la parte esposta, cioe'
  non dentro un'altra scatola): prima della correzione esposti 81 px² sul davanti del torso, 103 sul dietro, 32,6 per
  fianco del braccio e 22 per suola; dopo, 0 su quei quattro piani. Restano esposte, a riposo, le pareti del tunnel
  della cella fra frameBody, p1 e p2 (pareti x +-1,75: da 1,8 a 2,7 px² per coppia; pavimento y 17,5 e soffitto y 19:
  da 4,0 a 6,1 px² per coppia, dentro l'incavo profondo 1,75 px dietro la cella) e, a x +-9,5, la zona `n` del
  braccio contro il telaio del braccio (0,75 px² per braccio). Le altre coppie che lo script trova sono dentro altre
  scatole.

### Il cancello, Step 3 dopo le decisioni

`bash tools/check_jars.sh` -> `OK jars`. Poi `EXO_ACCEPT_EULA=true bash tools/client/m4p1_shots.sh <variante>
<scratchpad>/m4p1b/<variante>`, una variante alla volta:

| Variante | Uscita | Tempo | sagoma | indossato | cella | mosso |
|---|---|---|---|---|---|---|
| 1.21.1-neoforge | prima KO "da misurare" (riquadri vuoti), poi `M4P1_SOLO_CONTROLLI=1` -> `OK` | 161 s | 26430 px, `154x226+403+120`; 226 / 141 = 1,60; fondi 345 e 344 | 20321 px, `274x303+343+220`; 303 / 231 = 1,31; righe 220 e 522 | 600 al buio, 600 di giorno, `50x12+455+229` | 0 |
| 1.20.1-fabric | `OK` | 159 s | 26426 px, stesso riquadro; 1,60; 345 e 344 | 20361 px, stesso riquadro; 1,31; 220 e 522 | 600, 601 di giorno (un pixel del bordo della mano, (672, 386), rgb 61,17,10) | 0 |
| 1.20.1-forge | `OK` | 166 s | 26426 px, stesso riquadro; 1,60; 345 e 344 | 20361 px, stesso riquadro; 1,31; 220 e 522 | 600 e 600, stesso riquadro | 0 |
| 1.21.1-fabric | `OK` | 153 s | 26430 px, stesso riquadro; 1,60; 345 e 344 | 20238 px, stesso riquadro; 1,31; 220 e 522 | 600 e 600, stesso riquadro | 0 |

Ogni `execute` riuscito, `log-check.txt` vuoto, client e server fermati in ordine. Scritti in testa allo script:
`SIL_RECT=154x226+403+120`, `WORN_RECT=274x303+343+220`, `CELL_RECT=66x28+447+221` (il riquadro misurato
`50x12+455+229` allargato di 8 per lato), `CELL_MIN=300` (600 / 2), con i valori accanto. Le uscite e gli scatti
delle quattro varianti in `task-1d-prove/cancello/`; i sette scatti guardati su ciascuna (`neo-*.png`,
`sheet-*.png`): il pesante grigio e intero, il telaio di oggi piu' basso sugli stessi piedi, le due tute dipinte da
dietro con i piedi dentro lo scatto e senza strisce, la cella rossa sopra il mirino, accesa al buio.

- **La configurazione dei mixin di Fabric su 1.20.1-fabric**: l'esecuzione di `m4p1_shots.sh` non ha errori di mixin
  nel log (`log-check.txt` vuoto). In piu', una corsa usa-e-getta di `client_shot.sh` con
  `JAVA_TOOL_OPTIONS="... -Dmixin.debug.verbose=true -Dmixin.debug.export=true"` (nessun file cambiato), nel
  `client.log`: `Selecting config redstone_exoframes.fabric.mixins.json`, `Preparing redstone_exoframes.fabric.mixins.json
  (1)`, `Mixing GameRendererReachMixin from redstone_exoframes.fabric.mixins.json into
  net.minecraft.client.renderer.GameRenderer`; nella classe esportata i tre agganci,
  `localvar$...$exoframes$blockRange(double)`, `constant$...$exoframes$entityRangeSqr(double)`,
  `handler$...$exoframes$afterPick(float, CallbackInfo)`, che chiamano `HeavyReach.onBlockRange`,
  `onEntityRangeSqr` e `onPicked` (`task-1d-prove/cancello/mixin-1.20.1-fabric.txt`). L'esportazione l'ho tolta dalla
  cartella di esecuzione.
- **Prove negative dei controlli** (copie della cartella di 1.21.1-neoforge, `M4P1_SOLO_CONTROLLI=1`, ognuna con il
  solo controllo provato in KO): `sagoma` con `piazzato-oggi.png` al posto del pesante -> rapporto 1,00; `indossato`
  con `indossato-oggi.png` al posto del pesante -> 1,00; `indossato` con lo scatto a 30 della prima consegna (piedi
  tagliati) -> rapporto 1,38, dentro l'intervallo, ma riga in fondo 539 > 537; `cella` con la cella dipinta di nero
  -> 0 luci; `cella` con gli scatti a -20 della prima consegna -> riquadro `50x12+455+263`, fuori da `CELL_RECT`;
  `mosso` con una riga `Exo moved wrongly!` -> 1.

### Le sequenze di oggi

- `m3a_shots.sh`: 8 su 8 `OK` su ogni variante (494 s su 1.21.1-neoforge, 443 s su 1.20.1-fabric, 516 s su
  1.20.1-forge, 449 s su 1.21.1-fabric). Guardati gli scatti di 1.21.1-neoforge (gli stati, i colori, le mani, la posa
  strisciante): il telaio di oggi e' quello di prima.
- `m4d_shots.sh`: `OK` su ogni variante (225, 228, 235 e 227 s), con i valori del README: `giorno`, `luci` e
  `ricarica` 2771; `fronte` 209; `stati` 160 contro 209; `ossa` visiera 30 e 0, telaio nudo 450, 448, 451 e 451
  (documentati da 445 a 452); `prima` 32 e 32; `telaio` 72; `notte` 2745 su 1.21.1-neoforge e 2756 sulle altre tre
  (documentati 2745 sulle due 1.21.1: su 1.21.1-fabric oggi 2756 nel riquadro `152x125+404+310`, la variazione ai bordi
  che il README descrive).
- Uscite in `task-1d-prove/sequenze-di-oggi/`.

## Comandi di fine task

    $ ./gradlew --console=plain :1.20.1-forge:build :1.20.1-fabric:build :1.21.1-fabric:build :1.21.1-neoforge:build \
        :1.20.1-forge:collectJar :1.20.1-fabric:collectJar :1.21.1-fabric:collectJar :1.21.1-neoforge:collectJar
    BUILD SUCCESSFUL in 19s
    $ (conto dei JUnit dei Global Constraints)
    1.20.1-forge 458
    1.20.1-fabric 458
    1.21.1-fabric 458
    1.21.1-neoforge 458
    $ bash tools/check_sources.sh
    OK sources
    $ bash tools/check_jars.sh
    OK jars
    $ bash tools/check_data.sh
    OK data
    $ bash tools/check_art.sh
    OK art
    $ bash tools/client/arm_measure.sh --selftest
    OK arm_measure
    $ bash tools/client/client_shot.sh --selftest
    OK passi
    $ bash tools/run_gametests.sh
    OK 1.20.1-forge: 286 test obbligatori passati, nessun avviso fuori elenco
    OK 1.20.1-fabric: 286 test obbligatori passati, nessun avviso fuori elenco
    OK 1.21.1-fabric: 286 test obbligatori passati, nessun avviso fuori elenco
    OK 1.21.1-neoforge: 286 test obbligatori passati, nessun avviso fuori elenco

0 fallimenti ed errori nei XML JUnit delle quattro varianti. Nella build le due varianti 1.20.1 avevano il test
`UP-TO-DATE`: il loro ultimo giro completo era delle 20:01, dopo D4 (nel mio comando mirato `--tests` valeva solo
per l'ultimo task, quindi 1.20.1-forge e 1.20.1-fabric hanno fatto tutti i test). Per avere i quattro conti freschi
ho rifatto `./gradlew --console=plain :1.20.1-forge:test --rerun :1.20.1-fabric:test --rerun` -> `BUILD SUCCESSFUL`,
458 e 458 (XML delle 21:11; 1.21.1-fabric e 1.21.1-neoforge delle 21:09, dalla build).

## File cambiati

- `c1e0731`: `tools/client/client_shot.sh`; le dieci sequenze `tools/client/m3a_shots.sh`, `m3b_shots.sh`,
  `m3c_shots.sh`, `m3c_rules_shots.sh`, `m3c2_shots.sh`, `m3d_shots.sh`, `m4a_shots.sh`, `m4b_shots.sh`,
  `m4c_shots.sh`, `m4d_shots.sh` (due righe ciascuna); `tools/client/m4p1_shots.sh` (nuovo).
- `defcdd6`: `tools/art/heavy_placeholder.py`, `src/main/resources/assets/redstone_exoframes/geo/exoframe_heavy.geo.json`,
  `src/test/java/com/toxineren/exoframes/art/HeavyPlaceholderGeometryTest.java`.
- `381e2ff`: `tools/client/m4p1_shots.sh`, `tools/client/README.md`, `tools/README.md`.

Fuori dal repository, ignorata da git: `task-1d-prove/` accanto a questo rapporto (scatti, log, uscite, gli script
delle esplorazioni e dell'analisi delle facce).

## Autorevisione

- D4: la correzione tocca solo le tre righe di `COPLANAR_FACES` (il lato sinistro per specchio); il tunnel si toglie
  con l'ingombro intero, quindi resta quello del design. Gli estremi dell'ingombro del modello non cambiano (l'altro
  osso li tocca ancora), ma la faccia di p2 rientra tutta, anche dove l'altro osso non c'e': le punte del piede di p2
  (z da -5 a -3,5 e da 2 a 3,75, fuori dal telaio della gamba) salgono di 0,05 px, e cosi', sotto il pixel, le parti
  del davanti e del dietro di p2 fuori da p1 e da frameBody. Da S la sagoma piazzata ha una riga in meno in basso
  (`154x226+403+120` contro `154x227+403+120` prima di D4); i riquadri dello script sono misurati dopo D4.
- Il test vuole il rientro esatto (0,05 entro 1e-9): senza la correzione fallisce (RED sopra), con un altro rientro
  pure.
- `m4p1_shots.sh`: i passi confrontati con il brief e con le decisioni; i commenti citano solo il design (tolta una
  frase che attribuiva l'intervallo a chi coordina); righe entro 120 colonne, apostrofi ASCII. Lo script e il README
  dicono che 34 e' la prima inclinazione con i piedi del pesante nello scatto: misurate di 2 in 2 (30, 32, 34), quindi
  e' la prima fra quelle misurate (33 non provata).
- Non cambiati, perche' fuori dai file del task: `tools/client/measure_lib.sh`, che in testa elenca le sequenze che lo
  caricano senza `m4p1_shots.sh` (il README e' aggiornato); `tools/art/README.md`, che descrive il segnaposto come
  "ogni osso con le scatole del suo ingombro, tolto il tunnel della cella", senza il rientro di 0,05.

## Facce complanari del segnaposto (la prova chiesta da chi coordina)

**Prima di D4** (prima consegna; scatti in `task-1d-prove/esplorazione/`). Su 1.21.1-neoforge, pesante piazzato con V,
fermo, `EXO_SHOT_PLAIN_VIEW=true`, interfaccia nascosta, due scatti per vista a 1,5 s: fronte, retro, i due lati, da 4
blocchi con l'inclinazione -25, con i colori predefiniti e con primario `FF00FF` e secondario `00FF00`; le suole da
sotto un pavimento di vetro. Le coppie uguali al pixel (0 con `arm_measure.sh differenza` e con `compare -metric AE`),
ma a vista le strisce c'erano: sul davanti del torso p1 e p2 alternati (`z-colori-fronte.png`, `z-fronte.png`), sul
fianco esterno del braccio telaio e p2 (`z-colori-lato.png`), sul dietro un disegno diverso da ogni punto di vista
(`z-retro.png`, `z-cella-giorno.png`, `z-indossato.png`). La stessa vista indossata in due esecuzioni differiva di
6471 pixel nel solo torso (`sheet-diff-indossato.png`), e il magenta del pesante andava da 23331 a 29791 in viste
quasi uguali. Le suole, da sotto il vetro di sbieco (inclinazione -50): da nord la parte bassa delle gambe a strisce
verdi e verde scuro (`z-suole-a.png`), da sud piena (`z-suole-b.png`).

**Dopo D4** (`task-1d-prove/dopo-D4/`, stessa corsa usa-e-getta con le stesse viste, piu' l'incavo della cella da 2
blocchi con l'inclinazione -40 e la tuta indossata da dietro a 30 e a 36): le coppie ancora uguali al pixel (0 in
tutte le dieci); il davanti del torso tutto p1 (`z4-colori-fronte.png`), il fianco del braccio tutto telaio
(`z4-colori-lato.png`), il dietro indossato tutto frameBody (`z4-indossato-30.png`), l'incavo uniforme
(`z4-incavo.png`, `z4-colori-incavo.png`). Le suole rifatte con le stesse viste e gli stessi colori, sotto lo stesso
vetro (`explore5.sh`): coppie uguali al pixel, e la zona che da nord era a strisce ora e' tutta del telaio della
gamba (`z-suole-a-prima-dopo.png`, `z-suole-b-prima-dopo.png`, prima a sinistra e dopo a destra): erano la suola,
y 0. **Le strisce non ci sono piu' sui quattro piani**, nelle viste prese. Indossato a 36, nella stessa esecuzione a
1,5 s, il torso differisce di 76 pixel (in un angolo, dalle braccia) e il magenta del pesante e' 20236 e 20238; nelle
quattro esecuzioni del cancello da 20238 a 20361.

## Problemi e dubbi

- **Facce complanari che D4 non nomina** (esposte a riposo, calcolate sulle scatole; vedi "D4, le facce rimaste"): le
  pareti del tunnel della cella, dove frameBody, p1 e p2 hanno le pareti sugli stessi piani (x +-1,75, y 17,5 e 19),
  dentro l'incavo dietro la cella; e la zona `n` del braccio contro il telaio del braccio a x +-9,5 (0,75 px² per
  braccio). Nelle viste prese (l'incavo da vicino, i fianchi) non si vedono a strisce. Rientrare le sole facce di p2
  non le toglierebbe tutte: nel tunnel restano frameBody e p1 sullo stesso piano. Decide chi coordina se servono.
- Un pixel rosso lampada del bordo della mano vuota di giorno su 1.20.1-fabric (601 contro 600): innocuo per `cella`,
  che confronta i conti entro un ventesimo e prende il riquadro dal buio.
- `measure_lib.sh` e `tools/art/README.md` non aggiornati (fuori dai file del task; vedi "Autorevisione").

## Prima consegna (BLOCKED, `c1e0731`)

L'esecuzione A scritta come il piano, su 1.21.1-neoforge, si era fermata allo scatto `cella-buio` (21 colori: la guardia
di `client_shot.sh` ne vuole 64), e con l'inclinazione 30 i piedi del pesante indossato uscivano dallo scatto (riquadro
`279x319+340+221`, fondo al bordo, rapporto 1,29 solo come limite di sotto). Le esplorazioni usa-e-getta per decidere
(cella con l'interfaccia visibile a -20 e a -15; indossato da 30 a 50 gradi: 34 la prima inclinazione con i piedi
dentro, rapporto 1,33, poi 1,31 a 36, 1,30 a 38, 1,29 a 40) sono in `task-1d-prove/esplorazione/`. Le decisioni D1-D5
le hanno risolte come sopra.
