### Spec Compliance

- ✅ Conforme. I 24 file dell'elenco del Task 1a hanno ciascuno il suo hunk, e il diff non ne tocca altri (nessuno in `graphify-out/`). I percorsi Java sono relativi al package della mod, come nel brief.
  - `FrameBuild` ha i numeri della tabella (`core/frame/FrameBuild.java:18`, `:23`), `placedCullingMargin` = `cullingMargin + 0.5` (`:78`) e `byId` (`:123`). È Java puro.
  - `FrameState(cfg, build)` lancia NPE per null (`core/frame/FrameState.java:59-61`); `build()` sta a `:66`; `FrameState(cfg)` vale STANDARD (`:51`).
  - `update` ha la forma a tre argomenti, e quella di oggi diventa `default` (`compat/FrameStateAccess.java:73`, `:84`). L'implementazione rifiuta null prima del controllo di sola lettura e crea il record con la corporatura (`compat/impl/FrameStateAccessImpl.java:77`, `:86`).
  - La corporatura si sceglie solo dal record:
    - il torso, con `Placeholders.placeholder` (`frame/Placeholders.java:72`), usato dalla guardia (`frame/SlotGuard.java:104`, `:113`, `:126`) e dalla vestizione (`frame/FrameEntry.java:153`, `:260`);
    - il tipo dell'entità, in `spawnView` (`frame/FramePlacement.java:110`).
  - Si rilegge solo dal torso (`frame/SuitSize.java:66` → `Placeholders.java:99`) e dal tipo (`entity/ExoframeEntity.java:70` → `content/ModEntities.java:61`), mai dalla config.
  - `HEAVY_EXOFRAME` è come lo chiede il brief (`content/ModEntities.java:37`), `EXOFRAME` è invariato e il renderer è registrato (`client/RedstoneExoframesClient.java:26`).
  - Il cambio di corporatura passa da `remove` (`frame/DebugWear.java:58-61`, `:66`). `heavy bare|scrap` e `scrapBranch(build)` stanno in `command/ExoframeCommand.java:161-165`, `:187` e `:220`.
  - Ci sono i testi, il modello e solo le due righe nuove di `tools/log_allowlist.txt:60` e `:62`, sotto il commento di oggi, che non cambia.
  - Il telaio di oggi non cambia:
    - le espressioni `float` di `SuitSize` sono quelle di prima (`:84`, `:97`, `:134`, `:149`);
    - le costanti restano;
    - i chiamanti di oggi non cambiano.
  - I conti visibili nel diff sono coerenti con 448 e 286: +5 `@Test` (`FrameBuildTest` e `test/core/frame/FrameStateTest.java:68`) e +5 `add(tests,` in `HeavyFrameGameTests`.
- ✅ Le due deviazioni dichiarate reggono.
  - Il passo in più a `gametest/HeavyFrameGameTests.java:108-113` serve. Se `SuitSize.java:117` confrontasse solo la presenza, il tick a `:111` non ricalcolerebbe e l'assert a `:112` fallirebbe. Con i soli passi del brief, invece, la guardia ricalcola da sé e l'errore passerebbe inosservato.
  - Le frasi in più di `docs/compat.md` correggono solo frasi che questo task rende false o incomplete.
- ⚠️ L'invariante "un pesante non diventa mai un telaio di oggi" a questo commit non vale ancora. Il brief assegna questi percorsi ad altri task, e il nuovo `debug wear heavy` li rende raggiungibili:
  - (a) riapertura del mondo: `compat/impl/FrameStateCodec.java:111-112` rilegge ogni record come `new FrameState(cfg)` (Task 2);
  - (b) raccolta: `content/ExoframeItem.java:82-85` dà l'oggetto `exoframe`, che `useOn` (`:137`) ripiazza come telaio di oggi (Task 4);
  - (c) dedotto da (a), non verificato: dopo una riapertura, il tipo dell'entità salvata nel chunk e la corporatura del record possono non coincidere; il controllo del tipo al primo tick arriva nel Task 3.
  - Il design (§6, "Dove passa la linea") pone il vincolo fra un pezzo e l'altro; il brief dice "in nessun task", che è più stretto.
  - Chi coordina deve verificare che i Task 2, 3 e 4 chiudano questi percorsi prima della fine della 4p-1. L'implementatore li dichiara: non è un difetto di questo codice.
- ⚠️ Non ho rieseguito nulla di ciò che il rapporto afferma: la base 443/281, i risultati sulle quattro varianti (448 JUnit, 286 test in mondo), gli `OK` dei controlli e la prova negativa dell'elenco.
- ⚠️ Review Focus 1 "sui due lati": il lato server è provato, ma nessun test di questo task gira su un client. Il client usa lo stesso `SuitSize.tick` comune; chi coordina verifichi se il Task 1d prova lo scambio dei torsi nel client vero.
- Controlli fuori dal diff (rischio → controllo):
  - Codice che riconosce la tuta da `EXOFRAME_TORSO` invece che da `wearsSuit` o `isPlaceholder` → grep in `src/`: nel codice di produzione c'è solo `Placeholders`, più il Javadoc di `SuitLayer` (vedi Minor).
  - Codice che cerca i telai piazzati per tipo `ModEntities.EXOFRAME` → grep in `src/main`: solo la registrazione del renderer; gli altri usi sono nei test in mondo.
  - Rimozioni che scorrono `BY_SLOT` e lascerebbero il torso del pesante → `frame/Placeholders.java:157-198` passa da `isPlaceholder`; `BY_SLOT` compare solo a `:63` e `:75`.
  - Torso del pesante nella scheda creativa → `content/ModCreativeTabs.java:30-36` è un elenco esplicito che non lo contiene.
  - Copia dello stato che perde la corporatura → non esiste un metodo di copia. I `new FrameState(` di produzione sono in `command/ExoframeCommand.java:446` (Task 3), `FrameStateCodec.java:112` (Task 2), `ExoframeItem.java:137` (Task 4) e nel nuovo `FrameStateAccessImpl.java:86`.
  - `FrameEntry.dress` a due argomenti, che vestirebbe un pesante con il torso di oggi → lo chiamano solo `gametest/ExoframeGameTests.java:2033` e `:2075`.
  - Id del torso o del tipo dell'entità elencati in tag, generatori o controlli → grep nei `.json` di `src/`, comprese `resources-mc1.20.1` e `resources-mc1.21.1`, e in `tools/`:
    - gli unici tag sono quelli dei blocchi per il piccone;
    - `redstone_exoframes:exoframe` compare solo nella ricetta e nell'avanzamento dell'oggetto;
    - i riferimenti in `tools/` riguardano solo il telaio di oggi.
  - Righe aggiunte:
    - nessun rimando a piano, task o ruling;
    - nessun nome di modelli o di fornitori;
    - nei `.java`, nessun carattere non ASCII oltre "§" e nessuna riga oltre 120 caratteri.
  - Righe di attribuzione dell'ambiente nel messaggio di commit → sono come nei commit di chi coordina (`git log` in sola lettura).
  - Metodo: ho letto il diff in più passate. Le righe citate vengono da grep sui file a HEAD `cafec5d`, con l'albero pulito.

### Strengths

- I numeri del telaio di oggi sono identici bit per bit. `SuitSize` tiene le stesse espressioni `float`, e i letterali di `FrameBuild.STANDARD` sono legati alle costanti di `SuitSize` da confronti esatti (`test/core/frame/FrameBuildTest.java:25`). Così `core/` resta Java puro.
- `SuitSize.tick` confronta `Optional<FrameBuild>` (`SuitSize.java:117`) e coglie anche lo scambio fra le due corporature. Il passo in più del test rende il controllo falsificabile, come mostra la mutazione nel rapporto.
- `DebugWear` riusa `remove` invece di duplicarne la logica. Il test verifica:
  - un solo elmo e nessuna armatura orfana (`HeavyFrameGameTests.java:238`);
  - un record nuovo al cambio di corporatura, e lo stesso record a corporatura uguale;
  - i quattro segnaposto tolti (`:271`).
- I test in mondo seguono le regole del progetto: sopravvivenza, `try/finally`, tick chiamati a mano, nessun conteggio globale. Torsi e tipo si nominano per id (`HeavyFrameGameTests.java:306`, `GameTestKit.java:694`).
- `Placeholders.torsoBuild` non alloca nulla nel percorso caldo (`Placeholders.java:51`, `:99`).

### Issues

#### Critical (Must Fix)

Nessuno.

#### Important (Should Fix)

Nessuno.

#### Minor (Nice to Have)

- `client/SuitLayer.java:20-21`: il Javadoc dice ancora che chi indossa la tuta ha `ModItems#EXOFRAME_TORSO` nel petto, ma ora `SuitSize.wearsSuit` vale per tutti e due i torsi. Il file non è nell'elenco del 1a: va corretto nel Task 1b, che tocca `SuitLayer`. In `docs/compat.md` la frase è già corretta.
- `docs/compat.md:292`: "3,47 dai piedi con la tuta" ora vale solo per il telaio di oggi (per il pesante è 5,45).
- `docs/compat.md:287`: per il pesante cita "a nuoto e carponi" ma non le elitre e il giro del tridente, che hanno la stessa misura (0,8 × 1,65).

### Assessment

**Task quality:** Approved

**Reasoning:** Il codice fa ciò che chiede il Task 1a senza cambiare i numeri né i chiamanti del telaio di oggi, e i test nuovi possono fallire dove serve: gli id dei torsi, il tipo dell'entità, il confronto della corporatura nel tick. Restano tre Minor di documentazione e l'invariante fra i task, da chiudere nei Task 2, 3 e 4.
