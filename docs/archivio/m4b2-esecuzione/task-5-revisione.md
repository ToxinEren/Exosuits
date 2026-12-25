### Conformità alla specifica

- ✅ Conforme. Controllato file per file contro il Task 5 e design M4 §21.4, §21.7, §21.8: gli otto file della lista hanno il loro hunk e non ce ne sono altri (niente `graphify-out/`, `docs/memoria/`, disegni). `StationTarget` e `StationPaintRules` hanno le firme del piano, senza `APPLY` e `SAVE`; i rettangoli e le costanti di `StationLayout` sono quelli scritti nel piano; `presetNumber` 6x8 coincide con `tools/art/gui_layout.py:77`; i sette testi sono quelli di §21.8, in `KEYS` e in `en_us.json`; le 11 prove ci sono.
- Unica aggiunta oltre il piano: `StationPaintRules.shownTier` (package-private). È motivata (oggi i livelli hanno gli stessi colori, e dal colore non si vedrebbe quale è stato preso) ed è provata; non è da togliere.
- ⚠️ Non verificabile dal diff:
  - l'unione di `StationTexts.java` e `en_us.json` con l'altro lavoro in corso (chiave `message.`): da provare a chi coordina;
  - gli avanzamenti del font scritti in `StationPaintRulesTest.advance` contro il font vero: le tre larghezze note di controllo coprono pochi caratteri. Il rapporto dice di averli misurati dai jar del client; la riga più lunga sta in 126 pixel senza margine, quindi conviene guardarla nel client vero quando il Task 6 la disegna.

### Punti di forza

- Le regole non sono riscritte: numero, velo, costo e prova escono da un solo `PaintPlan` (`StationPaintRules.plan`, `check`), le regioni da `PaintRegions`, la riparazione dai due piani di `StationLayout`.
- `trial` (`StationPaintRules.java`, ramo `new SuitView(pieces, suit.build(), suit.lit())`) conserva corporatura e luci; `StationLayout.colour` è condiviso con `suitView`, e `trialColoursTouchOnlyWhatThePlanChanges` confronta la prova con la vista che arriverebbe dopo il pagamento, per ogni scelta, regione, tinta e corporatura.
- `shownTier` e `selected` contano sull'ordine di `view.pieces()`: controllato, `StationView` copia in una `EnumMap`, quindi "il primo montato" è deterministico.
- `StationTarget.at` contro `StationScreen.widgetAt` (`StationScreen.java:331-348`): controllato, stesso ordine e stessi sei rettangoli; le zone nuove vengono dopo.
- `cutLine` estratto da `replyLines` senza cambiarne il ciclo: nessun blocco duplicato.
- Prove del rosso complete: 63 difetti, ognuno con il suo messaggio (`task-5-prove/03-difetti-junit.txt`), e ogni prova nuova o estesa vi compare. Conti verificati nelle uscite: 584 JUnit per variante, quattro righe `OK ...: 323`, controlli `OK`. Le sole note di `javac` nelle uscite riguardano API deprecate in codice non toccato da questo diff.

### Problemi

#### Critici
Nessuno.

#### Importanti
Nessuno.

#### Minori
- `src/test/java/com/toxineren/exoframes/client/StationPaintRulesTest.java` (`costLinesFollowTheTable`, `costLinesFitTheirRow`, `assertCost`): la riga dei costi è provata solo con `PRIMARY`. Se `costLines` ignorasse `chosen` e calcolasse sempre il primario, nessuna prova diventerebbe rossa. Aggiungere un caso con Secondary scelta, per esempio "All" sul telaio di oggi con quattro blu: "Cost: 4, you have 4" (il primario direbbe 6, in rosso).
- `StationPaintRules.java` (`selected`, circa riga 187, e `regionOn`, circa riga 63): il predicato "la scelta copre questo slot" e il "il primario c'è sempre" ripetono quelli di `PaintPlan.paint` e `PaintPlan.towards`. Sono una riga ciascuno e oggi coincidono; se la scelta cambiasse significato andrebbero toccati in due posti. Un metodo del core usato da entrambi lo eviterebbe, in un lavoro che può toccare `PaintPlan`.

### Valutazione

**Qualità del task:** Approvato

**Motivazione:** le regole fanno ciò che chiedono il piano e §21.4, chiedono al core invece di ridecidere, e le prove verificano comportamento vero con il rosso documentato. Restano due rifiniture minori, una di copertura.
