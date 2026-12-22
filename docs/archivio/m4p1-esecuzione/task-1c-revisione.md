### Spec Compliance

- ✅ **Conforme alla specifica.** I 9 file del diff (commit `35dd0bc`) sono gli 8 della lista "Files" del brief più `SuitRendererImpl.java`, che l'incarico ammette per la sola frase del Javadoc. Ogni file ha il suo hunk e i valori sono quelli del brief alla lettera. Niente sotto `graphify-out/`. I percorsi Java qui sotto sono relativi alla radice dei package della mod, come nel brief.
  - `client/HeavyReach.java:22,33,41`:
    - `onBlockRange(double)` e `onEntityRangeSqr(double)` restituiscono `vanilla`, e `onPicked()` è vuoto.
    - Il Javadoc di classe (`:3-9`) dice che sono i punti d'ingresso del mixin di Fabric 1.20.1 e rinvia le regole alla portata (design §3.4, §10.2).
    - Niente import; nessun chiamante fuori dal mixin.
  - `mixin/client/fabric/GameRendererReachMixin.java:27-40`: `@Mixin(GameRenderer.class)` con tre agganci, ciascuno una sola chiamata, e nessun gestore con il nome del bersaglio:
    - `@ModifyVariable(method = "pick(F)V", at = @At(value = "STORE", ordinal = 0), ordinal = 0)` → `exoframes$blockRange(double)` → `HeavyReach.onBlockRange`;
    - `@ModifyConstant(method = "pick(F)V", constant = @Constant(doubleValue = 9.0))` → `exoframes$entityRangeSqr(double)` → `HeavyReach.onEntityRangeSqr`;
    - `@Inject(method = "pick(F)V", at = @At("TAIL"))` → `exoframes$afterPick(float, CallbackInfo)` → `HeavyReach.onPicked()`.
  - `src/main/resources-mc1.20.1/redstone_exoframes.fabric.mixins.json:1-14` e `src/main/resources-mc1.21.1/redstone_exoframes.fabric.mixins.json:1-12` sono, chiave per chiave, i due JSON del brief:
    - `required` true, `minVersion` 0.8, il package `...mixin.client.fabric`;
    - `JAVA_17` / `JAVA_21`;
    - `client` `["GameRendererReachMixin"]` / `[]`; `mixins` e `server` vuote;
    - `defaultRequire` 1, nessun `refmap`.
  - `src/main/resources/fabric.mod.json:15`: `"mixins": ["redstone_exoframes.mixins.json", "redstone_exoframes.fabric.mixins.json"]`.
  - `build.gradle.kts`:
    - `:198`: `if (variant != "1.20.1-fabric") java.exclude(".../mixin/client/fabric/**")`, subito dopo l'esclusione della grandezza (`:193`), con un commento dello stesso tipo (`:194-197`);
    - `:207`: `if (loader != "fabric") exclude("redstone_exoframes.fabric.mixins.json")` in `processResources`, con il commento dei metadati esteso (`:202-203`).
  - `tools/check_jars.sh:248-338`: il controllo (e3) sta dopo il `case` di (e2) e prima di (f) (`:340`), con il commento di testa nella forma di (e2). Copre ogni punto del brief.
    - Jar Forge e NeoForge (`:273-287`): né la configurazione né classi nella cartella, e né `MANIFEST.MF` (con le righe riunite) né `mods.toml` né `neoforge.mods.toml` la nominano.
    - I due jar Fabric:
      - la configurazione alla radice (`:288-289`), con JSON non valido segnalato (`:290-295`);
      - `required` (`:297`), `defaultRequire` (`:299`), `compatibilityLevel` della versione (`:301`), niente `refmap` (`:303`), package uguale alla cartella (`:305`);
      - le sezioni, con `client` esattamente `[MIXIN]` solo su 1.20.1 (`:307-311`);
      - la configurazione elencata come stringa in `"mixins"` di `fabric.mod.json` (`:312-317`).
    - Le classi della cartella:
      - su 1.21.1, nessuna (`:318-322`);
      - su 1.20.1, esattamente `GameRendererReachMixin.class` (`:323-327`), con `Lnet/minecraft/class_757;` e `method_3190(F)V` e senza `pick(F)V` né `net/minecraft/client/renderer/GameRenderer` (`:268-269`, `:329-335`).
    - Ogni problema passa da `err` e diventa una riga `FAIL: <jar>: ...` (`:338`).
  - `docs/compat.md`:
    - "Mixin" (`:301-306`): dove sta la configurazione e chi la legge (`:304`); perché la classe è solo nel jar di 1.20.1-fabric (`:305`); i tre agganci, con i nomi nel jar `method_3190(F)V` e `Lnet/minecraft/class_757;` (`:302`); i punti d'ingresso di `HeavyReach`, che oggi non cambiano nulla (`:303`); (e3) con le sei prove (`:306`).
    - "Limiti noti e rinvii" (`:442`): l'incompatibilità con un'altra mod che riscrive `GameRenderer.pick` (`defaultRequire` 1, design §3.4), con il "da verificare" di design §10.2.
  - Il rilievo della revisione precedente è corretto: `docs/compat.md:208` e `compat/impl/client/SuitRendererImpl.java:55-56` dicono "una volta sola per sessione e per corporatura". In `SuitRendererImpl.java` il diff tocca solo quella frase (un hunk: una riga tolta, due aggiunte).
- ✅ **Vincoli globali.**
  - Un solo mixin nuovo, nella configurazione nuova.
  - La configurazione di oggi e (e2) non cambiano. Nessun file `redstone_exoframes.mixins.json` è nel diff, e l'hunk di `tools/check_jars.sh` aggiunge soltanto le righe 248-339 (92 aggiunte, l'ultima è la riga vuota di separazione; nessuna tolta).
  - Nessuna direttiva Stonecutter, nessun pacchetto e nessun evento nuovo.
  - Il codice client sta solo in `client/` e `mixin/client/fabric/`.
  - Righe aggiunte dei file non Markdown: l'unico carattere non ASCII è "§" (10 volte); nessun apostrofo tipografico; nessuna riga oltre 120 caratteri.
  - Righe aggiunte di tutti i file:
    - nessuna di queste parole: piano, task, revisione, review, ruling, spike, decisione, registro, rapporto;
    - nessun nome di modelli o fornitori e nessun indirizzo email;
    - le sole citazioni sono "design exoframe pesante §3.4 / §10.2 / §4.5" e "design §13", quest'ultima nel paragrafo di oggi riscritto a `docs/compat.md:208`.
  - I messaggi `FAIL` di (e3) sono in italiano come quelli di oggi dello script (`tools/check_jars.sh:177-195`): è la convenzione degli strumenti, non quella dei log della mod.
  - Il messaggio del commit è quello del brief.
- ✅ **Le sei prove negative** (design §10.2), rilette sul codice di (e3). Ogni difetto ha un ramo che stampa la sua riga:
  - `client` piena su 1.21.1-fabric → `:307-311`;
  - configurazione nel jar Forge → `:274-275`;
  - classe tolta da 1.20.1-fabric → `:326-327`;
  - configurazione tolta da `"mixins"` → `:316-317`;
  - classe con i nomi Mojang → `:329-335`;
  - classe nel jar NeoForge → `:276-278`.

  Le righe `FAIL` del rapporto (righe 132-152) hanno esattamente il formato di quei `print`. La RED sui jar della BASE (rapporto, righe 98-104) mostra le cinque righe che quel codice dà su jar senza configurazione né classe.
- ✅ **Extra giustificati, non rilievi.**
  - La settima prova (`tools/check_jars.sh:284`): `MixinConfigs: ` con i due nomi fa 82 byte, e il manifest spezza a 72.
  - Il `refmap` vietato anche su 1.21.1 e l'elenco in `"mixins"` solo come stringa, come vuole (e2).
  - Le frasi rese vecchie dal task, aggiornate in `build.gradle.kts:106-113,181-186` e `docs/compat.md:196,284,307-309,359`. `docs/compat.md:196` ("Cuciture client") e `:359` (la tabella delle API) stanno fuori dalle due sezioni che il brief nomina. Per toccarle il rapporto cita una decisione del piano che il brief non riporta, e quell'autorità non l'ho verificata. Le ho giudicate nel merito: tutte e due erano diventate false con questo task, e ora sono esatte.
  - Le dimensioni: i due file nuovi hanno 43 righe ciascuno; `tools/check_jars.sh` passa da 303 a 395 righe (+92, tutte di (e3)).
- ⚠️ **Non verificabile dal diff.**
  - **Gli agganci nel client.** Che i tre agganci si applichino nel client di 1.20.1-fabric, dove con `defaultRequire` 1 un punto mancato ferma l'avvio. Il brief lo assegna al Task 1d. Qui lo sostengono solo i nomi nel jar ((e3) e il `javap` del rapporto) e i server dei test in mondo, che leggono la configurazione senza errori (rapporto, righe 209-214).
  - **I fatti javap.** Su `pick`: l'unico `pick` della classe, il primo `dstore_3` dopo `getPickRange()`, un solo `ldc2_w 9.0d`, le uscite anticipate prima della coda. Poi le due regole del server citate a `docs/compat.md:301`. Vengono dal design §10.2 e dal rapporto; non li ho rifatti.
  - **I conteggi e i controlli.** 458 JUnit e 286 test in mondo per variante, `OK jars`, `OK sources` (comprese le regole 7 e 8 con il sotto-package `mixin/client/fabric/`): li dà il rapporto; non li ho rilanciati.
  - **Le cartelle delle prove negative.** Stanno nel blocco appunti di chi ha implementato: ho verificato il codice che le fa fallire, senza rieseguirle.
- **Controlli fuori dal diff** (per ciascuno, il rischio e che cosa ho guardato):
  - Il diff letto in due passate (righe 1-457 e 450-552 del file del diff, per il limite di lettura): nessun hunk tagliato a metà funzione.
  - **I file cambiati, aperti a HEAD** (`35dd0bc`, il commit in revisione). Solo con `grep -n`, `sed -n` e `wc -l`, per i numeri di riga di questo rapporto e per i rischi qui sotto: `build.gradle.kts`, `tools/check_jars.sh`, `docs/compat.md`, `client/HeavyReach.java`, `mixin/client/fabric/GameRendererReachMixin.java` e `compat/impl/client/SuitRendererImpl.java` (`:67-80`, `:169-180`).
  - **`variant`.** Rischio: non definita, o di forma diversa da `1.20.1-fabric`. Controllo: `build.gradle.kts:6`, `variant = stonecutter.current.project` (per esempio `1.20.1-forge`).
  - **Il `compatibilityLevel` di (e3).** Rischio: lo confronta con un valore letto dal jar stesso. Controllo: `tools/check_jars.sh:128-129`, dove il valore è fissato dalla versione.
  - **`fail=1` di `err`.** Rischio: si perde in una sottoshell. Controllo: `err` mette `fail=1` (`:8`), e il `while ... <<< "$problems"` di `:338` gira nella shell corrente, quindi `fail=1` resta.
  - **(e3) e (e2).** Rischio: le due divergono. Controllo: letto `tools/check_jars.sh:176-196`: stessi controlli, stessi messaggi (Minor 1).
  - **La forma del mixin.** Rischio: una classe di mixin del package che non si carica. Controllo: è la stessa forma `abstract class` dei sette mixin di oggi (da `mixin/PlayerSize120Mixin.java:23` a `mixin/client/PlayerRendererMixin.java:39`).
  - **Il marcatore `pick(F)V`.** Rischio: un falso positivo sui nomi `exoframes$afterPick` e `onPicked`. Controllo: il marcatore è minuscolo e porta il descrittore, mentre i nomi hanno "Pick" maiuscolo e nessun `(F)V` attaccato. La GREEN `OK jars` lo conferma.
  - **La frase "per corporatura".** Rischio: la frase corretta è falsa. Controllo nel Minor 3.
  - **L'elenco degli avvisi.** Rischio: cambiare il testo del log tocca `tools/log_allowlist.txt`. Controllo: grep di `Suit geometry has no bones` nell'elenco, senza risultati.
  - **La nota di memoria.** Rischio: una nota di memoria superata. Controllo: `docs/memoria/trappole.md:105` (Minor 4).

### Strengths

- Gli agganci, i nomi dei gestori, le firme di `HeavyReach` e i due JSON sono quelli del brief alla lettera. Il mixin è senza stato e senza logica, nella forma dei mixin di oggi.
- (e3) ha lo schema di uscita di (e2) (`|| problems="... non eseguito"`, `while ... <<<`).
  - Una configurazione mancante o non JSON dà righe `FAIL`, non un errore dello script (`:288-295`).
  - Dopo un JSON rotto controlla ancora l'elenco e le classi; (e2) invece esce (`:178`).
- Il manifest si riunisce prima della ricerca (`:284`). Senza questo, un `MixinConfigs` con i due nomi, spezzato a 72 byte, sfuggirebbe al controllo. Lo prova una settima prova, che verifica che il nome sia davvero spezzato nei byte.
- La RED sui jar della BASE è onesta. Sulle stesse sette cartelle lo script della BASE dice `OK jars`: è la prova che (e2) non vede quei difetti.
- `docs/compat.md` è aggiornato anche nelle frasi diventate false: "di quattro tipi", "Configurazione", "Come arriva al loader", "Nessun refmap", la riga della tabella. In più, a `:442`, il "dedotto, non provato" di ciò che il gioco non ha mostrato.
- Il rapporto dichiara da sé tre cose: il rumore della build, il testo del log rimasto e la nota di memoria superata.

### Issues

#### Critical (Must Fix)

Nessuno.

#### Important (Should Fix)

Nessuno.

#### Minor (Nice to Have)

1. **`tools/check_jars.sh:297-304` ripete quattro controlli di (e2)**: `required`, `defaultRequire`, `compatibilityLevel` e `refmap` di `tools/check_jars.sh:179-184,191-192`, con gli stessi messaggi.
   - È Minor per quello che si ripete: quattro asserzioni di una riga, indipendenti fra loro, non un blocco di logica.
   - Il rischio è che le due copie divergano.
   - Come sistemare: una funzione Python comune ai due blocchi. Si può fare solo quando (e2) si riapre, perché in questo pezzo (e2) non cambia (Global Constraints).
2. **L'uscita della build non è pulita.** Il rapporto (righe 250-251) dichiara avvertenze di deprecazione del compilatore Kotlin per `build.gradle.kts:82-99`, il blocco `loom.runs`.
   - Quelle righe il diff non le tocca: il primo hunk parte dalla `:99` con sole righe di contesto fino alla `:108`.
   - Sono avvertenze preesistenti, uscite perché lo script si è ricompilato.
   - Da sistemare a parte, o da annotare nella memoria del progetto: decide chi coordina.
3. **Nota per chi coordina, non un difetto di questo task: il testo del log.** `compat/impl/client/SuitRendererImpl.java:153` scrive ancora `(logged once per session)`, in contrasto con il Javadoc corretto (`:55-56`) e con `docs/compat.md:208`.
   - Il Javadoc e il documento sono giusti, il log no. `reportedMissing` è un campo d'istanza (`SuitRendererImpl.java:74`, usato a `:174`), e c'è un `SuitRendererImpl` per corporatura per tutta la sessione: l'holder statico di `compat/client/ClientCompat.java:49`, una `EnumMap` mai svuotata a `:66`, `computeIfAbsent` a `:85`. Lo stesso nome può quindi uscire due volte per sessione.
   - Il task poteva toccare il file solo per la frase del Javadoc. La riga non è in `tools/log_allowlist.txt`, quindi cambiarla non tocca l'elenco. Va a un task che modifica `SuitRendererImpl.java`, per esempio quello del limite della testa.
4. **Nota per chi coordina: la nota di memoria.** `docs/memoria/trappole.md:105` dice che ogni mixin nuovo va "nelle liste del controllo (e2)". Un mixin della configurazione solo di Fabric va invece in (e3). Il file è fuori dall'elenco del task.

### Assessment

**Task quality:** Approved

**Reasoning:** Il diff fa esattamente il Task 1c: la configurazione solo di Fabric piena su 1.20.1, vuota su 1.21.1 e assente da Forge e NeoForge, il mixin con i tre agganci neutri compilato solo in 1.20.1-fabric, e (e3), che copre ogni punto del brief con un ramo per ciascuna delle sei prove negative. Restano solo rilievi minori e la prova nel client, che il brief assegna al Task 1d.
