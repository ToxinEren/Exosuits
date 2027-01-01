### Verdetti sui rilievi

- **[Importante] Nessun test fissava i 200 tick di ciò che cade da dentro** — ADDRESSED.
  - `gametest/HeavyFrameGameTests.java:1612-1635`: `assertPickedUpAfter(…, inside)` vuole `ticks == 200` da dentro e 40 da fuori. I numeri sono scritti nel test, non letti dalle costanti. La mano è l'unico posto libero (`fillInventory(player, List.of())`), poi viene vuotata, e a ogni giro ci sono `boots.tick()` e `boots.playerTouch(player)`. La premessa sugli occhi è asserita nei due versi (`eyesInside(...) == inside`).
  - `:1359`: il giro da dentro sta in `unmountFromInsideSparesTheHand`, per ogni `FrameBuild`, senza metodi di test nuovi. `:1415`: il giro da fuori resta.
  - Rosso con 100 visto in `task-5-prove/fissa200-1.21.1-neoforge.txt`: `after 100 ticks … expected … exactly 200`, con `STANDARD` e `HEAVY`. Rosso anche con 1000 (300 tick, mano vuota) e verde con 200 (358 test).
  - Quattro varianti in `task-5-prove/giro1-quattro-varianti.txt`: 358 test passati su ciascuna.

### Rotture nuove nel diff della correzione

Nessuna.

- Il vecchio nome `assertPickedUpAsThrown` non ha più riferimenti, e i due `{@link}` (`:1349`, `:1394`) puntano al nome nuovo.
- Il passaggio da `removeFrame` a `removeFramesAndDrops` (`:1634`) non tocca nulla che serva dopo: da fuori il telaio `byHand` è già tolto, da dentro i giri dei due ritmi sono finiti.
- Nessuna riga del file supera i 120 caratteri.

### Osservazioni fuori ambito

Nessuna.

### Verdetto

**Giro di correzione:** tutti i rilievi sono chiusi, senza nuove rotture Critiche o Importanti. Nessuno resta aperto.

Controlli fatti: letti il diff e il rapporto; HEAD del clone uguale a `679c851` e albero senza modifiche; riferimenti ai due nomi dell'aiuto; letti lo script e le uscite delle prove. La suite non è stata rilanciata.
