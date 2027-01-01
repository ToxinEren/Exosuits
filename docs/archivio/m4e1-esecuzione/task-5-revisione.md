### Spec Compliance

- ✅ Conforme. `Room` si sceglie una volta in `unmount`, con `FrameEntry.eyesInside` sullo stato letto in quel clic (`FrameInteractions.java`, hunk di `unmount`: `inside` / `room`), e arriva all'armatura custodita, al pezzo della fascia, alla cella e al primo pezzo rimasto; il telaio va con `give(player, item)`; la stazione e le firme corte restano `ANY_SLOT`; i 200 tick si mettono in un punto solo, solo con `NOT_THE_HAND` (`Handouts.java:30,82`), da fuori restano 40 (`Handouts.java:102`). Javadoc di `FrameAttributes` corretto. I file del brief hanno tutti il loro hunk; risorse, `docs/memoria/` e `graphify-out/` non compaiono. Il brief chiede tre test: ci sono, con le due corporature.
- ⚠️ Non verificabile dal diff:
  - `README.md:11` dice ancora "servono otto posti liberi nell'inventario, mano compresa": ora è falso; per i vincoli è del Task 8, chi coordina lo tenga in conto.
  - Il design M4 §23.3 sul ramo di chi coordina riporta i dieci secondi (controllato: riga 1370 del design M4, coincide con il codice).
  - I due casi e i passi a clic lenti di `docs/compat.md` vengono da simulazioni non committate (`task-5-prove/`, `modello.txt`), non da test.

### Strengths

- Il rimedio è piccolo e in un posto solo: un enum, un parametro, un ritardo; le firme di prima restano e nessun altro chiamante di `Handouts.give` cambia comportamento (controllati con una ricerca tutti i chiamanti fuori dai test).
- Nulla si duplica né si perde nel passaggio: `give` lavora su una copia e lascia a terra solo il resto; il registro si aggiorna prima della consegna, come prima.
- `assertComesApartSparingTheHand` è severo: mano e conto dopo ogni clic, ogni oggetto una volta sola con i suoi dati (una durata diversa per pezzo), posizione ai piedi, resto dell'inventario intatto.
- `assertPickedUpAsThrown` fissa i 40 tick da fuori al tick esatto, cosa che prima nessun test faceva.
- Rosso documentato e messaggi presenti nelle prove; fine task pulita (589 JUnit e 358 test in mondo per variante, nessun avviso).

### Issues

#### Critical (Must Fix)

Nessuno.

#### Important (Should Fix)

- `HeavyFrameGameTests.java:1354-1357` (con `:169`) — nessun test fissa i 200 tick di ciò che cade da dentro. Nel giro più lento (un clic ogni 10 tick) fra il primo oggetto a terra e l'ultimo clic passano al più 80 tick: un ritardo di 90, di 100 o di 150 passa tutta la suite, e anche uno molto più lungo di 200 (nessun limite alto). La prova con il difetto "40 invece di 200" mostra solo che il ritardo supera la durata di quella sequenza. Il numero è il requisito aggiunto da chi coordina, e docs e design ne derivano "a un clic al secondo ci si sta", che nessun test copre (a quel passo, 160 tick, un ritardo di 100 fallirebbe in gioco). Rimedio: il gemello di `assertPickedUpAsThrown` per un clic da dentro (mano unica libera, vuotata, `tick` + `playerTouch` finché si raccoglie, `ticks == 200`), dentro `unmountFromInsideSparesTheHand`, senza aggiungere metodi; visto rosso con un ritardo di 100.

#### Minor (Nice to Have)

- `docs/compat.md:534` — "In sopravvivenza non si perde nulla": ciò che resta a terra sparisce dopo i 5 minuti di ogni oggetto del gioco. Prima da dentro non cadeva niente da solo; ora, con l'inventario pieno, dopo il telaio in mano restano ai piedi fino a dieci oggetti, armatura compresa. Basta dirlo: "nulla si perde subito: ciò che resta a terra dura i cinque minuti di ogni oggetto".
- `docs/compat.md:534` e `Handouts.java`, `Room.NOT_THE_HAND` — in creativa, con la sola mano libera, passati i dieci secondi il primo oggetto va in mano e gli altri calpestati si cancellano, armatura custodita compresa. La frase sulla creativa c'è ed è vera, ed è la regola del gioco: nessun cambio di codice; lo si segnala perché è una perdita possibile che da dentro prima non c'era.
- `docs/compat.md:531` — "Fa eccezione chi ha la tuta addosso e si ritrova in mano un pezzo dell'armatura custodita": a piedi il clic con un pezzo d'armatura è `PASS` e il gioco lo indossa solo se lo slot è libero (su 1.21.1 può scambiarlo con quello addosso, che resta in mano). Chi è a piedi con la propria armatura in quello slot è nello stesso caso. Dire "chi non può indossarlo (la tuta, o già un'armatura in quello slot)".

### Assessment

**Task quality:** Needs fixes

**Reasoning:** Il codice è corretto e fa ciò che è chiesto, senza perdite né duplicazioni in sopravvivenza. Manca però una prova che fissi il ritardo di 200 tick: un valore sbagliato fra 81 e infinito passerebbe tutti i test.

Controlli fuori dal diff, uno per rischio: chiamanti di `Handouts.give`, `unmountPiece`, `removeCell` (comportamento degli altri invariato); `FrameInteractions.java:90-172` (che cosa fa il clic con l'armatura in mano); `task-5-prove/` (messaggi rossi, fine task, modello); design M4 §23.3 nel checkout di chi coordina; `README.md:11`. Nessun test rifatto.
