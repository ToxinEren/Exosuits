# Task 8, "Salvare e applicare sul server": rapporto

**Stato: finito.** Commit `c6982a6`, "station: salvare e applicare i preset di colori". Non mandato (lo manda chi coordina).

- Copia di lavoro: `<scratchpad>/m4b2/cloni/preset-server`, ramo `m4b2-preset-server`, base `dec21ee`.
- JUnit **584** per variante, come prima; in mondo 341 → **353**: i numeri dell'incarico.
- Prove (uscite dei comandi, senza le righe dell'ambiente): `task-8-prove/`.

## 1. Che cosa c'è

**I pulsanti 96-98 applicano e 100-102 salvano** (`StationActions.press`). `handled` e il `default` non ci sono più: il `switch` ha tutti i casi, e i tre delle scelte, che tornano prima, lanciano.

- **`StationPaint.applyPreset`** è `carryOut` con `PaintPlan.preset` e `station.presetDyesPerRegion`. I preset sono di chi preme, non del proprietario del telaio.
- **`StationPaint.savePreset`** mette `PaintPlan.mounted(stato)` al posto di tutto il preset di prima. Senza pezzi, o se `Compat.presets().save` dà falso, `REFUSED`; altrimenti il suono `PRESET_SAVED` (`BOOK_PAGE_TURN`, `PLAYERS`) nel punto del telaio e `DONE`. Mai una risposta, nessun `updatePlaced`, nessun `refreshView`.
- **`StationPaint.info`** porta i preset veri del giocatore e il segno della sola lettura.
- **`carryOut`**: `NOT_A_DYE` non lancia più. Risponde `not_a_dye` ("The preset has a color no dye makes") e dà `REFUSED`; in creativa si applica.

**La sola lettura per i test**: `GameTests.refusePresets(server)`, un contatore in `PresetSavedData` che `readOnly()` guarda. `write` guarda il tag da tenere e non `readOnly()`, così un salvataggio a rifiuto aperto non lancia; `isDirty` è falso finché il rifiuto è aperto, e dopo il dato è ancora da salvare. Nessuna riga di log. La chiusura "una volta sola" è ora un aiuto comune ai due rifiuti (`GameTestsImpl.refusal`).

**Le tre cose rimaste dal file dei preset:**

1. `PresetSavedDataTest.assertNothingWritten` salva lo stesso dato anche su un file dal nome corto, che c'è già con la sua copia: tutti e due restano uguali byte per byte.
2. `damagedPresetFileFollowsTheDecision` controlla che il file ci sia di nuovo dopo la prima e dopo la terza lettura (l'aiuto `assertKeptAside` ora si chiama `assertReplaced` e guarda le due cose insieme).
3. Il Javadoc di `GameTestKit` dice che cosa prova `PresetGameTests` e quali aiuti usa (nell'elenco delle classi c'era già, per il solo file); `docs/compat.md` non dice più che nessuno chiama `Compat.presets()`.

**Documenti e Javadoc**: in `docs/compat.md` la voce nuova "I preset di colori", `refusePresets` fra gli aiuti dei test e i ritocchi a "I pulsanti", "La vista del telaio" e `PresetAccess`; i Javadoc di `StationActions`, `StationAction`, `StationPaint` e `FrameSounds`.

Dove il piano non dice, ho scelto così:

- **La pulizia del banco svuota i preset dei suoi giocatori** (`GameTestKit.forgetPresets`, che usa anche `presetsAreReadBack`): stanno nel dato del mondo, comune a tutti i test.
- **Gli aiuti di `PresetGameTests` sono suoi** (`suit`, `onStation`, `assertPieces`, `keep`, `missing`), fatti su quelli del kit. `PaintGameTests` non è fra i file del task e non l'ho toccato.
- **Tre controlli in più**, ognuno per un errore che altrimenti nessuno vedrebbe:
  - `savingIsFreeAndTravelsInTheView`: il 96 nello stesso tick del 100 dà `THROTTLED`, cioè salvare e applicare prendono il turno di scrittura;
  - `tierColoursInAPresetAreFree`: il telaio dipinto è un pesante, con il secondario di una gamba. Senza, un'azione che usasse sempre la corporatura di oggi resterebbe verde ovunque;
  - `refusedWriteKeepsDyes`: con il registro che rifiuta, il 100 riesce lo stesso, perché salvare non scrive nel registro.

## 2. TDD

### 2.1 Rosso

`bash tools/run_gametests.sh 1.21.1-neoforge`, con i dodici test e solo ciò che serve a compilarli (il suono, la chiave del testo, `refusePresets`): `FAIL`, `12 required tests failed` su 353. Cadono i dodici nuovi e nessun altro, tutti con `IGNORED` al posto dell'esito, perché nessun pulsante dei preset aveva un gestore. Uscita: `01-rosso-in-mondo.txt`.

```
saving_is_free_and_travels_in_the_view: button 100 of test-mock-player gave IGNORED, expected DONE
applying_is_all_or_nothing: button 98 of test-mock-player gave IGNORED, expected REFUSED
read_only_presets_are_closed: with the presets read-only 96 gave IGNORED and 100 gave IGNORED
```

### 2.2 Verde

Lo stesso comando con le due azioni, alla prima corsa: `OK 1.21.1-neoforge: 353 test obbligatori passati, nessun avviso fuori elenco` (`02-verde-in-mondo.txt`).

I tre controlli in più di §1 e quello sul file rimesso al suo posto sono venuti dopo: il loro rosso è fra i difetti qui sotto, il loro verde le quattro corse di §3.

### 2.3 Ogni prova, rossa per il suo errore

`IGNORED` non dice se un test vede davvero il suo errore. Ho piantato **35 difetti, uno alla volta**, su 1.21.1-neoforge: ognuno è stato visto da ogni test che doveva vederlo, e ogni volta l'impronta dei file è tornata quella di prima. Elenco intero, con gli altri test che cadono insieme: `03-difetti.txt`.

| Test | Difetto | Che cosa dice |
|---|---|---|
| `savingIsFreeAndTravelsInTheView` | salvare prende una tinta | `after 100 test-mock-player has 2 minecraft:lime_dye, expected 3` |
| | salvare, o applicare, non prende il turno di scrittura | `button 96 of test-mock-player gave REFUSED, expected THROTTLED` |
| | salvare suona come dipingere | `the sounds are [PAINT], expected [PRESET_SAVED]` |
| | la vista porta sempre preset vuoti (com'era prima) | `a tick after 100 the menu has sent 0 views` |
| `savingReplacesTheOldPreset` | i colori nuovi si aggiungono a quelli di prima | `after the second 101 the presets … TORSO=Colors[…]` |
| `bareFrameDoesNotSave` | un telaio senza pezzi si salva | `button 100 … gave DONE, expected REFUSED` |
| | dice di no, ma svuota il preset di prima | `after 100 on a bare frame the presets … are [ColorPreset[slots={}], …` |
| `applyingPaysEachDyeOnce` | si paga solo la prima tinta | `has 9 minecraft:blue_dye, expected 5` |
| | si paga il prezzo della vernice | `after 97, three dyes for each region … has 2 minecraft:lime_dye, expected 1` |
| | un suono per pezzo | `the sounds are [PAINT, PAINT, PAINT, PAINT, PAINT, PAINT], expected [PAINT]` |
| `applyingIsAllOrNothing` | si dipinge anche se le tinte mancano | `button 98 … gave DONE, expected REFUSED` |
| | la risposta dice quante ne mancano | `ReplyArg[text=1 …` al posto di `4` |
| | la risposta nomina l'ultima tinta del costo | `text=4 … blue_dye` al posto di `6` e il lime |
| `slotsWithoutAPairOrAPieceStay` | la corporatura è sempre il pesante | `button 98 … gave REFUSED, expected DONE` |
| `tierColoursInAPresetAreFree` | la corporatura è sempre quella di oggi (**lo vede solo questo**) | `the piece in RIGHT_LEG has Colors[primary=-1, secondary=8439583]` |
| | salvare salta i pezzi mai dipinti | `button 100 … gave REFUSED, expected DONE` |
| `colourNoDyeMakesRefusesThePreset` | il codice di prima, che lancia | `a color no dye makes: PaintPlan[…]` |
| | `REFUSED` senza risposta | `the reply … is Optional.empty, expected … not_a_dye` |
| | in creativa si paga | `button 96 … gave REFUSED, expected DONE` |
| `emptyPresetDoesNothing` | il 97 applica il preset 1 | `button 97 … gave DONE, expected REFUSED` |
| | una risposta dove si deve tacere | `the reply … not_needed …, expected Optional.empty` |
| `presetsBelongToThePlayer` | applicare usa i preset del proprietario del telaio | `button 97 … gave DONE, expected REFUSED` |
| | salvare scrive in quelli del proprietario | `after the 101 of B the presets … are [ColorPreset[slots={}], …` |
| | la vista porta i preset di un altro | `B sees the presets … and has saved none` |
| `refusedWriteKeepsDyes` | le tinte si prendono prima della scrittura | `has 1 minecraft:lime_dye, expected 7` |
| | salvare passa anche dal registro dei telai | `100 with the write refused gave FAILED` |
| `readOnlyPresetsAreClosed` | il falso di `save` non conta | `96 gave REFUSED and 100 gave DONE` |
| | la vista non ha il segno | `an opening view carries … presetsReadOnly=false` |
| | chiudere il rifiuto non lo toglie | `with the presets writable again … presetsReadOnly=true` |
| `damagedPresetFileFollowsTheDecision` | senza `storage.set` | `the first save after the recovery did not put a preset file back` |
| JUnit `bothDamagedFollowsTheDecision` | senza la guardia in `isDirty` | `read-only presets were written over a file ==> array lengths differ, expected: <192> but was: <70>` |
| JUnit `readOnlyRefusesToSave` | `write` guarda `readOnly()` | `NullPointerException: … "this.readOnlyTag" is null` |
| | un rifiuto aperto non mette in sola lettura | `expected: <true> but was: <false>` |

Il confronto dei byte del punto 1 può fallire solo perché il test chiama `SharedConstants.tryDetectVersion()`: senza la versione del gioco un salvataggio lancia prima di scrivere. La chiamata va sulle quattro varianti senza bootstrap, e ho corretto i due commenti del test che dicevano il contrario.

La prima corsa dei difetti l'ho fermata io mentre aspettava il posto, per farne quattro per turno invece di uno. Il difetto già piantato l'ho tolto a mano, e il `git diff` è tornato identico a quello di prima.

## 3. I comandi di fine task

Sul contenuto che sta nel commit: l'impronta di `src`, `docs` e `tools` è `eee644ce790f4c26` prima della build, dopo i test in mondo e dopo il commit.

| Comando | Esito |
|---|---|
| le quattro `build` e i quattro `collectJar` | `BUILD SUCCESSFUL` |
| JUnit | 584, 584, 584, 584; nessuno saltato (`04-build-e-conto.txt`) |
| `check_sources.sh`, `check_jars.sh`, `check_data.sh`, `check_art.sh` | `OK sources`, `OK jars`, `OK data`, `OK art` |
| `arm_measure`, `client_shot`, `measure_lib`, `suit_reference` con `--selftest` | `OK arm_measure`, `OK passi`, `OK measure_lib`, `OK suit_reference` (`05-controlli.txt`) |
| `tools/run_gametests.sh` | qui sotto (`06-in-mondo.txt`) |

```
OK 1.20.1-forge: 353 test obbligatori passati, nessun avviso fuori elenco
OK 1.20.1-fabric: 353 test obbligatori passati, nessun avviso fuori elenco
OK 1.21.1-fabric: 353 test obbligatori passati, nessun avviso fuori elenco
OK 1.21.1-neoforge: 353 test obbligatori passati, nessun avviso fuori elenco
```

## 4. Autorevisione

Riletto tutto il diff contro il brief, l'incarico e i vincoli del piano: nessun problema aperto.

- `tools/log_allowlist.txt` non è cambiato, e nessuna condizione di Stonecutter è nuova.
- Applicare fa un solo `updatePlaced`, perché passa da `carryOut`; salvare non ne fa.
- La lista dei preset nella vista è quella immutabile di `PresetSavedData`: un preset salvato ne fa un'altra.

**Non ho provato:**

- il client vero e il server dedicato. Se il testo di `not_a_dye` sta nella riga dei costi non l'ho misurato: l'ho preso com'è dal design (§21.8);
- che `PRESET_SAVED` suoni davvero la pagina di un libro: i test registrano il nome del suono, non l'evento del gioco;
- quante volte un clic scrive nel registro: nessun test le conta;
- un salvataggio automatico del server con il rifiuto aperto: che `write` non lanci lo prova solo il JUnit;
- i difetti sulle altre tre varianti: li ho piantati solo su 1.21.1-neoforge.

## 5. File (13)

`docs/compat.md`; in `src/main/java/com/toxineren/exoframes/`: `compat/GameTests.java`, `compat/impl/GameTestsImpl.java`, `compat/impl/PresetSavedData.java`, `core/station/StationAction.java`, `frame/FrameSounds.java`, `gametest/GameTestKit.java`, `gametest/PresetGameTests.java`, `station/StationActions.java`, `station/StationPaint.java`, `station/StationTexts.java`; `src/main/resources/assets/redstone_exoframes/lang/en_us.json`; `src/test/java/com/toxineren/exoframes/compat/impl/PresetSavedDataTest.java`.

## 6. Da sapere

- **Unire con il task della tavolozza.** In `StationTexts` ho aggiunto `NOT_A_DYE` dopo `MISSING` e in fondo a `KEYS`: se anche l'altro ramo allunga `KEYS`, lì c'è un conflitto da una riga. In `en_us.json` la chiave sta dopo `message…station.missing`. In `docs/compat.md` ho toccato le voci "Preset di colori" di `GameTests`, "Uso" di `PresetAccess`, "I pulsanti" e "La vista del telaio", e ho aggiunto "I preset di colori" dopo "Verniciare".
- **Un Javadoc fuori dal mio elenco è un po' indietro**: `StationMenu.clickMenuButton` dice che dà vero "per un telaio cambiato", e ora lo dà anche per un preset salvato. Non l'ho toccato.
- **`storage.set` ora la vedono in quattordici**, non solo il controllo nuovo: anche in un mondo senza file il dato passa da lì, e senza quella riga nessun preset salvato si ritrova.
- **Il grafo del codice è indietro** rispetto a questo commit: non ho lanciato `graphify update .`.
