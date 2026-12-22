# Task 1c: rapporto dell'implementatore

Stato: DONE_WITH_CONCERNS (una decisione per chi coordina: il testo del log di `SuitRendererImpl`, riga 152; gli
altri dubbi in fondo sono note per il revisore e per il Task 1d).

## Punto di partenza

- Ramo `m4p1-pesante`, BASE `9a0a97d17b4a119ddd6268ed6649389e5215f7a0` (albero pulito, HEAD = BASE).
- Attesi: 458 JUnit e 286 test in mondo per variante, come dopo il Task 1b; `OK jars` con il controllo nuovo (e3).
- Il grafo di `graphify-out/` riflette la BASE: non l'ho aggiornato e non ho toccato nulla li' (lo fa chi coordina);
  e' indietro rispetto al codice di questo task (`client/HeavyReach`, `mixin/client/fabric/GameRendererReachMixin`).

## Commit

- `35dd0bc` client, build, tools: la configurazione dei mixin solo di Fabric, con i tre agganci della mira che non
  cambiano ancora nulla, e il controllo (e3). Genitore `9a0a97d` (la BASE): il diff del task e' `git diff 9a0a97d
  35dd0bc`. Firmato dall'ambiente (un'intestazione `gpgsig`), 9 file, 238 righe aggiunte e 16 tolte, albero pulito
  dopo il commit. Non pushato.

## Che cosa ho fatto

- **`client/HeavyReach`** (nuovo, `public final class`, costruttore privato, Java puro): i tre punti d'ingresso
  `public static double onBlockRange(double vanilla)`, `public static double onEntityRangeSqr(double vanilla)`,
  `public static void onPicked()`, che danno il valore ricevuto e non fanno nulla. Javadoc: i punti d'ingresso del
  mixin di Fabric 1.20.1; le regole (portata e scarti) arrivano con la portata, design exoframe pesante §3.4, §10.2.
  Sta nei quattro jar (codice comune); lo chiama solo il mixin.
- **`mixin/client/fabric/GameRendererReachMixin`** (nuovo, `@Mixin(GameRenderer.class)`, `abstract class` del package
  come gli altri mixin): i tre agganci di "La mira di Fabric 1.20.1", alla lettera, ciascuno una sola chiamata:
  `@ModifyVariable(method = "pick(F)V", at = @At(value = "STORE", ordinal = 0), ordinal = 0)` ->
  `exoframes$blockRange(double)` -> `HeavyReach.onBlockRange`;
  `@ModifyConstant(method = "pick(F)V", constant = @Constant(doubleValue = 9.0))` ->
  `exoframes$entityRangeSqr(double)` -> `HeavyReach.onEntityRangeSqr`;
  `@Inject(method = "pick(F)V", at = @At("TAIL"))` -> `exoframes$afterPick(float, CallbackInfo)` ->
  `HeavyReach.onPicked()`. Nessun gestore porta il nome del bersaglio. Prima di scriverlo ho rifatto io il javap sul
  jar di 1.20.1 con i nomi Mojang della cache di Loom: `pick(float)` e' l'unico `pick` di `GameRenderer`; il primo
  `dstore` (`dstore_3`) segue `MultiPlayerGameMode.getPickRange()`; c'e' un solo `ldc2_w 9.0d`; tre `return` (due
  uscite anticipate senza entita' o senza livello, poi quello finale, la coda). Sul jar intermediary:
  `class_757.method_3190(float)`, con un solo `9.0d`.
- **Le due configurazioni** `redstone_exoframes.fabric.mixins.json`: in `src/main/resources-mc1.20.1/` quella del
  brief (`JAVA_17`, `"client": ["GameRendererReachMixin"]`, `mixins` e `server` vuote, `required` true,
  `minVersion` 0.8, `defaultRequire` 1, package `com.toxineren.exoframes.mixin.client.fabric`), in
  `src/main/resources-mc1.21.1/` la stessa con `JAVA_21` e `"client": []`; formattate come la configurazione comune.
- **`fabric.mod.json`**: `"mixins": ["redstone_exoframes.mixins.json", "redstone_exoframes.fabric.mixins.json"]`.
- **`build.gradle.kts`**: accanto all'esclusione della grandezza, con un commento dello stesso tipo,
  `if (variant != "1.20.1-fabric") java.exclude("com/toxineren/exoframes/mixin/client/fabric/**")`; in
  `processResources`, accanto alle esclusioni dei metadati e nel loro commento,
  `if (loader != "fabric") exclude("redstone_exoframes.fabric.mixins.json")`. Aggiornate anche due frasi dei commenti
  che la seconda configurazione rendeva incomplete: il blocco "Mixin" sopra `loom.forge.mixinConfig` (la seconda
  configurazione la elenca solo `fabric.mod.json`) e quello delle risorse per versione ("le due configurazioni dei
  mixin della sua versione"). Il titolo citato `"Mixin (mixin/ e mixin/client/)"` resta quello di `docs/compat.md`.
- **`tools/check_jars.sh`, il controllo (e3)**, dopo il `case` dei metadati di (e2) e prima di (f), con il commento di
  testa nella forma di (e2); (e2) non e' cambiato (riusa solo `$level`, `$loader`, `$mc`). Uno script Python come
  quello di (e2), una riga `FAIL: <jar>: ...` per problema:
  - nei due jar Fabric: la configurazione alla radice; elencata (come stringa) in `"mixins"` di `fabric.mod.json`;
    `required` true; `injectors.defaultRequire` 1; il `compatibilityLevel` della versione; nessuna chiave `refmap`;
    `package` uguale alla cartella `com/toxineren/exoframes/mixin/client/fabric/`;
  - su 1.20.1: `mixins` e `server` vuote (assenti o `[]`), `client` esattamente `["GameRendererReachMixin"]`; nella
    cartella (voci di directory ignorate, sottocartelle comprese) esattamente `GameRendererReachMixin.class`, che
    contiene `Lnet/minecraft/class_757;` e `method_3190(F)V` e non contiene `pick(F)V` ne'
    `net/minecraft/client/renderer/GameRenderer`;
  - su 1.21.1: le tre sezioni vuote e nessuna classe nella cartella;
  - nei jar Forge e NeoForge: ne' la configurazione alla radice ne' classi nella cartella; `META-INF/MANIFEST.MF`,
    `META-INF/mods.toml` e `META-INF/neoforge.mods.toml` (quelli presenti) non nominano la configurazione; il
    manifest prima si "srotola" (le righe di continuazione, spezzate a 72 byte, si riuniscono), perche'
    `MixinConfigs: redstone_exoframes.mixins.json,redstone_exoframes.fabric.mixins.json` e' di 82 byte e un grep
    semplice non troverebbe il nome spezzato;
  - una configurazione mancante o non JSON da' una riga `FAIL`, non un errore dello script; se lo script Python
    lanciasse comunque, la riga e' "controllo della configurazione dei mixin solo di Fabric non eseguito", come (e2).
- **`docs/compat.md`**:
  - "Mixin": la voce nuova "Portata del pesante su Fabric 1.20.1" (perche' serve solo li': su 1.21.1 e su Forge
    1.20.1 la mira legge gli attributi; le due regole del server di Fabric 1.20.1, 6 dagli occhi e meno di 8 dai
    piedi; il mixin e i tre agganci con i loro gestori e le chiamate; i nomi nel jar `method_3190(F)V` e
    `Lnet/minecraft/class_757;`; i punti d'ingresso di `HeavyReach`, che oggi non cambiano nulla; la configurazione,
    dove sta e chi la legge; perche' la classe e' solo nel jar di 1.20.1-fabric; (e3) e le sei prove negative). Non
    scrive che il mixin e' provato nel client: dice che lo applica solo il client e che con `defaultRequire` 1 un
    aggancio senza il suo punto ferma l'avvio del client di 1.20.1-fabric.
  - "Limiti noti e rinvii": l'incompatibilita' nota (un'altra mod che riscrive `GameRenderer.pick` su Fabric 1.20.1
    ferma il client all'avvio, `defaultRequire` 1, design §3.4), con il "dedotto, non provato" della stessa costante
    o dello stesso double locale e il "da verificare" di design §10.2 (la composizione con i mixin di altre mod).
  - Altre frasi rese vecchie da questo task (Decisione 23): in "Cuciture client" "i quattro mixin client" (ora: i
    quattro della configurazione comune e, in `mixin/client/fabric/`, quello della mira); "di tre tipi" -> "di quattro
    tipi"; "Configurazione:" (quella comune, e il rimando alla seconda); "Come arriva al loader:" (Fabric elenca
    anche la seconda); "Nessun refmap:" (`class_757.method_3190` su 1.20.1, e (e3)); la riga della tabella sul
    `compatibilityLevel` (anche `redstone_exoframes.fabric.mixins.json` per versione).
  - Il rilievo della revisione del 1b: "una volta sola per sessione" -> "una volta sola per sessione e per corporatura
    (ogni `SuitRendererImpl` tiene il suo elenco dei nomi gia' scritti)".
- **`compat/impl/client/SuitRendererImpl.java`**: solo la frase del Javadoc (riga 55): "una volta sola per sessione e
  per corporatura." Il testo del log (riga 152, "(logged once per session)") non l'ho toccato.

## TDD

Il ciclo di prova del task e' `check_jars.sh` (nessun JUnit nuovo: il conto resta 458).

- **RED**: scritto prima (e3), con i jar di `build/libs/all` costruiti dal codice della BASE (il codice del 1b),
  senza configurazione ne' mixin:

  ```
  $ bash tools/check_jars.sh
  FAIL: redstone-exoframes-fabric-0.1.0+mc1.20.1.jar: manca redstone_exoframes.fabric.mixins.json alla radice
  FAIL: redstone-exoframes-fabric-0.1.0+mc1.20.1.jar: fabric.mod.json non dichiara redstone_exoframes.fabric.mixins.json in "mixins"
  FAIL: redstone-exoframes-fabric-0.1.0+mc1.20.1.jar: manca com/toxineren/exoframes/mixin/client/fabric/GameRendererReachMixin.class, il mixin della mira elencato nella sezione client di redstone_exoframes.fabric.mixins.json
  FAIL: redstone-exoframes-fabric-0.1.0+mc1.21.1.jar: manca redstone_exoframes.fabric.mixins.json alla radice
  FAIL: redstone-exoframes-fabric-0.1.0+mc1.21.1.jar: fabric.mod.json non dichiara redstone_exoframes.fabric.mixins.json in "mixins"
  exit=1
  ```

  Atteso: i due jar Fabric non hanno ancora la configurazione (ne' la classe su 1.20.1), mentre Forge e NeoForge sono
  gia' come (e3) li vuole (nessuna riga). La configurazione mancante da' righe `FAIL`, non un errore dello script.
- **GREEN**: dopo configurazioni, mixin, `HeavyReach`, `fabric.mod.json` e `build.gradle.kts`, i comandi di build e
  `collectJar` dei Global Constraints (`BUILD SUCCESSFUL in 26s`, nessun `Cannot remap`, nessun avviso del
  compilatore Java), poi:

  ```
  $ bash tools/check_jars.sh
  OK jars
  ```

  Nei jar: `redstone_exoframes.fabric.mixins.json` nei due Fabric; `mixin/client/fabric/GameRendererReachMixin.class`
  solo in quello di 1.20.1-fabric; `client/HeavyReach.class` nei quattro. `javap -v` della classe nel jar: le tre
  annotazioni con `method=["method_3190(F)V"]` e `@Mixin(value=[class Lnet/minecraft/class_757;])`, nessun nome
  Mojang. Nelle classi compilate delle altre tre varianti la cartella `mixin/client/fabric/` non c'e'.

## Prove negative di (e3)

Uno script usa e getta nel blocco appunti (`<scratchpad>/e3-tools/plant.py`, mai nel repository) copia
`build/libs/all` (i quattro jar) in `<scratchpad>/e3-<difetto>/` e pianta un difetto per cartella, riscrivendo solo la
voce del difetto. Per ciascuna, `bash tools/check_jars.sh <scratchpad>/e3-<difetto>` (percorso assoluto) e, per
confronto, lo stesso script della BASE (senza (e3)), copiato con `check_jar_privacy.py` in `<scratchpad>/base/tools/`.
Le sei righe:

```
e3-client-pieno-1.21.1   (la sezione client piena su 1.21.1-fabric), uscita 1:
FAIL: redstone-exoframes-fabric-0.1.0+mc1.21.1.jar: redstone_exoframes.fabric.mixins.json: sezione client ['GameRendererReachMixin'] invece di []

e3-config-nel-forge      (la configurazione nel jar Forge), uscita 1:
FAIL: redstone-exoframes-forge-0.1.0+mc1.20.1.jar: redstone_exoframes.fabric.mixins.json in un jar forge: la legge solo Fabric (va esclusa in build.gradle.kts)

e3-classe-tolta          (la classe tolta da 1.20.1-fabric), uscita 1:
FAIL: redstone-exoframes-fabric-0.1.0+mc1.20.1.jar: manca com/toxineren/exoframes/mixin/client/fabric/GameRendererReachMixin.class, il mixin della mira elencato nella sezione client di redstone_exoframes.fabric.mixins.json

e3-non-elencata          (la configurazione tolta da "mixins" di fabric.mod.json, 1.20.1-fabric), uscita 1:
FAIL: redstone-exoframes-fabric-0.1.0+mc1.20.1.jar: fabric.mod.json non dichiara redstone_exoframes.fabric.mixins.json in "mixins"

e3-nomi-mojang           (la classe di versions/1.20.1-fabric/build/classes/java/main/..., prima di remapJar), uscita 1:
FAIL: redstone-exoframes-fabric-0.1.0+mc1.20.1.jar: com/toxineren/exoframes/mixin/client/fabric/GameRendererReachMixin.class: manca il nome intermediary Lnet/minecraft/class_757; del bersaglio GameRenderer.pick
FAIL: redstone-exoframes-fabric-0.1.0+mc1.20.1.jar: com/toxineren/exoframes/mixin/client/fabric/GameRendererReachMixin.class: manca il nome intermediary method_3190(F)V del bersaglio GameRenderer.pick
FAIL: redstone-exoframes-fabric-0.1.0+mc1.20.1.jar: com/toxineren/exoframes/mixin/client/fabric/GameRendererReachMixin.class: nome Mojang pick(F)V nelle annotazioni, non rimappato in intermediary
FAIL: redstone-exoframes-fabric-0.1.0+mc1.20.1.jar: com/toxineren/exoframes/mixin/client/fabric/GameRendererReachMixin.class: nome Mojang net/minecraft/client/renderer/GameRenderer nelle annotazioni, non rimappato in intermediary

e3-classe-nel-neoforge   (la classe nel jar NeoForge), uscita 1:
FAIL: redstone-exoframes-neoforge-0.1.0+mc1.21.1.jar: classi del mixin solo di Fabric in un jar neoforge: com/toxineren/exoframes/mixin/client/fabric/GameRendererReachMixin.class (vanno escluse in build.gradle.kts)
```

In piu', una settima: `e3-manifest-forge`, il manifest del jar Forge con
`MixinConfigs: redstone_exoframes.mixins.json,redstone_exoframes.fabric.mixins.json` spezzato a 72 byte come lo
scrive Java (lo script controlla che il nome sia davvero spezzato nei byte), uscita 1:

```
FAIL: redstone-exoframes-forge-0.1.0+mc1.20.1.jar: META-INF/MANIFEST.MF nomina redstone_exoframes.fabric.mixins.json, che legge solo Fabric
```

In ogni cartella le sole righe `FAIL` sono di (e3) (nessuna di (e2), (g) o degli altri controlli), e lo script della
BASE dice `OK jars` (uscita 0) su tutte e sette: sono difetti che (e2) non vede. Sulla cartella vera: `OK jars`.
Rifatte tutte e sette con i jar della build finale (dopo l'ultima modifica del Javadoc): righe identiche.

## Comandi di fine task

Eseguiti sull'albero finale (dopo l'ultima modifica), prima del commit:

```
$ ./gradlew --console=plain :1.20.1-forge:build :1.20.1-fabric:build :1.21.1-fabric:build :1.21.1-neoforge:build \
    :1.20.1-forge:collectJar :1.20.1-fabric:collectJar :1.21.1-fabric:collectJar :1.21.1-neoforge:collectJar
BUILD SUCCESSFUL in 21s
52 actionable tasks: 24 executed, 28 up-to-date
```

(i quattro `:test` eseguiti; nessun `Cannot remap`.) Conto dei JUnit (il comando dei Global Constraints), tutti con
`failures="0" errors="0"`, file dei risultati di questa build:

```
1.20.1-forge 458
1.20.1-fabric 458
1.21.1-fabric 458
1.21.1-neoforge 458
```

Controlli:

```
$ bash tools/check_sources.sh                   -> OK sources
$ bash tools/check_jars.sh                      -> OK jars
$ bash tools/check_data.sh                      -> OK data
$ bash tools/check_art.sh                       -> OK art
$ bash tools/client/arm_measure.sh --selftest   -> OK arm_measure
$ bash tools/client/client_shot.sh --selftest   -> OK passi
```

Test in mondo:

```
$ bash tools/run_gametests.sh
OK 1.20.1-forge: 286 test obbligatori passati, nessun avviso fuori elenco
OK 1.20.1-fabric: 286 test obbligatori passati, nessun avviso fuori elenco
OK 1.21.1-fabric: 286 test obbligatori passati, nessun avviso fuori elenco
OK 1.21.1-neoforge: 286 test obbligatori passati, nessun avviso fuori elenco
real	1m51.157s
```

`tools/log_allowlist.txt` non cambia. Nel `debug.log` dei server dei test in mondo di Fabric la configurazione nuova si
legge senza errori: `Selecting config redstone_exoframes.fabric.mixins.json` e `Preparing
redstone_exoframes.fabric.mixins.json (1)` su 1.20.1-fabric, `(0)` su 1.21.1-fabric. Il numero fra parentesi e' quello
dei mixin dichiarati, non di quelli applicati (la configurazione comune, sullo stesso server, da' `(6)`: 2 comuni piu'
4 client); che il server non applichi la sezione `client` lo dicono `Env=SERVER` e l'assenza di ogni riga `Mixing
GameRendererReachMixin` nel `debug.log`. Il mixin applicato nel client non lo prova questo task (Task 1d).

## File cambiati

Nuovi:
- `src/main/java/com/toxineren/exoframes/client/HeavyReach.java`
- `src/main/java/com/toxineren/exoframes/mixin/client/fabric/GameRendererReachMixin.java`
- `src/main/resources-mc1.20.1/redstone_exoframes.fabric.mixins.json`
- `src/main/resources-mc1.21.1/redstone_exoframes.fabric.mixins.json`

Cambiati: `src/main/resources/fabric.mod.json`, `build.gradle.kts`, `tools/check_jars.sh`, `docs/compat.md`,
`src/main/java/com/toxineren/exoframes/compat/impl/client/SuitRendererImpl.java` (solo la frase del Javadoc; non e'
nell'elenco `git add` del brief: l'ho messo in staging per nome, come dice l'incarico). Nient'altro: nulla sotto
`graphify-out/` o `.superpowers/` in staging.

## Autorevisione

- Letto tutto il diff. Commenti e Javadoc in italiano con apostrofi ASCII (nelle righe aggiunte l'unico carattere non
  ASCII nel codice e negli script e' "§"); identificatori in inglese; i messaggi `FAIL` di (e3) in italiano come quelli
  di oggi dello script; commenti, Javadoc e documenti citano solo il design ("design exoframe pesante §3.4/§10.2"),
  mai piano, task, revisione o spike; nessun nome di modelli o fornitori di IA, nessun dato personale (cercate le
  parole sulle righe aggiunte: l'unico riscontro, "piano", era dentro "copiano"); nessuna riga aggiunta di codice o
  script oltre 120 caratteri; `git diff --check` pulito; nessuna direttiva Stonecutter.
- Il brief alla lettera: i tre agganci, i nomi dei gestori, le firme di `HeavyReach`, le due configurazioni,
  `fabric.mod.json`, le due righe di `build.gradle.kts`; (e3) controlla ogni punto elencato. Due punti di (e3) un po'
  piu' stretti del brief, senza costo: la chiave `refmap` vietata anche su 1.21.1-fabric; in `"mixins"` di
  `fabric.mod.json` la configurazione va scritta come stringa, come la vuole (e2) per quella comune (la forma a
  oggetto `{"config": ...}` farebbe fallire (e3), che va allora adattato).
- Il telaio di oggi e le altre varianti: (e2) invariato e verde; la configurazione comune non cambia; `HeavyReach` non
  ha chiamanti fuori dal mixin, che esiste solo nel jar di 1.20.1-fabric e oggi restituisce i valori del gioco.

## Dubbi e problemi

- Il mixin non e' provato nel client: lo applica solo il client, e questo task non ne avvia uno (Task 1d). Qui lo
  provano i nomi nel jar ((e3), `javap`) e l'assenza di `Cannot remap`; i server dei test in mondo di Fabric leggono la
  configurazione senza errori.
- La build stampa avvertenze di deprecazione del compilatore Kotlin per le righe 82-99 di `build.gradle.kts` (il
  blocco `loom.runs`, non toccato): compaiono quando lo script si ricompila, qui perche' l'ho cambiato.
- `build.gradle.kts` era tutto ASCII: ora ha "§" nei commenti (UTF-8, come `check_art.sh` dal 1b); la build lo legge.
- Il testo del log di `SuitRendererImpl` (riga 152, "logged once per session") resta come prima: ora e' una volta per
  sessione e per corporatura, ma l'incarico limitava il file alla frase del Javadoc. Da decidere se cambiarlo in un
  task che puo' toccare quel file (non e' nell'elenco degli avvisi).
- Il grafo di `graphify-out/` e' indietro rispetto a questo task (due classi nuove).
- Per chi coordina: `docs/memoria/trappole.md:105` dice che un mixin nuovo va nelle liste del controllo (e2); con la
  configurazione solo di Fabric un mixin di quella configurazione va invece in (e3). Non l'ho toccato (fuori
  dall'elenco dei file).
