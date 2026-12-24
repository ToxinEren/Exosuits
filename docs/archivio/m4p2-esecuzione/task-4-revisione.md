### Spec Compliance

- ✅ Spec compliant. Verificato sul diff `b5da48b..aab4bcc` (9 file, quelli del brief; nulla sotto `graphify-out/`, nessun mixin, pacchetto, evento o riga di log nuova).
  - Confini come dati: `FrameBuild.java:19` (1.1, 2.2, coda vuota), `FrameBuild.java:25` (2.1, 4.2, `HELMET`); lettori `legsTop()`, `headBottom()`, `middleTail()` (non modificabile, `List.of`).
  - `ClickZones.bandNearestFirst(FrameBuild, double, double)` senza `if` sul pesante, coda in fondo alla sola fascia di mezzo; `LEGS_TOP` e `HEAD_BOTTOM` tolti, `ARM_OFFSET` resta.
  - Telaio di oggi invariato: stessi confini e, con la coda vuota, stessi ordini; i tre test di oggi di `ClickZonesTest` cambiano solo la firma e la lettura dei confini, non le attese.
  - `FrameInteractions.unmount` passa `state.build()`, il resto della regola è intatto; i Javadoc dicono i numeri in parole.
  - `GameTestKit.withPieces(owner, build, slots...)`, con la forma di prima su `STANDARD`.
  - I tre test in mondo e il JUnit seguono i passi 1 e 2 del brief punto per punto (controllo sul telaio di oggi compreso: quattro clic a 1,6 ed elmo ancora montato).
  - Il rosso: `task-4-prove/rosso-1..3` contengono i messaggi che il rapporto cita (clic sulla testa a 3,0; vista `STANDARD` con il difetto in `withReply`; coda vuota al quarto clic). `heavyIsFittedAndRepairedAtTheStation` mai rosso: il brief lo dichiara una guardia, e non sta nel blocco "con il difetto devono essere rosse" del design §6.2.
  - Conti: `task-4-prove/fine-task.txt` dà 485 JUnit e quattro righe `OK ... 308`, più gli script di controllo.
- ⚠️ Non verificabile dal diff:
  - Che da terra si arrivi davvero a 4,2 e che la mira colpisca le tre fasce: i test chiamano il clic senza la portata. Lo copre la sequenza nel client vero di un task successivo.
  - La riga di attribuzione in coda al messaggio di commit porta un nome di modello, contro il vincolo globale sui nomi nei messaggi di commit; l'incarico chiedeva però le righe che dà l'ambiente. Decide chi coordina.

### Strengths

- Il cambio di produzione è piccolo e sta dove deve: tre dati in `FrameBuild` e una concatenazione in `ClickZones.java` (fine di `bandNearestFirst`); l'unico chiamante di produzione è `FrameInteractions.java:236` (controllato con `graphify callers` e una ricerca testuale).
- `heavyClickBandsReachTheHelmet` (`HeavyFrameGameTests.java`) è stretto: dopo ogni clic confronta l'intero inventario e ciò che resta nel record, cella con la sua carica compresa, e controlla la rimozione di entità e record.
- `heavyBandsAndTheHelmetLast` tocca i due confini da entrambi i lati, i due ordini della fascia di mezzo e l'altezza degli occhi da accovacciato.
- `assertHeavyShows` (`StationActionGameTests.java`) controlla record, identità e tipo dell'entità e riassunto dopo ogni azione.
- La corsa in più con la coda vuota mostra che la coda è tenuta ferma anche in mondo.

### Issues

#### Critical (Must Fix)

Nessuno.

#### Important (Should Fix)

Nessuno.

#### Minor (Nice to Have)

- `docs/compat.md:281`: la riga sui test del menu della stazione nomina i test della vista e non `heavyViewCarriesItsBuild`. Nulla di falso diventa vero o falso per il comportamento; si può aggiungere il nome nel task dei documenti.
- `ClickZones.java` (Javadoc della classe), `FrameInteractions.java:45-50` e i Javadoc delle costanti in `FrameBuild.java:16-25`: i confini 1,1 / 2,2 / 2,1 / 4,2 sono ripetuti in prosa in tre posti oltre ai dati, e un ritocco dei numeri li lascerebbe indietro senza errori. Il brief chiede i numeri in parole; in `ClickZones` basterebbe rimandare a `FrameBuild`.

### Assessment

**Task quality:** Approved

**Reasoning:** I confini sono dati della corporatura, il telaio di oggi si comporta come prima e le prove richieste controllano comportamento reale, con il rosso documentato dove il brief lo chiede. Restano solo due rifiniture di documentazione.
