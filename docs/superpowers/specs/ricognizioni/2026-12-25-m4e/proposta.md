# 4e "Animazioni": la proposta

25/12/2026, sola lettura, ramo `m4b2-verniciare`. Nasce dai cinque studi e dalle due verifiche di questa cartella (dove una verifica corregge, vale lei) e da misure mie sui due `.geo.json`.
Marchi: **[letto]** nel codice, nei documenti o nel bytecode; **[misurato]** con un conto o un disegno rifacibile; **[dedotto]** ragionamento. Le sigle fra parentesi (L3, G10, D21, A29, T8) sono i fatti numerati degli studi e portano il loro marchio, con le correzioni delle verifiche.
`C/` è `src/main/java/com/toxineren/exoframes/`, `P/` la mia cartella temporanea `m4e/proposta/` (script e immagini, da copiare se servono). "px" sono pixel del modello della tuta: 0,0967 blocchi oggi, 0,1758 nel pesante. Assi come nei file: y in su, z negativa davanti; "cerniera (y; z)" è un asse da spalla a spalla.
**Nulla di ciò che segue è stato visto nel client vero.**

## 1. In dieci righe

1. **Che cosa dà.** Chi guarda (altri giocatori, F5, la figura dell'inventario) vede la tuta comparire subito e dritta al posto del telaio, aprirsi e richiudersi addosso a chi è entrato, in meno di un secondo.
2. Oggi: l'elmo si alza e si ribalta come una botola, si vede la faccia del pilota, i gusci delle braccia si aprono e scattano. Pesante: l'elmo va indietro e le braccia si aprono e si serrano; il pilota non si vede mai.
3. **Chi entra in prima persona non vede la sua apertura.** Avrà le mani che scendono, il braccio della tuta che sale e un colpo di chiusura.
4. Nel cambio della cella (R) le mani restano giù per i due secondi. Per gli altri non cambia nulla.
5. **Come.** Una posa calcolata dalla mod e sommata a 39 ossa figlie a ogni disegno, zeri a riposo. Niente controllore della libreria, niente mixin, niente geometria nuova.
6. **L'annuncio** è un pacchetto piccolo dal server a chi sta vicino: chi non lo riceve non vede partire nulla, quindi nessuna partenza a sproposito.
7. **Prima di muovere un osso si pulisce il primo istante**: oggi per al più un tick non c'è né telaio né tuta, poi la tuta compare girata fino a 180 gradi e con il braccio alzato (G1, G5, G9). Vale da solo, anche se il proprietario dice no al resto.
8. Poi la prova da buttare (sei corse nel client vero), poi il pezzo vero **a movimento spento**, acceso solo dopo il suo sì.
9. Le anteprime si possono fare **adesso**, senza Gradle: `suit_reference.py` con la posa.
10. Il costo grosso non è il codice: toccando il renderer si rifanno sette sequenze per variante, circa due ore di macchina (T23).

## 2. Le strade

| | A. Controllore della libreria | **B. Posa calcolata dalla mod** (consigliata) | C. Nessun osso si muove |
|---|---|---|---|
| In breve | animazione nel file, innesco o condizione; identificativo ridefinito (ANI-02) | una funzione pura del tempo in `core/`, scritta sulle ossa dopo `super.applyBaseTransformations` | solo primo istante, mani e suono |
| Disegni sbagliati su 53.357 [misurato] (L21) | innesco 3.425, condizione 6.487, con azzeramento 1.834 e 1.602 | 0, ma per costruzione: la prova vera è lo spike | nessun rischio |
| Tuta e luci insieme | sulle ossa `armor*` no: 22,5 contro 51,6 gradi, 7,76 px di stacco (L3); sulle figlie sì | sì: 65,89 gradi nelle due passate, 0 px (L29) | come oggi |
| A riposo identica al bit | sì | sì: 0 numeri diversi su 1.117.424 e 1.296.240 (L32) | non si tocca |
| Orologio | quello della libreria parte al **primo disegno** (L15): in prima persona sul braccio, che non deve muoversi, 13,5 gradi dopo 5 tick (L25) | il nostro | nessuno |
| Costa | file generato da `build.py` (`check_art.sh` lo confronta al byte), uno per corporatura; identificativi separati per braccio e stazione (L11); 7,7 KB per gestore, mai tolti (L13) | un argomento in più nel disegno, 39 ossa scritte ogni volta, JUnit | una riga sul server, un pacchetto |
| Rischia | tutto ciò che sta sopra, e due versioni della libreria con package diversi | **l'eredità**: se una sola strada di disegno non scrive gli zeri, la tuta dopo resta girata di 35 gradi e fuori di 9,29 px, 6,81 nel pesante (A28, D10) | non è l'apertura che i documenti chiedono (RP-05) |

- **Perché B.** I documenti chiedono un controllore, ma come mezzo (design M4 r.465), e come mezzo costa più di quel che dà: ANI-02 esiste solo per lui e con B sparisce; ANI-03 (l'aggancio della visibilità) regge da sé, perché nessuna entità diventa un animabile. Lo stesso sorgente compila sulle due versioni (L34) [misurato].
- **La variante pulita di A** esiste: controllore semplice, `applyMolangQueries` che scrive "quanto è aperta", un solo fotogramma chiave con espressioni: 0 sbagliati su 105.951 (verifica-disegno §1, L20) [misurato]. Ma l'inizio lo teniamo noi lo stesso, e alla libreria resta una moltiplicazione, per 39-48 µs a disegno contro 27-33. **È il ripiego se B fallisse**: pacchetto, orologio e curva restano validi.
- **C è il pavimento**: ciò che resta se lo spike non riesce o il proprietario dice no.

## 3. La prova da buttare

**Quando**: dopo il task del primo istante (§8, T1), di cui usa il pacchetto. In un albero di lavoro a parte, mai committata; si tiene solo l'esito.

**Che cosa si costruisce, grezzo**: la posa come argomento di `SuitDraw.draw`, `SuitRenderer.render` e `renderArm`; le 39 ossa scritte in coda a `applyBaseTransformations` (`C/compat/impl/client/SuitRendererImpl.java:175-184`); i numeri della sceneggiatura B delle due corporature; `/exoframe debug opening` (N15), che ferma il progresso su un giocatore o su un telaio piazzato; un comando che mette il finto giocatore dei test (`C/compat/impl/GameTestsImpl.java:83-156`) a 6 blocchi e lo fa entrare. Un finto giocatore visto da un client vero non l'ha mai provato nessuno [dedotto]: se non si vede, i "due insieme" si guardano con la propria tuta in F5 e un telaio piazzato.

**Le corse: sei.** 1.20.1-forge e 1.21.1-neoforge (hanno i riferimenti nel repo, T24) fanno R1 e R2; i due Fabric solo R2. **R1**, a progresso fermo, circa 20 scatti; **R2**, filmata a 30 fotogrammi al secondo (`ffmpeg -f x11grab`: provato fuori dal gioco, prove §1). Ordine di grandezza di una corsa simile: 133-196 s (`m4p3`), 129-139 s (`m3b`) [misurato].

| | Si guarda | Passa se | Corsa |
|---|---|---|---|
| S1 | fila di giorno (`m4p3_shots.sh:114-120`), telaio di oggi piazzato e stazione aperta, tutto a riposo | `cmp` uguale ai riferimenti: di giorno escono uguali al byte (T9) | R1 |
| S2 | **due tute insieme**: fila con progressi 0, 100, 0, 100, poi scambiati; le due corporature | nei riquadri a 0 nessun pixel diverso dal riferimento; a 100 al più 100 pixel sbagliati contro `suit_reference.py` nella stessa posa (soglia da rimisurare: a riposo 20 e 30; un errore di un fotogramma ne dà 236-934 oggi e 111-263 nel pesante, T8) | R1 |
| S3 | **visibilità**: pezzi mancanti e usura 2, a progresso 50 | come S2 a 100, nessun osso di un altro stato | R1 |
| S4 | **luci**: la stessa fila nella scatola buia (`m4d_shots.sh:220`) | `lights` con `fuori=0` e `mancanti=0` sui pezzi mossi | R1 |
| S5 | **braccio in prima persona** (`m3d`, `MAGENTA_MIN` r.128), la propria tuta ferma a 50 e un'altra a 100 in vista, fuori dal riquadro del braccio | `differenza` 0 in quel riquadro contro il riposo della stessa corsa | R1 |
| S6 | **anteprima della stazione** (`m4a_shots.sh:273`, `m4p2_shots.sh:193`), chi apre fermo a 50 | `differenza` 0 nei due riquadri | R1 |
| S7 | tre ingressi veri per corporatura, in F5 | 0 fotogrammi senza telaio né tuta; yaw entro 2 gradi da quello del telaio e posto giusto dal primo fotogramma; 0,90 s ± 2 fotogrammi; ultimo fotogramma = riposo | R2 |
| S8 | due finti giocatori che entrano nello stesso tick, e uno mentre la propria tuta si apre | ognuno il suo movimento, al suo posto | R2 |
| S9 | mani, ingresso in prima persona | dal secondo al quinto tick nessun pixel del braccio nel suo riquadro, poi il braccio della tuta a riposo | R2 |
| S10 | `debug wear`, clic sullo slot del petto, rinascita, cambio di dimensione col comando | niente si muove. Uscire e rientrare nel mondo lo script non lo sa fare (T18): resta alla checklist | R2 |

**Se non passa.** S1 o S2: manca un osso nell'elenco o una strada che non scrive gli zeri; corretto quello, se resta una differenza si prova la variante pulita di A. S4 da sola: la posa si riscrive prima di `reRender` in `GlowLayer` (229-275). S5, S6: zeri scritti da `renderArm` e dall'anteprima. S7: l'ordine dei pacchetti di N6, e per chi entra anche `inventoryMenu.broadcastChanges()`. Se cade su una sola versione della libreria vale per tutte e quattro le varianti: niente comportamenti diversi. **Dopo due tentativi non puliti si tiene C e il movimento va a M5**, come vuole il design M4 r.465.

## 4. Le sceneggiature

**Regole comuni** [misurato, `P/py/curve.py`, `misura.py`, `stati.py`]
- La curva parte **chiusa**, apre e richiude (A31): partire aperti sposterebbe il palmo di 0,51-1,01 blocchi in un fotogramma, 0,69-1,35 nel pesante. Aprire e raddrizzare seguono `t²(3−2t)`; l'ultima corsa di ogni pezzo segue `t²`, cioè accelera e sbatte.
- **Che cosa si muove**: `pieceHelmet_*` (12 ossa), `pieceRightArm_*` (12), `pieceLeftArm_*` (13, con la decalcomania); nel pesante anche `frameRightArm` e `frameLeftArm`. Mai le `armor*`, mai torso e gambe: toccano dopo 0,25 px in ogni verso (D22).
- **Perché oggi si muovono solo le piastre**: il braccio intero entra nel telaio del busto di 1,20 px a 15 gradi e 2,67 a 30, e spostarlo in fuori non basta (2,39 con 2 px); le sole piastre sono libere fino a 22 gradi con 2,5 px e a 25 con 3. Nel pesante è il contrario: le piastre da sole toccano (0,5-1,25 px), il braccio intero no, da 1 px in fuori fino a 20 gradi e da 2 px fino a 30 (`P/py/intero.py`, `piastre.py`).
- Segni per chi scrive: elmo indietro = `rotX` positiva dell'osso; braccio destro `rotZ + a`, sinistro `− a`; la x degli spostamenti in GeckoLib è invertita. Una cerniera fuori dal perno (0; 24; 0) si fa con lo spostamento `(h−p) − R(h−p)`: oggi a 45 gradi 4,83 px in su e 0,34 all'indietro, più l'alzata; pesante a 60 gradi 2,12 in su e 1,67 in avanti.

**L'ingresso.** Tempo in secondi dal primo tick del client dopo l'annuncio.

| | Elmo | Braccia | Fine |
|---|---|---|---|
| **Oggi, A sobria** (12 tick) | 0-0,15 su 2 px; 0,40-0,60 giù | piastre: 0-0,10 in fuori 2,5 px; 0,10-0,20 girate di 12 gradi (asse z); 0,25-0,40 dritte; 0,40-0,50 dentro | 0,60 |
| **Oggi, B ricca** (18 tick) | 0-0,15 su 4 px; 0,15-0,35 indietro di 45 gradi (asse x, cerniera 26; 6); 0,45-0,75 avanti; 0,75-0,90 giù | piastre: 0-0,15 in fuori 3 px; 0,15-0,30 girate di 22 gradi; 0,35-0,55 dritte; 0,55-0,70 dentro | 0,90 |
| **Pesante, A sobria** (12 tick) | 0-0,20 indietro di 25 gradi (cerniera 26,5; 1); 0,35-0,60 avanti | braccia intere: 0-0,10 in fuori 1 px; 0,05-0,25 girate di 15 gradi; 0,25-0,45 dritte; 0,45-0,55 dentro | 0,60 |
| **Pesante, B ricca** (18 tick) | 0,05-0,30 indietro di 60 gradi; 0,50-0,90 avanti | braccia intere: 0-0,15 in fuori 2 px; 0,05-0,30 girate di 25 gradi; 0,35-0,60 dritte; 0,60-0,75 dentro | 0,90 |

- **Contatti nuovi: zero** in tutte e quattro, a ogni quarto di tick e nei quattro stati d'usura, da fermi con la testa dritta (tolleranza 0,05 px) [misurato].
- **Il pilota** resta fermo: le braccia della tuta aperte fino a 45 gradi non lo toccano (A22). Si riaccende **solo la testa**, solo nel telaio di oggi, solo quando l'elmo è oltre 2 px (nella B da 0,08 a 0,86 s): fino a 2,25 px se ne vedono 0 pixel da dieci viste, quindi l'accensione non si nota (`P/py/testa.py`). Braccia e busto no: con il torso montato non si vedono neanche a piastre aperte (`P/py/braccia_pilota.py`, controprova in `controprova.py`).
- **Come si leggono** [dedotto guardando disegni fuori dal gioco, `P/img/striscia-oggi.png` e `striscia-pesante.png`]: oggi la B è chiara, botola su, faccia, gusci che scattano; la A mostra solo una fascia scura sotto l'elmo. Pesante: da terra a 6 blocchi si leggono le braccia, appena a 15 gradi e bene a 25; l'elmo quasi no, e alla pari solo a 60 gradi.
- **Pezzi mancanti**: si muove ciò che c'è. Un telaio di oggi nudo non ha nulla che si muova; uno pesante nudo muove le braccia.
- **Primo suono** come oggi (`PISTON_CONTRACT`, 0,3 s); **il secondo**, sull'ultima corsa dell'elmo, lo suona ogni client da sé.

**Se chi indossa si muove**, niente si ferma e niente si interrompe [misurato, `P/py/mossi.py`; sono i contatti **in più** rispetto alla tuta chiusa nella stessa posizione]:
- cammina o corre (braccia fino a 57 gradi): 0 px oggi, al più 0,52 nel pesante;
- guarda in su o in giù di 20 gradi, testa allineata: oggi A 0,5-0,9 px, B 0,4-1,3; pesante al più 0,2;
- si guarda intorno da fermo (il corpo lo segue solo oltre i 50 gradi), guardando dritto: oggi A 0,9 e B 1,4 px, pesante 0;
- caso peggiore, testa girata di 50 e inclinata di 40 gradi: pesante 1,4 px per 0,14 s; oggi A 1,8 e **B 4,4 px** (0,42 blocchi), oltre 1 px **per quasi tutto il movimento** (0,84 s su 0,90): lo spigolo dell'elmo entra nello spallaccio (`P/py/girata.py`). Non lo correggerei prima di averlo visto; va nella checklist e va detto al proprietario;
- salta, si accovaccia, è colpito, apre l'inventario: la posa è sommata a quella vera e continua (gioco §6) [dedotto].

**L'uscita.** Intanto nessun movimento: solo il primo istante pulito (oggi per un tick ci sono telaio **e** tuta, G13). Con V il pacchetto d'uscita parte al più presto 19 tick dopo il primo in cui la tuta si vede (G14): 18 finiscono sempre. Se il proprietario la vuole (D2), è la stessa curva sul telaio appena nato, annunciata con il suo identificativo.

**Il cambio della cella.** Solo sul client di chi tiene R: `ItemInHandRenderer.itemUsed` sulle due mani a ogni tick di conto (`C/client/CellSwapKey.java:47-67`). Le mani scendono in 1 tick, restano giù 40, risalgono in 3 dopo il suono che c'è già [letto sui quattro jar; l'effetto dedotto]. La cella non è un osso (93 e 113 cubi in `frameBody`, G19): farla uscire vorrebbe una geometria nuova.

**Le braccia del pilota (ANI-06): si chiude senza farlo.** Le mani sono già sulle impugnature; 10,7 gradi le centrano e a 13-14 toccano la parete (A7, A8); si vedono solo senza il pezzo del braccio (A10); nel pesante peggiora da 1-2 gradi (A12).

## 5. Come lo sanno i client

**Un pacchetto server → client, `suit_motion`**: identificativo dell'entità, posto (x, y, z) e yaw, tipo (ingresso; più avanti uscita; prova), progresso fermo (−1 = corre). Sul modello di `C/frame/ClientRules.java:40-45` e `ClientRulesPacket`. Va a ogni giocatore dello stesso mondo entro 160 blocchi (la distanza a cui si vede il telaio, `C/content/ModEntities.java:29, 42`), chi entra compreso; chi non conosce quell'entità lo scarta. Il gestore riceve il giocatore locale (`C/compat/Net.java`, `ClientContext`) e usa solo metodi di `Entity` e `LivingEntity`: sta nel codice comune, un server dedicato non carica classi del client.

**Perché non dedurlo** dal petto e dal telaio tolto lì accanto (vie A e B di gioco.md, che lo studio preferiva): costa meno righe, ma vuole una soglia larga fino a 7 blocchi, accettare due ordini di arrivo e decidere fra tick e disegno (G10), e ha un falso residuo. Il pacchetto dice **chi, dove e verso dove**, e quei tre dati servono comunque a raddrizzare il corpo. Lo scarto del pacchetto dedicato nel design M3 §4.1 riguardava uno stato da dare anche a chi arriva tardi; qui chi arriva tardi **non deve** vedere nulla. Ripiego, se il pacchetto desse guai: l'ora dell'ingresso come chiave a parte sul torso (verifica-gioco §2.1), che però resta nel file del giocatore.

**L'ordine sul server**, in `FrameEntry.enter`: `dress` (164), teletrasporto (166), **slot dell'armatura a tutti** (`ServerChunkCache.broadcastAndSend` con `ClientboundSetEquipmentPacket`, copie degli stack), **`suit_motion`**, poi `frame.discard()` (167). In uscita e alla morte gli slot partono prima di `leaveFrame` (220, 246).
**Sul client**: corpo e testa allo yaw del pacchetto (`setYBodyRot`, `yBodyRotO`, `setYHeadRot`, `yHeadRotO`); per gli altri giocatori anche `moveTo` e `lerpTo` in 1 passo, che toglie lo scivolamento di tre tick con le gambe che corrono (G8). `lerpTo` ha un parametro in più su 1.20.1: va in `compat/impl`.
**Trappola** [dedotto dal bytecode]: non mandare un `ClientboundTeleportEntityPacket` nostro. Sposta la base delle posizioni del client (`syncPacketPositionCodec`) ma non quella di `ServerEntity`, e il movimento relativo dopo si sommerebbe due volte.

**L'orologio**: inizio = `tickCount` del giocatore + 1 quando arriva il pacchetto; passato = `tickCount + partialTick − inizio`, mai sotto zero. Così la gara fra tick e disegno di G10 sparisce: la curva parte chiusa, e prima del tick si vede la tuta chiusa. Si ricorda **per oggetto** (`MapMaker.weakKeys`, come `C/frame/SuitSize.java:55`), mai per identificativo.

| Caso | Che cosa si vede | Perché |
|---|---|---|
| ingresso visto da chi c'è | l'apertura intera | ha il pacchetto |
| login, proprio o di un altro | tuta chiusa | nessun pacchetto; vale anche per il falso ingresso di 1.20.1 (G17) |
| rinascita, cambio di dimensione, ritorno dall'End | chiusa; se correva, finisce lì | oggetto giocatore nuovo, `tickCount` da zero |
| teletrasporto | continua per chi lo vede ancora, chiusa per chi lo scopre là | stesso oggetto, stesso inizio |
| entra in vista a metà, chunk che si carica | chiusa | il pacchetto è già passato |
| pezzo montato, vernice, kit, usura, cella, luci | niente | nessuno lo manda |
| slot riparato da `SlotGuard`, `debug wear`, scambio di corporatura | niente | non passano da `enter`; un'apertura in corso continua (G3) |
| ingresso rifiutato | niente | si manda dopo `frames.enter` (160) |
| rientro a cella vuota (G23) | l'apertura, a luci spente | è un ingresso vero |
| morte, `debug wear off` | si tronca: la tuta sparisce | senza torso `SuitLayer` non disegna |
| uscita con V | è già finita | 18 tick contro 19; con `exitHoldSeconds` 0 si tronca |
| logout a metà | non resta nulla | niente di salvato, chiavi deboli |
| rete lenta | parte tardi, dura uguale | l'orologio è del client, i pacchetti tengono l'ordine |
| server carico | niente buco: telaio, slot e annuncio partono insieme | non aspettano il tick dopo |
| client a pochi fotogrammi | salta delle pose, dura uguale | conta il tempo, non i disegni |
| pausa in giocatore singolo | si ferma e riprende | `tickCount` è fermo (L22) |
| `/tick freeze` (1.21.1) | i giocatori continuano, i telai piazzati no | `isEntityFrozen` |
| più lontano di 160 blocchi, o client senza il canale su NeoForge 1.21.1 | la tuta compare chiusa | non lo riceve (`C/compat/impl/NetImpl.java:92-107`) |

## 6. Le decisioni

| | Scelta | Perché | Se è sbagliata |
|---|---|---|---|
| **N1** | posa calcolata dalla mod, nessun controllore | §2 | lo dice lo spike; si passa alla variante pulita di A, il resto rimane |
| **N2** | 39 ossa figlie scritte a ogni disegno, **zeri a riposo**, anche dal braccio in prima persona, dalla stazione e dai telai; la posa è un argomento del disegno, non un campo di `SuitView` | A28, D10, D14: ossa condivise, vista in cache e copiata da `StationPaintRules.java:114-123` | una tuta ferma prende la posa di un'altra: lo vedono S2, S5, S6 e un JUnit |
| **N3** | oggi solo le piastre, nel pesante il braccio intero | §4, contatti | si cambia un elenco di ossa |
| **N4** | chiusa, aperta, chiusa; al più 18 tick; zeri esatti ai capi | A31; V libera dopo 19 tick (G14) | uno scatto del palmo, o un movimento troncato |
| **N5** | annuncio con un pacchetto | §5 | si torna alla chiave sul torso; il disegno non cambia |
| **N6** | primo istante: slot subito, posto e corpo messi a posto da ogni client, **clic d'ingresso senza colpo di braccio** (`CONSUME` in `FrameInteractions.java:129-132` e `209-211`) | il colpo alza il braccio di 84 gradi per 6 tick, proprio all'apertura (D45) | **le tre cose vanno insieme**: i soli slot mostrano la tuta al contrario (G7), il solo `CONSUME` la lascia storta di 50 gradi (G9) |
| **N7** | orologio `tickCount + partialTick`, per oggetto, registro in `frame/` | §5 | salti in pausa o tempo negativo dopo una rinascita |
| **N8** | nessun blocco dei comandi (AUD-03), nessuna interruzione | vorrebbe un mixin su `KeyboardInput.tick` (G30) e nessun documento decide | si aggiunge dopo, a parte |
| **N9** | prima persona: mani giù con il meccanismo del gioco per 5 tick, poi sale il braccio; suono di chiusura suonato da ogni client | è l'unica cosa che vede e sente chi entra; un secondo suono dal server romperebbe `CarryOverGameTests.java:664-697` | si toglie una chiamata |
| **N10** | pilota fermo, testa accesa solo con l'elmo oltre 2 px; ANI-06 chiusa | §4 | una riga in `PilotPose.hiddenParts`; ANI-06 vorrebbe un mixin nuovo |
| **N11** | cambio cella: mani giù mentre R conta, nulla per gli altri, "vulnerabile" resta senza regola | il server lo sa solo alla fine (G18); per gli altri servirebbero tre pacchetti | si aggiunge in M5 |
| **N12** | all'uscita solo il primo istante; niente movimento | nessun documento lo chiede, chi esce le dà le spalle (gioco §7) | il registro è per entità, non per giocatore: si aggiunge con poco |
| **N13** | margine del riquadro più largo **solo mentre si muove**: oggi B +0,60 ai lati e in alto, A +0,40 ai lati; pesante B +0,95, A +0,50 ai lati | la B arriva a 4,06 blocchi e a raggio 1,99 contro 3,47 e 1,40; il pesante a raggio 2,63 contro 1,70, in alto resta dentro (5,31 contro 5,45) [misurato] | al bordo dello schermo la tuta intera sparisce per qualche fotogramma |
| **N14** | numeri in `core/`, una sola origine anche per le anteprime (un JUnit confronta i due); l'ingresso vero usa una tabella **a zeri** fino al sì | regola del 19/11; se no si approva un movimento e se ne vede un altro (prove §5) | si cambia una costante |
| **N15** | `/exoframe debug opening <a, b> <0-100, play, off>`, su chi lo dà o sul telaio più vicino, permesso 2, risposte in inglese | senza, nessuno scatto è ripetibile (T2, T6); nel jar c'è già un ramo `debug` | un ramo da togliere |
| **N16** | `.geo.json`, atlanti, maschere, file delle animazioni e elenco dei mixin non cambiano | impronte approvate, `check_art.sh:27-28, 80-82`, `check_jars.sh:115, 278` | |
| **N17** | i riporti `Handouts` e `PortalArrival` nella prima ondata, a parte | design pesante r.995-1001 | sono file loro: si rimandano da soli |

**Per il proprietario** (tre domande, con le anteprime davanti)

| | Domanda | Consiglio | Intanto |
|---|---|---|---|
| **D1** | Sobria (0,6 s) o ricca (0,9 s), per ciascun telaio? | **ricca per tutti e due**: oggi la sobria mostra solo una fascia scura; nel pesante 25 gradi di braccia si leggono da lontano, 15 appena. Il codice è lo stesso | tutte e due nel codice, mosse solo dal comando di prova; l'ingresso vero a zeri. Se per chi coordina anche questo è "grafica nel gioco", i numeri restano sul ramo |
| **D2** | Anche l'uscita si muove? | **dopo**, se avanza tempo | primo istante pulito, telaio fermo |
| **D3** | Le mani che scendono all'ingresso e nei due secondi di R, e il colpo di chiusura, vanno bene? E durante R si deve anche non poter colpire? | **sì** alle mani e al suono, **no** al blocco | mani costruite e accese: sono un gesto del gioco, non un disegno nostro. Il suono tace finché il movimento è spento |

Da dirgli insieme: in prima persona la sua apertura non si vede; il pilota del pesante non si vede mai; la B di oggi, con la testa molto girata, entra con uno spigolo nello spallaccio.

## 7. Le prove

**JUnit**
- `OpeningCurveTest`: zeri esatti (con segno) a 0 e a fine corsa e oltre; al più 18 tick; mai oltre i massimi del §4; le piastre di oggi girano solo con almeno 2,5 px di distacco; nessun salto fra due quarti di tick; tabella spenta tutta a zero; stessi numeri della tabella delle anteprime.
- `OpeningBonesTest`: le 39 ossa esistono nei due file, nessuna è `armor*`, le due decalcomanie sono al loro posto.
- `SuitMotionTest`, con un orologio finto: parte al tick dopo; mai tempo negativo; un oggetto nuovo non eredita; un secondo ingresso riparte; progresso fermo; fine = riposo.
- `SuitRendererImplTest` (crea il renderer senza costruttore, r.82-99, D18): campo nullo tollerato; il riposo scrive zero su ogni osso mobile; dopo una tuta aperta una ferma è identica; chiamato due volte, come fa la passata delle luci, scrive gli stessi numeri.
- `PilotPoseTest`: testa accesa solo oltre 2 px, solo oggi. `FrameBuildTest` e affini: margini di oggi da fermi, più larghi in movimento.

**In mondo** (i pacchetti si contano **alla partenza**, come `syncCount`, `C/compat/GameTests.java:154-159`: su NeoForge 1.21.1 il finto giocatore non riceve i nostri, T13)
- `enterSendsTheSuitAtOnce` e `exitSendsTheSlotsBeforeTheFrame`: slot dell'armatura nello stesso tick, prima del telaio tolto o nato.
- `enterAnnouncesOnceWithinRange`: un annuncio a chi è entro 160 blocchi, zero oltre, posto e yaw del telaio.
- `refusedEnterAnnouncesNothing`, `debugWearAnnouncesNothing`, `slotRepairAnnouncesNothing`.
- `enterClickDoesNotSwing`: `CONSUME` sui due lati; gli altri clic restano `SUCCESS`. L'unico test di oggi sull'ingresso chiede `consumesAction()` (`ExoframeGameTests.java:1811`) e regge.
- Restano verdi: un suono all'ingresso e uno all'uscita; `suitGrowsBoxAndEyes` (r.525) e `heavyWearerHasTheHeavyBoxAndEyes` (r.220).

**Client vero**: `m4e_shots.sh`, su `measure_lib.sh`: S1-S6 a 0, 33, 66 e 100 sulle due corporature, un ingresso filmato (S7), S9 e S10. Più i nuovi riferimenti 06 e 07 di `m3b_shots.sh:111`.

**Resta all'occhio di una persona su un computer**: fluidità; il suono, che nel cloud non c'è; due giocatori veri su una rete vera; la botola di oggi, che arriva a 4,06 blocchi, davanti alla targhetta del nome a 3,47 (D44); camminare e guardarsi intorno mentre si apre; le mani; altre mod che muovono o disegnano il corpo del giocatore; gli shader.

## 8. I task

| | Che cosa | Taglia | Dipende da | Insieme a |
|---|---|---|---|---|
| **T0** | `suit_reference.py` con la posa (nome dell'osso per faccia, spostamento rigido per gruppo, testa del pilota); quattro strisce e quattro video per il proprietario | M | niente: **si può fare ora**, senza Gradle | la 4b-2 |
| **T1** | primo istante: slot subito, `suit_motion`, corpo e posto raddrizzati, clic senza colpo; test in mondo | M | fine della 4b-2 | T2 |
| **T2** | riporti `Handouts` e `PortalArrival`, con §12.14 e i test | M | niente della 4e | T1 (file diversi) |
| **T3** | la prova da buttare | M | T1 | T4, T8 |
| **T4** | `core/`: curva, tabelle, ossa; JUnit | S | T0, per la tabella in comune | T3 |
| **T5** | renderer: l'argomento, le 39 ossa a ogni disegno, i chiamanti a riposo | M | T3 riuscita, T4 | no: è il file delicato |
| **T6** | registro, orologio, comando di prova, testa del pilota, margini | M | T5 | T7 |
| **T7** | mani e suono di chiusura all'ingresso | S | T1; il suono da T6 | T6 |
| **T8** | mani nel cambio cella | S | niente | tutto |
| **T9** | `m4e_shots.sh`, riferimenti di `m3b` | M | T6 | T10 |
| **T10** | documenti, checklist per il computer | M | T6 | T9, T11 |
| **T11** | quattro varianti: sette sequenze (28-34 minuti per variante, circa due ore), `m3a` una volta, server dedicati | L di macchina, S di lavoro | T9 | T10 |
| **T12** | accensione con la scelta del proprietario, scatti di riferimento | S | il suo sì | |
| **T13** | uscita, se D2 è sì | S/M | T12 | |

- Se lo spike fallisce restano T1, T2, T7 (senza suono), T8 e T10: niente renderer, quindi niente T11 pieno, solo `m3b` e `m3d`.
- T1 tocca `FrameEntry.enter`: test in mondo sulle quattro varianti e server dedicato (2-4 minuti per variante, T23). Una cosa pesante alla volta: "insieme" vuol dire scrivere insieme, non compilare insieme.
- **Prima di T5** si archiviano gli scatti di riferimento sul codice di prima: per i due Fabric nel repo non ci sono (T24), e dopo non si possono più fare.

## 9. Completezza

**Non l'ha verificato nessuno**
- Niente nel client vero: pose, luci, eredità, mani, margini vengono da banco, conti e disegni miei. `suit_reference.py` ha retto su ossa **girate** (T15), mai su ossa **spostate**.
- L'ordine fra pacchetti del gioco e nostri sul client, sulle quattro varianti: che `suit_motion` arrivi dopo il teletrasporto e prima del telaio tolto è [dedotto]. Se si invertissero, e in mezzo cadesse un tick, la tuta resterebbe storta fino al primo passo: S7 lo vede.
- Un finto giocatore visto da un client vero; due client; una rete vera; una partita ripresa da una mod che registra i pacchetti.
- Che le mani escano dallo schermo: l'abbassamento del gioco dà circa 210-320 pixel, ne servono 203 oggi e 168 nel pesante [dedotto].
- I contatti dei miei conti sono fra scatole: non dicono se si vedono. Le facce contese durante l'apertura sono state contate per braccia ed elmo separati, non per queste quattro sceneggiature.
- Quale suono sta bene: ne servono uno non già usato dalla mod (`C/frame/FrameSounds.java`) e uguale nelle due versioni. Candidati `NETHERITE_BLOCK_PLACE` e `CHAIN_PLACE` [letto che esistono]; si sceglie a orecchio.

**Righe che diventerebbero sbagliate**
- `docs/compat.md:95` ("Non ha animazioni": resta vero per la libreria, va spiegato), `:215-232` (contratto del renderer), `:269`; Javadoc di `SuitModelItem.java:22, 44`, `FirstPersonArm.java:219` ("la tuta non ha animazioni"), `FrameEntry.enter` ed `exit`, `FrameInteractions.clientResult` (122-132), `SuitSize.cullingBox`, `ExoframeEntity.getBoundingBoxForCulling`.
- Design M4 r.465 e 575 (controllore e `getInstanceId`), 565, 577, 587, 599 (da chiudere). Design M3 r.109 (braccia del pilota), 206, 239, 328. Design del pesante r.35, 525 e il riporto dell'attimo senza tuta, r.1001.
- Requisiti `2026-11-19-m4-requisiti.md` r.118-119, 123-124, 281, 325-328, 351: sono una ricognizione, basta una nota in testa.
- `docs/test-in-gioco/m3b-entrare-e-uscire.md:83, 93` e il passo 14 (r.126); `tools/client/README.md:404, 409`; `docs/arte/README.md:135` (dà le spalle del pilota a ±3,6; 22,6: sono i numeri di una scala vecchia, oggi ±3,03; 22,80, pilota §7).

**Che cosa può far decidere di non farla**
- La vede soprattutto chi **guarda**. Se il proprietario gioca da solo in prima persona, avrà mani, suono e la figura dell'inventario.
- Nel pesante l'effetto è un serrarsi di braccia, non un pilota che entra: senza geometria nuova non si va oltre (D27, D31).
- Si riapre il renderer appena approvato, con due ore di sequenze, per meno di un secondo di movimento.
- **Consiglio**: T0 e T1 comunque. T1 toglie due difetti dell'ingresso visti in F5 e dagli altri, il fotogramma vuoto e la tuta al contrario, che la checklist oggi dà per normali. Il resto dopo la risposta alle anteprime: se le strisce non lo convincono, ci si ferma a C avendo speso poco.

**Da un'altra parte, vista passando** [letto il codice, misurato in un disegno, `P/img/senza-torso.png`]: nel telaio di oggi, con i pezzi delle braccia montati e il torso no, `PilotPose.hiddenParts` (`C/client/PilotPose.java:97-102`) spegne le braccia del pilota, ma da davanti si vedono fra le sbarre: ne mancano 914 pixel su 960x540. È così a tuta ferma, non c'entra la 4e; aprire le piastre ne aggiunge al più 170.
