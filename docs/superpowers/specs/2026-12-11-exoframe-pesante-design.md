# Exoframe pesante: progetto

Data: 11 dicembre 2026. Ramo `m4-stazione`. Aggiunta al design della mod: l'exoframe pesante, una seconda corporatura del telaio. Viene subito dopo la 4b-1 e prima della 4b-2 e della 4e (decisione del proprietario del 10/12, "Anticipalo", `docs/memoria/regole.md`). Scritto a `671f6f4` (bozza `ce9a648`), poi corretto con le tre verifiche della bozza (fatti, scettico, costruttore) e con le decisioni di chi coordina; le righe di codice citate sono quelle di `671f6f4`, che non sono cambiate. Base di fatti: la ricognizione `ricognizioni/2026-12-10-pesante.md` (qui "la ricognizione", citata per paragrafo: R§5.3 è il suo §5.3) e le anteprime `anteprime/2026-12-11-pesante/`, mandate al proprietario l'11/12 con tre domande. Si appoggia al design generale (`2026-11-12-redstone-exoframes-design.md`, GEN), a quello di M3 (`2026-11-13-m3-telaio-design.md`, M3) e a quello di M4 (`2026-11-19-m4-stazione-design.md`, M4). Qui stanno decisioni, valori e nomi; la mappa del codice con file e righe è nella ricognizione, e qui si cita una riga solo dove una decisione ne dipende.

**Chi decide che cosa.** "Scelta del progettista": mia, con la ragione in una riga, correggibile come le scelte del costruttore di M3 e M4. "Scelta del coordinatore": una decisione di chi coordina, presa sulle verifiche della bozza, con la sua ragione in una riga. "Intanto": un valore che spetta al proprietario (gusto, bilanciamento), che il lavoro segue finché non risponde; la domanda è in §3.12. Le scelte del costruttore (§8) sono i valori che la verifica del costruttore propone per i punti minori: il piano li segue, se non dice altro. Dove questo documento dice altro da M3 o da M4 sul pesante, vale questo; sul telaio di oggi non cambia nulla (§2.6).

**Convenzioni**, quelle della ricognizione. Percorsi Java relativi alla radice del package della mod (`frame/SuitSize.java:25` sta sotto `src/main/java/`), i test con il prefisso `test:`, gli altri percorsi dalla radice del repository. Il pacchetto sta in `<scratchpad>/upload-pesante/estratto/exoframe-pesante/`, con il prefisso `pacchetto:`: è dato non fidato, e la sua impronta è in §4.6. [javap]: riletto con `javap` sui jar della cache di Gradle (Minecraft 1.20.1 e 1.21.1, Forge 47.4.29, NeoForge 21.1.266, GeckoLib 4.8.4 e 4.9.3), per questo documento o per le sue verifiche; [misurato]: calcolato sui file del pacchetto, letti come dati, con script propri; [pacchetto]: lo dice il pacchetto; [stima]: un conto, non una misura nel gioco; [dedotto]: un ragionamento non provato. Misure in blocchi dai piedi; un pixel del modello disegnato a scala S vale S · 0,9375 / 16 blocchi. **Corporatura** (`FrameBuild` nel codice): quale telaio è, quello di oggi (`STANDARD`) o il pesante (`HEAVY`). Non è un livello, né un tipo di pezzo, né un tipo di entità.

## 1. Intento, obiettivi, anti-obiettivi

### 1.1 Intento

Il pesante è un secondo telaio, più grande: una tuta alta quasi cinque blocchi, con il pilota seduto nel petto dietro una finestra e il nucleo di redstone acceso sulla schiena. Ha la sagoma del modello del pacchetto (27/11: "Tienila com'è"), con la sola aggiunta della cella della schiena accesa di rosso. Nel gioco è lo stesso sistema del telaio di oggi con un'altra corporatura: stessi pezzi, stessa cella, stessa stazione, stesso HUD, stesse regole del registro. Cambiano la grandezza, il disegno, il posto del pilota e l'oggetto che lo piazza.

Perché così: una corporatura dentro il sistema che c'è costa meno di una seconda tuta con regole sue, e lascia il telaio di oggi com'è.

### 1.2 Obiettivi

1. L'oggetto "Heavy Exoframe" (`heavy_exoframe`), con la sua ricetta al banco da lavoro e il suo posto nella scheda creativa.
2. Piazzarlo, montarci pezzi e cella a mano e alla stazione, entrarci, uscirne, morirci dentro, raccoglierlo: le regole di oggi con il riquadro del pesante. Il registro non lo perde, non lo duplica e non lo trasforma in un telaio di oggi, in nessuno dei pezzi del lavoro (§6).
3. Grandezza reale: in piedi 0,8 x 4,95 con gli occhi a 4,455, nella fessura della visiera; accovacciato e a carponi con lo stesso fattore; la portata cresciuta per avere gli stessi raggi del telaio di oggi.
4. Il disegno a scala 3 con il pilota sollevato di 36 px nell'abitacolo; le parti del pilota nascoste con la regola del pesante; la testa della tuta che non scende nell'abitacolo; l'oggetto in mano nel pugno della tuta; il braccio del pesante in prima persona; l'anteprima della stazione a 22 pixel per blocco.
5. La grafica del pacchetto generata da uno script del repository, con la cella accesa, dopo il sì del proprietario alle anteprime. Fino ad allora un segnaposto (§4.5).
6. Il telaio di oggi resta com'è nel comportamento, nei file, nei pacchetti e negli scatti (§2.6).
7. Per ogni pezzo, sulle quattro varianti: JUnit, test in mondo, sequenze e scatti nel client vero, server dedicato, checklist per il PC.

### 1.3 Non obiettivi

- Pezzi propri o un livello nuovo: i pezzi sono quelli di oggi (§3.8, domanda 7).
- Valori di gioco diversi da quelli di oggi (energia, consumi, protezione, velocità), finché il proprietario non li chiede (domanda 8).
- Un passaggio dal telaio di oggi al pesante (potenziamento, conversione): sono due oggetti diversi.
- La distanza della telecamera in terza persona (domanda 9, §5.6).
- Una posa ferma del pilota, una sagoma dell'HUD del pesante, un'ombra più grande, un nucleo sul petto (quest'ultimo solo se il proprietario lo chiede).
- Un clic speciale per svuotare un pesante lasciato sotto un soffitto basso (§3.3).
- Animazioni (4e), decalcomanie sul pesante (M5). La verniciatura della 4b-2 vale anche per il pesante (§7, punto 12).

### 1.4 Anti-obiettivi

- Nessun nome di terzi nel repository: opere, marchi, personaggi, altre mod, il servizio esterno di modelli 3D. Nessun materiale di terzi (le tavole, le anteprime che le contengono, `pacchetto:strumenti/originali/`), nemmeno ciò che ne deriva (`docs/memoria/regole.md`, "Asset"). L'unica eccezione è la sagoma del pesante, accettata dal proprietario il 27/11 sapendo il rischio: un'armatura riconoscibile può far togliere la mod dalle piattaforme. L'anti-obiettivo di GEN §2 vale per tutto il resto. Del codice di un'altra mod si usa al più l'idea; il codice si scrive da zero.
- Nessuna differenza nel telaio di oggi: un numero, un file, un pacchetto, una soglia o uno scatto di riferimento cambiati sono un difetto.
- La grafica del pesante nel gioco prima del sì esplicito del proprietario alle anteprime (il silenzio non vale come sì).
- Nulla si perde e nulla si duplica (DEC-14), anche per il pesante.
- Nessuna condizione di Stonecutter fuori da `compat/impl/`, `platform/` e `compat/Ids.java` (`docs/compat.md:8`, M3 §3). Le differenze di versione e di loader che già stanno fuori da quelle cartelle per costruzione (le classi dei mixin per versione scelte da `build.gradle.kts:184-190`, le risorse per versione in `src/main/resources-mc*/`) crescono solo della configurazione dei mixin solo di Fabric e della sua classe (§3.4). Nessun mixin nuovo oltre a quello; uno per la telecamera solo se il proprietario la chiede, progettato allora (§5.6).

### 1.5 Che cosa prova il proprietario, e "fatta quando"

Con i tre pezzi su `main` (§6) il proprietario può: fabbricare un Heavy Exoframe; piazzarlo dove sopra ci sono cinque blocchi liberi, anche sulla stazione; montarci i pezzi Rottame e una cella, a mano o alla stazione, che lo mostra più piccolo nell'anteprima; entrarci e guardare dalla visiera, a 4,45 blocchi da terra; scavare e posare blocchi sul pavimento attorno come con il telaio di oggi, e colpire un mob vicino (in piedi non quelli più bassi di circa 0,6 blocchi, §3.4); passare sotto un soffitto a 5 blocchi e non sotto uno più basso; vedere il pilota dalla finestra quando manca il torso, e mai con il torso montato; vedere di notte la cella rossa sulla schiena e gli occhi accesi; vedere in prima persona il braccio del pesante, con l'oggetto in mano nel suo pugno; uscire con V, rientrare, lasciarlo alla morte e ritrovarlo; raccoglierlo e riavere un Heavy Exoframe. Il telaio di oggi è quello di prima. Senza fabbricarlo: `/exoframe debug wear heavy scrap` e `/exoframe debug place heavy scrap`.

**Fatta quando**: sulle quattro varianti, da un solo sorgente, vale tutto il paragrafo sopra con la grafica a cui il proprietario ha detto sì; le sequenze del client vero di oggi (da `m3a_shots.sh` a `m4d_shots.sh`, `m4b_shots.sh` compreso) passano con le soglie e gli scatti di riferimento di oggi; build, controlli, JUnit, test in mondo, le sequenze nuove e il server dedicato sono verdi. Il pesante non entra nel "fatta quando" della milestone 4 (GEN §8): è un'aggiunta, "in più rispetto a quelle del design" (27/11).

## 2. La corporatura nel codice

### 2.1 Le strade (R§3.2-§3.3)

La corporatura la devono sapere, con lo stesso risultato: chi calcola l'ingombro sui due lati (molte volte per tick, quindi a buon mercato), chi disegna su ogni client, il registro sul server, l'oggetto che porta un telaio raccolto. Il telaio nudo non ha pezzi, quindi il livello di un pezzo non basta.

| Strada | Che cosa | Guadagna | Costa |
|---|---|---|---|
| A. Un campo nello stato e nel riassunto visivo | `FrameState` la porta, `SuitSummary.of` la copia in `visual`, segnaposto ed entità la ricevono con il riassunto | un dato solo, che arriva da sé dove arriva il riassunto | l'ingombro legge i dati dello stack del petto a ogni domanda di dimensioni, con una cache per stack nel codice comune; ogni scrittura del riassunto la deve portare (vestizione, guardia degli slot, comando di debug, entità), e una che la scorda cambia la grandezza; il formato del riassunto cambia |
| B. Un secondo segnaposto del torso | `exoframe_heavy_torso` nello slot del petto | "indossa" e "quale" sono un confronto d'oggetto come oggi (`frame/SuitSize.java:60-65`), uguali sui due lati e già sincronizzati dal gioco base; si sceglie in un posto solo (`frame/Placeholders.java:34-38`, `:66-73`) | un oggetto in più, con modello, nome e posto nella guardia degli slot; non dice nulla del telaio piazzato |
| C. Un secondo tipo di entità | `heavy_exoframe`, stessa classe `ExoframeEntity` | riquadro fisso per tipo, giusto dal pacchetto di spawn, nessun ricalcolo; `getEntitiesOfClass(ExoframeEntity.class, …)` li trova tutti | un tipo da registrare, con lo stesso renderer; chi crea l'entità sceglie il tipo dal record (`frame/FramePlacement.java:109`); il primo tick controlla che il tipo sia quello del record |
| C'. Un tipo solo, dimensioni dal dato sincronizzato | `getDimensions` dell'entità dal riassunto, `refreshDimensions` quando arriva | un tipo solo | un dato e un ricalcolo da provare sulle due versioni, per un valore che in un telaio non cambia mai |
| D. La corporatura nell'oggetto pezzo | — | — | non dice nulla del telaio nudo: scartata |

### 2.2 La scelta

Scelta del progettista: **la verità nello stato, B per chi la indossa, C per il telaio piazzato.**

- **Lo stato.** `FrameState` ha una corporatura, fissata quando il record nasce e mai cambiata. `FrameStateCodec` la scrive sotto la chiave nuova `build` (in `compat/NbtKeys`), con il valore `heavy`, solo per il pesante: un record senza la chiave è il telaio di oggi. La leggono la vestizione (quale segnaposto del torso), la creazione dell'entità (quale tipo), la raccolta (quale oggetto) e la vista della stazione.
- **Chi la indossa: B.** Il segnaposto del torso del pesante è `exoframe_heavy_torso`; gli altri tre segnaposto restano comuni. `SuitSize` passa da "indossa la tuta" a "quale corporatura indossa" (nessuna, `STANDARD`, `HEAVY`), con lo stesso confronto d'oggetto sui due lati e nulla da inviare.
- **Il telaio piazzato: C.** Tipo `redstone_exoframes:heavy_exoframe`, stessa classe, riquadro 0,8 x 4,95, disegnato da `ExoframeEntityRenderer`, registrato per i due tipi (`client/RedstoneExoframesClient.java:25`), che prende la corporatura dal tipo. Al primo tick sul server un'entità il cui tipo non è quello del record si elimina, e il riallineamento la ricrea del tipo giusto (`entity/ExoframeEntity.java:98-122`, `frame/FrameRealign.java`).
- **Il riassunto visivo non cambia**, né nel formato né in chi lo scrive.
- **Perché.** Con B e C la corporatura viaggia nell'identità di un oggetto e di un tipo, che il gioco base manda già a ogni client e che nessuno scrive per sbaglio; l'ingombro costa quanto oggi; file e pacchetti del telaio di oggi restano identici. A metterebbe nel riassunto un dato che ogni sua scrittura dovrebbe ricordare, e C' un ricalcolo da provare per un valore fisso.

### 2.3 Dove vive

| Dove | Telaio di oggi | Pesante |
|---|---|---|
| `core/frame/FrameBuild` (Java puro, con JUnit) | `STANDARD`, id `standard` | `HEAVY`, id `heavy`, con i numeri di §2.5 |
| `FrameState`, `FrameStateCodec` | nessuna chiave | `build: "heavy"`; un id sconosciuto fa del record una voce che non si legge, conservata grezza (§2.7) |
| riassunto visivo `visual` | com'è | com'è |
| segnaposto del torso | `exoframe_torso` | `exoframe_heavy_torso`, "Heavy Exoframe Torso Mount", fuori dalla scheda creativa, con il modello dell'oggetto che usa l'icona di `exoframe_torso` |
| entità | `exoframe`, 0,8 x 2,97 | `heavy_exoframe`, 0,8 x 4,95, "Heavy Exoframe"; lo stesso `ExoframeEntityRenderer` |
| oggetto che piazza | `exoframe` | `heavy_exoframe`, "Heavy Exoframe", pile da 1, nella scheda dopo l'altro, con un'icona segnaposto di `tools/gen_placeholders.py` (quando arriva ciascuna cosa: §6) |
| viste | `SuitView` con la corporatura, con `STANDARD` per predefinito, così chi la costruisce oggi non cambia; `StationView` con la corporatura in un bit (§2.4) | |
| modello GeckoLib | `geo/exoframe.geo.json`, `textures/entity/exoframe.png`, `exoframe_glowmask.png` | `geo/exoframe_heavy.geo.json` (`geometry.exoframe_heavy`), `textures/entity/exoframe_heavy.png`, `exoframe_heavy_glowmask.png`; le animazioni sono lo stesso file vuoto |
| renderer | un `SuitRendererImpl` per corporatura in `compat/impl/client`, ciascuno con il suo `SuitModel` (percorsi per corporatura) e il suo strato delle luci, l'ultimo (M4 §16, decisione 1); `ClientCompat.suitRenderer()` resta l'unico ingresso e sceglie dalla vista; l'oggetto modello `suit_model` resta uno | |
| dati | quelli di oggi | la ricetta (§3.8) e le chiavi nuove, solo in `en_us.json` (M4 §19.7) |

I numeri stanno in un posto per corporatura: `FrameBuild` per quelli che servono al server o ai due lati, una tabella del client per quelli del solo disegno (palmo, impugnatura, braccio in prima persona, anteprima, testa). I nomi interni li sceglie il costruttore.

### 2.4 Come si accordano client e server

- **Chi indossa.** Il server mette il segnaposto del torso della corporatura del record (`Placeholders`, l'unico posto che li crea); il gioco base lo manda al giocatore e a chi lo vede. Ingombro, occhi, culling e disegno leggono la corporatura da lì, sui due lati, con la stessa regola. Il ricalcolo delle dimensioni del tick confronta la corporatura vista l'ultima volta, non solo "indossa la tuta" (`frame/SuitSize.java:94-103`); il server lo chiama ancora subito dopo aver messo o tolto i segnaposto.
- **Il telaio piazzato.** Il tipo arriva con il pacchetto di spawn, il riassunto come oggi.
- **La stazione.** `StationView` porta la corporatura del record nel bit 6 del byte delle bandierine, oggi libero (usati i bit 0-5, `station/StationViewCodec.java:50-55`): la vista più grande resta di 636 byte, e quella del telaio di oggi è identica byte per byte. Scelta del coordinatore: un bit libero invece di un byte in più, così il "byte per byte" del telaio di oggi vale senza eccezioni.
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
| Culling di chi la indossa, per lato | 0,5 | 0,8 |
| Culling del telaio piazzato, per lato | 1,0 (0,5 + 0,5) | 1,3 (0,8 + 0,5) |
| Telaio piazzato | 0,8 x 2,97 | 0,8 x 4,95 |
| Clic: gambe sotto, testa da | 1,1 e 2,2 | 2,1 e 4,2 |
| Anteprima della stazione | 32 px per blocco | 22 px per blocco |
| Palmo dal perno: fuori, lungo il braccio, z | 4,75, 12,625 e 0 px | 2,125, 8,875 e −0,125 px |
| Impugnatura: fuori, lungo il braccio, z | 3,75, 4 e 0 px | 0,75, 0 e +0,75 px (spike 4, §10.4) |
| Oggetto in mano | x 1,65 | x 3 |
| Braccio in prima persona: K e spostamento | 1,3 e 4,5 | 1,3 e 0 (spike 4, §10.4; intanto, domanda 11) |
| Taglio della mano in `PilotPoseTest` | y ≤ 11,25 | y ≤ 14,25 |
| Testa della tuta verso il basso | libera | al più 20 gradi |
| Parti del pilota nascoste | gambe sempre; testa con l'elmo, busto con il torso, ogni braccio con il suo pezzo | gambe sempre; testa, busto e braccia solo con il torso |
| Portata: blocchi ed entità | quella del gioco, 4,5 e 3 | 5,75 e 3,85 (intanto, domanda 5) |
| Gradino | 1,0 | 1,0 |
| Atlante | 512 | 1024 |
| Cubi ruotati | nessuno | sì, ognuno su un asse con il suo perno; nessun osso ruotato |

Le misure del pesante vengono dalla ricognizione (R§2.1, R§5.3-§5.7) e dalle verifiche: occhi, riquadro e accovacciato sono [stima]; palmo, anca, testa della tuta, elmo, fessura della visiera e culling [misurato]. Le misure del modello che servono al segnaposto e alle prove sono in §4.5.

### 2.6 Il telaio di oggi resta com'è

- **Comportamento.** Ogni numero di `STANDARD` è la costante di oggi. La regola delle parti nascoste di `STANDARD` è quella di oggi (`client/PilotPose.java:71-86`); la testa non ha limiti; la portata non cambia.
- **File e pacchetti.** `build` si scrive solo per il pesante, e nella vista della stazione è un bit oggi spento: registro, pacchetti, riassunto e segnaposto del telaio di oggi restano byte per byte quelli di oggi. Il tipo di entità, gli oggetti, le ricette, la geometria, l'atlante e la maschera di oggi non cambiano, e `tools/check_art.sh` li confronta come oggi.
- **Prove di oggi.** I JUnit e i test in mondo di oggi tengono le loro attese, compresa la grandezza della vista più grande della stazione, 636 byte (`test:station/StationViewCodecTest.java:129`); i nuovi sono per il pesante o parametrizzati per corporatura.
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

**S 3 e sollevamento di 36 px** (12 · S): il pilota con i piedi al bacino della tuta, nell'abitacolo. Scelta del progettista: è la scala per cui il modello è disegnato, e il proprietario lo vuole com'è. Con la formula di oggi, 24 (S − 1) = 48 px, il pilota toccherebbe il modello da fermo: 122 contatti fra cubi e parti del pilota su tutto il file, cioè 84 cubi diversi, e 24 contatti in una tuta disegnata (il telaio e uno stato); con le costanti di oggi i contatti sarebbero circa 470, su 416 cubi, e 128 in una tuta disegnata [misurato, R§2.2]. Per il pesante la scala del disegno (3) e il fattore dell'ingombro (2,75, §3.3) sono due numeri; per il telaio di oggi restano uno solo (`client/SuitScale.java:18`).

### 3.2 Il pilota nel torso e la testa della tuta (R§5.2)

- **Le parti nascoste del pesante**: le gambe sempre; testa, busto e tutte e due le braccia solo con il torso montato. Senza torso il pilota si vede dalla finestra (§4.5), anche con elmo e braccia montati. Scelta del progettista: nel pesante elmo e braccia non coprono il pilota, e la regola di oggi mostrerebbe dalla finestra un pilota senza testa.
- **Nessuna posa ferma.** Con il telaio nudo o senza torso, camminando, le braccia del pilota attraversano il telaio del busto (da ±15 gradi di oscillazione), e la sua testa lo tocca girandosi, già da 20 gradi [misurato, R§1.7]. Intanto accettato; domanda 6. Una posa ferma vorrebbe un aggancio nuovo dopo `setupAnim`, e la tuta copia la posa delle sue ossa dal modello del giocatore (R§5.2).
- **La testa della tuta** ruota verso il basso al più di 20 gradi nel pesante; verso l'alto e di lato com'è. Si fa ridefinendo `applyBaseTransformations(HumanoidModel<?>)` nel renderer del pesante: è protetto e ha la stessa firma in GeckoLib 4.8.4 e 4.9.3 [javap], quindi nessun mixin. Scelta del progettista: oltre circa 20 gradi il collo del telaio scende sotto il soffitto dell'abitacolo [pacchetto]. Cambia solo il disegno della testa, non la visuale. Il telaio di oggi non ha limiti. Lo spike 3 l'ha confermato sulle due versioni, anche nella passata delle luci (§10.3).
- **Come si prova il limite**: un JUnit (la rotazione che il renderer del pesante dà alla testa per un beccheggio di 60 gradi verso il basso è quella di 20; per il telaio di oggi resta 60), che chiama il metodo vero del renderer e non solo la funzione del limite (§10.3), e gli scatti dello spike 3 nel client vero. `m4p1_shots.sh` non confronta la testa a 60 e a 20 gradi. Scelta del coordinatore: in terza persona la camera segue il beccheggio, quindi in una sequenza committata i due scatti sono due viste diverse.
- Accovacciato, il pilota resta qualche pixel più in alto del dovuto, come nel telaio di oggi (M3 §10); nel pesante si vede solo senza torso. Accovacciati, senza torso, la finestra mostra il busto del pilota e non la testa; senza torso né elmo la testa del pilota esce in due strisce sottili ai lati della testa del telaio (§10.3).

### 3.3 Ingombro e riquadro (R§5.3)

- **Fattore verticale 2,75** (4,95 / 1,8), uno solo per il riquadro e per gli occhi sulle due versioni: su 1.21.1 `scale` porta anche gli occhi, su 1.20.1 passano dall'aggancio a parte (`frame/SuitSize.java:72-74`, `:80-85`). In piedi 4,95, sotto un soffitto a 5; occhi a 4,455, nella fessura della visiera (4,44-4,57) [stima]. Scelta del progettista: il riquadro segue il modello, alto 4,92 armato, come per il telaio di oggi (2,97 contro 3,09); 1,8 · 3 = 5,4 starebbe mezzo blocco sopra la testa e metterebbe gli occhi a 4,86, in cima all'elmo.
- **Larghezza 0,8**, come il telaio di oggi. Intanto; domanda 4. Passa da un vano largo uno, da una scala a pioli, da una porta e da una botola aperte (M3 §4.8), ma le braccia del pesante, che arrivano a 1,67 dal centro, attraversano i muri. Un riquadro più largo non lo evita: con 1,8 sporgono ancora di 0,77 per lato, e anche il busto con gli spallacci (2,37) è più largo; solo da 3,34 in su le contiene [misurato].
- **Culling.** Chi indossa il pesante: 0,8 per lato, dove il telaio di oggi ha 0,5 (`frame/SuitSize.java:37`); ne servono 0,77 con la tuta girata lungo un asse, la convenzione di oggi [misurato, R§5.3]; all'imbardata peggiore ne servirebbero 0,99, e lì un angolo della tuta può sparire al bordo dello schermo. Il pesante piazzato: 1,3 per lato, cioè 0,8 più 0,5, con la regola del telaio piazzato di oggi, che ha 1,0 (`entity/ExoframeEntity.java:47`); copre anche l'imbardata peggiore, che ne vuole 0,99 [misurato].
- **Telaio piazzato 0,8 x 4,95**: il riquadro della tuta in piedi, così dove lo si piazza ci si entra (M3 §4.8). Su una stazione servono cinque blocchi liberi sopra il piano.
- **Ingresso, uscita, passo fuori, due telai nello stesso punto**: le regole di oggi con il riquadro della corporatura (`frame/FrameEntry.java:139`, `:198`, `:353`; `frame/FramePlacement.java:45`, `:87`). Il passo fuori resta a 1,0 dal centro, perché la larghezza è la stessa.
- **Gradino 1,0**, come oggi (`compat/impl/FrameAttributesImpl.java:51`, `:190`). Scelta del progettista: un gradino più alto farebbe salire al pesante ciò che il telaio di oggi salta, senza che nessuno l'abbia chiesto.
- **Spazi bassi e acqua**: il pesante non passa dove lo spazio è più basso di 5 (4,125 accovacciato), cioè porte, gallerie di miniera, l'interno alto 3 di un portale del Nether della misura minima; a carponi ci finisce solo come ripiego automatico del gioco (M3 §4.8). In acqua respira e cammina sul fondo fino a circa 4,4 di profondità.
- **Portali.** All'uscita da un portale il gioco cerca un posto libero solo per chi è alto e largo al più 4,0 (`PortalShape.findCollisionFreePosition`, su 1.20.1 e 1.21.1 [javap]): il pesante, alto 4,95, esce dove capita. Se il portale d'arrivo non c'è, il gioco lo costruisce della misura minima, con l'interno alto 3 [dedotto]: il pesante ci arriva con il riquadro nell'architrave, il gioco lo mette a carponi, e non ci rientra camminando. Il viaggio è di sola andata finché il giocatore non rifà il portale d'arrivo alto 5, o esce dal telaio e se lo porta via. Lo provano la checklist della 4p-2 (un viaggio di andata e ritorno) e la domanda 4.
- **Un pesante lasciato sotto meno di circa 4,2 blocchi** (alla morte in una caverna, o uscendo accovacciati sotto un soffitto basso) non si svuota, non si raccoglie e non ci si entra senza scavare. Con le fasce del pesante l'elmo si toglie solo cliccando da 4,2 in su, la raccolta vuole il telaio vuoto (`frame/FrameInteractions.java:212-253`), e per entrare servono 4,95 liberi (`frame/FrameEntry.java:139`). Il telaio di oggi ha lo stesso limite sotto 2,2. Scelta del coordinatore: un limite noto, scritto qui e nella checklist della 4p-2, senza un clic speciale.

### 3.4 Occhi, portata, telecamera (R§5.4)

- **Occhi a 4,455**, dal fattore di §3.3. Scelta del progettista: si guarda dalla visiera. Il danno per posizione si sposta da sé e resta giusto: la testa prende i colpi da sorgenti sopra 4,2 (`compat/impl/DamageClassifierImpl.java:30-31`), dove comincia la testa della tuta (4,13; l'elmo, il pezzo, comincia a 4,26 [misurato]).
- **Portata 5,75 sui blocchi e 3,85 sulle entità** per chi indossa il pesante: gli stessi raggi del telaio di oggi, 3,62 sul pavimento e 2,91 in orizzontale da uno zombie [stima, R§5.4]. Intanto; domanda 5. Con la portata del gioco il pesante raggiunge il pavimento solo entro 0,63 blocchi. In piedi non colpisce i bersagli più bassi di circa 0,6 blocchi (4,455 − 3,85), per esempio un coniglio; accovacciato sì, entro circa 2,4 in orizzontale; con una portata sulle entità di circa 4,5 li colpirebbe in piedi come oggi [stima].
  - **Come arriva agli attributi**: un bonus della corporatura, indipendente da energia e pezzi, calcolato con gli effetti del telaio, così la regola di oggi che rimette gli attributi quando gli effetti cambiano lo mette e lo toglie (§8).
  - **1.21.1, i due loader**: modificatori `ADD_VALUE`, +1,25 e +0,85, su `Attributes.BLOCK_INTERACTION_RANGE` ed `ENTITY_INTERACTION_RANGE` [javap], con gli altri modificatori del telaio in `FrameAttributesImpl`. Il server li usa nei suoi controlli (`canInteractWithBlock` e `canInteractWithEntity`, con 1,0 di margine [javap]). In creativa il gioco aggiunge da sé 0,5 sui blocchi e 2 sulle entità [javap].
  - **Forge 1.20.1**: gli stessi su `ForgeMod.BLOCK_REACH` ed `ENTITY_REACH` [javap]. La mira del client li legge nelle patch di Forge a `GameRenderer` (`getBlockReach`, `getEntityReach`) e a `MultiPlayerGameMode` (`getPickRange()` restituisce `getBlockReach()`); i controlli del server nelle patch a `ServerPlayerGameMode` e a `ServerGamePacketListenerImpl` (`canReach`, `canReachRaw`), lette come testo nel jar di sviluppo di Forge 47.4.29.
  - **Fabric 1.20.1**: nessun attributo, e due regole del server sui blocchi che le altre varianti non hanno [javap]. Per rompere e per usare, il centro del blocco entro 6 dagli occhi (`ServerPlayerGameMode.handleBlockBreakAction` e `ServerGamePacketListenerImpl.handleUseItemOn`, con `MAX_INTERACTION_DISTANCE`, 36). Per usare un oggetto su un blocco, anche il centro del blocco a meno di 8 dai piedi (`handleUseItemOn`, la distanza dalla posizione del giocatore confrontata con 64). Forge 1.20.1 le sostituisce con `canReach`, 1.21.1 con `canInteractWithBlock`. La mira del client è fissa (`MultiPlayerGameMode.getPickRange`; 3 sulle entità dentro `GameRenderer.pick`). Quindi un mixin client, in una configurazione dei mixin solo di Fabric, che per chi indossa il pesante:
    - porta la mira a 5,75 sui blocchi e a 3,85 sulle entità;
    - scarta come mancato un blocco il cui centro sta oltre 5,95 dagli occhi in piedi (piedi + 4,455) o dagli occhi accovacciati (piedi + 3,4925), qualunque sia la posa del client, o dagli occhi che il client ha in quel momento (piedi + l'altezza dei suoi occhi: 1,10 a carponi, a nuoto, in volo con le elitre e nell'affondo del tridente), oppure a 8 o più dai piedi; così il client non mira ciò che il server rifiuterebbe, nemmeno quando il server vede un cambio di posa prima del client [stima]. Il terzo punto è una scelta del coordinatore dopo lo spike 2 (§10.2);
    - in creativa lascia la mira del gioco (5 sui blocchi, 6 sulle entità con `hasFarPickRange` [javap]), e tiene solo gli scarti.

    Gli scarti restano anche nel ripiego dello spike 2, la portata del gioco: senza, il pesante mira e si vede rifiutare i blocchi in alto, per esempio un blocco di un muro a due blocchi, da 8 a 9 sopra i piedi, con la faccia a 4,07 dagli occhi e il centro a 8,86 dai piedi [stima]. Sul pavimento si arriva ai blocchi con il centro entro circa 3,3 in orizzontale, contro circa 4,1 sulle altre varianti e con il telaio di oggi [stima]. Scelte del coordinatore: lo scarto a 8 dai piedi, anche nel ripiego, perché il server lo applica in silenzio; un margine sotto il 6, misurato dagli occhi in piedi, perché il server misura dalla sua posa (qui il margine è 0,05 più gli occhi accovacciati: con il solo 6 dagli occhi in piedi un blocco poco sopra gli occhi, a quasi 6, si perderebbe se il server vede il giocatore già accovacciato [stima]); la creativa lasciata com'è.
  - **La confezione del mixin**: la configurazione solo di Fabric la elenca `fabric.mod.json`, mentre Forge legge solo la configurazione di `build.gradle.kts:113` e NeoForge quella di `neoforge.mods.toml`; su 1.21.1 la stessa configurazione esiste vuota. La classe del mixin si toglie dai jar delle altre tre varianti, e la configurazione da quelli di Forge e NeoForge, come oggi le classi della grandezza e i metadati dei loader (`build.gradle.kts:184-197`). Un controllo nuovo di `tools/check_jars.sh`, (e3), la vuole presente ed elencata su 1.20.1-fabric, presente e vuota su 1.21.1-fabric, assente altrove: (e2) guarda solo la configurazione di oggi e non vede la seconda (§10.2). I punti d'aggancio, fissati dallo spike 2 con javap e provati nel client di sviluppo, sono in §10.2. È il solo mixin nuovo: alla fine della 4p-1 il controllo "nessuna modifica ai mixin rispetto a `main`" (`docs/memoria/come-si-fa.md`, "Fine di una parte") ha questa eccezione. Scelta del coordinatore: la classe solo dove il suo bersaglio esiste, e il controllo che lo verifica.
  - **In `docs/compat.md`**: le due regole del server di Fabric 1.20.1 e la politica dei mixin per questo aggancio. La politica resta quella di oggi, `defaultRequire` 1: un'altra mod che riscrive `GameRenderer.pick` ferma il client all'avvio, ed è scritto come incompatibilità nota. Scelta del progettista: la regola del progetto vale anche qui.
  - Scelta del progettista: i numeri sono costanti di `FrameBuild` e non stanno nella config, perché su Fabric 1.20.1 il client li deve conoscere da sé.
- **Telecamera in terza persona**: la distanza del gioco, 4 blocchi dagli occhi (4 · scala su 1.21.1). Intanto; domanda 9. Allungarla vuole un evento su NeoForge e un mixin su Fabric e su Forge 1.20.1 (`ricognizioni/2026-11-13-m3b-grandezza-reale.md`, §7); è fuori dai piani finché il proprietario non la chiede (§5.6).

### 3.5 Braccio in prima persona e oggetto in mano (R§5.5)

- **Il palmo** del pesante ha il centro a 2,125 px in fuori, 8,875 lungo il braccio e −0,125 in z dal perno [misurato]; `FirstPersonArmTest` confronta anche z (oggi 0), quindi la terna del pesante porta z −0,125. Il test della mano taglia a y ≤ 14,25 invece di 11,25 (`test:client/PilotPoseTest.java:140`, `:161`).
- **Grandezza e posto del braccio**: il metodo di M3 §13, con i suoi criteri (a), (b) e (c); (b) comprende il rettangolo dell'HUD della mano (M4 §5.12, come dice `client/FirstPersonArm.java:41-74`). Candidati K: 3,0 (la scala del pesante), 1,9 e 1,3 (il K di oggi). 1,9 dà un braccio grande a schermo come quello di oggi: il palmo del pesante sta a 9,13 px dal perno, quello di oggi a 13,49, e 1,3 · 13,49 / 9,13 ≈ 1,9 [stima]. Se nessuno passa con il palmo sul centro della mano di base, il secondo giro dello spostamento, a mezzo pixel, al più 8. Scelta del progettista sul metodo; il valore lo sceglie chi coordina guardando gli scatti dello spike 4, e si scrive qui. Se nessun K passa nemmeno con lo spostamento: 1,0 senza spostamento, e decide chi coordina (M3 §13). **Scelto: K 1,3 senza spostamento**, l'unico che passa al primo giro (§10.4); 1,9 non passa (b), e il metodo non fa il secondo giro quando un K passa al primo. Il braccio è circa metà di quello di oggi: intanto; domanda 11.
- **L'impugnatura** si ricava dalla geometria del pacchetto prima del piano della 4p-1, nello spike 4 e senza client (§5.4). Il valore del pacchetto, 1,125 in fuori e 0 lungo il braccio [pacchetto], che il pacchetto stesso dà "da confermare", non regge: il punto del gioco base così spostato cade fuori dai 12 cubi della mano, a (−7,125; 12; −2) per il braccio destro, in x nello spazio di 0,25 fra due colonne di dita e in z mezzo pixel davanti alle dita [misurato]. Serve una x su una colonna di dita e uno spostamento in z di circa +0,5..+1 (oggi z è 0). La terna scelta si scrive qui e in §2.5, e la mano del segnaposto ha gli stessi cubi di quella vera (§4.5), così la stessa prova vale sui due. **Ricavata dallo spike 4: 0,75 in fuori, 0 lungo il braccio, +0,75 in z** (§10.4).
- **L'oggetto in mano** è ingrandito di S = 3: un oggetto in mano è tre volte il suo, come oggi è 1,65 volte. Scelta del progettista: è la regola di M3 §4.7, l'oggetto cresce con la mano della tuta; una regola diversa per una corporatura separerebbe le due tute. Il proprietario lo guarda nella checklist.
- `PilotPose.handShiftPx` usa S e il sollevamento della corporatura della vista (`client/PilotPose.java:95-98`).

### 3.6 Sagoma dell'HUD (R§5.6)

**La stessa per le due corporature.** Scelta del progettista: è una figura stilizzata dei sei pezzi, non il disegno di una delle due tute (`client/HudLayout.java:94-107`), ed è approvata dal 27/11; una sagoma del pesante sarebbe grafica nuova, con le sue anteprime.

### 3.7 Anteprima della stazione e clic sul telaio piazzato (R§5.7)

- **Anteprima**: 22 pixel dell'interfaccia per blocco per il pesante, 32 per il telaio di oggi (`client/SuitPreview.java:25`), nello stesso ritaglio di 92x116 con 6 pixel sotto i piedi (`client/StationLayout.java:84`). Il pesante armato vi sta alto 108,3 pixel, largo 74 di fronte e al più 83 girandolo; sopra l'elmo ne restano 1,7 [stima]. Scelta del progettista: 22 è il valore più alto con cui ci sta (R§5.7); il telaio di oggi resta a 32, perché le soglie di `tools/client/m4a_shots.sh` sono misurate lì (`MAGENTA_MIN`, riga 235). Lo prova lo spike 5.
- **Clic**: per il pesante le gambe fino a 2,1 dai piedi (l'anca è a 2,11) e la testa da 4,2 (la testa della tuta comincia a 4,13, l'elmo a 4,26); il lato del braccio resta oltre 0,25 dal centro, perché il riquadro è largo 0,8 come oggi (`core/frame/ClickZones.java:15-19`). Scelta del progettista: misure del modello (R§5.7). Le fasce del pesante arrivano con la 4p-2; fino ad allora un pesante piazzato si clicca con quelle di oggi (§6).

### 3.8 Come si ottiene: ricetta, livello, energia, armatura, materiale di riparazione (R§5.8)

- **I pezzi sono quelli di oggi** (la strada A di R§5.8): ogni pezzo va su tutti e due i telai, e la forma la dà la geometria del telaio. Nessun oggetto pezzo e nessun livello nuovi. La riparazione alla stazione resta per livello del pezzo, quindi il Rottame si ripara con il ferro anche sul pesante; il kit ripara ogni livello, come oggi (M4 §19.4, scelta 11). Intanto; domanda 7.
- **L'oggetto** `heavy_exoframe` si fabbrica al banco da lavoro con `BCB` / `BRB` / `B_B`: `B` blocco di ferro (simbolo nuovo in `tools/gen_data.py`), `C` lingotto di rame, `R` blocco di redstone; sei blocchi di ferro, un lingotto di rame, un blocco di redstone. È la forma del telaio di oggi (`ICI` / `IRI` / `I_I`) con i blocchi al posto dei lingotti. Categoria `equipment`, sbloccata come le altre. Intanto; domanda 7.
- **Energia, consumi, protezione, penalità di velocità, caduta**: quelli del telaio di oggi, con la stessa cella. Intanto; domanda 8.
- Un pesante raccolto torna come Heavy Exoframe, con proprietario, `unlocked` e `reinforced` come oggi (M4 §5.11).

### 3.9 Atlante e cubi ruotati (R§5.9)

- **Atlante 1024**, come nel pacchetto. Scelta del progettista: a 1024 un texel del pesante a scala 3 vale 0,044 blocchi, quasi quanto uno del telaio di oggi, 0,048 [stima]; a 512 sarebbe grosso il doppio, e i fori degli spallacci e le lamelle degli stinchi si fonderebbero [pacchetto, R§1.3]. L'aspetto che il proprietario ha visto è a 1024. La regola della dimensione dell'atlante di `ExoframeGeometryTest` (512, `:400-401`) diventa per corporatura; `GlowMaskTest` vuole solo che maschera e atlante abbiano la stessa grandezza, e diventa per corporatura nei suoi due percorsi.
- **I cubi ruotati restano** (116, di cui 20 nel telaio), ognuno su un asse con il suo perno; nessun osso ruotato. Scelta del progettista: sono la forma del pacchetto, e GeckoLib legge `rotation` e `pivot` dei cubi nelle due versioni, con la stessa matematica [javap, R§1.2]. Lo spike 1 l'ha confermato nel client vero (§10.1). Il test della geometria li ammette solo nel pesante.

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
4. **L'ingombro**. Intanto 0,8 x 4,95: il pesante passa da un vano largo uno e da una scala a pioli, non dove è più basso di 5 (porte, gallerie di miniera), e le sue braccia, fino a 1,67 dal centro, attraversano i muri. Un riquadro più largo non lo evita: con 1,8 le braccia sporgono ancora di 0,77 per lato, e solo da 3,34 in su restano dentro, ma allora il pesante non passa da nessun vano più stretto di 3,34. I portali del Nether: all'uscita il gioco cerca un posto libero solo per chi è alto al più 4, e un portale d'arrivo nuovo nasce della misura minima, alto 3, dove il pesante arriva a carponi e da cui non riparte camminando; finché non lo rifai alto 5 il viaggio è di sola andata. Le alternative: largo 1,8 o largo 3,34, con quei costi.
5. **La portata**. Intanto 5,75 sui blocchi e 3,85 sulle entità, cioè gli stessi raggi del telaio di oggi sul pavimento e su uno zombie. In piedi il pesante non colpisce i bersagli più bassi di circa 0,6 blocchi, per esempio un coniglio: deve accovacciarsi; per colpirli in piedi come oggi la portata sulle entità salirebbe a circa 4,5. Su Fabric 1.20.1 il cerchio sul pavimento è un po' più piccolo (blocchi entro circa 3,3 invece di 4,1) e non si usano oggetti su blocchi con il centro a 8 o più dai piedi, per le regole del server. L'alternativa: la portata del gioco, 4,5 e 3, con il pavimento attorno quasi tutto fuori portata.
6. **Il pilota dalla finestra**. Intanto si vede dalla finestra quando manca il torso, e camminando le sue braccia attraversano il telaio. Le alternative: sempre nascosto nel pesante, oppure fermo ai comandi (un aggancio nuovo).
7. **Come si ottiene**. Intanto l'oggetto "Heavy Exoframe" al banco da lavoro, `BCB` / `BRB` / `B_B` (sei blocchi di ferro, un lingotto di rame, un blocco di redstone), e i pezzi sono quelli di oggi, buoni per tutti e due i telai. Le alternative: un potenziamento del telaio di oggi; pezzi suoi, cioè un livello nuovo.
8. **Quanto vale**. Intanto come il telaio di oggi: stessa cella, stessi consumi, la protezione dei pezzi, la stessa penalità di velocità. L'alternativa: più protezione, più consumi, più lento, con i numeri che vuoi.
9. **La telecamera in terza persona**. Intanto la distanza del gioco, 4 blocchi dagli occhi: la tuta riempie lo schermo. L'alternativa: più lontana per il pesante, con un aggancio per loader, che si progetta se la chiedi.
10. **La fonte del servizio esterno**. Intanto nulla nei file della mod; prima della pubblicazione si verifica se il suo piano chiede di citarla, e dove.
11. **Il braccio in prima persona** (dallo spike 4, §10.4). Intanto K 1,3 senza spostamento: il pugno intero e un tratto di avambraccio in basso dal lato della mano, accanto alla barra degli oggetti, con circa metà dell'area del braccio del telaio di oggi. L'alternativa: più grande, K 1,9 con il palmo spostato di circa 2 pixel per non coprire la barra [stima], da misurare con un nuovo giro nel client se lo vuoi.

## 4. L'arte

### 4.1 La strada (R§4.3)

- **(a)** Tenere il generatore del pacchetto (`pacchetto:strumenti/genera.py`) come generatore a parte negli strumenti della mod, ripulito, con i suoi controlli, e committare i file che produce.
- **(b)** Portarlo in `tools/art/` come secondo design: rotazioni in `exo.Box` e nell'esportazione, controllo del pilota per corporatura, un'uscita per corporatura, i materiali. È il lavoro più grande, e con la pittura di `tools/art/paint.py` l'aspetto diventerebbe quello del Rottame, non quello che il proprietario ha visto.
- **(c)** Committare i file del pacchetto come asset fissi, con il generatore fuori dal repository. Va contro la regola "la grafica è generata da script, che la CI rigenera identica" (M3 §3), e per la cella accesa servirebbe comunque un generatore.

Scelta del progettista: **(a)**, perché tiene l'aspetto del pacchetto e mette il pesante sotto le regole dell'altra grafica (rigenerato dalla CI, PNG senza metadati, controlli con prove negative). Il costo è la pulizia, che è il primo compito della 4p-3, dopo il controllo dell'impronta del pacchetto (§4.6) e prima di eseguire qualunque cosa:

1. Il generatore si legge tutto prima di eseguirlo: è dato non fidato, e scrive nella cartella sopra `strumenti/`. Nel repository scrive solo dove gli si dice, come `tools/art/build.py --out`.
2. Via ogni nome di terzi (11 righe nel generatore, 4 nel controllo delle giunzioni [misurato, R§1.5]), la costante della cartella esclusa (`ORIG`, mai usata) e ogni commento che dice a che cosa somiglia una parte; identificatori e messaggi in inglese, come il resto del codice.
3. **Gli smussi** (le funzioni che tagliano gli spigoli dei cubi). Nessun codice di terzi si va a prendere per confrontarlo. Chi esegue legge le funzioni degli smussi: se sembrano scritte dal pacchetto, come esso dice di averle rifatte dalle note [pacchetto], le tiene e lo scrive nel suo rapporto; se una va riscritta da zero, prendendone solo l'idea, e la geometria che ne esce non è più quella del pacchetto, decide il cancello della 4p-3 (§6.3).
4. Le PNG con lo scrittore della mod (zlib di Python, solo IHDR, IDAT, IEND), non con Pillow, che la CI non installa (`.github/workflows/build.yml:34`).
5. **Il caso.** La pittura del pacchetto prende tutti i numeri casuali da un solo generatore di numpy (`pacchetto:strumenti/genera.py:1779`), contro la regola di `tools/art` (`tools/art/README.md:51-58`). Il generatore ripulito si esegue prima con la cella spenta e si confronta con l'atlante del pacchetto texel per texel. Se è identico, con il numpy fissato da `tools/art/requirements.txt`, il flusso resta: un'eccezione scritta nel README, con la ragione (l'aspetto resta quello del pacchetto, ed è provato). Se no, il rumore viene dal generatore della mod con un seme per faccia (la regola di `tools/art`), e il confronto con l'atlante del pacchetto diventa per zona (media e dispersione dei colori entro una tolleranza che fissa il piano) più le anteprime affiancate (§4.2).
6. **La cella accesa tiene le estrazioni del generatore comune.** Nel pacchetto le 84 estrazioni della faccia della cella avvengono con la cella accesa e con la cella spenta, prima della scelta del colore (`pacchetto:strumenti/genera.py:1728-1737`): accenderla cambia solo la formula del colore e lascia identiche tutte le altre facce, e così deve restare. Un generatore a parte per la cella sposterebbe il flusso comune di ogni faccia dopo di lei e del passaggio dell'usura, e romperebbe il confronto del punto 5 [misurato]. Con il ripiego del seme per faccia la regola non cambia nulla.
7. **I controlli**: le ossa contro `geo/exoframe.geo.json` della mod (nomi, genitori, perni, ordine), non contro la cartella esclusa. Del controllo delle giunzioni del pacchetto si riscrive ciò che serve: il pilota libero da fermo a S 3 con il sollevamento di 36 e i margini della mod (0,5 dalla testa, 0,25 da busto e braccia), chiuso da ogni lato con il torso montato; nessuna faccia sovrapposta, anche fra cubi ruotati; la griglia dei quarti per i cubi dritti; il telaio tutto collegato. Ognuno con la sua prova negativa, come `tools/art/selftest.py`.
8. Le opzioni fisse: atlante 1024, rotazioni, occhi accesi, cella accesa. Restano opzioni solo per le anteprime delle alternative delle domande 1 e 2.

### 4.2 Che cosa entra nel repository

- Il generatore e i suoi controlli in una cartella sua sotto `tools/art/` (il nome lo sceglie il piano), con una sezione in `tools/art/README.md`.
- Le sue uscite in `src/main/resources/assets/redstone_exoframes/`: `geo/exoframe_heavy.geo.json`, `textures/entity/exoframe_heavy.png` (1024x1024) e `textures/entity/exoframe_heavy_glowmask.png`.
- Un passo di `tools/check_art.sh`: rigenera in una cartella temporanea e confronta, i JSON byte per byte, le PNG per blocchi, IHDR e pixel (`tools/art/compare_png.py`).
- Dalla 4p-3, un altro passo di `tools/check_art.sh`: l'elenco dei nomi di `docs/memoria/regole.md` ("Cosa non scrivere") cercato nella cartella del generatore e in `src/main/resources`, che non deve trovare nulla. Scelta del coordinatore: oggi nessun controllo automatico cerca quei nomi fuori da `docs/memoria`, e la pulizia del punto 2 di §4.1 è fatta a mano.
- Prima che le uscite sostituiscano il segnaposto: anteprime fatte con il visore della mod (`tools/art/preview/shot.js`) dalle uscite del generatore, con le stesse viste dell'11/12, accanto a quelle dell'11/12, per chi coordina; se la forma o l'aspetto differiscono oltre il rumore, vanno al proprietario, che decide (§6.3). Nel repository solo se servono al proprietario, in `docs/superpowers/specs/anteprime/<data>-pesante-<n>/`.
- Una sezione del pesante in `docs/arte/README.md` (misure, colori, luci).

### 4.3 Che cosa non entra mai

- `pacchetto:strumenti/originali/` (9 file) e ogni cosa che ne derivi.
- Le 8 anteprime del pacchetto con materiale di terzi e i cinque script di confronto di `pacchetto:strumenti/anteprima/` (leggono le tavole escluse); la copia della libreria 3D del visore del pacchetto (il visore della mod la prende da npm, `tools/art/README.md:323`).
- I testi del pacchetto: `LEGGIMI.txt`, le quattro note di progetto e tre piani su quattro hanno nomi di terzi; le note per la mod non ne hanno, ma portano l'identificativo del proprietario.
- I file del pacchetto così come sono (`.geo.json`, atlanti, maschera, anteprime tinte): nel repository c'è solo ciò che scrive il generatore.
- Ogni nome di terzi o del servizio esterno, in file, percorsi, identificatori, commenti e messaggi di commit; i nomi dei file del pacchetto che contengono il nome del servizio.

### 4.4 La cella accesa

Nel generatore, la cella è un cubo dell'osso `frameBody` (x ±1,75, y 17,5-19, z 2,75-3,0), in un alloggio scuro dietro tre lamelle per lato (R§4.2). Con la cella accesa la sua faccia dietro (UV (357, 25), 14x6 texel a 1024) si dipinge (150 + 100t, 18 + 62t, 12 + 26t), con t fatto di una parte casuale, presa dal generatore comune come con la cella spenta (§4.1, punto 6), e di una sfumatura più chiara al centro; gli stessi texel si accendono nella maschera con gli stessi colori: 44 + 84 = 128 texel accesi, e le regole di `GlowMaskTest` valgono ancora. Si vede da dietro, attraverso le aperture del nucleo e della corazza del torso: con il telaio nudo e con il torso montato. Se il proprietario la vuole più grande (domanda 1), cambiano nel generatore il cubo della cella e le lamelle, con anteprime nuove.

### 4.5 Il segnaposto, fino al sì

Finché il proprietario non dice sì, il pesante si disegna con un **segnaposto**: scatole a tinte piatte, non la sua grafica. Lo scrive uno script del repository (in `tools/gen_placeholders.py` o accanto al generatore: lo sceglie il piano), lo controlla `tools/check_art.sh`, e va negli stessi tre file che la 4p-3 sostituisce. Le sue misure sono le costanti qui sotto, prese dal pacchetto letto come dati [misurato, con la matematica di GeckoLib di `tools/art/preview/geo.js`; uguali con il verso opposto delle rotazioni]: la 4p-1, la 4p-2 e la CI non leggono mai il pacchetto. Coordinate del file `.geo.json`, in pixel del modello; il lato sinistro è lo specchio in x del destro.

**Ossa e ingombri.** Le 86 ossa della mod, con i suoi nomi, genitori, perni e ordine: perni (0, 24, 0) per testa e busto, (−5, 22, 0) e (5, 22, 0) per le braccia, (−2, 12, 0) e (2, 12, 0) per le gambe; ogni osso figlio ha il perno del padre; nessuna rotazione. Le ossa di primo livello (`armor<Parte>`) non hanno cubi. Gli ingombri, con le rotazioni del pacchetto applicate; i quattro stati di un pezzo hanno gli stessi:

| Osso | Cubi (ruotati) | x | y | z |
|---|---|---|---|---|
| `frameHead` | 2 (0) | −1,25..1,25 | 23,5..26,75 | −2..0,25 |
| `frameBody` | 113 (4) | −5,25..5,25 | 13,5..26 | −4..4,75 |
| `frameRightArm` | 34 (4) | −9,5..−3,547 | 10,75..23,5 | −3,625..2,75 |
| `frameRightLeg` | 37 (4) | −6,25..−0,75 | 0..15 | −3,5..2 |
| `pieceHelmet_s<k>_p1` | 12 (2) | −1,75..1,75 | 24,25..28 | −3..1 |
| `pieceHelmet_s<k>_p2` | 35 (6) | −1,5..1,5 | 24,25..27,75 | −2,5..0,5 |
| `pieceHelmet_s<k>_n` | 6 (0) | −1,5..1,5 | 25,25..26 | −2,25..−2 |
| `pieceTorso_s<k>_p1` | 71 (0) | −4,5..4,5 | 13..24 | −5..4,25 |
| `pieceTorso_s<k>_p2` | 26 (6) | −6,75..6,75 | 15..25,311 | −5..4,75 |
| `pieceTorso_s<k>_n` | 1 (0) | −2..2 | 24..24,25 | −3..1,25 |
| `pieceRightArm_s<k>_p1` | 22 (0) | −8,5..−4,75 | 14,25..23,25 | −2,5..2,5 |
| `pieceRightArm_s<k>_p2` | 7 (0) | −9,5..−5 | 12,75..20 | −2,25..2,25 |
| `pieceRightArm_s<k>_n` | 2 (0) | −9,5..−7 | 14,75..15,5 | −2,75..−1,75 |
| `pieceRightLeg_s<k>_p1` | 32 (0) | −5,5..−1 | 1,25..15 | −3,25..2,25 |
| `pieceRightLeg_s<k>_p2` | 20 (5) | −5,25..−1,25 | 0..9,862 | −5..3,75 |
| `pieceRightLeg_s<k>_n` | 0 | — | — | — |
| `pieceTorso_decal` | 1 (0) | −2,5..−0,5 | 20,25..22,25 | −5,25..−5 |
| `pieceLeftArm_decal` | 1 (0) | 8..8,25 | 20,25..22,5 | −1,5..0,75 |

Ingombri di tutto il modello: armato, senza decalcomanie, x −9,5..9,5, y 0..28, z −5..4,75 (con le decalcomanie z da −5,25); telaio nudo x −9,5..9,5, y 0..26,75, z −4..4,75. Letto senza le sue rotazioni, un cuneo di un piede scenderebbe a y −0,82.

**Le scatole del segnaposto**, per ogni osso, stanno dentro il suo ingombro e ne toccano i bordi, così grandezza, ritaglio dell'anteprima e culling sono quelli veri. Un'eccezione, dal cancello della 4p-1 (17/12): in quattro piani una faccia di una scatola `p2` sta sullo stesso piano di quella di un altro osso disegnato insieme e la copre in parte (il davanti del torso con `p1`, il dietro del busto con `frameBody`, il fianco esterno del braccio e la suola della gamba con il telaio); lì quella faccia di `p2` rientra di 0,05 px. Senza, nel client vero le due facce si contendono la profondità e si vedono a strisce; i bordi esterni del modello restano gli stessi, perché l'altro osso li tocca. Restano sullo stesso piano due coppie piccole, che nel cancello non si vedono a strisce: le pareti del tunnel della cella fra `frameBody`, `p1` e `p2` (da 2 a 6 px² per coppia, dentro l'incavo dietro la cella; rientrare le sole facce di `p2` non basterebbe) e 0,75 px² per braccio a x ±9,5 contro il telaio. Le guarda la checklist PC della 4p-1; il segnaposto intero segue la stessa regola. In più:

- **la mano** di ogni braccio sono i 12 cubi della mano del pacchetto, dritti, così il palmo, le dita e l'impugnatura dello spike 4 cadono dove cadono nella geometria vera (braccio destro): quattro colonne di dita, x −8,5..−8, −7,75..−7,25, −7..−6,5 e −6,25..−5,75, con le punte a y 10,75..11,75, z −1,25..0,5 e le basi a y 11,75..12,5, z −1,5..0,25; il pollice, x −6,5..−6, a y 11,25..11,75, z −2..−1,5 e a y 11,75..13,25, z −2,25..−1,5; il palmo, x −8,5..−5,75, y 12,5..13,75, z −1,5..1,25, con il centro in (−7,125; 13,125; −0,125); il polso, x −8,5..−6, y 13,75..14, z −1,75..1,75;
- **l'avambraccio**, fino a y 17,75, non è più largo di quello vero, così il braccio in prima persona non è più grosso: il telaio in x −8,25..−6,25 e z −1,5..1,5, i pezzi in x −9,5..−5,75 e z −2,75..2; sopra, il braccio del telaio sta nel suo ingombro;
- **l'abitacolo**, x ±2,75, y 15,75..23, z ±1,5, è vuoto, e davanti a lui `frameBody` è aperto nella **finestra**, x ±2,25, y 16,5..22,5, z da −4 a −1,5; nel pacchetto la attraversano solo due sbarre e due montanti, che il segnaposto non ha. Il pezzo del torso la chiude;
- **la cella**: il cubo di `frameBody` x ±1,75, y 17,5..19, z 2,75..3, con la faccia dietro a UV (357, 25), 14x6, accesa nella maschera, perché lo strato delle luci del pesante abbia qualcosa da accendere;
- zone `p1` e `p2` grigio chiaro, `n` grigio scuro; atlante 1024; i quattro stati di un pezzo con le stesse scatole; le braccia e le gambe sinistre lo specchio delle destre.

Così la 4p-1 e la 4p-2 usano già i numeri finali (scala, sollevamento, palmo, impugnatura, anteprima, clic), e la 4p-3 cambia solo i tre file e gli scatti di riferimento. Un segnaposto non aspetta il sì, come i segnaposto di M3 e M4.

### 4.6 L'identità del pacchetto

Il pacchetto vive solo nel contenitore della sessione: nel blocco appunti (`<scratchpad>/upload-pesante/`) e fra i caricamenti. Lo riconoscono queste impronte [misurato]:

- lo zip: SHA-256 `c2f5bf1d8b32d56f970f4902de8511369c8cb1ea4b6f83e1822a792a862f19ef`, 10 189 529 byte;
- l'estratto: 54 file; l'elenco ordinato delle loro SHA-256, fatto da dentro `<scratchpad>/upload-pesante/estratto/` con `find . -type f | LC_ALL=C sort | xargs sha256sum`, ha la SHA-256 `ba79dc9b39f82083068d4cc8bc98d7c4a23800c5558f5b9417aedf785f938ab2`.

Gli spike (§5) e la 4p-3 usano il pacchetto solo se le impronte coincidono. In un contenitore nuovo il proprietario lo carica di nuovo, e si rifanno le impronte prima di usarlo. La 4p-1 e la 4p-2 non ne hanno bisogno (§4.5). Scelta del coordinatore: con le impronte un nuovo caricamento si riconosce, e le misure che servono prima della 4p-3 stanno nel repository.

## 5. Gli spike nel client vero

Regole comuni: prima del piano della 4p-1; usa-e-getta, in un clone nel blocco appunti fatto da `main` dopo l'unione della 4b-1 (un solo scrittore per checkout, `docs/memoria/regole.md:109`), mai committati né pushati (`regole.md:103`); un client alla volta; `EXO_ACCEPT_EULA=true`; scatti e log restano nel blocco appunti. Possono usare i file del pacchetto (geometria, atlante e maschera, con la cella ridipinta come per le anteprime), se le impronte di §4.6 coincidono, perché nulla si committa. I risultati (numeri, valori scelti, che cosa è fallito) si scrivono in §10, con un commit. Ordine: 1, poi 3, 4 e 5 sullo stesso albero; il 2 a sé. Lo spike 6 è fuori dai piani (§5.6). Il controllo negativo dice ogni volta che la prova sa vedere il difetto che cerca.

### 5.1 Spike 1: il modello del pesante disegnato da GeckoLib

- **Domanda.** GeckoLib 4.8.4 e 4.9.3 disegnano la geometria del pacchetto (atlante 1024, 116 cubi ruotati su un asse con il loro perno) come la disegna il visore della mod, e lo strato delle luci accende esattamente i texel della maschera, anche sui cubi ruotati?
- **Prova.** Al posto dei tre file di oggi quelli del pacchetto, con la cella accesa; S 3 e sollevamento 36. Le viste di fronte, dietro, di lato e di tre quarti si fanno su un telaio piazzato con `debug place scrap` e `debug place bare` (la tuta indossata dà solo il dietro e il davanti), di giorno e nella scatola di pietra chiusa (come M4 §16). Il visore della mod ha solo una camera ortografica, il gioco una prospettica: il confronto si fa con una copia del visore nel clone, con la camera prospettica del gioco e la sua posa, oppure con scatti da lontano con il campo visivo più stretto e le sagome normalizzate. Si confrontano la sagoma (i pixel che non sono sfondo) e i riquadri dei cubi ruotati (pistoni, spallacci), e di notte i pixel accesi stanno solo dove la maschera è accesa.
- **Controllo negativo.** Una copia della geometria con l'angolo di un cubo ruotato cambiato di segno deve far fallire il confronto; su `main`, `m4d_shots.sh` passa sulle stesse varianti.
- **Varianti.** 1.20.1-forge (GeckoLib 4.8.4) e 1.21.1-neoforge (4.9.3); le altre due solo l'avvio e uno scatto.
- **Passa se** i confronti tengono sulle due varianti, la cella accesa si vede da dietro al buio e i log sono puliti.
- **Se fallisce.** Rotazioni sbagliate su una versione: tutti i cubi dritti (618, con pistoni e smussi a gradini [pacchetto]) per tutte le varianti; l'aspetto cambia, quindi anteprime nuove al proprietario prima della 4p-3. Luci sbagliate sui soli cubi ruotati: il generatore tiene i texel accesi fuori dai cubi ruotati. L'atlante 1024 non disegnato: 512, con anteprime nuove.

### 5.2 Spike 2: ingombro, occhi e portata

- **Domanda.** Con il fattore 2,75 (0,8 x 4,95, occhi a 4,455) client e server sono d'accordo sulle quattro varianti, e la portata cresciuta funziona: gli attributi su 1.21.1 e su Forge 1.20.1, il mixin della configurazione solo di Fabric su 1.20.1-fabric, con la mira a 5,75 e 3,85 e i due scarti di §3.4? Il server accetta ogni blocco che il client mira, e ogni bersaglio che colpisce?
- **Prova.** In sopravvivenza: in creativa la mira è un'altra (§3.4). `SuitSize` con il fattore 2,75 per tutti (nello spike il telaio di oggi prende la grandezza del pesante), più modificatori e mixin mentre si indossa. I posti, con le distanze [stima]:
  - un soffitto a 5 e lo stesso soffitto sopra un pavimento di tappeti (luce 4,9375, sotto 4,95); una stanza alta 2;
  - blocchi del pavimento con il centro a 3,3, 3,6 e 4,2 blocchi in orizzontale dagli occhi: la faccia del primo a 5,26 dagli occhi e il centro a 5,95; del secondo a 5,43 e 6,12; il terzo a 5,79 (distanze sbagliate: il centro del primo sta a 5,953, oltre lo scarto; il percorso fatto, con tre blocchi in questi tre ruoli, è in §10.2);
  - un bersaglio alto: un blocco di un muro a due blocchi, con il centro fra 8 e 9 sopra i piedi (la faccia a 4,07 dagli occhi, il centro a 8,86 dai piedi), contro cui posare un blocco, e un pulsante alla stessa altezza;
  - un bersaglio basso: un coniglio senza IA, alto 0,5 (in un mondo pacifico un animale resta), e un supporto per armature con il bordo a 2,8 blocchi in orizzontale (a 3,7 dagli occhi).

  Si rompe tenendo premuto un tasto assegnato nelle opzioni (o con blocchi che si rompono al primo colpo), si posano blocchi, si premono pulsanti, si colpiscono i bersagli, in piedi e accovacciati. L'esito si legge sul server, non sullo schermo: dopo ogni azione lo stato del blocco dalla console del server dedicato (`execute if block …`, con RCON) e quello del bersaglio. Un rifiuto per distanza il server non lo scrive nel log, su nessuna variante [javap].
- **Controllo negativo**, dalla parte del server: su Fabric 1.20.1, con gli scarti spenti, il blocco del pavimento a 3,6 e il bersaglio alto si mirano, il server li rimette o li ignora, e la prova deve segnalarlo; e senza modificatori né mixin né il blocco a 3,3 né il supporto si mirano, sulle quattro varianti.
- **Varianti.** Tutte e quattro: Fabric 1.20.1 è la sola con il mixin, Forge 1.20.1 ha il suo attributo.
- **Passa se** si cammina in piedi sotto il soffitto a 5 e solo accovacciati sotto quello sopra i tappeti; `debug wear` nella stanza alta 2 mette il giocatore a carponi, il ripiego del gioco (M3 §4.8); nessun salto indietro; secondo il server, il blocco a 3,3 si rompe e si posa dappertutto; quello a 3,6 non si mira su Fabric 1.20.1 e si rompe sulle altre tre; quello a 4,2 non si mira da nessuna parte; il bersaglio alto si usa sulle altre tre e su Fabric 1.20.1 non si mira; il coniglio non si colpisce in piedi e si colpisce accovacciati; il supporto si colpisce in piedi; la configurazione solo di Fabric non è nei jar di Forge e NeoForge.
- **Se fallisce.** La portata sull'aggancio di Fabric 1.20.1: lì il pesante tiene la portata del gioco, con gli scarti, che servono anche senza la portata cresciuta; il limite si scrive in `docs/compat.md` e nella checklist, e le altre varianti vanno avanti. Riquadro e occhi in disaccordo: decide chi coordina.

### 5.3 Spike 3: il pilota nell'abitacolo e la testa della tuta

- **Domanda.** Con S 3, il sollevamento di 36 e la regola del pesante, il pilota non si vede mai con il torso montato (camminando, accovacciato, da ogni direzione) e si vede dalla finestra senza torso? Il limite di 20 gradi della testa, fatto ridefinendo `applyBaseTransformations`, tiene il collo fuori dall'abitacolo senza toccare il telaio di oggi?
- **Prova.** Sull'albero dello spike 1, con la regola del pesante e il limite. Con il torso: gli scatti con il pilota disegnato e con il pilota spento (un interruttore dello spike) devono essere identici; da davanti, da dietro, e dall'alto e dal basso con il beccheggio (la regola rende uguali i fianchi). Per la testa: un interruttore dello spike dà alla testa della tuta un beccheggio diverso da quello della camera; con la camera a 20 gradi, la testa con 60 e la testa con 20 danno la stessa zona della testa.
- **Controllo negativo.** Con la regola di oggi, il telaio nudo con il solo elmo mostra dalla finestra un pilota senza testa, e la prova lo trova (il solo elmo: `debug place scrap`, gli altri cinque pezzi tolti accovacciati a mano vuota, la cella resta, poi si entra); con il limite spento la testa a 60 differisce da quella a 20; su `main`, `m3a_shots.sh` e `m3b_shots.sh` passano.
- **Varianti.** 1.20.1-forge e 1.21.1-neoforge.
- **Passa se** le due uguaglianze tengono sulle due varianti e i log sono puliti.
- **Se fallisce.** Il pilota si vede con il torso da qualche lato: nel pesante si nasconde sempre (domanda 6 con il valore cambiato). Il limite non tiene, perché GeckoLib riscrive la rotazione dopo: lo si mette sulla copia della posa del modello di base prima del disegno, oppure la testa scende di un quarto del beccheggio.

### 5.4 Spike 4: il braccio in prima persona e l'oggetto in mano

- **Domanda.** Quale impugnatura mette l'oggetto nel pugno del pesante? Quale K, fra 3,0, 1,9 e 1,3, con lo spostamento del secondo giro se serve, soddisfa i criteri di M3 §13 per il braccio del pesante?
- **Prova.**
  - Per primo, senza client: l'impugnatura si ricava dalla geometria del pacchetto con la regola di `PilotPoseTest` (il punto d'impugnatura dentro un cubo della mano, `test:client/PilotPoseTest.java:124-138`): una x su una colonna di dita e uno spostamento in z (§3.5). La terna va in §3.5 e in §2.5.
  - Poi, sull'albero dello spike 1, con il palmo e l'impugnatura del pesante: `tools/client/arm_measure.sh sagoma` per ogni candidato, a riposo, a 960x540 con la scala 2, con i sei pezzi e con il telaio nudo; spada e piccone in mano in terza persona, da dietro, da davanti e nella vista di tre quarti che il gioco dà quando il corpo resta indietro rispetto alla testa.
- **Controllo negativo.** Il braccio del telaio di oggi, con le costanti di oggi, ridà le misure della 3d (copertura 8,77 %, riquadro 286x205+674+335): su `main`, o sullo stesso albero con un interruttore che rimette i file di oggi.
- **Varianti.** La misura su 1.21.1-neoforge, come nella 3d; il valore scelto sulle altre tre, che devono dare le stesse misure al pixel.
- **Passa se** almeno un candidato soddisfa (a), (b) e (c): sceglie chi coordina guardando gli scatti, e il valore si scrive qui con le misure. L'oggetto sta nel pugno nelle tre viste.
- **Se fallisce.** Nessun K passa nemmeno con lo spostamento: 1,0 senza spostamento, e decide chi coordina (M3 §13). L'oggetto fuori dal pugno: l'impugnatura si rimisura sulla geometria.

### 5.5 Spike 5: l'anteprima della stazione a 22 pixel per blocco

- **Domanda.** Il pesante sta nel ritaglio di 92x116 a 22 pixel per blocco a ogni angolo, e il telaio di oggi resta com'è a 32?
- **Prova.** Sull'albero dello spike 1 (dove ogni tuta è il pesante), l'anteprima a 22; la schermata aperta su un pesante armato, scatti a 0, 45, 90, 135 e 180 gradi, girandolo con il trascinamento.
- **Controllo negativo.** A 32 il pesante esce dal ritaglio, e la prova lo vede (pixel della tuta sul bordo alto); su `main`, `m4a_shots.sh` passa com'è.
- **Varianti.** 1.20.1-forge e 1.21.1-neoforge.
- **Passa se** a ogni angolo nessun pixel della tuta tocca le righe e le colonne di bordo del ritaglio, e sopra l'elmo resta almeno 1 pixel dell'interfaccia, cioè 2 pixel dello schermo a 960x540 con la scala 2 (ne restano circa 1,7, cioè 3,4 dello schermo [stima]). Scelta del coordinatore: in pixel dell'interfaccia i 2 pixel della bozza non ci sono per costruzione.
- **Se fallisce.** 20 pixel per blocco, misurati allo stesso modo.
- **Quando.** Rimandato a prima del piano della 4p-2 (scelta del coordinatore, 11/12): serve solo alla 4p-2, il cancello della 4p-2 rifà la stessa prova sul segnaposto, che ha gli ingombri veri (§4.5), e il limite settimanale va alla 4p-1. Se allora il pacchetto non c'è più, basta il cancello.

### 5.6 Spike 6: la distanza della telecamera, fuori dai piani

Non si pianifica e non si esegue finché il proprietario non chiede una telecamera più lontana (domanda 9); se la chiede, lo spike si progetta allora, con la distanza che vuole e gli agganci per loader rivisti con javap (un evento su NeoForge, un mixin su Fabric e su Forge 1.20.1, `ricognizioni/2026-11-13-m3b-grandezza-reale.md`, §7). Fino ad allora la distanza resta quella del gioco. Scelta del coordinatore: senza la richiesta del proprietario non c'è una distanza da provare.

## 6. I pezzi

Tre pezzi, ognuno con piano, revisione e unione a `main` propri, come la 4b-1 e la 4b-2 (M4 §19), e ognuno lascia un gioco giocabile. Si chiamano **4p-1, 4p-2 e 4p-3** ("p" per pesante; non cambiano il "fatta quando" di M4). Un pezzo si unisce quando build, controlli, JUnit, test in mondo, la sua sequenza del client vero e il server dedicato sono verdi nel cloud sulle quattro varianti; le prove sul PC procedono in parallelo e ciò che trovano diventa il primo compito del pezzo dopo (M3 §4.6, M4 §6). Gli ultimi compiti di ogni pezzo sono quelli di `docs/memoria/come-si-fa.md` (sequenze e scatti di riferimento sulle quattro varianti, il server dedicato sulle quattro varianti, la checklist per il PC, le note in testa alle checklist vecchie), più gli indici del progetto, `README.md` e `tools/README.md` (M4 §18), e il README dei client per le sequenze nuove.

**Dove passa la linea fra 4p-1 e 4p-2.** Un pesante non diventa mai un telaio di oggi, nemmeno fra un pezzo e l'altro: per questo la 4p-1 porta già il tipo di entità del pesante, l'entità piazzata creata dalla corporatura del record, il controllo del tipo al primo tick, e l'uscita, la morte, l'ingresso e la raccolta per corporatura. La 4p-2 tiene la ricetta, la scheda creativa e l'icona dell'oggetto, il piazzare dall'oggetto, la stazione (la corporatura nella vista e l'anteprima a 22) e i clic. L'oggetto `heavy_exoframe` nasce nella 4p-1, perché la raccolta deve restituirlo: senza ricetta, fuori dalla scheda e con l'icona di `exoframe`; si piazza con il codice di oggi, e la 4p-2 gli dà ricetta, scheda, icona sua e le prove del piazzare dall'oggetto. Scelta del coordinatore: nessuna guardia da buttare, e la prova del proprietario della 4p-1 funziona.

| Pezzo | Contenuto | Fatta quando | Il proprietario può provare |
|---|---|---|---|
| **4p-1 — Dentro e fuori dal pesante** | `FrameBuild` con i numeri di §2.5; la corporatura nello stato e nel codec; il segnaposto del torso del pesante e la guardia degli slot; `SuitSize` per corporatura (ingombro, occhi, culling, riquadro in piedi, ricalcolo al cambio di corporatura); il tipo `heavy_exoframe` con lo stesso renderer, l'entità creata dalla corporatura del record, il controllo del tipo al primo tick e il riallineamento; uscita, morte, ingresso e raccolta per corporatura, con l'oggetto `heavy_exoframe`; un renderer GeckoLib per corporatura con il suo strato delle luci, `SuitView` con la corporatura; il segnaposto del modello (§4.5); scala, sollevamento, parti nascoste, impugnatura e braccio in prima persona per corporatura; il limite della testa; la portata (attributi e mixin di Fabric 1.20.1, con gli scarti); `/exoframe debug wear heavy` e `debug place heavy`; `m4p1_shots.sh`; testi, `docs/compat.md`, checklist `m4p1-pesante-dentro-e-fuori.md` | Sulle quattro varianti, con il comando di debug, il giocatore diventa il pesante (segnaposto): disegnato a scala 3 con il pilota nell'abitacolo, alto 4,95 sui due lati, con la vista a 4,455, la portata di §3.4, il braccio del pesante in prima persona e l'oggetto nel suo pugno; senza torso il pilota dalla finestra, con il torso mai; uscendo, morendo, rientrando e raccogliendolo resta un pesante (il suo tipo di entità, il suo riquadro, il suo oggetto); le sequenze di oggi passano com'erano; tutto verde | `/exoframe debug wear heavy scrap`: camminare sotto soffitti di 5 e di meno, scavare il pavimento attorno e costruire in alto, guardare la mano in prima persona, uscire con V, togliere il torso a mano e guardare dentro, rientrare, morire e ritrovarlo, raccoglierlo vuoto e riavere un Heavy Exoframe; `wear scrap` per vedere che il telaio di oggi è quello di prima |
| **4p-2 — Fabbricarlo, e la stazione** | La ricetta dell'oggetto `heavy_exoframe`, la scheda creativa e la sua icona segnaposto; il piazzare dall'oggetto, con le sue prove; la stazione: la corporatura nel bit della vista e l'anteprima a 22; i clic per corporatura; `m4p2_shots.sh`; testi, `docs/compat.md`, checklist `m4p2-pesante-banco-e-stazione.md` | Sulle quattro varianti un Heavy Exoframe si fabbrica, sta nella scheda creativa, si piazza dove sopra ci sono cinque blocchi liberi, anche sulla stazione, che lo mostra intero a 22 pixel per blocco; i clic prendono le fasce del pesante; l'anteprima del telaio di oggi è quella di prima; tutto verde | fabbricare il pesante, piazzarlo, armarlo alla stazione e girarlo nell'anteprima, togliere i pezzi cliccando alle loro altezze, un viaggio di andata e ritorno in un portale del Nether alto 5 |
| **4p-3 — L'arte del pesante** (dopo il sì) | Il generatore ripulito (§4.1) con i controlli e le prove negative; le sue uscite al posto del segnaposto; il controllo dei nomi di `check_art.sh`; `ExoframeGeometryTest` e `GlowMaskTest` per corporatura; `PilotPoseTest` e `FirstPersonArmTest` sulla geometria vera; il braccio rimisurato; `m4p3_shots.sh` con le luci; gli scatti di riferimento della 4p-1 e della 4p-2 rifatti; i colori predefiniti per corporatura se il proprietario li vuole (domanda 3); checklist `m4p3-grafica-pesante.md` | La grafica del pesante a cui il proprietario ha detto sì è generata da script, controllata da `check_art.sh` e nel gioco sulle quattro varianti, con i cubi ruotati come nel visore, la cella rossa accesa da dietro e gli occhi di notte; il modello segnaposto di §4.5 non c'è più (l'icona dell'oggetto resta un segnaposto, come quella del telaio di oggi); tutto verde | vedere il pesante com'è nelle anteprime, di giorno e di notte, da dietro con la cella, e venti pesanti insieme per i fotogrammi al secondo |

### 6.1 4p-1, dentro e fuori dal pesante

- **Primo compito, il cancello nel client vero, sulle quattro varianti.** Le cuciture mai viste girare, nella forma più piccola, provate con un `debug wear heavy` ridotto: il segnaposto del torso del pesante, che rende il giocatore alto 4,95 sui due lati; un secondo renderer GeckoLib con il suo modello (il segnaposto di §4.5) e il suo strato delle luci; il secondo tipo di entità, con lo stesso renderer, creato da un record del pesante all'uscita con V; la configurazione dei mixin solo di Fabric, caricata su 1.20.1-fabric. Passa se il pesante è disegnato nel riquadro atteso, indossato e piazzato, la sua cella è accesa al buio, il giocatore cammina in piedi sotto un soffitto a 5 e solo accovacciato sotto lo stesso soffitto sopra un pavimento di tappeti (luce 4,9375), il pesante piazzato ha il riquadro 0,8 x 4,95, la configurazione di Fabric c'è solo su Fabric, i log sono puliti, e `m3a_shots.sh` e `m4d_shots.sh` passano com'erano. Se non passa su una variante il lavoro si ferma e decide chi coordina.
- **Ordine indicativo** (il piano lo fissa): il cancello; `FrameBuild`; stato e codec; segnaposto, guardia e `SuitSize`; tipo di entità, creazione dal record, primo tick e riallineamento; uscita, morte, ingresso e raccolta, con l'oggetto; renderer per corporatura e segnaposto del modello; i numeri del disegno (scala, sollevamento, parti nascoste, impugnatura, braccio, testa); la portata; i rami di debug; sequenza, scatti, sequenze di oggi e server; testi, indici e checklist. Se il limite settimanale lo chiede, chi coordina la divide in due unioni, come la 3c (M3 §12.1).
- **Il comando di debug.** `/exoframe debug wear heavy bare` e `heavy scrap [stato] [colori]`, `/exoframe debug place heavy bare` e `heavy scrap`; le forme di oggi non cambiano. `debug wear` di una corporatura su un giocatore che indossa l'altra fa prima ciò che fa `debug wear off` (segnaposto tolti, armatura stivata restituita, record cancellato, stato indossato cambiato), poi crea il record nuovo; con la stessa corporatura fa ciò che fa oggi. Scelta del coordinatore: così `wear scrap` dopo `wear heavy scrap` mostra davvero il telaio di oggi, senza la portata del pesante.
- **JUnit**: `FrameBuild` (ogni numero di `STANDARD` uguale alla costante di oggi; quelli del pesante; gli occhi nella fessura della visiera; il riquadro sotto 5); il codec (senza chiave è il telaio di oggi, il pesante va e torna, un id sconosciuto rende il record illeggibile); `SuitScaleTest` per corporatura (per il pesante il sollevamento è 12 · S, non quello che allinea le teste); `PilotPoseTest` e `FirstPersonArmTest` per corporatura sul segnaposto (il palmo con z −0,125, l'impugnatura dello spike 4 dentro un cubo della mano, il taglio a y ≤ 14,25); `SuitViewTest`; il limite della testa (§3.2); la regola degli scarti di Fabric 1.20.1, Java puro, con i tre punti degli occhi e il caso a carponi di §10.2; `HudLayoutTest` con il riquadro del braccio del pesante misurato dallo spike 4; `GlowMaskTest` e le regole di `ExoframeGeometryTest` che valgono già per il segnaposto (le 86 ossa con i perni della mod, nessuna rotazione, atlante 1024, i quattro stati uguali, i lati specchiati).
- **Test in mondo**: il giocatore con il pesante ha le dimensioni e gli occhi del pesante sul server; la guardia degli slot rimette il segnaposto del torso del pesante e toglie quello sbagliato, e le prove nominano gli id dei due torsi; un `exoframe_heavy_torso` lasciato a un giocatore senza telaio sparisce entro `SlotGuard.FULL_SCAN_TICKS`; i modificatori della portata messi e tolti su 1.21.1 e su Forge 1.20.1 (su Fabric 1.20.1 non ce ne sono); `debug wear heavy`, `wear scrap` e `off`, il cambio nei due versi; l'uscita piazza un'entità del tipo del pesante con il riquadro 0,8 x 4,95; alla morte resta un pesante; per rientrare servono 4,95 liberi; un'entità del tipo sbagliato per il suo record si elimina al primo tick e il riallineamento la ricrea del tipo giusto; la raccolta di un pesante vuoto dà un `heavy_exoframe` con proprietario e bandierine; il registro salvato e riletto con un pesante. Scelta del coordinatore sulle prove dei segnaposto: un predicato che dimenticasse il torso del pesante le farebbe passare a vuoto.
- **Client vero**: `tools/client/m4p1_shots.sh`, con controlli su: la sagoma nel suo riquadro, indossata e piazzata; i soffitti; il percorso dello spike 2 (§10.2: il blocco vicino rotto dappertutto, quello di mezzo non mirato su Fabric 1.20.1, il bersaglio alto e il pulsante), con l'esito letto sul server e la mira letta dal client; il pilota dalla finestra senza torso, e con il torso nessuna differenza dallo stesso scatto con il pilota invisibile (l'effetto di invisibilità del gioco con le particelle nascoste, che lo spike 3 ha confermato sulle quattro varianti; con la posa ferma o su una regione senza le braccia, §10.3); il braccio in prima persona con `arm_measure.sh` (copertura, barra degli oggetti e HUD a 0), anche mancino e con la mappa a due mani, che lo spike 4 non ha provato con il braccio del pesante (§10.4); l'oggetto nel pugno, con le viste in terza persona a beccheggio 35 (davanti −35); la cella accesa al buio. Più le sequenze di oggi sulle quattro varianti (§2.6). Gli scatti di riferimento in `docs/test-in-gioco/m4p1-screenshot/`; le soglie, misurate sul segnaposto, si rimisurano nella 4p-3.
- **Server dedicato** sulle quattro varianti. **Il controllo di fine pezzo** sui mixin ha l'eccezione del mixin nuovo (§3.4).
- **Checklist** `docs/test-in-gioco/m4p1-pesante-dentro-e-fuori.md`, con ciò che il cloud non prova: la portata su un server vero, la latenza, i jar di produzione, il mixin di Fabric 1.20.1 nel jar finale, un secondo giocatore che vede il pesante, i bersagli bassi in piedi e accovacciati, l'anteprima del giocatore nell'inventario del gioco base con il pesante addosso (la lascia com'è il gioco: il pesante vi è alto circa 148 pixel dell'interfaccia, quindi su 1.20.1 la cima esce dallo schermo e su 1.21.1 se ne vede solo il mezzo [stima]), l'oggetto in mano tre volte più grande, la testa del pilota accovacciati senza torso né elmo (§10.3), le domande 4, 5, 6, 9 e 11. "Cosa non c'è ancora": la ricetta e la scheda creativa del pesante; le sue fasce del clic (un pesante piazzato si clicca con quelle di oggi: gambe sotto 1,1, testa da 2,2); l'anteprima della stazione a 22 (fino alla 4p-2 la stazione disegna il pesante come un telaio di oggi, a 32, e il record resta un pesante); la grafica, che è un segnaposto.

### 6.2 4p-2, fabbricarlo, e la stazione

- **Primo compito, il cancello nel client vero, sulle quattro varianti**: l'anteprima della stazione a 22 con il pesante dentro il ritaglio a 0, 90 e 180 gradi, con almeno 1 pixel dell'interfaccia sopra l'elmo (2 dello schermo a 960x540, scala 2); `m4a_shots.sh` com'era. Se non passa su una variante, decide chi coordina.
- **Ordine indicativo**: il cancello; la ricetta, la scheda e l'icona; il piazzare dall'oggetto; la stazione; i clic; sequenza, server, sequenze di oggi; testi, indici e checklist.
- **JUnit**: `ClickZonesTest` per corporatura; `StationViewTest` e `StationViewCodecTest` con la corporatura nel bit 6: la vista più grande resta di 636 byte, rimisurata al punto di partenza del ramo, e le viste del telaio di oggi sono identiche a quelle di prima, byte per byte.
- **Test in mondo**: il pesante si piazza dall'oggetto con cinque blocchi liberi e si rifiuta con quattro, anche sopra la stazione; la ricetta (`DataGameTests.RECIPES`); la vista della stazione porta la corporatura; pezzi montati alla stazione su un pesante; le fasce del clic del pesante (la testa da 4,2, le gambe sotto 2,1).
- **Dati e controlli**: la ricetta in `tools/gen_data.py` (i due alberi per versione), `tools/check_data.sh`, il controllo (f3) di `tools/check_jars.sh`.
- **Client vero**: `tools/client/m4p2_shots.sh` (il pesante piazzato dall'oggetto, i clic sulle tre fasce, l'anteprima intera a 22 girandola, il pesante nella barra degli oggetti); `m4a_shots.sh` e `m4b_shots.sh` com'erano. Server dedicato sulle quattro varianti.
- **Checklist** `docs/test-in-gioco/m4p2-pesante-banco-e-stazione.md`: la ricetta sbloccata, la stazione con un pesante sopra, un viaggio di andata e ritorno in un portale del Nether alto 5 (l'arrivo in un portale nuovo della misura minima, §3.3), il pesante lasciato sotto un soffitto più basso di 4,2 che non si svuota senza scavare (§3.3), le domande 4, 7 e 8.

### 6.3 4p-3, l'arte del pesante

- **Aspetta il sì del proprietario** alle anteprime dell'11/12, e con lui le risposte alle domande 1-3, che decidono le opzioni del generatore. Se una risposta chiede una cella più grande o occhi diversi, prima le anteprime nuove e un sì su quelle.
- **Comincia solo con un pacchetto le cui impronte coincidono** con quelle di §4.6; in un contenitore nuovo, il proprietario lo carica di nuovo.
- **Primo compito, il cancello**: il generatore nel repository, letto tutto e ripulito (§4.1), riproduce il pacchetto: la geometria cubo per cubo uguale a quella di `pacchetto:exoframe-pesante-completo.geo.json`, salvo l'identificatore (e la cella, se la domanda 1 la cambia); l'atlante texel per texel, oppure per zona (§4.1, punto 5). Se la geometria differisce, per esempio perché gli smussi sono stati riscritti da zero (§4.1, punto 3), le uscite del generatore sono la proposta: vanno al proprietario con le anteprime affiancate del visore della mod (§4.2), e decide lui. Nulla sostituisce il segnaposto prima che il cancello passi o che il proprietario dica sì alla proposta. Scelta del coordinatore: il cancello della geometria ha la stessa uscita di quello dell'atlante.
- **Poi**: i controlli con le prove negative, `check_art.sh` con il controllo dei nomi (§4.2); le uscite al posto del segnaposto; i test della geometria per corporatura, per il pesante con le rotazioni dei cubi applicate: cubi ruotati ammessi, ognuno su un asse con il suo perno; ingombro, senza le decalcomanie, x −9,5..9,5, y 0..28, z −5..4,75, e con le decalcomanie z da −5,25; il telaio nudo y 0..26,75, z −4..4,75; atlante 1024; `GlowMaskTest` con i due percorsi per corporatura; `PilotPoseTest` e `FirstPersonArmTest` sulla geometria vera.
- **Test in mondo**: nessuno nuovo, perché nessun test in mondo vede un disegno (M4 §3); quelli della 4p-1 e della 4p-2 restano verdi con la grafica vera.
- **Client vero**, sulle quattro varianti: `tools/client/m4p3_shots.sh`, con i cubi ruotati come nel visore, le luci al buio (la cella da dietro, gli occhi, le spie; conti come quelli di `m4d_shots.sh`), il pilota dalla finestra, il braccio rimisurato (deve ridare le misure dello spike 4, sulla stessa geometria); le sequenze della 4p-1 e della 4p-2 rifatte con la grafica, con soglie e scatti di riferimento nuovi e una nota in testa alle loro checklist; `m4d_shots.sh` com'era. **Server dedicato** sulle quattro varianti.
- **Checklist** `docs/test-in-gioco/m4p3-grafica-pesante.md`: la grafica di giorno e di notte, i fotogrammi al secondo con venti pesanti in vista con la soglia di M4 §16 (decisione 6), le domande 1-3 e 10.

### 6.4 Ordine, ramo, che cosa aspetta

- **Ordine.** 4b-1 su `main`; questo documento e le sue verifiche (fatte); gli spike 1-4; il piano e l'esecuzione della 4p-1; lo spike 5 (§5.5) e poi la 4p-2. La 4p-3 viene appena arriva il sì e il pezzo in corso è su `main`. Se a fine 4p-2 il sì non c'è, si passa alla 4b-2 e la 4p-3 si fa quando arriva: nessun pezzo aspetta una risposta. Poi la 4e.
- **Ramo.** Uno nuovo da `main` dopo l'unione della 4b-1 (`docs/memoria/mappa.md`); ogni pezzo arriva su `main` con l'avanti veloce; la 4b-2 riprende poi `m4-stazione` allineato a `main`. La memoria segue il ramo del pezzo in corso.
- **Aspetta il sì del proprietario**: tutta la 4p-3, e le opzioni del generatore che vengono dalle domande 1-3. La 4p-1 e la 4p-2 non aspettano nulla: usano il segnaposto e i valori "intanto". Le risposte alle domande 4-8 arrivano come cambi di costanti o di dati nel primo pezzo che segue la risposta; la 9 apre lo spike 6.

## 7. Rischi

1. **Cubi ruotati.** La mod non ne ha mai disegnato uno. GeckoLib 4.8.4 e 4.9.3 li cuociono e li applicano con la stessa matematica, che è anche quella del visore [javap]; la passata delle luci ridisegna gli stessi quadrilateri. Resta da vedere l'aspetto nel client vero. Mitigazione: spike 1, e il cancello della 4p-3 sulle quattro varianti; ripiego, i cubi dritti con anteprime nuove.
2. **Il mixin nuovo e la sua configurazione.** Una configurazione dei mixin solo di Fabric è un meccanismo nuovo per la mod; con `defaultRequire` 1 un bersaglio sbagliato fa chiudere il client all'avvio (M3 §9), e così un'altra mod che riscrive `GameRenderer.pick`. Mitigazione: javap dei bersagli sui due jar di Fabric, spike 2, il cancello della 4p-1, la classe tolta dalle altre varianti, il controllo (e3) di `check_jars.sh`, l'incompatibilità scritta in `docs/compat.md`.
3. **La portata su Fabric 1.20.1.** Il server misura dagli occhi al centro del blocco (6) e, per usare un oggetto su un blocco, dai piedi al centro (8); il client mira fino alla faccia (5,75). Se gli scarti del client non tengono: blocchi rotti o posati sul client e rimessi dal server, pulsanti e porte in alto che non rispondono. Mitigazione: gli scarti, con il margine per i cambi di posa, provati dallo spike 2 sul server; ripiego, la portata del gioco con gli scarti.
4. **Client e server sulla corporatura.** Se un lato ricalcola le dimensioni e l'altro no, l'ingombro si contraddice: scatti indietro, soffocamento (R§6). Mitigazione: la stessa regola dal segnaposto sui due lati, il ricalcolo al cambio di corporatura, i test in mondo e il cancello.
5. **Due renderer.** Un secondo `SuitRendererImpl` con il suo modello e il suo strato delle luci non deve toccare il primo: ognuno decide tutte le ossa a ogni disegno (`SuitBoneRules`), ognuno ha la sua passata delle luci, l'ultima. Condividono l'oggetto modello `suit_model`: oggi è innocuo, perché non ci sono animazioni (punto 12, la 4e).
6. **Un secondo tipo di entità** su quattro loader: registrazione con lo stesso renderer (`client/RedstoneExoframesClient.java:25`), il riallineamento che ricrea il tipo giusto, un tipo sconosciuto per un jar più vecchio (§2.7). Mitigazione: il cancello della 4p-1 e i test in mondo del riallineamento.
7. **Il telaio di oggi.** Ogni numero di `STANDARD` deve valere la costante di oggi; il disegno di oggi passa da codice cambiato (`SuitDraw`, `PilotPose`, `FirstPersonArm`, `ClientCompat`). Mitigazione: §2.6, cioè le sequenze di oggi sulle quattro varianti a ogni pezzo che disegna, con le soglie e gli scatti di riferimento di oggi, e la vista della stazione identica byte per byte.
8. **Fra la 4p-1 e la 4p-2.** La stazione disegna un pesante come un telaio di oggi e un pesante piazzato si clicca con le fasce di oggi; il record resta un pesante. Mitigazione: la checklist della 4p-1 lo dice, la 4p-2 lo chiude.
9. **Gioco.** Spazi sotto 5 (porte, gallerie, portali del Nether della misura minima, con il viaggio di sola andata di §3.3); braccia attraverso i muri con la larghezza 0,8, e anche con 1,8; i bersagli bassi in piedi; acqua fino a 4,4; oggetti in mano tre volte più grandi; la vista da 4,45 sopra i muri; le braccia del pilota dalla finestra (domanda 6); un pesante sulla stazione vuole cinque blocchi liberi; un pesante lasciato sotto meno di 4,2 non si svuota senza scavare.
10. **Prestazioni.** 2824 facce per disegno contro 2672, e la passata delle luci le ridisegna tutte per 16 facce accese; un atlante 1024 occupa nella scheda circa 4 MB contro 1 [stima]. Con venti pesanti in vista vale la soglia di M4 §16, decisione 6: un calo di un quinto o più fa saltare alla passata delle luci i cubi senza texel accesi.
11. **Terzi e il pacchetto.** La sagoma è accettata con il rischio (27/11). I nomi del pacchetto non entrano in nessun file, e dalla 4p-3 lo controlla `check_art.sh`; l'attribuzione del servizio esterno è da verificare prima della pubblicazione (domanda 10); il codice del pacchetto si legge prima di eseguirlo. Il pacchetto vive solo nel contenitore: le impronte e le costanti di §4.5 e §4.6 lo rendono necessario solo per gli spike e per la 4p-3.
12. **Le parti dopo.**
    - **4b-2**: `PaintRegions` e il suo test sono legati alla geometria (M4 §5.19, scelta 28 di M4 §8): le gambe del pesante hanno cubi `_p2` (R§1.2), quelle di oggi no. Le regioni diventano per corporatura, o il secondario delle gambe si accende solo sul pesante: lo decide il piano della 4b-2. L'anteprima dei colori alla stazione vale anche per il pesante, a 22 pixel per blocco.
    - **4e**: lo spike delle animazioni deve comprendere il renderer del pesante, sullo stesso `suit_model` (`getInstanceId`, M3 §10).
    - **M5**: un livello nuovo va disegnato sulle due geometrie, perché i pezzi sono comuni (oppure i livelli differiscono solo nei colori); le decalcomanie del pesante sono più piccole (2x2 e 2,25x2,25 [misurato], contro 3,5x3,5); uno strato nuovo del renderer va prima di quello delle luci in ogni istanza.
13. **Arte.** Il flusso del caso di numpy (§4.1, punto 5) e le cifre in virgola mobile su un'altra architettura (`tools/art/README.md`: la CI su x86-64 fa fede); gli smussi riscritti che cambiano la forma (§6.3); le soglie delle sequenze della 4p-1 e della 4p-2, misurate sul segnaposto, cambiano con la 4p-3; una risposta che cambia la cella o gli occhi riapre le anteprime.
14. **Due versioni.** Gli occhi passano da un aggancio a parte su 1.20.1 e stanno nelle dimensioni su 1.21.1 (`mixin/PlayerSize120Mixin.java:24-34`, `mixin/PlayerSize121Mixin.java:24-28`): un fattore solo li tiene allineati. La ricetta va nei due alberi di dati, al plurale e al singolare (f3).

## 8. Che cosa resta al costruttore

**Scelte del costruttore**, dalla verifica del costruttore; il piano le segue se non dice altro:

- **La portata negli attributi**: il bonus si calcola nelle regole del telaio (`FrameRules.evaluate`) dalla corporatura dello stato, indipendente da energia e pezzi, come campo degli effetti (`FrameEffects`); la regola di oggi che rimette gli attributi quando gli effetti cambiano lo mette e lo toglie (`frame/SuitTick.java:192-193`). Due id nuovi di modificatore (UUID su Forge 1.20.1, dove `FrameAttributesImpl.key()` lancia per un id sconosciuto), tolti da `clear`; su Fabric 1.20.1 nessuno.
- **Il segnaposto**: le misure di §4.5; la mano con i 12 cubi del pacchetto, l'avambraccio non più largo di quello vero, gli ingombri esterni uguali.
- **Spike 1**: le viste di lato e di tre quarti su un telaio piazzato; il confronto con una copia prospettica del visore, o da lontano con il campo visivo più stretto, provato dal controllo negativo.
- **Spike 2**: in sopravvivenza; la rottura con un tasto assegnato nelle opzioni e tenuto con `@tieni`, o con blocchi che si rompono al primo colpo; il soffitto "sotto 4,95" con un pavimento di tappeti; l'esito letto sul server con RCON.
- **Spike 3**: l'interruttore che separa il beccheggio della testa da quello della camera; il solo elmo con `debug place scrap` e cinque pezzi tolti a mano.
- **Spike 4**: il controllo negativo su `main`, o con un interruttore che rimette i file di oggi; per l'oggetto in mano le viste da dietro, da davanti e di tre quarti con il corpo in ritardo.
- **`m4p1_shots.sh`**: il pilota nascosto si prova contro lo stesso scatto con l'effetto di invisibilità del gioco, con le particelle nascoste, confermato dallo spike 3 (§10.3).
- **L'anteprima dell'inventario** del giocatore con il pesante addosso la lascia com'è il gioco (nessun mixin nuovo), e la mostra la checklist della 4p-1.
- **"Nessun segnaposto resta"** nella 4p-3 vuol dire il modello di §4.5; l'icona dell'oggetto resta un segnaposto come quella del telaio di oggi.
- **Il renderer del tipo nuovo** è `ExoframeEntityRenderer`, registrato per i due tipi, con la corporatura presa dal tipo.
- **I 636 byte** della vista più grande si rimisurano al punto di partenza del ramo, dopo l'unione della 4b-1.
- **I test sul segnaposto** nella 4p-1: le regole della maschera e quelle della geometria che valgono già (§6.1); quelle della 4p-3 arrivano con la grafica vera.

**Resta al costruttore**: i nomi interni delle classi e degli aiuti dei test che qui non sono fissati; le scatole esatte del segnaposto, entro §4.5; il nome della cartella del generatore e la forma dei suoi JSON, purché si rigenerino identici; le soglie dei controlli sugli scatti (misurate sulla prima variante e scritte nello script con il valore accanto); la tolleranza del confronto per zona, se il flusso del caso non coincide; l'ordine dei compiti dentro un pezzo, salvo il primo.

## 9. Tracciabilità

| Voce della ricognizione | Dove |
|---|---|
| R§3.2-§3.3 dove vive la corporatura, le cuciture | §2 |
| R§4.3 la strada dell'arte | §4.1 |
| R§4.2 la cella | §3.10, §4.4 |
| R§5.1 scala e sollevamento | §3.1 |
| R§5.2 pilota nel torso, limite della testa | §3.2, domanda 6, spike 3 |
| R§5.3 ingombro e riquadro | §3.3, domanda 4, spike 2 |
| R§5.4 occhi, portata, telecamera | §3.4, domande 5 e 9, spike 2; spike 6 fuori dai piani |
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
| Il pacchetto e le sue misure | §4.5, §4.6 |

## 10. Riporti degli spike

Un paragrafo per spike, con i numeri misurati. Dove una riga qui corregge una sezione sopra, vale questa. Rapporti, scatti e strumenti degli spike restano nel blocco appunti.

### 10.1 Spike 1: passa (11/12)

- **Esito.** Passa su 1.20.1-forge (GeckoLib 4.8.4) e 1.21.1-neoforge (4.9.3), con il pacchetto riconosciuto dalle impronte di §4.6, la cella accesa, S 3 e sollevamento 36. In nove viste per variante (fronte, retro, lato, tre quarti e primo piano, armato e nudo, di giorno e nella scatola chiusa) le sagome coincidono con quelle di una copia del visore con la camera prospettica del gioco: 0 pixel solo nel gioco, al più 6 solo nel riferimento, a 960x540. Nessuna luce fuori dalla maschera. La cella da dietro al buio, a 5 blocchi, è accesa in 588 pixel su 588 (50x21), sul telaio armato e su quello nudo. Log puliti. 1.20.1-fabric e 1.21.1-fabric partono, e il loro scatto coincide al pixel con il riferimento.
- **Controllo negativo.** Su `main` `m4d_shots.sh` passa sulle due varianti. Un cubo ruotato con l'angolo cambiato di segno (uno spallaccio, uno smusso dell'elmo, un cuneo del piede, un pistone del braccio) fa fallire il confronto.
- **§3.9 e §7, punto 1.** Rotazioni dei cubi e atlante 1024 tengono sulle due versioni di GeckoLib, che hanno lo stesso codice delle rotazioni (perno con la x negata, angoli (−x, −y, z), poi Z, Y e X): nessun codice per versione. I ripieghi di §5.1 (i cubi dritti, l'atlante 512, i texel accesi fuori dai cubi ruotati) non servono. A 2,3 blocchi i sei fori di ogni spallaccio si distinguono; a 512 si fonderebbero.
- **§3.10 e §4.4, un fatto del pacchetto.** La maschera del pacchetto non ha texel accesi su cubi ruotati: 0 su 44, e 0 su 128 con la cella. Le luci sui cubi ruotati si provano solo con una coppia atlante e maschera marcata (le facce dei 116 cubi ruotati in magenta acceso); con quella stanno al loro posto.
- **§4.1, punti 5 e 6.** Le 84 estrazioni della cella stanno all'uscita 11 019 del flusso del generatore comune (numpy, seme 1234). Si ritrovano dall'atlante del pacchetto senza eseguire il generatore, cercando nel flusso la finestra che ridà i texel spenti della faccia della cella (`t = u · 0,6 + 0,4 · (1 − |r − 2,5| / 3)`, spento (26 + 14t, 26 + 14t, 29 + 14t), estrazioni per colonna e poi per riga). Con la formula accesa danno R 159-239, G 24-73, B 14-35.
  - Il cancello della 4p-3 può controllare anche dove il generatore ripulito fa quelle estrazioni: all'uscita 11 019 il flusso comune fino alla cella è quello del pacchetto; altrove è cambiato qualcosa prima (il generatore o numpy).
  - I valori derivano dal pacchetto e stanno fuori dal repository; si ricavano di nuovo dal pacchetto con questo metodo.
- **Gli occhi.** Da terra (occhi del giocatore a 1,62, a 5 blocchi) non si vedono: 0 pixel. All'altezza della visiera, a 5 blocchi: 108 pixel di fronte, 3 a 45 gradi. Una sequenza o una voce della checklist che li guarda li prende dall'altezza della visiera, o dalla vista di fronte della tuta indossata.
- **Per ogni prova al pixel contro un riferimento calcolato** (le sequenze della 4p, gli spike 3-5):
  - le gambe dell'armatura di GeckoLib seguono quelle del giocatore, a ±1,9 e non a ±2 (`applyBaseTransformations`, uguale nelle due versioni): ogni gamba si sposta di 0,1 px del modello verso il centro, prima della scala, cioè 0,018 blocchi a S 3, circa un pixel dello schermo a 5 blocchi. Un riferimento che non lo conta fallisce (fino a 238 pixel);
  - la sagoma da sola non vede un cubo ruotato sbagliato che resta dentro il contorno (il pistone del braccio visto di lato: 681 pixel dell'immagine d'identità cambiano, la sagoma 0-2): per i cubi ruotati servono regioni marcate o un confronto per cubo;
  - lo spike ha tolto ombre, ondeggiamento della vista ed effetti sul campo visivo (`entityShadows:false`, `bobView:false`, `fovEffectScale:0.0` nelle opzioni di `client_shot.sh`). Come predefinito cambierebbero gli scatti di oggi: in una sequenza committata vanno dietro una variabile o un passo;
  - il controllo inverso delle luci (texel accesi che nel gioco non si vedono) si fa sui texel a più di un texel dal bordo della faccia: al bordo di una faccia vista di taglio il riferimento campiona il texel vicino (14 pixel nel primo piano al buio, sulle due varianti);
  - una sequenza che entra nella scatola buia ne esce prima dello scatto finale di `client_shot.sh`, che al buio fallisce.
- **Tempi**, a cache calde: una sequenza con due siti e la scatola (27 scatti più i tre finali) 240-250 s; la vista degli occhi 118 s; l'avvio con uno scatto circa 90 s.
- **Strumenti.** Il riferimento prospettico, i passi, il confronto e il verdetto dello spike stanno nel suo clone, fuori dal repository, e servono agli spike 3-5. Scelta del coordinatore: se portare la camera prospettica nel visore della mod lo decide il piano della 4p-3, il solo pezzo che confronta il gioco con la grafica vera.

### 10.2 Spike 2: passa (11/12)

- **Esito.** Passa sulle quattro varianti, con il fattore 2,75 per ogni tuta, i modificatori e il mixin di §3.4 e la regola degli scarti di allora (occhi in piedi e accovacciati, 8 dai piedi). In sopravvivenza, in un mondo piatto e pacifico; l'esito di ogni azione letto sul server con RCON, e la mira da una riga del log del client (codice dello spike). Le 180 azioni del percorso (60 su 1.20.1-fabric con tre modi, 40 sulle altre tre con due) danno tutte l'esito calcolato prima del primo avvio, e la distanza del raggio letta nel client coincide con quella calcolata entro 0,0004. Log puliti; nessun "moved wrongly"; i "moved too quickly" vengono solo subito dopo un `tp` lungo, della sua misura.
- **Riquadro e occhi**, uguali sui due lati e sulle quattro varianti: in piedi 0,8 x 4,95 con gli occhi a 4,455; accovacciato 4,125 e 3,4925 (1,27 · 2,75; §2.5 lo arrotonda a 3,49); a carponi 1,65 e 1,10. In piedi si cammina sotto un soffitto a 5 alla velocità di sempre. Sotto lo stesso soffitto sopra un pavimento di tappeti (luce 4,9375) in piedi ci si ferma al bordo; si passa solo accovacciati, a circa un terzo della velocità, e lasciato Maiusc sotto il soffitto si resta accovacciati. `debug wear` in una stanza alta 2 mette il giocatore a carponi senza danno, dopo un istante in piedi visto dai due lati.
- **La portata.** Su 1.21.1 e su Forge 1.20.1 il client mira fino a 5,75 e 3,85, e il server accetta tutto ciò che il client mira. Su Fabric 1.20.1 il mixin porta la mira a 5,75 e 3,85 e gli scarti tolgono ciò che il server rifiuterebbe: con gli scarti accesi il server ha accettato ogni blocco e ogni bersaglio mirato. In creativa su 1.20.1-fabric la mira resta quella del gioco (i blocchi oltre 5,0 non si mirano) e gli scarti restano (il bersaglio alto e il pulsante non si mirano).
- **Controlli negativi.** Su 1.20.1-fabric con gli scarti spenti il client mira il blocco di mezzo, il lontano accovacciato, il bersaglio alto e il pulsante, e il server li rifiuta: un blocco rotto dal client per previsione torna appena arriva la risposta. Senza modificatori né mixin, in piedi non si mirano né il blocco vicino né il supporto, sulle quattro varianti. Con la sola portata del gioco su 1.20.1-fabric il bersaglio alto e il pulsante si mirano in piedi (raggio 3,861 e 4,073) e il server li rifiuta (centro a 8 o più dai piedi): gli scarti servono anche nel ripiego, come dice §3.4.
- **Il percorso**, da riprendere in `m4p1_shots.sh` al posto delle distanze di §5.2. Mondo piatto con la cima dell'erba a y = −60. I piedi in (0,5; −60; 0,2), non al centro del blocco: con i piedi al centro nessuna cella del pavimento fa da blocco di mezzo con 0,1 da ogni confine nelle due pose. I blocchi del pavimento sono di slime (si rompono al primo colpo e hanno il contorno di un cubo intero); il blocco da posare va contro la faccia di sotto di quello alto, in (2, −53, 0); il pulsante è di legno, sul blocco (0, −52, −2), rivolto a sud; il coniglio è senza IA (0,4 x 0,5, salute portata a 100); il supporto per armature è largo 0,5 e alto 1,975. Si mira con `tp Exo 0.5 -60.0 0.2 <yaw> <pitch>`, a un punto della faccia vista 0,03 dentro dai bordi vicini; il "raggio" è la distanza dagli occhi a quel punto, quella che il client confronta con la portata.

  | Bersaglio | Dove | Faccia | In piedi: yaw pitch, raggio | Accovacciato: yaw pitch, raggio | Centro dagli occhi in piedi / accovacciati | Centro dai piedi |
  |---|---|---|---|---|---|---|
  | vicino | cella (0, −61, −3) | sopra | `-180.0 63.4092`, 4,982 | `-180.0 57.4413`, 4,144 | 5,643 / 4,820 | 2,746 |
  | mezzo | cella (1, −61, −4) | sopra | `-170.6816 53.6944`, 5,528 | `-170.6816 46.8566`, 4,787 | 6,264 / 5,534 | 3,865 |
  | lontano | cella (4, −61, −3) | sopra | `-122.2818 46.8557`, 6,106 | `-122.2818 39.9108`, 5,443 | 6,917 / 6,263 | 4,852 |
  | alto | cella (2, −52, 0) | sotto | `-90.0 -66.6553`, 3,861 | `-90.0 -71.251`, 4,760 | 4,522 / 5,400 | 8,737 |
  | pulsante | cella (0, −52, −1) | sotto | `-180.0 -74.2575`, 4,073 | `-180.0 -77.2477`, 5,006 | 4,105 / 5,056 | 8,529 |
  | coniglio | centro (−1,2; −60; 0,2) | sopra | `90.0 68.8509`, 4,241 | `90.0 62.9203`, 3,361 | — | — |
  | supporto | centro (3,5; −60; 0,2) | ovest | `-90.0 42.3876`, 3,723 | `-90.0 29.3676`, 3,156 | — | — |

  Gli esiti, in piedi e accovacciati. Il vicino si rompe e si posa dappertutto. Quello di mezzo su Fabric 1.20.1 non si mira (accovacciato lo scarta la regola degli occhi in piedi) e sulle altre tre si rompe e si posa. Il lontano in piedi non si mira da nessuna parte (oltre 5,75); accovacciato si rompe e si posa sulle altre tre ed è scartato su Fabric 1.20.1. Il bersaglio alto e il pulsante si usano sulle altre tre e su Fabric 1.20.1 sono scartati (centro a 8 o più dai piedi). Il coniglio non si colpisce in piedi (oltre 3,85: un'entità sul raggio oltre la portata fa un mancato, e l'erba dietro non si colpisce) e si colpisce accovacciati. Il supporto si colpisce nelle due pose. Il margine più piccolo da un confine che decide un esito è 0,127 (il supporto in piedi, 3,723 contro 3,85).
- **Gli occhi della posa corrente negli scarti** (scelta del coordinatore; §3.4 corretto). Lo spike ha provato la regola senza: a carponi sotto un blocco (posa del server `SWIMMING`, occhi a 1,10), un blocco di slime 4 più in là in x, 2 in z e da 5 a 6 sopra i piedi ha il raggio a 5,478 (si mira), il centro a 4,593 dagli occhi in piedi, a 4,902 da quelli accovacciati e a 7,089 dai piedi (nessuno scarto), ma a 6,274 dagli occhi a carponi. Il client lo mira e il server lo rifiuta: rotto sul client per previsione e rimesso; posare non posa. Senza il terzo punto, con i piedi al centro di un blocco, 88 celle si mirano a carponi e il server le rifiuta [calcolo dello spike].
  - Con il terzo punto, quando client e server sono nella stessa posa la regola tiene per costruzione; resta scoperto solo il tick o due in cui il server è già a carponi e il client ancora in piedi [stima].
  - Gli occhi più bassi di tutte le pose, sempre, scarterebbero bersagli buoni in piedi: un blocco con il centro 6,5 sopra i piedi e 3 in orizzontale sta a 3,63 dagli occhi in piedi e a 6,18 da quelli a carponi [stima].
  - Costo: a carponi si perdono anche i blocchi con il centro fra 5,95 e 6 da quegli occhi.
  - Il terzo punto non è ancora girato nel client: lo prova il JUnit della regola, e nel client il caso a carponi dello spike, se il piano lo mette nella sequenza.
- **Gli agganci del mixin di Fabric 1.20.1** [javap sui jar del client 1.20.1 con i nomi Mojang e intermediary; provati nel client di sviluppo]. Il bersaglio è `GameRenderer.pick(F)V` (`class_757.method_3190(F)V`), l'unico `pick` della classe; `MultiPlayerGameMode.getPickRange()` ha quel metodo come solo chiamante.
  - `@ModifyVariable(method = "pick(F)V", at = @At(value = "STORE", ordinal = 0), ordinal = 0)` sul primo double locale, che viene da `getPickRange()F`: la portata sui blocchi, 5,75 fuori dalla creativa.
  - `@ModifyConstant(method = "pick(F)V", constant = @Constant(doubleValue = 9.0))`, l'unica del metodo: il quadrato della portata sulle entità, 3,85² = 14,8225, fuori dalla creativa.
  - `@Inject(method = "pick(F)V", at = @At("TAIL"))`: gli scarti. Un `Minecraft.hitResult` di tipo blocco scartato diventa `BlockHitResult.miss` con la sua posizione, la sua faccia e il suo blocco; anche in creativa.
  - Dopo `remapJar` le annotazioni portano `method_3190(F)V` e `Lnet/minecraft/class_757;`, senza nomi Mojang e senza refmap; nessun "Cannot remap" nella build.
  - Su 1.21.1 `pick` legge `blockInteractionRange()` ed `entityInteractionRange()` e fa un mancato di ogni colpo oltre la portata: bastano gli attributi.
- **I modificatori.** Su 1.21.1 `ADD_VALUE` +1,25 su `minecraft:player.block_interaction_range` (base 4,5) e +0,85 su `minecraft:player.entity_interaction_range` (base 3,0); su Forge 1.20.1 `ADDITION` +1,25 su `forge:block_reach` e +0,85 su `forge:entity_reach`, con gli UUID da `UUID.nameUUIDFromBytes` dei due nomi. Il gioco li sincronizza: `attribute … get` sul server e la riga del client danno 5,75 e 3,85, e senza modificatori 4,5 e 3,0.
- **La confezione e `check_jars.sh`.** La configurazione solo di Fabric c'è ed è elencata su 1.20.1-fabric, c'è vuota su 1.21.1-fabric e manca nei jar di Forge e NeoForge; la classe del mixin sta solo nel jar di 1.20.1-fabric. Lo spike l'ha ottenuto con `java.exclude` del package dei mixin di Fabric in ogni variante tranne 1.20.1-fabric, e con `exclude` della configurazione in `processResources` per i loader che non sono Fabric.
  - (e2) di `check_jars.sh` guarda solo `redstone_exoframes.mixins.json`. Con sei difetti piantati, uno per volta, dice `OK jars`: la sezione `client` piena su 1.21.1-fabric, la configurazione nel jar di Forge, la classe tolta da 1.20.1-fabric, la configurazione non elencata in `fabric.mod.json`, la classe con i nomi Mojang, la classe nel jar di NeoForge.
  - Il controllo nuovo, (e3), li trova tutti e sei. Controlla presenza, elenco in `fabric.mod.json`, `required`, `defaultRequire` 1, `compatibilityLevel`, package e sezioni; la classe solo su 1.20.1-fabric, con `Lnet/minecraft/class_757;` e `method_3190(F)V` e senza nomi Mojang; niente configurazione né classe nei jar di Forge e NeoForge, né nei loro metadati. Quello dello spike sta nel suo clone.
- **Per `m4p1_shots.sh`.**
  - "Mirato" si legge dal client: l'esito del server da solo non distingue "non mirato" da "mirato e rifiutato". Il piano sceglie fra una riga del log dietro una proprietà di sistema solo di sviluppo, la riga del blocco mirato nella schermata di debug, e il contorno del blocco negli scatti presi prima del clic (nello spike il contorno sul blocco di mezzo c'è con gli scarti spenti e manca con gli scarti accesi).
  - Il server di prova toglie gli animali. `client_shot.sh` scrive `spawn-animals=false`, e con quel valore `ServerLevel.shouldDiscardEntity` elimina al primo tick ogni `Animal` [javap]: un coniglio evocato sparisce subito. Una sequenza con il coniglio accende gli animali (nello spike `EXO_SHOT_SPAWN_ANIMALS=true`) e a ogni azione toglie le entità senza il suo tag. Gli altri bersagli bassi vanno peggio: in pacifico i mostri spariscono, il pipistrello è alto 0,9, e la cima dell'allay (alto 0,6) sta a 3,855 dagli occhi in piedi, a 0,005 dal confine.
  - Il supporto si colpisce due volte entro 5 tick: in sopravvivenza un colpo solo non lascia nulla che il server sappia leggere (`ArmorStand.hurt` scrive solo `lastHit`, che non si salva [javap]); il secondo lo rompe, e la prova legge che non c'è più.
  - Un'azione (ripristino, posa, mira, clic, lettura) dura circa 1,9 s; la prova a carponi intera 72 s.
- **Da verificare** [dedotto]: come gli agganci si compongono con i mixin di altre mod sullo stesso metodo. Con `defaultRequire` 1 si ferma all'avvio una mod che sostituisce `pick` per intero (già in §3.4), e forse una che cambia la stessa costante `9.0` o lo stesso double locale. Il piano della 4p-1 decide dove provarlo (un mixin finto in una prova, o la checklist sul PC); l'esito va in `docs/compat.md`.
- **Non provato.** Il jar di produzione (il mixin applicato lo vede la checklist sul PC); latenza e cambi di posa in volo, la ragione del margine di 5,95 [stima]; la rottura tenendo premuto (i blocchi del percorso si rompono al primo colpo; su Fabric 1.20.1 il controllo dei 6 sta all'inizio del metodo, per ogni azione [javap]); la creativa fuori da 1.20.1-fabric; un secondo giocatore; il telaio piazzato e il disegno alla scala 2,75, che erano nel clone ma lo spike non li ha guardati.
- **Tempi**, a cache calde: build senza test 91 s per 1.20.1-fabric, poi 14 s per le altre tre insieme; un'esecuzione con il percorso 178-224 s (server pronto in circa 15 s, giocatore dentro in 31-42 s).
- **Strumenti.** Il driver del percorso (RCON e `xdotool`, solo la libreria standard), il calcolo del percorso e due aggiunte a `client_shot.sh` stanno nel clone dello spike e nella sua cartella del blocco appunti, fuori dal repository: `EXO_SHOT_DRIVER`, che dopo l'ingresso del giocatore passa la mano a un driver esterno, ed `EXO_SHOT_SPAWN_ANIMALS`.

### 10.3 Spike 3: passa (11/12)

- **Esito.** Passa su 1.21.1-neoforge (GeckoLib 4.9.3) e su 1.20.1-forge (4.8.4), sull'albero dello spike 1 con la grandezza del pesante (fattore 2,75: occhi a 4,455 in piedi e a 3,4925 accovacciati, sui due lati), la regola del pesante e il limite della testa. La regola del confronto e le soglie sono state fissate prima del primo scatto del pesante, su una calibrazione senza tuta. Un pixel è diverso se un canale cambia più di 4/255. Due scatti sono identici con al più 8 pixel diversi e un pezzo di al più 3. Una parte spenta si vede da 200 pixel: un texel del pilota a 4 blocchi copre circa 30 pixel, la testa 2304.
  - Con il torso, pilota disegnato e pilota spento: 24 coppie per variante (ferma, camminata nelle due estreme, accovacciati; da dietro e davanti; beccheggio 15, 60 e −60), 0 pixel diversi.
  - Con la camera a 20 gradi, la testa della tuta a 60 e a 20: 4 coppie per variante (armato e nudo, dietro e davanti), 0 pixel, anche nella passata delle luci.
  - Senza torso, in piedi, davanti: il pilota si vede dalla finestra (6166 pixel), testa compresa (2028), con il telaio nudo, senza torso e con il solo elmo. Da dietro non si vede mai (0).
  - Log puliti. Su `main`, `m3a_shots.sh` e `m3b_shots.sh` passano sulle due varianti.
- **Controlli negativi.** Con la regola di oggi il telaio con il solo elmo mostra dalla finestra un pilota senza testa (il pilota 4477 pixel, la testa 0), e la prova lo trova. Con il limite spento la testa a 60 differisce da quella a 20 (1461-3030 pixel). Nella calibrazione il giocatore spento fa 9996 pixel, la sola testa 2304.
- **§3.2, il limite: confermato.** In `GeoArmorRenderer.preRender` GeckoLib chiama `applyBaseTransformations(baseModel)`, che copia la testa con `matchModelPartRot` (guardare in giù è una rotX negativa dell'osso). Solo dopo, in `actuallyRender`, chiama `handleAnimations`, che riporta all'istantanea iniziale soltanto le ossa la cui rotazione non è cambiata nel fotogramma: la rotX scritta dopo `super` arriva al disegno. La passata delle luci (`reRender`) richiama `preRender`, quindi il limite vale anche per le luci. Le righe sono le stesse in 4.8.4 e 4.9.3: la ridefinizione chiama `super` e poi tiene la rotX dell'osso `armorHead` non sotto −20 gradi, senza codice per versione; il modello di base non si tocca. I ripieghi di §5.3 non servono.
- **§3.2, il JUnit.** Gira senza il gioco avviato e senza dipendenze nuove, con una `ModelPart` (`new ModelPart(List.of(), Map.of())`), un `HumanoidModel` da una radice con le sette parti e un `GeoBone` (`new GeoBone(null, "armorHead", false, null, null, null)`). Il renderer non si costruisce, perché il costruttore di `GeoArmorRenderer` chiama `Minecraft.getInstance()`; `sun.misc.Unsafe.allocateInstance` ne dà però un'istanza su cui il metodo vero gira, con il campo protetto `head` messo per riflessione, da un test nello stesso package del renderer.
  - Provato 6 su 6 sulle quattro varianti: 60 in giù dà −20; 20, 10 e 0 in giù e 30 e 90 in su restano; imbardata e rollio non cambiano; la parte del modello di base resta a 60.
  - Con la chiamata al limite tolta dal renderer fallisce solo il caso sul renderer. Scelta del coordinatore: il JUnit di §3.2 ha anche quel caso, perché un test della sola funzione non vede una chiamata dimenticata.
- **L'invisibilità del gioco vale il pilota spento** (§6.1 e §8, confermato). Con le particelle nascoste, il pesante invisibile dà gli stessi pixel della maschera che spegne tutto il pilota (0 pixel, armato e nudo, dietro e davanti, in piedi a 15), sulle quattro varianti; con il torso è identico anche al pilota disegnato. È la sola prova indipendente che con il torso del pilota non si vede nulla, secondi strati della pelle compresi, perché il pilota spento dello spike passa dalla stessa `PilotPose.hide` della regola. Le altre pose con l'invisibilità non sono provate.
- **Un confronto al pixel della tuta indossata vuole la posa ferma.** Due scatti dello stesso pesante a 1,2 s differiscono di 14 349-31 643 pixel sulle quattro varianti, tutti nelle braccia: le braccia del giocatore oscillano da ferme, e la tuta ne copia la posa a scala 3. Lo spike ha fissato la posa con un mixin solo suo. `m4p1_shots.sh`, e ogni sequenza della 4p che confronta due scatti della tuta indossata, o fissa la posa o confronta una regione senza le braccia (busto e testa): lo decide il piano. Scelta del coordinatore: niente mixin nuovo nel codice della mod solo per una prova (M3 §3).
- **Accovacciati, senza torso.** Scelta del coordinatore: il "testa compresa" di §5.3 vale in piedi.
  - Dalla finestra si vede il busto del pilota (2121-2213 pixel), non la testa. Accovacciato il gioco abbassa la testa del modello di 4,2 pixel, e GeckoLib sposta della stessa misura l'osso della testa della tuta nel modello della tuta, cioè tre volte tanto nel mondo: la testa del telaio scende attorno a quella del pilota [dedotto].
  - Con l'elmo non si vede nulla. Senza elmo la testa del pilota, più larga, esce in due strisce sottili ai lati della testa del telaio: 92 pixel a 4 blocchi.
  - È il "più in alto del dovuto" di §3.2, e resta: nascondere la testa accovacciati potrebbe mostrare dal basso un pilota senza testa, che lo spike non ha guardato. Va nella checklist della 4p-1 e accanto alla domanda 6.
- **Il collo e l'abitacolo** [misurato sulla geometria del pacchetto, la testa ruotata attorno al perno (0, 24, 0)].
  - A 18 gradi il cubo più basso di `frameHead` tocca il piano del soffitto dell'abitacolo (y 23); a 20 gradi ci sta sotto di 0,07 pixel del modello (0,012 blocchi).
  - A 20 gradi resta 0,34 pixel sopra la testa del pilota, che toccherebbe a circa 31 gradi e a 60 attraverserebbe di 0,43. Il limite resta 20.
  - Il controllo del generatore della 4p-3 (§4.1, punto 7) misura da fermo il margine di 0,5; con la testa a 20 gradi il margine è 0,34. Il piano della 4p-3 aggiunge quel caso, con un margine positivo.
- **Le fasce del clic di oggi sul pesante piazzato** (alto 4,95), accovacciati a mano vuota: a 0,55 dai piedi si tolgono le due gambe; tre clic a 1,65 al centro tolgono il torso e poi le due braccia. È il tempo fra la 4p-1 e la 4p-2 di §6.1.
- **Tempi**, a cache calde: un'esecuzione del pesante (106 scatti) 359-367 s; la calibrazione 169 s; il JUnit 8-21 s; `m3a_shots.sh` 596-639 s e `m3b_shots.sh` 127-133 s.
- **Strumenti.** Gli interruttori dello spike sono oggetti negli slot 9-14 dell'inventario, che il gioco sincronizza e l'HUD non mostra, cambiati con `item replace` via RCON. Con la posa fissata, il driver, il confronto e le soglie stanno nel clone dello spike 1 e nella cartella dello spike 3 del blocco appunti, fuori dal repository. Nel clone restano per gli spike 4 e 5, spenti per predefinito.

### 10.4 Spike 4: passa (11/12)

- **Esito.** Passa. L'impugnatura viene dalla geometria, senza client. K 1,3 senza spostamento è l'unico candidato che soddisfa (a), (b) e (c) di M3 §13 al primo giro, con le stesse misure al pixel sulle quattro varianti, sagome comprese. L'oggetto sta nel pugno nelle tre viste, spada e piccone, sulle quattro varianti. Log puliti.
  - Su `main`, `m3d_shots.sh` ridà al pixel le misure della 3d: copertura 8,77 e riquadro 286x205+674+335; nudo 7,72 e 260x205+700+335; i quattordici controlli ok.
  - Nell'albero dello spike il braccio del gioco senza tuta dà gli stessi 18 075 pixel di `main` (161x149+677+391): le tre opzioni in più dell'albero non cambiano la prima persona.
- **L'impugnatura: 0,75 in fuori, 0 lungo il braccio, +0,75 in z** (§2.5, §3.5).
  - Con la regola di `PilotPoseTest` il punto d'impugnatura del braccio destro (perno (−5, 22)) è x = −5 − 1 − fuori, y = 22 − (10 + lungo), z = −2 + z: qui (−6,75; 12; −1,25). Cade nella base della terza colonna di dita (x −7..−6,5, y 11,75..12,5, z −1,5..0,25), ad almeno 0,25 da ogni faccia; il braccio sinistro è lo specchio in x.
  - Il taglio a y ≤ 14,25 prende esattamente i 12 cubi di §4.5: il primo escluso finisce a 14,5.
  - Le colonne 2 e 3 distano uguali dal centro del palmo; la 3 è la più vicina al punto del gioco base. +0,75 è la z più piccola che tiene un quarto di pixel dalla faccia davanti delle dita.
  - Nel client +z porta l'oggetto verso le dita: con z −4 il manico esce davanti al pugno, con +4 dietro, con +0,75 sta dentro.
  - Il JUnit dell'impugnatura passa con la terna e fallisce con quella del pacchetto (il punto (−7,125; 12; −2), fuori dalla mano). Con l'impugnatura di oggi l'oggetto, nelle viste, esce dal pugno.
  - Nel codice la z è la terza componente di `PilotPose.handOffsetPx` (oggi 0), per corporatura.
- **K 1,3 senza spostamento** (scelta del coordinatore; intanto, domanda 11). Su 1.21.1-neoforge, a 960x540 con la scala 2, fra parentesi il telaio nudo:

  | K | Copertura | Barra | Riquadro, con i pezzi | Esito |
  |---|---|---|---|---|
  | 3,0 | 13,69 % (13,34) | 6241 (4426) | 385x275+575+265 | non passa (a) e (b) |
  | 1,9 | 7,59 % (7,00) | 1764 (783) | 325x209+635+331 | non passa (b) |
  | 1,3 | 4,61 % (3,96) | 0 (0) | 231x170+670+370 (nudo 190x170+670+370) | passa |

  Mirino e HUD sono a 0 per tutti. Il mancino, misurato su 1.21.1-neoforge, è lo specchio esatto: 231x170+59+370, con l'HUD della sinistra a 0.
  - Il margine dalla barra è zero: la punta del pugno sta nella colonna 670, righe 440-446, e il rettangolo della barra finisce alla 669. Il braccio di oggi comincia alla 674.
  - Il braccio è circa metà di quello di oggi in area (4,61 % contro 8,77 %). La ragione di 1,9 in §3.5, un braccio grande come quello di oggi, non si raggiunge con il metodo di M3 §13, che non fa il secondo giro quando un K passa al primo. A 1,9 il braccio entra nella barra per 33 colonne, e mezzo pixel di spostamento vale circa 10,4 pixel dello schermo a K 1,3: servirebbero circa quattro mezzi pixel [stima].
  - Per `HudLayoutTest` i due numeri del braccio del pesante sono 95 e 85 (oggi 97 e 102,5); il test passa 11 casi su 11 con quei numeri.
  - `FirstPersonArm` ha palmo (con la z), K e spostamento per corporatura; `FirstPersonArmTest`, che oggi vuole K fra 1,65, 1,3 e 1,0, va parametrizzato per corporatura.
- **Le misure sono della geometria vera.** La 4p-1 disegna il segnaposto di §4.5, che ha gli stessi 12 cubi della mano ma scatole piene per l'avambraccio e i pezzi. Scelta del coordinatore: anche con il segnaposto `m4p1_shots.sh` vuole mirino, barra e HUD a 0 con K 1,3 senza spostamento; se una scatola del segnaposto entra nel rettangolo della barra, si stringe la scatola e K resta. Riquadro, copertura, 95 e 85 si rimisurano sul segnaposto per le soglie della 4p-1, e di nuovo con la grafica vera nella 4p-3.
- **Le viste dell'oggetto in mano** in terza persona vogliono il beccheggio 35 (davanti −35): con 15 i pugni del pesante stanno sul bordo in basso dello schermo, davanti e di tre quarti. Per la vista di tre quarti, da un corpo allineato un `tp` gira la testa di 90 gradi, e il corpo resta indietro di 50,0 gradi esatti, sulle quattro varianti.
- **Non provato.** L'oggetto nella mano sinistra in terza persona (solo il JUnit); il mancino sulle altre tre varianti; la mappa a due mani e nella seconda mano, l'oscillazione del colpo e il cambio d'oggetto con il braccio del pesante (i controlli `mappa` e `mancino` di `m3d_shots.sh`, da riprendere nella sequenza della 4p-1); altre grandezze dell'interfaccia; il jar di produzione.
- **Tempi**, a cache calde: una coppia di scatti con e senza braccio, misurata, circa 4 s; un'esecuzione con il controllo, un candidato, i colori di base e le viste 213-264 s; `m3d_shots.sh` su `main` 238 s; i JUnit 6-15 s.
- **Strumenti.** Gli interruttori di K, spostamento e impugnatura (oggetti negli slot 15-17 dell'inventario, come quelli dello spike 3), il driver e le misure stanno nel clone dello spike 1 e nella cartella dello spike 4 del blocco appunti, fuori dal repository.
