### Conformità alla specifica

- ✅ Conforme: tutto il Task 3 c'è, nulla di troppo (base `6b09437`, testa `b7bc706`, 16 file).
  - Ordine in `enter`: teletrasporto, testa, annuncio, slot, `discard` (`frame/FrameEntry.java:169-173`); un rifiuto esce prima (`:160`), quindi non manda nulla.
  - Gestore (`frame/SuitMotion.java:102-124`): scarta non finiti, entità sconosciute e non giocatori (`:103`); nessuna classe del client; il locale è spostato solo se cavalcava (`:109`); `slideTo` solo per gli altri (`:112`).
  - Ciò che il client continua a muovere: posto (`moveTo` + `slideTo` in un passo), corpo e testa adesso e al tick prima, `lerpHeadTo` in un passo, `setSpeed(0)` + `update(0, 1)` per le gambe.
  - Conto: chiavi deboli per identità (`SuitMotion.java:40`), inizio a `tickCount + 1`, mai sotto 0.
  - Raggio: 160 blocchi in orizzontale sui giocatori di quel mondo, chi entra compreso (`SuitMotion.java:62-69`).
  - Clic: `CONSUME` solo per `ENTER` sul client (`frame/FrameInteractions.java:132-136`) e sempre in `enter` sul server (`:218-221`); gli altri rami invariati.
  - Vincoli: nessun mixin, risorsa, chiave di config o dato salvato nel diff; `graphify-out/` e `docs/memoria/` assenti; direttive Stonecutter solo in `compat/impl/`; `core/` in Java puro e `EntryClock` nominato in un test.
  - Test: 5 + 2 JUnit e 7 in mondo, come chiede il brief; i 14 visti rossi (`task-3-prove/step1-3-rosso.txt`: 7 su 7 e `8 required tests failed`), le quattro prove negative del brief con il loro messaggio (`step5-guasti-apposta.txt`, 19 `git diff: ''`); fine task 596 JUnit e 366 in mondo su quattro varianti (`step7-fine-task.txt`); le tre corse dei film chiudono con `OK <variante>` e `vuoti=0 altri=0` (`step6-*.txt`).
- ⚠️ Non verificabile dal diff:
  - che cosa vede un altro giocatore (scivolamento, gambe, testa): solo con finti in mondo; resta alla checklist con due giocatori (design §23.8).
  - `suit_motion` in un client vero su 1.20.1-forge: i film coprono le altre tre (lo dice anche `docs/compat.md`); il coordinatore controlli che il Task 7 la filmi.
  - i film non li ho rimisurati, né ho ricontrollato le affermazioni sul bytecode; per i film ho letto solo gli esiti.
  - `docs/test-in-gioco/m3b-entrare-e-uscire.md` descrive ancora la tuta di lato: è del Task 8 per i vincoli del piano.

### Punti di forza

- Il gestore è piccolo e in codice comune, con la sola differenza di versione dietro `compat/EntityMotion`.
- I test hanno premesse che possono fallire: `announcedPlayerStandsStraightInTheFrame` controlla lo stato storto e in moto prima dell'annuncio e tre annunci da scartare; `enterAnnounced` è il controllo positivo dei tre "non annuncia".
- `enterAnnouncesOnceWithinRange` distingue orizzontale, linea d'aria e distanza per asse, e lega `RANGE` al raggio di tracciamento dei telai.
- `places()` legge l'id dal messaggio: i test vicini dello stesso lotto non si contano.
- `clientResult` usa uno `switch` esaustivo: un'azione nuova obbliga a scegliere il risultato.
- Rischio nominato, "il cambio di risultato del clic rompe un chiamante": cercati `clientResult` e i confronti con `SUCCESS`; l'unico chiamante di produzione è `ExoframeEntity.java:163`, che lo inoltra.

### Problemi

#### Critici (da correggere)

Nessuno.

#### Importanti (da correggere)

Nessuno.

#### Minori

1. `frame/SuitMotion.java:40`: nessun test prova che il conto in produzione non sopravviva a una rinascita. `aNewObjectDoesNotInherit` (`EntryClockTest.java:41`) usa una `IdentityHashMap` sua: se qui si mettesse una `HashMap`, tutto resterebbe verde, e `Entity.equals` confronta l'id, quindi il rinato erediterebbe l'inizio. Il codice è giusto; manca la guardia. Rimedio: in mondo, `accept` su un finto, poi `Compat.gameTests().respawn(...)` e `sinceEntry` dell'oggetto nuovo infinito. Il piano chiede solo il JUnit sulla classe pura.
2. `frame/SuitMotion.java:33`, imposto dal design (§23.3): 160 è la distanza dei telai con le impostazioni di base. Su un server dedicato con `entity-broadcast-range-percentage` sopra 100 (e distanza di vista sufficiente) chi sta oltre 160 vede il telaio ma non riceve l'annuncio, e vede lo scivolamento di prima. Caso raro; nessuna modifica in questo task, al più una riga tra i limiti noti.

### Valutazione

**Qualità del task:** Approvato

**Motivo:** ordine, gestore, conto e clic corrispondono alla specifica, con test che falliscono per la ragione giusta e prove leggibili. Restano una guardia mancante sulla mappa del conto e un caso limite di configurazione, nessuno dei due blocca.
