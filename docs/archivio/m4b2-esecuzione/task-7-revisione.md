### Spec Compliance

- ✅ Spec compliant. I percorsi Java sono sotto `src/main/java/com/toxineren/exoframes/`, i JUnit sotto `src/test/java/com/toxineren/exoframes/`.
  - File del task: tutti e 14 hanno il loro hunk (6 nuovi, 8 modificati), senza nulla in `graphify-out/` o `docs/memoria/`.
  - Cinque casi di §21.5, punto 7: decisi solo in `PresetSavedData.start` (`compat/impl/PresetSavedData.java:221`). Una sola differenza, rara e prudente, nel secondo punto Minor.
  - Formato, tolleranze e `schema` (punti 5, 8, 10): `PresetTags` li segue. Le nove righe di log del punto 11 le ho confrontate con il design e coincidono.
  - `NbtKeys`: solo costanti aggiunte e Javadoc. `RegistryFile`: cambiano Javadoc e i due campi di `Recovery`, il comportamento del registro no.
  - `missing`, secondo campo nuovo di `Recovery` oltre a quello chiesto, serve: senza, due righe della tabella darebbero lo stesso esito.
  - Conti: 13 JUnit (567) e 3 test in mondo (321), come da incarico (`task-7-prove/08-fine-task.txt`). Nessun test rilanciato.
- ⚠️ Non verificabile dal diff: l'unione con il lavoro parallelo su `compat/GameTests.java`, `GameTestsImpl.java`, `RedstoneExoframes.java` e `docs/compat.md`. Le aggiunte sono in blocchi a sé; il conto va ripreso dopo l'unione.

### Strengths

- La decisione che protegge l'unica copia buona sta in una funzione pura, e la sola lettura passa da un solo campo (`readOnlyTag`) che ferma `presets`, `savePreset`, `isDirty` e `write`.
- Il caso pericoloso è stato provato anche dal vero, con un file che si copia ma non si sposta (`task-7-prove/10-copia-buona-dal-vero.txt`): con il codice la copia resta intatta, con il difetto si perde.
- 41 difetti voluti, tutti visti, e ogni JUnit ne vede almeno uno (`07-difetti-voluti.txt`).
- `literalTagIsReadAndWrittenBackTheSame` scrive le chiavi per esteso, quindi una costante rinominata non passa.
- L'incrocio con lo strumento che prepara il file torna nei due versi (`05-incrocio-preset-file.txt`).

### Issues

#### Critical (Must Fix)

Nessuno.

#### Important (Should Fix)

1. **Plan-mandated: blocco di salvataggio duplicato.** `compat/impl/PresetSavedData.java:327-355` (`fileRoot`, `saveTo`) è quasi parola per parola `compat/impl/FrameStateSavedData.java:491-520`: cambiano il messaggio e `setDirty(false)` al posto di `markSaved()`. Lo stesso, in piccolo, per gli override di `save` (`:294-312`) e per `computeIfAbsent` in `get` (`:90-108`). Conta perché una correzione al percorso di scrittura (per esempio quando dire di nuovo l'ERROR) va fatta due volte. Lo chiede il design §21.7 ("copia la forma di `FrameStateSavedData`, senza una base comune"), quindi non è un errore dell'implementatore: decide una persona se lasciarlo o estrarre in seguito il solo `saveTo` in `RegistryFile`.

#### Minor (Nice to Have)

1. **Le asserzioni "nulla si scrive" sul file impossibile da spostare non possono fallire.** `compat/impl/PresetSavedDataTest.java:69-70` e `:539-560` (`assertNothingWritten`, e `:535`). Il nome è di 240 caratteri, e `RegistryFile.write` crea accanto `<nome>-<numero>.tmp`, circa 264 caratteri, oltre il limite di 255: anche un salvataggio sbagliato fallirebbe, lasciando intatti file e copia. Le garanzie vere restano `readOnly()` e `isDirty()` falso, quindi il caso è coperto. Ma i byte confrontati non provano nulla. Rimedio: con lo stesso dato in sola lettura chiamare anche `saveFile` su un file dal nome corto, già scritto con la sua copia, e controllare che restino identici.
2. **Copia che si legge ma non è di preset, e file che non si sposta.** `compat/impl/PresetSavedData.java:222-223` dà sola lettura guardando solo `previousReadable`. Il design conta quella copia come non buona: con il file copiato da parte darebbe preset vuoti e scrivibili. In più la riga di log (`:191-193`) dice che la copia è "good". L'esito è prudente e il caso molto raro; il rapporto lo dichiara (scelta 3). Basta lasciarlo scritto, oppure far portare a `Recovery` il tag della copia anche in `UNREADABLE`.
3. **Il dato recuperato messo in `storage` non è asserito da nessun test.** `compat/impl/PresetSavedData.java:105` (`storage.set`). Senza quella riga i preset salvati dopo un recupero si perderebbero; i JUnit non passano da `get`, e le asserzioni di `gametest/PresetGameTests.java:184-201` passerebbero lo stesso. La fermerebbe solo il controllo del log, per la riga "is missing" non ammessa. Il Javadoc del test promette che il primo salvataggio mette un file sano: basta un `assertTrue(Files.isRegularFile(file), ...)` dopo la prima e la terza lettura (`:184`, `:195`).

### Assessment

**Task quality:** Approved

**Reasoning:** Il comportamento richiesto c'è, e le cinque strade del recupero non distruggono una copia buona. Restano una duplicazione voluta dal design, da decidere a parte, e tre rifiniture, due delle quali sulla forza dei test.
