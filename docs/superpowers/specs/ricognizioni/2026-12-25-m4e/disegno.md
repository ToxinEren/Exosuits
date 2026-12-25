# 4e, preparazione: il disegno della tuta, chi la disegna, dove entra una posa, che cosa può muoversi

Studio di sola lettura, 25/12/2026, ramo `m4b2-verniciare` a `f1dbe77`. Nessun codice cambiato, niente Gradle, client o server.
`C/` sta per `src/main/java/com/toxineren/exoframes/`. Libreria: sorgenti rimappati di GeckoLib 4.8.4 (1.20.1) e 4.9.3 (1.21.1). Gioco: `javap` sui jar rimappati. Dove non c'è scritto niente, le due versioni fanno la stessa cosa.
Marchi: **[letto]** nel codice, nei documenti o nel bytecode; **[misurato]** con calcoli miei sui due file veri di `geo/`, o disegnandoli con lo stesso disegnatore di `suit_reference.py`; **[dedotto]** ragionamento, non provato nel gioco.
Coordinate: pixel del modello come nei file. x negativa = destra di chi indossa, y in su, z negativa = davanti. "Cerniera (y; z)" = un asse orizzontale da spalla a spalla in quel punto. Un pixel di tuta è 0,0967 blocchi nel telaio di oggi e 0,1758 nel pesante. Le immagini di prova stanno fuori dal repo, nella cartella temporanea di questo studio (`m4e/disegno/img/`).

## 1. In breve

- Tre chiamanti disegnano la tuta intera e uno il braccio solo. Nessuno sa **da quando** la tuta è indossata.
- Una posa entra bene come **argomento in più** del disegno, con un valore "riposo" fatto di zeri. Non dentro `SuitView`, e non sulle sei ossa `armor*`.
- **L'elmo è il solo pezzo che si toglie di mezzo pulito** in tutti e due i telai. Il braccio intero, telaio compreso, si può allargare. Il torso non può scorrere: avvolge il telaio e tocca dopo un quarto di pixel in ogni direzione.
- **Nel pesante nessun movimento pulito mostra il pilota**: sta nel petto, dietro il torso. Nel telaio di oggi l'elmo aperto mostra un vuoto, finché la mod spegne la testa del pilota.
- **I primi 0,3 secondi dell'ingresso sono già occupati** da due movimenti del gioco: il corpo che si gira e il braccio destro che dà il colpo del clic.
- **Chi entra in prima persona non vede la sua apertura.** La vedono gli altri, e lui solo in terza persona.

## 2. Chi disegna la tuta

| Chi | Dove | Entità, modello, partial tick | Vista (`SuitView`) | Sa chi la indossa? | Si anima? |
|---|---|---|---|---|---|
| Addosso a un giocatore in terza persona, il locale o un altro | `C/client/SuitLayer.java:58` | il giocatore, il suo modello in posa, quello del fotogramma | dallo stack del petto, in cache (`:38`, `:99-110`) | sì | sì |
| Anteprima dell'inventario | lo stesso strato | come sopra, ma partial tick sempre 1 e luce piena | la stessa | sì, ma non sa di essere un'anteprima | da decidere |
| Telaio piazzato | `C/client/ExoframeEntityRenderer.java:71` | l'entità, un modello suo mai mosso, quello del fotogramma | dal riassunto dell'entità, in cache (`:87-100`) | no: al client arriva solo il riassunto visivo (`C/entity/ExoframeEntity.java:77-85`) | solo se si vuole una chiusura all'uscita |
| Braccio in prima persona | `C/client/FirstPersonArm.java:245` | il giocatore locale, il suo modello, partial tick 0 | quella di `SuitLayer` (`:223`) | sì, il locale | **mai** |
| Anteprima della stazione | `C/client/SuitPreview.java:80`, da `C/client/StationScreen.java:434` | **il giocatore locale**, un modello della schermata, partial tick 0 | dal telaio sulla stazione (`C/client/StationLayout.java:512-519`), poi anche la prova dei colori | no: l'entità è chi guarda, la tuta è di un telaio piazzato | **mai** |

- **D1** [letto] I chiamanti sono solo questi: `SuitDraw.draw` ne ha tre ed è il solo a chiamare `SuitRenderer.render` (`C/client/SuitDraw.java:86`); `renderArm` ne ha uno e non passa da `SuitDraw` (`graphify callers`). Supporti per armature e icone non disegnano la tuta (`docs/compat.md:227`); per uno spettatore il gioco non disegna gli strati.
- **D2** [letto] Nessuno dei cinque sa da quando. `SuitView` non lo porta (`C/compat/client/SuitView.java:25`). La cache di `SuitLayer` è per istanza di stack, e lo stack cambia anche per usura, luci e vernice: non vale come "da quando".
- **D3** [letto] L'unico posto del client che oggi distingue "appena vestito" da "già vestito quando l'ho visto" è `SuitSize.tick` (`C/frame/SuitSize.java:55`, `:114-123`): la mappa `LAST_SEEN` non ha nulla la prima volta che vede quell'oggetto giocatore, e "nessuna tuta" se prima non l'aveva. È privata e non tiene l'ora.
- **D4** [letto] Per un altro giocatore, entità ed equipaggiamento arrivano nello stesso pacco: nessun tick può passare in mezzo (`ServerEntity.addPairing`, `ClientboundBundlePacket`). Quindi D3 regge per chi arriva tardi. Per il giocatore locale è da provare (§11).
- **D5** [letto] In un fotogramma il gioco legge i pacchetti, poi fa i tick, poi disegna (`Minecraft.runTick`: `runAllTasks`, `tick`, `GameRenderer.render`). Il disegno può quindi vedere la tuta nuova **prima** di `SuitSize.tick`, fino a 50 ms [dedotto].
- **D6** [letto] In prima persona il gioco non disegna chi guarda (`LevelRenderer.renderLevel`, `Camera.isDetached`). Chi entra ha la mano principale vuota (`C/frame/FrameInteractions.java:163-165`): vede solo il braccio, che non deve muoversi.
- **D7** [dedotto] Un telaio piazzato non sa se è nato adesso: sul client `tickCount` parte da zero anche quando lo si comincia a vedere da lontano (nessun pacchetto lo scrive, `ClientPacketListener`). Una chiusura legata a quel numero ripartirebbe a ogni caricamento.

## 3. Dove entra una posa

- **D8** [dedotto dal codice letto] Il cambiamento più piccolo è un argomento in più in `SuitDraw.draw` (`:66`) e `SuitRenderer.render` (`C/compat/client/SuitRenderer.java:35`). Passa da `ClientCompat.ByBuild` (`C/compat/client/ClientCompat.java:69-72`) e arriva a `SuitRendererImpl.draw` (`C/compat/impl/client/SuitRendererImpl.java:115-140`) in un campo come `arm`: si scrive all'inizio e si toglie nel `finally`, che c'è già. Le ossa si scrivono in `applyBoneVisibilityBySlot` (`:150-160`), che decide già ogni osso a ogni disegno, o in coda a `applyBaseTransformations` (`:175-184`), dove sta il limite della testa del pesante. GeckoLib li chiama in tutte e due le passate, tuta e luci (`GeoArmorRenderer.preRender`, 4.8.4 righe 279-284, 4.9.3 righe 319-324).
- **D9** [letto] **Zero vuol dire gli stessi numeri di oggi.** Nei due file nessun osso ha una rotazione sua. Con angoli a zero la libreria non gira nulla, e la traslazione di zero la fa già oggi (4.8.4 `RenderUtils` 43-59 e 94; 4.9.3 `RenderUtil` 41-47, 85, 240-242).
- **D10** [letto] **Chi non deve animarsi** lo dice così: `renderArm` non riceve la posa, quindi resta a riposo; l'anteprima della stazione passa "riposo" lei, perché il renderer riconosce il braccio (`arm != null`) ma non l'anteprima, che gli dà lo stesso giocatore della tuta indossata. Uno stato tenuto per entità animerebbe la tuta della stazione durante l'apertura del giocatore [dedotto]. L'anteprima dell'inventario invece non si distingue dal mondo: passa dallo stesso strato.
- **D11** [dedotto dai sorgenti] **Trappola della passata delle luci.** Le ossa sono condivise fra tutte le tute della stessa corporatura. GeckoLib rimette a riposo solo le ossa che nessuno ha toccato nel fotogramma, e azzera quei segni solo nella prima passata: la passata delle luci li riaccende e non li spegne. Se un osso si scrive **solo quando la tuta è animata**, la tuta ferma disegnata subito dopo prende la posa dell'altra. Regola: ogni osso mobile si scrive a ogni disegno, a zero se fermo. (4.8.4 `AnimationProcessor` 134, 176, 231 e `GeoArmorRenderer` 316-325; 4.9.3 140, 182, 237 e 367-377.)
- **D12** [letto] Le sei ossa `armor*` si riscrivono dal modello del giocatore in ogni passata (4.8.4 491-543; 4.9.3 592-644). Un controller di GeckoLib lavora solo nella prima: su quelle ossa muoverebbe la tuta e non le sue luci [dedotto]. Sulle ossa figlie (`frame*`, `piece*`) le due passate restano d'accordo.
- **D13** [letto] Un controller prenderebbe l'id dall'entità: tuta indossata, braccio e anteprima avrebbero lo stesso. Su 1.21.1 quell'id satura da 512 in su, uguale per tutti (`GeoArmorRenderer.getInstanceId` 4.9.3:145-152); su 1.20.1 no (4.8.4:130-140). Una posa scritta dal codice non ha questo problema.
- **D14** [letto] **Non dentro `SuitView`**: i chiamanti la tengono in cache; `withBuild` e la prova dei colori della 4b-2 (`C/client/StationPaintRules.java:114-123`) la copiano campo per campo; i test la confrontano per uguaglianza.
- **D15** [dedotto] I numeri del movimento (cerniera, alzata, angolo) hanno già un posto, `BuildLook` (`C/client/BuildLook.java:36-58`), una riga per corporatura. La regola "quale osso, quanto" può stare in Java puro accanto a `SuitBoneRules`, con i suoi JUnit.
- **D16** [misurato] Ogni osso figlio ha il perno del padre: elmo (0; 24; 0), braccia (∓5; 22; 0), gambe (∓2; 12; 0). Una cerniera altrove si fa con rotazione più spostamento, `(h − p) − R(h − p)`. Non spostando il perno a gioco acceso: GeckoLib non lo rimette mai a posto. Spostamenti (su; avanti) a 30, 60 e 90 gradi: oggi con cerniera (31; 4,5) 3,2; 2,9 poi 7,4; 3,8 poi 11,5; 2,5. Pesante con (26,5; 1) 0,8; 1,1 poi 2,1; 1,7 poi 3,5; 1,5.
- **D17** [misurato] **Non c'è un osso dell'avambraccio, né delle piastre.** Ogni parte ha un osso del telaio e, per stato, tre del pezzo: colore primario `p1`, secondario `p2`, neutro `n`. Sono vuoti `n` nelle braccia di oggi, `n` e `p2` nelle gambe di oggi, `n` nelle gambe del pesante. Si muove un pezzo intero, o una sua zona di colore.
- **D18** [letto] `SuitRendererImplTest` crea il renderer senza costruttore e riempie solo `head` e `build` (`:82-90`). Se la posa si legge in `applyBaseTransformations`, lì il campo nuovo è `null` e i tre test cadono, salvo tollerarlo o cambiarli.
- **D19** [dedotto] La posa va calcolata dal tempo, non dal numero di disegni: l'anteprima dell'inventario, e uno shader che disegna le ombre, ridisegnano la stessa tuta nello stesso fotogramma. Con partial tick sempre 1 l'inventario andrebbe a scatti di un tick.

## 4. I riquadri delle ossa

[misurato] Pezzi integri; negli altri tre stati le misure sono uguali. I cubi ruotati del pesante sono al loro posto. Per braccia e gambe il lato destro; il sinistro è lo specchio.

| Osso | Oggi: x / y / z | Pesante: x / y / z |
|---|---|---|
| elmo, tutto il pezzo | ±5,25 / 23,25…32 / −6…4,75 | ±1,75 / 24,25…28 / −3…1 |
| testa del telaio | ±4,75 / 22,75…31,25 / −4,75…4,25 | ±1,25 / 23,5…26,75 / −2…0,25 |
| torso, tutto il pezzo | ±13,5 / 8,75…31 / −8,5…9,5 | ±6,75 / 13…25,31 / −5…4,75 |
| corpo del telaio | ±12,75 / 10…30,5 / −6…10 | ±5,25 / 13,5…26 / −4…4,75 |
| braccio destro, pezzo | −13,5…−7 / 9,25…23 / −5,5…5,25 | −9,5…−4,75 / 12,75…23,25 / −2,75…2,5 |
| braccio destro, telaio | −12,75…−3,25 / 6,75…23,5 / ±4,25 | −9,5…−3,55 / 10,75…23,5 / −3,62…2,75 |
| gamba destra, pezzo | −6,25…−0,5 / 0…11,75 / −6,75…5 | −5,5…−1 / 0…15 / −5…3,75 |
| gamba destra, telaio | −6,25…0 / 0…14 / −6,25…4,75 | −6,25…−0,75 / 0…15 / −3,5…2 |

- **D20** [misurato] Nel telaio di oggi l'elmo è un **guscio cavo** di 13 cubi attorno alla testa del telaio. Nel pesante è un **blocco pieno** di 53 cubi: la testa del telaio gli sta tutta dentro, tranne il collo.

## 5. Che cosa si può muovere, e quanto

[misurato] Tuta armata e integra, testa e corpo dritti. "Tocca" = un contatto **nuovo** oltre 0,05 px; le coppie che si compenetrano già a riposo non contano (12 per l'elmo di oggi, 7 per quello del pesante, 41 per il braccio del pesante). Provati 10 px, 90 gradi per l'elmo, 60 per il braccio.

| Movimento | Asse | Oggi | Pesante |
|---|---|---|---|
| **Elmo in su** | y | libero oltre 10 px | libero oltre 10 px |
| Elmo avanti, indietro, di lato, in giù | z, x, y | tocca a 0,25 | tocca a 0,25 (in avanti solo una piega della cresta, 0,28 px al più) |
| **Elmo ribaltato indietro** | attorno a x | tocca da 1 grado con ogni cerniera. La migliore trovata è (31; 4,5): fino a 90 gradi entra al più 0,6 px nel petto e 1,5 nella testa del telaio, in punti nascosti. Con una cerniera bassa (26; 5) entra 2,5 px nel collare e da 23 gradi nei camini | **libero fino a 90** con la cerniera a (26,5; 1) o più indietro. A y 26 o 27 tocca già a 5-7 gradi, sul perno di oggi (24; 0) a 2 |
| Elmo su, poi ribaltato | y, poi x | libero fino a 90 con 4 px di alzata e cerniera (26; 5,5…7) | non serve |
| Elmo ribaltato con la testa girata in su o in giù | attorno a x | dai 20 gradi in su entra 1,2-1,3 px nei camini | pulito da 10 in giù a 20 in su; a 40 in su la cresta entra 0,7 px nell'antenna |
| **Torso intero** | ogni verso | **tocca a 0,25** | **tocca a 0,25** |
| **Piastre del braccio in fuori** (il pezzo, "avambraccio") | x | libero oltre 10 px; su e giù 0,5; avanti, indietro e in dentro 0,25 | tocca a 0,25 in ogni verso: spalla e avambraccio avvolgono il telaio |
| Piastre della gamba | ogni verso | tocca a 0,25 | tocca a 0,25 |
| **Braccio intero in fuori** (telaio e pezzo) | x | libero oltre 10 px | libero oltre 10 px |
| **Braccio intero allargato** | attorno a z, al perno | a 5 gradi la trave entra nella sede dell'attuatore (4 px, nascosta), a 8 la piastra dietro (0,4), a 26-30 il collare (0,5-1,2), a 43 il gomito (1,5) | a 3 gradi la spalla entra nello spallaccio (1,2 px). **Spostato 1 px in fuori: libero fino a 22. 2 px: fino a 60** |
| Braccio intero avanti o indietro | attorno a x | 1 grado; da 8 in avanti il pugno entra 2 px nel montante del petto | 1 avanti, 2 indietro |
| Un pezzo ingrandito attorno al centro | | tocca subito (2 %) | elmo 4 %, gli altri 2 % |

- **D21** [misurato] **L'elmo**: su, o ribaltato all'indietro. Pulito nel pesante con la cerniera giusta; nel telaio di oggi pulito se prima sale di 4 px, altrimenti con contatti piccoli e nascosti.
- **D22** [misurato] **Le piastre del torso non scorrono in avanti**: il pezzo è uno solo e ha anche schiena e spallacci, che entrano nel telaio. Per muovere il solo petto servirebbe un osso nuovo, cioè una geometria nuova e impronte nuove [dedotto].
- **D23** [misurato] **Le braccia**: allargare il braccio intero si può in tutti e due; nel pesante conviene prima spostarlo in fuori di 1-2 px.
- **D24** [misurato] **Facce che mancano.** Spostando un pezzo **intero** i buchi sono pochi: nel pesante 4 per stato (due nel torso, dietro la cella; una per mano), nel telaio di oggi solo il sotto dei piedi (sette facce per gamba, a terra). Spostando nel pesante **una sola zona di colore** se ne aprono 51 nell'elmo, 15 nel torso, 4 per braccio, una per gamba: il generatore non disegna le facce coperte dal telaio o dalle altre zone (`tools/art/heavy_design/surfaces.py:37-56`). Nel telaio di oggi ogni osso è chiuso da sé (`tools/art/exo.py:298-303`), e una zona si può muovere da sola.

## 6. Che cosa si vedrebbe

[misurato, disegnando i file e guardando; i nomi sono delle immagini di prova]

- **D25** **Elmo di oggi, su o ribaltato** (`std-elmo`, `std-elmo-cerniera`, `std-pilota`): si legge benissimo, una botola con pareti interne vere. Sotto resta la testa del telaio con le sue sbarre. La sola visiera (zona `n`) alzata di 3 px mostra solo una fessura nera.
- **D26** **La fascia nera**: la luce dipinta presuppone la posa a riposo (`docs/arte/README.md:135` [letto]). Alzando l'elmo di oggi, la metà bassa che stava nel collare resta quasi nera, e così l'interno delle piastre del braccio, anche a pieno sole.
- **D27** **Elmo del pesante** (`hvy-elmo`): sotto c'è una testa meccanica grigia, chiusa, con due spie rosse; il fondo dell'elmo è scuro e piatto. Sembra un elmo tolto a una macchina, non una tuta che si apre.
- **D28** **Torso del pesante** (`hvy-torso`): 1 px in avanti, da davanti non cambia quasi nulla; da dietro il guscio sparisce e spunta il nucleo grigio. 3 px in su: dalla finestra si vede la metà bassa del pilota, ma il petto (cima a y 27) inghiotte l'elmo. Tolto del tutto: la finestra con il pilota fra le barre, se lo si disegna; altrimenti un abitacolo vuoto.
- **Spallacci del pesante** (`hvy-pezzi`): la zona `p2` del torso alzata di 2 px solleva i due blocchi sulle spalle e si legge bene, ma apre quindici facce (D24).
- **Torso di oggi 3 px in avanti** (`std-torso`): da davanti sembra solo più grosso; gli spallacci vanno con lui e la schiena entra nel telaio.
- **Braccia allargate da 10 a 45 gradi** (`std-braccia`, `hvy-braccia`): si leggono bene in tutti e due. Nel pesante, da 30, il pistone della spalla spunta sopra lo spallaccio, visto da dietro.
- **Piastre staccate in fuori** (`std-pezzi`, `hvy-pezzi`): le braccia di oggi a 2-4 px e quelle del pesante a 3 si leggono come un pezzo che si apre o si serra. Nel pesante i contatti ci sono, ma dentro la spalla e l'avambraccio. I pezzi delle gambe spostati non dicono niente.

## 7. Il pilota

| Pezzi montati | Oggi: che cosa si disegna del pilota | Pesante |
|---|---|---|
| nessuno | testa, busto, braccia | testa, busto, braccia |
| solo elmo | busto, braccia | testa, busto, braccia |
| solo torso | testa, braccia | **niente** |
| solo braccia | testa, busto | testa, busto, braccia |
| tutti | **niente** | **niente** |

- **D29** [letto] Le gambe non si disegnano mai. La regola guarda solo se il pezzo c'è, non il suo stato (`C/client/PilotPose.java:85-110`). La applica `onModelPrepared` (`:288-295`), prima che il modello prenda la posa. Per mostrare il pilota durante l'apertura deve conoscere la posa anche lei, non solo il disegno della tuta.
- **D30** [misurato] **Telaio di oggi**: in pixel di tuta la testa del pilota è larga 4,85 e va da y 24 a 28,85, proprio dietro la visiera. Con l'elmo ribaltato, da davanti se ne vedrebbe il viso intero; senza ridisegnarla si vede uno scheletro vuoto.
- **D31** [misurato] **Pesante**: la testa va da y 20 a 22,67, larga 2,67, il busto da 16 a 20. Sta tutto dietro il torso, 1,6 px sotto l'elmo: nessun movimento dell'elmo lo mostra. Nel gioco vero, con il torso montato, i pixel del pilota sono zero; senza, 6166 (design del pesante §10.3 [letto]).
- **D32** [letto] L'oggetto in mano segue il braccio del modello del giocatore, non le ossa della tuta (`C/client/PilotPose.java:302-325`), e così il braccio nudo del pilota. Allargando solo le ossa della tuta restano dov'erano [dedotto]. All'ingresso la mano principale è vuota (D6): il caso è la seconda mano, e i telai senza i pezzi delle braccia.
- **D33** [letto] Girare le braccia del modello (ANI-06) sposterebbe insieme pilota, oggetto e tuta, ma nessuno dei tre agganci di oggi viene dopo `setupAnim` in terza persona (`C/mixin/client/PlayerRendererMixin.java:42-72`). Le strade sono in `pilota.md`.

## 8. Che cosa deve restare identico

- **D34** [letto] **Le impronte.** `tools/check_art.sh` rigenera i file del telaio di oggi e confronta le immagini per pixel, gli altri byte per byte, **compreso `animations/exoframe.animation.json`** (`:27-28`, `:55-69`), che oggi è vuoto e lo scrive `tools/art/build.py:72`. Un'animazione scritta a mano in quel file fa fallire la CI: la deve scrivere il generatore, o la posa sta nel codice. Il file è uno solo per le due corporature (`C/compat/impl/client/SuitModel.java:20`, `:49-51`). Le impronte del pesante (`:80-82`: atlante `3f9fa27f174102e5`, maschera `6de9c9050a11c682`, ossa `084f9a230016c2fd`) non cambiano se geometria e immagini non si toccano.
- **D35** [letto] **I due confronti al pixel con il riferimento** sono di telai **piazzati e fermi**: `oggi` in `m4p1_shots.sh` (al più 20 pixel sbagliati, `:426`) e la fila in `m4p3_shots.sh` (al più 30, `:132`). Una posa rimasta sulle ossa (D11) la vedrebbero solo con una tuta animata nello stesso fotogramma, che oggi lì non c'è: serve uno scatto nuovo [dedotto]. `suit_reference.py` oggi disegna solo ossa ferme.
- **D36** [letto] **I tempi delle prove.** Fra il comando che veste o piazza e il primo scatto misurato passano almeno 2 s per il braccio e il telaio di `m3d_shots.sh` (`:184-204`), 3 s in `m4p1` (`:554-562`) e `m4p3`, 4 o più nelle altre che guardano la tuta (`m4c`, `m4d`, e `m3a` con la sua attesa di 8). Dopo un'uscita: V tenuto 2 s, con l'uscita dopo il primo (`C/core/config/ExoframesConfig.java:113`), poi 1 s. Un movimento sotto i 2 s non tocca quindi nessuna misura [dedotto]. Cambiano `06-entrato-subito` e `07-entrato-mezzo-secondo` di `m3b_shots.sh`, che si guardano e basta.
- **D37** [letto + dedotto] `debug wear` non passa da `FrameEntry.enter`, ma il client vede gli stessi slot riempirsi. Se l'apertura parte da ciò che il client vede (D3), ogni sequenza che lo usa la farà partire; se parte da un messaggio mandato all'ingresso, nessuna sequenza tranne `m3b` la mostrerà.
- **D38** [letto] **La prima persona** ha quattordici controlli in `m3d_shots.sh`, più quelli del pesante in `m4p1`: il braccio non deve muoversi di un pixel. **L'anteprima** ne ha in `m4a` e `m4p2`, e in `m4b` uno scatto da guardare.
- **D39** [letto] **La tuta addosso non è mai ferma**: il gioco oscilla le braccia da 0 a 5,7 gradi in fuori e di 2,9 avanti e indietro (`AnimationUtils.bobModelPart`). Le sequenze la misurano solo dove non ci sono braccia: nessuna prova di oggi vedrebbe un errore piccolo nella posa addosso [dedotto].
- **D40** [letto] **Rifare le prove**: per la 4p-3 una sola riga di codice cambiata in `SuitRendererImpl`, `SuitDraw` o `SuitBoneRules` obbligava a rifare tutte le sequenze sulle quattro varianti (design del pesante §14.10). Qui cambieranno almeno i primi due. Quali rifare davvero lo conta `prove.md`.
- Test da toccare: `SuitRendererImplTest` (D18), `BuildLookTest` se il record cresce, `PilotPoseTest:79-138` per le parti nascoste; se cambiano i margini del §9 anche `FrameBuildTest:32-54`, `ExoframeGameTests:535` e `:987`, `HeavyFrameGameTests:221` e `:1711` [letto]. Nessun test legge il file delle animazioni.

## 9. Il riquadro che decide se disegnare

- **D41** [letto] Il gioco allarga il riquadro di 0,5 in ogni direzione e salta **tutta** l'entità se è fuori dallo schermo (`EntityRenderer.shouldRender`, quattro varianti; 1.21.1 guarda in più solo il guinzaglio). Quindi non si taglia un pezzo: sparisce la tuta intera, pilota compreso, mentre la punta dovrebbe ancora vedersi al bordo.
- **D42** [letto] La mod aggiunge un margine solo in orizzontale: 0,5 e 0,8 per la tuta addosso, 1,0 e 1,3 per il telaio piazzato (`C/frame/SuitSize.java:145-154`, `C/entity/ExoframeEntity.java:204-207`, `C/core/frame/FrameBuild.java:25-31`, `:92-94`). In altezza nessuno.

[misurato] In blocchi, tuta armata, 0,5 del gioco compreso; per le larghezze il corpo nella direzione peggiore:

| | Oggi | Pesante |
|---|---|---|
| Cima del riquadro | 3,47 | 5,45 |
| Elmo a riposo | 3,09: restano **3,9 px** di alzata | 4,92: restano **3 px** |
| Elmo ribaltato a 30 / 60 / 90 gradi | 3,53 / 3,85 / 4,01: esce da 26 gradi | 5,15 / 5,31 / 5,36: **non esce mai** |
| Mezza larghezza del riquadro, addosso / piazzato | 1,40 / 1,90 | 1,70 / 2,20 |
| Tuta a riposo | 1,39 | 1,74: fuori già oggi di 0,04 |
| Braccia a 10 / 20 / 30 / 45 gradi | 1,53 / 1,68 / 1,80 / 2,00 | 1,94 / 2,14 / 2,41 / 2,72 |
| Le braccia escono: addosso / piazzato | da 2,5 gradi (5,5 a corpo dritto) / da 36 | da ferme (1,5 a corpo dritto) / da 22 |

- **D43** [misurato] A 45 gradi, addosso, restano fuori 0,6 blocchi nel telaio di oggi e 1,0 nel pesante: un'apertura delle braccia vuole margini più larghi. Per chi gioca in terza persona non conta, la tuta è al centro; conta per chi guarda gli altri e per i telai al bordo dello schermo [dedotto].
- **D44** [letto] La targhetta del nome di un altro giocatore sta proprio a 3,47 e 5,45 blocchi (`docs/compat.md:302`): un elmo che si alza la raggiunge.

## 10. Che cosa sorprende, e che cosa andrebbe storto

1. **Il lampo del primo istante** (D5) [dedotto]: se l'apertura parte quando `SuitSize.tick` si accorge della tuta, per qualche fotogramma si vede la tuta già chiusa, poi aperta, poi che si chiude. Il disegno deve trattare "tuta che il tick non ha ancora visto" come l'inizio del movimento.
2. **D45** [letto] **Il corpo girato e il braccio alzato.** Entrando da davanti il server gira la testa del giocatore come il telaio (`C/frame/FrameEntry.java:166`), ma il corpo la segue da solo e resta indietro fino a 50 gradi (`LivingEntity.tickHeadTurn`). Il clic riuscito fa anche dare il colpo al braccio destro, per 6 tick, sul client e a chi guarda (`C/frame/FrameInteractions.java:131`, `:210`; `Minecraft.startUseItem`, `LivingEntity.swing`): in avanti di circa 84 gradi al primo tick, 66 al secondo, 43 al terzo (formula di `HumanoidModel.setupAttackAnimation` [misurato]). Si vede in `docs/test-in-gioco/m3b-screenshot/1.21.1-neoforge-entrato-subito.png`, e lo dice `m3b-entrare-e-uscire.md:93`. Il telaio piazzato di un attimo prima era dritto, con le braccia giù.
3. **Il rimedio dell'attimo senza tuta rende più visibile il punto 2** [dedotto]: se la tuta arriva nello stesso tick del teletrasporto, addosso alla tuta si vede anche il giro del corpo di 130 gradi in un tick, che oggi capita per lo più al giocatore nudo.
4. **Il braccio che dà il colpo passa dentro il petto**: in avanti tocca da 1 grado (§5). Succede già a ogni colpo; durante un'apertura si nota di più [dedotto].
5. **Una posa appiccicata** alla tuta disegnata dopo (D11), **la stazione che si apre da sola** se lo stato è per giocatore (D10), **le luci staccate** se un controller muove un osso `armor*` (D12).
6. **Il pesante non ha niente da aprire** (D27, D28, D31): senza una geometria nuova l'effetto sono elmo, spallacci e braccia che si serrano, non un pilota che entra.
7. **Facce sullo stesso piano** [dedotto]: due pezzi fermi non ne hanno, due che si muovono possono incontrarle a metà strada e fare strisce, che si vedono solo nel client vero (`docs/memoria/trappole.md:116`).
8. **Un elmo la cui faccia si alza da sola** è un gesto già visto in armature note [dedotto]. L'elmo intero che si ribalta verso la schiena e le braccia che si serrano ne stanno più lontani. Giudica il proprietario sulle anteprime.
9. Documenti da cambiare insieme al codice: `docs/compat.md:95` ("Non ha animazioni") e `:215-232` (il contratto del renderer), il commento di `C/client/FirstPersonArm.java:219` [letto].

## 11. Che cosa non ho stabilito

- Se all'accesso, alla rinascita e al cambio di dimensione il primo tick del giocatore **locale** vede già lo slot del petto pieno. Se lo vede vuoto e poi pieno, D3 lo scambia per un ingresso. Il giocatore locale non fa tick finché non ha il suo chunk (`LocalPlayer.tick`), ma l'ordine dei pacchetti non l'ho provato: serve il client vero.
- D5, D11 e D12 vengono dai sorgenti: non li ho visti accadere nel gioco.
- Quante volte per fotogramma disegna la tuta uno shader, e come rende il movimento.
- I contatti sono misurati sulla sola tuta armata e integra, ferma: non con pezzi mancanti, né camminando durante l'apertura (le compenetrazioni del cammino ci sono già, `docs/arte/README.md:81-85`).
- Quattro cubi per stato del pesante (due negli spallacci, uno per gamba) non hanno un nome nei miei elenchi: il contatto è contato, il nome del cubo no.
- Quanto è scura nel gioco la fascia nera dell'elmo alzato (D26): l'ho vista nel disegno di riferimento, che usa luce e colori del gioco, non in uno scatto.
- Quale movimento piace al proprietario.
