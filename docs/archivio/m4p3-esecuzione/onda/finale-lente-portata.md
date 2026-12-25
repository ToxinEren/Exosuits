# Lente `portata`

Esito: **with fixes**. La portata degli oggetti fa ciò che chiede design §14.15 sulle quattro varianti: regola, agganci, test, passo della barca e controllo (e3) hanno retto alle prove contrarie. Prima dell'unione bastano una frase nelle due checklist e il minore 22; il limite dei cartelli e dei menu in alto su 1.20.1-forge viene da prima e chiede solo una voce in docs/compat.md.

## portata-1 (minor, in_this_piece, documento (la prova su PC che salta conta soprattutto per 1.20.1-fabric)): Le due checklist si rimandano il secchio: chi ha già fatto il passo 24 con i jar di prima non lo prova mai con quelli nuovi

`docs/test-in-gioco/m4p1-pesante-dentro-e-fuori.md:33`

- **Che cosa succede.** Chi fa le prove sul PC ha già fatto il passo 24 con i jar della 4p-1 o della 4p-2 e passa a quelli della 4p-3. La nota di riga 33 gli dice che i passi già fatti restano validi e non si rifanno, e che il nuovo si prova con m4p3-grafica-pesante.md. Apre quella checklist e a riga 21 legge che secchi, barche, ninfee, bottiglie e pennello li prova il passo 24 dell'altra: "qui non si rifà". Così il secchio, e con lui ItemReachMixin nel jar di produzione di 1.20.1-fabric, non lo prova nessuno, e la tabella degli esiti torna tutta OK.
- **Prove.** docs/test-in-gioco/m4p1-pesante-dentro-e-fuori.md:33: "I passi già fatti con i jar di prima restano validi e non si rifanno; ciò che la parte 4p-3 porta di nuovo si prova con la sua checklist"; fra i passi in cui si vede qualcosa di diverso (3, 5, 11, 14, 15, dal 18 al 23) il 24 non c'è. La parte nuova sta dentro il passo 24 (righe 281-284: "Il secchio, lontano come gli altri clic", "Con i jar di prima della parte 4p-3, su 1.20.1-fabric lì non si versava nulla"). docs/test-in-gioco/m4p3-grafica-pesante.md:21: "lo prova il passo 24 di m4p1-pesante-dentro-e-fuori.md: qui non si rifà". Che quella sia la sola prova dei jar finali lo dicono m4p1:120 ("Il cloud non prova ... quello di secchi, barche e simili (passi 1 e 24)") e la voce Verifica di docs/compat.md:325.
- **Smentite provate.** Il passo 1 della checklist nuova (riga 96) vede solo che l'aggancio si applica, non che l'acqua arriva. Resta minore per due motivi: nessun esito delle checklist per il PC è ancora tornato (docs/memoria/LEGGIMI.md:42), quindi oggi con ogni probabilità nessuno ha già fatto il 24, e un aggancio che non trova i suoi punti ferma il gioco già al passo 1.
- **Rimedio.** Una frase nella nota di riga 33: del passo 24 la parte "Il secchio, lontano come gli altri clic" è nuova e si fa anche se il 24 era già stato fatto con jar più vecchi. A m4p3-grafica-pesante.md:21 la stessa cosa: "lo prova il passo 24 ..., da fare con questi jar anche se lo avevi già fatto con quelli di prima". Nessun test: è un documento.
- **Cambia un pixel**: False. **Fiducia**: high

**Secondo lettore**: confirmed, minor, da correggere prima dell'unione: True. Ho provato a smentirlo e regge. `docs/test-in-gioco/m4p1-pesante-dentro-e-fuori.md:33` dice "I passi già fatti con i jar di prima restano validi e non si rifanno; ciò che la parte 4p-3 porta di nuovo si prova con la sua checklist", e non nomina il 24 né fra i passi cambiati (3, 5, 11, 14, 15, 18-23) né nei punti sotto. `m4p3-grafica-pesante.md:21` rimanda al passo 24 con "qui non si rifà", e né i suoi passi 1-21 né la sua tabella hanno il secchio: sta solo in `m4p1:281-284`.

Per 1.20.1-fabric la frase è anche falsa: su `main` (465d185) quella parte del 24 aveva l'esito opposto (non si versa nulla), quindi un OK vecchio oggi sarebbe un difetto. La nota va anche contro `docs/memoria/come-si-fa.md:179` (in testa si scrivono i passi che cambiano).

La decisione scritta (`task-13-contesto.md`) vuole la prova nel 24 e il solo rimando nella checklist nuova. Non dice che chi ha già fatto il 24 può saltarla.

Resta minore: dal PC non è ancora tornato nessun esito, e un aggancio che non trova i suoi punti ferma il gioco già al passo 1. Inoltre il passo 27 rifà il 24 su un server, per chi non lo ha già fatto.

**Sul rimedio**: Giusta e piccola. È solo testo e non tocca le corse finali: basta che entri prima di `main`. Così com'è, però, può creare un falso difetto.

1. La frase deve dire di rifare anche l'inizio del passo (`/gamemode survival`, `/exoframe debug wear heavy scrap`). In creativa, su 1.20.1-fabric, il raggio resta 5,0 (`SuitReach.blockRange`) e il bersaglio sta a 5,37 dagli occhi. Chi facesse in creativa solo il pezzo del secchio non vedrebbe versarsi l'acqua, e il passo gli dice di scriverlo come difetto.
2. Conviene dire dove va l'esito: alla riga 24 della tabella di `m4p1`, perché quella di `m4p3` ha solo i passi 1-21.
3. Nella stessa nota, "i passi restano come sono" diventa "restano come sono, tranne il secchio del passo 24, che è nuovo".
4. Toccando `m4p3:21`: il passo 24 prova solo il secchio. Barche, ninfee e bottiglie passano dallo stesso aggancio; il pennello ne ha un altro (`BrushReach120Mixin`) e al PC non lo prova nessun passo. "Lo prova il passo 24" va quindi ristretto al secchio.

`m4p3-grafica-pesante.md` la tiene chi coordina; `m4p1` può entrare nell'ondata.

**Come chiarirlo**:

## portata-2 (minor, before_this_piece, 1.20.1-forge): Su 1.20.1-forge, nel pesante, i cartelli e i menu dei blocchi in alto si chiudono da soli, e non è scritto fra i limiti

`docs/compat.md:478`

- **Che cosa succede.** In sopravvivenza, in piedi nel pesante, al decimo blocco da terra (quello del passo 24, che su questa variante ha il contorno e accetta il clic). (1) Si posa un cartello: la schermata si chiude al primo tick e il cartello resta vuoto; cliccarlo per riscriverlo fa lo stesso. Vale in pratica per tutte le celle dal nono strato in su e, più in basso, per quelle lontane di lato. (2) Cassa, barile, fornace, banco da lavoro, o il caricatore e la stazione della mod nello stesso posto: il clic riesce, il menu si apre e il server lo chiude al tick dopo. Nessun messaggio: il giocatore vede il contorno e poi una schermata che sparisce.
- **Prove.** Mira e clic misurano dagli occhi, a 4,455: FrameAttributesImpl.java:279 porta BLOCK_REACH a 5,75, GameRenderer.pick usa getBlockReach, handleUseItemOn usa canReach(pos, 1.5), cioè 7,25. Cartelli e menu misurano invece dai piedi [javap sul jar di Forge]: SignBlockEntity.playerIsTooFarAwayToEdit confronta distanceToSqr(x, y, z) dell'angolo del blocco con 64,0 (AbstractSignEditScreen.tick lo chiede a ogni tick e chiude); Container.stillValidBlockEntity e il lambda di AbstractContainerMenu.stillValid vogliono il centro entro BLOCK_REACH + 3,5 = 9,25 (ServerPlayer.tick chiama closeContainer). ChargerBlockEntity.java:295 e StationMenu.java:456 passano dagli stessi due metodi. Conto dal centro di una cella, in sopravvivenza: 110 celle alla portata con il menu che si chiude e 194 in cui un cartello appena posato si chiude subito; con il telaio di oggi e senza tuta, zero. Non è scritto: design exoframe pesante §3.4 (riga 181) nomina per Forge solo canReach, e docs/compat.md:478-482 elenca che cosa resta della portata senza questo caso.
- **Smentite provate.** Guardate le altre varianti. Su 1.21.1 cartelli e menu misurano dagli occhi con la portata (canInteractWithBlock(pos, 4.0)). Su Fabric 1.20.1 la mira scarta i blocchi con il centro a 8 o più dai piedi: nel conto nessun menu si chiude e nessun cartello posato resta fuori. Su Forge le barche e i carrelli con la cassa valgono fino a ENTITY_REACH + 5,0 = 9,5: non toccati. Nella mod non c'è nulla che lo eviti. È letto nel bytecode e calcolato, non visto nel client. Non nasce in questa parte: occhi e portata sono della 4p-1.
- **Rimedio.** Una voce in docs/compat.md, "Limiti noti e rinvii", accanto a quella di riga 478: su 1.20.1-forge, nel pesante, i cartelli con l'angolo oltre 8 blocchi dai piedi e i menu dei blocchi con il centro oltre 9,25 si chiudono da soli; basta salire di uno o due blocchi. Nessun codice: un aggancio in più per un caso raro non conviene. Se si vuole tenerlo vero, un test in mondo solo su quella variante: una cassa al decimo blocco, aperta e poi chiusa al tick dopo.
- **Cambia un pixel**: False. **Fiducia**: high

**Secondo lettore**: confirmed, minor, da correggere prima dell'unione: False. La catena è vera su 1.20.1-forge, seguita nel bytecode fino alla chiusura. Mira e clic misurano dagli occhi (5,75; il server accetta fino a 7,25 dal centro).
- Cartelli: `SignBlockEntity.playerIsTooFarAwayToEdit` vuole l'angolo del blocco entro 8 dai piedi, e `AbstractSignEditScreen.tick` lo chiede a ogni tick e chiude.
- Menu: `Container.stillValidBlockEntity` e `AbstractContainerMenu.stillValid` vogliono il centro entro BLOCK_REACH + 3,5 = 9,25 dai piedi, e `ServerPlayer.tick` chiude.

Nella mod nessuna guardia. Ho rifatto il conto con uno script mio e tornano gli stessi numeri: 110 celle con il menu che si chiude, 194 dove un cartello appena posato si chiude, zero in sopravvivenza con il telaio di oggi e senza tuta. Al decimo blocco del passo 24 il centro sta a 9,96 dai piedi e l'angolo del cartello a 9,14.

Nessun documento lo scrive: `docs/compat.md:279` dice solo che la stazione resta aperta "alla distanza del gioco base".

Due punti del rilievo non reggono:
- Il caricatore non ha una schermata (`m3c-giocarci.md:122`, `ChargerBlock.onClick`; l'unico menu registrato è quello della stazione).
- Su 1.20.1-fabric non è proprio zero: qualche cartello già posato, sull'orlo della portata, sta fino a 0,13 oltre gli 8. È lo 0,065% dei blocchi mirabili, contro il 22,5% di Forge; lo stampa anche lo script del primo lettore (119 su 111218).

La metà dei menu era già stata vista due volte e mai scritta: la revisione finale della 4p-1, seconda metà, la mise fra le cose non giudicate ("è una regola del loader"), l'ultima della 4p-2 la disse troppo rara per un difetto. Nelle carte non ho trovato un ruling di chi coordina. I cartelli invece sono nuovi, e cominciano più in basso.

Minore: raro, in pratica una sola variante, nulla si perde. È letto nel bytecode e calcolato, non visto nel client.

**Sul rimedio**: Giusta l'idea: una riga in `docs/compat.md` e nessun codice. Scartare la mira come su Fabric toglierebbe le costruzioni in alto, che è peggio. Il testo va corretto in quattro punti:

1. "Basta salire di uno o due blocchi" vale per i menu (93 celle ne chiedono uno, 17 due), ma 24 cartelli già posati su 256 ne chiedono tre. Scrivere "al più tre".
2. Il caricatore non va nominato; la stazione sì.
3. Dire da dove comincia, contando dal centro di una cella: dal nono blocco da terra tutti i cartelli, dal decimo tutti i menu. Più in basso solo quelli lontani di lato, dal quinto i cartelli e dall'ottavo i menu.
4. Se si nomina 1.20.1-fabric, scrivere "quasi mai", non "mai"; sulle due 1.21.1 non succede.

Il test in mondo non lo farei: fisserebbe una regola del loader, non nostra, e chiede una corsa pesante.

Non deve bloccare `main`: c'è dalla 4p-1, non rende falsa nessuna frase e nessuna corsa finale ne dipende. Il minore 37 dell'ondata apre però già la voce accanto in "Limiti noti e rinvii", quindi la riga può entrare lì quasi senza costo.

**Come chiarirlo**:

## Minori rimandati

- 22: **fix before merge**. Ancora aperto alla testa: tasks.test (build.gradle.kts:181-187) non dichiara input e la cache è accesa (gradle.properties:3), quindi un commit che cambia solo tools/art/exo.py, tools/art/heavy_design/checks.py, tools/art/gui_map.json o docs/arte/README.md può dare verde dalla cache; cercati in tutti i test, i file letti dal repository sono questi quattro.
- 23: **can stay**. Non dà mai verde su una cosa rotta: un osso senza cubes fa cadere il test, solo senza messaggio, e una misura con la virgola la rifiuta già HeavyGeometryTest (intValueExact, riga 750) nel pesante e il confronto con il generatore in tools/check_art.sh nel telaio di oggi.
- 24: **can stay**. Solo parole in un Javadoc (compat/impl/client/SuitRendererImpl.java:235): il verbo "conta" si ricava dalla frase prima; si aggiunge quando quel file si riapre per altro, non vale toccare una classe del gioco dopo le prove finali.
- 25: **can stay**. Solo copertura, e in parte c'è già: atlasRegionsHoldTheirOwnPatches pretende 2602 toppe usate da una faccia e dalla sua copia specchiata, e la geometria è confrontata byte per byte con il generatore in tools/check_art.sh.

## Visti e lasciati

- tools/check_jars.sh dà OK con una classe in più, non elencata, in mixin/, mixin/client/ o mixin/forge/ e con SuitReach.class tolta dal jar: provato sulle copie. Nessun testo promette il contrario, gli elenchi delle configurazioni sono confrontati per intero, le classi dell'altra versione sono cercate per nome (tools/check_jars.sh:226) e una classe non elencata non si carica mai.
- Su Fabric 1.20.1 il secchio versa anche su 24 blocchi del pavimento senza contorno: accettato da design §14.15 e scritto in docs/compat.md:478-482.
- In creativa valgono i numeri del gioco, e su Forge 1.20.1 il pennello si ferma a 5,0 con la mira a 6,25: voluto e scritto nella stessa voce.
- Acqua o oggetto fantasma per pochi tick quando client e server vedono la tuta in momenti diversi: è la previsione del gioco, corretta dalla risposta del server, e c'era già per la diversa altezza degli occhi.
- La spazzata della spada conta 9,0 da piedi a piedi sulle due Fabric e la portata sulle entità su NeoForge: regola del gioco e del loader per tutti, non riguarda la mira né questa parte.
- "Quattordici mire" nella checklist m4p1 (riga 82), in docs/compat.md:470 e nel design (riga 712), e "316 test" nella checklist m4p2: sono registri di allora, dove serve c'è scritto "di allora".
- Il passo della barca di m4p1_shots.sh non vede un raggio corto solo sul client, che manda comunque il pacchetto: la classe è comune ai due lati e (e3) la vuole nella sezione mixins.
- Un carrello con la cassa fra 8,0 e 8,95 sopra i piedi su Fabric 1.20.1 (menu valido fino a 8 dai piedi, mira sulle entità a 4,5): scheggia troppo rara, è la regola del gioco.
- Il controllo di FrameSight (5,0 dagli occhi, frame/FrameSight.java:23) per i comandi unlock, lock e remove: è più lungo della portata del pesante sulle entità (4,5), non più corto.

## Controllati e giusti

- frame/SuitReach.java:40-57: chi non è un giocatore, nessuna entità, chi non ha la tuta e chi è in creativa hanno il numero del gioco; il pesante 5,75; un'eccezione dà il numero del gioco e si scrive una volta sola. La stessa regola sui due lati, dal segnaposto del torso (client/HeavyReach.java:68, i due mixin).
- Chiamanti trovati con javap nei quattro jar: Item.getPlayerPOVHitResult da BoatItem, BottleItem, BucketItem, EnderEyeItem, PlaceOnWaterBlockItem e SpawnEggItem; ProjectileUtil.getHitResultOnViewVector solo da BrushItem. Nessun altro oggetto fa un raggio suo sui blocchi.
- Nessuno di quegli oggetti, né ServerGamePacketListenerImpl.handleUseItem, rifiuta sul server il punto più lontano; l'occhio di ender su una cornice già piena fra 5,0 e 5,75 non parte più a vuoto; BrushableBlockEntity.brush non misura distanze.
- mixin/fabric/ItemReachMixin.java:32-39: il metodo del jar di Fabric 1.20.1 carica 5,0 esattamente quattro volte e require = 4 le vuole tutte; su Forge 1.20.1 il secchio legge BLOCK_REACH + 0,5 e su 1.21.1 blockInteractionRange(), quindi lì l'aggancio non serve.
- mixin/BrushReach120Mixin.java:24-34: una sola chiamata con la costante 5,0 nei due jar 1.20.1, index = 2 giusto; il pennello usa la stessa regola a ogni tick (onUseTick rifà il raggio).
- Catena con un @ModifyConstant di un'altra mod sulla stessa costante, letta nel bytecode di Mixin 0.17.5 e 0.16.4 e di MixinExtras 0.5.5: nei due ordini si applicano tutti e due e il nostro passa per ultimo, come dice docs/compat.md.
- I quattro jar costruiti: nomi intermediary e SRG giusti dopo la rimappatura, ogni classe elencata c'è e nessuna classe avanza; le due configurazioni hanno lo stesso package ma sotto mixin/ non ci sono accessor né classi interne, quindi nessun caricamento si rifiuta; un server dedicato carica solo classi comuni.
- gametest/HeavyFrameGameTests.java:1333, 1346, 1367-1391: ogni pretesa cade per il difetto che nomina (5,56 dagli occhi con il pesante, 6,50 e 5,50 come controprove) e il finally toglie acqua, barche e blocchi, ferma l'oggetto in uso e svuota l'inventario.
- tools/client/m4p1_shots.sh:663-666 e la riga della barca in AIM_TARGETS (:732): barca a 5,342 dagli occhi, la barca si toglie senza oggetti a terra, la pila torna in mano prima del passo dopo; senza l'aggancio la sequenza si ferma lì (visto nelle prove della parte).
- tools/check_jars.sh:115-262 e :278-384 su copie: jar intatti OK, uscita 0; classe in più in mixin/fabric/, ItemReachMixin su un altro metodo, BrushReach120Mixin mancante (Fabric e Forge), su un'altra chiamata o con i nomi di Fabric nel jar Forge, ItemReachMixin nella configurazione comune: tutti FAIL.
- docs/compat.md:283-326 e :478-482, tools/README.md:16, tools/client/README.md:245, 263 e 271, design §14.15 e i Javadoc delle classi della portata: d'accordo con il codice; rifatti i conti 61, 37 e 24 blocchi, 5,37, 5,34, 5,56, 6,50 e 5,50, quindici mire, sette tipi di mixin.

## Non controllati

- Il limite dei cartelli e dei menu in alto è letto nel bytecode, non visto: lo decide un client 1.20.1-forge, nel pesante in sopravvivenza, che posa un cartello e apre una cassa al decimo blocco da terra.
- Un'altra mod con @ModifyConstant sulla costante 5,0 di Item.getPlayerPOVHitResult è dedotta dal bytecode: la decide una mod usa e getta nel client di 1.20.1-fabric, come già fatto per la mira.
- Il secchio nel jar di produzione di 1.20.1-fabric: lo decide il passo 24 della checklist m4p1 sul PC (vedi il primo rilievo).
- Il comportamento con una latenza vera fra clic e pacchetto mentre si mette o si toglie la tuta: letto nel codice; lo decide un server dedicato con un ritardo di rete e un secchio usato nell'attimo del cambio.
