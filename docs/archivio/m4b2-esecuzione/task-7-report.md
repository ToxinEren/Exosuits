# Task 7, Il file dei preset: rapporto

Stato: **finito**, un commit: `21a85bf` "compat: tre preset di colori per giocatore, in un file loro".
Checkout `<scratchpad>/m4b2/cloni/preset`, ramo `m4b2-preset`, BASE `6048ab891e827438560fca9ecb7877c8e7b3c892`. Non spinto.
Le prove citate sono in `task-7-prove/`, accanto a questo file.

## Che cosa c'è

- **Il file** `data/redstone_exoframes_presets.dat`: tre preset per giocatore, nel formato di §21.5, punto 5. `PresetTags` è il formato (lettura e scrittura del tag, tolleranze dei punti 8 e 10), `PresetSavedData` tiene i preset in memoria e decide recupero, sola lettura e salvataggio. Ha la forma di `FrameStateSavedData`, senza una base comune.
- **La cucitura** `Compat.presets()` (`PresetAccess`, `PresetAccessImpl`), con le tre firme del piano. Nel gioco non la chiama ancora nessuno.
- **`PresetSavedData.start(Recovery)`** decide da solo i cinque casi del punto 7; `afterUnreadFile` fa quello che dice e scrive la riga del log. Le nove righe del punto 11 sono parola per parola quelle del design (confrontate con uno script).
- **`GameTests.readPresets`**, gemello di `readRegistry`, in fondo alla facciata.
- **Elenco del log**: una definizione (`TESTPRE`) e quattro righe. `tools/check_log.py` **non cambia**: i nomi fra graffe si definiscono dentro l'elenco stesso.
- **`docs/compat.md`**: decima interfaccia, la tabella del file, il paragrafo su che cosa dice il log e che cosa fare.

## Scelte da guardare

1. **`Recovery` ha due fatti nuovi, non uno.** Il piano chiedeva se la copia precedente si legge (`previousReadable`). Serve anche `missing`, se il file mancava: senza, "file mancante con la copia rovinata" (si riparte da vuoto) e "file rovinato che non si mette da parte, con la copia rovinata" (sola lettura) danno lo stesso esito. Il registro non guarda né l'uno né l'altro.
2. **`readPresets` salva l'archivio che ha appena aperto**, come il gioco al suo primo salvataggio. `saveRegistry` scrive solo nella cartella del mondo, quindi "dopo il secondo un salvataggio riesce e si rilegge" non si poteva provare in una cartella temporanea senza un altro metodo. Lo dicono il Javadoc e `docs/compat.md`.
3. **Una copia precedente che si legge ma non è un file di preset vale come rovinata**: non si riparte da lei. Se in più il file rovinato non si può spostare, si resta in sola lettura, e la riga del log chiama "good" quella copia: è il caso prudente, e raro.
4. **La copia di una versione più recente della mod**, accanto a un file rovinato: sola lettura, e la copia non si tocca.
5. **Le chiavi dei giocatori valgono solo come le scrive la mod** (`UUID.toString()`). Le altre forme che Java accetta, con le maiuscole o abbreviate, darebbero due voci allo stesso giocatore: si tengono identiche, con un WARN.
6. Uno slot conosciuto con un valore che non è un compound vale come assente, con un WARN. Il design lo dice per i preset, non per gli slot.
7. Nella classe del dato il metodo è `savePreset`, per non confonderlo con il `save` del file; nella cucitura è `save`, come da piano.

## Prove

**Rosso.** I tredici JUnit e i tre test in mondo su uno scheletro: le classi compilano e non fanno nulla, quindi i preset salvati non ci sono e nessun file è in sola lettura (`01-rosso-scheletro.txt`).

```
./gradlew --console=plain --continue :1.21.1-neoforge:test :1.20.1-forge:test
PresetSavedDataTest > bothDamagedFollowsTheDecision() FAILED
    org.opentest4j.AssertionFailedError: preset not saved: 0 ==> expected: <true> but was: <false>
PresetSavedDataTest > newerSchemaIsReadOnly() FAILED
    org.opentest4j.AssertionFailedError: not read-only: {...,schema:2} ==> expected: <true> but was: <false>
567 tests completed, 13 failed        (su tutte e due le varianti)

bash tools/run_gametests.sh 1.21.1-neoforge
redstone_exoframes:presets_are_read_back failed at ...! preset not saved: 0
redstone_exoframes:newer_preset_schema_is_read_only failed at ...! a preset file of a newer version is not read-only: ...
redstone_exoframes:damaged_preset_file_follows_the_decision failed at ...! truncated preset file with a good previous copy not read from the copy: ...
3 required tests failed :(
```

**Verde** (`02-verde-junit.txt`).

```
./gradlew --console=plain :1.21.1-neoforge:test :1.20.1-forge:test
BUILD SUCCESSFUL
1.21.1-neoforge 567
1.20.1-forge 567
```

Dopo il rosso ho cambiato i test in due punti:
- l'aiuto che rovina un file pretendeva una `IOException`; su 1.21.1, fuori dal gioco, un file troncato può dare una `IllegalStateException`. Ora accetta qualunque eccezione;
- ho aggiunto delle asserzioni a `emptySlotIsNotAnAbsentSlot` (ciò che non si capisce dentro un preset) e a `bothDamagedFollowsTheDecision` (l'esito vero di `recover`). Le hanno viste rosse i difetti 32 e 40 qui sotto.

**Difetti voluti** (`07-difetti-voluti.txt`): 41 difetti, uno alla volta su una copia dei sorgenti, solo su 1.21.1-neoforge e senza Gradle. Ognuno fa fallire almeno un test, e ognuno dei tredici test ne vede almeno uno.

**Il caso pericoloso dal vero** (`10-copia-buona-dal-vero.txt`), una volta a mano: file rovinato, copia buona, e una cartella in cui si può copiare ma non spostare (`chattr +a`), liberata prima del salvataggio. Il codice com'è resta in sola lettura e la copia è intatta. Con il difetto 1 (`start` che non guarda la copia) il salvataggio la distrugge.

**Elenco del log.** Con la riga di `newerPresetSchemaIsReadOnly` tolta, `run_gametests.sh` dà `FAIL 1.21.1-neoforge` con quella riga (`03-mondo-senza-una-riga.txt`). Sullo stesso log `check_log.py` è rosso anche togliendo le altre tre, una alla volta, e aggiungendone una che nessun test provoca (`04-elenco-del-log.txt`).

**Incrocio con `preset_file.py`** (`05-incrocio-preset-file.txt`): d'accordo nei due versi, con le classi di 1.21.1-neoforge e di 1.20.1-forge. Un file scritto dalla mod si legge con lo strumento, tre file scritti dallo strumento si leggono con la mod, stessi colori. Lo strumento legge anche i file che il salvataggio del gioco ha lasciato nel mondo di prova delle quattro varianti (`06-file-scritti-dal-gioco.txt`).

**Righe del log.** Tre delle otto righe ERROR le provocano i test in mondo e le conta l'elenco. Le altre, e il WARN, escono solo nei JUnit, che non ne controllano il testo: le ho guardate a mano (`09-righe-del-log-dei-junit.txt`).

## Comandi di fine task

Lanciati prima del commit, sugli stessi file (`08-fine-task.txt`, `08-controlli.txt`).

```
./gradlew ... build e collectJar delle quattro varianti   BUILD SUCCESSFUL
1.20.1-forge 567
1.20.1-fabric 567
1.21.1-fabric 567
1.21.1-neoforge 567
bash tools/run_gametests.sh
OK 1.20.1-forge: 321 test obbligatori passati, nessun avviso fuori elenco
OK 1.20.1-fabric: 321 test obbligatori passati, nessun avviso fuori elenco
OK 1.21.1-fabric: 321 test obbligatori passati, nessun avviso fuori elenco
OK 1.21.1-neoforge: 321 test obbligatori passati, nessun avviso fuori elenco
OK sources   OK jars   OK data   OK art
OK arm_measure   OK passi   OK measure_lib   OK suit_reference: 49 casi
```

## File cambiati

- Nuovi: `compat/PresetAccess.java`, `compat/impl/PresetAccessImpl.java`, `compat/impl/PresetSavedData.java`, `compat/impl/PresetTags.java`, `gametest/PresetGameTests.java`, `test/.../compat/impl/PresetSavedDataTest.java`.
- Cambiati: `RedstoneExoframes.java`, `compat/Compat.java`, `compat/GameTests.java`, `compat/NbtKeys.java` (solo aggiunte, più due Javadoc), `compat/impl/GameTestsImpl.java`, `compat/impl/RegistryFile.java` (Javadoc e i due campi di `Recovery`), `tools/log_allowlist.txt`, `docs/compat.md`.

## Rilettura del diff

- `recover` sposta sempre il file rovinato quando usa la copia: la scorciatoia "c'è già un file uguale da parte" vale solo quando copia. Quindi la copia si usa solo se il file rovinato non è più al suo posto.
- Il registro non cambia: `RegistryFileTest` e `FrameStateSavedDataTest` passano senza modifiche, e così le righe del registro nell'elenco del log.
- Nessun test lascia cartelle temporanee, e `presetsAreReadBack` svuota i preset del suo giocatore anche se fallisce.

## Per chi coordina

- **Unione con l'altro lavoro.** Le mie aggiunte sono in fondo: `readPresets` dopo `countEquipEvents` nella facciata e nell'implementazione, `PresetGameTests` ultima registrata, in `docs/compat.md` un punto nuovo dopo "Uso" di `GameTests`. Fuori da quei blocchi, in `GameTests.java`, ho allungato il Javadoc di `saveRegistry` e di `registryFolder`, come chiede il brief.
- **Il Javadoc di `GameTestKit`** elenca le classi di test e non nomina `PresetGameTests`: il file è dell'altro implementatore, non l'ho toccato.
- **Il grafo** in `graphify-out/` non conosce le classi nuove.
- **Per il Task 8.** `readOnly()` è un metodo solo, da cui passano `presets`, `savePreset`, `isDirty` e `write`. `write` in sola lettura usa il tag conservato, che con `refusePresets` non ci sarebbe: conviene che guardi il tag e non `readOnly()`. In `docs/compat.md` c'è "Nel gioco non lo chiama ancora nessuno", da togliere allora.
- **Un limite del design**: una copia precedente che non si legge per una causa di quel momento, esterna al file, conta come rovinata. Se anche il file non si legge si riparte da vuoto, e il primo salvataggio la copre. Il file rovinato resta da parte.
