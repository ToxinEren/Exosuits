### Spec Compliance

- ✅ **Conforme alla specifica** ("Le regole del codec" e gli Step 1-6 del Task 2), con una deviazione motivata nel messaggio dell'eccezione (Minor 4).
  - **I file.** I sette file del brief, ciascuno con il suo hunk:
    - `NbtKeys.java`, `FrameStateCodec.java`, `FrameRegistryFormat.java` (solo il Javadoc, `:57-60`);
    - `FrameStateCodecTest.java`, `FrameStateSavedDataTest.java`, `HeavyFrameGameTests.java`, `docs/compat.md`.
    - Niente sotto `graphify-out/`.
  - **`write`** (`FrameStateCodec.java:86-89`).
    - Scrive `build` con `state.build().id()` dopo `UNLOCKED`, l'ultima chiave di oggi, e solo se `build() != STANDARD`.
    - Per `STANDARD` la sequenza dei `put` è quella di prima. Restano quindi uguali i tag dei due soli chiamanti di `write` in `src/main`: il registro (`FrameRegistryFormat.java:383`) e il pacchetto dello stato (`FrameStateAccessImpl.java:152`).
  - **`read` e `readTrusted`** (`FrameStateCodec.java:123`, `:195-204`).
    - `readBuild` gira prima di `new FrameState(cfg, ...)`.
    - Senza la chiave dà `STANDARD`; con uno `StringTag` dà `FrameBuild.byId`; altrimenti lancia `IllegalArgumentException("unknown frame build: " + ...)`.
    - La presenza si guarda con `root.get(BUILD)`, non con `contains(BUILD, TAG_STRING)`: un `build: 3` lancia e non vale "assente".
  - **Il registro.** Nessun cambio di codice e `schema` resta 2 (`CURRENT_SCHEMA` non compare nel diff). La regola per le versioni dopo è nel Javadoc di `FrameRegistryFormat.java:57-60`, con le parole di design §2.7.
  - **Step 1, i JUnit.**
    - `recordWithoutBuildKeyIsStandard` (`FrameStateCodecTest.java:169-178`): il tag di prima, scritto a mano, si legge `STANDARD` con `read` e con `readTrusted`.
    - `heavyBuildRoundTripsAndStandardWritesNoKey` (`:187-217`):
      - `:188-190`: lo `STANDARD` scrive il tag di prima, chiave per chiave.
      - Il RED del rapporto si ferma a `:194`, dopo che `:188-190` sono passate con il codec di prima: il tag scritto a mano è proprio quello che scriveva il codec vecchio.
      - `:194-199`: `build: "heavy"`; tolta quella chiave, resta il tag di oggi; andata e ritorno con `read` e `readTrusted`.
      - `:201-216`: l'armatura stivata va e torna attraverso `FrameStateSavedData`.
    - `unknownBuildIdIsRefused` (`:225-239`): `"giant"`, `""` e un `IntTag` 3 fanno lanciare `read` e `readTrusted`, con il messaggio esatto.
    - `unknownBuildIdKeepsTheEntryUnread` (`FrameStateSavedDataTest.java:545-576`):
      - `:565`: la voce `heavy` si legge `HEAVY`; `:566-567`: la voce `giant` resta non letta.
      - `:571`: la voce `giant` riscritta è uguale all'originale; `:572-574`: la voce `heavy` riscritta ha la sua chiave; `:575`: un secondo giro dà lo stesso tag.
      - Confrontare il `CompoundTag` (chiavi, tipi e valori) e non i byte è la convenzione dei test vicini sulle voci grezze (`FrameStateSavedDataTest.java:534`). Va bene anche perché `skip` conserva una `copy()` della voce (`FrameRegistryFormat.java:252`), non l'oggetto letto.
  - **Step 2, il test in mondo** `heavyRecordIsSavedAndReadBack` (`HeavyFrameGameTests.java:98`, `:346-376`, `:413-430`).
    - Tre telai: un pesante indossato, un pesante piazzato e uno di oggi piazzato.
    - Segue la sequenza di `registryFileIsReadBack` (`ExoframeGameTests.java:2866-2870`): salvataggio, contenuto del registro, rilettura.
    - Controlla `build` sia nel tag salvato sia in quello riletto.
    - Gira in un tick solo, pulisce nel `finally`, guarda solo le sue voci e chiude con `helper.succeed()` (`:375`).
  - **Step 4 e Step 6.**
    - Javadoc del codec: `FrameStateCodec.java:37-40` (la chiave e il predefinito), `:46-50` (l'id sconosciuto), `:189-194` (`readBuild`).
    - `NbtKeys.BUILD`: `NbtKeys.java:120-126`, più la classe a `:14-16`.
    - `docs/compat.md`: la riga della tabella a `:399`; il comportamento di un jar più vecchio in una riga a `:403`, con il rimando a design §2.7.
  - **Vincoli globali.**
    - Righe Java aggiunte: nessuna oltre 120 caratteri (contati come caratteri, non come byte), nessun carattere non ASCII tranne `§`, nessuno spazio in coda.
    - Nessuna citazione di piano, task, revisione o decisione.
    - Identificatori, eccezioni e messaggi in inglese; commenti in italiano con apostrofi ASCII.
    - L'id sconosciuto si prova solo nei JUnit.
    - Il test in mondo nomina solo `compat` (`GameTests`, `NbtKeys`).
  - **Conti dal diff.** +4 `@Test` (`FrameStateCodecTest.java:169`, `:187`, `:225`; `FrameStateSavedDataTest.java:545`) e +1 `add(tests,` (`HeavyFrameGameTests.java:98`): 458 → 462 e 286 → 287.
  - **Controlli fuori dal diff**, uno per rischio nominato:
    1. **Rischio: il registro non cattura la nuova eccezione.**
       - `FrameRegistryFormat.java:131`, `:152` e `:191` hanno `catch (RuntimeException e)` sulle voci indossate, piazzate e di schema 1.
       - `skip` (`:246-253`) scrive il WARN di oggi e conserva la voce.
       - `NbtKeys` è importato (`:4`), quindi `{@link NbtKeys#BUILD}` del nuovo Javadoc si risolve.
    2. **Rischio: un chiamante di `read` o `readTrusted` non preparato al lancio.** I chiamanti in `src/main` sono due:
       - `FrameStateSavedData.java:353`, dentro il catch del punto 1;
       - `FrameStateClientCache.java:32`, senza catch (vedi ⚠️ 2).
    3. **Rischio: è falsa la riga `docs/compat.md:399`, che mette la chiave anche nel pacchetto dello stato.**
       - Chiamanti di `write`: `FrameStateAccessImpl.java:152` (`syncTo`, che costruisce `FrameStateSyncPacket`) e `FrameRegistryFormat.java:383`.
       - La riga è vera, ed è quello che chiede design §2.4 ("Il pacchetto dello stato porta la chiave `build`").
    4. **Rischio: `safeId` altera l'id nel messaggio.** `SchemaIds.java:103-111` lascia invariato un id normale; tronca a 64 caratteri e sostituisce i caratteri di controllo con `?`.
    5. **Rischio: il test in mondo non prova davvero "nel file" e "riletto `HEAVY`".**
       - `GameTestsImpl.java:266-267`: `registryContents` è il `write` del registro vivo.
       - `:271-285`: `readRegistry` carica dal file e poi riscrive con `write`.
       - `FrameStateSavedData.java:456-457`, `:466-467`: il salvataggio passa da `write`. Quindi "nel file" vale per composizione (Minor 3).
       - "Riletto `HEAVY`" si vede solo da tag riscritti. Una voce rimasta grezza si riscriverebbe identica, con il WARN di `skip`, che farebbe fallire `run_gametests.sh`.
       - La prova diretta su `state().build()` sta nei JUnit: `FrameStateCodecTest.java:198-199`, `:215`; `FrameStateSavedDataTest.java:565`. Basta così.
    6. **Rischio: telai piazzati fuori dal riquadro della pulizia.** `GameTestKit.java:145` (`STRUCTURE_SIZE = 8`) e `:1014-1019`: i punti nuovi `(1.5, 1, 6.5)` e `(6.5, 1, 1.5)` (`HeavyFrameGameTests.java:74`, `:77`) stanno dentro.
    7. **Rischio: in `unknownBuildIdKeepsTheEntryUnread` la voce `giant` differisce dalla `heavy` anche per la lista stivata, quindi la causa della voce non letta potrebbe essere un'altra.**
       - La stessa forma stivata (`slot`, `data_version`, `item`) si legge in un record piazzato in `FrameStateCodecTest.java:202-216`.
       - La causa è quindi l'id di corporatura.
    8. **Letture di file cambiati fuori dagli hunk:**
       - `FrameStateCodec.java:93-120`: i Javadoc di `read` e `readTrusted`, spezzati fra due hunk (Minor 1);
       - `FrameStateSavedDataTest.java:57-66`: la fixture `stowedEntry` (Minor 2).
- ⚠️ Cannot verify from diff:
  1. **I conti sulle quattro varianti.** I 462 JUnit, i 287 test in mondo e "nessun avviso fuori elenco" stanno solo nelle uscite del rapporto; il diff mostra solo la differenza (+4, +1). Il controllore li accetta dal rapporto o li rifà con i comandi di fine task.
  2. **Il client e un'altra versione del server.** `FrameStateClientCache.java:29-37` chiama `readTrusted` senza catch.
     - Con lo stesso jar sui due lati il lancio non si raggiunge: il server scrive solo `FrameBuild.id()` di una costante dell'enum (`FrameStateCodec.java:86-89`).
     - Un client di questa versione, collegato a un server di una versione con un'altra corporatura, lancerebbe invece nel gestore del pacchetto.
     - Il design presume versioni uguali (§2.4: "server e client devono avere gli stessi"). Che cosa fa il livello di rete con jar diversi sta fuori dal diff.
     - Il controllore lo accetta come design, oppure lo annota per chi aggiungerà una corporatura: lo `schema` protegge il registro, non il pacchetto.
  3. **DEC-23 nei task del client.** Da questo task lo stato del client (`FrameStateClientCache`) porta la corporatura vera. DEC-23 vuole che il client la legga solo dal segnaposto del torso e dal tipo dell'entità. Nei task del client e nella revisione finale va verificato che nessun codice client legga `build()` da quello stato.

### Strengths

- `readBuild` (`FrameStateCodec.java:195-204`):
  - separa "assente" da "di un altro tipo", così un valore non stringa non diventa mai il telaio di oggi (design §2.7, DEC-14);
  - gira prima che lo stato esista, quindi un id sconosciuto non lascia avvisi a metà della lettura tollerante;
  - passa il valore da `safeId`, come vuole la regola del log di `SchemaIds`.
- `write` cambia una sola riga condizionata, dopo le chiavi di oggi: il cammino di `STANDARD` resta identico per costruzione.
- La prova più forte del task è il tag d'oro scritto a mano (`FrameStateCodecTest.java:126-162`), con chiavi e id come stanno sul disco. Il RED, fermo a `:194` dopo che `:188-190` erano passate, dimostra che coincide con l'uscita del codec di prima.
- `assertSameState` ora confronta anche `build()` (`:64`): tutti i giri di andata e ritorno di oggi controllano anche la corporatura.
- `unknownBuildIdKeepsTheEntryUnread` mette l'armatura stivata nella voce sconosciuta e fa un secondo giro: prova "nulla si perde", non solo "la voce resta grezza".
- Il test in mondo segue la forma di `registryFileIsReadBack`, guarda solo le sue voci e fa i controlli in un ordine fisso.
- Javadoc e `docs/compat.md` dicono quello che dice il design (§2.3, §2.4, §2.7), verificato frase per frase.
- Il rapporto segnala da sé le due deviazioni: `safeId` e il "nel file" non letterale.

### Issues

#### Critical (Must Fix)

Nessuno.

#### Important (Should Fix)

Nessuno.

#### Minor (Nice to Have)

1. **`FrameStateCodec.java:93-117`: i Javadoc di `read` e `readTrusted` non dicono che ora possono lanciare.**
   - Quello di `readTrusted` (`:114`) dice anzi che "un tag corrotto non fa lanciare `restoreModules`".
   - Il nuovo contratto sta solo nel Javadoc della classe (`:46-50`) e nel `readBuild` privato (`:189-194`).
   - Perché conta: un chiamante futuro fuori dal registro legge il contratto del metodo che chiama.
   - Fix: una frase, o `@throws IllegalArgumentException`, nei due Javadoc.
2. **`FrameStateCodecTest.java:202-208`: l'elmo stivato duplica una fixture.**
   - Ripete riga per riga il corpo di `FrameStateSavedDataTest.stowedEntry` (`FrameStateSavedDataTest.java:57-66`), `DataVersion` 3955 compreso.
   - Perché conta: due copie dello stesso tag di prova divergono al primo cambio della forma stivata.
   - Resta Minor e non Important: sono sette righe che costruiscono dati di prova, senza logica.
   - Fix: rendere `stowedEntry` visibile nel package e riusarla (i due test stanno nello stesso package `compat.impl`).
3. **`HeavyFrameGameTests.java:358`, `:417`, `:428`, più i Javadoc `:341` e `:408`: "in the file" non è il file.**
   - L'etichetta nomina `registryContents`, cioè il `write` in memoria (`GameTestsImpl.java:266-267`).
   - Il file si vede solo attraverso `readRegistry`, che carica e riscrive (`:271-285`). Un `build: "standard"` sul disco sparirebbe nella rilettura: si leggerebbe `STANDARD` e si riscriverebbe senza chiave.
   - L'affermazione regge per composizione, perché il salvataggio passa dallo stesso `write` (`FrameStateSavedData.java:456-457`, `:466-467`).
   - Il test di riferimento chiama però lo stesso tag `live` e "memory" (`ExoframeGameTests.java:2867-2870`).
   - Perché conta: un fallimento manderebbe a cercare la causa nel file.
   - Fix: "in memory" o "as saved" nell'etichetta e nei Javadoc, oppure leggere l'NBT del file come propone il rapporto.
4. **`FrameStateCodec.java:202-203`: il messaggio passa il valore da `SchemaIds.safeId`.**
   - È un passo in più rispetto alla formula del brief (`"unknown frame build: " + valore`). Per i valori normali il messaggio è identico; oltre 64 caratteri si tronca, e i caratteri di controllo diventano `?`.
   - È la regola del codebase per il testo non fidato nel log (`SchemaIds.java:92-93`), ed è come `skip` tratta la chiave (`FrameRegistryFormat.java:249`): va tenuto.
   - Manca però una prova di quel ramo. Fix: un valore oltre 64 caratteri, o con `\n`, in `unknownBuildIdIsRefused` (`FrameStateCodecTest.java:225-229`).

### Assessment

**Task quality:** Approved

**Reasoning:** Il codec segue alla lettera le regole del brief: il cammino di `STANDARD` è invariato, e lo provano i test contro l'uscita del codec di prima. Un id sconosciuto o non stringa lancia prima che lo stato nasca, e il registro conserva la voce grezza in tutte e tre le sezioni (catch verificato). I test provano comportamento vero, sui casi limite richiesti; restano un punto di documentazione, una fixture duplicata, un'etichetta e un ramo non provato.
