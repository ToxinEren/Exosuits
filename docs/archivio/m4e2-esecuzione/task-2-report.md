# Task 2 — La posa nel disegno, e il comando di prova: rapporto

**Stato: finito.** Un avviso per il Task 3 (la soglia su 1.20.1-forge) e tre cose da far sapere, sotto "Rilievi". Clone
`<scratchpad>/m4e2/cloni/posa`, ramo `m4e2-posa`, BASE
`1d6f2a7968a2605c9f461ced9db5029d4307669d`. Prove in `task-2-prove/`; copie di lavoro, scatti interi e log in
`<scratchpad>/m4e2/t2/`.

| Commit | |
|---|---|
| `fd14031` | il file dei numeri, del Task 1: portato qui in avanti veloce appena è esistito, è lo stesso commit |
| `5ed569b` | frame: la curva della tuta che si apre, e le ossa che muove |
| `e12a336` | client: la tuta si disegna aperta quanto dice chi la disegna |
| `a7ca49e` | command: /exoframe debug opening, per provare la tuta che si apre |

## Lo sguardo (Step 6)

Client vero, di giorno: quattro telai armati piazzati, due per corporatura, i due esterni in prova e i due interni fermi
accanto, poi scambiati. Sopra il gioco, sotto il disegnatore del Task 1 (`b382592`), a 0, 50 e 100:
`task-2-prove/pesante-gioco-sopra-disegno-sotto.png`, `oggi-gioco-sopra-disegno-sotto.png`. La scena intera a 100:
`quattro-telai-due-a-100.png`. La tuta indossata a 100, da dietro, davanti e di tre quarti: `indossata-100.png`.

Pixel sbagliati contro il disegnatore, su tutta la scena (`step6-sguardo.txt`, telaio per telaio in
`step6-telaio-per-telaio.txt`):

| | riposo | 50 | 100 | scambiati |
|---|---|---|---|---|
| 1.21.1-neoforge | 18 | 14 | 15 | 16 |
| 1.20.1-forge | 368 | 365 | 366 | 353 |
| controprova: gli scatti di neoforge contro il disegno a riposo | | 16928 | 20781 | 18243 |

- Su 1.20.1-forge 286-299 sono l'orizzonte (nello scatto senza telai, preso subito, il terreno lontano non c'era ancora) e 52
  una riga scura sopra i piedi del telaio di oggi, che non si muovono; il resto è 14-17, come sull'altra.
- **A riposo non cambia un pixel**: la stessa scena con il codice di BASE dà lo stesso file, al byte, sulle due varianti; e
  adesso lo danno anche 0, `off` e due secondi dopo `play`. La riga scura c'era già.
- 1.20.1-forge e il confronto con BASE non erano chiesti: tre corse da due minuti in più, per vedere presto l'altra versione
  della libreria.

## Che cosa c'è

- **`SuitOpening`** (Java puro) e **`OpeningBones`**, con le firme del piano. In più, pubblici in `SuitOpening`: l'asse dell'elmo
  (`HINGE_Y`, `HINGE_Z`) e `movesWholeArms`, perché tutti i numeri del file stiano lì e un solo JUnit li confronti.
- **Il disegno**: la posa è l'ultimo argomento di `SuitRenderer.render` e `SuitDraw.draw`, mai null. `SuitRendererImpl` la tiene
  in un campo come `arm` e scrive tutte e 39 le ossa in coda ad `applyBaseTransformations`, con `updatePosition` e
  `updateRotation`, che nelle due versioni chiamano i `set` di ogni asse. `renderArm` e l'anteprima passano `REST`.
- **Il comando**, con le quattro risposte del piano. Il messaggio va a chi sta entro 160 blocchi dalla tuta: il giro di
  `announce` è diventato `SuitMotion.sendNear`, e lo usano tutti e due.
- **Sul client** `DebugOpening` annota l'ultimo messaggio per oggetto; `play` conta con `EntryClock`. A corsa finita `pose` è di
  nuovo vuoto: per il Task 4 vuol dire riquadro stretto e conto dell'ingresso.

**I segni** li ho letti nei sorgenti delle quattro librerie e poi provati con la loro matrice vera: 19 110 punti, scarto al più
0,0000043 px; un punto dell'asse del pesante si sposta di 0,0000022 (`step2-segni-veri.txt`).

## Rosso e poi verde

| | Rosso, classi con i corpi vuoti | Verde |
|---|---|---|
| JUnit | `step1-2-rosso.txt` 7 caduti su 8 (`expected: <39> but was: <1>`, `STANDARD at tick 5 ==> expected: <Pose[helmetUpPx=2.0…`); `step3-rosso.txt` 2 su 3; `step5-junit-rosso.txt` 2 su 2 | `step1-2-verde.txt`, `step3-verde.txt`, `step5-junit-verde.txt` |
| in mondo, `bash tools/run_gametests.sh 1.21.1-neoforge` | `step5-mondo-rosso.txt`: `5 required tests failed`, i cinque nuovi (`Incorrect argument for command`, `not accepted`) | `step5-mondo-verde.txt`: `374 test obbligatori passati` |

Il rosso e i difetti dei JUnit li ho visti senza Gradle (`javac` e il lanciatore di JUnit, sulla variante attiva), per non
occupare il posto pesante; il verde che conta è quello di Gradle sulle quattro varianti, sotto.

**I difetti messi apposta**, in una copia e mai nel clone: 26 sui JUnit (`step1-3-5-guasti-junit.txt`) e 18 in mondo
(`step5-guasti-mondo.txt`). Ogni prova nuova è caduta almeno una volta per la sua ragione:

| Difetto | Cade |
|---|---|
| **le ossa scritte solo se la posa non è `REST`** (quello del brief) | `aStillSuitAfterAnOpenOneIsAtRest`: `STANDARD pieceHelmet_s0_p1 of a still suit after an open one ==> expected: <[0.0, 0.0, …]> but was: <[0.0, 2.0, …]>` |
| la rotazione sommata a quella che c'è | `bothPassesWriteTheSameNumbers` |
| il braccio del corpo perde la sua posa | `theOpeningAddsToTheArmPose` |
| `pieceRightArm_s0_p1` o la decalcomania fuori dall'elenco | `thirtyNineBonesInBothModels` |
| la x non invertita; il sinistro girato dall'altra parte; i bracci del telaio di oggi che si muovono; uno zero negativo | `standardMovesOnlyThePlates` |
| l'elmo attorno al collo; in avanti | `heavyHelmetTurnsAroundItsHinge` |
| le braccia della versione B; l'asse mezzo pixel più su | `numbersMatchTheDesignFile` |
| parte aperta; si chiude di colpo | `noJumpBetweenQuarterTicks` |
| NaN non a riposo; la percentuale su 12 tick; si richiude un tick prima | `restOutsideTheStroke`; `stillPoseFollowsThePercentage`; `everythingIsFullyOpenAtTheFifthTick` |
| i campi scambiati; 103 valido | `roundTrip`; `outOfRangeIsNotValid` |
| permesso 1 | `debugOpeningNeedsPermission` |
| prima il telaio e poi la propria tuta; la risposta di `off` a `play`; `off` che manda `play` | `debugOpeningActsOnTheOwnSuitFirst` |
| gli otto blocchi per asse; il più lontano; nessun errore; il posto di chi dà il comando | `debugOpeningActsOnTheNearestFrame` |
| il raggio in linea d'aria, da chi dà il comando, o nessuno | `debugOpeningReachesOnlyTheRange` |
| il conto parte subito; `off` non toglie; la prova è una per tutti; un oggetto qualunque; un'entità che non c'è fa lanciare… | `debugOpeningHoldsPlaysAndStops` |

I due test che cercano il telaio più vicino stanno a 24 e 48 blocchi da terra, sopra la struttura: i telai dei test accanto sono
a terra, oltre gli otto blocchi.

## Comandi di fine task (`step7-fine-task.txt`)

- Build e `collectJar` delle quattro varianti: `BUILD SUCCESSFUL`. JUnit: **613** su ognuna, 0 falliti (600 + 13).
- `bash tools/run_gametests.sh`: `OK 1.20.1-forge`, `OK 1.20.1-fabric`, `OK 1.21.1-fabric`, `OK 1.21.1-neoforge`, **374** `test
  obbligatori passati, nessun avviso fuori elenco` (369 + 5).
- `OK sources`, `OK jars`, `OK data`, `OK art`, `OK arm_measure`, `OK passi`, `OK measure_lib`, `OK suit_reference: 49 casi`,
  `OK film`.
- Sotto le risorse cambia solo `en_us.json`, quattro righe; `log_allowlist.txt` e i mixin non cambiano.

Girati una volta sull'albero finito, subito prima dei commit 2 e 3: da allora nessun file tracciato è cambiato.

## File cambiati

Quelli dell'elenco, più tre:

- `build.gradle.kts`: `SuitOpeningTest` legge un file fuori da `src`, e il commento lì vuole che ogni file così sia elencato; senza,
  un commit che cambia solo `suit_opening.json` riuserebbe il risultato di prima;
- `frame/SuitMotion.java`: il giro in comune, come dice l'incarico;
- `gametest/GameTestKit.java`: una riga di Javadoc, l'elenco delle classi di test.

`docs/compat.md`: il canale, "Non ha animazioni", il contratto del renderer, una sezione per `OpeningBones`, i tre chiamanti.

## Autorevisione

Riletto il diff intero. Corretti prima di consegnare: il messaggio partiva nel livello del comando e non in quello della tuta (con
`execute in` sarebbero due); `theOpeningAddsToTheArmPose` passava anche senza apertura, ora ha la sua premessa; il telaio a nove
blocchi sporgeva dalla struttura, in un chunk che il test non aspetta.

## Rilievi

1. **Per il Task 3, la soglia su 1.20.1-forge.** "Il doppio del massimo misurato su 1.21.1-neoforge" lì cadrebbe con il codice
   giusto, e anche con quello di BASE. In questa scena, rivolti a nord come nella fila di `m4p3_shots.sh`, il telaio più
   sbagliato di neoforge ha 7 pixel; quello di oggi, su forge, 28-29 già a riposo: 26 sono la riga scura delle gambe, due facce
   sullo stesso piano che le due versioni della libreria disegnano in ordine diverso. Resta sotto 70. O la soglia si misura per
   variante, o si toglie ciò che è sbagliato già a riposo.
2. **Per chi scatta su 1.20.1**: la scena vuota va presa quando l'orizzonte è arrivato, altrimenti sono trecento pixel.
3. **Per il Task 8**: `README.md` elenca i comandi degli operatori, senza `debug opening`; in `SuitModelItem.java` il commento
   "la posa viene dal modello umanoide di base" (proposta §9) non dice più tutto. Non erano nell'elenco, non li ho toccati.
4. Il grafo è indietro: `SuitOpening`, `OpeningBones`, `DebugOpening`, `DebugOpeningPacket`, `DebugOpeningGameTests`, `sendNear`,
   e le firme di `render` e `draw`.
