# Entrare, uscire, cambiare cella: che cosa succede, tick per tick

Lettura per la 4e: nessun client e nessun server avviati. I percorsi della mod stanno sotto `src/main/java/…/exoframes/`, righe del commit `9d40c5b`. Il gioco è letto con `javap` nei quattro jar rimappati di `contesto.md`: una prova `Classe.metodo` vale per tutti e quattro, salvo dove scrivo V20 (1.20.1) o V21 (1.21.1). La libreria dai sorgenti 4.8.4 e 4.9.3. "Design M3", "design del pesante" e "requisiti" sono in `docs/superpowers/specs/` (`2026-11-13-m3-telaio-design.md`, `2026-12-11-exoframe-pesante-design.md`, `ricognizioni/2026-11-19-m4-requisiti.md`).

Segni: **[letto]** nel codice o in un documento; **[misurato]** su scatti già fatti o sui file dei suoni; **[dedotto]** dall'ordine del codice o da un conto con le formule del gioco, mai visto girare.

Tempi: **T** è quando il server tratta il clic, fra un tick e l'altro; **N** è il tick dopo, poi N+1 e N+2. "Gli altri" sono i client che vedono chi entra.

"La classe principale" del server o del client è quella che fa girare i tick (`tickChildren` da una parte, `runTick` dall'altra).

## In breve

1. Sul server l'ingresso è un passaggio solo, ai client arriva in due tempi: al clic il telaio sparisce e il giocatore si sposta, al tick dopo compare la tuta. In mezzo, per 0-50 ms, non c'è né l'uno né l'altra; mai tutti e due. All'uscita è il contrario.
2. La tuta indossata **non compare nella posa del telaio piazzato**. Chi entra da davanti la vede al contrario o storta di 50°, con il braccio destro alzato dal clic; poi si raddrizza fino a 8-24° e lì resta finché non si cammina. Gli altri la vedono arrivare in tre tick, girando e con le gambe che corrono. Un'animazione che parte "dal telaio fermo" deve prima risolvere questo, e si può solo sul client.
3. Un client sa chi indossa un telaio solo guardando lo slot del petto. "Prima senza torso, ora con il torso" non basta: è vero anche per l'autoriparazione, per `debug wear` e, su V20, per chi indossa subito dopo un login o un cambio di dimensione.
4. Il segno che manca il client ce l'ha già: il telaio tolto un attimo prima, lì accanto. Lo si ricorda ridefinendo un metodo vuoto nell'entità nostra: niente rete, niente mixin. Con una riga in più sul server (un evento d'entità sul telaio prima di toglierlo) il segno è esatto.
5. La regola più semplice che regge camminata, salti, colpi, schermate e V: si muovono solo i pezzi rispetto allo scheletro, per al più 20 tick, senza bloccare i comandi; se il torso sparisce, finisce.
6. In prima persona, la visuale normale, si vede solo il braccio destro della tuta: l'animazione è per gli altri e per chi sta in terza persona.
7. L'uscita animata si aggiunge con poco se l'ingresso è fatto bene, ma chi esce le dà le spalle: dopo, se avanza tempo. Nel cambio della cella i due secondi li conosce solo il client di chi tiene il tasto, e la cella non è un osso a sé.

## 1. L'ingresso sul server

- **G12 [letto]** Un passaggio solo, dentro il clic (`frame/FrameEntry.java:120-173`). Otto controlli che non toccano nulla (123-158). Poi: registro (160), che manda subito lo stato a chi entra (`compat/impl/FrameStateAccessImpl.java:235`); armatura stivata (163); quattro segnaposto negli slot (164); giù da ciò che cavalca (165); teletrasporto nel punto e con lo yaw del telaio (166); telaio tolto (167); dimensioni e riga del log (169); suono (170); riga dei tasti in chat, una volta per sessione (171).
- **[letto]** I segnaposto si scrivono in silenzio nella lista dell'inventario (`frame/Placeholders.java:118-121`): a T non parte nessun pacchetto. Posizione e telaio tolto invece partono subito (`ServerGamePacketListenerImpl.teleport`, `ChunkMap.removeEntity`). Il buco di G1 nasce qui.
- **[letto]** Il clic si tratta fra due tick (la classe principale del server, `waitUntilNextTick`). Un tick è, in ordine:
  - i livelli: posizioni agli altri (`ServerEntity.sendChanges`, un giocatore ogni due tick), poi le entità, e lì `ServerPlayer.tick` chiama `AbstractContainerMenu.broadcastChanges` e manda gli slot a chi entra;
  - le connessioni (`ServerPlayer.doTick`, `Player.tick`): `PLAYER_PRE` con `SuitTick`, poi `LivingEntity.detectEquipmentUpdates` che manda l'equipaggiamento agli altri, poi `PLAYER_POST` con `SlotGuard`.

## 2. L'ingresso sui client

| Quando | Chi entra riceve | Gli altri ricevono |
|---|---|---|
| T, in quest'ordine | stato del registro; posizione e yaw; telaio tolto; suono; riga in chat la prima volta; colpo del braccio | telaio tolto; suono; colpo del braccio |
| N, livelli | i quattro slot, uno per pacchetto | la posizione, a N o a N+1 |
| N, connessioni | lo stato, di nuovo (`frame/SuitTick.java:219-223`) | i quattro pezzi in un pacchetto solo |
| N+1 o N+2 | gli attributi (`client/SuitFov.java:22-23`) | gli attributi |

- **[letto]** V20 manda ogni pacchetto da solo (`Connection.doSendPacket`); V21 tiene quelli di un tick e li manda insieme alla fine (`ServerCommonPacketListenerImpl.resumeFlushing`), quelli del clic subito. Su V20 un fotogramma può quindi cadere anche in mezzo a un tick.
- **G1 [misurato]** Fra il telaio che sparisce e la tuta passa al più un tick, più lungo se il server è carico [dedotto]: chi entra in terza persona si vede alla sua misura, senza tuta, al posto del telaio. È in tre scatti `06-entrato-subito` del 24/12 (1.20.1-fabric, 1.21.1-fabric, 1.21.1-neoforge; `docs/test-in-gioco/m3b-entrare-e-uscire.md:93`, design del pesante r.1001). Tutti e due insieme mai: il telaio si toglie a T, gli slot partono a N.
- **G5 [misurato]** Quando la tuta compare il corpo non è ancora girato. Il pacchetto di posizione cambia la visuale, non il corpo (`ClientPacketListener.handleMovePlayer`: posto, yaw, pitch, mai `yBodyRot`). Chi entra da davanti aveva il telaio di faccia, quindi è fuori di 180°: uno scatto del 24/12 (1.21.1-neoforge) mostra la tuta al contrario, il riferimento `docs/test-in-gioco/m3b-screenshot/1.21.1-neoforge-entrato-subito.png` la mostra un tick dopo, storta di circa 50°.
- **G9 [letto]** Il clic riuscito fa anche colpire l'aria: prima sul client di chi clicca (`frame/FrameInteractions.java:129-132`), poi dal server verso tutti (209-211; `ServerGamePacketListenerImpl$1.performInteraction`, `ServerPlayer.swing`). Il braccio destro della tuta è alzato per 5-6 tick proprio all'inizio. È anche ciò che raddrizza il corpo: `LivingEntity.tick` lo porta verso la visuale solo se il braccio colpisce o se si cammina, del 30% a tick e mai oltre 50° di distanza (`tickHeadTurn`). Senza il colpo resterebbe storto di 50° [dedotto].
- **G6 [misurato]** Finito il colpo il corpo si ferma dov'è. Il conto dà 50, 35, 24, 17, 12, 8 gradi, uno per tick, e si ferma fra 8 e 24 secondo quanti tick passano fra clic e risposta. Negli scatti 07 (mezzo secondo) e 08 (due secondi e mezzo) di `m3b_shots.sh` la finestra della cella sta 23 px a sinistra del centro in quattro corse e 33 px in una (1.20.1-forge): 12° e 17-18°, uguali nei due scatti. La tuta resta storta finché non si cammina.
- **G8 [dedotto, conto]** Gli altri vedono chi entra scivolare al posto del telaio in tre tick (`RemotePlayer.aiStep`), con il corpo fuori di 162-170°, 110°, 50°, 35°, 24° e poi fermo fra 17° e 35°. Le gambe corrono: 0,40, 0,64, 0,78, 0,47, 0,28, più di quando cammina (0,72 col telaio di oggi; `LivingEntity.calculateEntityAnimation`). La tuta compare quindi dove stava chi ha cliccato, a uno-tre blocchi dal telaio, e da lì scivola.
- **[letto] Prima persona**: la visuale salta subito allo yaw del telaio, l'occhio sale della metà di ciò che manca a ogni tick, circa 5 tick (`Camera.tick`), il braccio della tuta colpisce (`client/FirstPersonArm.java:225-246`). Nient'altro del modello è sullo schermo.
- **G7 [letto]** Il rimedio dei riporti, `player.inventoryMenu.broadcastChanges()` dopo `dress`, manda gli slot a T e chiude il buco **solo a chi entra**, e solo se il menu aperto è quello dell'inventario: sotto un altro menu il client scarta lo slot e il server lo crede mandato (`AbstractContainerMenu.synchronizeSlotToRemote`, `ClientPacketListener.handleContainerSetSlot`; `docs/memoria/trappole.md:76`). Per gli altri `LivingEntity.detectEquipmentUpdates` è privato, ma si può mandare a mano un `ClientboundSetEquipmentPacket` con `ServerChunkCache.broadcast`, tutti e due pubblici; quello normale a N lo ripete, senza danno.
- **[dedotto]** Da solo il rimedio peggiora G5: la tuta arriva sempre prima che il corpo si giri, quindi **al contrario a ogni ingresso da davanti**. Il corpo non lo manda nessuno, ogni client se lo calcola: si raddrizza lì, senza litigare col server sulla visuale (il difetto della mod di prima: l'audit, r.539) e senza mixin. Sono pubblici sulle quattro `LivingEntity.setYBodyRot`, `setYHeadRot`, `yBodyRotO`, `yHeadRotO`, `walkAnimation.setSpeed` (per le gambe) e `Entity.absMoveTo` [letto].
- **[dedotto] Strada da scartare**: lasciare vivo il telaio piazzato finché dura l'animazione. Sarebbe un'entità senza record: prende i clic di chi sta dentro (`entity/ExoframeEntity.java:163-166`) e non risponde (`frame/FrameInteractions.java:103-106`); si confronta col registro solo al primo tick (`ExoframeEntity.java:106-114`), quindi un errore la lascerebbe lì; e si vedrebbero due tute.

## 3. Uscita, morte, comando di debug, rientro a cella vuota

- **G13 [dedotto]** Uscita (`frame/FrameEntry.java:205-227`): segnaposto tolti in silenzio (218), armatura resa (219), record piazzato e telaio nuovo (220, 341-351), un passo fuori (224), suono (225). Telaio nuovo e passo partono subito (`ChunkMap.addEntity`), gli slot al tick dopo: per al più un tick ci sono **tutti e due**, il telaio al suo posto e la tuta ancora addosso, un blocco più avanti. Vale lo stesso rimedio, slot mandati prima di `leaveFrame`. In più il telaio prende lo yaw della visuale (341), non del corpo: se la tuta era storta, all'uscita scatta.
- **G21 [letto]** Morte (`FrameEntry.java:239-250`): come l'uscita, senza passo e senza suono, prima che cada l'inventario. Il telaio chiuso nasce subito, la tuta resta addosso al più un tick; poi il corpo cade alla sua misura. Chi è morto non rinasce mai con la tuta.
- **G22 [letto]** `/exoframe debug wear` (`frame/DebugWear.java:53-70`): record e `dress`, senza telaio piazzato, teletrasporto né suono. Sui client la tuta compare a N, senza buco: è solo "senza torso, con torso". Il contrario è `debug wear off` (82-97).
- **G23 [letto]** Rientro a cella vuota: permesso solo con gli occhi già nel riquadro del telaio (`FrameEntry.java:143-146, 403-405`), di solito a chi è uscito dove non c'era posto per il passo. Stessa via, stessi pacchetti, stesso buco di un tick; lo spostamento è quasi nullo, le luci sono spente, e a N arriva il messaggio della cella vuota, senza suono (`SuitTick.java:203-207`). Un'animazione d'ingresso partirebbe anche qui.

## 4. Come lo sa un client, oggi

- **G2 [letto]** L'unico segno comune a tutti i client è il segnaposto del torso nello slot del petto (`client/SuitLayer.java:71-73`, `frame/SuitSize.java:66-74`); i pezzi li dice il riassunto che porta (`compat/SuitSummary.java`, `SuitLayer.java:99-121`). Lo stato intero va solo a chi indossa (`FrameStateAccessImpl.java:144-159`): gli arriva già a T, ma anche a ogni login, rinascita e cambio (347-361), quindi neanche a lui dice "ingresso". Il momento "senza, con" esiste su ogni client che lo segue, ma nessun evento lo annuncia sui quattro loader (`SuitSize.java:109-110`): bisogna guardare. `SuitSize` lo fa già a ogni tick, e la sua mappa distingue "mai visto" da "visto senza" (55, 114-118).

| Caso | Il petto passa da "senza" a "con"? |
|---|---|
| ingresso vero | sì |
| un altro giocatore che arriva in vista, si collega, rinasce, cambia dimensione; un chunk che si carica | no: è un oggetto nuovo, e nascita ed equipaggiamento sono nello stesso pacchetto (`ServerEntity.sendPairingData`) [letto] |
| login, dimensione nuova, ritorno dall'End, visti da chi indossa | V21 no, V20 può succedere (G17) |
| login con registro e inventario discordi (arresto brusco) | sì, raro: `SlotGuard` rimette i segnaposto (`frame/SlotGuard.java:27-28`) |
| teletrasporto | no: vicino gli slot non cambiano, lontano è un oggetto nuovo |
| pezzo montato alla stazione, vernice | no: si lavora sul telaio piazzato |
| usura, kit, luci, cella | no: un torso nuovo al posto del torso di prima |
| scambio di corporatura col comando | no: torso, torso dell'altra corporatura; non farla ripartire a ogni cambio di corporatura (design del pesante r.725) |
| autoriparazione degli slot | **sì** (G3) |
| `debug wear` | **sì** |

- **G3 [letto]** Chi clicca lo slot del petto prende in mano il segnaposto. Agli altri parte subito il petto vuoto, perché `detectEquipmentUpdates` viene prima di `PLAYER_POST`, dove `SlotGuard` lo rimette; il tick dopo parte di nuovo il torso (`SlotGuard.java:29-30, 92-140`). Una deduzione ingenua farebbe ripartire l'animazione a ogni clic su quello slot.
- **G17 [letto l'ordine, dedotto l'effetto]** Il giocatore locale non fa tick finché manca il suo chunk (`LocalPlayer.tick`). Su V21 i chunk partono a fine tick, dopo l'inventario (`tickChildren` del server, `PlayerChunkSender.sendNextChunks`). Su V20 i chunk già pronti partono **prima** (`ChunkMap.updateChunkTracking`, chiamato da `addNewPlayer`, `addRespawnedPlayer` e `addDuringPortalTeleport`; l'inventario viene dopo in `PlayerList.placeNewPlayer`, `PlayerList.respawn` e `ServerPlayer.changeDimension`): chi indossa può fare un tick o più con il petto vuoto, e poi avere il torso. Per `SuitSize` è innocuo, per un'animazione no.
- **G4 [letto]** Il segno che manca. Quando il server toglie un'entità ogni client chiama `Entity.onClientRemoval`, pubblico e vuoto (`ClientLevel.removeEntity`), a T, prima del torso. Ridefinito in `ExoframeEntity`, che è codice comune, può ricordare posto, corporatura e yaw (arrotondato a 1,4°, `ClientboundAddEntityPacket`) del telaio appena tolto. Lo riceve chi sta entro 160 blocchi (`content/ModEntities.java:29, 42`). Scatta anche se il telaio è raccolto, tolto col comando o uscito di vista, ma allora nessun petto cambia.
- **[dedotto]** Le due cose insieme ("senza, con" più un telaio della stessa corporatura tolto lì accanto negli ultimi tick) tolgono tutti i falsi della tabella. Ne resta uno solo: chi si autoripara proprio mentre un altro raccoglie un telaio lì vicino; lo toglie G24. Attenzione all'ordine: se il rimedio di G7 manda gli slot prima di `frame.discard()`, il torso arriva prima del telaio tolto. O si mandano dopo, o la regola accetta i due ordini.

## 5. Le vie per annunciarlo

| Via | Costo sulle quattro varianti | Chi arriva a metà | Rete lenta, server carico | Chi si disconnette |
|---|---|---|---|---|
| **A.** Dedotto: petto più telaio tolto (G2, G4) | una mappa e una regola pura nel codice comune, un metodo ridefinito; niente rete né mixin, uguale ovunque | vede la tuta chiusa | i pacchetti tengono l'ordine: parte tardi ma intera; col server carico si allunga il buco, non l'animazione | non lascia nulla; la mappa va svuotata all'uscita dal mondo |
| **B.** A più un evento d'entità sul telaio (G24) | una riga sul server e un altro metodo ridefinito | come A | come A | come A |
| **C.** Pacchetto nuovo a chi vede chi entra (G15) | classe, codec, registrazione, un invio che `Net` non ha, il controllo del canale su 1.21.1-neoforge | come A | arriva a T, prima del torso: va tenuto da parte | come A |
| **D.** Ora dell'ingresso nel riassunto del torso (G16, G25) | riassunto, codec, stato del registro, test dei dati | la vede in corso, al punto giusto | parte già avanti di quanto è il ritardo | l'ora resta scritta nel file del giocatore; vecchia di pochi secondi non fa più nulla |
| **E.** Evento d'entità sul giocatore | una riga sul server, un mixin sul client da aggiungere all'elenco di `tools/check_jars.sh` | come A | come A | come A |

- **G24 [letto]** `ServerLevel.broadcastEntityEvent(telaio, id)` subito prima di `discard()` arriva a chi vede il telaio, prima della rimozione. `Entity.handleEntityEvent(byte)` è pubblico e si ridefinisce nell'entità nostra; `Entity` usa solo il numero 53. Dice "qui è entrato qualcuno", non chi: quello lo dice il petto.
- **G15 [letto]** `Net` manda a un giocatore o al server, non "a chi vede" (`compat/Net.java:43, 51`). Architectury non ha un evento di inizio tracking, e per questo la via del pacchetto dedicato è già stata scartata per l'aspetto della tuta (design M3 §4.1, r.44). Su 1.21.1-neoforge ogni invio controlla il canale (`compat/impl/NetImpl.java:92-107`).
- **G16 [letto]** Un campo scritto solo nel torso dura un tick: `SlotGuard` ricalcola il riassunto dallo stato e riscrive il torso se è diverso (`SlotGuard.java:105-129`). Deve quindi stare nello stato, che si salva. I dati vecchi non si rompono: le chiavi sconosciute si ignorano (`compat/impl/SuitSummaryTags.java:25-28`).
- **G25 [letto]** L'ora di gioco del client si riallinea ogni 20 tick (`tickChildren` del server) e porta il ritardo della rete. Con `/tick freeze` (V21) l'ora si ferma e i giocatori no; un mondo rimesso da una copia può avere un'ora più vecchia di quella scritta [dedotto].
- **[letto] I modelli più vicini nella mod**: per A `SuitSize.LAST_SEEN`; per C `ClientRulesPacket`, server verso client, registrato nell'init comune, oggi mandato solo a chi si collega (`frame/ClientRules.java:40-45`); per D il campo `lit` di `SuitSummary` (luci spente), che ha già fatto tutta la strada fino agli altri.
- **G10 [dedotto]** L'inizio va deciso al primo disegno del torso, non nel tick. I pacchetti si trattano all'inizio del fotogramma, prima dei tick (`runTick`), e a 60 fotogrammi al secondo due su tre non hanno un tick: deciso nel tick, come fa `SuitSize`, la tuta chiusa si vede fino a 50 ms e poi si apre. In quel disegno la mappa di `SuitSize` dice ancora "visto senza", quindi il dato c'è; un oggetto nuovo non ha voce nella mappa, e non parte.
- **G11 [letto]** L'orologio della libreria parte dal primo disegno dopo il via, non dal via (`AnimationController.adjustTick`, 4.8.4 r.700-710, 4.9.3 r.725-735), e conta il tempo vero (`GeoModel.handleAnimations`). Chi entra in prima persona e passa alla terza dieci secondi dopo la vedrebbe partire allora; dopo una pausa in giocatore singolo salterebbe avanti [dedotto]. Il tempo va contato da noi, in tick del client più la frazione.

**Giudizio.** A basta; B costa una riga in più e la rende esatta. C non dà niente più di B. D si paga solo se chi arriva a metà deve vederla in corso: per un secondo non serve.

## 6. Chi indossa, nei secondi dopo

Oggi può muoversi e agire subito, e il server non lo ferma. Che cosa succede se in quel tempo:

| | si muovono solo i pezzi | c'è anche una posa del corpo |
|---|---|---|
| cammina | la tuta cammina e intanto si chiude | o vince la posa e scivola a gambe ferme, o vince il passo e la posa si rompe |
| salta, cade, si accovaccia | niente di strano | in posa a mezz'aria, o con il busto piegato sotto la posa |
| è colpito | niente: la tuta non si tinge di rosso neanche oggi (`GeoRenderer.getPackedOverlay`, che `GeoArmorRenderer` non ridefinisce [letto]) | niente |
| usa o colpisce | il braccio della tuta colpisce, i pezzi continuano | il braccio lascia la posa; all'inizio è già così, per il clic (G9) |
| apre l'inventario | si chiude anche la figura lì dentro (G27) | lo stesso |
| tiene V da subito | esce non prima di 20 tick (G14): fino a 20 tick è sempre intera | lo stesso |
| esce e rientra in fretta | l'uscita la tronca, il rientro la fa partire da capo | lo stesso, più il ritorno alla posa normale |
| muore, `debug wear off` | il torso sparisce e lei con lui | il corpo cade partendo dalla posa |
| è in prima persona | non si vede, tranne ciò che sta sul braccio destro | lo stesso; la visuale non deve muoversi |

- **G14 [letto]** V conta solo da quando la tuta si disegna (`client/ExitKey.java:60-61`), per `exitHoldSeconds` = 1 secondo, cioè 20 tick (`client/ExitHold.java:45-74`, `core/config/ExoframesConfig.java:113`), poi parte il pacchetto. Con 0 secondi in configurazione basta una pressione: l'animazione viene troncata, e va bene.
- **G29 [dedotto]** Quanta strada si fa: 0,18 blocchi a tick col telaio di oggi (0,24 correndo), 0,12 col pesante (0,15) (`docs/memoria/trappole.md:144`). In un secondo 3,6 e 2,4 blocchi, in due 7,2 e 4,8: una posa tenuta due secondi pattina molto.
- **G30 [letto]** Bloccare i comandi, come vorrebbe AUD-03 (requisiti r.281), chiede un mixin in coda a `KeyboardInput.tick`: su Fabric e Architectury non c'è un evento (l'audit della mod di prima, r.330). Il server non può verificarlo. I documenti non decidono (L-10, requisiti r.351).
- **G27 [letto]** La figura nell'inventario passa dallo stesso disegno (`InventoryScreen.renderEntityInInventory`, `EntityRenderDispatcher.render`), quindi mostra anche l'animazione. Il menu di pausa in giocatore singolo ferma i tick: un conto in tick si ferma con il mondo.
- **La regola più semplice [dedotto]**: solo pezzi; al più 20 tick contati dalla prima comparsa del torso; nessun blocco dei comandi; muoversi, saltare o colpire non cambia nulla; finisce quando il torso sparisce o il giocatore diventa un altro oggetto.
- **Se si vuole anche una posa [dedotto]**: un'aggiunta che scende a zero sopra la posa vera, e una regola "chi si muove la fa finire prima". Il movimento va misurato come distanza dal punto del telaio (per esempio 0,3 blocchi), **contata da quando ci è arrivato**: sugli altri client i primi tre tick sono lo scivolamento di G8, e una regola sulla velocità, o sulla distanza dal primo tick, lo scambierebbe per una partenza. E non con il colpo del braccio, che all'inizio è già acceso.

## 7. Un'animazione all'uscita

- **G26 [dedotto]** Per un client un telaio che nasce all'uscita è uguale a uno appena piazzato, o entrato in vista. Lo si distingue come all'ingresso, a specchio: un torso che sparisce e un telaio della stessa corporatura nato lì accanto un attimo prima (G13). Oppure con un evento d'entità sul telaio subito dopo la nascita: arriva solo a chi lo vede in quel momento, e chi arriva dopo trova la tuta chiusa. Un valore nei dati sincronizzati dell'entità (`entity/ExoframeEntity.java:45-46`) sarebbe peggio: lo riceve anche chi arriva dopo.
- **[letto]** Il telaio piazzato non può diventare un animabile della libreria (ANI-03, requisiti r.120), ma lo disegna lo stesso renderer della tuta (`client/ExoframeEntityRenderer.java:63-75`): se l'apertura è un numero dato al disegno, vale per tutti e due.
- **[letto]** Chi esce viene messo un blocco **davanti** al telaio, nella direzione in cui guarda (`FrameEntry.java:375-395`): in prima persona non lo vede; in terza il telaio sta fra la telecamera e lui, di schiena.
- **Ne vale la pena?** Per gli altri sì, un poco; per chi esce quasi no. Nessun documento la chiede: L-10 dice solo che non è deciso se ci sia. Dopo l'ingresso, se avanza tempo.

## 8. Il cambio della cella

- **G18 [letto]** Durante i due secondi di R lo sa solo il client di chi tiene il tasto: 40 tick contati (`client/CellSwapKey.java:52-55`, `ExoframesConfig.java:44`) e la percentuale nella barra delle azioni (56-57). Il server riceve un pacchetto vuoto alla fine (59-62) e non può sapere se il tasto è stato tenuto: controlla solo un intervallo minimo di metà attesa (`frame/CellSwap.java:29-32, 73-80`).
- **[letto] Dopo**: se c'è una cella migliore lo scambio è immediato (99-114), lo stato nuovo parte subito a chi indossa (`FrameStateAccessImpl.java:104-120`), il suono a tutti lì intorno (116). Agli altri arriva solo quello; se le luci erano spente anche un torso nuovo, a N+1, e si riaccendono. Se non c'è una cella migliore, solo un messaggio a chi ha premuto (91-94), dopo due secondi di tenuta.
- **G19 [letto]** La cella è fatta di cubi dentro `frameBody` (`tools/art/designs/frame.py:128`, `tools/art/heavy_design/upper.py:122-125`; 93 e 113 cubi in quell'osso), non è un osso: non si può sfilare né nascondere senza cambiare i due `.geo.json` approvati.
- **[dedotto] Per chi indossa** è tutto possibile sul posto: il client sa la percentuale. In prima persona si vede solo il braccio destro, che disegniamo noi: può uscire dallo schermo e tornare. In terza persona, il braccio che va verso la cella.
- **[dedotto] Per gli altri**, senza pacchetti nuovi c'è solo il colpo di braccio del gioco all'inizio della tenuta (`LocalPlayer.swing`, che il server ripete agli altri), ma azzera la ricarica dell'attacco (`ServerPlayer.swing`). Una posa di due secondi vuole due pacchetti nuovi al server, inizio e fine, e uno a chi vede (G15); non sono verificabili, ma sono solo grafica. Chi molla R a metà deve mandare la fine, o la posa deve scadere da sola.
- **[letto]** "Vulnerabile durante il cambio" non ha una regola scritta (C-09, requisiti r.328).

## 9. I suoni

**G20 [misurato]** sui file del gioco, uguali nelle due versioni tranne dove scritto; la soglia è rispetto al punto più forte di ogni file.

| Azione | Suono (`frame/FrameSounds.java:47-49`) | Quando | File | Si sente (−20 dB) | Coda (−40 dB) |
|---|---|---|---|---|---|
| ingresso | `PISTON_CONTRACT` | a T, prima della tuta | 0,55 s | 0,30 s | 0,40 s |
| uscita | `PISTON_EXTEND` | dopo il passo | 0,55 s | 0,30 s | 0,40 s |
| cambio cella | `RESPAWN_ANCHOR_CHARGE`, uno di tre | **alla fine** dei due secondi | 3,94-4,20 s | 2,00-2,10 s | 2,75-3,45 s |
| morte, `debug wear` | nessuno | | | | |

- **[letto]** Volume e tono 1, per tutti quelli vicini (`FrameSounds.java:86-90`): il server li manda entro 16 blocchi (`SoundEvent.getRange`). Su V21 i pistoni si sentono solo entro 8 (`attenuation_distance` in `sounds.json`) e sono più piano: picco 0,61 contro 0,97.
- **[dedotto]** Il suono d'ingresso copre 0,3-0,4 s: un'animazione di un secondo resterebbe muta per più di metà. Per confronto, dal gioco: porta di ferro 0,35-0,42 s, armatura di netherite 0,44-0,54, faro che si spegne 3,5 [misurato]. Un secondo suono lo può fare il client che vede l'animazione, al fotogramma giusto e senza pacchetti.
- **[letto]** Un test in mondo vuole un suono solo all'ingresso e uno all'uscita (`gametest/CarryOverGameTests.java:664-697`): un altro suono dal server lo romperebbe.

## 10. Che cosa mi ha sorpreso, che cosa andrebbe storto

1. Il rimedio dei riporti da solo sostituisce il fotogramma vuoto con la tuta al contrario (G7): va fatto insieme al corpo raddrizzato sul client.
2. Il residuo di 8-24° (G6) c'è già oggi; la checklist lo dà per finito in qualche fotogramma (`m3b-entrare-e-uscire.md:93`), negli scatti a due secondi e mezzo c'è ancora. Con la tuta che compare storta, qualunque animazione "dal telaio" comincia con uno scatto.
3. Togliere il colpo di braccio (`CONSUME` al posto di `SUCCESS`) sembra una pulizia e lascia la tuta storta di 50° (G9).
4. Deduzione ingenua dal solo petto: riparte a ogni clic sullo slot (G3) e, su V20, a volte al login e al cambio di dimensione (G17). **Nessuna sequenza di oggi se ne accorgerebbe**: fra `debug wear` e lo scatto passano almeno 2 secondi (`tools/client/m3d_shots.sh:187-211`), quasi sempre 3 o più [misurato sui testi]. Le partenze false vogliono una prova fatta apposta.
5. **G28 [letto]** Per lo stesso motivo le sequenze restano valide, se l'animazione dura un secondo e lascia i pezzi esattamente dov'erano. Un ingresso vero entro mezzo secondo lo fotografa solo `m3b_shots.sh:111` (scatti 06 e 07): quei due riferimenti cambieranno.
6. Inizio deciso nel tick: un lampo di tuta chiusa prima che si apra (G10). Orologio della libreria: parte quando si passa in terza persona (G11).
7. "Chi si muove la interrompe", misurato dal primo tick: sugli altri client finisce prima di cominciare (G8, §6).
8. Durata oltre 20 tick: chi tiene V da subito la vede troncata (G14).
9. Un campo nel riassunto lo cancella `SlotGuard` al primo tick; messo nello stato, finisce nei salvataggi (G16).
10. Il rientro a cella vuota (G23) è un ingresso vero con le luci spente: va guardato nelle anteprime.

## 11. Che cosa non ho trovato

- Nessuna prova con due client: ciò che vedono gli altri (G8) è un conto con le formule del gioco, non uno scatto.
- La latenza di una rete vera non è mai stata provata (design M3 §11, r.379); né quanto si allarga il buco di G1 su un server carico.
- Quanto spesso capiti davvero il falso ingresso di V20 (G17): l'ordine è letto, il tick in mezzo no.
- Se l'animazione debba vedersi anche nella figura dell'inventario, e se il proprietario voglia un blocco dei comandi (AUD-03): i documenti non lo dicono.
- Che cosa succede con altre mod che girano il corpo o disegnano il corpo in prima persona.
- Se per gli altri convenga anche accorciare lo scivolamento di tre tick: `LivingEntity.lerpTo` è pubblico (un parametro in più su V20), ma non l'ho provato.
