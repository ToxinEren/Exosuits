# Task 4, "Dipingere sul server": rapporto

**Stato: finito.** Commit `a43f613`, "station: dipingere alla stazione, pagando una tinta per ogni regione che cambia". Non mandato (lo manda chi coordina).

- Copia di lavoro: `<scratchpad>/m4b2/cloni/server`, ramo `m4b2-server`, base `08ffc3c`.
- JUnit **573** per variante, come prima; in mondo 323 → **341**: i numeri dell'incarico.
- Prove (uscite dei comandi, senza le righe dell'ambiente): `task-4-prove/`.

## 1. Che cosa c'è

**I pulsanti 32-48 e 64-80 dipingono** (`StationActions.press`, quattro casi nuovi). `handled` tiene fuori solo `APPLY_PRESET` e `SAVE_PRESET`.

**`StationPaint.paint`** fa il piano con `PaintPlan` sullo stato appena letto dal registro. **`StationPaint.carryOut`** lo esegue nell'ordine di design §21.3, punto 7:

1. nulla da cambiare: `REFUSED`, senza risposta;
2. tinte che mancano: `REFUSED`, risposta `missing` con il totale che vuole il clic e la prima tinta che manca;
3. un solo `updatePlaced`, con `Colors.over`, che lascia le decalcomanie; se il registro rifiuta, `FAILED` (la risposta la scrive `press`);
4. le tinte, voce per voce, salvo con `instabuild`;
5. `refreshView`, un suono `PAINT`, `DONE` senza risposta.

`NOT_A_DYE` è un `IllegalStateException`, e il Javadoc dice perché.

**Il resto**: `DyeStacks.take` e `nameArg`; `FrameSounds.Sound.PAINT` (`DYE_USE`, `PLAYERS`) e la sua riga nella tabella; "You need: %s × %s" in `message…station.missing`; i Javadoc dell'elenco; in `docs/compat.md` la voce "Verniciare" e i ritocchi a "I pulsanti" e "La vista del telaio".

**Chi controllava il testo vecchio "You need: %s %s"**: nessuno. I JUnit e i test in mondo guardano la chiave e gli argomenti, `tools/` non lo nomina.

**Il Javadoc di `GameTestKit`** dice chi usa che cosa dopo questi test. Ho aggiunto all'elenco delle classi anche `PresetGameTests`, che mancava.

Dove il piano non dice, ho scelto così:

- `Sound.PAINT` è entrato prima della corsa rossa, perché i test lo nominano e senza non si compila;
- `tierColourIsFree` preme anche l'80, al tick dopo: con il solo 48 nessuno vedrebbe i due scambiati;
- `allPiecesPayOnlyTheRegionsThatChange` ha **un controllo in più**: al tick dopo, con 2 e 3 tinte per regione nella config, il 75 prende otto blu. Senza, un clic che costasse quanto un preset resterebbe verde in ogni prova, perché le due chiavi valgono 1. Si scosta da RP§1.5 come il controllo dei costi del Task 3, con le stesse cautele: le chiavi si cambiano e si rimettono nello stesso corpo sincrono.

## 2. TDD

### 2.1 Rosso

`bash tools/run_gametests.sh 1.21.1-neoforge`, con i diciotto test e la sola costante `PAINT`: `FAIL`, `18 required tests failed`. Cadono i diciotto nuovi e nessun altro, tutti con `IGNORED` al posto dell'esito, perché nessun pulsante della vernice aveva un gestore. Uscita: `01-rosso-in-mondo.txt`.

```
one_dye_paints_one_region_of_one_piece: button 37 of test-mock-player gave IGNORED, expected DONE
all_is_all_or_nothing: button 37 of test-mock-player gave IGNORED, expected REFUSED
refused_write_takes_no_dyes: 37 with the write refused gave IGNORED
```

### 2.2 Verde

Lo stesso comando con il codice scritto (`02-verde-in-mondo.txt`):

- **prima corsa: uno rosso**, `legsSecondaryFollowsTheBuild`, per un errore della prova e non del codice. Il test toglieva il telaio di oggi un tick prima di aprire il menu sul pesante; in quel tick il menu, ancora aperto, si chiudeva con il suo messaggio `frame_gone`, e la prova vuole che nessun messaggio arrivi. Adesso il telaio si toglie nello stesso tick in cui si apre l'altro menu;
- **seconda corsa**: `OK 1.21.1-neoforge: 341 test obbligatori passati, nessun avviso fuori elenco`.

Il controllo in più sui costi è venuto dopo: il suo rosso è il difetto "costo dei preset" qui sotto, il suo verde le quattro corse di §3.

### 2.3 Ogni prova, rossa per il suo errore

`IGNORED` non dice se un test vede davvero il suo errore. Ho piantato **29 difetti, uno alla volta**, su 1.21.1-neoforge: ognuno è stato visto dal test che doveva vederlo, e ogni volta le impronte dei file sono tornate quelle di prima. Elenco intero, con gli altri test che cadono insieme: `03-difetti-in-mondo.txt`.

| Test | Difetto | Che cosa dice |
|---|---|---|
| `oneDyePaintsOneRegionOfOnePiece` | senza `refreshView`; tinte non prese | `primary=8439583 in the record and primary=-1 on the entity`; `has 3 minecraft:lime_dye, expected 2` |
| `secondaryPaintsOnlyTheSecondary` | le due regioni scambiate | il torso ha `primary=3949738, secondary=-1` |
| `allPiecesPayOnlyTheRegionsThatChange` | un suono per pezzo; il costo dei preset; una regione uguale ripagata | `[PAINT, PAINT, PAINT, PAINT], expected [PAINT]`; `button 75 gave REFUSED, expected DONE`; `has 0 ..., expected 2` |
| `allIsAllOrNothing` | la risposta con quante ne mancano; il nome già scritto; si dipinge lo stesso | `text=1` e non 6; `text=lime, translatable=false`; `gave DONE, expected REFUSED` |
| `sameColourCostsNothing` | una regione uguale ripagata; una risposta quando non c'è nulla da cambiare | `gave DONE, expected REFUSED`; `the reply is ... not_needed, expected Optional.empty` |
| `tierColourIsFree` | 48 e 80 scambiati | dopo il 48 manca il secondario e non il primario |
| `legsSecondaryFollowsTheBuild` | corporatura sempre di oggi; sempre pesante | `LEFT_LEG has ... secondary=-1`; `button 69 gave DONE, expected REFUSED` |
| `dyesArePaidHotbarInventoryOffhandNeverCursor` | il cursore contato; le rinominate ignorate | `button 69 gave DONE, expected REFUSED`; `button 37 gave REFUSED, expected DONE` |
| `creativePaintsForFree` | in creativa si paga; `isCreative()` | `in creative ... has 1, expected 2`; `in survival ... has 2, expected 1` |
| `pieceRemovedByAnotherIsNotPainted` | al suo posto il primo pezzo montato; il piano dalla vista del menu | `gave DONE, expected REFUSED`; `no piece mounted in HELMET` |
| `refusedWriteTakesNoDyes` | le tinte prese prima della scrittura | `has 2 minecraft:lime_dye, expected 3` |
| `twoMenusPaintingOneFramePayOnce` | il piano dalla vista del menu | `gave DONE, expected REFUSED` |
| `paintingTakesTheWriteTurn` | il 32-47 non prende il turno | `button 43 gave DONE, expected THROTTLED` |
| `decalsSurvivePainting` | le decalcomanie tolte | `the decals [] in the record and [] on the entity` |
| `brokenPieceIsPainted` | un pezzo rotto non si dipinge; dipingere ripara | `gave REFUSED, expected DONE`; `{HELMET=1}, expected {HELMET=0}` |
| `paintedPieceKeepsItsColoursOffTheFrame` | i colori persi smontando; persi montando | l'elmo smontato, e poi quello sul pesante, hanno `-1` e `-1` |
| `paintedFrameKeepsItsColoursWhenWorn` | la tuta senza colori; i colori persi all'uscita | `worn, the frame has the colors ...`; `after A left the frame ... primary=-1` |
| `anotherPlayersPaintReachesTheView` | la vista non parte se cambiano i colori | `the menu of A has sent 0 views` |

## 3. I comandi di fine task

Tutti sul codice del commit: l'impronta di `src`, `docs` e `tools` è la stessa prima della build, dopo i test in mondo e dopo il commit (`de23af974331c830`).

| Comando | Risultato | Uscita |
|---|---|---|
| `./gradlew ... build` e `collectJar` delle quattro varianti | `BUILD SUCCESSFUL in 50s` | `04-build-e-conto.txt` |
| conto dei JUnit | 1.20.1-forge **573**, 1.20.1-fabric **573**, 1.21.1-fabric **573**, 1.21.1-neoforge **573**; saltati, falliti ed errori 0 | `04-build-e-conto.txt` |
| `tools/check_sources.sh` | `OK sources` | `05-controlli.txt` |
| `tools/check_jars.sh` | `OK jars` | `05-controlli.txt` |
| `tools/check_data.sh` | `OK data` | `05-controlli.txt` |
| `tools/check_art.sh` | `OK art` | `05-controlli.txt` |
| `tools/client/arm_measure.sh --selftest` | `OK arm_measure` | `05-controlli.txt` |
| `tools/client/client_shot.sh --selftest` | `OK passi` | `05-controlli.txt` |
| `tools/client/measure_lib.sh --selftest` | `OK measure_lib` | `05-controlli.txt` |
| `tools/client/suit_reference.py --selftest` | `OK suit_reference: 49 casi` | `05-controlli.txt` |
| `tools/run_gametests.sh` | le quattro righe qui sotto | `06-in-mondo.txt` |

```
OK 1.20.1-forge: 341 test obbligatori passati, nessun avviso fuori elenco
OK 1.20.1-fabric: 341 test obbligatori passati, nessun avviso fuori elenco
OK 1.21.1-fabric: 341 test obbligatori passati, nessun avviso fuori elenco
OK 1.21.1-neoforge: 341 test obbligatori passati, nessun avviso fuori elenco
```

`tools/log_allowlist.txt` non è cambiato.

## 4. Autorevisione

Ho riletto tutto il diff. Che cosa ho corretto:

- il test delle gambe (§2.2);
- il costo del clic, che nessuna prova distingueva da quello di un preset (§1);
- alcune righe oltre i 120 caratteri, e il paragrafo di `GameTestKit`, che era andato a capo male.

Che cosa **non** ho provato:

- **il ramo `NOT_A_DYE`** non lo esegue nessun test: oggi nessun pulsante ci arriva;
- **un clic che paga due tinte diverse**: può nascere solo da un preset. `carryOut` prende già una voce del costo alla volta, ma nei miei test la voce è sempre una: lo devono provare i test dei preset;
- **il costo a 0** nella config, in mondo: che il piano non abbia voci lo prova `PaintPlanTest`;
- **l'ordine fra barra, inventario e seconda mano** con le tinte: il mio test ha una tinta per posto e le prende tutte. L'ordine è quello di `Payment.take`, provato da `paymentTakesHotbarThenInventoryThenOffhand`;
- **i difetti piantati** girano solo su 1.21.1-neoforge. In questo task non c'è codice diverso fra le versioni, e senza difetti i test girano su tutte e quattro;
- **nessuna corsa con il client vero**: il piano qui non la chiede, e la schermata non preme ancora questi pulsanti.

## 5. File (10)

`station/StationPaint.java`, `station/DyeStacks.java`, `station/StationActions.java`, `station/StationTexts.java`, `core/station/StationAction.java`, `frame/FrameSounds.java`, `lang/en_us.json`, `gametest/PaintGameTests.java`, `gametest/GameTestKit.java` (solo il Javadoc), `docs/compat.md`. Nessuno fuori dall'elenco del brief e dell'incarico.

## 6. Da sapere

1. **I due testi `missing` per ora sono diversi.** La risposta dice "You need: 1 × Iron Ingot", il suggerimento della schermata (`gui…station.missing`) ancora "You need: 1 Iron Ingot". Lo cambia il Task 6.
2. **La fusione con il ramo della schermata è pulita.** L'ho provata in un archivio a parte, senza toccare le due copie: `m4b2-server` (`a43f613`) con `m4b2-regole` (`2f6c7a9`), nessun conflitto, nemmeno in `StationTexts.java` e `en_us.json`. Il codice fuso non l'ho compilato.
3. **Per i preset (Task 8)**: in `carryOut` il caso `NOT_A_DYE` diventa la risposta `not_a_dye` con `REFUSED`, e cambia il secondo punto del suo Javadoc; in `StationActions` vanno via `handled` e il `default`, e le due frasi del Javadoc che dicono "che questa parte non fa ancora".
4. **Il controllo in più sui costi** (§1), se non va bene, si toglie da solo: è il blocco `bench.last(1, ...)` di `allPiecesPayOnlyTheRegionsThatChange`.
5. **Documenti del Task 12, non toccati**, che hanno ancora il testo vecchio: la checklist `docs/test-in-gioco/m4b1-riparare.md` (righe 32, 135 e 142) e la tabella di design §19.3 (riga 844). `README.md` dice ancora 318 test in mondo.
6. **Il grafo del codice è indietro**: non conosce `StationPaint`, `DyeStacks` e `PaintGameTests`. Non l'ho aggiornato, come vuole la regola.
