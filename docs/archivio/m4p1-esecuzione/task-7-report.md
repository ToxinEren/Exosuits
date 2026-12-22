# Task 7 — La portata del pesante: rapporto

Stato: **DONE_WITH_CONCERNS** (ripreso dopo il limite: vedi le ultime due sezioni). BASE 1566071c64f276447d75e58f2aa4a370c420ac07,
ramo m4p1-pesante, niente push.

## Commit

- `2946462` frame, compat, client: la portata del pesante, con i modificatori su 1.21.1 e Forge 1.20.1 e gli scarti del
  mixin su Fabric 1.20.1 (il codice e i test, dopo build e JUnit verdi sulle quattro varianti, prima dei test in mondo;
  il messaggio del brief).
- `63fe0ae` docs: compat, la portata del pesante: i modificatori di FrameAttributes, le regole dei tre agganci di Fabric
  1.20.1 e la riga della tabella (solo `docs/compat.md`; i test in mondo non hanno chiesto cambi al codice).
- `4709949` compat: la portata del pesante senza istanze nuove degli attributi per il telaio di oggi su Forge 1.20.1
  (`FrameAttributesImpl.java` e `docs/compat.md`: la correzione della sezione "Fermato per il limite").

Firmati dall'ambiente (firma SSH come i commit di prima), percorsi espliciti, nulla in `graphify-out/` né in
`.superpowers/`.

## Che cosa ho fatto

- `core/frame/FrameEffects`: due componenti in coda, `blockReachBonus` ed `entityReachBonus` (Javadoc: il bonus della
  corporatura, design §3.4, la portata meno quella del gioco, indipendente da energia e pezzi, 0 per il telaio di oggi).
  L'unico costruttore è in `FrameRules`; gli altri usi di `FrameEffects` (`SuitTick`, `FrameIndicators`,
  `EnergyGameTests`) non dipendono dalla forma del record.
- `core/frame/FrameRules.evaluate`: li prende da `s.build().blockReachBonus()` ed `entityReachBonus()`, qualunque siano
  energia e pezzi (Javadoc: stanno negli effetti perché la regola che rimette gli attributi quando gli effetti cambiano
  li metta e li tolga).
- `compat/FrameAttributes`: `record Reach(double block, double entity)` e `Optional<Reach> reach(Player)`; Javadoc della
  classe, di `apply`, `clear` e `reach` con i due modificatori, il perché solo con un bonus diverso da 0 (gli attributi
  del telaio di oggi, mandati al client, restano quelli di oggi, design §2.6) e Fabric 1.20.1, dove la portata la porta
  il mixin e `reach` è vuota.
- `compat/impl/FrameAttributesImpl`: id `frame_block_reach` e `frame_entity_reach`; `apply` chiama `applyReach`,
  `clear` chiama `clearReach`; `setBonus`, comune, mette il modificatore addendo solo con un bonus diverso da 0 e
  altrimenti lo toglie (Decisione 15: mai un modificatore da 0). Le sole direttive Stonecutter nuove del pezzo: un blocco
  `//? if forge {` per l'import di `ForgeMod` e la catena `//? if >=1.21 {` / `//?} else if forge {` / `//?} else {` per
  `applyReach`, `clearReach` e `reach`:
  - 1.21.1: `ADD_VALUE` su `Attributes.BLOCK_INTERACTION_RANGE` ed `ENTITY_INTERACTION_RANGE`;
  - Forge 1.20.1: `ADDITION` su `ForgeMod.BLOCK_REACH.get()` ed `ENTITY_REACH.get()`, con gli UUID da `uuidOf` (due
    campi e due rami di `key` nel blocco di 1.20.1 di oggi, dove su Fabric 1.20.1 non si usano: lo dice il commento);
    `reach` legge `getAttributeValue`, non `getBlockReach`/`getEntityReach`, che in creativa aggiungono fuori dagli
    attributi;
  - Fabric 1.20.1: `applyReach` e `clearReach` vuoti, `reach` dà `Optional.empty()`.
  Ho controllato nelle sorgenti generate da Stonecutter che il ramo giusto sia attivo in ogni variante
  (`versions/<v>/build/generated/stonecutter/...`: Forge su 1.20.1-forge, l'ultimo su 1.20.1-fabric, il primo sulle due
  1.21.1). Javadoc della classe aggiornato (i sei modificatori su 1.20.1, i metodi che chiudono le differenze).
- `client/HeavyReach`: `DISCARD_EYES = 5.95`, `DISCARD_FEET = 8.0`; le tre funzioni pure del pacchetto:
  - `blockRange(heavy, creative, vanilla)`: `FrameBuild.HEAVY.blockReach()` (5,75) per il pesante fuori dalla
    creativa, altrimenti il valore del gioco;
  - `entityRangeSqr(heavy, creative, vanilla)`: il quadrato di `FrameBuild.HEAVY.entityReach()` (14,8225) per il
    pesante fuori dalla creativa, altrimenti il valore del gioco;
  - `discards(build, piedi, blocco, eyeHeight)`: falso se la corporatura non è `HEAVY`; altrimenti vero se il centro del
    blocco sta a 8 o più dai piedi o oltre 5,95 da uno dei tre punti degli occhi (piedi + `standingEyeHeight()`, piedi +
    `crouchingEyeHeight()`, piedi + `eyeHeight`), con i quadrati.
  I punti d'ingresso veri: `onBlockRange` e `onEntityRangeSqr` con "pesante" = `SuitSize.build(giocatore locale)`
  uguale a `HEAVY` e la creativa = `getAbilities().instabuild` (Decisione 16); `onPicked` sostituisce un
  `Minecraft.hitResult` di tipo blocco (`instanceof BlockHitResult` e `getType() == BLOCK`) con
  `BlockHitResult.miss(posizione, faccia, blocco)` se `discards(SuitSize.build(player).orElse(STANDARD), piedi, blocco,
  player.getEyeHeight())`. Giocatore locale null: il valore del gioco. Ognuno cattura `RuntimeException`, scrive
  `Heavy reach failed, the game's reach stays: {}` (con `e.toString()` e la traccia) alla prima eccezione e dà il
  valore del gioco senza scartare. Javadoc: le tre regole con i tre punti degli occhi e la creativa (design §3.4,
  §10.2), il codice nei quattro jar chiamato solo dagli agganci di Fabric 1.20.1. Ho verificato con javap sui jar di
  1.20.1 e 1.21.1 che le API usate (`Minecraft.player`, `Minecraft.hitResult`, `Abilities.instabuild`,
  `Entity.getEyeHeight/getX/getY/getZ`, `BlockHitResult.miss(Vec3, Direction, BlockPos)`, `HitResult.getType`) sono le
  stesse sulle due versioni, perché `client/` non ha direttive.
- `gametest/HeavyFrameGameTests.reachModifiersFollowTheBuild` (una riga `add(tests,`): l'operatore finto
  (`Compat.gameTests().operatorPlayer`) in `GameType.SURVIVAL`, nel punto `STAND`; `debug wear heavy scrap` +
  `SuitTick.tick` → 5,75 e 3,85; `debug wear scrap` + `SuitTick.tick` → 4,5 e 3,0; `debug wear heavy scrap` +
  `SuitTick.tick` → 5,75 e 3,85; `debug wear off` → 4,5 e 3,0 (senza un tick: prova che `clear` toglie la portata);
  su Fabric 1.20.1 (`loaderName()` `fabric` e `getName()` che comincia con `1.20`) `reach` vuota in ogni passo.
  Confronto entro 1e-9; pulizia nel `finally` con `cleanUp`. Javadoc della classe aggiornato (la portata, e
  `SuitTick#tick` fra i tick chiamati a mano).
- `docs/compat.md`: in "`FrameAttributes`" la voce "La portata" (i due modificatori, solo con un bonus, `clear`, la
  sincronizzazione, Fabric 1.20.1, `reach`), gli id e gli attributi per variante in "Differenze chiuse", "Condizione" e
  "Uso"; in "Mixin" la riga che diceva i punti d'ingresso vuoti sostituita con le regole dei tre agganci (le due regole
  del server di Fabric 1.20.1 c'erano già nella voce sopra) e una riga sulla politica (`defaultRequire` 1, rimando
  all'incompatibilità nota in "Limiti noti e rinvii"); nella "Tabella API vanilla/loader → interfaccia" la riga della
  portata.

## TDD

### RED 1 (Step 1 e 3, con i soli JUnit)

`./gradlew --console=plain :1.21.1-neoforge:test` → `BUILD FAILED`, `:1.21.1-neoforge:compileTestJava FAILED`, 18
errori, tutti `cannot find symbol` sul nuovo:

```
FrameRulesTest.java:564: error: cannot find symbol
        assertEquals(1.25, heavyFx.blockReachBonus(), EPS, what + ": heavy block reach bonus");
  symbol:   method blockReachBonus()
HeavyReachTest.java:53: error: cannot find symbol
  symbol:   method discards(FrameBuild,double,double,double,int,int,int,double)
HeavyReachTest.java:82: error: cannot find symbol
  symbol:   method blockRange(boolean,boolean,double)
```

(e `entityReachBonus`, il costruttore a 13 argomenti di `FrameEffects`, `entityRangeSqr`). Atteso: componenti e regole
non esistono ancora; la compilazione si ferma su `blockReachBonus`, come dice lo Step 3.

### RED 2 (Step 2 e 3, con il test in mondo)

Il test in mondo sta in `src/main/java`, che Gradle compila prima dei test: con lui dentro la stessa esecuzione si
ferma prima, su `compileJava`, e non arriva a `blockReachBonus`. Per questo il RED 1 l'ho preso prima di scrivere il
test in mondo. `./gradlew --console=plain :1.21.1-neoforge:test` → `BUILD FAILED`, `:1.21.1-neoforge:compileJava
FAILED`, 2 errori: `HeavyFrameGameTests.java:826: error: cannot find symbol ... symbol: class Reach` e `symbol: method
reach(ServerPlayer)`. Atteso: `FrameAttributes.reach` non esiste ancora.

### GREEN

- Mirato: `./gradlew --console=plain :1.21.1-neoforge:test --tests 'com.toxineren.exoframes.client.HeavyReachTest'
  --tests 'com.toxineren.exoframes.core.frame.FrameRulesTest'` → `BUILD SUCCESSFUL`; `HeavyReachTest tests=5
  failures=0`, `FrameRulesTest tests=35 failures=0` (34 più il nuovo).
- Quattro varianti: vedi "Comandi di fine task".

### Le mutazioni dei JUnit (una per volta, file rimesso e controllato con `cmp` dopo ognuna)

`./gradlew --console=plain :1.21.1-neoforge:test --tests 'com.toxineren.exoframes.client.HeavyReachTest'`, uscita 1
ogni volta, e fallisce esattamente il test atteso:

| Mutazione di `HeavyReach` | Fallisce |
|---|---|
| `>=` → `>` sugli 8 dai piedi | `highTargetsAreDiscardedEightBlocksFromTheFeet` |
| senza il punto degli occhi accovacciati | `courseFloorTargetsFollowTheServerRule` |
| senza il punto degli occhi del client | `crawlingEyesAreTheThirdPoint` |
| senza il controllo "solo il pesante" | `onlyTheHeavyDiscards` |
| la creativa ignorata in `blockRange` | `rangesKeepTheGameInCreativeAndForTodaysFrame` |

### Le mutazioni del test in mondo (sul ramo di 1.21.1, file rimesso dopo ognuna)

`EXO_ACCEPT_EULA=true bash tools/run_gametests.sh 1.21.1-neoforge`:

- `applyReach` che non mette nulla → `FAIL 1.21.1-neoforge`, `wearing the heavy: reach Optional[Reach[block=4.5, ...`;
- `clearReach` che non toglie nulla → `FAIL 1.21.1-neoforge`, `after debug wear off: reach Optional[Reach[block=5.75,
  ...` (al cambio di corporatura li toglie comunque `apply` con il bonus 0, all'uscita solo `clear`).

## Comandi di fine task (sul codice dei due commit)

- `./gradlew --console=plain :1.20.1-forge:build :1.20.1-fabric:build :1.21.1-fabric:build :1.21.1-neoforge:build
  :1.20.1-forge:collectJar :1.20.1-fabric:collectJar :1.21.1-fabric:collectJar :1.21.1-neoforge:collectJar` →
  `BUILD SUCCESSFUL in 46s` (prima esecuzione, 42 task eseguiti, nessun `warning:` né `Cannot remap`); rilanciato dopo
  le mutazioni → `BUILD SUCCESSFUL in 1s` (la compilazione di 1.21.1-neoforge ripresa dalla cache, il resto
  aggiornato: i jar sono quelli del codice dei commit).
- JUnit, con il conto del piano: `1.20.1-forge 480`, `1.20.1-fabric 480`, `1.21.1-fabric 480`, `1.21.1-neoforge 480`;
  0 fallimenti ed errori su ciascuna.
- `bash tools/check_sources.sh` → `OK sources`
- `bash tools/check_jars.sh` → `OK jars`
- `bash tools/check_data.sh` → `OK data`
- `bash tools/check_art.sh` → `OK art`
- `bash tools/client/arm_measure.sh --selftest` → `OK arm_measure`
- `bash tools/client/client_shot.sh --selftest` → `OK passi`
- `EXO_ACCEPT_EULA=true bash tools/run_gametests.sh` (dopo le mutazioni, sul codice dei commit), uscita 0:

```
OK 1.20.1-forge: 296 test obbligatori passati, nessun avviso fuori elenco
OK 1.20.1-fabric: 296 test obbligatori passati, nessun avviso fuori elenco
OK 1.21.1-fabric: 296 test obbligatori passati, nessun avviso fuori elenco
OK 1.21.1-neoforge: 296 test obbligatori passati, nessun avviso fuori elenco
```

  (Le stesse quattro righe anche nella prima esecuzione, subito dopo il primo commit.) Nessun client vero, come chiede
  l'incarico.

## File cambiati

- `src/main/java/com/toxineren/exoframes/core/frame/FrameEffects.java`
- `src/main/java/com/toxineren/exoframes/core/frame/FrameRules.java`
- `src/main/java/com/toxineren/exoframes/compat/FrameAttributes.java`
- `src/main/java/com/toxineren/exoframes/compat/impl/FrameAttributesImpl.java`
- `src/main/java/com/toxineren/exoframes/client/HeavyReach.java`
- `src/main/java/com/toxineren/exoframes/gametest/HeavyFrameGameTests.java`
- `src/test/java/com/toxineren/exoframes/core/frame/FrameRulesTest.java`
- `src/test/java/com/toxineren/exoframes/client/HeavyReachTest.java` (nuovo)
- `docs/compat.md`

Solo i file della lista del task.

## Revisione mia

- Completezza: le interfacce del brief ci sono tutte (componenti in coda, `Reach`, `reach`, i due modificatori con
  gli id e le operazioni per variante, nulla su Fabric 1.20.1, solo con un bonus diverso da 0 e altrimenti tolti, tolti
  da `clear`; le costanti e le tre funzioni di `HeavyReach` con le firme del brief; i punti d'ingresso veri con la
  creativa da `instabuild`, la cattura e la riga del log). I sei JUnit e il test in mondo con i nomi del brief.
- Oltre ai casi del brief, due asserzioni dentro test esistenti (il conto non cambia): `(0, -52, 0)` con i piedi in
  (0,5; -59,5; 0,5), a 8 esatti dai piedi, scartato (il server vuole meno di 8: prova il `>=`); `(5, -55, -3)` dai
  piedi del percorso, scartato in piedi perché sta a 6,027 dagli occhi accovacciati (5,778 da quelli in piedi, 7,908
  dai piedi). Senza la seconda, togliere il punto degli occhi accovacciati non faceva fallire nessun test. Distanze
  calcolate con gli occhi in `float` come il gioco (4,4549999 e 3,4924998); i margini da ogni confine sono almeno 0,077.
- Il test in mondo non distingue il ramo "altrimenti tolti" di `setBonus`: a ogni cambio di corporatura con il comando
  di debug `WornState.changed` chiama `clear` (che toglie la portata) e `SuitTick.forget`, quindi un `apply` con bonus
  0 trova già tolto. Il ramo c'è per la Decisione 15 e per la forma di `apply`; nessun percorso di oggi lo fa scattare.
- Commenti in italiano con apostrofi ASCII, nessun carattere non ASCII nelle righe nuove oltre a `§`; righe entro 120
  colonne (le due più lunghe in `FrameAttributesImpl` e `FrameRules` sono di prima); identificatori, messaggi delle
  asserzioni e riga del log in inglese; i commenti citano il design e la Decisione 15 non è citata nel codice.
- "Una volta per sessione": il flag è statico e non si azzera all'uscita dal mondo (registrare un azzeramento vorrebbe
  un evento in un file fuori dalla lista), quindi la riga ERROR esce al più una volta per avvio del client; il Javadoc
  lo dice così.

## Preoccupazioni

- Il grafo di `graphify-out/` è indietro rispetto al codice (le funzioni nuove di `HeavyReach`, `FrameAttributes.Reach`
  e `reach`, `HeavyReachTest`, `reachModifiersFollowTheBuild`): non l'ho aggiornato, come vuole l'incarico.
- Il RED dello Step 3 con il test in mondo già scritto si ferma su `reach` in `compileJava`, non su `blockReachBonus`
  (il test in mondo sta in `src/main/java`): ho preso i due RED in due esecuzioni, sopra.
- Il terzo punto degli occhi e gli scarti girano davvero solo nel client di 1.20.1-fabric, che questo task non avvia:
  li provano i JUnit puri; il percorso nel client vero è del Task 8.

## Fermato per il limite

Fermato su richiesta di chi coordina (limite d'uso della sessione), dopo il terzo commit.

### La correzione (`4709949`)

Che cosa: in `compat/impl/FrameAttributesImpl.java` il `setBonus(AttributeInstance, ...)` comune lascia il posto a un
`setBonus(LivingEntity, attributo, id, bonus)` in ciascuno dei due rami che hanno gli attributi della portata
(`Holder<Attribute>` su 1.21.1, con l'import di `Holder` in un blocco `//? if >=1.21 {`; `Attribute` su Forge 1.20.1).
Con un bonus diverso da 0 mette il modificatore come prima; con 0 chiede l'istanza dell'attributo e toglie il
modificatore solo se `e.getAttributes().hasModifier(attributo, key(id))` è vero. Anche `clearReach` passa da lì,
con il bonus 0. Javadoc della classe e `docs/compat.md` ("La portata" e "Condizione") lo dicono.

Perché: su 1.20.1 `LivingEntity.getAttribute` → `AttributeMap.getInstance` è un `computeIfAbsent` [javap sul jar di
Forge 47.4.29] e crea l'istanza. Forge legge la portata solo con `getAttributeValue` → `AttributeMap.getValue` e con
`hasModifier`, tutti e due `Map.get` [javap], e nessuna classe di Forge crea l'istanza di `forge:block_reach` o
`forge:entity_reach`. Quindi il primo commit, a ogni `apply` con bonus 0 e a ogni `clear`, creava per chi indossa il
telaio di oggi su Forge 1.20.1 le due istanze (a valore base). Un'istanza in più va al client con gli attributi
sincronizzati (`getSyncableAttributes`, nel pacchetto all'accoppiamento) e nel salvataggio del giocatore
(`AttributeMap.save`), contro la Decisione 15 ("gli attributi mandati al client restano quelli di oggi, byte per
byte"). Su 1.21.1 il gioco crea le due istanze da sé a ogni tick (`updatePlayerAttributes`), ma la regola è la stessa
nei due rami; su Fabric 1.20.1 nulla. I test in mondo leggono solo i valori, e non lo vedevano.

Prova (una sonda temporanea, mai committata, in testa a `reachModifiersFollowTheBuild`: `debug wear scrap`,
`SuitTick.tick`, `debug wear off`, poi gli id di `getSyncableAttributes()` non devono contenere `forge:block_reach`
né `forge:entity_reach`), con `EXO_ACCEPT_EULA=true bash tools/run_gametests.sh 1.20.1-forge`:
- RED, sul codice di `2946462`: `FAIL 1.20.1-forge`, `TEMP today's frame created reach instances:
  [minecraft:generic.armor, forge:block_reach, forge:entity_reach, minecraft:generic.armor_toughness,
  minecraft:generic.movement_speed]`;
- GREEN, con la correzione: `OK 1.20.1-forge: 296 test obbligatori passati, nessun avviso fuori elenco`.
La sonda poi è stata tolta (`git checkout` del file del test in mondo, che è quello di `2946462`).

### Che cosa è girato sul codice di `4709949`

- `./gradlew --console=plain :1.20.1-forge:build :1.20.1-fabric:build :1.21.1-fabric:build :1.21.1-neoforge:build
  :1.20.1-forge:collectJar :1.20.1-fabric:collectJar :1.21.1-fabric:collectJar :1.21.1-neoforge:collectJar` →
  `BUILD SUCCESSFUL in 31s` (34 task eseguiti, le quattro `compileJava` e i quattro `test`); JUnit `480` su ciascuna
  delle quattro varianti, 0 fallimenti ed errori.
- `bash tools/check_sources.sh` → `OK sources`.
- I test in mondo di 1.20.1-forge con la correzione (con la sonda in più): `OK 1.20.1-forge: 296 test obbligatori
  passati, nessun avviso fuori elenco`.

### Che cosa resta

Sul codice di `4709949`, non rilanciati dopo la correzione (erano tutti verdi sul codice di `63fe0ae`, vedi "Comandi di
fine task"):
- `EXO_ACCEPT_EULA=true bash tools/run_gametests.sh` sulle quattro varianti (atteso 296 ciascuna; 1.20.1-forge è
  già verde con la correzione, le altre tre non rilanciate: su 1.21.1 il ramo cambia solo nel percorso del bonus 0, e su
  1.20.1-fabric il codice non cambia);
- `bash tools/check_jars.sh`, `bash tools/check_data.sh`, `bash tools/check_art.sh`,
  `bash tools/client/arm_measure.sh --selftest`, `bash tools/client/client_shot.sh --selftest` (i jar sono quelli della
  build qui sopra).
Il grafo di `graphify-out/` resta indietro rispetto al codice, come detto in "Preoccupazioni".

## Ripresa: la portata sulle entità 4,5

Ripreso su HEAD 1786aea (dopo `4709949` solo commit di design e memoria). La risposta del proprietario alla domanda 5
(design exoframe pesante §2.5, §3.4, §3.12 punto 5, §11, commit fc55f8f): la portata del pesante sulle entità è 4,5
invece di 3,85; sui blocchi resta 5,75. Il design non l'ho toccato.

### Commit

- `9bd516b` frame, client, compat: la portata del pesante sulle entita' a 4,5, risposta del proprietario alla domanda 5.

### Che cosa è cambiato

- `core/frame/FrameBuild.java`: `HEAVY` con `entityReach` 4,5 (il bonus `entityReachBonus()` diventa 1,5, esatto in
  `double`; 3,0 + 1,5 = 4,5 e 4,5² = 20,25 esatti) e il suo Javadoc. Il file non era nella lista del Task 7, ma il
  numero sta lì (brief, domanda 5: "Dove sta: `FrameBuild.HEAVY`"); con lui `FrameBuildTest`, che lo fissa.
- Test: `FrameBuildTest.heavyHasTheDesignNumbers` (4,5 e 1,5), `FrameRulesTest.heavyAddsTheReachBonusWhateverTheEnergyAndPieces`
  (1,5 nei tre stati; 1,25 sui blocchi e 0 e 0 per il telaio di oggi come prima), `HeavyReachTest.rangesKeepTheGameInCreativeAndForTodaysFrame`
  (`entityRangeSqr(true, false, 9.0)` 20,25 entro 1e-9; creativa e telaio di oggi 9,0 come prima),
  `HeavyFrameGameTests.reachModifiersFollowTheBuild` (5,75 e 4,5 con il pesante; 4,5 e 3,0 con il telaio di oggi e senza;
  vuota su Fabric 1.20.1, come prima).
- Javadoc di `FrameAttributes` (+1,5) e di `HeavyReach` (4,5, e perché sulle entità non si scarta nulla);
  `docs/compat.md` (+1,5, 4,5, 4,5² = 20,25, e la regola del server sulle entità qui sotto).

### TDD

RED, con i soli test cambiati (il codice ancora a 3,85), in una sola chiamata:
- `./gradlew --console=plain :1.21.1-neoforge:test --tests '...FrameBuildTest' --tests '...FrameRulesTest' --tests
  '...HeavyReachTest'` → uscita 1, `44 tests completed, 3 failed`:
  `HeavyReachTest > rangesKeepTheGameInCreativeAndForTodaysFrame() FAILED ... heavy squared entity range ==> expected:
  <20.25> but was: <14.822500000000002>`; `FrameBuildTest > heavyHasTheDesignNumbers() FAILED ... expected: <4.5> but
  was: <3.85>`; `FrameRulesTest > heavyAddsTheReachBonusWhateverTheEnergyAndPieces() FAILED ... no pieces nor cell: heavy
  entity reach bonus ==> expected: <1.5> but was: <0.8500000000000001>`.
- `EXO_ACCEPT_EULA=true bash tools/run_gametests.sh 1.21.1-neoforge` → `FAIL 1.21.1-neoforge`, `wearing the heavy: reach
  Optional[Reach[block=5.75, entity=3.85]], expected 5.75 on blocks and 4.5 on entities`.
GREEN: i comandi di fine task qui sotto, dopo il cambio di `FrameBuild`.

### Il server di Fabric 1.20.1 sulle entità (il punto 2)

Letto con javap sul jar di 1.20.1 con i nomi Mojang:
- `ServerGamePacketListenerImpl.handleInteract(ServerboundInteractPacket)`, l'unico ingresso per colpire (ATTACK) e
  per usare (INTERACT, INTERACT_AT) un'entità: dopo il confine del mondo, `entity.getBoundingBox().distanceToSqr(
  player.getEyePosition()) < MAX_INTERACTION_DISTANCE`, e solo allora `dispatch` al gestore; `MAX_INTERACTION_DISTANCE` =
  `Mth.square(6.0)` = 36 (inizializzatore statico). Il gestore (`ServerGamePacketListenerImpl$1`) non ha altri
  controlli della distanza; in `Player.attack` l'unico `distanceToSqr(Entity)` è quello del colpo di spazzata sui
  bersagli vicini, non un cancello.
- Quindi il server misura dagli **occhi della sua posa al punto più vicino del riquadro** del bersaglio, contro 6, non
  dai piedi. L'esempio di partenza (un bersaglio all'altezza degli occhi a 4,5 in orizzontale, circa 6,3 dai piedi) sta
  a 4,5 dagli occhi: accettato.
- Il client (`GameRenderer.pick`, con l'aggancio della costante) mira un'entità solo se il raggio dagli occhi entra
  nel suo riquadro (allargato di `getPickRadius()`, 0 per le entità del gioco base) entro 20,25 al quadrato, cioè 4,5;
  il punto più vicino del riquadro non è più lontano del punto d'entrata. Nella stessa posa e nello stesso punto il
  server accetta tutto ciò che il client mira: 4,5 contro 6, margine 1,5.
- Con le pose diverse fra client e server (i tick di un cambio di posa): occhi in piedi e accovacciati distano 0,9625,
  e 4,5 + 0,9625 = 5,4625 < 6, accettato; con gli occhi a carponi (1,10) le distanze sono 2,3925 da quelli
  accovacciati e 3,355 da quelli in piedi, e il riquadro può stare fino a 6,89 e 7,86 dagli occhi del server, oltre 6.
  Sono gli stessi tick già scoperti con 3,85 (fino a 6,24 e 7,21): la 4,5 non apre casi nuovi, allarga solo la zona.
- Decisione: nessuno scarto sulle entità, perché nella stessa posa il server non rifiuta nulla di ciò che il client
  ora mira, e quindi nessun JUnit nuovo (480 come prima). Lo dicono il Javadoc di `HeavyReach` e `docs/compat.md`.
  Lo stesso principio degli scarti dei blocchi applicato ai tick di posa diversa (i punti degli occhi in piedi e
  accovacciati anche per le entità) non l'ho messo: nella posa stabile scarterebbe colpi che il server accetta (per
  esempio, a carponi, un'entità più in basso oltre 5,95 dagli occhi in piedi), e sarebbe una regola nuova, non chiesta.

### Comandi di fine task (sul codice di `9bd516b`)

- `./gradlew --console=plain :1.20.1-forge:build :1.20.1-fabric:build :1.21.1-fabric:build :1.21.1-neoforge:build
  :1.20.1-forge:collectJar :1.20.1-fabric:collectJar :1.21.1-fabric:collectJar :1.21.1-neoforge:collectJar` →
  `BUILD SUCCESSFUL in 1m` (43 task eseguiti), nessun `warning:` né `Cannot remap`.
- JUnit: `1.20.1-forge 480`, `1.20.1-fabric 480`, `1.21.1-fabric 480`, `1.21.1-neoforge 480`, 0 fallimenti ed errori.
- `OK sources`, `OK jars`, `OK data`, `OK art`, `OK arm_measure`, `OK passi`.
- `EXO_ACCEPT_EULA=true bash tools/run_gametests.sh`, uscita 0:

```
OK 1.20.1-forge: 296 test obbligatori passati, nessun avviso fuori elenco
OK 1.20.1-fabric: 296 test obbligatori passati, nessun avviso fuori elenco
OK 1.21.1-fabric: 296 test obbligatori passati, nessun avviso fuori elenco
OK 1.21.1-neoforge: 296 test obbligatori passati, nessun avviso fuori elenco
```

Questi comandi coprono anche la correzione di `4709949`, per cui la sezione "Fermato per il limite" elencava quello che
restava: ora non resta nulla.

### Preoccupazioni

- I tick di posa diversa fra client e server con gli occhi a carponi possono far rifiutare in silenzio al server di
  Fabric 1.20.1 un colpo su un'entità oltre 6 dai suoi occhi (come già con 3,85, e come per i blocchi nel caso che il
  design lascia scoperto); se il proprietario lo vuole coperto, è una regola da decidere.
- `FrameBuild.java` e `FrameBuildTest.java` sono fuori dalla lista dei file del Task 7: il numero da cambiare sta lì.
- Il grafo di `graphify-out/` resta indietro rispetto al codice.

## Correzione 1 della revisione

Il rilievo (Important 1): la correzione della Decisione 15 (`4709949`) non aveva una prova permanente; riportare
`setBonus` a `getAttribute` senza condizione non faceva fallire nulla. Commit `cdf0615` (HEAD di partenza afb56b8), solo
`gametest/HeavyFrameGameTests.java`; i conti restano 480 JUnit e 296 test in mondo.

### Che cosa è cambiato

- In `reachModifiersFollowTheBuild`, prima dei quattro passi di prima, il telaio di oggi messo e tolto:
  `debug wear scrap`, `SuitTick.tick`, controllo; `debug wear off`, controllo. Il controllo
  (`assertNoForgeReachInstances`) agisce solo su Forge 1.20.1 (loader `forge`, versione che comincia con `1.20`): fra
  le istanze di `player.getAttributes().getSyncableAttributes()` non ci devono essere `forge:block_reach` né
  `forge:entity_reach`, con il messaggio `<passo>: today's frame created reach attribute instances: <id>`. È il
  controllo della sonda temporanea della sezione "Fermato per il limite". I quattro passi di prima restano, con i tick
  spostati di uno (`t0 + 1` … `t0 + 3`).
- Perché prima e non dopo `debug wear scrap` e `debug wear off` dei passi di prima, come diceva il rilievo: il primo
  passo mette il pesante, e i suoi modificatori creano le due istanze, che restano nella mappa degli attributi (un
  `AttributeMap` non toglie mai un'istanza: togliere il modificatore lascia l'istanza senza modificatori). Dopo il
  pesante il controllo fallirebbe anche con la correzione. Per questo serve un giocatore che il pesante non l'ha mai
  indossato, come nella sonda.
- `attributeId(AttributeInstance)`: l'attributo di un'istanza è un `Attribute` su 1.20.1 e un `Holder<Attribute>` su
  1.21.1 [javap], e i test non hanno direttive; il metodo legge l'id dal `Holder` (`unwrapKey`) o dal registro
  (`BuiltInRegistries.ATTRIBUTE.getKey`), così il file compila sulle quattro varianti. Import nuovi: `Holder`,
  `Attribute`, `AttributeInstance`. Javadoc del test e dei due metodi nuovi.

### La prova che può fallire

Con il ramo di Forge di `setBonus` in `FrameAttributesImpl` riportato a `getAttribute` senza condizione (con il bonus 0
`remove(e.getAttribute(attribute), id)`, come in `2946462`), `EXO_ACCEPT_EULA=true bash tools/run_gametests.sh
1.20.1-forge` → uscita 1, `FAIL 1.20.1-forge: Gradle e' uscito con 1`, nessun errore di compilazione, e il test dice:
`wearing today's frame before the heavy: today's frame created reach attribute instances:
[minecraft:generic.armor_toughness, forge:block_reach, minecraft:generic.armor, minecraft:generic.movement_speed,
forge:entity_reach]`. Poi il file è stato rimesso (`cmp` con la copia e `git diff --quiet`: uguale a HEAD).

### Comandi (sul codice di `cdf0615`)

- `./gradlew --console=plain :1.20.1-forge:build` → `BUILD SUCCESSFUL in 8s`; JUnit `1.20.1-forge 480`, 0 fallimenti
  ed errori.
- `bash tools/check_sources.sh` → `OK sources`.
- `EXO_ACCEPT_EULA=true bash tools/run_gametests.sh`, uscita 0:

```
OK 1.20.1-forge: 296 test obbligatori passati, nessun avviso fuori elenco
OK 1.20.1-fabric: 296 test obbligatori passati, nessun avviso fuori elenco
OK 1.21.1-fabric: 296 test obbligatori passati, nessun avviso fuori elenco
OK 1.21.1-neoforge: 296 test obbligatori passati, nessun avviso fuori elenco
```
