### Spec Compliance

- ✅ Conforme. Nessun requisito mancante, in più o frainteso.
  - Tre altezze da `Math.floor(feet.y) + 1.0` (dettaglio cambiato da chi coordina): `frame/PortalArrival.java`, `settle`.
  - `settle` non muove chi entra già a carponi né uno spettatore (stesso `if`), e la posa `SWIMMING` è messa solo dopo il teletrasporto, dentro il ramo che sposta.
  - `SuitTick.tick` chiama `settle` solo con `!pos.equals(r.lastPos)`.
  - `FrameInteractions.unmount`: il ramo nuovo sta dopo armatura stivata, fascia, cella e telaio vuoto, al posto del solo esito muto; il permesso (`LOCKED`) è controllato prima, in `onInteract`; il riquadro è quello di `state.build()` nel punto del record; il pezzo passa da `FrameFitting.unmountPiece`, che aggiorna il registro prima di consegnare: niente perso né dato due volte. Da fuori il riquadro nulla cambia.
  - `FrameEntry.eyesInside` solo reso visibile nel package; `docs/compat.md` con il limite nuovo; righe `Move pose=SWIMMING` aggiunte a `task-8c-prove/client-b-viaggio.txt` per le due varianti; messaggio di commit uguale a quello chiesto.
  - Test di §6.2: tappeto (-1,95 e -2,0), carponi subito con `isInWall` falso, stesse coordinate, spettatore, -3,95 al posto di -2,95, smontaggio in otto clic per le due corporature con la controprova da un blocco. Il tick nel Nether è a quattro blocchi dall'arrivo in tutti i casi tranne quello delle stesse coordinate, come chiesto.
  - Nessun mixin, pacchetto, evento o riga WARN/ERROR nuovi; `FrameBuild` passa come dato, nessun `if` sul pesante; il telaio di oggi cambia solo dove §12.14 lo dice; commenti in italiano con apostrofi ASCII che citano solo il design.
- ⚠️ Da controllare da chi coordina (fuori dal diff):
  - La scheda `m4p2-pesante-banco-e-stazione.md`: il rapporto (§7.5) dice che ha ancora 315 test e diciannove nuovi e non parla di chi ha gli occhi nel riquadro. Non letta.
  - Il rapporto (§7.6) dice che §12.14 dà il mezzo cuore come certo; il design nel checkout dice già "se il client ha già confermato l'arrivo". Il punto mi pare superato.
  - Rosso, verde e conteggi (502 JUnit, 316 per variante) letti in `rosso-test-in-mondo.txt` e `fine-task.txt`, non rifatti.

### Strengths

- Modifica piccola e al punto giusto: la condizione del riquadro riusa `eyesInside`, senza copie.
- Ogni guardia ha il suo rosso con il messaggio citato, e le controprove A-F mostrano che i casi negativi passano davvero da `settle` e che il riquadro della corporatura sbagliata fa fallire il pesante.
- `Math.floor + 1` è tenuto fermo da un caso proprio (-2,0 esatti, rosso con `ceil`), e il client vero ha mostrato che l'altezza intera capita.
- La prova (a) non si è fermata al "nessun danno" dell'ordine solito: ha forzato la conferma prima del tick (4 su 4 senza la riga, 0 su 4 con la riga), con il codice di sola prova fuori dal diff.
- Il confronto `pos.equals(r.lastPos)` è esatto per il caso che deve coprire: `lastPos` è la posizione letta in testa al tick prima.
- `digShaft` toglie la copia delle pareti fra i due test del pozzo.

### Issues

#### Critical (Must Fix)

Nessuno.

#### Important (Should Fix)

Nessuno.

#### Minor (Nice to Have)

- `docs/compat.md` (voce "Cadere nel telaio bloccato di un altro"): le vie d'uscita dicono "con l'aiuto del proprietario o di un operatore", ma basta un altro giocatore qualunque che scavi la parete di lato: il riquadro altrui non gli impedisce di scavare da fuori, e chi è dentro cammina nella nicchia (era fra le uscite elencate in `onda/rilievi-8c.md`, rientro-1). Il limite risulta più duro di quello che è. Rimedio: "con l'aiuto di un altro giocatore che scava di lato, del proprietario o di un operatore". È solo un documento, non tocca le corse.

### Assessment

**Task quality:** Approved

**Reasoning:** Il codice fa ciò che §12.14 chiede, con guardie e ordine verificati nel diff e coperti da test che sono stati visti rossi. In `src/` non ho trovato nulla che impedisca di avviare le quarantotto corse nel client.

Controlli fatti fuori dal diff: testo di §12.14 e §6.2 nel design; corpo di `onInteract`, `unmount` e `FrameFitting.unmountPiece` (rischio: permesso dopo il ramo nuovo, oggetto dato due volte); uso di `lastPos` e `lastDimension` in `SuitTick` (rischio: confronto con la posizione sbagliata); ricerca in `docs/compat.md` di frasi rese false (nessuna trovata); le prove testuali in `task-8e-prove/` (le tre immagini non le ho aperte).
