# Task 5, "Le regole pure della schermata": rapporto

**Stato: finito.** Commit `2f6c7a9`, "client: le regole della vernice nella schermata della stazione, senza il gioco". Non mandato (lo manda chi coordina).

- Copia di lavoro: `<scratchpad>/m4b2/cloni/regole`, ramo `m4b2-regole`, base `08ffc3c`.
- JUnit 573 → **584** per variante, in mondo **323** → 323: i numeri dell'incarico.
- Prove: `task-5-prove/`.

## 1. Che cosa c'è

**`client/StationTarget`**: che cosa prende il clic in un punto della schermata, con le firme del piano, senza `APPLY` e `SAVE`. I widget di oggi sono nell'ordine di `StationScreen.widgetAt`, poi le due regioni, le sedici tinte e il predefinito nelle loro zone. Il costruttore rifiuta un widget nullo.

**`client/StationPaintRules`**: le dieci regole del piano. Che cosa cambia, quanto costa e se si può lo chiede a `PaintPlan`, le regioni a `PaintRegions`, le tinte a `DyePalette`, la riparazione ai due piani di `StationLayout`. Numero, velo, costo e prova escono dallo stesso `PaintPlan`. La tuta in prova nasce da `new SuitView(pezzi, suit.build(), suit.lit())`.

**`client/StationLayout`**: tutti i rettangoli del piano, compresi quelli dei preset (il Task 9 non ha questo file nella sua lista); `COST_*`, `TEXT_MISSING` (anche in `ALL_COLOURS`), `fitLine`; `colour(…)` visibile nel package. `fitLine` e la seconda riga di `replyLines` tagliano con lo stesso metodo privato, tolto da `replyLines`: il comportamento delle risposte non cambia, e i suoi test sono verdi senza modifiche.

**Testi**: le sette chiavi, in `StationTexts` (anche in `KEYS`) e in `en_us.json`. In `KEYS` stanno dopo `MISSING_TIP`; le ultime due righe della lista non sono toccate, per l'unione con l'altro lavoro (non l'ho provata).

Dove il piano non dice, ho scelto così:

- **un metodo in più, `StationPaintRules.shownTier`** (visibile nel package): il livello che il predefinito mostra. Oggi tutti i livelli hanno gli stessi due colori, quindi un pezzo sbagliato in `tierColour` passerebbe ogni prova. Così la scelta (pezzo scelto, primo montato, Rottame) è provata adesso;
- `veiled` dice vero anche con la cella, uno slot vuoto o "All" senza pezzi, in creativa compresa (§21.4, punto 4);
- `presetNumber` è 6x8, come `numero` in `tools/art/gui_layout.py`: il piano dà solo l'angolo.

## 2. TDD

**Rosso** (passo 2), `./gradlew --console=plain :1.21.1-neoforge:test` con i test scritti e nessuna classe nuova: si ferma `compileTestJava`, 100 errori (il massimo che `javac` scrive), `BUILD FAILED`. Atteso: mancano `StationTarget`, `StationPaintRules` e i rettangoli nuovi. Uscita: `01-rosso-compilazione.txt`.

```
StationTargetTest.java:8: error: package com.toxineren.exoframes.client.StationTarget does not exist
StationPaintRulesTest.java:10: error: package com.toxineren.exoframes.client.StationPaintRules does not exist
```

**Verde**, stesso comando: `BUILD SUCCESSFUL`, 584 test, 0 falliti, 0 saltati (`02-verde-junit-1.21.1-neoforge.txt`). Dopo questa corsa ho aggiunto `shownTier` e ritoccato i Javadoc: il codice finale è quello delle corse del punto 3.

**Ogni prova, rossa per il suo errore.** La compilazione che si ferma non dice se un test vede il suo errore, quindi ho piantato **63 difetti**, uno alla volta: tutti presi. Li ho messi in una copia dei sorgenti, fuori dal clone, con JUnit sulle classi già compilate della stessa base (1.21.1-neoforge), senza Gradle; alla fine la copia era uguale ai sorgenti del clone. Elenco con ogni messaggio: `03-difetti-junit.txt`. Uno per prova:

| Prova | Difetto | Messaggio |
|---|---|---|
| `dyesAreFoundUnderThePointer` | le tinte prese nel riquadro, non nella zona | `at 80.0,87.0 ==> expected: <Optional[StationTarget[widget=DYE, index=0]]> but was: <Optional.empty>` |
| `todaysWidgetsAreFoundWhereTheyWere` | il lucchetto un pixel più largo | `StationTarget[widget=LOCK, index=0] or another widget at 291.0,2.0 ==> expected: <false> but was: <true>` |
| `paintClicksFollowTheTable` | il predefinito manda sempre il numero del primario | `expected: <OptionalInt[80]> but was: <OptionalInt[48]>` |
| `offPaintWidgetsSendNothing` | con la cella le tinte accese | `dye 0 is lit with the cell, free false ==> expected: <true> but was: <false>` |
| `regionFallsBackToPrimaryAndComesBack` | la regione scelta non torna a Primary | `expected: <PRIMARY> but was: <SECONDARY>` |
| `dyeIsLitWhenTheCountCoversTheWholeClick` | la creativa paga | `veil of dye 0, PRIMARY, [0, 0, …], 1 for each region of selection 7 on STANDARD ==> expected: <false> but was: <true>` |
| `trialColoursKeepBuildAndLights` | la tuta in prova dai soli pezzi | `lights of a STANDARD with 0 RE ==> expected: <false> but was: <true>` |
| | la corporatura sempre quella di oggi | `HEAVY with 0 RE ==> expected: <HEAVY> but was: <STANDARD>` |
| `trialColoursTouchOnlyWhatThePlanChanges` | un pezzo in prova sempre integro | `expected: <{HELMET=PieceView[state=1, …` `but was: <{HELMET=PieceView[state=0, …` |
| `costLinesFollowTheTable` | rosso anche con meno lingotti dei bisogni | `red Line[… text=2 … text=2 …] ==> expected: <false> but was: <true>` |
| `costLinesFitTheirRow` | la riga non si taglia | `expected: <Cost: 2368, you have 23...> but was: <Cost: 2368, you have 2368>` |
| `noDyeIsMagentaForTheChecks` | la soglia di prima, 0,45 | `magenta, C74EBD, is magenta for arm_measure.sh ==> expected: <false> but was: <true>` |

**`StationTarget.at` contro `widgetAt`.** Oltre al test, un confronto una volta sola con il testo del metodo di oggi, copiato da `StationScreen`: 1 226 176 punti, uno ogni quarto di pixel, **nessuna differenza** sui widget di oggi (`04-widget-di-prima.txt`).

## 3. Comandi di fine task

Lanciati una volta, prima del commit, sui sorgenti del commit.

| Comando | Esito |
|---|---|
| build e `collectJar` delle quattro varianti | `BUILD SUCCESSFUL in 50s` (`05-build.txt`) |
| conto dei JUnit | 584 su ognuna delle quattro, 0 falliti, 0 saltati (`06-conto-junit.txt`) |
| `check_sources.sh`, `check_jars.sh`, `check_data.sh`, `check_art.sh` | `OK sources`, `OK jars`, `OK data`, `OK art` |
| `arm_measure.sh`, `client_shot.sh`, `measure_lib.sh`, `suit_reference.py`, con `--selftest` | `OK arm_measure`, `OK passi`, `OK measure_lib`, `OK suit_reference: 49 casi` (`08-controlli.txt`) |

`bash tools/run_gametests.sh` (`07-mondo.txt`):

```
OK 1.20.1-forge: 323 test obbligatori passati, nessun avviso fuori elenco
OK 1.20.1-fabric: 323 test obbligatori passati, nessun avviso fuori elenco
OK 1.21.1-fabric: 323 test obbligatori passati, nessun avviso fuori elenco
OK 1.21.1-neoforge: 323 test obbligatori passati, nessun avviso fuori elenco
```

## 4. File

- Nuovi: `client/StationTarget.java`, `client/StationPaintRules.java`, `test/client/StationTargetTest.java` (2 prove), `test/client/StationPaintRulesTest.java` (8).
- Cambiati: `client/StationLayout.java`, `station/StationTexts.java`, `lang/en_us.json`, `test/client/StationLayoutTest.java` (1 prova nuova; due di prima guardano anche i rettangoli nuovi: grandezza contro i disegni, righe dei preset).

## 5. Autorevisione

- Riletto il diff contro §21.4, §21.7, §21.8 e §21.10: nessuna differenza trovata.
- Gli avanzamenti del font scritti nel test li ho misurati dal font dei jar del client 1.20.1 e 1.21.1: sono uguali, e danno 29, 35 e 47 come dice il piano. La riga inglese più lunga, "Cost: 384, you have 2368", è di 126 pixel esatti: non ne avanza neanche uno.
- `tooltip` non usa `chosen`: il parametro è nella firma del piano, e il Javadoc lo dice.

## 6. Da sapere per chi viene dopo

- Nessuna schermata chiama ancora queste regole: nel gioco non cambia nulla, e non ho fatto prove nel client vero.
- `repairCost` dà solo la seconda riga: il nome del materiale lo mette chi disegna.
- Con la cella `region` dice Primary, ma le due regioni sono spente: per il disegno si guarda prima `regionOn`.
- `StationLayoutTest.RESERVED_4B` e `GuiMapTest.BACKGROUND_ONLY` elencano ancora regioni, tavolozza, predefinito e preset: li tolgono i Task 6 e 9, che li disegnano.
- `docs/compat.md` non nomina ancora le due classi. Nulla di ciò che dice è diventato falso.
- `graphify-out/` è indietro rispetto a questo commit.

Nessun dubbio aperto.
