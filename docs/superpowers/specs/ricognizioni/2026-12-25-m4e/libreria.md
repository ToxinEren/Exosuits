# Libreria: come GeckoLib muove la tuta, e se possiamo usarla

Studio di sola lettura per la parte 4e. Risponde a sei domande sulla libreria delle animazioni, non progetta la parte. Nessun file della mod è cambiato.

- **Fonti**: i sorgenti rimappati di GeckoLib 4.9.3 (1.21.1) e 4.8.4 (1.20.1), tutti e quattro i jar; il gioco con `javap` sui quattro jar. `Classe A / B` vuol dire righe A in 4.9.3 e righe B in 4.8.4, nei jar Fabric; su Forge e NeoForge cambiano di una o due righe, di più in `GeoItem` e `SingletonGeoAnimatable`. Dove non c'è scritto niente, le due versioni e i quattro loader fanno la stessa cosa. I `.java` della mod sono citati con il solo nome.
- **Segni**: **[letto]** nel codice; **[misurato]** fuori dal gioco, facendo girare le classi vere della libreria sulla nostra geometria con un orologio comandato a mano (§10; "prova 4" è il numero della misura); **[dedotto]** ragionamento non provato.
- **Parole**: un *disegno* è una tuta disegnata una volta, in due *passate* (tuta, poi luci). Il *controllore* è `AnimationController`; il *gestore* è `AnimatableManager`, cioè lo stato delle animazioni di un identificativo; l'*innesco* è `triggerAnim`. I *segni* di un osso sono i promemoria "cambiato" che `GeoBone` tiene per rotazione, spostamento e scala.

## In breve

1. **Le animazioni della libreria vanno bene solo sulle ossa `frame*` e `piece*`.** Sulle sei `armor*` cancellano la camminata e staccano le luci dalla tuta (L3, L4).
2. **Un'animazione della libreria comincia quando la tuta si disegna la prima volta, non quando il fatto è successo** (L15). Usata nei modi normali sbaglia con chi arriva a metà, con chi si gira e torna, e in pausa: in una scena a caso, da 1602 a 6487 disegni fuori posto su 53.357 (L21).
3. **Si guarisce del tutto, ma con un controllore scritto da noi** che poggia su pezzi interni della libreria e ne scavalca il tempo: 0 disegni fuori posto (L20, L21).
4. **La posa calcolata da noi e scritta in `applyBaseTransformations` dà gli stessi 0 errori** senza bisogno di gestori, inneschi o pezzi interni. Muove anche le `armor*`, luci comprese, e da ferma lascia i vertici identici al bit (L29, L32). Chiede una regola sola: ogni osso che la posa può muovere si scrive a ogni disegno, anche a riposo (L30). Nei due modi serve lo stesso dato, che la libreria non trasmette: da quando l'animazione è cominciata (L23).
5. **Ridefinire l'identificativo non basta**: tuta indossata, braccio in prima persona e anteprima della stazione sono tutti "il giocatore", quindi con i controllori si muovono insieme (L11).
6. **La visibilità di pezzi e stati non dipende dai controllori**, solo dal tipo dell'entità (L27).
7. Dei tre punti dello spike, due sono provati fuori dal gioco, sulle due versioni e sulle due corporature: la visibilità resta, due telai si animano ciascuno per sé. Il terzo (braccio e anteprima fermi) con i controllori è falso finché l'identificativo non dice chi chiede; con la posa a mano dipende solo da che cosa passa il chiamante.

## 1. L'ordine di un disegno

- **L1** [letto] Dalla nostra chiamata ai vertici:
  1. `SuitRendererImpl.draw` (115-140) mette `view` e `arm` e chiama `prepForRender` (`GeoArmorRenderer` 489-502 / 391-400), che salva entità, stack, slot e modello di base senza disegnare; poi `defaultRender` (`GeoRenderer` 125-155 / 120-153).
  2. `preRender` (`GeoArmorRenderer` 311-324 / 271-284) prende le sei ossa `armor*`, ci copia la posa del giocatore (`applyBaseTransformations` 591-643 / 489-541, che noi ridefiniamo in `SuitRendererImpl` 174-184), scala la matrice e chiama l'aggancio della visibilità.
  3. `actuallyRender` (359-386 / 308-331) chiede l'identificativo e l'ora e chiama `GeoModel.handleAnimations` (192-227 / 186-222): controllori, ritorno a riposo delle ossa senza segno, segni tolti, `setCustomAnimations`. Poi escono i vertici.
  4. Gli strati: `GlowLayer` (`SuitRendererImpl` 229-275) chiama `reRender` (`GeoRenderer` 162-170 / 159-167), che rifà il punto 2 e i vertici.
- **L2** [letto] Il punto 3 gira solo nella prima passata (`if (!isReRender)`, 366-377 / 315-325). `DyeableGeoArmorRenderer` (35-51 / 32-51) aggiunge solo i colori delle ossa e non tocca le animazioni.
- **L3** [misurato] Sulle ossa `armor*` l'ultimo a scrivere è il controllore nella prima passata, la posa del giocatore in quella delle luci. Con il braccio del giocatore a 22,9 gradi e l'animazione a 45, la tuta si disegna a 45, senza camminata (il controllore scrive valori assoluti a partire dal riposo: `AnimationProcessor` 107-132 / 101-126), e le luci a 22,9. Con il braccio del giocatore fermo le luci stanno fino a 11,83 px lontano dalla tuta, 8,66 nel pesante (prove 1, 11).
- **L4** [misurato] Su un osso figlio (`frameRightArm`) le due passate sono uguali a ogni istante, 0,000 px di differenza (prova 2): fra una e l'altra nessuno riscrive quelle ossa.
- **L5** [letto] Il movimento di un figlio si somma alla camminata, perché la matrice del padre vale anche per lui. Dentro l'osso l'ordine è spostamento, perno, rotazione Z·Y·X, scala, ritorno (`RenderUtil` 85-91 / `RenderUtils` 94-100). Lo spostamento X va col segno cambiato (42 / 43).
- **L6** [misurato] In tutte e due le geometrie nessun osso ha una rotazione di riposo, e gli 80 figli hanno lo stesso perno del padre `armor*` (contati con uno script). Una posa è quindi una rotazione attorno alla giuntura più uno spostamento. Una cerniera in un altro punto è ancora rotazione più uno spostamento calcolato, senza toccare i `.geo.json`.
- **L7** [misurato] Più tute nello stesso fotogramma dividono renderer e ossa, ma con identificativi diversi ognuna ha la sua fase (54,0 e 13,5 gradi, prova 4): le ossa si riscrivono a ogni disegno.
- **L8** [letto] Dopo i controllori la libreria riporta a riposo in 5 tick ogni osso senza segno e poi toglie i segni (`AnimationProcessor` 137-217 / 131-211; `GeoAnimatable.getBoneResetTime` 50 / 47). Lo fa già oggi, a ogni disegno e su tutte le 86 ossa, anche senza nessun controllore.

## 2. L'identificativo e i gestori

- **L9** [misurato] La formula predefinita (`GeoArmorRenderer.getInstanceId` 144-151 / 129-139) vale per noi perché lo stack fittizio non ha un id suo. Su 1.21.1 è `(long) pow(id, 7) * -(slot + 1)` e satura dall'entità 512 in su: 512 valori diversi su un milione di entità, e un innesco sull'entità 600 muove anche la 700. Su 1.20.1 è `(13·id)³ * -(slot + 1)`: un milione di valori diversi su un milione, e la 700 resta ferma (prova 6f). ANI-02 riguarda solo 1.21.1.
- **L10** [letto] La chiama solo `actuallyRender`, nella prima passata (368 / 317), e legge i campi del renderer. Una ridefinizione che restituisce `currentEntity.getId()` dà un numero diverso a ogni entità di un mondo ed è uguale sulle due versioni.
- **L11** [letto] La tuta indossata (`SuitLayer:58`), il braccio in prima persona (`FirstPersonArm:245`) e l'anteprima della stazione (`StationScreen:434-435`, con `minecraft.player`) passano la stessa entità, quindi hanno lo stesso identificativo. Per tenere fermi braccio e anteprima il numero deve dire anche chi chiede (per esempio id × 4 + contesto). Oggi il renderer sa riconoscere solo il braccio (campo `arm`).
- **L12** [misurato] Il gestore è dell'oggetto modello, non del renderer: la stessa entità disegnata da due renderer ha un gestore solo e si muove in tutti e due (prova 6g). Vale per i nostri due, telaio di oggi e pesante, che usano lo stesso `SuitModelItem`.
- **L13** [misurato] I gestori non si buttano mai. `SingletonAnimatableInstanceCache` (15, 27-32 / 12, 23-28) li crea alla prima richiesta e nei quattro jar niente li toglie: dopo 20.001 entità diverse ce ne sono 20.001, 7,7 KB l'uno (prova 7). Succede già oggi, senza controllori. Su 1.21.1 la formula che satura li ferma per caso a 512, e ridefinendola il tetto sparisce. Rimedio senza controllori: L33. Con i controllori servirebbe una cache nostra che butta i vecchi (`animatableCacheOverride()`, letto in `GeckoLibUtil` 34-38 / 23-27, non provato).

## 3. Il tempo

- **L14** [letto] L'orologio è quello vero, non quello del gioco: `GeoItem.getTick` (77 / 97) → `RenderUtil.getCurrentTick` (171-173 / 175-177) → `Blaze3D.getTime() * 20` → `glfwGetTime`. Non rallenta con il server e non si ferma in pausa.
- **L15** [misurato] **L'istante zero è il primo disegno**, non la richiesta: il controllore prende l'ora quando comincia a lavorare (`adjustTick` 725-735 / 700-710), e nessun metodo pubblico dice "è cominciata N tick fa". Innesco a +0 e primo disegno a +500: l'animazione parte da lì (0, 0, 4,5, 18, 45 gradi; prova 5).
- **L16** [misurato] Una tuta che esce di vista e torna a metà animazione è al punto giusto (prova 2b). Se però torna dopo la fine, ricompare nella posa in cui si era vista l'ultima volta e si chiude in 5 tick: 36,0, 28,8, 14,4, 0, mille tick dopo (prova 14a).
- **L17** [misurato] Pausa (solo di chi gioca da solo: in rete il gioco non si ferma): alla ripresa l'animazione salta avanti di tutta la pausa (prova 4). Durante la pausa le tute viste per la prima volta in momenti diversi prendono tutte il tempo dell'ultima disegnata, e una scatta da 36 a 0 gradi (prova 4b): `animTime` è un campo del modello, uno per tutte (`GeoModel` 40, 209-217 / 43, 203-211).
- **L18** [misurato] L'ora si può comandare da fuori, l'istante zero no. `getTick(entità)` ridefinito in `SuitModelItem` sposta solo l'orologio (prova 6). `GeoModel.addAdditionalStateData` sembra il posto giusto, ma accetta solo l'oggetto modello: con l'ora lancia `ClassCastException` (prova 13a). `GeoModel.handleAnimations` ridefinito, che mette l'ora del gioco in `DataTickets.TICK`, più `shouldPlayAnimsWhileGamePaused()` vero, guarisce la pausa (prova 13).
- **L19** [misurato] Una condizione nel controllore ("muoviti se l'ingresso è di meno di 20 tick fa") evita la partenza a cose finite (prova 14c), ma chi arriva a metà vede l'animazione dall'inizio, e tagliata: al tick 12 mostra 90 gradi invece di 36 (prova 12). In più la seconda volta non parte, perché per la libreria è la stessa animazione già finita: serve `forceAnimationReset()` quando la condizione è falsa (prova 18).
- **L20** [misurato] Partire dal punto giusto si può, con una sottoclasse di `AnimationController` che ridefinisce `adjustTick` (`protected`) perché dia i tick passati dall'ingresso e al primo disegno chiama `process` due volte. Con un passo solo il primo fotogramma mostra la posa iniziale, 90 gradi invece di 58,5; con due è giusto (prove 6e, 16a). `getBoneResetTime()` a 0 toglie la coda di 5 tick (prova 15).
- **L21** [misurato] La stessa scena a caso per tutti i modi: quattro tute, 172 ingressi, assenze e pause frequenti, 53.357 disegni di cui 7313 con l'animazione in corso (prova 17). Disegni fuori posto di oltre 10 gradi: innesco **3425**; condizione **6487**; condizione con `forceAnimationReset` **1834**, e con ritorno in 0 tick **1602**; controllore nostro (L20) **0**; posa a mano **0**. La scena è severa apposta: serve a confrontare i modi, non a dire quanto spesso capita.
- **L22** [letto] L'orologio del gioco, per chi fa da sé. In pausa il `partialTick` resta fermo (1.20.1: `Minecraft.runTick`, campo `pausePartialTick`; 1.21.1: `DeltaTracker.Timer`, campo `pausedDeltaTickResidual`), quindi tick + `partialTick` si ferma e riprende dal punto giusto. `Level.getGameTime()` sul client però lo riscrive il server ogni 20 tick (`ClientPacketListener.handleSetTime`, `MinecraftServer.tickChildren`): con un server lento l'animazione può saltare. Un contatore di tick del client non ha questo difetto.

## 4. Gli inneschi

- **L23** [letto] `triggerAnim(entità, id, controllore, animazione)` dal server manda quattro campi: nome dell'oggetto, id, nome del controllore, nome dell'animazione (`SingletonGeoAnimatable` 100-112 / 89-96; `SingletonAnimTriggerPacket` / `AnimTriggerPacket`). Nessuna ora. Arriva a chi in quel momento segue l'entità, e a lei stessa se è un giocatore; chi arriva dopo non riceve niente. Chiamato sul client agisce subito, senza pacchetto.
- **L24** [letto] Funziona anche con il nostro oggetto finto, che nessuno indossa: basta `registerSyncedAnimatable(this)` nel costruttore di `SuitModelItem`, e il client ritrova l'oggetto dal nome e il gestore dal numero. Il server deve però calcolare lo stesso numero del renderer, che esiste solo sul client: un altro motivo per usare l'id dell'entità.
- **L25** [dedotto] L'innesco resta in attesa finché la tuta non si disegna (L15). Chi è in prima persona con un oggetto in mano non disegna né tuta né braccio: l'animazione d'ingresso gli parte quando preme F5, anche un minuto dopo. Lo stesso per chi aveva il telaio alle spalle. È la partenza a sproposito che `contesto.md` vieta.
- **L26** [letto] Sui quattro loader la rete è già fatta (Forge `SimpleChannel`; Fabric 1.20.1 `ClientPlayNetworking`; Fabric 1.21.1 `PayloadTypeRegistry`; NeoForge registrazione `optional()`). Trappola: se il nome del controllore è nullo, il pacchetto porta una stringa vuota, nessun controllore si chiama così e l'innesco si perde in silenzio (`AnimatableManager` 136-141 / 133-138). C'è anche una via senza controllori dichiarati (`StatelessGeoSingletonAnimatable.playAnimation`, 48): stessa rete, stesso inizio al primo disegno.

## 5. La visibilità

- **L27** [misurato] `applyBoneVisibilityBySlot` si chiama a ogni passata se l'entità disegnata non è un `GeoAnimatable`, e non c'è altra condizione (`GeoArmorRenderer` 322-323 / 282-283). Sono 2 chiamate a disegno senza controllori, con un controllore fermo e mentre anima; 0 con un'entità animabile (prova 10). ANI-03 è confermato.
- **L28** [letto] Il codice delle animazioni non tocca mai la visibilità: nessun `setHidden` nei pacchetti delle animazioni e dei modelli. Un osso nascosto che si muove resta nascosto.

## 6. La posa scritta da noi

- **L29** [misurato] Il posto è `applyBaseTransformations`, dopo `super`, dove sta già il limite della testa del pesante: gira nelle due passate, prima della visibilità e del passo delle animazioni. Una posa sommata lì su `armorRightArm` dà 40,11 gradi nelle due passate, 0 px di differenza (prova 6h). Vale quindi anche sulle `armor*`, sommata alla camminata: un controllore non può farlo.
- **L30** [misurato] **La regola.** I metodi che scrivono un osso (`setRotX`, `setPosX`, `setScaleX`; `GeoBone` 122-186 / 134-194) mettono un segno che lo protegge dal ritorno a riposo, e i segni della passata delle luci restano fino alla tuta seguente. Se la posa si scrive solo mentre la tuta è animata, la tuta disegnata dopo, ferma, esce storta di 40 gradi in tutte e due le passate, 10,57 px fuori posto, e lo rifà a ogni fotogramma finché l'altra si muove. Se si scrive a ogni disegno, anche a zero, la differenza è 0 (prove 3, 3b). I segni sono tre per osso: si riscrivono rotazione, spostamento e scala, tutti quelli che la posa usa.
- **L31** [misurato] `GeoModel.setCustomAnimations`, che la libreria indica per le pose fatte a mano, per noi è il posto sbagliato: gira solo nella prima passata (le `armor*` fanno 40,1 gradi e poi 0) e la posa passa alla tuta seguente (prova 6i).
- **L32** [misurato] Da ferma la tuta è identica a oggi, al bit, su tutti i vertici: con la posa a mano scritta a riposo, dopo un'animazione finita e subito dopo un'altra tuta in moto (prova 9b). Lo è anche con i controllori, fermi o 5 tick dopo la fine (prova 9c).
- **L33** [misurato] Senza controllori il passo della libreria non serve. Si può spegnere ridefinendo vuoto `handleAnimations` in `SuitModel`: nessun gestore, 3-5 microsecondi in meno a disegno, vertici identici (prove 8, 9). Prezzi: il metodo è segnato come interno, ha 4 argomenti su 1.21.1 e 3 su 1.20.1, e le ossa non tornano più a riposo da sole. In alternativa un identificativo costante: un gestore solo, nessuna condizione di versione, vertici identici (prove 7c, 9d).
- **L34** [misurato] Lo stesso codice della posa compila e dà gli stessi numeri sulle due versioni: `GeoBone` sta in `cache.object` in tutte e due, con gli stessi metodi. Per i controllori invece cambiano i pacchetti (`animation` / `core.animation`) e i tipi nelle firme.
- **L35** [letto] La posa non può stare nella `SuitView`, che i chiamanti tengono in cache (`SuitLayer:38,99-110`; `ExoframeEntityRenderer:51,87-100`): serve un argomento in più in `SuitDraw.draw`, `SuitRenderer.render` e `ClientCompat` (65-87). Braccio e anteprima passano `partialTick` 0 (`FirstPersonArm:245`, `SuitPreview:80`): per loro va passata la posa di riposo.
- **L36** [dedotto] L'ora si legge una volta per disegno, all'inizio di `draw`, in un campo che si toglie nel `finally` come `arm`. Letta dentro `applyBaseTransformations` cambierebbe fra la tuta e le luci, che ridisegnano le stesse facce alla stessa profondità, e le luci sfarfallerebbero.
- **L37** [letto] JUnit: `SuitRendererImplTest` (82-99) fa già girare il metodo vero su ogni variante senza il gioco. Crea il renderer senza costruttore, quindi un campo nuovo lì vale `null` e il metodo deve reggerlo. La curva nel tempo è matematica pura, adatta a `core/`.
- **L38** [letto] In nessuno dei due modi si muove ciò che non è un osso della tuta: l'oggetto in mano segue il braccio del modello del giocatore (`PilotPose:151-156`), e così il pilota.

## 7. I due modi a confronto

- **L39** [dedotto] Con i controllori ogni osso va nominato nel file. Per muovere un pezzo intero servono le sue 12 ossa `piece*` (4 stati × 3 colori) e l'osso `frame*`, tutte con la stessa traccia: 80 per la tuta intera con le due decalcomanie, quindi un file generato da uno script. Una traccia dimenticata è un pezzo che resta indietro, senza nessun errore.
- **L40** [letto] La mod accetta qualunque GeckoLib più nuova (`fabric.mod.json:21`, `mods.toml:37`, `neoforge.mods.toml:42`). Il controllore di L20 poggia su `adjustTick`, `shouldResetTick` e sull'ordine degli stati dentro `process`. La posa a mano poggia su `applyBaseTransformations`, che ridefiniamo già, e sui metodi pubblici di `GeoBone`.

| | Controllori della libreria | Posa scritta da noi |
|---|---|---|
| Codice nostro (stima) | identificativo con contesto; controllore proprio, 20-30 righe con due firme; `getBoneResetTime` a 0; script che genera le 80 tracce | una classe pura per curva e pose; 15-20 righe nel renderer; un argomento in più dai chiamanti |
| Sapere da quando è cominciata | serve lo stesso, per L20; senza, restano gli inneschi con L25 | serve |
| Due tute insieme | sì, con l'identificativo ridefinito (L7, L9) | sì (L21) |
| Camminata e luci | solo `frame*` e `piece*` (L3, L4) | tutte le ossa (L29) |
| Arrivo a metà, fuori vista, pausa | sbagliati nei modi normali (L16-L19), giusti con L20 | giusti (L21, L22) |
| Ferma, identica a oggi | sì (L32) | sì, se si scrive a ogni disegno (L30, L32) |
| Braccio e anteprima | si muovono, se l'identificativo non dice chi chiede (L11) | fermi se il chiamante passa la posa di riposo |
| Quattro varianti | import e firme diversi (L34); rete della libreria già pronta (L26) | stesso codice (L34); la rete è quella della mod |
| JUnit | un controllore vuole modello, gestore e un gioco finto (§10) | curva, pose e renderer come oggi (L37) |
| Memoria | un gestore per entità, mai buttato (L13) | nessuno, con L33 |
| Tempo a disegno, 78 ossa in moto (prova 8, solo per confronto) | 44-46 microsecondi | 27-30, come oggi da ferma (28-32) |

- **L41** [dedotto] Facendo da sé si perdono l'editor esterno con l'anteprima del movimento, le curve già pronte, i suoni e le particelle legati a un istante, i passaggi sfumati fra due animazioni e la possibilità che un pacchetto di risorse cambi il movimento. Per un movimento solo e breve pesa poco; con molte animazioni peserebbe. Resta un lavoro in più: i fotogrammi per il proprietario devono usare la stessa curva del gioco, quindi numeri in un file letto dallo script e dalla mod, o un test che li confronta.
- **L42** [letto] Una terza strada, il file della libreria letto da lei e la posa calcolata da noi, costa di più: i tipi dei fotogrammi chiave cambiano fra le versioni (`BoneAnimation` 21-23, `MathValue`; 19-21, `IValue`).

## 8. Che cosa andrebbe storto

1. Una traccia su un osso `armor*`: niente camminata e luci fuori posto (L3). Nel file dell'animazione non c'è niente che lo segnali.
2. La posa a mano scritta solo per chi si anima: storta la tuta accanto, non quella che si guarda (L30). Una prova con una tuta sola non lo trova.
3. Un innesco che aspetta: con la telecamera già in terza persona la prova passa, in prima persona no (L25).
4. L'animazione che si vede nel braccio in prima persona e nell'anteprima della stazione (L11), anche con corporature diverse (L12).
5. Il secondo ingresso senza animazione, se il controllore va a condizione (L19): una prova con un ingresso solo non lo trova.
6. Un identificativo riusato: il contatore delle entità ricomincia con il processo del server, i gestori vivono quanto il client, e un innesco in attesa può scattare su un'altra entità dopo un cambio di server [dedotto].
7. Un'ora letta due volte nello stesso disegno (L36).
8. Un disegno senza mondo su 1.20.1: a ogni disegno `GeoModel.applyMolangQueries` (225-252) legge `mc.level`, che lì è nullo [letto]. Oggi non succede; con il passo spento (L33) non può succedere.

## 9. Che cosa non so

- **Il client vero non ha girato**, su nessuna delle quattro varianti: qui ci sono numeri, non immagini. La pausa e l'orologio sono simulati.
- Sui jar **Forge e NeoForge** non ho fatto girare le prove. Tolti spazi e import, i sorgenti di controllore, passo delle animazioni, gestore, cache e ossa sono uguali riga per riga a quelli Fabric della stessa versione.
- **Nessun pacchetto** è passato davvero in rete: quello che dico degli inneschi (§4) viene dalla lettura. Non so se un innesco mandato nello stesso tick in cui nasce o sparisce l'entità arrivi prima o dopo di lei.
- Non ho provato i pacchetti di shader, che possono disegnare la stessa tuta più volte per fotogramma, né le versioni di GeckoLib dopo la 4.8.4 e la 4.9.3.
- Non ho provato una posa scritta in `applyBoneVisibilityBySlot`: gira subito dopo `applyBaseTransformations`, nelle stesse due passate, e dovrebbe andare bene lo stesso [dedotto].

## 10. Le prove

Un programma solo, `H.java`, con `run.sh 21` e `run.sh 20`: sta in `m4e/prova/` nella cartella temporanea della sessione, quindi sparisce con lei. Mezzo minuto a versione, senza Gradle né gioco. **Veri**: le classi della libreria (jar Fabric delle due versioni), le nostre due geometrie, il modello umanoide. **Finti**: `Minecraft` (serve solo il campo della pausa), le entità, il buffer che registra i vertici, l'orologio. Il renderer di prova ricalca il nostro: stesse due passate, stesso aggancio, stesso stack finto. I risultati sono uguali riga per riga sulle due versioni, salvo la formula dell'identificativo (6f), i tempi e la memoria; sulle due corporature cambiano solo il numero dei vertici e i pixel.

| Prove | Che cosa misurano |
|---|---|
| 1, 11 / 2, 2b | controllore su `armorRightArm`, fermo e camminando / su `frameRightArm`, e dopo 10 tick senza disegno |
| 3, 3b | posa a mano scritta solo a volte o sempre, e la tuta disegnata dopo, per uno e per cinque fotogrammi |
| 4, 4b, 13, 13a | pausa con l'orologio della libreria e con quello del gioco |
| 5, 6, 12, 14, 18 | innesco molto prima del disegno; `getTick` ridefinito; arrivo a metà; fuori vista a metà; due ingressi |
| 6b-6e, 15, 16 | controllore nostro a uno e a due passi; ritorno a riposo in 0 tick |
| 6f, 6g, 7 | formula predefinita; due renderer per un'entità; gestori e memoria |
| 6h, 6i | posa a mano sulle `armor*`; posa in `setCustomAnimations` |
| 8, 9, 10 | tempi; vertici da ferma confrontati al bit; chiamate dell'aggancio della visibilità |
| 17 | la scena a caso, sei modi a confronto |
