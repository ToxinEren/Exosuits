# Task 4 — Le mani, e il braccio del pilota: rapporto

**Stato: finito.** Clone `<scratchpad>/m4e1/cloni/mani`, ramo `m4e-mani`, BASE
`f3abfe8cb252e2a02f7b61d8af573801d13c4589`, tre commit, non spinti:

| Commit | |
|---|---|
| `0cfc133` | client: le mani scendono entrando nel telaio e mentre R conta |
| `b924c88` | client: il braccio del pilota si spegne solo con il suo pezzo e il torso |
| `2aac9c2` | tools: la finestra delle mani finisce prima dei 200 ms dall'ingresso |

Prove in `task-4-prove/`; corse intere e film in `<scratchpad>/m4e1/t4/corse/`.

## Che cosa c'e'

**Le mani.** `client/SuitHands` chiama `itemUsed` sulle due mani di `gameRenderer.itemInHandRenderer` a
`CLIENT_POST`, se `down(sinceEntry, CellSwapKey.counting())`; si registra subito dopo `CellSwapKey`. `CellSwapKey` tiene il
booleano del passo appena calcolato (vero solo con `SHOW_PROGRESS`; falso senza giocatore e all'uscita dal mondo).
`FirstPersonArm.onHandPrepared` torna false, dopo il controllo della vista, finche' `gameHand`. Campo e metodo del gioco
hanno la stessa firma nei quattro jar, e il gioco rialza la mano allo stesso modo (javap). **Con le mani giu' non resta
nemmeno una riga**, ne' con il telaio di oggi ne' con il pesante: il ripiego di §23.8 non serve.

**Il braccio del pilota.** `PilotPose.hiddenParts`: nel telaio di oggi un braccio si spegne solo con il suo pezzo e il torso.
In `PilotPoseTest` cambiano le quattro righe nominate dal piano e nient'altro, piu' `armNeedsItsPieceAndTheTorso`, che ha
anche un pezzo rotto: con quelle quattro righe nessun'altra prova diceva piu' che un braccio rotto copre.

**La misura e la sequenza.** `film.py mani`, con il suo `.csv` e i suoi casi nel `--selftest`; `m4e_shots.sh`, esecuzione
`oggi`, in fondo: torna la prima persona con l'interfaccia, poi `mani-ingresso`, `mani-riposo`, `mani-r`, e sul server la
cella cambiata. I controlli passano da 26 a 28. Un pixel e' del braccio se `verde <= max(rosso, blu)`, pari compreso: e' la
lettura che rida' i numeri del piano, 45 442 e 18 075 (anche con la pelle di `Comparsa`).

**Documenti**: `docs/compat.md` (init, `FirstPersonArm`, `CellSwapKey`, `SuitHands`, `hiddenParts`), `tools/client/README.md`,
le due checklist del brief; delle righe della proposta §9 su mani e pilota, il design M3 (braccia del pilota, cambio cella) e
`docs/arte/README.md` (le spalle del pilota, da ±3,6; 22,6 a ±3,0; 22,8). Il vincolo generale da' i design e `docs/arte/` al
Task 8: ho letto l'elenco dei file del mio task come l'eccezione.

## Dove ho deciso io

1. **L'ingresso si filma da tre blocchi** (0,5 -60 -2,5), non da 1,3 come gli altri: da li' il telaio dipinto metteva 45 917
   pixel nel riquadro del braccio, e `prima` sarebbe passato anche senza nessuna mano. Da tre blocchi `prima` e' la mano, 18 075.
2. **Il clic un secondo dopo l'inizio della ripresa.** Con il clic subito, in 6 film su 8 la mano era gia' sparita nel primo
   fotogramma senza telaio; aspettando, in 1 su 29.
3. **La finestra dell'ingresso e' [100, 200): 200 escluso.** Il piano dice "fra 100 e 200 ms". Con il codice giusto
   `mani-ingresso` ha dato `giu=111` su 1.20.1-fabric (e 246 in una corsa di prova con il clic subito), sempre nel fotogramma a
   200 ms esatti. Non era la mod: il gioco rialza la mano 250 ms dopo il primo tick dell'ingresso, e il primo fotogramma senza
   telaio puo' essere gia' di quasi un tick dopo, quindi 200 e' proprio il limite. I numeri sono quelli del piano, cambia solo
   l'estremo. Nei 38 ingressi filmati con il codice giusto il braccio ricompare fra 200 e 300 ms, e la misura finale da'
   `giu=0` in tutti (`step3-tutti-gli-ingressi.txt`). **Il margine a destra resta un fotogramma del client**: se una corsa
   finale desse pochi pixel a 183 ms, sarebbe un client in ritardo, non la mod (il `.csv` dice a che istante).
4. **Una soglia in piu'**, `REST_MIN` 22 720, la meta' di 45 442, su `riposo`: senza, uno scatto sbagliato farebbe passare
   tutto; il braccio del gioco non la passa.

## TDD

**JUnit** (`step1-4-rosso-junit.txt`, `step2-4-verde-junit.txt`),
`./gradlew --console=plain :1.21.1-neoforge:test --tests '*SuitHandsTest' --tests '*PilotPoseTest'`:

- Rosso: `18 tests completed, 6 failed`. Con i metodi di `SuitHands` vuoti, atteso perche' tornano false:
  `down at tick 0.0 ==> expected: <true> but was: <false>`, `down while counting, at tick 0.0 ==> ...`,
  `the hand of the game goes down in the first tick ==> ...`. Con il `PilotPose` di prima, atteso perche' bastava il pezzo:
  `standard frame with only the right arm ==> expected: <[LEGS]> but was: <[RIGHT_ARM, LEGS]>`, e le due prove con le quattro
  righe cambiate, `expected: <[LEGS]> but was: <[LEFT_ARM, LEGS]>`.
- Verde: con le mani, i 3 di `SuitHandsTest`; con il pilota, tutti e 18.

**I due film** (`step3-film-rossi.txt`, `step3-controlli-sui-rossi.txt`, `striscia-*.jpg`), 1.21.1-neoforge:

| | `mani-ingresso` | `mani-r` |
|---|---|---|
| codice di prima | **KO** `prima=18075 giu=44298 su=45439` | **KO** `prima=45442 giu=45442 su=45442` |
| `counting()` uguale al tasto giu' | ok `giu=0 su=45439` | **KO** `prima=45442 giu=0 su=0` |
| codice giusto | ok `prima=18075 giu=0 su=45440` | ok `prima=45442 giu=0 su=45442` |

I KO sono quelli della sequenza vera, rifatta con `M4E_SOLO_CONTROLLI=1` mettendo i film rossi al posto dei suoi: cadono solo
quelli. Il difetto apposta e' tolto (e' nel solo albero di lavoro di quella corsa, mai in un commit).

**Il `--selftest` di `film.py`** (`step3-difetti-film.txt`): 54 difetti messi apposta nella misura, uno alla volta (ogni lato
dei tre riquadri, ogni istante dai due lati, i due colori, ogni controllo tolto). Al primo giro, di 36, ne passavano sei: i
riquadri si provavano con le costanti del codice, e due limiti con un caso solo. Ora ognuno fa fallire il selftest.

## Nel client vero

- **`m4e_shots.sh` intera, 1.21.1-neoforge**: `OK`, 28 controlli su 28, dodici ingressi e dodici uscite puliti, 345 s
  (`step3-m4e-1.21.1-neoforge.txt`; i controlli rifatti con l'ultima forma di `film.py`: 28 su 28).
- **`m4e_shots.sh` intera, 1.20.1-fabric**, sull'ultimo commit: `OK`, 28 su 28, 343 s (`step3-m4e-1.20.1-fabric.txt`;
  `mani-ingresso prima=18075 giu=0 su=45439`, `mani-r prima=45442 giu=0 su=45442`).
- **Fuori dalla sequenza, una volta**: i due film con il **pesante** su 1.21.1-neoforge (`giu=0 su=23889 riposo=23893`, `giu=0
  su=23893`); un ingresso con una **torcia nell'altra mano**, che scende una volta e risale (`striscia-torcia.jpg`); **R
  lasciato a meta'**: le mani risalgono e la cella resta quella.
- **`m3b_shots.sh`, 1.20.1-fabric**: `OK`. Guardati a grandezza intera `09-dentro-davanti` e `10-uscita-tasto-tenuto`: nella
  finestra del petto, fra le sbarre, ci sono tutte e due le braccia del pilota; nel riferimento di oggi manca il destro
  (`m3b-petto-prima-dopo.png`, sopra il riferimento, sotto la corsa). Nessuna immagine di `docs/test-in-gioco/` sostituita.
- Nel primo tick la mano, oltre a scendere, scivola verso destra: e' il gioco, che la fa ondeggiare quando la visuale si gira
  di colpo di 180 gradi. C'era gia', con il braccio della tuta.

## Fine task, su `2aac9c2` (`step5-fine-task.txt`)

- build e `collectJar` delle quattro varianti: `BUILD SUCCESSFUL`; JUnit **600** su ognuna, 0 falliti.
- `bash tools/run_gametests.sh`: `OK 1.20.1-forge: 369 test obbligatori passati, nessun avviso fuori elenco`, e le stesse righe
  per 1.20.1-fabric, 1.21.1-fabric e 1.21.1-neoforge.
- `OK sources`, `OK jars`, `OK data`, `OK art`, `OK arm_measure`, `OK passi`, `OK measure_lib`, `OK suit_reference: 49 casi`,
  `OK film`.
- `git diff origin/main` sulle risorse e `git diff f3abfe8` su `tools/log_allowlist.txt` e `graphify-out/`: vuoti.

## File cambiati

`client/SuitHands.java` e `client/SuitHandsTest.java` nuovi; `client/CellSwapKey.java`, `client/FirstPersonArm.java`,
`client/RedstoneExoframesClient.java`, `client/PilotPose.java`, `client/PilotPoseTest.java`; `tools/client/film.py`,
`tools/client/m4e_shots.sh`, `tools/client/README.md`; `docs/compat.md`, `docs/arte/README.md`, il design M3, `m3c-giocarci.md`,
`m3d-braccio.md`.

## Autorevisione

Riletto tutto il diff. Trovato e corretto: la finestra di sopra; le prove di `film.py` che usavano le costanti del codice; il
Javadoc di classe di `FirstPersonArm`, che diceva "dovunque" senza il primo tick; i nomi di due variabili.

## Da sapere

- **Il grafo e' indietro**: mancano `EntryClock`, `SuitMotionPacket`, `SuitHands`.
- **Un avanzo di altri**: `tools/client/m3b_shots.sh:18-20` dice ancora che `06-entrato-subito` puo' mostrare il giocatore senza
  tuta perche' gli slot arrivano al tick dopo. Dalla 4e-1 non e' piu' vero; il file non e' nel mio elenco.
- I film della sequenza sono ora 1,2 GB per variante.
