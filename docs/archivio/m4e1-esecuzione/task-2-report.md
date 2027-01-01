# Task 2 — Gli slot nello stesso tick: rapporto

**Stato: finito.** Nessun dubbio aperto; quattro cose da far sapere, sotto "Rilievi". Clone
`<scratchpad>/m4e1/cloni/slot`, ramo `m4e-slot`, BASE
`c5394482c17336e20f890238c85f9083a2d5928b`. Prove in `task-2-prove/`; corse intere e film in
`<scratchpad>/m4e1/t2/corse/` (1 GB di film per variante).

| Commit | |
|---|---|
| `baf2031` | gametest: i pacchetti mandati a un giocatore finto, in una lista sola e in ordine |
| `42b329b` | frame: telaio e tuta si danno il cambio nello stesso tick |
| `82fa644` | entity: il telaio nasce dritto |
| `8cc9d40` | tools: due commenti di measure_lib.sh indietro rispetto a m4e_shots.sh (solo parole) |

L'albero di `42b329b`, che ha un test in meno, l'ho provato da solo: 356 test in mondo su 1.21.1-neoforge e 1.20.1-forge.

## Le uscite filmate (Step 5)

Le uscite sono verdi, tutte.

| | codice di prima (Task 1) | adesso |
|---|---|---|
| uscite con un fotogramma `vuoto` o `altro`, su 24 | 15 (33 fotogrammi) | **0** |
| ingressi, somma dei `vuoti`, su 24 | 5 | **0** |
| ingressi rossi | 24 | 24, attesi fino al Task 3 |

- Le 24 uscite sono dodici su `1.21.1-neoforge`, come chiede il brief, e dodici **in più** su `1.20.1-fabric`: il posto era
  libero, e la 1.20.1 spedisce ogni pacchetto per conto suo invece che a fine tick. In ognuna la classe cambia una volta
  sola, da `prima` a `dopo`; `fermo` è ok nelle quattro esecuzioni e i log sono puliti.
- I fotogrammi ai due lati del cambio li ho guardati su NeoForge (`fotogrammi/uscite-oggi.png`, `uscite-pesante.png`): tuta
  sola, poi telaio dritto con il giocatore accanto. Il neonato girato e il doppio non ci sono più.
- Negli ingressi (`fotogrammi/ingressi.png`) l'attimo vuoto non c'è più; la tuta compare di lato con il braccio alzato, che è
  lo stato atteso fra questo task e il prossimo.

## Che cosa c'è

- **Il registratore.** `GameTests.packetsTo`, `forgetPackets`, `acknowledgeChunks`, con `Sent` e `Kind`, le firme del piano.
  `PacketRecorder` annota solo chi `mockPlayer` ha iscritto. La connessione del finto ridefinisce il `send` a cui arrivano tutti
  gli altri (letto nel bytecode dei quattro jar); `NetImpl.sendToPlayer` annota dopo `lookup`, che lancia per un messaggio
  sbagliato, e prima del controllo del canale.
- **`SuitMotion.sendArmor`**, e le tre chiamate in `FrameEntry` (`enter`, `exit`, `onDeath`) con i loro Javadoc.
- **`ExoframeEntity.recreateFromPacket`**: `super`, e `yRotO = getYRot()`.
- **`docs/compat.md`**: il registratore, il pacchetto di nascita, e la riga su quando gli slot arrivano a chi esce.
- **`tools/client/measure_lib.sh`**: i due commenti, quello in testa e quello alle righe 456-457 (aggiunta di chi coordina a
  task iniziato). `--selftest` → `OK measure_lib`.

`slideOf` e `Slide`, che il piano mette nella stessa interfaccia, non ci sono: servono al Task 3.

**Il telaio nasce da quel metodo sulle quattro varianti?** Sì. Nel bytecode dei quattro jar `ClientPacketListener.handleAddEntity`
chiama `recreateFromPacket`; il messaggio di nascita di Forge vale solo per chi usa `NetworkHooks`, quello in più di NeoForge
solo per `IEntityWithComplexSpawn`, e la mod non usa né l'uno né l'altro. Alla prova dei fatti: i test sugli ordini vogliono
per il telaio un `ClientboundAddEntityPacket` del gioco, e passano sulle quattro varianti.

## Rosso e poi verde

- **Rosso** (`step2-4-rosso-neoforge.txt`): `bash tools/run_gametests.sh 1.21.1-neoforge`, registratore e test nuovi sul codice
  di prima → uscita 1, falliti i quattro nuovi, gli altri 353 passano. `enter…`, `exit…`, `death…`: `the watcher was sent 0
  EQUIPMENT of MockPlayer[…], expected 1`, perché gli slot partivano al tick dopo; `newborn…`: `before its first tick the newborn
  frame is drawn between yaw 0.0 and -180.0`.
- **Verde** (`step3-4-verde-neoforge.txt`): con `sendArmor` resta rosso il solo neonato; con `recreateFromPacket` `All 357 required
  tests passed`.
- **Difetti messi apposta** (`step2-3-guasti-apposta.txt`), perché quel rosso non provava gli ordini. Cinque corse; in ognuna
  falliscono i tre test sugli ordini e nessun altro, e dopo ognuna `git diff` è vuoto:

  | Difetto | Messaggio |
  |---|---|
  | slot dopo `discard`; dopo `stepOut`; prima di `leaveFrame` alla morte | `was sent them the other way round` |
  | slot prima del teletrasporto; prima di `leaveFrame` all'uscita; mandati due volte alla morte | lo stesso; `was sent 2 EQUIPMENT` |
  | `broadcast` invece di `broadcastAndSend` | `the wearer was sent 0 EQUIPMENT` |
  | tre slot invece di quattro | `was sent the slots {…}, expected {…}` |
  | `acknowledgeChunks` vuoto | `the watcher was sent 0 ADD_ENTITY of ExoframeEntity` |

  L'ultimo chiude il dubbio del contesto: su 1.21.1 la conferma serve davvero, e con `move` basta.

Una cosa in più rispetto al brief: `enterSendsTheSuitBeforeTheFrameGoes` chiede anche, per chi entra, `POSITION` prima di
`EQUIPMENT`. Senza, nessun test vedrebbe gli slot mandati prima del teletrasporto.

## Comandi di fine task (`step6-fine-task.txt`, su `8cc9d40`)

- Build e `collectJar` delle quattro varianti: `BUILD SUCCESSFUL`. JUnit: 589 su ognuna, 0 falliti.
- `OK sources`, `OK jars` (nessun elenco da toccare), `OK data`, `OK art`, `OK arm_measure`, `OK passi`, `OK measure_lib`,
  `OK suit_reference: 49 casi`, `OK film`.
- `bash tools/run_gametests.sh`: `OK 1.20.1-forge`, `OK 1.20.1-fabric`, `OK 1.21.1-fabric`, `OK 1.21.1-neoforge`, `357 test
  obbligatori passati, nessun avviso fuori elenco`. Fra questi, senza averli toccati,
  `enterAndExitPlayPistonSoundsAndArmorStaysSilent`, `suitGrowsBoxAndEyes`, `heavyWearerHasTheHeavyBoxAndEyes`.
- Risorse uguali alla BASE e a `origin/main` (nel clone `main` non c'è); `log_allowlist.txt` non cambia.

## File cambiati

`compat/GameTests.java`, `compat/impl/GameTestsImpl.java`, `compat/impl/NetImpl.java`, `frame/FrameEntry.java`,
`entity/ExoframeEntity.java`, `RedstoneExoframes.java`, `docs/compat.md`, `tools/client/measure_lib.sh`; nuovi
`compat/impl/PacketRecorder.java`, `frame/SuitMotion.java`, `gametest/SuitMotionGameTests.java`.

## Rilievi

Fuori dal mio elenco di file, quindi non toccati:

1. Il Javadoc di `gametest/GameTestKit.java` elenca le classi dei test una per una: manca `SuitMotionGameTests`. Il Task 3, che
   aggiunge altri test in mondo, potrebbe metterla lui.
2. `docs/test-in-gioco/m3b-entrare-e-uscire.md`, passo 14 (riga 126): dice ancora che appena cliccato si può vedere il
   personaggio senza tuta, perché gli slot arrivano al tick dopo. Non è più vero; le checklist sono del Task 8.
3. Lo stesso vale per il design del pesante, riga 1001, la voce sull'attimo senza tuta all'ingresso (Task 8).
4. Il grafo è indietro: tre classi nuove e i metodi elencati sopra.
