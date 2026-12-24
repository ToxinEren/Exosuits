# Rapporto del Task 5a: il per 3, regole, config e contatore

**Stato: DONE.** BASE `0e9063b`, ramo `m4p2-banco`, un commit, non spinto:

- `52bfa4b` "core, gametest: il pesante protegge, consuma e rallenta per tre, con i moltiplicatori nella config e il contatore in long"

Per variante: 492 JUnit (erano 485), 310 test in mondo (erano 308). `m4p1_shots.sh` su 1.21.1-neoforge: `OK`, quattordici controlli `ok`. Le prove citate stanno in `task-5a-prove/`.

## Che cosa c'è di nuovo

- **`FrameRules`**: tre `switch` esaustivi sulla corporatura dello stato. Il pesante ha la protezione dei pezzi integri per `heavy.protectionMultiplier`, al più 30 (`HEAVY_MAX_ARMOR_POINTS`) e prima della riduzione a cella vuota; i consumi per `heavy.consumptionMultiplier`, dentro `consumptionMultiplier`, da cui passano attività, moduli, salto e usi; la penalità di base `min(base × m, max(base, 0,75))` (`HEAVY_MAX_SPEED_PENALTY`). Per `STANDARD` ogni ramo dà il valore di prima.
- **`ExoframesConfig.Heavy`**, i tre moltiplicatori a 3,0, e la loro validazione in `ConfigValidation` (sopra 0, al più `MAX_MULTIPLIER`; fuori il predefinito, con una riga).
- **`EnergyMeter.tick`** conta in `long` i millesimi, la somma con il riporto e gli RE interi; alla cella chiede al più `Integer.MAX_VALUE`.
- **`FrameBuild`**: il solo Javadoc della classe.
- **Test**: sette JUnit in più (uno del contatore, tre della config, tre delle regole), e `heavyDiffersFromTodayOnlyInItsOwnNumbers` al posto di `heavyAddsTheReachBonusWhateverTheEnergyAndPieces`, riscritto con tutti gli altri componenti ancora confrontati. Due test in mondo, `heavyModifiersAreThreeTimesTodays` e `heavyDrainsThreeTimesTodays`, con una forma di `prepared` che prende la corporatura. Nessuna attesa del telaio di oggi è cambiata.
- **`m4p1_shots.sh`**, passo 6: 5 s sotto il primo soffitto, 3 s contro i tappeti, 12 s accovacciato. La testata e `tools/client/README.md` dicono i tempi, le velocità (0,12 e 0,15 blocchi per tick) e le durate misurate in questa corsa.
- **`README.md`**, paragrafo della config: la sezione `heavy`.

## Prima il rosso

**1. Il contatore** (`rosso-1-contatore.txt`). `./gradlew --console=plain :1.21.1-neoforge:test --tests '*EnergyMeterTest*'` → 8 test, 1 fallito, `hugeTicksAreCountedInLong`: `expected: <2700000> but was: <0>`, `expected: <4500000> but was: <205032>`, `expected: <10000000> but was: <0>`. Atteso: il conto in `int` trabocca, negativo a 60 e tagliato a 100.

**2. La config, senza la sezione** (`rosso-2-config-compilazione.txt`). `./gradlew --console=plain :1.21.1-neoforge:build` → `compileTestJava FAILED`, 12 errori `cannot find symbol` su `heavy`. Atteso.

**2b. La sezione scritta ma non validata** (`rosso-2b-config-senza-validazione.txt`), una corsa in più, per vedere rosse le asserzioni e non solo la compilazione: 40 test, 2 falliti.

| Test | Messaggio |
|---|---|
| `nullHeavySectionIsOneProblem` | `expected: <[heavy: section missing, using defaults]> but was: <[]>` |
| `heavyMultipliersStayAboveZeroAndAtMostTen` | `heavy.protectionMultiplier ==> expected: <0.001> but was: <3.0>` |

**3. Le regole di prima** (`rosso-3-regole-junit.txt`, `rosso-3-regole-in-mondo.txt`). La build di 1.21.1-neoforge → `492 tests completed, 4 failed`; `bash tools/run_gametests.sh 1.21.1-neoforge` → uscita 1, `2 required tests failed` su 310. Atteso: il pesante aveva i numeri di oggi.

| Test | Messaggio |
|---|---|
| `heavyDiffersFromTodayOnlyInItsOwnNumbers` | `speed multiplier ==> expected: <0.165> but was: <0.255>`, `consumption multiplier ==> expected: <3.0> but was: <1.0>` |
| `heavyProtectionStopsAtThirtyBeforeTheEmptyCell` | `six pieces ==> expected: <30.0> but was: <15.0>` |
| `heavyBasePenaltyNeverMakesItFasterThanToday` | `base penalty 0.15, multiplier 3.0 ==> expected: <0.55> but was: <0.85>` |
| `heavyReadsItsMultipliersFromTheConfig` | 15 invece di 22,5, 0,85 invece di 0,7, 1 invece di 5 |
| in mondo, `heavyModifiersAreThreeTimesTodays` | `frame_armor OptionalDouble[15.0] and frame_speed OptionalDouble[-0.15…] with six pieces and 5 000 RE, expected 30.0 and -0.45` |
| in mondo, `heavyDrainsThreeTimesTodays` | `4992 RE after walking and 4985 RE after a jump, expected 4 976 and 4 955` |

**4. Diciassette difetti messi apposta**, uno alla volta, con le regole nuove (`difetti.py`, `difetti.txt`): il tetto dopo la riduzione, nessun tetto, il tetto anche a oggi, tre penalità sbagliate, i numeri fissi a 3, due campi scambiati, il per 3 solo sul tick, gli usi senza il per 3, il torso rotto perso, il telaio di oggi che legge i moltiplicatori, due errori del contatore, tre della config. Ognuno fa fallire almeno un test nuovo. Alla fine `git diff` era identico a prima.

## Poi il verde

- Passo 2, lo stesso comando del rosso: 8 test, 0 falliti. Passo 4: `ExoframesConfigTest` 19 e `ConfigFileTest` 21, 0 falliti.
- **I comandi di fine task**, sull'albero del commit (`fine-task.txt`): i quattro `build` e i quattro `collectJar`, `BUILD SUCCESSFUL`. La build era già aggiornata: quella intera, sullo stesso `src`, è del passo 7 (33 s).
- JUnit, nessun fallito, errore o saltato:

```
1.20.1-forge 492
1.20.1-fabric 492
1.21.1-fabric 492
1.21.1-neoforge 492
```

- `bash tools/run_gametests.sh`:

```
OK 1.20.1-forge: 310 test obbligatori passati, nessun avviso fuori elenco
OK 1.20.1-fabric: 310 test obbligatori passati, nessun avviso fuori elenco
OK 1.21.1-fabric: 310 test obbligatori passati, nessun avviso fuori elenco
OK 1.21.1-neoforge: 310 test obbligatori passati, nessun avviso fuori elenco
```

- `OK sources`, `OK jars`, `OK data`, `OK art`, `OK arm_measure`, `OK passi`.
- `git diff --stat main -- tools/log_allowlist.txt ':(glob)**/*.mixins.json'`: vuoto.

**Il client vero** (`m4p1-neoforge.txt`): `EXO_ACCEPT_EULA=true bash tools/client/m4p1_shots.sh 1.21.1-neoforge <cartella>` → `OK 1.21.1-neoforge: scatti in <cartella>`, uscita 0, 438 s (A 222, B 84, C 112). I tre controlli sul server del passo 6 sono passati, `log-check.txt` è vuoto nelle tre cartelle. Ho guardato i venticinque scatti dei passi: sono come li descrive la testata. La cartella intera è in `<scratchpad>/m4p2/t5a/m4p1-neoforge` (4,1 MB, con `mancino/` e `percorso/`): serve ai task dopo.

Dopo la corsa, in `m4p1_shots.sh` è cambiato solo il commento con le durate.

## File cambiati

In `src/main/java/com/toxineren/exoframes/`: `core/config/ExoframesConfig.java`, `core/config/ConfigValidation.java`, `core/energy/EnergyMeter.java`, `core/frame/FrameRules.java`, `core/frame/FrameBuild.java`, `gametest/EnergyGameTests.java`. In `src/test/java/com/toxineren/exoframes/`: `configfile/ConfigFileTest.java`, `core/config/ExoframesConfigTest.java`, `core/energy/EnergyMeterTest.java`, `core/frame/FrameRulesTest.java`. Poi `tools/client/m4p1_shots.sh`, `tools/client/README.md`, `README.md` e, fuori dall'elenco del brief, `docs/compat.md` (sotto).

## Rilettura del diff

- Il ciclo della protezione è rimasto com'era; cambia solo la riga dopo, che chiama `chargedProtection`.
- I Javadoc di `canActivate`, `tick`, `perUseCost`, `rates` e `protectionPointsFor` parlavano del solo torso rotto, o di un set completo per qualunque telaio: ora dicono il moltiplicatore dei consumi e il telaio di oggi.
- Il Javadoc di `ConfigValidation` prometteva che i ritmi in millesimi stessero in un `int`: non era vero, e ora dice che si contano in `long`.
- Più del brief, in due test: un terzo caso del contatore (moltiplicatore 60 000) per il limite a `Integer.MAX_VALUE`, che gli altri due non toccano, e un uso (`SHOCKWAVE`, 1 000 RE) in `heavyReadsItsMultipliersFromTheConfig`, perché con il solo salto un per 3 dimenticato sugli usi non si vedeva.
- Nessun `if` sul pesante, nessuna riga oltre 120 caratteri fra quelle aggiunte al codice e allo script.

## Da sapere

- **`docs/compat.md:312` non è nell'elenco dei file del brief, e l'ho corretto**: diceva "la tuta cammina a 0,18 blocchi per tick e corre a 0,24" anche per il pesante. Ho aggiunto "il pesante a 0,12 e a 0,15", per il vincolo "I documenti restano veri", che nomina quel file.
- **Testi che invecchiano e che non ho toccato**, perché sono di altri: `README.md:11` ("le stesse regole di quello di oggi", del pesante); `docs/test-in-gioco/m4p1-pesante-dentro-e-fuori.md`, righe 15, 36, 119, 258, 259 e 301; `docs/memoria/trappole.md:134` (0,18 e 0,24).
- **Di quanto il pesante passi i due soffitti non è misurato**: il controllo dice solo che è oltre 29,5. Che con 3 e 8 secondi passerebbe per pochi decimi di blocco è un calcolo, e la testata lo scrive come [calcolo].
- **Le durate** nuove sono solo quelle di 1.21.1-neoforge. Le altre sono di prima, con la A più corta di 6 s, e i due testi lo dicono.
- **L'intervallo informativo di `torso`** ("nello scatto intero da 4540 a 9376 pixel", nello script e in `tools/client/README.md`) non comprende questa corsa, che ne ha 4527. Il brief non lo nomina e non l'ho cambiato; il controllo guarda solo il busto e la testa, e lì i pixel diversi sono 0.
- **In mondo il rosso si è visto alla prima asserzione** di `heavyModifiersAreThreeTimesTodays`: la cella vuota e il telaio senza torso lì sono stati visti solo verdi. Le stesse regole le hanno viste rosse i JUnit, con i difetti.
- **Il grafo è indietro rispetto al codice**: `graphify def chargedProtection` non trova nulla. Non l'ho aggiornato.
