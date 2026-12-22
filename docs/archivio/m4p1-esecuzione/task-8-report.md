# Task 8 — Il percorso nel client vero: rapporto

Stato: **DONE_WITH_CONCERNS** (ripreso dopo il limite: vedi "Ripresa"; i dubbi in fondo). BASE 7c9b72fb8912b36b4e8efd6b545017f0d9437e2c, ramo m4p1-pesante, niente push.

## Commit

- `ff50648` client, tools: la riga della mira nel log del client e le due variabili di client_shot.sh per il percorso
  della portata (Step 1-2: `AimLog`, `AimLogTest`, `RedstoneExoframesClient`, `client_shot.sh`, `shot.init.gradle`, le
  dieci sequenze).
- `56e0eed` tools: l'esecuzione C di m4p1_shots.sh, il percorso della portata con la mira letta dal client e l'esito
  dal server (Step 3: solo `tools/client/m4p1_shots.sh`, con le tre correzioni (a), (b), (c) della revisione del Task 6
  nel commento di testa e accanto a `SIL_RECT`).
- `c90f849` tools: il README dei client e m4p1_shots.sh, l'esecuzione C sulle quattro varianti, i suoi controlli e i
  tempi (`tools/client/README.md`, con la toppa di prima applicata e finita, e il paragrafo dei tempi di
  `m4p1_shots.sh`).
- `e65ee3b` docs: compat, la mira del pesante con i mixin di altre mod su GameRenderer.pick, provata nel client di
  sviluppo (solo `docs/compat.md`).

Il lavoro e' arrivato in cinque commit (le regole dell'incarico: committare presto), quindi il messaggio unico del brief
non c'e' alla lettera: i messaggi dicono cio' che ciascun commit contiene. Firmati dall'ambiente, percorsi espliciti,
niente in `graphify-out/` ne' in `.superpowers/`, nessun push. Il commit `8c14ab5` in mezzo e' della memoria di chi
coordina.

## Avanzamento

- [x] Step 1, il JUnit che fallisce (`AimLogTest`)
- [x] Step 2, `AimLog`, le due variabili di `client_shot.sh`, `shot.init.gradle`, le dieci sequenze
- [x] Step 3, l'esecuzione C di `m4p1_shots.sh` (scritta; provata da sola su 1.20.1-fabric)
- [x] Step 4, le quattro varianti nel client vero (`OK` su tutte e quattro)
- [x] Step 5, la prova della composizione (nulla nel repository; l'esito in `docs/compat.md`)
- [x] Step 6, i documenti e i comandi di fine task

## TDD

- RED: `./gradlew --console=plain :1.21.1-neoforge:test --tests 'com.toxineren.exoframes.client.AimLogTest'` →
  `BUILD FAILED`, `compileTestJava`: `error: cannot find symbol ... variable AimLog` (atteso: la classe non c'era).
  Log in `task-8-prove/junit-red.log`.
- GREEN: lo stesso comando → `BUILD SUCCESSFUL`, `AimLogTest` 1 test, 0 fallimenti.
- Prova che il test vede la lingua: tolto `Locale.ROOT` da `String.format` (mutazione temporanea, poi rimessa), lo
  stesso comando fallisce con `locale it_IT ==> expected: <Aim pose=STANDING rot=-180.0000,63.4092 hit=BLOCK 0,-61,-3>
  but was: <Aim pose=STANDING rot=-180,0000,63,4092 hit=BLOCK 0,-61,-3>` (`task-8-prove/junit-mutazione-locale.log`).
- Step 2: `./gradlew --console=plain :1.21.1-neoforge:build` → `BUILD SUCCESSFUL`, 481 JUnit su 1.21.1-neoforge;
  `bash tools/client/client_shot.sh --selftest` → `OK passi`. Le due variabili con un valore sbagliato:
  `EXO_SHOT_SPAWN_ANIMALS=yes` → `ERRORE: EXO_SHOT_SPAWN_ANIMALS: si scrive true oppure false, non 'yes'`, uscita 2;
  `EXO_SHOT_AIM_LOG=1` → `ERRORE: EXO_SHOT_AIM_LOG: si scrive true oppure false, non '1'`, uscita 2; la cartella degli
  scatti non viene creata.

## Note di lavoro

- La riga `Aim` del tick in cui cambia la posa ha la posa nuova e il colpo mirato con gli occhi di prima: il gioco mira
  all'inizio del tick e cambia la posa dopo [javap, 1.20.1: `Minecraft.tick` chiama `GameRenderer.pick` (offset 61)
  prima di `handleKeybinds` (329) e di `ClientLevel.tickEntities` (431); l'evento `CLIENT_POST` viene alla fine del
  tick]. Con il `tp` unico del caso a carponi del piano (dalla posa in piedi direttamente alla rotazione del
  bersaglio) la prima riga `pose=SWIMMING rot=-66.5668,-45.3897` avrebbe il colpo mirato con gli occhi in piedi. Per
  questo il caso a carponi ha due `tp`: il primo porta sotto la pietra guardando in basso (`-66.5668 60`), poi i
  controlli della posa sul server, poi il `tp` che mira. Misurato nell'esecuzione C su 1.20.1-fabric: la prima riga
  dopo il primo `tp` e' `pose=SWIMMING rot=-66.5668,60.0000 hit=BLOCK 62,-61,1` (la cella che si mira con gli occhi in
  piedi, 4,455), quella del tick dopo `hit=BLOCK 61,-61,0` (gli occhi a carponi, 1,10), come calcolato prima della
  corsa (`task-8-prove/solo-c-1.20.1-fabric/aim.txt`).

## L'esecuzione C, come e' scritta (Step 3)

- `run` di `m4p1_shots.sh` passa a ogni esecuzione mano, vista piatta, animali e riga della mira: A `right true false
  false`, B `left true false false`, C `right false true true` (`<cartella>/percorso`); se una fallisce, quelle dopo
  non partono. All'inizio si tolgono anche `percorso/log-check.txt`, `percorso/client.log` e `percorso/server.log`;
  con `M4P1_SOLO_CONTROLLI=1` anche `logs_read C "$out/percorso"`.
- I passi della C (`steps_c`), con `fabric120` vero su 1.20.1-fabric: la preparazione, in piedi, accovacciato, a
  carponi e la fine come nel brief, con le differenze dal testo del piano qui sotto. 109 passi su 1.20.1-fabric, 118
  sulle altre (`EXO_SHOT_STEPS_ONLY=true`: A 93, B 10, C 43/44 passi del client).
- I controlli della C, in `course_checks`: `mira` (le 13 righe di `AIM_TARGETS`: nome, posa, imbardata, inclinazione,
  colpo atteso su 1.20.1-fabric e altrove; per ciascuna la prima riga `Aim pose=<posa> rot=<yaw>,<pitch> hit=` di
  `percorso/client.log`, con la rotazione scritta da `awk` con `%.4f` e `LC_ALL=C`) e `mosso` (`grep -c 'moved
  wrongly' percorso/server.log` uguale a 0). Girano se ci sono `percorso/client.log` e `percorso/server.log`.

### Le differenze dal testo del piano (da guardare nella revisione)

1. **La portata sulle entita' a 4,5** (risposta del proprietario alla domanda 5). Ricalcolati gli esiti delle due
   entita' del percorso dai raggi di design §10.2: il coniglio in piedi (4,241) ora e' dentro la portata, quindi
   l'esito atteso e' "colpito" (`nbt={Health:2.0f}` invece di `{Health:3.0f}`) e la riga `Aim` attesa e' `ENTITY
   minecraft:rabbit` invece di `MISS`, su tutte e quattro le varianti; dopo il colpo la salute si rimette a 3 (`data
   merge entity @e[type=minecraft:rabbit,tag=exo,limit=1] {Health:3.0f}`, la regola del ripristino di cio' che l'esito
   ha cambiato), cosi' accovacciato l'attesa resta `{Health:2.0f}` come nel piano. Il coniglio accovacciato (3,361) e
   il supporto (3,723 e 3,156) non cambiano: erano gia' dentro 3,85. Nessun blocco cambia. Il coniglio in piedi prova
   ora proprio 4,5: e' oltre la portata di prima (3,85) e oltre quella del gioco (3,0).
2. **Il caso a carponi con due `tp`** (vedi "Note di lavoro"): `tp $u 60.5 -60.0 0.5 -66.5668 60`, `@attendi 3`, i due
   controlli dell'altezza 1,65, poi `tp $u 60.5 -60.0 0.5 -66.5668 -45.3897`, `@click sinistro`, `@attendi 1`, l'esito.
   Il piano ha un solo `tp`, gia' con la rotazione del bersaglio: la prima riga con la posa a carponi e quella
   rotazione avrebbe avuto il colpo mirato con gli occhi in piedi (su 1.20.1-fabric `MISS` comunque, quindi il
   controllo sarebbe passato anche con gli scarti spenti; sulle altre tre `MISS` invece di `BLOCK 64,-55,2`). Il
   percorso (posti, rotazioni, bersagli, esiti) non cambia.
3. Dopo il clic del caso a carponi `@attendi 1` prima dell'esito (la regola "dopo ogni clic `@attendi 1`").
4. Il lontano in piedi ha il solo clic sinistro, come nel piano; il lontano accovacciato e il mezzo su 1.20.1-fabric
   hanno i due clic e i due controlli che non cambiano nulla.

## Fermato per il limite (storia: ripreso, vedi "Ripresa")

Chi coordina ha chiesto di fermarsi per il limite d'uso. Stato alle 23:29 UTC del 18/12.

**Fatto e verificato**

- Step 1-2 (`ff50648`): `AimLogTest` rosso e poi verde, la mutazione di `Locale.ROOT` vista dal test; `:1.21.1-neoforge:build`
  verde con 481 JUnit (le altre tre varianti non le ho ancora costruite con questi cambi); `client_shot.sh --selftest` →
  `OK passi`; le due variabili con un valore sbagliato escono con 2 prima di creare la cartella.
- Step 3 (`56e0eed`): l'esecuzione C scritta e provata. `EXO_ACCEPT_EULA=true bash tools/client/m4p1_shots.sh
  1.20.1-fabric <cartella>` → `OK 1.20.1-fabric` in 419 s (A, B e C; la C 105 s), tutti i 15 controlli `ok`, con
  `ok mira` (le 13 righe come attese: su 1.20.1-fabric `MISS` per mezzo, lontano, alto, pulsante e carponi, `BLOCK
  0,-61,-3` per il vicino nelle due pose, `ENTITY minecraft:rabbit` per il coniglio nelle due pose, `ENTITY
  minecraft:armor_stand` per il supporto nelle due pose) e `ok mosso` (0 righe). Tutti gli esiti sul server come
  attesi (ogni `execute` riuscito), `log-check.txt` vuoto nelle tre cartelle. Le righe nuove dei conti: sagoma 25818
  pixel su 1.20.1-fabric (come nel Task 6). Prove in `task-8-prove/client/1.20.1-fabric/` (`esecuzione.txt`,
  `aim.txt`, `percorso-rcon.log`) e la C da sola, prima, in `task-8-prove/solo-c-1.20.1-fabric/`.
- 1.21.1-neoforge: `OK 1.21.1-neoforge` in 426 s (la C 110 s), tutti i 15 controlli `ok`; `ok mira` con `BLOCK
  1,-61,-4` per il mezzo nelle due pose, `MISS` per il lontano in piedi, `BLOCK 4,-61,-3` accovacciato, `BLOCK 2,-52,0`
  e `BLOCK 0,-52,-1` per alto e pulsante, il coniglio e il supporto colpiti nelle due pose, e `BLOCK 64,-55,2` per il
  caso a carponi: la rotazione `-66.5668 -45.3897` e' confermata (Step 4). `ok mosso` (0), `log-check.txt` vuoto nelle
  tre cartelle; sagoma 25822 pixel (come nel Task 6). Prove in `task-8-prove/client/1.21.1-neoforge/`.

**Modifiche non committate**: nessuna nell'albero di lavoro. Le modifiche gia' scritte a `tools/client/README.md`
(l'apertura del paragrafo di `m4p1_shots.sh` con la C, e il paragrafo che descrive la C, con il caso a carponi e la
misura della riga vecchia) stanno in `task-8-prove/README-parziale.patch`: `git apply` dalla radice, e il README torna
com'era quando mi sono fermato. Lo script per provare la sola C senza A e B (non nel repository) si rifa' copiando
`m4p1_shots.sh` con `here` fisso e con la riga `run A ... && run B ... && run C ...` ridotta a `run C ...`.

**Che cosa resta, in ordine**

1. `EXO_ACCEPT_EULA=true bash tools/client/m4p1_shots.sh <variante> <cartella>` su 1.20.1-forge e 1.21.1-fabric, una
   alla volta, in sottofondo (circa 7-8 minuti ciascuna), atteso `OK <variante>`.
2. Le prove negative dei controlli nuovi, su copie delle cartelle, con `M4P1_SOLO_CONTROLLI=1` (circa 25 s ciascuna,
   nessun client): `mira` con il `percorso/client.log` di 1.21.1-neoforge controllato come 1.20.1-fabric (gli scarti
   spenti: atteso KO su mezzo, lontano accovacciato, alto, pulsante e carponi) e viceversa; con la riga del vicino in
   piedi cambiata in `hit=MISS` (i modificatori assenti) e con quella del coniglio in piedi in `hit=MISS` (la portata
   di prima, 3,85); senza righe `Aim` (la proprieta' spenta: "nessuna riga"); `mosso` con una riga `[..] Exo moved
   wrongly!` aggiunta alla copia di `percorso/server.log`; `indossato` con `indossato-pesante.png` sostituito da
   `task-6-prove/client/1.21.1-neoforge/indossato-pesante-prima-del-limite.png` (atteso KO, la cima alla riga 220:
   la correzione (a) del commento di testa lo afferma).
3. Nel commento di testa di `m4p1_shots.sh` il paragrafo "Dura circa ..." con i tempi della C (1.20.1-fabric: 419 s
   in tutto, la C 105 s; 1.21.1-neoforge: 426 s, la C 110 s) e delle altre due varianti.
4. Step 5, la prova della composizione: `git worktree add --detach <scratchpad>/composizione HEAD`; li'
   `src/main/resources/prova.mixins.json` (package `prova.mixin`, sezione `client` con `ProvaPickMixin`, `required`,
   `defaultRequire` 1, `JAVA_17`), elencata in `src/main/resources/fabric.mod.json` dopo le due di oggi, e
   `src/main/java/prova/mixin/ProvaPickMixin.java`, `@Mixin(GameRenderer.class)`: nel primo caso
   `@ModifyConstant(method = "pick(F)V", constant = @Constant(doubleValue = 9.0))` che restituisce 16,0, nel secondo
   `@ModifyVariable(method = "pick(F)V", at = @At(value = "STORE", ordinal = 0), ordinal = 0)` che restituisce 7,0.
   Per sapere quale valore vince, l'idea era aggiungere nel solo clone, a `tools/client/shot.init.gradle`, il
   `vmArg("-Dmixin.debug.export=true")` del client, e leggere con javap la classe `GameRenderer` esportata
   (`versions/1.20.1-fabric/run-shot-client/.mixin.out/`): l'ordine delle chiamate dei due gestori dopo `ldc 9.0` e
   prima del primo `dstore` dice quale gestore e' l'ultimo, cioe' quale valore vince. Poi
   `EXO_ACCEPT_EULA=true bash tools/client/client_shot.sh 1.20.1-fabric <scratchpad>/composizione-<caso> "@attendi 5"`
   dal clone, per ciascun caso; si registra se il client parte e l'errore di Mixin se non parte;
   `git worktree remove --force <scratchpad>/composizione`. Nulla del clone nel repository.
5. Step 6: `git apply task-8-prove/README-parziale.patch`, poi nel README le righe `mira` e `mosso` della tabella
   (con le prove negative del punto 2), la (a) nella riga di `indossato` e nel capoverso "non prova" (che dice ancora
   che la portata e gli scarti non si provano: da togliere), la (b) nella riga di `criteri` (il braccio con i numeri di
   oggi [stima]), la (c) nella riga di `sagoma` (25822 sulle due 1.21.1, 25818 sulle due 1.20.1), le due variabili
   nella tabella delle variabili e nell'elenco dell'uscita 2 di "Errori", i tempi in "Quanto dura"; `docs/compat.md`,
   "Limiti noti e rinvii", l'esito della composizione nella voce di `GameRenderer.pick`. Poi i comandi di fine task
   (build e `collectJar` delle quattro varianti, 481 JUnit ciascuna, i controlli, `run_gametests.sh` con 296) e il
   commit finale con il messaggio del brief.

## Ripresa

Ripreso il 19/12 dopo il limite e un riavvio della macchina, su HEAD `8c14ab5` (un commit della memoria di chi
coordina sopra il mio `56e0eed`), albero pulito, la cartella del blocco appunti intatta.

### Le prove negative dei controlli nuovi (Step 3)

Su copie dei log della C delle esecuzioni intere di 1.21.1-neoforge e 1.20.1-fabric (solo `percorso/` e i
`log-check.txt`, quindi i controlli degli scatti non girano), con `M4P1_SOLO_CONTROLLI=1 bash tools/client/m4p1_shots.sh
<variante> <copia>`; le righe in `task-8-prove/negativi/mira-mosso-esiti.txt`:

| Copia | Variante dei controlli | Ingresso sbagliato ma plausibile | Esito |
|---|---|---|---|
| intatta di 1.21.1-neoforge | 1.21.1-neoforge | nessuno (controllo dello strumento) | `ok mira`, `ok mosso` |
| intatta di 1.20.1-fabric | 1.20.1-fabric | nessuno | `ok mira`, `ok mosso` |
| scarti spenti | 1.20.1-fabric | le righe `Aim` di 1.21.1-neoforge: un client di 1.20.1-fabric che mira come le altre varianti, cioe' cio' che il server di Fabric 1.20.1 poi rifiuta | `KO mira`: mezzo nelle due pose, alto, pulsante, lontano accovacciato, carponi |
| modificatori assenti | 1.21.1-neoforge | la mira del gioco (4,5 sui blocchi, 3,0 sulle entita'): `MISS` nelle nove righe con il raggio oltre (vicino in piedi, mezzo nelle due pose, lontano accovacciato, coniglio e supporto nelle due pose, carponi) | `KO mira` |
| portata di prima | 1.21.1-neoforge | la portata sulle entita' a 3,85: il coniglio in piedi (4,241) `MISS` | `KO mira`, solo il coniglio in piedi |
| senza righe | 1.21.1-neoforge | la proprieta' spenta: nessuna riga `Aim` | `KO mira`, "nessuna riga" su tutte e 13 |
| mosso | 1.21.1-neoforge | una riga `Exo moved wrongly!` (nel formato di NeoForge) in coda a `percorso/server.log` | `ok mira`, `KO mosso: ... 1 (atteso 0)` |

- `indossato` e la testa senza il limite (la correzione (a) del commento di testa): una copia intera della cartella di
  1.21.1-neoforge con `indossato-pesante.png` sostituito da
  `task-6-prove/client/1.21.1-neoforge/indossato-pesante-prima-del-limite.png` →
  `KO indossato: ... riquadro=289x303+335+220 ...; rapporto 1.31; righe in cima e in fondo del pesante 220 e 522`, solo
  per la cima (rapporto e fondo dentro), `FAIL 1.21.1-neoforge: controlli falliti: indossato`
  (`task-8-prove/negativi/testa-senza-limite-esiti.txt`).
- I controlli fatti durante l'esecuzione C (`execute if|unless block|entity`) fermano `client_shot.sh` quando l'esito
  sul server non e' quello atteso: non si provano su una copia della cartella, e non li ho fatti fallire nel client.

### Step 4: le quattro varianti

`EXO_ACCEPT_EULA=true bash tools/client/m4p1_shots.sh <variante> <cartella>`, una alla volta; `OK <variante>` su tutte
e quattro, 15 controlli `ok` ciascuna, ogni `execute` riuscito, `log-check.txt` vuoto in tutte e tre le cartelle:

| Variante | A, B, C (s) | In tutto | `mira` | sagoma | indossato |
|---|---|---|---|---|---|
| 1.20.1-fabric | 213, 80, 105 | 419 s | ok, `MISS` per mezzo, lontano, alto, pulsante, carponi | 25818 | `295x308+331+215` |
| 1.21.1-neoforge | 212, 86, 110 | 426 s | ok, `BLOCK` per tutti tranne il lontano in piedi | 25822 | `293x308+333+215` |
| 1.20.1-forge | 310, 104, 136 | 581 s (Gradle freddo dopo il riavvio) | ok, come 1.21.1-neoforge | 25818 | `294x308+332+215` |
| 1.21.1-fabric | 255, 105, 124 | 507 s (con la compilazione) | ok, come 1.21.1-neoforge | 25822 | `285x308+336+215` |

`mosso` 0 su tutte. La rotazione del caso a carponi e' confermata dalla prima variante in cui la riga puo' dire il blocco
(1.21.1-neoforge: `BLOCK 64,-55,2`; su 1.20.1-fabric l'atteso e' `MISS`). Le righe `Aim`, `rcon.log` della C e le righe
dei controlli in `task-8-prove/client/<variante>/`.

### Step 5: la prova della composizione

Clone usa e getta `git worktree add --detach <scratchpad>/composizione HEAD` (su `8c14ab5`), con
`src/main/resources/prova.mixins.json` (package `prova.mixin`, `client: [ProvaPickMixin]`, `required`,
`defaultRequire` 1) elencata in `fabric.mod.json` dopo le due della mod, `src/main/java/prova/mixin/ProvaPickMixin.java`
e, solo nel clone, `vmArg("-Dmixin.debug.export=true")` per il client in `shot.init.gradle` (per leggere con javap la
classe trasformata); `EXO_ACCEPT_EULA=true bash tools/client/client_shot.sh 1.20.1-fabric
<scratchpad>/composizione-<caso> "@attendi 5"` dal clone. Poi `git worktree remove --force`: nulla del clone nel
repository. Le righe in `task-8-prove/composizione/`.

| Caso | Mixin di prova | Il client parte? | Che cosa succede |
|---|---|---|---|
| costante | `@ModifyConstant` su 9,0 → 16,0, priorita' 1000 | no (41-156 s, uscita 1) | `@ModifyConstant conflict. Skipping prova... with priority 1000, already redirected by ...GameRendererReachMixin ... with priority 1000`, poi `Critical injection failure: Constant modifier method prova$entityRangeSqr(D)D ... (0/1) succeeded`: vince il nostro, si ferma per il `require` dell'altro |
| costante, prima | lo stesso, priorita' 500 | no | lo stesso: scartato il suo (priorita' piu' bassa) |
| costante, dopo | lo stesso, priorita' 1500 | no | `Skipping redstone_exoframes.fabric.mixins.json:GameRendererReachMixin ... with priority 1000, already redirected by prova... with priority 1500`, poi `Critical injection failure: ... exoframes$entityRangeSqr(D)D`: scartato il nostro, il client si ferma nominando il nostro mixin |
| variabile | `@ModifyVariable` sullo stesso `STORE` → 7,0, priorita' 1000 | si' (87 s, uscita 0, log puliti) | i due agganci in fila dopo `dstore_3` (javap della classe esportata: `localvar$...$exoframes$blockRange`, poi `localvar$...$prova$blockRange`): vince l'ultimo, quello di prova, 7,0, in silenzio; gli scarti in coda restano |

Il caso "prima" e "dopo" non e' nel brief: l'ho aggiunto perche' il primo caso da solo non diceva se vince la priorita'
o l'ordine.

### Step 6: i documenti

- `tools/client/README.md`: la toppa `README-parziale.patch` applicata; le righe `mira` e `mosso` della tabella (con
  le prove negative), la (a) nella riga di `indossato` e nel capoverso "non prova", la (b) nella riga di `criteri` (il
  braccio con i numeri di oggi segnato [stima]), la (c) nella riga di `sagoma` (25822 sulle due 1.21.1, 25818 sulle
  due 1.20.1, come misurato ora), il capoverso dopo la tabella (tre esecuzioni, `percorso`, le quattro variabili), il
  capoverso "non prova" (tolta la portata, aggiunti la creativa, la rottura tenendo premuto, i tick con le pose
  diverse e la composizione), le due variabili nella tabella delle variabili e nell'uscita 2 di "Errori", i tempi in
  "Quanto dura".
- `m4p1_shots.sh`: il paragrafo dei tempi.
- `docs/compat.md`, "Limiti noti e rinvii", la voce di `GameRenderer.pick`: l'esito della composizione al posto del
  "Dedotto, non provato".

### I comandi di fine task, su `e65ee3b`

- `./gradlew --console=plain :1.20.1-forge:build :1.20.1-fabric:build :1.21.1-fabric:build :1.21.1-neoforge:build
  :1.20.1-forge:collectJar :1.20.1-fabric:collectJar :1.21.1-fabric:collectJar :1.21.1-neoforge:collectJar` →
  `BUILD SUCCESSFUL in 48s`.
- JUnit: `1.20.1-forge 481`, `1.20.1-fabric 481`, `1.21.1-fabric 481`, `1.21.1-neoforge 481`, nessun fallimento;
  `AimLogTest` su tutte e quattro.
- `bash tools/check_sources.sh` → `OK sources`; `check_jars.sh` → `OK jars`; `check_data.sh` → `OK data`;
  `check_art.sh` → `OK art`; `arm_measure.sh --selftest` → `OK arm_measure`; `client_shot.sh --selftest` → `OK passi`.
- `bash tools/run_gametests.sh` → `OK 1.20.1-forge: 296 test obbligatori passati, nessun avviso fuori elenco`, e lo
  stesso per 1.20.1-fabric, 1.21.1-fabric e 1.21.1-neoforge.
- Le righe in `task-8-prove/fine/`.

### File cambiati (dalla BASE)

`src/main/java/com/toxineren/exoframes/client/AimLog.java` (nuovo), `client/RedstoneExoframesClient.java`,
`src/test/java/com/toxineren/exoframes/client/AimLogTest.java` (nuovo), `tools/client/client_shot.sh`,
`tools/client/shot.init.gradle`, le dieci sequenze (`m3a`, `m3b`, `m3c`, `m3c_rules`, `m3c2`, `m3d`, `m4a`, `m4b`,
`m4c`, `m4d`), `tools/client/m4p1_shots.sh`, `tools/client/README.md`, `docs/compat.md`. Il grafo in `graphify-out/` e'
indietro rispetto al codice (la classe `AimLog`, il suo test, gli script): non l'ho toccato.

### Revisione mia

- Ho riletto il diff dalla BASE: solo i file dell'elenco; nessun nome di modelli o fornitori, di persone o di terzi,
  nessun riferimento a piano, task, revisione o incarico nei commenti, negli script e nei documenti; commenti e
  Javadoc in italiano con apostrofi ASCII; identificatori, eccezioni e testi del log in inglese.
- `AimLog`: il colpo dal tipo e non dalla classe (come chiede il brief); `last` rimesso a null senza giocatore, cosi'
  dopo un rientro la prima riga si scrive; una riga di ERROR alla prima eccezione per avvio del client.
- `m4p1_shots.sh`: le copie del percorso tolte all'inizio, cosi' una C che non parte non lascia controllare i log di
  una volta prima; i controlli della C girano anche se mancano gli scatti della A e della B (servono in
  `M4P1_SOLO_CONTROLLI=1`).

### Dubbi

1. **Due differenze dal testo del piano nel percorso** (vedi "Le differenze dal testo del piano"): il coniglio in
   piedi colpito con la portata a 4,5, con il ripristino della salute; il caso a carponi con due `tp`, perche' la
   riga `Aim` del tick in cui la posa cambia ha il colpo degli occhi di prima (misurato). Da guardare nella
   revisione.
2. **`mosso` nella C e' debole**: in sopravvivenza puo' fallire, ma qui il giocatore si muove solo con i `tp` e i
   cambi di posa; il commento di testa lo dice, con l'esempio segnato [stima]. Il riquadro del client che cammina
   resta senza un controllo che possa fallire (design exoframe pesante §11).
3. **La composizione con `@ModifyVariable`** (Step 5): un'altra mod che cambia lo stesso double locale di `pick` e si
   applica dopo la nostra sostituisce in silenzio la portata sui blocchi del pesante su 1.20.1-fabric, senza errori
   all'avvio (gli scarti restano). La politica di design exoframe pesante §3.4 (`defaultRequire` 1, il client si
   ferma) copre la costante e la riscrittura di `pick`, non questo caso: l'ho scritto in `docs/compat.md` come
   incompatibilita' nota. Se va cambiato qualcosa (per esempio una priorita' piu' alta per il nostro mixin), lo decide
   chi coordina o il proprietario.
4. I controlli fatti durante la C (gli `execute` sugli esiti) non li ho fatti fallire nel client: fallirebbero con
   un esito diverso, ma una prova negativa vera vorrebbe un client con la portata o gli scarti cambiati.
