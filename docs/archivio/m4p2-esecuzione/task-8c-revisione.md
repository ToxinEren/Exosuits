### Spec Compliance

- **Conforme alla specifica** (design §12.14, prove di §6.2, passi 1-6 del task). Nulla manca e nulla è fuori posto; l'unica riga in più è `resetPosition()`, giudicata qui sotto.
  - Rientrare: `FrameEntry.java:140-158`. Saltata solo la cella, solo con gli occhi in `SuitSize.standingBox` della corporatura del record nel punto del record; permesso, già in un telaio, posto libero e armatura di un altro restano nello stesso ordine. La condizione è una sola (`eyesInside`, `FrameEntry.java:402`), usata anche da `stepOut` (`:378`).
  - Arrivare: `PortalArrival.java:31-46`, chiamata da `SuitTick.java:172` solo nel ramo della dimensione nuova. Chi a carponi entra dove sta non si muove (uscita anticipata); si provano solo `ceil(y)` e `ceil(y)+1`, con la stessa x e la stessa z.
  - Riapparire: `ExoframeEntity.readAdditionalSaveData`. Solo `ServerLevel`, solo sul thread del server, nulla senza record; `tick` e `alignToRecord` invariati.
  - JUnit: `SuitFov.forBuild` è equivalente alla scelta di prima, con le tre asserzioni chieste; `HeavyReachTest.jumpingTowerIsOutOfReach` con 1,0013, 1,0244 e 0,99.
  - Vincoli: nessun mixin, pacchetto o evento nuovo, nessun `if` sul pesante, `graphify-out/` fuori dal diff, commenti in italiano che citano il design. 502 JUnit e 315 test in mondo per variante in `task-8c-prove/fine-task.txt`; rossi citati in `rosso-test-in-mondo.txt`, `rosso-junit.txt`, `controprove-test-in-mondo.txt`.
- **`player.connection.resetPosition()`: corretta e sufficiente.** Il tick della mod gira dentro `doTick`, e la connessione dopo `doTick` rimette il giocatore nel `firstGood` preso prima: aggiornarlo subito dopo il teletrasporto toglie il rimbalzo; la conferma del client resta quella di `teleportTo`. Il test passa da `connection.tick()` ed è stato visto rosso senza la riga (stessa y di prima, -58,95). Non ho rifatto il javap del gioco. A §12.14 serve la frase.
- **Da verificare da chi coordina (non visibile dal diff o fuori dal task)**
  - Con il commit diventano false delle righe delle checklist: `m3b-entrare-e-uscire.md:69`, `m3c-giocarci.md:147`, `:164`, `:170` (segnalate dal rapporto, non ricontrollate). Design §6.2 assegna le note in testa a `m3b` ma non nomina `m3c-giocarci.md`: va aggiunto al task dei documenti.
  - La guardia del thread in `readAdditionalSaveData` non ha una prova (nessun test crea un'entità da un altro thread); vale per lettura del codice.

### Controlli fuori dal diff (un rischio, una verifica)

- *La lettura del registro lancia dentro il caricamento di un'entità*: `FrameStateAccessImpl.placed` (`:179`) e `view` (`:321`), `FrameStateSavedData.get` (`:135-181`), `StackTags.read` (documentato e scritto per non lanciare, avvisa una volta per voce). È la stessa chiamata che il primo tick fa già; nessuna riga di log nuova. La prova (c) mostra la lettura prima di `Done (` senza WARN né ERROR della mod.
- *Telaio indossato senza cella, stato ora raggiungibile*: `FrameRules.tick`, `jump`, `canActivate` (lo stato `EMPTY` ferma prima di `s.cell()`), `SuitTick.java:184`, `DebugEnergy.java:50`. Gestito.
- *Commenti e documenti resi falsi*: grep su `src/main/java` (cella carica, primo tick) e `docs/compat.md`. Javadoc di classe di `ExoframeEntity`, `FrameRealign` e `compat.md` riga 108 restano veri.
- *«A carponi» all'arrivo nel client vero*: l'ho ritrovato nei `client.log` della cartella delle corse (75 righe `SWIMMING` su 1.20.1-forge, 53 su 1.21.1-neoforge, a x = -9).

### Strengths

- La riga in più nasce da un difetto che i rilievi non avevano, trovato nel client vero, riprodotto in un test in mondo che passa dal tick della connessione, e spiegato nel Javadoc di `settle`.
- I test in mondo hanno premesse esplicite e controprove: il giocatore a un blocco con la stessa cella, il tick senza cambio di dimensione, i piedi a 0,0, +0,4 e -2,95, l'identità sconosciuta.
- `deadCellLetsYouBackInFromInsideTheFrame` copre le due corporature e i due casi di cella; con `STANDARD` al posto della corporatura in `eyesInside` il giro del pesante fallirebbe.
- `eyesInside` toglie la duplicazione invece di copiarla; il diff di produzione è piccolo e ogni file fa una cosa.

### Issues

#### Critical (Must Fix)

Nessuno.

#### Important (Should Fix)

Nessuno.

#### Minor (Nice to Have)

1. `task-8c-prove/client-b-viaggio.txt`: il rapporto (§4, tabella) dice «a carponi» all'arrivo, ma il file di prova riporta dal client solo le prime righe, tutte `pose=STANDING`, e il server non legge la posa. La prova c'è solo nella cartella delle corse, che non dura: aggiungere al file qualche riga `Move pose=SWIMMING pos=-9.0000,38.0000,...` per variante.
2. `PortalArrival.java:31-46` (`settle`): vale anche per uno spettatore con la tuta, che dentro i blocchi può stare di proposito; un `/tp` fra dimensioni lo alzerebbe di uno o due blocchi. È conforme a §12.14, che non lo esclude, e il rapporto lo dichiara. Se non lo si vuole, basta `player.isSpectator()` nell'uscita anticipata.

### Assessment

**Task quality:** Approved

**Reasoning:** Le tre correzioni fanno quanto chiede §12.14, con i rifiuti nello stesso ordine, uno spostamento limitato e una lettura che non può far cadere il caricamento, e i test sono stati visti rossi. Restano due note minori e, per chi coordina, la frase di §12.14 su `resetPosition()` e le checklist m3b e m3c.
