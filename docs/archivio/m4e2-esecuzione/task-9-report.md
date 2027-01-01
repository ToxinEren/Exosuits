# Task 9 — L'ingresso in un pacco solo: rapporto

**Stato: finito**, 1° gennaio 2027, dalle 05:44 alle 08:19 UTC, quasi tutte di attesa del posto. Clone
`<scratchpad>/m4e2/cloni/pacco`, ramo `m4e2-pacco`, BASE `6e398ef329ac00854beba2f8b7f45949de1ceb3a`.
Commit, non mandati sul server: `5863a58` (codice e test), `d3274bf` (`docs/compat.md`), `dfbc14c` (un Javadoc dei test).
Prove in `task-9-prove/`; registri e copia da buttare in `<scratchpad>/m4e2/t9/`.

## In breve

- **Nessun fotogramma in mezzo in 1 224 ingressi**, sulle quattro varianti: né il giocatore nel telaio ancora chiuso, né telaio e tuta
  insieme, né senza l'uno e l'altra. Su 1.21.1-neoforge, prima, erano 8 su 468.
- L'annuncio, i quattro slot e il telaio che sparisce partono in un `ClientboundBundlePacket`, a chi sta entro 160 blocchi, prima del
  teletrasporto. Il gestore mette al posto del telaio anche il giocatore locale, sempre. Uscita e morte non sono cambiate.
- **621 JUnit e 375 test in mondo** per variante, come prima. Nessun formato di pacchetto, disegno, mixin o risorsa è cambiato.
- **Una cosa da sapere**: il limite del singhiozzo di rete, che era della sola 1.21.1-fabric, adesso vale anche per 1.20.1-fabric
  (sotto, "Da sapere", 1).

## Che cosa ho fatto

- **`Net.sendBundled`**, con la firma del brief. Il messaggio diventa un pacchetto del gioco con `NetworkManager.toPacket`, uno per
  giocatore. Dove il client non ha il canale (NeoForge) il pacco parte con i soli pacchetti del gioco: il controllo è lo stesso di
  `sendToPlayer`, tirato fuori in `hasChannel`. La differenza fra i due costruttori del pacco la chiude un `List.copyOf`, senza
  direttive.
- **`SuitMotion`**: `announce` riceve il telaio e manda il pacco; `near` è il giro su chi sta vicino, in comune con `sendNear`; `armor`
  è il pacchetto degli slot, in comune con `sendArmor`, che resta per uscita e morte; `accept` non guarda più se si cavalcava.
- **`FrameEntry.enter`**: il pacco parte dopo `stopRiding`, che non manda posizioni [javap], e prima di `teleportTo`. L'invio separato
  degli slot non c'è più; `frame.discard()` è rimasto.
- **Il registratore**: `Sent` ha un campo in più, `bundle`, il pacco in cui il pacchetto è partito (null se da solo). Per un messaggio
  della mod lo dice `sendBundled`: aprendo il pacco non si saprebbe, perché su 1.20.1 il messaggio è già scritto in un buffer e su
  NeoForge a un giocatore finto non parte.
- **I documenti**: in `docs/compat.md` le voci `Net`, "Pacchetti mandati" e "Il primo istante: che cosa resta"; i Javadoc di `Net`,
  `NetImpl`, `SuitMotion`, `FrameEntry.enter`, `GameTests`, `PacketRecorder` e dei test.

## I test

**Rosso**, i test nuovi e il registratore sul codice di prima, `bash tools/run_gametests.sh 1.21.1-neoforge` (`rosso.txt`): cadono quei
due e nessun altro.

```
announced_local_player_stands_in_place_at_once failed … from the ground from (-8789206.5, …) to (-8789206.5, …), expected (-8789203.5, …)
enter_sends_the_suit_before_the_frame_goes failed … the watcher was sent in one bundle [], expected [0, 1, 2], of [Sent[kind=MOD, … bundle=null],
  Sent[kind=EQUIPMENT, … bundle=null], Sent[kind=REMOVE_ENTITY, … bundle=null]]
```

Era atteso: i tre partivano da soli, e il giocatore locale a piedi restava dov'era.

**Verde**, lo stesso comando sul codice nuovo: `OK 1.21.1-neoforge: 375 test obbligatori passati, nessun avviso fuori elenco`.

**Difetti messi apposta nel codice nuovo**, poi tolti (`difetti-apposta.txt`; nessun altro test cade):

| Difetto | `enterSendsTheSuitBeforeTheFrameGoes` dice |
|---|---|
| nel pacco prima il telaio tolto, poi gli slot | `in one bundle [0, 1, 2], expected [0, 2, 1]` |
| il teletrasporto prima del pacco | `the wearer was sent them the other way round` |
| l'annuncio da solo, gli altri due in un pacco | `in one bundle [], expected [0, 1, 2]` |
| il telaio tolto solo dal gioco, fuori dal pacco | `in one bundle [0, 1], expected [0, 1, 2]` |

Un quinto, il giocatore messo al posto senza il posto del tick prima (scivolerebbe fin lì), fa cadere i due test del gestore: per questo
`assertStandsStraight` adesso guarda anche quello.

**Fine task**, su `dfbc14c` (`fine-task.txt`):

```
build delle quattro varianti e collectJar: BUILD SUCCESSFUL
1.20.1-forge, 1.20.1-fabric, 1.21.1-fabric, 1.21.1-neoforge: 621 JUnit ciascuna, falliti 0, errori 0, saltati 0
OK 1.20.1-forge: 375 test obbligatori passati, nessun avviso fuori elenco
OK 1.20.1-fabric: 375 test obbligatori passati, nessun avviso fuori elenco
OK 1.21.1-fabric: 375 test obbligatori passati, nessun avviso fuori elenco
OK 1.21.1-neoforge: 375 test obbligatori passati, nessun avviso fuori elenco
OK jars, OK sources, OK data, OK art, OK arm_measure, OK passi, OK measure_lib, OK suit_reference: 96 casi, OK film
```

`check_compat.sh`, che il brief nomina, non esiste: ho eseguito l'elenco intero dei comandi di fine task.

## La conta nel client vero

Due giocatori finti che entrano ed escono di continuo, uno per corporatura, contati dal primo ingresso, senza scaldare. Stessi strumenti
del Task 6, con la patch adattata al codice nuovo (`conta.txt`, con accanto i registri di prima letti nello stesso modo).

| | neoforge, tre corse | forge | 1.21.1-fabric | 1.20.1-fabric |
|---|---|---|---|---|
| ingressi | 468 | 252 | 252 | 252 |
| il giocatore nel telaio ancora chiuso | **0** (prima 8) | **0** | **0** | **0** |
| telaio e tuta insieme | **0** | **0** | **0** | **0** |
| né l'uno né l'altra | **0** | **0** | **0** | **0** |
| uscite con telaio e tuta insieme, non giudicate | 5 su 468 (prima 3) | 1 su 252 | 0 | 0 |

- Nelle stesse corse le uscite hanno ancora il loro fotogramma in mezzo: lo strumento lo vede, e le condizioni c'erano.
- Nei primi otto fotogrammi con la tuta, in tutti gli ingressi: 0,000 blocchi dal telaio, corpo e testa a 0,0 gradi dal suo yaw, gambe
  ferme.
- **Chi entra e si guarda in terza persona**, che il brief non chiedeva e che qui cambia: 12 ingressi per variante, quattro dei quali da
  una barca, tutti puliti. Su NeoForge e Forge il registro dice che l'annuncio lo trova ancora dove ha cliccato, quindi arriva prima
  della posizione del gioco.
- **La striscia** di un ingresso nel pesante su 1.20.1-fabric, di tre quarti: `pesante-trequarti-ingresso-1.20.1-fabric.png`. Il film
  l'ho tolto.
- Nei log nessun avviso della mod, in nessuna corsa.

## Da sapere

1. **Dentro un pacco i due Fabric rimettono l'annuncio in fondo alla coda del client**: gira dopo gli slot 264 volte su 264 e 265 su 265;
   su Forge e NeoForge mai [fonti delle librerie; contato]. Prima del disegno gira sempre. Ma il limite del singhiozzo di rete (chi ha
   già fatto un passo torna per un attimo al posto del telaio) adesso è anche di 1.20.1-fabric, dove da solo l'annuncio passava dalla
   coda una volta. Non è capitato. L'ho scritto in `docs/compat.md`, con un caso che nasce da qui [dedotto]: chi entra, se nello stesso
   singhiozzo il server lo ha già mandato altrove, sul suo schermo torna al posto del telaio.
2. **Per il Task 8**, che cosa dice ancora il vecchio, in file non miei:
   - la checklist `m4e-animazioni.md`: la riga 43 nomina `announcedLocalPlayerMovesOnlyFromAVehicle`, che ora è
     `announcedLocalPlayerStandsInPlaceAtOnce`; la 35 e la 78 dicono che il giro diverso è della sola Fabric 1.21.1;
   - il design M4: §23.3 (il giocatore locale "solo se stava cavalcando"), §23.7 ("da terra non si sposta"), §23.8 (l'ordine "è lo
     stesso su tre varianti").
   - In `compat.md` ho già corretto la frase su che cosa vede un altro giocatore, perché la conta lo dice. La voce di chi entra nuotando,
     che va tolta, l'ho lasciata al Task 8.
3. Il giocatore singolo (rete in memoria) nel cloud non si prova: lì il pacco passa come oggetto, come quelli del gioco.
4. Il grafo è indietro rispetto al codice: `Net.sendBundled`, `NetImpl.hasChannel`, `SuitMotion.near` e `armor`, la firma di `announce`.

## Per riusarla

`git apply task-9-prove/guarda-sul-codice-nuovo.patch` su un clone di questo ramo, poi, dietro `posto.sh`, `strumenti/conta.sh` e
`strumenti/conta9.py`, con gli altri strumenti del Task 6 nella stessa cartella. I guasti del Task 6 in questa patch non fanno nulla.

## Autorevisione

- Riletto il diff intero. Corretti prima di consegnare: il commento del registratore, che dava una ragione vera solo su 1.20.1, e il
  Javadoc di `assertBefore`.
- File cambiati: gli otto del brief (`Net`, `NetImpl`, `SuitMotion`, `FrameEntry`, `PacketRecorder`, `GameTests`, `SuitMotionGameTests`,
  `docs/compat.md`) e nessun altro. Nulla sotto `tools/`, `src/main/resources*` o `graphify-out/`.
- Un limite del registratore: che l'annuncio stia nel pacco lo dice `sendBundled`, non il pacco. Che ci viaggi davvero lo prova la conta.
