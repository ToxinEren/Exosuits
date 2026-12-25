# Task 14: secchi, barche, ninfee e bottiglie lontani come gli altri clic. Rapporto

**Stato: fatto** (25/12, 00:06-02:15 UTC). Un commit, firmato, non spinto: `20eeb61` "nel pesante secchi, barche, ninfee, bottiglie e pennello arrivano lontano come gli altri clic, anche su 1.20.1".

Una cosa fatta che il brief non chiedeva: un'attesa di un secondo in `hit_floor`, nel percorso di `m4p1_shots.sh`. Il perché è nel passo 5.

Checkout `<scratchpad>/m4p3/secchi-clone`, ramo `m4p3-secchi`, BASE `222f9acc7b3ace34a17b1a314540b7990968249f`.
Le prove sono citate per numero: stanno in `task-14-prove/`. File temporanei in `<scratchpad>/m4p3/t14/` (qui `t14/`).

## Avanzamento

- [x] Passo 1: JUnit, due rossi e il verde (prove 01 e 03).
- [x] Passo 2: test in mondo, rosso prima degli agganci e sulle righe 2 e 3 della tabella con i difetti piantati (prove 02, 04, 05).
- [x] Passo 3: il codice, la build, 516 JUnit e 318 test in mondo per variante, sulle quattro varianti (prove 07 e 08).
- [x] Passo 4: `check_jars.sh`: `OK jars` sui jar nuovi; i tre difetti del brief e gli altri su copie dei jar, tutti presi (prova 06).
- [x] Passo 5: la barca nel client vero: il rosso (prova 09), `1.20.1-fabric` (prova 10) e `1.21.1-neoforge` (prova 12) con 18 controlli `ok` ciascuna. In mezzo una corsa caduta, spiegata (prova 11).
- [x] Passo 6: documenti e commit.
- [x] Comandi di fine task (prove 08 e 14).

## Che cosa c'è ora

- `frame/SuitReach`, comune ai due lati, è la sola regola della portata sui blocchi dove il gioco ha un numero fisso: per un giocatore che indossa il pesante, fuori dalla creativa, 5,75; per ogni altro, `null` compreso, il numero che riceve. Non lancia. `HeavyReach.onBlockRange` (la mira del client su Fabric 1.20.1) la chiama, e la regola pura che stava lì è uscita.
- `mixin/fabric/ItemReachMixin` (solo 1.20.1-fabric) e `mixin/BrushReach120Mixin` (Fabric e Forge 1.20.1), sottili, con i valori del brief: `require = 4` e priorità 1500 il primo, `@ModifyArg` sull'argomento 2 il secondo.
- La configurazione solo di Fabric ha il package `com.toxineren.exoframes.mixin` nelle due cartelle; su 1.20.1 la sezione `mixins` ha `fabric.ItemReachMixin` e la sezione `client` `client.fabric.GameRendererReachMixin`; su 1.21.1 sono vuote. `BrushReach120Mixin` è la terza voce di `mixins` della configurazione comune di 1.20.1. `build.gradle.kts` compila ciascuna classe solo dove serve.

## Prove

### Passo 1, JUnit

Comando: `./gradlew --console=plain :1.20.1-fabric:test --tests '*SuitReachTest' --tests '*HeavyReachTest'`.

- Rosso 1, prima di `SuitReach`: `compileTestJava FAILED`, 6 errori, tutti `cannot find symbol … variable SuitReach` (prova 01). Atteso: la classe non c'è.
- Rosso 2, con un `SuitReach` difettoso, la regola che ignora `creative` e il punto d'ingresso senza il caso `null` (prova 03): `8 tests completed, 2 failed`; `onlyTheHeavyInSurvivalChangesTheGamesRange`: `heavy in creative ==> expected: <5.0> but was: <5.75>`; `withoutAPlayerTheGamesRangeStays`: `NullPointerException … because "player" is null`. Per vedere rosso il secondo ho dovuto togliere anche il `catch`: con il `catch` al suo posto un `null` dà comunque il numero del gioco, con una riga d'errore nel log, quindi le due guardie si coprono e il test da solo non distingue.
- Verde, con il codice del task: `BUILD SUCCESSFUL in 16s`, `HeavyReachTest` 6 test, `SuitReachTest` 2 (prova 03).

### Passo 2, test in mondo

Comando: `bash tools/run_gametests.sh <variante>`. Su Fabric i messaggi dei test falliti non sono nel log ma in `versions/<variante>/build/gametest/report.xml`.

- Prima degli agganci (prova 02), come il brief: su `1.20.1-fabric` 318 test e 2 falliti, `items_with_their_own_ray_reach_as_far_as_the_aim` (`left water in [], expected [BlockPos{x=4, y=1, z=4}]; game's result PASS`) e `brush_reaches_as_far_as_the_aim` (`brushing: false`); su `1.20.1-forge` 318 e 1, il solo pennello. Sempre sulla prima riga della tabella, il pesante a 5,56.
- Le altre due righe, con il codice al suo posto e un difetto per volta (prova 04). Con 7 blocchi per tutti cade la riga 2, il pesante a 6,50 (secchio e pennello su Fabric, pennello su Forge). La riga 3, il telaio di oggi a 5,50, con quel difetto non si raggiunge, perché il test si ferma alla 2: l'ho vista rossa con un secondo difetto, 7 blocchi solo a chi non ha il pesante.
- La barca: nel test viene dopo il secchio, quindi con i difetti qui sopra cadeva sempre il secchio. Tolto per prova il secchio dal test, la barca cade da sola sulle tre righe (senza `fabric.ItemReachMixin`; con 7 per tutti; con 7 senza il pesante) (prova 04).
- Un aggancio che non trova i suoi punti (`require = 5`; un nome che non c'è): il server dei test in mondo si ferma all'avvio, su `1.20.1-fabric` con `failed injection check, (4/5) succeeded` e su `1.20.1-forge` con `(0/1) succeeded`; nessun test parte (prova 05). È la frase di `docs/compat.md` sul server dedicato.
- Tolti i difetti, `src/` è uguale alla copia fatta prima (`diff -r` senza righe).

### Passo 3, il codice

- Build delle quattro varianti: `BUILD SUCCESSFUL in 55s`; 516 JUnit per variante, nessun fallito; test in mondo 318 su 318 sulle quattro, nessun avviso fuori elenco (prova 08).
- `require = 4` trova le sue quattro costanti: nel gioco di sviluppo (il server dei test in mondo di 1.20.1-fabric parte, e con `require = 5` si ferma dicendo `4/5`, prova 05) e, con i nomi di produzione, nel bytecode: `class_1792.method_7872` carica `5.0d` quattro volte e il jar porta `require=4` su quel metodo (prova 07). Che il jar di produzione parta davvero lo dice il passo 1 della checklist, sul PC del proprietario.
- Il pennello: la chiamata a `getHitResultOnViewVector` è una sola, nei nomi di Fabric (`method_49998`) e in quelli di Forge (`m_278180_`), e i due jar portano quei nomi (prova 07).

### Passo 4, `check_jars.sh`

Comando: `python3 -I t14/jar_difetti.py <checkout> <cartella>` (lo script è anche in `task-14-prove/06-jar_difetti.py`): per ogni difetto copia `build/libs/all`, cambia un jar solo e lancia `bash tools/check_jars.sh <copia>`. I jar di `build/libs` restano intatti (impronte uguali prima e dopo). Uscite nella prova 06.

- I tre del brief, un `FAIL` ciascuno, che nomina il difetto:
  - `fabric.ItemReachMixin` tolto dalla configurazione → `sezione mixins [] invece di ['fabric.ItemReachMixin']`;
  - `ItemReachMixin.class` nel jar di Forge → `classi dei mixin solo di Fabric in un jar forge: …/mixin/fabric/ItemReachMixin.class`;
  - `BrushReach120Mixin` tolto da `mixins` (Forge, e lo stesso su Fabric) → `sezione mixins ['PlayerSize120Mixin', 'PlayerSuitMixin'] invece di ['BrushReach120Mixin', …]`.
- I sette di prima raccontati in `docs/compat.md` per (e3) hanno ancora senso tutti e sono ancora presi; con i due nuovi fanno i nove che il documento nomina ora.
- In più: la classe degli oggetti che manca; la stessa nel jar di 1.21.1-fabric; il package di prima; `BrushReach120Mixin.class` nel jar di NeoForge; la stessa con i nomi Mojang. La copia intatta dà `OK jars`.
- In (e2) ho tolto la riga `<mixin> non elencato in <configurazione>`: diceva una seconda volta ciò che dice il confronto delle sezioni, e un mixin tolto dava due `FAIL`. Nessun caso resta scoperto: i nomi di `TARGETS` sono tutti nelle due liste attese.

### Passo 5, la barca nel client vero

Comando: `EXO_ACCEPT_EULA=true bash tools/client/m4p1_shots.sh <variante> …/corse/task14/<variante>/m4p1`.

| Corsa | Esito | Prova |
|---|---|---|
| `1.20.1-fabric` senza la voce `fabric.ItemReachMixin` (il rosso, non committato) | ferma su `execute if entity @e[type=minecraft:boat]`, il passo della barca, e su nessun altro | 09 |
| `1.21.1-neoforge`, la prima volta | **caduta** al bersaglio dopo la barca | 11 |
| `1.21.1-neoforge`, con lo script corretto | `OK`, 18 `ok`, nessun `KO`, i tre `log-check.txt` vuoti, 489 s | 12 |
| `1.20.1-fabric`, con lo script corretto | `OK`, 18 `ok`, nessun `KO`, i tre `log-check.txt` vuoti, 466 s | 10 |

- Nel rosso la riga della mira della barca c'era già (`hit=BLOCK 0,-61,-3`): mirare ci arrivava, posare no. La configurazione è stata rimessa.
- Nelle due corse verdi il server conta una barca dopo il clic (`Test passed, count: 1`) e la toglie; alla fine del percorso non ne resta nessuna.
- Nessun controllo della grafica è caduto su `1.20.1-fabric`: nessuna soglia da discutere.
- Il controllo `mira` su copie delle due cartelle (prova 13, script `13-mira-copie.sh`): con la mira del gioco sbaglia dieci righe, compresa quella nuova; con le righe di `1.21.1-neoforge` lette come `1.20.1-fabric` sei; senza la riga della barca una, "nessuna riga". Le cartelle intatte passano.

#### La corsa caduta: una gara che c'era già in `hit_floor`

La barca era stata posata e tolta. Si è fermato il bersaglio dopo, il mezzo in piedi: il clic destro non aveva posato nulla. I tre `KO` (`mira`, `visuale`, `telecamera`) dicono tutti la stessa cosa, l'esecuzione C fermata a metà.

`hit_floor` rimetteva il blocco rotto con `setblock` e cliccava subito con il destro. Il server manda i blocchi cambiati solo al tick dopo (fino a 50 ms); il clic parte poche decine di millisecondi dopo il comando. Se il client lo legge prima che arrivi il blocco, mira ancora nel vuoto e il clic va perso.

La misura è nella prova 11, con lo script accanto (`11-gara-client.sh`):

| Misura nel client vero di 1.21.1-neoforge, con il pesante | Clic persi |
|---|---|
| `setblock` e subito il clic, **nessuna barca nel mondo** | 3 su 60 |
| lo stesso con `@attendi 1` fra i due | 0 su 30 |
| la barca del percorso posata e tolta, poi il bersaglio mezzo con l'attesa | 0 su 10 |

- Quindi la causa non è la barca. Lo 0 su 30 da solo non basterebbe a provare il rimedio: lo spiega il meccanismo, perché un secondo sono 20 tick e il blocco parte al primo.
- Nei tre clic persi il client vede il blocco 47-55 ms dopo l'inizio dell'ultimo comando prima del clic (nella corsa caduta 51). In quelli andati a segno da 1 a 77: con il blocco in ritardo il clic si salva solo se il client lo legge al tick dopo.
- Nelle corse di prima su Forge e NeoForge che ho nella cartella temporanea i clic persi sono 0 su 120, quindi la gara non si era mai vista.
- **Il rimedio**: `@attendi 1` in `hit_floor` fra il blocco rimesso e il clic destro, con il perché nel commento. Nessun'altra sequenza di `tools/client/` ha un `setblock` seguito subito da un clic. L'ho fatto senza chiedere perché sta nell'esecuzione C, che è mia, e perché senza la sequenza cadrebbe ogni tanto anche a chi viene dopo. Si toglie levando quel passo.
- Ho rifatto anche `1.20.1-fabric`, che era già verde, per avere le due corse con lo stesso script (stessa impronta di `src`, `build.gradle.kts` e `tools`). Il rosso no: è di prima dell'attesa, ma il passo della barca non è cambiato e la corsa si era fermata proprio lì.
- Dopo le corse nello script è cambiato solo un commento, i tempi misurati (la C ora 149-168 s, la B 82-99); lo stesso nel README. Le righe di codice sono quelle delle corse.

### Passo 6, i documenti

- `docs/compat.md`: il limite dei secchi non c'è più; al suo posto le tre cose che restano (la creativa, il bordo su Fabric 1.20.1, le mod che riscrivono i due metodi), una voce nuova in "Mixin", (e2) ed (e3) aggiornati, la verifica.
- Checklist: i due punti "Solo su 1.20.1-fabric" del passo 24 sono una prova sola per tutte le varianti, sul terzo blocco, con la riga sui jar di prima.
- `tools/client/README.md`, `tools/README.md` e i Javadoc di `HeavyReach`, `GameRendererReachMixin`, `FrameAttributes` e `FrameAttributesImpl`: da dove viene la portata su Fabric 1.20.1.

## Comandi di fine task

Build, JUnit e test in mondo sono della prova 08; `src/` e `build.gradle.kts` da allora non sono cambiati (stessa impronta della differenza da BASE, prova 14). Gli altri li ho lanciati alla fine, con i documenti e gli script definitivi (prova 14).

| Comando | Uscita |
|---|---|
| `./gradlew … :build … :collectJar`, le quattro varianti | `BUILD SUCCESSFUL in 55s` |
| JUnit per variante | `1.20.1-forge 516`, `1.20.1-fabric 516`, `1.21.1-fabric 516`, `1.21.1-neoforge 516`, nessun fallito |
| `bash tools/run_gametests.sh` | `OK 1.20.1-forge: 318 test obbligatori passati, nessun avviso fuori elenco` e le stesse per `1.20.1-fabric`, `1.21.1-fabric`, `1.21.1-neoforge` |
| `check_sources.sh`, `check_jars.sh`, `check_data.sh`, `check_art.sh` | `OK sources`, `OK jars`, `OK data`, `OK art` |
| le prove di `arm_measure.sh`, `client_shot.sh`, `measure_lib.sh`, `suit_reference.py` | `OK arm_measure`, `OK passi`, `OK measure_lib`, `OK suit_reference: 49 casi` |

`tools/log_allowlist.txt` e `graphify-out/` sono come in BASE.

## File cambiati

Venti, tutti dell'elenco del brief.

- Nuovi: `frame/SuitReach`, `mixin/fabric/ItemReachMixin`, `mixin/BrushReach120Mixin`, `SuitReachTest`.
- Codice: `client/HeavyReach`, `HeavyReachTest`, `gametest/HeavyFrameGameTests`, `build.gradle.kts`, le tre configurazioni dei mixin (la comune di 1.20.1 e quella solo di Fabric nelle due cartelle); solo Javadoc e commenti in `GameRendererReachMixin`, `FrameAttributes`, `FrameAttributesImpl`.
- Strumenti e documenti: `tools/check_jars.sh`, `tools/README.md`, `tools/client/m4p1_shots.sh`, `tools/client/README.md`, `docs/compat.md`, `docs/test-in-gioco/m4p1-pesante-dentro-e-fuori.md`.

## Autoverifica

Ho riletto tutta la differenza due volte, codice, script e documenti. Corretto prima del commit:

- in `docs/compat.md` due frasi dicevano un po' più di ciò che avevo provato: i 7 blocchi solo a chi non ha il pesante li ho visti su `1.20.1-fabric` e non su Forge, e l'aggancio senza i suoi punti era uno diverso per variante;
- i tempi della sequenza, che con i passi nuovi uscivano dall'intervallo scritto.

## Da sapere

1. **`README.md` nella radice** non è nel mio elenco e non l'ho toccato: la riga 35 dice "oggi 316 test" (ora 318), e la riga 11 che la portata su Fabric 1.20.1 la dà "un mixin del client" (vero per la mira, non per gli oggetti).
2. **Il grafo** in `graphify-out/` è indietro rispetto al codice.
3. Nel client vero la barca l'ho provata su `1.20.1-fabric` e `1.21.1-neoforge`, come chiede il brief. Su `1.20.1-forge` e `1.21.1-fabric` secchio, barca e pennello li provano i test in mondo.
4. Che il jar di produzione di `1.20.1-fabric` parta con i due agganci lo dice solo il passo 1 della checklist, sul PC del proprietario: qui ho controllato i nomi nel jar e il client di sviluppo.
5. In questa macchina `git log --format=%G?` dà `N` perché manca l'elenco dei firmatari; la firma nel commit c'è.
