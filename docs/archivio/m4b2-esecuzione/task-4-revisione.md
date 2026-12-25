### Spec Compliance

- ✅ Spec compliant (diff `08ffc3c..a43f613`).
  - File: i dieci del diff sono quelli del brief e dell'incarico (`GameTestKit.java` solo Javadoc); ognuno di quelli elencati nel brief ha il suo hunk; `NbtKeys`, `tools/`, classi di disegno, `graphify-out/` e `docs/memoria/` non compaiono.
  - `StationPaint.carryOut` segue design §21.3 punto 7: nulla da cambiare muto, `missing` con il totale del clic e la prima tinta, un solo `updatePlaced` con `Colors.over`, tinte prese solo dopo il successo, `instabuild`, `refreshView`, un solo suono `PAINT`, `DONE` senza risposta. `NOT_A_DYE` come `IllegalStateException` con Javadoc, come chiede l'incarico.
  - Pulsanti 32-48 e 64-80 smistati in `StationActions.press`; `handled` esclude solo `APPLY_PRESET` e `SAVE_PRESET`; `FAILED` resta scritto da `press`.
  - `DyeStacks.take` e `nameArg`, `Sound.PAINT` (`DYE_USE`, `PLAYERS`, come la tabella di design §5.17), testo "You need: %s × %s" nel file di lingua, Javadoc di `StationAction` e di `GameTestKit`, `docs/compat.md`.
  - Diciotto test, gli stessi della tabella RP §2.2 con le attese lette lì; le tre aggiunte del brief ci sono (`sameColourCostsNothing` ripete al tick dopo, `allIsAllOrNothing` vuole `"6"` e la chiave della lime, `paintingTakesTheWriteTurn` conta dopo il secondo pulsante).
  - Conti: 573 JUnit per variante e quattro righe "341" nelle uscite `04-build-e-conto.txt` e `06-in-mondo.txt`, con l'impronta uguale al commit; 341 è il numero dell'incarico (il 338 del brief non conta `PresetGameTests`).
  - Il controllo in più sui costi in `allPiecesPayOnlyTheRegionsThatChange` (chiavi 2 e 3, rimesse in `finally` nello stesso corpo sincrono) è dichiarato e copre un difetto reale: non è un extra da togliere.
- ⚠️ Non verificabile dal diff (nulla da correggere in questo task):
  - `gui.redstone_exoframes.station.missing` in `en_us.json:107` dice ancora "You need: %s %s": lo cambia il Task 6, da controllare lì.
  - Il testo vecchio resta nella checklist `docs/test-in-gioco/m4b1-riparare.md` e nella tabella di design §19.3 (secondo il rapporto): Task 12.
  - Un clic che paga due tinte diverse (più voci in `plan.costs()`) e la scelta della prima mancante fra due non sono raggiungibili dai pulsanti di questo task: li devono provare i test dei preset (Task 8), insieme al ramo `NOT_A_DYE`.

Controlli fuori dal diff, per rischio nominato:
- Piano e creativa (il colore del livello scambiato per "nessuna tinta", conti non validi): letti `core/station/PaintPlan.java` e `Colors.java`. `towards` esclude `UNPAINTED` da `notADye` e dai costi; `check` riceve sempre sedici conti; `over` tiene le decalcomanie; gli slot di `after` vengono solo dai pezzi montati, quindi la lambda di `updatePlaced` non trova slot vuoti.
- Pagamento (cursore, ordine, seconda mano non aggiornata sul client): letto `frame/Payment.java`, `take` e `countBy` usano la stessa lista `payable` e `take` manda già il posto della seconda mano.
- Test che passerebbero a vuoto: letti in `GameTestKit` `assertColours` (record ed entità insieme), `assertAfter` (tinte, risposta, suoni, messaggi), `countPayable` e `paintButton` (numeri scritti a mano, non chiesti a `StationAction`).
- Rosso visto: `01-rosso-in-mondo.txt` ha 18 falliti; `03-difetti-in-mondo.txt` ha 29 difetti, tutti "VISTO", e ognuno dei 18 test vi compare rosso.
- Suono: design §5.17 ha la riga "verniciare, applicare un preset / `DYE_USE` / `PLAYERS` / punto del telaio".

Nessun test rieseguito: la lettura non ha lasciato dubbi che le uscite allegate non coprano.

### Strengths

- `StationPaint.java`: `paint` fa solo il piano e `carryOut` solo l'esecuzione; nessuna regola ripetuta fuori da `PaintPlan`, e il Task 8 può riusare `carryOut` senza toccarlo, salvo `NOT_A_DYE`. Lo `switch` sull'enum `Check` è esaustivo, senza `default`.
- I test guardano comportamento vero: tutti i pezzi montati, nel record e sull'entità (`assertPainted`), così si vede anche un colore finito sul pezzo sbagliato; `shown` rifà il riassunto prima, così il controllo sull'entità vale anche dopo un rifiuto e non passa per un'entità nuda.
- Ogni prova è stata vista rossa per il suo errore e non solo per `IGNORED`; l'errore della prova sulle gambe è dichiarato e corretto (telaio tolto nello stesso tick del nuovo menu).
- Il rapporto dice con precisione che cosa non è provato.

### Issues

#### Critical (Must Fix)
Nessuno.

#### Important (Should Fix)
Nessuno.

#### Minor (Nice to Have)
- `station/StationActions.java`, `handled`: ora è `default -> true`, quindi un `Kind` nuovo passerebbe il turno di scrittura e finirebbe nel `default` che lancia, senza che il metodo obblighi a deciderlo. È transitorio: il Task 8 toglie `handled` e il `default` (rapporto §6.3). Nessuna azione ora.

### Assessment

**Task quality:** Approved

**Reasoning:** L'ordine sul server è quello di design §21.3 punto 7, il pagamento e le regole riusano `Payment` e `PaintPlan` senza duplicarli, e i diciotto test coprono i casi del task con il rosso documentato.
