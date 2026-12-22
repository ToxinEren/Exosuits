### Spec Compliance

- ✅ Conforme (Task 6, 69bb99d..a02680d, tre commit, 13 file, tutti nella lista del brief con lo Step 6; `graphify-out/`
  assente dal diff). Verificato, punto per punto:
  - **Step 1-3, i JUnit e il codice.** `PilotPoseTest.heavyGripFallsInsideTheHeavyHand` (`PilotPoseTest.java:203`):
    12 cubi al taglio 14,25, il punto (-6,75; 12; -1,25) in un solo cubo ad almeno 0,25 da ogni faccia, lo specchio, la
    terna del pacchetto (-7,125; 12; -2) in nessun cubo; `heavyHandShiftUsesTheHeavyScaleAndRaise` (`:160`): (-10, -8,
    0) e (-10, -1,6, 0). `FirstPersonArmTest` `:53` (il palmo (-+2,125; 8,875; -0,125) dalla geometria generata e alla
    lettera) e `:71` ((+-1,7625; -3,5375; 0,1625); a K 1,3 il palmo cade sulla mano del gioco base;
    `pivotShiftPx(BuildLook.STANDARD, ...)` uguale al bit a `pivotShiftPx(..., 1.3f, 4.5f)`, `:79`).
    `HudLayoutTest.groupAvoidsTheHeavyArm` (`HudLayoutTest.java:129`, 95 e 85 a `:74-75`, `arm` con i due numeri).
    `SuitRendererImplTest` nuovo, nel package del renderer, con i tre casi del brief, il metodo vero, il renderer da
    `Unsafe`, `head` e `build` per riflessione, senza direttive e senza `RenderUtil(s)`. Le forme del brief:
    `PilotPose.java:125`, `:185`, `:206`, `:224`; `FirstPersonArm.java:157`, `:187`, la scala `look.armScale()` in
    `onHandPrepared` (`:238` e seguenti); `SuitRendererImpl.java:176-184` (super, poi con un limite finito la rotX
    dell'osso `head` non sotto -limite; il modello di base non si tocca). Le forme di oggi delegano con
    `BuildLook.STANDARD`: stesse espressioni, stesse costanti. 466 -> 474 (+2, +2, +1, +3); RED a 16 errori di
    compilazione e GREEN in `task-6-prove/tdd/`; la mutazione "solo super" fa fallire solo il caso dei 60 gradi
    (`mutazione-solo-super.txt`).
  - **Punto 5 dell'incarico (DEC-23).** `onBeforeHand` e `onAfterHand` prendono la tabella da
    `SuitLayer.suitView(player).build()` (`PilotPose.java:272`, `:284`), `onHandPrepared` da `view.build()`
    (`FirstPersonArm.java:238`), il renderer dalla sua corporatura (`SuitRendererImpl.java:178`). Nessun file di
    `mixin/` nel diff, nessun evento nuovo.
  - **Punto 3.** Il testo del log a `SuitRendererImpl.java:159`; `SuitModel` e i tre switch non toccati.
  - **Step 4.** I passi 9-12 della A e la B sono quelli del brief alla lettera (`m4p1_shots.sh:372-394`, `:400-405`),
    salvo il `$F1` dopo il pilota (sotto, scelta 2); sette controlli con le soglie misurate e il valore accanto
    (`CONTROL_MIN` `:286`, `MAP_MIN_HALF` `:296`, `ARM_RECT` `:302`, `MIRROR_TOL` `:307`), `ROW_TOL` 2 invariato; la
    frase della deviazione da design §6.1 fra cio' che non si prova (`:171-174`); la B parte solo dopo una A riuscita
    (`:431`); con `M4P1_SOLO_CONTROLLI=1` un `log-check.txt` che manca e' un problema per la A e per la B (`:436-444`);
    nessun controllo `mosso`. Ogni controllo nuovo ha un negativo provato su una copia degli scatti
    (`task-6-prove/client/dopo-step6/negativi-1.21.1-neoforge.txt`: `controllo` 0 pixel, `criteri` barra 804, `nudo`
    21863 magenta, `solo-tuta` 18075 su 18075, `mappa` 0 a sinistra, `mancino-controllo` riquadro a destra, `mancino`
    HUD 8480).
  - **Step 5 e punto 2.** Le quattro varianti `OK`, A e B con `log-check.txt` di 0 byte
    (`task-6-prove/client/dopo-step6/*/log-check-{A,B}.txt`); su 1.21.1-neoforge il riquadro "da misurare" e poi
    `M4P1_SOLO_CONTROLLI=1` -> `OK` (`solo-controlli.txt`); le misure del braccio, della mappa e del mancino uguali al
    pixel sulle quattro (righe di `esecuzione.txt`). I valori del pilota delle due Fabric accanto a `WINDOW_RECT`,
    `TORSO_MAX` e `WORN_RECT` (`m4p1_shots.sh:271-272`, `:279-280`, `:244-245`) e nelle righe `finestra`, `torso`,
    `indossato` del README (`tools/client/README.md:245`, `:246`, `:243`), uguali alle righe di `esecuzione.txt`;
    nessuna soglia allentata. `m3d_shots.sh` 14 ok sulle quattro, con `286x205+674+335` e `260x205+700+335` come in
    design §10.4 (`task-6-prove/m3d/`).
  - **Step 6 e la decisione di chi coordina.** Ho confrontato il JSON a 69bb99d e ad a02680d: cambiano solo le 24 ossa
    `piece(Right|Left)Arm_s[0-3]_(p1|p2|n)`; nessun cubo sopra il gomito (y >= 17,75) cambia in nessuna delle 24;
    `frameRightArm` e `frameLeftArm` identici; il cubo piu' sottile e' 0,25; davanti, sotto il gomito, n -2, p1 -1,95,
    p2 -1,75 (`heavy_placeholder.py:126`, `:133-137`, `:260`); p2 da 15 a 13 scatole per stato. `barra` 0 e riquadro
    dalla colonna 670 sulle quattro varianti, come il nudo; nella proiezione la colonna piu' a sinistra e' del pollice
    del telaio, p1 comincia 4 colonne piu' a destra (`proiezione-dopo.txt`). `coplanar.py` uguale prima e dopo;
    `exposed.py` e `visible.py` cambiano solo la coppia del gradino del gomito (`task-6-prove/coplanari/`). Gli scatti a
    due colori su 1.21.1-neoforge e 1.20.1-forge, ingranditi 16 volte: confini netti, nessuna striscia (guardato
    `braccio-bicolore-1.21.1-neoforge-x16.png`). Il test: `SHRUNK_FRONT` per nome, con il perche' e design §10.4
    (`HeavyPlaceholderGeometryTest.java:174-180`), che vuole il valore esatto -2 (`:371-373`); il predicato del
    riempimento con i tre davanti (`:158-168`, `:649`); i tre ritocchi: (a) `heavy_placeholder.py:291-294`, (b)
    `insetEnvelope` nella griglia (`HeavyPlaceholderGeometryTest.java:561`, `:629`), (c) nessuna riga oltre 120
    caratteri nel test (contate in caratteri; nei file di codice toccati resta solo `PilotPose.java:51`, gia' lunga a
    BASE). RED 2
    su 9 sulla geometria di prima (`red-segnaposto.txt`). `HudLayoutTest` tiene 95 e 85: braccio armato da 670 e da 370.
  - **Step 7.** 474 JUnit e 295 test in mondo per variante, `OK sources`, `OK jars`, `OK data`, `OK art`,
    `OK arm_measure`, `OK passi` (`task-6-prove/fine/`); build senza avvisi; uscite dei test pulite.
  - **Le tre scelte dell'implementatore di prima, controllate e giuste.** (1) `WORN_RECT`: ho misurato
    `indossato-pesante-prima-del-limite.png` -> `289x303+335+220` e `indossato-pesante.png` -> `288x308+336+215`, con
    278 pixel magenta nelle righe 215-219, colonne 451-508, cioe' l'elmo: e' l'effetto del limite, e il controllo
    diventa piu' stretto, non piu' largo (Punti di forza). (2) Nessun `$F1` in piu': prima del passo 9 `steps_a` ha
    quattro `$F1` e nove `$F5` (`m4p1_shots.sh:325`, `:347-348`, `:363`, `:369`, `:371`), quindi interfaccia visibile e
    prima persona, come provano i 18075 pixel di `controllo`; il passo 11 ne ha due e sei (`:387-390`) e la A finisce
    in prima persona con l'interfaccia visibile. (3) `PilotPose.applies` tolto: a BASE lo chiamavano solo `onBeforeHand`
    e `onAfterHand` (il grafo del codice e la ricerca nel testo concordano; nessun riferimento in `src/`, `tools/`,
    `docs/compat.md`), e `SuitLayer.wearsSuit(p)` e' per definizione `suitView(p) != null` (`SuitLayer.java:65-66`):
    la condizione dei due punti d'ingresso resta la stessa.
  - **Deviazione giustificata, non un problema:** `solo-tuta` con `uguali base-prima braccio-pesante base-senza`
    (`m4p1_shots.sh:635`) e' l'ordine di `m3d_shots.sh:278`, l'unico in cui la "sagoma" e' quella del braccio del
    gioco, come vuole la soglia del brief.
- ⚠️ Non verificabile dal diff, per chi coordina:
  - **Design §4.5 e §11** (righe 318-341, fuori dal diff): lo spazio dei pezzi dell'avambraccio e' ora z -2..2, con i
    davanti n -2, p1 -1,95, p2 -1,75; il gradino del gomito telaio/p1 (riga 330) cresce da 0,891 a 1,781 px² esposti e
    da 3,875 a 5,388 visibili senza torso, per braccio; le due lastre di p2 davanti al polso non ci sono piu', e in
    prima persona la faccia davanti del polso del telaio si vede come una striscia grigia; n e p2 si toccano ora sul
    piano z -1,75 con normali opposte (il dietro di n sul davanti di p2, x -9,45..-7, y 14,75..15,5), un contatto
    chiuso fra due volumi che `coplanar.py`, che guarda solo le facce con la stessa normale, non elenca. La frase della
    riga 339 ("non è più grosso") vale solo per il bordo verso la barra (Minor 2).
  - **L'oggetto nel pugno nel client vero.** Sul segnaposto `pugno-retro` non mostra l'oggetto (il busto pieno copre
    il pugno), `pugno-fronte` lo mostra tagliato dal bordo in basso, `pugno-tre-quarti` un pezzo scuro (guardati i tre
    di 1.21.1-neoforge dopo lo Step 6). L'impugnatura la provano i JUnit e una vista parziale: da guardare nella
    checklist del PC e di nuovo con la grafica vera (4p-3).
  - Il grafo in `graphify-out/` e' indietro rispetto al codice (lo aggiorna chi coordina).

### Strengths

- La strada 1 e' fatta come la decisione la chiede e provata a tre livelli: il generatore cambia solo il davanti delle
  scatole sotto il gomito (`FOREARM_FRONTS`, `heavy_placeholder.py:133-137`, con la scala n, p1, p2 dell'ordine del
  pacchetto); il test la fissa al valore (`SHRUNK_FRONT` vuole -2 esatto, il predicato esatto vuole i tre davanti, e
  due davanti uguali o un altro valore lo fanno fallire); il client vero la conferma (barra 0 e colonna 670 come il
  nudo sulle quattro varianti, lo scatto a due colori). La proiezione, validata prima sul braccio del gioco e sul
  pesante misurato, ha fatto scegliere i numeri senza tentativi nel client.
- `SuitRendererImplTest` chiama il metodo vero, e la mutazione mostra che fallisce se il limite si dimentica; passa sulle
  due versioni della libreria e del gioco. In piu' la cima di `indossato` salita da 220 a 215 nelle sole colonne
  dell'elmo e' una conferma indipendente, nel client vero e sulle quattro varianti, che il limite arriva al disegno: con
  `ROW_TOL` 2 una testa senza limite tornerebbe a 220 e `indossato` fallirebbe.
- Ogni controllo nuovo ha il suo negativo, fatto su una copia degli scatti con un'immagine sbagliata ma plausibile, e
  `criteri` e' stato fatto fallire con gli scatti veri del segnaposto di prima (barra 804).
- Il telaio di oggi resta com'e': espressioni e costanti uguali, `pivotShiftPx(STANDARD)` uguale al bit, `m3d_shots.sh`
  14 su 14 con le misure di design §10.4.
- Il rapporto non nasconde nulla: la larghezza 249 contro 231, le lastre sparite al polso, il pugno coperto da dietro,
  la crescita della coppia del gomito, con le misure prima e dopo.

### Issues

#### Critical (Must Fix)

Nessuno.

#### Important (Should Fix)

1. **Copia alla lettera degli aiuti e dei controlli del braccio di `m3d_shots.sh` (imposta dal piano).**
   I corpi di `criteria_bc`, `lower_right`, `lower_left` e `not_base_arm` (`tools/client/m4p1_shots.sh:487-497`,
   `:502-504`) sono uguali al byte a quelli di `tools/client/m3d_shots.sh:238-248`, `:252-254` (`diff` vuoto, funzione
   per funzione), e le stringhe `CRITERIA`, `RIGHT` e `SAME` sono le stesse (`m4p1_shots.sh:498-499`, `:505`;
   `m3d_shots.sh:249-250`, `:255`); i blocchi `controllo`, `nudo`, `solo-tuta`, `mappa` e `mancino-controllo`
   (`m4p1_shots.sh:603-654`) sono quasi alla lettera quelli di `m3d_shots.sh:260-265`, `:278-288`, `:295-300`,
   `:333-339`, salvo `$out/` per `$a/`, `CONTROL_MIN` per `CONTROL_MIN_PIXEL` e `destra` in `nudo`. `criteria_bc` e' la
   regola (b) e (c) di design M3 §13:
   con due copie un cambio della regola (i rettangoli, la copertura) va fatto due volte, e le due sequenze possono
   divergere senza che nulla se ne accorga. Il posto degli aiuti comuni c'e' gia': `tools/client/measure_lib.sh`, che
   il README presenta come cio' che "una sequenza nuova che misura scatti carica allo stesso modo". L'implementatore non
   poteva usarlo: `measure_lib.sh` e `m3d_shots.sh` non sono nella lista dei file, e il brief dice "i controlli di
   `m3d_shots.sh`, con i suoi aiuti". Correzione: spostare i quattro aiuti (con `CRITERIA`, `RIGHT`, `LEFT`, `SAME`) in
   `measure_lib.sh` e toglierli dalle due sequenze (`m3d_shots.sh` deve dare ancora 14 ok, `m4p1_shots.sh` con
   `M4P1_SOLO_CONTROLLI=1` ancora `OK` sulle cartelle che ci sono); serve che chi coordina allarghi la lista dei file,
   oppure che accetti la copia per iscritto.

#### Minor (Nice to Have)

1. **"Non prova la testa" non e' piu' vero.** `tools/client/m4p1_shots.sh:174-176` e `tools/client/README.md:257`
   dicono che la sequenza non prova la testa della tuta del pesante; con la cima di `WORN_RECT` a 215 e `ROW_TOL` 2,
   una testa senza limite (cima 220, misurata sullo scatto di prima del limite) fa fallire `indossato`. Scriverlo fra
   cio' che `indossato` rifiuta (`m4p1_shots.sh:99-100`, `README.md:243`) e precisare la frase: la sequenza vede il
   limite a 36 gradi, la prova a 60 resta del JUnit.
2. **"Non e' piu' grosso" nel Javadoc del test.** `HeavyPlaceholderGeometryTest.java:471-476`
   (`forearmIsNoWiderThanTheRealOne`) dice "cosi' il braccio in prima persona non e' piu' grosso"; misurato: 249x170
   contro 231x170 della geometria vera, uguale solo il bordo verso la barra (colonna 670). Chi coordina dava questa
   frase fra le ragioni della strada 1 ("la rende di nuovo vera"): e' vera a meta'. Il Javadoc va allineato a cio' che
   chi coordina scrivera' in design §4.5 (riga 339).
3. **`criteri`: il rifiuto scritto nel commento di testa non e' quello provato.** `m4p1_shots.sh:128-130` scrive solo
   "Rifiuta il braccio del pesante con i numeri di oggi", che nessuna esecuzione ha provato; il negativo provato (gli
   scatti del segnaposto con le scatole piene: barra 804, `261x170+658+370`) e' solo nel README (`README.md:248`).
   Aggiungerlo al commento e segnare l'altro `[stima]`, come le altre stime dello script, o provarlo.
4. **Un confronto che non puo' fallire.** `PilotPoseTest.java:163-169` confronta `handShiftPx(x, y, z)` con
   `handShiftPx(BuildLook.STANDARD, x, y, z)`, ma la prima ora chiama la seconda (`PilotPose.java:112-113`): il ciclo e'
   tautologico, e il Javadoc (`PilotPoseTest.java:155-157`, "al bit") e il rapporto ("lo prova") dicono piu' di quanto
   provi. I numeri del telaio di oggi restano coperti dai test di prima (tolleranza 1e-4). Correzione: confrontare con
   la formula di oggi scritta con `SuitScale.S` e `SuitScale.PILOT_RAISE_PX`, o togliere il ciclo e la frase. In parte
   indotto dal brief, che chiede insieme il confronto e la delega.
5. **Due forme pubbliche senza chiamanti.** `PilotPose.beforeHandTransform(PoseStack, ModelPart)` (`PilotPose.java:177`)
   e `afterHandTransform(PoseStack, boolean)` (`:214`) non le chiama piu' nessuno (ne' il codice, ne' i test, ne' i
   mixin); le tiene il piano ("le forme di oggi senza tabella restano"), mentre `applies`, nella stessa situazione, e'
   stato tolto. Decide chi coordina: toglierle o dire perche' restano.
6. **Conti della sagoma di prima dello Step 6.** `m4p1_shots.sh:231-233` e `README.md:242` danno, "con il segnaposto
   intero", 25846 pixel su 1.21.1-neoforge e 25842 su 1.20.1-forge; dopo lo Step 6 le quattro varianti misurano 25822,
   25818, 25818 e 25822 (`dopo-step6/*/esecuzione.txt`, riga `sagoma`). Il riquadro e' lo stesso e il controllo non
   legge il conto: e' vecchio solo il valore accanto.
7. **Messaggi delle asserzioni in italiano nelle istruzioni riscritte.** `PilotPoseTest.java:190` ("impugnatura di ...
   fuori dalla mano", in un'asserzione riscritta), `:260` ("risorsa assente: "), `FirstPersonArmTest.java:168` ("mano di
   ... non trovata in "): testi di prima, ma in righe che questo task ha riscritto, e la regola li vuole in inglese.

### Assessment

**Task quality:** Needs fixes

**Reasoning:** Il codice, la geometria stretta, i test e le prove nel client vero fanno cio' che il brief e la decisione
di chi coordina chiedono, e il telaio di oggi resta identico; l'unico Important e' la copia alla lettera degli aiuti di
`m3d_shots.sh`, imposta dalla lista dei file del piano, che si chiude spostandoli in `measure_lib.sh` (un file fuori
lista) o accettandola per iscritto.
