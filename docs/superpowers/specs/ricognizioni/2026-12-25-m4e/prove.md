# 4e, preparazione: provare un'animazione nel cloud, e mostrarla prima che entri nel gioco

Studio di sola lettura, 25 dicembre 2026, sul codice al commit 512d6fb. Marchi: **[letto]** nel file, nei sorgenti o nel bytecode indicati; **[misurato]** da me, su scatti già archiviati o su disegni miei; **[dedotto]** ragionamento, da provare. I `.java` senza cartella stanno nel pacchetto della mod. `P/` è la cartella `m4e/prove/` del blocco appunti della sessione, la stessa radice dei jar citati in `contesto.md`: è temporanea, ciò che serve va copiato. Le righe di GeckoLib sono quelle dei jar Forge (4.8.4) e NeoForge (4.9.3); in quelli Fabric sono spesso una in meno. Non ho avviato né il gioco, né un server, né Gradle.

## In breve

1. Nessuno strumento di oggi prende apposta una tuta a metà di un movimento. Lo scatto subito dopo il clic d'ingresso mostra un istante a caso (T1, T2).
2. Il modo che regge è un **comando di prova** che ferma il progresso a un valore dato. Fermare il tempo del gioco non serve (T6, T7).
3. Il riferimento disegnato dai file regge già il confronto con il gioco su un osso girato e su una tuta indossata, sulle quattro varianti: zero pixel sbagliati sulla testa del telaio di oggi, girata di 36 gradi. L'ho visto su scatti già archiviati, senza corse nuove (T15).
4. "Ferma, è identica" si prova byte per byte, senza soglie, di giorno: lo stesso scatto esce uguale in corse di giorni diversi. Al buio serve la soglia del 4 % (T9).
5. Fermare il progresso nasconde un difetto preciso, le luci che sfarfallano sulle piastre in movimento. Quello lo vede solo un JUnit con un orologio finto (T17).
6. Una striscia di otto fotogrammi costa due secondi, pilota compreso. Nel pesante l'elmo che si alza non scopre il pilota (T19, T21).
7. Se cambia la strada del disegno si rifanno sette sequenze, circa mezz'ora per variante (T23).

## 1. Gli strumenti, e il tempo

| Strumento | Che cosa fa | Prende una tuta a metà di un movimento? |
|---|---|---|
| `tools/client/client_shot.sh` | server dedicato e client vero su uno schermo virtuale; passi: comandi RCON, `@attendi`, `@click`, `@tieni`, `@scatto` | solo per caso: lo scatto è un'istantanea dello schermo (`import`, l.692), senza legame con i tick |
| `measure_lib.sh` | lo scheletro delle sequenze e gli aiuti delle misure (README l.306-320) | no, ma una sequenza nuova parte da qui |
| `arm_measure.sh` | conta pixel fra due o tre PNG: `differenza`, `magenta`, `luci`, `uguali` (README l.322-336) | sì, se gli scatti sono ripetibili: della posa non sa nulla |
| `suit_reference.py` | disegna la tuta dai file, con la camera e la luce del gioco, e conta i pixel sbagliati | oggi no, conosce una posa sola; gli manca poco (T20) |
| le tredici `m*_shots.sh` | le sequenze delle parti | nessuna lo fa apposta; `m3b` ci passa vicino |
| `tools/art/preview/` | la tuta e il pilota in un browser senza schermo (`shot.js`, `render.js`) | gira un osso (`bakeGeo(json, pose)`, `geo.js:102-118`), non lo sposta; manca `three`, da npm. Non provato |
| `tools/art/swing.py` | a quale angolo si toccano le scatole di gambe, braccia e testa, solo nel telaio di oggi | è un conto, non un'immagine |

- **T1** Solo `m3b_shots.sh` entra davvero in un telaio (clic a l.111, 123, 132) e non ha controlli sui pixel. Le altre, quando serve una tuta addosso, usano `/exoframe debug wear`, che chiama `FrameEntry.dress` ma non `FrameEntry.enter` (`frame/DebugWear.java:53-70`, `frame/FrameEntry.java:120`): un annuncio spedito da `enter` lì non parte mai. **[letto]**
- **T2** `06-entrato-subito` di `m3b` non è ripetibile. In 14 corse archiviate diverse mostra 6 volte il telaio ancora piazzato, 5 la tuta addosso con il corpo che ancora si gira, 3 né telaio né tuta. `07`, circa 0,9 s dopo il clic, mostra la tuta al suo posto nelle dodici che ho guardato. **[misurato]** (`P/tempi/foglio-06.png`, `foglio-06-altri.png`, `foglio-07.png`)
- **T3** Quanto passa oltre l'attesa dichiarata: un comando 0,18-0,33 s (due avvii di `rcon.py` ciascuno, `client_shot.sh:657`), un tasto 0,16-0,24 s, uno `@scatto` 0,15-0,31 s. Dopo un tasto che agisce sul client lo scatto cade a ±1 tick, in 28 casi su 28. **[misurato]** (date dei PNG di `m4p3/corse/finali/`; `P/tempi/foglio.png`)
- **T4** Il client tiene 30 fotogrammi al secondo regolari (`maxFps:30`, `client_shot.sh:482`): in 759 intervalli fra due tick il più lungo è 74 ms, e mai due tick nello stesso fotogramma. Misurato camminando in prima persona, non con più tute sullo schermo. **[misurato]** (righe `Move` dei `client.log` di `m4p1/percorso`, Forge e NeoForge)
- **T5** Il README lo dice già: non copre "fluidità e animazioni nel tempo" né "un secondo giocatore che guarda il primo" (l.404), e il riferimento "disegna un telaio piazzato: una tuta indossata, che oscilla, no" (l.409; ma vedi T15). Le attese da rispettare per uno scatto misurato stanno a l.340-344: 12 s all'inizio, 11 dopo un `gamemode`, 4 dopo un messaggio sulla barra (`debug wear` compreso), 3 dopo un cambio di oggetto in mano, 20 fuori dalla scatola buia. **[letto]**

Con gli scatti singoli si fanno quindi da 3 a 6 immagini al secondo, non allineate ai tick: di un'apertura di un secondo se ne prende una manciata a caso. La cattura dello schermo con `ffmpeg -f x11grab -framerate 30` ha dato 90 fotogrammi distinti in 3 s, a passo di 33-34 ms, 3 MB senza perdita **[misurato]**, su uno schermo virtuale mio con un programma 3D piccolo, non sul gioco. `ffmpeg` è installato qui, ma non è fra i programmi che lo script richiede (`client_shot.sh:302`).

## 2. Uno scatto ripetibile

| Modo | Che cosa manca | Che cosa prova | Limite |
|---|---|---|---|
| `/tick freeze` | nulla | niente di utile | T6 |
| Proprietà di avvio, come `AimLog` | la proprietà nel client, una riga in `shot.init.gradle` (accanto a l.25), una variabile in `client_shot.sh` | una posa esatta per avvio | circa un minuto a posa: sedici pose, più di un quarto d'ora per variante |
| **Comando di prova**, per esempio `/exoframe debug opening <0-100, off>` | vedi sotto | ogni posa esatta, sulle quattro varianti: otto pose in una dozzina di secondi, nella stessa corsa | non prova il tempo vero, né il doppio campionamento (T17) |
| Rallentatore: la durata viaggia nell'annuncio, 20 s invece di 1 | un argomento del comando | l'orologio vero, e chi parte dopo | errore di circa l'1 % a scatto: si guarda l'ordine, non il riferimento (T8) |
| Serie di `@scatto` | nulla | quasi nulla | 3-6 al secondo, non allineati |
| Video dello schermo | `ffmpeg` fra i requisiti, un passo nuovo di `client_shot.sh` | la durata vera, il verso, la fine a riposo, l'istante senza tuta (T25) | si cerca un fotogramma, non se ne sceglie uno |
| Fermare il processo del client | nulla | un'immagine ferma | non si sceglie quale |

- **T6** Il congelamento non ferma un'animazione. Su 1.20.1 `TickCommand` e `TickRateManager` non esistono (`javap`, classe non trovata su Forge e Fabric). Su 1.21.1 `TickRateManager.isEntityFrozen` è falso per i giocatori. E l'orologio della libreria per un oggetto è quello del computer: `GeoItem.getTick` → `RenderUtils.getCurrentTick` (4.8.4 l.176) o `RenderUtil.getCurrentTick` (4.9.3 l.171) → `Blaze3D.getTime` → `glfwGetTime`. Lo salta solo il gioco in pausa (`GeoModel`, 4.8.4 l.203, 4.9.3 l.209), che su un server non capita mai. **[letto]**
- **T7** I controlli non vietano un comando di prova. `tools/check_jars.sh` guarda mixin (l.115, l.278), refmap, dati dell'altra versione e dati personali. Nel jar pubblicato ci sono già il ramo `debug` (`command/ExoframeCommand.java:156-191`, permesso 2), la proprietà di `AimLog` (`client/AimLog.java:48`) e i 19 file di `gametest/`. **[letto]**
- **T8** Il confronto con il riferimento vede un progresso sbagliato di un solo fotogramma (3,3 % di un'apertura di 1 s): 236-934 pixel sbagliati nel telaio di oggi, 111-263 nel pesante, a 9 blocchi, con l'elmo che gira di 78 gradi. Ma nel telaio di oggi già lo 0,2 % ne dà 40-74, per facce quasi complanari che si scambiano (0-2 nel pesante), e l'1 % ne dà 45-98. **[misurato]** disegno contro disegno (`P/striscia/sensibile.py`)

Da T8: il progresso fermato dev'essere lo stesso numero, e la curva la stessa formula, dalle due parti; le soglie `REF_MAX` 20 (`m4p1_shots.sh:426`) e 30 (`m4p3_shots.sh:132`) valgono a riposo, e su una posa si misurano di nuovo (partirei da 100); il rallentatore non basta per questo confronto.

**Che cosa aggiungere per il comando, e dove** **[dedotto]**: un ramo sotto `debug` in `ExoframeCommand` (l.156, accanto a `energy` e `reinforced`); nell'annuncio del server al client un campo "fermo a", vuoto nell'uso normale; sul client lo stesso registro e la stessa funzione pura dell'uso normale, che con quel campo non guardano l'orologio; le risposte del comando in inglese e in italiano (`LangFilesTest`); un tipo nuovo di `core/` citato in un test (`tools/check_sources.sh:30`). Così il codice di prova che resta nel jar è un ramo di comando e un campo, e passa per la strada vera. Con un controller di GeckoLib il punto da ridefinire è `getTick` in `SuitModelItem`: il renderer gli passa l'entità e ne prende tutto il tempo dell'animazione (`GeoArmorRenderer`, 4.8.4 l.320, 4.9.3 l.372) **[letto]**.

- **T9** Una tuta piazzata, di giorno, esce **uguale byte per byte** in corse diverse della stessa variante. `piazzato-oggi` di `m4p1`: 11 corse su 11 su 1.20.1-forge, 8 su 8 su 1.21.1-fabric, 27 su 27 su 1.21.1-neoforge; su 1.20.1-fabric 13 corse e due contenuti, uno fino al 22/12 e uno dal 24/12, per 32 pixel all'orizzonte. La fila del pesante (`fila-fronte` e `fila-retro` di `m4p3`), a grafica ferma: 3 corse su 3 su 1.20.1-forge, 4 su 4 su 1.21.1-neoforge, una sola corsa per i due Fabric. La stazione aperta (`stazione-aperta` di `m4a`): lo stesso file in tutte le 19 corse, variante per variante. **Al buio e in mano no**: `buio-fronte` di `m4p3` cambia fra una corsa e l'altra in 1.480-3.498 pixel e il braccio in prima persona fino a 45 mila, ma nessuno oltre il 4 %. **[misurato]** (`P/corse_vere.py`, `fila_file.py`, `stazione_file.py`, `braccio.py`)

Quindi per "ferma non cambia" basta `cmp` fra il file nuovo e quello archiviato, per i telai piazzati di giorno e per la stazione aperta; al buio e per il braccio si chiede `differenza` 0, che conta solo oltre il 4 %. Una tuta indossata non è mai uguale al byte: le braccia ondeggiano.

## 3. Che cosa provano i JUnit, che cosa i test in mondo

- **T10** Un JUnit può già far girare il renderer vero senza il gioco: `SuitRendererImplTest` (l.82-98) lo crea con `Unsafe.allocateInstance`, gli dà ossa `GeoBone` vere e chiama `applyBaseTransformations`. `PilotPoseTest` legge già le due geometrie. **[letto]**

Con la posa funzione pura del progresso, provabili tutti in JUnit **[dedotto]**:

1. A 0 (e sotto) la posa aperta; a 1 (e sopra) **zero esatto** su ogni osso e asse, senza tolleranza. Attenzione al segno: un angolo negativo per zero dà -0, e `assertEquals(float, float)` di JUnit 5.11 li dice diversi, perché confronta i bit (`AssertionUtils.floatsAreEqual`).
2. Mille campioni: ogni passo sotto un limite, nessun ritorno indietro, angoli e spostamenti nei limiti dichiarati.
3. Riposo per ogni caso che non deve muoversi: telaio piazzato, anteprima, braccio, nessun annuncio, corporatura o pezzo che non si anima. La vista (`compat/client/SuitView.java:25`) nasce a riposo se nessuno dice altro, e `withBuild` (l.44) non deve perdere il progresso.
4. Le ossa sono condivise: c'è un modello cotto per corporatura, che tutte le tute usano a turno (`ClientCompat.ByBuild`, `compat/client/ClientCompat.java:65`). Il test disegna una tuta a metà e poi una a riposo, e chiede che ogni osso mosso sia tornato a zero.
5. Lo stesso progresso nelle due passate, con un orologio finto che avanza a ogni lettura (T17).
6. Il registro delle aperture sul client: chi non ha ricevuto l'annuncio è a riposo; un'apertura finita si toglie; uscita, morte, scollegamento, cambio di dimensione e un id di entità riusato la cancellano. E l'annuncio può arrivare **prima** della tuta (T25): una regola "niente tuta, cancella" ucciderebbe ogni apertura al primo tick.
7. Le scatole di un pezzo in movimento contro quelle dello scheletro, dai due `.geo.json`.

- **T11** Con un controller della libreria la fine non è esatta da sola: un osso che l'animazione non tocca più torna alla posa iniziale in 5 tick (`getBoneResetTime`, 4.8.4 l.47, 4.9.3 l.50; `AnimationProcessor` l.131 e l.137). Serve l'ultimo fotogramma chiave a riposo, e un JUnit non lo vede senza avviare la libreria. **[letto]**
- **T12** Che l'ingresso resti di un tick lo dice già `secondEnterOnSameFrameFails` (`gametest/ExoframeGameTests.java:1881`): subito dopo `enter`, nello stesso tick, il record è indossato e il telaio non è più piazzato. Un ingresso che dura sul server lo farebbe cadere. **[letto]**
- **T13** Su NeoForge 1.21.1 il giocatore finto non ha i canali: `NetImpl.sendToPlayer` trova `canPlayerReceive` falso e salta il pacchetto in silenzio (`compat/impl/NetImpl.java:92-100`). Un test che guarda il pacchetto arrivato direbbe zero su una variante sola. Si conta alla partenza, come `syncCount` (`compat/GameTests.java:154-159`). **[letto]**
- **T14** Se l'annuncio va a chi vede il giocatore, su 1.21.1 un finto spostato dopo la nascita può non vederlo mai: `ChunkMap$TrackedEntity.updatePlayer` vuole il chunk già spedito, il primo lotto è di 9 chunk e il successivo aspetta una conferma che un finto non manda. Rimedi: crearli vicini nello stesso tick, o chiamare `onChunkBatchReceivedByClient` sul suo `PlayerChunkSender`. 1.20.1 non ha questa condizione. **[dedotto]** dal bytecode

In mondo, quindi: l'annuncio parte una volta per `enter` riuscito e zero per uno rifiutato; un secondo finto creato dopo l'ingresso ne ha ricevuti zero; `exit`, morte e scollegamento uno o due tick dopo `enter` lasciano tutto come oggi e il rientro annuncia di nuovo. I modelli ci sono: uscita l.2014, rientro l.2172, morte l.2224 di `ExoframeGameTests`, scollegamento con `PlayerEvent.PLAYER_QUIT` l.2989 e `CellGameTests.java:464`. Se il server non tiene nessuno stato dell'apertura, "non resta nulla" è vero da sé, e il test serve a tenerlo vero. Nulla di ciò che si disegna si prova qui: un server dedicato non carica classi del client.

## 4. Le prove nel client vero

- **T15** `suit_reference.py` regge su un osso girato e su una tuta indossata. Negli scatti archiviati `indossato-oggi` di `m4p1` la testa guarda in giù di 36 gradi: girando di altrettanto le sue ossa attorno al loro perno, i pixel sbagliati sono **0 su 6.530, su tutte e quattro le varianti**; con 35 gradi 8, con 33 da 675 a 690, senza girarla circa 7.080. Nel pesante (20 gradi, il limite della mod) 2 su 1.444, con 19 gradi 39. Testa, torso e gambe insieme: 37 su 43.005 oggi, 71-72 su 17.490 nel pesante. Restano fuori solo le braccia. **[misurato]** (`P/striscia/indossata3.py`, `indossata4.py`; vista di `EXO_SHOT_PLAIN_VIEW=true`: senza, il gioco stringe il campo visivo di 0,925 nel telaio di oggi, e tenendone conto `luce-fronte` di `m4d` dà 0 su 47.530)
- **T16** Anteprima e braccio passano al renderer **il giocatore locale**: `client/StationScreen.java:434-435` (`SuitPreview.drawInGui(…, minecraft.player, …)`), `client/FirstPersonArm.java:245` (`renderArm(player, …)`, con `partialTick` 0). Un progresso cercato nel renderer per entità, o per l'id che la libreria ricava da entità e slot (`GeoArmorRenderer.getInstanceId`, 4.8.4 l.130, 4.9.3 l.145), muove anche loro. E la stazione si apre anche a chi ha una tuta addosso: `content/StationBlock.java:234-265` non lo guarda. **[letto]**
- **T17** Le ossa si preparano in tutte e due le passate, piastre e luci: `GeoArmorRenderer.preRender` chiama sempre `applyBaseTransformations` e `applyBoneVisibilityBySlot` (4.8.4 l.279-284, 4.9.3 l.319-324), mentre `handleAnimations` gira solo nella prima (l.316, l.367). Un orologio letto lì dentro dà due progressi nello stesso disegno: lo scarto è minimo, ma le luci si disegnano alla stessa profondità delle piastre (`SuitRendererImpl.java:229-262`) e a tratti sparirebbero. Il progresso si prende **una volta per disegno**, da chi chiama. Uno scatto a progresso fermo non può vedere questo difetto. **[letto]**, l'effetto **[dedotto]**
- **T18** Uno script, un client per variante: cartella di esecuzione fissa e lucchetto (`client_shot.sh:385-401`), un solo nome di giocatore, nessun passo per scollegarsi e rientrare. **[letto]**

| Che cosa | La prova meno cara | Coordinate e soglie da cui partire | Che cosa non vede |
|---|---|---|---|
| Due tute, ciascuna per sé | nello spike, che si butta: la fila di `m4p3` con quattro progressi diversi (0, 33, 66, 100) e `compare` con il riferimento nella stessa posa. Nella parte vera: la propria tuta ferma a 50 (contro il riferimento in posa, T15) accanto a un telaio piazzato, che nel suo riquadro deve restare a 0 pixel diversi | X −5,5 −1,5 2,5 6,5, Y −60, Z 30,5, verso 180 (`m4p3_shots.sh:114-118`); da davanti `0.5 -57 22.5 0 10`, da dietro `0.5 -57 38.5 180 10` (l.119-120); `REF_MAX` da rimisurare | due giocatori veri |
| Una parte dopo | JUnit sul registro con due inizi diversi; se si vuole vederla, il rallentatore a 20 s con due annunci a 5 s | un quarto di apertura fra le due, contro l'1 % d'errore | il ritardo di rete |
| Le luci a tempo con le piastre | JUnit con l'orologio finto, più la stessa fila al buio e `lights`: `fuori=0`, `mancanti=0` | `m4p3_shots.sh:198`; scatola buia di `m4d_shots.sh:220`, 8 s di attesa | T17, se manca il JUnit |
| Il braccio in prima persona | `m3d`: due scatti nella stessa corsa, a riposo e con il progresso fermo a 50, `differenza` = 0 | tuta magenta `debug wear scrap 0 FF00FF FF00FF`, `0.5 -60 0.5 0 15`; `MAGENTA_MIN` 19900 (l.128), misurati 39.962 | altre viste e misure della finestra |
| L'anteprima della stazione | `m4a` e `m4p2`: chi apre ha la propria tuta ferma a 50; `differenza` = 0 nel riquadro | `CLIP_RECT` 184x232+596+74 (`m4a_shots.sh:273`), 18.582 pixel magenta; `PREVIEW_RECT` 147x217+614+77 (`m4p2_shots.sh:193`), 14.146 | la schermata aperta mentre l'apertura corre |

Le prove a progresso fermo stanno in una sequenza sola, circa tre o quattro minuti per variante **[dedotto]** da `m4p2` e `m4b`. Per confrontare una tuta indossata servono la vista piatta e il corpo allineato, come fa `m4p1`: `tp`, `@tieni w 0.8`, di nuovo `tp`. Due giocatori veri che si aprono insieme, o uno che si collega dopo, vogliono un secondo client: un'altra cartella di esecuzione, un altro nome, altri 2 GB di memoria (`shot.init.gradle:21`). Mai provato. Oggi lo guardano solo le checklist sul PC (`docs/test-in-gioco/m3a-vedere-il-telaio.md:113`, `m3b-entrare-e-uscire.md:160`).

## 5. Le anteprime per il proprietario

- **T19** Provato con `python3 -I -B`, senza scrivere nel repo: l'elmo che si alza di 78 gradi sulla cerniera dietro, otto fotogrammi, per i due telai. 0,17-0,18 s a fotogramma a 960×540, **1,8-1,9 s dall'avvio all'immagine**; a 1920×1080 0,94 s oggi e 0,43 nel pesante, che è inquadrato da più lontano. L'ultimo fotogramma è uguale al riposo pixel per pixel, nei due telai. **[misurato]** È una prova dello strumento, non una proposta di movimento. Dove:
  - `P/striscia/striscia-oggi.png`, la striscia di otto (2400×330); `foglio-oggi.png` e `foglio-pesante.png`, due righe da quattro (1200×660);
  - con il pilota dentro, a tinte piatte: `foglio-oggi-pilota.png`, `foglio-pesante-pilota.png`;
  - animate, 24 fotogrammi: `P/striscia/anim/apertura.gif` (85 KB, 2,1 s per codificarla), `.webp` (55 KB, 0,3 s), `.mp4` (69 KB, 0,4 s);
  - gli script: `P/striscia/striscia.py` (128 righe) e `striscia_pilota.py` (47).
- **T20** Che cosa manca a `suit_reference.py` per farlo da sé: `bone_faces` (l.185) butta il nome dell'osso e tiene per vero che "nessun osso è girato" (l.194); `draw` (l.239) conosce solo le due scale delle corporature; il pilota non c'è. Servono il nome dell'osso per faccia, una rotazione e uno spostamento rigidi per gruppo di ossa, le quattro scatole del pilota (`tools/art/exo.py:53-62`, alzate di 15,6 pixel oggi e di 36 nel pesante, `tools/art/heavy_design/checks.py:24`), il progresso in `--suit` e, per una tuta indossata, la maschera che lascia fuori le braccia (dodici pixel di margine nella mia prova). **[letto]** Un centinaio di righe **[dedotto]**.
- **T21** Nel pesante l'elmo che si alza **non scopre il pilota**: con e senza pilota gli otto fotogrammi sono identici. La sua testa arriva a 68 pixel dai piedi e il perno della testa della tuta sta a 72: sotto l'elmo c'è la testa dello scheletro, con gli occhi rossi. Nel telaio di oggi invece si vede la faccia: un'anteprima senza pilota ingannerebbe. **[misurato]**
- **T22** Muovere pezzi interi non apre quasi buchi. Facce mancanti che si scoprono: oggi nessuna per elmo, torso e braccia, 7 per gamba (le suole, il 4 % della superficie); nel pesante nessuna per elmo e gambe, 2 nel torso e 1 per braccio, sotto l'1 %. L'elmo in moto non aggiunge facce che si contendono un pixel (29-33 oggi, 20-25 nel pesante, come a riposo). **[misurato]** (`P/striscia/buchi.py`, `gambe.py`) Dividere una piastra è un'altra cosa: le facce interne non sono nella geometria (`tools/art/exo.py:298`, `heavy_design/surfaces.py:37`), e si vedrebbe il vuoto **[dedotto]**.

La posa deve avere una sola origine: o il disegno legge la stessa tabella del Java, o un test confronta i due. Altrimenti il proprietario approva un movimento e il gioco ne mostra un altro.

Forma: il proprietario ha chiesto "qualche video e qualche immagine" (`docs/memoria/regole.md:41`), e la grafica entra solo dopo un suo sì esplicito, con le anteprime in `docs/superpowers/specs/anteprime/<data>-<parte>/` (l.140). Per lui: un video corto per telaio, in velocità vera e rallentato, più il foglio da quattro per due, che su un telefono si legge meglio della striscia. Nel repo metterei i soli PNG, con i blocchi IHDR, IDAT e IEND e basta come le altre anteprime, e i video fuori. Un PNG animato ne aggiunge altri; il `.mp4` porta il nome del codificatore, da togliere.

## 6. Che cosa rifare, e quanto dura

- **T23** Se cambia la strada del disegno ma la tuta ferma no, si rifanno le sequenze che la disegnano, tutte e quattro le varianti: il renderer ha rami per versione e i loader agganci diversi. Secondi per variante, dal README l.398 **[letto]**:

| Sequenza | Durata | Che cosa difende |
|---|---|---|
| `m4p3` | 133-196 | il pesante contro il riferimento, davanti e dietro, e le luci al buio |
| `m4p1` | 473-515 | il telaio di oggi contro il riferimento (`oggi`), testa, pilota, braccio, china |
| `m4d` | 349-411 | la passata delle luci sul telaio di oggi, indossato |
| `m3d` | 234-285 | il braccio in prima persona, anche mancino |
| `m4a`, `m4p2` | 173-196, 221-261 | l'anteprima della stazione, oggi e pesante |
| `m3b` | 129-139 | l'ingresso e l'uscita veri |

In tutto 1.712-2.003 s: **28-34 minuti per variante, circa due ore per quattro**, una alla volta. `m3a` (503-599 s) mostra la tuta in tutte le pose ma non controlla nulla: si rifà una volta, alla fine, per guardarla. Le tre `m3c`, `m4b` e `m4c` la disegnano di passaggio o per niente. Tutte e tredici sono 52-62 minuti per variante, da tre ore e mezza a quattro in tutto. Durante il lavoro bastano `m4p3` e `m4p1` su una variante, 10-12 minuti. La sequenza della verniciatura, che ancora non c'è, si aggiunge. Se cambia `FrameEntry.enter`, anche i test in mondo sulle quattro varianti e il server dedicato (`tools/server/quattro.sh`, 2-4 minuti per variante, `docs/memoria/come-si-fa.md:158`).

- **T24** Gli scatti di riferimento per il confronto al byte (T9) stanno nel repo solo per **1.20.1-forge e 1.21.1-neoforge**: 54 in `docs/test-in-gioco/m4p1-screenshot`, `m4p2-screenshot` e `m4p3-screenshot`, uguali pixel per pixel all'ultima corsa. Quelli di Fabric sono solo nel blocco appunti (`m4p3/corse/finali/`). 1.21.1-fabric può usare quelli di NeoForge (0-1 pixel oltre il 4 % nelle viste di giorno); 1.20.1-fabric no (1.300-1.400 contro Forge). Prima di toccare il renderer vanno copiati, o rifatti sul codice di prima. **[misurato]** (`P/repo.py`, `P/fabric.py`)

Un'apertura fino a 2 s non disturba le sequenze che vestono con `debug wear`: dopo c'è sempre almeno quell'attesa prima dello scatto o dell'uscita. `07` di `m3b` cadrebbe invece alla fine di un'apertura di 1 s, e nessun controllo se ne accorgerebbe. **[dedotto]**

## 7. Sorprese, e che cosa andrebbe storto

- **T25** Il primo mezzo secondo dopo il clic è già pieno di movimenti che non sono l'animazione:
  - per al più un tick non c'è né telaio né tuta (3 scatti su 14). Con gli scatti, per dire che un rimedio funziona ci vogliono circa 13 ingressi puliti di fila; con un video ne bastano due o tre **[misurato, il conto è dedotto]**;
  - il corpo si gira: `LivingEntity.tickHeadTurn` lo porta subito entro 50 gradi dalla testa, poi del 30 % a tick (uguale nelle due versioni); chi entra guardando il telaio in faccia parte girato fino a 180 gradi, e in uno scatto la tuta appena indossata si vede di faccia dalla telecamera di dietro (`P/tempi/foglio-06-altri.png`) **[letto e misurato]**;
  - la telecamera di chi entra sale e il campo visivo si stringe, metà strada a tick (`Camera.tick`, `GameRenderer.tickFov`) **[letto]**;
  - per gli altri il giocatore scivola nel telaio: la posizione parte ogni 2 tick e il client la spalma su 3 (`EntityType`, `updateInterval(2)`; `ClientPacketListener`, `lerpTo(…, 3)`) **[letto]**. E ricevono l'armatura per un'altra via, `LivingEntity.handleEquipmentChanges` → `ServerChunkCache.broadcast`: il rimedio scritto in `contesto.md`, `broadcastChanges()` sull'inventario, vale per chi entra e non per loro **[dedotto]**.

Che cosa andrebbe storto, in ordine di danno **[dedotto]** dove non c'è un rimando:

1. Un controllo costruito sullo scatto dopo il clic: passa e cade a caso (T2).
2. Il progresso legato all'entità dentro il renderer: si muovono l'anteprima e il braccio di chi si sta aprendo (T16).
3. L'orologio letto a ogni passata: luci che sfarfallano, con tutte le prove a progresso fermo verdi (T17).
4. Il client che fa partire l'apertura quando vede comparire il segnaposto, invece che dall'annuncio: scatta a ogni `debug wear`, al collegamento, al ritorno da un'altra dimensione e quando un chunk si carica.
5. La regola di pulizia che cancella l'apertura perché la tuta non è ancora arrivata (punto 6 della sezione 3).
6. Un test in mondo sul pacchetto ricevuto, verde su tre varianti e inutile su NeoForge 1.21.1 (T13).
7. Un'anteprima senza pilota, o con una curva diversa da quella del gioco (T20, T21).
8. L'elmo aperto esce dal riquadro con cui il gioco decide se disegnare il giocatore: oggi la cima arriva a 3,91 blocchi e il riquadro a 3,47 (2,97 più mezzo blocco; `frame/SuitSize.java:146` allarga solo ai lati); nel pesante 5,46 contro 5,45 (le cime da `P/striscia/grande.py`, con l'elmo a 78 gradi). Con il resto fuori dallo schermo, l'elmo sparirebbe.
9. Chi entra in prima persona della propria apertura non vede nulla, perché il braccio non deve cambiare: va detto al proprietario insieme alle anteprime.

## 8. Che cosa non ho trovato

- I fotogrammi al secondo del client con più tute sullo schermo, e se la cattura video lo rallenta con quattro processori.
- Quanto costa davvero un secondo client, e se due client reggono in memoria accanto a server e Gradle.
- Se il riferimento regge su un osso che si **sposta** nel gioco: la prova di T15 è una rotazione. Lo dirà il primo scatto a progresso fermo.
- I buchi di una piastra divisa, e le facce che si contendono un pixel per i pezzi diversi dall'elmo.
- Il visore nel browser con una posa: vuole `npm install` di `three` 0.169.0, che non ho lanciato.
- Quale formato animato si apra subito nella conversazione del proprietario: si vede mandandone uno.
