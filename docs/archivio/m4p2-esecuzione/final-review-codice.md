# 4p-2, revisione finale: area del codice e della build

**In breve.** Nessun rilievo Critical né Important. C'è un Minor da correggere prima dell'unione: una riga di `build.gradle.kts` sul mondo dei test di 1.20.1-forge, che chiude insieme i rimandati 5 e 6. Il rimedio scritto nei ruling per il 6 (`spawn-monsters=false`) non avrebbe effetto; quello che propongo l'ho ricavato dal codice e dai dati del gioco, non l'ho provato.

**Che cosa ho letto.** L'intervallo `383a0e4..9334e0c`, solo `src/` e i file di Gradle. Il pacchetto è stato letto per intero, in più passate perché lungo. Con lui: il design del pesante (§2.6, §3.12, §6.2, §7, §8, §11, §12), il piano, i rapporti e le revisioni dei Task 1-6b, i ruling. Il ramo ora è a `d123ae4`, che cambia solo `tools/`: l'area rivista è la stessa.

**Che cosa non ho fatto.** Nessuna build, nessun test, nessun client. I conti vengono da `task-6b-report.md`: 497 JUnit e 312 test in mondo su ognuna delle quattro varianti, nessun avviso fuori elenco.

**Fuori dal pacchetto** ho guardato, in sola lettura e per un rischio preciso:

- `StationFinder`, `FrameSight`, `SlotGuard`, `SuitTick`, `ConfigFile`: classi non cambiate da cui passa un telaio alto cinque blocchi, la sua energia o la sua config;
- `tools/run_gametests.sh`, `tools/check_jars.sh`, `tools/log_allowlist.txt`: che cosa garantiscono le prove citate nei rapporti;
- l'elenco dei file nei quattro jar già costruiti: residui di prova o di sviluppo;
- il codice e i dati del gioco per 1.20.1-forge: i rimandati 5 e 6.

### Strengths

- In ciò che il pezzo aggiunge, la differenza fra i due telai sta nei dati (`FrameBuild`, `BuildLook`) o in uno `switch` esaustivo (`FrameRules.java:245-275`, `StationViewCodec.java:153-158`, `ExoframeItem.ownTooltipKeys`). L'unica eccezione è la lettura del codec, il rimandato 1.
- `SuitView` non ha un costruttore che prenda la corporatura senza le luci: una copia che le dimentica non compila. È la trappola descritta in §12.8, chiusa dal compilatore e provata da `lightsSurviveEveryCopy`.
- La vista della stazione usa un bit che era libero. Un test tiene fermi i byte di un telaio di oggi, e la vista più grande resta a 636 byte.
- `EnergyMeter` conta in `long` dove con la config al massimo un `int` traboccava, con un test su quei valori. Il resto in millesimi di RE si conserva come prima.
- `FramePlacement.framesTouching` è una ricerca sola per il piazzare, l'uscita e il passo fuori. La profondità in più è calcolata da `FrameBuild`, quindi un telaio più alto la aggiorna da sé.
- `unlit` si scrive solo a luci spente: un telaio carico resta salvato com'era. Il riassunto è messo nell'entità prima che entri nel livello, quindi un telaio appena posato non lampeggia.
- I test affermano le loro premesse e puliscono per identità. Le ricette "quasi giuste" cambiano solo i posti che nominano. Ogni test nuovo è stato visto rosso, con il codice di prima o con un difetto apposta, tranne `heavyIsFittedAndRepairedAtTheStation`, dichiarato come guardia (Decisione 21 del piano).
- Nessun mixin, pacchetto, voce di registro, condizione di versione o riga dell'elenco dei log in più.

### Issues

#### Critical (Must Fix)

Nessuno.

#### Important (Should Fix)

Nessuno.

#### Minor (Nice to Have)

**1. Il mondo dei test di 1.20.1-forge lascia ancora nascere le creature** — `build.gradle.kts:134`, con il commento alle righe 118-126.

- **Che cosa non va.** Con le tre chiavi di oggi il mondo è piatto, ma ha il bioma della pianura e `doMobSpawning=true`; sulle altre tre varianti è `false`. Il log ha anche una riga ERROR del gioco, "No key layers in MapLike[{}]", che nasce dal `generator-settings` vuoto.
- **Perché conta.** Nella pianura nascono animali e, sotto y 40, slime con qualunque luce, in circa un chunk su dieci dell'area dei test [calcolo, seme 0]. Un test con un giocatore finto può quindi diventare rosso a caso solo su quella variante, cioè il tipo di guasto che il Task 6b ha appena tolto. È dedotto: nelle corse fatte non si è visto. Non riguarda i giocatori né i jar.
- **Perché non `spawn-monsters=false`.** Quella chiave la legge solo `DedicatedServer`. Il server dei test è `GameTestServer`, che usa la regola di `MinecraftServer`: mostri accesi a ogni difficoltà sopra pacifica, animali sempre [bytecode]. `difficulty=peaceful` fermerebbe gli slime ma non gli animali, e cambierebbe danni e fame.
- **Come si corregge.** Una quarta chiave nello stesso `writeText`:

  ```kotlin
  val flat = """{"layers":[{"block":"minecraft:bedrock","height":1},{"block":"minecraft:dirt","height":2},""" +
          """{"block":"minecraft:grass_block","height":1}],"biome":"minecraft:the_void"}"""
  serverProperties.writeText("level-type=minecraft\\:flat\nlevel-seed=0\ngenerate-structures=false\n" +
          "generator-settings=$flat\n")
  ```

  Gli strati sono quelli di oggi. Il bioma del vuoto non fa nascere nulla e non ha pioggia; la sua piattaforma non compare, perché `features` manca e vale falso. Servono tutte e due le chiavi interne: senza `layers` resta la riga ERROR di oggi, senza `biome` il gioco ne scrive un'altra ("Unknown biome, defaulting to plains"). Nessun test in mondo nomina il bioma o il tempo. Nel commento sopra, "dalle tre che servono" diventa quattro, e va detto perché c'è quel bioma.
- **La corsa che lo prova.** `bash tools/run_gametests.sh 1.20.1-forge`, due volte: 312 test passati, nessuna riga "No key layers" né "Unknown biome", e in `level.dat` gli stessi strati con il bioma del vuoto. I jar e le corse nel client non cambiano.

### Deferred minors of the task reviews (your area)

I numeri sono quelli di `final-review-rulings.md`.

- **1. Il codec legge la corporatura con un ternario, e il test non gira su `FrameBuild.values()`** (`StationViewCodec.java:145`, `StationViewCodecTest.java:157`): **can stay**. Conta solo con una terza corporatura, e allora lo `switch` esaustivo della scrittura ferma la build proprio in quella classe. L'elenco di §11 dei ternari da rifare in quel caso non lo nomina ancora: basta aggiungerlo in §13 (Task 10b).
- **2. Il secondo caso di `placingSeesAHeavyAcrossASection` non afferma la sua premessa** (`HeavyFrameGameTests.java:969-972` alla testa): **can stay**. Segue per aritmetica dalla premessa del primo caso (`placeHeavy`, stesso file): se il gioco cercasse più in basso, quella fallirebbe per prima.
- **3. `HeavyFrameGameTests.java` è lungo** (ora 1564 righe): **can stay**. Tratta un argomento solo, la scena sopra la struttura è già una classe a parte, e `ExoframeGameTests` ne ha 3438. Dividerlo ora non cambia nulla per chi gioca.
- **4. I confini 1,1/2,2/2,1/4,2 sono in prosa in tre Javadoc** (`ClickZones.java:11`, `FrameInteractions.java:47-50`, `FrameBuild.java:22-29`): **can stay**. I valori li tengono fermi `ClickZonesTest` e `FrameBuildTest`; oggi i tre testi sono giusti.
- **5. La riga ERROR "No key layers in MapLike[{}]"** (`build.gradle.kts:134`): **fix before merge**. La toglie la stessa riga del 6.
- **6. La nascita delle creature nel mondo dei test di 1.20.1-forge** (`build.gradle.kts:134`): **fix before merge**, ma non con `spawn-monsters=false`, che lì non ha effetto: vedi il Minor 1.
- **12. I due Javadoc sulle luci, `SuitRenderer` e `DebugWear`** (nell'elenco sta fra gli strumenti, ma sono file di `src/`): **obsolete**. Nel pacchetto sono già aggiornati e veri.

I numeri 7-11 sono dell'altra area.

### Verifiche fatte

| Nota dell'incarico | Esito |
| --- | --- |
| Il per tre | A posto. Da carico 30 punti e −0,45; a cella vuota 15 e −0,835; 24 RE per un secondo di cammino, 45 per un salto. I rami `STANDARD` danno il valore di prima, numero per numero. Il tetto a 30 viene prima del dimezzamento, e il rallentamento tocca solo la penalità di base. |
| Config vecchia o rotta | A posto. Senza `heavy` il file si carica in silenzio e non si riscrive; `heavy: null` è un problema solo. NaN, 0 e valori sopra 10 tornano al predefinito con un problema ciascuno, come gli altri campi. |
| Ricette | A posto nei due alberi: cartelle, chiave del risultato, avanzamento sul lingotto di rame, categorie. Incudine scheggiata o danneggiata, rame ossidato o cerato e lingotti al posto dei blocchi non fabbricano nulla. |
| Piazzare | A posto. Il confine di sezione ha tre test. Lastre e botole entrano nel controllo con la loro forma vera; al fondo del mondo la ricerca allargata trova solo sezioni vuote. La stazione cerca nel registro, non fra le entità, quindi l'altezza non la tocca. |
| Fasce del clic | A posto. Accovacciati si arriva a 4,27 dai piedi del pesante da terra, a 3,27 se sta sul piano della stazione: in tutti e due i casi l'elmo si toglie dalla fascia di mezzo. Un clic toglie un pezzo solo, poi la cella; il telaio si raccoglie solo vuoto. |
| Luci | A posto. Seguono mani, stazione, scambio, consumo, entrata, uscita, morte e comando di debug. La regola è scritta in due posti (`SuitSummary.of` e `StationLayout.suitView`), come chiede §12.8, e due test la fissano sugli stessi casi: senza cella, 0 RE, 1 RE. Senza `unlit` si legge acceso, e il primo tick corregge. Un jar di prima ignora la chiave. |
| Rete e salvataggi | A posto. Cambiano solo il bit 6 della vista e la chiave `unlit`; un client di prima ignora il bit e disegna il telaio di oggi. |
| Build e jar | Il mondo dei test è il Minor 1. Nei jar non entra nulla di `run-gametest`. Ci sono ancora le classi dei test in mondo (25 in `gametest/`, dagli stessi 17 file di `main`) e le due strutture vuote: vedi "Declined to judge". |
| Mixin e caricatori | Nessun cambio nelle configurazioni dei mixin, in `platform/`, nei metadati dei caricatori e nell'elenco dei log. |
| Righe di log e testi | L'unica riga nuova è `Move`, INFO, solo con la proprietà di sviluppo. I due testi nuovi del suggerimento sono in inglese e uguali a §12.10. |

L'unico scostamento dal piano che ho trovato nell'area è il mondo dei test di 1.20.1-forge, deciso da chi coordina e scritto nei ruling.

### Declined to judge

- **Un telaio riletto dal disco è nudo e acceso per un tick**: Decisione 18 del piano.
- **Quale dei due prende `FrameSight` quando due telai si sovrappongono**: può succedere solo dopo una morte, e §12.12 decide che `FrameSight` non cambia.
- **Se le tre righe di schermo libere sopra l'elmo bastano anche con l'arte vera**: l'anteprima si rimisura nella 4p-3 (ruling 4p2-9).
- **L'ordine nella scheda creativa**: lo guarda solo la checklist (Decisione 17).
- **Classi dei test, strutture vuote e comando di debug nei jar**: su `main` è già così, e in produzione sono inerti (il comando è solo per gli operatori). La scelta è già aperta in `docs/superpowers/specs/2026-11-13-m3-telaio-design.md:335`, "Prima dell'alpha pubblica".
- **Un moltiplicatore dei consumi sotto circa 0,005 azzera il consumo da fermo**: il limite "sopra 0" di §12.4 lo ammette.
- **Un jar di prima che legge una config con `heavy` la ignora**: nessuna sezione del design ne parla, e non fa danni.
- **Le luci spente nel client su 1.20.1-fabric e 1.21.1-fabric, viste di fronte, negli occhi del pesante, nell'inventario, sulla stazione e nel braccio in prima persona**: spettano ai Task 8 e 9 e alla checklist.
- **Il campo visivo a 54 gradi e la barra dell'armatura piena anche con il busto rotto**: scelte accettate in §12.7 e §12.1.
- **La passata delle luci con le mod grafiche**: è un limite già scritto nel design della stazione, §16, e lo guarda la checklist della grafica, passo 15.
- **I ternari su una terza corporatura in `ModEntities`, `Placeholders` e `HeavyReach`, e il lampo al cambio del busto**: §11 e §12.12 li lasciano fuori.

### Assessment

**Ready to merge:** With fixes

**Reasoning:** Il codice fa ciò che §12 chiede, e nulla di ciò che ho trovato arriva a un giocatore. La sola correzione è una riga del mondo dei test di 1.20.1-forge: non cambia i jar, quindi può entrare prima del Task 9 senza toccarne le corse.
