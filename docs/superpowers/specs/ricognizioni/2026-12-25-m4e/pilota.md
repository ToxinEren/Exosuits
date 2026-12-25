# 4e, preparazione: le braccia del pilota e la posa d'ingresso

Studio di sola lettura, 25/12/2026, ramo `m4b2-verniciare` a 9d40c5b. Nessun codice cambiato, niente Gradle, client o server.

**Come leggere le prove.** I percorsi Java sono relativi al package della mod (`src/main/java/…/exoframes/`). `@n` è l'offset del bytecode nei jar del gioco delle quattro varianti; se non c'è scritta una versione, vale per tutte e quattro. "px tuta" sono i pixel del modello non scalato: uno vale S pixel del giocatore (S 1,65 nel telaio di oggi, 3 nel pesante). "Apertura" è la rotazione in fuori del braccio attorno al suo perno, sull'asse z.
- [letto]: la riga o il bytecode l'ho aperto.
- [misurato]: numero di una prova mia. Per la geometria, una scena di scatole costruita dai due `.geo.json` con le pose del gioco (controllata: fermo, zero contatti nelle due corporature, come vuole il generatore), camera a 4 blocchi (6 nel pesante, come nel gioco), campo 70. Per la libreria, un banco con le sole classi di GeckoLib 4.8.4 e 4.9.3, che danno gli stessi risultati.
- [dedotto]: ragionamento sui fatti letti o misurati.

Nel client vero non ho visto nulla, a parte gli scatti già committati.

## In breve

1. Fra la posa e il disegno del giocatore non passa nessun aggancio nostro e nessun evento dei loader (A1-A3). Per girare le braccia del pilota lì serve un aggancio nuovo, o una delle strade di A4.
2. ANI-06 da fermo vale poco. La mano del pilota è già nella gabbia del braccio della tuta, sull'impugnatura. Si può aprire di 11-12 gradi al più, poi entra nell'acciaio, e nessuna rotazione la porta dentro il braccio meccanico (A7-A9). Si vede solo senza il pezzo di quel braccio (A10).
3. La tuta copia la posa dopo che il pilota è stato disegnato. Un giro fatto prima del disegno arriva quindi anche alla tuta, se non lo si toglie (A14).
4. La posa d'ingresso non vuole mixin nuovi, se si apre **solo la tuta**: con le braccia del pilota nella posa del gioco e quelle della tuta aperte fino a 45 gradi, da fermi non nasce nessun contatto, nelle due corporature (A22). È la tuta che si chiude attorno al pilota.
5. La forma più sicura è un'aggiunta alla rotazione z delle braccia che scende a zero esatto, non una mescola fra due pose (A26).

## 1. Gli agganci di oggi (domanda 1)

**A1** [letto] L'ordine dentro `LivingEntityRenderer.render` è lo stesso sulle quattro varianti:

| variante | `scale` (la coda è `onScale`) | `setupAnim` | `getRenderType` | `renderToBuffer` | strati | `popPose` |
|---|---|---|---|---|---|---|
| 1.20.1-fabric | @319 | @423 | @478 | @538 | @601 | @609 |
| 1.20.1-forge | @374 | @476 | @531 | @591 | @654 | @662 |
| 1.21.1-fabric | @347 | @451 | @506 | @563 | @626 | @634 |
| 1.21.1-neoforge | @408 | @511 | @566 | @623 | @686 | @694 |

**A2** [letto] I nostri punti d'ingresso, nell'ordine in cui girano per un giocatore:

| punto | dove | quando | `partialTick` |
|---|---|---|---|
| `PilotPose.onModelPrepared` (spegne le parti coperte) | `mixin/client/PlayerRendererMixin.java:49-57` | in `PlayerRenderer.render`, dopo `setModelProperties` @2 e prima di `super.render` | il gestore lo riceve e non lo passa |
| `PilotPose.onScale` (solleva il pilota) | `PlayerRendererMixin.java:42-47` | prima di `setupAnim` | come sopra |
| `PilotPose.onBeforeHand`, `onAfterHand` | `mixin/client/ItemInHandLayerMixin.java:28-37, 39-49` | strato dell'oggetto, a corpo già disegnato, solo con un oggetto in mano | non c'è |
| `SuitLayer.render` (la tuta) | `client/SuitLayer.java:45-62` | strato nostro, dopo i dieci del gioco | c'è |
| `FirstPersonArm.onHandPrepared` | `PlayerRendererMixin.java:59-72` | prima persona, dopo il `setupAnim` di `renderHand` | non c'è |

**A3** [letto] Fra `setupAnim` e `renderToBuffer` il gioco chiama solo `isBodyVisible`, `isInvisibleTo`, `shouldEntityAppearGlowing`, `getRenderType`, `getBuffer`, `getWhiteOverlayProgress` e `getOverlayCoords`. Gli eventi di Forge e NeoForge stanno ai due capi: `RenderLivingEvent.Pre` @3 e `Post` @681 (Forge) o @713 (NeoForge), `RenderPlayerEvent.Pre` @8 e `Post` @49 o @55 in `PlayerRenderer.render`. Fabric non ne ha (`docs/compat.md:296`). Di quelle chiamate una sola finisce in un metodo di `PlayerRenderer`: `getTextureLocation`, da `getRenderType` @2.

**A4** [dedotto] Un posto già pronto quindi **non c'è**. Le strade, con il loro costo:
- **(a)** Una classe mixin nuova su `LivingEntityRenderer.render`, dopo la chiamata a `setupAnim`. La chiamata è una sola e ha la stessa firma sulle quattro varianti [letto]. Gira per ogni creatura, quindi filtra subito il giocatore. Va aggiunta ai due JSON (`resources-mc1.20.1/…mixins.json:11-18`, `resources-mc1.21.1/…mixins.json:10-17`), a `tools/check_jars.sh:165` con i bersagli di `:167` e seguenti, a `docs/compat.md` e al design.
- **(b)** Un aggancio in più nel `PlayerRendererMixin` che c'è già, su `getTextureLocation`: nessuna classe nuova. Ma è un getter che uno strato può richiamare, quindi serve una guardia "una volta per disegno", ed è un posto che nessuno si aspetta.
- **(c)** Un metodo `getRenderType` aggiunto a `PlayerRenderer` dal mixin: insolito, e in conflitto con chi fa lo stesso.
- **(d)** Nessun aggancio: `onModelPrepared` spegne le braccia del pilota e `SuitLayer` le disegna girate. Va rifatto ciò che il gioco decide da sé (tipo di disegno, rosso del danno, trasparenza da invisibile, contorno), e non si distingue un braccio spento da noi da uno spento da un'altra mod.

**A5** [letto] Differenze fra le versioni in questo tratto: su 1.21.1 `setupRotations` ha un float in più (la scala dell'entità) e `renderToBuffer` prende il colore come un intero, su 1.20.1 come quattro float. La firma di `setupAnim` non cambia. La chiamata copia maniche, pantaloni e giacca **dentro** `PlayerModel.setupAnim` (@21-65): chi gira un braccio dopo deve ricopiare la manica.

## 2. Dove stanno le braccia (domanda 2)

**A6** [misurato] La spalla del pilota sta a (∓3,03; 22,80) px tuta, quella della tuta a (∓5; 22): 3,25 px del giocatore più in fuori e 1,3 più in basso. Nel pesante la spalla della tuta è 10 px più in fuori e 8 più in alto.

**A7** [misurato] Nel telaio di oggi, da fermo, il centro della mano è a (−3,64; 16,74) px tuta, sopra l'impugnatura `grip` (x da −6,25 a −3,25, y da 16 a 16,5, `tools/art/designs/frame.py:158`), dentro la gabbia di `frameRightArm`, che si muove con il braccio della tuta. Zero contatti, anche con la manica a +0,25. Quindi le braccia pendono ma **tengono già i comandi**: il disegno del generatore è fatto così (`docs/arte/README.md:119`).

**A8** [misurato] Quanto si può aprire: 10,7 gradi centrano la mano sull'impugnatura; fino a 12 il braccio è libero; da 13-14 tocca la parete della gabbia (`arm_cage_wall`, `frame.py:155`). Parte del braccio dentro le scatole del telaio, con la manica: 4% a 16 gradi, 13% a 25, 25% a 35, 34% a 45, 39% a 55. La manica sfiora la testa del telaio già da 5 gradi (0,4%). Con la skin sottile la parete si tocca da 21 gradi, 19 con la manica.

**A9** [misurato] **Nessuna rotazione mette il braccio del pilota dentro quello della tuta.** Le scatole del braccio meccanico sono piene, e dal perno del pilota il gomito della tuta dista 15,4 px (a 51,7 gradi), l'avambraccio 20,0 (a 35,9), il palmo 24,8 (a 26,6), mentre il braccio del pilota dal suo perno arriva a 10. A 51,7 gradi la mano è in mezzo alla parete della gabbia.

**A10** [misurato] Quanto si vede delle due braccia, in pixel visti e in parte della loro sagoma:

| caso, fermo | fronte | fronte da 25° sopra | tre quarti | lato | dietro 3/4 | dietro |
|---|---|---|---|---|---|---|
| oggi, telaio nudo | 478 (31%) | 152 (10%) | 114 (6%) | 0 | 29 (1,5%) | 0 |
| oggi, nudo, aperte di 10,7° | 396 (26%) | 110 | 148 | 0 | 27 | 0 |
| oggi, nudo, aperte di 45° | 112 | 138 | 45 | 0 | 17 | 0 |
| oggi, solo il torso | 0 | 44 (3%) | 0 | 0 | 2 | 0 |
| oggi, con il pezzo del braccio | quel braccio è spento (`client/PilotPose.java:97-102`) [letto] | | | | | |
| pesante senza torso | 198 (28%) | 168 (25%) | 109 (12%) | 0 | 0 | 0 |
| pesante con il torso | pilota tutto spento (`PilotPose.java:105-107`) [letto] | | | | | |

Di fronte, aprirle le fa vedere **meno**: escono dalla finestra del petto e finiscono dietro il telaio.

**A11** [misurato] Camminando, telaio nudo, la parte delle braccia già oggi dentro il telaio è 1,1% a ±15 gradi di oscillazione, 2,1% a 30, 8,7% a 49, 9,1% a 57. L'apertura di 10,7 gradi non aiuta: a 49 gradi il braccio che va indietro passa dal 9,4 al 12,6% dentro il busto. La mano scivola sull'impugnatura di 1,1-1,2 px [dedotto], come dice `docs/arte/README.md:135`. Da accovacciato il 14% delle braccia è già nella testa del telaio.

**A12** [misurato] **Nel pesante l'apertura fa solo danno.** L'abitacolo è largo 8,25 px per lato e le braccia arrivano a 8: con la manica non resta aria. A 1 grado la faccia esterna della manica è già nella parete (8,7% del braccio), a 6 gradi 10,5% e la manica spunta dal fianco della tuta, a 30 21,8%. L'ondeggio da fermi del gioco (z da 0 a 0,1 rad, cioè 0-5,7 gradi, periodo 70 tick: `AnimationUtils.bobModelPart`, stesse costanti sulle quattro [letto]) lo fa già oggi: oltre 0,08 rad la manica affiora da dietro di tre quarti, circa il 30% del tempo, solo senza torso. Camminando è cosa nota e accettata (design del pesante, riga 157); da fermi non ne ho trovato cenno nei documenti, e nel client non l'ho guardato.

**A13** [dedotto] In sintesi per ANI-06: nel pesante con il torso, e nel telaio di oggi con i pezzi delle braccia, è lavoro invisibile; nel pesante senza torso peggiora; nel telaio di oggi nudo sposta la mano di 1,1 px tuta; il disegno del proprietario (braccia allargate dentro i bracci, design M3 §4.7, riga 109) si ottiene solo se si apre anche il braccio della tuta (A23).

## 3. L'ordine della copia (domanda 3)

**A14** [letto] Oggi: posa, disegno del pilota, strati del gioco, **poi** la copia. `SuitLayer.render` (`SuitLayer.java:58`) passa il modello del giocatore a `SuitDraw.draw` (`client/SuitDraw.java:86`), a `SuitRendererImpl.draw` (`compat/impl/client/SuitRendererImpl.java:115-140`) e a `applyBaseTransformations` di GeckoLib (`GeoArmorRenderer` 4.8.4:491, 4.9.3:592; due righe e una prima su Fabric). La copia prende rotazione (x e y con il segno cambiato, **z uguale**: `RenderUtils` 4.8.4:203, `RenderUtil` 4.9.3:216) e posizione, non la scala, e si rifà nella passata delle luci (`reRender` chiama `preRender`, `GeoRenderer` 4.8.4:163, 4.9.3:167). Quindi un giro delle parti prima del disegno del pilota è **prima della copia**: la tuta lo prende, se nessuno lo toglie.

**A15** [letto] Che cosa leggono gli altri strati, nell'ordine del gioco (uguale sulle quattro):

| strato | legge le braccia? |
|---|---|
| armatura (`HumanoidArmorLayer`, `copyPropertiesTo` @54 o @49) | sì, tutte le parti; con i nostri segnaposto non si vede nulla (`docs/compat.md:33-40`) |
| oggetto in mano | sì, con `translateToHand` |
| frecce e pungiglioni (`StuckInBodyLayer` @48, @65) | sì, se la parte a caso è un braccio |
| mantello, elitre, pappagalli, teste, scatto a spirale | no |
| strati di altre mod | dipende: vedono ciò che c'è in quel momento |

**A16** [letto] L'oggetto: `beforeHandTransform` usa solo il perno del braccio (`PilotPose.java:224-227`), la rotazione la mette `translateToHand`. Un giro solo del pilota lasciato lì porta quindi l'oggetto **fuori dal pugno** della tuta. Per ANI-06 andrebbe tolto prima dello strato dell'oggetto, e lì il nostro aggancio c'è solo se la mano non è vuota.

**A17** [letto] `HumanoidModel.setupAnim` (uguale sulle quattro, a confronto normalizzato) riscrive a ogni disegno le braccia per intero e delle gambe tutto tranne x. **Non** riscrive mai zRot, x e z di testa e busto, x delle gambe e le scale. Il modello è uno per tutti i giocatori con la stessa skin (larga o sottile): scrivere in uno di quei campi lo lascia storto per tutti.

**A18** [misurato] Per togliere un giro si rimette il valore salvato, non si sottrae: `(x + d) - d` è diverso da `x` in 74 541 casi su un milione.

## 4. Prima persona e anteprime (domanda 4)

**A19** [letto] **Prima persona: non toccata** da un aggancio in `LivingEntityRenderer.render`. `renderHand` chiama da sé `PlayerModel.setupAnim` (@42) e noi lo interrompiamo lì. Ma passa per `SuitRendererImpl.renderArm`, quindi una posa scritta in `applyBaseTransformations` la prenderebbe, se non la si condiziona. `FirstPersonArm.java:243` conta sul fatto che il renderer rimetta **esattamente** la rotazione del braccio del modello, e `:219` dice che `partialTick` è 0 "perché la tuta non ha animazioni".

**A20** [letto] **Inventario: toccato.** `InventoryScreen` passa per `EntityRenderDispatcher.render` con `partialTick` fisso a 1 e luce piena (@5-18, uguale sulle quattro), e quindi per tutti gli agganci: chi apre l'inventario durante l'ingresso vede la posa, a scatti di un tick.

**A21** [letto] **Anteprima della stazione e telaio piazzato**: hanno un loro modello a riposo mai animato (`client/StationScreen.java:134` e `client/SuitPreview.java:80`; `client/ExoframeEntityRenderer.java:55-57, 71`). Non li tocca nulla che giri le parti del giocatore; li tocca invece una posa scritta nel renderer senza condizione.

## 5. La posa d'ingresso (domanda 5)

**A22** [misurato] **Si può aprire la tuta e lasciare fermo il pilota.** Braccia della tuta aperte da 0 a 45 gradi, di 5 in 5, braccia del pilota nella posa del gioco, da fermi e senza ondeggio: zero contatti nelle due corporature (5 200 punti provati; nel telaio di oggi 0,4% a 50 gradi e 1,5% a 60, nel pesante zero). Le braccia della tuta non toccano mai la testa né il busto del pilota. Camminando i contatti restano più o meno quelli di oggi: a ±30 gradi di oscillazione dal 2,1 al 2,8%, a ±49 dall'8,3 a 7,2-8,3%; nel pesante l'apertura non cambia quelli di A12. Le braccia del pilota si vedono poco di più: con la tuta aperta di 40 gradi 552 px di fronte invece di 478, 111 da dietro di tre quarti invece di 29.

**A23** [misurato] Se si aprono insieme dello stesso angolo, nel telaio di oggi il braccio del pilota resta nella sua gabbia (0,9% dentro a 10 gradi, 2,7 a 30 e a 45, 17 a 60): è l'immagine disegnata dal proprietario. Nel pesante no: 13% a 10 gradi, 22 a 30, 24 a 45, e spunta dalla schiena. **Nel pesante pilota e tuta non possono avere la stessa posa.**

**A24** [misurato] Aprendosi, il braccio della tuta (telaio e pezzo) entra nel proprio torso, testa ed elmo: nel telaio di oggi 0% da chiuso, 2,2 a 10 gradi, 5,0 a 20, 7,2 a 30, 13,4 a 45, 20 a 60. Nel pesante 13,9% già da chiuso, 18,8 a 30, 19,9 a 45. Sono gli spallacci: va guardato nelle anteprime.

**A25** [dedotto] **Dove si calcola.** Un numero solo per giocatore e per fotogramma (apertura in gradi, alzata dell'elmo), da una funzione pura del tempo in `core/`. Si calcola in `onModelPrepared`: è il primo dei nostri agganci, il suo gestore ha `partialTick`, e gli agganci dell'oggetto, che girano prima di `SuitLayer`, non ce l'hanno (A2). Si applica in due posti, senza mixin nuovi:
- **la tuta** in `SuitRendererImpl.applyBaseTransformations`, dopo `super`, dove sta già il limite della testa del pesante (`:175-184`): braccio destro `rotZ + a`, sinistro `rotZ - a`. Vale per il corpo e per le luci;
- **l'oggetto** in `PilotPose.beforeHandTransform`, dopo lo spostamento: sul perno p del braccio, T(p)·Rz(±a)·T(−p). z è la rotazione più esterna (`ModelPart.translateAndRotate`, `rotationZYX` @75 [letto]), quindi il risultato è quello dell'osso. All'ingresso la mano principale è vuota (`frame/FrameInteractions.java:163-164` [letto]); restano l'altra mano e chi cambia oggetto subito dopo;
- **il pilota**: niente, per A22. Se lo si vuole aperto con la tuta (telaio di oggi), serve la strada (a) o (d) di A4.

L'apertura deve arrivare al renderer come argomento del disegno, zero per prima persona, stazione e telaio piazzato, non come un campo che resta acceso. Per tenere un tempo per giocatore nel client c'è già un modello: la mappa a chiavi deboli per identità di `frame/SuitSize.java:50-55` [letto].

**A26** [misurato] **Aggiunta, non mescola.** Un'aggiunta alla zRot che scende a 0 lascia ogni valore com'era (0 diversi su un milione), e a zero si esce prima di scrivere. Una mescola canale per canale con `Mth.lerp` a 1 **non** ridà l'arrivo in 177 272 casi su un milione (scarto fino a 1,2e-7), e nelle pose lontane fa giri lunghi. Percorso della mano mentre si chiude da 40 gradi: in piedi 6,5 px con la mescola e 7,0 con l'aggiunta, a metà del colpo del clic 17,6 contro 3,5, a carponi 31,9 contro 7,0. Il limite dell'aggiunta: il colpo del clic, in corso all'ingresso, si vede.

**A27** [letto] **Un controller di GeckoLib sulle sei ossa principali non si chiude sulla posa del giocatore: la sostituisce.** `AnimationProcessor` scrive valore dell'animazione più istantanea iniziale (4.8.4:102, 4.9.3:108), sopra la rotazione appena copiata. Nella passata delle luci poi non gira (`if (!isReRender)`, `GeoArmorRenderer` 4.8.4:316, 4.9.3:367) mentre la copia sì: corpo e luci si staccano. Sulle ossa figlie (`frame*`, `piece*`) questo non succede.

**A28** [misurato] **Un osso figlio mosso resta mosso nella tuta disegnata dopo.** Se solo chi si anima scrive `pieceHelmet_*`, la tuta successiva della stessa corporatura (un altro giocatore, un telaio piazzato) ha l'elmo alzato, corpo e luci, a ogni fotogramma; quella dopo ancora è pulita. Il motivo: la passata delle luci riscrive l'osso dopo che `tickAnimation` ha azzerato i segni, e GeckoLib non riporta a riposo un osso segnato. Rimedio provato: scriverlo a ogni disegno, 0 a riposo. Le sei ossa principali non hanno il problema, la copia le riscrive sempre.

**A29** [misurato] **L'elmo alzato mostra una testa vuota.** Nel telaio di oggi, con l'elmo montato, la testa del pilota è spenta (`PilotPose.java:91-93` [letto]). Riaccesa, di fronte se ne vedrebbe il 14% con l'elmo su di 2 px tuta (0,19 blocchi), il 53% con 4, l'84% con 6 (0,58 blocchi); con l'elmo giù lo 0% dalle tre viste provate. Quindi si può tenerla accesa per tutta l'animazione e spegnerla alla fine senza salto, in `onModelPrepared`. Nel pesante l'elmo non copre il pilota e non c'è nulla da riaccendere. Tutte le ossa figlie hanno il perno del padre: l'elmo che si inclina gira attorno al collo (0; 24; 0).

**A30** [letto] **Da dove parte.** Il teletrasporto dell'ingresso (`frame/FrameEntry.java:166`) cambia lo sguardo, non il corpo (`ClientPacketListener.handleMovePlayer` scrive solo yRot e xRot). Il corpo insegue lo sguardo del 30% a tick, mai oltre 50 gradi di distanza (`LivingEntity.tickHeadTurn`; 50 è una costante su 1.20.1, `getMaxHeadRotationRelativeToBody` su 1.21.1), e da fermi solo finché il colpo del clic dura (`LivingEntity.tick` @314-326).
[dedotto] Chi entra guarda di solito il telaio in faccia, quindi fa mezza svolta: la tuta parte con il busto **girato di 50 gradi rispetto allo sguardo**, poi 35, 24, 17 e 12 ai tick successivi, e lì resta finché il giocatore non si muove (se quando arriva il teletrasporto il colpo ha ancora 5 tick; con meno, si ferma prima); intanto il braccio destro fa il colpo. Lo si vede in `docs/test-in-gioco/m3b-screenshot/1.21.1-neoforge-entrato-subito.png` e lo dice la checklist (`m3b-entrare-e-uscire.md:93`).

**A31** [dedotto] Il telaio piazzato sta con le braccia dritte e l'elmo chiuso (A21). Se la tuta indossata parte già aperta c'è un salto: il palmo si sposta di 0,5 blocchi a 20 gradi, 0,74 a 30, 0,98 a 40. La curva deve partire da 0, aprire in fretta e richiudere, o il telaio deve aprirsi prima.

**A32** Le pose particolari, con l'aggiunta di A25:

| caso | che cosa succede |
|---|---|
| accovacciato | `setupAnim` sposta i perni (braccia y 5,2) e aggiunge 0,4 a xRot: la z resta libera, va bene [letto] |
| a nuoto | con la tuta non si nuota (`frame/SuitMovement.java:64-66`) [letto]; chi entra nuotando ha ancora fino a 12 tick di posa del nuoto, perché `swimAmount` cala di 0,09 a tick (`LivingEntity.updateSwimAmount`) [dedotto] |
| a carponi | il ramo del nuoto porta yRot a π e zRot fino a 5,01: la stessa aggiunta porta le mani **verso la testa** invece che in fuori [misurato]. Si moltiplica per 1 − `swimAmount`. Raro: per entrare serve posto in piedi (`FrameEntry.java:151`) |
| in planata | il petto è occupato dal segnaposto; la rotazione del corpo sta nella pila delle pose, le braccia non c'entrano [dedotto] |
| a cavallo | si scende all'ingresso (`FrameEntry.java:165`) e a ogni tick (`frame/SuitTick.java:161-163`): al più un tick [letto] |
| morte, uscita con V | i segnaposto spariscono (`FrameEntry.java:239-247`), `suitView` è null e la tuta diventa un telaio a riposo: l'animazione si tronca, senza residui se il numero è legato al giocatore [dedotto] |
| invisibile, spettatore | da invisibile si vede la tuta aprirsi senza pilota; per lo spettatore il gioco non disegna gli strati [letto] |

**A33** [misurato] **Il culling.** Con le braccia aperte la tuta esce dal riquadro con cui il gioco decide se disegnarla. Telaio di oggi: coperti 1,4 blocchi dal centro, ne servono 1,31 da chiuso, 1,49 a 10 gradi, 1,79 a 30, 1,99 a 45. Pesante: coperti 1,7, ne servono 1,67, 1,89, 2,40 e 2,71. I margini sono in `core/frame/FrameBuild.java:25, 31` [letto]. Di lato, al bordo dello schermo, la tuta può sparire per qualche fotogramma.

## 6. Altre mod che cambiano la posa (domanda 6)

Ho letto solo il nostro codice e quello del gioco: nessun sorgente di altre mod.

**A34** [dedotto] Con la strada di A25 il modello del giocatore **non si tocca**: qualunque posa un'altra mod lasci alla fine di `setupAnim`, il pilota la tiene e la tuta la copia come oggi, con l'apertura sommata per uno o due secondi. Con (a) o (b) il nostro codice gira dopo di loro: un'aggiunta conserva la loro posa, una scrittura la cancella (un gesto con le braccia si perderebbe per tutto l'ingresso, o per sempre con ANI-06).

**A35** [dedotto] Chi disegna il corpo in prima persona con il modello della terza persona passa per gli stessi agganci e vedrebbe la posa. Chi annulla il disegno del giocatore non vede né tuta né posa; ma `RenderPlayerEvent.Pre` arriva dopo `onModelPrepared` (@2 contro @8), quindi se poi ridisegna lo stesso modello trova spente le parti che abbiamo spento noi. È così già oggi.

**A36** [dedotto] La strada (a) aggancia una chiamata che altre mod possono sostituire. I nostri mixin sono obbligatori (`required`, `defaultRequire: 1`: i due JSON, `:2` e `:20` o `:19`): se la chiamata non c'è più, il gioco non parte. Non l'ho provato.

## 7. Che cosa mi ha sorpreso

- La premessa di ANI-06 è vecchia: con S 1,65 e la gabbia le mani sono già sui comandi (A7).
- Con la tuta aperta e il pilota fermo non si tocca nulla: la parte difficile, pilota e tuta d'accordo, sparisce (A22).
- `Quaternionf.getEulerAnglesZYX` della JOML del gioco (1.10.5, la stessa sulle quattro) sbaglia l'angolo x fino a 0,189 rad quando y non è zero; `Matrix3f.getEulerAnglesZYX` è giusta a 1,2e-7 [misurato]. Chi vuole comporre rotazioni e riscriverle in una parte usi la matrice, o resti sull'aggiunta a z.
- Tre numeri vecchi nei documenti. `docs/arte/README.md:135` dà le spalle del pilota a (±3,6; 22,6): è il valore con S 1,4, oggi sono (±3,03; 22,80). Design M3 riga 92: "a meno di un pixel" oggi sono 2 px tuta. `PilotPose.java:147-148` dice y 2,5 per la skin sottile, ma `setupAnim` riscrive 2 a ogni disegno (@808-817): il codice legge il valore vero ed è giusto, il commento no [letto].

## 8. Che cosa andrebbe storto

1. Girare le parti del giocatore e dimenticare la manica (A5), l'oggetto (A16) o un campo che il gioco non riscrive (A17).
2. Dare al pesante la stessa posa del pilota (A12, A23).
3. Scrivere l'elmo solo per chi si anima (A28), o alzarlo senza riaccendere la testa (A29).
4. Affidare le braccia a un controller della libreria (A27).
5. Chiudere con una mescola e non uscire prima a fine corsa: la tuta ferma cambia all'ultimo bit (A26).
6. Una posa nel renderer senza condizione: si muovono anche il braccio in prima persona, la stazione e i telai piazzati (A19, A21).
7. Le sequenze di prova: dopo `debug wear` 15 passi aspettano solo 2 secondi [misurato, `tools/client/*.sh`]. Se l'animazione parte ogni volta che la tuta compare e dura tanto, finisce negli scatti.
8. Il primo fotogramma: tuta storta, colpo del clic, e prima ancora fino a un tick senza tuta (A30, contesto). L'animazione parte proprio da lì.

## 9. Che cosa non ho potuto stabilire

- L'effetto nel client vero: l'apertura, la manica che affiora dal fianco del pesante (A12), la sparizione al bordo (A33).
- Quale angolo, quale durata e quale curva vuole il proprietario, e se il pilota deve aprirsi con la tuta o restare fermo mentre lei si chiude.
- Se ANI-06 da fermo gli interessa ancora, sapendo che vale 11 gradi e 1,1 px tuta.
- Come il client sa che l'ingresso è appena avvenuto, e non un login o un chunk caricato: è materia degli altri studi. Qui serve solo un tempo, per giocatore.
- Le differenze di Forge e NeoForge dentro `poseRightArm` e `setupAttackAnimation` (pose degli oggetti): non confrontate. L'aggiunta a z viene dopo tutte.
- Il comportamento con mod vere che cambiano la posa o disegnano il corpo in prima persona, e il conflitto di A36.
