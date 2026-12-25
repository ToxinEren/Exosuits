# Task 10, prima metà (Step 1 e 2): il pilota accovacciato scende con la tuta. Rapporto

Checkout `<scratchpad>/m4p3/accovacciato`, ramo `m4p3-accovacciato`, BASE `2cc418d6412ddb1d8f1b1ce601db6dd0b3541785`.
Prove citate qui: `task-10-prove/`, accanto a questo file. File temporanei: `<scratchpad>/m4p3/t10/`.

**Stato: finita la prima metà.** Un commit, firmato, non spinto:

| Commit | Che cosa |
|---|---|
| `62530f9` | accovacciandosi nel pesante il pilota scende con la tuta |

Gli Step 3, 4 e 5 (il controllo `accovacciato`, gli scatti, i testi di `tools/client`) sono della seconda metà: `tools/client` non è toccato e nessun client vero è partito.

## Che cosa c'è

- **`client/BuildLook`**: `crouchDownPx` e `crouchBackPx` in coda al record, 0 e 0 in `STANDARD`, 4,931 e 5,753 in `HEAVY`.
- **`client/PilotPose`**: `crouchShiftPx`, `applyCrouch`, `undoCrouch` e `handShiftPx` con `crouching`, con le firme della tabella comune. Con uno spostamento zero `applyCrouch` e `undoCrouch` non chiamano nulla sul `PoseStack`. `onScale` solleva e poi applica lo spostamento; `onBeforeHand` passa `player.isCrouching()` a `beforeHandTransform`, che ha il parametro in più.
- **`client/SuitLayer`**: `render` fa `pushPose`, `undoCrouch`, `SuitDraw.draw` com'era, `popPose`. Senza `try/finally`: `SuitDraw.draw` non lancia, e `ExoframeEntityRenderer.render` fa già così.
- **Via i tre metodi senza chiamanti** di `PilotPose`: `raise(PoseStack)`, `beforeHandTransform(PoseStack, ModelPart)`, `afterHandTransform(PoseStack, boolean)`. `handShiftPx(x, y, z)` resta: lo usano `PilotPoseTest` e `SuitScaleTest`.
- **`docs/compat.md`**: le cinque righe del brief (259, 263, 269, 295, 296).

## JUnit, rosso e verde

Tre prove nuove in `PilotPoseTest`, con i nomi del brief; due righe in più in ciascuna delle due prove di `BuildLookTest`. `heavyHandShiftUsesTheHeavyScaleAndRaise` ora prova il telaio di oggi, uguale al bit, in piedi e accovacciato.

| Che cosa | Comando | Uscita |
|---|---|---|
| Rosso 1: non compila | `./gradlew --console=plain :1.21.1-neoforge:compileTestJava` | 21 errori: i metodi e i due numeri che non ci sono ancora, `rosso-1-non-compila.txt` |
| Rosso 2: i due numeri di `HEAVY` a zero | `./gradlew --console=plain :1.21.1-neoforge:test` con `--tests` su `PilotPoseTest`, `BuildLookTest`, `SuitScaleTest` | 22 test, 3 falliti, `rosso-2-numeri-a-zero.txt` |
| Verde: i numeri giusti | lo stesso | `BUILD SUCCESSFUL`, in testa a `rossi-un-difetto-alla-volta.txt` |
| Verde sulle quattro varianti | build | 508 per variante (505 + 3), nessun fallito, in errore o saltato |

```
rosso 2  PilotPoseTest > crouchedPilotKeepsItsPlaceInTheSuit()
           body vertex (-4.0, 0.0, -2.0) of the crouched pilot, pixels away from its standing place
           ==> expected: <0.0> but was: <7.5862409573001335>
         PilotPoseTest > crouchShiftIsUndoneForTheSuit()
           heavy, crouching: the pilot goes down and back
           ==> array contents differ at index [13], expected: <1.2110742> but was: <1.5>
         BuildLookTest > heavyHasTheDrawingNumbersOfTheDesign()
           crouched pilot, further down ==> expected: <4.931> but was: <0.0>
```

Sono i rossi attesi dal brief (circa 7,58 pixel); con i numeri a zero `crouchedHandShiftKeepsTheGrip` passa, come dice il brief, e il suo rosso è qui sotto.

**Un difetto alla volta**, con i numeri giusti (`rossi-un-difetto-alla-volta.txt`). I primi due li chiede il brief, gli altri sono in più:

| Difetto | Prove che cadono | Primo numero |
|---|---|---|
| `handShiftPx` ignora `crouching` | `crouchedHandShiftKeepsTheGrip` | y −1,6 atteso, 3,331 |
| `undoCrouch` somma invece di togliere | `crouchShiftIsUndoneForTheSuit` | 1,5 atteso, 0,922 |
| `beforeHandTransform` ignora `crouching` | `crouchedHandShiftKeepsTheGrip` | 1,594 atteso, 1,305 |
| `crouchBackPx` con il segno cambiato | `crouchedPilotKeepsItsPlaceInTheSuit`, `crouchShiftIsUndoneForTheSuit`, `BuildLookTest` | a 11,52 pixel |
| solo giù, senza arretrare | le stesse tre | a 5,77 pixel |
| una traslazione di zero invece di nessuna chiamata | `crouchShiftIsUndoneForTheSuit` | −0,0 atteso, 0,0 |
| lo spostamento anche in piedi | le tre nuove e `heavyHandShiftUsesTheHeavyScaleAndRaise` | a 7,59 pixel |
| i numeri del pesante anche in `STANDARD` | `crouchShiftIsUndoneForTheSuit`, `heavyHandShiftUsesTheHeavyScaleAndRaise`, `BuildLookTest` | 0 atteso, 4,931 |

Dopo ogni difetto i file buoni sono tornati al loro posto, e alla fine li ho confrontati con `cmp`: uguali.

## Controllato a parte

- **La stessa domanda nei tre posti.** `onScale`, `SuitLayer.render` e `onBeforeHand` chiamano `isCrouching()` sullo stesso giocatore, nei quattro jar costruiti; il gioco sceglie la posa del modello con la stessa chiamata, in `PlayerRenderer.setModelProperties` (`accovacciato-nei-jar.txt`). Per il giocatore locale la risposta è il suo campo, per quelli che vede è la posa sincronizzata: in tutti e due i casi è quella del modello.
- **I tre metodi tolti.** `graphify callers` risponde "ambiguous" sui nomi con più firme: ho guardato gli archi delle chiamate in `graph.json`, nessuno verso quei tre, e ho cercato nel testo di `src`. La build delle quattro varianti lo conferma.
- **Il telaio di oggi al bit.** Il `pushPose` in più in `SuitLayer` copia la posa esatta nei quattro jar (javap), e `SuitDraw.draw` parte comunque da una copia delle due matrici.
- **I numeri, rifatti fuori dal Java:** con 4,931 e 5,753 gli otto vertici del busto stanno a 0,016 pixel da dov'erano, il perno della testa a 1,004, quelli delle braccia a 1,006.

## Comandi di fine task

Sull'albero che ho committato, uscite in `fine-task.txt`:

| Comando | Uscita |
|---|---|
| `./gradlew --console=plain` con `build` e `collectJar` delle quattro varianti | `BUILD SUCCESSFUL in 1m 5s` |
| Conto dei JUnit | `1.20.1-forge 508`, `1.20.1-fabric 508`, `1.21.1-fabric 508`, `1.21.1-neoforge 508` |
| `bash tools/check_sources.sh` | `OK sources` |
| `bash tools/check_jars.sh` | `OK jars` |
| `bash tools/check_data.sh` | `OK data` |
| `bash tools/check_art.sh` | `OK art` |
| `bash tools/client/arm_measure.sh --selftest` | `OK arm_measure` |
| `bash tools/client/client_shot.sh --selftest` | `OK passi` |
| `bash tools/client/measure_lib.sh --selftest` | `OK measure_lib` |
| `python3 -I tools/client/suit_reference.py --selftest` | `OK suit_reference: 49 casi` |

`bash tools/run_gametests.sh`:

```
OK 1.20.1-forge: 316 test obbligatori passati, nessun avviso fuori elenco
OK 1.20.1-fabric: 316 test obbligatori passati, nessun avviso fuori elenco
OK 1.21.1-fabric: 316 test obbligatori passati, nessun avviso fuori elenco
OK 1.21.1-neoforge: 316 test obbligatori passati, nessun avviso fuori elenco
```

## File cambiati

`client/BuildLook`, `client/PilotPose`, `client/SuitLayer`, `test/client/BuildLookTest`, `test/client/PilotPoseTest`, `docs/compat.md`. Nessun file nuovo.

## Riletto il diff

- Nessun file fuori dall'elenco del brief. `SuitDraw`, `SuitRendererImpl`, `SuitBoneRules`, `GlowLayer`, i mixin e `tools/log_allowlist.txt` non sono toccati. Nessuna direttiva Stonecutter nuova, nessun `if` sul pesante.
- Nessun nome dei metodi tolti è rimasto in `src`, nemmeno nelle Javadoc.
- Corrette rileggendo: una frase della Javadoc di `crouchShiftPx`, che non diceva che cosa fosse zero nel telaio di oggi, e una della riga 263 di `docs/compat.md`.

## Da sapere

1. **Nel client non è ancora visto.** Le tre chiamate (in `onScale`, `SuitLayer.render` e `onBeforeHand`) vogliono un giocatore del gioco e non hanno un JUnit: le ho lette nel codice e nei jar. Le prime due cambiano ciò che misura `accovacciato`, nella seconda metà.
2. **La terza non la guarda nessuno scatto previsto**: `china-oggi` è la tuta di oggi, `pugno-spada` e `pugno-piccone` sono in piedi, e nei passi della checklist (RP§4.1) il pesante accovacciato con un oggetto in mano non c'è. Se `onBeforeHand` sbagliasse, l'oggetto starebbe 4,931 pixel sotto il pugno e 5,753 più indietro. Basterebbe uno scatto in più nella seconda metà, o una riga nella checklist: lo decide chi coordina.
3. **Per il rosso nel client** (Step 4) i due numeri sono gli ultimi argomenti di `BuildLook.HEAVY`.
4. **Il grafo è indietro**: in `graphify-out/` `PilotPose` ha ancora i metodi tolti e non i nuovi. Non l'ho aggiornato, come dice l'incarico.
