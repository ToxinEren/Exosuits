### Spec Compliance

- ✅ Conforme. Nessun requisito del task mancante, nessuna aggiunta non richiesta, nessun fraintendimento.
  - File del brief, uno per uno: tutti hanno il loro cambio nel diff. Fuori elenco solo `tools/art/README.md`, riga che il cambio rendeva falsa: giusto (Global Constraints, "I documenti restano veri").
  - `StationPaintPanel` ha le firme chieste (`draw`, `tooltip`); `chosenRegion` non è toccato da `init()`; `hover` si calcola in `renderBg` ed è null mentre si gira; `previewSuit` usa `StationPaintRules.trial` solo con un piano che cambia qualcosa; la riga dei costi compare solo senza risposta, anche con un oggetto sul cursore.
  - Disegno B (§21.11): predefinito come da acceso e senza anello, clic muto, tinte velate. Confermato nello scatto `cella-disegno-B`.
  - Vincoli: nessun confronto fra corporatura e slot, conto di tinte o colore scritto a mano nei file di produzione nuovi o toccati; `SuitDraw`, `SuitRendererImpl`, `SuitBoneRules`, `graphify-out/` e `docs/memoria/` non sono nel diff; testi solo in `en_us.json` e conformi a §21.8 per le voci di questo task; `AMOUNT` è in `StationTexts.KEYS`, `.what` in testa a `TOOLTIP_KEYS`.
- ⚠️ Non verificabile dal diff:
  - build, 584 JUnit, 341 in mondo per variante e script di controllo: solo dichiarati nel rapporto, senza log in `task-6-prove/`;
  - §21.10 chiede di dichiarare in `docs/compat.md`, "Limiti noti e rinvii", "solo mouse" e "l'icona non mostra i colori": il diff non lo fa e il brief non lo assegna a questo task. Il coordinatore controlli che un task successivo lo prenda;
  - "la prova sparisce girando la tuta" e "la regione resta dopo un ridimensionamento": corretti alla lettura (`StationScreen.renderBg`, `init()`), non provati nel client.

### Strengths

- La schermata non decide: acceso, velo, numero del clic, prova e costi vengono da `StationPaintRules` e `StationTarget`; `act` usa l'indice del bersaglio e lo `switch` è esaustivo, senza `widgetAt` duplicato.
- `drawButton` condiviso fra riparazione e regioni e `StationScreen.text` comune a risposta, costi e suggerimento: nessuna copia.
- Test veri: rosso del passo 1 leggibile in `01-rosso-passo-1.txt`, rosso di `trialColoursKeepBuildAndLights` in `03-rosso-passo-6.txt`; i punti a 960×540 e la vaschetta sono asseriti con numeri espliciti (`StationLayoutTest`).
- Scatti guardati (lime in prova, velo con costo in rosso, gamba, cella): coerenti con quanto descritto; misure "dipinto = in prova" a 0 pixel nel rapporto.

### Issues

#### Critical (Must Fix)

Nessuno.

#### Important (Should Fix)

Nessuno.

#### Minor (Nice to Have)

- `client/StationPaintPanel.java`, `draw` (`ring = StationPaintRules.regionOn(view, PaintRegion.PRIMARY) ? hover : null`): la regola "con nulla da dipingere niente anello" sta nel codice di disegno, dedotta dal fatto che ogni pezzo ha il primario; l'incarico la voleva in `StationPaintRules` con il suo test. Rimedio: esporre lì un `paintable(view)` (oggi `nothingToPaint` è privato) e provarlo.
- `client/StationPaintPanel.java`, `TIER_COLOUR_BAR = 11` e lo `switch` di `drawRegion` da stato a `Sprite`: misure e scelta del disegno fuori da `StationLayout`, dove stanno per gli altri widget con la loro prova JUnit. Da spostare quando si tocca `StationLayout`.
- `client/StationScreen.java:42` (Javadoc della classe, riscritto in questo task) e `client/StationRepairPanel.java:30`, più vari Javadoc di `StationLayout.java` (81, 244-250, 627, 823-830): dicono ancora "Tutto: N", mentre l'etichetta ora è "Max: N" e `StationTexts` e `docs/compat.md` sono già passati a "Max".
- `tools/client/m4a_shots.sh:44,170` e `tools/client/m4b_shots.sh:4,33,40,47,108,144,322`: i commenti dicono ancora "All: N". Lo segnala anche il rapporto; va assegnato al task delle sequenze.

### Assessment

**Task quality:** Approved

**Reasoning:** Il diff realizza il task con le regole tenute nelle classi pure e il disegno sottile, con prove e scatti coerenti. Restano solo rifiniture di collocazione e commenti con l'etichetta vecchia.

Controlli fatti fuori dal diff: lette `StationPaintRules.java` e `StationTarget.java` (rischio: regole ripetute nella schermata o `trial` con pezzo assente); ricerca dei testi vecchi in `src`, `tools`, `docs/compat.md` (rischio: controlli che leggono le etichette cambiate, trovati solo commenti); §21.4, §21.8-§21.10 del design e §3.2 di `prove.md`. Nessun test rilanciato. Del diff, le righe lunghe di `docs/compat.md` e `tools/client/README.md` sono state confrontate parola per parola.
