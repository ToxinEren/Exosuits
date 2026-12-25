### Spec Compliance

- ✅ Spec compliant (`565d5ed..bfb64b0`). Percorsi Java relativi a `src/main/java/com/toxineren/exoframes/`.
  - File del brief: tutti hanno il loro hunk (`StationPresetPanel` nuovo, `StationTarget`, `StationPaintRules`, `StationScreen`, `StationTexts`, `en_us.json`, i quattro file di prova, `docs/compat.md`). I quattro test nuovi ci sono con i nomi chiesti; `RESERVED_4B` ha i soli moduli, `BACKGROUND_ONLY` è vuoto; le undici chiavi sono anche in `KEYS`.
  - Tabelle di design §21.4, punti 6 e 8, confrontate riga per riga con `client/StationPaintRules.java` (`applyCost` :268, `noBill` :358, `saveOffReason` :313): ordine delle ragioni, righe vuote, "Free" prima di "Free in creative", somma e mancanti corretti. `PaintPlan.check` e `towards` letti fuori dal diff per confermare che `plan.costs()` è vuoto con costo 0 e che il rifiuto "non è una tinta" viene prima di "mancano".
  - Disegno B di §21.11: la casella di uno slot assente non si disegna (`client/StationPresetPanel.java`, `drawStrip`); visto nello scatto `1.21.1-neoforge-6`.
  - Avanzi del dispatch: tutti presenti (caso Secondary in `costLinesFollowTheTable`, `PaintPlan.covered` :104, `paintable` :62, `tierColourWindow` e `regionSprite`, "Max: N", Javadoc di `clickMenuButton`).
  - Fuori dall'elenco del brief: `tools/art/README.md` e `tools/client/README.md`. Li chiede la regola "I documenti restano veri" del piano; solo testo, nessun generatore né script toccato. Accettabile.
- ⚠️ Non verificabile dal diff:
  - `m4a_shots.sh`, `m4b_shots.sh` e `m4p2_shots.sh` non sono stati rilanciati, e gli scatti di riferimento in `docs/test-in-gioco/` non mostrano le righe dei preset: da fare nel Task 11. La frase nuova su `stazione-aperta` in `tools/client/README.md` non è ancora confermata da uno scatto di quella sequenza.
  - Nel client vero non sono stati visti il telaio pesante, la creativa, la sola lettura e un colore che nessuna tinta fa (coperti solo da JUnit).
  - Il pacchetto di revisione esclude `graphify-out/` e `docs/memoria/`: chi coordina può confermare che `e1ef268` e `bfb64b0` non li toccano (il rapporto dice di sì).

### Strengths

- Una sola fonte per prova, costo, suggerimento e pulsante acceso: tutto esce da `StationPaintRules.plan` (:86). `previewSuit` e `drawCostRow` non hanno righe nuove, e non c'è un secondo hit test.
- `StationPresetPanel` (116 righe) disegna soltanto; `fill` e `blit` sono riusati da `StationPaintPanel` senza copie.
- `PaintPlan.covered` toglie davvero il predicato scritto due volte e porta con sé il controllo della scelta.
- Le prove verificano comportamento, con testi inglesi veri dal file di lingua: le due corporature, tutte le scelte, costo 0 e creativa, dodici tinte diverse, bersagli ogni mezzo pixel contati a mano, trasparenza di `PREDEFINITO` confrontata con la PNG.
- Rosso documentato e difetti messi apposta (`task-9-prove/01`, `02`, `04`). `06-fine-task.txt`: 588 JUnit e 353 in mondo sulle quattro varianti, controlli a posto.
- Scatti guardati a grandezza piena (`neoforge-3`, `-5`, `-6`, `forge-1`): corrispondono a quanto il rapporto dichiara.

### Issues

#### Critical (Must Fix)
Nessuno.

#### Important (Should Fix)
Nessuno.

#### Minor (Nice to Have)

- `client/StationLayout.java:458`: `TIER_COLOUR.y0() + 11` è un numero in linea; la costante con nome `TIER_COLOUR_BAR` che il pannello aveva è sparita nello spostamento. Il commento spiega e la prova sulla PNG lo protegge; si può ridargli il nome.
- `client/StationPaintPanel.java:74` e `client/StationPresetPanel.java:71`: ogni pannello filtra i tipi di widget che `StationPaintRules.tooltip` (:198) già distingue con il suo `switch`; un widget nuovo con suggerimento va aggiunto in due posti, e dimenticarne uno non lo vede nessun JUnit. Volendo, un solo punto nella schermata chiede le righe e le colora.

### Assessment

**Task quality:** Approved

**Reasoning:** Il diff realizza le tabelle del design con la stessa regola del piano del server, senza regole doppie, e le prove coprono i casi limite; restano due rifiniture e le verifiche nel client che spettano ai task successivi.
