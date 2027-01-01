# Revisione del Task 9, 4e-2: l'ingresso in un pacco solo

Pacchetto: `review-6e398ef..dfbc14c.diff`, letto per intero; sul ramo sono `9d6476c`, `e4823f3` e `6ee3e4f`, con lo stesso `src/` e lo stesso
`docs/compat.md`. Requisiti: design M4 §23.12 e `task-9-brief.md`. Prove: `task-9-report.md` e `task-9-prove/`.

**Esito: fa ciò che il design chiede, niente manca e niente è in più. Nessun Critico, nessun Importante, un Minore, raro, che può restare.
Il primo verdetto, «pronto per l'unione», resta valido.**

Segni: **[bytecode]** letto con `javap` nei quattro jar del gioco, o in quello che nomino; **[fonti]** letto nei sorgenti delle librerie di rete;
**[dedotto]** ragionato, non visto.

## Fa ciò che il design chiede

| §23.12 | Dove | Torna? |
|---|---|---|
| `Net.sendBundled(giocatore, id, messaggio, pacchetti)` | `NetImpl.java:116-135` | sì: il messaggio davanti, i pacchetti del gioco dietro |
| senza il canale partono solo i pacchetti del gioco | `NetImpl.java:120` | sì, ed è la sola guardia: `NetworkRegistry.checkPacket` di NeoForge guarda i messaggi sciolti e non apre i pacchi [bytecode] |
| `announce` con il telaio, a chi sta entro 160 blocchi | `SuitMotion.java:78-84` | sì, con lo stesso filtro di prima (`near`) |
| il pacco prima del teletrasporto | `FrameEntry.java:169-170` | sì; anche scendere da una barca, che viene prima, non manda posizioni [bytecode] |
| il giocatore locale al posto, sempre | `SuitMotion.java:148` | sì |
| `frame.discard()` resta; uscita e morte com'erano | `FrameEntry.java:172`, `232`, `258` | sì |
| le prove in mondo | `SuitMotionGameTests.java:112`, `372` | sì: i tre nello stesso pacco, in quell'ordine e senza altri, a chi entra e a chi guarda; il locale da una barca e da a piedi |
| la conta nel client vero | `task-9-prove/conta.txt` | sì: 0 fotogrammi in mezzo su 1 224 ingressi dei finti, e 0 sui 12 per variante di chi sta al client |
| i documenti | `docs/compat.md:45`, `566` | sì |

In più non c'è nulla: gli otto file del brief e basta.

## È costruito bene

- **Il difetto sparisce per costruzione**, non perché è più raro: `handleBundlePacket` è un compito solo, uguale nei quattro jar, e la coda del client
  si svuota fino in fondo prima dei tick e del disegno [bytecode].
- **Il gestore non conta sull'ordine**, ed è scritto dove serve (`Net`, `SuitMotion`, `compat.md`): è la sola cosa che cambia fra i quattro.
- **Una rete di sicurezza**: se un'altra mod facesse saltare una parte del pacco, il telaio lo toglie comunque `discard`, e gli slot tornano al tick
  dopo.
- I test leggono l'identità del pacco, non solo l'ordine; i cinque guasti messi apposta cadono tutti.

## Rilievi

### Critici

Nessuno.

### Importanti

Nessuno.

### Minori

**1. Su 1.21.1-fabric, chi entra e un attimo dopo cambia dimensione può finire, nel mondo nuovo, alle coordinate del telaio.**
`frame/SuitMotion.java:148`; il limite in `docs/compat.md:566` ne dice solo metà.

- *Scenario*
  1. Un telaio sta dentro un portale. I portali non lo portano via (`ExoframeEntity.java:208`), e la checklist `m3b-entrare-e-uscire.md:155` ne fa
     mettere apposta uno in quello del Nether e uno in quello dell'End.
  2. Il giocatore ci entra: partono il pacco e la posizione. Poi il portale lo prende: quello dell'End fra 50 e 100 ms dopo, quello del Nether, in
     creativa, fra 100 e 150, con il server in orario (un tick segna il contatto, `setAsInsidePortal`; lo conta quello dopo, `handlePortal`)
     [bytecode].
  3. Il client è fermo per tutto quel tempo, o la rete consegna tutto insieme: apre in un giro solo il pacco, la posizione, il cambio di dimensione e
     la posizione nuova. L'annuncio torna in fondo alla coda, e il giocatore si legge solo allora (`ClientPlayNetworkAddon.receive`, poi
     `context.player()`) [fonti]: è già quello del mondo nuovo, che ha lo stesso identificativo (`handleRespawn`, `setId`) [bytecode].
  4. `accept` lo trova, è il giocatore locale, e lo mette alle coordinate del telaio, che sono dell'altro mondo. Al tick dopo il client le manda.
  5. Su un server dedicato, a più di dieci blocchi, il server scrive «moved too quickly!» e lo rimette a posto: dura un giro di rete, dietro la
     schermata di caricamento. In giocatore singolo, e per chi ospita una LAN, quel controllo non si fa (`isSingleplayerOwner`) [bytecode]: se la
     strada è libera il server gli crede, e nell'End può voler dire cadere nel vuoto.
- *È di questo task*: prima il giocatore locale si spostava solo se cavalcava, e quello del mondo nuovo non cavalca.
- *Come ho provato a smentirmi*
  - Pensavo che senza chunk il client restasse bloccato, che sarebbe stato peggio: no, `ClientLevel.hasChunk` dà sempre vero, il tick gira e il
    server dedicato corregge [bytecode].
  - 1.20.1-fabric no: lì il giocatore si legge quando il pacco si apre [fonti], e si sposta l'oggetto vecchio, che non serve più. Forge e NeoForge
    no: il gestore gira subito, dentro il pacco.
  - Il cambio di mondo fa girare `runTick(false)` in mezzo, ma con `false` la coda non si svuota [bytecode]: l'ordine resta quello.
  - Chi guarda no: nel mondo nuovo quell'entità non c'è, e `accept` dà falso.
- *Quanto conta*: quasi mai. Servono insieme un telaio in un portale (o un comando, o un'altra mod, che sposta chi è appena entrato) e un client
  fermo per più di un tick proprio lì. Letto, non visto.
- *Rimedio*, uno dei due:
  - una condizione in `accept`: il giocatore locale si sposta solo se è già vicino, per esempio entro 16 blocchi, perché chi ha cliccato il telaio ci
    arriva con la mano. Più lontano, il server lo ha già mandato altrove, e vale la posizione del gioco, che gli arriva comunque. Toglie anche gli
    spostamenti lunghi nella stessa dimensione. Basta un test: un giocatore locale lontano resta dov'è;
  - oppure solo le parole, con il Task 8. La riga 566 dice «sul suo schermo», ma a meno di dieci blocchi, e in giocatore singolo a qualunque
    distanza, se la strada è libera il server accetta quella posizione e lui ci torna davvero; e su 1.21.1-fabric vale anche fra due dimensioni.

  Può restare. Se l'ondata apre già `src/`, prenderei la condizione: sono due righe.

## Le tre cose che si vedono solo leggendo tutto

### Chi riceve il pacco, e chi no

| Chi | Che cosa gli succede |
|---|---|
| chi sta entrando nel server, o non vede ancora chi entra | ignora le tre parti: annuncio, slot e sparizione di un'entità sconosciuta non fanno nulla [bytecode]. Vedrà chi è entrato già vestito, con la tuta chiusa |
| chi guarda e cambia dimensione | se è già via non è più fra i giocatori del livello; se cambia nello stesso scroscio, nel mondo nuovo l'entità non c'è |
| chi è entrato e cambia dimensione | niente su tre varianti; su 1.21.1-fabric il Minore 1 |
| chi è oltre 160 blocchi | il telaio sparisce, lui scivola tre tick, la tuta un tick dopo: è il limite dichiarato, riga 565 |
| chi non ha il canale (NeoForge) | slot e sparizione insieme; lo scivolamento come prima della 4e-1 |
| chi entra | lo riceve sempre: il filtro guarda dov'è quando clicca, a pochi blocchi |
| due ingressi nello stesso tick | due pacchi, ognuno intero. Lo stesso telaio due volte: il secondo è rifiutato; lo stesso giocatore due volte: anche |
| un giocatore finto di un'altra mod | riceve il pacco solo se sta fra i giocatori del livello, e lì il gioco gliene manda già di uguali |

Giocatore e telaio sono sempre nello stesso livello: il gioco cerca il bersaglio del clic nel livello di chi clicca [bytecode]. Quindi
`player.serverLevel()`, letto adesso prima del teletrasporto, è quello giusto.

### Chi, sul client, legge l'ordine

Nessuno. `accept` non guarda né gli slot né il telaio. Chi li guarda lo fa a un tick o a un disegno: `SuitLayer`, `PilotPose`, il riquadro,
`SuitHands`, `FirstPersonArm`, `SuitClosing`, la grandezza della tuta. Né i tick né il disegno possono cadere fra le parti del pacco.

- Forge e NeoForge: annuncio, slot, sparizione. I due Fabric: slot, sparizione, ciò che è già in coda, annuncio (contato: 264 su 264 e 265 su 265).
- Su Fabric, di solito, la posizione del gioco passa prima dell'annuncio, anche per chi è ancora in barca: l'annuncio poi lo fa scendere e lo rimette
  nello stesso punto.
- L'unica traccia dell'ordine: su Fabric, se chi entra nuotava, il gioco rifà il suo riquadro avendo già la tuta, e sugli altri due un tick dopo. Non
  si vede.

### La prima lettura vale ancora

Sì, con due ritocchi a ciò che avevo scritto:
- «Il fotogramma fra un pacchetto e l'altro», che avevo messo fra i non giudicati, per l'ingresso non c'è più. Resta per uscita e morte, come §23.12 dice.
- «Altra dimensione: oggetto nuovo, chiusa» ha un'eccezione su 1.21.1-fabric, che c'era già prima: nello scroscio del Minore 1 il conto parte
  sull'oggetto nuovo, e la tuta si apre di là.

Il resto l'ho ripassato con il giocatore locale sempre spostato dal gestore:
- l'orologio parte nello stesso istante in cui il telaio sparisce, e gli altri bordi non cambiano;
- la telecamera salta come con il pacchetto del gioco: `moveTo` e `handleMovePlayer` scrivono gli stessi campi, tranne la velocità [bytecode];
- se fra il pacco e la posizione cade un tick del client, chi correva fa un passo, circa tre decimi di blocco, e poi torna a posto. Il server ignora
  quel passo, perché aspetta la conferma [bytecode];
- server nuovo e client della 4e-1: il suo gestore aspetta la posizione del gioco, subito dietro. Server della 4e-1 e client nuovo: il locale è già lì.

## Che cosa le prove non vedrebbero

Se si perdesse `packets.add(message)` (`NetImpl.java:128`), i test in mondo passerebbero: che l'annuncio stia nel pacco lo dice chi lo manda, non il
pacco. È dichiarato (`PacketRecorder.java:74-77`), e lo prendono i film di `m4e_shots.sh`: senza annuncio la tuta non si apre. Oggi la riga c'è.

## Non giudicato

- **La ragione di «un pacchetto per giocatore»** (`NetImpl.java:121`, `compat.md:45`), «su 1.20.1 è un buffer che chi lo riceve rilascia», non è
  esatta: chi lo riceve rilascia una copia sua [bytecode, fonti]. La regola resta prudente e non costa nulla.
- **Chi è entrato e ha già camminato**, sui due Fabric in uno scroscio, torna per un attimo al posto del telaio: dichiarato, riga 566.
- **Un client a pochissimi fotogrammi al secondo** ha lo stesso effetto dello scroscio: è lo stesso limite.
- **Il fotogramma con telaio e tuta insieme all'uscita** (6 uscite su 1 225 nelle sei corse nuove): §23.12 lo lascia.
- **Il giocatore singolo** non si prova nel cloud: lì il pacco passa come oggetto, come quelli delle entità nuove.
- **Le carte rimaste indietro** (checklist, righe 35, 43 e 78; design §23.3, §23.7 e §23.8) sono già nell'elenco del Task 8. Ne ho cercate altre in
  `src/`, `docs/` e `tools/client/`: fuori dai piani e dalle ricognizioni, che sono storia, non ce ne sono.

Minori rinviati da smistare: il Task 9 non ne ha.

## Verdetto

**Conforme a §23.12, e costruito bene. «Pronto per l'unione: sì, con correzioni minori» resta valido.** Il pacco toglie il fotogramma in mezzo per
costruzione, e spostare sempre il giocatore locale non rompe nulla di ciò che avevo guardato. Resta un caso molto raro su 1.21.1-fabric, che chiude
una condizione di due righe o una frase più esatta in `compat.md`. I minori del primo rapporto hanno già un posto, nell'ondata e nel Task 8.

## Come ho lavorato

Solo lettura del checkout, `javap` sui quattro jar del gioco, le fonti delle librerie di rete. Niente Gradle, client o server: le conte, i 621 JUnit e
i 375 test in mondo li prendo dal rapporto.
