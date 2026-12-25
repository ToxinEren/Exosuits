# Trappole già viste

Ogni voce dice cosa succede e come si evita.

## Strumenti dell'assistente

- **Script dei workflow**:
  - Uno script con un carattere come ⚠️ (U+FE0F) scritto letterale viene rifiutato. Si scrive con l'escape: `'\u26A0\uFE0F'`.
  - Attenzione: nei parametri degli strumenti la sequenza barra rovescia, u e quattro cifre esadecimali diventa il carattere. Per scriverla come testo in un file la si costruisce con `chr(92)` in Python.
  - Il blocco `meta` dev'essere un letterale puro.
  - Niente `Date.now()`, `Math.random()` o `new Date()` senza argomenti.
  - Conviene una costante (`WARN`) con l'escape, interpolata nel testo.
- **Un file caricato nella chat, e una copia di prova fuori da git, vivono solo sulla macchina della sessione**: quando la macchina viene sostituita spariscono, senza avviso. È successo allo zip dell'exoframe pesante e alle copie della mod in cui era stato provato (macchina nuova il 16/12, notato il 22/12): il proprietario aveva visto il modello nel gioco e lo credeva nella mod.
  - Rimedio: ciò che il proprietario passa si salva lo stesso giorno in un posto che resta. Dal 24/12 il posto è la cartella `exosuits` del suo Drive (`regole.md`).
  - Quando gli si mandano scatti di una copia di prova, si dice che quella copia non è la mod, e che cosa c'è davvero nei jar.
- **Riavvio del contenitore**: i lavori in background (workflow e agenti) si fermano senza risultato e senza ripresa automatica. I file su disco restano: repo, cartella del registro, blocco appunti.
  - I risultati già arrivati di un workflow si recuperano dal suo `journal.jsonl` (righe `type: result`, con `agentId` e `result`), nella cartella `subagents/workflows/<run>/` della sessione.
  - Il resto si rilancia con lo stesso prompt e lo stesso pacchetto, chiedendo all'agente di scrivere presto il suo file. I riavvii sono già capitati più volte (riassunti del 15/11; 4/12 alle 00:12).
  - Non sempre si fermano: il 10/12 alle 23:49 la macchina è ripartita (uptime nuovo, kernel nuovo) con due agenti al lavoro, e tutti e due hanno finito da soli. Prima di rilanciarne uno si guarda se il suo file di uscita cresce ancora (`ls -laL` sul file `tasks/<id>.output` della sessione).
- **Workflow lenti su questa macchina** (13/11): con 4 CPU il tetto era 2 agenti alla volta, quindi un workflow di 9 agenti durava ore. Dal 24/12 la guida dello strumento dice 8 alla volta.
  - Mentre girano le sequenze nel client vero, negli incarichi: solo letture, niente Gradle, comandi pesanti con `nice -n 19`.
  - **`nice` non bastava** (24/12, 16:27 UTC): in questo contenitore il nucleo parte con `kernel.sched_autogroup_enabled=1`, quindi ogni comando sta in un gruppo suo e `nice` conta solo dentro quel gruppo; il lavoro "a bassa priorità" prendeva la stessa parte di processore del gioco, e `m3b` è passata da 130 a 257 secondi, tutti nell'avvio. Rimedio, da rifare in ogni macchina nuova prima delle sequenze: `echo 0 > /proc/sys/kernel/sched_autogroup_enabled` (vale per i processi nati dopo). Misurato con quattro cicli per parte: a `nice 19` 1,0 secondi di processore contro 7,5.
  - Il proprietario va avvisato prima: il 13/11 ha chiesto due volte perché fosse tutto fermo.
  - Un workflow può restare più di dieci minuti senza scrivere nel diario: un'attesa che scade non vuol dire che è fermo.
- **Ultracode spento** (lo dice un messaggio di sistema): niente strumento Workflow senza una richiesta del proprietario. Si lavora con agenti singoli (Agent), con i prompt lunghi scritti in un file che l'agente legge.
- **Avanti veloce di `main` a metà parte**: il 17/12 il classificatore dei permessi ha fermato `git push origin m4p1-pesante:main` (solo documenti e la configurazione di graphify), come azione distruttiva o non voluta. Non si aggira: lo chiede il proprietario, o si aspetta la fine della parte. Il proprietario l'ha poi permesso per un comando preciso (spingere un commit fatto solo di documenti, `b8316ee`, su `main`): si spinge sempre un commit preciso, mai la punta del ramo, che può avere i commit di un task. Il 18/12 l'avanti veloce della prima metà della 4p-1 (`git push origin <sha>:refs/heads/main`, un commit preciso, verificato e con la CI verde) è passato senza blocchi: il permesso del proprietario era scritto nella conversazione ("Sì, per la 4p-1", 17/12, alla domanda a scelte) e in `regole.md`.
- **Graphify scrive una copia di riserva** delle impostazioni del progetto (`settings.json.graphify-bak`) quando le cambia: è in `.gitignore` dal 17/12; prima di un commit si guarda `git status`.
- **Controllo dei nomi in una catena**: `grep ... file | cut ... && echo TROVATO` stampa sempre TROVATO, perché l'esito è quello di `cut`. Si scrive `if grep -qiE "$P" file; then ...; fi`, oppure con `grep` ultimo della catena (11/12).
- **Cartella corrente**: dopo molti comandi la shell torna a `/home/user`. Conviene usare percorsi assoluti o `cd /home/user/exosuits &&` in testa.
- **Edit dopo la compattazione**: un file letto prima della compattazione va riletto prima di modificarlo, altrimenti lo strumento rifiuta.
- **Uscite lunghe**: il file di uscita di un agente in background non si legge, perché riempie il contesto. Si aspetta la notifica.
  - Un piano di circa 400 righe supera una lettura: si legge a pezzi, con offset e limit.
- **Notifiche dei workflow**: il risultato arriva in un file `.output` (JSON). Si legge con uno script Python che stampa solo le parti utili.
- **Comandi**: un comando in primo piano si ferma a 10 minuti, e lo `sleep` in primo piano è bloccato.
  - Un agente che lancia un comando lungo in background e chiude il turno per aspettarlo torna BLOCKED senza esserlo. Così anche un agente di workflow che chiude un turno senza chiamare strumenti.
- **Il limite**:
  - È dell'account: lo consumano anche le altre sessioni del proprietario, quindi l'uso può salire senza lavoro nostro.
  - C'è anche la finestra di cinque ore: il 18/11 tre agenti del modello grande in parallelo l'hanno finita in meno di 40 minuti ("You've hit your 5-hour limit"). Da allora: due agenti del modello grande insieme sono la norma (i revisori del 3-4/12 sono andati bene), tre o più solo dopo una sonda; se un evento mostra `five_hour`, lo si tiene sotto 0,9. Dopo il 429 si aspetta e si riprende lo stesso agente con SendMessage.
  - `list_events` sulla propria sessione dà "elevated_session_untrusted_device": non si riprova. `get_session` senza id dà lo stato del limite e `resetsAt`, non la percentuale (dai riassunti del 15/11).
  - Da un agente di workflow il `send_message` alla sonda può essere rifiutato ("Unsanctioned Communication"): la sonda la legge chi coordina.
- **Advisor**: può andare in timeout; si continua senza.
- **Agenti**:
  - Se l'ambiente rifiuta a un agente la scrittura del suo rapporto, il rapporto arriva nel messaggio finale e lo mette su file chi coordina.
  - L'errore "oauth_org_not_allowed" (18/11, dai riassunti) lo risolve il proprietario; poi ogni agente si riprende con SendMessage al suo id.
  - Un agente che ha aperto dei monitor (`tail -F` sui suoi log) chiude con la nota "waiting on its own background work": il rapporto è già arrivato, ma i monitor non finiscono da soli. Letto il rapporto, lo si ferma con TaskStop al suo id (11/12, spike 2 del pesante).
- **Promemoria scaduti**: pulendoli non si toccano i task programmati del proprietario (il 15/11 sono rimasti i suoi due ricorrenti).

## Processo

- **"Adesso comincio" e poi niente**: il 4/12 ho chiuso il messaggio di fine parte con "adesso comincio la 4b" senza lanciare nulla, e per quattro ore non è successo niente; il proprietario: "non vedo che stai facendo nulla". Prima si lancia il lavoro (un agente, un comando in background), poi si scrive che è partito.
- **Il limite sale anche da fermi**: lo usano anche le altre sessioni dell'account (dal 4/12 06:42 alle 10:27 è passato da 0,51 a 0,56 senza agenti miei). Si sonda prima di ogni lancio, anche dopo una pausa.
- **Minor nel giro di correzione**: non ci vanno (fix-loop.md). Una volta avevo scritto nel registro "da piegare nel prossimo giro", ed era sbagliato. I Minor restano nel registro per la revisione finale. Si può piegarne uno nel task dopo, se quel task riscrive comunque la stessa riga.
- **Revisori pre-giudicati**: mai scrivere a un revisore "non segnalare X" o "al massimo Minor". Un problema discutibile si decide dopo, con un ruling.
- **Verifiche divise** (un confutatore smentisce, l'altro conferma):
  - Si pesano le prove: una misura o una proiezione tarata vale più di un caso sintetico.
  - Se il problema tocca il testo del piano, decide chi coordina con un ruling, prima di correggere.
- **Implementatore e hook di stop**: mentre un implementatore lavora, l'hook vede i suoi file non committati. Non vanno committati da chi coordina.
- **Ciò che un implementatore dice di vedere negli scatti** si verifica con un confronto delle immagini: nella 4c uno aveva descritto male dove stava l'icona dell'effetto.
- **Un conto fatto con le classi del gioco passa dal metodo che il gioco chiama davvero su quell'entità** (24/12): per i portali del Nether tre lettori avevano calcolato gli arrivi con `PortalShape.getRelativePosition`, che tiene lo scarto dal piano del portale; il gioco, per un'entità vivente, chiama `LivingEntity.getRelativePortalPosition`, che quello scarto lo azzera. Così nei documenti era entrato un limite che non esiste, con il suo rimedio complicato. Prima di fidarsi di un conto si cercano gli override (`javap` sulla classe dell'entità, non sulla classe che fa il conto), e un limite "calcolato" si confronta con una misura quando c'è: qui c'era (z 24,75 alla partenza, 200,5 all'arrivo) e lo smentiva.
- **"Nessuna prova lo guarda" si scrive solo dopo aver cercato fra i test** (24/12): una correzione preparata da chi coordina diceva che nessuna prova automatica salva la tuta addosso a un giocatore; c'era un test in mondo che lo fa, `heavyRecordIsSavedAndReadBack`, da due parti. Lo ha trovato il lettore che ricontrollava le correzioni voce per voce, prima che entrasse. Il rilievo da cui veniva diceva una cosa più stretta (nessuna corsa del client): chi lo riscrive non lo allarghi. Prima di una frase così, `graphify tests <nome>` e una ricerca nei nomi dei test.
- **Una variante per versione non basta**: nella 4c ciò che valeva su 1.21.1-neoforge era falso su 1.21.1-fabric (ruling R20). Le attese si misurano sulle quattro varianti, o si scrivono come dedotte.
- **Messaggi di correzione**: sempre `file:riga`, e mai escludere intere categorie di file (nella 4c un commento di `m4c_shots.sh` è rimasto vecchio).
- **Commenti che citano il piano**: nella 4c gli implementatori avevano scritto "(Decisione N del piano)". La regola di citare solo il design va in ogni brief.
- **Parole del proprietario sull'aspetto**: si prendono alla lettera. "Migliorare i piedi" era stato preso come "ispirarsi" (li voleva identici) e la tuta era stata stretta per i muri (non voleva). Nel dubbio, un'anteprima.
  - Per un pezzo "identico" a un riferimento una passata a parole non basta: servono un progetto a griglia in pixel del modello, passate sulle misure e un confronto affiancato, davanti e dietro, da mandargli (3a, Task 14).
- **Il testo di ri-revisione della skill** chiede un controllo della firma che qui non funziona (`%G?` dà N): nel messaggio al revisore lo si sostituisce col conto di `gpgsig`.
- **Geometria**: le prove si fanno sulla tuta finale. Nella 3a il task delle mani fu provato su un telaio vecchio e l'oggetto in mano finì fuori posto.
- **Orari del registro**: scritti a stima scivolano (nella 4d grafica, due ore prima dei messaggi veri del proprietario). L'ora si prende da `date -u` o da `gh run list`.
- **Checklist PC**:
  - Le etichette italiane scritte a memoria sono uscite sbagliate (3d, 4a-1): si prendono dal file della lingua (`come-si-fa.md`).
  - Passi impossibili: con una schermata aperta F3 non funziona e la chat non si apre; in rete locale con "Comandi: Sì" tutti sono operatori, quindi per un secondo giocatore non operatore serve "Comandi: No".
  - Il client vero del cloud gira nell'ambiente di sviluppo: i jar di produzione e una GPU vera si provano solo sul PC.

## Client vero e misure

- **Pagare dall'inventario con un menu aperto** (4b-1): il server manda al client solo il menu aperto; la seconda mano (e l'armatura) non ci sono, quindi dopo un pagamento la sua icona resta vecchia. Rimedio: il pacchetto di una casella (`containerId` -2, casella 40) e `inventoryMenu.setRemoteSlot(45, ...)`, così la chiusura la rimanda quando serve. Mai `inventoryMenu.broadcastChanges()` sotto un altro menu: segna come mandate anche le caselle dell'armatura, che il client scarta (oggetti fantasma). Vale anche per le tinte della 4b-2. Codice: `frame/Payment.java`.
- **Giravolta da fermo**: dopo un `tp` di 180° il corpo resta girato fino a una cinquantina di gradi rispetto alla testa. Si raddrizza solo camminando o colpendo, quindi `@tieni w 0.8` e di nuovo lo stesso `tp`.
- **Telecamera di fronte (F5 due volte)**: sta a quattro blocchi dal giocatore, a sei con il pesante addosso (dal 24/12, 4p-3), e può finire dentro un telaio piazzato. Prima si sposta il giocatore.
- **WARN innocuo**: "Shader rendertype_entity_translucent_emissive could not find sampler named Sampler2". Esce due volte per corsa (all'avvio e dopo F3+T) su entrambe le versioni. Non è della mod e sta tra i messaggi innocui del README del client.
- **Prima persona**:
  - Il mirino ha circa 260 pixel chiari, quindi `chiari` si misura solo in terza persona.
  - L'HUD della tuta ha 32 pixel rosso lampada: la cella, in `4x8+142+486` dentro `176x70+4+466`. `prima` li toglie.
- **Spia dell'avambraccio**: in prima persona resta fuori dallo schermo, anche con un colpo a mano vuota e, sul telaio nudo, con la mappa a due mani (guardata nel client vero con la 4p-2, a 960×540; con una finestra più larga di 16:9 nessuno l'ha guardata: `docs/compat.md`, "Limiti delle luci"). La checklist non la chiede più.
- **Un clic subito dopo un `setblock`** a volte va perso (25/12, 3 su 60 su 1.21.1-neoforge): il server manda i blocchi cambiati solo al tick dopo, e se il client legge il clic prima mira ancora nel vuoto. Fra i due ci va `@attendi 1`, come in `hit_floor` di `m4p1_shots.sh`.
- **La tuta alza la telecamera** (occhi ×1,65): uno scatto con la tuta e uno senza non si confrontano (ruling R11 della 4c).
- **Combinazioni con F3** (F3+T): non partono con una schermata aperta; prima la si chiude.
- **`/effect give … true`** nasconde anche l'icona dell'effetto: per vederla negli scatti si usa senza `true`.
- **Variabili `EXO_SHOT_*` ereditate** dalla shell cambiano una sequenza senza dirlo. Quali sequenze le tolgono con `unset` o le impostano da sé lo dice la tabella delle variabili in `tools/client/README.md`; con la mano principale, `EXO_SHOT_MAIN_HAND`, non lo fanno `m3a`, `m3b`, `m3c`, `m3c_rules` e `m3c2`. `EXO_SHOT_STEPS_ONLY` rimasta esportata faceva dire OK a `m3a`, `m3b`, `m3c_rules` e `m3c2` in zero secondi, senza avviare nulla: dal 24/12 (4p-3, `a06f013`) la tolgono anche loro. Una sequenza che dura zero secondi non ha provato niente.
- **Lo scatto `stazione-colori-suoi`** non lo fa `m4a_shots.sh` ma una corsa a parte di `client_shot.sh`: un confronto in ciclo con tutti gli scatti di riferimento della 4a fallisce lì, ed è innocuo.
- **Log dei test in mondo**: la coda mostra una variante sola. Si contano le quattro righe OK (lo script di unione della 3c-2 aveva risposto "NO" per questo).
- **Mondo vecchio di sviluppo**: al primo avvio del server dedicato Forge può dare "Object did not get ID it asked for"; non è della mod. Per questo prima di ogni avvio si toglie `versions/<v>/run/world`.
- **La fine di una corsa nel client vero** (24/12): fino alla 4p-2 dopo l'ultimo comando nessuno guardava più il server, e un errore nel salvare il mondo passava con uscita 0. Dalla 4p-3 (`a06f013`) `client_shot.sh` vuole il server vivo a ogni passo e a ogni scatto, dopo i tre scatti finali fa `save-all flush` e legge i log un secondo dopo, e all'avvio toglie i `latest.log` di prima. Dal 25/12 (`7bfe993`) ferma la corsa anche il file del giocatore che non si salva, che il gioco dice solo con `Failed to save player data for`, senza il nome della mod. Restano invisibili l'uscita del giocatore e l'arresto del server: quelli li provano i server dedicati.
- **`check_log.py` e il `latest.log` di Forge e NeoForge** (18/12): quasi tutte le righe di quel file hanno la data (`[18Dec2026 03:11:57.456] [thread/LIVELLO] ...`), che lo strumento non leggeva: un WARN della mod passava con uscita 0. Corretto lo stesso giorno con `52caa32`: ora le legge, e una riga con livello in una forma che non conosce è un problema.
- **Server pacifico**: un villico sparisce subito; per una figura accanto alla tuta, un supporto per armature.
- **Un tipo di entità nuovo su Fabric** scrive all'avvio, a livello ERROR, `No data fixer registered for <id>` (Forge e NeoForge la abbassano a debug): senza la sua riga in `tools/log_allowlist.txt` falliscono test in mondo, client vero e server su Fabric. La revisione del piano della 4p-1 l'ha trovata prima dell'esecuzione (11/12).
- **Server di prova senza animali**: `client_shot.sh` scrive `spawn-animals=false`, e con quel valore il server elimina al primo tick ogni animale, anche uno evocato con `summon`. Una sequenza con un animale accende gli animali e toglie quelli nati dal mondo (design del pesante §10.2).
- **Supporto per armature colpito una volta**: in sopravvivenza non lascia nulla che il server sappia leggere. Due colpi entro 5 tick lo rompono, e la prova legge che non c'è più.
- **Albero di uno spike con la scala del disegno cambiata ma la grandezza di oggi** (spike 1 del pesante: S 3, occhi a 2,673): le viste in terza persona girano attorno agli occhi sbagliati. Disegno e grandezza si cambiano insieme (11/12).
- **Le righe della mod nel log**: il logger si chiama "Redstone Exoframes" e i messaggi non hanno l'id, quindi una ricerca di `redstone_exoframes` non le trova.
  - Nel cloud (i client di sviluppo di Loom) il nome del logger c'è: `[Redstone Exoframes/]` su Forge e NeoForge, `(Redstone Exoframes)` su Fabric. Lì si cerca `exoframe`, come fa `tools/check_log.py`.
  - Sul PC no, per Fabric: il launcher dà al gioco la sua configurazione del log (`client-1.12.xml`, dal file della versione), che scrive `[ora] [thread/LIVELLO]: messaggio` senza il logger. Forge e NeoForge usano la loro e il nome c'è.
  - Quindi le checklist PC chiedono tutte le righe `ERROR` e `WARN` (`Select-String` con `'/ERROR\]','/WARN\]'`) e nominano quelle note e innocue, non "quelle che nominano la mod". Dalla revisione del Task 3 della 4d luci.
- **Test in mondo che falliva da solo nella CI** (4/12 e 11/12): `hopperBelowTakesOnlyAFullCell` (`ChargerGameTests`), solo su 1.20.1-forge, per oggetti di una grotta del mondo a caso (due "Big Dripleaf", poi dei "Pointed Dripstone") caduti nella sua area. La causa è quella della voce "Il mondo dei test su Forge 1.20.1 era a caso", corretta con `9caf819` e `1cfced5`: da lì un rosso di quel test non è più un caso, e non si rilancia la CI senza averlo capito.
- **Scatti al buio senza interfaccia** (Task 1d della 4p-1, 17/12): la guardia di `client_shot.sh` (almeno 64 colori) ferma uno scatto quasi tutto nero con F1 (la cella del pesante al buio: 21 colori). Con l'interfaccia visibile sono 224-230; a beccheggio -20 il mirino copre la cella, a -15 no. Gli scatti della cella di `m4p1_shots.sh` tengono l'interfaccia.
- **Un conto di pixel su tutta la tuta non dice che è tutta dipinta** (25/12): con la soglia a metà del totale, 31 dei 63 insiemi possibili di pezzi rimasti com'erano passavano la prova del colore di `m4b_shots.sh`, e in `m4p2_shots.sh` passavano le gambe. Si misura pezzo per pezzo (`by_piece` in `measure_lib.sh`), con un minimo per ognuno, e si prova il controllo su scatti rovinati apposta.
- **Pesante indossato visto da dietro**: a beccheggio 30 i piedi escono dallo schermo (960x540) e l'altezza misurata è falsa; da 34 sono dentro. `m4p1_shots.sh` usa 36 e controlla anche la riga in fondo.
- **Contenitore nuovo e client vero**: `xdotool` e `glxinfo` possono mancare (il 17/12 mancavano): `apt-get install -y xdotool mesa-utils libgl1-mesa-dri`.
- **L'ultima riga di chunk all'orizzonte, su 1.20.1** (24/12, `m4p3_shots.sh`): chi arriva con un `tp` lungo non la vede, perché il gioco disegna una sezione solo quando ha tutti i chunk vicini e al bordo della distanza visiva non ci riprova; aspettare non serve (da 1 a 15 s manca sempre). Uno scatto intero confrontato con uno sfondo preso subito dopo il `tp` cade per un centinaio di pixel. Rimedio: passare prima da un posto un chunk più in là nella direzione in cui si guarda. La 1.21.1 non ce l'ha. `m4p1_shots.sh` non ne soffre: sfondo e tuta stanno nello stesso posto (0 pixel sbagliati sugli scatti salvati delle quattro varianti).
- **Nebbia e luci**: nelle viste ai bordi della nebbia le spie, a luce piena, restano visibili come un puntino scuro un attimo dopo il corpo della tuta o del telaio; con la cecità la camera in terza persona sta dentro i 5 blocchi della nebbia, quindi tuta e luci si scuriscono ma non spariscono. Il conto `luci` (rosso sopra 0,2) non vede le spie velate.

## GeckoLib e disegno

- **Strato luminoso**: mai `AutoGlowingGeoLayer` o `AutoGlowingTexture` su questo renderer. Lo strato è `GlowLayer` in `SuitRendererImpl`, l'ultimo:
  - prende il tipo dal renderer; il colore dal renderer a luci accese, `UNLIT_COLOR` a luci spente (design del pesante §12.8);
  - chiama `endBatch` solo con un `MultiBufferSource.BufferSource`.
  Vedi design M4 §16.
- **Facce complanari di ossa disegnate insieme** (segnaposto del pesante, 17/12): nel client vero si contendono la profondità e si vedono a strisce. Il disegno è fermo dentro un'esecuzione (due scatti a 1,5 s uguali al pixel) e cambia fra due esecuzioni (6471 px): due scatti uguali non bastano a escluderle, si guardano a vista con due colori forti (primario `FF00FF`, secondario `00FF00`). Rimedio: una delle due facce rientra di 0,05 px (design del pesante §4.5).
  - 18/12, il segnaposto intero: l'implementatore ha guardato solo le viste del pezzo cambiato e ha scritto "nessuna striscia nuova"; il revisore le ha trovate al polso, nel pesante piazzato visto da dietro (`cella-giorno`, `cella-buio`), solo su 1.21.1-neoforge: su 1.20.1-forge la profondità decide uguale su ogni riga e il bordo sembra netto. Si guardano tutte le viste in cui la coppia sta nello scatto, su più varianti, ingrandite (`convert ... -crop ... -filter point -resize 1600%`); e una coppia a riposo (braccio contro gamba) esiste solo nel telaio piazzato e nell'anteprima.
- **Errori di disegno**: un errore dentro un disegno della tuta lo prendono `SuitDraw` e `FirstPersonArm`. Lo scrivono una volta sola nel log, "Suit rendering failed…".
- **Stonecutter**: un ramo spento sta dentro `/* … */`, quindi al suo interno mai un Javadoc `/** … */`: il primo `*/` chiude il blocco.
- **`check_sources.sh`** (regole 7 e 8): anche un commento o un test che nomina `net.minecraft.client` o `com.mojang.blaze3d` fuori dai quattro pacchetti client e dagli entrypoint client di `platform/` lo fa fallire.
- **Mixin nuovi**: il design M3 §3 li ammette solo dove nessun evento basta. Ognuno va nel design, in `docs/compat.md` ("Mixin") e nelle liste del controllo (e2) di `tools/check_jars.sh`, altrimenti quel controllo fallisce. Un mixin della configurazione solo di Fabric (`redstone_exoframes.fabric.mixins.json`, dalla 4p-1) va invece nel controllo (e3), che (e2) non vede.
- **Build con avvertenze di Kotlin**: `build.gradle.kts:82-99` (`loom.runs`) dà avvertenze di deprecazione quando lo script si ricompila. Sono preesistenti, non di un task (17/12).
- **Note di deprecazione di javac** ("Some input files use or override a deprecated API"): escono quando si ricompilano `ExoframeEntity.java` (l'override di `isPushedByFluid`, deprecato su Forge e NeoForge, del 4/12) o `StationBlock.java` (su Fabric). Sono preesistenti; una build che non ricompila quei file non le stampa (17/12).
- **Giocatore finto dei test in mondo**: `isCreative()` è sempre vero, ma su 1.20.1-forge non ha instabuild. `GameTests.operatorPlayer` segue la modalità di gioco. Ogni test imposta da sé la modalità che gli serve (`docs/compat.md`, voce GameTests).

## Rete, build, git

- **Mirror Gradle**: uno script init Gradle globale è rifiutato dal classificatore. Non si aggira.
  - Con un 429 da Maven Central `--offline` non basta, perché Loom scarica comunque i mapping del client. Si aspetta con un Monitor che interroga Maven Central finché risponde 200, poi si rilancia.
- **Push**: "This repository moved" è innocuo. Il riferimento `origin/<ramo>` non si aggiorna da solo (vedi `come-si-fa.md`, Git).
  - `git -c push.negotiate=true push` una volta ha stampato "Everything up-to-date" senza pushare niente, e il piano M1 lo prescrive ancora: refspec esplicita e `ls-remote`.
- **Memoria**: una sola build o un solo client alla volta. Fra un client e una build, `./gradlew --stop` se la memoria non basta.
- **`git rev-parse --short` con due revisioni** fallisce ("Needed a single revision") e interrompe la catena: una alla volta.
- **`gh run watch`** una volta è uscito con 1: si usa `gh run view <id> --json status,conclusion`.
- **Main locale vecchio**: può restare indietro di più parti (nella 3c e nella 3d era a `2e35aa6`). La base della revisione finale e dell'avanti veloce si prende da `origin/main` allineato o da `git ls-remote origin main`; dopo ogni avanti veloce si allinea anche il main locale.
- **Ramo d'archivio locale vecchio**: `archivio/m3c-fascicoli` in locale può restare indietro rispetto al server. Era a `7f93415` mentre il server era a `478b590`, col fascicolo della 4a-2; riallineato il 4/12.
  - Si legge da `origin/archivio/m3c-fascicoli`, o prima si aggiorna il ramo locale: `git fetch -q origin archivio/m3c-fascicoli:refs/remotes/origin/archivio/m3c-fascicoli`, poi `git branch -f archivio/m3c-fascicoli origin/archivio/m3c-fascicoli`.
  - Causa probabile (dedotta): l'archivio fatto in un worktree staccato aggiorna solo il server.
- **Agenti in un worktree**: partono da `origin/main`, e senza refspec `git fetch origin main` non lo crea ("Failed to resolve base branch origin/main"). Prima `git fetch origin "+refs/heads/main:refs/remotes/origin/main"`.
- **Commit non firmati**: 53 dei primi 75 commit di `main`, fino a `dc7f507` (13/11), non hanno firma e GitHub li mostra "Unverified". Riscriverli è stato negato dal classificatore ("Git Destructive"): restano così finché il proprietario non lo chiede.
- **Nomi nella storia**: alcuni messaggi di commit del 13/11 hanno il nome del proprietario e non si riscrivono. Il controllo dei nomi si fa sui file che si scrivono, non su `git log`.
- **Pulizia dell'archivio**: la prima dei fascicoli della 3c e della 4a-1 aveva tolto solo il nome di battesimo del proprietario (corretta con `f5e5e77`): si cerca ogni forma del suo nome. Dopo i sed si rilegge attorno alle righe cambiate (era rimasto un backtick).
- **Il controllo dei nomi su un diff** (18/12): `git diff | grep` vede anche le intestazioni dei pezzi, dove git mette una riga di contesto del file; così è uscito il nome della mod precedente da una riga di `docs/compat.md` che c'era già. Sul diff di un task si controllano le righe aggiunte: `git diff A..B | grep '^+' | grep -ciE ...`.
- **Una riga di log che il gioco non scrive non prova nulla** (22/12): "moved wrongly" compare solo oltre 0,25 blocchi di scarto in un tick, e il pesante camminava a 0,18 e correva a 0,24 (dal per 3 della 4p-2 va a 0,12 e a 0,15; il telaio di oggi resta a 0,18 e 0,24: i tempi di `@tieni` si scelgono per corporatura). Una checklist che la usava come prova avrebbe segnato OK proprio il guasto che cercava. Prima di dare a una riga di log il compito di un controllo, si guarda nel codice del gioco quando la scrive.
- **L'ordine delle mod nel client di sviluppo di Fabric è a caso** (22/12): il loader lo mescola a ogni avvio, salvo la proprietà `fabric.debug.disableModShuffle`. Un conflitto fra mixin che dipende dall'ordine si prova con quella proprietà, altrimenti un avvio verde vale per un ordine solo.
- **Xvfb si rigenera quando l'ultimo programma si scollega** (22/12), e una connessione che arriva in quel momento cade con "Can't open display": `client_shot.sh` ora lo avvia con `-noreset` (sotto carico, 16 errori in 900 giri senza, 0 con).
- **`set -euo pipefail` e un `grep` che non trova nulla** (24/12): dentro una pipeline ferma lo script in silenzio, senza un messaggio. Lo script che rifà il grafo si era fermato prima del commit, e intanto era partito l'implementatore del task dopo, con i file del grafo modificati nell'albero. Il `grep` che può non trovare nulla si chiude con `|| true`, e si legge sempre l'ultima riga attesa prima di andare avanti.
- **Il mondo dei test su Forge 1.20.1 era a caso** (24/12): lì il server dei test parte dal mondo normale di `server.properties`, quindi con un seme nuovo ogni volta, terreno vero e strutture; una miniera abbandonata che attraversa i posti dei test lascia binari e torce a terra e fa fallire i test della tramoggia. Le altre tre varianti usano il mondo piatto con seme 0. Un rosso su quella sola variante che nomina oggetti `Rail` o `Torch` viene da lì, non dal codice. Corretto con `9caf819` (mondo piatto, seme 0, niente strutture, in `build.gradle.kts`, task `cleanGameTestWorld`) e con `1cfced5` (la quarta chiave, `generator-settings`, con il bioma del vuoto: nella pianura le creature nascevano ancora): sui rami di prima resta.
