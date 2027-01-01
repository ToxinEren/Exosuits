# Ricognizione M5: disegnare i moduli sulla tuta

Sola lettura, ramo `m5-moduli`. "La libreria" è quella delle animazioni: 4.8.4 su 1.20.1, 4.9.3 su 1.21.1. Percorsi sotto `src/main/java/com/toxineren/exoframes/`, salvo dove detto.

Marche: [codice file:riga]; [libreria file:riga], sui sorgenti; [javap], sui quattro jar; [banco], misurato qui; [calcolo]; [dedotto].

**Il banco** è un programma a perdere che fa girare, senza gioco, il renderer vero della tuta (la classe compilata del progetto) e un secondo renderer di prova per i moduli, sulle due versioni vere della libreria, con le due geometrie vere. Annota ogni vertice, luce, colore e richiesta di buffer, e misura i tempi. Ritrova le 2672 facce dei documenti. Non prova ciò che fa la scheda video. Sta in `<scratchpad>/m5/ricognizione/disegno-lavoro/`, si rilancia con `banco/corri.sh <1.20.1|1.21.1> <prove>`. Gira sui due jar Fabric; gli altri due hanno gli stessi sorgenti, tranne import, eventi e pulizia dei campi a fine disegno [confronto dei sorgenti].

## In breve

1. **Un secondo renderer, chiamato dopo quello della tuta.** Stessa posa, scala e apertura, sulle due versioni: vertici uguali al bit se le ossa hanno gli stessi perni di quelle della tuta, altrimenti entro 0,0000013 blocchi [banco].
2. **Lo strato dentro il renderer di oggi, previsto dal design M4 §16, non prende la posa**: tutti i vertici fuori posto, sulle due versioni [banco].
3. **Nessuno ha mai misurato i fotogrammi al secondo.** Di processore, 250 cubi di moduli costano in più un terzo della tuta, o poco oltre (29-42 %) [banco].
4. **Una base comune ai due renderer li ripaga**: tuta e moduli insieme costano almeno un quarto meno della tuta di oggi, con la prima passata identica [banco].
5. **Agli altri oggi non arriva nessun modulo.** Montati, alimentati e visore vanno nel riassunto visivo; getto, lama e atterraggio in un pacchetto nuovo.
6. **"Piena luce" nel gioco vale fra 0,40 e 0,74** su ogni faccia che non guarda in su: fiamme e lente sembrerebbero spente. Si corregge con le normali, provato.
7. **Per la grafica**: nel pesante una lama in un segmento solo si stacca dalla custodia (corsa 9,5, custodia 6,75). Va detto subito a chi disegna.

## 1. Oggi

| Chi disegna | Dove | Vista | Apertura |
|---|---|---|---|
| Tuta indossata, mia e degli altri | `client/SuitLayer.java:49-66` | dal segnaposto del torso, in cache per stack (`:103-114`) | `SuitMotion.opening` |
| Figura dell'inventario | la stessa strada | la stessa | la stessa, con frazione di tick fissa a 1 |
| Telaio piazzato | `client/ExoframeEntityRenderer.java:66-79` | dal dato sincronizzato, in cache per entità (`:91-104`) | chiuso, salvo il comando di prova |
| Anteprima della stazione | `client/SuitPreview.java:67-91` | da `StationView`, non dal riassunto (`client/StationLayout.java:536-544`) | sempre chiuso |
| Braccio in prima persona | `client/FirstPersonArm.java:225-255` | quella della tuta indossata | sempre chiuso |
| Oggetto | nessuno | icone piatte (`models/item/*.json`) | |

- I primi quattro passano da `SuitDraw.draw` (`client/SuitDraw.java:69-95`), il braccio chiama `renderArm`. `ClientCompat.ByBuild` (`compat/client/ClientCompat.java:66-88`) sceglie il renderer della corporatura.
- **La vista** (`compat/client/SuitView.java:25`, `:89`): per ogni slot stato e due colori, più corporatura e `lit`. Nessun modulo. La copiano tre posti: `withBuild` (`:44`), l'anteprima e la vernice in prova (`client/StationPaintRules.java:142-146`).
- **Le ossa**: `SuitBoneRules` decide che cosa si vede e di che colore (`:89`, `:115`, `:147`); `OpeningBones.of` (`:61`) quanto si muovono. Si riscrivono a ogni passata, anche a zero (`compat/impl/client/SuitRendererImpl.java:189-205`).
- **Le luci**: una seconda passata dello stesso modello con la maschera, a luce piena o scura 0x38 (`SuitRendererImpl.java:250-296`). Dev'essere l'ultimo **strato** perché dopo la sua richiesta il buffer della tuta è chiuso (1.21.1) o riusato (1.20.1). Vale dentro un renderer: fra due non c'è vincolo, finché le facce non stanno alla stessa profondità.
- **Tipo di disegno** `armorCutoutNoCull`, uguale sui quattro: niente trasparenza, entra nel contorno del bagliore [javap].
- **Fra le due versioni** cambiano `prepForRender` (4 o 10 argomenti) e il colore (quattro float o un intero).

## 2. La seconda geometria

| | A. Secondo renderer | B. Strato del renderer di oggi | C. Ossa fuse nei file della tuta |
|---|---|---|---|
| Posa | giusta da sé [banco] | sbagliata: `preRender` riprende le ossa della tuta ([libreria] `GeoArmorRenderer` 4.8 `:278`, 4.9 `:318`, `:434-448`). Giusta copiando a mano sei ossa [banco] | giusta |
| Disegni per tuta | da 2 a 4 | da 2 a 4 | 2 |
| Vertici | gli stessi nelle tre (§9) | | |
| Costo fisso | circa 0,005 ms [calcolo] | un po' meno | nessuno, ma ogni osso in più allunga la ricerca di §9 |
| File approvati | intatti | intatti | cambiano, o un passo di fusione nella build con atlante nuovo |
| Senza moduli | non si chiama: tutto com'è oggi | da saltare a mano | le ossa ci sono sempre |
| Se si rompe | la tuta è già disegnata | può perdere le luci | niente tuta |

**Scelta: A**, chiamato da `ClientCompat.ByBuild` subito dopo quello della tuta e solo se la vista ha moduli. Vuole condizioni solo per versione (le firme di §5), nessuna per loader. Fondere le ossa a gioco avviato non conviene: due atlanti vogliono un cambio di buffer a metà ricorsione.

Classi nuove, sul modello di quelle della tuta: `compat/ModuleBones` (nomi), `compat/client/ModuleBoneRules` (che cosa si vede, acceso, scurito) e `ModuleMoves` (di quanto si muove), `core/module/ModulePose`, `frame/ModuleMotion` (orologi e pacchetto), più il renderer.

**L'ordine** con due tute [banco, sulle due versioni]: atlante, luci, atlante dei moduli, luci dei moduli, poi la tuta dopo.

| Rischio | Esito |
|---|---|
| Luci | ogni renderer chiude le sue. I controlli della grafica tengono a 0,1 unità le facce sullo stesso piano, quindi fra i due nessuna parità di profondità |
| Contorno del bagliore | lì le luci non si chiudono da sole: le chiude la richiesta dei moduli, e in fondo restano aperte quelle dei moduli, come oggi quelle della tuta [banco] |
| Buffer trasparenti | non c'entrano: fiamme comprese, tutto è opaco |
| Pacchetti di shader | stesso tipo di disegno: stesso limite di oggi, non provato |
| Campi tenuti dalla libreria | su Forge 1.20.1 non li azzera lei: si azzerano come in `SuitRendererImpl.java:135-146`. I dati d'animazione per entità sono in comune fra i due renderer: innocuo, non ci sono animazioni [banco] |
| Ricarica delle risorse | la libreria carica da sé ogni file in `geo/`; uno illeggibile fa fallire la ricarica di tutti [libreria, cache dei modelli] |
| Riquadro di scarto | **troppo stretto**, sotto |

**Riquadro di scarto** (`frame/SuitSize.java:146-158`). Il gioco aggiunge 0,5 per lato [javap]. Raggio dal centro, in blocchi [calcolo]:

| | Oggi: a riposo / aperta | Getto | Custodia a riposo | Custodia, tuta aperta | Lama fuori, braccio a 60° |
|---|---|---|---|---|---|
| Telaio di oggi | 1,40 / 1,80 | 1,74 | 1,49 | 1,96 | 2,37 |
| Pesante | 1,70 / 2,20 | 1,93 | 2,00 | 2,63 | 3,79 |

Al bordo dello schermo la tuta sparirebbe con i moduli ancora in vista. `cullingMargin` (`core/frame/FrameBuild.java:25`, `:31`) da 0,5 a 1,0 e da 0,8 a 1,6. Non costa nulla; cambia `FrameBuildTest`. Resta fuori solo la lama durante un colpo, per mezzo secondo e al bordo. Al telaio piazzato (1,90 e 2,20) bastava già.

**Trappole trovate:**

1. **Il limite della testa del pesante** (20 gradi) sta in `SuitRendererImpl`: un renderer che non lo rifà stacca la visiera dall'elmo appena si guarda più in giù [banco].
2. **Anche la scala di un osso resta dal disegno prima**: si scrive sempre, a ogni passata, come posizione e rotazione. Fatto così, dopo una tuta in uso una a riposo torna uguale al bit [banco].
3. **Mai allungare una fiamma a zero**: le normali diventano infinite, sulle due versioni [banco]. Sotto il 5 % l'osso si nasconde.
4. **Il perno delle ossa `module…` non è scritto nell'incarico della grafica** (§6 lo dice solo per le sei ossa e le parti mobili). Conviene chiedere quello del padre, come i pezzi; il codice però non lo dia per scontato: con la formula generale l'apertura torna con un perno qualunque [banco].
5. **Le viste si copiano** in tre posti (§1): i moduli entrano nel costruttore senza scorciatoie, come `lit`, così una copia che li dimentica non compila.

**La prova a perdere nel client vero**, su 1.20.1-forge e 1.21.1-neoforge: dare al secondo renderer, come "moduli", i cubi della tuta stessa, con gli stessi perni e una copia di atlante e maschera (la geometria la fa `banco/specchio.py --perni-uguali`), e dipingere la tuta di bianco, perché i moduli non prendono tinta. Se posa, profondità, luci e ordine sono giusti, gli scatti con e senza differiscono di **zero pixel**. Da guardare: le due corporature, una tuta che si apre, buio, anteprima, `minecraft:glowing`, dopo F3+T.

## 3. Che cosa si muove

`SuitOpening.Pose` resta com'è: la legge anche l'oggetto in mano (`client/PilotPose.java:275-287`). Accanto, un secondo argomento obbligatorio, **`ModulePose`** (Java puro, in `core/module/`): fiamma, lama, visiera e martelli da 0 a 1, e l'angolo della ruota, con `REST` a zeri esatti. La prendono `SuitDraw.draw`, `render` e anche `renderArm`. Anteprima e telai piazzati passano `REST`.

| Parte | Movimento proposto | Orologio | Che cosa lo fa partire |
|---|---|---|---|
| Fiamma | compare in 3 tick, oscilla fra 0,85 e 1,15, sparisce in 3 | da quando è accesa, da quando è spenta | §4; per sé, subito |
| Lama | fuori in 2 tick, resta 8, rientra in 4; un colpo nuovo allunga la sosta | due: primo e ultimo colpo | §4 |
| Visiera | 6 tick; la lente si accende quando è giù | dall'ultimo cambio | il bit `visore` che cambia |
| Martelli | giù in 1 tick, fermi 3, su in 5 | dall'atterraggio | §4 |
| Ruota | un giro ogni due passi: `walkAnimation.position(parziale) × 0,6662` | nessuno: è già quello delle gambe, per ogni giocatore [javap] | |

- **Dove stanno gli orologi**: in `frame/ModuleMotion`, accanto a `SuitMotion`, con `EntryClock` (`core/frame/EntryClock.java:15`): mappe a chiavi deboli, contate sui tick del giocatore, quindi ferme in pausa. Chi disegna legge la posa una volta e la passa. Il renderer non la cerca mai dall'entità: anteprima e prima persona gli danno il giocatore locale.
- **I numeri** (gradi, corsa) arrivano con il pacchetto della grafica: una tabella per corporatura e un JSON in `tools/art/designs/`, confrontati da un JUnit, come `suit_opening.json`.
- **Segno**: la visiera si abbassa con `rotX` **negativa** [visto disegnandola].
- **L'apertura porta con sé** il visore come l'elmo e la lama come le piastre del braccio (`OpeningBones`, parti `HELMET`, `RIGHT_PLATES`, `LEFT_PLATES`). Torso e gambe stanno fermi, e i loro moduli anche.

**La lama in un segmento solo.** Telaio di oggi: custodia lunga 9, corsa 8,5: resta dentro mezza unità. Pesante: custodia 6,75, corsa 9,5: **si stacca**. Lì servono due segmenti. I controlli dell'incarico non lo guardano: va aggiunto "a fine corsa ogni segmento resta infilato di almeno 0,5 unità".

**In prima persona** il braccio si vede solo a mano vuota o con la mappa: con un'arma in mano la lama non si vede mai, e lo dicono suono e HUD. A 960×540, con il segnaposto [calcolo: lo stesso conto ridà per il braccio di oggi 286x205+674+335 e 8,77 %, cioè le misure del client in `FirstPersonArm.java:66-67`]:

| | Braccio di oggi | Con la custodia | Lama fuori | Dove cade la lama |
|---|---|---|---|---|
| Telaio di oggi | 8,8 % | 8,9 % | 9,9 % | 105x125+855+211 |
| Pesante | 4,6 % | 8,8 % | 9,3 % | 76x84+748+209 |

A riposo sta fra il 3 e il 14 % voluti e fuori da mirino e barra; durante il colpo, con la lama tutta fuori, la punta sfiora il mirino (31 pixel su un riquadro di 16x16). Nel pesante la custodia copre mezzo avambraccio. **Scelta**: in prima persona si vedono i moduli di quel braccio come li vedono gli altri, custodia e lama comprese.

**L'oggetto in mano** resta dov'è. Volume che cade nel posto della custodia [calcolo]: spada, piccone, arco e blocco 0; scudo 2 % nel telaio di oggi e 4,6 % nel pesante, balestra 1,8 e 3,7, oggetti piatti nel pesante 3,5. Si accetta e si scrive fra i limiti.

## 4. Che cosa deve sapere il client

| | Il proprio | Gli altri | Telai piazzati |
|---|---|---|---|
| Arriva oggi | lo stato intero, con moduli e interruttori (`compat/impl/FrameStateCodec.java:59-80`) | il riassunto sul segnaposto: pezzi e `lit` (`compat/SuitSummary.java:25`, `:50`) | lo stesso riassunto (`entity/ExoframeEntity.java:47`, `:90`) |
| Moduli montati | c'è, ma il disegno legge il riassunto | **manca** | **manca** |
| Alimentati (energia normale) | c'è | **manca** | **manca**: serve alle spie |
| Visore acceso | c'è | **manca** | si ignora: a riposo |
| Getto | lo sa da sé, dal tasto | **manca** | non serve |
| Colpo, atterraggio | **manca** | **manca** | non serve |

**Ciò che dura va nel riassunto**: i moduli di ogni pezzo, e due bit, `alimentati` (energia normale) e `visore` (interruttore acceso, alimentato, elmo non rotto). È la strada di `lit`: un cambio raro riscrive il torso e il gioco lo porta a tutti, anche a chi arriva dopo.

- Lo scrivono i sette chiamanti di `SuitSummary.of`, il primo `frame/SlotGuard.java:105`, a ogni tick. `alimentati` vuole le regole: `RedstoneExoframes.rules().evaluate`, che `frame/SuitTick.java:198` chiama già a ogni tick.
- Le chiavi nuove si scrivono solo se servono, come `unlit`: un telaio senza moduli resta com'è oggi. Gli id sconosciuti si saltano.
- **Un riassunto non va bene per il getto**: ogni tocco del tasto riscriverebbe uno slot dell'armatura.

**Ciò che dura un attimo:**

| Strada | Costo | Perché sì o no |
|---|---|---|
| Il colpo del braccio, che il gioco manda già | zero | parte a ogni clic, anche a vuoto e scavando [javap, `handleAnimate` → `swing`]: la lama uscirebbe per scavare. E colpisce solo il braccio principale |
| Il bit 2 dei dati condivisi dell'entità, senza nome sui quattro jar [javap] | zero, arriva anche a chi comincia a guardare | vuole un mixin, e un'altra mod può usarlo |
| **Un pacchetto, `module_signal`**: entità e un byte | pochi byte | **scelta**: un canale per getto acceso, getto spento, lama e atterraggio, con `SuitMotion.sendNear` (`frame/SuitMotion.java:99`, 160 blocchi), come per l'ingresso |

Il getto si rimanda ogni 10 tick finché spinge, e senza notizie da 15 il client lo spegne: regge anche uno spegnimento perso.

**Chi comincia a guardare a metà** vede subito i moduli e la visiera già al suo posto: il primo stato visto non si anima, solo i cambi. La fiamma arriva entro mezzo secondo; lama e martelli già partiti non li vede.

**L'anteprima** ha la sua strada: `StationView.PieceInfo` non ha moduli, e `StationLayout.suitView` deve passarli.

## 5. Luci

**Osso per osso si può.** La passata di oggi ha una luce e un colore per tutta la tuta. `getColorForBone`, uguale sulle due versioni, cambia il colore ma non la luce. Serve `renderCubesOfBone`, con due firme (una condizione di versione). Provato: a tuta spenta e visore acceso la lente esce a luce piena e le spie a 0x38 con la luce del posto [banco, sulle due versioni].

| Parte | Accesa quando |
|---|---|
| Spie dei moduli | alimentati, e il pezzo non è rotto |
| Lente | il bit `visore`, a visiera abbassata |
| Fiamme | sempre, quando si vedono |

**"Piena luce" non è piena.** Lo shader ombreggia anche la luce piena secondo dove guarda la faccia: 0,74 a nord e a sud, 0,50 a est e a ovest, 0,40 in giù [file del gioco, `light.glsl`, sulle due versioni]. Una fiamma (255, 140, 32) diventa (128-189, 70-104, 16-24); la lente, che da abbassata guarda un po' in giù, sta fra 0,40 e 0,54 [calcolo]. **Rimedio**: alle parti accese da sole si dà la normale verso l'alto (`createVerticesOfQuad`, un'altra firma per versione): 1,00 su tutte le facce [banco], 0,88 nel Nether, che ha luci sue [calcolo]. Le spie rosse restano come quelle della tuta.

- **Di notte** le parti accese si vedono ma non illuminano attorno.
- **Figura dell'inventario**: stessa strada, niente da fare.
- **Anteprima**: a riposo, quindi visiera alzata e spenta; le spie seguono la cella.

## 6. Usura

Luminanza media dei pezzi rispetto all'integro, pesata con l'area delle facce [misurato sui due atlanti]:

| | Danneggiato | Critico | Rotto |
|---|---|---|---|
| Telaio di oggi | 0,77 | 0,56 | 0,31 |
| Pesante | 0,80 | 0,59 | 0,45 |

Da pezzo a pezzo cambia di 0,04 al più. **Scelta**: sono i fattori del modulo, applicati al colore della prima passata in `renderCubesOfBone`, con lo stato del **suo** pezzo (`PieceView.state`): due gambe diverse, due tinte. Da rotto: spie, lente e fiamme spente, visiera alzata, lama dentro. Un JUnit ricalcola i numeri dagli atlanti, così se la grafica cambia lo si sa.

## 7. Fiamme e fumo

**Il punto** è il perno dell'osso della fiamma: lo dice la geometria, un JUnit lo confronta con la costante. Nelle coordinate dell'incarico, con *u* = scala × 0,9375 / 16 (0,0967 e 0,1758), dai piedi: su (y + 0,016)·u, indietro z·u, di lato x·u, secondo lo yaw del **corpo**. Accovacciati, prima: y' = 20,8 + (y − 24)·cos 0,5 + z·sin 0,5 e z' = −(y − 24)·sin 0,5 + z·cos 0,5. Dista al più 0,0006 blocchi dal disegno vero, dritto e accovacciato [banco]. Su 1.21.1 si moltiplica anche per la scala del giocatore.

| Con i posti dell'incarico | Su | Indietro | Di lato |
|---|---|---|---|
| Telaio di oggi | 1,36 | 1,21 | ±0,46 |
| Pesante | 2,82 | 1,27 | ±0,66 |

- **Solo client**, in un giro a fine tick come `client/SuitClosing.java:65-80`, mai dentro il disegno, che dipende dai fotogrammi. L'evento gira anche in pausa: si controlla.
- **Quante**: per ugello uno sbuffo di `SMOKE` a tick e una `FLAME` ogni due, verso il basso più la velocità del giocatore. Vivono in media 16 e 20 tick [javap, calcolo]: circa 50 per giocatore, mille con venti in volo, su un massimo di 16 384 per tipo.
- **Limiti già fatti**: oltre 32 blocchi il gioco non ne crea, e l'opzione "Particelle" le riduce [javap, quattro jar]. La fiamma disegnata si vede lo stesso.

## 8. Segnaposto e controlli

**Il più piccolo che rispetta l'incarico**: uno script di 131 righe, sola libreria standard, sei file, 23 ossa, 35 e 33 cubi, una piastrella di colore per materiale. C'è: `segnaposto.py`, accanto a questo file, disegnato addosso alle due tute con il disegnatore del repository. Andrebbe in `tools/art/modules_placeholder.py`; le cinque icone provvisorie in `tools/gen_placeholders.py`, con le altre.

| Controllo | Che cosa impara |
|---|---|
| `tools/check_art.sh` | un blocco come quello del pesante: rigenera e confronta; con i file veri, anche le impronte |
| `tools/art/names.py` | nulla: guarda già le cartelle |
| `tools/client/suit_reference.py` | oggi rifiuta ossa che non conosce (`BONE`): le ossa dei moduli, il secondo atlante, quali moduli e in che posa. Una prova sta in una cinquantina di righe (`foglio.py`) |
| `GlowMaskTest` | due maschere in più nell'elenco |
| JUnit nuovo, per corporatura | nomi, padri e perni; al più 250 cubi; le parti mobili ci sono; lama infilata a fine corsa; destra e sinistra a specchio |

**Il cambio con i file veri**: stessi nomi, quindi sei file, il JSON dei movimenti con la sua riga di tabella, le impronte. Nessuna logica: quali cubi sono accesi il codice lo legge dalla maschera, i punti dalle ossa.

**Attenzione a `main`**: la regola vuole nel gioco solo grafica approvata. Finché ci sono i segnaposto, o il ramo non si unisce o il secondo renderer resta spento dietro una costante, accesa nello sviluppo da una proprietà. Consiglio la seconda: regole e stazione non aspettano.

## 9. Quanto costa, e le prove

**Fotogrammi al secondo: nessun numero.** Le checklist con i venti telai (4d, 4p-3) non hanno mai avuto un esito, e il client del cloud disegna senza scheda, fermo a 30. Ciò che si può misurare qui è il processore: la libreria ricalcola ogni vertice a ogni fotogramma.

Venti tute armate, tre giri. I millisecondi cambiano con il carico della macchina, quindi conta il rapporto con la tuta di oggi [banco]:

| | 1.21.1 | 1.20.1 |
|---|---|---|
| La tuta com'è oggi, a fotogramma | 10-17 ms = 100 | 15-25 ms = 100 |
| In più, moduli da 250 cubi | +29-36 | +34-42 |
| In più, i segnaposto (35 cubi) | +5 | +6 |
| Tuta con la base comune | 34-37 | 39-43 |
| Tuta e moduli da 250 cubi, con la base comune | 43-64 | 63-74 |

**Da dove viene il risparmio:**

- **La passata delle luci è metà del tempo**: ridisegna 2672 o 2824 facce, e, con i pezzi integri, i cubi con almeno un texel acceso ne hanno 64 in tutto. È il "filtro dei cubi" che il design M4 §16 (decisione 6) rimandava alla misura sul PC.
- **Una ricerca ne vale da sola il 25-40 %**: a ogni osso, nelle due passate, anche se nascosto, la libreria scorre l'elenco delle ossa colorate calcolando due impronte a confronto ([libreria] `DyeableGeoArmorRenderer.java:43-51`, `GeoBone.java:418-430`). Un dato per osso, tenuto per identità, la toglie.
- I due guadagni si sovrappongono: insieme tolgono il 57-66 %.

**Scelta**: un primo task con una base comune (limite della testa, pulizia dei campi, dato per osso, cubi accesi letti dalla maschera alla ricarica, luce e colore osso per osso), su cui stanno tuta e moduli. La prima passata è uguale a oggi vertice per vertice, e la seconda ridisegna solo ciò che la maschera accende [banco; la prova è `base-comune.java.txt`, accanto a questo file]. Si prova con gli scatti che non cambiano di un byte: la fila di `m4p3`, `buio-telaio` di `m4d`, la stazione di `m4a`, le anteprime di `m4p2`. Se non si vuole toccare il renderer approvato, i soli moduli nascono già così, e aggiungono il 22-33 % invece del 29-42.

**Le prove che ci sono**: `SuitRendererImplTest` (il metodo vero, senza gioco), `OpeningBonesTest`, `SuitBoneRulesTest`, `SuitViewTest`, `SuitOpeningTest`, `FirstPersonArmTest`, `SuitSummaryTagsTest`, `GlowMaskTest`, le due della geometria. Nel client vero le sequenze `m3a`-`m4e`, tutte senza moduli: **devono restare com'erano**.

**Che cosa serve in più:**

- un comando di prova come `debug opening`: montare moduli su una tuta o un telaio, e tenere ferma ogni parte da 0 a 100. Senza, nessuno scatto si ripete;
- una sequenza nuova: le due tute, a riposo e in uso, davanti e dietro, giorno e buio, quattro stati, tuta aperta a metà, prima persona, anteprima; un film di lama, visiera e martelli;
- JUnit: pose e zeri esatti a riposo, niente ereditato dopo una tuta in uso, la testa limitata, luce osso per osso, orologi, riassunto con e senza moduli.

## Decisioni del proprietario

Si possono chiedere insieme alle anteprime.

| # | Domanda | Intanto |
|---|---|---|
| 1 | La lama esce solo quando il colpo va a segno, o a ogni colpo del braccio? | solo a segno, un paio di tick dopo il gesto perché lo dice il server; se sta sul braccio che non colpisce esce lo stesso, a braccio fermo |
| 2 | Fiamme e lente a pieno colore, o ombreggiate come le luci della tuta? | a pieno colore |
| 3 | Su un telaio parcheggiato il visore resta acceso? | no: alzato e spento |

## Prove a perdere nel client vero, prima di costruire

1. **Il secondo renderer con i cubi della tuta** (§2), una 1.20.1 e una 1.21.1: zero pixel diversi. È quella che conta.
2. **Fiamme e lente** con la normale in su, di giorno, al buio e nel Nether, che ha luci sue.
3. **La custodia in prima persona**, soprattutto nel pesante, a 16:9 e su uno schermo più largo.
4. **Il getto visto da un altro**: giocatore finto che accende, spegne, entra in vista a metà, con un pacchetto perso.
5. Sul PC: venti tute senza e con moduli. È la prima misura vera.

## Dove codice o gioco smentiscono i documenti

1. **Design M4 §16**: "uno strato nuovo (moduli…) va aggiunto prima" di quello delle luci. Uno strato con un'altra geometria non prende la posa.
2. **La soglia del quinto** (design M4 §16, decisione 6) non è mai stata verificata: le checklist 4d e 4p-3 chiedono i fotogrammi con venti telai, nessun esito è tornato.
3. **Incarico della grafica §5**: il gioco ridisegna i texel accesi "a piena luce". Fra 0,40 e 1, secondo dove guarda la faccia.
4. **Incarico della grafica §4**: i posti del getto e della custodia escono dal riquadro di scarto di oggi.
5. **Incarico della grafica §5-§6**: non dice il perno delle ossa `module…`, né che la lama debba restare infilata; nel pesante "anche in due segmenti" è un obbligo.
6. **Design M3, riga 46, e Javadoc di `SuitSummary`**: i moduli non si mandano agli altri. Con tutti e cinque visibili, quelli montati sì.
7. **Design M4 §16, decisione 6**: il costo delle luci "si giudica sul PC". Quello di processore si vede già, ed è metà del disegno.
