# Task 8c, rientrare, arrivare, riapparire: rapporto

Ramo `m4p2-banco`, BASE `679e2962810c55597eb664cc075cb4edd207cb0d`. Prove citate: `task-8c-prove/`. Cartelle delle
esecuzioni: `<scratchpad>/m4p2/t8c/`.

Stato: FINITO. C'è una riga in più rispetto al brief, da guardare in revisione (§7, prima voce).

| Commit | Che cosa |
|---|---|
| `37ad3c6` | `fix: a cella vuota si rientra dal riquadro del telaio, dal portale si arriva sul pavimento, il telaio riletto ha subito il suo aspetto` |

Fra la BASE e il commit ci sono solo commit di chi coordina su `docs/memoria/` (`01dd7d3`, `bd72451`, `6816ee4`, `916e31d`).

In breve: chi esce a 0 RE in un pozzo largo uno rientra con un clic; il pesante che salta in un portale alto arriva sul
pavimento del portale nuovo, a carponi, e cammina; un telaio riletto dal disco si vede subito con i suoi pezzi, anche da
lontano. I tre difetti sono stati visti rossi nei test in mondo; il secondo e il terzo anche nel client vero.

## 1. Che cosa c'è

- **Rientrare (`frame/FrameEntry`).** La cella si guarda solo per chi ha gli occhi fuori dal riquadro in piedi del
  telaio. La condizione è una sola, `eyesInside`, privata, usata da `enter` e da `stepOut`. L'ordine dei rifiuti non
  cambia. Javadoc di `enter` e di `NO_CELL` aggiornati.
- **Arrivare (`frame/PortalArrival`, nuova; `frame/SuitTick`).** `settle` è chiamata nel ramo della dimensione nuova di
  `SuitTick.tick`. Se il riquadro a carponi urta qualcosa dove il giocatore sta, prova la prima altezza intera sopra i
  piedi e la successiva, con la stessa x e la stessa z; se non entra in nessuna delle due non lo muove.
  **Una riga in più del brief**: dopo `teleportTo` chiama `player.connection.resetPosition()`. Il perché è in §2.
- **Riapparire (`entity/ExoframeEntity`).** `readAdditionalSaveData` prende il riassunto dal record piazzato, solo su un
  `ServerLevel` e solo sul thread del server. `tick` e `alignToRecord` non cambiano. Corretti il Javadoc di `tick` e
  quello di `FramePlacement.refreshView`.
- **Due JUnit.** `SuitFov.forBuild`, pura, estratta da `onSpeedApplied`; tre asserzioni in
  `heavySlownessIsTakenOutOfTheView`; il test nuovo `HeavyReachTest.jumpingTowerIsOutOfReach`.
- **Tre test in mondo**: `deadCellLetsYouBackInFromInsideTheFrame` e `reloadedFrameShowsItsRecordBeforeAnyTick`
  (`ExoframeGameTests`), `arrivalInsideTheFloorIsLiftedOntoIt` (`HeavyFrameGameTests`). In
  `enterRefusedWithoutAChargedCell` il giocatore finto sta adesso a un blocco dal telaio.
- **`docs/compat.md`, riga 28** (chiesta anche da chi coordina durante il lavoro): il primo tick corregge solo la tuta
  indossata; l'entità di un telaio piazzato prende il riassunto dal record mentre si rilegge. Le righe 74, 108, 276 e 312
  sono ancora vere, quindi non toccate; un elenco dei rifiuti all'ingresso lì non c'è.

## 2. Le premesse, ricontrollate

Tutte vere. Una cosa non era nei rilievi, e l'ha mostrata il client vero.

- **Rientrare**: `enter` guardava la cella subito dopo il permesso, prima della posizione. Nel pozzo la mira prende il
  telaio in tutte e cinque le direzioni provate (`client-a-pozzo.txt`).
- **Arrivare**: l'altezza d'arrivo misurata è quella della formula. Con il pavimento a 38, chi parte a 0,8164 da terra
  arriva a 36,4839 e chi parte a 0,9716 arriva a 36,1956.
- **Che cosa mancava: la fine del tick della connessione.** `ServerGamePacketListenerImpl.tick` fa il tick del giocatore e
  poi lo rimette nell'ultimo posto di cui ha preso nota. Con il solo `teleportTo` quel posto è ancora dentro il pavimento,
  finché non arriva la conferma del client. Delle due corse fatte così, e lette dal server, in una la salute è scesa a 19
  all'arrivo; nell'altra la conferma è arrivata prima del tick dopo, senza danni. Il gioco, dopo il suo teletrasporto da un
  portale, chiama `resetPosition()`: `settle` fa lo stesso. Lo fissa il test in mondo, che adesso passa anche dal tick
  della connessione ed è stato visto rosso prima della riga.
- **Riapparire**: un'entità si manda ai client appena il suo chunk è accessibile, e fa tick solo entro la distanza di
  simulazione (javap su 1.20.1 e 1.21.1). Visto nel client: §4.
- **Leggere il registro mentre il server prepara il mondo**: `placed` usa il dato salvato dell'overworld, la config (letta
  in `RedstoneExoframes.init()`) e `registryAccess()`. Nulla aspetta un evento di avvio del server. Provato: §4 (c).

## 3. Rosso e verde

**Test in mondo**, `bash tools/run_gametests.sh 1.20.1-forge` (`rosso-test-in-mondo.txt`). Rosso con i soli test nuovi sul
codice di prima, uscita 1, `3 required tests failed`:

| Test | Messaggio | Perché era atteso |
|---|---|---|
| `dead_cell_lets_you_back_in…` | `STANDARD with an empty cell: the click from inside the frame left the player with the worn frame Optional.empty, expected …, and 1 no-cell messages, expected 0` | la cella vuota rifiutava anche da dentro |
| `arrival_inside_the_floor…` | `arrived with the feet 1.95 below the floor at (75.3, -57.0, 29.6), the player is at (75.3, -58.95, 29.6)` | nessuno lo spostava |
| `reloaded_frame_shows_its_record…` | `the frame read back shows SuitSummary[pieces={}, lit=true] before its first tick, its record SuitSummary[pieces={HELMET=…, TORSO=…, LEFT_LEG=…}, lit=false]` | la lettura del tag era vuota |

Verde con le tre correzioni: `OK 1.20.1-forge: 315 test obbligatori passati, nessun avviso fuori elenco`.

Rosso del test esteso, con `settle` ma senza `resetPosition()`: `after the tick of his connection the heavy who arrived
1.95 below the floor at (75.3, -57.0, 29.6) is at (75.3, -58.95, 29.6)`. Verde con la riga, stesso `OK`.

**JUnit**, `./gradlew --console=plain :1.20.1-forge:test --tests '*SuitFovTest' --tests '*HeavyReachTest'`
(`rosso-junit.txt`). Il comportamento provato c'era già, quindi il rosso viene da un difetto messo apposta alla volta:

| Difetto | Rosso |
|---|---|
| prima di `forBuild` | non compila: `cannot find symbol … method forBuild` |
| sempre il valore del gioco | `with the heavy's torso ==> expected: <1.0> but was: <0.7749999761581421>` |
| senza torso come il telaio di oggi | `without a torso ==> expected: <1.0> but was: <0.7749999761581421>` |
| tolta a tutte le corporature | `with today's torso ==> expected: <0.775> but was: <0.9999999403953552>` |
| `DISCARD_EYES` a 6,0 | `feet 1.0013 above the floor … ==> expected: <true> but was: <false>` |
| `DISCARD_EYES` a 5,9 | `feet 0.99 above the floor … ==> expected: <false> but was: <true>` |

Verde con il codice giusto: `BUILD SUCCESSFUL`.

**Controprove in mondo** (`controprove-test-in-mondo.txt`): la cella mai guardata, `settle` senza il controllo "entra già",
la lettura che lancia per un'identità sconosciuta, `settle` fino a +2. Ognuna fa fallire il test che la riguarda. Tolti i
difetti, i file sono stati confrontati con le copie giuste.

## 4. Nel client vero, 1.20.1-forge e 1.21.1-neoforge

`log-check.txt` è vuoto in tutte le corse verdi citate.

- **(a) Il pozzo** (`client-a-pozzo.txt`, `.png`). In sopravvivenza a 0 RE: V, il telaio c'è e il giocatore è rimasto a
  (10,5; −60; 10,5); un clic a mano vuota e il server scrive `Frame … entered by Exo`, con `Cell: 0 / 10000 RE (empty)`.
- **(b) Il viaggio** (`client-b-viaggio.txt`, `.png`), portale con l'interno alto 6, lo stesso Nether nelle quattro corse:

  | | piedi da terra alla partenza | piedi all'arrivo (pavimento a 38) | dopo |
  |---|---|---|---|
  | con `settle`, 1.20.1-forge | 0,82 | 38,0000, ossidiana sotto, a carponi, salute 20 | fermo dopo 6 s, poi 1,20 blocchi in 1 s di W |
  | con `settle`, 1.21.1-neoforge | 0,82 | 38,0000, ossidiana sotto, a carponi, salute 20 | fermo dopo 6 s, poi 0,96 blocchi in 1 s di W |
  | senza, 1.20.1-forge | 0,97 | 36,0000, in piedi | 0,1 blocchi in 2 s di W |
  | senza, 1.21.1-neoforge | 0,59 | 36,0000, in piedi | 0,1 blocchi in 2 s di W |

  I due teletrasporti di fila non lo bloccano e non lo rimandano indietro. Due avvertenze per chi legge i file: la salute
  scende un po' dopo il cammino per il fuoco delle anime che quel seme ha davanti al portale; le due corse rosse escono 1
  solo per l'ultimo scatto in terza persona, con la telecamera dentro un blocco.
- **(c) Il riavvio** (`client-c-riavvio.txt`). Il server dedicato riparte su un mondo con quattro telai nei chunk dello
  spawn (uno lasciato alla morte, con un'armatura incantata stivata) e uno nel Nether in un chunk tenuto carico. I telai ci
  sono tutti e **nessuna riga WARN, ERROR o FATAL nomina la mod**, nella console e in `latest.log`. Un secondo riavvio con
  una riga di prova, poi tolta, mostra che i quattro dello spawn si leggono al tick 0, prima di `Done (`.
- **In più, il motivo del punto 3** (`client-c-da-lontano-*.png`): vista 8 chunk, simulazione 3, il giocatore a 49 blocchi.
  Con la lettura di prima i due telai sono nudi finché non ci si avvicina; con il commit hanno i pezzi da subito.

Corse rifatte, per difetti delle sequenze e non della mod: la prima di (a) su 1.20.1-forge (scatto finale dentro la
pietra), la prima di (b) (due secondi di W lo portavano giù dalla piattaforma) e la seconda (era partito da fermo, quindi
non provava nulla). Poi il seme fisso, in una copia di `client_shot.sh` fuori dal repository.

## 5. Fine task (`fine-task.txt`), sui sorgenti del commit

- Le quattro `build` e i quattro `collectJar`: `BUILD SUCCESSFUL in 33s`.
- JUnit: 1.20.1-forge 502, 1.20.1-fabric 502, 1.21.1-fabric 502, 1.21.1-neoforge 502; nessun fallito, errore o saltato.
- `OK sources`, `OK jars`, `OK data`, `OK art`, `OK arm_measure`, `OK passi`, `OK measure_lib`.
- `bash tools/run_gametests.sh`, uscita 0:

  ```
  OK 1.20.1-forge: 315 test obbligatori passati, nessun avviso fuori elenco
  OK 1.20.1-fabric: 315 test obbligatori passati, nessun avviso fuori elenco
  OK 1.21.1-fabric: 315 test obbligatori passati, nessun avviso fuori elenco
  OK 1.21.1-neoforge: 315 test obbligatori passati, nessun avviso fuori elenco
  ```

## 6. File cambiati e autorevisione

Undici, tutti nell'elenco del task: `docs/compat.md`; `client/SuitFov`, `entity/ExoframeEntity`, `frame/FrameEntry`,
`frame/FramePlacement`, `frame/PortalArrival` (nuovo), `frame/SuitTick`; `gametest/ExoframeGameTests`,
`gametest/HeavyFrameGameTests`; `test/client/HeavyReachTest`, `test/client/SuitFovTest`. `tools/`, `graphify-out/` e
`client/HeavyReach` (toccato solo per i difetti di prova) non hanno differenze; `tools/log_allowlist.txt` è uguale a `main`.

- **Uno stato nuovo, controllato.** Adesso si può indossare un telaio **senza cella**: la si toglie a mano e si rientra da
  dentro. Prima non succedeva. Ho riletto ogni punto che legge la cella (regole, tick, HUD, cambio cella, codec, stazione,
  comandi): la cella mancante è gestita ovunque, e l'HUD scrive "No cell". Nel client vero non l'ho provato; nel test in
  mondo il rientro senza cella c'è.
- Corretta una riga di Javadoc di 121 caratteri, poi ripetuti tutti i comandi di fine task.
- I commenti di `CellGameTests` e `RepairGameTests` sull'entità nuda fino al primo tick restano: parlano di entità nate dal
  costruttore, ed è ancora vero.

## 7. Da sapere

1. **`resetPosition()` va oltre il testo del brief e di §12.14**, che parlano solo dello spostamento. È una riga, con il suo
   test; se va bene, a §12.14 basta una frase.
2. **Schede di prova non toccate**, perché fuori dall'elenco: `m3b-entrare-e-uscire.md:69` e `m3c-giocarci.md:147` dicono che
   senza cella carica non si entra (ora vale solo da fuori); `m3c-giocarci.md:164` e `:170`, che una tuta senza cella non si
   vede mai (ora si può).
3. `settle` vale per ogni cambio di dimensione, anche con un comando, e anche per uno spettatore che indossa la tuta, ma
   solo se lì non entra nemmeno a carponi. Il brief non li esclude, e non ci vedo un danno.
4. Il client vero è stato provato sulle due varianti chieste; sulle due Fabric ci sono i soli test in mondo.
5. Il grafo è indietro rispetto al codice: `PortalArrival`, `SuitFov.forBuild`, `FrameEntry.eyesInside` e i test nuovi.
6. In `versions/<variante>/run-shot-server/world` delle due varianti resta il mondo di prova; la prossima corsa di
   `client_shot.sh` lo rifà.
