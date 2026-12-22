# Revisione del Task 7, La portata del pesante (1566071..9bd516b)

### Spec Compliance

- ✅ Spec compliant. Ogni file della lista del brief ha il suo hunk: `FrameEffects` (due componenti in coda), `FrameRules` (bonus da `s.build()`, righe 744-745 del diff), `FrameAttributes` (`Reach`, `reach`), `FrameAttributesImpl` (modificatori, UUID, rami per variante), `HeavyReach` (costanti, tre funzioni pure, punti d'ingresso veri), `FrameRulesTest`, `HeavyReachTest` (nuovo), `HeavyFrameGameTests`, `docs/compat.md`. `graphify-out/` non compare nel diff. I numeri vincolanti sono quelli aggiornati: entità 4,5, bonus 1,5, quadrato 20,25; blocchi 5,75 e 1,25 invariati. Nessun residuo di 3,85 o 0,85 in `src/`, `docs/compat.md` e test (grep).
- Le tre regole del mixin ci sono: portata sui blocchi (`blockRange`, 5,75 fuori dalla creativa), quadrato sulle entità (`entityRangeSqr`), scarti (`discards`: solo `HEAVY`, 5,95 da tre punti degli occhi, `>=` 8 dai piedi; anche in creativa). Il pesante è `SuitSize.build(player) == HEAVY` (DEC-23: dal segnaposto, mai dallo stato del client).
- Decisione 15: `setBonus` mette il modificatore solo con bonus diverso da 0 e altrimenti lo toglie, e con 0 non chiede l'istanza dell'attributo se il modificatore non c'è (`FrameAttributesImpl`, righe 568-574 e 598-604 del diff). Nulla su Fabric 1.20.1. Il telaio di oggi ha 0 e 0 esatti (provato da `FrameRulesTest`).
- File fuori lista (`FrameBuild`, `FrameBuildTest`): giustificati, il numero della domanda 5 sta lì (brief: "Dove sta: `FrameBuild.HEAVY`"). Le modifiche sono di una riga ciascuna, più il Javadoc.
- Scarto sulle entità non aggiunto: coerente con design §3.4, che prescrive scarti solo per i blocchi, e con l'analisi del server letta con javap dall'implementatore (occhi della sua posa al punto più vicino del riquadro, sotto 6; nella stessa posa il client mira al più a 4,5). L'analisi del residuo a pose diverse (occhi a carponi) è onesta e coerente con quella già nota per i blocchi.
- Conteggi: 480 JUnit e 296 test in mondo per variante, come da tabella e incarico (dal rapporto; non rilanciati).
- ⚠️ Cannot verify from diff:
  - Il comportamento vero del mixin (mira a 5,75 e 4,5, scarti) gira solo nel client di 1.20.1-fabric, che questo task non avvia: lo coprono solo i JUnit puri; il percorso nel client vero è del Task 8.
  - Design §3.4, punto "1.21.1, i due loader" (e quello di Forge, che dice "gli stessi"), dice ancora "+1,25 e +0,85" mentre il codice, il Javadoc e `docs/compat.md` dicono +1,5: la correzione del coordinatore (`fc55f8f`, fuori dal diff) ha cambiato la tabella di §2.5 e il punto "Portata", ma non quella riga. Il coordinatore deve allineare il design (§10.2 resta storia).
  - L'affermazione "il server di Fabric 1.20.1 misura dagli occhi al punto più vicino del riquadro contro 6" è da javap sul jar, non rilevabile dal diff; il margine 1,5 la rende robusta.
  - `check_sources.sh`, `check_jars.sh` e gli altri controlli sono dati dal rapporto come verdi; non rilanciati.

### Strengths

- Il difetto trovato dopo il primo commit (istanze di `forge:block_reach` ed `entity_reach` create per il telaio di oggi su Forge 1.20.1 da `getAttribute`, quindi sincronizzate e salvate) è stato scoperto da una sonda sul vero server di Forge, corretto alla radice (`hasModifier` prima di chiedere l'istanza) e documentato con il perché (`computeIfAbsent`) nel Javadoc e in `docs/compat.md`.
- `HeavyReachTest` calcola le distanze reali e fa fallire le mutazioni: ho ricontrollato a mano `(5, -55, -3)` (5,778 dagli occhi in piedi, 6,027 da quelli accovacciati, 7,908 dai piedi: solo il punto accovacciato lo scarta) e il caso `(1, -61, -4)` con occhi accovacciati dati (6,26 dagli occhi in piedi: solo il punto "in piedi" della corporatura lo scarta, quindi il test copre anche quel punto). Le cinque mutazioni riportate e il `>=` sugli 8 esatti sono mirati.
- `FrameRulesTest.assertOnlyTheReachBonusDiffers` confronta l'intero record `FrameEffects` meno i due componenti: gli altri undici componenti sono provati uguali senza elencarli, con tre stati diversi (nessun pezzo, cella vuota, cella carica).
- Il test in mondo usa l'operatore finto in sopravvivenza e il Javadoc spiega perché (la creativa del giocatore finto aggiungerebbe +0,5 e +2 su 1.21.1). Il ramo Fabric 1.20.1 prova `reach` vuota in ogni passo; le mutazioni su `applyReach` e `clearReach` lo fanno fallire.
- Le funzioni dei punti d'ingresso catturano `RuntimeException`, scrivono la riga ERROR una volta e restituiscono il valore del gioco senza scartare; il Javadoc dice che il codice è nei quattro jar ma lo chiamano solo gli agganci di Fabric 1.20.1.
- Direttive Stonecutter solo in `compat/impl/FrameAttributesImpl.java`, come da vincolo; commenti in italiano con apostrofi ASCII, identificatori e messaggi in inglese, nessun rimando a piano, task o ruling nei commenti.

### Issues

#### Critical (Must Fix)

Nessuno.

#### Important (Should Fix)

1. **La correzione della Decisione 15 (`4709949`) non ha nessuna prova permanente.** `HeavyFrameGameTests.java` (hunk `reachModifiersFollowTheBuild`, diff righe 883-912) legge solo i valori (`reach`), come ammette il rapporto: la sonda sulle istanze sincronizzabili era temporanea e non è stata committata. Quindi riportare `setBonus` a `set(e.getAttribute(attribute), ...)` incondizionato, cioè esattamente il difetto trovato, farebbe passare tutti i JUnit e tutti i 296 test in mondo, e il vincolo "un giocatore con il telaio di oggi non riceve istanze, pacchetti o dati salvati nuovi" (design §2.6) tornerebbe senza che nessuno se ne accorga. Il vincolo "ogni test deve poter fallire" qui non è rispettato per la parte più delicata del task. Rimedio, senza cambiare il conto dei test: dentro `reachModifiersFollowTheBuild`, dopo `debug wear scrap` + `SuitTick.tick` e dopo `debug wear off`, solo dove ci sono gli attributi di Forge (loader `forge` e versione `1.20`), controllare che `player.getAttributes().getSyncableAttributes()` non contenga `forge:block_reach` né `forge:entity_reach` (è il controllo che la sonda temporanea faceva; sul resto non serve, perché su 1.21.1 il gioco crea le due istanze a ogni tick).

#### Minor (Nice to Have)

1. `FrameAttributesImpl.java`, `setBonus` (righe 568-574 e 598-604 del diff): il ramo "bonus 0 con modificatore presente" (toglie senza passare da `clear`) non è esercitato da nessun test, come dice il rapporto (`WornState.changed` chiama sempre `clear` prima). Non è un difetto oggi; se si aggiunge la prova della sezione sopra, vale la pena provarlo anche con un `apply` diretto a bonus 0 su un giocatore con il pesante, perché è il ramo che salva il caso "stesso record, effetti che cambiano".
2. Le due copie di `setBonus` (1.21.1 con `Holder<Attribute>` e Forge con `Attribute`) e di `applyReach`/`clearReach` sono quasi identiche: è il prezzo di `//? if`, accettabile per il vincolo che le direttive stiano solo in questo file. Nessuna azione, solo da non lasciar divergere.
3. `HeavyReach.java`, `failureLogged` è un `static boolean` non `volatile` toccato dal thread di render: innocuo (al più due righe di log), ma il Javadoc dice "una volta per avvio"; il rapporto dice che l'azzeramento all'uscita dal mondo non c'è. Coerente, nessun problema.
4. Residuo noto, non del task: a carponi (occhi 1,10) con pose diverse fra client e server, un'entità a 4,5 può stare oltre 6 dagli occhi del server su Fabric 1.20.1 e il colpo cade in silenzio. È dichiarato nel rapporto e in `docs/compat.md`; decide il proprietario se coprirlo (una regola in più).
5. Il grafo `graphify-out/` è indietro (funzioni nuove di `HeavyReach`, `Reach`, `reach`): previsto dall'incarico, lo aggiorna chi coordina.

### Assessment

**Task quality:** Needs fixes

**Reasoning:** Il codice e i test corrispondono al brief con i valori aggiornati (entità 4,5, bonus 1,5, quadrato 20,25), le regole del mixin sono pure e ben provate, e il rapporto è accurato. Resta un solo punto da sistemare: la correzione che protegge il telaio di oggi su Forge 1.20.1 (nessuna istanza nuova degli attributi, Decisione 15) è provata soltanto da una sonda temporanea e non da un controllo permanente, quindi una regressione passerebbe tutti i test.
