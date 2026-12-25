# Milestone 4 — Stazione e HUD: progetto

Data: 19 novembre 2026. Stato: scritto dalla sessione cloud su delega del proprietario, che lo legge dopo e può correggere qualunque scelta. Poi l'ha letto un costruttore che non l'aveva scritto (controllo del 19 novembre): le sue domande hanno qui la risposta, e le scelte nate da quel controllo, fatte da chi coordina, sono segnate "scelta del controllo". Fonti: documento di gioco (il file con `2026-11-04` nel nome, in questa cartella; sigla GIOCO), design operativo (`2026-11-12-redstone-exoframes-design.md`, sigla GEN), progetto della milestone 3 (`2026-11-13-m3-telaio-design.md`, sigla M3; §13 è la parte 3d), `docs/compat.md` (COMPAT), le tre ricognizioni del 19 novembre in `ricognizioni/` (`2026-11-19-m4-requisiti.md`, `2026-11-19-m4-codice.md`, `2026-11-19-m4-piattaforma.md`; i codici RP-, C-, L-, Q-, DEC-, ST-, GUI-, RIP-, VER-, HUD-, TAS-, ANI- sono i loro), e alcuni fatti riletti con `javap` sui jar in cache per questo progetto (segnati [javap]).

**Chi decide che cosa.** Le decisioni D1-D8 sono di chi coordina e qui sono vincolanti; sono citate con la loro sigla. Le voci segnate "scelta del costruttore" sono mie, ciascuna con la sua ragione, e sono correggibili come quelle di M3. Le domande al proprietario sono in §9, ciascuna con il valore che il lavoro segue finché non risponde. Dove una frase di M3 dice altro su stazione, HUD, riparazione, verniciatura o sui tasti, vale questo progetto (in particolare per la riga dell'energia di M3 §12.13). Nei testi per il PC chi esegue le checklist è "l'assistente sul PC".

**Anteprime.** Le immagini di prova (MOCK-UP) di questo progetto stanno in `anteprime/2026-11-19-m4/`, accanto a questo file, con lo script che le disegna (`anteprime.py`, che legge i rettangoli di `layout.py`; vuole anche alcune texture del gioco base estratte a parte, che non entrano nel repository): `gui-stazione.png` e `gui-stazione-640x480.png` (la GUI a scala 2 su 960x540 e alla grandezza minima dell'interfaccia), `hud-destra-1-energia-piena.png`, `hud-destra-2-energia-bassa-pezzo-danneggiato.png`, `hud-destra-3-pezzo-rotto.png`, `hud-destra-4-senza-elmo.png`, `hud-sinistra-2-energia-bassa-pezzo-danneggiato.png` (l'HUD su 960x540 con i riquadri del braccio disegnati), `blocco-stazione.png` (la stazione nel mondo a tre quarti), e `controllo-disposizione.txt`, l'esito del controllo delle sovrapposizioni riportato in §12. Le disegna uno script che legge gli stessi rettangoli scritti in questo progetto; la grafica vera (D8) la generano poi gli script del repository, dopo che il proprietario ha visto le anteprime.

## 1. Intento

Alla fine della milestone 4 il telaio ha la sua officina e il pilota il suo cruscotto. Si costruisce una stazione di manutenzione, ci si mette accanto il telaio piazzato e da una schermata sola si montano e smontano pezzi e cella, si riparano i pezzi con il materiale del loro livello, si dipinge ogni pezzo con le tinte del gioco base (primario e secondario), si salvano e si riapplicano tre combinazioni di colori, si blocca o si sblocca il telaio per gli altri giocatori, guardando la tuta girare in un'anteprima 3D. Sul campo un kit ripara un quarto di un pezzo. Dentro la tuta, al posto della riga di testo di M3, un HUD vero: barra dell'energia con le celle di scorta, sagoma dei sei pezzi colorata per stato, avviso di energia bassa, vignetta del casco, con l'elmo che decide quanto se ne vede, il tasto H per nasconderlo, e niente sopra il braccio della tuta in prima persona, con la mano destra e con la sinistra. Tutto sulle quattro varianti da un solo sorgente.

Perché ora: da M3 un pezzo rotto resta rotto (M3 §8 domanda 12) e i colori si cambiano solo con un comando di debug; la personalizzazione è ciò che i giocatori mostrano (GIOCO, "va curata fin dalla prima release"); la riga dell'energia era un'eccezione dichiarata "fino a M4". La stazione è anche il blocco su cui M5 metterà la fabbricazione dei pezzi dei livelli 2-5 e dei moduli: M4 ne fa le fondamenta senza chiudere quella strada.

## 2. Obiettivi, non obiettivi, anti-obiettivi

**Obiettivi**

1. Blocco stazione di manutenzione 2x1, come un letto: posa, rottura di una qualunque delle due metà, un solo oggetto che cade, ricetta, nessun contenuto salvato nel blocco (D3).
2. GUI della stazione su un telaio piazzato sopra la stazione o entro 2 blocchi: pannello del telaio con i sei pezzi e la cella, pannello del pezzo scelto, anteprima 3D girevole disegnata con `client/SuitDraw`, inventario del giocatore, preset; spazio riservato ai moduli, vuoto (D1).
3. Montaggio e smontaggio dalla stazione di pezzi e cella, con le stesse regole del montaggio a mano.
4. Riparazione alla stazione con il materiale del livello (Rottame: lingotto di ferro, domanda 1) e kit di riparazione da campo, oggetto con ricetta (domanda 2), che ripara il 25 % di un pezzo (`damage.repairKitFraction`).
5. Verniciatura con le sedici tinte del gioco base, per pezzo e per regione (primaria, secondaria), o di tutta la tuta insieme; ritorno al colore del livello; anteprima del colore prima di pagare.
6. Tre preset di colori per giocatore, salvati sul server in un dato salvato loro (D4).
7. Interruttore di sblocco alla stazione (del proprietario, con le regole dei comandi di oggi); `rinforzato` mostrato e conservato (D6); il telaio raccolto come oggetto conserva proprietario, `unlocked` e `reinforced` e li ritrova quando si ripiazza (RP-07).
8. HUD dentro la tuta al posto della riga dell'energia (D2): barra dell'energia con percentuale e celle di scorta, avviso di energia bassa, sagoma dei sei pezzi con i colori del documento di gioco, vignetta del casco disattivabile, tasto H; senza un elmo funzionante solo la barra. Dalla parte giusta per la mano principale, lontano dal braccio della 3d.
9. Preferenze solo del client (HUD nascosto, vignetta) in un file del client (D4).
10. Test in mondo, JUnit, sequenze nel client vero e checklist per il PC per ogni parte; server dedicato avviato e fermato sulle quattro varianti a ogni parte (DEC-46).
11. Animazioni di apertura e posa di ingresso, ma solo come ultima parte, dietro uno spike da buttare, e fuori dal "fatta quando" della milestone finché lo spike non le prova (D7). Il progetto è il §23.

**Non obiettivi (arrivano dopo)**: moduli (D1, M5): niente tasti G e N, niente controlli dell'installatore, niente slot né icone dei moduli, niente pacchetto `module_toggle`, niente widget morti; fabbricazione alla stazione dei pezzi dei livelli 2-5 e dei moduli (M5, D1); decalcomanie da stendardo (M5, D1); effetto di `rinforzato` (M5, D6); colore secondario delle gambe sul telaio di oggi (domanda 6; sul pesante c'è, §5.9); livelli 2-5 (M5 e M7); scintille dello stato critico (C-10, M5 con il passaggio sulla grafica); mixin di rifinitura del lampeggio degli slot bloccati (RP-13, M5: un mixin nuovo, e il lampeggio non toglie nulla al giocatore); animazione del cambio cella (C-09: con le animazioni della parte 4e, se lo spike le prova, altrimenti M5); i riporti grafici di M3 §10-§11 che aspettano le prove sul PC o una risposta del proprietario (Q-02, Q-03, Q-05, Q-06, §11); un'interfaccia di config nel gioco.

**Anti-obiettivi**: nulla si perde e nulla si duplica (DEC-14) per nessuna azione della stazione, del kit, della raccolta o della posa del telaio, anche con due giocatori, con la morte, l'uscita dal server, il cambio di dimensione, l'inventario pieno, il registro in sola lettura (§5.18); nessuna forma, nome o texture riconoscibile di Fallout, Iron Man o Halo, e nessuna forma riconoscibile di un'armatura potenziata famosa nella stazione, nella GUI, nella sagoma dell'HUD o nella vignetta; nessun asset della mod precedente; nessun dato personale nei jar; nessuna differenza di versione o di loader fuori da `compat/impl/`, `platform/` e `compat/Ids.java`; nessun HUD che copra il braccio della tuta, la barra degli oggetti, le barre di stato, il mirino o le righe della chat (D2, §5.12).

## 3. Vincoli

Le regole di progetto restano tutte (DEC-01 … DEC-48 della ricognizione dei requisiti, §5). Quelle che questa milestone tocca di più:

- Un solo sorgente, quattro varianti (1.20.1-forge, 1.20.1-fabric, 1.21.1-fabric, 1.21.1-neoforge), Stonecutter e Architectury (9.2.14 / 13.0.11), GeckoLib 4.8.4 / 4.9.3; direttive solo in `compat/impl/`, `platform/`, `compat/Ids.java` (regole 2 e 6 di `tools/check_sources.sh`).
- `core/` in Java 17 puro, senza Minecraft, loader, Architectury né Gson; ogni tipo nuovo di `core/` citato in un test e con il suo JUnit (regole 1, 1b, 1c; DEC-02).
- Codice solo client nei quattro package client, mai nominato dal codice comune (regole 7 e 8): la schermata, l'HUD, i tasti e il file delle preferenze del client stanno lì; menu, blocco, regole e pacchetti nel codice comune.
- Ogni file che registra un pacchetto C2S nomina `Compat.frameState()` (regola 5). Questa milestone non aggiunge pacchetti C2S (§5.13).
- Il registro dei telai è la verità e vive sul server (DEC-10, DEC-11): prima la scrittura del registro, poi, solo se è riuscita, si prende o si consegna l'oggetto (DEC-16). Nessun innalzamento dello `schema` del registro in M4 (D4).
- Il client non valuta le regole con la propria config e non confronta l'energia con soglie proprie (DEC-23): costi, rese e indicatori arrivano dal server.
- Config: un solo file, letto all'avvio, mai riscritto se esiste (DEC-31, DEC-32, D5); limiti e test di `ConfigValidation` per ogni campo nuovo (DEC-33, DEC-34).
- Suoni solo da `frame/FrameSounds`, dal server, con costanti di `SoundEvents` che sono un `SoundEvent` semplice su tutte e due le versioni (DEC-40).
- Regole della 3c per il codice nuovo: nessun `isCreative()` (capacità `instabuild`, `invulnerable`, `isSpectator()`), in creativa l'oggetto non si consuma, le funzioni di ogni tick catturano `RuntimeException` con un ERROR una volta, ogni regola di tempo confronta `server.getTickCount()` con un valore salvato (DEC-39).
- Mixin solo dove nessun evento copre il bisogno; questa milestone non ne aggiunge (scelta del costruttore, §5.20); un mixin nuovo resta legato alla domanda Q-10.
- Grafica generata da script nel repository, file generati committati e rigenerati identici dalla CI, PNG senza metadati; anteprime al proprietario prima dell'integrazione (DEC-09, D8). Fino alla risposta, segnaposto generati da `tools/gen_placeholders.py`.
- "Nessun test in mondo può vedere un disegno" (DEC-45): ciò che si vede lo provano il client vero nel cloud (scatti e controlli fatti da script) e la checklist.
- Ogni cucitura nuova entra in `docs/compat.md` nello stesso task (DEC-06).

## 4. Approcci considerati

### 4.1 Come le azioni della GUI arrivano al server

Ogni azione della stazione cambia il registro e l'inventario sul server; il client mostra e chiede.

- **A. Pezzi come slot veri del menu, legati al registro.** Il pannello del telaio sarebbe fatto di `Slot` su un contenitore finto che legge e scrive il registro: il gioco base gestirebbe da sé cursore, clic con le maiuscole, tasti numerici, doppio clic, trascinamento e lancio. Scartato: ogni tipo di clic del gioco base (sette: raccogliere, spostamento rapido, scambio con la barra, clonazione, lancio, distribuzione, raccolta di tutto) sposta oggetti prima di chiedere al contenitore, e il client li predice sulla sua copia; un registro in sola lettura o un record sparito nello stesso tick farebbero sparire o raddoppiare un pezzo, proprio la superficie che D3 vuole evitare.
- **B. Pulsanti del menu con `clickMenuButton` (scelto).** Il client manda il pacchetto del gioco base `ServerboundContainerButtonClickPacket` con un numero; il server, che ha già controllato da sé che il menu sia quello aperto, che il giocatore non sia spettatore e che `stillValid` sia vero, chiama `clickMenuButton(giocatore, numero)` del menu, e se risponde vero manda i cambi con `broadcastChanges` [javap: `handleContainerButtonClick`, uguale sulle due versioni]. Il menu decodifica il numero con una tabella in Java puro (§5.6), rilegge il registro, controlla, scrive, poi prende o dà gli oggetti. Il pezzo da montare si prende dallo stack sul cursore, che il server conosce da sé (`getCarried`). Nessun pacchetto C2S nuovo da validare. Vincolo: su 1.20.1 il numero viaggia in un byte con segno [javap: `writeByte`/`readByte` su 1.20.1, `VAR_INT` su 1.21.1], quindi ogni numero sta fra 0 e 127; la verniciatura (sedici tinte per due regioni per sei pezzi) non ci sta se il numero porta anche il pezzo: per questo la scelta del pezzo è uno stato del menu sul server, cambiato da pulsanti suoi (§5.6).
- **C. Un pacchetto C2S per azione, con i suoi dati.** Libero nei dati (slot, regione, colore RGB, nome di un preset), ma con validazioni proprie che il gioco base già fa per B (menu aperto, spettatore, distanza), un file che nomina `Compat.frameState()` (regola 5) e un intervallo da tenere a mano. Scartato per M4; resta la strada se un'azione futura avrà bisogno di dati liberi (nomi dei preset, colori RGB liberi).

Scelto B: meno superficie, le validazioni del gioco base gratis, nessun pacchetto in più verso il server. Lo stato del telaio verso il client viaggia invece con i dati extra all'apertura e con un pacchetto S2C nuovo (§5.5).

### 4.2 Da dove vengono materiali e tinte

- **A. Slot di ingresso transitori, come l'incudine (la via di D3).** Uno slot per il materiale di riparazione (e uno per la tinta) in un contenitore del menu, svuotato alla chiusura con `clearContainer`. Familiare, e il giocatore decide che cosa mettere. Costi: lo spostamento rapido da e verso quegli slot, la restituzione alla chiusura, e un preset che usa più tinte diverse non ci sta in uno slot solo.
- **B. Niente slot: si paga dall'inventario, si monta dal cursore (scelto).** "Ripara" prende il materiale dall'inventario del giocatore, la tinta cliccata nella tavolozza prende quella tinta dall'inventario, un preset prende tutte le tinte che servono; il pannello mostra quante ne ha il giocatore e spegne quello che non può pagare. Un pezzo si monta lasciandolo dal cursore sul suo posto nel pannello del telaio. Nel menu non vive nessun oggetto: alla chiusura non c'è nulla da restituire, la sola cosa fuori dall'inventario resta lo stack sul cursore, gestito dal gioco base come per ogni contenitore (§5.18).
- **C. Slot che restano nel blocco.** Scartato da D3: servirebbe la cucitura degli stack nelle block entity che 1.21.1 non ha, e avrebbe la stessa garanzia debole del caricatore (M3 §7 punto 27).

Scelto B (scelta del costruttore, dentro D3: nessuno slot persistente, e nemmeno transitori): nessuna finestra di perdita in più di quelle del gioco base, preset con più tinte possibili, e la stazione non ha bisogno di una block entity (§5.1). GIOCO parla di "slot del pezzo selezionato (materiali di riparazione, moduli)": il materiale si vede in un riquadro a forma di slot con l'icona e quante unità ha il giocatore, ma non contiene nulla; i moduli di M5 useranno la stessa forma (lasciati dal cursore su un posto del pezzo), se chi farà M5 non sceglie altro.

### 4.3 Dove sta l'HUD

GIOCO vuole l'energia in basso a sinistra, la sagoma in basso a destra, i moduli in alto a destra. Il braccio della tuta in prima persona della 3d occupa, a 960x540 con la scala dell'interfaccia 2, il riquadro 286x205+674+335 con la mano destra e 286x205+0+335 con la sinistra (D2): l'angolo in basso a destra non c'è per un destrorso, quello in basso a sinistra non c'è per un mancino.

- **A. Un gruppo solo nell'angolo in basso opposto al braccio disegnato, che cambia lato con la mano principale (scelto).** Sagoma e barra stanno insieme sotto le righe della chat, accanto al bordo, prima dello slot della seconda mano: in basso a sinistra per la mano destra, in basso a destra per la sinistra, come il gioco base sposta lo slot della seconda mano. È il più vicino a GIOCO (l'energia resta in basso a sinistra per i destrorsi), sta accanto a cuori e barra degli oggetti dove l'occhio va già, e non tocca mai il braccio disegnato: misurato a 960x540, e dedotto per le altre proporzioni della finestra, perché il braccio scala con l'altezza e resta nell'angolo opposto (§12). Costo: due disposizioni da provare; sotto i 424 pixel di larghezza dell'interfaccia (per esempio 1024x768 a scala 3) accanto allo slot della seconda mano non c'è posto, e il gruppo va in alto a sinistra (§5.12).
- **B. Tutto in alto a sinistra, dov'è oggi la riga.** Una disposizione sola, lontana da braccio, chat e barra; ma lontana anche da GIOCO e dal punto in cui si guardano cuori e oggetti, e sotto la schermata di F3.
- **C. La divisione di GIOCO con la sagoma sopra il braccio.** L'energia in basso a sinistra e la sagoma a destra sopra il riquadro del braccio (y sotto 335): due posti, la sagoma a mezz'aria, dove stanno anche il punteggio laterale e i sottotitoli.

Scelto A (scelta del costruttore, permessa da D2; domanda 8): rispetta D2 per le due mani e il controllo sulle anteprime lo conferma (§12). La sagoma resta vista da dietro e non si specchia mai: con la mano sinistra cambiano di posto solo i due sottogruppi (sagoma verso il bordo, barra verso l'interno).

## 5. Il progetto

### 5.1 Il blocco stazione

**Che cos'è.** Blocco `redstone_exoframes:station` ("Stazione di manutenzione", "Maintenance Station"), classe `content/StationBlock` (il nome finisce in `Block`, ST-08), registrato in `content/ModBlocks` prima degli oggetti come il caricatore. Due metà affiancate in orizzontale, come un letto ma per il lungo davanti a chi la posa: proprietà `FACING` (orizzontale, il fronte verso chi l'ha posata) e `PART` (`main`, `side`). Forma di collisione e di contorno: un cubo pieno per metà (scelta del costruttore: un telaio può stare sopra la stazione con i piedi a un blocco da terra, senza altezze strane, e ci si cammina sopra). Durezza e attrezzo come il caricatore: resistenza 3,5, piccone per farla cadere (`requiresCorrectToolForDrops`, tag `minecraft:mineable/pickaxe`), suono di metallo, colore di mappa metallo, nessuna luce. **Nessuna block entity** (D3, §4.2): il blocco non custodisce nulla, il menu nasce dal clic come quello del banco da lavoro.

**Posa.** `getStateForPlacement`: la metà principale va dove il gioco posa il blocco, la laterale alla destra di chi posa guardando la stazione (`pos.relative(FACING.getCounterClockWise())`); si posa solo se quella posizione si può sostituire (`canBeReplaced` con il contesto della posa), sta dentro il bordo del mondo e non ha entità che impediscono di costruire (lo stesso controllo che `BlockItem` fa per la posizione cliccata); altrimenti `null` e l'oggetto resta in mano. `setPlacedBy`, sul server, mette la metà laterale con i segni 3, come fa il letto [ricognizione della piattaforma §4].

**Rottura di una metà.** `updateShape`: se nella direzione dell'altra metà non c'è più l'altra metà della stessa stazione (stesso blocco, l'altra `PART`, stesso `FACING`), la metà rimasta diventa aria. `playerWillDestroy` (cucitura nuova, §5.20: `void` su 1.20.1, `BlockState` su 1.21.1): sul server, solo se la metà cliccata è la **laterale** e il giocatore è in creativa (`instabuild`) o non ha l'attrezzo giusto per far cadere il blocco, toglie prima la metà principale con i segni 35 (senza oggetti) e l'evento 2001 (particelle e suono); poi il gioco rompe la metà cliccata. Cliccando la principale non fa nulla di speciale: la principale da sé non fa cadere nulla (in creativa, o senza attrezzo con `requiresCorrectToolForDrops`), e la laterale diventa aria per `updateShape` senza bottino. È il modo del letto e della porta del gioco base, che agiscono solo dalla metà senza bottino (il letto dal piede, ricognizione della piattaforma §4; la porta dalla metà alta [javap: `DoublePlantBlock.preventDropFromBottomPart` guarda `UPPER`]). Scelta del controllo: togliere per prima la laterale quando si clicca la principale farebbe diventare aria la principale per `updateShape`, con il suo bottino (i vicini ricevono i segni senza il 32, `flags & -34` [javap]), e una stazione cadrebbe anche in creativa o senza piccone. La tabella del bottino fa cadere l'oggetto solo dalla metà principale (`block_state_property` con `part: main`, più `survives_explosion`), come quella del letto. Quindi: rompendo l'una o l'altra metà con il piccone in sopravvivenza cade una stazione (la principale da sé, o tolta da `updateShape` quando si rompe la laterale: la metà che diventa aria passa da `Block.updateOrDestroy`, che chiama `destroyBlock` con gli oggetti se manca il segno 32 [javap, uguale sulle due versioni]; lo prova il test in mondo che rompe la metà laterale con il piccone); senza piccone, o in creativa, nessuna; un'esplosione ne fa cadere al più una; qualunque altro modo di togliere una metà (comando, un'altra mod) fa sparire l'altra con al più un oggetto, dalla principale. I pistoni non la spostano (`PushReaction.BLOCK`, scelta del costruttore: una metà spinta via la spezzerebbe).

**Clic.** Dalla cucitura del clic (`onClick`, §5.20): solo la mano principale, giocatore vivo e non spettatore, come il caricatore; sul client `SUCCESS` (nessun uso dell'oggetto in mano), sul server la ricerca del telaio (§5.2) e l'apertura. Si apre con qualunque cosa in mano; per posare un blocco o il telaio contro la stazione ci si accovaccia (il gioco base allora non chiama il blocco quando si ha un oggetto in mano). Un telaio si mette sopra la stazione accovacciandosi e cliccandone il piano con l'oggetto telaio: la regola di posa del telaio (M3 §5.4) lo appoggia sul piano; servono tre blocchi liberi sopra la stazione, cinque per il pesante (design exoframe pesante §3.3).

**Oggetto e dati.** `content/StationItem` (cucitura `CompatBlockItem`, con le righe del suggerimento); modello dell'oggetto piatto, un'icona (scelta del costruttore: una metà del blocco in mano sembrerebbe un cubo qualunque). Ricetta (domanda 7, risposta del proprietario del 18/12): `CCC` / `IAI` / `IRI` (tre lingotti di rame, quattro di ferro, un'incudine intera al centro, un blocco di redstone), con il simbolo nuovo `A` = `minecraft:anvil`; è entrata con la 4p-2 (design exoframe pesante §12.9); prima era `CCC` / `ITI` / `IrI`, con il banco da lavoro (`T`) e una polvere. Categoria `misc`, sbloccata dal lingotto di rame come le altre. `tools/gen_data.py` scrive ricetta, sblocco, bottino con la condizione della metà e il tag del piccone nei due alberi per versione; `tools/check_data.sh` li confronta e il controllo (f3) di `tools/check_jars.sh` nomina la stazione come il caricatore. Modelli, stati e texture: segnaposto di `tools/gen_placeholders.py` fino alla grafica (§6, parte 4d).

### 5.2 Trovare il telaio, aprire, tenere aperto

**Dove deve stare il telaio** (GIOCO: "sul blocco o entro 2 blocchi"; L-02). Regola pura `core/station/StationReach` (JUnit): l'impronta della stazione è il rettangolo orizzontale dei suoi due blocchi; un telaio piazzato è a portata se è nella stessa dimensione, se la distanza orizzontale (euclidea) fra i suoi piedi (la posizione del record) e quel rettangolo è al più `station.reachBlocks` (2,0; zero se i piedi stanno sopra l'impronta, cioè sulla stazione) e se i piedi stanno fra un blocco sotto e due sopra la base della stazione (sul pavimento accanto, un gradino più in basso, o sul piano a un blocco). La stazione agisce solo sui telai piazzati, mai sulla tuta indossata (scelta del costruttore: un percorso solo nel registro, `updatePlaced`, e l'anteprima disegna il telaio che si sta toccando; chi indossa la tuta esce accanto alla stazione con V e la apre: il telaio resta dove era).

**Quale telaio.** Fra i telai piazzati della dimensione (`placedIn`) a portata e che il giocatore può usare (`frame/FramePermissions.canUse`), il più vicino all'impronta; a parità, il più vicino al centro dell'impronta, poi il `frameId` minore in forma testuale (scelta del costruttore: deterministico, e un secondo telaio si sceglie spostando il primo). Nessun telaio a portata: niente schermata, sulla barra delle azioni "Nessun telaio vicino: piazzalo sulla stazione o entro 2 blocchi". Telai a portata ma nessuno usabile: niente schermata, il messaggio di oggi `message.redstone_exoframes.locked`. Così il menu ha sempre un telaio, fissato all'apertura per tutta la sua vita.

**Apertura.** `MenuRegistry.openExtendedMenu(giocatore, provider, scrittore)` di Architectury, uguale sulle due versioni; i dati extra (§5.5) portano la posizione della metà principale, il `frameId`, la scelta iniziale e la vista del telaio. Tipo del menu registrato in `content/ModMenus` (`DeferredRegister` di `Registries.MENU` con `MenuRegistry.ofExtended`). Il costruttore del menu sul client legge tutto subito e non tiene il buffer (Fabric 1.21.1 lo rilascia appena torna).

**Tenere aperto.** `StationMenu.stillValid(giocatore)` sul server, che il gioco chiama a ogni tick del giocatore e prima di ogni pulsante [javap: `Player.tick` e `handleContainerButtonClick`], è vero solo se: (1) il giocatore è nel livello della stazione (l'aiuto statico del gioco base non confronta le dimensioni [javap: la sua funzione riceve solo blocco e giocatore]); (2) l'aiuto statico `stillValid(accesso, giocatore, blocco)` del gioco base dice sì (il blocco c'è ancora, la distanza: 8 blocchi dal centro su 1.20.1, con l'attributo di portata di Forge su Forge 1.20.1, `canInteractWithBlock(pos, 4.0)` su 1.21.1); (3) il giocatore è vivo e non spettatore; (4) il record del telaio è ancora piazzato, ancora a portata della stazione e ancora usabile dal giocatore. Falso: il gioco chiude la schermata al tick dopo (`closeContainer`, poi `removed`). Quando la ragione è il telaio (raccolto, indossato, tolto con un comando, bloccato dal proprietario) il server lo dice una volta sulla barra delle azioni: "Il telaio non è più disponibile alla stazione" (scelta del costruttore: chi si allontana dal blocco non ha bisogno di spiegazioni, come per un forziere).

### 5.3 La GUI: disposizione e widget

Schermata di 316x232 pixel dell'interfaccia, centrata. Il gioco garantisce almeno 320x240 pixel dell'interfaccia (`Window.calculateScale` alza la scala solo finché larghezza e altezza restano almeno 320 e 240 [javap]): la schermata ci sta sempre, con 2 e 4 pixel di margine; a 960x540 e scala 2 sta in 480x270 con `leftPos` 82 e `topPos` 19 (scatto `gui-stazione.png`; `gui-stazione-640x480.png` è la grandezza minima). Stile della mod: acciaio scuro, bronzo e rame, il rosso della redstone; testi chiari (il grigio scuro del gioco base non si legge sul fondo scuro, quindi `renderLabels` si ridefinisce). Coordinate relative all'angolo della schermata, `(x0, y0, x1, y1)` con `x1`, `y1` esclusi:

```
x 0  7         73  77                                    211  215                 309  316
y  +--------------------------------------------------------------------------------------+
 6 | Stazione di manutenzione                                         [scudo] [lucchetto] |
17 | +-----------+ +---------------------------------------+ +------------------------+  |
   | |  [ elmo ] | | Torso Rottame                     [^] | |                        |  |
   | |[bd][to][bs]| | Danneggiato               81 / 180   | |     anteprima 3D       |  |
   | | [gd]  [gs] | | ##############.................... | |    (trascinare per     |  |
   | |-----------| | [ferro x12] [ Ripara ] [ Tutto: 3 ]   | |       girarla)         |  |
   | | [cella]   | | [ Primario ] [ Secondario ]           | |                        |  |
   | |   [Tutti] | | 16 tinte in due file      [predef.]   | |                        |  |
   | |           | | (moduli: spazio riservato a M5, vuoto) | | <                    > |  |
135| +-----------+ +---------------------------------------+ +------------------------+  |
139| Inventario                            +- Preset ------------------------------------+ |
149| [][][][][][][][][]                    | 1 colori x12  [applica] [salva]             | |
   | [][][][][][][][][]                    | 2 colori x12  [applica] [salva]             | |
   | [][][][][][][][][]                    | 3 vuoto       [applica] [salva]             | |
205|                                       | Costo: 1 Tinta rossa / Ne hai 4             | |
207| [][][][][][][][][]   (barra)          +---------------------------------------------+ |
232+--------------------------------------------------------------------------------------+
```

| Widget | Riquadro | Che cosa mostra | Clic |
|---|---|---|---|
| titolo | 8,6 | "Stazione di manutenzione" | — |
| rinforzato | 276,3-290,15 | uno scudo di bronzo, solo se il telaio è `reinforced`; suggerimento "Rinforzato" | — |
| lucchetto | 292,3-308,15 | lucchetto aperto o chiuso; suggerimento "Sbloccato: chiunque può usarlo" o "Bloccato: solo il proprietario", più "Solo il proprietario può cambiarlo" se il giocatore non può | blocca o sblocca (§5.11); spento se il giocatore non può |
| pannello del telaio | 7,17-73,135 | i sei posti dei pezzi in forma di corpo, visto di fronte come l'anteprima all'inizio (il braccio destro del telaio a sinistra): elmo 30,21-50,41; braccio destro 9,43-29,63; torso 30,43-50,63; braccio sinistro 51,43-71,63; gamba destra 19,65-39,85; gamba sinistra 41,65-61,85. Ogni posto è uno slot 18x18 dentro un bordo di 1 pixel del colore della condizione (verde, giallo, rosso, grigio come l'HUD, §5.12) con l'icona dell'oggetto del pezzo; vuoto, l'icona in trasparenza del tipo di pezzo; il pezzo scelto ha un secondo bordo bianco. Suggerimento: nome, livello, durata, condizione | clic con il cursore vuoto: sceglie quel pezzo; clic con un pezzo sul cursore: lo monta lì (§5.7); clic con le maiuscole su un pezzo montato: lo smonta nell'inventario |
| cella | 19,101-39,121 | lo slot della cella con bordo rosso redstone e la carica nel suggerimento ("7420 / 10000 RE") | come i pezzi, con una cella: con il cursore vuoto la sceglie, con una cella la monta o la scambia, con le maiuscole la smonta |
| Tutti | 41,103-71,119 | pulsante | sceglie tutti i pezzi montati: riparazione e verniciatura valgono per tutti (scelta del costruttore: riparare o dipingere la tuta intera con un clic); la riparazione ripara i pezzi che può (§5.8), la vernice è tutto o niente (§5.9) |
| nome e smonta | 81,22 e 195,20-207,32 | nome del pezzo scelto (o "Cella", o "Tutti i pezzi"); un pulsante a freccia | smonta il pezzo scelto (o la cella) nell'inventario |
| condizione e durata | 81,34; 152,34-207,43; barra 81,44-207,49 | condizione nel suo colore, "81 / 180", barra della durata | — |
| materiale | 81,52-99,70 | riquadro a forma di slot con l'icona del materiale del livello e quante unità ne ha il giocatore (nessun oggetto dentro); spento se ne ha zero | — |
| Ripara | 102,53-146,69 | pulsante; suggerimento "+45 punti, 1 Lingotto di ferro" | ripara di un'unità (§5.8) |
| Max | 148,53-207,69 | "Max: 3" (le unità che servono fino al massimo, o quelle che il giocatore ha; nella 4b-1 "All: 3") | ripara fin dove si arriva |
| regioni | 81,73-143,85 e 145,73-207,85 | "Primary" e "Secondary", quella attiva premuta. Si apre su Primary, e la regione resta la stessa finché la schermata è aperta. Se nessun pezzo scelto ha il secondario su quella corporatura (§5.9), "Secondary" è spento con il suggerimento "Legs have no secondary color on this exoframe" e vale Primary. Con la cella, uno slot vuoto o "All" senza pezzi sono spenti tutti e due, senza suggerimento | sceglie la regione (solo nel client) |
| tavolozza | 81,88-191,110 | sedici riquadri 12x10 nell'ordine di `DyeColor` (due file da otto, passo 14 e 12); con il velo quando le tinte non bastano per tutto il clic (§5.9), in creativa mai; e in ogni modalità con la cella, uno slot vuoto o "All" senza pezzi scelti | passandoci sopra (14x12) l'anteprima mostra quel colore sulla regione scelta, anche con il velo; clic: vernicia (§5.9); se il colore c'è già non manda nulla. Nessun suggerimento: nome e costo stanno nella riga dei costi (§21.4) |
| predefinito | 193,88-207,110 | i due colori del livello; spento come la tavolozza quando la scelta non ha pezzi | riporta al colore del livello la regione attiva dei pezzi scelti, gratis; le tinte spese non tornano |
| moduli | 81,113-171,131 | niente: spazio riservato a M5 (cinque posti da 18), senza disegni (D1) | — |
| anteprima | 215,17-309,135 (ritaglio 216,18-308,134) | la tuta in 3D (§5.4), con due frecce in basso | trascinare con il tasto sinistro gira la tuta |
| inventario | 7,149-169,203 e barra 7,207-169,225; etichetta 8,139 | l'inventario del giocatore, slot del gioco base | come nel gioco base (gli oggetti si prendono e si posano; il cursore porta i pezzi al pannello del telaio) |
| preset | 175,138-309,225; righe 177,150 / 168 / 186, alte 16 | per riga: il numero, dodici riquadri 5x8 con i colori salvati dei sei pezzi, secondario delle gambe compreso su tutti e due i telai (o "empty"), pulsante "applica" (icona del pennello, 18x16) e "salva" (icona del libro, 18x16) | applica: dipinge il telaio con il preset (§5.10), passandoci sopra l'anteprima lo mostra; è spento, con il perché nel suggerimento, quando il clic non farebbe nulla: preset vuoto o in sola lettura, nulla da cambiare, tinte che mancano, un colore che nessuna tinta fa. Salva: scrive i colori del telaio nel preset; è spento su un telaio senza pezzi e in sola lettura; su un preset pieno il suggerimento aggiunge "Replaces its colors" |
| riga dei costi | 177,205-307,224 | sempre due righe, tagliate con "..." come le risposte: sopra il nome da solo, sotto il conto ("Red Dye", "Cost: 1, you have 4"); la tabella è in §21.4 | — |

Il controllo delle anteprime (§12) verifica che i cinquantasei widget non si sovrappongono e stanno dentro la schermata. Testi e larghezze sono misurati con il font del gioco (per esempio "Secondario" è largo 55 pixel su 62, "Stazione di manutenzione" 123 su 132): un testo inglese più lungo si accorcia nel file della lingua, non si allarga il widget.

### 5.4 L'anteprima 3D

Disegnata nel `render` della schermata con `client/SuitDraw.draw`, l'unico disegno della tuta (COMPAT, "SuitRenderer"), sulla posa di `GuiGraphics`: `pushPose`; traslazione al centro in basso del ritaglio e in avanti di 50 in z; scala `(s, s, -s)` con `s` = 32 pixel dell'interfaccia per blocco (la tuta armata, alta circa 3,09 blocchi, sta nei 116 pixel del ritaglio), 22 per il pesante (`BuildLook.previewPxPerBlock`, design exoframe pesante §12.11); rotazione attorno all'asse verticale dall'angolo trascinato; poi la stessa trasformazione privata di `client/ExoframeEntityRenderer` (180° − angolo, ribaltamento, scala 0,9375, piedi a `SuitDraw.FEET_Y`), estratta in un aiuto comune dei due; `Lighting.setupForEntityInInventory()`; `SuitDraw.draw(entità, modello, posa, graphics.bufferSource(), luce piena 0xF000F0, partialTick 0, vista, sollevamento 0)`; `graphics.flush()`; `Lighting.setupFor3DItems()`; `popPose`. Le firme sono uguali sulle due versioni (`PoseStack.scale`, `mulPose(Quaternionf)`, `translate`; `Lighting.setupForEntityInInventory()`, `GuiGraphics.bufferSource()`, `flush()`, `enableScissor`) [javap]. Il ritaglio: `enableScissor` sul riquadro dell'anteprima prima del disegno, `flush()` prima di `disableScissor()` (su 1.21.1 il gioco ritaglia da sé solo dentro `renderEntityInInventoryFollowsMouse`, che qui non si usa).

- **Entità e modello.** L'entità passata è il giocatore locale, che c'è sempre a schermata aperta e non è un animabile di GeckoLib (il contratto di `SuitRenderer`); il modello di base è un `HumanoidModel` cotto da `ModelLayers.PLAYER` con `young` falso, uno per schermata, come quello di `ExoframeEntityRenderer`. Niente `renderEntityInInventory*`: vogliono un `LivingEntity` e firme diverse sulle due versioni.
- **Vista.** Una `SuitView` fatta sul client dalla vista del telaio ricevuta (§5.5), con stato e colori di ogni pezzo e i colori predefiniti di `client/TierPalette` per i non verniciati; passando il mouse su una tinta o sul colore predefinito, la regione scelta dei pezzi scelti si mostra di quel colore; su "applica" di un preset, il preset intero. Si paga solo cliccando: il colore si vede prima. La vista in prova copia quella vera, con la sua corporatura e le sue luci, e ne cambia i soli colori. Non c'è mentre si gira la tuta. C'è anche su una tinta con il velo e su un preset che non si può pagare (§21.4).
- **Rotazione.** Trascinando con il tasto sinistro dentro il riquadro dell'anteprima l'angolo cambia di 1,5° per pixel dell'interfaccia (scelta del costruttore); fuori dal riquadro `mouseDragged` va al gioco base, che lo usa per distribuire gli oggetti negli slot. Si parte di fronte (0°), come il pannello del telaio; l'angolo vive nella schermata e riparte a ogni apertura. Nessuna animazione, partialTick 0 (il `float` di `render` non è il partialTick su nessuna delle due versioni).
- **Se non riesce.** `SuitDraw` non lancia mai dentro il fotogramma (scrive l'errore una volta): il riquadro resta vuoto e il resto della schermata funziona. La prima prova (parte 4a, task 1) lo verifica sulle quattro varianti nel client vero; se su una variante non disegna, il lavoro si ferma lì e la decisione torna a chi coordina, con un ripiego pronto: disegnare nel riquadro l'entità del telaio piazzato con il suo renderer (`EntityRenderDispatcher.render`, che accetta qualunque `Entity` sulle due versioni), già provato nel mondo, rinunciando ai colori in prova prima di pagare.

### 5.5 Come lo stato del telaio arriva al client

Al client oggi arriva solo il proprio stato indossato e il riassunto visivo dei telai che vede (COMPAT, "Sincronizzazione solo del proprio stato"); la durata, la cella e le bandierine di un telaio piazzato restano sul server, e `FrameStateCodec` è chiuso in `compat/impl`. La stazione non lo apre (scelta del costruttore): manda una vista sua, con solo ciò che la schermata mostra.

- **`core/station/StationView`** (record in Java puro, JUnit), fatta sul server dallo stato del record: per ogni slot montato livello, durata, durata massima, primario e secondario (o non verniciato), e i punti che un'unità di materiale gli renderebbe; la cella (presente, carica, capacità); `unlocked`, `reinforced`; se il giocatore può cambiare il blocco (`canToggleLock`); se la regola `server.ownerOnlyFrames` è accesa (`ownerOnly`, calcolato sul server, perché il client non usa la propria config, DEC-23; scelta del controllo); la scelta attuale del menu (un byte: 0-5 lo slot, 6 la cella, 7 tutti; scelta del controllo, §5.6); se il telaio custodisce un'armatura (`hasStowed`, solo il sì o il no, mai che cosa); se il giocatore non paga (`free`, la capacità `instabuild`); i costi dalla config del server (id del materiale del Rottame, tinte per regione nella verniciatura e nei preset); quante tinte di ognuno dei sedici colori ha il giocatore; i tre preset del giocatore e se i preset sono in sola lettura. Non ci sono il proprietario, i moduli, i toggle, i riporti del danno né l'armatura stivata. Nella 4a la vista porta pezzi, cella, bandierine, `canToggleLock`, `ownerOnly`, la scelta, `hasStowed` e `free`; costi e preset arrivano con la 4b, e record e codec crescono lì (nessun formato salvato: cambia solo il pacchetto, che client e server hanno sempre della stessa versione).
- **Codec** `station/StationViewCodec implements PacketCodec<StationView>`: interi variabili, booleani, una stringa per l'id; niente NBT né codec degli stack, così vale sui quattro buffer (su Fabric 1.21.1 è un `FriendlyByteBuf` semplice, su NeoForge un `RegistryFriendlyByteBuf` [ricognizione della piattaforma §1]). Meno di un kilobyte (con la 4b-2 al più 866 byte, §21.7), contro il limite di 32 600 byte di Forge e NeoForge.
- **All'apertura**: nei dati extra del menu, con la posizione della stazione, il `frameId` e la scelta iniziale (il primo pezzo montato nell'ordine di `PieceSlot`, altrimenti l'elmo).
- **Mentre la schermata è aperta**: `StationMenu.broadcastChanges()`, che il server chiama a ogni tick e dopo ogni pulsante, rifà la vista e la confronta con l'ultima mandata (uguaglianza dei record); se è cambiata manda a quel giocatore il pacchetto S2C `redstone_exoframes:station_view` (numero del menu, vista). Così ogni cambio, da qualunque parte venga (un secondo giocatore a un'altra stazione sullo stesso telaio, un montaggio a mano, un kit usato sul telaio, un comando), si vede entro un tick, senza che nessuno lo debba annunciare. Quanto materiale e quante tinte ha il giocatore lo conta il server, con la funzione con cui paga (barra degli oggetti, inventario, seconda mano; mai il cursore), e lo porta la vista: con la schermata aperta il gioco base non sincronizza al client la seconda mano (dedotto da javap, §19.2), quindi il client non conta nulla; il materiale dalla parte 4b-1, le tinte dalla 4b-2. Il server ricontrolla a ogni azione.
- **Sul client** il gestore del pacchetto, codice comune, guarda `containerMenu` del giocatore: se è uno `StationMenu` con quel numero ci mette la vista, altrimenti (un pacchetto arrivato dopo la chiusura) non fa nulla. La schermata legge la vista del menu a ogni fotogramma.

### 5.6 Le azioni: pulsanti del menu

Tutte le azioni passano da `clickMenuButton` (§4.1). Il numero si decodifica con `core/station/StationAction` (Java puro, JUnit per ogni numero valido e per quelli fuori tabella, negativi compresi); un numero che non c'è non fa nulla e non scrive nel log.

| Numeri | Azione |
|---|---|
| 0-5 | scegli il pezzo dello slot (ordine di `PieceSlot`: elmo, torso, braccio sinistro, braccio destro, gamba sinistra, gamba destra) |
| 6 | scegli la cella |
| 7 | scegli tutti i pezzi montati |
| 8-13 | monta nello slot il pezzo che il giocatore ha sul cursore |
| 14 | monta la cella che il giocatore ha sul cursore (se ce n'è già una, quella va all'inventario) |
| 16-21 | smonta il pezzo dello slot nell'inventario |
| 22 | smonta la cella nell'inventario |
| 24 | ripara di un'unità la scelta |
| 25 | ripara la scelta fin dove si arriva |
| 26 | blocca o sblocca il telaio |
| 32-47 | primario della scelta con la tinta 0-15 (ordine di `DyeColor`: bianco, arancione, magenta, azzurro, giallo, lime, rosa, grigio, grigio chiaro, ciano, viola, blu, marrone, verde, rosso, nero) |
| 48 | primario della scelta al colore del livello |
| 64-79 | secondario della scelta con la tinta 0-15 |
| 80 | secondario della scelta al colore del livello |
| 96-98 | applica il preset 1-3 |
| 100-102 | salva nel preset 1-3 |

Il numero più alto è 102: ci sta nel byte di 1.20.1. La regione attiva (la stessa finché la schermata è aperta), l'angolo dell'anteprima e il passaggio del mouse restano nel client; la scelta del pezzo è sul server perché il numero di una tinta non porta il pezzo.

**La scelta** (scelta del controllo). La tiene il menu sul server e cambia solo con i pulsanti 0-7, mai da sola: uno slot che si svuota (lo smonta un altro giocatore, da un'altra stazione o a mano) resta scelto e le azioni su di lui non fanno nulla e non costano nulla (§5.18). La vista la porta (§5.5): il client la cambia subito al clic, come il gioco base fa con i pulsanti dei suoi menu, e se la vista dice altro vince il server. Test in mondo: si sceglie un pezzo, un altro giocatore lo smonta, si vernicia: nulla cambia e nulla si paga. I pacchetti dello stesso giocatore arrivano e si eseguono in ordine sul thread del server, quindi "scegli" e poi "vernicia" non si scambiano.

**Ordine dei controlli sul server**, per ogni azione: (1) numero valido; (2) giocatore vivo (il gioco base ha già escluso spettatori e menu non validi); (3) per le azioni che scrivono (tutte tranne la scelta, salvare un preset compreso), al più una per tick del server per menu: le altre dello stesso tick si ignorano, e se il contatore del server è tornato indietro il limite riparte (DEC-39); (4) il record del telaio c'è ancora; (5) il giocatore lo può usare (`canUse`, riletto a ogni azione); (6) i controlli dell'azione (§5.7-§5.11); per la vernice e i preset, nell'ordine: nulla da cambiare, muto; un colore che nessuna tinta fa; (7) che il giocatore abbia ciò che paga, salvo `free`; (8) un solo `updatePlaced` con tutto il cambio; (9) solo se è riuscito, si prende dall'inventario ciò che si paga, si dà ciò che si smonta (`frame/Handouts.give`: ciò che non entra cade fermo ai piedi del giocatore), si rifà il riassunto dell'entità del telaio se è caricata, suona. Salvare un preset non tocca il telaio: al posto di (8) e (9) scrive i preset del giocatore e suona. Un `updatePlaced` che non riesce con il record ancora lì (un registro che rifiuta la scrittura: nel gioco vero uno in sola lettura non ha telai piazzati e la stazione non si apre, dedotto dal codice, §19.2; lo provoca l'aiuto dei test) non prende nulla e lo dice: fino alla parte 4b-1 "La stazione non è riuscita a cambiare il telaio (vedi il log del server)" sulla barra delle azioni; dalla 4b-1 "Cambio non riuscito: vedi il log del server", solo nella schermata (§19.3). Si paga dall'inventario nell'ordine del cambio cella: barra degli oggetti 0-8, inventario 9-35, seconda mano per ultima; mai dal cursore. Il riassunto dell'entità lo rifà `FramePlacement.refreshView(livello, frameId)`, pubblico, che le mani e la stazione usano già da `FrameFitting`, e con la 4b-1 il kit (§19.2).

### 5.7 Montare e smontare dalla stazione

Le regole sono quelle del montaggio a mano (M3 §5.4), con il codice in comune: la parte che oggi sta in `FrameInteractions.mountPiece` e nello smontaggio passa in un aiuto di `frame/` che chiamano tutti e due (scelta del costruttore: una regola sola, due ingressi).

- **Montare un pezzo (8-13).** Sul cursore un oggetto pezzo del tipo dello slot (`PieceKind.slots()`); lo slot vuoto, altrimenti "Quello slot è già occupato" (il messaggio di oggi) e nulla cambia; il pezzo da `PieceItem.toPiece`, moduli con `restoreModules` come a mano (i controlli dell'installatore arrivano con gli oggetti modulo, D1), aspetto dai dati dello stack; un solo `updatePlaced`; poi lo stack sul cursore cala di uno (non in creativa, la convenzione della 3b). Il client lo sa senza pacchetti nuovi: dopo un pulsante che risponde vero il gioco chiama `broadcastChanges`, che manda anche il cursore (`synchronizeCarriedToRemote` [javap, uguale sulle due versioni]). Nessuno scambio: per cambiare un pezzo si smonta prima (scelta del costruttore: uno scambio metterebbe un oggetto sul cursore, l'unica scrittura del cursore che la stazione non ha).
- **Montare la cella (14).** Scelta del costruttore: D3 e GIOCO parlano di pezzi, ma la cella è ciò che serve per entrare, e montarla dalla stessa schermata evita di uscirne; la regola è quella delle mani. Sul cursore una cella: un solo `updatePlaced` toglie la vecchia e mette la nuova (con la capacità della config, M3 §12.10); il cursore cala di uno (non in creativa); la vecchia, se c'era, va all'inventario con `Handouts.give`, come a mano.
- **Smontare (16-22).** L'oggetto si costruisce prima di cambiare il registro (`FrameInteractions.pieceStack`; un livello senza oggetto lancia e il pezzo resta montato, con l'avviso di oggi), poi `updatePlaced`, poi `Handouts.give`: nell'inventario, e ciò che non entra cade fermo ai piedi del giocatore con il ritardo di raccolta. Dalla stazione non si raccoglie il telaio vuoto e non si ritira l'armatura stivata: restano gesti a mano, e la schermata, se il telaio custodisce un'armatura, lo dice con una riga ("Custodisce un'armatura: si ritira a mano, accovacciati").
- **Suoni**: quelli di oggi, `MOUNT` e `UNMOUNT` di `FrameSounds`, nel punto del telaio.

### 5.8 Riparare, e il kit da campo

**Alla stazione.** Materiale per livello; in M4 c'è solo il Rottame: `station.repairMaterialScrap`, di base `minecraft:iron_ingot` (domanda 1; GIOCO dà "ferro + rame" per il Rottame e "il materiale del tier (ferro, diamante, netherite…)" per la riparazione). Un'unità di materiale ripara il pezzo di `Piece.repairFraction(station.repairUnitFraction)`, di base 0,25: 45 punti su 180 per un pezzo Rottame, arrotondati all'intero più vicino, almeno 1 e mai oltre il massimo (domanda 1; all'incudine del gioco base un'unità rende anche lei un quarto, ma troncato: a 180 il conto è lo stesso, a 650 no, §19.2). "Ripara" (24) dà un'unità al pezzo scelto, o a ogni pezzo montato sotto il massimo se sono scelti tutti, al costo di un'unità per pezzo; se il materiale non basta per tutti, ripara quelli che può nell'ordine di `PieceSlot` (in parte, come "Tutto": ogni unità sta da sé; il suggerimento del pulsante dice quanti pezzi raggiunge; scelta del controllo); "Tutto" (25) dà a ogni pezzo scelto le unità che servono per arrivare al massimo (per eccesso: l'ultima può andare oltre il massimo e costa intera, come all'incudine), finché il materiale basta, nell'ordine di `PieceSlot`. Un pezzo già al massimo: pulsante spento, e sul server "Questo pezzo non ha bisogno di riparazioni". Un pezzo rotto si ripara allo stesso modo e cambia condizione: si rifà il riassunto dell'entità (il telaio nel mondo cambia aspetto), e gli effetti tornano quando il telaio si indossa. In creativa nulla da pagare. Regola pura `core/station/RepairRule` (punti di un'unità, unità che servono, unità che si possono pagare; JUnit). Suono `REPAIR` (`SMITHING_TABLE_USE`, `BLOCKS`), nel punto del telaio.

**Kit di riparazione** (`redstone_exoframes:repair_kit`, "Kit di riparazione", "Repair Kit"; `content/RepairKitItem` sulla cucitura `CompatItem`; pile da 16, scelta del costruttore). Ripara di `damage.repairKitFraction` (0,25, già in config) il pezzo messo peggio: la durata relativa più bassa fra i pezzi sotto il massimo (confronto in interi, a prodotti incrociati, scritto in `RepairRule`: la riga dell'energia di M3, che faceva da modello, se n'è andata con la 4c, §19.2), a parità nell'ordine di `PieceSlot`; un pezzo rotto è sempre il primo. Dove si usa:

- **dentro la tuta**: clic destro con il kit in mano (in aria o su un blocco: `Item.use`, con la stessa firma sulle due versioni [javap]); scrittura con `changeWorn` (strutturale, sincronizza subito al proprietario); il riassunto del segnaposto del torso lo riscrive la guardia degli slot quando la condizione cambia;
- **su un telaio piazzato** (scelta del costruttore: "sul campo" comprende il telaio ritrovato dopo una morte lontano da una stazione): clic destro sul telaio con il kit; una voce nuova in `FrameInteractions`, con il permesso di ogni azione sul telaio (`canUse`), `updatePlaced` e il riassunto rifatto;
- altrove: "Usa il kit dentro la tuta o su un telaio piazzato", e il kit resta.

Nessun pezzo da riparare: il kit resta, "Nessun pezzo da riparare". Uso istantaneo, senza durata d'uso (scelta del costruttore: una durata d'uso vorrebbe una cucitura, perché `Item.getUseDuration` cambia firma fra le due versioni [javap]); fra due usi un'attesa di 20 tick (§19.4, scelta 13). In creativa non si consuma. Messaggio dopo l'uso con il pezzo e i punti ("Torso: +45"); il suggerimento dell'oggetto non scrive numeri (il client non conosce la config del server). Ricetta di base (domanda 2): `_I_` / `CrC` / `_I_` (due lingotti di ferro, due di rame, una polvere di redstone), un kit per ricetta (il generatore dei dati vuole un risultato da uno), categoria `equipment`, sbloccata dal lingotto di rame. Suono `KIT` (`ANVIL_USE`, `PLAYERS`), dove sta il pezzo.

### 5.9 Verniciare con le tinte del gioco base

**Colori.** Le sedici tinte del gioco base, con i valori RGB del secondo intero del costruttore di ogni `DyeColor` (il primo è l'indice), uguali su 1.20.1 e 1.21.1 [javap: stessi sedici interi nello stesso ordine]. Su 1.20.1 il gioco li tiene solo come tre `float` e su 1.21.1 come ARGB opaco: la mod usa la tabella degli interi, in `core/station/DyePalette` (indice = ordine di `DyeColor`, nome = `DyeColor.getName()`), e non li ricalcola mai dai `float`. Una tinta in inventario si riconosce con `getItem() instanceof DyeItem` e `getDyeColor()`, uguali sulle due versioni (valgono anche le tinte di altre mod che estendono `DyeItem`). Il nome di una tinta è la chiave `item.minecraft.<nome>_dye`, mai `DyeItem.byColor`, che dà l'ultima tinta creata con quel colore, anche di un'altra mod; un colore con indice oltre 15 si ignora.

| # | Tinta | RGB | | # | Tinta | RGB |
|---|---|---|---|---|---|---|
| 0 | bianco (`white`) | `F9FFFE` | | 8 | grigio chiaro (`light_gray`) | `9D9D97` |
| 1 | arancione (`orange`) | `F9801D` | | 9 | ciano (`cyan`) | `169C9C` |
| 2 | magenta (`magenta`) | `C74EBD` | | 10 | viola (`purple`) | `8932B8` |
| 3 | azzurro (`light_blue`) | `3AB3DA` | | 11 | blu (`blue`) | `3C44AA` |
| 4 | giallo (`yellow`) | `FED83D` | | 12 | marrone (`brown`) | `835432` |
| 5 | lime (`lime`) | `80C71F` | | 13 | verde (`green`) | `5E7C16` |
| 6 | rosa (`pink`) | `F38BAA` | | 14 | rosso (`red`) | `B02E26` |
| 7 | grigio (`gray`) | `474F52` | | 15 | nero (`black`) | `1D1D21` |

Più il "colore del livello" (`Appearance.UNPAINTED`), che per il Rottame è primario `8A6F52`, secondario `4A4F55` (`client/TierPalette`). Una tinta è un colore: le tinte non si mescolano come nel cuoio (scelta del costruttore: sedici colori per due regioni per sei pezzi bastano, e il protocollo non cambierebbe se il proprietario volesse la miscela: il server calcolerebbe il colore da quello di prima e dalla tinta).

**Per pezzo e per regione.** Primario e secondario di ogni pezzo montato (`Appearance(primary, secondary, decals)`; `FrameState.setAppearance` lancia senza un pezzo nello slot, quindi si controlla prima); le decalcomanie non si toccano (M5). Con "Tutti" la stessa regione di tutti i pezzi montati. **Gambe** (C-06, domanda 6): la regola è `core/station/PaintRegions.hasSecondary(corporatura, slot)`, vera se e solo se almeno un osso `_p2` di quel pezzo, nella geometria di quella corporatura, ha almeno un cubo. È falsa solo per le gambe del telaio di oggi: lì il loro secondario è spento nella schermata e rifiutato sul server (i numeri 64-80 non fanno nulla su una gamba scelta; con "All" le gambe si saltano), e un secondario preso sul pesante resta nel pezzo senza vedersi. Un JUnit lega la regola alle due geometrie contando i cubi di ogni stato: telaio di oggi elmo 2, torso 17, ogni braccio 4, ogni gamba 0; pesante 35, 26, 7, 20. Le ossa `_p2` delle gambe di oggi esistono, vuote, perché lo schema dei nomi di `compat/SuitBones` le prevede per ogni slot, e restano (un osso cercato e assente darebbe un WARN, COMPAT); se la grafica cambia, il test fallisce finché la regola non cambia con lei. Un pezzo rotto si dipinge come gli altri.

**Costo** (domanda 3), lo stesso sui due telai: `station.paintDyesPerRegion` tinte di quel colore (di base 1) per ogni regione di un pezzo che cambia davvero; ridipingere una regione dello stesso colore non costa e non fa nulla; tornare al colore del livello è gratis; in creativa gratis. Tutto o niente: se mancano tinte nulla cambia, e "You need: 6 × Black Dye" dice quante ne vuole il clic. Le tinte spese non tornano. Ridipinge chi può usare il telaio (`canUse`). Dopo il cambio si rifà il riassunto dell'entità: tutti i client vedono il telaio ridipinto senza pacchetti nuovi (VER-08), e la tuta indossata dopo porta i colori nel riassunto del segnaposto del torso. I pezzi sciolti non si dipingono alla stazione: si montano, si dipingono, si smontano, e i colori restano sull'oggetto (`PieceItem.fromPiece` con l'aspetto). Suono `PAINT` (`DYE_USE`, `PLAYERS`), nel punto del telaio.

### 5.10 Preset

Un preset è, per ognuno dei sei slot, una coppia facoltativa di colori (primario e secondario, ciascuno RGB o colore del livello): uno slot senza coppia non si tocca applicandolo. Tre per giocatore e per mondo, numerati 1-3, senza nome (scelta del costruttore: un nome vorrebbe testo dal client, cioè un pacchetto C2S; il numero e la striscia di dodici colori bastano a riconoscerli).

- **Salvare (100-102)**: dai colori attuali del telaio, per ogni slot con un pezzo montato; uno slot vuoto resta senza coppia; sostituisce il preset che c'era; gratis. Suono `PRESET_SAVED` (`BOOK_PAGE_TURN`, `PLAYERS`). Da un telaio senza pezzi non si salva (§21.5).
- **Applicare (96-98)**: per ogni slot con una coppia e un pezzo montato, il primario, e il secondario se quella corporatura ce l'ha (§5.9); le regioni già uguali non cambiano. Costo (domanda 4): `station.presetDyesPerRegion` (di base 1) tinte del colore di arrivo per ogni regione che cambia verso una tinta; verso il colore del livello gratis. Un colore che non è una delle sedici tinte (da un telaio dipinto con il comando di debug, da un pezzo dato con i colori già nei suoi dati, da un file scritto a mano), in una regione che cambierebbe, non si può pagare, neanche con il costo a 0: l'applicazione si rifiuta tutta, "The preset has a color no dye makes"; in creativa tutto è gratis e si applica. Tutto o niente: se manca qualcosa nulla cambia e "You need: …" nomina la prima tinta che manca nell'ordine della tavolozza; altrimenti un solo `updatePlaced` con tutti gli aspetti, poi si prendono le tinte. Suono `PAINT`.
- **Regole pure**: `core/station/ColorPreset` (record) e `core/station/PaintPlan` (cambi, costi ed esito, per la vernice e per i preset: la usano il server, la riga dei costi, il velo e il colore in prova), con i loro JUnit. Dove si salvano: §5.14. I preset viaggiano al client con la vista (§5.5); se il dato dei preset è in sola lettura (§5.14) i preset sono vuoti, e "applica" e "salva" sono spenti tutti e due con "Presets are read-only on this server".

### 5.11 Sbloccato e rinforzato; il telaio raccolto e ripiazzato

- **`unlocked`** (D6). Pulsante del lucchetto (26), per chi può: il proprietario del telaio o un operatore di livello 2, e un telaio senza proprietario solo un operatore, la stessa regola di `/exoframe unlock|lock` (`command/ExoframeCommand.setUnlocked`), che restano. `server.ownerOnlyFrames` resta com'è: se è spento tutti usano ogni telaio comunque, il pulsante scrive lo stesso il valore (conta se la regola si riaccende) e il suggerimento lo dice ("Su questo server tutti possono usare ogni telaio"), sapendolo dalla vista (`ownerOnly`, §5.5). Scrittura con `updatePlaced`; sulla barra delle azioni i testi del comando (`commands.redstone_exoframes.unlock.done`, `lock.done`); suoni `LOCK` e `UNLOCK` (`IRON_DOOR_CLOSE`, `IRON_DOOR_OPEN`, `BLOCKS`). Bloccare chiude la schermata di un altro giocatore aperta sullo stesso telaio al tick dopo (non può più usarlo, §5.2).
- **`reinforced`** (D6). Solo mostrato: lo scudo nella schermata e una riga nel suggerimento dell'oggetto telaio. Nessuna regola lo legge e la stazione non lo scrive; l'effetto è una domanda per M5 (domanda 5). Per le prove nel cloud e sul PC: `/exoframe debug reinforced <true|false>` (operatori, come gli altri rami di debug) sul telaio indossato o su quello guardato (scelta del costruttore: senza, in M4 nessuna prova potrebbe vedere un telaio rinforzato).
- **Raccolta e posa** (RP-07). Quando il telaio vuoto si raccoglie a mano, l'oggetto riceve con `ItemDataAccess.setFrame` `unlocked`, `reinforced` e il proprietario **solo se a raccogliere non è il proprietario** (cella e pezzi assenti: si raccoglie solo vuoto). `ExoframeItem.useOn` li rilegge con `ItemDataAccess.frame`: il proprietario dell'oggetto se c'è, altrimenti chi lo posa (la regola di oggi, che vale per un telaio fabbricato), e le due bandierine. Così (domanda 11, valore corretto dal controllo): un telaio sbloccato raccolto da un altro e ripiazzato resta del suo proprietario, e "sbloccato" presta il telaio senza regalarlo; un telaio raccolto dal suo proprietario è libero, e chi lo posa ne diventa proprietario, quindi si può regalare, scambiare o ritrovare dopo una morte senza che diventi inservibile. Il valore di prima (il proprietario scritto a ogni raccolta) faceva posare a chi riceveva l'oggetto un telaio altrui e bloccato, che non poteva né usare né raccogliere di nuovo, contro "nulla si perde" (§2). Un altro giocatore raccoglie un telaio solo se lo può usare (`FramePermissions.canUse`): quindi un oggetto con il proprietario viene da un telaio sbloccato, salvo un operatore in creativa o un server con `server.ownerOnlyFrames` spento, casi da amministratore. Un oggetto telaio con pezzi o cella nei dati (il gioco non lo scrive; solo un comando può farlo) non si posa: "Questo telaio porta pezzi o una cella: si posa solo vuoto", e l'oggetto resta (scelta del costruttore: posarlo vorrebbe un percorso nuovo per pezzi e cella dai dati di un oggetto, che il gioco non scrive; rifiutare non perde nulla). Il suggerimento dell'oggetto aggiunge "Sbloccato" e "Rinforzato" quando sono veri; mai il nome del proprietario.

### 5.12 L'HUD

**Livelli** (HUD-01, C-04; AUD-01). Regola pura `core/frame/HudLevel.of(stato)` (JUnit), che M5 riuserà per i visori ("elmo rotto: niente visori"): `FULL` se l'elmo è montato e non è rotto (un elmo critico funziona ancora: GIOCO dice "rotto"), `BAR_ONLY` se si indossa la tuta senza elmo o con l'elmo rotto (anche il telaio nudo): si vedono la barra con la percentuale, le celle di scorta e l'avviso, sulla loro piastra (scelta del costruttore su C-04: D2 dice "solo la barra dell'energia", e GIOCO descrive quella barra come "barra energia con percentuale e numero di celle di scorta"; l'avviso è quello di energia bassa che GIOCO vuole nell'HUD, HUD-06), `NONE` se il giocatore locale non indossa la tuta (`SuitSize.wearsSuit`) o il client non ha la sua copia dello stato (`clientView`). Il client la calcola dalla propria copia dello stato, che è del server: non è una soglia del client (DEC-23). Niente si disegna anche con l'interfaccia nascosta (F1), con l'HUD nascosto da H, da spettatore. In terza persona restano barra e sagoma, non la vignetta (scelta del costruttore: uno spettatore non pilota la tuta; la vignetta è il vetro dell'elmo visto da dentro). Sotto una schermata l'HUD resta come quello del gioco base (la riga per scrivere in chat copre gli ultimi 14 pixel dello schermo, come copre la barra degli oggetti).

**Dove** (§4.3, D2). Un gruppo di 88x35 pixel dell'interfaccia, a 2 pixel dal bordo laterale, che comincia 3 pixel sotto l'ultima riga della chat (la chat finisce a `h − 40`): `y0 = h − 37`; mano principale destra `x0 = 2`, sinistra `x0 = w − 90`. A 480x270 (960x540, scala 2): `(2, 233)` e `(390, 233)`; in pixel dello schermo 176x70+4+466 e 176x70+780+466, con il solo elemento della barra 134x70+46+466 e 134x70+780+466. Due sottogruppi: la sagoma, 21x35, verso il bordo; l'energia, 67x35, verso l'interno; con la mano sinistra si scambiano di lato, ma l'interno non si specchia mai (la sagoma resta vista da dietro, il testo si legge da sinistra). Se accanto allo slot della seconda mano non c'è posto (`w/2 − 124 < 88`, cioè `w < 424`: per esempio 1024x768 a scala 3, 341x256, o la grandezza minima 320x240) il gruppo va in alto a sinistra, `(2, 2)`, con la disposizione della mano destra, per tutte e due le mani; lì le barre dei boss, di passaggio, possono passarci sopra. Con la mano sinistra, nell'angolo in basso a destra compaiono di passaggio l'indicatore del salvataggio (per un secondo, a ogni salvataggio automatico) e, se attivi nelle opzioni, i sottotitoli: si sovrappongono al gruppo, sopra di lui su NeoForge 1.21.1 e sotto su Fabric 1.21.1 e su 1.20.1 (dipende dal loader: "Vignetta", qui sotto); accettato (scelta del costruttore: spostare il gruppo più in alto lo porterebbe nelle righe della chat, e i due elementi sono brevi o facoltativi). I riquadri del braccio sono misurati solo a 960x540 con la scala 2 (M3 §13); per le altre grandezze il controllo li ricava scalandoli con l'altezza, come scala il disegno in prima persona: è una deduzione, e gli scatti della 4c la provano solo a 960x540. I numeri e il controllo sulle anteprime sono in §12; `client/HudLayout`, Java puro con JUnit, li calcola per mano e grandezza dell'interfaccia.

**Elementi** (pixel dell'interfaccia, relativi al sottogruppo; colori ARGB):

| Elemento | Riquadro | Disegno |
|---|---|---|
| piastra di fondo | tutto il gruppo, 88x35 (con `BAR_ONLY` solo il sottogruppo dell'energia, 67x35) | nero al 60 % (`99101216`) con un bordo di 1 pixel di rame al 43 % (`6EB87333`) |
| sagoma | dentro il sottogruppo della sagoma: elmo 6x6 a (8,3); torso 8x11 a (7,10); braccio sinistro 3x11 a (3,10); braccio destro 3x11 a (16,10); gamba sinistra 3x11 a (7,22); gamba destra 3x11 a (12,22) | vista da dietro, il braccio sinistro a sinistra; ogni pezzo pieno del colore della sua condizione con un contorno di 1 pixel a un terzo di quel colore; un pezzo non montato: fondo scuro (`5A000000`) e contorno grigio (`FF464646`). Solo con `FULL` |
| avviso | 8x8 a (2,8) del sottogruppo dell'energia | triangolo con il punto esclamativo, nel colore dell'energia; con `LOW` lampeggia, mezzo secondo acceso e mezzo spento a partire dal tick in cui lo stato è diventato `LOW`; con `EMPTY` fisso; altrimenti non c'è |
| percentuale | da (2,8), o da (12,8) dopo l'avviso | carica per difetto, `hud.redstone_exoframes.percent` ("%s %%" in italiano, "%s%%" in inglese), con ombra, nel colore dell'energia; senza cella il testo `hud.redstone_exoframes.no_cell`, "Senza cella" ("No cell"), in grigio, con ombra, da (2,20), sulla riga della barra (che senza cella è vuota), al posto della percentuale; "Nessuna cella" è largo 69 pixel in una riga di 63 (decisione 1 del piano della 4c) |
| celle di scorta | allineate a destra a (65,8) | un'icona di cella 5x8 e "×N", bianco, grigio se N è 0 (HUD-02, L-07: le celle dell'inventario, barra, inventario e seconda mano, con carica maggiore di zero, contate dal client sui dati degli stack una volta per tick) |
| barra | cornice 63x8 a (2,20); riempimento 61x6 | bordo `FF0C0D0F`, fondo `FF282A2E`, riempimento in proporzione a carica / capacità della copia dello stato, nel colore dell'energia, con la prima riga più chiara; senza cella vuota; prima del primo pacchetto con gli indicatori, bianca come la riga di oggi |
| vignetta | quattro angoli di 72x40, fissi: `(0,0)`, `(w−72,0)`, `(0,h−40)`, `(w−72,h−40)` | §"Vignetta" qui sotto; solo con `FULL` e in prima persona |
| moduli | riservato: `x` da `w − 100` a `w − 2`, `y` da 54 a 72 (a 480: 380-478), sotto le due file di effetti del gioco base | niente in M4 (D1); lì può stare il punteggio laterale: è un problema di M5 |

**Grafica della parte 4d** (stile A, "Officina"; disegni della texture `textures/gui/hud.png`, scritta da `tools/art/gui.py`), con due scostamenti dalla tabella che il proprietario ha accettato il 27 novembre 2026. Il bordo di rame della piastra è al 71 % di opacità (`B4`) invece del 43 %, con il rilievo (più chiaro in alto e a sinistra) e un rivetto di bronzo in ogni angolo. La cornice della barra è un canale d'acciaio incassato (ombra nera in alto e a sinistra, labbro chiaro in basso e a destra, fondo `FF292D33` con le tacche dei quarti) invece del bordo `FF0C0D0F` pieno sul fondo `FF282A2E`. Il resto sta dentro i riquadri della tabella, com'era nelle anteprime che il proprietario ha visto: il fondo della piastra resta al 60 %, ma nell'acciaio più scuro dello stile A, `9914161A`, non `99101216`; l'elmo ha gli angoli in alto smussati e il torso si stringe in vita, quindi questi due pezzi non riempiono più tutto il loro rettangolo; il punto esclamativo dell'avviso è opaco, d'acciaio scuro (`FF101114`); con "×0" l'icona della cella di scorta è spenta, più scura.

**Colori, e il conflitto C-03.** Una legenda sola per tutto l'HUD:

| Significato | Colore | Sagoma (condizione del pezzo) | Energia (stato dal server) |
|---|---|---|---|
| va bene | verde `55FF55` | integro | `NORMAL` |
| danneggiato | giallo `FFFF55` | danneggiato (dal 15 al 50 %) | — |
| agire subito | rosso `FF5555` | critico (sotto il 15 %) | `LOW` (sotto il 10 %: niente scatto, moduli spenti) |
| fuori servizio | grigio `8A8A8A` | rotto | `EMPTY` |

GIOCO dà alla sagoma "verde, giallo, rosso, grigio = rotto" (D2). La barra prende la stessa legenda, così un colore vuol dire la stessa cosa dovunque nell'HUD; il server ha tre stati dell'energia e il client non confronta la carica con soglie sue (DEC-23), quindi sulla barra il giallo non compare mai. Cambia rispetto alla riga di M3: `LOW` era giallo e diventa rosso, `EMPTY` era rosso e diventa grigio (scelta del costruttore, domanda 9). Il bordo dei pezzi nella GUI della stazione usa la stessa legenda (§5.3). Verde, giallo e rosso sono i colori della chat del gioco base già usati dalla riga; il grigio è nuovo.

**Vignetta** (HUD-05). Solo con `FULL`, in prima persona e con la preferenza accesa. Quattro angoli di 72x40 pixel dell'interfaccia, disegnati per primi nel gancio dell'HUD, sotto barra e sagoma: un oscuramento dall'angolo (al più 0,42 di opacità nel pixel d'angolo, a zero sul lato opposto del pezzo) e, nei due angoli in alto, due riflessi deboli del vetro dell'elmo. Texture `textures/gui/hud_vignette.png`, segnaposto fino alla grafica (parte 4d). Solo gli angoli (scelta del costruttore): così, a ogni grandezza da 384 pixel in su, la vignetta resta fuori dalla barra degli oggetti, dalle barre di stato e dalle righe della chat (gli angoli in basso cominciano a `h − 40`, dove la chat finisce); sotto 384 gli angoli in basso passano sopra lo slot della seconda mano, con una tinta leggera (accettato). Elementi del gioco base che la toccano solo di passaggio, accettati: in alto a destra le icone degli effetti e gli avvisi, in basso a destra l'indicatore del salvataggio e i sottotitoli. Differenza fra i loader: il gancio dell'HUD disegna dopo tutto l'HUD del gioco base, quindi su 1.20.1 la vignetta sta sopra quegli elementi, e su NeoForge 1.21.1 sotto (gli strati del gioco base sono a z più alte [ricognizione della piattaforma §6]). Tre fatti trovati eseguendo la 4c: gli avvisi (le notifiche a comparsa) il gioco li disegna dopo tutta l'interfaccia su tutte e quattro le varianti, quindi stanno sempre sopra la vignetta; su Forge 1.20.1 l'indicatore del salvataggio non si vede mai, perché l'interfaccia di Forge non lo disegna; su Fabric 1.21.1 la vignetta sta sopra quegli elementi come su 1.20.1, perché Fabric API manda il suo evento dell'HUD alla fine di `Gui.render`, dopo che il test di profondità si è spento, mentre NeoForge lo manda dentro il gestore degli strati, con il test acceso, dove gli strati più alti vincono (misurato sull'icona di un effetto; i sottotitoli e l'indicatore del salvataggio seguono lo stesso meccanismo). La tinta è leggera e la differenza si guarda negli scatti della 4c e nella checklist. Un gancio prima dell'HUD (come la vignetta del gioco base) vorrebbe un mixin su Fabric, che non ha strati: scartato.

**Tasti** (TAS-01, TAS-03). `H`: `key.redstone_exoframes.hide_hud`, predefinito H, nella categoria della mod, registrato come V e R; letto con `consumeClick` nel tick del client, senza schermate aperte: nasconde o mostra tutto l'HUD della mod (vignetta compresa), lo scrive nel file delle preferenze e lo dice sulla barra delle azioni ("HUD della tuta nascosto: %s per mostrarlo" / "HUD della tuta visibile"); vale fra le sessioni. Vignetta: `key.redstone_exoframes.vignette`, **senza tasto predefinito** (come il "contorno degli spettatori" del gioco base), da assegnare nelle impostazioni dei controlli; accende e spegne la vignetta, nello stesso file, con un messaggio (scelta del costruttore, domanda 10: GIOCO la vuole "disattivabile" e nomina solo H; un tasto predefinito in più toglierebbe una lettera ad altre mod, un pulsante nella stazione costringerebbe ad andarci). G e N non esistono in M4 (D1). La riga dei tasti al primo ingresso (TAS-04) nomina anche H: "Tieni premuto %s per uscire dal telaio, %s per cambiare cella; %s nasconde l'HUD".

**Al posto della riga** (HUD-07, M3 §12.13). `client/EnergyHud`, `client/EnergyLine` e `EnergyLineTest` se ne vanno; disegna `client/SuitHud`, agganciato con la cucitura di oggi `ClientRenderHooks.addHudRenderer` (il partialTick non serve: l'HUD cambia a tick); `client/HudModel` (Java puro: livello, riempimento, percentuale, celle di scorta, colore di ogni slot, avviso) e `client/HudLayout` (Java puro: i rettangoli per mano e grandezza) con i loro JUnit. Le chiavi `hud.redstone_exoframes.energy` e `.worst` se ne vanno, `hud.redstone_exoframes.no_cell` resta con il testo nuovo. La seconda riga (il pezzo messo peggio) sparisce: la sagoma mostra ogni pezzo, e senza elmo GIOCO non vuole informazioni sui pezzi; i messaggi della barra delle azioni per un pezzo critico o rotto e i suoni restano (DEC-21).

**Che cosa si rompe spostando la riga, e si aggiorna nella parte 4c** (D2):

- `tools/client/arm_measure.sh`: il rettangolo `ENERGY=360x30+0+0`, le attese del suo `--selftest` e il campo `energia=` diventano il rettangolo dell'HUD della mano dello scatto (`176x70+4+466` con la destra, `176x70+780+466` con la sinistra) e il campo `hud=`;
- `tools/client/m3d_shots.sh`: il criterio (b) sul rettangolo dell'HUD (il braccio non ci entra mai, per costruzione), il testo di `CRITERIA` e gli scatti in cui si vedeva la riga;
- `tools/client/m3c_shots.sh`: gli scatti del passo 8 (`riga-energia`, `riga-energia-bassa`, `riga-energia-esaurita`) diventano `hud-energia`, `hud-energia-bassa`, `hud-energia-esaurita`, con gli stessi controlli sulla carica, e il commento sulla posizione;
- `tools/client/README.md` (righe delle sequenze 3c e 3d) e la riga sugli scatti del `README.md` della radice;
- gli scatti di riferimento `docs/test-in-gioco/m3c-screenshot/*riga-energia*.png` e quelli della 3d con la riga in vista, rifatti;
- le checklist `m3c-giocarci.md` (passi 11-14, 24, 26, 46, 61) e `m3d-braccio.md` (passi 3 e 19, tabella dei criteri), e le note di `m3a` e `m3b` che nominano la riga: una nota in testa, "Con i jar della parte 4c …", nella forma di quelle che ci sono, senza cambiare i passi;
- i Javadoc di `client/FirstPersonArm` (criterio b), `frame/SuitDamage`, `frame/DebugEnergy`; `docs/compat.md` (il paragrafo della riga e l'uso di `addHudRenderer`).

Il progetto di M3 resta com'è, come storia: per la riga di §12.13 e per il rettangolo dell'energia del criterio (b) di §13 vale questo progetto.

**Mappa a due mani o nella seconda mano.** Con una mappa a due mani il gioco disegna le due braccia della tuta, una per angolo (M3 §13), e con una mappa nella seconda mano disegna il braccio di quel lato: il gruppo resta dov'è e sta sopra quel braccio, come la barra degli oggetti sta sopra la mappa. Fuori dai due riquadri di D2, che sono quelli a riposo: accettato (scelta del costruttore).

### 5.13 Rete

| Pacchetto | Direzione | Contenuto | Chi lo manda | Validazione e limiti |
|---|---|---|---|---|
| dati extra dell'apertura | S2C (apertura della schermata del loader) | posizione della metà principale, `frameId`, scelta iniziale, `StationView` | `openExtendedMenu` all'apertura | fatti dal server; il menu del client li legge una volta |
| `redstone_exoframes:station_view` (nuovo) | S2C | numero del menu (intero variabile), `StationView` | `StationMenu.broadcastChanges`, solo se la vista è cambiata | al più una volta per tick per menu aperto; il client lo ignora se il suo menu aperto non ha quel numero; su NeoForge 1.21.1 un client senza il canale si salta (COMPAT) |
| `ServerboundContainerButtonClickPacket` (gioco base) | C2S | numero del menu, numero del pulsante 0-127 | i widget della schermata | gioco base: menu aperto, non spettatore, `stillValid`; la mod: §5.6 (vivo, una scrittura per tick per menu, record, `canUse`, controlli dell'azione, pagamento) |
| clic sugli slot (gioco base) | C2S | solo gli slot dell'inventario del giocatore | gioco base | il menu della stazione ha solo l'inventario del giocatore; lo spostamento rapido sposta fra inventario e barra degli oggetti, come in un menu senza contenitore; nessuno spostamento rapido monta pezzi (§4.1) |

Nessun pacchetto C2S nuovo: la regola 5 non cambia e `module_toggle` resta di M5 (D1). `client_rules` non cambia: costi e rese della stazione viaggiano nella vista, e l'HUD non ha bisogno di valori nuovi. Il pacchetto nuovo si registra nell'init comune (`station/StationNet.register()`), il suo gestore è codice comune (§5.5).

### 5.14 Dati salvati (D4)

| Dato | Dove | Versione | Che cosa fa un jar più vecchio |
|---|---|---|---|
| registro dei telai | `data/redstone_exoframes_frames.dat` | `schema` 2, invariato: M4 scrive solo chiavi che esistono (aspetto, durata, pezzi, cella, `unlocked`, `reinforced`: una chiave dello `schema` 2 che un jar della milestone 3 già legge) | un jar della milestone 3 lo legge come oggi |
| preset | `data/redstone_exoframes_presets.dat`: un `SavedData` suo nell'overworld; `schema`, poi `players` → UUID in forma testuale → `p1`, `p2`, `p3` → slot in minuscolo (`helmet`, `torso`, …) → `color_primary`, `color_secondary` (chiavi di `NbtKeys`; colore assente = colore del livello, slot assente = nessuna coppia, preset assente = vuoto) | `schema` 1 | un jar della milestone 3 non lo chiede mai, e il gioco non apre né cancella i file di dati che nessuno chiede: resta sul disco com'è e torna buono con il jar nuovo. Uno `schema` maggiore di 1 letto da M4: preset in sola lettura, nessuna voce letta, un ERROR, nessuna scrittura, come il registro |
| oggetto telaio raccolto | dati dell'oggetto, radice `exoframes`: `owner`, `unlocked`, `reinforced` (chiavi di oggi) | — | `useOn` della milestone 3 ignora i dati: telaio nuovo di chi lo posa, bandierine perse (come oggi), nessun errore |
| stazione e kit | stato del blocco nel chunk (`facing`, `part`); l'oggetto kit | — | senza la mod che li conosce il gioco toglie blocchi e oggetti sconosciuti, come per ogni contenuto di una mod tolta |
| preferenze del client | `config/redstone_exoframes-client.json` | `version` 1 | un jar della milestone 3 non lo legge |
| config | `config/redstone_exoframes.json`, sezione nuova `station` | — | un jar della milestone 3 ignora la sezione (le chiavi in più si ignorano, DEC-32) |

- **Perché i preset in un file loro** (D4): una sezione nuova dentro il registro la perderebbe in silenzio il primo salvataggio di un jar più vecchio (riscrive solo le sezioni che conosce), e alzare lo schema metterebbe tutti i telai in sola lettura per quel jar [ricognizione della piattaforma §8]. Cucitura nuova `compat/PresetAccess` (`Compat.presets()`), con `PresetAccessImpl` e `PresetSavedData` in `compat/impl/` (`save` e `computeIfAbsent` cambiano firma fra le versioni). Quando scrivere lo dice il gioco (`setDirty`); come scrivere lo fa `compat/impl/RegistryFile`, come per il registro: file temporaneo, copia precedente, spostamento in un colpo. La voce di un giocatore è immutabile e la mappa si sostituisce intera a ogni cambio, perché la vista confronta i preset per uguaglianza (§21.5). Un crash può perdere gli ultimi preset salvati dopo il salvataggio automatico: accettato, sono preferenze e non oggetti (scelta del costruttore).
- **File dei preset illeggibile** (scelta del controllo). Se il gioco non riesce a leggere un dato salvato scrive "Error loading saved data", ne crea uno vuoto e al primo cambio sovrascrive il file [javap: `readSavedData` cattura l'eccezione su 1.20.1 e 1.21.1]: i preset di tutti i giocatori sparirebbero in silenzio. Quindi, nel ramo che crea il dato, se il file esiste già: prima vale la copia precedente; se non si legge neanche quella, il file rovinato si mette da parte e si riparte da preset vuoti e scrivibili; se non si riesce a metterlo da parte, o a spostarlo quando la copia è buona, sola lettura, come per uno `schema` più nuovo (§5.10). I casi, uno per uno, e la riga ERROR, che esce una volta: §21.5, punto 7. Test in mondo con il file rovinato e la riga ERROR prevista nel log.
- **La regola dello schema** (D1, come la decide chi coordina): resta quella di oggi, chi aggiunge un livello, uno slot o un id di modulo alza lo `schema` del registro (RP-10, COMPAT "Limiti noti"); M4 non ne aggiunge, quindi non lo alza (D4).
- **Il file delle preferenze del client** (D4): `config/redstone_exoframes-client.json`, nella cartella di config della piattaforma, oggetto JSON `{"version": 1, "hudHidden": false, "vignette": true}`; letto una volta all'avvio del client (`configfile/ClientPrefsFile`, Java e Gson come `ConfigFile`, con JUnit). Lo scrive il client a ogni cambio fatto con H o con il tasto della vignetta: tutto il file in un temporaneo della stessa cartella, poi spostato al suo posto in un colpo, tenendo le chiavi che non conosce (quelle di una versione più nuova restano). File assente: HUD visibile e vignetta accesa, e il file nasce al primo cambio. Illeggibile, non JSON o con tipi sbagliati: i predefiniti, un WARN con il nome del file, e il primo cambio lo sostituisce con uno valido (il WARN lo dice). Chiave assente: il suo predefinito, in silenzio. A differenza della config della mod, questo file la mod lo riscrive: è uno stato del client, non una configurazione scritta a mano.

### 5.15 Config (D5)

Sezione nuova `station` di `core/config/ExoframesConfig`, con i limiti in `ConfigValidation` e i casi in `ExoframesConfigTest` e `ConfigFileTest` (DEC-34):

| Campo | Predefinito | Limiti | Note |
|---|---|---|---|
| `station.reachBlocks` (decimale) | 2,0 | da 0,5 a 8,0 | GIOCO "entro 2 blocchi"; in config per scelta del costruttore (DEC-35 vuole regolabili i valori del gioco, e questo lo usa solo il server); nasce nella 4a, che lo usa per trovare il telaio |
| `station.repairMaterialScrap` (testo) | `minecraft:iron_ingot` | forma `spazio:percorso` controllata nel core (la stessa espressione di `tools/gen_data.py`); che l'oggetto esista lo controlla il server all'avvio, con un WARN e il predefinito | domanda 1 |
| `station.repairUnitFraction` (decimale) | 0,25 | sopra 0, al più 1 | domanda 1 |
| `station.paintDyesPerRegion` (intero) | 1 | da 0 a 64; 0 = gratis per tutti | domanda 3 |
| `station.presetDyesPerRegion` (intero) | 1 | da 0 a 64; 0 = gratis per tutti | domanda 4 |

La sezione nasce nella parte 4a con `reachBlocks`; la 4b-1 aggiunge le due della riparazione, la 4b-2 le due dei costi. Fuori dai limiti vale il predefinito con una riga fra i problemi, come per gli altri campi. Esistono già e non cambiano `damage.repairKitFraction` (0,25) e `server.ownerOnlyFrames` (vero). Nessun valore nuovo per il client: i costi arrivano nella vista (§5.5).

**Un file scritto dalla parte 3c, senza la sezione `station`** (D5): Gson tiene la sezione che fa il costruttore senza argomenti, quindi i cinque valori prendono i loro predefiniti **in silenzio, senza nessuna riga nel log**, come oggi ogni campo assente (DEC-32; Javadoc di `ConfigFile`: "Un campo assente tiene il valore del costruttore senza argomenti"); solo `"station": null` scritto apposta dà il problema "station: section missing, using defaults". Il file non si riscrive mai: per cambiare un valore si aggiunge la sezione a mano. Un caso JUnit con il file com'è oggi (i predefiniti della 3c) controlla: nessun problema, la sezione ai predefiniti. Il caso nasce nella 4a e la 4b lo estende alle chiavi nuove (un file scritto dalla 4a, con la sola `reachBlocks`, prende le altre quattro in silenzio allo stesso modo; uno della 4b-1, con tre chiavi, prende le altre due e tiene le sue); la checklist della 4a ha un passo che dice la stessa cosa (nel log del server nessuna riga su `station`) e quella della 4b lo ripete, e il `README.md` lo scrive in una riga per chi fa modpack.

### 5.16 Testi

In `en_us.json` soltanto (§19.7), con "color" e "armor", come i nomi del gioco base; la colonna italiana qui sotto è la traccia di allora, e l'elenco dei testi della 4b-2 è in §21.8. I testi qui sotto sono la traccia; le parole esatte restano al costruttore (§7). I nomi delle tinte e del materiale sono quelli degli oggetti del gioco base.

| Chiave | Italiano | Inglese |
|---|---|---|
| `block.redstone_exoframes.station`, `container.redstone_exoframes.station` | Stazione di manutenzione | Maintenance Station |
| `item.redstone_exoframes.repair_kit` | Kit di riparazione | Repair Kit |
| `gui.redstone_exoframes.station.all`, `.all_pieces`, `.cell` | Tutti; Tutti i pezzi; Cella | All; All pieces; Cell |
| `gui.redstone_exoframes.station.repair`, `.repair_all`, `.repair_tip` | Ripara; Tutto: %s; +%s punti, %s | Repair; Max: %s; +%s points, %s |
| `gui.redstone_exoframes.station.primary`, `.secondary`, `.tier_colour`, `.no_secondary` | Primario; Secondario; Colore del livello; Le gambe non hanno ancora un colore secondario | Primary; Secondary; Tier color; Legs have no secondary color on this exoframe |
| `gui.redstone_exoframes.station.unmount`, `.holds_armor`, `.rotate` | Smonta (va nell'inventario); Custodisce un'armatura: si ritira a mano, accovacciati; Trascina per girare | Unmount (goes to your inventory); Holds armor: take it by hand, crouching; Drag to rotate |
| `gui.redstone_exoframes.station.presets`, `.preset_apply`, `.preset_save`, `.preset_empty`, `.presets_read_only` | Preset; Applica il preset %s; Salva i colori del telaio nel preset %s; vuoto; I preset sono in sola lettura su questo server | Presets; Apply preset %s; Save the frame's colors to preset %s; empty; Presets are read-only on this server |
| `gui.redstone_exoframes.station.cost`, `.have`, `.free`, `.missing` | Costo: %s %s; Ne hai %s; Gratis in creativa; Ti manca: %s %s | Cost: %s × %s; You have %s; Free in creative; You need: %s × %s |
| `gui.redstone_exoframes.station.locked`, `.unlocked`, `.owner_only`, `.everyone`, `.reinforced` | Bloccato: solo il proprietario; Sbloccato: chiunque può usarlo; Solo il proprietario può cambiarlo; Su questo server tutti possono usare ogni telaio; Rinforzato | Locked: owner only; Unlocked: anyone can use it; Only the owner can change this; On this server everyone can use every exoframe; Reinforced |
| `gui.redstone_exoframes.condition.intact`, `.damaged`, `.critical`, `.broken` | Integro; Danneggiato; Critico; Rotto | Intact; Damaged; Critical; Broken |
| `message.redstone_exoframes.station.no_frame`, `.frame_gone`, `.failed` | Nessun telaio vicino: piazzalo sulla stazione o entro 2 blocchi; Il telaio non è più disponibile alla stazione; La stazione non è riuscita a cambiare il telaio (vedi il log del server) | No exoframe nearby: place one on the station or within 2 blocks; The exoframe is no longer available at the station; The station could not change the exoframe (see the server log) |
| `message.redstone_exoframes.station.not_needed`, `.missing`, `.not_a_dye` | Questo pezzo non ha bisogno di riparazioni; Ti manca: %s %s; Il preset contiene un colore che non viene da una tinta | This piece needs no repair; You need: %s × %s; The preset has a color no dye makes |
| `message.redstone_exoframes.repair_kit.done`, `.nothing`, `.where` | %s: +%s; Nessun pezzo da riparare; Usa il kit dentro la tuta o su un telaio piazzato | %s: +%s; Nothing to repair; Use the kit inside the exoframe or on a placed one |
| `message.redstone_exoframes.frame_item_full` | Questo telaio porta pezzi o una cella: si posa solo vuoto | This exoframe carries pieces or a cell: only an empty one can be placed |
| `message.redstone_exoframes.hud_hidden`, `.hud_shown`, `.vignette_on`, `.vignette_off` | HUD della tuta nascosto: %s per mostrarlo; HUD della tuta visibile; Vignetta del casco accesa; Vignetta del casco spenta | Exoframe HUD hidden: %s to show it; Exoframe HUD shown; Helmet vignette on; Helmet vignette off |
| `key.redstone_exoframes.hide_hud`, `key.redstone_exoframes.vignette` | Nascondi l'HUD della tuta; Vignetta del casco | Hide exoframe HUD; Helmet vignette |
| `hud.redstone_exoframes.percent` (nuova), `hud.redstone_exoframes.no_cell` (testo nuovo) | %s %%; Senza cella | %s%%; No cell |
| `tooltip.redstone_exoframes.station.what`, `.where`, `.open` | Ripara, vernicia e monta i pezzi di un telaio piazzato; Il telaio va sopra la stazione o entro 2 blocchi; Clic destro per aprirla | Repairs, paints and fits the pieces of a placed exoframe; The exoframe goes on the station or within 2 blocks; Right-click to open |
| `tooltip.redstone_exoframes.repair_kit.what`, `.where` | Ripara una parte del pezzo messo peggio; Clic destro dentro la tuta o su un telaio piazzato | Repairs part of the most damaged piece; Right-click inside the exoframe or on a placed one |
| `tooltip.redstone_exoframes.exoframe.unlocked`, `.reinforced` | Sbloccato; Rinforzato | Unlocked; Reinforced |
| `commands.redstone_exoframes.debug.reinforced.done` | Rinforzato: %s | Reinforced: %s |
| `message.redstone_exoframes.keys_hint` (testo nuovo) | Tieni premuto %s per uscire dal telaio, %s per cambiare cella; %s nasconde l'HUD | Hold %s to leave the exoframe, %s to swap cells; %s hides the HUD |

Se ne vanno `hud.redstone_exoframes.energy` e `hud.redstone_exoframes.worst`.

### 5.17 Suoni

Tutti da `frame/FrameSounds`, dal server, volume 1 e tono 1, con il registratore dei test (DEC-40); voci nuove dell'enum `Sound`, tutte costanti che sono un `SoundEvent` semplice su 1.20.1 e 1.21.1 [javap: lo sono `SMITHING_TABLE_USE`, `ANVIL_USE`, `DYE_USE`, `BOOK_PAGE_TURN`, `IRON_DOOR_OPEN`, `IRON_DOOR_CLOSE`; `UI_BUTTON_CLICK` è un `Holder` su tutte e due e non si usa]. Tabella scelta dal costruttore:

| Azione | Suono | Fonte | Dove |
|---|---|---|---|
| riparare alla stazione | `SMITHING_TABLE_USE` | `BLOCKS` | punto del telaio |
| usare il kit | `ANVIL_USE` | `PLAYERS` | il giocatore (tuta) o il telaio piazzato |
| verniciare, applicare un preset | `DYE_USE` | `PLAYERS` | punto del telaio |
| salvare un preset | `BOOK_PAGE_TURN` | `PLAYERS` | punto del telaio |
| bloccare / sbloccare | `IRON_DOOR_CLOSE` / `IRON_DOOR_OPEN` | `BLOCKS` | punto del telaio |
| montare / smontare dalla stazione | `MOUNT` / `UNMOUNT` di oggi (`IRON_TRAPDOOR_CLOSE` / `OPEN`) | `PLAYERS` | punto del telaio |

Aprire la stazione, H e il tasto della vignetta non suonano; posare e rompere la stazione suonano come un blocco di metallo del gioco base.

### 5.18 Casi che non devono rompere nulla

La stazione non aggiunge eccezioni a "nulla si perde e nulla si duplica": nel blocco e nel menu non vive nessun oggetto. Durante la schermata l'unica cosa fuori dall'inventario è lo stack sul cursore, del gioco base come in ogni contenitore: alla chiusura torna nell'inventario, oppure cade nel punto del giocatore se è morto o ha lasciato il server; il gioco salva il giocatore prima di toglierlo e chiudere il menu, ed è per questo che `removed` fa cadere invece di restituire [javap: `PlayerList.remove` chiama `save` prima di `removePlayerImmediately`, che arriva a `Player.remove` → `doCloseContainer` → `removed`; `removed` lascia cadere lo stack se il giocatore è morto o `hasDisconnected`]. La stazione non mette mai nulla sul cursore; `StationMenu.removed` chiama quello del gioco base e non aggiunge restituzioni. Le eccezioni dichiarate restano le due di M3 (creativa con l'inventario del tutto pieno, caricatore); in creativa, come a mano, montare non consuma il pezzo sul cursore (convenzione della 3b).

| Caso | Che cosa succede | Prova |
|---|---|---|
| due giocatori alla stessa stazione | ciascuno ha il suo menu, nessuno stato in comune; ognuno lavora sul telaio usabile più vicino per lui | test in mondo |
| due giocatori sullo stesso telaio (due stazioni, o stazione e mani) | le azioni si eseguono una alla volta sul thread del server, ognuna rilegge il registro; la vista dell'altro si aggiorna entro un tick (§5.5); un'azione su uno slot svuotato nel frattempo non fa nulla | test in mondo |
| il telaio esce di portata o lo usa un altro mentre la schermata è aperta (raccolto, indossato, tolto con un comando, bloccato dal proprietario) | `stillValid` falso: la schermata si chiude al tick dopo, con "Il telaio non è più disponibile alla stazione"; i pulsanti arrivati dopo il gioco base li scarta | test in mondo |
| il giocatore muore con la schermata aperta | `stillValid` falso per un giocatore morto: si chiude al tick dopo; lo stack sul cursore cade nel punto della morte come per ogni contenitore; i pulsanti da morto non fanno nulla (§5.6) | test in mondo se il giocatore finto lo permette, altrimenti checklist |
| cambio di dimensione con la schermata aperta | da un portale il client chiude da sé le schermate dei contenitori; con un teletrasporto `stillValid` vede l'altro livello e chiude; il cursore torna nell'inventario | test in mondo della regola, client vero o checklist per il teletrasporto |
| il giocatore lascia il server con la schermata aperta | il gioco salva il giocatore, poi chiude il menu: il cursore cade nel punto dove era, come per ogni contenitore | checklist |
| inventario pieno | ciò che si smonta e la cella scambiata vanno con `Handouts.give`: ciò che non entra cade fermo ai piedi, con il ritardo di raccolta (M3 §7 punto 26); pagare non dà nulla indietro | test in mondo |
| un chunk si scarica | la stazione va usata da vicino, quindi il suo chunk è caricato; il registro non dipende dai chunk; se l'entità del telaio non è caricata il riassunto si rifà quando torna (`alignToRecord` del primo tick) | test in mondo del riassunto |
| creativa | nulla da pagare né consumare (`free`); un operatore in creativa usa anche i telai bloccati altrui (`canUse`); bloccare resta del proprietario o dell'operatore di livello 2 | test in mondo |
| spettatore | il clic sulla stazione non fa nulla; i pulsanti li scarta il gioco base; passando a spettatore la schermata si chiude | test in mondo |
| registro in sola lettura | ogni `updatePlaced` dà falso: nulla si prende e nulla si dà, "La stazione non è riuscita…", l'ERROR del registro una volta; nel gioco vero, però, un registro in sola lettura non ha telai piazzati e la stazione non si apre (dedotto dal codice, non visto girare, §19.2): questa strada la provoca solo l'aiuto dei test | test in mondo (`GameTests` ha già gli aiuti per il registro) |
| preset in sola lettura (`schema` più nuovo, o file rovinato che non si riesce a mettere da parte, §5.14) | i tre preset vuoti, "applica" e "salva" spenti, il file non si riscrive | test in mondo |
| la stazione si rompe, esplode o un pistone la spinge con la schermata aperta | rotta o esplosa: `stillValid` falso, si chiude; i pistoni non la spostano | test in mondo |
| pacchetti in ritardo | un pulsante dopo la chiusura: il numero del menu non torna e il gioco base lo scarta; una vista dopo la chiusura: il client la ignora | test in mondo per il primo |
| clic a raffica | al più una scrittura per tick per menu, la scelta è libera | test in mondo |
| il kit su un telaio piazzato da due giocatori nello stesso tick | due azioni in fila, ciascuna sul pezzo messo peggio in quel momento; due kit, due riparazioni | test in mondo |
| un pezzo di un livello senza oggetto (M5) | non si smonta, l'avviso di oggi; si ripara solo se il suo livello ha un materiale in config | JUnit e test in mondo |
| il file dei preset rovinato (§5.14) | vale la copia precedente; se non c'è o non si legge, il file si mette da parte e si riparte da preset vuoti e scrivibili; un ERROR con il nome della copia | JUnit e test in mondo |
| una tinta sul cursore | non conta e non si prende; posata sul posto di un pezzo non fa nulla; colore in prova, riga dei costi e clic sulla tavolozza funzionano lo stesso | test in mondo per il conto, checklist |
| un altro ridipinge il telaio fra la vista e il clic | il server rifà il conto in quel momento: si paga ciò che cambia davvero, e se le tinte non bastano nulla cambia | test in mondo |
| un preset salvato su un telaio e applicato all'altro | dal pesante a quello di oggi il secondario delle gambe si salta e non si paga; da quello di oggi al pesante torna al colore del livello, gratis | JUnit e test in mondo |
| un telaio senza pezzi | nulla si dipinge e nulla si salva; "applica" è spento | test in mondo |
| un pezzo rotto | si dipinge come gli altri e resta rotto | test in mondo |
| uscire o morire subito dopo un clic che dipinge | il clic vale intero o per niente: colori e tinte cambiano nella stessa chiamata; un preset appena salvato arriva nel file con il salvataggio dopo (§21.5) | codice della 4b-1 |
| tastiera e narratore | la schermata si usa solo con il mouse: limite da dichiarare in `docs/compat.md` con la 4b-2 | — |

### 5.19 Prove

- **JUnit** (Java puro): `StationReachTest` (distanza dall'impronta, finestra verticale, scelta fra più telai, pareggi), `StationActionTest` (ogni numero valido, i buchi della tabella, negativi, nessun numero oltre 127), `RepairRuleTest` (punti di un'unità per 180, 360, 520, 650, 800 di massimo, arrotondamento, tetto, unità che servono e che si pagano, pezzo peggiore del kit con pareggi e pezzo rotto), `DyePaletteTest` (i sedici valori fissati dal bytecode, nome e indice), `PaintRegionsTest` (con il legame alle due geometrie, contando i cubi per corporatura, slot, regione e stato), `ColorPresetTest` e `PaintPlanTest` (vernice e preset: cambi, costi, gambe sui due telai, costo 0 e 64, colore che non è una tinta solo dove cambierebbe, colore del livello gratis, tutto o niente, prima tinta mancante), `StationViewTest` e un andata e ritorno di `StationViewCodec` su un `FriendlyByteBuf` (come `ClientRulesPacketTest`), `HudLevelTest`, `HudModelTest` (al posto di `EnergyLineTest`), `HudLayoutTest` (i rettangoli di §12 a 427x240, 480x270, 640x360, 683x384, 640x270, 341x256 e 320x240 per le due mani, contro il braccio scalato, la fascia della barra, lo slot della seconda mano, le righe della chat e il mirino; la soglia di 424), `ClientPrefsFileTest` (assente, rovinato, chiavi sconosciute tenute, chiavi mancanti, scrittura sostitutiva), `ExoframesConfigTest` e `ConfigFileTest` (limiti della sezione `station`; il file della 3c senza problemi). Ogni tipo nuovo di `core/` citato in un test (regola 1c).
- **Test in mondo** (GameTest, quattro varianti; i conti esatti li fissano i piani: 208 per variante quando questo progetto è nato, 256 all'inizio della 4b, §19.5; 516 JUnit e 318 test in mondo all'inizio della 4b-2, §21.9): circa 24 nella parte 4a (posa delle due metà e i rifiuti, rottura di ogni metà con e senza piccone e in creativa con il conto degli oggetti, esplosione, pistoni; apertura sopra la stazione, a 2 blocchi e oltre, telaio bloccato, il più vicino; `stillValid` dopo raccolta, ingresso, blocco, rimozione; montare dal cursore e i rifiuti, smontare con l'inventario pieno, la cella scambiata; il lucchetto per proprietario, altro giocatore e operatore; una scrittura per tick; raccolta e posa con proprietario e bandierine; oggetto con pezzi rifiutato; registro in sola lettura senza nulla preso) e circa 24 nella 4b (riparazione di un'unità e fino in fondo con il conto del ferro, pezzo al massimo, creativa, tutti i pezzi; il kit nella tuta e sul telaio piazzato, nulla da riparare, creativa; verniciatura per regione con la tinta presa e il riassunto dell'entità rifatto, stesso colore gratis, colore del livello, gambe, tutti i pezzi, tinta mancante; preset salvati e applicati con i costi, colore che non è una tinta, tutto o niente, sola lettura, salvataggio e rilettura del dato dei preset, due giocatori). La 4c non ha test in mondo (nessun test in mondo vede un disegno). Aiuti nuovi dei test: posare una stazione, aprirla con il clic vero, premere un pulsante come fa il gioco base (`stillValid`, `clickMenuButton`, `broadcastChanges`), mettere uno stack sul cursore, salvare e rileggere i preset. Se su un loader l'apertura vera con il giocatore finto non passa (l'apertura di Architectury passa dalla rete del loader), i test costruiscono il menu del server con lo stesso costruttore e l'apertura la prova il client vero.
- **Client vero nel cloud.** `tools/client/client_shot.sh` impara a cliccare nelle schermate (oggi non sa: la ricognizione del codice §10): passi nuovi `@punta <x> <y>`, `@clic <x> <y> [sinistro|destro] [maiuscole]`, `@trascina <x1> <y1> <x2> <y2>`, con xdotool, che lo script usa già; le posizioni dei widget a 960x540 e scala 2 sono quelle di §5.3 per due (`leftPos` 82, `topPos` 19). Sequenze nuove: `m4a_shots.sh` (apertura con `@click destro`, l'anteprima disegnata nel suo riquadro sulle quattro varianti, il trascinamento che cambia solo il riquadro dell'anteprima, un pezzo montato e smontato con i clic, il lucchetto), `m4b_shots.sh` (riparazione con la barra della durata che cresce, verniciatura con la tinta lime, e blu dove ne servono due, misurata nel ritaglio dell'anteprima e poi sul telaio nel mondo, un preset, il kit nella tuta), `m4c_shots.sh` (i quattro stati dell'HUD con `/exoframe debug wear scrap <stato>` e `/exoframe debug energy <RE>`, comandi che ci sono già, in `command/ExoframeCommand`: lo stato vale per tutti e sei i pezzi insieme, quindi una sagoma mista come quella di `hud-destra-3-pezzo-rotto.png` resta nelle anteprime; con la mano destra e con la sinistra, `EXO_SHOT_MAIN_HAND`; controlli sugli scatti: i pixel dell'HUD, presi come differenza con lo stesso scatto dopo H, stanno tutti nel rettangolo atteso e nessuno nel riquadro del braccio, nella fascia della barra, nel mirino o nelle righe della chat; la vignetta c'è in prima persona e sparisce con il suo tasto, assegnato nelle opzioni che lo script scrive). Più le sequenze della 3c e della 3d aggiornate (§5.12). Gli scatti di riferimento in `docs/test-in-gioco/m4a-screenshot/`, `m4b-screenshot/`, `m4c-screenshot/`.
- **Server dedicato** avviato e fermato sulle quattro varianti a ogni parte (DEC-46).
- **Checklist per il PC**: `docs/test-in-gioco/m4a-stazione.md`, `m4b-riparare-verniciare.md`, `m4c-hud.md`, `m4d-grafica.md`, nella forma delle precedenti (intestazione, che cosa c'è da vedere, che cosa non c'è ancora, già verificato nel cloud, passi numerati, che cosa riportare, domande per il proprietario), scritte per essere seguite alla lettera dall'assistente sul PC, che non può fare domande; con i passi che il cloud non prova: suoni, suggerimenti al passaggio del mouse, un secondo giocatore, l'uscita dal server con la schermata aperta, il jar di produzione, la vignetta sopra e sotto gli elementi del gioco base sulle due versioni, la config della 3c (§5.15).

### 5.20 Classi e cuciture nuove

- **Comuni**: `content/StationBlock`, `content/StationItem`, `content/RepairKitItem`, `content/ModMenus`; `station/StationMenu`, `station/StationFinder` (la regola di §5.2 sul registro), `station/StationActions` (i gestori dei pulsanti), `station/StationViewCodec`, `station/StationNet`; un aiuto di `frame/` per montare e smontare in comune con le mani; `FramePlacement.refreshView` pubblico; in `frame/FrameInteractions` la voce del kit; in `content/ExoframeItem` la lettura dei dati dell'oggetto; voci nuove in `frame/FrameSounds`; `/exoframe debug reinforced` in `command/ExoframeCommand`; H nella riga di `frame/EntryHints`.
- **Core**: `core/station/` (`StationReach`, `StationAction`, `RepairRule`, `DyePalette`, `PaintRegions`, `ColorPreset`, `PaintPlan`, `StationView`), `core/frame/HudLevel`, la sezione `Station` di `core/config/ExoframesConfig`.
- **Client**: `client/StationScreen`, `client/SuitPreview` (la trasformazione del telaio in comune con `ExoframeEntityRenderer`), `client/SuitHud`, `client/HudModel`, `client/HudLayout`, `client/HudKeys` (H e vignetta), `client/ClientPrefs`; `configfile/ClientPrefsFile` (Java e Gson, come `ConfigFile`).
- **Cuciture** (in `docs/compat.md` nello stesso task):
  - `compat/CompatBlock` davanti a `compat/impl/BlockBase`: il clic neutro come `CompatEntityBlock` e un metodo neutro per `playerWillDestroy` (`void` su 1.20.1, `BlockState` su 1.21.1); `updateShape` si dichiara pubblico nel codice comune come già `rotate` e `mirror`. Se `EntityBlockBase` debba riusare la traduzione del clic lo decide il costruttore.
  - `compat/client/CompatContainerScreen` davanti a `compat/impl/client/ContainerScreenBase` (la "base client" rinviata da COMPAT): su 1.20.1 la sottoclasse chiama `renderBackground(GuiGraphics)`, su 1.21.1 lo fa già `Screen.render` e chiamarlo di nuovo scurirebbe due volte; un metodo neutro per il contenuto.
  - `compat/PresetAccess` con `compat/impl/PresetAccessImpl` e `PresetSavedData`.
  - Niente cuciture per menu e dati extra (`MenuRegistry` ed `ExtendedMenuProvider` di Architectury sono identici sulle due versioni, sempre con `FriendlyByteBuf`), pulsanti, tasti, gancio dell'HUD, tinte, `Item.use`, `GuiGraphics` (uguali [javap, ricognizione della piattaforma]).
  - **Registrazione della schermata.** `client/RedstoneExoframesClient.init()` chiama `ModMenus.STATION.listen(tipo -> MenuRegistry.registerScreenFactory(tipo, StationScreen::new))`, senza direttive. Perché così: `registerScreenFactory` vuole l'istanza del tipo e su NeoForge la cattura subito in un ascoltatore di `RegisterMenuScreensEvent` [sorgente di Architectury 13.0.11]; durante la costruzione della mod il tipo non c'è ancora e `RegistrySupplier.get()` lancerebbe [sorgente: "Value missing"]; `listen` richiama quando il tipo è registrato (subito su Fabric, all'evento dei registri su Forge e NeoForge) [sorgente; javap: `default void listen(Consumer<T>)` c'è in 9.2.14 e in 13.0.11]; su NeoForge gli eventi dei registri girano dentro `ClientModLoader.begin` (`CommonModLoader.begin` → `postRegisterEvents`), prima che `ClientHooks.initClientHooks` mandi `RegisterMenuScreensEvent` [sorgente di NeoForge 21.1.266 e ricognizione della piattaforma §1], quindi l'ascoltatore arriva in tempo; da `CLIENT_SETUP` sarebbe troppo tardi, in silenzio. È una deduzione: la prova nel client vero è il primo task della parte 4a, e passa solo se la schermata si apre davvero su NeoForge. Ripiego: un ascoltatore di `RegisterMenuScreensEvent` nell'entrypoint di NeoForge, che dentro l'evento chiama `event.register(ModMenus.STATION.get(), …)`.
  - **Nessun mixin nuovo** (scelta del costruttore): gli elenchi esatti di `tools/check_jars.sh` per i mixin non cambiano; cambia solo il controllo (f3) dei dati, che nomina la stazione e il kit.

## 6. Le parti

Cinque parti (D7), ognuna con piano, revisione e unione a `main` proprie, ognuna di circa dieci task, ognuna lascia un gioco giocabile. Una parte si unisce quando build, controlli, JUnit, test in mondo, sequenza del client vero e server dedicato sono verdi nel cloud sulle quattro varianti; le prove sul PC procedono in parallelo e ciò che trovano diventa il primo task della parte dopo (DEC-48). Ordine: 4a, 4b, 4c, 4d; la 4e è l'ultima e aspetta il suo spike.

| Parte | Contenuto | Fatta quando | Il proprietario può provare |
|---|---|---|---|
| **4a — Il banco** | Prova delle due cuciture; blocco 2x1; sezione `station` della config con `reachBlocks` e il caso del file della 3c; ricerca del telaio e `stillValid`; vista e `station_view`; schermata con segnaposto, pannello del telaio e anteprima girevole; pulsanti con la tabella di §5.6; montare e smontare pezzi e cella; lucchetto e rinforzato; raccolta e posa con i dati; passi nuovi di `client_shot.sh` e `m4a_shots.sh`; testi, suoni, `docs/compat.md`, checklist | Sulle quattro varianti la stazione si fabbrica, si posa e si rompe senza doppioni; si apre su un telaio piazzato sopra o entro 2 blocchi e ne mostra l'anteprima 3D, che si gira trascinando; dalla schermata si montano e smontano pezzi e cella e si blocca e sblocca il telaio; un telaio raccolto e ripiazzato conserva sblocco e rinforzo, e il proprietario quando a raccoglierlo è stato un altro giocatore (§5.11); tutto verde | fabbricare e posare la stazione, metterci accanto o sopra un telaio, aprirla, girare la tuta, montare e smontare pezzi e cella, bloccare il telaio e vedere che un altro giocatore non ci arriva |
| **4b — Riparare e verniciare** | Le chiavi della riparazione (4b-1) e dei costi (4b-2) nella sezione `station`; riparazione; kit da campo con la ricetta; tavolozza e verniciatura; preset con il loro dato salvato; la schermata completa (riga dei costi, anteprima dei colori); `m4b_shots.sh`; testi, suoni, checklist | Un pezzo rotto torna integro alla stazione con il ferro e cresce di un quarto con il kit, dentro la tuta e su un telaio piazzato; i pezzi si dipingono per regione con le tinte, l'anteprima mostra il colore prima di pagare e il mondo vede il telaio ridipinto; tre preset per giocatore si salvano, si applicano pagando e restano dopo un riavvio; un file di config della 3c funziona senza righe nel log; tutto verde | rompere un pezzo e ripararlo, fabbricare un kit e usarlo dentro la tuta, dipingere la tuta, salvare, cambiare e riapplicare un preset, riavviare il mondo |
| **4c — L'HUD** | `HudLevel`, `HudModel`, `HudLayout`; file delle preferenze; `SuitHud` al posto della riga; H e tasto della vignetta; vignetta; tutto ciò che la riga si porta dietro (§5.12); `m4c_shots.sh`; checklist | Chi indossa la tuta vede barra, celle di scorta e avviso, e con un elmo funzionante anche la sagoma colorata per stato e la vignetta; senza elmo o con l'elmo rotto solo la barra; con la mano destra e con la sinistra l'HUD sta nell'angolo opposto al braccio e i controlli sugli scatti lo trovano fuori da braccio, barra degli oggetti, barre di stato, mirino e righe della chat; H e la vignetta si ricordano dopo un riavvio del client; le sequenze della 3c e della 3d passano con la disposizione nuova; tutto verde | indossare la tuta e guardare l'HUD, consumare energia fino all'avviso, rompere l'elmo con `/exoframe debug wear rottame 3`, premere H, assegnare e premere il tasto della vignetta, mettere la mano principale a sinistra |
| **4d — La grafica** (D8) | Generatori del modello e delle texture della stazione, delle icone di stazione e kit, della texture della GUI (512x256 con lo sfondo di 316x232 e i disegni dei widget), dei disegni dell'HUD e degli angoli della vignetta, con i loro controlli in `tools/check_art.sh`; anteprime dagli script al proprietario (due o tre direzioni per il blocco, come per la tuta in M3); integrazione dopo la sua risposta; lo strato luminoso della tuta (RP-14: uno strato della mod con la maschera che c'è già, §16; la prima prova, con `AutoGlowingGeoLayer`, è scartata) con la sua prova nel client vero (scelta del costruttore: M3 lo prometteva "in M4", ed è arte già generata); checklist | La grafica scelta dal proprietario è generata da script, controllata da `check_art.sh` e integrata, e non resta nessun segnaposto di questa riga (l'icona del kit entra con il kit, nella 4b; le uscite di M3 di `tools/gen_placeholders.py`, cioè l'icona della mod, le icone degli oggetti e le facce del caricatore, non sono di questa riga, e i due strati trasparenti dell'armatura di 1.20.1 restano: non sono segnaposto); lo strato luminoso c'è sulle quattro varianti, oppure è tolto da una variante con una condizione di Stonecutter e il motivo scritto in §16 (decisione 5); tutto verde | vedere stazione, schermata e HUD con la grafica scelta, e la tuta con le luci di redstone accese |
| **4e — Animazioni** (D7) | In due pezzi (§23). La 4e-1, il primo istante: telaio e tuta si danno il cambio senza un attimo vuoto, all'ingresso e all'uscita, senza grafica nuova. La 4e-2, la tuta che si apre all'ingresso e la posa di ingresso (ANI-01), dopo una prova da buttare e il sì del proprietario alle anteprime. L'ingresso resta di un tick sul server (L-10). Il controllore di GeckoLib con `getInstanceId` ridefinito (ANI-02), previsto qui, non si usa: la posa la calcola la mod (§23.2). ANI-06 si chiude senza farlo e C-09 resta fuori (§23.2, §23.10) | Fuori dal "fatta quando" della milestone (D7); ogni pezzo ha il suo (§23.1). Se la prova da buttare non riesce, il movimento va a M5 | Entrare e uscire, guardandosi da fuori (§23.1) |

**Il primo task della 4a** (D7): un blocco stazione minimo (un blocco solo, segnaposto) il cui clic apre, con i dati extra, un menu la cui schermata è registrata come in §5.20 e disegna con `SuitDraw` una tuta fissa nel suo riquadro, con il ritaglio. Nella schermata c'è anche un pulsante segnaposto che il client senza schermo preme con `@clic` (il passo nuovo di §5.19, che nasce qui): il clic va al server con `clickMenuButton` e il numero 102, il più alto della tabella di §5.6, e torna come un cambio che si vede nella schermata (decisione di chi coordina: ogni task dopo si prova cliccando nella schermata, e né il clic di xdotool dentro una schermata sotto Xvfb né il numero nel byte di 1.20.1 né il ritorno dal server sono mai stati visti girare). Sulle quattro varianti nel client vero: passa se la schermata si apre davvero su ognuna (su NeoForge un errore sarebbe silenzioso), se nel riquadro dell'anteprima ci sono i pixel della tuta, se il pulsante premuto cambia la schermata e se il log è pulito. Se non passa su una variante, il lavoro si ferma e la decisione torna a chi coordina (ripieghi: §5.4 e §5.20).

**La 4a in due pezzi** (decisione di chi coordina, come la 3c): la **4a-1** sono i task 1-5 qui sotto (la prova delle cuciture con il pulsante; il blocco 2x1; portata, ricerca del telaio e `stillValid`; la vista; la schermata con il pannello del telaio, in sola lettura, e l'anteprima girevole), con i passi nuovi di `client_shot.sh` che servono, una sequenza `m4a1_shots.sh`, il server dedicato e una checklist ridotta; si unisce a `main` da sola. La **4a-2** sono i task 6-10 (azioni, montare e smontare, lucchetto e rinforzato, raccolta e posa, il resto degli strumenti, testi e checklist della 4a). La 4a-2 è il codice che cambierebbe con le risposte del proprietario sugli slot della schermata (§8 punto 1) e sulla domanda 11, quindi si pianifica dopo quelle risposte (arrivate il 27 novembre 2026: nessuno slot, e la domanda 11 con il valore di §5.11).

**Ordine indicativo dei task** (i piani lo fissano):

- 4a: (1) la prova delle due cuciture; (2) il blocco 2x1 con la cucitura nuova, bottino, ricetta e segnaposto; (3) `StationReach`, la sezione `station` con `reachBlocks`, ricerca del telaio e `stillValid`; (4) `StationView`, codec, dati extra e `station_view`; (5) `CompatContainerScreen` e la schermata con pannello del telaio e anteprima; (6) `StationAction`, ordine dei controlli, scelta, montare e smontare; (7) lucchetto, rinforzato, `/exoframe debug reinforced`; (8) raccolta e posa con i dati; (9) passi nuovi di `client_shot.sh`, `m4a_shots.sh`, server dedicato; (10) testi, suoni, `docs/compat.md`, checklist.
- 4b: (1) le altre chiavi della sezione `station`; (2) `RepairRule` e riparazione; (3) il kit; (4) `DyePalette`, `PaintRegions` e verniciatura; (5) la schermata: costi, tavolozza, anteprima dei colori; (6) preset: regole e dato salvato; (7) preset nella schermata; (8) `m4b_shots.sh`, server dedicato; (9) testi, suoni, `README.md`, checklist. Per la 4b-2 vale l'ordine di §21.1.
- 4c: (1) `HudLevel`, `HudModel`, `HudLayout`; (2) il file delle preferenze; (3) `SuitHud`; (4) i tasti; (5) la vignetta; (6) ciò che la riga si porta dietro; (7) `m4c_shots.sh` e le sequenze della 3c e della 3d sulle quattro varianti; (8) checklist.
- 4d: (1) generatori e anteprime per il proprietario; (2) integrazione dopo la risposta; (3) strato luminoso; (4) scatti e checklist.

**Il "fatta quando" della milestone 4**: 4a, 4b, 4c e 4d fatte; così GEN §8 ("Blocco stazione con GUI, riparazione, verniciatura, HUD, tasti", con il solo tasto H e quello della vignetta: G e N sono di M5, D1) è coperto sulle quattro varianti. La 4d aspetta la risposta del proprietario alle anteprime: gli script delle anteprime si possono scrivere già durante la 4a, così la risposta arriva mentre si costruiscono 4b e 4c.

## 7. Che cosa resta al costruttore

I testi esatti dei messaggi, dei suggerimenti e dei pulsanti (la traccia è in §5.16); i nomi interni delle classi e degli aiuti dei test che qui non sono fissati; le sfumature dei pannelli e dei segnaposto; la sensibilità esatta del trascinamento e la scala dell'anteprima, entro quanto scritto; come si confronta la vista a ogni tick; se `EntityBlockBase` riusa la traduzione del clic della base nuova; la forma interna del codec della vista e del dato dei preset entro le chiavi date; le soglie dei controlli sugli scatti (misurate sulla prima variante e scritte nello script con il valore misurato accanto); l'ordine dei task dentro una parte, salvo il primo della 4a e lo spike della 4e.

## 8. Scelte del costruttore da far vedere al proprietario

1. Nessuno slot nella stazione, nemmeno transitorio: materiali e tinte si pagano dall'inventario, i pezzi si montano lasciandoli dal cursore sul loro posto; la stazione non ha block entity (§4.2, dentro D3). Confermata dal proprietario il 27 novembre 2026.
2. Tutte le azioni passano dai pulsanti del menu del gioco base, con una tabella di numeri da 0 a 102 e la scelta del pezzo sul server; un pacchetto nuovo solo dal server al client, nessuno dal client al server (§4.1, §5.6, §5.13).
3. La stazione lavora solo sui telai piazzati, sul più vicino a portata che il giocatore può usare; chi indossa la tuta esce accanto alla stazione (§5.2).
4. Due metà affiancate davanti a chi posa, la laterale alla sua destra; cubi pieni, così un telaio può stare anche sopra; i pistoni non la spostano; senza piccone non cade (§5.1).
5. Una sola stazione cade, da qualunque metà la si rompa con il piccone; in creativa o senza piccone nessuna (§5.1).
6. Schermata di 316x232, che ci sta anche alla grandezza minima dell'interfaccia; pannello del telaio visto di fronte come l'anteprima (§5.3).
7. Nessuno scambio di pezzi dalla stazione: per cambiare un pezzo lo si smonta prima (§5.7).
8. Il kit ripara il pezzo messo peggio, all'istante, dentro la tuta o su un telaio piazzato (§5.8).
9. Una tinta è un colore, senza miscele; tornare al colore del livello è gratis; i pezzi sciolti non si dipingono (§5.9).
10. Tre preset numerati, senza nome; applicare un preset è tutto o niente (§5.10).
11. Un telaio raccolto da un altro giocatore resta del suo proprietario quando lo si ripiazza (§5.11; domanda 11).
12. L'HUD in un gruppo solo nell'angolo in basso opposto al braccio, che cambia lato con la mano principale; in alto a sinistra se l'interfaccia è più stretta di 424 pixel (§4.3, §5.12).
13. Una legenda di colori per tutto l'HUD: anche l'energia diventa verde, rossa, grigia (§5.12; domanda 9).
14. La vignetta solo negli angoli, in prima persona, con un tasto senza predefinito (§5.12; domanda 10).
15. Le celle di scorta sono le celle cariche dell'inventario (§5.12).
16. Il pezzo messo peggio non ha più una riga sua: lo mostra la sagoma; senza elmo nessuna informazione sui pezzi, come vuole GIOCO (§5.12).
17. Con la mappa a due mani l'HUD resta sopra il braccio dell'altra mano (§5.12).
18. I preset in un dato salvato loro, scritti quando salva il gioco, con lo scrittore del registro; un crash può perdere gli ultimi preset, mai oggetti (§5.14).
19. Il file delle preferenze del client lo riscrive il client, tenendo le chiavi che non conosce (§5.14).
20. Nessun mixin nuovo; nessun innalzamento dello schema del registro (§5.20, §5.14).
21. Senza un elmo funzionante si vedono barra, percentuale, celle di scorta e avviso: la "barra" di GIOCO (§5.12, C-04).
22. Dalla stazione si monta e si scambia anche la cella, e il pulsante "Tutti" ripara e dipinge la tuta intera (§5.7, §5.3).
23. Il kit funziona anche su un telaio piazzato (§5.8).
24. Lo strato luminoso della tuta entra nella parte 4d (§6, RP-14).
25. `/exoframe debug reinforced` per provare il rinforzato; `station.reachBlocks` in config; un oggetto telaio con pezzi nei dati non si posa (§5.11, §5.15).

Scelte del controllo (le ha fatte chi coordina, dopo la lettura del costruttore):

26. La stazione si rompe come il letto: solo dalla metà laterale si toglie prima la principale, senza oggetti; così né la creativa né la mano nuda fanno cadere una stazione (§5.1).
27. La scelta del pezzo resta sul server, cambia solo con i pulsanti e viaggia nella vista; uno slot svuotato resta scelto e non costa nulla (§5.6).
28. Le gambe hanno il secondario solo sulla corporatura le cui ossa `_p2` hanno cubi: oggi il pesante. Sul telaio di oggi le ossa vuote restano (§5.9).
29. Un file dei preset illeggibile non si cancella: vale la copia precedente, o il file si mette da parte e si riparte vuoti (§5.14).
30. "Ripara" con tutti i pezzi scelti e poco ferro ripara quelli che può, nell'ordine degli slot (§5.8).
31. La vista dice al client se `server.ownerOnlyFrames` è acceso (§5.5).
32. Le anteprime e il loro script entrano nel repository, in `anteprime/2026-11-19-m4/` (in testa).

## 9. Domande per il proprietario

Ognuna con il valore che il lavoro segue finché non risponde.

1. **Riparazione del Rottame** (D6): materiale e resa di un'unità. Intanto un lingotto di ferro ripara il 25 % della durata massima (45 punti su 180), come un'unità all'incudine del gioco base (`station.repairMaterialScrap`, `station.repairUnitFraction`). **Risposta del proprietario (18 dicembre 2026): va bene.**
2. **Ricetta del kit da campo** (D6). Intanto `_I_` / `CrC` / `_I_` (due ferro, due rame, una redstone), un kit per ricetta, pile da 16; ripara il 25 % del pezzo messo peggio (`damage.repairKitFraction`). **Risposta del proprietario (18 dicembre 2026): va bene.**
3. **Costo della verniciatura** (D6). Intanto una tinta per regione e per pezzo che cambia; tornare al colore del livello gratis (`station.paintDyesPerRegion`). **Risposta del proprietario (18 dicembre 2026): va bene.**
4. **Costo di un preset** (D6). Intanto come la verniciatura, una tinta per ogni regione che cambia; salvare gratis (`station.presetDyesPerRegion`). **Risposta del proprietario (18 dicembre 2026): va bene.**
5. **Effetto di `rinforzato`** (D6, per M5). Intanto nessuno: si conserva e si mostra. **Risposta del proprietario (18 dicembre 2026): si decide con M5, i moduli; intanto resta solo mostrato.**
6. **Colore secondario delle gambe** (C-06, Q-04). Intanto le gambe hanno solo il primario e il secondario delle gambe è spento; se lo vuoi, la grafica aggiunge la fascia alla caviglia (la proposta di M3) e la regola si accende con lei. **Risposta del proprietario (18 dicembre 2026): "fai tu per me è uguale".** Scelta di chi coordina: restano il solo primario e il secondario spento. Con la 4b-2 il secondario delle gambe è acceso sul pesante, la cui grafica, arrivata dopo questa risposta, quei cubi li ha; sul telaio di oggi resta spento (§21.3).
7. **Ricetta della stazione** (L-13). Intanto `CCC` / `ITI` / `IrI` (tre rame, quattro ferro, un banco da lavoro, una redstone). **Risposta del proprietario (18 dicembre 2026): "più complicato".** Proposta di chi coordina, confermata dal proprietario il 18/12 ("Ricette ok"): `CCC` / `IAI` / `IRI` (tre lingotti di rame, quattro di ferro, un'incudine al centro, un blocco di redstone). È entrata con la 4p-2, e vale solo l'incudine intera (design exoframe pesante §12.9).
8. **Posizione dell'HUD** (C-01, Q-01). Intanto in basso, nell'angolo opposto alla mano principale; l'alternativa è tutto in alto a sinistra. **Risposta del proprietario (27 novembre 2026): in basso, nell'angolo opposto alla mano principale.**
9. **Colori dell'energia** (C-03). Intanto verde, rosso sotto il 10 %, grigio a zero, come la sagoma; prima erano verde, giallo, rosso. **Risposta del proprietario (27 novembre 2026): verde, rosso sotto il 10 %, grigio a zero.**
10. **Vignetta**. Intanto accesa, con un tasto da assegnare per spegnerla; si può dare un tasto predefinito o un interruttore nella stazione. **Risposta del proprietario (18 dicembre 2026): come sta ora.**
11. **Di chi è un telaio raccolto e ripiazzato**. Intanto: se l'ha raccolto un altro giocatore (un telaio sbloccato prestato), resta del suo proprietario; se l'ha raccolto il proprietario, chi lo posa ne diventa proprietario, così un telaio si può regalare o scambiare (§5.11). Prima della milestone 4 diventava sempre di chi lo posava. L'alternativa: il proprietario resta sempre nell'oggetto e la posa si rifiuta a chi non potrebbe usare il telaio, con l'oggetto che resta in mano. **Risposta del proprietario (27 novembre 2026): il valore di sopra; un telaio raccolto da un altro giocatore resta del suo proprietario.**
12. **Il vetro della visiera acceso** (parte 4d, §16). Intanto la visiera, verde scuro, si accende con le luci, come vuole la maschera da M3 (cella, spie e vetro). L'alternativa: si accendono solo cella e spie, e il vetro resta com'è alla luce del mondo (una riga del generatore della grafica). **Risposta del proprietario (18 dicembre 2026): si illumina insieme alle luci (come sta ora).**
13. **Luci senza energia** (parte 4d, §16). Intanto le luci sono sempre accese, anche sul telaio nudo, senza cella o a 0 RE. L'alternativa: spente senza cella o a 0 RE; la vista della tuta dovrebbe portare l'energia, un lavoro piccolo ma a parte. **Risposta del proprietario (18 dicembre 2026): spente senza cella o a 0 RE.** È entrata con la 4p-2, per tutti e due i telai, al buio e di giorno (design exoframe pesante §12.8 e §13).
14. **Dove la stazione mostra le sue risposte** (parte 4b-1, §15 e §19.3). Intanto nella sua schermata, nella riga dei costi in fondo al pannello dei preset: due righe per circa 3 secondi, o fino al clic dopo, e in quel tempo la riga non mostra i costi della 4b-2. Prima della 4b-1 andavano sulla barra delle azioni, sotto la schermata e quasi sempre coperte. Le alternative: in chat (restano nella cronologia anche dopo la chiusura), o nella riga del titolo (una riga sola, con testi più corti). **Risposta del proprietario (18 dicembre 2026): in fondo alla sua schermata (come sta ora).**
15. **Il kit nella seconda mano su un telaio piazzato, con la tuta addosso e la mano principale vuota** (parte 4b-1, §19.4, scelta 12). Intanto vince la mano principale, che a mano vuota chiede di entrare nel telaio: l'ingresso si rifiuta con il suo messaggio ("You are already inside an exoframe", o quello della cella se il telaio non ne ha una carica) e il kit non fa nulla; con un oggetto che sul telaio non fa nulla nella mano principale (una spada, un bastone) il kit ripara il telaio piazzato. L'alternativa: con la tuta addosso la mano principale vuota lascia il clic al kit della seconda mano, che ripara il telaio piazzato (una regola in `FrameInteractions` e un passo del test in mondo del kit). **Risposta del proprietario (18 dicembre 2026): "fai tu".** Scelta di chi coordina: resta com'è, vince la mano principale.
16. **Due pulsanti "All"** (parte 4b-1, §5.16 e §19.7). Intanto "All", a destra della cella, sceglie tutti i pezzi, e "All: N", a destra di "Repair", ripara fino al massimo: con le scritte solo in inglese i due nomi si somigliano (in italiano erano "Tutti" e "Tutto: N"), e li distinguono i suggerimenti. L'alternativa: un'etichetta diversa per uno dei due, che stia nel suo pulsante ("All: N" è largo 59 pixel), con la 4b-2, che rifà i testi dei costi (§20). **Risposta del proprietario (18 dicembre 2026): "modifica": un'etichetta diversa per uno dei due, con la 4b-2.** Con la 4b-2 "All: N" diventa "Max: N" (§21.4).

## 10. Rischi

- **La registrazione della schermata su NeoForge** (§5.20): la via scelta viene dai sorgenti, non è mai stata vista girare; se sbaglia, la schermata non si apre e nessuno lo dice. Mitigazione: è il primo task, con la prova nel client vero sulle quattro varianti e un ripiego pronto.
- **La stessa registrazione su Forge 1.20.1**: lì `registerScreenFactory` chiama subito `MenuScreens.register` [sorgente di Architectury 9.2.14], quindi dentro l'evento dei registri, durante il caricamento delle mod, e scrive una mappa del gioco base non sincronizzata; se quel caricamento corresse in parallelo con un'altra mod che fa lo stesso ci sarebbe una corsa [non verificato: oggi le registrazioni client della mod girano allo stesso punto senza problemi osservati]. Mitigazione: il primo task la guarda su Forge; ripiego, la registrazione da `CLIENT_SETUP` con il lavoro accodato sul thread principale, che su Forge arriva in tempo.
- **La tuta disegnata in una schermata** (§5.4): luce, normali con la scala negativa in z, ritaglio su 1.20.1, il segno `young` del modello: mai provato fuori dal mondo e dall'anteprima dell'inventario. Mitigazione: nello stesso primo task, con il ripiego del renderer dell'entità.
- **Il giocatore finto dei test e l'apertura del menu**: l'apertura di Architectury passa dalla rete del loader, che il giocatore finto può non avere; mitigazione in §5.19 (il menu costruito direttamente, l'apertura provata dal client vero).
- **I passi nuovi del client senza schermo** (`@punta`, `@clic`, `@trascina`): strumento nuovo, coordinate fisse a 960x540; mitigazione: un selftest dei passi, e gli scatti misurati solo dopo aver visto che il clic arriva.
- **La vignetta sopra o sotto l'HUD del gioco base secondo il loader** (§5.12): sotto su NeoForge 1.21.1, sopra su Fabric 1.21.1 e su 1.20.1; differenza voluta e leggera; la guardano gli scatti della 4c e la checklist.
- **Lo spike delle animazioni** (4e): può non riuscire; per questo è fuori dal "fatta quando".
- **L'arte della 4d aspetta il proprietario**: fino ad allora la milestone vive con i segnaposto; gli script delle anteprime partono presto.

## 11. Tracciabilità

Ogni voce delle ricognizioni che tocca M4, con dove la tratta questo progetto.

| Voce | Dove |
|---|---|
| M4-01 … M4-06 (perimetro, quattro varianti, checklist, che cosa non è M4) | §1, §2, §6, §5.19 |
| RP-01 stazione e GUI, verniciatura dal gioco | §5.1-§5.11; parti 4a, 4b |
| RP-02 HUD vero al posto della riga | §5.12; parte 4c |
| RP-03 posizione della riga | §4.3; domanda 8 |
| RP-04 moduli attivi | M5 (D1) |
| RP-05 animazioni di apertura e posa di ingresso | parte 4e-2 (§23.4), dopo la prova da buttare e il sì del proprietario (D7) |
| RP-06 riparazione | §5.8; parte 4b |
| RP-07 `reinforced` e `unlocked` persi nella raccolta | §5.11; parte 4a |
| RP-08 sblocco dal gioco | §5.11; parte 4a |
| RP-09 controlli dell'installatore dei moduli | M5 (D1) |
| RP-10 regola dello `schema` per livelli, slot, moduli nuovi | resta com'è; M4 non ne aggiunge (§5.14, D1) |
| RP-11 `module_toggle` | M5 (D1) |
| RP-12 dati extra dei menu, basi client | §5.5, §5.20; parte 4a |
| RP-13 mixin del lampeggio degli slot | M5 (§2) |
| RP-14 strato luminoso | parte 4d, con uno strato della mod (§16) |
| RP-15 da M3 §10 "per M4": arti nelle piastre, `getInstanceId`, coscia, braccia del pilota, generatore oltre un livello | `getInstanceId` non serve e le braccia del pilota si chiudono senza farle (§23.2, punti 1 e 7); arti nelle piastre e coscia aspettano Q-02; generatore oltre un livello M5 |
| RP-16 passaggio sulla grafica (ombra, mantello, pilota accovacciato, `Face.occlusion`) | non M4: aspettano le prove sul PC e Q-03, Q-05, Q-06 |
| RP-17 animazione del cambio cella | con la 4e-1 le mani scendono finché si tiene R (§23.3); la cella che si muove vuole una geometria nuova e resta fuori (§23.10) |
| RP-18 braccio in prima persona | fatto nella 3d; vincola l'HUD (§4.3, §5.12, §12) |
| C-01 angoli dell'HUD | §4.3; domanda 8 |
| C-02 HUD e braccio | §4.3, §5.12, §12 |
| C-03 colori delle condizioni | §5.12; domanda 9 |
| C-04 regola dell'elmo | §5.12 (`HudLevel`) |
| C-05 moduli in M4 o in M5 | M5 (D1); spazio riservato in GUI e HUD |
| C-06 secondario delle gambe | §5.9; domanda 6 |
| C-07 scala della tuta e stazione | §5.1 (tre blocchi liberi sopra la stazione), §5.4 (scala dell'anteprima) |
| C-08 decalcomanie | M5 (D1) |
| C-09 animazione del cambio cella | come RP-17 |
| C-10 scintille dello stato critico | M5 (§2) |
| C-11 differenze minori | blocchi e oggetti restano in `content/`; `Platform` non prende un "menu type" (basta `MenuRegistry` di Architectury); in M4 i tasti sono H e la vignetta |
| L-01 blocco 2x1 | §5.1 |
| L-02 "entro 2 blocchi" e il telaio che sparisce | §5.2, §5.18 |
| L-03 contenuto e vita della GUI, due giocatori | §4.2, §5.3, §5.18 |
| L-04 riparazione e kit | §5.8; domande 1 e 2 |
| L-05 verniciatura | §5.9; domanda 3 |
| L-06 preset | §5.10, §5.14; domanda 4 |
| L-07 dettagli dell'HUD | §5.12 |
| L-08 G e N senza moduli | non esistono in M4 (D1) |
| L-09 rinforzato e sblocco | §5.11; domanda 5 |
| L-10 animazione di apertura e atomicità | parte 4e: l'ingresso resta di un tick sul server, il movimento è solo del client (§23.3, §23.4) |
| L-11 config dei valori nuovi | §5.15 |
| L-12 suoni | §5.17 |
| L-13 ricette | §5.1, §5.8; domande 2 e 7 |
| Q-01 posizione della riga | domanda 8 |
| Q-02, Q-03, Q-05, Q-06 grafica della tuta | restano aperte; non M4 |
| Q-04 secondario delle gambe | domanda 6 |
| Q-07 braccio in prima persona | resta aperta; se cambiano grandezza o spostamento del braccio, si rimisurano i riquadri di D2 e i controlli di §12 |
| Q-08 nessuna riparazione fino a M4 | chiusa dalla parte 4b |
| Q-09 decalcomanie | M5 |
| Q-10 politica dei mixin | M4 non aggiunge mixin |
| Q-11 telai piazzati e permessi | la stazione segue le regole di oggi (§5.2, §5.11) |
| Q-12 bilanciamento | invariato; l'HUD lo rende visibile |

## 12. Anteprime e controllo della disposizione

Le anteprime (MOCK-UP, in `anteprime/2026-11-19-m4/`; elenco in testa) sono disegnate da uno script che legge gli stessi rettangoli di §5.3 e §5.12, su scene fatte con gli scatti di riferimento del repository (il braccio della 3d, con il magenta di prova riportato al bronzo; le barre di stato della sopravvivenza dalla 3c; la tuta della 3a per l'anteprima 3D). Lo stesso script controlla le sovrapposizioni; l'esito, in pixel dello schermo a 960x540 con la scala dell'interfaccia 2:

| Mano, livello | HUD | Mirino 60x60+450+240 | Barra e stato 380x100+290+440 | Righe della chat x 0-664, y 280-460 | Braccio disegnato | Seconda mano | Di passaggio |
|---|---|---|---|---|---|---|---|
| destra, `FULL` | 176x70+4+466 | libero | libero | libero | 286x205+674+335: libero | 58x46+240+494: libero | nessuno |
| destra, `BAR_ONLY` | 134x70+46+466 | libero | libero | libero | libero | libero | nessuno |
| sinistra, `FULL` | 176x70+780+466 | libero | libero | libero | 286x205+0+335: libero | 58x46+662+494: libero | indicatore del salvataggio (1.21.1 e Fabric 1.20.1; Forge 1.20.1 non lo disegna), riga più bassa dei sottotitoli |
| sinistra, `BAR_ONLY` | 134x70+780+466 | libero | libero | libero | libero | libero | gli stessi |

- Ogni HUD sta nel riquadro del braccio **dell'altra mano**, che con quella mano non si disegna; lo tocca solo con la mappa a due mani (§5.12, accettato).
- Angoli della vignetta: in alto a sinistra e in basso a sinistra nessun elemento del gioco base; in alto a destra, di passaggio, effetti e avvisi; in basso a destra, di passaggio, indicatore del salvataggio e sottotitoli. L'angolo in basso a sinistra comincia a y 460, dove finiscono le righe della chat.
- Altre grandezze dell'interfaccia (i riquadri del braccio sono misurati solo a 960x540, M3 §13; qui sono ricavati scalandoli con l'altezza, come il disegno 3D, e restano una deduzione): a 427x240, 480x270, 640x360, 683x384 e 640x270 il gruppo sta in basso nell'angolo giusto e non tocca nulla, con le due mani; a 341x256 e 320x240 va in alto a sinistra e non tocca nulla, salvo le barre dei boss, di passaggio.
- GUI della stazione, 316x232: ci sta in 320x240 (margini 2 e 4), in 427x240 (55 e 4), in 480x270 (82 e 19); i cinquantasei widget non si sovrappongono e stanno tutti dentro la schermata.

Esito del controllo: tutto libero. Le immagini mostrano anche ciò che il controllo non misura: la riga della chat subito sopra il gruppo (`hud-destra-1-energia-piena.png`), la sagoma con un pezzo rotto, uno critico e uno non montato (`hud-destra-3-pezzo-rotto.png`), la sola barra senza elmo (`hud-destra-4-senza-elmo.png`), lo scambio di lato con la mano sinistra (`hud-sinistra-2-energia-bassa-pezzo-danneggiato.png`), ogni immagine con un ingrandimento x2 del gruppo; la schermata con il suggerimento di una tinta (`gui-stazione.png`) e alla grandezza minima (`gui-stazione-640x480.png`); la stazione con il telaio a portata e la zona dei 2 blocchi (`blocco-stazione.png`). Sono anteprime di disposizione e di stile, non la grafica: quella la decide il proprietario sugli script della parte 4d (D8).

## 13. Riporti della parte 4a-1

La 4a-1 è su `main` (fino a `f6da189`); le carte della sua esecuzione sono sul ramo `archivio/m3c-fascicoli`, in `docs/archivio/m4a1-esecuzione/`. Ciò che resta per le parti dopo, dalle revisioni dei task e dalla revisione finale:

- **Per la 4a-2:**
  - **Il lucchetto.** La regola di chi può bloccare e sbloccare oggi sta in due copie: `FramePermissions.canToggleLock` (con `player.hasPermissions(2)`) e il comando in `ExoframeCommand` (con `source.hasPermission(2)`). Quando arriva il pulsante del lucchetto, il comando chiama `canToggleLock` (tenendo esplicita la differenza della sorgente), oppure i due Javadoc si nominano a vicenda.
  - **La prova misurata di `station_view`.** Nella 4a-1 il pacchetto che arriva a schermata aperta ha solo la prova di fumo `/exoframe unlock`; con il lucchetto c'è un cambio che si vede, e la sequenza lo misura.
  - **Gli spazi vuoti del pannello.** L'icona tenue del tipo di pezzo di §5.3 arriva qui: nella 4a-1 c'è il fondo scuro con il bordo grigio.
  - **L'intestazione del pannello centrale è stretta.**
    - "Braccio sinistro: vuoto" occupa 114 pixel in un campo di 110.
    - Con `tiers.maxDurability` da 10 000 in su, i numeri della durata toccano la parola della condizione; lo stesso vale per la cella con un `energy.cellCapacity` molto grande.
  - **`StationScreen` è già di 443 righe.** Con i widget della 4a-2 il disegno del pannello del telaio e dell'intestazione va in classi sue.
  - **I gesti del mouse.**
    - Ogni widget che segue un trascinamento usa la distanza dal punto premuto, come l'anteprima: su 1.21.1 `mouseDragged` arriva sommato per fotogramma.
    - Il rilascio che chiude un gesto della schermata non arriva al gioco base, che altrimenti getterebbe o poserebbe la pila sul cursore.
  - **Il pulsante di prova 102 se ne va** quando il 102 ha la sua azione. Il controllo `pulsante` di `m4a1_shots.sh` diventa quello di un pulsante vero, per esempio la scelta 0-7.
- **Per la 4c:** il piano (`docs/superpowers/plans/2026-11-20-m4c-hud.md`) segue i valori provvisori delle domande 8-10. La sua decisione 1 ("Senza cella" sulla riga della barra vuota, perché "Nessuna cella" non entra nella riga) è stata seguita: chiesta al proprietario prima del Task 1, finora senza obiezioni; cambiarla costa un testo e una costante.
- **Limiti accettati della 4a-1** (in `docs/compat.md` e nel Javadoc di `StationBlock`):
  - su Forge 1.20.1, un piccone che si rompe proprio sul colpo che rompe la metà laterale fa perdere la stazione;
  - su NeoForge, la regola della rottura usa `hasCorrectToolForDrops` a un argomento, che non manda `PlayerEvent.HarvestCheck`.

## 14. Riporti della parte 4c

Le carte dell'esecuzione della 4c sono sul ramo `archivio/m3c-fascicoli`, in `docs/archivio/m4c-esecuzione/`. Ciò che resta per le parti dopo, dalla revisione finale (decisione R22); sono righe brevi, per chi le raccoglie.

- **Per la 4d, che ridisegna la grafica dell'HUD:**
  - Fissare in `HudLayoutTest`, a grafica finita, i rettangoli della sagoma e dell'avviso e la larghezza vera di due cifre delle celle di scorta (oggi `TWO_DIGIT_SPARE` = 18 è dedotta, non misurata). Fatto nella 4d: `HudLayoutTest.silhouetteAndWarningRectsAreFixed` fissa i sei pezzi e l'avviso, e `TWO_DIGIT_SPARE` = 18 è misurata nel gioco ("×10" su 1.21.1-neoforge: l'icona a 41 e il testo a 47 nel sottogruppo dell'energia).
  - Fissare il corpo della barra `122x10+52+510` (`BAR_FILL` senza la prima riga) in `screenRectsAtNineSixtyMatchTheSequence`; il riquadro `barra-esaurita` `42x16+50+482` dipende dalla larghezza di "0%" e si fissa solo con una larghezza misurata nel gioco. Fatto nella 4d: il corpo è fissato in `screenRectsAtNineSixtyMatchTheSequence`, e il riquadro `barra-esaurita` lo controlla esatto, nel gioco, `m4c_shots.sh` (`WARNING_PERCENT_RIGHT`), non un JUnit.
  - Fissare il riquadro `testo` `46x14+50+482` in `m4c_shots.sh` (si controlla con `M4C_SOLO_CONTROLLI=1` sugli scatti che ci sono). Fatto nella 4d: `TEXT_BOX_RIGHT` di `m4c_shots.sh`, nel controllo `testo`.
  - Un'unica costante per il rosso della carica della cella: oggi `HudModel.CELL_CHARGE` e `StationLayout.CELL_RED`, con lo stesso valore. Non vale più: con la 4d le due costanti non ci sono più, perché il codice non disegna più quel rosso: sta nei disegni delle texture (nella stazione `CELL_RED` di `tools/art/gui_layout.py`, nell'HUD l'icona della cella).
- **Test in più, quando si toccano quei file:**
  - In `ClientPrefsFileTest`, un file con una voce giusta e una sbagliata (`{"hudHidden": "yes", "vignette": false}`): ne vengono i predefiniti.
  - In `HudLayoutTest`, un `intersects` vero e un `contains` falso.
- **Dalla prova sul PC (DEC-48: ciò che trova diventa il primo compito della parte dopo):** che cosa si vede su Fabric 1.21.1 dei sottotitoli e dell'indicatore del salvataggio, e su NeoForge 1.21.1 di F3 sopra il gruppo; sono dedotti dal bytecode, non visti nel cloud (le decisioni sono nelle carte archiviate sopra).
- **Ciò che l'esecuzione ha smentito del piano** (il piano resta com'era stato scritto):
  - "×0" è largo 12, non 11.
  - `options.txt` vuole la riga `version:` perché le righe `key_` contino.
  - Se gli strati del gioco base stanno sopra o sotto l'HUD dipende dal loader, non dalla versione (§5.12).
  - Il controllo `riavvio` confronta il `nascosto` della prova A con il `riavvio-nascosto` della C, e `riavvio-senza-tuta` non c'è più (la tuta alza la camera).
- **Le domande 8-10 del proprietario** restano ai valori provvisori; la decisione 1 ("Senza cella") è seguita.

## 15. Riporti della parte 4a-2

Le carte dell'esecuzione della 4a-2 sono nel `.superpowers/` locale, che non è nel repository: ciò che serve alle parti dopo sta qui. Il codice è stato approvato alla revisione finale; resta un limite da sistemare e una lista di piccole cose.

- **Per la 4b, come primo compito: le risposte della stazione sono coperte dalla sua schermata.**
  - **Che cosa.** Le risposte sulla barra delle azioni ("Quello slot è già occupato", "Telaio sbloccato: chiunque può usarlo", "Telaio bloccato: può usarlo solo il proprietario", "La stazione non è riuscita a cambiare il telaio (vedi il log del server)") sono disegnate dietro la schermata della stazione finché è aperta, perché la schermata è opaca e il gioco base disegna la barra sotto di essa. Il codice è in `StationActions.java` (`FAILED` e le risposte del lucchetto) e in `FrameFitting` tramite `FrameInteractions.tell` (slot occupato): tutti usano `displayClientMessage(…, true)`.
  - **La misura.** Il testo della barra occupa l'altezza dell'interfaccia meno 72 fino a meno 63; il bordo basso della schermata sta a (altezza − 232) / 2 + 232. Il testo è quindi coperto del tutto fino all'altezza 358, in parte da 359 a 375, libero da 376. Con la scala Auto l'altezza resta sotto 360 in ogni finestra di almeno 640×480, e la barra è coperta a ogni risoluzione comune; solo una scala piccola scelta a mano la porta fuori (per esempio 1080p a scala 2, altezza 540). Su 1.21.1 lo sfocato dello sfondo dei menu probabilmente la sfoca anche lì: non verificato.
  - **Perché il danno qui è piccolo.** Il lucchetto risponde già con il suo disegno (dalla vista del server) e con il suono della porta di ferro; uno slot occupato si vede nel pannello e non succede nulla, come nel gioco base; solo il messaggio di errore porta un'informazione che non sta altrove, e nel gioco vero, a schermata aperta, non dovrebbe arrivare mai: un registro in sola lettura non ha telai piazzati, quindi la stazione non si apre, e quel messaggio lo fa nascere solo l'aiuto dei test `refusePlacedUpdates` (dedotto dal codice, non visto girare, §19.2).
  - **Perché alla 4b, come primo compito.** La 4b aggiunge rifiuti il cui messaggio è l'unica spiegazione ("Questo pezzo non ha bisogno di riparazioni", "Il preset contiene un colore che non viene da una tinta"), e ha la riga del costo, il posto naturale per un testo nella schermata; la domanda al proprietario sul dove mostrarli è già nella checklist. Dentro questa parte non c'è una correzione sana: leggere il messaggio del gioco base richiede un mixin, che i vincoli non permettono, e `ClientSystemMessageEvent` di Architectury parte solo dal mixin di Fabric (sulle versioni Forge e NeoForge nessun'altra classe del jar lo richiama, quindi probabilmente non parte mai).
  - **La correzione più piccola, per la 4b.** La risposta della stazione viaggia con i dati della stazione: un campo di `StationView` con un numero di serie, così che una risposta ripetuta venga rimandata, oppure un piccolo pacchetto di risposta dal server (che è un cambio al design §5.13). La schermata la disegna nel suo riquadro per circa 3 secondi, dove sceglie il proprietario. Non si usa `ClientSystemMessageEvent`. Il nuovo percorso ha la sua prova misurata nel client vero (un clic su uno slot occupato).
- **Piccole cose rimaste, che possono aspettare:**
  - `FrameFitting.java` (righe 25, 66, 134, 157): le guardie si fidano dell'istantanea `PlacedFrame` del chiamante. Oggi i due chiamanti leggono il record nella stessa chiamata; quando la 4b aggiunge altri scrittori, il Javadoc dice "`frame` letto dal registro nella stessa chiamata", prima che qualcuno tenga un `PlacedFrame` in memoria.
  - Aiuti di prova doppi: `StationActionGameTests.java:714` (`record`) fa quello che `StationMenuGameTests.java:1061` (`placedRecord`), e `withPieces` (:705) generalizza `helmetAndTorso` (:1068); da portare in `GameTestKit` se servono ancora.
  - Le note del compilatore sull'API deprecata nominano `StationBlock` e `ChargerBlock`, che questa parte non tocca: con una compilazione `-Xlint:deprecation` sulla base si chiude la domanda.
  - Due percorsi senza prova: il ramo `FAILED` del lucchetto (`StationActions.java:119`, che passa dallo stesso messaggio di :97 già provato per montare e smontare) e la risposta `debug.reinforced.done`; basta un'asserzione dentro i test che ci sono, senza cambiare il numero.
  - `StationScreen.java:304`: la regola del clic sul lucchetto sta in linea in `act`, diversamente da `placeButton` e `unmountButton`, che sono pure e provate con JUnit.
  - `StationActions.java:3` importa `command/ExoframeCommand` per le due costanti `*.done`: nessun ciclo, ma la direzione è strana; da rivedere se la 4b condivide altre risposte fra comando e stazione.
  - `ExoframeItem.useOn` senza giocatore (proprietario dai dati, o nessuno) non ha una prova; ci arriva solo l'automazione di un'altra mod.
  - `FrameItemGameTests.java:353`: `cleanUp` è un aiuto della sola classe; da portare in `GameTestKit` se altre classi ne hanno uno uguale.
  - `ExoframeItem.NO_ROOM` (riga 36) non è nel test dei file di lingua (la chiave c'è in tutti e due): una parola in `TEXT_KEYS` quando quel file si tocca.
- **Per i prossimi piani:** un controllo al momento di scrivere il piano, che per ogni passo della checklist e per ogni attesa di un test nomini la riga di codice che la rende vera, avrebbe preso la maggior parte delle correzioni di questa parte: quattro attese del piano erano sbagliate e la barra delle azioni coperta non era stata vista.

## 16. Lo strato luminoso: la prova nel client vero e le decisioni (parte 4d)

Prima del piano del resto della 4d, due prove usa-e-getta nel client vero del cloud (disegno software, Mesa llvmpipe), su 1.20.1-forge (GeckoLib 4.8.4) e 1.21.1-neoforge (4.9.3), tolte dal ramo dopo le misure. Si contano i pixel "rosso lampada" (r > 51, g e b sotto 0,45 r) sopra la barra degli oggetti, a 960×540 con la scala 2, di giorno e dentro una scatola di pietra chiusa (luce 0), con la tuta di `/exoframe debug wear`. L'anteprima della stazione passa da `m4a_shots.sh`, confrontata con gli scatti di riferimento di `m4a-screenshot/`.

**Il controllo, senza strato (`main`, su 1.21.1-neoforge).** Nella scatola ogni scatto della tuta in terza persona è nero: 0 pixel rossi, 0 chiari. Negli scatti in prima persona restano i 260 pixel chiari del mirino.

**Prima prova: `AutoGlowingGeoLayer` di GeckoLib, come diceva §6.**

- *La regola delle ossa regge anche nella passata delle luci.* Un pezzo non montato e gli stati nascosti non si accendono: il telaio nudo non ha la visiera né le feritoie dell'elmo, e la tuta rotta (stato 3) ha di fronte meno luci di quella integra (160 pixel contro 209), come vuole la maschera. Il motivo di rinvio a M5 previsto in §6 non c'è.
- *Nel buio le luci sono quelle di giorno* (su 1.20.1 solo con la correzione del difetto 1): di schiena 2771 pixel rossi, di fronte 209, di fronte con i pezzi rotti 160, uguali sulle due versioni. Il telaio piazzato, scattato dopo F3+T e mai di giorno, ne ha 72 solo con la correzione del difetto 2.
- *Tre difetti.*
  1. **Luci nere su 1.20.1.** Il tipo di disegno delle luci di GeckoLib 4.8.4 non ha lo stato `OVERLAY` (4.9.3 sì), ma lo shader del gioco base che usa (`rendertype_entity_translucent_emissive`) legge la texture del lampeggio rosso. Senza quello stato nessuno la lega, e lo shader legge la texture 0, vuota, che il disegno della tuta, subito prima, lascia nell'unità 1. Il risultato dipende dal driver: nel cloud (llvmpipe) le luci escono nere, 0, 0, 0 in tutti i 2771 pixel, anche di giorno; su una scheda vera non è provato. Correggibile con il tipo del gioco base `RenderType.entityTranslucentEmissive`.
  2. **Luci spente dopo una ricarica delle risorse** (F3+T, un pacchetto di risorse cambiato). GeckoLib accende le luci ritagliando i texel luminosi dalla texture della tuta, nella memoria della scheda. La ricarica rilegge le texture in un ordine che non è fisso: se rilegge quella della tuta dopo quella delle luci, il ritaglio sparisce, e la tuta, disegnata un poco verso la camera (`armorCutoutNoCull`), copre le luci. Correggibile rifacendo il ritaglio dopo ogni ricarica, con un ascoltatore della ricarica e un tick del client.
  3. **L'anteprima della stazione non è più identica agli scatti di riferimento.** Ci sono 246 pixel diversi in `stazione-aperta` e 7 negli altri tre, uguali sulle due versioni. Quasi tutti (222 e 6) sono luci più chiare di 1-3 livelli su 255: lo shader delle luci non passa dalla tabella delle luci, che a luce piena vale 252/255. Gli altri (24 e 1) sono bordi delle luci spostati di un pixel: nell'interfaccia la tuta riceve la scala di `armorCutoutNoCull` e le luci no, e quella scala stringe la tuta verso l'angolo in alto a sinistra dello schermo, di circa 0,2 pixel all'altezza della visiera. La tuta dell'inventario, non misurata, ha la stessa proiezione. `m4a_shots.sh` passa lo stesso, 8 su 8, sulle due versioni.
- *E un limite dello shader del gioco base:* con quel tipo di disegno le luci sfumano nella nebbia fino a sparire (acqua, cecità, oscurità, il bordo della distanza di disegno), e dove spariscono si vede attraverso la tuta, ritagliata lì.

**Seconda prova: uno strato della mod.** Lo strato ridisegna il modello della tuta una seconda volta, con la maschera così com'è e senza ritagliare nulla. Usa lo stesso tipo di disegno della tuta (`RenderType.armorCutoutNoCull`, quindi la stessa profondità e lo stesso spostamento verso la camera) e la luce piena (`LightTexture.FULL_BRIGHT`, blocchi e cielo a 15). Funziona perché i texel accesi della maschera hanno già i colori dell'atlante e una trasparenza solo 0 o 255 (848 texel, che `tools/art/paint.py` copia dall'atlante). Dove la maschera è accesa, la seconda passata ridisegna alla stessa profondità, quindi sopra, gli stessi colori a luce piena; altrove non disegna nulla. È il modo in cui il gioco base disegna le finiture delle armature: una seconda passata `armorCutoutNoCull` sullo stesso modello (`Sheets.armorTrimsSheet` [javap, 1.20.1 e 1.21.1]). Regge se la passata delle luci arriva alla scheda dopo quella della tuta e con lo stesso stato, perché a parità di profondità vince l'ultima. Nel gioco base è così: chiedere il buffer delle luci disegna subito il lotto della tuta (`BufferSource.getBuffer`, con lo stesso codice su Forge e NeoForge).

- Conti uguali alla prima prova, sulle due versioni: nel buio 2771, 209, 160, il telaio piazzato 72. Il telaio nudo ha 449 e 452 (nella prima prova 445-452): cambia di qualche pixel da una corsa all'altra, quindi in `m4d_shots.sh` la sua soglia ha margine.
- Dopo F3+T le luci restano accese senza nessuna correzione: non c'è un ritaglio da perdere.
- L'anteprima della stazione è identica, pixel per pixel, agli scatti di riferimento (0 pixel diversi nei quattro confronti, sulle due versioni) e `m4a_shots.sh` passa 8 su 8. Nell'interfaccia la tuta è già disegnata a luce piena, quindi la seconda passata ridisegna gli stessi colori.
- Log puliti.

**Decisioni** (del costruttore):

1. **Lo strato è quello della seconda prova**, sulle quattro varianti, in `SuitRendererImpl`: uno strato di GeckoLib (`GeoRenderLayer`) che chiama `reRender` con la maschera e `FULL_BRIGHT`.
   - Tipo di disegno e colore li chiede al renderer, come fa GeckoLib per la tuta: `getRenderType` con la maschera (oggi `armorCutoutNoCull`) e `getRenderColor` (oggi bianco). Se un giorno la passata della tuta cambia, quella delle luci la segue.
   - C'è una sola differenza di versione: gli argomenti del colore di `reRender` (quattro numeri in 4.8, un intero in 4.9).
   - Subito dopo `reRender` lo strato disegna il suo lotto (`endBatch`, quando il buffer è il `BufferSource` del gioco). Le due passate arrivano così alla scheda una dopo l'altra e con lo stesso stato, qualunque cosa si disegni dopo. Nel gioco base i disegni restano quelli di prima, perché la richiesta di buffer successiva lo disegnerebbe comunque.
   - Lo strato è l'ultimo del renderer: dopo la sua richiesta di buffer quello della tuta non si usa più (chiuso su 1.21.1, riusato per le luci su 1.20.1). Uno strato nuovo (moduli e decalcomanie, M5) va aggiunto prima.
   - Non si usano `AutoGlowingGeoLayer` né `AutoGlowingTexture`: i tre difetti e il limite della prima prova non ci sono, e non serve nessuna delle due correzioni. Su questo renderer non vanno usati nemmeno in futuro: la maschera ha il nome che `AutoGlowingTexture` cerca, e il suo ritaglio riporterebbe il difetto 2.
   - RP-14 si chiude nella 4d.
2. **La maschera resta com'è:** cella, spie e vetro della visiera, con alcuni texel di spie e vetro spenti negli stati 2 e 3 (`tools/art/README.md`). Un JUnit nuovo tiene ferme le due proprietà su cui lo strato conta: i colori dell'atlante e la trasparenza 0 o 255. Domanda 12 al proprietario.
3. **Le luci sono accese solo se il telaio ha una cella con almeno 1 RE**, anche sul telaio nudo; senza cella o a 0 RE la stessa passata le ridisegna scure, con la luce del posto invece di `FULL_BRIGHT` e un colore scuro invece di quello del renderer (`UNLIT_COLOR`, design exoframe pesante §12.8). Fino alla 4p-1 erano sempre accese; la risposta del proprietario alla domanda 13 (18 dicembre 2026) è entrata con la 4p-2.
4. **Le luci ci sono in ogni disegno della tuta**, perché lo strato sta nel renderer unico: la tuta indossata (terza persona e inventario), il telaio piazzato, il braccio in prima persona, l'anteprima della stazione. Nel braccio in prima persona la spia dell'avambraccio è disegnata, ma resta fuori dallo schermo, anche nelle pose che alzano l'avambraccio: guardata nel client vero con la 4p-2, a 960×540, accesa e spenta, non si vede mai, né con un colpo a mano vuota né, sul telaio nudo, con la mappa a due mani (`docs/compat.md`, "Limiti delle luci").
5. **Se la prova sul PC trova una variante con le luci sbagliate** o con la regola delle ossa rotta, lo strato si toglie da quella variante con una condizione di Stonecutter alla build, con il motivo scritto qui; nessuna voce di config.
   - Sono sbagliate le luci spente o nere su una tuta con la cella carica (senza cella o a 0 RE sono scure apposta, decisione 3), di un colore che non è il loro (la cella e le spie non rosse, il vetro non verde scuro), fuori posto rispetto alla tuta, o accese dove la tuta non c'è (un osso nascosto, una luce sospesa davanti alla camera). Non lo sono una luminosità o una sfumatura diverse dagli scatti del cloud (una scheda vera non disegna come llvmpipe), né i limiti della decisione 6.
   - Un guasto che dipende da un'altra mod e non dalla variante (decisione 6) non si toglie così: si rendono disgiunte le due passate (il generatore toglie dall'atlante i texel accesi, e l'ordine dei disegni non conta più), oppure si scrive in `docs/compat.md`.
   - Nel cloud questa decisione non si applica da sola: se `m4d_shots.sh` o una sequenza di prima fallisce su una variante, la parte si ferma e decide chi coordina.
6. **Limiti**, scritti in `docs/compat.md` e nella checklist:
   - le luci tengono l'ombreggiatura delle facce del gioco base (una faccia rivolta in basso è più scura), e il vetro della visiera, verde scuro, resta scuro anche acceso;
   - l'effetto Oscurità del gioco base le abbassa con il resto del mondo, perché la luce piena passa dalla tabella delle luci, che quell'effetto scurisce;
   - con un pacchetto di shader (Iris, Oculus) il risultato non si conosce: fuori da questa milestone;
   - una mod che riordina i disegni (Iris od Oculus anche con gli shader spenti, OptiFine, le mod che raggruppano i disegni) o che cambia lo stato fra due disegni può spegnere le luci: nel cloud non si prova, la checklist le prova con le mod di grafica del proprietario;
   - un pacchetto di risorse che ridipinge la tuta (`exoframe.png`) deve portare anche la sua maschera: stessa grandezza, texel accesi copiati dal suo atlante, trasparenza 0 o 255. Altrimenti le luci della mod restano sopra la tuta nuova. Una maschera illeggibile diventa la texture mancante, a scacchi, su tutta la tuta;
   - il costo di disegnare la tuta due volte si giudica sul PC: nel telaio di oggi la passata delle luci ridisegna 2672 facce, e solo 64 hanno texel accesi; nel pesante 2824, e 16. La checklist conta i fotogrammi al secondo di notte, con venti telai in vista, nello stesso mondo e dallo stesso punto, prima con i jar di una parte di prima (senza lo strato) e poi con quelli di questa. Se con lo strato calano di un quinto o più, il primo task della parte dopo (DEC-48) fa saltare alla passata delle luci i cubi senza texel accesi, mai con `setHidden`, che nasconde anche i figli e resterebbe al disegno dopo;
   - i supporti per armature e le icone degli oggetti non disegnano la tuta, quindi niente luci;
   - in prima persona la spia dell'avambraccio resta fuori dallo schermo (decisione 4).
7. **La prova nel client vero** è una sequenza nuova, `tools/client/m4d_shots.sh`, sulle quattro varianti, con i conti di queste prove come riferimento (le soglie le misura il costruttore sulla prima variante, §7). Le sequenze che disegnano la tuta (3a, 3b, 3c, 3d, 4a, 4c) si rifanno sulle quattro varianti. Gli scatti di riferimento delle luci vanno in `docs/test-in-gioco/m4d-screenshot/`; la checklist per il PC è `docs/test-in-gioco/m4d-grafica.md` (§5.19). La checklist prova anche le luci con venti telai in vista e con le mod di grafica che il proprietario usa.

## 17. Riporti della grafica della 4d

Le carte delle due unità della grafica (la stazione nel gioco e la grafica dell'interfaccia) sono nel ramo `archivio/m3c-fascicoli`; tre cose rimandate a "la prossima unità della 4d che tocca quel file" restano aperte, perché lo strato luminoso non tocca quei file. Decisione di chi coordina:

- **Le facce della giuntura della stazione senza `cullface`** (`tools/art/bench.py`, la regola `seam`, vicino alla riga 233). Le facce fra le due metà del blocco 2x1 si disegnano in ciascuna metà, così che una metà da sola (il mondo di debug) resti chiusa; con le due metà posate sono coperte e non si vedono, ma il gioco le disegna lo stesso. Passa a M5, o alla prima parte che cambia il generatore della stazione: prima un controllo con javap di `Block.shouldRenderFace` e della rotazione del `cullface` nei modelli ruotati, sulle due versioni; poi un `cullface` verso l'altra metà. Il costo di oggi sono facce in più per ogni stazione; la checklist della 4d conta i fotogrammi con venti stazioni in vista e guarda una stazione a cavallo del bordo di un chunk.
- **`tools/client/m4c_shots.sh` cita il piano** (righe 16, 63 e 160) invece del design: si corregge al prossimo cambio di quello script.
- **`findInRepository`** di `SuitScaleTest` (copiato da `GuiMapTest`): diventa un aiuto comune quando un terzo test cerca un file del repository.

## 18. Riporti delle luci della 4d

Le carte dell'esecuzione dello strato luminoso sono nel ramo `archivio/m3c-fascicoli`. La revisione finale ha trovato lo strato giusto e fedele al §16 in ogni disegno della tuta, sulle due versioni di GeckoLib; ciò che resta da fare dopo sta qui. Le tre cose di §17 restano aperte: questa parte non ha toccato quei file.

- **Per M5, quando aggiunge strati al renderer della tuta: gli strati GeckoLib di altre mod.** Un'altra mod può aggiungere uno strato con gli eventi di GeckoLib che compongono gli strati, e GeckoLib lo chiama dopo `GlowLayer`, che non è più l'ultimo. Su 1.21.1 uno strato che scrive nel buffer che riceve lo trova chiuso: è quello della tuta, che la richiesta del buffer delle luci ha già disegnato; l'eccezione ("Not building!") arriva al `catch` del disegno, che la scrive una volta nel log; in prima persona il gioco disegna allora il suo braccio sopra quello della tuta, a ogni fotogramma. Su 1.20.1 i suoi vertici finiscono nel lotto dopo, con la texture di quel lotto. In tutti e due i casi le ossa che quello strato nasconde restano accese nelle luci. M5 rivede la regola dell'ultimo strato (decisione 1 del §16) e scrive questo limite fra quelli delle luci in `docs/compat.md`.
- **Al prossimo cambio di `tools/client/m4d_shots.sh` o di `arm_measure.sh`:**
  - la prova di `arm_measure.sh` (`buio.png`) prova solo una delle condizioni di `luci` e solo il lato basso della soglia di `chiari`: tre colori in più (rgb 200,120,30; 45,5,5; 30,50,60) cambiano le uscite della prova;
  - l'intestazione di `m4d_shots.sh` non dice dove si misura l'aspetto di giorno fuori dalle luci (`dipinto` di `m3d_shots.sh`, `anteprima` di `m4a_shots.sh`) né che `ossa` sul telaio nudo vede "tutto acceso" attraverso le sbarre della gabbia, in `VISOR_RECT`; un controllo di giorno possibile è `chiari(luce-fronte, VISOR_RECT) >= 350` (misurati 719, con lo strato e senza);
  - `LUCI_RETRO_MIN` (1380) viene da 2771 ma controlla anche `notte` (misurati 2745 e 2756; con la regola sarebbe 1370): l'intestazione dica quale valore usa la soglia comune;
  - `m4d_shots.sh` lascia passare un `EXO_SHOT_MAIN_HAND` ereditato dalla shell: con la mano sinistra l'HUD sta nell'altro angolo e `prima` darebbe un KO senza un errore vero. Va tolto con `unset` accanto agli altri due, e la riga di `EXO_SHOT_MAIN_HAND` nel README dei client deve nominare lo script. `m4a_shots.sh` ha lo stesso buco;
  - con `M4D_SOLO_CONTROLLI=1` la riga `OK` sembra un passaggio vero, e né la variante né un `log-check.txt` non vuoto sono controllati; una variante sconosciuta senza quella variabile esce con 1, non con 2. `m4a_shots.sh` fa lo stesso: si sistemano insieme.
- **Alla prossima modifica delle checklist di prima** (per `m4a-stazione.md` la 4b): `m4a-stazione.md`, `m4a1-banco.md` e `m4c-hud.md` chiedono le righe `ERROR` e `WARN` "che nominano il mod (`redstone_exoframes`)". Sul PC il log di Fabric non ha il nome del logger (il launcher usa la configurazione `client-1.12.xml` del file della versione), e i messaggi della mod non hanno l'id. Si prende la regola di `m4d-grafica.md`: tutte le righe `ERROR` e `WARN` di ogni sessione, con la loro traccia, e quelle note e innocue nominate.
- **Al prossimo tocco di `tools/art/README.md`:** alle righe 47-48 "nei posti del suo atlante" si legge come l'atlante del pacchetto di risorse; va scritto "dell'atlante della mod".
- **Fatti misurati nel client vero, che servono alle checklist e alle misure dopo:**
  - in terza persona la tuta copre ciò che sta dietro di lei sull'asse della telecamera (un telaio piazzato 8 blocchi oltre non si vede); da spettatore si vede ciò che era dietro;
  - con la cecità la telecamera in terza persona sta dentro i 5 blocchi della nebbia: tuta e luci si scuriscono insieme ma restano visibili, la cella rosso scuro; in prima persona, da 6 blocchi in là, non si vede niente;
  - al bordo della distanza di disegno una spia può restare un attimo più del corpo del telaio, come un puntino rosso scuro;
  - il conto `luci` (il rosso sopra 0,2) non vede le spie velate dalla nebbia: per una luce velata si guardano i pixel;
  - nella prova della 3c lo scatto a 5000 RE fa 9,15-9,38 blocchi secondo la variante (già prima dello strato), e una corsa di prima a 999 RE ha fatto 7,30, fuori dall'intervallo del README; nessun controllo dipende da quell'intervallo.
- **Un filo rosso sotto la visiera, da guardare alla prossima parte che tocca il modello della tuta.** Al buio, di fronte e all'altezza degli occhi della tuta (inclinazione 0), sotto la metà sinistra della visiera si vede una riga di texel accesi: 30x1 pixel a 960x540, rgb 114,15,8, su 1.21.1-neoforge. Con l'inclinazione 15 degli scatti di riferimento non c'è, e nessun passo della checklist guarda da lì. Lo strato ridisegna la geometria della tuta con la maschera (decisione 1 del §16), quindi ogni texel acceso della maschera su una faccia che si vede si accende: qui una faccia orizzontale vista di taglio, o una spia interna vista da una fessura dell'elmo; quale delle due non è stato guardato, e nemmeno la stessa vista di giorno. Si decide allora se spegnere quei texel nella maschera (che oggi resta com'è, decisione 2) o nascondere l'osso sotto l'elmo.
- **Piccole cose nate dall'ultima revisione, al primo task che tocca quei file:**
  - `docs/test-in-gioco/m4d-grafica.md`, punto B: "ricomincia da questo punto" rifà anche "Le opzioni della misura", che a quel punto annoterebbe i valori già cambiati (quelli che il passo 17 rimette); e dice "Avvia il gioco" subito dopo "riavvia il gioco";
  - `m4d-grafica.md`, passo 15, "rifai le stesse prove con una mod alla volta": il `/fill … hollow` della stanza nuova si ripete su una stanza che c'è già, con un errore rosso innocuo (lo stesso caso è già sistemato al passo 3);
  - "Dettagliata" per l'opzione Fancy resta in `m3a-vedere-il-telaio.md` (righe 50 e 76), in `m3b-entrare-e-uscire.md` (riga 54) e in un commento di `tools/client/client_shot.sh` (riga 374): il gioco in italiano dice "Sofisticata";
  - `src/main/java/com/toxineren/exoframes/client/SuitDraw.java:49` ha 121 colonne (dal 14/11).
- **La CI non guarda le luci.** Le corse del client vero non sono nella CI: le luci le guarda solo `m4d_shots.sh`, lanciato a mano. È una scelta del progetto, più vecchia di questa parte.
- **Per i prossimi piani:**
  - una parte che aggiunge una sequenza o una checklist mette gli indici del progetto (`README.md`, `tools/README.md`) fra i file dell'ultimo task: qui nessun task li nominava e li ha aggiunti l'ondata della revisione finale;
  - una vista che una checklist promette da un punto (dopo un `/tp`, in terza persona, con un effetto, da spettatore) si guarda prima nel client vero: tre passi della checklist promettevano viste che il gioco non dà.

## 19. La 4b-1, Riparare: le decisioni del primo pezzo

Chi coordina divide la parte 4b (§6, riga 4b) in due pezzi, ognuno con piano, revisione e unione a `main` propri, come la 3c e la 4a: la **4b-1, "Riparare"**, adesso, e la **4b-2, "Verniciare"**, dopo. Questa sezione è il progetto della 4b-1, scritto il 4 dicembre 2026 sulla ricognizione del codice dello stesso giorno (`ricognizioni/2026-12-04-m4b1-codice.md`, qui "la ricognizione", citata per paragrafo: R§2.6 è il suo §2.6), che ha la mappa del codice con file e righe; qui stanno le decisioni, i valori e i nomi. Le voci segnate "scelta del costruttore" sono correggibili come le altre di questo progetto. Dove le sezioni di prima dicono altro sulla 4b-1 vale questa, e le frasi sbagliate o superate sono corrette al loro posto (§19.2). [javap] vuol dire riletto per questa sezione con `javap` sui jar mappati della cache di Gradle, 1.20.1 e 1.21.1; [stima] è una larghezza di testo calcolata con il metodo della ricognizione (R§5.6), non misurata nel gioco: la larghezza visibile, cioè la somma degli avanzamenti dei glifi meno l'ultimo pixel, come in §5.3.

### 19.1 Il pezzo

**Che cosa contiene**, in otto task nell'ordine della ricognizione (R§8.1); il primo è il cancello nel client vero (§19.6):

1. le risposte della stazione nella sua schermata (§19.3), con la loro prova in `m4a_shots.sh` (§19.5);
2. le chiavi `station.repairMaterialScrap` e `station.repairUnitFraction` (§5.15), il controllo del materiale all'avvio del server (§19.4, scelta 10), il caso JUnit del file della 4a e quello della 3c esteso;
3. `RepairRule`, `Piece.repair(int)` e la vista che cresce: per pezzo i punti di un'unità, poi l'id del materiale del Rottame e le unità che il giocatore ne ha, contate dall'aiuto nuovo che conta e prende (scelta 14): nasce qui, perché il conto della vista è il primo a usarlo;
4. riparare sul server, i pulsanti 24 e 25 (§5.8), pagando con lo stesso aiuto, che qui prende, con il suono `REPAIR` e le risposte `not_needed`, `none_needed` e `missing`;
5. nella schermata il riquadro del materiale, "Ripara" e "Tutto: N", con i suggerimenti, in una classe del pannello come `StationHeader`; i loro rettangoli in `StationLayout`, tolti da `RESERVED_4B` di `StationLayoutTest`, e le regole dei clic pure in `StationLayout`;
6. il kit da campo (§5.8 e §19.4): `RepairKitItem` sulla cucitura `CompatItem`, la scheda creativa, la voce in `FrameInteractions` con `clientResult` a `SUCCESS`, il suono `KIT`, la ricetta in `tools/gen_data.py` con il controllo (f3) di `tools/check_jars.sh` e `DataGameTests.RECIPES`, l'icona e il modello (§19.2, punto 7);
7. `m4b_shots.sh`, gli scatti di riferimento in `docs/test-in-gioco/m4b-screenshot/`, quelli di `m4a-screenshot/` rifatti (dal task 5 la schermata ha i widget della riparazione) e il server dedicato (§19.5);
8. i testi completi nei due file di lingua (le chiavi nuove nelle liste di `StationTexts.KEYS` e del kit, che il test in mondo dei testi raccoglie), `README.md`, `tools/README.md`, `tools/client/README.md`, `docs/compat.md` (il kit su `CompatItem`, il gancio d'avvio del server, la risposta nella vista), la checklist `m4b1-riparare.md` (§19.5), le note in testa a `m4a-stazione.md`, i riporti nel design.

Con questi task vanno i riporti di prima che toccano gli stessi file. Da §15: il Javadoc di `FrameFitting` ("`frame` letto dal registro nella stessa chiamata", ora che arrivano due scrittori nuovi), gli aiuti di prova doppi (scelta 15), la prova che manca del `failed` del lucchetto (§19.3), la regola del lucchetto in linea in `StationScreen.act` (va in `StationLayout` con quelle dei pulsanti nuovi) e l'import di `ExoframeCommand` in `StationActions` (§19.3). Da §18: le correzioni di `m4a_shots.sh` (§19.5), la regola delle righe `ERROR` e `WARN` in `m4a-stazione.md` e la frase "nei posti del suo atlante" di `tools/art/README.md`, che il task del kit tocca. Come ogni script, `m4b_shots.sh` cita il design e mai il piano: è la regola dei piani per i commenti, che §17 ricorda per `m4c_shots.sh`.

**Nessun disegno nuovo nella texture** (la regola del proprietario sulla grafica): la 4b-1 usa i disegni della texture approvata (`MATERIALE`, `MATERIALE_SPENTO`, `MATERIALE_VELO`, `RIPARA_*`, `RIPARA_TUTTO_*` e la vaschetta cotta della riga dei costi) e l'icona del kit che il proprietario ha visto fra le anteprime approvate il 27 novembre 2026 (`anteprime/2026-11-27-m4d-grafica/kit-di-riparazione.png`); il resto sono testi del codice.

**Resta alla 4b-2**: le chiavi `station.paintDyesPerRegion` e `station.presetDyesPerRegion` (con il caso del file della 4b-1); `DyePalette`, `PaintRegions`, i pulsanti 32-48 e 64-80, le regioni, la tavolozza, il predefinito e l'anteprima del colore; il conto delle tinte nella vista (§19.2, punto 2); i costi nella riga dei costi, con la regola di §19.3; `ColorPreset`, `PaintPlan`, `PresetAccess` con `PresetSavedData` e le tre righe dei preset; il magenta e il viola della tavolozza, che fanno cadere quattro controlli in due script (`m4a_shots.sh` e `m4p2_shots.sh`); la parte "verniciare" e "preset" di `m4b_shots.sh`; la checklist della 4b intera, `m4b-riparare-verniciare.md` (§5.19). Trovate dopo: l'etichetta di uno dei due "All" (§9 punto 16); la forma del numero davanti al nome di un oggetto (§20); la riga `.what` della stazione (§5.16); le regioni per corporatura e il colore in prova del pesante; i costi di "Repair" e "Max" nella riga dei costi; il testo "Free" fuori dalla creativa. Come si fa: §21.

| Pezzo | Contenuto | Fatta quando | Il proprietario può provare |
|---|---|---|---|
| **4b-1 — Riparare** | Le risposte della stazione nella sua schermata; `station.repairMaterialScrap` e `station.repairUnitFraction`, con il materiale controllato all'avvio del server; `RepairRule` e la vista che cresce; "Ripara" e "Tutto" pagando dall'inventario; i widget della riparazione; il kit da campo con ricetta, icona e modello; `m4b_shots.sh` e il server dedicato; testi, suoni, `README.md`, `docs/compat.md`, checklist `m4b1-riparare.md` | Sulle quattro varianti un pezzo Rottame rotto torna integro alla stazione con tre lingotti di ferro (quattro fino al massimo) e cresce di un quarto con il kit, dentro la tuta e su un telaio piazzato; le risposte della stazione si leggono nella sua schermata e spariscono dopo circa 3 secondi; un file di config della 3c e uno della 4a funzionano senza righe nel log; tutto verde (build, controlli, JUnit, test in mondo, `m4a_shots.sh` e `m4b_shots.sh`, server dedicato) | rompere i pezzi con `/exoframe debug wear rottame 3`, uscire con V e ripararli alla stazione con il ferro, con "Ripara" e con "Tutto"; fabbricare un kit e usarlo dentro la tuta e su un telaio piazzato; montare un pezzo su un posto occupato e leggere la risposta nella schermata |

La riga 4b di §6 resta il "fatta quando" della 4b intera, che si chiude con la 4b-2. Il pezzo segue i valori "intanto" delle domande 1 e 2 di §9 e, per il posto delle risposte, quello della domanda 14, nuova.

### 19.2 Ciò che era sbagliato o superato

1. **Un'unità arrotondata "come all'incudine"** (§5.8, "Alla stazione"). L'incudine tronca (`getMaxDamage() / 4`), `Piece.repairFraction` arrotonda: uguali a 180, 360, 520 e 800, a 650 danno 163 contro 162 (R§7.1). La 4b-1 tiene l'arrotondamento all'intero più vicino, con il minimo di 1 punto (scelta 7), in un conto solo di `RepairRule` per la stazione e per il kit. Corretta la riga di §5.8. La domanda 1 di §9 resta com'è: il suo paragone è la quota di un'unità, un quarto, che è quella dell'incudine, e a 180 i punti coincidono (45). Resta vero anche il "per eccesso ... come all'incudine" di "Tutto".
2. **La seconda mano nel conto del client** (§5.5, "Mentre la schermata è aperta"). Con la schermata aperta il server sincronizza i 36 slot del menu e non la seconda mano (dedotto da javap, non visto girare, R§2.6): un conto fatto dal client sbaglierebbe quando il server paga dalla seconda mano. Il conto lo fa il server, con la funzione con cui paga, e viaggia nella vista (scelta 9): il materiale dalla 4b-1, le sedici tinte dalla 4b-2. L'ordine del pagamento di §5.6 resta. Corretta la riga di §5.5.
3. **Il registro in sola lettura in §15.** Un registro in sola lettura non legge nessun telaio (`FrameRegistryFormat.java:105-109`) e non ne piazza di nuovi (`place` dà null), quindi la stazione non si apre: a schermata aperta "La stazione non è riuscita..." lo fa nascere solo l'aiuto dei test `refusePlacedUpdates` (dedotto dal codice, non visto girare, R§5.2). La 4b-1 tiene quella risposta come difesa, con un testo corto (§19.3), e la prova con quell'aiuto. Corrette la frase di §15 e le sue due gemelle: la parentesi "registro in sola lettura" dell'ordine dei controlli di §5.6 e la riga "registro in sola lettura" di §5.18.
4. **"Come la riga dell'energia di M3"** (§5.8, il kit). `client/EnergyLine` e il suo test se ne sono andati con la 4c (commit `c3b43aa`), e la sua regola guardava solo i pezzi critici o rotti (R§7.2). La regola del pezzo messo peggio si scrive da capo in `RepairRule`: la durata relativa più bassa fra i pezzi sotto il massimo, a prodotti incrociati in `long` (`a/A < b/B` se `a * B < b * A`), a parità nell'ordine di `PieceSlot`; un pezzo rotto vince su ogni pezzo che non lo è. Corretta la riga di §5.8.
5. **`FrameInteractions.refreshSummary`** (§5.6, "Ordine dei controlli"). Il riassunto dell'entità lo rifà già `FramePlacement.refreshView(livello, frameId)`, pubblico, che `FrameFitting` usa (R§2.3); la 4b-1 lo usa per la stazione e per il kit sul telaio piazzato. Corretta la riga di §5.6.
6. **"Oggi 208 per variante"** (§5.19, test in mondo). All'inizio della 4b sono 256 (R§6); i conti della 4b-1 sono in §19.5. Corretta la riga di §5.19.
7. **Il cancello dell'icona del kit.** Nessuna riga del design è sbagliata (§6, riga 4d: "l'icona del kit entra con il kit, nella 4b"). `tools/art/gui.py` disegna e controlla l'icona a ogni corsa (nessun magenta, 16x16), ma la scrive solo con `--kit`, e `tools/check_art.sh` non lo passa: oggi l'icona non è nel mod e non si confronta (R§4.5). La 4b-1 aggiunge `--kit` alla corsa di `check_art.sh` e al comando di rigenerazione che lo script stampa, committa `textures/item/repair_kit.png`, scrive a mano `models/item/repair_kit.json` (`item/generated` con `redstone_exoframes:item/repair_kit`: nessun controllo statico lo vede, lo vede il controllo `icona` di `m4b_shots.sh`) e aggiorna la riga della grafica di `README.md` e la sezione del kit di `tools/art/README.md`.
8. **Che cosa è cotto nello sfondo.** Nessuna riga del design è sbagliata. Della 4b lo sfondo cuoce solo `pannello.preset`, `tavolozza`, `predefinito`, `preset.0`, `preset.1` e `riga.costi` (`GuiMapTest.BACKGROUND_ONLY`); il riquadro del materiale, "Ripara", "Tutto" e le due regioni sono disegni che il codice mette sopra il pannello centrale liscio (R§1.5). La 4b-1 disegna i suoi tre widget con quei disegni e scrive le risposte nella vaschetta di `riga.costi`, che in `GuiMapTest` passa da `BACKGROUND_ONLY` a `matched()`.

E una frase della ricognizione che non regge: "le sequenze girano in creativa" (R§6, R§8.3). La regola degli scatti misurati vieta `gamemode` solo negli 11 s prima di uno scatto misurato (`tools/client/README.md`), e `m3c_shots.sh` gira in sopravvivenza: `m4b_shots.sh` prova il pagamento nel client vero (§19.5).

### 19.3 Le risposte della stazione

**La strada** (scelta del costruttore, come consiglia R§5.4): un campo della vista con un numero di serie, non un pacchetto. Tocca solo codice comune, non aggiunge un canale, non cambia §5.13, e nei test in mondo si legge allo stesso modo sulle quattro varianti, anche su NeoForge 1.21.1, dove il giocatore finto non riceve pacchetti.

- Il menu del server tiene l'ultima risposta e il suo numero: 0 all'apertura, quindi una riapertura non rimostra nulla; più uno a ogni risposta. `viewFor`, che è statico, la riceve dal menu e la mette nella vista; `withSelection` la copia, così la predizione della scelta non la perde né la rimostra.
- Una risposta è una chiave e al più due argomenti (tante ne hanno le risposte della 4b-1, e quella della 4b-2 sulle tinte), ciascuno un testo semplice (un numero) o una chiave che il client traduce (il nome di un oggetto, `Item.getDescriptionId()`, uguale sulle due versioni [javap]): il server conosce il codice della lingua del client ma non ne ha le traduzioni, e un `Component` non viaggia uguale sulle due versioni (R§5.2).
- Chiave e argomenti al più 100 caratteri ASCII, con lo stesso tetto in chi scrive e in chi legge il codec. L'id del materiale ne ha al più 94, e la convalida della config rifiuta un id più lungo: la chiave che `getDescriptionId()` fa da un id è l'id con `item.` o `block.` davanti e un punto al posto dei due punti, quindi da 94 caratteri ne vengono al più 100. Se la chiave del materiale passa comunque i 100 caratteri o non è ASCII (un'altra mod può ridefinirla), l'argomento è l'id del materiale, come testo semplice. La vista più grande della 4b-1 resta così sotto i 650 byte, e sotto il kilobyte (`StationViewCodecTest`) lascia alla 4b-2 il posto per tinte, costi e preset: con loro è di al più 866 byte (§21.7).
- Parte con la vista, entro un tick; il numero rende diversa la vista anche quando la risposta è uguale alla precedente, che quindi riparte.
- Nei test in mondo la risposta si legge nel menu subito dopo `StationActions.press` (la vista parte solo con `broadcastChanges`, che dopo un pulsante rifiutato arriva al tick dopo), e in `lastSentView()` un tick dopo dove si prova che parte.

**Quali.** Tutte e sole le risposte dei pulsanti della stazione, e solo nella schermata, non più sulla barra delle azioni (scelta del costruttore: con la schermata aperta la barra è coperta quasi a ogni grandezza dell'interfaccia, §15, e un posto solo non fa doppioni). I testi, tutti in due righe da 128 pixel e anche da 124 [stima], con la larghezza su una riga fra parentesi:

| Chiave | Quando | Italiano | Inglese |
|---|---|---|---|
| `message.redstone_exoframes.slot_taken` (di oggi, in comune con le mani) | montare su un posto occupato | Quello slot è già occupato (130) | That slot is already taken (130) |
| `message.redstone_exoframes.station.unlock.done` (nuova) | il lucchetto sblocca | Telaio sbloccato: chiunque può usarlo (190) | Exoframe unlocked: anyone can use it (190) |
| `message.redstone_exoframes.station.lock.done` (nuova) | il lucchetto blocca | Telaio bloccato: lo usa solo il proprietario (212) | Exoframe locked: only its owner can use it (213) |
| `message.redstone_exoframes.station.failed` (di oggi, testo nuovo) | il registro rifiuta la scrittura | Cambio non riuscito: vedi il log del server (208) | Change failed: see the server log (170) |
| `message.redstone_exoframes.station.not_needed` (§5.16) | "Ripara" o "Tutto" su un pezzo al massimo | Questo pezzo non ha bisogno di riparazioni (217) | This piece needs no repair (135) |
| `message.redstone_exoframes.station.none_needed` (nuova) | lo stesso con "Tutti" scelto e ogni pezzo al massimo | Nessun pezzo ha bisogno di riparazioni (197) | No piece needs repair (111, una riga) |
| `message.redstone_exoframes.station.missing` (§5.16, con il numero e il nome dell'oggetto) | "Ripara" o "Tutto" senza materiale | Ti manca: 1 Lingotto di ferro (142) | You need: 1 × Iron Ingot (123, una riga; il segno è della 4b-2, §21.8) |

Le ultime tre rispondono solo a un clic partito da una vista in ritardo di un tick, perché "Ripara" e "Tutto" spenti non mandano nulla (scelta 4): un giocatore non le vede quasi mai, e le provano i test in mondo.

- Il lucchetto ha chiavi sue perché il testo italiano del comando (`commands.redstone_exoframes.lock.done`, 236 pixel) va su tre righe: il comando tiene le sue chiavi e i suoi testi, e `StationActions` non importa più `ExoframeCommand` (§15, "Piccole cose").
- `failed` lo usa solo la stazione: il testo nuovo vale dovunque.
- `FrameFitting.mountPiece` non dice più da sé lo slot occupato: ne dà la ragione a chi chiama (un `Result` in più, `SLOT_TAKEN`); le mani lo dicono sulla barra delle azioni come oggi, la stazione lo mette nella risposta. `FrameInteractions.result` diventa uno `switch` su tutti i valori di `FrameFitting.Result`, così il compilatore obbliga le mani a trattare `SLOT_TAKEN` (oggi tutto ciò che non è `DONE` diventa `CONSUME`, in silenzio).
- Una risposta con un argomento dalla config (il nome dell'oggetto di un'altra mod) può passare le due righe: la schermata disegna le prime due e chiude la seconda con "..." (scelta del costruttore: meglio un testo tagliato che uno fuori dalla vaschetta).

**Dove e per quanto.** Il valore "intanto" della domanda 14 (§9): nella riga dei costi, `riga.costi` (177,205-307,224; a 960x540 `260x38+518+448`), dentro la sua vaschetta cotta (128x17, 178,206-306,223). Il testo va a capo per parola in 127 pixel dal pixel 179, due righe a y 206 e 215, una riga sola a y 210, nel colore `StationLayout.TEXT` e senza ombra, come le altre scritte della schermata. In italiano le lettere accentate vengono da `accented.png`, la cui cella nel font del gioco comincia tre righe più in alto di quella delle lettere ASCII (ascent 10 contro 7): l'accento di una minuscola cade una riga sopra il testo, quindi gli accenti della prima riga ("Quello slot è già") cadono sulla riga 205, l'orlo scuro della vaschetta, ancora dentro `riga.costi`, e quello di una maiuscola accentata (il nome di un oggetto di un'altra mod) arriva alla 203, fuori. Accettato: due righe da 9 pixel riempiono i 17 della vaschetta, il controllo `risposta` gira in inglese, e le risposte in italiano le guarda la checklist. Il rettangolo entra in `StationLayout`, in `table()` di `StationLayoutTest` e in `GuiMapTest.matched()`. Il controllo di `RESERVED_4B` cambia: oggi lascia sovrapporre ai riquadri riservati solo `PIECE_PANEL`, e la riga dei costi sta nel pannello dei preset, che è fra quei riquadri; in `RESERVED_4B` il pannello dei preset lascia il posto alle sue parti ancora da fare, l'etichetta e le tre righe (`etichetta.preset` e `preset.0`-`preset.2` di `tools/art/gui_layout.py`), e i tre widget della riparazione ne escono. La risposta resta 60 tick del client dall'arrivo di una vista con un numero nuovo, contati in `containerTick` (uguale sulle due versioni [javap]), quanto la barra delle azioni (R§5.2); un clic della schermata che manda un numero al server la toglie subito. Il numero dell'ultima risposta vista e i tick che restano li fissa la schermata quando nasce, dalla vista dell'apertura, e `init()` non li tocca: il gioco richiama `init()` a ogni cambio della finestra (grandezza, schermo intero, scala dell'interfaccia), e lì la schermata oggi azzera la vista mostrata (`StationScreen.java:111-118`): una risposta vecchia tornerebbe per 3 secondi.

**Sulla barra delle azioni restano** `frame_gone` (la schermata si chiude al tick dopo), `no_frame` e `locked` del blocco (nessuna schermata), lo slot occupato e `locked` delle mani, i messaggi del kit (la schermata è chiusa) e ogni altro messaggio della mod. Dove §5.7 e §5.11 mettono le risposte della stazione sulla barra delle azioni (lo slot occupato, il lucchetto), dalla 4b-1 vale questo paragrafo.

**Con i costi della 4b-2** nella riga dei costi vince la risposta, per i suoi 60 tick o fino al clic che la toglie; poi tornano i costi dell'azione sotto il mouse.

**I test di oggi che cambiano**, senza cambiare il conto: in `StationActionGameTests` quattro test, con cinque asserzioni sulla barra delle azioni (lo slot occupato, `failed`, lo sblocco e il blocco, nessun messaggio a chi non può), leggono la risposta nel menu e controllano che sulla barra non arrivi nulla; con loro entra l'asserzione che manca per il `failed` del lucchetto. E perché lo slot occupato delle mani non possa sparire con ogni prova verde, `secondArmGoesToTheFreeSide` di `ExoframeGameTests` controlla che il terzo braccio montato a mano su due braccia occupate dia un solo messaggio "slot occupato" sulla barra delle azioni. In `m4a_shots.sh` cambiano i passi 11 e 12 e arriva il controllo `risposta` (§19.5).

**Se il proprietario sceglie un altro posto**, la vista resta e cambia solo dove la schermata disegna (la riga del titolo vorrebbe testi da una riga di 130 pixel), oppure il server manda la risposta in chat e la schermata non la disegna.

### 19.4 Le scelte che il design lasciava a chi costruisce

Con i numeri della ricognizione (R§9); tutte "scelta del costruttore".

1. **Posto, e chi vince sui costi.** Le risposte nella riga dei costi, valore "intanto" della domanda 14; con i costi della 4b-2 vince la risposta per i suoi 60 tick (§19.3). Perché: la riga è cotta, libera, e sta nel pannello dei preset, sotto le sue righe; la riga del titolo ha una riga sola, già della riga dell'armatura, e lo spazio dei moduli è di M5 (D1).
2. **Strada, e la barra delle azioni.** Il campo della vista con il numero di serie; le risposte non vanno anche sulla barra delle azioni. Perché: meno superficie, nessun cambio a §5.13, la stessa prova sulle quattro varianti; la barra è coperta, e due posti farebbero doppioni.
3. **I testi troppo lunghi.** Quelli di §19.3: il lucchetto con chiavi sue, `failed` con un testo corto. Perché: §5.3 vuole accorciare il testo, non allargare il posto.
4. **Senza ferro, e "Tutto" con tutto al massimo.** Un "Ripara" o un "Tutto" spento non manda nulla, come gli altri widget spenti della schermata (la freccia su uno slot vuoto, il lucchetto di chi non può): sono spenti con il pezzo scelto al massimo (con "Tutti", ogni pezzo riparabile al massimo) e, fuori dalla creativa, con il conto a 0. Il suggerimento del pulsante spento dice perché: il testo di `not_needed` o di `none_needed`, oppure "Ti manca: 1 Lingotto di ferro" (`gui.redstone_exoframes.station.missing`, §5.16). Il server risponde lo stesso a un clic partito da una vista in ritardo di un tick (un altro giocatore, un kit o un comando ha appena cambiato il telaio o l'inventario): `not_needed` o `none_needed`, guardati per primi, poi `missing` con "1" e il nome del materiale; nulla cambia e nulla si paga. Perché: è la regola dei widget spenti (`ButtonState.OFF`, "il clic non fa nulla", `StationLayout.java:306`), e il controllo `ripara` di `m4b_shots.sh` prova il conto della vista solo se "Ripara" a 0 è spento; "non serve" dice più di "ti manca", e un'unità è ciò che farebbe fare qualcosa al clic. Fanno eccezione, dalla 4b-2, la tavolozza e il predefinito: non hanno suggerimento, e il perché sta nella riga dei costi (§21.4).
5. **La cella o uno slot vuoto scelti.** Il riquadro del materiale spento senza icona, "Ripara" e "Tutto: 0" spenti, nessun costo nel suggerimento; il server dà `REFUSED` senza risposta e senza pagare; lo stesso con "Tutti" senza pezzi riparabili. Perché: come la freccia che smonta su uno slot vuoto (§5.6, "La scelta").
6. **"Quanti pezzi raggiunge".** La chiave `gui.redstone_exoframes.station.repair_reach`, "Pezzi raggiunti: %s su %s" / "Pieces reached: %s of %s" (quelli che ricevono un'unità, su quelli riparabili sotto il massimo): con "Tutti" scelto è la prima riga del suggerimento di "Ripara", al posto dei punti di `repair_tip`. Perché: con "Tutti" ogni pezzo ha i suoi punti, e due numeri evitano il plurale.
7. **Un'unità da 0 punti, e il kit a 0.** Un'unità vale `max(1, round(massimo * frazione))`, e il kit lo stesso conto: `damage.repairKitFraction` a 0, che la convalida ammette e che resta com'è (§5.15), ripara 1 punto. I conti di `RepairRule` sono in `long`, e i punti dati non passano mai quelli che mancano al pezzo; `Piece.repair` somma in `long`, come `repairFraction`. Perché: nulla si paga per niente, e "Tutto" ha sempre un numero finito di unità; `tiers.maxDurability` non ha un massimo (`ConfigValidation.java:131-136`), e vicino a `Integer.MAX_VALUE` un `int` traboccherebbe dentro la scrittura del registro, dopo che "Tutti" ha già riparato i pezzi prima.
8. **Il materiale in creativa.** Il riquadro non è mai spento e non ha numero; il suggerimento dice "Gratis in creativa" (`gui.redstone_exoframes.station.free`, §5.16). Perché: come le tinte della tavolozza (§5.3).
9. **La seconda mano.** Il conto lo fa il server e lo porta la vista (§19.2, punto 2). Perché: il riquadro, "Tutto: N" e lo stato spento dicono così ciò che il server prenderà davvero, senza dipendere da una deduzione non provata.
10. **Il controllo dell'oggetto, il materiale risolto, il client.** Una funzione di una classe di `station/` risolve un id dato, con `ResourceLocation.tryParse` e `BuiltInRegistries.ITEM.containsKey`: un id che non c'è, o `minecraft:air` (passa la forma e `containsKey`, ma una pila vuota è aria, e non si pagherebbe mai), dà un WARN con la chiave e l'id, e vale `minecraft:iron_ingot`. La chiamano il gancio d'avvio del server, `LifecycleEvent.SERVER_STARTING` di Architectury (c'è in 9.2.14 e in 13.0.11, R§3.3), registrato dall'init comune; il primo uso, se l'evento non è arrivato; e il test dell'id sconosciuto. Il materiale risolto sta in un campo statico, come la config, e si legge da un accesso che vuole il `MinecraftServer`, così il codice del client non lo può leggere per sbaglio: su un server dedicato il campo del client non lo risolve nessun server, e il primo uso lo risolverebbe con la config del client; nel cloud client e server partono dalla stessa config predefinita, quindi nessuna prova se ne accorgerebbe. Il primo uso che risolve il materiale scrive anche un WARN che dice che l'evento non è arrivato: succede nei test in mondo delle due varianti Fabric, dove il `GameTestServer` non manda l'evento (su Fabric Architectury lo manda solo dai suoi mixin di `DedicatedServer.initServer` e `IntegratedServer.initServer` [javap]), e in nessun altro posto (i conti per loader di §19.5). Il client riceve nella vista l'id risolto, mai uno sconosciuto; se non conosce quell'oggetto (una mod solo sul server), il riquadro resta senza icona e il suggerimento scrive l'id. Perché: in `init()` gli oggetti delle altre mod su Forge e NeoForge non sono ancora registrati (su Fabric dipende dall'ordine degli entrypoint); l'evento arriva alla fine dell'avvio, dopo il caricamento dei mondi e dopo la riga `Done (`, su tutte e quattro le varianti, ma prima del primo tick e di ogni giocatore, quindi prima di ogni clic.
11. **"Riparabile", e il kit.** Lo dicono i punti di un'unità di ogni pezzo nella vista: 0 per un livello senza materiale in config, in M4 ogni livello salvo il Rottame; "Ripara" e "Tutto" lo saltano, e scelto da solo è spento come la cella. Il kit ripara ogni livello. Perché: un numero che la vista porta comunque; il kit non ha un materiale per livello (§5.8), e se cambiarlo lo decide M5.
12. **Il kit nella seconda mano, e la tuta addosso davanti a un telaio.** Dentro la tuta il kit funziona dalle due mani (l'`Item.use` del gioco base) e si consuma da quella mano. Sul telaio piazzato funziona dalla mano principale e, quando la mano principale non vi fa nulla (un'arma, un blocco: oggi `action()` dà `NONE`, `FrameInteractions.java:114-129`), anche dalla seconda: `action()` prende allora il kit della seconda mano, e `clientResult` fa lo stesso (il gioco base prova le due mani in ordine, R§2.4). Con la tuta addosso, il clic con il kit su un telaio piazzato ripara quello piazzato, da tutte e due le mani. Sul client l'`Item.use` del kit dà successo quando la copia dello stato del giocatore dice che indossa un telaio, come fa `clientResult` per il telaio piazzato, così lo stesso clic non usa anche l'oggetto dell'altra mano (uno scudo, un cibo); senza tuta passa, e il server dice "Usa il kit dentro la tuta o su un telaio piazzato". Perché: vince il bersaglio del clic, come per pezzi e cella, e un clic fa una cosa sola.
13. **Il messaggio, e l'attesa fra due usi.** Il messaggio dice i punti dati davvero, con il tetto ("Torso: +10" se ne mancavano 10), e così il suggerimento di "Ripara". Dopo un uso che ripara, 20 tick di attesa con `ItemCooldowns.addCooldown(kit, 20)`, uguale sulle due versioni [javap]. Il gioco base guarda l'attesa solo quando si usa un oggetto, mai nel clic su un'entità [javap: `isOnCooldown` lo chiamano `MultiPlayerGameMode` nell'uso in aria e su un blocco e `ServerPlayerGameMode.useItem` e `useItemOn`, mai `interact` né `interactAt`]: la voce del kit in `FrameInteractions` la controlla da sé e, in attesa, non fa nulla, mentre `clientResult` dà `SUCCESS` per il kit anche in attesa, perché il client non cada su `Item.use`. Perché: tenendo premuto il tasto il gioco ripete l'uso ogni 4 tick (R§7.2), cinque kit al secondo; con l'attesa uno, e ogni messaggio si legge.
14. **Il pagamento.** Un aiuto nuovo in `frame/`, accanto a `Handouts`, che conta e prende le pile che passano un filtro (per il materiale lo stesso oggetto, `stack.is(oggetto)`, con qualunque nome o dato) nell'ordine del cambio cella (`CellSwap.java:86-95`): barra 0-8, inventario 9-35, seconda mano; mai il cursore né gli slot dell'armatura, e senza `clearOrCountMatchingItems`, che prende anche dal cursore [javap, R§2.6]. Il conto della vista è lo stesso. Nasce nel task 3, dove il conto della vista lo usa per primo, e il task 4 ne usa la parte che prende. Perché: un conto solo per mostrare e per pagare; la 4b-2 lo riusa per le tinte.
15. **Dove vanno i test.** In due classi nuove, `RepairGameTests` (la stazione) e `RepairKitGameTests` (il kit), registrate in `RedstoneExoframes` come le altre; `Bench` passa in `GameTestKit`, e lì si fondono i doppioni di §15 (`record` e `placedRecord`, `withPieces` e `helmetAndTorso`). Perché: `StationActionGameTests` ha già 896 righe, e il banco serve a tre classi.

E un caso che la ricognizione non elenca: **il kit quando il registro rifiuta la scrittura** (`changeWorn` o `updatePlaced` danno falso). Il kit resta, nulla cambia e nulla si dice, come il cambio cella (`CellSwap.java:103-105`) e le mani (`FrameInteractions.java:234-237`); nel log c'è l'ERROR del registro. Scelta del costruttore: nel gioco vero accade solo con un registro in sola lettura, dove non c'è un telaio da riparare (§19.2, punto 3), e un messaggio nuovo non servirebbe a nessuno.

### 19.5 Le prove

**JUnit**: da 411 a circa 445 per variante; il numero esatto lo fissa il piano.

- `RepairRuleTest`, nuovo (circa 13): i punti di un'unità per 180, 360, 520, 650 e 800 di massimo (a 650 163: l'arrotondamento), il minimo di 1, il tetto; le unità fino al massimo; "Ripara" su un pezzo e con "Tutti" e poco materiale, nell'ordine di `PieceSlot`; "Tutto" per eccesso e con poco materiale; i pezzi raggiunti; il pezzo messo peggio del kit (pareggi, pezzo rotto, nessuno sotto il massimo, durate grandi senza traboccare); "Tutto" con "Tutti" su un massimo di `Integer.MAX_VALUE` e una frazione piccola, senza traboccare (scelta 7).
- `Piece.repair(int)` (3): il tetto, l'argomento negativo e la somma in `long` vicino a `Integer.MAX_VALUE`.
- `StationViewTest` (circa 4) e `StationViewCodecTest` (3): la risposta (assente all'apertura, il numero, gli argomenti dei due tipi, copiata da `withSelection`), i punti per pezzo, il materiale e il suo conto; l'andata e ritorno, e la vista più grande sotto il kilobyte; una risposta `missing` fatta da un oggetto blocco con un id di 94 caratteri, la cui chiave ne ha 100, letta e scritta con lo stesso tetto (§19.3).
- `ExoframesConfigTest` (circa 4): la forma del materiale giusta, sbagliata, oltre i 94 caratteri e `null`; la frazione a 0, sopra 1, NaN. `ConfigFileTest` (1): il file della 4a, con la sola `reachBlocks`, senza problemi; il caso della 3c esteso alle chiavi nuove.
- `StationLayoutTest` (circa 6): i rettangoli nuovi, con `RESERVED_4B` cambiato (§19.3), e i riquadri delle sequenze (la riga dei costi `260x38+518+448`, il materiale `36x36+326+142`, i centri di "Ripara" (412, 160) e di "Tutto" (519, 160), come li calcola il test); le regole pure dei clic e degli stati di "Ripara", "Tutto" e del materiale dalla vista, come `placeButton`, con "Ripara" e "Tutto" spenti a 0 fuori dalla creativa, che nessun'altra prova vedrebbe cambiare (scelta 4); quella del lucchetto, portata fuori da `StationScreen.act`; la risposta (60 tick, al più due righe chiuse da "...", con larghezze finte).
- `GuiMapTest`: `riga.costi` da `BACKGROUND_ONLY` a `matched()`, senza prove nuove.

**Test in mondo**: da 256 a circa 278 per variante; il numero esatto lo fissa il piano.

- Le risposte (task 1): le asserzioni riscritte e quella nuova delle mani, dentro test che ci sono (§19.3), e una prova nuova: una risposta uguale alla precedente riparte con un numero nuovo, e una riapertura non ne porta.
- `RepairGameTests` (circa 11): un'unità su un pezzo rotto (da 0 a 45, un lingotto preso, il suono `REPAIR`, il riassunto dell'entità rifatto); "Tutto" da rotto con cinque lingotti (180, quattro presi); "Tutto" con due (90, due presi); "Ripara" con "Tutti" e due lingotti su sei pezzi rotti (elmo e torso a 45); un pezzo al massimo e tutti al massimo (`not_needed`, `none_needed`, nulla preso); senza materiale (`missing`, nulla cambia); creativa (nulla preso); l'ordine del pagamento (barra, poi inventario, poi seconda mano; il cursore mai, e con il ferro solo sul cursore `missing`); il registro che rifiuta (`failed`, nulla preso); la cella o uno slot vuoto scelti (nessuna risposta); la vista (punti, `minecraft:iron_ingot`, il conto con la seconda mano) e un id sconosciuto e `minecraft:air` risolti al predefinito, ciascuno con il suo WARN.
- `RepairKitGameTests` (circa 10): nella tuta (il pezzo peggiore, `changeWorn`, il kit consumato, il messaggio, il suono `KIT`, il segnaposto del torso riscritto da `SlotGuard.tick` chiamato a mano, perché il giocatore finto non riceve `PLAYER_POST`, come in `DamageGameTests.java:240`); sul telaio piazzato (`updatePlaced`, il riassunto, il kit consumato); con la tuta addosso, un bastone nella mano principale e il kit nella seconda, sul telaio piazzato (ripara il piazzato, la tuta indossata non cambia; scelta 12); nulla da riparare (il kit resta); creativa (non si consuma); altrove (`where`, il kit resta); due giocatori nello stesso tick sullo stesso telaio (due riparazioni); il telaio bloccato di un altro (`locked`, il kit resta); l'attesa (un secondo uso entro 20 tick non fa nulla, sul telaio piazzato e nella tuta, qui passando da `gameMode.useItem`, dove il gioco base guarda l'attesa; poi venti `getCooldowns().tick()` a mano, perché il giocatore finto non fa scorrere l'attesa, e l'uso dopo ripara); il registro che rifiuta la scrittura sul telaio piazzato, con `refusePlacedUpdates` (il kit resta, il telaio non cambia). Un test che usa due kit con lo stesso giocatore fa girare a mano l'attesa, o usa un giocatore nuovo.
- In `tools/log_allowlist.txt`: il WARN di un id che non si può usare, `=2` nei test in mondo e al più una volta nell'ambito `client` (il server dedicato); il WARN del primo uso, `fabric=1,forge=0,neoforge=0` nei test in mondo e mai nell'ambito `client`. Così il controllo del log dei test in mondo prova il gancio d'avvio su Forge e NeoForge e il ripiego del primo uso su Fabric; e ogni sequenza del client vero, che avvia un server dedicato (`client_shot.sh`, `runServer`), prova il gancio sulle quattro varianti, perché il log del suo server, controllato nell'ambito `client`, non ammette il WARN del primo uso.
- `DataGameTests.RECIPES` con la ricetta del kit, nella prova che c'è.

**Le risposte nel client vero** (task 1, il cancello): in `m4a_shots.sh`, sulle quattro varianti.

- Passo 11, dopo il trascinamento che monta l'elmo (in creativa l'elmo resta sul cursore): il puntatore sul posto dell'elmo (244, 100), scatto `prima-della-risposta`; un clic lì manda 8 su un posto occupato, e 1 s dopo scatto `risposta`; 4 s dopo ancora scatto `risposta-finita`; poi, come oggi, l'elmo torna nello slot 1.
- Passo 12: 1 s dopo il clic sul lucchetto, con il puntatore nel punto neutro, scatto `risposta-lucchetto`; lo scatto `sbloccato` viene 4 s dopo, senza la risposta, così `lucchetto` e `vista` misurano come oggi.
- Controllo nuovo `risposta`: fra `risposta` e `prima-della-risposta`, e fra `risposta-lucchetto` e `sbloccato`, almeno `REPLY_MIN` pixel diversi nella schermata, tutti nella riga dei costi `260x38+518+448`; fra `risposta-finita` e `prima-della-risposta` nessuno. Prova una risposta di rifiuto e una di conferma, al loro posto, e che se ne vanno.
- Gli scatti passano da dodici a sedici, i controlli da otto a nove. Con loro le correzioni di §18: `EXO_SHOT_MAIN_HAND` tolto con `unset` accanto agli altri due, e la sua riga nel README dei client nomina lo script; con `M4A_SOLO_CONTROLLI=1` la riga `OK` dice che l'esecuzione è saltata, la variante si controlla e un `log-check.txt` non vuoto fa fallire; una variante sconosciuta esce con 2.

**`m4b_shots.sh`** (task 7): un'esecuzione di `client_shot.sh` per variante, con le regole degli scatti misurati del README dei client (11 s dopo `gamemode`, nessun avviso delle ricette), con i 4 s dopo un messaggio sulla barra delle azioni della sequenza della 4c, e con una regola nuova: 3 s dopo che cambia l'oggetto in mano, il cui nome resta sopra la barra degli oggetti. L'inizio viene dai passi 1-6 di `m4a_shots.sh` (R§6): un lingotto di rame e uno di ferro sbloccano le ricette (e `recipe take` del kit riesce solo se la sua ricetta è sbloccata), poi si tolgono; la stazione posata; la tuta con `exoframe debug wear rottame 3` (sei pezzi a 0, senza colori: il magenta di `m4a_shots.sh` farebbe fallire `icona`) lasciata sopra la stazione con V.

- *Riparare, in sopravvivenza*: un solo lingotto, nella seconda mano; aperta la stazione (l'elmo scelto, rotto), scatto `rotto`; clic su "Ripara" (412, 160), e `execute` vuole vuota la seconda mano, scatto `riparato`; tre lingotti nel primo posto della barra e clic su "Tutto: 3" (519, 160), e `execute` vuole vuoto quel posto, scatto `tutto`.
- *Il kit, in creativa* (non si consuma, quindi la barra degli oggetti è la stessa negli scatti; il consumo lo provano i test in mondo): il kit in mano e lo sguardo sul telaio, scatto `kit-prima`; clic destro (il pezzo peggiore è il torso, da 0 a 45), scatto `kit-telaio` 1,5 s dopo (finita l'attesa di 20 tick, che si vede sul posto della barra, e con il messaggio ancora pieno: sbiadisce solo nel suo ultimo secondo) e `kit-telaio-dopo` 4 s dopo ancora; poi `exoframe debug wear rottame 3` addosso (l'HUD con la sola barra, `BAR_ONLY`) e lo sguardo lontano dal telaio, scatto `tuta-prima`; clic destro (l'elmo da 0 a 45, l'HUD intero, `FULL`), scatto `tuta-kit` 4 s dopo.

I controlli, con i riquadri a 960x540 della formula di R§6; le soglie le misura il costruttore sulla prima variante e le scrive con il valore accanto (§7):

| Controllo | Dove misura | Che cosa prova |
|---|---|---|
| `ripara` | barra della durata `252x10+326+126`: in `rotto` nessun pixel `55FF55` né `FFFF55`; in `riparato` almeno una soglia di `FFFF55` e nessun `55FF55` | un'unità ripara l'elmo di un quarto (danneggiato, giallo); e "Ripara" era acceso con il ferro nella sola seconda mano, quindi il conto della vista la comprende |
| `materiale` | riquadro del materiale `36x36+326+142`: in `rotto` almeno una soglia di pixel chiari (l'icona del lingotto) e, nel posto del numero (`12x16+350+162`), almeno una soglia sua di pixel bianchi (il numero, "1"); fra `riparato` e `rotto` almeno una soglia di pixel diversi | il riquadro mostra il materiale, e si spegne quando il conto della vista torna a 0 |
| `tutto` | barra della durata di `tutto`: almeno una soglia di `55FF55` (la barra piena) e nessun `FFFF55` | "Tutto" paga le unità che servono e porta il pezzo al massimo |
| `icona` | tutto `kit-prima`: nessun pixel magenta | l'icona del kit nella barra e il kit in mano ci sono: una texture o un modello mancanti sono a scacchi magenta e neri |
| `kit-telaio` | fra `kit-telaio-dopo` e `kit-prima`: almeno una soglia di pixel diversi, tutti nel riquadro del telaio, che il costruttore misura | il telaio nel mondo cambia aspetto: il riassunto dell'entità è rifatto |
| `kit-messaggio` | fra `kit-telaio` e `kit-telaio-dopo`: almeno una soglia di pixel diversi, tutti in un riquadro al centro della barra delle azioni che contiene "Torso: +45" (53 pixel dell'interfaccia) e non "Use the kit inside the exoframe or on a placed one" (256) | un messaggio solo, quello del kit sul telaio: il client non è caduto su `Item.use` (R§2.4) |
| `kit-tuta` | fra `tuta-kit` e `tuta-prima`: almeno una soglia di pixel diversi nella sagoma `42x70+4+466`, e nessuno fuori dal gruppo dell'HUD `176x70+4+466` e dai quattro angoli della vignetta (144x80 ciascuno) | il kit nella tuta ripara l'elmo: l'HUD torna intero, con la sagoma e la vignetta (§5.12) |

Come l'esecuzione ha cambiato questa sequenza (il kit nella tuta in sopravvivenza, con la farina d'ossa nella seconda mano; `kit-tuta` sullo scatto intero; `materiale` anche con il numero del riquadro; `seconda-mano` e `chiusura` in più, nove controlli e non sette) sta in §20.

**I testi italiani**: il client del cloud gira in inglese, quindi le larghezze italiane di §19.3 restano [stima], e le guarda la checklist sul PC, con il gioco in italiano.

**Il server dedicato** (DEC-46), avviato e fermato sulle quattro varianti, una alla volta, con il file di config scritto prima dell'avvio, uguale al predefinito salvo `station.repairMaterialScrap` a `minecraft:no_such_item`: arriva a `Done (`, poi `stop`. Il WARN viene dopo la riga `Done (`, perché l'evento arriva alla fine dell'avvio, quindi il log si legge dopo `stop`: una volta il WARN del materiale, nessun WARN del primo uso e nessun altro WARN o ERROR della mod. Prova il gancio d'avvio su ogni loader con un id che non c'è; su Fabric il gancio lo provano solo i server dedicati, questo e quelli delle sequenze del client vero (i test in mondo vi provano il ripiego).

**La checklist per il PC** (scelta del costruttore: un file del pezzo, come `m4a1-banco.md` per la 4a-1): `docs/test-in-gioco/m4b1-riparare.md`, nella forma delle precedenti (§5.19), con i jar di produzione sulle quattro varianti. Copre ciò che il cloud non prova o prova in parte: la riparazione in sopravvivenza con "Ripara", "Tutto" e "Tutti", il conto nel riquadro e i pulsanti spenti (al massimo, senza ferro), il ferro preso nell'ordine (barra, inventario, seconda mano) e mai dal cursore; i suggerimenti, anche quelli dei pulsanti spenti; le risposte che un giocatore vede, lo slot occupato e il lucchetto, in italiano e in inglese, a più grandezze dell'interfaccia (due righe che si leggono, sparite dopo circa 3 s o al clic dopo, e che non tornano cambiando la grandezza della finestra), ma non `missing`, `not_needed` e `none_needed`, che rispondono solo a una vista in ritardo; il kit (la ricetta sbloccata dal rame, le pile da 16, dentro la tuta con l'HUD che torna, sul telaio piazzato, nulla da riparare, altrove, nella seconda mano dentro la tuta e, con un altro oggetto nella principale, su un telaio piazzato, il kit nella principale e uno scudo nella seconda dentro la tuta, dove agisce solo il kit, il tasto tenuto premuto, il telaio bloccato di un altro, puntato su un letto dentro la tuta); i suoni `REPAIR` e `KIT`; la config (i file della 3c e della 4a senza righe nel log, un materiale diverso come `minecraft:copper_ingot`, un id che non c'è con il suo WARN, `repairUnitFraction` a 0,5); un secondo giocatore con un kit sullo stesso telaio, se c'è; tutte le righe `ERROR` e `WARN` di ogni sessione, con la regola di `m4d-grafica.md` (§18); le domande 1, 2 e 14 del proprietario.

### 19.6 Rischi e cancelli

- **Il cancello, il primo task: le risposte nella schermata**, mai viste girare. Passa se su ognuna delle quattro varianti il controllo `risposta` di `m4a_shots.sh` è ok e il log è pulito; altrimenti il lavoro si ferma e decide chi coordina. Ripiego: su quella variante le risposte tornano anche sulla barra delle azioni, com'erano prima, mentre se ne cerca la causa; la strada del pacchetto (R§5.4, un cambio a §5.13) serve solo se a non arrivare è la vista, che il controllo `vista` di `m4a_shots.sh` prova già.
- **Il primo `Item.use` della mod e la voce del kit nelle mani**: solo il client vero vede la caduta su `Item.use` se `clientResult` non dà `SUCCESS` (R§2.4). Il task del kit si chiude con una corsa di `client_shot.sh` su una variante, il kit cliccato su un telaio piazzato e il messaggio guardato, prima di `m4b_shots.sh`.
- **Il primo gancio d'avvio del server**: i test in mondo lo provano solo su Forge e NeoForge; sulle due varianti Fabric il `GameTestServer` non manda l'evento, e lì provano il ripiego del primo uso (scelta 10). Il gancio su ogni loader lo provano i server dedicati, quello del passo con l'id sconosciuto e quelli delle sequenze del client vero, che su Fabric sono la sola prova; i conti per loader del WARN del primo uso lo tengono d'occhio (§19.5).
- **Il primo campo di testo della config**: Gson mette `null` per `"repairMaterialScrap": null`, e la convalida lo riporta al predefinito con una riga fra i problemi (R§3.3).
- **L'icona e il modello del kit**: `check_art.sh` confronta la PNG; il modello scritto a mano lo vede solo il gioco (il controllo `icona`).
- **Le larghezze dei testi** sono [stima]: il cloud vede solo i testi inglesi dello slot occupato e del lucchetto; gli italiani li guarda la checklist.
- **Il primo task cambia prove che oggi passano**: i passi 11 e 12 di `m4a_shots.sh`, con le correzioni di §18, e quattro test in mondo (cinque asserzioni).
- **Il kit puntato su un letto dentro la tuta** può non partire, perché `SuitRestrictions` rifiuta il clic sui letti a chi indossa la tuta (R§2.5): accettato; la checklist lo guarda.
- **Le domande 1, 2 e 14 del proprietario** restano aperte: si va con i valori "intanto" di §9.
- **Una differenza di versione**: dopo `Item.use`, in creativa, `ServerPlayerGameMode.useItem` di 1.20.1 rimette alla pila il conteggio e il danno di prima, quello di 1.21.1 no [javap]. L'`use` del kit guarda quindi da sé `instabuild` prima di consumare, come `FrameFitting` montando (`FrameFitting.java:86`): altrimenti in creativa i kit sparirebbero solo su 1.21.1. Il resto è uguale: `addCooldown`, `isOnCooldown`, `getDescriptionId` e `containerTick` [javap]; `getUseDuration`, che cambia firma, non serve (l'uso è istantaneo), e niente va in `compat/impl/` né in `platform/`.

### 19.7 Solo inglese (decisione del proprietario, 4 dicembre 2026)

Il proprietario: "la mod deve essere in inglese non in italiano, le diciture tutte in inglese devono essere"; alla domanda a scelte, "Solo inglese per tutti" per le scritte del gioco e "Restano in italiano" per i documenti.

- **La mod non ha più la traduzione italiana**: si toglie `lang/it_it.json`. Ogni giocatore, anche con Minecraft in italiano, legge le scritte della mod in inglese (nomi degli oggetti, schermata della stazione, HUD, messaggi, comandi); le scritte del gioco base restano nella lingua del giocatore.
- **Le chiavi non cambiano**: i testi inglesi di §5.16, §19.3 e degli altri paragrafi restano quelli di `en_us.json`; dove questo design dà un testo italiano e uno inglese, vale solo l'inglese. Le misure in pixel che contano sono quelle dei testi inglesi (§19.3).
- **Le prove**: i controlli fra le due lingue di `LangFilesTest` (stesse chiavi, stessi segnaposto) non hanno più l'altra lingua e si tolgono; restano quelli sul file inglese (nessuna chiave ripetuta, nessun valore vuoto). Le prove in mondo che leggono i file di lingua leggono solo `en_us.json`.
- **I documenti restano in italiano**: design, piani, checklist per il PC e README. Una checklist cita le scritte della mod in inglese, come le vede il giocatore; le checklist già scritte ricevono una nota in testa (regola delle checklist: i passi non si rinumerano).
- **Dove entra**: nella 4b-1, come Task 9, eseguito subito dopo il Task 1; dal Task 2 in poi i task aggiungono le loro chiavi solo a `en_us.json`.

## 20. Riporti della parte 4b-1

Le carte dell'esecuzione della 4b-1 sono nel `.superpowers/` locale, che non è nel repository: ciò che serve alle parti dopo, e ciò che l'esecuzione ha cambiato di §19, sta qui.

- **Ciò che l'esecuzione ha cambiato di `m4b_shots.sh` (§19.5).** La sequenza fa ciò che §19.5 dice, con quattro differenze, nello script e in `tools/client/README.md`:
  - *Il kit nella tuta gira in sopravvivenza*, con quattro farine d'ossa nella seconda mano e il mirino su un blocco d'erba con l'aria sopra, dove la farina d'ossa farebbe crescere erba e fiori: dopo il clic il kit è consumato e la farina d'ossa resta quattro (lo conta il server, con `clear` a 0, prima e dopo il clic). È la prova che sul client l'uso del kit dentro la tuta riesce, e che lo stesso clic non usa l'oggetto dell'altra mano (§19.4, scelta 12): in creativa e con la seconda mano vuota, come §19.5 lo scriveva, i controlli passavano anche con il ramo del client che rispondeva sempre "passa", mentre con la farina d'ossa l'esecuzione si ferma (provato su 1.21.1-neoforge).
  - *`kit-tuta` conta lo scatto intero.* In sopravvivenza il clic cambia anche la fila dell'armatura (l'elmo riparato dà 2 punti), il primo posto della barra (il kit consumato) e la mano destra (il braccio della tuta al posto del kit): la differenza di tutto lo scatto deve essere la somma di quelle del gruppo dell'HUD, dei tre angoli della vignetta in alto e in basso a sinistra, della fila dell'armatura, del primo posto e della mano destra, meno il pezzo che il gruppo e l'angolo in basso a sinistra hanno in comune. Nient'altro cambia: né la seconda mano con la farina d'ossa e il suo "4", né l'erba.
  - *`materiale` misura anche il numero del riquadro*: almeno una soglia di pixel bianchi nel posto del numero, perché i pixel chiari da soli non distinguono il riquadro acceso con il "1" (864) da quello acceso senza numero della creativa (812) né da quello spento (620). La riga `materiale` della tabella di §19.5 si legge con questo.
  - *Due controlli in più*, quindi nove e non sette. `seconda-mano`: fra `riparato` e `rotto` cambia il posto della seconda mano sotto la schermata (927 pixel; 0 senza l'invio qui sotto). `chiusura`: un lingotto rimesso nella seconda mano a schermata aperta si vede nel suo posto dopo la chiusura (52 pixel bianchi; 0 senza il segno qui sotto). Provano due correzioni del pagamento, entrambe in `Payment.take`:
    - **il posto della seconda mano pagato arriva subito al client** (§19.4, scelta 9). A schermata aperta il server manda al client solo il menu aperto, e quello della stazione non ha la seconda mano: il lingotto pagato da lì restava sul client finché la schermata era aperta. Quando prende dalla seconda mano, `take` manda al client quel posto con il pacchetto di un posto dell'inventario (il menu −2, il posto 40, come fa il gioco base quando rimette un oggetto nell'inventario), che il client applica con qualunque menu aperto, sulle due versioni [javap]. Non si manda il menu dell'inventario intero: con un altro menu aperto il client ne scarta i posti, armatura compresa, che il server segnerebbe comunque come mandati, e un pezzo d'armatura cambiato durante la stessa schermata resterebbe vecchio sul client anche dopo la chiusura;
    - **il segno di ciò che il client ha.** Dopo l'invio `take` segna quel posto come mandato nel menu dell'inventario (`setRemoteSlot` del posto 45), così alla chiusura della schermata il menu dell'inventario lo rimanda esattamente quando la seconda mano del server è diversa da ciò che il client ha ricevuto, anche se nel frattempo è tornata com'era all'apertura.
- **Fatti misurati nel client vero** (`m4b_shots.sh` e `m4a_shots.sh` sulle quattro varianti, finestra 960x540, scala 2; le soglie sono la metà del valore misurato su 1.21.1-neoforge, arrotondata per difetto alla decina, e lo script le tiene in testa con il valore accanto):
  - le soglie di `m4b_shots.sh`, con il valore misurato fra parentesi: `RIPARA_MIN` 240 (496), `BRIGHT_MIN` 430 (864; mai sotto 280, i chiari del solo disegno del riquadro acceso), `NUMBER_MIN` 20 (48), `MATERIAL_MIN` 630 (1276), `OFFHAND_MIN` 460 (927), `CLOSE_MIN` 20 (52), `TUTTO_MIN` 1000 (2016), `KIT_FRAME_MIN` 62600 (125208), `KIT_MESSAGE_MIN` 360 (732), `KIT_SUIT_MIN` 1470 (2940). Le misure sono uguali al pixel sulle quattro varianti, salvo il telaio di `kit-telaio` (da 125208 a 125266, nello stesso riquadro) e alcune parti di `kit-tuta` (la mano, il primo posto e gli angoli a sinistra, che cambiano di qualche pixel o di qualche decina);
  - `MESSAGE_RECT` è `128x24+416+392`: "Torso: +45" occupa `108x16+426+396` sulle quattro varianti, e il riquadro non contiene il messaggio che dice dove si usa il kit, largo 512 pixel;
  - `FRAME_RECT` è `960x406+0+0`. Alla camera della sequenza (in 0,5 −60 0,5, un blocco sotto il telaio, con l'inclinazione −40) il telaio riempie la vista sopra la barra delle azioni, e il cambio del torso arriva ai bordi dello scatto: il riquadro misurato è `960x398+0+0` sulle quattro varianti, allargato di 8 pixel per lato dentro lo scatto. `kit-telaio` lascia quindi fuori solo le righe di sotto, con la barra degli oggetti e la parte bassa del messaggio e del kit in mano, e fallisce lo stesso con una barra cambiata o con un messaggio rimasto. Una camera qualche blocco più indietro darebbe un riquadro più stretto: da guardare al prossimo cambio dello script;
  - anche `OFFHAND_RECT` (`44x38+240+502`) e `HAND_RECT` (`294x281+666+259`, il riquadro della mano allargato di 8 pixel per lato) vengono dalle differenze della prima variante; `NUMBER_RECT` è `12x16+350+162`, `ARMOR_RECT` `162x18+298+442`, `SLOT0_RECT` `32x32+304+502`;
  - `risposta` di `m4a_shots.sh`: 1040 pixel diversi per lo slot occupato (nel riquadro `198x32+522+450`) e 1484 per lo sblocco (`192x34+522+450`), tutti nella riga dei costi `260x38+518+448`, contro `REPLY_MIN` 520; e ogni risposta deve occupare almeno 30 pixel in altezza (`REPLY_HEIGHT_MIN`), perché una prima riga da sola ne occupa 14-16 e passerebbe il conto dei pixel;
  - le durate: `m4b_shots.sh` 196 s su 1.21.1-neoforge, 208 su 1.20.1-forge, 193 su 1.20.1-fabric e 197 su 1.21.1-fabric, di cui 174, 187, 171 e 175 l'esecuzione di `client_shot.sh`; `m4a_shots.sh` da 150 a 170 s; il server dedicato con l'id sconosciuto arriva a `Done (` in 0,8-3,4 s, e ogni corsa, fino a `stop`, dura 17-23 s di Gradle; `run_gametests.sh` sulle quattro varianti da 141 a 171 s;
  - i conti alla fine: 443 JUnit e 281 test in mondo per variante. §19.5 diceva circa 445 JUnit: i due controlli fra le due lingue di `LangFilesTest` se ne sono andati con il file italiano (§19.7).
- **Scelte del costruttore precisate durante il lavoro:**
  - *Il riquadro del materiale in creativa con nulla da riparare.* Con la cella, uno slot vuoto o un pezzo che la stazione non ripara scelti, il riquadro è spento e senza icona anche in creativa: la scelta 5 di §19.4, che parla della scelta, vince sulla lettera della scelta 8 ("in creativa il riquadro non è mai spento"), che parla del pagamento. Così il riquadro dice la stessa cosa dei due pulsanti spenti, in ogni modalità. Vale anche per regioni, tavolozza e predefinito (§21.4).
  - *"Max: 999+" in creativa.* Fuori dalla creativa il numero esatto delle unità sta nel suggerimento di "Max: N"; in creativa il suggerimento dice "Free in creative" al posto del costo, quindi con una config che chiede più di 999 unità il numero esatto non compare da nessuna parte. Vince "gratis": in creativa non si paga nulla.
  - *Il kit e l'altra mano, sul PC* (scelte 12 e 13). Il client del gioco base salta l'uso del kit mentre aspetta e prova l'altra mano [javap, le due versioni]: dentro la tuta, con uno scudo nella seconda mano, un secondo clic entro un secondo, o il tasto tenuto, alza lo scudo; sul telaio piazzato uno scudo nella mano principale prende il clic prima del kit della seconda. È un limite dichiarato in `docs/compat.md` ("Limiti noti e rinvii"). La checklist della 4b-1 lo tiene fuori dalle attese: il passo dello scudo usa clic ad almeno due secondi l'uno dall'altro, quello del tasto tenuto la seconda mano vuota, quello del kit nella seconda mano sul telaio piazzato una spada nella principale; e chiede di annotare che cosa fanno due clic ravvicinati.
- **Per la prima parte che tocca `RepairMaterial`: il gancio d'avvio.** `LifecycleEvent.SERVER_STARTING` (scelta 10) non arriva al server dei test in mondo di Fabric, che usa il ripiego del primo uso, e lì il gancio lo provano solo i server dedicati. `LifecycleEvent.SERVER_STARTED` di Architectury arriva invece ai server dei test in mondo delle quattro varianti, subito dopo l'avvio e prima del primo tick (dai sorgenti di Fabric API e di Architectury e da javap, non provato): con quello i test in mondo proverebbero il gancio su ogni loader, e il primo uso, con il suo WARN e i conti per loader, resterebbe solo una difesa. È un cambio del design (§19.4, scelta 10), da decidere.
- **Per la 4b-2: il numero davanti al nome dell'oggetto.** "Cost: 2 Iron Ingot" e "+90 points, 2 Iron Ingot" non hanno il plurale: i nomi degli oggetti del gioco non ne hanno. Nella 4b-1 i testi restano come §5.16 e §19.4 li scrivono. Nessuno scatto di riferimento mostra un suggerimento della riparazione: questi testi li guarda solo la checklist della 4b-1, ai passi 7-9. La forma di un numero davanti al nome di un oggetto (per esempio "2 × Iron Ingot") la decide la 4b-2, che rifà la riga dei costi e i suoi scatti, per i costi e per i suggerimenti di "Repair" e "All: N". **Decisa con la 4b-2: "2 × Iron Ingot"**, con il segno nel file di lingua (§21.8).
- **Le voci di §17 e §18 legate al prossimo cambio di un file.** La 4b-1 ha tolto le citazioni del piano da `tools/client/m4c_shots.sh` (§17) e ha portato la regola delle righe `ERROR` e `WARN` nelle checklist di prima (§18: una nota in testa a `m4a-stazione.md`, `m4a1-banco.md` e `m4c-hud.md`). Restavano aperte le voci qui sotto, anche dove la 4b-1 aveva cambiato il loro file senza farle (solo le parole del comando di debug e le note in testa alle checklist). Ora sono chiuse tutte: quelle di `m4d_shots.sh`, di `arm_measure.sh`, di `m4d-grafica.md` e di "Dettagliata" con la 4p-2 (design exoframe pesante §12.12), la riga lunga di `SuitDraw.java` già con la 4p-1.
  - `tools/client/m4d_shots.sh` e `tools/client/arm_measure.sh`, tutte le voci di §18: `EXO_SHOT_MAIN_HAND` tolto con `unset`, e lo script nominato nella riga di quella variabile del README dei client; con `M4D_SOLO_CONTROLLI=1` e con una variante sconosciuta, le correzioni che `m4a_shots.sh` ha avuto nella 4b-1 (§19.5); i tre colori in più nella prova di `arm_measure.sh`; nell'intestazione di `m4d_shots.sh`, dove si misura l'aspetto di giorno, che cosa vede `ossa` sul telaio nudo e quale valore usa `LUCI_RETRO_MIN`.
  - `docs/test-in-gioco/m4d-grafica.md`: il punto B, che con "ricomincia da questo punto" rifà anche "Le opzioni della misura" e dice "Avvia il gioco" subito dopo "riavvia il gioco"; il passo 15, la cui prova "con una mod alla volta" rifà il `/fill … hollow` su una stanza che c'è già.
  - "Dettagliata" per l'opzione Fancy, che il gioco in italiano chiama "Sofisticata": in `m3a-vedere-il-telaio.md` (righe 63 e 89), in `m3b-entrare-e-uscire.md` (riga 91) e in un commento di `tools/client/client_shot.sh` (riga 374).
  - `src/main/java/com/toxineren/exoframes/client/SuitDraw.java:49` ha 121 colonne.

## 21. La 4b-2, Verniciare: le decisioni del secondo pezzo

Questa sezione è il progetto della **4b-2, "Verniciare"** (§19), scritto il 25 dicembre 2026 sulla ricognizione del codice dello stesso giorno, fatta sul commit `a8d3322`: sei rapporti in `ricognizioni/2026-12-25-m4b2/`. `design.md` ha le 48 decisioni (V1-V48) con il loro perché e che cosa costano se sono sbagliate; `server.md`, `schermata.md`, `dati.md`, `colori.md` e `prove.md` hanno la mappa del codice, le misure e le strade scartate. Qui sta ciò che si costruisce, con i valori e i nomi. Dove una sezione di prima o un rapporto dice altro sulla 4b-2 vale questa; le frasi sbagliate o superate delle sezioni di prima sono corrette al loro posto (§21.2). Le scelte sono di chi coordina, salvo quelle di §21.11. I numeri di riga del codice sono quelli di quel commit.

### 21.1 Il pezzo

| Pezzo | Contenuto | Fatta quando | Il proprietario può provare |
|---|---|---|---|
| **4b-2 — Verniciare** | Le due chiavi dei costi; le sedici tinte, le due regioni per corporatura e un piano solo per vernice e preset; dipingere, tornare al colore del livello, salvare e applicare tre preset per giocatore, con il loro file; nella schermata le regioni, la tavolozza, il predefinito, le righe dei preset, il colore in prova e la riga dei costi completa; "Max: N", "2 × Iron Ingot" e gli altri testi; `m4b_shots.sh` allungato, lo script del server dedicato in `tools/server/`; `README.md`, `docs/compat.md`, checklist `m4b-riparare-verniciare.md` | Sulle quattro varianti, sul telaio di oggi e sul pesante: una tinta cambia il colore della regione scelta, di un pezzo o di tutti, e si paga una tinta per ogni regione che cambia; prima di pagare l'anteprima mostra quel colore e la riga dei costi dice quanto costa; il telaio nel mondo cambia per tutti nello stesso tick; tre preset per giocatore si salvano gratis, si applicano pagando e ci sono ancora dopo un riavvio; un file di config della 4b-1 e uno della parte del pesante funzionano senza righe nel log; tutto verde (build, controlli, JUnit, test in mondo, `m4a_shots.sh`, `m4b_shots.sh`, `m4p2_shots.sh`, server dedicato) | provare i colori senza pagare, dipingere un pezzo e la tuta intera, tornare al colore del livello, salvare, cambiare e riapplicare un preset, riavviare il mondo, fare lo stesso con il pesante |

Con questo pezzo si chiude la riga 4b di §6.

**Nessun disegno nuovo nella texture**: tutti i disegni sono nella texture che il proprietario ha approvato il 27 novembre 2026. Due vanno in un posto nuovo, e per quei due serve il suo sì (§21.11).

**L'ordine dei task** (il piano lo fissa):

1. gli strumenti, senza codice del gioco: lo script del server dedicato in `tools/server/`; in un commit suo la soglia del magenta a 0,30 (§21.9); un file dei preset preparato, messo nel mondo prima dell'avvio, che il gioco non deve toccare. È il cancello: senza la soglia nuova, dal primo commit con la tavolozza cadono quattro controlli;
2. le due chiavi di config e tutto il core: `DyePalette`, `PaintRegion`, `PaintRegions`, `Colors`, `ColorPreset`, `PaintPlan`;
3. il conto delle tinte (`Payment.countBy`, `DyeStacks`) e `PaintInfo` nella vista e nel codec, con i tre preset ancora vuoti;
4. dipingere sul server (i numeri 32-48 e 64-80), il suono, i testi, `PaintGameTests`;
5. le regole pure della schermata (`StationTarget`, `StationPaintRules`);
6. nella schermata le regioni, la tavolozza, il predefinito, il colore in prova e la riga dei costi; si chiude con `m4a_shots.sh` e con una corsa breve nel client vero che fa vedere il colore in prova, con i passi che poi la sequenza riprende;
7. il file dei preset con la sua cucitura, e i tre test in mondo sul file con le loro righe in `tools/log_allowlist.txt`: ogni riga vuole un numero esatto, quindi nasce con il test che la provoca;
8. salvare e applicare sul server (i numeri 96-98 e 100-102), i preset nella vista, gli altri test di `PresetGameTests`;
9. le tre righe dei preset nella schermata, con la stessa corsa breve allungata;
10. le sequenze (§21.9);
11. le corse sulle quattro varianti, i server dedicati, gli scatti di riferimento;
12. checklist, `README.md`, `docs/compat.md`, `docs/arte/README.md`, `tools/client/README.md`, i riporti nel design.

### 21.2 Che cosa non tornava

1. **Il secondario delle gambe** (§5.3, §5.9, §5.10, §5.16, §8 scelta 28, §9 domanda 6). La regola scritta, "vero se almeno un osso `_p2` di quel pezzo ha un cubo", dà due risposte diverse sui due telai: le gambe di oggi non hanno cubi secondari, quelle del pesante ne hanno 20 per gamba e per stato. "Restano il solo primario e il secondario spento" era una scelta di chi coordina, del 18 dicembre, prima che la grafica del pesante entrasse nel gioco. La regola prende la corporatura (§21.3); lo stesso nel design del pesante, §7.
2. **Una tinta accesa il cui clic non fa nulla** (§5.3). "Spento se il giocatore non ha quella tinta" lascerebbe acceso il riquadro di chi ha una tinta e ha scelto "All", mentre la vernice è tutto o niente (§5.9). Il velo segue il costo del clic.
3. **"In creativa mai" spento** (§5.3, §19.4 scelta 8). Con la cella, uno slot vuoto o "All" senza pezzi il clic non può fare nulla, che si paghi o no: vince la scelta, come §20 ha fissato per il riquadro del materiale.
4. **"Il primo intero del costruttore di ogni `DyeColor`"** (§5.9) è l'indice: il colore è il secondo, e su 1.20.1 il gioco tiene solo i tre `float` [bytecode, quattro jar]. La tabella di §5.9 era giusta. Il nome di una tinta non si prende da `DyeItem.byColor`, che dà l'ultima tinta creata con quel colore.
5. **Salvare da un telaio nudo** (§5.10) avrebbe sostituito un preset buono con uno vuoto, gratis e senza dirlo.
6. **"Applica" con i preset in sola lettura** (§5.10, §5.18): in nessuno dei due casi in cui sono in sola lettura il server ha letto un preset da applicare.
7. **Come si scrive il file dei preset** (§5.14, §8 scelta 29, §10). La ragione scritta, "NeoForge 1.21.1 scrive in un altro thread", era sbagliata: il `save` della mod gira sul thread del server su tutte e quattro le varianti [bytecode]. Il guaio è un altro: su tre varianti il gioco tronca il file e lo riscrive sul posto, e un arresto a metà lascia proprio il file illeggibile da cui il design si difendeva. Lo scrittore sicuro c'è già (`compat/impl/RegistryFile`). E "sola lettura" per un file rovinato, in giocatore singolo, avrebbe lasciato "salva" spento finché qualcuno non cancella un file a mano.
8. **Due chiavi, non quattro** (§5.15): le due della riparazione ci sono dalla 4b-1.
9. **La riga dei costi** (§5.3, §5.16). I nomi delle tinte sono nella lingua del giocatore (§19.7) e con il costo sulla stessa riga non ci stanno; non c'era un testo per un preset di più tinte, per ciò che è gratis fuori dalla creativa, per un colore che c'è già.
10. **"Un colore che nient'altro ha sullo schermo"** (§5.19). Con la tavolozza la schermata ha tutti e sedici i colori. Il magenta e il viola entrano nella regola del magenta dei controlli sugli scatti, e ne fanno cadere quattro: tre di `m4a_shots.sh` e uno di `m4p2_shots.sh`.
11. **"Resta alla 4b-2"** (§19.1): mancavano sei voci.

### 21.3 Le regole

1. **Le tinte.** `DyePalette` ha i sedici interi di §5.9, scritti nel codice, nell'ordine di `DyeColor`. Una tinta del giocatore si riconosce con `instanceof DyeItem` e `getDyeColor().getId()`; un indice oltre 15 si ignora. Il nome è la chiave del gioco base `item.minecraft.<nome>_dye`, che traduce il client. Un test in mondo lega indice, nome e colore al gioco sulle quattro varianti: in JUnit `DyeColor` su 1.20.1-forge non si carica. I valori si fissano adesso: cambiarli dopo l'uscita renderebbe "non una tinta" i colori già salvati nei preset.
2. **Le due regioni.** Il primario c'è in ogni pezzo, sui due telai. Il secondario lo dice `PaintRegions.hasSecondary(corporatura, slot)`: falso solo per le gambe del telaio di oggi. La usano il server, la schermata, i preset e il colore in prova. Una gamba dipinta sul pesante e montata sul telaio di oggi tiene il suo secondario: lì non si vede, nessuna azione lo tocca, e torna a vedersi sul pesante.
3. **Che cosa si dipinge.** La regione attiva del pezzo scelto, o con "All" di tutti i pezzi montati che ce l'hanno. Una regione che ha già quel colore non cambia e non si paga. Le decalcomanie restano (l'aspetto si rifà da quello di prima); un pezzo rotto si dipinge e resta rotto; i pezzi sciolti non si dipingono. Dipinge chi può usare il telaio (`canUse`), quindi anche un altro giocatore su un telaio sbloccato: può già smontarne i pezzi.
4. **Che cosa costa.** Una tinta per ogni regione che cambia, lo stesso sui due telai (§21.11). Il colore del livello è gratis e le tinte spese non tornano. In creativa è tutto gratis: lo decide `instabuild`, come nella riparazione, mai `isCreative()`, che per il giocatore finto dei test è sempre vero.

   | Con una tinta per regione | Telaio di oggi | Pesante |
   |---|---|---|
   | un pezzo, una regione | 1 | 1 |
   | "All", primario | 6 | 6 |
   | "All", secondario | 4 | 6 |
   | la tuta intera in due colori; un preset, al più | 10 | 12 |

   Con le chiavi al massimo, 64: "All" al più 384, un preset al più 640 e 768. Nell'inventario ne stanno 2 368 (37 posti da 64).
5. **Tutto o niente.** Se le tinte non bastano per tutto il clic nulla cambia, con un pezzo, con "All" e con un preset. La riparazione resta come è, a pezzi (§5.8): ogni unità di ferro serve da sola, mentre una tuta dipinta a metà non è quella che l'anteprima ha mostrato.
6. **Un piano solo.** `PaintPlan` dice quali regioni cambiano e in che colore, quante tinte di ognuna servono, e se si può. Lo usano il server per agire e la schermata per il velo, la riga dei costi e il colore in prova: ciò che si vede prima di pagare è ciò che si compra.
7. **L'ordine sul server** (il punto 6 di §5.6 e i seguenti). Il piano si calcola prima di scrivere: un'eccezione dentro `updatePlaced` lascerebbe lo stato scritto a metà.
   - (a) Nulla da cambiare: `REFUSED`, muto. Sono qui il colore che c'è già, la cella, uno slot vuoto, "All" senza pezzi, il secondario di una gamba che non ce l'ha, un preset vuoto.
   - (b) Fuori dalla creativa, un colore che nessuna tinta fa in una regione che cambierebbe, anche con il costo a 0: risposta `not_a_dye`, `REFUSED`.
   - (c) Tinte che mancano: risposta `missing` con il nome della prima che manca, nell'ordine della tavolozza, e il totale che ne vuole il clic ("You need: 6 × Black Dye", anche a chi ne ha tre), `REFUSED`.
   - (d) Un solo `updatePlaced` con tutti i cambi; se il registro rifiuta, `FAILED`.
   - (e) Si prendono le tinte, nell'ordine di §5.6 e mai dal cursore.
   - (f) `FramePlacement.refreshView`, un suono `PAINT`, `DONE` senza risposta: lo dicono il suono e la riga dei costi.
8. **Due scritture nello stesso tick** (§5.6): la seconda si perde in silenzio. Con la vernice capita più che con la riparazione, dopo uno scatto della rete; si accetta, perché nulla è stato pagato e il rimedio è un altro clic. Va in checklist.

Caso per caso, con esito, testo, suono e prezzo: `server.md` §3.4 e `design.md` §2.

### 21.4 La schermata

1. **Le regioni** (`REGIONE_*`, 81,73 e 145,73). Etichette centrate come quella di "Repair". Si apre su Primary, e la regione resta la stessa finché la schermata è aperta, anche quando il gioco richiama `init()`. Con "All", "Secondary" è acceso se almeno un pezzo montato ce l'ha. Se nessun pezzo scelto ce l'ha è spento, con il suggerimento "Legs have no secondary color on this exoframe", e si mostra e si usa Primary; Secondary torna da sé con il primo pezzo che ce l'ha. Quindi per una gamba del telaio di oggi il client manda 32-48, mai 64-80.
2. **La tavolozza.** La tinta i sta in 81 + 14·(i mod 8), 88 + 12·(i div 8), 12x10: il colore pieno, la cornice `TINTA`, il velo `TINTA_SPENTA` se le tinte non bastano per tutto il clic, l'anello `TINTA_SOPRA` sotto il mouse, un pixel fuori. La zona del mouse è quella dell'anello, 14x12, per il clic e per la prova: le zone si toccano, così fra una tinta e l'altra la tuta non lampeggia. In creativa e con il costo a 0 nessuna ha il velo. Con il velo il clic non manda nulla, come ogni widget spento (§19.4, scelta 4): "You need: 6 × Black Dye" si legge solo se la vista era in ritardo. Una tinta già su tutte le regioni scelte resta accesa, e il clic non manda nulla.
3. **Il predefinito** (193,88). Il primario del livello in 194,89-206,99 e il secondario in 194,100-206,109, poi `PREDEFINITO`, e `PREDEFINITO_SOPRA` in 192,87 sotto il mouse. La zona del mouse è quella dell'anello, 192,87-208,111, per il clic e per la prova: tocca quella dell'ultima colonna della tavolozza. Il livello è quello del pezzo scelto; con "All" quello del primo pezzo montato nell'ordine di `PieceSlot`; senza pezzi il Rottame (oggi i colori sono gli stessi per ogni livello). Il clic riporta al colore del livello la sola regione attiva, senza conferma; se è già così non manda nulla.
4. **La cella, uno slot vuoto, "All" senza pezzi.** Regioni, tavolozza e predefinito spenti anche in creativa, e per loro nessun colore in prova, nessun costo, nessun suggerimento. "Applica" e "salva" non guardano la scelta: prova, costo e suggerimenti restano quelli dei punti 6, 7 e 8.
5. **Le righe dei preset** (y0 = 150, 168, 186). "Presets" in 177,140; il numero in 177,y0+4; la striscia `PRESET_COLORI` in 184,y0+3 con sopra dodici caselle 5x8 in 185 + 6·i, y0+4 (primario e secondario dei pezzi nell'ordine di `PieceSlot`); per un preset vuoto `PRESET_VUOTO` e "empty" in 189,y0+4; `APPLICA_*` in 261,y0 e `SALVA_*` in 283,y0. La striscia mostra ciò che è salvato, secondario delle gambe compreso, sui due telai: che cosa farebbe su questo telaio lo mostra l'anteprima. "Colore del livello" si riempie con quello del pezzo montato in quello slot, o del Rottame se è vuoto.
6. **"Applica" e "salva"** sono spenti quando il clic non farebbe nulla, e il suggerimento dice perché; vale la prima riga che fa al caso.

   | Pulsante | Caso | Suggerimento |
   |---|---|---|
   | applica | sola lettura | Presets are read-only on this server |
   | | preset vuoto | Preset 3 is empty |
   | | nulla da cambiare, o telaio senza pezzi | Nothing to change |
   | | fuori dalla creativa, un colore che nessuna tinta fa | The preset has a color no dye makes |
   | | tinte che mancano | "Apply preset 1" e una riga per tinta, "6 × Black Dye", in rosso quelle che mancano |
   | | acceso | lo stesso; in creativa e a costo 0 il solo titolo |
   | salva | sola lettura | Presets are read-only on this server |
   | | telaio senza pezzi | No pieces to save |
   | | acceso | "Save the frame's colors to preset 1", e "Replaces its colors" se il preset è pieno |

   Il suggerimento di un widget non copre mai la riga dei costi, che dice quante tinte mancano o la risposta della stazione: se il suo riquadro passasse y 205 sale quanto basta, e da sei tinte diverse in su copre così un angolo dell'anteprima.

7. **Il colore in prova.** Con il mouse su una tinta, sul predefinito o su "applica" l'anteprima mostra il telaio come sarebbe dopo il clic: una copia della `SuitView` vera, con la sua corporatura e le sue luci, in cui cambiano i soli colori che il piano cambia. Si rifà a ogni fotogramma sull'ultima vista ricevuta, quindi non ha uno stato da disfare. C'è anche su una tinta con il velo, su un preset che non si può pagare e con un oggetto sul cursore. Non c'è mentre si gira la tuta. Cambiano i dati e non il disegno: `SuitDraw`, `SuitRendererImpl` e `SuitBoneRules` restano come sono, o andrebbero rifatte tutte le sequenze.
8. **La riga dei costi** (vaschetta di 126 pixel; testi in x 180, y 206 e 215). Sempre due righe: sopra il nome da solo (`TEXT`), sotto il conto (`TEXT_DIM`, o rosso `FF5555` se non basta). Una riga troppo lunga perde caratteri dalla fine e prende "...", come la seconda riga delle risposte. Una risposta del server la copre per 60 tick o fino al clic dopo (§19.3).

   | Sotto il mouse | Riga 1 | Riga 2 |
   |---|---|---|
   | tinta che basta | Red Dye | Cost: 1, you have 4 |
   | tinta che non basta | Red Dye | Cost: 6, you have 3 (rosso) |
   | tinta già su tutte le regioni scelte | Red Dye | Nothing to change |
   | tinta in creativa; con costo 0 | Red Dye | Free in creative; Free |
   | predefinito; se è già così | Tier color | Free; Nothing to change |
   | "applica" | Preset 1 | Dyes: 10; Dyes: 10, you lack 2 (rosso); Free in creative; Free; Nothing to change |
   | "applica" su un preset vuoto, in sola lettura o, fuori dalla creativa, con un colore che nessuna tinta fa | vuota | vuota: lo dice il suggerimento |
   | "Repair", "Max" | Iron Ingot | Cost: 3, you have 12; Cost: 1, you have 0 (rosso); Free in creative |
   | "Repair", "Max" senza nulla da riparare; "salva", le regioni, "All", nulla; una tinta o il predefinito nei casi del punto 4 | vuota | vuota |

   Per una tinta, il predefinito e "applica" vale la prima che fa al caso: righe vuote; nulla da cambiare, "Nothing to change"; nessuna tinta da pagare (costo 0, o soli colori del livello), "Free"; in creativa, "Free in creative"; il conto. "Dyes: N" è la somma delle tinte che il preset vuole, "you lack N" quante ne mancano in tutto. Per "Repair" e "Max" il numero sono le unità che il clic userebbe, mai più di quelle che ci sono (§5.8): con sei bisogni e due lingotti è "Cost: 2, you have 2", non rosso; senza lingotti è 1, rosso. I suggerimenti di "Repair" e "Max" restano.
9. **Nessun suggerimento su tavolozza e predefinito** (eccezione alla scelta 4 di §19.4): coprirebbe la tuta che sta cambiando colore, e nome e costo stanno già nella riga, che si legge anche con un oggetto sul cursore.
10. **"Max: N" al posto di "All: N"** (§9 domanda 16). Chi dei due mentiva era lui: con un pezzo scelto ripara quello solo, fino al massimo, mentre "All" sceglie davvero tutti i pezzi. Con 3, 24 e 999+ è largo 29, 35 e 47 pixel sui 57 del pulsante [misurato].
11. **Il codice del disegno.** Il colore pieno si disegna con `GuiGraphics.fill` e l'alfa (`0xFF000000 | rgb`), il primo uso nella mod; scarica subito, quindi l'ordine riempi-poi-disegna regge, e dopo `GuiTexture.blit` riaccende la fusione da sé [bytecode]. In `renderLabels` il mouse arriva in coordinate assolute: per trovare il bersaglio si toglie l'angolo della schermata. Il widget premuto prende un indice, o i tre "applica" sembrerebbero premuti insieme. Tasto destro, rotella e tastiera non fanno nulla di nuovo.

### 21.5 I preset

1. **Di chi sono.** Del giocatore, in quel mondo: non lo seguono in un altro mondo o server, e non appartengono né al telaio né alla stazione. Due giocatori alla stessa stazione vedono ognuno i suoi. Tre, numerati, senza nome (§5.10).
2. **Salvare.** La coppia di colori di ogni slot che ha un pezzo, com'è nello stato, al posto di tutto il preset di prima: uno slot vuoto resta senza coppia. Gratis, senza conferma, con il suono `PRESET_SAVED`. Prende il turno di scrittura e passa da record e `canUse` come le altre azioni, ma non tocca il telaio: niente `updatePlaced`, niente `refreshView`. Senza pezzi o in sola lettura: `REFUSED`, muto.
3. **Applicare.** Per ogni slot con una coppia e un pezzo, le regioni che quella corporatura ha; il resto è §21.3.
4. **Fra i due telai.** Dal pesante a quello di oggi il secondario delle gambe si salta e non si paga. Da quello di oggi al pesante torna al colore del livello, gratis: il formato non distingue "non dipinto" da "qui questa regione non c'era", e l'anteprima lo mostra prima del clic.
5. **Il file.** `data/redstone_exoframes_presets.dat` dell'overworld, NBT compresso come ogni dato del gioco:

   ```
   data: { schema: 1, players: { "<uuid>": { p1: { helmet: { color_primary: <int>, color_secondary: <int> }, torso: { … } }, p2: { … }, p3: { … } } } }
   ```

   Tre assenze diverse: colore assente = colore del livello; slot assente = quello slot non si tocca; preset assente = vuoto. Uno slot presente ma vuoto (`helmet: {}`) è una coppia di due colori del livello, diversa da uno slot assente. Circa 1 KB per giocatore prima della compressione.
6. **Quando si legge e quando si scrive.** Si legge alla prima stazione aperta, e l'eventuale ERROR compare allora. Si scrive quando salva il gioco, con `RegistryFile.write`; se la scrittura fallisce il dato resta da salvare e si riprova al salvataggio dopo. Un arresto brusco del server perde al più i preset degli ultimi cinque minuti circa, mai tinte né oggetti: si accetta (§5.14).
7. **Un file che il gioco non legge.** La mod prova a leggerlo da sé; se non ci riesce chiede a `RegistryFile.recover`:

   | Il file | La copia precedente (`_old`) | Che cosa si usa |
   |---|---|---|
   | rovinato, messo da parte; o manca | buona | la copia |
   | rovinato, e non si può spostare | buona | sola lettura per quella sessione, e nulla si scrive |
   | rovinato, messo da parte | rovinata, o manca | preset vuoti e scrivibili |
   | manca | rovinata | preset vuoti e scrivibili |
   | rovinato, e non si riesce a metterlo da parte | rovinata, o manca | sola lettura per quella sessione |

   La seconda riga e la terza `recover` oggi non le distingue: dà `UNREADABLE` con un `keptAs` tutte e due le volte, perché un file che non si può spostare lo copia. Ripartire da vuoto lì distruggerebbe l'unica copia buona: `RegistryFile.write` copia il file in uso, quello rovinato, sopra `_old`. Quindi `Recovery` dice anche se la copia precedente si legge, e se il file mancava: senza, una copia rovinata accanto a un file che non c'è varrebbe come un file che non si è potuto mettere da parte. Il dato preso dalla copia e quello che riparte da vuoto nascono da salvare: il primo salvataggio del gioco rimette il file, e l'ERROR esce una volta sola. Chi vuole ripartire da zero toglie tutti e due i file. Il registro dei telai resta in sola lettura quando nulla si legge, perché tiene oggetti; questi sono colori. Il lettore dei preset non lancia mai: un'eccezione varrebbe come un file rovinato per tutti i giocatori.
8. **Uno `schema` più nuovo di 1, o non numerico**: nessuna voce letta, sola lettura, un ERROR, il file non si riscrive. Senza `schema` vale 1, se c'è `players`. Un dato senza né l'uno né l'altro, o con un `players` che non è un compound (un file svuotato, o scritto da altro), vale come un file che non si legge, anche se il gioco l'ha letto: punto 7. Anche per il registro un file senza sezioni è un file rovinato.
9. **In sola lettura** i tre preset sono vuoti e "applica" e "salva" sono spenti tutti e due.
10. **Le voci che non si capiscono.**

    | Nel file | Si legge | Si riscrive | Log |
    |---|---|---|---|
    | in `players`, una chiave che non è un UUID o un valore che non è un compound | si salta | identica; se poi quel giocatore salva un preset, vale il suo | un WARN |
    | `p1`-`p3` che non è un compound | preset vuoto | sparisce | un WARN |
    | `p4`, uno slot sconosciuto | si ignora | sparisce al salvataggio dopo | un WARN |
    | un colore non numerico | colore del livello | chiave assente | nessuno |
    | un colore oltre 24 bit | i 24 bit bassi | ridotto | nessuno |

    Le due righe dei colori sono la regola di `PieceTags`, che si chiama com'è. Chi un giorno aggiunge uno slot o un quarto preset alza lo `schema`, così un jar più vecchio apre il file in sola lettura invece di perderne un pezzo.
11. **Le righe del log**, in inglese, sul modello di quelle del registro (le parole restano al costruttore, con le voci di `tools/log_allowlist.txt` e i test che le provocano nello stesso commit):
    - WARN "The game could not read the color preset file {}, but the mod read it itself: using it as it is";
    - ERROR "Color preset file {} could not be read: using the previous copy {}; the unreadable file is kept as {}. Presets saved after that copy are lost";
    - ERROR "Color preset file {} is missing: using the previous copy {}. Presets saved after that copy are lost";
    - ERROR "Color preset file {} could not be read, nor its previous copy {}: all color presets start empty; the unreadable file is kept as {}";
    - ERROR "Color preset file {} is missing and its previous copy {} could not be read: all color presets start empty";
    - ERROR "Color preset file {} could not be read and could not be moved aside; its previous copy {} is good and is left as it is: color presets are read-only this session";
    - ERROR "Color preset file {} could not be read, nor its previous copy {}, and it could not be kept aside: color presets are read-only this session";
    - ERROR "Color presets saved with schema {} (known: {}): read-only this session, the file is not written";
    - ERROR, una volta fino alla prossima scrittura riuscita, "Could not save the color presets to {}: the previous file is kept, and the next save tries again".

### 21.6 La config

- Due chiavi in `station`, dopo quelle della riparazione: `paintDyesPerRegion` e `presetDyesPerRegion`, interi da 0 a 64, predefinito 1. **0 = gratis per tutti**: ogni tinta è accesa e la riga dice "Free".
- Fuori dai limiti la chiave torna a 1, con la riga di sempre: `station.paintDyesPerRegion: -1 is invalid (must be >= 0), using default 1`, `station.presetDyesPerRegion: 65 is invalid (must be <= 64), using default 1`. `null` vale 1 in silenzio.
- Un decimale come 0.5, un testo o un numero troppo grande rimettono **tutto** il file ai predefiniti, come per ogni intero di oggi: le due chiavi entrano nella frase di `README.md` che lo dice.
- Un file della 4b-1 (tre chiavi in `station`) o della parte del pesante (con `heavy`) le prende in silenzio e tiene i suoi valori.

### 21.7 Classi, firme e vista

**Nel core** (`core/station`, Java puro; ogni tipo nuovo nominato in un test):

```java
enum PaintRegion { PRIMARY, SECONDARY }
final class PaintRegions { static boolean hasSecondary(FrameBuild build, PieceSlot slot); }
final class DyePalette {
    static final int DYES = 16;
    static int rgb(int dye);  static String name(int dye);  static OptionalInt byRgb(int rgb);   // esatto
}
record Colors(int primary, int secondary) {              // RGB o Appearance.UNPAINTED
    static Colors of(Appearance look);  int get(PaintRegion region);
    Colors with(PaintRegion region, int colour);  Appearance over(Appearance old);               // tiene le decalcomanie
}
record ColorPreset(Map<PieceSlot, Colors> slots) { static final ColorPreset EMPTY; }             // slot assente = non si tocca
record PaintPlan(Map<PieceSlot, Colors> after, List<Cost> costs, boolean notADye) {              // after: solo gli slot che cambiano
    record Cost(int dye, int units) {}                   // units > 0, nell'ordine della tavolozza
    enum Check { NOTHING, NOT_A_DYE, MISSING, READY }
    static Map<PieceSlot, Colors> mounted(FrameState state);
    static PaintPlan paint(FrameBuild build, Map<PieceSlot, Colors> mounted, int selection, PaintRegion region, int colour, int dyesPerRegion);
    static PaintPlan preset(FrameBuild build, Map<PieceSlot, Colors> mounted, ColorPreset preset, int dyesPerRegion);
    Check check(List<Integer> have, boolean free);  Optional<Cost> firstMissing(List<Integer> have);
}
```

`check`, nell'ordine: `after` vuoto, `NOTHING`; `free`, `READY`; `notADye`, `NOT_A_DYE`; una tinta che non basta, `MISSING`; altrimenti `READY`.

**Sul server**: `station/StationPaint` con `paint`, `applyPreset`, `savePreset` (danno un `Outcome`) e `info` (il `PaintInfo` della vista); `station/DyeStacks` fra gli stack e la tavolozza (`dyeOf`, `count`, `take`, `nameArg`); `Payment.countBy(ServerPlayer, ToIntFunction<ItemStack>, int)`, che conta le sedici tinte in un giro solo sugli stessi posti da cui si paga. In `StationActions.press` sei casi nuovi; `handled` se ne va quando l'ultimo tipo di pulsante, i preset, ha il suo gestore. Due suoni in `FrameSounds`: `PAINT` (`DYE_USE`) e `PRESET_SAVED` (`BOOK_PAGE_TURN`), tutti e due `PLAYERS` (§5.17).

**La vista.** Un componente solo in fondo a `StationView`, sempre scritto:

```java
record PaintInfo(List<Integer> dyes, int dyesPerRegion, int presetDyesPerRegion, List<ColorPreset> presets, boolean presetsReadOnly) { static final PaintInfo NONE; }   // StationView.PaintInfo; il componente e' paint
```

con `colours()` e `withPaint(...)`; un costruttore a 13 argomenti mette `NONE` (sedici zeri, costi 0, tre `ColorPreset.EMPTY`, non in sola lettura), per i 37 punti che oggi costruiscono una vista; un numero di conti diverso da sedici o di preset diverso da tre si rifiuta; `withSelection` e `withReply` lo copiano. Nel codec sta in coda, così i byte di oggi restano un prefisso: nell'ordine 16 conti (80 byte al più), 2 costi (2), un byte di bandierine (quali preset non sono vuoti, e la sola lettura), i preset non vuoti (147); `NONE` sono 19 byte a zero. La vista più grande passa da 636 a **866 byte**, e il test vuole il numero esatto. Le liste sono copie immutabili (`List.copyOf`), mai `int[]`: `StationMenu` confronta le viste con `equals`, e un array farebbe partire un pacchetto a ogni tick, mentre una lista viva non farebbe mai arrivare un "salva". `StationMenu.viewFor` prende una riga.

**La cucitura dei preset.** `compat/PresetAccess` (`Compat.presets()`): i tre preset di un giocatore, se sono in sola lettura, salvarne uno. In `compat/impl/` `PresetAccessImpl`, `PresetSavedData` (copia la forma di `FrameStateSavedData`, senza una base comune) e `PresetTags` (usa `PieceTags.readAppearance` e `writeAppearance`). `NbtKeys` prende `players` e `p1`-`p3`. Anche `compat/GameTests` cresce, perché i test in mondo sono codice comune: il colore che il gioco dà a una tinta (un metodo diverso su 1.20.1 e su 1.21.1), i preset letti da un secondo archivio su una cartella data, e un rifiuto dei preset sul modello di `refusePlacedUpdates`, l'unico modo di provare la sola lettura nella vista, che legge il dato vivo di tutti i test. Per salvare e per la cartella ci sono già `saveRegistry`, che salva l'intero archivio dell'overworld, e `registryFolder`.

**Nel client.** `StationLayout` (914 righe) prende i rettangoli e i loro punti; i disegni ci sono già. Le regole pure stanno in due classi nuove: `StationTarget`, che cosa c'è in un punto della schermata, con l'indice (prende il posto del `Widget` privato di `StationScreen`), e `StationPaintRules`: il numero che un clic manda, il piano, il velo, le due righe dei costi, la vista in prova, perché "applica" e "salva" sono spenti. Due pannelli nuovi come `StationRepairPanel`: `StationPaintPanel` (regioni, tavolozza, predefinito) e `StationPresetPanel` (etichetta e tre righe). `StationScreen` smista.

**Javadoc da correggere con il codice**: `StationAction.java:34-35` e `:121-127` ("vero se l'azione cambia il telaio": salvare un preset non lo cambia), `StationActions.java:42`, `:57`, `:71-72`, `StationView.java:36-40` (la corporatura non serve più solo al disegno), `StationViewCodec.java:18-24` (i 636 byte), `StationTexts.java:48` e `:54` ("All: 3", "1 Iron Ingot"), `StationItem.java:18-19` e `:29` (le righe diventano tre), `RegistryFile` (la classe e `Kind`: non è più solo del registro), `NbtKeys.SCHEMA`. `StationLayoutTest.RESERVED_4B` e `GuiMapTest.BACKGROUND_ONLY` perdono i widget fatti.

### 21.8 I testi

Solo `en_us.json`, con "color" e "armor" come nei nomi del gioco base; le chiavi tengono i nomi del design (`tier_colour`). Il numero davanti a un nome è sempre **"2 × Iron Ingot"**, con il segno nel file di lingua: gli argomenti di una risposta sono solo ASCII (§19.3). Le chiavi nuove della schermata vanno in `StationTexts.KEYS`, `.what` in testa a `StationItem.TOOLTIP_KEYS`.

| Chiave (`gui.redstone_exoframes.station.*` se non è scritto altro) | Testo | |
|---|---|---|
| `primary`, `secondary` | Primary; Secondary | nuove |
| `no_secondary` | Legs have no secondary color on this exoframe | nuova |
| `tier_colour` | Tier color | nuova |
| `presets`, `preset`, `preset_empty` | Presets; Preset %s; empty | nuove |
| `preset_apply`, `preset_none` | Apply preset %s; Preset %s is empty | nuove |
| `preset_save`, `preset_replaces`, `nothing_to_save` | Save the frame's colors to preset %s; Replaces its colors; No pieces to save | nuove |
| `presets_read_only` | Presets are read-only on this server | nuova |
| `cost_have` | Cost: %s, you have %s | nuova |
| `dyes`, `dyes_lack` | Dyes: %s; Dyes: %s, you lack %s | nuove |
| `no_cost`, `no_change` | Free; Nothing to change | nuove |
| `amount` | %s × %s | nuova; anche nel costo di `repair_tip`, che oggi è un testo nel codice (`StationRepairPanel.java:193-195`) |
| `message.redstone_exoframes.station.not_a_dye` | The preset has a color no dye makes | nuova; anche nel suggerimento di "applica" |
| `tooltip.redstone_exoframes.station.what` | Repairs, paints and fits the pieces of a placed exoframe | nuova, prima delle altre due |
| `repair_all` | Max: %s | cambia |
| `cost` | Cost: %s × %s | cambia |
| `missing`, `message.redstone_exoframes.station.missing` | You need: %s × %s | cambiano |
| `holds_armor` | Holds armor | cambia |
| `free`, `have` | Free in creative; You have %s | restano |

### 21.9 Le prove

Le tabelle di `prove.md` §2-§5 valgono, con le correzioni di qui.

- **JUnit** (73 in più, da 516 a 589): `DyePaletteTest`, `PaintRegionsTest` (la tabella, e i cubi contati nei due file `geo` per corporatura, slot, regione e stato), `PaintPlanTest`, `ColorPresetTest`, `ColorsTest`, vista e codec, `StationPaintRulesTest`, config, `PresetSavedDataTest`. Le differenze dalle tabelle:
  - `dyesAreFoundUnderThePointer`: le zone 14x12 si toccano; nulla solo fuori dalla tavolozza;
  - `offPaintWidgetsSendNothing`: con una gamba del telaio di oggi e Secondary scelta partono 32-47, mai 64-79; una tinta con il velo non manda nulla;
  - `bothDamagedFollowsTheDecision`: i cinque casi di §21.5, punto 7, sulla decisione pura, con gli esiti di `recover` scritti a mano (un file che non si può spostare non si prepara in un test); con la copia buona e il file che resta lì, sola lettura e `_old` intatta; dove si riparte, il dato è da salvare;
  - i test sulle chiavi di config guardano **ognuna** delle due: `validate` costruisce un oggetto nuovo, e una chiave dimenticata varrebbe sempre 1 in silenzio;
  - `tooltipsNeverCoverTheCostRow`, in `StationLayoutTest`: a ogni ordinata del mouse e da 1 a 13 righe il riquadro di un suggerimento si ferma sulla cima della riga dei costi (§21.4, punto 6);
  - i tag dei colori e dei preset si provano anche con le chiavi scritte per esteso: un nome cambiato cancellerebbe ciò che i giocatori hanno pagato con ogni altro test verde.
- **In mondo** (35 in più, da 318 a 353): `PaintGameTests` (20) e `PresetGameTests` (15, con `readOnlyPresetsAreClosed`: segno nella vista, tre preset vuoti, i due pulsanti rifiutati, nessuna tinta presa); ogni test sul pagamento conta le tinte rimaste. `newerPresetSchemaIsReadOnly` lavora su una cartella sua, quindi guarda il file e non la vista. `viewCarriesDyesAndCosts` tiene fermi cinque tick e vuole che `viewsSent` non cresca. `damagedPresetFileFollowsTheDecision` lavora su una cartella temporanea, mai sul dato vivo.
- **La soglia del magenta**, in un commit suo prima della tavolozza: da 0,45 a **0,30** nelle sue cinque copie (`tools/client/arm_measure.sh:137`, con il commento e `tools/client/README.md`; `tools/art/gui.py:58-61`; `SpriteSheet`, `StationLayoutTest` e `HudModelTest`, che possono usarne una sola). Il rosso-blu puro delle prove ha il verde a zero e resta magenta; le sedici tinte ne restano fuori (il viola, la più vicina, sta a 0,349). Provata su 272 controlli archiviati di sei sequenze, nessuno caduto. Un test gemello di `noScreenColourIsMagentaForTheChecks` guarda i sedici colori, appena `DyePalette` c'è. La regola della lampada, che ha lo stesso 0,45, non si tocca.
- **Le sequenze** (`prove.md` §3). `m4b_shots.sh` allunga la sua esecuzione con i passi 2 bis e 11-22 e tredici controlli, da nove a ventidue (i dieci di `prove.md` §3.5, `preset-file`, il file dei preset a fine corsa, `tinte-mancanti`, il suggerimento di "applica" che non copre la riga dei costi, e `addosso`, il telaio dipinto alla stazione che resta dipinto quando lo si indossa), fino a circa 243-295 s; i colori sono lime sul primario, blu dove ne servono due e ciano dove ne servono tre, mai rosso (entra nelle misure delle luci) e mai blu sott'acqua. I controlli confrontano scatti della stessa corsa: la tuta in prova e quella pagata devono essere uguali al pixel; la prova, il secondario e il telaio nel mondo si misurano anche pezzo per pezzo, perché un pezzo che resta com'era mancherebbe a tutti gli scatti e lascerebbe la somma sopra la metà. `m4p2_shots.sh` prende `prova-pesante` (l'anteprima in prova di un pesante resta un pesante, e cambia in ognuno dei sei pezzi), `m4a_shots.sh` una misura lime sulla tavolozza accesa. Le soglie si fissano alla prima corsa, a metà della misura.
- **I preset dopo un riavvio**: `client_shot.sh` prende un'opzione che mette nel mondo un file dei preset preparato e a fine corsa lo riporta fra gli scatti; il preset 3 preparato si vede nella schermata, il preset 1 salvato nella corsa è nel file finale. In più un test in mondo rilegge il file con un secondo archivio, e la checklist riavvia davvero.
- **Il server dedicato**: lo script, che oggi sta fuori dal repository, va in `tools/server/` con le sue prove contro un server finto. Il confronto del file di config toglie due chiavi in più, dal commit che le aggiunge; i telai della prova prendono due colori su alcuni pezzi, così i colori dopo un riavvio si provano anche fuori da Java.
- **Che cosa si rifà**: `m4a`, `m4b` e `m4p2` sulle quattro varianti; le altre sequenze non aprono la stazione. Dodici scatti di riferimento rifatti e quattro nuovi, ognuno su `1.20.1-forge` e `1.21.1-neoforge`: ventiquattro file e otto.
- **La checklist** `m4b-riparare-verniciare.md` è della 4b intera: i passi 1-25 di `m4b1-riparare.md` tengono il numero, i nuovi vanno da 26 a 52, e il file vecchio diventa un rimando. Le note sulle checklist vecchie e i documenti da cambiare: `prove.md` §5.3 e §6.

### 21.10 Rischi e cancelli

- **La soglia prima della tavolozza** (§21.9): nell'ordine sbagliato quattro controlli sono rossi su ogni variante.
- **La corporatura persa nella prova**: `new SuitView(pezzi)` è il telaio di oggi a luci accese, e nessun test di oggi se ne accorgerebbe. Lo prendono un JUnit e `prova-pesante`.
- **La vista non uguale a se stessa**: un pacchetto a ogni tick, e nessuna schermata sbagliata che lo dica. Lo prende il conto di `viewsSent`.
- **Le decalcomanie**: chi rifà l'aspetto dai due colori le cancella, e se ne accorgerebbe solo M5. Ha il suo test.
- **Righe nuove nel log** senza la voce in `tools/log_allowlist.txt`: i test in mondo sono rossi su tutte le varianti.
- **Il secondo clic nello stesso tick** e **la latenza** (se dopo il clic il mouse lascia subito la tinta, per un andata e ritorno si rivede il colore vecchio; con il mouse fermo no, perché resta il colore in prova): si accettano, e la checklist li guarda.
- **Fuori da questo pezzo**: il riporto di §20 su `SERVER_STARTED` e `RepairMaterial`, se quel file non si tocca.
- **Da dichiarare con questo pezzo** in `docs/compat.md`, "Limiti noti e rinvii": la schermata si usa solo con il mouse, senza tastiera né narratore; l'icona di un pezzo dipinto non mostra i suoi colori.
- **Che cosa chiude i dubbi rimasti**: `design.md` §8.

### 21.11 Che cosa decide il proprietario

Il 25 dicembre 2026 alle 06:17 UTC ha ricevuto cinque immagini, che stanno in `anteprime/2026-12-25-m4b2/`: la schermata con il telaio di oggi e con il pesante, le due scelte qui sotto ingrandite, i due telai nelle sedici tinte. Il silenzio non vale come sì (la regola del 19 novembre sulla grafica): finché non risponde si costruisce con la B, che è fatta dei disegni approvati al loro posto.

| | A, consigliata | B, intanto |
|---|---|---|
| 1. Il predefinito quando la scelta non ha pezzi | il velo delle tinte, due volte, in 194,89 e 194,100 | disegnato come acceso, senza anello; il clic non manda nulla |
| 2. La casella di uno slot che il preset non tocca | un ritaglio 5x8 del tratteggio di `PRESET_VUOTO`, alla stessa colonna (381 + 6·i, 153 nella texture) | il fondo scuro della striscia |

Passare alla A vuol dire disegnare due rettangoli in più in un caso e uno nell'altro, senza una texture nuova.

**Un prezzo diverso sul pesante** lo può volere lui, che i prezzi li ha decisi (§9 domande 3 e 4): intanto una tinta per regione, come sul telaio di oggi.

**Da dirgli**: il secondario delle gambe è acceso sul pesante e spento sul telaio di oggi; un pesante intero a due colori costa 12 tinte e il telaio di oggi 10; il grigio è quasi il secondario del Rottame, il nero nasconde le crepe, con il rosso e l'arancione le luci di giorno si leggono male; un pezzo dipinto, nell'inventario, non mostra i suoi colori (limite da dichiarare in `docs/compat.md`).

**Idee che senza un suo sì non si fanno**: i colori scritti nel suggerimento di un pezzo sciolto; un'icona colorata dei pezzi; un segno sulla tinta che c'è già; un velo diverso per il nero.

## 22. Riporti della parte 4b-2

Le carte dell'esecuzione della 4b-2 sono nel `.superpowers/` locale, che non è nel repository: ciò che serve alle parti dopo, e ciò che l'esecuzione ha precisato di §21, sta qui.

- **Ciò che l'esecuzione ha precisato di §21:**
  - *Un suggerimento copriva il numero delle tinte che mancano.* Con il mouse su "applica" della terza riga e un preset di tre tinte o più il riquadro finiva sopra la riga dei costi. Ora quello di ogni widget si ferma sulla sua cima (§21.4, punto 6): lo fa `StationLayout.tooltipY`, e nel client vero lo guarda il controllo `tinte-mancanti` di `m4b_shots.sh`. Restano due casi dedotti, mai visti. Su Forge e NeoForge il gioco manda a capo una riga di suggerimento più larga dello spazio che ha (circa 243 pixel con l'interfaccia a 320x240), e lo fa dopo che la mod ha contato le righe: in inglese quelle dei widget lì vicino arrivano a 195 pixel, una traduzione molto più lunga potrebbe passarli. E il nome di un oggetto dell'inventario sotto il mouse, che disegna il gioco, può coprire per poco una risposta della stazione;
  - *Il file dei preset* (§21.5, punti 7 e 10). Una copia precedente che il gioco legge, ma che non è un file di preset, vale come rovinata. Se in più il file rovinato non si può spostare, la sessione resta in sola lettura e il log chiama "good" quella copia: è il caso prudente. Vale come rovinata anche una copia che in quel momento non si legge per una causa di fuori: se non si legge nemmeno il file si riparte da vuoto, e il primo salvataggio la copre; il file rovinato resta da parte. In `players` la chiave di un giocatore vale solo com'è scritta dalla mod: le altre forme che Java accetta (maiuscole, abbreviate) restano nel file identiche, con un WARN. Uno slot conosciuto con un valore che non è un compound vale come assente, con un WARN.
- **Visto e misurato nel client vero** (`m4b_shots.sh` con ventidue controlli, `m4a_shots.sh` con nove e `m4p2_shots.sh` con sette, passati sulle quattro varianti, finestra 960x540, scala 2; i valori stanno in testa agli script, ognuno accanto alla sua soglia, e le durate in `tools/client/README.md`):
  - *ciò che si prova è ciò che si compra*: fra la tuta in prova e la stessa tuta dipinta ci sono 0 pixel di differenza, con una tinta e con un preset; e 0 fra la tuta di prima e quella che torna quando il mouse lascia la tinta;
  - *la schermata è uguale al pixel fra i due loader di ogni versione*, tavolozza e preset compresi, e con la tuta di fronte lo è sulle quattro varianti; con la tuta girata, fra le due versioni cambia solo la sua luce, di 1/255 al più;
  - *visti una volta su 1.21.1-neoforge, e in nessuna sequenza*: il pesante dipinto a due colori con un preset, gambe comprese, e nel mondo; "applica" in creativa ("Free in creative"); un colore che nessuna tinta fa; i preset in sola lettura;
  - *le larghezze dei testi* (avanzamenti del font, uguali su 1.20.1 e 1.21.1): "Cost: 384, you have 2368", la riga dei costi più lunga in inglese, è di 126 pixel, quanto la vaschetta: con uno in più finirebbe in "...". Fra le risposte, che hanno 127 pixel per riga, vanno su due "The preset has a color no dye makes" (190) e "You need: 6 × Light Gray Dye" (146).
- **Il server dedicato vero** (`tools/server/quattro.sh`), sulle quattro varianti (34 controlli sulla prima, che parte anche senza un file di config, e 28 sulle altre; da due a cinque minuti ciascuna): parte con il file di config della 4b-1 e con quello della parte del pesante senza una riga nel log su ciò che manca, e senza toccarli; dopo un riavvio i due telai della prova, uno di oggi e uno pesante, hanno ancora i pezzi, i loro colori e la cella.
- **I conti alla fine**: 589 JUnit (erano 516) e 353 test in mondo (erano 318) per variante.
- **Ciò che guarda solo la checklist** (`docs/test-in-gioco/m4b-riparare-verniciare.md`): il colore in prova che sparisce mentre si gira la tuta (passo 32) e la regione che resta la stessa dopo un cambio della finestra (passo 30), letti nel codice e mai visti; i suoni; i nomi delle tinte in un'altra lingua, che nella riga dei costi possono finire in "...".
- **Per le parti dopo:**
  - **la 4e** riapre l'ingresso e l'uscita: i rimedi di `PortalArrival` e di `Handouts` e l'attimo senza tuta all'ingresso (design exoframe pesante §13) si guardano lì. La 4b-2 non ha toccato quel codice, e nemmeno `RepairMaterial`: il gancio d'avvio di §20 resta alla prima parte che lo tocca;
  - **chi dà a un livello colori suoi** (M5): oggi tutti i livelli hanno gli stessi due. Con "All" e pezzi di livelli diversi il riquadro del colore del livello mostra quelli del primo pezzo montato, mentre il clic riporta ogni pezzo ai suoi, come fa vedere l'anteprima in prova (§21.4, punto 3);
  - **chi aggiunge una corporatura**: `PaintRegions.hasSecondary` dice quali pezzi hanno il secondario, e `PaintRegionsTest` lo confronta con i cubi dei file `geo`;
  - **chi cambia il formato dei preset**: alza lo `schema` (§21.5, punto 10) e allunga `tools/client/preset_file.py`, che rifiuta ogni voce che il formato non ha;
  - **chi corregge come si scrive un file del mondo**: `PresetSavedData` e `FrameStateSavedData` hanno `fileRoot` e `saveTo` quasi uguali, perché le due classi non hanno una base comune (§21.7): la correzione va in tutte e due;
  - **chi aggiunge alla schermata un widget con un suggerimento**: va in `StationPaintRules.tooltip` e anche nel pannello che lo disegna, che chiede solo i suggerimenti dei widget suoi. Se manca il secondo il suggerimento non compare, e nessun JUnit se ne accorge.
- **Ciò che aspetta il proprietario**: i due disegni e il prezzo sul pesante (§21.11), le idee che senza un suo sì non si fanno (§21.11), e le scelte elencate in fondo alla checklist.

## 23. La 4e, Animazioni: le decisioni

Questa sezione è il progetto della **4e, "Animazioni"** (§6, D7), scritto il 25 dicembre 2026 sulla ricognizione dello stesso giorno, in `ricognizioni/2026-12-25-m4e/`: cinque studi, due verifiche che hanno provato a smentirli e una proposta (`proposta.md`), con le scelte N1-N17, il loro perché e che cosa costano se sono sbagliate. Le sigle fra parentesi (G7, T17, A29) sono i fatti numerati di quegli studi. Qui sta ciò che si costruisce; dove la proposta dice altro vale questa sezione (§23.2, punto 6). Le anteprime sono in `anteprime/2026-12-25-m4e/`. Le scelte sono di chi coordina, salvo quelle di §23.9. **Nel client vero di tutto questo non ha ancora girato nulla.**

### 23.1 I due pezzi

| Pezzo | Contenuto | Fatta quando | Il proprietario può provare |
|---|---|---|---|
| **4e-1 — Il primo istante** | Entrando e uscendo, telaio e tuta si danno il cambio senza un attimo vuoto; chi entra è subito al posto del telaio, dritto e senza colpo di braccio, per sé e per chi guarda; le mani scendono all'ingresso e mentre si tiene R; i rimedi di `Handouts` e di `PortalArrival` rimandati dalla 4p-2 (design exoframe pesante §13) | Sulle quattro varianti, con i due telai: nei filmati di tre ingressi e di un'uscita per corporatura nessun fotogramma è senza telaio né tuta, e la finestra della cella sta al centro dal primo fotogramma con la tuta; chi entra scendendo da una barca finisce al posto del telaio; in prima persona, da un decimo di secondo dopo che R comincia a contare fino al suono, nel riquadro del braccio non resta un pixel del braccio | Entrare e uscire in terza persona, da davanti; guardare un altro giocatore che entra; tenere R in prima persona |
| **4e-2 — La tuta che si apre** | Prima una prova da buttare (§23.5); poi la tuta che compare chiusa al posto del telaio, si apre e si richiude addosso a chi è entrato, sui due telai (ANI-01); il colpo di chiusura; un comando di prova | Le stesse prove della prova da buttare, con il codice vero, sulle quattro varianti; a riposo ogni scatto di riferimento uguale a prima | L'ingresso in terza persona e quello di un altro giocatore |

- **La 4e-1 non ha disegni nuovi e non aspetta risposte**: si unisce a `main` da sola, e vale anche se il movimento non si farà mai.
- **La 4e-2 comincia, prova da buttare compresa, dopo il sì esplicito del proprietario alle anteprime** (§23.9). Se la 4e-1 è finita e il sì non c'è, si passa alla milestone 5 e la 4e-2 si riprende quando arriva; se la risposta è no, la 4e finisce con la 4e-1.
- Resta vero D7: né l'una né l'altra stanno nel "fatta quando" della milestone.

**L'ordine dei task** (il piano lo fissa). Per la 4e-1: gli strumenti per filmare, con la prova che sul codice di oggi i difetti si vedono; il primo istante all'ingresso, all'uscita e alla morte; le mani; `Handouts`; `PortalArrival`; la sequenza `m4e_shots.sh`, le corse, i documenti e la checklist. Per la 4e-2: il disegnatore dei riferimenti con la posa; la prova da buttare; curva e ossa; il disegno; orologio, testa, riquadro, suono e comando; le corse; i documenti.

### 23.2 Che cosa non tornava

1. **Il controllore di GeckoLib** (§6, riga 4e; §11, RP-15). I documenti lo chiedevano come mezzo. Sul banco sbaglia da 3 425 a 6 487 disegni su 53 357 e il suo orologio parte dal primo disegno, non dall'ingresso (L15, L21). La posa la calcola la mod (§23.4): `getInstanceId` ridefinito (ANI-02) non serve più, e l'aggancio della visibilità (ANI-03) regge da sé, perché nessuna entità diventa un animabile.
2. **Il rimedio scritto per l'attimo senza tuta** (design exoframe pesante §13), `player.inventoryMenu.broadcastChanges()` dopo `dress`: vale solo per chi entra, solo se il menu aperto è quello dell'inventario, e da solo peggiora le cose, perché la tuta arriverebbe ogni volta prima che il corpo si giri, cioè al contrario per chi entra da davanti (G7). Servono tre cose insieme (§23.3).
3. **Il difetto non è solo dell'ingresso.** All'uscita e alla morte per al più un tick ci sono telaio **e** tuta (G13, G21). E chi guarda vede chi entra scivolare per tre tick da dove ha cliccato (G8).
4. **La curva parte chiusa.** Due studi la volevano aperta all'inizio: il palmo farebbe un salto di 0,51-1,01 blocchi in un fotogramma, 0,69-1,35 nel pesante (A31).
5. **Chi entra scendendo da una barca o da un animale.** Nessuno studio l'aveva guardato. Il server lo fa scendere subito, ma il client lo sa dal pacchetto dei passeggeri del veicolo, che parte al tick dopo (`ServerEntity.sendChanges`), e quello di posizione non lo fa scendere (`ClientPacketListener.handleMovePlayer`) [bytecode, 1.20.1-forge e 1.21.1-neoforge]: per un tick il veicolo se lo riprende.
6. **Dove questa sezione cambia la proposta.**
   - I pezzi sono due, ognuno con la sua unione.
   - L'annuncio parte **prima** degli slot, non dopo (§23.3).
   - N14 e N15: niente versioni A e B insieme nel codice, né un interruttore. La 4e-2 comincia quando il proprietario ha scelto, quindi nel gioco entra una versione sola.
   - Il comando di prova ha un pacchetto suo: quello dell'ingresso resta com'è nella 4e-1.
7. **Le braccia del pilota** (ANI-06): si chiude senza farlo. Le mani sono già sulle impugnature, da 13-14 gradi toccano la parete, nel pesante già da 1-2, e si vedono solo senza il pezzo del braccio (A7, A8, A10, A12).

### 23.3 La 4e-1: il primo istante

**Sul server**, in `FrameEntry.enter`, dopo il teletrasporto, in quest'ordine e nello stesso tick:

1. l'annuncio `suit_motion` a ogni giocatore di quel mondo entro 160 blocchi, la distanza a cui un client vede un telaio (`content/ModEntities`), chi entra compreso;
2. i quattro slot dell'armatura, con copie degli stack, a chi entra e a chi lo vede: `ServerChunkCache.broadcastAndSend` con un `ClientboundSetEquipmentPacket`, le stesse firme sui quattro jar. Al tick dopo il gioco li rimanda da sé, uguali, e non succede nulla;
3. `frame.discard()`, come oggi.

L'ordine serve solo per il fotogramma che cadesse fra un pacchetto e l'altro: con questo si vede il telaio con il giocatore dentro, poi telaio e tuta sovrapposti e uguali, mai la tuta storta o nel posto di prima. Il risultato finale non ne dipende.

In `FrameEntry.exit` e in `onDeath` gli stessi quattro slot, com'erano prima della tuta o vuoti, partono **prima** di `leaveFrame`; nessun annuncio. Non mandano nulla di nuovo un ingresso rifiutato, `/exoframe debug wear` e la guardia degli slot.

**Il pacchetto** `suit_motion` (`frame/SuitMotionPacket`): l'identificativo dell'entità (`VarInt`), il posto (tre `double`), lo yaw (`float`). Un valore non finito lo fa scartare. Il canale si registra nell'init comune (`Net.registerS2C`).

**Sul client** (`frame/SuitMotion.accept`, codice comune: usa solo metodi di `Entity` e `LivingEntity`), se quell'identificativo è un giocatore che il client conosce:

- lo fa scendere da ciò che cavalca (`stopRiding`);
- corpo e testa allo yaw dell'annuncio, valori di adesso e del tick prima (`setYBodyRot`, `yBodyRotO`, `setYHeadRot`, `yHeadRotO`): `ClientPacketListener.handleMovePlayer` gira la visuale, mai il corpo;
- se non è il giocatore locale lo mette al posto (`moveTo`) e con `lerpTo` in un passo solo annulla lo scivolamento in corso. `lerpTo` su 1.20.1 ha un parametro in più: sta dietro una cucitura di `compat/`;
- annota l'inizio: `tickCount` del giocatore più uno, per oggetto (`MapMaker.weakKeys`, come `SuitSize`), mai per identificativo: dopo una rinascita l'identificativo è lo stesso e il conto riparte da zero.

Il gestore non manda mai un pacchetto del gioco al posto suo: un `ClientboundTeleportEntityPacket` nostro sposterebbe la base delle posizioni del client e non quella del server, e il movimento dopo si sommerebbe due volte [dedotto dal bytecode].

**Il clic d'ingresso non muove il braccio**: `CONSUME` e non `SUCCESS`, sul client (`FrameInteractions.clientResult`, per la sola azione `ENTER`) e sul server (`FrameInteractions.enter`). Oggi il braccio della tuta è alzato di 84 gradi per i primi sei tick (D45). Vale anche per un ingresso rifiutato, che ha il suo messaggio. Gli altri clic restano `SUCCESS`. **Le tre cose vanno insieme**: i soli slot mostrano la tuta al contrario (G7), il solo `CONSUME` la lascia storta di 50 gradi finché non si cammina (G9), perché è il colpo che oggi raddrizza il corpo.

**Le mani** (`client/SuitHands`), con il meccanismo del gioco (`ItemInHandRenderer.itemUsed` sulle due mani, a fine tick):

- all'ingresso, per i primi cinque tick dall'annuncio, contati sul `tickCount` e non con un contatore: il tick del client della mod gira anche in pausa. Poi il gioco le rialza in tre tick, e sale il braccio della tuta;
- a ogni tick in cui R conta (`CellSwapKey`): giù per i due secondi, su dopo il suono che c'è già.

È un gesto del gioco, non un disegno nuovo: si fa, e lo si dice al proprietario. Si può colpire e usare come prima; per chi guarda non cambia nulla. "Vulnerabile durante il cambio" (requisiti) resta senza una regola: il server del conto sa solo la fine (G18).

**I due rimedi rimandati**, ciascuno in un commit suo con il suo Javadoc, i suoi test, §12.14 del design exoframe pesante e la voce di `docs/compat.md`, "Limiti noti e rinvii", che sparisce o si accorcia:

- `PortalArrival.settle` cerca il posto libero più vicino con `CollisionGetter.findFreePosition`, con i valori scritti nel design exoframe pesante §13;
- da dentro il riquadro del telaio (`FrameEntry.eyesInside`), quando l'unico posto libero è la mano, il pezzo o la cella va a terra (`Handouts.dropStill`) e la mano resta vuota. Da fuori resta com'è.

Il terzo rimedio di quell'elenco, `SuitTick` e il portale che scatta appena lo si tocca, resta fuori: vuole un mixin nuovo su una classe del server per quattro varianti, e la 4e non apre quel file.

**Che cosa cambia per chi gioca**

| | Oggi | Con la 4e-1 |
|---|---|---|
| Entro, in terza persona | per un attimo il mio personaggio senza tuta, poi la tuta girata al contrario o di lato, con un braccio alzato | la tuta al posto del telaio, dritta e ferma |
| Entro, in prima persona | la mano diventa di colpo il braccio della tuta | la mano scende, sale il braccio della tuta |
| Guardo un altro che entra | compare dove ha cliccato e scivola al suo posto con le gambe che corrono | compare al posto del telaio |
| Esco, o muoio | per un attimo due tute | una sola |
| Tengo R | solo la percentuale | anche le mani giù finché il conto dura |

### 23.4 La 4e-2: il movimento

**La strada.** Tre, con i numeri del banco (proposta §2):

| | Pro | Contro |
|---|---|---|
| A. Un controllore di GeckoLib, che i documenti chiedevano | il movimento sta in un file | gli errori di §23.2, punto 1; un file in più per corporatura; due versioni della libreria |
| **B. Una posa calcolata dalla mod, scritta sulle ossa a ogni disegno** (scelta) | nessun disegno sbagliato su 53 357; a riposo gli stessi numeri di oggi; tuta e luci insieme; nessun file della grafica cambia, nessun mixin | se una sola strada del disegno non scrive gli zeri, la tuta dopo eredita la posa di quella prima |
| C. Niente ossa in movimento | nessun rischio | non è l'apertura che si voleva (RP-05): è la 4e-1 |

Se B cade nella prova da buttare c'è la variante pulita di A (proposta §2); se cade anche quella resta C.

**I numeri** sono quelli della tabella di `anteprime/2026-12-25-m4e/README.md`, nella versione scelta dal proprietario: nel gioco entrano quelli e nessun altro. La tabella diventa un file di dati solo, che il disegnatore delle anteprime legge e un JUnit confronta con le costanti Java: chi approva un movimento deve vedere quello. Per tutte le versioni:

- parte chiusa, si apre, si richiude; al più 18 tick, uno meno di quanti ne servono a V per uscire (G14); zeri esatti, anche di segno, all'inizio, alla fine e dopo;
- aprire e raddrizzare seguono `t²(3−2t)`, l'ultima corsa di ogni pezzo `t²`;
- si muovono l'elmo e le braccia: le ossa `pieceHelmet_*`, `pieceRightArm_*` e `pieceLeftArm_*`, e nel pesante anche `frameRightArm` e `frameLeftArm`, 39 in tutto. Nel telaio di oggi il braccio intero entrerebbe nel busto, nel pesante sono le piastre da sole a toccare. Mai le ossa `armor*`, mai torso e gambe (N3);
- i pezzi che mancano non ci sono: si muove ciò che c'è;
- niente si ferma e niente si interrompe se chi è dentro cammina, colpisce o si gira: la posa si somma a quella vera.

**Il disegno.** `core/frame/SuitOpening` dà la posa di una corporatura a un tempo dato (elmo su e indietro, braccia in fuori e girate); `compat/client/OpeningBones` la traduce negli spostamenti e nelle rotazioni delle 39 ossa. Nessuna delle due vede Minecraft. La posa è un **argomento obbligatorio** di `SuitDraw.draw` e di `SuitRenderer.render`, non un campo di `SuitView`, che è in cache e si copia: così il compilatore ferma chi la dimentica. `SuitRendererImpl.applyBaseTransformations`, dopo il limite della testa, scrive **tutte e 39 le ossa a ogni disegno**, zeri compresi, nelle due passate, per la tuta intera e per il braccio solo.

- La posa si legge **una volta per disegno**, da chi chiama: letta nelle due passate darebbe luci che sfarfallano sulle piastre in moto, e nessuno scatto a movimento fermo se ne accorgerebbe (T17).
- `renderArm`, l'anteprima della stazione e i telai piazzati disegnano sempre a riposo. I primi due passano al renderer il giocatore locale (T16): cercare la posa per entità nel renderer li muoverebbe.

**L'orologio** è quello annotato dalla 4e-1: `tickCount + partialTick` meno l'inizio, mai sotto zero. Chi non ha ricevuto l'annuncio vede la tuta chiusa, quindi nulla parte a sproposito:

| Caso | Che cosa si vede |
|---|---|
| ingresso, anche a cella vuota (luci spente) | l'apertura |
| login, rinascita, cambio di dimensione, chi arriva in vista dopo | la tuta chiusa |
| pezzo montato, vernice, riparazione, cella, `debug wear`, slot rimessi dalla guardia | nulla si muove |
| uscita con V | è già finita; con `exitHoldSeconds` a 0 si tronca |
| rete lenta, pochi fotogrammi, pausa in giocatore singolo | parte dopo, salta delle pose, si ferma e riprende: dura uguale |
| più lontano di 160 blocchi | la tuta compare chiusa |

**Il resto del pezzo:**

- **la testa del pilota**: nel telaio di oggi si riaccende solo mentre l'elmo è alzato di più di 2 pixel (`PilotPose.hiddenParts`), perché fino a 2,25 non se ne vede nessun pixel. Nel pesante mai: con il torso montato non si vedrebbe comunque;
- **il riquadro di scarto** (`SuitSize.cullingBox`), più largo solo mentre si muove: nel telaio di oggi 0,60 blocchi ai lati e in alto con la B, 0,40 ai lati con la A; nel pesante 0,95 e 0,50 ai lati. Senza, al bordo dello schermo la tuta sparisce per qualche fotogramma;
- **il colpo di chiusura**: lo suona ogni client da sé, sull'ultima corsa dell'elmo. Dal server sarebbe un secondo suono all'ingresso, che `enterAndExitPlayPistonSoundsAndArmorStaysSilent` vieta. Quale suono si decide a orecchio sul PC, fra `NETHERITE_BLOCK_PLACE` e `CHAIN_PLACE`;
- **il comando di prova** `/exoframe debug opening <0-100, play, off>`, permesso 2, risposte in inglese: ferma l'apertura a una percentuale, la fa correre o la spegne. Agisce su chi lo esegue se ha una tuta, altrimenti sul telaio piazzato più vicino al punto del comando, entro 8 blocchi. Passa da un pacchetto suo, `debug_opening`. Senza, nessuno scatto è ripetibile;
- **le braccia del pilota senza il torso**: nel telaio di oggi, con il pezzo di un braccio montato e il torso no, il braccio del pilota è spento ma fra le sbarre si dovrebbe vedere (914 pixel mancanti su 960x540). È lo stesso metodo della testa: ogni braccio si spegne solo se ci sono il suo pezzo e il torso.

**L'uscita** non si muove, salvo una risposta diversa (§23.9): chi esce le dà le spalle. La strada resta aperta, perché l'inizio si annota per oggetto e non per giocatore.

### 23.5 La prova da buttare

Dopo la 4e-1, di cui usa l'annuncio, e dopo il sì. In un albero di lavoro a parte, mai committata; resta solo l'esito, in questa sezione. Che cosa si costruisce, le coordinate e le soglie di partenza sono nella proposta, §3. Sei corse: una a movimento fermo su 1.20.1-forge e 1.21.1-neoforge, una filmata su tutte e quattro.

| | Passa se |
|---|---|
| S1. A riposo: la fila di giorno, il telaio piazzato, la stazione aperta | uguali al byte agli scatti di prima |
| S2. Quattro tute insieme, due aperte e due no, poi scambiate, con le due corporature | quelle chiuse 0 pixel diversi; quelle aperte al più 100 dal disegno di riferimento nella stessa posa (soglia da rimisurare) |
| S3. Pezzi che mancano e usura, a metà | come S2, e nessun osso di un altro stato |
| S4. Le luci, al buio | nessuna luce fuori posto e nessuna che manca, sui pezzi mossi |
| S5, S6. Il braccio in prima persona e l'anteprima della stazione, con la propria tuta ferma a metà | 0 pixel diversi dal riposo |
| S7. Tre ingressi veri per corporatura, filmati | 0,60 o 0,90 secondi secondo la scelta, due fotogrammi in più o in meno; l'ultimo uguale al riposo |
| S8. Due giocatori finti che entrano nello stesso tick, visti dal client | ognuno il suo movimento, al suo posto |
| S9. L'ingresso in prima persona | le mani giù dal secondo al quinto tick, poi il braccio della tuta fermo |
| S10. `debug wear`, un clic sullo slot del petto, rinascita, cambio di dimensione | nulla si muove |

Se cadono S1 o S2 manca un osso o una strada che non scrive gli zeri: si corregge, e se una differenza resta si prova la variante pulita di A. **Dopo due tentativi non puliti il movimento va alla milestone 5.** Se cade su una sola versione della libreria vale per tutte e quattro le varianti: niente comportamenti diversi.

### 23.6 Le classi

| Pezzo | Nuove | Cambiate |
|---|---|---|
| 4e-1 | `frame/SuitMotionPacket`, `frame/SuitMotion` (registrazione, annuncio, slot, gestore, inizio), `client/SuitHands` | `FrameEntry` (`enter`, `exit`, `onDeath`), `FrameInteractions` (`clientResult`, `enter`), `CellSwapKey`, `Handouts` e chi lo chiama da dentro il riquadro, `PortalArrival`; una cucitura per `lerpTo` |
| 4e-2 | `core/frame/SuitOpening`, `compat/client/OpeningBones`, `frame/DebugOpening` e il suo pacchetto, il suono in `client/` | `SuitRenderer`, `SuitRendererImpl`, `SuitDraw` e i suoi tre chiamanti (`SuitLayer`, `ExoframeEntityRenderer`, `SuitPreview`), `PilotPose`, `SuitSize`, `ExoframeEntity.getBoundingBoxForCulling`, `ExoframeCommand` |

I documenti e i Javadoc che diventano falsi sono elencati riga per riga nella proposta, §9: ognuno cambia nel task che lo rende falso. In tutta la 4e nessun mixin nuovo, nessun file `.geo.json`, di texture o di maschera cambiato, nessuna chiave di config, nessun dato salvato.

### 23.7 Le prove

**JUnit.** 4e-1: il codec dell'annuncio e i valori non finiti. 4e-2: la curva (zeri esatti, al più 18 tick, nessun salto fra due quarti di tick, massimi della tabella, stessi numeri del file di dati); le 39 ossa esistono nei due file `geo` e nessuna è `armor*`; nel renderer, dopo una tuta aperta una ferma ha tutte le ossa a zero, e le due passate scrivono gli stessi numeri (`SuitRendererImplTest` lo fa già girare senza il gioco); la testa e le braccia del pilota; i margini del riquadro.

**In mondo**, per la 4e-1:

- `enterSendsTheSuitBeforeTheFrameGoes`, `exitSendsTheSlotsBeforeTheFrameComes`, `deathSendsTheSlotsBeforeTheFrameComes`: nello stesso tick, in quell'ordine;
- `enterAnnouncesOnceWithinRange`: uno a chi è entro 160 blocchi, nessuno oltre, con il posto e lo yaw del telaio. Si conta alla partenza, come `syncCount`: su NeoForge 1.21.1 un giocatore finto non riceve i pacchetti della mod (T13);
- `refusedEnterAnnouncesNothing`, `debugWearAnnouncesNothing`, `slotRepairAnnouncesNothing`;
- `announcedPlayerStandsStraightInTheFrame`: il gestore, chiamato su un giocatore finto girato di 180 gradi, seduto in una barca e lontano dal telaio, lo lascia a terra, al posto e dritto;
- `enterClickDoesNotSwing`: `CONSUME` sui due lati, accettato e rifiutato; gli altri clic restano `SUCCESS`;
- i casi nuovi di `Handouts` e di `PortalArrival` elencati nel design exoframe pesante §13; `fullInventoryOverflowStaysOnTheGround` non cambia.

**Nel client vero.** Uno scatto dopo il clic prende un istante a caso (T2): serve un filmato. `client_shot.sh` prende il passo `@filma <nome> <secondi>` (lo schermo virtuale a 30 fotogrammi al secondo, senza perdita, con `ffmpeg`, chiesto solo a chi usa il passo), e uno script nuovo misura fotogramma per fotogramma i pixel della tuta e il centro della finestra della cella, che oggi finisce 23 pixel a sinistra (G6). **Il cancello degli strumenti: sul codice di oggi il controllo deve essere rosso**, cioè trovare il fotogramma vuoto e la tuta storta.

- `m4e_shots.sh`, nuova: gli ingressi e l'uscita filmati dei due telai, l'ingresso da una barca, l'ingresso e R in prima persona. Con la 4e-2 si aggiungono le pose ferme a 0, 33, 66 e 100.
- Si rifanno le sequenze che il pezzo tocca. Con la 4e-1 `m3b` (l'unica che entra davvero, con i suoi riferimenti nuovi), `m3c` (il tasto R), `m3d` (il braccio) e `m4p1` (il pesante). Con la 4e-2 cambia la strada del disegno, quindi tutte quelle che mostrano la tuta, e **prima di toccare il renderer si archiviano gli scatti del codice di prima**: per i due Fabric nel repository non ci sono (T24), e dopo non si possono più fare.
- Il server dedicato vero sulle quattro varianti, per tutti e due i pezzi.

**Resta alla checklist**, `docs/test-in-gioco/m4e-animazioni.md`: due giocatori veri su una rete vera; la fluidità; i suoni; le mani viste da chi gioca; altre mod che disegnano il corpo o la prima persona.

### 23.8 Rischi e cancelli

- **Quello che vede un altro giocatore** nel cloud non lo guarda nessuno finché non c'è la 4e-2: la 4e-1 lo prova con i test in mondo sul gestore e sui pacchetti, e con la checklist. I giocatori finti visti dal client (S8) non li ha mai provati nessuno.
- **L'ordine dei pacchetti** fra quelli del gioco e il nostro, sulle quattro varianti, è dedotto. Il gestore dà lo stesso risultato in qualunque ordine; lo guardano i filmati.
- **Che le mani escano dallo schermo** è un conto: il gioco le abbassa di circa 210-320 pixel, ne servono 203 oggi e 168 nel pesante.
- **L'eredità delle ossa** è il rischio della 4e-2: la guardano S2, S5, S6 e un JUnit.
- **Il renderer si riapre** appena approvato, per meno di un secondo di movimento: è il motivo per cui la 4e-2 aspetta il sì.
- **Con la B del telaio di oggi**, chi si apre con la testa molto girata entra con uno spigolo dell'elmo nello spallaccio, al più 4,4 pixel del modello: si dichiara, non si corregge prima di averlo visto.

### 23.9 Che cosa decide il proprietario

Il 25 dicembre 2026 alle 11:35 UTC ha ricevuto le anteprime dell'ingresso animato: due video e due fotogrammi, per ciascun telaio la versione sobria (A, 0,6 secondi) e la ricca (B, 0,9). Il silenzio non vale come sì (la regola del 19 novembre sulla grafica).

| Domanda | Consiglio | Intanto |
|---|---|---|
| Telaio di oggi A o B, pesante A o B | B per tutti e due: oggi la A mostra solo una fascia scura sotto l'elmo; nel pesante le braccia a 15 gradi da lontano quasi non si leggono, a 25 sì | la 4e-2 non comincia |
| Si muove anche l'uscita? | dopo, se avanza tempo | no |

**Da dirgli** con la 4e-1: all'ingresso e nei due secondi di R le mani scendono. **Già detto** con le anteprime: in prima persona la propria apertura non si vede; il pilota del pesante non si vede mai; lo spigolo dell'elmo nella B di oggi.

### 23.10 Fuori da questa parte

- Il blocco dei comandi durante l'ingresso (AUD-03): vorrebbe un mixin su `KeyboardInput`, e nessun documento lo decide.
- La cella che esce ed entra nel cambio (C-09): è fatta di cubi dentro `frameBody`, non è un osso, e vorrebbe una geometria nuova.
- Il pilota del pesante visibile mentre entra: come sopra.
- Il telaio che all'uscita prende la direzione dello sguardo e non quella del corpo: chi esce guardando di lato vede la tuta girarsi di colpo. Il server non sa come il client ha girato il corpo.
- `SuitTick` e il portale che scatta appena lo si tocca (§23.3).
