### Conformita' alla richiesta

- ✅ Conforme. Nessuna mancanza, nulla di troppo, nulla di frainteso.
  - Ordine nei tre casi: `frame/FrameEntry.java:168` (teletrasporto, slot, `frame.discard()`), `:229` (dopo `leaveFrame` riuscito, prima di `stepOut`), `:254-256` (morte, solo se il telaio e' stato lasciato).
  - Solo dove dice il design: `sendArmor` e' package-private (`frame/SuitMotion.java:27`) e ha solo quelle tre chiamate (cercate in `src/main/java`). Ogni rifiuto di `enter` ed `exit` torna prima della chiamata; `debug wear` e la guardia degli slot non la usano.
  - `sendArmor`: quattro slot con copie (`SuitMotion.java:28-31`; `Placeholders.ARMOR_SLOTS` e' testa, petto, gambe, piedi), `serverLevel()` e `broadcastAndSend`.
  - Registratore: solo per gli iscritti (`compat/impl/PacketRecorder.java:43-47`, `:67-72`). A un giocatore vero costa una lettura di una mappa vuota in `compat/impl/NetImpl.java:94` e non cambia nulla: l'invio resta quello di prima. La connessione che annota e' solo del giocatore finto.
  - Telaio dritto: `entity/ExoframeEntity.java:105-109`, codice comune, quindi per ogni telaio che compare.
  - `tools/client/measure_lib.sh`: solo commenti, i due chiesti. Il film della seconda variante e' solo una prova in piu', senza codice.
  - File: quelli dell'elenco del task, piu' `docs/compat.md` (vincolo sui documenti). Niente risorse, mixin, config, log ammessi, `graphify-out/` o `docs/memoria/`. Conti: 589 JUnit e 357 test in mondo per variante (`task-2-prove/step6-fine-task.txt`), senza avvisi fuori elenco.
- ⚠️ Non verificabile dal diff:
  - Che il client faccia nascere il telaio da `recreateFromPacket` su tutte e quattro le varianti si regge sulla lettura del bytecode dichiarata nel rapporto. Il test (`gametest/SuitMotionGameTests.java:130-148`) chiama il metodo da se'. I film lo provano su 1.21.1-neoforge e 1.20.1-fabric; Forge 1.20.1 e 1.21.1-fabric non sono filmati (Task 7). Nel sorgente la mod non ridefinisce `getAddEntityPacket` ne' usa pacchetti di nascita dei loader.
  - `docs/test-in-gioco/m3b-entrare-e-uscire.md` passo 14 e il design del pesante, riga 1001, descrivono ancora l'attimo senza tuta: sono del Task 8, chi coordina controlli che li copra.

### Punti di forza

- I tre test leggono l'ordine vero dei pacchetti, per chi entra, esce o muore e per chi guarda, e pretendono un solo pacchetto, nello stesso tick (`SuitMotionGameTests.java:219-233`): un invio doppio, mancante o al tick dopo li fa cadere. Il controllo positivo `ADD_ENTITY` (`:173`) impedisce che passino a vuoto.
- L'asserzione in piu', `POSITION` prima di `EQUIPMENT` all'ingresso (`:85-86`), chiude un ordine che il brief lasciava scoperto.
- Rosso visto e citato, e cinque difetti messi apposta che coprono ordine, destinatari, numero di slot e conferma dei chunk (`task-2-prove/step2-3-guasti-apposta.txt`, `git diff` vuoto dopo ognuno).
- Film: dodici uscite verdi su ciascuna delle due varianti, ingressi con `vuoti=0`, log puliti (`task-2-prove/step5-*.txt`).
- Il messaggio della mod si annota dopo `lookup` e prima del controllo del canale, con la ragione scritta.

### Problemi

#### Critici
Nessuno.

#### Importanti
Nessuno.

#### Minori

1. `tools/client/m3b_shots.sh:18-20`: il commento dice ancora che lo scatto a 0 s puo' mostrare il giocatore senza tuta perche' "gli slot dell'armatura arrivano al tick dopo". Con questo task non e' piu' vero, e il rapporto non lo elenca fra le cose rimaste indietro (cita checklist e design). E' uno script, quindi puo' non rientrare nel Task 8. Correzione: togliere la frase sugli slot, lasciando il caso dello scatto preso prima della risposta del server.
2. Nessun test controlla che per un ingresso o un'uscita rifiutati non parta `EQUIPMENT`: una chiamata a `sendArmor` messa prima di un rifiuto passerebbe tutti i test. Il codice di oggi e' giusto (letto sopra) e il brief non chiedeva il test. Correzione: in un rifiuto, `forgetPackets` e zero `EQUIPMENT` per i due giocatori.
3. `gametest/GameTestKit.java:105-118`: il Javadoc elenca le classi di test una per una e non ha `SuitMotionGameTests`. Il rapporto lo segnala; si puo' aggiungere nel prossimo task che tocca i test.

### Controlli fuori dal diff (rischio: che cosa ho guardato)

- Invio dove non deve: tutte le chiamate di `sendArmor` e di `PacketRecorder` in `src/main/java`.
- Commenti o documenti rimasti sul comportamento vecchio: ricerca in `src/main/java`, `tools/`, `docs/compat.md`; trovato solo il punto 1 (il Javadoc di `client/SuitFov` e' gia' giusto).
- Altri pacchetti di nascita: ricerca di `getAddEntityPacket` e delle interfacce dei loader.
- Pulizia se il test fallisce dentro la sequenza: `GameTestKit.runInSequence` trasforma l'eccezione in fallimento, e il `finally` di `onStage` gira.
- Prove citate: rosso, verde, difetti, film e fine task in `task-2-prove/`. Nessun test rieseguito.

### Giudizio

**Qualita' del task:** Approved

**Motivo:** l'ordine dei tre casi e' quello richiesto, lo provano test che cadono se cambia, e il registratore non tocca un giocatore vero. Restano tre rifiniture minori, nessuna blocca.
