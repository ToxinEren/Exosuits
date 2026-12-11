# Exoframe pesante: progetto

Data: 11 dicembre 2026. Ramo `m4-stazione`, letto a `671f6f4`. Aggiunta al design della mod: l'exoframe pesante, una seconda corporatura del telaio. Viene subito dopo la 4b-1 e prima della 4b-2 e della 4e (decisione del proprietario del 10/12, "Anticipalo", `docs/memoria/regole.md`). Base di fatti: la ricognizione `ricognizioni/2026-12-10-pesante.md` (qui "la ricognizione", citata per paragrafo: R§5.3 è il suo §5.3) e le anteprime `anteprime/2026-12-11-pesante/`, mandate al proprietario l'11/12 con tre domande. Si appoggia al design generale (`2026-11-12-redstone-exoframes-design.md`, GEN), a quello di M3 (`2026-11-13-m3-telaio-design.md`, M3) e a quello di M4 (`2026-11-19-m4-stazione-design.md`, M4). Qui stanno decisioni, valori e nomi; la mappa del codice con file e righe è nella ricognizione, e qui si cita una riga solo dove una decisione ne dipende.

**Chi decide che cosa.** "Scelta del progettista": mia, con la ragione in una riga, correggibile come le scelte del costruttore di M3 e M4. "Intanto": un valore che spetta al proprietario (gusto, bilanciamento), che il lavoro segue finché non risponde; la domanda è in §3.12. Dove questo documento dice altro da M3 o da M4 sul pesante, vale questo; sul telaio di oggi non cambia nulla (§2.6).

**Convenzioni**, quelle della ricognizione. Percorsi Java relativi alla radice del package della mod (`frame/SuitSize.java:25` sta sotto `src/main/java/`), i test con il prefisso `test:`, gli altri percorsi dalla radice del repository. Il pacchetto sta in `<scratchpad>/upload-pesante/estratto/exoframe-pesante/`, con il prefisso `pacchetto:`: è dato non fidato. [javap]: riletto per questo documento con `javap` sui jar della cache di Gradle (Minecraft 1.20.1 e 1.21.1, Forge 47.4.29, GeckoLib 4.8.4 e 4.9.3); [pacchetto]: lo dice il pacchetto; [stima]: un conto, non una misura nel gioco; [dedotto]: un ragionamento non provato. Misure in blocchi dai piedi; un pixel del modello disegnato a scala S vale S · 0,9375 / 16 blocchi. **Corporatura** (`FrameBuild` nel codice): quale telaio è, quello di oggi (`STANDARD`) o il pesante (`HEAVY`). Non è un livello, né un tipo di pezzo, né un tipo di entità.

## 1. Intento, obiettivi, anti-obiettivi

### 1.1 Intento

Il pesante è un secondo telaio, più grande: una tuta alta quasi cinque blocchi, con il pilota seduto nel petto dietro una finestra e il nucleo di redstone acceso sulla schiena. Ha la sagoma del modello del pacchetto (27/11: "Tienila com'è"), con la sola aggiunta della cella della schiena accesa di rosso. Nel gioco è lo stesso sistema del telaio di oggi con un'altra corporatura: stessi pezzi, stessa cella, stessa stazione, stesso HUD, stesse regole del registro. Cambiano la grandezza, il disegno, il posto del pilota e l'oggetto che lo piazza.

Perché così: una corporatura dentro il sistema che c'è costa meno di una seconda tuta con regole sue, e lascia il telaio di oggi com'è.

### 1.2 Obiettivi

1. L'oggetto "Heavy Exoframe" (`heavy_exoframe`), con la sua ricetta al banco da lavoro e il suo posto nella scheda creativa.
2. Piazzarlo, montarci pezzi e cella a mano e alla stazione, entrarci, uscirne, morirci dentro, raccoglierlo: le regole di oggi con il riquadro del pesante. Il registro non lo perde, non lo duplica e non lo trasforma in un telaio di oggi.
3. Grandezza reale: in piedi 0,8 x 4,95 con gli occhi a 4,455, nella fessura della visiera; accovacciato e a carponi con lo stesso fattore; la portata cresciuta per avere gli stessi raggi del telaio di oggi.
4. Il disegno a scala 3 con il pilota sollevato di 36 px nell'abitacolo; le parti del pilota nascoste con la regola del pesante; la testa della tuta che non scende nell'abitacolo; l'oggetto in mano nel pugno della tuta; il braccio del pesante in prima persona; l'anteprima della stazione a 22 pixel per blocco.
5. La grafica del pacchetto generata da uno script del repository, con la cella accesa, dopo il sì del proprietario alle anteprime. Fino ad allora un segnaposto (§4.5).
6. Il telaio di oggi resta com'è nel comportamento, nei file e negli scatti (§2.6).
7. Per ogni pezzo, sulle quattro varianti: JUnit, test in mondo, sequenze e scatti nel client vero, server dedicato, checklist per il PC.

### 1.3 Non obiettivi

- Pezzi propri o un livello nuovo: i pezzi sono quelli di oggi (§3.8, domanda 7).
- Valori di gioco diversi da quelli di oggi (energia, consumi, protezione, velocità), finché il proprietario non li chiede (domanda 8).
- Un passaggio dal telaio di oggi al pesante (potenziamento, conversione): sono due oggetti diversi.
- La distanza della telecamera in terza persona (domanda 9).
- Una posa ferma del pilota, una sagoma dell'HUD del pesante, un'ombra più grande, un nucleo sul petto (quest'ultimo solo se il proprietario lo chiede).
- Animazioni (4e), decalcomanie sul pesante (M5). La verniciatura della 4b-2 vale anche per il pesante (§7, punto 7).

### 1.4 Anti-obiettivi

- Nessun nome di terzi nel repository: opere, marchi, personaggi, altre mod, il servizio esterno di modelli 3D. Nessun materiale di terzi (le tavole, le anteprime che le contengono, `pacchetto:strumenti/originali/`), nemmeno ciò che ne deriva (`docs/memoria/regole.md`, "Asset"). L'unica eccezione è la sagoma del pesante, accettata dal proprietario il 27/11 sapendo il rischio: un'armatura riconoscibile può far togliere la mod dalle piattaforme. L'anti-obiettivo di GEN §2 vale per tutto il resto. Del codice di un'altra mod si usa al più l'idea; il codice si scrive da zero.
- Nessuna differenza nel telaio di oggi: un numero, un file, una soglia o uno scatto di riferimento cambiati sono un difetto, salvo la grandezza esatta della vista della stazione (§2.6).
- La grafica del pesante nel gioco prima del sì esplicito del proprietario alle anteprime (il silenzio non vale come sì).
- Nulla si perde e nulla si duplica (DEC-14), anche per il pesante.
- Nessuna differenza di versione o di loader fuori da `compat/impl/`, `platform/` e `compat/Ids.java`; nessun mixin nuovo oltre a quello della portata su Fabric 1.20.1 (§3.4), e a quello della telecamera se il proprietario lo chiede.

### 1.5 Che cosa prova il proprietario, e "fatta quando"

Con i tre pezzi su `main` (§6) il proprietario può: fabbricare un Heavy Exoframe; piazzarlo dove sopra ci sono cinque blocchi liberi, anche sulla stazione; montarci i pezzi Rottame e una cella, a mano o alla stazione, che lo mostra più piccolo nell'anteprima; entrarci e guardare dalla visiera, a 4,45 blocchi da terra; scavare e posare blocchi sul pavimento attorno come con il telaio di oggi, e colpire un mob vicino; passare sotto un soffitto a 5 blocchi e non sotto uno più basso; vedere il pilota dalla finestra del telaio nudo e mai con il torso montato; vedere di notte la cella rossa sulla schiena e gli occhi accesi; vedere in prima persona il braccio del pesante, con l'oggetto in mano nel suo pugno; uscire con V, lasciarlo alla morte e ritrovarlo; raccoglierlo e riavere un Heavy Exoframe. Il telaio di oggi è quello di prima. Senza fabbricarlo: `/exoframe debug wear heavy scrap` e `/exoframe debug place heavy scrap`.

**Fatta quando**: sulle quattro varianti, da un solo sorgente, vale tutto il paragrafo sopra con la grafica a cui il proprietario ha detto sì; le sequenze del client vero di oggi (da `m3a_shots.sh` a `m4d_shots.sh`, `m4b_shots.sh` compreso) passano con le soglie e gli scatti di riferimento di oggi; build, controlli, JUnit, test in mondo, le sequenze nuove e il server dedicato sono verdi. Il pesante non entra nel "fatta quando" della milestone 4 (GEN §8): è un'aggiunta, "in più rispetto a quelle del design" (27/11).

## 2. La corporatura nel codice

### 2.1 Le strade (R§3.2-§3.3)

La corporatura la devono sapere, con lo stesso risultato: chi calcola l'ingombro sui due lati (molte volte per tick, quindi a buon mercato), chi disegna su ogni client, il registro sul server, l'oggetto che porta un telaio raccolto. Il telaio nudo non ha pezzi, quindi il livello di un pezzo non basta.

| Strada | Che cosa | Guadagna | Costa |
|---|---|---|---|
| A. Un campo nello stato e nel riassunto visivo | `FrameState` la porta, `SuitSummary.of` la copia in `visual`, segnaposto ed entità la ricevono con il riassunto | un dato solo, che arriva da sé dove arriva il riassunto | l'ingombro legge i dati dello stack del petto a ogni domanda di dimensioni, con una cache per stack nel codice comune; ogni scrittura del riassunto la deve portare (vestizione, guardia degli slot, comando di debug, entità), e una che la scorda cambia la grandezza; il formato del riassunto cambia |
| B. Un secondo segnaposto del torso | `exoframe_heavy_torso` nello slot del petto | "indossa" e "quale" sono un confronto d'oggetto come oggi (`frame/SuitSize.java:60-65`), uguali sui due lati e già sincronizzati dal gioco base; si sceglie in un posto solo (`frame/Placeholders.java:34-38`, `:66-73`) | un oggetto in più, con modello, nome e posto nella guardia degli slot; non dice nulla del telaio piazzato |
| C. Un secondo tipo di entità | `heavy_exoframe`, stessa classe `ExoframeEntity` | riquadro fisso per tipo, giusto dal pacchetto di spawn, nessun ricalcolo; `getEntitiesOfClass(ExoframeEntity.class, …)` li trova tutti | un tipo da registrare con il suo renderer; chi crea l'entità sceglie il tipo dal record (`frame/FramePlacement.java:109`); il primo tick controlla che il tipo sia quello del record |
| C'. Un tipo solo, dimensioni dal dato sincronizzato | `getDimensions` dell'entità dal riassunto, `refreshDimensions` quando arriva | un tipo solo | un dato e un ricalcolo da provare sulle due versioni, per un valore che in un telaio non cambia mai |
| D. La corporatura nell'oggetto pezzo | — | — | non dice nulla del telaio nudo: scartata |

### 2.2 La scelta

Scelta del progettista: **la verità nello stato, B per chi la indossa, C per il telaio piazzato.**

- **Lo stato.** `FrameState` ha una corporatura, fissata quando il record nasce e mai cambiata. `FrameStateCodec` la scrive sotto la chiave nuova `build` (in `compat/NbtKeys`), con il valore `heavy`, solo per il pesante: un record senza la chiave è il telaio di oggi. La leggono la vestizione (quale segnaposto del torso), la creazione dell'entità (quale tipo), la raccolta (quale oggetto) e la vista della stazione.
- **Chi la indossa: B.** Il segnaposto del torso del pesante è `exoframe_heavy_torso`; gli altri tre segnaposto restano comuni. `SuitSize` passa da "indossa la tuta" a "quale corporatura indossa" (nessuna, `STANDARD`, `HEAVY`), con lo stesso confronto d'oggetto sui due lati e nulla da inviare.
- **Il telaio piazzato: C.** Tipo `redstone_exoframes:heavy_exoframe`, stessa classe e stesso renderer, riquadro 0,8 x 4,95. La corporatura di un'entità è il suo tipo. Al primo tick sul server un'entità il cui tipo non è quello del record si elimina, e il riallineamento la ricrea del tipo giusto (`entity/ExoframeEntity.java:98-122`, `frame/FrameRealign.java`).
- **Il riassunto visivo non cambia**, né nel formato né in chi lo scrive.
- **Perché.** Con B e C la corporatura viaggia nell'identità di un oggetto e di un tipo, che il gioco base manda già a ogni client e che nessuno scrive per sbaglio; l'ingombro costa quanto oggi; file e pacchetti del telaio di oggi restano identici. A metterebbe nel riassunto un dato che ogni sua scrittura dovrebbe ricordare, e C' un ricalcolo da provare per un valore fisso.

### 2.3 Dove vive

| Dove | Telaio di oggi | Pesante |
|---|---|---|
| `core/frame/FrameBuild` (Java puro, con JUnit) | `STANDARD`, id `standard` | `HEAVY`, id `heavy`, con i numeri di §2.5 |
| `FrameState`, `FrameStateCodec` | nessuna chiave | `build: "heavy"`; un id sconosciuto fa del record una voce che non si legge, conservata grezza (§2.7) |
| riassunto visivo `visual` | com'è | com'è |
| segnaposto del torso | `exoframe_torso` | `exoframe_heavy_torso`, "Heavy Exoframe Torso Mount", fuori dalla scheda creativa, con il modello dell'oggetto che usa l'icona di `exoframe_torso` |
| entità | `exoframe`, 0,8 x 2,97 | `heavy_exoframe`, 0,8 x 4,95, "Heavy Exoframe" |
| oggetto che piazza | `exoframe` | `heavy_exoframe`, "Heavy Exoframe", pile da 1, nella scheda dopo l'altro, con un'icona segnaposto di `tools/gen_placeholders.py` |
| viste | `SuitView` e `StationView` con la corporatura; `SuitView` ha `STANDARD` per predefinito, così chi la costruisce oggi non cambia | |
| modello GeckoLib | `geo/exoframe.geo.json`, `textures/entity/exoframe.png`, `exoframe_glowmask.png` | `geo/exoframe_heavy.geo.json` (`geometry.exoframe_heavy`), `textures/entity/exoframe_heavy.png`, `exoframe_heavy_glowmask.png`; le animazioni sono lo stesso file vuoto |
| renderer | un `SuitRendererImpl` per corporatura in `compat/impl/client`, ciascuno con il suo `SuitModel` (percorsi per corporatura) e il suo strato delle luci, l'ultimo (M4 §16, decisione 1); `ClientCompat.suitRenderer()` resta l'unico ingresso e sceglie dalla vista; l'oggetto modello `suit_model` resta uno | |
| dati | quelli di oggi | la ricetta (§3.8) e le chiavi nuove, solo in `en_us.json` (M4 §19.7) |

I numeri stanno in un posto per corporatura: `FrameBuild` per quelli che servono al server o ai due lati, una tabella del client per quelli del solo disegno (palmo, impugnatura, braccio in prima persona, anteprima, testa). I nomi interni li sceglie il costruttore.

### 2.4 Come si accordano client e server

- **Chi indossa.** Il server mette il segnaposto del torso della corporatura del record (`Placeholders`, l'unico posto che li crea); il gioco base lo manda al giocatore e a chi lo vede. Ingombro, occhi, culling e disegno leggono la corporatura da lì, sui due lati, con la stessa regola. Il ricalcolo delle dimensioni del tick confronta la corporatura vista l'ultima volta, non solo "indossa la tuta" (`frame/SuitSize.java:94-103`); il server lo chiama ancora subito dopo aver messo o tolto i segnaposto.
- **Il telaio piazzato.** Il tipo arriva con il pacchetto di spawn, il riassunto come oggi.
- **La stazione.** `StationView` porta la corporatura del record.
- **Il proprietario.** Il pacchetto dello stato porta la chiave `build` con il resto; sul client nessuna regola la usa.
- **Niente config.** I numeri della corporatura sono costanti, come quelli di oggi (`frame/SuitSize.java:21`): server e client devono avere gli stessi.

### 2.5 I numeri

| | `STANDARD` (oggi) | `HEAVY` |
|---|---|---|
| Scala del disegno S | 1,65 | 3 |
| Sollevamento del pilota | 15,6 px, 24 (S − 1) | 36 px, 12 · S |
| Fattore verticale dell'ingombro | 1,65 | 2,75 |
| Larghezza | 0,8 | 0,8 (intanto, domanda 4) |
| In piedi: altezza e occhi | 2,97 e 2,67 | 4,95 e 4,455 |
| Accovacciato: altezza e occhi | 2,475 e 2,10 | 4,125 e 3,49 |
| A carponi e a nuoto | 0,99 e 0,66 | 1,65 e 1,10 |
| Culling, per lato | 0,5 | 0,8 |
| Telaio piazzato | 0,8 x 2,97 | 0,8 x 4,95 |
| Clic: gambe sotto, testa da | 1,1 e 2,2 | 2,1 e 4,2 |
| Anteprima della stazione | 32 px per blocco | 22 px per blocco |
| Palmo dal perno: fuori, lungo il braccio | 4,75 e 12,625 px | 2,125 e 8,875 px |
| Impugnatura: fuori, lungo il braccio | 3,75 e 4 px | 1,125 e 0 px |
| Oggetto in mano | x 1,65 | x 3 |
| Braccio in prima persona: K e spostamento | 1,3 e 4,5 | dallo spike 4; nel codice 1,3 e 4,5 finché non c'è |
| Taglio della mano in `PilotPoseTest` | y ≤ 11,25 | y ≤ 14,25 |
| Testa della tuta verso il basso | libera | al più 20 gradi |
| Parti del pilota nascoste | gambe sempre; testa con l'elmo, busto con il torso, ogni braccio con il suo pezzo | gambe sempre; testa, busto e braccia solo con il torso |
| Portata: blocchi ed entità | quella del gioco, 4,5 e 3 | 5,75 e 3,85 (intanto, domanda 5) |
| Gradino | 1,0 | 1,0 |
| Atlante | 512 | 1024 |
| Cubi ruotati | nessuno | sì, ognuno su un asse con il suo perno; nessun osso ruotato |

Le misure del pesante vengono dalla ricognizione (R§2.1, R§5.3-§5.7): occhi, riquadro e accovacciato sono [stima]; palmo, anca, elmo e fessura della visiera [misurato]; l'impugnatura [pacchetto].

### 2.6 Il telaio di oggi resta com'è

- **Comportamento.** Ogni numero di `STANDARD` è la costante di oggi. La regola delle parti nascoste di `STANDARD` è quella di oggi (`client/PilotPose.java:71-86`); la testa non ha limiti; la portata non cambia.
- **File.** `build` si scrive solo per il pesante, quindi registro, pacchetti, riassunto e segnaposto del telaio di oggi restano byte per byte quelli di oggi; il tipo di entità, gli oggetti, le ricette, la geometria, l'atlante e la maschera di oggi non cambiano, e `tools/check_art.sh` li confronta come oggi.
- **Prove di oggi.** I JUnit e i test in mondo di oggi tengono le loro attese; i nuovi sono per il pesante o parametrizzati per corporatura. Una sola attesa cambia: la grandezza esatta della vista più grande della stazione, oggi 636 byte (`test:station/StationViewCodecTest.java:129`), cresce del byte della corporatura; il tetto di 650 della 4b-1 (M4 §19.3) resta.
- **Scatti.** Ogni pezzo che tocca codice che disegna rifà alla fine le sequenze di oggi sulle quattro varianti (`m3a`, `m3b`, `m3c`, `m3c_rules`, `m3c2`, `m3d`, `m4a`, `m4b`, `m4c`, `m4d`): passano con le soglie di oggi, e i loro scatti di riferimento non si rifanno.

### 2.7 Che cosa fa un jar più vecchio

| Dato | Pesante | Un jar senza il pesante |
|---|---|---|
| registro dei telai | la chiave `build` nello stato del record; `schema` 2, invariato | lo legge come un telaio di oggi e al primo salvataggio lo riscrive senza la chiave: il pesante diventa un telaio di oggi, con i suoi pezzi, la cella e l'armatura stivata |
| entità | tipo `heavy_exoframe` | il gioco toglie l'entità di un tipo che non conosce; il riallineamento la ricrea dal record, del tipo di oggi |
| oggetti | `heavy_exoframe`, `exoframe_heavy_torso` | spariscono, come ogni oggetto di una mod tolta (M4 §5.14 per stazione e kit) |

Scelta del progettista: **lo `schema` resta 2.** Perché: alzarlo metterebbe in sola lettura tutti i telai di un mondo aperto con un jar più vecchio, ciò che M4 ha evitato (M4 §5.14, D4); un jar più vecchio non conosce comunque gli oggetti e il tipo del pesante; dal record non esce nulla che il giocatore vi abbia messo. Costo se sbagliato: in un mondo aperto con un jar più vecchio i pesanti diventano telai di oggi. La regola per le versioni dopo si estende (`compat/impl/FrameRegistryFormat.java:53-57`): chi aggiunge una corporatura alza lo `schema`; e in questa versione un id di corporatura sconosciuto fa del record una voce che non si legge, conservata grezza come le altre.

## 3. Le decisioni (R§5)

### 3.1 Scala e sollevamento (R§5.1)

**S 3 e sollevamento di 36 px** (12 · S): il pilota con i piedi al bacino della tuta, nell'abitacolo. Scelta del progettista: è la scala per cui il modello è disegnato, e il proprietario lo vuole com'è; con la formula di oggi, 24 (S − 1) = 48 px, il pilota toccherebbe 122 cubi da fermo, con le costanti di oggi circa 470 (R§2.2). Per il pesante la scala del disegno (3) e il fattore dell'ingombro (2,75, §3.3) sono due numeri; per il telaio di oggi restano uno solo (`client/SuitScale.java:18`).

### 3.2 Il pilota nel torso e la testa della tuta (R§5.2)

- **Le parti nascoste del pesante**: le gambe sempre; testa, busto e tutte e due le braccia solo con il torso montato. Senza torso il pilota si vede dalla finestra (x ±2,25, y 16,5-22,5 nel modello [pacchetto]), anche con elmo e braccia montati. Scelta del progettista: nel pesante elmo e braccia non coprono il pilota, e la regola di oggi mostrerebbe dalla finestra un pilota senza testa.
- **Nessuna posa ferma.** Con il telaio nudo o senza torso, camminando, le braccia del pilota attraversano il telaio del busto, e la sua testa lo tocca girandosi (R§1.7). Intanto accettato; domanda 6. Una posa ferma vorrebbe un aggancio nuovo dopo `setupAnim`, e la tuta copia la posa delle sue ossa dal modello del giocatore (R§5.2).
- **La testa della tuta** ruota verso il basso al più di 20 gradi nel pesante; verso l'alto e di lato com'è. Si fa ridefinendo `applyBaseTransformations(HumanoidModel<?>)` nel renderer del pesante: è protetto e ha la stessa firma in GeckoLib 4.8.4 e 4.9.3 [javap], quindi nessun mixin. Scelta del progettista: oltre circa 20 gradi il collo del telaio scende sotto il soffitto dell'abitacolo [pacchetto]. Cambia solo il disegno della testa, non la visuale. Il telaio di oggi non ha limiti.
- Accovacciato, il pilota resta qualche pixel più in alto del dovuto, come nel telaio di oggi (M3 §10); nel pesante si vede solo senza torso.

### 3.3 Ingombro e riquadro (R§5.3)

- **Fattore verticale 2,75** (4,95 / 1,8), uno solo per il riquadro e per gli occhi sulle due versioni: su 1.21.1 `scale` porta anche gli occhi, su 1.20.1 passano dall'aggancio a parte (`frame/SuitSize.java:72-74`, `:80-85`). In piedi 4,95, sotto un soffitto a 5; occhi a 4,455, nella fessura della visiera (4,44-4,57) [stima]. Scelta del progettista: il riquadro segue il modello, alto 4,92 armato, come per il telaio di oggi (2,97 contro 3,09); 1,8 · 3 = 5,4 starebbe mezzo blocco sopra la testa e metterebbe gli occhi a 4,86, in cima all'elmo.
- **Larghezza 0,8**, come il telaio di oggi. Intanto; domanda 4. Passa da un vano largo uno, da una scala a pioli, da una porta e da una botola aperte (M3 §4.8), ma le braccia del pesante, a 1,67 dal centro, attraversano i muri; con 1,8 resterebbero dentro, e non passerebbe nessun vano largo uno.
- **Culling 0,8 per lato** per chi indossa il pesante e per il pesante piazzato; ne servono 0,77 [misurato, R§5.3]. Il telaio di oggi resta a 0,5 (`frame/SuitSize.java:37`, `entity/ExoframeEntity.java:47`).
- **Telaio piazzato 0,8 x 4,95**: il riquadro della tuta in piedi, così dove lo si piazza ci si entra (M3 §4.8). Su una stazione servono cinque blocchi liberi sopra il piano.
- **Ingresso, uscita, passo fuori, due telai nello stesso punto**: le regole di oggi con il riquadro della corporatura (`frame/FrameEntry.java:139`, `:198`, `:353`; `frame/FramePlacement.java:45`, `:87`). Il passo fuori resta a 1,0 dal centro, perché la larghezza è la stessa.
- **Gradino 1,0**, come oggi (`compat/impl/FrameAttributesImpl.java:51`, `:190`). Scelta del progettista: un gradino più alto farebbe salire al pesante ciò che il telaio di oggi salta, senza che nessuno l'abbia chiesto.
- Conseguenze, che la checklist fa vedere: il pesante non passa dove lo spazio è più basso di 5 (4,125 accovacciato), cioè porte, gallerie di miniera, l'interno di un portale del Nether della misura minima, alto 3; a carponi ci finisce solo come ripiego automatico del gioco (M3 §4.8). In acqua respira e cammina sul fondo fino a circa 4,4 di profondità.

### 3.4 Occhi, portata, telecamera (R§5.4)

- **Occhi a 4,455**, dal fattore di §3.3. Scelta del progettista: si guarda dalla visiera. Il danno per posizione si sposta da sé e resta giusto: la testa prende i colpi da sorgenti sopra 4,2 (`compat/impl/DamageClassifierImpl.java:30-31`), all'altezza dell'elmo, che comincia a 4,13.
- **Portata 5,75 sui blocchi e 3,85 sulle entità** per chi indossa il pesante: gli stessi raggi del telaio di oggi, 3,62 sul pavimento e 2,91 in orizzontale da uno zombie [stima, R§5.4]. Intanto; domanda 5. Con la portata del gioco il pesante raggiunge il pavimento solo entro 0,63 blocchi.
  - **1.21.1, i due loader**: modificatori `ADD_VALUE`, +1,25 e +0,85, su `Attributes.BLOCK_INTERACTION_RANGE` ed `ENTITY_INTERACTION_RANGE` [javap], messi e tolti con gli altri modificatori del telaio in `FrameAttributesImpl`. Il server li usa nei suoi controlli.
  - **Forge 1.20.1**: gli stessi su `ForgeMod.BLOCK_REACH` ed `ENTITY_REACH` [javap]. Forge li legge sia nella mira del client sia nei controlli del server (`canReach`, nelle sue patch di `GameRenderer`, `ServerPlayerGameMode` e `ServerGamePacketListenerImpl`, lette come testo nel jar di sviluppo di Forge 47.4.29).
  - **Fabric 1.20.1**: nessun attributo. La mira del client è fissa (`MultiPlayerGameMode.getPickRange`, e 3 blocchi per le entità dentro `GameRenderer.pick`), e il server ammette un blocco solo se il suo centro sta entro 6 dagli occhi (`ServerPlayerGameMode.handleBlockBreakAction` confronta `getEyePosition().distanceToSqr(Vec3.atCenterOf(pos))` con `MAX_INTERACTION_DISTANCE`, 36 [javap]). Quindi un mixin client in una configurazione dei mixin solo di Fabric: la elenca `fabric.mod.json`, mentre Forge legge solo la configurazione di `build.gradle.kts:113` e NeoForge quella di `neoforge.mods.toml`; su 1.21.1 la stessa configurazione esiste vuota. Per chi indossa il pesante porta la mira a 5,75 e 3,85 e scarta come mancato un blocco il cui centro sta oltre 6 dagli occhi, così il client non mira mai ciò che il server rifiuterebbe. Lì il cerchio sul pavimento è un po' più piccolo: si arriva ai blocchi con il centro entro circa 3,4 blocchi in orizzontale, contro circa 4,1 sulle altre varianti e con il telaio di oggi [stima]. È il solo mixin nuovo: entra in `docs/compat.md` e negli elenchi esatti di `tools/check_jars.sh` (e). I punti d'aggancio esatti li fissa lo spike 2 con javap sui due jar di Fabric.
  - In creativa: i valori del gioco più gli stessi aumenti.
  - Scelta del progettista: i numeri sono costanti di `FrameBuild` e non stanno nella config, perché su Fabric 1.20.1 il client li deve conoscere da sé.
- **Telecamera in terza persona**: la distanza del gioco, 4 blocchi dagli occhi (4 · scala su 1.21.1). Intanto; domanda 9. Allungarla vuole un evento su NeoForge e un mixin su Fabric e su Forge 1.20.1 (`ricognizioni/2026-11-13-m3b-grandezza-reale.md`, §7): spike 6, solo se il proprietario la chiede.

### 3.5 Braccio in prima persona e oggetto in mano (R§5.5)

- **Il palmo** del pesante sta a 2,125 px in fuori e 8,875 lungo il braccio dal perno [misurato, R§2.3]. Il test della mano taglia a y ≤ 14,25 invece di 11,25 (`test:client/PilotPoseTest.java:140`, `:161`).
- **Grandezza e posto del braccio**: il metodo di M3 §13, con i suoi criteri (a), (b) e (c); (b) comprende il rettangolo dell'HUD della mano (M4 §5.12, come dice `client/FirstPersonArm.java:41-74`). Candidati K: 3,0 (la scala del pesante), 1,9 e 1,3 (il K di oggi). 1,9 dà un braccio grande a schermo come quello di oggi: il palmo del pesante sta a 9,13 px dal perno, quello di oggi a 13,49, e 1,3 · 13,49 / 9,13 ≈ 1,9 [stima]. Se nessuno passa con il palmo sul centro della mano di base, il secondo giro dello spostamento, a mezzo pixel, al più 8. Scelta del progettista sul metodo; il valore lo sceglie chi coordina guardando gli scatti dello spike 4, e si scrive qui. Nel codice valgono 1,3 e 4,5 finché lo spike non c'è. Se nessun K passa nemmeno con lo spostamento: 1,0 senza spostamento, e decide chi coordina (M3 §13).
- **L'oggetto in mano**: impugnatura 1,125 px in fuori e 0 lungo il braccio [pacchetto, sul palmo misurato], ingrandito di S = 3: un oggetto in mano è tre volte il suo, come oggi è 1,65 volte. Scelta del progettista: è la regola di M3 §4.7, l'oggetto cresce con la mano della tuta; una regola diversa per una corporatura separerebbe le due tute. Il proprietario lo guarda nella checklist.
- `PilotPose.handShiftPx` usa S e il sollevamento della corporatura della vista (`client/PilotPose.java:95-98`).

### 3.6 Sagoma dell'HUD (R§5.6)

**La stessa per le due corporature.** Scelta del progettista: è una figura stilizzata dei sei pezzi, non il disegno di una delle due tute (`client/HudLayout.java:94-107`), ed è approvata dal 27/11; una sagoma del pesante sarebbe grafica nuova, con le sue anteprime.

### 3.7 Anteprima della stazione e clic sul telaio piazzato (R§5.7)

- **Anteprima**: 22 pixel dell'interfaccia per blocco per il pesante, 32 per il telaio di oggi (`client/SuitPreview.java:25`), nello stesso ritaglio di 92x116 con 6 pixel sotto i piedi (`client/StationLayout.java:84`). Il pesante armato vi sta alto 108 pixel, largo 74 di fronte e al più 83 girandolo [stima]. Scelta del progettista: 22 è il valore più alto con cui ci sta (R§5.7); il telaio di oggi resta a 32, perché le soglie di `tools/client/m4a_shots.sh` sono misurate lì (`MAGENTA_MIN`, riga 235). Lo prova lo spike 5.
- **Clic**: per il pesante le gambe fino a 2,1 dai piedi (l'anca è a 2,11) e la testa da 4,2 (l'elmo comincia a 4,13); il lato del braccio resta oltre 0,25 dal centro, perché il riquadro è largo 0,8 come oggi (`core/frame/ClickZones.java:15-19`). Scelta del progettista: misure del modello (R§5.7).

### 3.8 Come si ottiene: ricetta, livello, energia, armatura, materiale di riparazione (R§5.8)

- **I pezzi sono quelli di oggi** (la strada A di R§5.8): ogni pezzo va su tutti e due i telai, e la forma la dà la geometria del telaio. Nessun oggetto pezzo e nessun livello nuovi; la riparazione alla stazione e il kit restano per livello del pezzo, quindi il Rottame si ripara con il ferro anche sul pesante. Intanto; domanda 7.
- **L'oggetto** `heavy_exoframe` si fabbrica al banco da lavoro con `BCB` / `BRB` / `B_B`: `B` blocco di ferro (simbolo nuovo in `tools/gen_data.py`), `C` lingotto di rame, `R` blocco di redstone; sei blocchi di ferro, un lingotto di rame, un blocco di redstone. È la forma del telaio di oggi (`ICI` / `IRI` / `I_I`) con i blocchi al posto dei lingotti. Categoria `equipment`, sbloccata come le altre. Intanto; domanda 7.
- **Energia, consumi, protezione, penalità di velocità, caduta**: quelli del telaio di oggi, con la stessa cella. Intanto; domanda 8.
- Un pesante raccolto torna come Heavy Exoframe, con proprietario, `unlocked` e `reinforced` come oggi (M4 §5.11).

### 3.9 Atlante e cubi ruotati (R§5.9)

- **Atlante 1024**, come nel pacchetto. Scelta del progettista: a 1024 un texel del pesante a scala 3 vale 0,044 blocchi, quasi quanto uno del telaio di oggi, 0,048 [stima]; a 512 sarebbe grosso il doppio, e i fori degli spallacci e le lamelle degli stinchi si fonderebbero (R§1.3). L'aspetto che il proprietario ha visto è a 1024. Le regole della dimensione dell'atlante in `ExoframeGeometryTest` e `GlowMaskTest` diventano per corporatura.
- **I cubi ruotati restano** (116, di cui 20 nel telaio), ognuno su un asse con il suo perno; nessun osso ruotato. Scelta del progettista: sono la forma del pacchetto, e GeckoLib legge `rotation` e `pivot` dei cubi nelle due versioni [javap, R§1.2]. Dietro lo spike 1; se fallisce, i cubi dritti (§5.1). Il test della geometria li ammette solo nel pesante.

### 3.10 Luci, cella, occhi (R§5.10)

- **La cella della schiena accesa**: la faccia dietro del cubo della cella (osso `frameBody`), dipinta di rosso con la formula del pacchetto e accesa nella maschera: 84 texel a 1024, 0,62 x 0,26 blocchi, dietro sei lamelle (§4.4). È la decisione del proprietario del 27/11; la grandezza è intanto quella del pacchetto, domanda 1.
- **Occhi bianco-azzurri accesi**, come nel pacchetto. Intanto; domanda 2.
- **Spie e sensore rossi** del telaio, come nel pacchetto.
- **Le luci sono sempre accese**, come nel telaio di oggi (M4 §16, decisione 3); la domanda 13 di M4 §9 vale per le due corporature. Uno strato delle luci per renderer, l'ultimo di ciascuno.
- **Nessun nucleo sul petto**, se il proprietario non lo chiede.
- **I colori nel gioco**: le zone `p1` e `p2` dei pezzi prendono i colori del pezzo, quindi, senza vernice, quelli del Rottame (`client/TierPalette.java`); le tinte acciaio del pacchetto stanno solo nelle anteprime. Intanto; domanda 3.

### 3.11 Attribuzione (R§5.11)

Nessuna nota nei file della mod e nessun nome del servizio esterno. Prima della pubblicazione (M5) si verifica se il suo piano chiede di citare la fonte, e dove. Intanto; domanda 10.

### 3.12 Domande per il proprietario

Ognuna con il valore che il lavoro segue finché non risponde. Le prime tre sono quelle delle anteprime dell'11/12 (`anteprime/2026-12-11-pesante/README.md`): con il sì aprono la 4p-3 (§6).

1. **La cella della schiena**: basta così o la vuoi più grande? Intanto quella del pacchetto: 0,62 x 0,26 blocchi, dietro sei lamelle, circa un terzo dell'area della cella del telaio di oggi. Se la vuoi più grande, crescono il suo cubo e il vano delle lamelle, con anteprime nuove prima che la grafica entri.
2. **Gli occhi**: restano bianco-azzurri? Sono le sole luci di quel colore nella mod. Intanto sì. Le alternative: rossi come le spie, oppure spenti.
3. **L'aspetto**: resta quello del pacchetto? Intanto forma e atlante del pacchetto, e nel gioco i colori del pezzo: senza vernice quelli del Rottame. L'alternativa: le tinte acciaio del pacchetto come colori predefiniti del pesante, una tabella del client, senza grafica nuova.
4. **L'ingombro**. Intanto 0,8 x 4,95: il pesante passa da un vano largo uno e da una scala a pioli, ma non dove è più basso di 5 (porte, gallerie di miniera, un portale del Nether della misura minima), e le sue braccia attraversano i muri. L'alternativa: largo 1,8, con le braccia dentro e nessun vano largo uno.
5. **La portata**. Intanto 5,75 sui blocchi e 3,85 sulle entità, cioè gli stessi raggi del telaio di oggi; su Fabric 1.20.1 il cerchio sul pavimento è un po' più piccolo (blocchi entro circa 3,4 invece di 4,1) per la regola del server. L'alternativa: quella del gioco, 4,5 e 3, con il pavimento attorno quasi tutto fuori portata.
6. **Il pilota dalla finestra**. Intanto si vede dalla finestra quando manca il torso, e camminando le sue braccia attraversano il telaio. Le alternative: sempre nascosto nel pesante, oppure fermo ai comandi (un aggancio nuovo).
7. **Come si ottiene**. Intanto l'oggetto "Heavy Exoframe" al banco da lavoro, `BCB` / `BRB` / `B_B` (sei blocchi di ferro, un lingotto di rame, un blocco di redstone), e i pezzi sono quelli di oggi, buoni per tutti e due i telai. Le alternative: un potenziamento del telaio di oggi; pezzi suoi, cioè un livello nuovo.
8. **Quanto vale**. Intanto come il telaio di oggi: stessa cella, stessi consumi, la protezione dei pezzi, la stessa penalità di velocità. L'alternativa: più protezione, più consumi, più lento, con i numeri che vuoi.
9. **La telecamera in terza persona**. Intanto la distanza del gioco, 4 blocchi dagli occhi: la tuta riempie lo schermo. L'alternativa: più lontana per il pesante, con un aggancio per loader.
10. **La fonte del servizio esterno**. Intanto nulla nei file della mod; prima della pubblicazione si verifica se il suo piano chiede di citarla, e dove.

## 4. L'arte

### 4.1 La strada (R§4.3)

- **(a)** Tenere il generatore del pacchetto (`pacchetto:strumenti/genera.py`) come generatore a parte negli strumenti della mod, ripulito, con i suoi controlli, e committare i file che produce.
- **(b)** Portarlo in `tools/art/` come secondo design: rotazioni in `exo.Box` e nell'esportazione, controllo del pilota per corporatura, un'uscita per corporatura, i materiali. È il lavoro più grande, e con la pittura di `tools/art/paint.py` l'aspetto diventerebbe quello del Rottame, non quello che il proprietario ha visto.
- **(c)** Committare i file del pacchetto come asset fissi, con il generatore fuori dal repository. Va contro la regola "la grafica è generata da script, che la CI rigenera identica" (M3 §3), e per la cella accesa servirebbe comunque un generatore.

Scelta del progettista: **(a)**, perché tiene l'aspetto del pacchetto e mette il pesante sotto le regole dell'altra grafica (rigenerato dalla CI, PNG senza metadati, controlli con prove negative). Il costo è la pulizia, che è il primo compito della 4p-3, prima di eseguire qualunque cosa:

1. Il generatore si legge tutto prima di eseguirlo: è dato non fidato, e scrive nella cartella sopra `strumenti/`. Nel repository scrive solo dove gli si dice, come `tools/art/build.py --out`.
2. Via ogni nome di terzi (11 righe nel generatore, 4 nel controllo delle giunzioni [misurato, R§1.5]), la costante della cartella esclusa (`ORIG`, mai usata) e ogni commento che dice a che cosa somiglia una parte; identificatori e messaggi in inglese, come il resto del codice.
3. Gli smussi (le funzioni che tagliano gli spigoli dei cubi): se una parte è copiata dal codice di un'altra mod si riscrive da zero, prendendone solo l'idea. Il pacchetto dice di averla rifatta dalle note [pacchetto]; chi esegue lo controlla e lo scrive nel suo rapporto.
4. Le PNG con lo scrittore della mod (zlib di Python, solo IHDR, IDAT, IEND), non con Pillow, che la CI non installa (`.github/workflows/build.yml:34`).
5. **Il caso.** La pittura del pacchetto prende tutti i numeri casuali da un solo generatore di numpy (`pacchetto:strumenti/genera.py:1779`), contro la regola di `tools/art` (`tools/art/README.md:51-58`). Il generatore ripulito si esegue prima con la cella spenta e si confronta con l'atlante del pacchetto texel per texel. Se è identico, con il numpy fissato da `tools/art/requirements.txt`, il flusso resta: un'eccezione scritta nel README, con la ragione (l'aspetto resta quello del pacchetto, ed è provato). Se no, il rumore viene dal generatore della mod con un seme per faccia (la regola di `tools/art`), e il confronto con l'atlante del pacchetto diventa per zona (media e dispersione dei colori entro una tolleranza che fissa il piano) più le anteprime affiancate (§4.2).
6. La parte casuale della cella viene da un generatore suo, con il seme dal nome della faccia: così le altre facce restano quelle del punto 5.
7. **I controlli**: le ossa contro `geo/exoframe.geo.json` della mod (nomi, genitori, perni, ordine), non contro la cartella esclusa. Del controllo delle giunzioni del pacchetto si riscrive ciò che serve: il pilota libero da fermo a S 3 con il sollevamento di 36 e i margini della mod (0,5 dalla testa, 0,25 da busto e braccia), chiuso da ogni lato con il torso montato; nessuna faccia sovrapposta, anche fra cubi ruotati; la griglia dei quarti per i cubi dritti; il telaio tutto collegato. Ognuno con la sua prova negativa, come `tools/art/selftest.py`.
8. Le opzioni fisse: atlante 1024, rotazioni, occhi accesi, cella accesa. Restano opzioni solo per le anteprime delle alternative delle domande 1 e 2.

### 4.2 Che cosa entra nel repository

- Il generatore e i suoi controlli in una cartella sua sotto `tools/art/` (il nome lo sceglie il piano), con una sezione in `tools/art/README.md`.
- Le sue uscite in `src/main/resources/assets/redstone_exoframes/`: `geo/exoframe_heavy.geo.json`, `textures/entity/exoframe_heavy.png` (1024x1024) e `textures/entity/exoframe_heavy_glowmask.png`.
- Un passo di `tools/check_art.sh`: rigenera in una cartella temporanea e confronta, i JSON byte per byte, le PNG per blocchi, IHDR e pixel (`tools/art/compare_png.py`).
- Prima che le uscite sostituiscano il segnaposto: anteprime fatte con il visore della mod (`tools/art/preview/shot.js`) dalle uscite del generatore, con le stesse viste dell'11/12, accanto a quelle dell'11/12, per chi coordina; se l'aspetto differisce oltre il rumore, vanno al proprietario. Nel repository solo se servono al proprietario (domande 1-3), in `docs/superpowers/specs/anteprime/<data>-pesante-<n>/`.
- Una sezione del pesante in `docs/arte/README.md` (misure, colori, luci).

### 4.3 Che cosa non entra mai

- `pacchetto:strumenti/originali/` (9 file) e ogni cosa che ne derivi.
- Le 8 anteprime del pacchetto con materiale di terzi e i cinque script di confronto di `pacchetto:strumenti/anteprima/` (leggono le tavole escluse); la copia della libreria 3D del visore del pacchetto (il visore della mod la prende da npm, `tools/art/README.md:323`).
- I testi del pacchetto: `LEGGIMI.txt`, `docs/` e i piani, che hanno nomi di terzi; le note per la mod hanno anche l'identificativo del proprietario.
- I file del pacchetto così come sono (`.geo.json`, atlanti, maschera, anteprime tinte): nel repository c'è solo ciò che scrive il generatore.
- Ogni nome di terzi o del servizio esterno, in file, percorsi, identificatori, commenti e messaggi di commit; i nomi dei file del pacchetto che contengono il nome del servizio.

### 4.4 La cella accesa

Nel generatore, la cella è un cubo dell'osso `frameBody` (x ±1,75, y 17,5-19, z 2,75-3,0 nelle coordinate del pacchetto), in un alloggio scuro dietro tre lamelle per lato (R§4.2). Con la cella accesa la sua faccia dietro (UV (357, 25), 14x6 texel a 1024) si dipinge (150 + 100t, 18 + 62t, 12 + 26t), con t fatto di una parte casuale e di una sfumatura più chiara al centro, e gli stessi texel si accendono nella maschera con gli stessi colori: 44 + 84 = 128 texel accesi, e le regole di `GlowMaskTest` valgono ancora. Si vede da dietro, attraverso le aperture del nucleo e della corazza del torso: con il telaio nudo e con il torso montato. Se il proprietario la vuole più grande (domanda 1), cambiano nel generatore il cubo della cella e le lamelle, con anteprime nuove.

### 4.5 Il segnaposto, fino al sì

Finché il proprietario non dice sì, il pesante si disegna con un **segnaposto**: scatole a tinte piatte, non la sua grafica. Lo scrive uno script del repository (in `tools/gen_placeholders.py` o accanto al generatore: lo sceglie il piano), lo controlla `tools/check_art.sh`, e va negli stessi tre file che la 4p-3 sostituisce. Porta solo ciò che il codice deve trovare:

- le 86 ossa con i perni della mod (R§1.2), nessuna rotazione;
- per ogni osso scatole dentro l'ingombro che quell'osso ha nel pacchetto, così grandezza, ritaglio dell'anteprima e culling sono quelli veri;
- i cubi del palmo con il centro dove sta quello del pacchetto (2,125 e 8,875 dal perno);
- `frameBody` aperto davanti, con l'abitacolo (x ±2,75, y 15,75-23, z ±1,5) e la finestra (x ±2,25, y 16,5-22,5) del pacchetto, chiuso dal pezzo del torso;
- la faccia della cella al suo posto, accesa nella maschera, perché lo strato delle luci del pesante abbia qualcosa da accendere;
- zone `p1` e `p2` grigio chiaro, `n` grigio scuro; atlante 1024.

Così la 4p-1 e la 4p-2 usano già i numeri finali (scala, sollevamento, palmo, impugnatura, anteprima, clic), e la 4p-3 cambia solo i tre file e gli scatti di riferimento. Un segnaposto non aspetta il sì, come i segnaposto di M3 e M4.

## 5. Gli spike nel client vero

Regole comuni: prima del piano della 4p-1; usa-e-getta, in un clone nel blocco appunti fatto da `main` dopo l'unione della 4b-1, mai committati né pushati (`docs/memoria/come-si-fa.md`); un client alla volta; `EXO_ACCEPT_EULA=true`; scatti e log restano nel blocco appunti. Possono usare i file del pacchetto (geometria, atlante e maschera, con la cella ridipinta come per le anteprime), perché nulla si committa. I risultati (numeri, valori scelti, che cosa è fallito) si scrivono in una sezione nuova di questo documento, con un commit. Ordine: 1, poi 3, 4 e 5 sullo stesso albero; il 2 a sé; il 6 solo se il proprietario chiede la telecamera (domanda 9). Il controllo negativo dice ogni volta che la prova sa vedere il difetto che cerca.

### 5.1 Spike 1: il modello del pesante disegnato da GeckoLib

- **Domanda.** GeckoLib 4.8.4 e 4.9.3 disegnano la geometria del pacchetto (atlante 1024, 116 cubi ruotati su un asse con il loro perno) come la disegna il visore della mod, e lo strato delle luci accende esattamente i texel della maschera, anche sui cubi ruotati?
- **Prova.** Al posto dei tre file di oggi quelli del pacchetto, con la cella accesa; S 3 e sollevamento 36; `debug wear scrap` e `debug wear bare`; scatti di fronte, dietro, di lato e di tre quarti, di giorno e nella scatola di pietra chiusa (come M4 §16). Le stesse viste nel visore della mod con la stessa camera. Si confrontano la sagoma (i pixel che non sono sfondo) e i riquadri dei cubi ruotati (pistoni, spallacci), e di notte i pixel accesi stanno solo dove la maschera è accesa.
- **Controllo negativo.** Una copia della geometria con l'angolo di un cubo ruotato cambiato di segno deve far fallire il confronto; su `main`, `m4d_shots.sh` passa sulle stesse varianti.
- **Varianti.** 1.20.1-forge (GeckoLib 4.8.4) e 1.21.1-neoforge (4.9.3); le altre due solo l'avvio e uno scatto.
- **Passa se** i confronti tengono sulle due varianti, la cella accesa si vede da dietro al buio e i log sono puliti.
- **Se fallisce.** Rotazioni sbagliate su una versione: tutti i cubi dritti (618, con pistoni e smussi a gradini) per tutte le varianti; l'aspetto cambia, quindi anteprime nuove al proprietario prima della 4p-3. Luci sbagliate sui soli cubi ruotati: il generatore tiene i texel accesi fuori dai cubi ruotati. L'atlante 1024 non disegnato: 512, con anteprime nuove.

### 5.2 Spike 2: ingombro, occhi e portata

- **Domanda.** Con il fattore 2,75 (0,8 x 4,95, occhi a 4,455) client e server sono d'accordo sulle quattro varianti, e la portata cresciuta funziona: gli attributi su 1.21.1 e su Forge 1.20.1, la configurazione dei mixin solo di Fabric su 1.20.1-fabric, con la mira portata a 5,75 e 3,85 e lo scarto dei blocchi con il centro oltre 6? Il server accetta ogni blocco che il client mira?
- **Prova.** `SuitSize` con il fattore 2,75 per tutti (nello spike il telaio di oggi prende la grandezza del pesante), più modificatori e mixin mentre si indossa. Soffitti a 5 e a 4,9, una stanza alta 2; blocchi del pavimento con il centro a 3,3, 3,6 e 4,2 blocchi in orizzontale dagli occhi; un supporto per armature con il bordo a 2,8 blocchi in orizzontale (in un mondo pacifico un mob non resta). Si rompono e si posano blocchi, si colpisce il supporto, si cammina sotto i soffitti, e si legge il log del server dedicato della sequenza. Con gli occhi a 4,455 [stima]: la faccia del blocco a 3,3 sta a 5,26 dagli occhi e il centro a 5,95; quello a 3,6 a 5,43 e 6,12; quello a 4,2 a 5,79; il supporto a 3,7, oltre 3.
- **Controllo negativo.** Senza i modificatori e senza il mixin, né il blocco a 3,3 né il supporto si mirano, sulle quattro varianti.
- **Varianti.** Tutte e quattro: Fabric 1.20.1 è la sola con il mixin, Forge 1.20.1 ha il suo attributo.
- **Passa se** si cammina in piedi sotto il soffitto a 5 e solo accovacciati sotto quello a 4,9; `debug wear` nella stanza alta 2 mette il giocatore a carponi, il ripiego del gioco (M3 §4.8); nessun salto indietro; il blocco a 3,3 si rompe e si posa dappertutto; quello a 3,6 non si mira su Fabric 1.20.1 (il centro oltre 6) e si rompe sulle altre tre; quello a 4,2 non si mira da nessuna parte; il supporto si colpisce; nel log del server nessun rifiuto per distanza; la configurazione solo di Fabric non compare nei log di Forge e NeoForge.
- **Se fallisce.** La configurazione o l'aggancio su Fabric 1.20.1: lì il pesante tiene la portata del gioco, scritto come limite in `docs/compat.md` e nella checklist; le altre varianti vanno avanti. Riquadro e occhi in disaccordo: decide chi coordina.

### 5.3 Spike 3: il pilota nell'abitacolo e la testa della tuta

- **Domanda.** Con S 3, il sollevamento di 36 e la regola del pesante, il pilota non si vede mai con il torso montato (da ogni lato, camminando, accovacciato) e si vede dalla finestra senza torso? Il limite di 20 gradi della testa, fatto ridefinendo `applyBaseTransformations`, tiene il collo fuori dall'abitacolo senza toccare il telaio di oggi?
- **Prova.** Sull'albero dello spike 1, con la regola del pesante e il limite. Con il torso: gli scatti con il pilota disegnato e con il pilota spento (un interruttore dello spike) devono essere identici. Guardando in giù di 60 gradi: la zona della testa è identica a quella a 20 gradi.
- **Controllo negativo.** Con la regola di oggi, il telaio nudo con il solo elmo mostra dalla finestra un pilota senza testa, e la prova lo trova; su `main`, `m3a_shots.sh` e `m3b_shots.sh` passano.
- **Varianti.** 1.20.1-forge e 1.21.1-neoforge.
- **Passa se** le due uguaglianze tengono sulle due varianti e i log sono puliti.
- **Se fallisce.** Il pilota si vede con il torso da qualche lato: nel pesante si nasconde sempre (domanda 6 con il valore cambiato). Il limite non tiene, perché GeckoLib riscrive la rotazione dopo: lo si mette sulla copia della posa del modello di base prima del disegno, oppure la testa scende di un quarto del beccheggio.

### 5.4 Spike 4: il braccio in prima persona e l'oggetto in mano

- **Domanda.** Quale K, fra 3,0, 1,9 e 1,3, con lo spostamento del secondo giro se serve, soddisfa i criteri di M3 §13 per il braccio del pesante? L'oggetto in mano sta nel pugno con l'impugnatura 1,125 e 0, ingrandito tre volte?
- **Prova.** Sull'albero dello spike 1, con il palmo del pesante; `tools/client/arm_measure.sh sagoma` per ogni candidato, a riposo, a 960x540 con la scala 2, con i sei pezzi e con il telaio nudo; spada e piccone in mano in terza persona, da tre lati.
- **Controllo negativo.** Nella stessa corsa il braccio del telaio di oggi, con le costanti di oggi, ridà le misure della 3d (copertura 8,77 %, riquadro 286x205+674+335).
- **Varianti.** La misura su 1.21.1-neoforge, come nella 3d; il valore scelto sulle altre tre, che devono dare le stesse misure al pixel.
- **Passa se** almeno un candidato soddisfa (a), (b) e (c): sceglie chi coordina guardando gli scatti, e il valore si scrive qui con le misure. L'oggetto sta nel pugno nelle tre viste.
- **Se fallisce.** Nessun K passa nemmeno con lo spostamento: 1,0 senza spostamento, e decide chi coordina (M3 §13). L'oggetto fuori dal pugno: l'impugnatura si rimisura sulla geometria (come `PilotPoseTest` per il telaio di oggi).

### 5.5 Spike 5: l'anteprima della stazione a 22 pixel per blocco

- **Domanda.** Il pesante sta nel ritaglio di 92x116 a 22 pixel per blocco a ogni angolo, e il telaio di oggi resta com'è a 32?
- **Prova.** Sull'albero dello spike 1 (dove ogni tuta è il pesante), l'anteprima a 22; la schermata aperta su un pesante armato, scatti a 0, 45, 90, 135 e 180 gradi, girandolo con il trascinamento.
- **Controllo negativo.** A 32 il pesante esce dal ritaglio, e la prova lo vede (pixel della tuta sul bordo alto); su `main`, `m4a_shots.sh` passa com'è.
- **Varianti.** 1.20.1-forge e 1.21.1-neoforge.
- **Passa se** a ogni angolo nessun pixel della tuta tocca le righe e le colonne di bordo del ritaglio, e sopra l'elmo restano almeno 2 pixel.
- **Se fallisce.** 20 pixel per blocco, misurati allo stesso modo.

### 5.6 Spike 6: la distanza della telecamera (solo se il proprietario la chiede)

- **Domanda.** La distanza in terza persona del pesante può crescere (per esempio 4 · 2,75 / 1,65, circa 6,7) sulle quattro varianti: l'evento della distanza su NeoForge, un mixin sull'argomento di `getMaxZoom` in `Camera.setup` su Fabric e su Forge 1.20.1? E si accorcia ancora contro i blocchi?
- **Controllo negativo.** La terza persona del telaio di oggi non cambia (gli scatti di `m3c_shots.sh`).
- **Varianti.** Tutte e quattro.
- **Passa se** all'aperto la camera sta alla distanza scelta e in un corridoio si accorcia, con i log puliti.
- **Se fallisce, o se il proprietario non la chiede**: la distanza resta quella del gioco.

## 6. I pezzi

Tre pezzi, ognuno con piano, revisione e unione a `main` propri, come la 4b-1 e la 4b-2 (M4 §19), e ognuno lascia un gioco giocabile. Si chiamano **4p-1, 4p-2 e 4p-3** ("p" per pesante; non cambiano il "fatta quando" di M4). Un pezzo si unisce quando build, controlli, JUnit, test in mondo, la sua sequenza del client vero e il server dedicato sono verdi nel cloud sulle quattro varianti; le prove sul PC procedono in parallelo e ciò che trovano diventa il primo compito del pezzo dopo (M3 §4.6, M4 §6). Gli ultimi compiti di ogni pezzo sono quelli di `docs/memoria/come-si-fa.md`: sequenze e scatti di riferimento sulle quattro varianti, il server dedicato sulle quattro varianti, la checklist per il PC, le note in testa alle checklist vecchie, gli indici (`README.md`, `tools/README.md`, `tools/client/README.md`).

| Pezzo | Contenuto | Fatta quando | Il proprietario può provare |
|---|---|---|---|
| **4p-1 — Il pesante addosso** | `FrameBuild` con i numeri di §2.5; la corporatura nello stato e nel codec; il segnaposto del torso del pesante e la guardia degli slot; `SuitSize` per corporatura (ingombro, occhi, culling, riquadro in piedi, ricalcolo al cambio di corporatura); un renderer per corporatura con il suo strato delle luci, `SuitView` con la corporatura; il segnaposto del modello (§4.5); scala, sollevamento, parti nascoste, impugnatura e braccio in prima persona per corporatura; il limite della testa; la portata (attributi e mixin di Fabric 1.20.1); `/exoframe debug wear heavy bare` e `heavy scrap [stato] [colori]`; `m4p1_shots.sh`; testi, `docs/compat.md`, checklist `m4p1-pesante-addosso.md` | Sulle quattro varianti, con il comando di debug, il giocatore diventa il pesante (segnaposto): disegnato a scala 3 con il pilota nell'abitacolo, alto 4,95 sui due lati, con la vista a 4,455, la portata di §3.4, il braccio del pesante in prima persona e l'oggetto nel suo pugno; senza torso il pilota dalla finestra, con il torso mai; le sequenze di oggi passano com'erano; tutto verde | `/exoframe debug wear heavy scrap`: camminare sotto soffitti di 5 e di meno, scavare il pavimento attorno, guardare la mano in prima persona, togliere il torso e guardare dentro, `wear scrap` per vedere che il telaio di oggi non è cambiato |
| **4p-2 — Il pesante nel mondo** | Il tipo `heavy_exoframe` con il suo renderer, il controllo del tipo al primo tick e il riallineamento; l'oggetto `heavy_exoframe` con ricetta, scheda creativa, icona segnaposto e lingua; piazzare e raccogliere per corporatura; i clic per corporatura; ingresso, uscita, passo fuori e morte con il riquadro della corporatura; la stazione: la corporatura nella vista e l'anteprima a 22; `/exoframe debug place heavy bare` e `heavy scrap`; `m4p2_shots.sh`; testi, `docs/compat.md`, checklist `m4p2-pesante-nel-mondo.md` | Sulle quattro varianti un Heavy Exoframe si fabbrica, si piazza dove sopra ci sono cinque blocchi liberi, si arma a mano e alla stazione (che lo mostra intero a 22 pixel per blocco), ci si entra e se ne esce, resta alla morte, si ricrea dal registro e torna come Heavy Exoframe quando lo si raccoglie; l'anteprima del telaio di oggi è quella di prima; tutto verde | fabbricare il pesante, piazzarlo, montare pezzi e cella, entrare, uscire con V, morire e ritrovarlo, ripararlo alla stazione, raccoglierlo |
| **4p-3 — L'arte del pesante** (dopo il sì) | Il generatore ripulito (§4.1) con i controlli e le prove negative; le sue uscite al posto del segnaposto; `ExoframeGeometryTest` e `GlowMaskTest` per corporatura; `PilotPoseTest` e `FirstPersonArmTest` sulla geometria vera; il braccio rimisurato; `m4p3_shots.sh` con le luci; gli scatti di riferimento della 4p-1 e della 4p-2 rifatti; i colori predefiniti per corporatura se il proprietario li vuole (domanda 3); checklist `m4p3-grafica-pesante.md` | La grafica del pesante a cui il proprietario ha detto sì è generata da script, controllata da `check_art.sh` e nel gioco sulle quattro varianti, con i cubi ruotati come nel visore, la cella rossa accesa da dietro e gli occhi di notte; nessun segnaposto del pesante resta; tutto verde | vedere il pesante com'è nelle anteprime, di giorno e di notte, da dietro con la cella, e venti pesanti insieme per i fotogrammi al secondo |

### 6.1 4p-1, il pesante addosso

- **Primo compito, il cancello nel client vero, sulle quattro varianti.** Le tre cuciture mai viste girare, nella forma più piccola e provate con un `debug wear heavy` ridotto: il segnaposto del torso del pesante, che rende il giocatore alto 4,95 sui due lati; un secondo renderer GeckoLib con il suo modello (il segnaposto di §4.5) e il suo strato delle luci; la configurazione dei mixin solo di Fabric, caricata su 1.20.1-fabric. Passa se il pesante è disegnato nel riquadro atteso, la sua cella è accesa al buio, il giocatore cammina in piedi sotto un soffitto a 5 e solo accovacciato sotto uno a 4,9, la configurazione di Fabric c'è solo su Fabric, i log sono puliti, e `m3a_shots.sh` e `m4d_shots.sh` passano com'erano. Se non passa su una variante il lavoro si ferma e decide chi coordina.
- **Ordine indicativo** (il piano lo fissa): il cancello; `FrameBuild`; stato e codec; segnaposto, guardia e `SuitSize`; renderer per corporatura e segnaposto del modello; i numeri del disegno (scala, sollevamento, parti nascoste, impugnatura, braccio, testa); la portata; i rami di debug; sequenza, scatti, sequenze di oggi e server; testi, indici e checklist.
- **JUnit**: `FrameBuild` (ogni numero di `STANDARD` uguale alla costante di oggi; quelli del pesante; gli occhi nella fessura della visiera; il riquadro sotto 5); il codec (senza chiave è il telaio di oggi, il pesante va e torna, un id sconosciuto rende il record illeggibile); `SuitScaleTest`, `PilotPoseTest` e `FirstPersonArmTest` per corporatura (sul segnaposto, con il palmo al posto del pacchetto); `SuitViewTest`; `HudLayoutTest` con il riquadro del braccio del pesante misurato dallo spike 4.
- **Test in mondo**: il giocatore con il pesante ha le dimensioni e gli occhi del pesante sul server; la guardia degli slot rimette il segnaposto del torso del pesante e toglie quello sbagliato; i modificatori della portata messi e tolti su 1.21.1 e su Forge 1.20.1 (su Fabric 1.20.1 non ce ne sono); `debug wear heavy` e `off`; il registro salvato e riletto con un pesante.
- **Client vero**: `tools/client/m4p1_shots.sh`, con controlli su: la sagoma nel suo riquadro, i soffitti, i blocchi del pavimento dello spike 2 (a 3,3 rotto dappertutto, a 3,6 non mirato su Fabric 1.20.1), il pilota dalla finestra senza torso e nessuna differenza con il pilota spento con il torso, la testa a 60 gradi uguale a quella a 20, il braccio in prima persona con `arm_measure.sh` (copertura, barra degli oggetti e HUD a 0), l'oggetto nel pugno, la cella accesa al buio. Più le sequenze di oggi sulle quattro varianti (§2.6). Gli scatti di riferimento in `docs/test-in-gioco/m4p1-screenshot/`; le soglie, misurate sul segnaposto, si rimisurano nella 4p-3.
- **Server dedicato** sulle quattro varianti; **checklist** `docs/test-in-gioco/m4p1-pesante-addosso.md`, con ciò che il cloud non prova: la portata su un server vero, la latenza, i jar di produzione, il mixin di Fabric 1.20.1 nel jar finale, un secondo giocatore che vede il pesante, le domande 4, 5, 6 e 9.

### 6.2 4p-2, il pesante nel mondo

- **Primo compito, il cancello nel client vero, sulle quattro varianti**: il secondo tipo di entità registrato e disegnato (`debug place heavy` ridotto), il suo riquadro (un clic a 4,5 da terra lo prende, uno a 5,1 no), il culling al bordo dello schermo; l'anteprima della stazione a 22 con il pesante dentro il ritaglio a 0, 90 e 180 gradi; `m4a_shots.sh` com'era. Se non passa su una variante, decide chi coordina.
- **Ordine indicativo**: il cancello; tipo, renderer, primo tick e riallineamento; l'oggetto con ricetta, scheda, icona e lingua; piazzare, raccogliere, clic, ingresso, uscita e morte; la stazione; i rami di debug; sequenza, server, sequenze di oggi; testi, indici e checklist.
- **JUnit**: `ClickZonesTest` per corporatura; `StationViewTest` e `StationViewCodecTest` con la corporatura (la grandezza della vista più grande, §2.6).
- **Test in mondo**: il pesante si piazza con cinque blocchi liberi e si rifiuta con quattro; si entra (servono 4,95 liberi) e si esce con il passo fuori; alla morte resta un pesante; il riallineamento ricrea un pesante del tipo giusto; un'entità del tipo sbagliato per il suo record si elimina; la raccolta dà un Heavy Exoframe con proprietario e bandierine; pezzi montati a mano e alla stazione; la ricetta (`DataGameTests.RECIPES`); la vista della stazione porta la corporatura.
- **Dati e controlli**: la ricetta in `tools/gen_data.py` (i due alberi per versione), `tools/check_data.sh`, il controllo (f3) di `tools/check_jars.sh`.
- **Client vero**: `tools/client/m4p2_shots.sh` (il pesante piazzato e il suo riquadro, i clic sulle tre fasce, ingresso e uscita, l'anteprima intera a 22 girandola, il pesante raccolto nella barra degli oggetti); `m4a_shots.sh` e `m4b_shots.sh` com'erano. Server dedicato; checklist `docs/test-in-gioco/m4p2-pesante-nel-mondo.md` (la ricetta sbloccata, la stazione con un pesante sopra, le domande 7 e 8).

### 6.3 4p-3, l'arte del pesante

- **Aspetta il sì del proprietario** alle anteprime dell'11/12, e con lui le risposte alle domande 1-3, che decidono le opzioni del generatore. Se una risposta chiede una cella più grande o occhi diversi, prima le anteprime nuove e un sì su quelle.
- **Primo compito, il cancello**: il generatore nel repository, letto tutto e ripulito (§4.1), riproduce il pacchetto: la geometria cubo per cubo uguale a quella di `pacchetto:exoframe-pesante-completo.geo.json` salvo l'identificatore (e la cella, se la domanda 1 la cambia); l'atlante texel per texel fuori dalla faccia della cella, oppure per zona (§4.1, punto 5); le anteprime affiancate per chi coordina. Nulla sostituisce il segnaposto finché non passa.
- **Poi**: i controlli con le prove negative e `check_art.sh`; le uscite al posto del segnaposto; i test della geometria per corporatura (per il pesante: cubi ruotati ammessi, ognuno su un asse con il suo perno; ingombro x −9,5..9,5, y 0..28, z −5..4,75, il telaio nudo y 0..26,75, z −4..4,75; atlante 1024); `GlowMaskTest` per corporatura; `PilotPoseTest` e `FirstPersonArmTest` sulla geometria vera.
- **Client vero**, sulle quattro varianti: `tools/client/m4p3_shots.sh`, con i cubi ruotati come nel visore, le luci al buio (la cella da dietro, gli occhi, le spie; conti come quelli di `m4d_shots.sh`), il pilota dalla finestra, il braccio rimisurato (deve ridare le misure dello spike 4, sulla stessa geometria); le sequenze della 4p-1 e della 4p-2 rifatte con la grafica, con soglie e scatti di riferimento nuovi e una nota in testa alle loro checklist; `m4d_shots.sh` com'era.
- **Test in mondo**: nessuno nuovo, perché nessun test in mondo vede un disegno (M4 §3); quelli della 4p-1 e della 4p-2 restano verdi con la grafica vera. **Server dedicato** sulle quattro varianti.
- **Checklist** `docs/test-in-gioco/m4p3-grafica-pesante.md`: la grafica di giorno e di notte, i fotogrammi al secondo con venti pesanti in vista con la soglia di M4 §16 (decisione 6), le domande 1-3 e 10.

### 6.4 Ordine, ramo, che cosa aspetta

- **Ordine.** 4b-1 su `main`; questo documento e le sue verifiche (`docs/memoria/come-si-fa.md`: fatti, scettico, costruttore); gli spike 1-5; il piano e l'esecuzione della 4p-1; poi la 4p-2. La 4p-3 viene appena arriva il sì e il pezzo in corso è su `main`. Se a fine 4p-2 il sì non c'è, si passa alla 4b-2 e la 4p-3 si fa quando arriva: nessun pezzo aspetta una risposta. Poi la 4e.
- **Ramo.** Uno nuovo da `main` dopo l'unione della 4b-1 (`docs/memoria/mappa.md`); ogni pezzo arriva su `main` con l'avanti veloce; la 4b-2 riprende poi `m4-stazione` allineato a `main`. La memoria segue il ramo del pezzo in corso.
- **Aspetta il sì del proprietario**: tutta la 4p-3, e le opzioni del generatore che vengono dalle domande 1-3. La 4p-1 e la 4p-2 non aspettano nulla: usano il segnaposto e i valori "intanto". Le risposte alle domande 4-9 arrivano come cambi di costanti o di dati nel primo pezzo che segue la risposta.

## 7. Rischi

1. **Cubi ruotati.** La mod non ne ha mai disegnato uno; il codice che li applica non è stato confrontato fra GeckoLib 4.8.4 e 4.9.3, e la passata delle luci sui cubi ruotati non è provata. Mitigazione: spike 1, e il cancello della 4p-3 sulle quattro varianti; ripiego, i cubi dritti con anteprime nuove.
2. **Il mixin nuovo e la sua configurazione.** Una configurazione dei mixin solo di Fabric è un meccanismo nuovo per la mod; con `defaultRequire` 1 un bersaglio sbagliato fa chiudere il client all'avvio (M3 §9). Mitigazione: javap dei bersagli sui due jar di Fabric, spike 2, il cancello della 4p-1, gli elenchi esatti di `check_jars.sh` (e).
3. **La portata su Fabric 1.20.1.** Il server misura dagli occhi al centro del blocco (6), il client fino alla faccia (5,75): se lo scarto del client non tiene, blocchi rotti sul client e rimessi dal server. Mitigazione: lo scarto nella mira, provato dallo spike 2; ripiego, la portata del gioco su quella variante.
4. **Client e server sulla corporatura.** Se un lato ricalcola le dimensioni e l'altro no, l'ingombro si contraddice: scatti indietro, soffocamento (R§6). Mitigazione: la stessa regola dal segnaposto sui due lati, il ricalcolo al cambio di corporatura, i test in mondo e il cancello.
5. **Due renderer.** Un secondo `SuitRendererImpl` con il suo modello e il suo strato delle luci non deve toccare il primo: ognuno decide tutte le ossa a ogni disegno (`SuitBoneRules`), ognuno ha la sua passata delle luci, l'ultima. Condividono l'oggetto modello `suit_model`: oggi è innocuo, perché non ci sono animazioni (punto 7, la 4e).
6. **Un secondo tipo di entità** su quattro loader: registrazione e renderer (`client/RedstoneExoframesClient.java:25`), il riallineamento che ricrea il tipo giusto, un tipo sconosciuto per un jar più vecchio (§2.7). Mitigazione: il cancello della 4p-2 e i test in mondo del riallineamento.
7. **Le parti dopo.**
   - **4b-2**: `PaintRegions` e il suo test sono legati alla geometria (M4 §5.19, scelta 28 di M4 §8): le gambe del pesante hanno cubi `_p2` (R§1.2), quelle di oggi no. Le regioni diventano per corporatura, o il secondario delle gambe si accende solo sul pesante: lo decide il piano della 4b-2. L'anteprima dei colori alla stazione vale anche per il pesante, a 22 pixel per blocco.
   - **4e**: lo spike delle animazioni deve comprendere il renderer del pesante, sullo stesso `suit_model` (`getInstanceId`, M3 §10).
   - **M5**: un livello nuovo va disegnato sulle due geometrie, perché i pezzi sono comuni (oppure i livelli differiscono solo nei colori); le decalcomanie del pesante sono più piccole (2x2 e 2,25x2,25 [pacchetto], contro 3,5x3,5); uno strato nuovo del renderer va prima di quello delle luci in ogni istanza.
8. **Il telaio di oggi.** Ogni numero di `STANDARD` deve valere la costante di oggi; il disegno di oggi passa da codice cambiato (`SuitDraw`, `PilotPose`, `FirstPersonArm`, `ClientCompat`). Mitigazione: §2.6, cioè le sequenze di oggi sulle quattro varianti a ogni pezzo che disegna, con le soglie e gli scatti di riferimento di oggi.
9. **Gioco.** Spazi sotto 5 (porte, gallerie, portali del Nether della misura minima); braccia attraverso i muri con la larghezza 0,8; acqua fino a 4,4; oggetti in mano tre volte più grandi; la vista da 4,45 sopra i muri; le braccia del pilota dalla finestra (domanda 6); un pesante sulla stazione vuole cinque blocchi liberi.
10. **Prestazioni.** 2824 facce per disegno contro 2672, e la passata delle luci le ridisegna tutte per 16 facce accese; un atlante 1024 occupa nella scheda circa 4 MB contro 1 [stima]. Con venti pesanti in vista vale la soglia di M4 §16, decisione 6: un calo di un quinto o più fa saltare alla passata delle luci i cubi senza texel accesi.
11. **Terzi.** La sagoma è accettata con il rischio (27/11). I nomi del pacchetto non entrano in nessun file; l'attribuzione del servizio esterno è da verificare prima della pubblicazione (domanda 10); il codice del pacchetto si legge prima di eseguirlo.
12. **Arte.** Il flusso del caso di numpy (§4.1, punto 5) e le cifre in virgola mobile su un'altra architettura (`tools/art/README.md`: la CI su x86-64 fa fede); le soglie delle sequenze della 4p-1 e della 4p-2, misurate sul segnaposto, cambiano con la 4p-3; una risposta che cambia la cella o gli occhi riapre le anteprime.
13. **Due versioni.** Gli occhi passano da un aggancio a parte su 1.20.1 e stanno nelle dimensioni su 1.21.1 (`mixin/PlayerSize120Mixin.java:24-34`, `mixin/PlayerSize121Mixin.java:24-28`): un fattore solo li tiene allineati. La ricetta va nei due alberi di dati, al plurale e al singolare (f3).

## 8. Che cosa resta al costruttore

I nomi interni delle classi e degli aiuti dei test che qui non sono fissati; le scatole esatte del segnaposto, entro §4.5; il nome della cartella del generatore e la forma dei suoi JSON, purché si rigenerino identici; i punti d'aggancio esatti del mixin di Fabric 1.20.1, dallo spike 2; le soglie dei controlli sugli scatti (misurate sulla prima variante e scritte nello script con il valore accanto); la tolleranza del confronto per zona, se il flusso del caso non coincide; l'ordine dei compiti dentro un pezzo, salvo il primo.

## 9. Tracciabilità

| Voce della ricognizione | Dove |
|---|---|
| R§3.2-§3.3 dove vive la corporatura, le cuciture | §2 |
| R§4.3 la strada dell'arte | §4.1 |
| R§4.2 la cella | §3.10, §4.4 |
| R§5.1 scala e sollevamento | §3.1 |
| R§5.2 pilota nel torso, limite della testa | §3.2, domanda 6, spike 3 |
| R§5.3 ingombro e riquadro | §3.3, domanda 4, spike 2 |
| R§5.4 occhi, portata, telecamera | §3.4, domande 5 e 9, spike 2 e 6 |
| R§5.5 braccio e oggetto in mano | §3.5, spike 4 |
| R§5.6 sagoma dell'HUD | §3.6 |
| R§5.7 anteprima e clic | §3.7, spike 5 |
| R§5.8 come si ottiene | §3.8, domande 7 e 8 |
| R§5.9 atlante e rotazioni | §3.9, spike 1 |
| R§5.10 luci, cella, occhi | §3.10, domande 1-3 |
| R§5.11 attribuzione | §3.11, domanda 10 |
| R§6 rischi | §7 |
| Gli spike 1-6 di R§6 | §5 |
| Le tre domande delle anteprime dell'11/12 | domande 1-3 |
