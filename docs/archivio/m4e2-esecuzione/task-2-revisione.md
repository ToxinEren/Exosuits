### Conformità alla specifica

- ✅ Conforme. Nel diff `fd14031..a7ca49e` ci sono tutti i file dell'elenco del task con la loro modifica (curva, ossa, renderer, `SuitDraw` e i tre chiamanti, comando, pacchetto, `en_us.json`, `docs/compat.md`, i quattro file di test) e le firme del blocco comune. `closesAt`, `SuitMotion.opening` e `replay` mancano, come devono. Sotto le risorse cambia solo `en_us.json`; nessun mixin, chiave di config, dato salvato o modifica a `log_allowlist.txt`. I nuovi test sono 13 JUnit e 5 in mondo, come in tabella.
- Aggiunte oltre l'elenco, tutte giustificate: `SuitOpening.HINGE_Y/HINGE_Z/movesWholeArms`, `SuitMotion.sendNear` (giro condiviso), la riga in `build.gradle.kts` per il file dei numeri, il Javadoc di `GameTestKit`.
- ⚠️ Non verificabile dal diff, per chi coordina:
  - la soglia del Task 3 su 1.20.1-forge: `task-2-prove/step6-telaio-per-telaio.txt` dà 28-29 pixel sbagliati a riposo sul telaio di oggi, contro al più 7 su neoforge. Il rapporto dice che la causa c'era già (scatti a riposo uguali al byte a quelli del codice di prima): ho letto l'affermazione in `step6-sguardo.txt`, non ho rifatto gli scatti. Va decisa prima del Task 3;
  - "A riposo non cambia un pixel" per braccio in prima persona e anteprima della stazione: dal codice è così (`SuitRendererImpl.java:115`, `SuitPreview.java:83`), ma gli scatti citati riguardano la scena dei telai.

### Punti di forza

- La posa è un argomento obbligatorio, letto una volta per disegno (`SuitLayer.java:58-59`, `ExoframeEntityRenderer.java:75`), mai in `SuitView`. Il campo del renderer è tolto nel `finally` (`SuitRendererImpl.java:138`).
- Tutte le 39 ossa sono scritte a ogni chiamata (`SuitRendererImpl.java:198-202`). `aStillSuitAfterAnOpenOneIsAtRest` passa dal metodo vero, ha la premessa che le ossa erano mosse, ed è caduto con il difetto indicato dal piano.
- Gli zeri positivi sono curati (`0f - x` in `OpeningBones`) e confrontati con record e `Float`, che distinguono `-0f`.
- `numbersMatchTheDesignFile` confronta ogni canale a ogni quarto di tick e rifiuta chiavi sconosciute nel file. `OpeningBonesTest` controlla le ossa sui due `.geo.json` veri e l'asse dell'elmo del pesante.
- I test in mondo leggono i messaggi partiti davvero e coprono i confini (9 blocchi in diagonale, 159 e 161 blocchi, tredicesimo tick, valori non validi che non toccano la prova in corso). Ogni blocco "comando e lettura" è sincrono, quindi i test dello stesso lotto non si mescolano.
- `accept` non si fida e non lancia (`DebugOpening.java:75`); il codice comune non tocca classi del client; il comando manda nel livello della tuta (`ExoframeCommand.java:420`).

### Problemi

#### Critici
Nessuno.

#### Importanti
Nessuno.

#### Minori
1. `README.md:37`: l'elenco dei comandi degli operatori non ha `/exoframe debug opening`, quindi il documento ora è incompleto. Non era nell'elenco del task e il rapporto lo segnala: va preso nel Task 8.
2. `SuitRendererImpl.java:126`: nessun test automatico cade se `draw` non mette `this.opening` (i JUnit scrivono il campo per riflessione, `SuitRendererImplTest.java:175`; i test in mondo non disegnano). Oggi lo vedrebbero solo gli scatti nel client vero. Lo deve coprire il confronto del Task 3; da tenere presente, non richiede una modifica qui.
3. `ExoframeCommand.java:429-430`: il Javadoc della classe promette il comando anche dalla console con `execute positioned`, ma nessun test lo dà senza un giocatore (il ramo `player == null`). Basterebbe un caso in `debugOpeningActsOnTheNearestFrame` con la sorgente del server.
4. `compat/impl/SuitModelItem.java:44`: il commento "la posa viene dal modello umanoide di base" non dice più tutto. Fuori dall'elenco, segnalato dal rapporto.

### Controlli fatti fuori dal diff

- Rischio: scrivere `rotY = 0` e `pos` assoluti cancella una rotazione cotta nella geometria. Nei due `.geo.json` le 39 ossa non hanno `rotation` e non hanno figlie.
- Rischio: `updatePosition`/`updateRotation` non segnano l'osso come cambiato e `handleAnimations` lo riporta indietro. Nei sorgenti di GeckoLib (forge 1.20.1 e neoforge 1.21.1, `GeoBone`) i `set` di ogni asse chiamano `markPositionAsChanged`/`markRotationAsChanged`.
- Rischio: un altro chiamante del renderer resta con la posa di prima. Oltre ai tre aggiornati c'è solo `FirstPersonArm.java:249`, che usa `renderArm` e quindi disegna a riposo.
- Rischio: `play` conta male. `EntryClock.start/since` parte dal tick dopo e dà infinito a chi non è partito, come il codice e il test in mondo si aspettano.
- Prove: `step7-fine-task.txt` riporta 613 JUnit e 374 test in mondo per variante e gli `OK` dei controlli. Il solo `WARN` trovato è in `step3-verde.txt` (avviso del terminale di Log4j nel lancio diretto senza Gradle). Non ho rilanciato nulla.

### Valutazione

**Qualità del task:** Approvato.

**Motivo:** l'implementazione segue il piano, la posa non può passare da una tuta all'altra, e le prove nuove toccano il codice vero e sono state viste cadere. Restano solo rifiniture e un punto da decidere per il Task 3 (la soglia su 1.20.1-forge).
