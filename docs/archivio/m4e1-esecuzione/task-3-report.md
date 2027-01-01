# Task 3 — L'annuncio, il gestore, il clic: rapporto

**Stato: finito.** Nessun dubbio aperto; cinque cose da far sapere, sotto "Rilievi". Clone
`<scratchpad>/m4e1/cloni/annuncio`, ramo `m4e-annuncio`, BASE
`6b094374e608d69179752104cccb7dc42ad3110a`. Prove in `task-3-prove/`; corse intere e film in
`<scratchpad>/m4e1/t3/corse/` (circa 1 GB di film per variante).

| Commit | |
|---|---|
| `36992f7` | frame: chi entra sta subito al posto del telaio, dritto e fermo (codice, test, Javadoc, `compat.md`) |
| `b7bc706` | docs: l'annuncio dell'ingresso visto nel client vero (una frase di `compat.md`) |

## I film (Step 6)

Puliti sui due lati, con i due telai: **26 controlli su 26** su `1.21.1-neoforge` e su `1.20.1-fabric`. In più li ho rifatti
su `1.21.1-fabric`, 26 su 26: lì il nostro pacchetto passa due volte dalla coda del client e arriva dopo gli slot e dopo il
telaio tolto (design §23.8). Nei film non si vede.

| | codice di prima (Task 1) | dopo il Task 2 | adesso (tre varianti) |
|---|---|---|---|
| ingressi rossi | 24 su 24 | 24 su 24 | **0 su 36** |
| ingressi, `vuoti` in tutto / `altri` per film | 5 / 156-165 | 0 / 158-166 | **0 / 0** |
| uscite rosse | 15 su 24 | 0 su 24 | **0 su 36** |

- In ognuno dei 72 film la classe cambia una volta sola, da `prima` a `dopo`. `fermo` è ok sei volte su sei, i log sono puliti.
- **Guardati** i tre fotogrammi prima e i tre dopo il cambio, in tutti i 36 ingressi (`fotogrammi/*-ingressi.png`): telaio con
  il giocatore davanti, e nel fotogramma dopo la tuta al suo posto, dritta, a braccia ferme. In tutti quei `prima` si vede il
  giocatore, quindi nessuno nasconde un pesante al contrario, il caso che `m4e_shots.sh` dichiara di non distinguere.
- Centro delle luci nei 5868 fotogrammi `dopo` degli ingressi: 479,1-481,2 con il telaio di oggi, 476,4-482,4 nel pesante
  (prima 458,9 e 469-470; da fermo 478,9-479,8), entro le soglie di 10 e 5. Nel pesante se ne allontanano di oltre un pixel 52
  fotogrammi, 50 nei primi nove dal cambio: la telecamera sta ancora salendo, delle poche luci si vedono meno pixel (da 465 a
  362) e la loro media si sposta. I bordi della tuta no.

## Che cosa c'è

- **Server**, `FrameEntry.enter`, nello stesso tick: teletrasporto, `setYHeadRot`, `SuitMotion.announce`, `sendArmor`,
  `frame.discard()`.
- **Client**, `SuitMotion.accept`, com'è in §23.3, senza classi del client; il giocatore locale arriva da chi chiama, anche null.
- **Clic**: `CONSUME` per l'ingresso, accettato o rifiutato, in `clientResult` e in `enter`; gli altri come prima.
- `core/frame/EntryClock`, `SuitMotionPacket`, la cucitura `compat/EntityMotion`, `slideOf` e `Slide`: le firme del piano.
- `docs/compat.md`: canale, sezione `EntityMotion` (le interfacce comuni sono undici), `slideOf`, tabella. Javadoc di
  `FrameEntry.enter`, `clientResult`, `FrameInteractions.enter`, e la riga che mancava in `GameTestKit`.

Letto nel bytecode dei quattro jar: `lerpTo` ha il `boolean` in più solo su 1.20.1 e `LivingEntity` non lo
guarda; il bersaglio della testa è `lyHeadRot` o `lerpYHeadRot`; `teleportTo` non tocca la testa, `handleMovePlayer` né testa né
corpo; il giocatore locale è lo stesso oggetto che dà `level.getEntity(id)`.

## Rosso e poi verde

- **Rosso** (`step1-3-rosso.txt`), test scritti e classi con i corpi vuoti, `enter` e il clic com'erano, su 1.21.1-neoforge:
  - `./gradlew :1.21.1-neoforge:test --tests '*EntryClockTest' --tests '*SuitMotionPacketTest'` → `7 tests completed, 7
    failed` (`expected: <0.0> but was: <-1.0>`, `x NaN ==> expected: <false> but was: <true>`…);
  - `bash tools/run_gametests.sh 1.21.1-neoforge` → `8 required tests failed`, i sette nuovi e
    `enterSendsTheSuitBeforeTheFrameGoes`: `the server turned the head to 1.1051929, expected … 180.0`, `was sent 0 MOD …
    expected 1`, `not accepted`, `a refused entry gives SUCCESS on the client and CONSUME on the server, expected CONSUME`.
- **Verde** (`step2-4-verde.txt`), gli stessi comandi con il codice: 7 su 7; `All 366 required tests passed`.

## Le prove negative (Step 5)

19 difetti, `step5-guasti-apposta.txt`; dopo ognuno `git diff -- src` è vuoto. I quattro del brief, uno alla volta:

| Difetto | Messaggio |
|---|---|
| senza `slideTo` | `still sliding: Slide[steps=3, target=(… z=-1895637.5), …], expected Slide[steps=1, target=(… z=-1895617.5), …]` |
| senza `lerpHeadTo` | `still sliding: … headSteps=3, headYaw=-90.0], expected … headSteps=1, headYaw=90.0]` |
| senza le due righe della camminata | `after the announcement the legs run from 1.0 to 1.0` |
| l'annuncio dopo gli slot | `the watcher was sent them the other way round` |

Gli altri 15 li ho aggiunti perché ogni controllo nuovo si vedesse rosso per la sua ragione: sette sui JUnit (il conto che parte
subito, il tempo negativo, la mappa sbagliata…) e otto corse in mondo: la testa sul server, il raggio in linea d'aria e per
asse, l'annuncio prima dello spostamento, doppio o con il posto sbagliato, l'annuncio o gli slot in un rifiuto, in `debug wear` e
nella guardia, i valori non finiti accettati, chi non scende, chi scende con tutti, il locale mai o sempre spostato, i valori
del tick prima, il conto che non parte, il clic.

## Che cosa provano i test, oltre alla lettera del brief

- **Raggio**: è lo stesso giocatore, prima a 159 blocchi e 50 più su (in linea d'aria 167), poi a 161 in diagonale (114 per
  asse). Il test lega anche `RANGE` alla distanza di `ModEntities`: se una cambia, cade.
- **Rifiuto**: è l'ultimo che `enter` controlla (l'armatura di un altro), così si vede un invio messo prima di uno qualunque.
- **Gestore**: prima dell'annuncio buono tre da scartare (yaw NaN, entità sconosciuta, una barca), che non fanno nulla; poi il
  conto dall'ingresso parte dal tick dopo. Le gambe corrono anche al tick prima, se no la riga `update` non sarebbe provata.
- **Clic**: anche lo smontaggio, che ha la stessa mano vuota dell'ingresso, resta `SUCCESS`.

Una scelta dove il design tace: chi scende da un veicolo ed è il giocatore locale riprende, con il posto, anche lo yaw
dell'annuncio, perché una barca limita la visuale di chi porta. È lo stesso yaw che il gioco gli ha appena mandato.

## Comandi di fine task (`step7-fine-task.txt`)

- Build e `collectJar` delle quattro varianti: `BUILD SUCCESSFUL`. JUnit: 596 su ognuna, 0 falliti (589 + 7).
- `OK sources`, `OK jars`, `OK data`, `OK art`, `OK arm_measure`, `OK passi`, `OK measure_lib`, `OK suit_reference: 49 casi`,
  `OK film`.
- `bash tools/run_gametests.sh`: `OK 1.20.1-forge`, `OK 1.20.1-fabric`, `OK 1.21.1-fabric`, `OK 1.21.1-neoforge`, `366 test
  obbligatori passati, nessun avviso fuori elenco` (359 + 7).
- Risorse uguali a `origin/main`; `log_allowlist.txt` e i mixin non cambiano.

Dopo l'ultima corsa ho cambiato solo una frase di `docs/compat.md`, e ho rilanciato `check_sources.sh`.

## File cambiati

Nuovi: `core/frame/EntryClock.java`, `frame/SuitMotionPacket.java`, `compat/EntityMotion.java`,
`compat/impl/EntityMotionImpl.java`, `test/core/frame/EntryClockTest.java`, `test/frame/SuitMotionPacketTest.java`. Cambiati:
`frame/SuitMotion.java`, `frame/FrameEntry.java`, `frame/FrameInteractions.java` (solo `clientResult` ed `enter`),
`compat/Compat.java`, `compat/GameTests.java`, `compat/impl/GameTestsImpl.java`, `RedstoneExoframes.java`,
`gametest/SuitMotionGameTests.java`, `gametest/GameTestKit.java` (Javadoc), `docs/compat.md`.

## Autorevisione

Riletto il diff intero. Corretti prima di consegnare: il test del raggio, che usava due giocatori diversi per il sì e per il no;
la premessa del test del gestore, che non diceva che cosa non tornava; la frase di `compat.md`, che non diceva che i film
mostrano l'ingresso visto da chi entra.

## Rilievi

1. **Che cosa vede un altro giocatore non l'ha guardato nessuno** (design §23.8). Il gestore per chi non è il giocatore locale è
   provato solo in mondo, con un finto; che sullo schermo non scivoli lo dice la checklist con due giocatori.
2. **I film partono da fermi, a piedi e da davanti.** Di corsa, girando il mouse o da una barca lo provano solo i test in mondo;
   l'ingresso filmato da una barca è del Task 7.
3. **Per il Task 4**: `sinceEntry` vale 0 dall'annuncio e cresce solo dal tick dopo, com'è nel piano. Quindi `sinceEntry < 1`
   dura fra uno e due tick, non uno.
4. **Testi ora falsi, del Task 8**: `docs/test-in-gioco/m3b-entrare-e-uscire.md`, riga 93 e passo 14 (riga 126), dicono ancora
   che la tuta si vede per un istante di lato; il riferimento `1.21.1-neoforge-entrato-subito.png` la mostra storta, e gli
   scatti 06 e 07 di `m3b_shots.sh` cambiano (Task 7).
5. Il grafo è indietro: quattro classi nuove e i metodi elencati sopra.
