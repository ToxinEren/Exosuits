# Rilettura a fondo dell'8c (`37ad3c6`): rilievi, verdetti e cio' che resta da vedere

## rientro-1. Chi indossa un telaio e scende in un buco largo uno dove ce n'è già uno piazzato resta chiuso: V è rifiutato, la mira prende solo il telaio sotto, e le sue gambe non si smontano mai

`src/main/java/com/toxineren/exoframes/frame/FrameInteractions.java:254`, minor, was_there_before, fiducia medium. Varianti: Tutte e quattro: il codice è comune, e la mira e la regola dello scavo in aria sono uguali nei quattro jar.

**Scenario.** Da soli, in sopravvivenza. Un telaio di oggi con i sei pezzi sta in fondo a un pozzo largo uno, per esempio quello rimasto dove si è morti scavando in giù. Si torna a prenderlo con un secondo telaio di oggi addosso e ci si cala dentro. I telai non fanno da ostacolo, quindi si arriva sul fondo con gli occhi (2,673) dentro il riquadro dell'altro (2,97). Da lì:
- V risponde "Another exoframe stands where yours would be left: move first", ma non c'è dove spostarsi.
- Il clic a mano vuota dice "You are already inside an exoframe".
- Scavare o posare non si può, perché la mira prende sempre il telaio sotto.
- I clic accovacciati tolgono l'armatura stivata, il busto, le braccia e la cella, e saltando anche l'elmo. Le due gambe mai: il telaio non si svuota, non torna oggetto, V resta rifiutato e il clic diventa muto.

Lo stesso succede con un pesante addosso sopra un pesante piazzato, e basta un buco profondo due (il salto arriva a 1,25 e il gradino della tuta è 1,0). Se ne accorge chi gioca: per uscire servono una perla di ender, un frutto del chorus, un piccone di diamante con Efficienza IV o V, un operatore, un altro giocatore che scava di lato, oppure morire.

Non succede con un telaio di oggi addosso sopra un pesante (a salti, accovacciati, si svuota). Non succede nemmeno con un pesante addosso sopra un telaio di oggi (gli occhi stanno sopra il riquadro, e si scava).

**Prova.** 1. FrameEntry.java:213-217: il punto di riposo è il pavimento sotto i piedi (restingSpot, 492-497). Se il riquadro in piedi tocca un telaio piazzato, `exit` dice FRAME_TAKEN e non cambia nulla.
2. FrameEntry.java:147-150: il clic in piedi a mano vuota finisce in ALREADY_INSIDE.
3. ExoframeEntity.java:164: il telaio si clicca, e `canBeCollidedWith` resta falso, quindi si scende fino in fondo. `ProjectileUtil.getEntityHitResult` (offset 74-111, letto nei quattro jar): un'entità il cui riquadro contiene gli occhi vince a distanza 0 e il colpo cade negli occhi. Quindi nessun blocco si può mirare, e `hit.y` è l'altezza degli occhi, non una scelta del giocatore.
4. FrameInteractions.java:236-243: `unmount` guarda solo la fascia di `hit.y`, poi la cella. L'oggetto telaio torna solo con `pieces()` vuoto (244-253), altrimenti il clic è un CONSUME muto (254).
5. FrameBuild.java:25 e 31: le gambe stanno sotto 1,1 e sotto 2,1. Con la tuta gli occhi accovacciati sono a 2,0955 e a 3,4925. Ho fatto girare le classi compilate `ClickZones` e `FrameBuild` su tutte le altezze di un salto: STANDARD su STANDARD e HEAVY su HEAVY lasciano sempre LEFT_LEG e RIGHT_LEG.
6. `exitRefusedOverAnotherFrame` (CarryOverGameTests.java:555) e `heavyExitIsRefusedWhereTheHeavyBoxTouchesAFrame` (HeavyFrameGameTests.java:702) fissano il rifiuto. Nessun test guarda chi non può spostarsi, e il design M3 §12.14 (riga 652) decide il rifiuto senza nominare questo caso.

Il commit libera chi è a piedi, non chi indossa già un telaio.

**Tentativi di smentirlo.** - Scavare saltando: gli occhi escono dal riquadro per 10 tick su 12 (9 con il pesante). In aria però si scava cinque volte più piano (`onGround` e il diviso 5,0, letti nei quattro jar), e il progresso si azzera appena la mira torna sul telaio (`Minecraft.continueAttack` chiama `stopDestroyBlock`, nei quattro jar). Sulla pietra un piccone di netherite senza incantesimi arriva al 40 % per salto.
- Posare un blocco sotto di sé: la faccia da cliccare sta dietro il riquadro del telaio.
- Secchio d'acqua: con la tuta non si galleggia (SuitMovement.java:45-50).
- `/exoframe remove` vuole un operatore (ExoframeCommand.java:153-154).
- Cose già decise: il caso non è nell'elenco delle regole. Il giudizio sul rilievo del pozzo nomina solo chi è a piedi sul telaio chiuso di un altro.

Resta raro, perché servono due telai nello stesso buco: per questo è `minor`. L'ho letto e calcolato, non visto giocando.

**Correzione proposta.** In fondo a `FrameInteractions.unmount`, al posto del CONSUME muto (riga 254): se gli occhi di chi clicca stanno nel riquadro del telaio (la condizione di `FrameEntry.eyesInside`, resa visibile nel package), togliere il primo pezzo rimasto. Cambia solo l'esito muto. Da fuori resta tutto com'è, e l'ordine fascia e poi cella non cambia, quindi il passo 27 della checklist resta giusto. Il telaio sotto si svuota, torna oggetto e V riesce. La stessa riga libera anche chi è a piedi dentro un telaio di oggi e non può rientrare per mancanza di posto.

Test in mondo accanto a `deadCellLetsYouBackInFromInsideTheFrame`, per le due corporature: in un pozzo largo uno, un giocatore con un telaio addosso sopra un suo telaio con sei pezzi e la cella. Otto clic accovacciati con il punto negli occhi danno sei pezzi, la cella e l'oggetto telaio; poi `FrameEntry.exit` è vero.

Non nasce con questo commit. Se ora non si tocca il codice, va scritto fra i limiti noti di `docs/compat.md` e fra i riporti.

**Secondo lettore: confirmed, minor.** Non sono riuscito a smentirlo. Ho rifatto la catena da capo nel codice e nel bytecode dei quattro jar. È letto e calcolato, non visto giocando.

La catena:
- V: `FrameEntry.exit` (righe 213-217) rifiuta se un altro telaio tocca il riquadro in piedi nel punto di riposo. `restingSpot` (492-517) dà sempre il pavimento del pozzo, anche a mezz'aria, quindi il rifiuto non cambia mai.
- Clic a mano vuota: `enter` risponde ALREADY_INSIDE (147-150).
- Mira: `ProjectileUtil.getEntityHitResult` (offset 79-113) dà distanza 0 all'entità che contiene gli occhi, e `GameRenderer.pick` la preferisce a ogni blocco. Il telaio piazzato è sempre mirabile (`ExoframeEntity.java:164`). In un pozzo largo uno lo scarto di lato è al massimo 0,2, contro 0,4 di mezzo riquadro: di lato gli occhi non ne escono mai.
- Clic accovacciati: ho compilato a parte `ClickZones` e `FrameBuild` e provato tutte le altezze del salto. Il clic cade fra 2,0955 e 2,97 con un telaio di oggi su uno di oggi, fra 3,49 e 4,74 con un pesante su un pesante. Le gambe stanno sotto 1,1 e sotto 2,1: non si raggiungono, e `unmount` finisce nel CONSUME muto di riga 254. Anche le due eccezioni del rilievo (corporature diverse) sono giuste.

Nessuna decisione lo vuole così. Il design M3 (riga 652) decide il rifiuto di V senza nominare chi non può spostarsi; il §12.14 del pesante parla solo di chi è a piedi. I due test del rifiuto (`CarryOverGameTests` 555, `HeavyFrameGameTests` 702) controllano solo il rifiuto.

Prima del commit era uguale: `FrameInteractions.java` non è nel commit, e il rifiuto di V e ALREADY_INSIDE non sono cambiati.

Due correzioni all'elenco delle uscite:
- Il piccone di diamante aiuta meno di quanto scritto. Con il telaio di oggi servono tre blocchi della stessa parete, mirabili al massimo per 10, 10 e 9 tick a salto. Sulla pietra Efficienza IV ne chiede 9 (al limite) e V 7; sulla deepslate non basta nemmeno V (14). Con il pesante i blocchi sono cinque e i due più bassi si mirano per 6 tick: V non basta nemmeno sulla pietra.
- Manca un'uscita comune: sabbia o ghiaia. Si posa sulla parete durante il salto, dal quinto blocco del pozzo in su (dal settimo con il pesante), e cade sul fondo. Ci si salta sopra, gli occhi superano il riquadro (3,673 contro 2,97) e si scava normalmente.

Resta `minor` perché è raro: servono due telai della stessa corporatura nello stesso buco largo uno, senza scala, con almeno una gamba montata su quello sotto. Chi ci finisce è però chiuso davvero finché non trova una di quelle uscite o muore. I due telai non si perdono.

**Sulla correzione.** Giusta e piccola, ma non copre tutto.

Perché è giusta:
- Cambia solo l'esito muto di riga 254. L'ordine fascia, cella, telaio vuoto resta, quindi il passo 27 della checklist vale ancora.
- I conti tornano per le due corporature: otto clic, nove se c'è armatura stivata. Telaio di oggi: busto, due braccia, cella, poi con la riga nuova elmo e due gambe, infine il telaio. Pesante: busto, due braccia, elmo, cella, poi con la riga nuova le due gambe, infine il telaio.
- `pieces()` è una `EnumMap`, quindi il primo pezzo rimasto è sempre lo stesso.
- Il test che oggi vuole il clic muto (`unmountTakesTheClickedArmThenTheCell`, `ExoframeGameTests` 1637-1669) usa un giocatore finto mai spostato vicino al telaio, quindi fuori dal riquadro: deve restare verde. Non l'ho eseguito.
- Vanno aggiornati il commento di `unmount` ("Altrimenti nulla") e il §12.14.

Che cosa non copre: chi finisce sul telaio bloccato di un altro resta chiuso, perché il controllo LOCKED (righe 108-111) viene prima di `unmount`. Vale con la tuta addosso e, caso già noto, a piedi.

Effetto da accettare: all'aperto, chi sta nel riquadro e tiene premuto il clic accovacciato smonta tutto fino all'oggetto, invece di fermarsi. Non si perde nulla, ma tocca la questione già aperta del clic tenuto.

Strada più completa, non provata: sul client, per chi indossa già un telaio e ha gli occhi nel riquadro di un altro, non far mirare quel telaio. Libererebbe anche dal telaio bloccato. Il §12.14 l'ha scartata per chi è a piedi, perché toglie il clic che fa rientrare e vuole un aggancio per ogni loader; per chi indossa resta solo il secondo motivo.

Ora non farei un commit in `src/` solo per questo. Lo scriverei nei limiti noti di `docs/compat.md` e nei riporti, con le uscite corrette: sabbia o ghiaia, una scala già nel pozzo, un operatore; perla e chorus solo se c'è un posto libero dove arrivare. Se un altro rilievo riapre comunque `src/`, questa correzione può andare con quello.

## viaggio-1. Chi arriva affondato di più di un blocco ha una sola altezza buona, il pavimento: un tappeto, una lastra o un gradino accanto al portale bastano a lasciare il pesante piantato

`src/main/java/com/toxineren/exoframes/frame/PortalArrival.java:39`, minor, was_there_before, fiducia high. Varianti: Tutte e quattro; solo il pesante (il telaio di oggi, alto 2,97, non affonda mai)

**Scenario.** Un pesante salta in un portale con l'interno alto 6, spostato di 0,3 dal piano del portale (il gioco conserva lo scarto, fino a 0,9). Il viaggio scatta con i piedi a 0,8164 dal pavimento. Il portale d'arrivo ha l'interno alto 3 e, dal lato dove il riquadro largo 0,8 sporge (basta uno scarto oltre 0,1), sul pavimento c'è un tappeto, una lastra, un gradino o almeno due strati di neve. I piedi arrivano 1,5161 sotto il pavimento. settle prova -1, che è dentro la riga di ossidiana sotto l'interno, e 0, dove il riquadro tocca il tappeto alto 0,0625. Nessuna delle due è libera: il giocatore resta piantato nel pavimento, non cammina finché non scava, e con V si ritrova nell'ossidiana. È il guasto che §12.14 voleva togliere, e se ne accorge il giocatore. Con un affondo sotto 1 lo stesso tappeto non fa danni, perché si provano 0 e +1. Conto fatto con la classe del gioco, scarto 0,3, un ingombro di quel tipo e arrivo alto 3: partendo da un interno alto 6 restano piantati 6 degli 8 tick in aria di un salto, da uno alto 5 l'unico tick in aria, da uno alto 7 4 su 11, da accovacciati in uno alto 5 2 su 7.

**Prova.** PortalArrival.java:38 dà Math.ceil(feet.y), cioè -1 per un affondo fra 1 e 2; PortalArrival.java:39-40 prova solo quella e la successiva, che è il pavimento stesso; PortalArrival.java:45 esce senza muovere. I piedi vengono da PortalShape.createPortalInfo (1.20.1) e NetherPortalBlock.createDimensionTransition (1.21.1): altezza = pavimento + (interno d'arrivo - 4,95) x frazione (offset 150), scarto dal piano conservato (offset 160). PortalShape.getRelativePosition limita la frazione d'altezza (123) ma non lo scarto (168). PortalShape.findCollisionFreePosition, che per gli altri cerca un posto libero, torna subito se l'altezza supera 4,0 (offset 17). CarpetBlock ha un riquadro di collisione alto 1/16. Il conto torna con le corse vere: 38 - 1,5161 = 36,4839 in <scratchpad>/m4p2/t8c/viaggio/verde-1.20.1-forge/campiona.log. Seconda faccia, solo ragionata: da un affondo di 1,95 basta che il client cada di 0,05 al suo primo tick e i piedi stanno a -2,0 esatti (nelle corse rosse si fermano proprio lì, y 36,0000 con il pavimento a 38). Se succede prima del tick della mod, le altezze provate sono -2 e -1, e si resta piantati anche con il pavimento libero.

**Tentativi di smentirlo.** L'altezza -1 non può essere libera: con uno scarto sotto 0,9 il riquadro sta sempre in parte sopra la riga di ossidiana. La ricerca del gioco non aiuta, salta chi è più alto di 4,0. +1 sarebbe libera: a carponi il riquadro arriva a 2,65, sotto i 3 dell'interno. È già deciso che nessuno si muove se nessuna delle due altezze è libera, ma da nessuna parte è scritto che oltre un blocco di affondo la seconda è il pavimento stesso, senza margine. Le corse vere e il test in mondo non hanno nulla ai lati, quindi non lo possono mostrare.

**Correzione proposta.** Arrivare fino a `above + 2.0`. Chi oggi viene sollevato bene non cambia, perché l'ordine resta dal basso, e in un interno alto 3 a +2 il riquadro (3,65) urta sempre l'architrave. Copre anche il caso dei -2,0 esatti. Aggiornare la frase del javadoc e di §12.14, che dicono due altezze. Prova, in `arrivalInsideTheFloorIsLiftedOntoIt`: un tappeto in (2, 3, 3), che tocca il riquadro del giocatore (x 2,9-3,7, z 3,2-4,0), e i piedi 1,95 sotto; attesa pavimento +1, oggi rossa. Il caso negativo -2,95 va portato a -3,95, perché con tre altezze -2,95 viene sollevato.

**Secondo lettore: confirmed, minor.** Vero, seguito fino al risultato sbagliato. `PortalArrival.java:38-39` prova `ceil(feet.y)` e l'altezza dopo. Con un affondo da 1,00 in su sono la riga di ossidiana, sempre occupata perché il riquadro copre sempre un pezzo della colonna del portale, e il pavimento stesso. Basta un tappeto dal lato dove il riquadro sporge e `settle` esce senza muovere nessuno. Con un mio modello (scarto 0,3, arrivo alto 3) resta piantato chi parte in 6 degli 8 tick in aria di un salto da un interno alto 6, in 1 su 1 da uno alto 5, in 4 su 11 da uno alto 7, in 2 su 7 da accovacciati in uno alto 5: gli stessi numeri del rilievo. Il gioco non aiuta: `findCollisionFreePosition` salta chi è più alto di 4,0. Anche la seconda faccia è vera nel conto: con i piedi a -2,0 esatti si resta fermi pure con il pavimento libero. Però il client comincia a cadere solo al suo secondo tick dopo l'arrivo, quindi serve un singhiozzo del server, e nessuna corsa la mostra.

La decisione che lo vuole così: il codice fa ciò che dice §12.14 (due altezze, altrimenti non si muove), il test in mondo lo tiene fermo con il caso -2,95, e «nessuno si muove se nessuna delle due è libera» è già deciso. Il buco sta nel design, che non dice che da un blocco di affondo in su la seconda altezza è il pavimento, senza margine. Lo confermo per questo, non perché il codice si stacchi dal design.

Prima del commit era peggio: restava piantato chiunque arrivasse affondato. È raro: servono il pesante, una partenza con l'interno alto 5, 6 o 7 (più alto solo in volo), i piedi staccati nel tick giusto, un arrivo alto 3 e un ostacolo basso proprio da quel lato. Nei portali fatti dal gioco i due lati di norma sono piani e liberi: `PortalForcer.createPortal` (307-324 su 1.20.1-forge) preferisce quei posti.

**Sulla correzione.** Giusto e piccolo. Ho rifatto il conto su ogni affondo da 0,01 a 1,95. In un interno alto 3, con un ostacolo alto fino a un blocco, oggi restano piantati 96 affondi su 195, con `above + 2.0` nessuno. Chi oggi viene sollevato finisce alla stessa altezza. Dentro un portale non si passa mai il soffitto, perché a +2 il riquadro urta l'architrave. In un interno alto 4 sparisce anche il caso del muretto.

Non copre: un ostacolo più alto di un blocco accanto a un arrivo alto 3 (muretto, staccionata, parete), dove nessuna altezza va bene; i piedi a -2,0 esatti accanto a un tappeto.

Una variante un po' migliore: partire da `Math.floor(feet.y) + 1.0` invece che da `Math.ceil(feet.y)`, con lo stesso `+ 2.0`. Con i piedi su un'altezza intera `ceil` riprova il posto in cui già non si entra; così si copre anche l'ultimo caso.

Che cosa può rompere: la salita massima passa da 2 blocchi scarsi a 3 scarsi (3 giusti con la variante), anche nei cambi di dimensione che non sono portali. Da un vano alto 1 si può passare un soffitto spesso 1; oggi succede già, ma solo con i piedi a un'altezza non intera. Vale anche per uno spettatore con la tuta dentro i blocchi: se si tocca il metodo conviene aggiungere `player.isSpectator()` all'uscita anticipata, il minor già annotato dalla revisione.

Cambia una decisione scritta: vanno aggiornati §12.14, il javadoc di `settle` e quello del test. Le prove proposte reggono: il tappeto in (2, 3, 3) tocca il riquadro, e il caso negativo a -3,95 resta fermo perché il pavimento del test è spesso tre.

Da sola non vale un commit. Se `src/` si riapre comunque (Task 8e), va fatta insieme a viaggio-3: con tre altezze il posto sbagliato di viaggio-3 si trova più facilmente. Se non si fa, basta una riga nei limiti.

## viaggio-2. Nel tick in cui viene sollevato il pesante è ancora in piedi: se gli occhi cadono nella cornice o nel soffitto perde mezzo cuore

`src/main/java/com/toxineren/exoframes/frame/PortalArrival.java:41`, minor, born_with_this_commit, fiducia high. Varianti: Tutte e quattro; solo il pesante

**Scenario.** Un pesante salta in un portale alto 6 e arriva in uno con l'interno alto 4. Vale anche per un arrivo alto 3 con un blocco pieno subito sopra la cornice, o per un arrivo alto 3 viaggiando accovacciato. Il client ha già confermato il teletrasporto del gioco prima del tick dopo: succede in giocatore singolo, in rete locale o con poca latenza. settle lo porta sul pavimento, ma la posa resta STANDING fino in fondo al tick. Gli occhi finiscono 4,455 sopra il pavimento (3,4925 da accovacciato), dentro l'ossidiana, e il gioco dà un colpo di soffocamento: mezzo cuore, che la corazza non ferma. Prima del commit, nell'interno alto 4 con un affondo oltre 0,455, gli occhi stavano sotto la cornice e quel colpo non c'era (c'era però il pesante piantato). Con un affondo più piccolo si soffocava già, e di continuo: lì il commit migliora, resta solo il primo colpo.

**Prova.** SuitTick.java:172 chiama settle da PLAYER_PRE, in testa a Player.tick. PortalArrival.java:41 sposta i piedi e non tocca la posa. La posa la sceglie Player.updatePlayerPose (offset 23 e 160 su 1.20.1-forge e 1.21.1-neoforge, 7 e 145 sui due Fabric), quasi in fondo a Player.tick. In mezzo c'è LivingEntity.baseTick: isInWall (105 su 1.20.1, 116 su 1.21.1) e hurt(inWall, 1) (120 e 131). Entity.isInWall guarda getEyePosition (offset 35), cioè gli occhi della posa in piedi. L'unica protezione è ServerPlayer.isInvulnerableTo, offset 12, isChangingDimension: cade quando il client conferma (handleAcceptTeleportPacket 123-130). Che la conferma possa arrivare prima di settle lo mostra <scratchpad>/m4p2/t8c/viaggio/1.20.1-forge-verde/campiona.log, la prima stesura senza resetPosition: salute 19,0 a 0,21 s. Se la conferma fosse arrivata dopo il teletrasporto di settle sarebbe stata ignorata, e il giocatore sarebbe rimasto protetto.

**Tentativi di smentirlo.** Chi arriva con i piedi a terra è già a carponi alla fine del tick del viaggio, quindi non prende il colpo. Nelle due corse finali e al passo 25 della checklist all'altezza degli occhi c'è aria: la salute resta 20 e non lo possono mostrare. Il test in mondo ha gli occhi a 7,455, nell'aria sopra il soffitto, e non guarda né la salute né isInWall. La mod non ferma quel danno: nella corsa citata la salute è scesa di un punto intero.

**Correzione proposta.** In settle, dopo `resetPosition()`, `player.setPose(Pose.SWIMMING)`: riquadro e occhi cambiano subito (Entity.onSyncedDataUpdated chiama refreshDimensions per DATA_POSE) e in fondo allo stesso tick il gioco sceglie da sé la posa finale. Prova, in `arrivalInsideTheFloorIsLiftedOntoIt`: pietra anche a y relativa 7 e, subito dopo il tick della mod, posa SWIMMING e `player.isInWall()` falso. Non la salute: il giocatore finto è appena creato e per 60 tick non prende danni.

**Secondo lettore: confirmed, minor.** Vero: ho cercato una guardia e non c'è. `settle` gira in testa a `Player.tick` e sposta solo i piedi. `LivingEntity.baseTick` guarda `isInWall` (102 su 1.20.1-forge, 113 su 1.21.1-fabric) e colpisce (117 e 128) prima che `Player.updatePlayerPose` metta a carponi, quasi in fondo a `Player.tick` (389 e 384). `Entity.isInWall` usa gli occhi della posa che c'è ancora: 4,455 sopra il pavimento in piedi, 3,4925 da accovacciato. L'unica protezione, `isChangingDimension` in `ServerPlayer.isInvulnerableTo` (9), cade con la conferma del client. Che la conferma possa arrivare prima di `settle` lo prova la corsa `1.20.1-forge-verde`, salute 19,0 a 0,21 s, con client e server sulla stessa macchina.

Quanto pesa: un colpo solo, mezzo cuore, non in creativa. Bisogna arrivare affondati, con poca latenza, in un interno alto 4, oppure alto 3 con un blocco pieno sopra la cornice o viaggiando accovacciati. Quasi nessuno lo noterebbe.

Prima del commit il gioco dava già questi colpi, e di continuo, quando gli occhi cadevano nella cornice (`rosso-1.21.1-neoforge`: salute 19,0 con i piedi a 36,9120). Nell'interno alto 4 con un affondo oltre 0,455 non li dava, ma il giocatore restava piantato. Nel complesso il commit migliora.

**Sulla correzione.** Giusto, una riga, completo per chi viene sollevato. `setPose` passa da `onSyncedDataUpdated` a `refreshDimensions`, che aggiorna subito riquadro e occhi; lo spostamento che il gioco può fare lì salta i giocatori (139-143 su 1.20.1-forge). A carponi gli occhi stanno a 1,10, dentro il riquadro appena trovato libero, quindi `isInWall` non può più essere vero. In fondo allo stesso tick `updatePlayerPose` sceglie di nuovo da sé: in un portale basso resta a carponi, altrove mette la posa giusta. Non vedo che cosa possa rompere.

La prova proposta va bene: pietra anche a y relativa 7, poi posa `SWIMMING` e `isInWall()` falso subito dopo il tick della mod, prima di `doTick`.

Non aiuta chi non viene sollevato perché nessuna altezza è libera: quello resta in piedi e può soffocare come prima, ed è il caso di viaggio-1. Da sola non vale un commit; se `src/` si riapre comunque, costa una riga.

## viaggio-3. Su 1.20.1, se una mod o un datapack cambia dimensione a chi indossa la tuta dentro il suo tick, settle giudica le coordinate di prima e può fermarlo lì invece che a destinazione

`src/main/java/com/toxineren/exoframes/frame/SuitTick.java:172`, minor, born_with_this_commit, fiducia medium. Varianti: 1.20.1-forge e 1.20.1-fabric, tutti e due i telai. Le due 1.21.1 no: lì teleportTo passa da changeDimension, che prende nota del posto nuovo

**Scenario.** Nel Nether, con la tuta addosso, un giocatore finisce di usare una pergamena o una pozione di ritorno di un'altra mod; oppure la ricompensa di un progresso (location, consume_item, enter_block) esegue `execute in minecraft:overworld run tp @s 2000 70 2000`. Finché il client non conferma, il server lo tiene alle coordinate di prima, ma nel mondo nuovo. Al tick dopo settle giudica quel punto. Se lì il chunk è caricato (vicino al punto di rinascita del mondo, a un altro giocatore, a un chunk forzato), il riquadro a carponi urta il terreno e una delle due altezze è libera, il teletrasporto di settle prende il posto di quello in attesa. Il giocatore resta lì invece di arrivare a destinazione, e la pergamena è consumata. Prima del commit arrivava dove doveva.

**Prova.** ServerPlayer.teleportTo(ServerLevel, ...) verso un altro livello su 1.20.1 fa moveTo, setServerLevel e connection.teleport (forge 181, 186, 213; fabric 170, 175, 202), senza resetPosition; changeDimension invece lo chiama (forge 142, fabric 362). Dentro doTick girano la fine dell'uso di un oggetto (LivingEntity.tick, updatingUsingItem, completeUsingItem), gli effetti e le ricompense dei progressi (ServerPlayer.doTick 479-486, AdvancementRewards.grant 262-284). In fondo allo stesso ServerGamePacketListenerImpl.tick l'offset 111 rimette il giocatore in firstGoodX/Y/Z, presi a 29: coordinate vecchie, livello nuovo. Al tick dopo SuitTick.java:168-172 vede la dimensione nuova e chiama settle con quella posizione. PortalArrival.java:41 manda un secondo teletrasporto: awaitingPositionFromClient diventa il posto sbagliato e awaitingTeleport passa a N+1 (teleport 142 e 153). La conferma di N, che lo avrebbe portato a destinazione (handleAcceptTeleportPacket 80), viene ignorata (offset 20).

**Tentativi di smentirlo.** /tp dalla chat, i blocchi dei comandi e le funzioni con il tag tick girano fuori da doTick, e resetPosition a 29 prende il posto nuovo. Se il chunk delle vecchie coordinate non è caricato, noCollision dà vero e non succede nulla. Se la conferma arriva prima del tick dopo, il posto è quello giusto. Il gioco da solo, senza mod né datapack, non ha una strada così. Serve anche un posto libero entro due blocchi, quindi è raro: per questo è minore. Il rapporto dell'esecuzione (§7.3) dice che settle vale per ogni cambio di dimensione e che non ci vede un danno: questo è un danno.

**Correzione proposta.** In SuitTick.java:172 chiamare settle solo se le coordinate sono cambiate dal tick prima: `if (!pos.equals(r.lastPos))`. In quello stato sono identiche a quelle del tick prima, perché le rimette absMoveTo e i pacchetti di movimento sono scartati finché manca la conferma. Chi arriva affondato da un portale ha invece almeno l'altezza diversa. Prova: un tick nel Nether e uno nel mondo normale alle stesse coordinate, dentro un pavimento, non spostano il giocatore. `returnFromTheNether` oggi fa il tick nel Nether proprio nel punto d'arrivo: va fatto qualche blocco più in là, altrimenti il test che c'è diventa rosso.

**Secondo lettore: confirmed, minor.** Vero, letto nel bytecode delle due 1.20.1; nessuna corsa lo mostra. `ServerPlayer.teleportTo(ServerLevel, ...)` verso un altro livello fa `moveTo`, `setServerLevel` e `connection.teleport` (forge 181, 186, 213; fabric 170, 175, 202) senza `resetPosition`, che invece `changeDimension` chiama (142 nella lambda di forge, 362 su fabric). Se succede dentro `doTick`, in fondo allo stesso tick la connessione rimette il giocatore alle coordinate di prima (`resetPosition` 29, `absMoveTo` 111), ma nel mondo nuovo, e scarta i suoi movimenti finché manca la conferma (`handleMovePlayer`, 86-103). Al tick dopo `SuitTick.java:168-172` chiama `settle` su quel punto. Se lo solleva, `connection.teleport` cambia il posto atteso e il numero (142, 147-153), e la conferma che portava a destinazione viene ignorata (13-20).

Dentro `doTick` girano davvero la fine dell'uso di un oggetto (`completeUsingItem`, `finishUsingItem`) e il progresso `location` (`ServerPlayer.doTick` 473-486), con le funzioni di ricompensa.

Nasce con questo commit: prima, alla conferma, si arrivava a destinazione. È raro: il gioco da solo non ha una strada così, perché i portali passano da `changeDimension`, e `/tp`, blocchi dei comandi e funzioni a tick girano fuori da `doTick`. Servono un'altra mod o un datapack, la tuta addosso, la conferma non ancora arrivata, il chunk delle vecchie coordinate caricato di là (se manca, `BlockCollisions` lo salta e `noCollision` dà vero), quel punto dentro il terreno e un'altezza libera fra le due provate. Il danno è un arrivo nel posto sbagliato e l'oggetto consumato, nient'altro. Su 1.21.1 non succede: `teleportTo` passa da `changeDimension` (67).

**Sulla correzione.** Giusto e piccolo. In quello stato la posizione è identica a `r.lastPos`: `resetPosition` la prende subito prima di `doTick`, `absMoveTo` la rimette e i pacchetti di movimento sono scartati. Un arrivo affondato da un portale ha invece almeno l'altezza diversa, quindi il caso buono non si perde. `player.isChangingDimension()` al posto del confronto non andrebbe bene: in giocatore singolo la conferma può arrivare prima del tick e si perderebbe il caso buono.

Che cosa toglie: chi cambia dimensione restando alle stesse coordinate (un portale di un'altra mod, o `/execute in ... run tp @s ~ ~ ~` fra due dimensioni con la stessa scala) e finisce nel pavimento non viene più sollevato. Era così prima del commit, e §12.14 parla solo di portali.

Nel test `returnFromTheNether` va cambiato per forza: oggi fa il tick nel Nether proprio nel punto d'arrivo. Con il rimedio il caso buono diventerebbe rosso, e i casi negativi (0,0, 0,4, -2,95) passerebbero senza nemmeno chiamare `settle`, cioè non potrebbero più fallire. Il tick nel Nether va fatto qualche blocco più in là, per tutti i casi. In più serve la prova nuova: stesse coordinate nei due mondi, dentro un pavimento, il giocatore non si muove.

Da sola non vale un commit. Se si allarga la ricerca di viaggio-1 va fatta insieme, perché con tre altezze il posto sbagliato si trova più spesso.

# Non chiuso leggendo

- (caricamento) L'aspetto da lontano in un client vero sulle due varianti Fabric: agli atti ci sono solo gli scatti di 1.20.1-forge e 1.21.1-neoforge, e il bytecode dice che la strada e' la stessa. Lo chiude la stessa sequenza (vista 8 chunk, simulazione 3, server riavviato, giocatore a 49 blocchi) su 1.20.1-fabric e 1.21.1-fabric: i telai devono avere i pezzi da subito.
- (caricamento) Una mod che carica le entita' su un suo thread o in un livello suo: dalla lettura la guardia del thread fa saltare il registro e il primo tick rimedia. Lo chiude un riavvio con una mod del genere installata: i telai hanno i pezzi dopo il primo tick e nessuna riga del log nomina la mod.
- (caricamento) Il tempo vero con centinaia di telai in un chunk: l'ho solo stimato leggendo il codice. Lo chiude un riavvio del server con circa 300 telai in un chunk dello spawn, meta' con armatura stivata, confrontando il tempo scritto nella riga Done con e senza la lettura.
- (rientro) Rientro a secco nel client vero sulle due varianti Fabric: il rapporto lo dà provato solo su 1.20.1-forge e 1.21.1-neoforge. Il codice è comune e `handleInteract` dei due jar Fabric segue le stesse regole. Lo chiude il passo 27 della checklist m4p2 su una variante Fabric.
- (rientro) Telaio indossato senza cella nel client vero: il rapporto dice che non è stato provato su nessuna variante. Lo chiudono la parte "Senza cella" del passo 27 (nell'HUD "No cell") e poi R con una cella carica nell'inventario (la percentuale torna).
- (rientro) Il pozzo con due telai del rilievo non l'ho visto giocando. Lo chiude una prova in sopravvivenza: due telai di oggi in un pozzo largo uno, V, poi clic accovacciati a mano vuota, da fermi e saltando. Se restano le due gambe e V è ancora rifiutato, è confermato.
- (rientro) Client ostile che clicca da un letto: `handleInteract` non guarda il sonno ed `enter` non sveglia il giocatore. Con la cella carica era già così, e non ci vedo un guadagno. Lo chiude un test in mondo che chiama `enter` con un giocatore che dorme e guarda posa, posizione e letto al risveglio.
- (viaggio) Il sollevamento con un client vero sulle due varianti Fabric: le corse vere sono solo su 1.20.1-forge e 1.21.1-neoforge. Il bytecode del gioco è uguale; lo chiude un viaggio saltando su 1.20.1-fabric e uno su 1.21.1-fabric, con i piedi sul pavimento all'arrivo.
- (viaggio) Quanto spesso, in giocatore singolo, la conferma del client arriva prima di settle, cioè quanto spesso si perde il mezzo cuore del secondo rilievo: guardare la salute in quattro viaggi saltando verso un portale d'arrivo alto 4, o accovacciati verso uno alto 3.
- (viaggio) Se il client può cadere a -2,0 esatti prima del tick della mod (seconda faccia del primo rilievo): scrivere nel registro la y che settle legge, partendo con un salto da un portale alto 5 verso uno alto 3, anche con un client sotto i 20 fotogrammi al secondo.
- (viaggio) Il terzo rilievo con una mod o un datapack veri: su 1.20.1, dal Nether e da coordinate vicine al punto di rinascita del mondo, una ricompensa di un progresso che esegue `execute in minecraft:overworld run tp` lontano. Si vede da dove finisce il giocatore.
- (viaggio) Mod contro i trucchi e portali di altre mod: il loro codice non è qui. Lo chiude un viaggio saltando su un server che le ha, leggendo il registro.
