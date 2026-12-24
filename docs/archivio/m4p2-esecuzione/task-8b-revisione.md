### Spec Compliance

- ✅ Spec compliant. A1 (`1cfced5`) e Task 8b (`5b2eec3`), 20 file: nessun requisito mancante, nessun extra, nessun fraintendimento.
  - A1: `build.gradle.kts:137-142` scrive `generator-settings` con gli stessi strati e il bioma `the_void`, solo su Forge; il commento sopra il task e' corretto. Le cinque prove sono in `task-8b-prove/a1-mondo-forge120.txt` (lette le prime tre; la 4 e la 5 dal rapporto).
  - Mixin: uno solo, client, nella sezione `client` delle due configurazioni comuni, senza direttive; bersaglio come da design §12.7. `javap-visuale.txt`: la terza scrittura del primo float (ordinal 2) e' il passo della velocita' nei quattro jar.
  - Regola: `client/SuitFov.java:44-75` e' la formula di §12.7, con le tre guardie (`:71`) e la regola "senza torso" (`:47`); un errore va nel log una volta e resta il valore del gioco.
  - Dato per corporatura: `BuildLook.java:33,50`; nessun `if` sul nome di una corporatura.
  - `speedChange`: per versione in `FrameAttributesImpl.java:160` e `:221`, con la voce nell'elenco delle differenze (`:58`); letta anche in mondo (`EnergyGameTests.java:865-867`).
  - `AimLog.java:97,108,114`: terza riga con `Locale.ROOT`, scritta quando cambia, azzerata senza giocatore.
  - `check_jars.sh:149-177`: quinta classe, bersaglio per loader e versione, nome Mojang con `(`.
  - `m4p1_shots.sh:438,628,904-907`: passo *visuale* nell'ordine del piano e controllo sull'elenco esatto.
  - Testi: `docs/compat.md`, `tools/client/README.md`, testate di `m4p1_shots.sh`, `client_shot.sh`, `shot.init.gradle` aggiornati. `PilotPoseTest.java` fuori elenco: solo l'argomento nuovo, necessario per compilare.
  - Telaio di oggi e server: nessun cambio di regole; nel codice del server entra solo una lettura usata dal client e dai test.
  - Conti: 497 + 3 (`SuitFovTest`) + 1 (`AimLogTest`) = 501; test in mondo 312.
  - Rossi visti e citati: `junit.txt` (compilazione e valori), `speedchange-in-mondo.txt`, `rosso-visuale.txt`, `check-jars-visuale.txt`.
- ⚠️ Cannot verify from diff:
  - Il mixin applicato nei jar di produzione: visto solo nel client di sviluppo, piu' i nomi controllati da `check_jars.sh`; resta alla checklist sul PC.
  - Build, JUnit, test in mondo e client vero: presi dalle prove dell'implementatore, non rieseguiti (la macchina e' occupata). La sequenza intera e' girata solo su 1.21.1-neoforge, come chiede il piano.
  - `docs/test-in-gioco/m4p1-pesante-dentro-e-fuori.md:48` dice ancora "quattordici controlli" (ora sedici) e non nomina la visuale; il rapporto segnala lo stesso per la riga 41 di `README.md`. Il piano li lascia ai task 10a e 10b: controllare che li prendano.

### Strengths

- Il conto e' una funzione pura con premessa affermata nel test (`SuitFovTest`: prima il valore di partenza e' quello del gioco, poi l'attesa) e con la guardia vista rossa (tolta per prova, `junit.txt`).
- Il controllo `visuale` confronta l'elenco intero delle righe: vede il difetto, il telaio di oggi che non stringe piu', la riga che manca; lo 0.9250 fa da premessa. Provato rosso nella sequenza intera e su copie.
- Le prove in piu' (corsa, aggancio su un punto che non c'e', uscite ripetute) sostengono le frasi scritte in `docs/compat.md`.
- Il limite del controllo (il salto in uscita c'e' 2 volte su 8) e' dichiarato nel rapporto, in testa allo script e nel README, non nascosto.

### Issues

#### Critical (Must Fix)

Nessuno.

#### Important (Should Fix)

Nessuno.

#### Minor (Nice to Have)

1. `src/main/java/com/toxineren/exoframes/client/SuitFov.java:46-50`: la scelta fra valore del gioco e conto rifatto (torso che stringe, torso che non stringe, nessun torso) non ha un test deterministico. `SuitFovTest` prova solo `withoutSuit`; la regola "senza torso" di §12.7 e' coperta solo dalla prova a mano (`uscite-senza-torso.txt`), e `visuale` non la vede nella maggior parte delle corse (2 uscite su 8). Se qualcuno la togliesse, ogni controllo automatico resterebbe verde quasi sempre. Rimedio: una funzione pura del pacchetto, per esempio `static boolean keepsGameValue(Optional<FrameBuild> build)`, con tre asserzioni dentro un test esistente (il conto dei JUnit non cambia).

### Controlli fatti fuori dal diff

- Rischio: "senza torso" scatta anche con il telaio di oggi indosso ma senza il pezzo del torso, e ne allarga la visuale. Controllato `frame/SuitSize.java:66-71` e `frame/Placeholders.java:40-107`: la corporatura viene dall'identita' del segnaposto nel petto, creato per slot e indipendente dai pezzi montati. Il rischio non c'e'.
- Rischio: allocazioni o eccezioni a ogni tick in `SuitSize.build`. Controllato negli stessi due file: due `Optional` statici, guardia sull'inventario nullo.
- Rischio: il grafo o le cartelle di lavoro nei due commit (il pacchetto lascia fuori il grafo). Controllato `git log --name-only 216ee81..5b2eec3 -- graphify-out .superpowers`: nulla.
- Testi resi falsi e non toccati: cercati "due righe", "quattro mixin", "campo visivo", "pianura" e simili in `src/`, `tools/`, `docs/compat.md`, `README.md`, `build.gradle.kts`: nulla che riguardi questo task oltre a quanto scritto sopra.

### Assessment

**Task quality:** Approved

**Reasoning:** Le due modifiche fanno quello che chiedono i due elenchi, con un aggancio piccolo, il conto separato e provato, e i rossi documentati. Resta un solo punto minore di copertura, che non blocca le corse nel client vero.
