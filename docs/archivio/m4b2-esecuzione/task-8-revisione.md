### Spec Compliance

- ✅ Conforme. Controllati sul diff (righe dei file a `c6982a6`; `G` = `src/main/java/com/toxineren/exoframes`):
  - `applyPreset` è `carryOut` con `PaintPlan.preset` e `presetDyesPerRegion` (`G/station/StationPaint.java:70`); un solo `updatePlaced`, tinte prese solo dopo il successo, gratis da `instabuild` (strada di `carryOut`, invariata).
  - `savePreset` usa `PaintPlan.mounted` e `Compat.presets().save`, `REFUSED` muto senza pezzi o in sola lettura, suono `PRESET_SAVED`, nessun `updatePlaced` né `refreshView` (`G/station/StationPaint.java:87`).
  - `info` porta i preset del giocatore e la sola lettura (`G/station/StationPaint.java:40`).
  - `press`: `switch` con tutti i casi, senza `default`; `handled` rimosso (`G/station/StationActions.java:146-148`).
  - `NOT_A_DYE` risponde `not_a_dye` e dà `REFUSED` (`G/station/StationPaint.java:125`); testo identico a quello di design §21.8; chiave in `en_us.json` e in `StationTexts.KEYS`.
  - `FrameSounds.PRESET_SAVED` = `BOOK_PAGE_TURN`, `PLAYERS`; Javadoc di `StationAction`; `docs/compat.md`; `refusePresets` sul modello di `refusePlacedUpdates`, senza log.
  - Dodici test nuovi, con i nomi di RP§2.3 più `readOnlyPresetsAreClosed`; `slotsWithoutAPairOrAPieceStay` comprende il preset del pesante sul telaio di oggi, con il secondario delle gambe non pagato e invariato.
  - Le tre cose rimaste dal file dei preset e il prezzo `presetDyesPerRegion` con le chiavi a 2 e 3 (richieste dall'incarico) ci sono.
  - File del diff: i 13 dichiarati. Il resto (`PresetSavedData`, `GameTestKit`, `PresetSavedDataTest`) è richiesto dall'incarico o serve a `refusePresets`. Nulla di troppo.
- ⚠️ Non verificabile dal diff:
  - `graphify-out/` e `docs/memoria/`: il pacchetto di revisione esclude il grafo e i commit di chi coordina; chi coordina controlli che `c6982a6` non li tocchi.
  - Come sta `not_a_dye` nella riga dei costi (`COST_WIDTH` 126): da vedere nel client vero con la schermata dei task successivi.

### Strengths

- La strada della vernice è riusata intera: il codice nuovo sul server è di poche righe e nessuna regola di `PaintPlan` è duplicata.
- `write` guarda `readOnlyTag` e non `readOnly()` (`G/compat/impl/PresetSavedData.java:367`): un salvataggio a rifiuto aperto non lancia, ed è provato in JUnit, anche con il ritorno dei preset dopo la chiusura.
- I test guardano comportamento vero: registro ed entità insieme, tinte rimaste, risposta, suoni, preset sul server. `tierColoursInAPresetAreFree` usa il pesante e vede l'errore di corporatura.
- Il controllo dei byte in `assertNothingWritten` ora può fallire (file dal nome corto, `tryDetectVersion`).
- Le prove in `task-8-prove/` riportano 584 JUnit per variante (0 saltati, falliti, errori) e quattro righe `OK` da 353.
- Il chiamare `forgetPresets` a ogni pulizia del banco non sporca il dato di chi non ha preset: `savePreset` torna prima di `setDirty` se nulla cambia.
- La vista chiede i preset a ogni tick senza riletture del disco: `orRecovered` agisce solo con `notRead`.

### Issues

#### Critical (Must Fix)

Nessuno.

#### Important (Should Fix)

Nessuno.

#### Minor (Nice to Have)

- `G/station/StationMenu.java:328-329`: il Javadoc di `clickMenuButton` dice che dà vero "per un telaio cambiato", ma con `DONE` di `savePreset` dà vero anche se il telaio non cambia. Ora è falso in parte (l'implementatore lo segnala e non l'ha toccato, perché fuori elenco). Aggiungere "o un preset salvato".
- `G/gametest/PresetGameTests.java:721` ripete alla lettera `giveDyes` di `G/gametest/PaintGameTests.java:760-763`, e `assertAfter` (`PresetGameTests.java:759`) è quasi uguale a quello di `PaintGameTests.java:791`. Si possono portare in `GameTestKit` quando si tocca `PaintGameTests`.

### Assessment

**Task quality:** Approved

**Reasoning:** I sei pulsanti e la vista fanno quanto chiedono il brief e design §21.5 e §21.3, con dodici prove in mondo che controllano stato, tinte, risposte e suoni. Restano solo due note di poco conto; nessuna prova è stata rieseguita, perché la lettura non ha sollevato dubbi.
