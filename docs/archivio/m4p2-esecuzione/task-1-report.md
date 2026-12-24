# Rapporto del Task 1: il cancello, l'anteprima del pesante a 22 pixel per blocco

**Stato: FATTO. Il cancello passa sulle quattro varianti: il ripiego a 20 non serve.**

- Commit: `2541ebc` "station, client: la corporatura nella vista della stazione, e l'anteprima del pesante a 22 pixel per blocco", sul ramo `m4p2-banco`, sopra la BASE `79d1da9`. Non spinto.
- JUnit: 484 su ogni variante (erano 481). Test in mondo: 296 su ogni variante (come prima).
- `graphify-out/` non è toccato, quindi è indietro rispetto a questo commit: lo rifà chi coordina.

## Il cancello (Step 7)

Lo stesso risultato sulle quattro varianti, al pixel. Il ritaglio comincia alla riga 74.

| Scatto | Magenta nel ritaglio (e in tutta la schermata) | Riquadro del magenta | Righe dello schermo libere sopra l'elmo |
|---|---|---|---|
| `anteprima-0` | 15916 | 146x216+615+77 | 3 |
| `anteprima-21` | 16612 | 147x216+614+77 | 3 |
| `anteprima-90` | 6835 | 75x216+651+77 | 3 |
| `anteprima-180` | 11356 | 146x216+615+77 | 3 |

- Il design calcolava 108,3 pixel su 110, cioè 3,4 righe dello schermo libere: ne restano 3, e ne servono almeno 2.
- Le quattro strisce del bordo: 0 pixel a ogni angolo.
- La scelta del torso: 972 pixel cambiati nei pannelli, 0 nel ritaglio. Dopo il clic la tuta è ancora il pesante.
- `client_shot.sh` è uscito con 0 e `log-check.txt` è vuoto, sulle quattro varianti.
- Le quattro corse sono davvero quattro giochi diversi: ogni `client.log` nomina la sua versione e il suo caricatore.
- Ho guardato a occhio i quattro angoli su 1.21.1-neoforge: il pesante è intero, e a 180 gradi si vede la spia rossa della cella sulla schiena. Sulle altre tre varianti il ritaglio dell'anteprima è uguale a quello di 1.21.1-neoforge (`differenza` di `arm_measure.sh`: 0 pixel a ogni angolo, con la sua soglia del 4 % per canale).

Soglie: `PREVIEW_MIN=3410`, la metà del **minore** dei quattro angoli (6835, di fianco), perché la soglia vale per tutti e quattro: la metà del valore di fronte (7950) rifiuterebbe la vista di fianco, che è giusta. `SEL_MIN=480`, la metà di 972.

### Il controllo negativo (Step 8)

Con il pesante a 32, su 1.21.1-neoforge, il magenta di fronte è `184x219+596+74`: comincia alla riga 74 e riempie il ritaglio in larghezza. `bordi` fallisce, come atteso. Fallisce anche `anteprima`, perché l'altezza, 219, supera di uno il massimo di 218. Poi ho rimesso 22, e `git diff` di `BuildLook.java` mostrava solo 22.

### I controlli sanno fallire

Copie guastate della cartella degli scatti (`guasti.sh`, esito in `guasti.txt`). La copia intatta passa, le altre sono tutte rifiutate dal controllo giusto:

- `anteprima`: ritaglio vuoto; telaio di oggi al posto del pesante (alto 198); pesante ridimensionato a 20 e a 24; magenta fuori dal ritaglio;
- `bordi`: una parte grigia su ognuno dei quattro lati a 90 gradi; il pesante due pixel più in alto; la corsa vera a 32;
- `scelta`: il telaio di oggi dopo il clic; un clic che non arriva;
- un avviso in `log-check.txt`; uno scatto che manca.

### Un punto cieco di `bordi`, chiuso qui

Le strisce si confrontano con `anteprima-0`. Una parte non dipinta che toccasse il bordo a **ogni** angolo, 0 compreso, non si vedrebbe. L'ho escluso confrontando ogni angolo, su ogni variante, con `stazione-aperta` di `m4a_shots.sh`, dove le strisce sono solo sfondo: 0 pixel ovunque, e la prima riga del pesante, di qualunque colore, è la 77 (`bordi-contro-lo-sfondo.txt`). A 32 la stessa misura trova 368 pixel nella striscia in alto. **Riguarda il Task 8**, se riprende `bordi` com'è scritto.

## Il telaio di oggi (Step 9)

`EXO_ACCEPT_EULA=true bash tools/client/m4a_shots.sh <variante> <cartella>`: `OK <variante>: scatti in <cartella>` sulle quattro varianti, con le soglie di oggi. Le misure sono quelle scritte in testa allo script (magenta 18582 in `167x198+604+96`; rotazione 24245 sulle 1.21.1 e 24503 sulle 1.20.1). Le righe sono in `m4a-verdetti.txt`.

## Che cosa è cambiato

- `core/station/StationView`: tredicesimo componente, in coda, `FrameBuild build` (null: `NullPointerException` "build must not be null"). I costruttori a 9 e a 12 argomenti restano e valgono `STANDARD`; le due `of` prendono `state.build()`; `withSelection` e `withReply` lo tengono.
- `station/StationViewCodec`: `BUILD_HEAVY = 1 << 6` nel byte delle bandierine, scritto da uno `switch` esaustivo.
- `client/BuildLook`: dodicesimo componente, in coda, `previewPxPerBlock`: 32 (`SuitPreview.PIXELS_PER_BLOCK`) per `STANDARD`, 22 per `HEAVY`.
- `client/SuitPreview.drawInGui`: la scala viene da `BuildLook.of(view.build()).previewPxPerBlock()`.
- `client/StationLayout.suitView`: aggiunge `withBuild(view.build())`.
- Test: `StationViewTest`, `StationViewCodecTest`, `BuildLookTest`, `StationLayoutTest`, e l'argomento in più in `PilotPoseTest`.
- `docs/compat.md`: "La vista del telaio" e `SuitPreview`, come da brief. Ho corretto anche tre frasi che il cambio rendeva false o incomplete: chi usa il renderer (diceva che la vista non porta ancora la corporatura), `suitView`, e l'elenco di `BuildLook`.
- `docs/test-in-gioco/m4p1-pesante-dentro-e-fuori.md`: solo il passo 24, sotto.

### Il secchio (Step 10), provato nel client vero

Il testo nuovo ha i comandi del brief, più due `/execute if block` per leggere l'esito. La checklist dice, alla riga 69, che quel passo è provato nel cloud con i comandi scritti, quindi ho riprovato quelli nuovi su 1.20.1-fabric, in sopravvivenza con il pesante:

- inclinazione 56: la mira è sul blocco `210,-61,-3`, con il contorno; clic destro, nessuna acqua, il secchio resta pieno;
- inclinazione 65,8: la mira è su `210,-61,-2`; clic destro, acqua in 210 −60 −2, secchio vuoto; tolta la sorgente, l'acqua se ne va.

## TDD

**I byte di oggi (Step 1), presi sul codice della BASE.** `./gradlew --console=plain :1.21.1-neoforge:test --tests '*StationViewCodecTest*'`

- Rosso, voluto, con `TODAYS_FULL_VIEW` vuota, per leggere i byte: `roundTripsAFullViewAndTheOpening() FAILED`, `the bytes of the full view ==> expected: <> but was: <3f0573637261703cb4...>`. I sette zeri della vista nuda passavano già.
- Ho riletto i 231 byte con uno script a parte che segue il formato del Javadoc: tutti attribuiti, ogni campo uguale a `fullView()`.
- Verde con la costante copiata: `BUILD SUCCESSFUL`, 6 test su 6, `src/main` identico alla BASE.

**I JUnit nuovi (Step 2 e 3).** `./gradlew --console=plain :1.21.1-neoforge:build`

- Rosso atteso, in compilazione: `18 errors`: 9 volte `method build()`, 4 volte `method previewPxPerBlock()`, 5 volte nessun costruttore di `StationView` a 13 argomenti.
- Rosso anche a tempo di esecuzione, per vedere ogni asserzione fallire per la sua ragione. Con il componente aggiunto ma portato da nessuno, e il pesante a 32: `484 tests completed, 5 failed`.
  - `BuildLookTest.heavyHasTheDrawingNumbersOfTheDesign`: `station preview pixels per block ==> expected: <22.0> but was: <32.0>`
  - `StationLayoutTest.previewCarriesTheBuildOfTheView`: `expected: <HEAVY> but was: <STANDARD>`
  - `StationViewTest.buildTravelsWithTheSelectionAndTheReply`: `from the state ==> expected: <HEAVY> but was: <STANDARD>`; corretta `of`, `after the selection ==> ...`; corretta `withSelection`, `after the reply ==> ...`; corretta `withReply`, verde
  - `StationViewCodecTest.heavyBuildIsFlagBitSix`: `how many bytes differ ==> expected: <1> but was: <0>`
  - `StationViewCodecTest.largestViewStaysWithinItsBudget`: la vista più grande del pesante, riletta, era `STANDARD`
- Verde: stesso comando, `BUILD SUCCESSFUL`, 484 test, 0 falliti, 0 saltati.

**Sette difetti messi apposta e poi tolti** (`mutazioni.txt`), tutti rossi: chi legge ignora il bit; chi scrive non lo mette; il bit 7; il bit 5, già di `free`; la corporatura in un byte in più; nessun controllo del null; la forma a 12 argomenti che vale `HEAVY`.

## Comandi di fine task

Sull'albero del commit:

```
./gradlew ... (le quattro build e i quattro collectJar)   BUILD SUCCESSFUL in 31s
1.20.1-forge 484
1.20.1-fabric 484
1.21.1-fabric 484
1.21.1-neoforge 484
tools/check_sources.sh                 OK sources
tools/check_jars.sh                    OK jars
tools/check_data.sh                    OK data
tools/check_art.sh                     OK art
tools/client/arm_measure.sh --selftest OK arm_measure
tools/client/client_shot.sh --selftest OK passi
tools/run_gametests.sh
OK 1.20.1-forge: 296 test obbligatori passati, nessun avviso fuori elenco
OK 1.20.1-fabric: 296 test obbligatori passati, nessun avviso fuori elenco
OK 1.21.1-fabric: 296 test obbligatori passati, nessun avviso fuori elenco
OK 1.21.1-neoforge: 296 test obbligatori passati, nessun avviso fuori elenco
git diff --stat main -- tools/log_allowlist.txt ':(glob)**/*.mixins.json'   (vuoto)
```

Il cancello e `m4a_shots.sh` sono girati sullo stesso codice del commit. Dopo le corse del cancello è cambiato solo un Javadoc di `BuildLook`; dopo quelle di `m4a_shots.sh` nessun sorgente.

## Revisione del mio diff

- Fuori dai test in mondo, solo il codec, `of`, `withSelection` e `withReply` ricostruiscono una vista: tutti portano la corporatura.
- Il Javadoc di `HEAVY` diceva "il valore più alto" che sta nel ritaglio. Il limite esatto è circa 22,3: ora dice "il numero intero più alto".
- Nessun `if` sul pesante: chi scrive il bit usa uno `switch` esaustivo, chi legge guarda il bit.

## Da sapere

1. **Il margine è sottile: 3 righe dello schermo, 1,5 pixel dell'interfaccia.** Vale per il segnaposto. Se la grafica vera (4p-3) ha una parte più alta dell'elmo, per esempio un'antenna, il cancello va rifatto.
2. Il cancello prova la finestra 960x540 con la scala 2, come vuole il brief. Le altre scale dell'interfaccia non sono provate.
3. Una corporatura persa in `withSelection` durerebbe un tick: la prova solo il JUnit, come dice il brief.
4. Per i Task 10a e 10b: la riga 38 della checklist della 4p-1 ("Cosa non c'è ancora") dice che fino alla 4p-2 la stazione disegna il pesante come il telaio di oggi, a 32. Resta vera così com'è scritta, e il brief mi lasciava solo il passo 24, quindi non l'ho toccata.
5. Resta acceso, inattivo, il demone di Gradle avviato dalle mie build.

## Prove

In `/home/user/exosuits/.superpowers/sdd/2026-12-24-m4p2-fabbricarlo-e-la-stazione/task-1-prove/`:

- `cancello.sh`: lo script usa e getta. Con `CANCELLO_SOLO_CONTROLLI=1` rifà solo le misure e i controlli.
- `<variante>/anteprima-0.png`, `<variante>/anteprima-90.png`, `<variante>/misure.txt`, per le quattro varianti, a 22.
- `anteprima-0-a-32.png` e `misure-a-32.txt`: il controllo negativo su 1.21.1-neoforge.
- `bordi-contro-lo-sfondo.txt`, `guasti.sh`, `guasti.txt`, `mutazioni.txt`, `m4a-verdetti.txt`.
- `secchio/`: script, esiti e due scatti.

Cartella intera di `m4a_shots.sh` su 1.21.1-neoforge, per il task che confronta le sequenze: `<scratchpad>/m4p2/t1/m4a/1.21.1-neoforge`. Accanto ci sono le altre tre varianti; le corse intere del cancello sono in `<scratchpad>/m4p2/t1/cancello/`, i log in `<scratchpad>/m4p2/t1/logs/`.
