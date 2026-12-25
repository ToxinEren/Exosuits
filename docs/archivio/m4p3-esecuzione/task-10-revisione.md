### Spec Compliance

- ✅ Spec compliant (Step 1 e 2, `2cc418d..62530f9`). I sei file sono quelli del brief; `tools/client` e `SuitDraw` non sono toccati; `crouchDownPx` e `crouchBackPx` stanno in coda a `BuildLook` (0 e 0; 4,931 e 5,753); le firme sono quelle della tabella comune.
- ⚠️ Non verificabile: le tre chiamate (`PilotPose.java:279`, `PilotPose.java:309`, `SuitLayer.java:57`) non hanno alcun JUnit, e nessun client vero è partito. Le prime due le vedrà `accovacciato` nella seconda metà. La terza (l'oggetto in mano del pesante accovacciato) non la guarda nessuno scatto né riga di checklist previsti: un difetto lì passerebbe in silenzio. Decide chi coordina; si consiglia uno scatto in più nella seconda metà (pesante, accovacciato, spada in mano) o una riga nella checklist.
- ⚠️ I conti (508 JUnit, 316 game test per variante, script, jar) sono letti in `task-10-prove/fine-task.txt`, non rifatti.

Controlli sui sette punti:

1. **Segni e unità.** `applyCrouch` trasla di (0; +4,931; +5,753)/16 (`PilotPose.java:170-187`): giù e verso la schiena nello spazio del modello, dopo `raise`, dentro `scale(...)` del renderer, quindi con la scala del giocatore già applicata (§14.13). Rifatto a mano il vertice (0, 12, 0): 24,028 e -0,016 contro 24,032 e 0. `javap` su `HumanoidModel.setupAnim` (1.21.1-neoforge): 0,5 rad, busto 3,2, testa 4,2, braccia 5,2 (cioè 3,2 in giù). La mano: (±10; -6,531; -5,753) da accovacciati, come in `compat.md`.
2. **Ordine e bilanciamento.** `raise` poi `applyCrouch` (`PilotPose.java:278-279`). `SuitLayer.render` fa push, `undoCrouch`, `SuitDraw.draw`, pop, senza uscite anticipate fra push e pop. Senza `try/finally`: controllato `SuitDraw.draw` (righe 66-92), tutto il corpo sta in un `try` che cattura `RuntimeException` e `LinkageError` e disegna su uno stack privato; il pop arriva. L'oggetto: per destra e sinistra si toglie lo spostamento dentro il push/pop di `renderArmWithItem` (Javadoc di `ItemInHandLayerMixin`). Cercati i chiamanti di `raise`, `applyCrouch`, `undoCrouch`, `pilotRaisePx` in `src/main`: nessun altro layer annulla il sollevamento, quindi armatura, mantello e oggetti sulla testa seguono il pilota, come già con il sollevamento.
3. **Condizione.** La stessa `player.isCrouching()` nei tre posti, sullo stesso giocatore; `task-10-prove/accovacciato-nei-jar.txt` mostra la stessa chiamata in `setModelProperties` sulle quattro varianti. Volo, nuoto, cavalcata e sonno seguono quindi la risposta che il gioco usa per la posa.
4. **Posa intatta.** `translate` (`PilotPose.java:183-187`) non chiama nulla con spostamento zero; la prova confronta senza tolleranza, con uno zero negativo che smaschera anche una traslazione nulla (`PilotPoseTest.java:413-432`). `SuitLayer.render` fa push e pop anche per `STANDARD`: è la forma che il brief impone e non cambia la matrice del chiamante.
5. **JUnit.** I tre nuovi sono stati visti rossi per la ragione del brief: 7,586 pixel con i numeri a zero e la matrice non spostata (`rosso-2-numeri-a-zero.txt`); `crouchedHandShiftKeepsTheGrip` con `handShiftPx` che ignora `crouching` (`rossi-un-difetto-alla-volta.txt`). La tolleranza 0,02 è spiegata nella Javadoc della prova (i piedi a 1,501).
6. **Metodi tolti.** Nessun `raise(PoseStack)`, `beforeHandTransform` o `afterHandTransform` senza tabella, né `{@link}` alla vecchia firma di `handShiftPx`, in `src`, `tools` e `docs/compat.md` (ricerca testuale).
7. **`docs/compat.md`.** Le righe 259, 263, 269, 295 e 296 corrispondono al codice a HEAD.

### Strengths

- Lo spostamento ha una sola fonte, `crouchShiftPx`, usata da pilota, tuta e oggetto: i tre non possono divergere nei numeri.
- Prove di comportamento, con numeri del gioco e margini stretti; serie di difetti piantati più larga di quella chiesta (segno di z, solo giù, numeri in `STANDARD`, traslazione nulla).
- Javadoc con il conto del 4,931 e del 5,753, coerente con il design; nessun riferimento a piani o task.

### Issues

#### Critical (Must Fix)

Nessuno.

#### Important (Should Fix)

Nessuno.

#### Minor (Nice to Have)

- `src/main/java/com/toxineren/exoframes/mixin/client/PlayerRendererMixin.java:16-23` (fuori dal diff e dall'elenco del brief): la Javadoc parla ancora del solo sollevamento e di "la traslazione", mentre l'aggancio ora, con `onScale`, può farne due. Non è falsa sul bersaglio, ma è incompleta; basta una frase quando il file si riapre.

### Assessment

**Task quality:** Approved

**Reasoning:** Il codice fa ciò che il design §14.13 chiede, con segni, ordine e condizione corretti e il telaio di oggi invariato. Resta solo la copertura del collegamento sull'oggetto in mano, da decidere per la seconda metà.
