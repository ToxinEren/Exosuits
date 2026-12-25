# Ricognizione per la 4b-2, "Verniciare": i dati

Config, preset, vista mandata al client, dati salvati di oggi, riconoscimento delle tinte. Codice letto al commit `a8d3322`.

**Come leggere i riferimenti**
- `M:` = cartella del pacchetto della mod sotto `src/main/java`; `T:` = lo stesso pacchetto sotto `src/test/java`.
- `F:n` = riga n di `docs/superpowers/specs/2026-11-19-m4-stazione-design.md`; `P:n` = riga n di `docs/superpowers/specs/2026-12-11-exoframe-pesante-design.md`.
- `C:n` = riga n di `docs/superpowers/specs/ricognizioni/2026-12-04-m4b1-codice.md`; `Q:n` = riga n di `docs/superpowers/specs/ricognizioni/2026-11-19-m4-piattaforma.md`.
- "I quattro" = i jar di gioco 1.20.1-forge, 1.20.1-fabric, 1.21.1-fabric, 1.21.1-neoforge.
- Marche: [letto file:riga], [bytecode: classe e metodo], [misurato: come], [calcolato: somma], [dedotto]. **[proposta]** = non è un fatto, è ciò che questo rapporto consiglia. In una tabella, o in un elenco che la porta in testa, la marca vale per tutte le righe, salvo dove una riga ne ha una sua. Il §0 riassume: le marche stanno nelle sezioni che cita.

---

## 0. In breve

1. **Config.** Le due chiavi sono due `int` nella sezione `station`; l'aiuto che le convalida c'è già (`nonNegative(nome, valore, predefinito, massimo)`), quindi servono una costante e quattro righe. Un file della 3c, della 4a o della 4b-1 le prende a 1 in silenzio e non si riscrive [misurato, §1.4].
2. **La trappola della config**: un decimale, un testo o un numero enorme in una delle due chiavi non corregge quella chiave, butta **tutta** la config ai predefiniti; `null` invece vale 1 senza nessuna riga [misurato, §1.4].
3. **Preset.** Del giocatore (UUID) in quel mondo, tre, numerati, senza nome; un file loro, `data/redstone_exoframes_presets.dat`. Il formato di F:329 regge così com'è (§2.5).
4. **Il modello c'è già**: `FrameStateSavedData` con `RegistryFile`. `RegistryFile` scrive in un temporaneo, tiene la copia precedente e mette da parte un file rovinato, senza nulla di suo sui telai: si riusa tale e quale (§2.4).
5. **Il salvataggio del gioco non basta**: su tre varianti tronca il file e lo riscrive sul posto, e dopo una scrittura fallita spegne lo stesso il segno "da salvare" [bytecode, §2.2]. F:335 lo sceglie per un motivo (l'altro thread di NeoForge) che il bytecode smentisce.
6. **Peso dei preset**: circa 1 KB per giocatore prima della compressione; sul disco 330-390 byte per un giocatore solo, 80-210 a testa quando sono mille [misurato, §2.7].
7. **Vista al client**: oggi al più 636 byte; con costi, sedici conti di tinte e tre preset al più **865** [calcolato, §3.2]. Sotto il kilobyte di F:171, sopra i 650 che un test oggi impone: quel test cambia.
8. **Trappola della vista**: conti e preset vanno in liste non modificabili. Un `int[]` in un record si confronta per identità: la vista sembrerebbe cambiata a ogni tick e partirebbe un pacchetto al tick (§3.4).
9. **I dati di oggi non cambiano significato**: `color_primary` e `color_secondary` esistono e si leggono già in ogni posto (pezzi, telai, riassunto della tuta). Nessuno schema da alzare (§4).
10. **Un buco nelle prove**: nessun test ha quelle due chiavi scritte per esteso. Cambiare il testo di una costante passerebbe tutti i test e cancellerebbe i colori dei mondi (§4.4).
11. **Tinte**: `stack.getItem() instanceof DyeItem` e `getDyeColor()`, uguali sui quattro e usati dal gioco base ovunque. Niente etichette: hanno nomi diversi per ogni loader, il gioco base non ne ha, e l'aiuto dei loader perde il nero (§5). In JUnit `DyeColor` non si carica su 1.20.1-forge: l'ordine dei colori si prova in mondo (§5.1).
12. **Una regola da rifare**: il secondario delle gambe. Sul telaio di oggi nessun cubo, sul pesante 20 per gamba [misurato, §2.8]: la regola "vero se c'è un cubo" dà due risposte, una per telaio. Decide il piano (P:524).

Questo argomento non disegna nulla: nessuna texture da approvare.

---

## 1. La config

### 1.1 Chi legge, convalida, scrive

| Passo | Dove | Che cosa fa |
|---|---|---|
| Valori e predefiniti | `M:core/config/ExoframesConfig.java:129-145`, sezione `Station` | tre campi: `reachBlocks` 2.0, `repairMaterialScrap` `minecraft:iron_ingot`, `repairUnitFraction` 0.25. Il Javadoc :129-140 elenca ogni chiave [letto] |
| Convalida | `M:core/config/ConfigValidation.java:204-214` | costruisce una config **nuova** (:98) e vi copia i valori uno per uno [letto] |
| Lettura e prima scrittura | `M:configfile/ConfigFile.java:66-95`, `:97-126` | file assente: scrive i predefiniti (temporaneo, poi spostamento senza sostituire); file presente: legge, convalida, **non riscrive mai** (:44) [letto] |
| Avvio | `M:RedstoneExoframes.java:68-73` | una volta sola, in `init()`, sui due lati; un WARN `Config file {}: {}` per problema [letto] |
| Uso | `RedstoneExoframes.config()` (`:125`) | il server la legge quando agisce: `M:station/StationActions.java:163`, `M:station/StationMenu.java:217`, `M:station/StationFinder.java:75`, `M:station/RepairMaterial.java:111` [letto] |

Nessuna condizione di versione in `core/`, `configfile/`, `station/`, `frame/` [misurato: ricerca di `//? if` nelle quattro cartelle, nessun risultato]. La sola differenza fra le varianti è la libreria del JSON: Gson 2.10 su 1.20.1, 2.10.1 su 1.21.1; i risultati di §1.4 sono uguali con tutte e due [misurato].

### 1.2 Come hanno fatto la 4b-1 e la 4p-2

- **4b-1** (commit `f758ba8`): due campi in una sezione che c'era; per il testo un aiuto nuovo (`itemId`, `ConfigValidation.java:410`), per la frazione quello che c'era (`positive` con massimo). Test nuovi: il file della 4a, il caso della 3c esteso, `null` nel testo [letto].
- **4p-2** (commit `52bfa4b`): una sezione nuova `heavy` con tre `positive(…, MAX_MULTIPLIER)` (`ConfigValidation.java:216-226`), un caso per il file senza la sezione e uno per la sezione `null` (`T:configfile/ConfigFileTest.java:210`, `:230`) [letto].
- In tutti e due i casi: campo con predefinito, Javadoc, riga di convalida, test dei predefiniti e dei limiti, riga nel `README.md:41` [letto].

### 1.3 Le righe da aggiungere [proposta]

```java
// ExoframesConfig.Station, dopo repairUnitFraction (e due voci nel Javadoc della sezione)
public int paintDyesPerRegion = 1;
public int presetDyesPerRegion = 1;

// ConfigValidation, accanto agli altri massimi (:65-84)
/** Tinte massime per una regione che cambia, nella verniciatura e nei preset della stazione. */
public static final int MAX_DYES_PER_REGION = 64;

// ConfigValidation.validate, nel blocco station (:204-214)
o.paintDyesPerRegion = c.nonNegative("station.paintDyesPerRegion", in.paintDyesPerRegion, d.paintDyesPerRegion,
        MAX_DYES_PER_REGION);
o.presetDyesPerRegion = c.nonNegative("station.presetDyesPerRegion", in.presetDyesPerRegion, d.presetDyesPerRegion,
        MAX_DYES_PER_REGION);
```

- `nonNegative(String, Integer, int, int)` esiste (`ConfigValidation.java:340-343`): sotto 0 e sopra il massimo torna al predefinito, con una riga [letto].
- **Trappola**: `validate` crea un oggetto nuovo. Una chiave messa in `Station` e dimenticata in `validate` vale sempre 1, in silenzio, qualunque cosa dica il file; nessun test per riflessione lo scopre [letto: `:98`; ricerca nei test]. La prendono solo i casi "0 resta 0" e "64 resta 64": vanno scritti per **tutte e due** le chiavi.
- **0 = gratis per tutti**, non solo in creativa. `Payment.take(…, 0)` non prende nulla e non lancia (`M:frame/Payment.java:75-109`: rifiuta solo i negativi, esce al primo giro) [letto]. **Il testo che c'è non va bene**: `gui…station.free` è "Free in creative" (`lang/en_us.json:106`) [letto], falso in sopravvivenza sia con il costo a 0 sia per il colore del livello, che è gratis sempre. Serve una chiave in più, per esempio "Free" [proposta].
- Prezzo più alto che si possa chiedere: 12 regioni × 64 = 768 tinte, 12 pile; 10 × 64 = 640 senza il secondario delle gambe [calcolato]. Si paga da 37 posti (`Payment.java:111-115`) [letto].

### 1.4 Che cosa succede con i file

[misurato: le classi di config della mod, con le due chiavi e le due righe di §1.3, compilate a parte e fatte girare su ogni file con Gson 2.10 e 2.10.1; esiti identici]

| `station` nel file | `paint…` / `preset…` | Righe di log |
|---|---|---|
| file della 4b-1 (tre chiavi) | 1 / 1, il resto com'è scritto | nessuna |
| file della 4a (solo `reachBlocks`) | 1 / 1 | nessuna |
| sezione assente (3c) | 1 / 1 | nessuna |
| `"station": null` | 1 / 1 | `station: section missing, using defaults` |
| 0 e 64 | 0 / 64 | nessuna |
| -1 e 65 | 1 / 1, le altre chiavi restano | `station.paintDyesPerRegion: -1 is invalid (must be >= 0), using default 1`; `station.presetDyesPerRegion: 65 is invalid (must be <= 64), using default 1` |
| `null` in una delle due | 1 | **nessuna** (per il testo `repairMaterialScrap` una riga c'è) |
| `2.0` o `"2"` | 2 | nessuna |
| **`0.5`, `"two"`, `true`, `3000000000`** | 1 / 1 e **tutta la config ai predefiniti**, anche `reachBlocks`, energia, danni | una: `does not match the config format (…), using the defaults` |
| nome in minuscolo | 1 | nessuna (chiave sconosciuta, si ignora) |
| chiave scritta due volte | l'ultima | nessuna |

- Un file nuovo contiene la sezione con le cinque chiavi, le due nuove per ultime [misurato].
- All'indietro: un jar più vecchio ignora le chiavi che non conosce (`ConfigFile.java:41`) [letto].
- Il silenzio di `null` viene dal tipo: un `int` non può tenere `null`, quindi resta il valore del costruttore; un `String` lo tiene e la convalida lo vede [misurato + dedotto]. Si accetta e si scrive nel README [proposta].

### 1.5 Le quattro varianti e il server dedicato

- Il file si legge in `init()` anche sul server dedicato, prima di ogni registrazione. Il client legge il **suo** file, ma non lo usa per la stazione: i costi arrivano nella vista (DEC-23, F:170) [letto].
- In giocatore singolo server e client sono lo stesso processo e la stessa config [dedotto da `RedstoneExoframes.java:68-73`].
- Prova fatta nella 4b-1 sulle quattro varianti: file con la sola sezione `station` e l'id di un oggetto che non esiste; `Done (`, `stop`, un solo WARN della mod (quello voluto), file non cambiato (F:925; `docs/test-in-gioco/m4b1-riparare.md:85`) [letto]. Per la 4b-2 [proposta]: la stessa prova con **il file della 4b-1** (tre chiavi), attesa: nessuna riga `Config file`, file identico.
- Strumento: `tools/client/client_shot.sh` accetta `EXO_SHOT_SERVER_CONFIG` (:345-349, :401-404) e dà il file al solo server [letto]. I test in mondo cancellano la config prima di ogni giro (`tools/run_gametests.sh:33`, `build.gradle.kts:135`), quindi girano sempre con i predefiniti [letto].
- Nessun test in mondo cambia la config: `setConfig` lo chiamano solo `init()` e `T:frame/ClientRulesTest.java:18,45,55` [misurato: ricerca di `setConfig(`]. Un costo diverso da 1 si prova quindi in JUnit, nelle regole pure (`PresetPlan` e il gemello della verniciatura devono prendere il costo come argomento), oppure in mondo cambiando il campo di `RedstoneExoframes.config()` e rimettendolo nello stesso tick [dedotto: i campi sono pubblici e i test in mondo girano sul thread del server].

### 1.6 Test che ci sono [letto] e da aggiungere [proposta]

| File | C'è | Da aggiungere |
|---|---|---|
| `T:core/config/ExoframesConfigTest.java` (455 righe) | `defaultsMatchSpec` :23, `stationReachBlocksStaysBetweenHalfAndEight` :74, `repairMaterialScrap…` :114-153, `repairUnitFraction…` :156, `validatedDefaultsHaveNoProblems` :240, `upperBoundsFallBackToDefaults` :289 | predefiniti a 1; 0 e 64 restano senza problemi, **per ciascuna chiave**; -1 e 65 tornano a 1 con il messaggio esatto; una chiave sbagliata non tocca l'altra |
| `T:configfile/ConfigFileTest.java` (314 righe) | file della 3c :151, della 4a :171 (con il controllo che il testo **non** contenga le chiavi nuove, :180), sezione `null` :195, `decimalInAnIntField…` :122, `integerBeyondInt…` :127, `assertWholeFileRefused` :133 | file della **4b-1** (tre chiavi, valori non predefiniti, così si vede che restano); due confronti in più nei casi 3c e 4a; il controllo di :180 esteso ai due nomi; `null` in una chiave intera = 1 senza righe; `0.5` in una delle due = file intero rifiutato |
| `docs/test-in-gioco/…` | passi 1-2 di `m4b1-riparare.md` (:118-122): file della 3c e della 4a nel client | un passo con il file della 4b-1 |

`README.md:41` elenca le chiavi parte per parte: serve la frase per le due nuove, con i limiti 0-64 e "0 = gratis" [letto].

---

## 2. I preset

### 2.1 Di chi, quanti, come si chiamano

- **Del giocatore, in quel mondo**: chiave = UUID in forma testuale, file nella cartella `data` dell'overworld (F:329) [letto]. Non seguono il giocatore in un altro mondo o server; non appartengono al telaio né alla stazione; un altro giocatore alla stessa stazione vede i suoi [dedotto dal formato].
- **Tre, numerati 1-3, senza nome** (F:249). Un nome vorrebbe un testo mandato dal client, cioè un pacchetto nuovo; oggi il client manda solo numeri di pulsante [letto].
- **Contenuto**: per ognuno dei sei slot una coppia facoltativa (primario, secondario), ogni colore RGB o "colore del livello" (F:249) [letto]. Niente decalcomanie, livelli, durata.
- Pulsanti già decodificati: applica 96-98, salva 100-102 (`M:core/station/StationAction.java:62-63`); oggi `StationActions.handled` (`:244-249`) li lascia cadere come `IGNORED` [letto].
- `StationAction.writes()` (:125) li conta fra le azioni che "cambiano il telaio": per "salva" non è vero (cambia il dato dei preset). Prende comunque il turno di scrittura del tick, che va bene; si corregge il Javadoc [letto; proposta].

### 2.2 `SavedData` sui quattro jar

[bytecode: `SavedData`, `SavedData$Factory`, `DimensionDataStorage`, `NbtIo`; per NeoForge anche `IOUtilities`; per il tipo `null` su Fabric la classe della libreria nominata nella riga]

| | 1.20.1 Forge e Fabric | 1.21.1 Fabric | 1.21.1 NeoForge |
|---|---|---|---|
| Metodi da ridefinire | `save(CompoundTag)`; `save(File)` | `save(CompoundTag, HolderLookup$Provider)`; `save(File, HolderLookup$Provider)` | come 1.21.1 Fabric |
| Fabbrica | non esiste | record `SavedData$Factory(Supplier costruttore, BiFunction<CompoundTag, Provider, T> lettore, DataFixTypes tipo)` | lo stesso, e un costruttore a due argomenti senza il tipo |
| `computeIfAbsent` | `(Function<CompoundTag,T>, Supplier<T>, String nome)` | `(SavedData$Factory<T>, String nome)` | come 1.21.1 Fabric |
| Costruttore dell'archivio | `(File, DataFixer)` | `(File, DataFixer, HolderLookup$Provider)` | come 1.21.1 Fabric |
| Aggiornatore dei dati | sempre quello dei `SavedData` | con tipo `null` il gioco base lancerebbe; una modifica della Fabric API (`PersistentStateManagerMixin.handleNullDataFixType`) rende il tag intatto. Il registro dei telai passa già `null` (`FrameStateSavedData.java:159-181`) | `null` ammesso: salta l'aggiornamento |
| Nome del file | `<nome>.dat` nella cartella `data` | uguale | uguale |
| Limite in lettura | nessuno (`NbtAccounter.UNLIMITED`) | nessuno (`unlimitedHeap()`) | nessuno |
| Scrittura del gioco | `new FileOutputStream(file)`: **tronca e riscrive sul posto** | `Files.newOutputStream(…, SYNC, WRITE, CREATE, TRUNCATE_EXISTING)`: **sul posto** | temporaneo, `force(true)`, spostamento atomico, su un thread di I/O |
| Dopo una `IOException` | scrive `Could not save data {}` e **fa lo stesso `setDirty(false)`** | uguale | `setDirty(false)` subito; l'errore lo scrive il thread di I/O |

- L'argomento con i registri (`HolderLookup$Provider`) serve a chi salva oggetti; per i preset (interi e testi) si ignora, come fa il registro dei telai [dedotto].
- **NeoForge, che cosa sta davvero nell'altro thread.** `SavedData.save(File, Provider)` chiama il `save(tag, provider)` della mod, ne fa `copy()` e solo allora passa a `IOUtilities.withIOWorker` la scrittura del file. Il codice della mod gira **sempre sul thread del server**, sui quattro [bytecode: `SavedData.save` 1.21.1-neoforge, istruzioni 7-54]. Un'altra mod potrebbe spostare i salvataggi altrove: i preset immutabili, che servono comunque alla vista (§3.4), coprono anche quel caso [dedotto].

### 2.3 Quando si scrive, e un file rovinato

- `ServerLevel.save` → `DimensionDataStorage.save()` → `save(File…)` di ogni dato in memoria; ognuno scrive solo se "da salvare" [bytecode].
- Quando: ogni 6000 tick su 1.20.1; su 1.21.1 un intervallo calcolato, 6000 tick a velocità normale; prima i giocatori, poi i livelli. In giocatore singolo anche quando si mette in pausa. All'arresto sempre, anche con `/save-off`; il salvataggio automatico invece salta i livelli con il salvataggio spento [bytecode: `MinecraftServer.tickServer`, `saveEverything`, `saveAllChunks`, `stopServer`; `IntegratedServer.tickServer`].
- Un crash perde quindi al più i preset salvati negli ultimi 5 minuti, se il salvataggio automatico è acceso: accettato in F:335 [dedotto].
- Il file si legge **alla prima richiesta**, non all'avvio: per i preset, quando qualcuno apre la prima stazione [bytecode: `computeIfAbsent`].
- Il gioco non apre né cancella i file di dati che nessuno chiede [bytecode: `readSavedData(nome)`; `save()` scorre solo ciò che è in memoria]. Un jar più vecchio lascia il file dov'è, e i preset tornano con il jar nuovo: F:329 confermato.
- **File rovinato** [bytecode: `readSavedData` sui quattro]: qualunque eccezione, del gioco o del lettore della mod, viene presa; una riga `Error loading saved data: <nome>` e nasce un dato **vuoto**, che al primo cambio riscrive il file. Senza difese, un byte rovinato cancella i preset di tutti al primo "salva". Per lo stesso motivo un errore nel lettore della mod vale come un file rovinato: il lettore non deve mai lanciare.

### 2.4 Il modello che c'è già [letto]

| Pezzo | Dove | Riuso per i preset |
|---|---|---|
| Apertura del dato, con la sola condizione di versione su `computeIfAbsent` | `M:compat/impl/FrameStateSavedData.java:159-181` | si copia la forma |
| Cartella dei dati | `:144-147` `dataFolder(server)`, visibile nel pacchetto | si chiama |
| "Il gioco non ha letto il file" | `:208-252` `afterUnreadFile`: prova a leggerlo da sé, poi `RegistryFile.recover` | si copia la forma, con messaggi propri |
| `save(File…)` ridefinito nelle due firme | `:454-474` | si copia |
| Scrittura che, se fallisce, resta da salvare e riprova, con un ERROR solo | `:504-518` `saveTo` | si copia |
| Sola lettura: `isDirty()` falso | `:383`, `:408-410` | si copia |
| **Scrittura sicura e recupero** | `M:compat/impl/RegistryFile.java` (247 righe): `write` :95, `read` :159, `recover` :174 | **si riusa com'è**: visibile nel pacchetto, lavora su file e tag, nessun log e nulla di specifico dei telai [letto] |
| Voci non lette tenute grezze e riscritte identiche | `M:compat/impl/FrameRegistryFormat.java:229` `entryKey`, `:246` `skip`, `:345` `putRaw` | si copia l'idea |
| Slot ↔ testo minuscolo, avvisi una volta sola | `M:compat/impl/SchemaIds.java:40`, `:45`, `:95` | si chiama |
| Leggere e scrivere la coppia di colori | `M:compat/impl/PieceTags.java:63` `readAppearance`, `:72` `writeAppearance`, visibili nel pacchetto | si chiamano sul compound di ogni slot, con le decalcomanie vuote: stessi 24 bit, stessa chiave assente |
| Accesso | `M:compat/Compat.java:45` e i suoi "holder" | nasce `Compat.presets()` |

Che cosa fa `RegistryFile.recover`: se il file non si legge ma la copia precedente (`…dat_old`) sì, sposta il file rovinato sotto `….unreadable-<data>-<ora>` e dà la copia; se non si legge nulla, **copia** il file rovinato da parte e dice `UNREADABLE`; se non riesce a metterlo da parte, `keptAs` è `null` [letto `:174-198`].

`M:configfile/ClientPrefsFile.java` è l'altro file che la mod riscrive (JSON, sul client). Non è il modello: sta sul PC del giocatore, non nel mondo.

### 2.5 Formato [proposta]

È quello di F:329, con i casi limite fissati.

```
data/redstone_exoframes_presets.dat   (NBT compresso, come ogni dato salvato del gioco)
{
  DataVersion: <int>,
  data: {
    schema: 1,
    players: {
      "<uuid in forma testuale>": {
        p1: { helmet: { color_primary: <int>, color_secondary: <int> }, torso: { … }, left_leg: { … } },
        p2: { … },
        p3: { … }
      }
    }
  }
}
```

- **Chiavi**: `color_primary`, `color_secondary`, `schema` ci sono (`M:compat/NbtKeys.java:35`, `:37`, `:152`); nuove `players` e `p1`-`p3`. Il Javadoc di `SCHEMA` parla del solo registro dei telai: si aggiorna. Slot in minuscolo con `SchemaIds.slotId`.
- **Assente = "niente", in tre livelli diversi**: colore assente = colore del livello; slot assente = quello slot non si tocca; preset assente = vuoto. Quindi uno slot presente ma vuoto (`helmet: {}`) è una coppia di due "colore del livello", **diversa** da uno slot assente. Lettore e scrittore devono distinguerli, e serve un test apposta.
- **UUID testuale**: come le sezioni `worn` e `placed` del registro [letto]; non cambia fra 1.20.1 e 1.21.1.
- **Limiti**: tre preset, sei slot, due colori da 24 bit. Il peso per giocatore ha quindi un tetto (§2.7); il numero di giocatori no, e le voci non scadono mai, come nel registro dei telai.
- Un mondo portato da 1.20.1 a 1.21.1 tiene il file: solo interi e testi, nulla che l'aggiornatore del gioco debba cambiare [dedotto].

### 2.6 Voci sconosciute o rotte [proposta]

| Nel file | Si legge | Si riscrive | Log |
|---|---|---|---|
| `schema` 1, o assente con `players` presente | normale | `schema` 1 | nessuna |
| `schema` maggiore di 1, o non numerico | ciò che le regole di oggi sanno leggere; **sola lettura** | mai | un ERROR una volta |
| chiave di `players` che non è un UUID, o valore che non è un compound | si salta | **identica**, grezza | un WARN per voce |
| `p1`-`p3` che non è un compound | preset vuoto | sparisce | un WARN |
| `p4`, slot sconosciuto | si ignora | sparisce al primo salvataggio di chiunque | un WARN |
| colore non numerico | colore del livello | chiave assente | nessuna |
| colore oltre 24 bit | `& 0xFFFFFF` | ridotto | nessuna |

- Le due righe dei colori sono la regola di `PieceTags.readColor` (`M:compat/impl/PieceTags.java:94-96`): stessa regola, stessa funzione, una fonte sola [letto].
- "Sparisce" per slot e preset sconosciuti si accetta con la regola che c'è già per il registro (`FrameRegistryFormat.java:53-60` [letto]): **chi aggiunge uno slot o un quarto preset alza lo `schema` di questo file**, e allora il jar vecchio lo apre in sola lettura.
- F:253 e F:419 dicono che in sola lettura "applica" funziona. Ha senso solo con uno `schema` più nuovo, letto con tolleranza: la striscia mostra ciò che si applicherebbe, quindi nessuna sorpresa. Con un file illeggibile non c'è nulla da applicare.

### 2.7 Quanto pesa

[misurato: file costruiti byte per byte nel formato di §2.5 e compressi con gzip livello 6; ogni giocatore ha tre preset pieni di sei slot]

| Giocatori | Prima della compressione, gambe con il solo primario | Compresso: 16 tinte / colori qualunque | Prima, gambe con il secondario | Compresso: 16 tinte / colori qualunque |
|---|---|---|---|---|
| 1 | 943 | 328 / 360 | 1 075 | 353 / 392 |
| 100 | 88 954 | 8 670 / 18 218 | 102 154 | 9 628 / 21 003 |
| 1 000 | 889 054 | 80 387 / 180 017 | 1 021 054 | 90 119 / 208 205 |
| 10 000 | 8 890 054 | 796 762 / 1 797 824 | 10 210 054 | 893 998 / 2 079 151 |

Il file si riscrive intero a ogni salvataggio in cui un preset è cambiato, sul thread del server. Fino a mille giocatori sono circa 200 KB compressi: non serve un file per giocatore.

### 2.8 Il secondario delle gambe

Cubi degli ossi `_p2` nelle due geometrie, somma dei quattro stati [misurato: conteggio nei due file `geo/*.geo.json`]:

| | elmo | torso | ogni braccio | ogni gamba |
|---|---|---|---|---|
| telaio di oggi | 8 | 68 | 16 | **0** |
| pesante | 140 | 104 | 28 | **80** (20 per stato) |

- La regola di F:243 (`PaintRegions.hasSecondary(slot)`, "vero se almeno un osso `_p2` ha un cubo", "ogni gamba 0") vale solo per il telaio di oggi. P:524 e P:1219 lasciano la scelta al piano della 4b-2 [letto].
- La risposta alla domanda 6 (F:523) è del 18/12: "fai tu per me è uguale". Il "solo il primario" è quindi una scelta di chi coordina, fatta per il telaio di oggi e prima che la grafica del pesante entrasse nel gioco [letto].
- Per i dati va bene qualunque scelta: `color_secondary` di una gamba si salva già. Serve solo che la regola riceva la corporatura, `hasSecondary(build, slot)`, e che server, schermata e piano dei preset usino la stessa funzione; la corporatura è già nella vista [letto: `StationView.java:52-54`].
- **Se il pesante ha il secondario alle gambe e il telaio di oggi no**: un preset salvato dal telaio di oggi ha le gambe con "colore del livello" come secondario, perché il formato non sa dire "questa regione non c'era". Applicato al pesante, riporta quel secondario al colore del livello, gratis. Si vede nella striscia prima di applicare: si accetta, ma va scritto [dedotto; proposta].
- Una gamba dipinta sul pesante e montata sul telaio di oggi tiene il secondario, invisibile, e torna a vedersi sul pesante [dedotto: `M:frame/FrameFitting.java:80-88` copia l'aspetto intero].

### 2.9 Prove da scrivere [proposta] e righe di log ammesse

- **JUnit in `compat/impl`** (modelli: `T:compat/impl/FrameStateSavedDataTest.java`, `T:compat/impl/RegistryFileTest.java`): andata e ritorno; **un tag scritto con le chiavi per esteso**, letto e riscritto identico; slot vuoto diverso da slot assente; voce con chiave non UUID riscritta identica (modello `skippedEntriesAreWrittenBackVerbatim` :508); `schema` 2 e non numerico in sola lettura (`newerSchemaIsStillReadOnly` :767, `nonNumericSchemaIsReadOnly` :793); file troncato con la copia buona (`truncatedFileWithAGoodPreviousCopyUsesTheCopy` :143); tutti e due rovinati (`bothDamagedIsReadOnlyAndKeepsTheFile` :177); scrittura fallita che resta da salvare (`failedWriteLeavesTheFileIntactAndTheDataDirty` :110).
- **In mondo**, sulle quattro varianti (modello `registryFileIsReadBack`, `M:gametest/ExoframeGameTests.java:2901`, con `GameTests.saveRegistry` e `readRegistry`, `M:compat/impl/GameTestsImpl.java:254-286`): salva un preset, fa salvare il gioco, riapre un secondo archivio sulla stessa cartella, ritrova il preset; un altro giocatore non ne ha.
- **`tools/log_allowlist.txt`**: ogni riga WARN o ERROR che nomina la mod e non è nell'elenco fa fallire i test in mondo. Un test con un file dei preset rovinato vuole le sue righe: quella del gioco (`Error loading saved data: redstone_exoframes_presets`) e quelle della mod, con il numero esatto, nello stesso commit [letto: intestazione del file e righe del registro].
- **`tools/check_sources.sh`**: ogni tipo nuovo di `core/` va nominato in almeno un test; condizioni di versione solo in `compat/` e `platform/`; niente Gson né Minecraft in `core/` [letto :10-52].

---

## 3. Che cosa viaggia verso il client

### 3.1 Oggi

- La vista (`M:core/station/StationView.java:52-54`, 13 campi) parte con l'apertura del menu (posizione 8 byte, UUID 16 byte, vista: `M:station/StationOpening.java:28-31`) e poi nel pacchetto `station_view` quando è **diversa dall'ultima mandata** (`M:station/StationMenu.java:414-433`), al più una volta per tick [letto].
- Il server la rifà a ogni tick in `StationMenu.viewFor` (:214-224): è il posto per costi, conti delle tinte e preset [letto].
- Vista più grande: **636 byte** (`T:station/StationViewCodecTest.java:200-201` impone ≤ 650 e = 636; :204 lo stesso per il pesante). Una vista piena e vera del test: 231 byte [misurato: lunghezza di `TODAYS_FULL_VIEW`].

### 3.2 Con la 4b-2

| Campo | Byte, caso peggiore | Conto |
|---|---|---|
| vista di oggi | 636 | 1 + 6 × 34 + 11 + 2 + 101 + 5 + 312 |
| due costi | 2 | 0-64 sta in un byte |
| sedici conti delle tinte | 80 | 16 × 5 (intero variabile). In pratica 1-2 byte l'uno: 37 posti × 64 = 2 368, o × 99 = 3 663 con le pile più alte di 1.21.1 |
| tre preset | 147 | 3 × (1 byte con un bit per slot + 6 × 2 interi da 4) |
| preset in sola lettura | 0 | bit 7 del byte delle bandierine, **l'ultimo libero** (`M:station/StationViewCodec.java:53-59`) |
| **totale** | **865** | pacchetto 870 (numero del menu), apertura 889 (+24) |

[calcolato]. Sotto il kilobyte di F:171 e lontano dai 32 600 byte dei dati di apertura. In un caso vero: 231 + 21 = 252 byte senza preset, 231 + 165 = 396 con tre preset pieni [calcolato].

Il bit 7 si legge bene: il codec usa `readUnsignedByte` (`StationViewCodec.java:126`) [letto].

### 3.3 Quando [dedotto da `StationMenu.java:397-433`]

- **All'apertura**, dentro la vista: la schermata non esiste mai senza preset, conti e costi, quindi non serve uno stato "in arrivo".
- **Dopo "salva"**: entro un tick, perché la vista rifatta è diversa. I preset di un giocatore li cambia solo lui.
- **A ogni altro cambio** (una tinta raccolta, un colpo al telaio, una risposta) la vista riparte **intera**, preset compresi. Limite teorico 870 byte × 20 = 17,4 KB al secondo per una schermata aperta [calcolato]. Un pacchetto a parte per i preset non serve.

### 3.4 Trappole [letto il codice, dedotto l'effetto]

1. **`int[]` nel record**: `StationMenu.java:425` confronta con `equals`; un array si confronta per identità, quindi ogni vista rifatta sarebbe "diversa" e partirebbe un pacchetto al tick per ogni schermata aperta. Servono `List` non modificabili (o record).
2. **Il contrario**: se la vista tenesse un riferimento alla lista viva dei preset, il cambio toccherebbe anche l'ultima vista mandata, le due risulterebbero uguali e **"salva" non arriverebbe mai al client**. `List.copyOf` nel costruttore del record, e preset immutabili.
3. **Le copie**: `withSelection` (:297) e `withReply` (:309) rifanno il record campo per campo; un campo dimenticato fa sparire preset o costi a ogni clic.
4. **I costruttori**: il record è costruito in 37 punti: 3 nel record stesso, 1 nel codec, 1 nei test in mondo, 11 in `StationViewCodecTest`, 5 in `StationLayoutTest`, 16 in `StationViewTest` [misurato: ricerca di `new StationView(`]. La corporatura è entrata con un campo in fondo e il vecchio costruttore tenuto come forma corta (:97-103). Lo stesso si può fare con **un solo** campo nuovo, un record annidato con costi, conti, preset e sola lettura: un costruttore in più, e nessuno di quei punti si tocca, salvo i tre del record e quello del codec [proposta].
5. **I test byte per byte**: `TODAYS_FULL_VIEW` (:48-60) e la vista nuda da 7 byte (:142) cambiano comunque, perché il formato si allunga. Il testo va rifatto apposta, non incollato dall'uscita.
6. **Contare le tinte**: sedici chiamate a `Payment.count` sono sedici giri su 37 pile per tick per schermata. Un giro solo che riempie sedici conti, accanto a `count` e sulla stessa `payable` (`Payment.java:111`), così si mostra ciò che si paga (F:873).

### 3.5 Che cosa mostra un client senza preset [proposta, da F:249-253]

| Caso | Che cosa arriva | Che cosa si vede |
|---|---|---|
| giocatore che non ne ha mai salvati | tre maschere a zero | tre righe "empty", "applica" spento, "salva" acceso |
| preset con slot che sul telaio di adesso non ci sono | la coppia c'è, il pezzo no | si vede nella striscia, non si applica e non costa |
| dato in sola lettura | bit 7 acceso | "salva" spento con "Presets are read-only on this server" (F:368); "applica" su ciò che si è letto |
| client con un jar **diverso** dal server | la vista ha più o meno byte di quanti ne aspetta | non è previsto: vedi sotto |

- Client e server con jar diversi, pacchetto `station_view`. Su **1.21.1** si decodifica dal flusso del gioco: byte avanzati = `IOException` "was larger than I expected" e connessione chiusa. Su **1.20.1** il gioco copia prima tutto il resto in un buffer a parte, quindi i byte in più non danno errore; quelli in meno sì [bytecode: `PacketDecoder.decode` sui quattro; `ClientboundCustomPayloadPacket(FriendlyByteBuf)` su 1.20.1; `CustomPacketPayload$1.decode` su 1.21.1].
- I dati extra dell'apertura passano invece nei pacchetti propri dei loader: non guardati.
- Il formato non ha un numero di versione, e la mod assume lo stesso jar sui due lati [dedotto]. Nulla da aggiungere.

### 3.6 La risposta "manca una tinta"

`station.missing` c'è ("You need: %s %s") e prende due argomenti: il numero come testo, il nome come chiave tradotta dal client. La chiave di una tinta, `item.minecraft.<nome>_dye`, ha 22-29 caratteri, sotto il tetto di 100 [calcolato; `StationView.MAX_TEXT`, `MAX_ARGS` 2]. Per "un colore che non viene da una tinta" la chiave `message…station.not_a_dye` di F:373 non esiste ancora [letto: `lang/en_us.json:74-81`].

---

## 4. I dati di oggi

### 4.1 Dove stanno i colori

| Dove | Chiavi | Lettore e scrittore |
|---|---|---|
| oggetto pezzo | radice `exoframes`: `color_primary`, `color_secondary` | `PieceTags.readAppearance` :63, `writeAppearance` :72, da `ItemDataAccessImpl` |
| telaio piazzato o indossato, nel registro | `pieces.<slot>.color_…` | la stessa coppia, da `FrameStateCodec` (:68 scrive, :162 legge) |
| oggetto telaio | radice `exoframes`: `pieces.<slot>.color_…` | la stessa coppia, da `ItemDataAccessImpl` (:68-76 legge, :98-104 scrive). Il telaio si raccoglie vuoto (`M:content/ExoframeItem.java:118`): pezzi dentro li mette solo un comando, e allora non si posa |
| riassunto della tuta sul segnaposto del torso, letto dal client | `visual.pieces.<slot>.color_…` | la stessa coppia, da `SuitSummaryTags` |
| entità del telaio piazzato | nulla: il riassunto si rifà dal registro (`M:entity/ExoframeEntity.java:217-227`) | nessuno |

Un lettore e uno scrittore soli per tutti i posti; chiave assente = colore del livello [letto].

### 4.2 Nulla cambia significato

- La 4b-2 scrive solo le due chiavi che esistono, con gli stessi valori di oggi (RGB a 24 bit). Il registro resta a `schema` 2 (`FrameStateSavedData.java:74`).
- Un jar precedente legge un telaio dipinto alla stazione e lo mostra dipinto: disegna già quei colori [dedotto: stesso codec, stesso renderer].
- Prima della 4b-2 **nessuna azione di sopravvivenza crea un colore**: li scrivono solo il comando di debug (`M:command/ExoframeCommand.java:223`, un RRGGBB qualunque sulle due regioni di ogni pezzo, gambe comprese) e i test. Un mondo vecchio giocato normalmente non ne ha [misurato: ricerca di `setAppearance(` e `new Appearance(` in `src/main`].
- Il giro di un pezzo tiene i colori: montare copia l'aspetto dell'oggetto (`FrameFitting.java:80-88`), smontare lo rimette nell'oggetto (`M:content/PieceItem.java:86-99`), anche con la durata piena [letto].

### 4.3 Che cosa si vede di nuovo [dedotto dal codice citato]

1. **Colori che non sono una tinta**, in un mondo dove si è usato il comando di debug: si mostrano, si tolgono (colore del livello, gratis), ma un preset che li contiene non si applica pagando (F:252).
2. **Un secondario sulle gambe** messo dal debug: invisibile sul telaio di oggi, visibile sul pesante, e non modificabile alla stazione se le gambe tengono il solo primario.
3. **Un pezzo dipinto e smontato non dice il suo colore**: il suggerimento ha la sola durata (`PieceItem.java:131-141`) e l'icona è una sola per livello. Il colore c'è e torna quando si rimonta. Non è un errore, ma il giocatore può credere di averlo perso.
4. **Le decalcomanie** stanno nello stesso `Appearance`: chi dipinge deve rifare il record con quelle che c'erano, non con una lista vuota.

### 4.4 Le prove che ci sono, e il buco

- Ci sono: andata e ritorno dell'aspetto nel registro (`T:compat/impl/FrameStateCodecTest.java:97`), colori ridotti a 24 bit e assenti (`T:compat/impl/PieceTagsTest.java:108`, `:125`), riassunto (`T:compat/impl/SuitSummaryTagsTest.java`), file dello schema 1 (`FrameStateSavedDataTest.java:264`), un record di prima del pesante scritto **con le chiavi per esteso** (`FrameStateCodecTest.java:126-154`, letto a :170-177 e confrontato con quello scritto a :188-190), e in mondo un elmo dipinto smontato e la vista di un telaio dipinto (`M:gametest/StationActionGameTests.java:320`, `M:gametest/StationMenuGameTests.java:639`) [letto].
- **Il buco**: i pezzi di quel record sono "senza colori né decalcomanie" (:144), e nessun test contiene `color_primary` o `color_secondary` per esteso; i due testi stanno solo in `NbtKeys.java:35,37`, in un Javadoc e in `docs/compat.md:393,399` [misurato: ricerca in tutto il repository]. I test scrivono e leggono con la stessa costante: se la costante cambia, passano tutti e i colori dei mondi spariscono. Finora non importava; dalla 4b-2 sono un acquisto del giocatore.
- **Da aggiungere** [proposta]: un secondo record scritto per esteso, con i due colori (uno solo su un pezzo, tutti e due su un altro), letto e riscritto identico; le stesse chiavi in un oggetto pezzo; il tag dei preset di §2.9.

### 4.5 Come si prova che i mondi vecchi si caricano [proposta]

1. `NbtKeys` cresce soltanto: nessuna costante esistente cambia. È un controllo sul diff.
2. I test per esteso di §4.4.
3. Il riavvio. Nel cloud nessuno script riapre un mondo: `tools/client/client_shot.sh:394` cancella la cartella del mondo a ogni esecuzione [letto]. "Restano dopo un riavvio" (F:454) si prova quindi in mondo, con il secondo archivio sulla stessa cartella (§2.9), e per davvero con un passo della checklist sul PC: dipingere, salvare un preset, uscire dal gioco, rientrare.
4. Un passo sul PC con il mondo della parte precedente e il jar nuovo: telai com'erano, nessuna riga sul registro nel log.

---

## 5. Riconoscere una tinta

### 5.1 `DyeItem` e `DyeColor`

[bytecode sui quattro]

- `DyeItem`: stesso codice sui quattro; pubblica, non finale; costruttore `(DyeColor, Item$Properties)`; `getDyeColor()` rende il campo.
- Il costruttore scrive sé stesso in una mappa statica colore → oggetto: **vince l'ultimo creato**. Con una mod che aggiunge una seconda tinta rossa, `DyeItem.byColor(RED)` dà l'oggetto di quella mod.
- `DyeColor`: 16 valori, stesso ordine (id 0-15), stessi nomi, stesso RGB sui quattro. **Corretto nella verifica**: qui c'era «stesso primo intero», come in M4:228; l'RGB è il **secondo** intero del costruttore, il primo è l'indice 0-15 [bytecode: `DyeColor.<clinit>` passa 0, "white", 16383998]. I 16 RGB della tabella F:230-239 sono tutti giusti: riletti anche facendo girare la classe, 16 uguali su 16 su 1.20.1-fabric, 1.21.1-fabric e 1.21.1-neoforge; su 1.20.1 l'intero si ritrova esatto dai tre `float` arrotondati [misurato: programma di venti righe sui jar del gioco].
- `byId` con un numero fuori da 0-15 rende il **bianco**, non un errore [bytecode; misurato con 16 e -1].
- **Fuori dal gioco** `DyeColor` si carica su tre varianti; su 1.20.1-forge il suo costruttore crea un'etichetta (`ItemTags.create`) e il gioco lancia "Not bootstrapped" [misurato: lo stesso programma sui quattro jar; bytecode del costruttore]. Nessun test JUnit della mod avvia il gioco [misurato: ricerca di `bootStrap`]. L'ordine della tavolozza si prova quindi in mondo (§5.5).
- Il colore come intero si chiede in modi diversi (tre `float` su 1.20.1, un ARGB su 1.21.1): la tabella propria `DyePalette` di F:228 è la strada giusta; si usano solo `getId()` e `getName()`, uguali sui quattro.

### 5.2 Che cosa fa il gioco base

`instanceof DyeItem` in ogni punto che accetta una tinta: pecore, collare di lupo e gatto, telaio dei banner, cuoio, stelle e scie dei fuochi. Unica eccezione le shulker su Forge e NeoForge, che guardano le etichette [bytecode: le classi dei quattro jar che nominano `DyeItem`].

### 5.3 Le etichette

[bytecode e file dei jar]

| | generale | per colore |
|---|---|---|
| gioco base, 1.20.1 e 1.21.1 | **nessuna** (`minecraft:dyeable` di 1.21.1 è ciò che si può tingere) | nessuna |
| Forge 1.20.1 | `forge:dyes` | `forge:dyes/<nome>` |
| Fabric 1.20.1 | `c:dyes` | `c:<nome>_dyes` |
| Fabric 1.21.1 | `c:dyes` | `c:dyes/<nome>` |
| NeoForge 1.21.1 | `c:dyes` | `c:dyes/<nome>` |

- La cartella cambia con la versione (`tags/items`, poi `tags/item`).
- Forge e NeoForge hanno `DyeColor.getColor(ItemStack)`: prima `instanceof DyeItem`, poi le etichette con un ciclo che si ferma **prima** del nero (`i < BLACK.getId()`). Una tinta nera riconoscibile solo dall'etichetta dà `null` [bytecode, istruzioni 21-58, uguale sui due].

### 5.4 Componenti, nomi, ricettario

- **Componenti (1.21.1)**: `DYED_COLOR`, `BASE_COLOR`, `MAP_COLOR` descrivono una cosa già colorata; nessuno dice "questo è una tinta" [bytecode: elenco di `DataComponents` sui due jar].
- **Nome dato all'incudine**: sta nello stack, e `ItemStack.getItem()` legge solo l'oggetto (vuoto = aria) sui quattro [bytecode]. Una tinta rinominata si riconosce e si paga come le altre; vale per qualunque altro dato, come per il materiale (F:873).
- **Ricettario**: verniciare alla stazione non è una ricetta, quindi non c'è nulla da sbloccare né da mostrare. Anche le ricette con cui il gioco colora il cuoio sono "speciali" (`CustomRecipe.isSpecial()` = vero) e il ricettario le salta [bytecode: `ServerRecipeBook`, sui quattro].

### 5.5 Quale strada [proposta]

**`stack.getItem() instanceof DyeItem tinta`, poi `tinta.getDyeColor().getId()`**, come dice F:228.

| Oggetto | Accettato? |
|---|---|
| le 16 tinte del gioco base, anche rinominate | sì |
| tinta di un'altra mod fatta con `DyeItem` (o una sua sottoclasse) e uno dei 16 colori | sì, vale come quella del gioco base |
| oggetto di un'altra mod che sta solo in un'etichetta "tinte" | no, come per pecore, cuoio e banner del gioco base |
| `DyeColor` aggiunto da un'altra mod oltre i 16 | no: gli id da 16 in su si ignorano, altrimenti il conto esce dai sedici posti [dedotto] |

- Accettare anche le etichette vorrebbe 17 file per ogni nome di cartella o una cucitura con tre nomi diversi, e il nero trattato a parte. Il giocatore non se l'aspetta: il gioco base non lo fa [dedotto da §5.2 e §5.3].
- **Il nome della tinta che manca**: dall'oggetto del gioco base, `item.minecraft.<nome>_dye`, mai da `DyeItem.byColor` (§5.1). I nomi inglesi arrivano a 14 caratteri ("Light Gray Dye", "Light Blue Dye").
- `DyePalette` sta in `core/` e non può nominare `DyeColor`: ordine e nomi si legano al gioco con un test in mondo sui 16 `getId()` e `getName()`, sulle quattro varianti [proposta].

---

## 6. Scelte per il progettista

1. **Convalida**: due `int`, 0-64, con `nonNegative` e una costante sola, usata anche dal record della vista. Perché: l'aiuto c'è; una costante sola evita due limiti diversi.
2. **Scrittura dei preset con `RegistryFile`, non con il salvataggio del gioco** (cambia F:335). Perché: su tre varianti il gioco riscrive sul posto, e un arresto a metà rovina i preset di tutti; dopo un errore non riprova; così le quattro varianti fanno lo stesso, sul thread del server, con una copia precedente. Costa due metodi ridefiniti, già scritti nel registro dei telai.
3. **File illeggibile** (cambia F:336): prima la copia precedente. Se non si legge neanche quella, **ripartire vuoti e scrivibili** se il file rovinato è stato messo da parte (`keptAs` non nullo), altrimenti sola lettura. Perché: la sola lettura lascia un giocatore singolo con "salva" spento per sempre finché non cancella un file a mano; sono preferenze, e il file rovinato resta accanto. Resta la sola lettura per uno `schema` più nuovo. L'alternativa è F:336 com'è: più prudente, ma senza uscita dal gioco.
4. **Una classe nuova `PresetSavedData` che copia la forma, senza una base comune con `FrameStateSavedData`**. Perché: il registro dei telai è il codice che, se si rompe, duplica o perde oggetti; non si riscrive per dei colori. In comune c'è già `RegistryFile`.
5. **Formato di F:329, `schema` 1**, con slot vuoto diverso da slot assente e le regole di §2.6.
6. **Secondario delle gambe per corporatura**, `hasSecondary(build, slot)`: spento sul telaio di oggi, **acceso sul pesante**. Perché: sul pesante 40 cubi per stato resterebbero del colore del livello per sempre, e il motivo del "solo primario" (nessun cubo) lì non c'è. Il proprietario ha lasciato la scelta ("fai tu", F:523) e P:524 la dà al piano: decide chi coordina, e al proprietario si dice. Finché non è deciso vale "solo il primario" per tutti e due, come nelle regole di questa ricognizione. Con il secondario acceso ridipingere tutto un pesante costa, al prezzo di base, 12 tinte invece di 10. Se resta spento ovunque, il test sulla geometria non può essere "vero se c'è un cubo": serve una tabella scritta.
7. **Vista**: un solo campo nuovo, un record con costi, sedici conti, tre preset e sola lettura; liste non modificabili; bit 7 per la sola lettura. Il tetto del test sale da 650 a sotto 1 024, con il numero esatto.
8. **Tinte con `instanceof DyeItem`**, niente etichette né componenti; nome della tinta dal gioco base.
9. **"Salva" da un telaio senza pezzi: rifiutato** (spento nella schermata, controllato sul server). Perché: scriverebbe un preset vuoto sopra uno buono.
10. **Salvare un preset segna solo "da salvare"**, senza scrittura immediata né all'uscita del giocatore. Perché: un crash perde al più 5 minuti di preferenze (F:335), e nessun oggetto.
11. **Il file si legge alla prima stazione aperta**, non all'avvio. Perché: è il comportamento del gioco e non costa nulla; l'ERROR di un file rovinato compare allora. Se lo si vuole all'avvio, il gancio c'è (`RepairMaterial.register()`, :50-51), ma su Fabric i test in mondo non lo ricevono.
12. **Test con le chiavi per esteso** per i colori e per i preset (§4.4). Perché: è l'unica difesa contro un cambio di nome che cancella i colori dei mondi.
13. **Un testo "gratis" senza la creativa** ("Free"), accanto a "Free in creative". Perché: il colore del livello è gratis sempre, e con una delle due chiavi a 0 lo è tutto (§1.3).

---

## 7. Rischi

1. Un decimale o un testo in una delle due chiavi fa tornare ai predefiniti **tutta** la config del server (§1.4). C'era già per ogni chiave intera; il README lo dice, ma due chiavi "di prezzo" invitano a scrivere 0.5.
2. Una chiave dimenticata in `validate` non fa nulla, in silenzio (§1.3).
3. Il lettore dei preset che lancia equivale a un file rovinato, per tutti i giocatori (§2.3).
4. `int[]` o liste vive nella vista: un pacchetto al tick, oppure un "salva" che non arriva mai (§3.4).
5. Il bit 7 è l'ultimo libero nel byte delle bandierine: la prossima bandierina vuole un byte nuovo.
6. `TODAYS_FULL_VIEW` riscritto copiando l'uscita del codec: il test non proverebbe più nulla.
7. Dipingere senza tenere le decalcomanie le cancella: oggi non se ne mettono in gioco, quindi se ne accorgerebbe solo M5.
8. Righe WARN o ERROR nuove senza la voce in `tools/log_allowlist.txt`: test in mondo rossi.
9. Il giocatore che smonta un pezzo dipinto non vede il colore sull'oggetto e può crederlo perso (§4.3).
10. Le voci dei preset non scadono: su un server pubblico molto grande il file cresce per sempre (circa 2 MB compressi per 10 000 giocatori nel caso peggiore, §2.7).

---

## 8. Frasi sbagliate o non più vere

| Dove | Che cosa dice | Com'è |
|---|---|---|
| F:335, F:543 | la copia a ogni cambio serve perché su NeoForge 1.21.1 `save` può arrivare da un altro thread | il `save` della mod gira sempre sul thread del server; nell'altro va solo la scrittura di un tag già copiato (§2.2). Con `RegistryFile` non ci va nulla. I preset immutabili servono, ma per la vista (§3.4) |
| F:335 | "scrittura con il salvataggio del gioco" | su tre varianti tronca il file sul posto e dopo un errore non riprova |
| F:336 | file illeggibile = sola lettura | non considera la copia precedente, che con `RegistryFile` c'è |
| F:328 | M4 scrive nel registro solo chiavi che un jar della milestone 3 legge già | dal pesante c'è anche `build` (`NbtKeys.java:126`), e `unlit` nel riassunto (:139). Resta vero per la 4b-2 |
| F:243 | `PaintRegions.hasSecondary(slot)` legata ai cubi; "ogni gamba 0" | vale per il telaio di oggi; sul pesante 20 cubi per gamba e per stato |
| F:352, F:454 | la 4b aggiunge "le altre quattro chiavi" | due ci sono dalla 4b-1; ne restano due |
| F:823 | la vista più grande sta sotto i 650 byte | vero per la 4b-1 (la riga lo dice); con la 4b-2 865, dentro il kilobyte che la stessa riga lascia |
| F:245, F:252, F:253, F:368-374 | testi in italiano | la mod è solo in inglese (F:942-950): vale la colonna inglese |
| F:153, F:369 | "Gratis in creativa" è il solo testo per un'azione che non costa | falso in sopravvivenza per il colore del livello e per un costo a 0: serve un testo in più (§1.3) |
| F:419 | in sola lettura "applica" funziona | solo con uno `schema` più nuovo; con un file illeggibile non c'è nulla da applicare |
| C:180-181 | `station` ha solo `reachBlocks`; righe 128-134 | tre chiavi, righe 141-145 |
| C:§3.2 | "per un testo non c'è nessun aiuto" | c'è `itemId` (`ConfigValidation.java:410`) |
| C:§3.3 | nessun gancio d'avvio del server nel codice | c'è, `M:station/RepairMaterial.java:50-51` |
| C:§3.4 | manca il caso del file della 4a | c'è, `ConfigFileTest.java:171`; ora manca quello della 4b-1 |
| C:§3.2 | riga del `README.md:36` | `README.md:41` |
| Q:§8 | che un jar vecchio non apra il file dei preset è una deduzione | confermato nel bytecode (§2.3) |

**Confermate**: la tabella dei 16 colori (F:230-239), `instanceof DyeItem` sui quattro (F:228), il formato del file (F:329), "meno di un kilobyte" (F:171), gli argomenti della risposta (F:822).

---

## 9. Punti aperti

| Che cosa | Che cosa lo chiude |
|---|---|
| Il secondario delle gambe sul pesante (scelta 6) | la decisione di chi coordina nel piano. La aiuta uno scatto del pesante con le gambe a due colori: il comando di debug le dipinge già (§4.2) |
| Preset illeggibili: ripartire o sola lettura (scelta 3) | la decisione di chi coordina: i dati reggono tutte e due |
| Un riavvio vero, con client e mondo riaperto | un passo della checklist sul PC (§4.5) |
| Che cosa fa il client con byte in più nei dati di apertura, se il suo jar è diverso (§3.5) | una lettura dei pacchetti d'apertura dei loader; serve solo se si vuole reggere due jar diversi |

---

## 10. File da toccare

**Nuovi**: `M:core/station/DyePalette`, `PaintRegions`, `ColorPreset`, `PresetPlan`; `M:compat/PresetAccess`; `M:compat/impl/PresetAccessImpl`, `PresetSavedData`; i loro test.

**Da cambiare**
- Config: `ExoframesConfig`, `ConfigValidation`, `ExoframesConfigTest`, `ConfigFileTest`, `README.md`.
- Vista: `StationView`, `StationViewCodec` (e il suo Javadoc, che conta i byte), `StationMenu.viewFor`, `StationViewTest`, `StationViewCodecTest`.
- Azioni: `StationActions` (`handled`, `press`), `StationAction` (Javadoc di `writes`), `Payment` (il conto delle sedici tinte), `StationTexts`.
- Dati: `NbtKeys` (`players`, `p1`-`p3`, Javadoc di `SCHEMA`), `Compat` (`presets()`), `GameTests` e `GameTestsImpl` (salvare e rileggere i preset nei test), `FrameStateCodecTest` e `PieceTagsTest` (chiavi per esteso).
- Documenti e strumenti: `docs/compat.md` (le interfacce comuni diventano dieci, :14; tabella NBT :385-402; che cosa fare se il file dei preset non si legge, accanto a :439-448), `tools/log_allowlist.txt`, la checklist della 4b intera (`docs/test-in-gioco/m4b-riparare-verniciare.md`, F:796).
