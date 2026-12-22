# Task 1a: rapporto dell'implementatore

Stato: DONE_WITH_CONCERNS (i "dubbi" in fondo sono scelte da far vedere al revisore, non problemi aperti).

## Punto di partenza

- Ramo `m4p1-pesante`, BASE `fab4ab693c0704256daf30aedfe334efeb978a66` (albero pulito).
- Conti alla BASE: 281 righe `add(tests,` in `gametest/`, 443 annotazioni `@Test` in `src/test/java` (nessun test
  parametrizzato): i numeri di partenza del piano, quindi gli attesi sono 448 JUnit e 286 test in mondo.
- Contenitore nuovo: `./gradlew --console=plain help` (configurazione delle quattro varianti) e' passato in 4 min 43 s.
- Durante il lavoro chi coordina ha committato `97f41a2` (il grafo di graphify nel repository) sopra la BASE; il mio
  commit va sopra `97f41a2`, che la revisione usa come BASE. Regola nuova seguita: non ho lanciato
  `graphify update .` e non ho toccato nulla sotto `graphify-out/` (il grafo resta indietro rispetto al codice di
  questo task: lo aggiorna chi coordina).

## Commit

- `cafec5d` frame, content, entity: la corporatura nel record, il torso del pesante, la grandezza sui due lati e il
  tipo heavy_exoframe creato dal record (firmato dall'ambiente: un'intestazione `gpgsig`; 24 file, nient'altro in
  staging).
- Il suo genitore e' `d8372b4`, non `97f41a2`: dopo `97f41a2` chi coordina ha committato nello stesso checkout
  `b8316ee` e `d8372b4` (solo `docs/memoria/`). Il diff di questo task da solo e' `git diff d8372b4 cafec5d`; con
  `97f41a2` come BASE il diff contiene anche quei cinque file di `docs/memoria/`, che non sono miei.

## Che cosa ho fatto

- `core/frame/FrameBuild` (nuovo, Java puro): `STANDARD` e `HEAVY` con i numeri della tabella "I numeri" (id,
  `heightScale`, `width`, `cullingMargin`, `placedCullingMargin` = `cullingMargin() + 0.5` in `double`, le quattro
  altezze in `float` come il gioco, portate e bonus), `VANILLA_BLOCK_REACH` 4,5 e `VANILLA_ENTITY_REACH` 3,0,
  `byId` (vuoto per id sconosciuto, maiuscole o null). `STANDARD` ha letterali uguali alle costanti di oggi: `core/`
  non puo' nominare `SuitSize`, e l'uguaglianza la prova `FrameBuildTest`.
- `FrameState`: campo `private final FrameBuild build`, `FrameState(cfg, build)` (`NullPointerException` per null),
  `build()`; `FrameState(cfg)` vale `STANDARD`. Nessun metodo copia lo stato, quindi nient'altro da cambiare.
- `FrameStateAccess.update(p, build, change)`; `update(p, change)` diventa `default` con `STANDARD`.
  `FrameStateAccessImpl.update` rifiuta `build` null e crea il record con `new FrameState(config, build)`; un record
  che c'e' gia' tiene la sua corporatura. Toccato solo `update` (le direttive del file sono piu' in basso).
- `ModItems.EXOFRAME_HEAVY_TORSO` (`exoframe_heavy_torso`, come `EXOFRAME_TORSO`, fuori dalla scheda), il suo modello
  (copia esatta di `exoframe_torso.json`, `layer0` `redstone_exoframes:item/exoframe_torso`) e le quattro chiavi di
  "Testi" in `en_us.json`, ciascuna accanto alla vicina (dopo `exoframe_torso`, dopo `entity...exoframe`, dopo
  `debug.wear.scrap`).
- `ModEntities.HEAVY_EXOFRAME` (`heavy_exoframe`, `sized(HEAVY.width(), HEAVY.standingHeight())`, `fireImmune`,
  tracciamento 10), `type(build)` (switch esaustivo) e `buildOf(type)`; `EXOFRAME` invariato.
  `ExoframeEntity.build()` da `ModEntities.buildOf(getType())`. `RedstoneExoframesClient`: la sola riga che registra
  `ExoframeEntityRenderer` anche per `HEAVY_EXOFRAME`.
- `Placeholders`: `placeholder(build, slot)`, `isPlaceholderOf(build, slot, stack)`, `create(build, slot, summary)`,
  `torsoBuild(stack)` (confronto d'identita' sull'oggetto e due `Optional` fatti una volta, perche' la grandezza la
  chiede molte volte per tick); `isPlaceholder` vero anche per il torso del pesante; tolte le due forme senza
  corporatura. `SlotGuard.tick` usa la corporatura del record per riconoscere e creare i segnaposto (il torso
  dell'altra corporatura si elimina e si sostituisce, mai consegnato).
- `SuitSize`: `build(player)` (vuoto senza inventario), `wearsSuit` = `build(...).isPresent()`, `dimensions`,
  `eyeHeight` e `cullingBox` con i numeri della corporatura, `standingBox(build, feet)` con `standingBox(feet)` che
  vale `STANDARD`, `LAST_SEEN` mappa a chiavi deboli verso `Optional<FrameBuild>`, `tick` che ricalcola quando cambia
  la corporatura vista (prima volta: solo se c'e' una corporatura; `localStep(player, now.isPresent())` come oggi).
  Le costanti `HEIGHT_SCALE`, `WIDTH`, `CULLING_MARGIN` restano; tolta la privata `VANILLA_STANDING_HEIGHT`, non piu'
  usata. Per il telaio di oggi le espressioni in `float` sono le stesse di prima (stessi risultati bit per bit).
- `DebugWear.wear(player, build, summary)`: con un telaio dell'altra corporatura prima `remove(player)`, poi
  `update(player, build, ...)` e il resto di oggi, con `dress` nella corporatura del record; `wear(player, summary)`
  vale `STANDARD`. `FrameEntry.dress(player, build, summary)` (la forma a due argomenti resta e vale `STANDARD`) e
  `enter` passa `record.state().build()`. `FramePlacement.spawnView` crea il tipo di
  `ModEntities.type(frame.state().build())`.
- `ExoframeCommand`: sotto `wear` il letterale `heavy` con `bare` e `scrapBranch(HEAVY)`; `scrapBranch(build)` porta la
  corporatura fino a `wearScrap` e `wear`, con `wear.scrap` o `wear.heavy_scrap`; le forme di oggi passano `STANDARD`.
  Javadoc della classe con i rami nuovi e il cambio di corporatura.
- `GameTestKit`: `placeholderFor(build, slot)`, `assertPlaceholdersWorn(helper, player, build)` (per id dei
  registri), `ownedBy(player, build)`, `scrapState(owner, stored, build)`, `spawnFrame(..., build)`; `placeFrame` crea
  il tipo di `state.build()`. Le forme di oggi chiamano le nuove con `STANDARD` (stesso comportamento). Una riga nel
  Javadoc della classe per `HeavyFrameGameTests`.
- `HeavyFrameGameTests` (nuovo, cinque test, registrato in `RedstoneExoframes.init()`), `FrameBuildTest` (nuovo,
  quattro test), `FrameStateTest.buildIsFixedAtBirth`.
- `tools/log_allowlist.txt`: le due righe di `heavy_exoframe` dei Global Constraints, ciascuna sotto quella di
  `exoframe` del suo ambito, sotto lo stesso commento, che non cambia; nient'altro.
- `docs/compat.md`: vedi "File cambiati".

## TDD

**RED** (passo 3, dopo aver scritto i quattro JUnit di `FrameBuildTest`, `FrameStateTest.buildIsFixedAtBirth`, i
cinque test in mondo di `HeavyFrameGameTests` e la sua riga in `RedstoneExoframes.init()`, prima di ogni codice):

```
$ ./gradlew --console=plain :1.21.1-neoforge:build
> Task :1.21.1-neoforge:compileJava
.../gametest/HeavyFrameGameTests.java:16: error: cannot find symbol
import com.toxineren.exoframes.core.frame.FrameBuild;
                                         ^
  symbol:   class FrameBuild
  location: package com.toxineren.exoframes.core.frame
...
.../gametest/HeavyFrameGameTests.java:...: error: cannot find symbol
        helper.assertTrue(SuitSize.build(player).equals(Optional.of(build)),
  symbol:   method build(ServerPlayer)
  location: class SuitSize
33 errors
> Task :1.21.1-neoforge:compileJava FAILED
BUILD FAILED in 9s
```

Atteso: il piano dice che la compilazione si ferma su `FrameBuild` che non c'e'; gli altri 32 errori sono i nomi
nuovi che i test usano (`SuitSize.build`, `DebugWear.wear` con la corporatura, gli aiuti nuovi di `GameTestKit`,
`ExoframeEntity.build`). I JUnit non arrivano a compilare perche' si ferma prima `compileJava`.

**GREEN** (passi 4-5, con il codice):

```
$ ./gradlew --console=plain :1.21.1-neoforge:build
BUILD SUCCESSFUL in 28s
JUnit 1.21.1-neoforge: 448 (FrameBuildTest tests="4" failures="0"; FrameStateTest tests="4" failures="0")
$ bash tools/run_gametests.sh 1.21.1-neoforge
OK 1.21.1-neoforge: 286 test obbligatori passati, nessun avviso fuori elenco
$ bash tools/run_gametests.sh 1.20.1-fabric
OK 1.20.1-fabric: 286 test obbligatori passati, nessun avviso fuori elenco
```

Nel log di 1.20.1-fabric le due righe del correttore di dati, una volta ciascuna:
`[main/ERROR] (Minecraft) No data fixer registered for exoframe` e
`[main/ERROR] (Minecraft) No data fixer registered for heavy_exoframe`.

**Prove che i test possono fallire** (oltre al RED di compilazione):

- Mutazione di `SuitSize.tick` che confronta solo "indossa / non indossa" (`before.isPresent() != now.isPresent()`),
  `bash tools/run_gametests.sh 1.21.1-neoforge`: fallisce solo `heavy_wearer_has_the_heavy_box_and_eyes`, con
  `wrong size today's torso in the chest slot, after a tick of the size: pose=STANDING w=0.8000 h=4.9500 eye=4.4550
  crouchEye=2.0955, expected w=0.8 h=2.97 eye=2.673 crouchEye=2.0955`. File ripristinato subito (confrontato con la
  copia con `cmp`). E' il passo che ho aggiunto allo scambio dei torsi (vedi "Dubbi"): senza, le due prove dello
  scambio passerebbero anche con questo errore, perche' la guardia ricalcola da se'.
- L'elenco degli avvisi senza le due righe nuove, sullo stesso log di 1.20.1-fabric:
  `python3 -I tools/check_log.py gametest --variant 1.20.1-fabric versions/1.20.1-fabric/build/gametest/server.log`
  esce con 1 (`riga non ammessa: [16:38:17] [main/ERROR] (Minecraft) No data fixer registered for heavy_exoframe`);
  con le due righe esce con 0. Elenco ripristinato (il diff rispetto alla BASE sono le due righe).

## Comandi di fine task

```
$ ./gradlew --console=plain :1.20.1-forge:build :1.20.1-fabric:build :1.21.1-fabric:build :1.21.1-neoforge:build \
    :1.20.1-forge:collectJar :1.20.1-fabric:collectJar :1.21.1-fabric:collectJar :1.21.1-neoforge:collectJar
BUILD SUCCESSFUL in 27s
52 actionable tasks: 36 executed, 16 up-to-date
```

(`:1.20.1-forge:test` up-to-date perche' l'avevo appena fatto girare con `:1.20.1-forge:build` sugli stessi sorgenti;
gli altri tre `test` eseguiti.)

Conto dei JUnit (il comando dei Global Constraints), tutti con `failures="0" errors="0"`:

```
1.20.1-forge 448
1.20.1-fabric 448
1.21.1-fabric 448
1.21.1-neoforge 448
```

Controlli:

```
$ bash tools/check_sources.sh            -> OK sources
$ bash tools/check_jars.sh               -> OK jars
$ bash tools/check_data.sh               -> OK data
$ bash tools/check_art.sh                -> OK art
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
```

Righe del correttore di dati nei log dei test in mondo: Fabric 1.20.1 e 1.21.1 una di `exoframe` e una di
`heavy_exoframe`; Forge e NeoForge nessuna.

## File cambiati

Nuovi:
- `src/main/java/com/toxineren/exoframes/core/frame/FrameBuild.java`
- `src/main/java/com/toxineren/exoframes/gametest/HeavyFrameGameTests.java`
- `src/main/resources/assets/redstone_exoframes/models/item/exoframe_heavy_torso.json`
- `src/test/java/com/toxineren/exoframes/core/frame/FrameBuildTest.java`

Cambiati: `core/frame/FrameState.java`, `compat/FrameStateAccess.java`, `compat/impl/FrameStateAccessImpl.java`,
`content/ModItems.java`, `content/ModEntities.java`, `entity/ExoframeEntity.java` (solo `build()`),
`frame/Placeholders.java`, `frame/SlotGuard.java`, `frame/SuitSize.java`, `frame/DebugWear.java`,
`frame/FrameEntry.java` (solo `dress`, la sua chiamata in `enter` e la frase del Javadoc di `enter` che la descrive),
`frame/FramePlacement.java` (solo `spawnView`), `command/ExoframeCommand.java`, `RedstoneExoframes.java` (import e
riga di `HeavyFrameGameTests`), `gametest/GameTestKit.java`, `client/RedstoneExoframesClient.java` (la sola riga del
renderer), `lang/en_us.json` (quattro righe), `test/core/frame/FrameStateTest.java`, `tools/log_allowlist.txt` (due
righe), `docs/compat.md`.

`docs/compat.md`, oltre ai tre punti del passo 6 ("Grandezza reale" con i due torsi, i numeri di `FrameBuild` e il
ricalcolo al cambio di corporatura; il tipo `heavy_exoframe` in `CompatEntity`; la "Riga nota all'avvio" con i due
tipi), ho corretto le frasi che questo task rende vecchie: `update` con la corporatura in `FrameStateAccess`; il
renderer registrato per i due tipi in "Avvio del client"; `SuitSize.wearsSuit` con i due torsi nella voce di
`SuitLayer`; il culling per corporatura nella voce di `LivingEntityCullingMixin`; "indossa la tuta" diventato la
corporatura vista nel "Ricalcolo"; `SuitSize.build` vuoto senza inventario; "dei due tipi dell'entita' telaio" nella
nota del caricatore; i test in mondo nuovi accanto a quelli della grandezza reale.

## Autorevisione

- Letto tutto il diff. Nessun nome di piano, task, revisione o ruling nei commenti (i commenti citano "design exoframe
  pesante §..."); nessun nome di modelli o fornitori di IA, nessun dato personale; nei `.java` aggiunti l'unico
  carattere non ASCII e' "§", apostrofi ASCII; nessuna riga Java aggiunta oltre 120 caratteri; nessuna
  direttiva Stonecutter nei file toccati fuori da `compat/impl/` (e in `FrameStateAccessImpl` toccato solo `update`);
  nessun riferimento a `client/` o `net.minecraft.client` fuori dai package client (`OK sources`).
- Il telaio di oggi: `STANDARD` = costanti di oggi con le stesse espressioni (provato); `SuitSize` per `STANDARD` da'
  gli stessi numeri di prima (stesse espressioni `float`); `EXOFRAME`, i segnaposto di oggi, il riassunto e i
  chiamanti di oggi (`new FrameState(cfg)`, `standingBox(feet)`, `DebugWear.wear(player, summary)`,
  `FrameEntry.dress(player, summary)`, `update(p, change)`) invariati; i 281 test in mondo e i 443 JUnit di oggi
  passano sulle quattro varianti.
- I test in mondo nuovi: modalita' di gioco impostata (sopravvivenza), pulizia in `finally` (telaio indossato, telai
  piazzati nella struttura con i loro record, inventario), nessun conteggio globale, al piu' un tick; le prove dei
  segnaposto nominano gli id dei due torsi (`exoframe_torso`, `exoframe_heavy_torso`) e il tipo per id
  (`BuiltInRegistries.ENTITY_TYPE.getKey`).
- Trovato e corretto durante l'autorevisione: righe oltre 120 caratteri in sette file; un controllo ridondante
  (`assertChest` accanto a `assertPlaceholdersWorn`, che controlla gia' il petto per id); nomi completamente
  qualificati in `HeavyFrameGameTests` sostituiti con import.

## Dubbi e problemi

1. **Un passo in piu' in `heavyWearerHasTheHeavyBoxAndEyes`.** Il brief dice: torso di oggi messo a mano, poi
   `SlotGuard.tick` e `SuitSize.tick`, di nuovo il torso del pesante e la sua grandezza. Cosi' com'e' la prova
   passerebbe anche con un `SuitSize.tick` che confronta solo "indossa / non indossa": la guardia ricalcola da se'
   quando cambia uno slot, e il primo tick di un giocatore finto ricalcola sempre. Quel confronto e' pero' l'unica
   cosa che fa cambiare grandezza a un client quando il server scambia il torso (Review Focus 1, "sui due lati").
   Ho aggiunto, nello stesso test (il conto dei test non cambia): un `SuitSize.tick` mentre indossa il pesante, poi il
   torso di oggi a mano, un `SuitSize.tick` e la grandezza del telaio di oggi (0,8 x 2,97), poi il passo del brief. La
   mutazione sopra mostra che la prova ora fallisce con il confronto sbagliato.
2. **`docs/compat.md` piu' largo dei tre punti** del passo 6 (elenco sopra): sono frasi rese false da questo task.
3. **Il grafo** di `graphify-out/` non e' aggiornato con il codice di questo task (regola nuova: lo fa chi coordina).
4. **Limiti voluti, dei task dopo** (non problemi di questo task). A questo commit un pesante puo' ancora diventare
   un telaio di oggi in due modi, tutti e due previsti dal piano: (a) salvato su disco e riletto, perche' il codec non
   scrive ancora la chiave `build` (Task 2; per lo stesso motivo la copia dello stato mandata al proprietario non porta
   la corporatura, che il client non legge mai dallo stato ma dal torso e dal tipo); (b) raccolto vuoto, perche'
   `ExoframeItem.pickedUp` da' ancora l'oggetto `exoframe`, che piazza un telaio di oggi (Task 4). Inoltre il culling
   del telaio piazzato e il controllo del tipo al primo tick sono del Task 3; i riquadri di ingresso, uscita, passo
   fuori e piazzamento restano quelli di oggi fino al Task 4; il disegno resta quello di oggi, anche per il pesante,
   fino al Task 1b.

## Controlli dopo il commit

- `git status --short` vuoto dopo il commit, nessun hook attivo in `.git/hooks`, HEAD `cafec5d`, niente cambiato sotto
  `graphify-out/`.
- Nessun codice di oggi cerca i telai piazzati per tipo: `FramePlacement`, `FrameEntry`, `FrameRealign`, `FrameSight`
  li trovano per classe (`ExoframeEntity.class`, `instanceof ExoframeEntity`) o per UUID; l'unico confronto con un
  tipo e' `ModEntities.buildOf`. Quindi il pesante piazzato e' visto dal riallineamento, dalla vista del comando, dal
  rifiuto dei telai sovrapposti e dalla rimozione come quello di oggi.
- In `docs/compat.md` nessuna frase conta i segnaposto della mod: "il segnaposto del torso" vale per i due torsi.
