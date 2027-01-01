### Spec Compliance

- ✅ Spec compliant. Verificato sul diff (15 file, tutti quelli dell'elenco piu' quelli della misura):
  - Mani: `SuitHands.java:46-62` (`down` = conto o `sinceEntry < 5`, `itemUsed` sulle due mani a `CLIENT_POST`), registrato dopo `CellSwapKey`; `FirstPersonArm.java:228` (mano del gioco solo con `sinceEntry < 1`); `CellSwapKey.java:64-71` (`counting` vero solo con `SHOW_PROGRESS`).
  - Le mani risalgono sempre: controllato `ExitHold.tick` (rischio nominato: passo diverso da `SHOW_PROGRESS` a meta' conto, o `SHOW_PROGRESS` che resta). Da' `SHOW_PROGRESS` a ogni tick in cui conta; R lasciato, schermata aperta (anche quella di morte), V giu', oltre la fine danno altro; senza giocatore e all'uscita dal mondo `counting` e' falso (`CellSwapKey.java:49, 64`). L'ingresso finisce da se' dopo cinque tick.
  - Senza tuta nulla cambia: senza annuncio `sinceEntry` e' infinito, il conto vuole la tuta, e `view == null` esce per primo in `onHandPrepared`.
  - Braccio del pilota: `PilotPose.java:91-105`, solo il ramo `STANDARD`; il pesante e' invariato. In `PilotPoseTest` cambiano solo le quattro righe nominate, piu' `armNeedsItsPieceAndTheTorso`. In `m3b-petto-prima-dopo.png` (guardato) nella corsa ci sono le due braccia.
  - Scelte elencate in "Dove ho deciso io": nessuna nasconde un difetto. La finestra `[100, 200)` vede ancora una risalita anticipata, e i cinque tick sono fissati da `SuitHandsTest`; `REST_MIN` 22720 e' la meta' di 45442 arrotondata alla decina; i tre blocchi fanno di `prima` la sola mano (18075).
  - `film.py mani`: riquadri `290x300+670+240`, 40x40 al centro, `300x20+330+394` corretti; colore `verde <= max(rosso, blu)`; istanti presi dai pts e non dai numeri; una misura fallita da' `val` = -1 e il controllo cade (`m4e_shots.sh:249-258`). Rossi visti e riportati (`step3-controlli-sui-rossi.txt`: codice di prima, e `counting` uguale al tasto). La cella cambiata e' controllata sul server con `execute if` (`m4e_shots.sh:184-185`).
  - Documenti: le due checklist del brief, le due righe del design M3, `docs/arte/README.md` (±3,0; 22,8, come la proposta §9), `docs/compat.md`, `tools/client/README.md`; `tools/README.md` e' generico e resta vero. Nulla sotto `src/main/resources*`, `graphify-out/`, `docs/memoria/`, `tools/log_allowlist.txt`.
  - Evidenze lette: rosso JUnit con i messaggi attesi; fine task su `2aac9c2` con 600 JUnit e 369 test in mondo per variante, `OK` di tutti i controlli, nessun avviso.
- ⚠️ Cannot verify from diff:
  - I film delle mani sono girati solo su 1.21.1-neoforge e 1.20.1-fabric: 1.20.1-forge e 1.21.1-fabric vanno nel task delle quattro varianti.
  - Pesante, torcia nell'altra mano e R lasciato a meta' sono corse singole fuori sequenza; schermata aperta, morte e uscita dal mondo mentre R conta sono verificati solo leggendo il codice.
  - Fuori da questo diff: `tools/client/m3b_shots.sh:18-20` dice ancora che gli slot dell'armatura arrivano al tick dopo, non piu' vero; va assegnato a chi tocca il task che lo ha reso falso, o al task dei documenti.

### Strengths

- `SuitHands` e' minimo, con le due regole in funzioni pure e nessun conto proprio; nessun disegno, mixin o pacchetto nuovo.
- La misura rifiuta di misurare quando non puo' dire nulla (niente braccio nello scatto, niente telaio all'inizio, niente percentuale, film corto), e il `--selftest` prova riquadri e limiti con numeri scritti li', non con le costanti del codice.
- La striscia `striscia-verde-ingresso.jpg` (guardata) mostra la mano del gioco che scende nel primo tick e poi il braccio della tuta che sale.

### Issues

#### Critical (Must Fix)
Nessuno.

#### Important (Should Fix)
Nessuno.

#### Minor (Nice to Have)

1. `FirstPersonArm.java:228`: nessuna prova copre l'uso di `gameHand`. `SuitHandsTest.java:35-38` prova la sola funzione; nel film, togliendo la condizione, il braccio della tuta comparirebbe di colpo e scenderebbe nei primi 50 ms, mentre `giu` guarda da 100 ms (`film.py:215`) e `prima` e' misurato un secondo prima del clic: tutti i controlli resterebbero verdi (ragionato sul codice, non eseguito). E' una delle cose che contano del task ("la mano del gioco solo nel primo tick") e la frase "Rifiuta il braccio della tuta che compare di colpo" (`m4e_shots.sh`, commento di testa; `tools/client/README.md`) promette piu' di cio' che la misura fa per questo difetto. Rimedio: in `ingresso`, nei fotogrammi fra la scomparsa del telaio e +50 ms, zero pixel magenta nel riquadro del braccio (il braccio della tuta e' dipinto, la mano no), visto rosso togliendo la condizione; oppure correggere la frase.
2. `film.py:215`: il margine destro della finestra e' un fotogramma del client. Nelle corse riportate il braccio ricompare gia' a 200 ms esatti (111 pixel, `step3-tutti-gli-ingressi.txt`): un fotogramma in ritardo a 183 ms farebbe cadere `mani-ingresso` con la mod giusta. L'implementatore lo dichiara; se cade nella corsa delle quattro varianti, si guarda il `.csv` prima di toccare il codice.

### Assessment

**Task quality:** Approved

**Reasoning:** Il codice fa cio' che il design chiede, i casi di risalita reggono alla lettura e le misure guardano riquadro, colore e istante giusti con rossi documentati. Restano un buco di copertura sul primo tick e un margine stretto nella finestra dell'ingresso, nessuno dei due un difetto della mod.
