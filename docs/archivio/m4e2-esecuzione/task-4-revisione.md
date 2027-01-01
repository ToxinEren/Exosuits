### Spec Compliance

- ✅ Spec compliant. I sei passi hanno ciascuno il loro codice; nessuna mancanza, nessuna aggiunta non richiesta, nessun fraintendimento. Percorsi Java relativi a `src/main/java/com/toxineren/exoframes/`.
  - Step 1: `client/SuitLayer.java:59` chiede `SuitMotion.opening` (`frame/SuitMotion.java:164`); `play` su un giocatore toglie la prova e chiama `replay` (`frame/DebugOpening.java:88-89`, `frame/SuitMotion.java:181`).
  - Step 2: `frame/SuitSize.java:151` con `SuitMotion.mayBeOpen` (`frame/SuitMotion.java:173`); `entity/ExoframeEntity.getBoundingBoxForCulling` si allarga solo con la prova; `openingMargin` 0,4 e 0,5.
  - Step 3: `client/SuitClosing.java:51-66`; `SuitOpening.closesAt` (`core/frame/SuitOpening.java:77`) dà 12, 10, 11 o vuoto come da brief; suono, categoria, volume e tono giusti.
  - Step 4: `client/PilotPose.java:275`, spostamento e giro fra la scala e l'impugnatura; `partialTick` annotato da `onScale`.
  - Step 5: `frame/SuitMotion.java:141-146`, `frame/SwimPose.java`, `mixin/client/LivingEntityCullingMixin.java:41`, `tools/check_jars.sh:171`. La posa di nuoto nel test in mondo entra con un secondo annuncio dello stesso test: lo scostamento è motivato (scendendo dalla barca il server mette già in piedi) e il test così può fallire.
  - Vincoli: sotto `src/main/resources*` non cambia niente, nessuna classe mixin nuova, `log_allowlist.txt` e `graphify-out/` fuori dal diff; 8 JUnit nuovi (621) e 1 test in mondo (375).
- ⚠️ Cannot verify from diff (da tenere presente chi coordina):
  - la pausa vera in giocatore singolo, il suono all'orecchio, che cosa vede un secondo giocatore: checklist sul PC e lavoro successivo del piano;
  - braccio in prima persona, anteprima della stazione e telai piazzati fermi: il codice che li tiene a riposo non è nel diff;
  - l'azzeramento di `swimAmount` e il conteggio dei colpi sono provati solo nel client vero (`task-4-prove/step3-colpi-contati.txt`, `step5-nuoto-dieci-fotogrammi.txt`), con una copia strumentata per i colpi.

### Strengths

- Il conto è uno solo (`EntryClock`): tuta, riquadro, suono e oggetto in mano leggono la stessa fonte, e `play` come ingresso da capo li muove tutti senza codice a parte.
- `PilotPose.afterHandTransform` non tocca la posa se il braccio sta fermo, e `heldItemsStayWithTheStandardFrame` lo confronta al bit. I segni di `posX` e `rotZ` tornano con la descrizione di `OpeningBones.Move`; nello scatto `pesante-ingresso-con-lo-scudo-1.21.1-neoforge.png` (guardato) lo scudo segue il braccio.
- `cullingBoxIsWiderWhileTheSuitOpens` prova i due confini (dodicesimo e tredicesimo tick), le due corporature, la tuta indossata e il telaio piazzato.
- `check_jars.sh` visto rosso in tre modi (jar di prima, nome sbagliato, campo non rimappato); i difetti piantati nei JUnit e in mondo riportano il messaggio che fallisce (controllati i file in `task-4-prove/`).
- `docs/compat.md` è aggiornato anche nelle righe che diventavano false.
- Nel log dei test visti non ci sono avvisi della mod (solo un avviso del terminale di log4j).

### Issues

#### Critical (Must Fix)
Nessuno.

#### Important (Should Fix)
Nessuno.

#### Minor (Nice to Have)

1. `client/SuitClosing.java:63-66` — il cablaggio del giro dei tick non ha un test automatico: "chi si vede per la prima volta vale infinito" (`last == null`) e "senza tuta non suona" (`view != null`) stanno solo qui. Un difetto come `last == null ? 0f` passerebbe i JUnit: il difetto "parte da zero" di `step1-4-guasti-junit.txt` è per forza piantato in `closes`. Anche `noClosingWithoutTheSuit` (`SuitClosingTest.java:51`) prova solo un `closesAt` vuoto, non l'assenza della tuta; e `closesOnceEvenWhenTheGameIsPaused` rifà nel test il passaggio di `before`. Rimedio: un metodo puro che riceve la mappa (o `Float last`) e l'`OptionalInt`, chiamato da `tick`.
2. `tools/check_jars.sh:171` — su NeoForge `b"swimAmount"` è sottostringa di `b"swimAmountO"`: la prima voce non può mancare da sola. Rimedio: cercare la voce della tabella delle costanti con la lunghezza davanti (`b"\x00\x0aswimAmount"`).
3. `frame/FrameSounds.java:15-16` — il Javadoc dice che i suoni delle azioni del telaio partono "tutti dal server"; ora l'ingresso ha anche un colpo suonato dal client (la tabella non lo elenca). L'implementatore lo segnala e non l'ha toccato perché fuori elenco: una riga che rimanda a `client/SuitClosing`, qui o nel lavoro sui documenti.

### Assessment

**Task quality:** Approved

**Reasoning:** Il diff fa ciò che il brief chiede, con i bordi (tick 12/13, pausa, telaio nudo, nuoto, nomi rimappati) coperti da test o da prove nel client vero. Restano tre rifiniture che non bloccano.

Controlli fuori dal diff (rischio, che cosa ho guardato): segni e ordine del movimento dell'osso diversi da quelli dell'oggetto in mano (`compat/client/OpeningBones.java` e le chiamate in `SuitRendererImpl`, più lo scatto con lo scudo); conto dell'ingresso sfasato di un tick rispetto al riquadro e al colpo (`core/frame/EntryClock.java`); Javadoc sui suoni diventato falso (`frame/FrameSounds.java`). Non ho rilanciato test, build o client. Il diff è stato letto a pezzi, senza riaprire i file cambiati.
