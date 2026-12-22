# Task 1b: rapporto dell'implementatore

Stato: DONE_WITH_CONCERNS (i dubbi in fondo sono da far vedere al revisore e al Task 1d, non problemi aperti).

## Punto di partenza

- Ramo `m4p1-pesante`, BASE `650848bab3e90c7bd50ba253a6a4d984ad05da76` (albero pulito, HEAD = BASE).
- Attesi: 448 -> 458 JUnit, 286 test in mondo per variante; `OK art` con il segnaposto del pesante.
- Il grafo di `graphify-out/` riflette la BASE: non l'ho aggiornato e non ho toccato nulla li' (lo fa chi coordina);
  e' indietro rispetto al codice di questo task (`BuildLook`, la classe annidata di `ClientCompat`, lo script).

## Commit

- `3dcd7dc` client, art: il disegno per corporatura (BuildLook, SuitView con la corporatura, un renderer per
  corporatura) e il segnaposto del pesante. Genitore `650848b` (la BASE): il diff del task e' `git diff 650848b
  3dcd7dc`. Firmato dall'ambiente (un'intestazione `gpgsig`; la verifica locale chiede un `allowedSignersFile` che qui
  non c'e', come per il 1a), 21 file, nessun hook attivo, albero pulito dopo il commit. Non pushato.

## Che cosa ho fatto

- **`client/BuildLook`** (nuovo, record, Java puro): i componenti nell'ordine dei "Tipi nuovi e cambiati";
  `STANDARD` costruito dalle costanti di oggi stesse (`SuitScale.S`, `SuitScale.PILOT_RAISE_PX`,
  `FirstPersonArm.SUIT_PALM_OUT_PX`/`SUIT_PALM_DOWN_PX`, `PilotPose.HAND_OFFSET_OUT_PX`/`HAND_OFFSET_DOWN_PX`,
  `FirstPersonArm.SCALE`/`SIDE_SHIFT_PX`, z 0, testa `Float.POSITIVE_INFINITY`), tutte costanti di compilazione, quindi
  caricare `BuildLook` non carica classi di Minecraft; `HEAVY` con i valori del design (3, 36, 2,125, 8,875, -0,125,
  0,75, 0, 0,75, 1,3, 0, 20); `of(build)` con uno switch esaustivo (`NullPointerException` per null).
- **`compat/client/SuitView`**: `SuitView(Map<PieceSlot, PieceView> pieces, FrameBuild build)` (`NullPointerException`
  "build must not be null"), costruttore `SuitView(pieces)` = `STANDARD`, `of(...)` invariato (quindi `STANDARD`),
  `withBuild(build)`. Uguaglianza del record con la corporatura.
- **`client/SuitDraw`**: `view(summary, build)` = `view(summary).withBuild(build)`; `view(summary)` resta e vale
  `STANDARD` (oggi senza chiamanti nel codice: Decisione 4 la tiene); `draw` scala con
  `BuildLook.of(view.build()).scale()` invece di `SuitScale.S`.
- **`client/SuitLayer`**: `decode(stack)` prende la corporatura dallo stack del petto con
  `Placeholders.torsoBuild(stack)` e fa `SuitDraw.view(summary, build)` (la vista in cache dipende solo dallo stack,
  che la cache confronta con la copia, oggetto compreso); `render` annulla `BuildLook.of(view.build()).pilotRaisePx()`.
  Corretto il Javadoc della classe (rilievo della revisione del 1a: i due torsi, `EXOFRAME_TORSO` o
  `EXOFRAME_HEAVY_TORSO`).
- **`client/PilotPose`** (solo il sollevamento): `raise(pose, raisePx)`; `raise(pose)` resta e chiama
  `raise(pose, BuildLook.STANDARD.pilotRaisePx())`; `onScale` legge `SuitLayer.suitView(player)` (spettatore escluso
  prima, come `applies`; non lancia) e solleva di `BuildLook.of(view.build()).pilotRaisePx()`: lo stesso numero, dalla
  stessa vista in cache, che `SuitLayer` annulla. Nel Javadoc della classe la frase sul sollevamento (per corporatura)
  e la targhetta del nome (3,47 con il telaio di oggi, 5,45 con il pesante). `hiddenParts`, `handShiftPx`,
  `beforeHandTransform`, `afterHandTransform` non toccati.
- **`client/ExoframeEntityRenderer`**: `SuitDraw.view(summary, entity.build())`; cache per entita' invariata.
- **`compat/impl/client/SuitModel`**: `SuitModel(FrameBuild)` con geometria e atlante della corporatura (switch
  esaustivo: `geo/exoframe.geo.json` e `textures/entity/exoframe.png`, o `geo/exoframe_heavy.geo.json` e
  `textures/entity/exoframe_heavy.png`), stessa animazione.
- **`compat/impl/client/SuitRendererImpl`**: `SuitRendererImpl(FrameBuild build)`, campo `private final FrameBuild
  build` (con questo nome; oggi non letto: serve al JUnit del Task 6), `super(new SuitModel(build))`, la maschera della
  corporatura passata al `GlowLayer` (campo `texture` dello strato, al posto della costante `GLOW_TEXTURE`), che resta
  l'ultimo strato. Javadoc della classe: uno per corporatura.
- **`compat/client/ClientCompat`**: `suitRenderer()` da' il singleton di una classe annidata privata `ByBuild`
  (implementa `SuitRenderer`): `render` e `renderArm` passano al renderer di `view.build()` da una `EnumMap`,
  `computeIfAbsent(build, SuitRendererImpl::new)`, quindi ogni `SuitRendererImpl` nasce al primo disegno della sua
  corporatura, sul thread di rendering come oggi. Prima di scegliere rifiuta una vista null (stesso messaggio
  dell'implementazione) e, in `renderArm`, uno slot che non e' un braccio (`IllegalArgumentException` "not an arm
  slot"), cosi' il contratto di `SuitRenderer` ("prima di toccare qualunque cosa") vale anche per il nuovo ingresso.
  Javadoc dell'accessor e della classe aggiornati.
- **Segnaposto (`tools/art/heavy_placeholder.py`, nuovo)**: forma del cancello di "Il segnaposto del pesante".
  Ossa dalle regole dei nomi (per ogni `exo.TOP_BONES`: `armor<Parte>` senza `cubes`, poi `frame<Parte>`, i pezzi
  stato per stato e zona per zona, la decalcomania), nessuna lettura di file; ogni osso = il suo ingombro (la tabella
  di design §4.5 copiata nello script), sinistra = specchio delle scatole destre (tranne `pieceLeftArm_decal`, che ha
  il suo), `pieceRightLeg_s<k>_n` e `pieceLeftLeg_s<k>_n` con `cubes: []`; il tunnel della cella (x +-1,75, y
  17,5..19, z da 2,75 alla faccia dietro dell'ingombro) sottratto da `frameBody` e da `pieceTorso_s<k>_p1`/`_p2` con
  una sottrazione di scatole (x, poi y, poi z: 5 scatole per osso), piu' la cella in `frameBody` (faccia sud a UV
  (357, 25), 14x6); controllo che nessuna scatola sia piu' sottile di 0,25 px (errore e nessun file scritto). Colori:
  quattro campioni 8x8 (6E6E6E, B4B4B4, 3C3C3C, trasparente), ogni faccia `uv_size` [8, 8]; la cella C81E14; maschera
  con i soli 84 texel della cella. Scrive con `exo.dumps_json`, `exo.write_text`, `exo.write_png` (e usa
  `exo.TOP_BONES`, `exo.FACES`, `exo.mirror_name`). 86 ossa, 109 cubi; due esecuzioni danno gli stessi byte.
- I tre file generati con `python3 -I tools/art/heavy_placeholder.py`.
- **`tools/check_art.sh`**: blocco dopo il confronto dei file di `build.py` (rigenera in `$tmp/heavy`, JSON con `cmp`,
  PNG con `compare_png.py`, messaggio `rigenerare con python3 -I tools/art/heavy_placeholder.py`), e il commento di
  testa. I tre file di oggi restano confrontati come prima.
- **`tools/art/README.md`**: una sezione con un paragrafo e i due comandi, prima di "Stazione di manutenzione" (cosi'
  la frase d'apertura che dice che la sezione di `gui.py` e' l'ultima resta vera).
- **Test**: `BuildLookTest` (2), `HeavyPlaceholderGeometryTest` (6), `SuitViewTest.viewCarriesTheBuildStandardByDefault`,
  `SuitScaleTest.heavyRaiseIsTwelveTimesTheScaleNotTheHeadAlignment`; `GlowMaskTest`: i quattro test di oggi su due
  coppie in un ciclo, con il percorso della maschera nei messaggi (nessun test nuovo). Messaggi in inglese.
- **`docs/compat.md`** ("Cuciture client"): vedi "File cambiati".

## TDD

**RED** (passo 2, dopo i JUnit del passo 1 e prima di ogni codice, script o file generato):

```
$ ./gradlew --console=plain :1.21.1-neoforge:build
> Task :1.21.1-neoforge:compileJava UP-TO-DATE
...
> Task :1.21.1-neoforge:compileTestJava FAILED
.../compat/client/SuitViewTest.java:107: error: cannot find symbol
        assertEquals(FrameBuild.STANDARD, new SuitView(Map.of()).build());
  symbol:   method build()
  location: class SuitView
.../compat/client/SuitViewTest.java:112: error: cannot find symbol
  symbol:   method withBuild(FrameBuild)
.../compat/client/SuitViewTest.java:117: error: constructor SuitView in record SuitView cannot be applied to given types;
  required: Map<PieceSlot,PieceView>
.../client/BuildLookTest.java:17: error: cannot find symbol
        BuildLook look = BuildLook.STANDARD;
  symbol:   class BuildLook
  location: class BuildLookTest
.../client/SuitScaleTest.java:51: error: cannot find symbol
        BuildLook heavy = BuildLook.HEAVY;
  symbol:   class BuildLook
13 errors
BUILD FAILED in 1s
```

Atteso: il piano dice che la compilazione dei test si ferma su `BuildLook` che non c'e'; gli altri errori sono i nomi
nuovi di `SuitView` (`build()`, `withBuild`, il costruttore con la corporatura). `HeavyPlaceholderGeometryTest` e
`GlowMaskTest` compilano (usano solo le risorse): a quel punto mancavano i tre file del pesante.

**Il segnaposto e `check_art.sh`** (passo 3):

```
$ python3 -I tools/art/heavy_placeholder.py
86 ossa, 109 cubi
$ bash tools/check_art.sh
OK art
# un byte cambiato a mano: "visible_bounds_width": 4 -> 5 (cmp -l: byte 232, 64 -> 65)
$ bash tools/check_art.sh
FAIL: src/main/resources/assets/redstone_exoframes/geo/exoframe_heavy.geo.json diverso da quello generato (rigenerare con python3 -I tools/art/heavy_placeholder.py)
exit=1
$ python3 -I tools/art/heavy_placeholder.py     # identico alla copia di prima (cmp)
$ bash tools/check_art.sh
OK art
```

In piu', il ramo PNG del blocco nuovo: un texel (0, 0) della maschera del pesante riscritto (1, 2, 3, 255) con
`exo.write_png` -> `FAIL: .../exoframe_heavy_glowmask.png: pixel diversi (4 byte dei dati non compressi)` e `FAIL:
.../exoframe_heavy_glowmask.png diverso da quello generato (rigenerare con python3 -I tools/art/heavy_placeholder.py)`,
uscita 1; rigenerato, `OK art`.

**GREEN** (passo 4):

```
$ ./gradlew --console=plain :1.21.1-neoforge:build
BUILD SUCCESSFUL in 7s
1.21.1-neoforge 458
GlowMaskTest tests=4, HeavyPlaceholderGeometryTest tests=6, BuildLookTest tests=2, SuitScaleTest tests=6,
SuitViewTest tests=6, tutti failures=0 errors=0
```

**Prove che i test nuovi possono fallire** (a mano, nessun metodo di test in piu'): una mutazione per test nei file
generati (script nel blocco appunti, poi rigenerati e confrontati con le copie: identici), `./gradlew --console=plain
:1.21.1-neoforge:test --tests 'com.toxineren.exoframes.art.*'` -> `20 tests completed, 7 failed`, esattamente i sette
voluti, ciascuno con il suo messaggio (`ExoframeGeometryTest` resta verde):

- perno di `pieceHelmet_s3_n` (0, 24, 1) -> `bonesAreTheModsWithTheirPivotsAndNoRotation`: "bones of the placeholder:
  names, parents, pivots, order";
- UV nord di `frameHead` a (1020, 0) -> `atlasIs1024AndEveryUvStaysInside`: "u outside the atlas: frameHead north";
- una UV di `pieceTorso_s2_n` -> `stateCopiesShareGeometry`: "cubes of pieceTorso_s2_n differ from state 0";
- `pieceLeftLeg_s<k>_p1` diviso in due scatole (stesso ingombro, quattro stati) -> `leftAndRightAreMirrored`: "cubes of
  pieceLeftLeg_s0_p1 are not those of pieceRightLeg_s0_p1 mirrored in x";
- `frameHead` largo 2,25 invece di 2,5 -> `everyBoneStaysInsideItsEnvelopeAndTouchesIt`: "frameHead does not touch
  the x max side of its envelope ==> expected: <1.25> but was: <1.0>";
- il tunnel richiuso in `pieceTorso_s<k>_p2` (l'ingombro intero) -> `cellFaceIsLitAndOpenFromBehind`:
  "pieceTorso_s0_p2 closes the cell from behind";
- un texel acceso nella maschera del pesante con un colore diverso dall'atlante -> `GlowMaskTest.litTexelsCopyTheOpaqueAtlas`:
  "/assets/redstone_exoframes/textures/entity/exoframe_heavy_glowmask.png texel at u=0, v=0 is lit with RGB 010203, but
  the atlas has ARGB FF6E6E6E there".

## Comandi di fine task

```
$ ./gradlew --console=plain :1.20.1-forge:build :1.20.1-fabric:build :1.21.1-fabric:build :1.21.1-neoforge:build \
    :1.20.1-forge:collectJar :1.20.1-fabric:collectJar :1.21.1-fabric:collectJar :1.21.1-neoforge:collectJar
BUILD SUCCESSFUL in 26s
52 actionable tasks: 47 executed, 5 up-to-date
```

(i quattro `:test` eseguiti.) Conto dei JUnit (il comando dei Global Constraints), tutti con `failures="0" errors="0"`:

```
1.20.1-forge 458
1.20.1-fabric 458
1.21.1-fabric 458
1.21.1-neoforge 458
```

I tre file del pesante sono nei quattro jar (`unzip -l`: 67724, 4201 e 4168 byte).

Controlli:

```
$ bash tools/check_sources.sh                   -> OK sources
$ bash tools/check_jars.sh                      -> OK jars
$ bash tools/check_data.sh                      -> OK data
$ bash tools/check_art.sh                       -> OK art
$ bash tools/client/arm_measure.sh --selftest   -> OK arm_measure
$ bash tools/client/client_shot.sh --selftest   -> OK passi
```

Test in mondo:

```
$ bash tools/run_gametests.sh
OK 1.20.1-forge: 286 test obbligatori passati, nessun avviso fuori elenco
OK 1.20.1-fabric: 286 test obbligatori passati, nessun avviso fuori elenco
OK 1.21.1-fabric: 286 test obbligatori passati, nessun avviso fuori elenco
OK 1.21.1-neoforge: 286 test obbligatori passati, nessun avviso fuori elenco
real	1m49.701s
```

Nei log ogni variante ha una riga `All 286 required tests passed`; su Fabric 1.20.1 e 1.21.1 le sole righe del
correttore di dati sono le due nell'elenco (`exoframe`, `heavy_exoframe`). L'unica nota del compilatore nella build e'
la deprecazione di `StationRepairPanel` su 1.20.1-forge, che c'era gia' (file non toccato).

## File cambiati

Nuovi:
- `src/main/java/com/toxineren/exoframes/client/BuildLook.java`
- `src/main/resources/assets/redstone_exoframes/geo/exoframe_heavy.geo.json`
- `src/main/resources/assets/redstone_exoframes/textures/entity/exoframe_heavy.png`
- `src/main/resources/assets/redstone_exoframes/textures/entity/exoframe_heavy_glowmask.png`
- `src/test/java/com/toxineren/exoframes/art/HeavyPlaceholderGeometryTest.java`
- `src/test/java/com/toxineren/exoframes/client/BuildLookTest.java`
- `tools/art/heavy_placeholder.py`

Cambiati: `client/ExoframeEntityRenderer.java`, `client/PilotPose.java` (`raise`, `onScale` e le due frasi del Javadoc
della classe sul sollevamento e sulla targhetta), `client/SuitDraw.java`, `client/SuitLayer.java`,
`compat/client/ClientCompat.java`, `compat/client/SuitView.java`, `compat/impl/client/SuitModel.java`,
`compat/impl/client/SuitRendererImpl.java`, `test/art/GlowMaskTest.java`, `test/client/SuitScaleTest.java`,
`test/compat/client/SuitViewTest.java`, `tools/art/README.md`, `tools/check_art.sh`, `docs/compat.md`.
Nient'altro: i tre file d'arte di oggi senza differenze, nulla sotto `graphify-out/` o `.superpowers/` in staging.

`docs/compat.md`, in "Cuciture client": in `SuitRenderer` i file (un `SuitRendererImpl` per corporatura con il suo
`SuitModel`, scelto dalla vista in `ClientCompat`), texture e geometria per corporatura, come nasce il renderer (la
classe annidata di `ClientCompat`, ogni `SuitRendererImpl` al primo disegno della sua corporatura), la passata delle
luci (`super(new SuitModel(build))`, la maschera della corporatura, "il renderer di ogni corporatura" al posto di
"renderer unico"), la maschera del pesante per i pacchetti di risorse, `SuitView` con la corporatura, "Uso" con
`SuitDraw.view(riassunto, corporatura)` (da dove viene la corporatura; l'anteprima della stazione disegna ancora ogni
telaio come quello di oggi); in "Avvio del client" `SuitDraw` (la conversione, il sollevamento annullato e la scala
per corporatura), `SuitLayer`, `ExoframeEntityRenderer`, e `BuildLook` accanto a `SuitScale`; in "Mixin" il
sollevamento di `PlayerRendererMixin` per corporatura e i due rilievi della revisione del 1a (elitre e giro del
tridente 0,8 x 1,65 anche per il pesante; la targhetta a 3,47 con il telaio di oggi e a 5,45 con il pesante).

## Autorevisione

- Letto tutto il diff. Commenti e Javadoc in italiano con apostrofi ASCII (nelle righe aggiunte l'unico carattere non
  ASCII e' "§"); identificatori, eccezioni e messaggi delle asserzioni in inglese; i commenti, la docstring, il
  README e `check_art.sh` citano solo il design ("design exoframe pesante §..."), mai piano, task, revisione o
  rapporti degli spike (una prima stesura del Javadoc di `BuildLook.HEAVY` diceva "l'impugnatura dello spike 4":
  riscritta come proprieta' della mano, con §3.5 e §10.4); nessun nome di modelli o fornitori di IA, nessun dato
  personale; nessuna riga Java, Python o bash aggiunta oltre 120 caratteri (corrette quattro righe trovate); nessuna
  direttiva Stonecutter nuova; i test di `art/` non nominano codice client (`OK sources`). Dopo il commit, rifatte
  sulle righe aggiunte dei file di testo del commit (`git show HEAD -- '*.java' '*.py' '*.sh' '*.md'`, con `grep -a`):
  nessuna parola vietata, nessuna riga di codice oltre 120 caratteri; genitore del commit verificato
  (`git rev-parse HEAD^` = `650848b`).
- Il telaio di oggi: `BuildLook.STANDARD` e' fatto delle costanti di oggi stesse (provato al bit da `BuildLookTest`),
  quindi scala, sollevamento annullato e sollevamento del pilota restano gli stessi numeri `float`; `new SuitView(...)`,
  `SuitView.of`, `SuitDraw.view(summary)` e `PilotPose.raise(pose)` valgono `STANDARD`; il renderer di oggi usa lo
  stesso modello, la stessa maschera e lo stesso strato; i tre file d'arte di oggi senza differenze; 448 JUnit di prima
  e 286 test in mondo verdi sulle quattro varianti.
- Un solo numero per il sollevamento: `PilotPose.onScale` (applica) e `SuitLayer.render` (annulla) leggono
  `BuildLook.of(view.build()).pilotRaisePx()` dalla stessa vista in cache (`SuitLayer.suitView`), quindi non possono
  separarsi neanche per un fotogramma in cui il petto cambia (la vista e' per stack).
- Il segnaposto: deterministico (due esecuzioni identiche al byte), nessun file letto, nessun `__pycache__` o altro
  file nuovo nel repository dopo le esecuzioni; i tre file rigenerati dopo ogni prova negativa e confrontati con le
  copie.
- Trovato e corretto durante l'autorevisione: le righe oltre 120 caratteri; un a capo spezzato nel Javadoc di
  `SuitDraw`; il Javadoc della classe `ClientCompat`, che diceva "il singleton dell'unica implementazione" anche per il
  renderer della tuta; una frase ambigua nel Javadoc di `onScale`; il messaggio di risorsa mancante di
  `HeavyPlaceholderGeometryTest`, che per la geometria di oggi indicava lo script sbagliato.

## Dubbi e problemi

1. **Facce complanari nel segnaposto (per il Task 1d).** La regola "ogni osso = il suo ingombro" fa coincidere facce di
   ossa diverse che si disegnano insieme: misurate sulla geometria generata, il davanti del torso (z = -5, fra
   `pieceTorso_s<k>_p1` e `_p2`, 81 px^2), il dietro del busto (z = 4,75, fra `frameBody` e `pieceTorso_s<k>_p2`,
   108 px^2), il fianco esterno del braccio (x = +-9,5, fra `frame<Lato>Arm` e `piece<Lato>Arm_s<k>_p2`, 33 px^2) e la
   suola (y = 0, fra `frame<Lato>Leg` e `piece<Lato>Leg_s<k>_p2`, 22 px^2), piu' altre coperte. Dove le due zone hanno
   tinte diverse (primaria e secondaria, o telaio e pezzo) nel client vero e' probabile lo z-fighting. E' la forma che
   il piano chiede (e i test la vogliono: ogni osso tocca i sei lati del suo ingombro), quindi non l'ho cambiata; il
   cancello del Task 1d lo vedra' negli scatti.
2. **Limiti voluti fino ai task dopo** (non problemi di questo task). Da questo commit un giocatore con il torso del
   pesante si disegna con il modello del pesante a scala 3 e il pilota sollevato di 36, e un `heavy_exoframe` piazzato
   con il modello del pesante; ma restano del telaio di oggi, anche per il pesante: le parti nascoste del pilota
   (`hiddenParts`, Task 5), l'oggetto in mano (`handShiftPx` e `afterHandTransform` con `SuitScale.S` e
   `PILOT_RAISE_PX`: nel pesante l'oggetto non sta nel pugno, Task 6), il braccio in prima persona (disegna il braccio
   del modello del pesante, ma con K, palmo e spostamento di oggi, Task 6), la testa senza limite (Task 6), e
   l'anteprima della stazione, che disegna ogni telaio come quello di oggi perche' `StationView` non porta la
   corporatura (4p-2). Le forme della mano e dell'abitacolo del segnaposto sono del Task 5.
3. **Il controllo dello slot del braccio e' in due posti.** La classe annidata di `ClientCompat` rifiuta uno slot che
   non e' un braccio prima di scegliere il renderer, come fa gia' `SuitRendererImpl.renderArm`: senza, una chiamata
   sbagliata creerebbe il renderer della corporatura prima dell'eccezione, contro il contratto di
   `SuitRenderer.renderArm` ("prima di toccare qualunque cosa"). Tre righe ripetute, tenute apposta.
4. **Il campo `build` di `SuitRendererImpl` non e' ancora letto**: lo scrive per riflessione il JUnit del Task 6 e lo
   usera' `applyBaseTransformations`; modello e maschera vengono dal parametro del costruttore.
5. **Le forme di oggi restano**: `SuitDraw.view(summary)` e `PilotPose.raise(pose)` valgono `STANDARD`, come chiede il
   piano (Decisione 4 e il passo 4). `SuitDraw.view(summary)` la chiama ancora `view(summary, build)`;
   `PilotPose.raise(pose)` non ha piu' chiamanti nel codice della mod.
6. **`PilotPose` oltre `raise` e `onScale`**: ho toccato anche due frasi del Javadoc della classe, che descrivevano il
   sollevamento come `SuitScale.PILOT_RAISE_PX` e la targhetta a 3,47 (lo stesso rilievo di `docs/compat.md`):
   sarebbero diventate false. Nessun altro metodo.
7. **Il grafo** di `graphify-out/` non e' aggiornato con il codice di questo task (lo fa chi coordina).
