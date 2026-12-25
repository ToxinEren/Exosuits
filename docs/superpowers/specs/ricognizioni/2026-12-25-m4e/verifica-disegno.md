# Verifica di `libreria.md` e `disegno.md` (parte 4e)

Quaranta fatti riportati alla fonte, sulle due versioni del gioco: **34 confermati, 6 corretti, nessuno smentito, nessuno lasciato indietro**. Le correzioni che cambiano il disegno sono D10, L22 e L20. Fra le cose non viste la più importante è la prima del §2.

Marchi: [letto], [misurato], [dedotto]. "Le quattro" sono le quattro varianti. `C/` è `src/main/java/com/toxineren/exoframes/`. `V/` è la mia cartella temporanea, `m4e/verifica-disegno/` fra i file temporanei della sessione: `V/banco` fa girare le due librerie vere (4.9.3 per 1.21.1, 4.8.4 per 1.20.1) con le due corporature, `V/geo` è un lettore mio delle due geometrie. Nessuna prova nel client vero.

## 1. Correzioni

- **D10, corretto** [misurato]. Non basta che `renderArm` non riceva la posa. Le ossa sono le stesse per tutte le tute della corporatura e nessuno le riporta a posto in tempo (L30, D11): il braccio in prima persona, disegnato dopo la tuta in posa di un altro, restava girato di 35 gradi e fino a 9,29 px della tuta fuori posto (6,81 nel pesante), sulle due versioni. Con gli zeri scritti anche da lui: 0. "Riposo" è quindi una posa da scrivere su ogni osso mobile, per il braccio e per l'anteprima della stazione, non un argomento da lasciare fuori. Vero il resto: il renderer riconosce il braccio (`arm != null`), non l'anteprima, che gli passa il giocatore locale (`C/client/StationScreen.java:434`).
- **L22, corretto** [letto]. Vero che `partialTick` sta fermo in pausa e che l'ora del mondo la riscrive il server ogni 20 tick, sulle quattro. Falso che un contatore di tick del client vada sempre bene. `Minecraft.tick` continua in pausa, e con lui `ClientTickEvent.CLIENT_POST`, l'evento con cui la mod conta sul client (`C/client/ExitKey.java:45`, `HudKeys:57`, `AimLog:77`, `SuitHud:99`, `CellSwapKey:43`), e su 1.21.1 anche `clientTickCount`. Contato lì, il movimento va avanti a gioco fermo e al ritorno salta. Si ferma invece il `tickCount` dell'entità: lo alza `ClientLevel.tickNonPassenger`, dietro il controllo della pausa. È il conto da usare, più `partialTick`, con il limite del §2, punto 2.
- **L20, corretto** [letto, misurato]. La sottoclasse di `AnimationController` non è l'unica strada con la libreria. Il modello può ridefinire `applyMolangQueries`, pubblico nelle due versioni, che la libreria chiama prima di ogni passo (`AnimationProcessor` 4.9.3:306-309, 4.8.4:296-298). Ci scrive una variabile, quanto è aperta la tuta in quel disegno; l'animazione è un ciclo con un solo fotogramma chiave, i cui valori sono espressioni su quella variabile.
  - Con un controllore normale e l'identificativo predefinito: 0 disegni sbagliati oltre 0,01 gradi su 105.951, in tutte e quattro le prove. Anche il primo disegno in assoluto, a metà movimento, cade giusto (58,5 gradi). Le due passate coincidono e la tuta ferma dopo è uguale al bit.
  - Limiti: solo ossa figlie (sulle `armor*` la tuta va a 45 gradi e le luci restano a 22,9), 39-48 microsecondi a disegno contro 27-33 a libreria spenta, e l'inizio del movimento va tenuto da noi lo stesso.
  - Vero il resto: un passo solo mostra la posa iniziale, e la coda di 5 tick si toglie con `getBoneResetTime` 0.
- **L25, corretto** [letto, misurato]. Vero che un innesco aspetta il primo disegno e può partire a F5. Ma chi entra ha per forza la mano vuota (`C/frame/FrameInteractions.java:163-165`): in prima persona il suo braccio si disegna subito, con lo stesso identificativo della tuta intera (L11), e l'innesco parte lì, sul braccio, che non deve muoversi: 13,5 gradi dopo 5 tick, 36 dopo 10. L'attesa fino a F5 resta per chi ha preso un oggetto o guarda altrove, e diventa la regola appena braccio e tuta hanno identificativi diversi, come vuole L11.
- **L36, corretto** [letto]. Con l'orologio che lo studio consiglia, tick più `partialTick`, le due passate leggono lo stesso numero ovunque lo si legga: dentro un fotogramma non cambia. Lo sfarfallio viene solo da un orologio a tempo vero, come quello della libreria. Leggere l'ora una volta sola, in `draw`, resta giusto per un'altra ragione: `applyBaseTransformations` non riceve `partialTick`, e quello della figura dell'inventario, 1, non è quello del mondo.
- **L33, corretto solo nel numero** [misurato]. Le loro quattro misure danno 1,7-3,9 microsecondi in meno a disegno (prova 8), le mie 1,6-5,3: "circa 2-5", non "3-5". Vero il resto: nessun gestore, vertici identici, metodo interno, 4 argomenti su 1.21.1 e 3 su 1.20.1.

## 2. Che cosa i due studi non hanno visto

1. **Il tick può vedere la tuta prima del disegno** [letto l'ordine, dedotto quanto spesso]. Nel fotogramma in cui arriva il pacchetto può cadere anche un tick: allora `SuitSize.tick` (`C/frame/SuitSize.java:114-119`) ha già scritto "con la tuta" quando si disegna. Chi decide l'inizio solo al disegno, guardando quella mappa (`gioco.md`, G10), perde la partenza: un ingresso su tre a 60 fotogrammi al secondo, tutti a 20 o meno. Chi la decide solo nel tick ha il lampo di D5. Deve segnarla chi arriva primo dei due. Ci è arrivata, per conto suo, anche `verifica-gioco.md`.
2. **Stesso identificativo, oggetto nuovo** [letto sulle quattro]. Dopo la morte e dopo un cambio di dimensione il client crea un giocatore nuovo con l'identificativo di prima (`ClientPacketListener.handleRespawn`) e `tickCount` da zero, che nessuno copia. Un inizio ricordato per identificativo sopravvive e si confronta con un conto ripartito: tempo negativo, tuta ferma nella prima posa. Lo stesso per chi esce di vista e torna [dedotto]. Si ricorda per oggetto, come fa `LAST_SEEN`.
3. **L'apertura pulita dell'elmo di oggi esce dal riquadro** [misurato]. D21 lo vuole alzato di 4 px e poi ribaltato, D43 ne concede 3,89: alzato è già a 3,48 blocchi contro 3,47, ribaltato a 60 gradi arriva a 4,1-4,2. Serve un margine in altezza, per la tuta addosso e per il telaio piazzato (`C/frame/SuitSize.java:145-154`, `C/entity/ExoframeEntity.java:204-207`). Nel pesante il ribaltamento attorno a (26,5; 1) resta dentro a ogni angolo: al più 5,36 contro 5,45.
4. **`/tick freeze`, solo su 1.21.1** [letto]. `ClientLevel.tick` non fa avanzare l'ora, ma il `partialTick` dei giocatori continua da 0 a 1 (`TickRateManager.isEntityFrozen` li esclude): ora del mondo più `partialTick` andrebbe avanti e indietro venti volte al secondo. `tickCount` del giocatore no. I telai piazzati ricevono 1 fisso e stanno fermi.
5. **La figura dell'inventario è un disegno come gli altri, ma con `partialTick` 1** [letto, `InventoryScreen.renderEntityInInventory`, le due versioni]. Può essere lei il primo disegno, per chi si mette il torso a mano: l'inizio cadrebbe fino a un tick dopo l'ora del mondo del fotogramma seguente. Il tempo passato si taglia a zero. Anche il pilota (D29) legge l'ora in un altro punto, `onModelPrepared`, che non riceve `partialTick`: nella figura può scostarsi dalla tuta fino a un tick [dedotto].
6. **Il colpo del braccio può ripartire** [letto il percorso, dedotto l'effetto]. Il server lo rimanda anche a chi ha cliccato (`performInteraction`, `swing(hand, true)`) e un colpo già a metà ricomincia (`LivingEntity.swing`). Con 150 ms o più di andata e ritorno chi entra alza il braccio due volte, e i 6 tick di D45 si allungano.
7. **L'animazione scritta a mano ha un'uscita** [letto]. `tools/check_art.sh` confronta solo i file del suo elenco (`:27-28`): un file nuovo accanto a `exoframe.animation.json` non fa cadere nulla. `SuitModel` però ne indica uno solo per le due corporature (`:20`, `:49-51`).
8. **Dei due posti di D8 uno può saltare** [letto]. `applyBoneVisibilityBySlot` non si chiama se un'altra mod rende il giocatore una `GeoAnimatable` (`preRender` 4.9.3:322-323, 4.8.4:282-283); `applyBaseTransformations` si chiama sempre.
9. **Due ossa fuori schema** [letto]. `pieceTorso_decal` e `pieceLeftArm_decal` pendono da `armorBody` e `armorLeftArm`: chi muove torso o braccio sinistro muove anche loro, o la decalcomania resta a mezz'aria.
10. **Due "zero" del banco di `libreria.md` dicono meno di come si leggono** [letto]. In L21 la posa a mano è confrontata con la formula che la genera: lo zero è per costruzione. In L32 si confrontavano solo le posizioni; rifatto su tutti gli attributi, regge (§3).

## 3. Fatti confermati

| Fatto | Come l'ho riprovato | Da sapere |
|---|---|---|
| L3 | banco: camminata a 51,6 gradi, animazione a 22,5 | tuta 22,5 e luci 51,6: 7,76 px fra le passate, 5,68 nel pesante [misurato] |
| L4, L27 | banco | 22,50 gradi nelle due passate, 0 px; due chiamate della visibilità a disegno [misurato] |
| L6, D17 | lettore mio | 86 ossa: 6 `armor*`, 6 del telaio, 72 dei pezzi, 2 decalcomanie; nessuna rotazione, 80 figlie con il perno del padre [misurato] |
| L9 | formula nelle quattro librerie, contata su un milione di entità | 512 identificativi diversi su 1.21.1, il primo saturo è l'entità 512; un milione su 1.20.1 [misurato] |
| L11 | banco | con lo stesso identificativo il braccio è a 36 gradi dopo 10 tick e la tuta intera a 40,5 dopo 11, un gestore solo [misurato] |
| L13 | nessuna rimozione nelle quattro librerie | ogni uscita con V crea un telaio nuovo, quindi un gestore in più [letto] |
| L15 | `AnimationController` nelle due versioni, uguale a parte i tipi | `setAnimationSpeedHandler`, pubblico, cambia la velocità, non lo zero [letto] |
| L21 | banco, altri due semi | i numeri cambiano, l'ordine no: 3132, 7167, 1812, 1643, 0, 0 su 53.796 disegni; 2622, 5122, 856, 662, 0, 0 su 52.155 [misurato] |
| L23 | le quattro librerie | quattro campi, a chi segue l'entità e a lei stessa; `setAnimData` porterebbe anche un'ora, con lo stesso limite [letto] |
| L29 | banco | sommata a 51,57 gradi di camminata: 65,89 nelle due passate, 0 px [misurato] |
| L30, D11 | banco | i numeri di D10 [misurato] |
| L32, D9 | banco, tutti gli attributi dei vertici | 0 numeri diversi su 1.117.424 (1.296.240 nel pesante): posa a zero, finita, dopo un'altra tuta in posa, controllore fermo, 5 tick dopo la fine [misurato] |
| L34 | lo stesso sorgente sulle due versioni | stessi numeri in ogni prova di posa [misurato] |
| L35 | `FirstPersonArm:245`, `SuitPreview:80`, cache dei chiamanti | la figura dell'inventario passa invece 1 (§2, punto 5) [letto] |
| D1 | grafo del codice, poi le righe | tre chiamanti più il braccio, nessun altro [letto] |
| D3 | `SuitSize.java:55`, `:114-123` | la mappa va letta con il §2, punto 1 [letto] |
| D5 | `runTick` nelle quattro | al più un tick: 50 ms, di più con `/tick rate` abbassato su 1.21.1 [letto] |
| D6 | i quattro jar | tranne chi dorme; e la figura dell'inventario si vede anche in prima persona [letto] |
| D8 | codice della mod e `preRender` | tutti e due i posti vengono prima del passo della libreria; vedi §2, punto 8 [letto] |
| D21 | contatti ricalcolati | oggi, alzato di 4 px, libero fino a 90 gradi con la cerniera in (26; 5,5-7), non in (31; 4,5) né in (24; 5,5) [misurato] |
| D22 | contatti | tocca entro 0,25 px avanti, indietro, ai lati e in su; in giù non provato [misurato] |
| D23 | contatti | pesante in fuori di 1 px: primo contatto a 23 gradi; di 2 px: nessuno fino a 60 [misurato] |
| D24 | campioni sulle facce che mancano | contando anche i buchi del pezzo intero, torso 17 e braccia 5; con l'elmo alzato di 10 px o ribaltato di 60 gradi, da sette viste, 0 scoperti in più [misurato] |
| D29 | `C/client/PilotPose.java:85-110` | nel pesante testa, busto e braccia li spegne il torso, non l'elmo [letto] |
| D31 | raggi da dieci viste | del pilota 0, anche senza elmo e senza testa del telaio; senza torso, di fronte, 12 px² su 18 [misurato] |
| D34 | `tools/check_art.sh:27-28`, `:55-69`, `:80-82` | vedi §2, punto 7 [letto] |
| D36 | lettore mio dei passi | vero per vestire, piazzare, entrare e uscire. Il kit si misura 1,5 s dopo il clic (`m4b_shots.sh:334`): un movimento della riparazione ci cadrebbe dentro [letto] |
| D40 | design del pesante, riga 1129 | è una regola del design, e vale anche per `exo.py`; tutte le sequenze sono tredici, circa quattro ore [letto] |
| D43 | calcolo mio | 3,89 e 3,00 px di alzata; braccia da 2,5 gradi; pesante fuori di 0,04 già a riposo. Non è un caso raro: a 10 gradi la punta è fuori nell'83% delle direzioni del corpo, 87% nel pesante [misurato] |
| D45 | formula e bytecode | 83,7, 66,0 e 43,5 gradi guardando dritto. Al primo tick 72 guardando 30 gradi in giù, 95 in su. È il braccio principale: il sinistro per un mancino [misurato] |

## 4. Numeri che non coincidono fra gli studi

- **Larghezza a braccia aperte** [misurato]. `pilota.md` (A33) misura lungo l'asse delle braccia, `disegno.md` il raggio: 1,31 e 1,39 a riposo oggi, 1,67 e 1,74 nel pesante. Per il riquadro vale il raggio, perché il corpo si gira e il riquadro no.
- **Altezza dell'elmo aperto** [misurato]. `prove.md` (§7, punto 8) dà 3,91 e 5,46 blocchi a 78 gradi, quindi fuori in tutti e due; è un'altra cerniera. Il pesante attorno a (26,5; 1) non esce mai. Oggi, senza alzarlo, attorno a (31; 4,5) esce da 26 gradi, attorno a (26; 5) da 28,5.

## 5. Che cosa non ho potuto verificare

- Nulla è stato visto nel client vero: pose, lampi e sparizioni vengono dal banco, dai jar e dal calcolo. La quota del §2, punto 1 (un ingresso su tre a 60 fotogrammi al secondo) è aritmetica, non un conteggio.
- Se una mod di ombre disegna il giocatore una seconda volta nel fotogramma, anche in prima persona: cambierebbe chi fa il primo disegno. Nessuno studio la prova.
- I tempi a disegno ballano di qualche microsecondo fra una corsa e l'altra, su una macchina con altri lavori in corso: valgono come ordine di grandezza.

## 6. Come rifarle

`V/banco/run.sh 21` e `20` (con `GEO` per la geometria del pesante); esiti in `mio21.txt`, `mio20.txt`, `mio21p.txt`, `mio20p.txt`. In `V/geo`, con `python3 -B`: `a1`-`a3` contatti, `a4` facce, `a5` e `a7` riquadri, `a6` raggi e buchi, `w` attese delle sequenze.
