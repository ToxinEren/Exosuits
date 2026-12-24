# Ultima revisione, prima metà: il codice e gli strumenti (wf_0f4c0721-cef, testa 84c7dfc)

## insieme: yes

Letta come una modifica sola la parte regge: luci, corporatura, fasce del clic, moltiplicatori e ricerca dei telai hanno ciascuno una regola unica, e nessun percorso di produzione la perde. Nessun sospetto è sopravvissuto alla verifica, fatta leggendo il codice e il bytecode senza lanciare prove; restano solo limiti già scritti, e il sì vale per il codice di questa lente, con le quarantotto corse ancora in corso.

**Minori rimandati**

- 1: can stay — Conta solo con una terza corporatura: lo switch esaustivo nella scrittura del bit (StationViewCodec.java:156) ferma la compilazione, e §13 nomina già il ternario e il test.
- 2: can stay — La premessa segue dai numeri: il gioco cerca da 4 blocchi sotto il riquadro, cioè 0,9 sopra il confine, e il pesante ha i piedi 0,02 sotto; il test resta rosso se la ricerca si allarga di 0,9 o meno.
- 3: can stay — È solo lunghezza (oggi 1696 righe): nessun effetto su chi gioca o su che cosa provano i test.
- 4: can stay — I tre testi oggi sono veri e uguali ai dati di FrameBuild.java:25 e :31; i valori li tiene fermi ClickZonesTest.
- 16: obsolete — SuitFov.forBuild (SuitFov.java:61) è una funzione pura e SuitFovTest prova torso del pesante, torso di oggi e nessun torso.
- 17: can stay — Il limite è scritto in §13 e nella testata di m4p1_shots.sh; la scelta senza torso la tiene ferma SuitFovTest.

**Lasciato cadere**

- Ruling di final-review-rulings.md: riletti tutti, nessuno che deciderei in altro modo e nessuna prova nuova contro.
- README.md:35 dice 315 test e il codice ne registra 316: è già nell'elenco dell'ultima metà del Task 10b, e la lente dei documenti lo esclude.
- Con energy.emptySpeedMultiplier a 0 o frame.baseSpeedPenalty a 1 il pesante si ferma e la visuale resta quella stretta del gioco: caso scritto in §12.7 (1 + a non positivo) e provato da SuitFovTest.
- Un tipo sbagliato nella sezione heavy riporta tutta la config ai predefiniti, con un WARN: è la regola di ogni sezione dalla 3c, scritta nel README.
- Con heavy.protectionMultiplier a 1 il pesante ha comunque il tetto di 30 punti: scritto in ExoframesConfig e in §12.1.
- Con heavy.protectionMultiplier sotto 1 la riga 'Protects more' del suggerimento è falsa: lo vuole apposta chi scrive quel numero, e i moltiplicatori non arrivano al client.
- frame.baseSpeedPenalty a 1 ferma tutti e due i telai: valore legale, come su main.
- Entrare a 0 RE camminando dentro il riquadro di un telaio: deciso in §12.14, chi lo fa si muove appena e non guadagna nulla.
- Da dentro il riquadro, un primo pezzo che non diventa un oggetto fermerebbe lo smontaggio degli altri: ci si arriva solo con dati messi a mano.
- Client con il jar di main su un server nuovo: luci sempre accese, telaio di oggi nell'anteprima della stazione, visuale stretta. Solo estetica, nessun errore, e la versione dei due jar è la stessa (0.1.0) già da prima.
- Punto colpito NaN, negativo o enorme: finisce in una delle tre fasce e fa ciò che farebbe un clic normale.
- Membri usati solo dai test (FrameRules.protectionPointsFor, FrameBuild.crouchingHeight, SuitSize.CULLING_MARGIN, SuitTick.hasRecord) e il parametro record inutile di FrameInteractions.enter: c'erano già su main, nessun effetto.
- Costruttori corti di StationView, SuitView e SuitSummary: nessun uso di produzione perde la corporatura o le luci.
- FrameSight, prima regola, con un pesante che ha i piedi più di 4 blocchi sotto gli occhi in un'altra sezione: può non trovarlo, ma la seconda regola lo trova, stesso risultato.
- FrameRemoval interrotta a metà lascerebbe l'aspetto vecchio: il registro in sola lettura rifiuta già il primo passo, e il caso c'era prima.

**Controllato, giusto**

- Luci, una regola sola: accese se la cella c'è e non è vuota (compat/SuitSummary.java:58), stessa condizione nell'anteprima della stazione (client/StationLayout.java:427); la chiave unlit si scrive solo a luci spente e manca = accese (compat/impl/SuitSummaryTags.java:59, :75-76).
- Le luci arrivano fino al disegno senza perdersi: SuitView.java:64 le copia, :45 le tiene quando cambia corporatura, SuitRendererImpl.java:255 le usa.
- Ogni cambio di un telaio piazzato rifà il suo aspetto: FrameFitting.java:187, StationActions.java:195, RepairKitItem.java:164; sulla tuta indossata lo riallinea SlotGuard.java:105-130 a ogni tick.
- Entità: riassunto giusto alla nascita (FramePlacement.java:145), alla rilettura dal disco solo sul thread del server (ExoframeEntity.java:218-220) e al primo tick (:135).
- framesTouching (FramePlacement.java:87-90) è l'unica ricerca per piazzare (:64), uscire (FrameEntry.java:214) e fare il passo fuori (:463); il filtro sul riquadro vero toglie i falsi vicini.
- Fasce del clic: i numeri stanno solo in FrameBuild.java:25 e :31, li usa solo ClickZones.bandNearestFirst (ClickZones.java:44), chiamata solo da FrameInteractions.java:239; la stazione non passa di lì.
- Smontare da dentro (FrameInteractions.java:257) viene dopo permesso, armatura stivata, fascia e cella; da fuori nulla cambia.
- I test delle fasce provano ancora le fasce dopo l'8e: il giocatore sta a 4 blocchi dal pesante (HeavyFrameGameTests.java:747-775), quindi non scatta la regola di chi è dentro.
- Telaio indossato senza cella, raggiungibile in sopravvivenza dall'8c: gestito in FrameRules.java:177, :215, :289, SuitTick.java:188, CellSwap.java:82-83, client/HudModel.java:133-138.
- I tre moltiplicatori si leggono in un posto ciascuno (FrameRules.java:249, :261, :273), solo sul server; nessun numero a schermo dipende da loro.
- Config: sopra 0 e al più 10, il resto (zero, negativo, NaN, infinito, enorme) torna a 3,0 (ConfigValidation.java:212-220 e :345-361); sezione assente in silenzio; il file non si riscrive (ConfigFile.java:66-95).
- Contatore: con la config al massimo i milliRE di un tick stanno nel long e il resto in un int (core/energy/EnergyMeter.java:19-27); salto e usi al più 10 milioni di RE.
- Ritorno al jar di main: il formato del registro non è fra i 69 file della parte; il lettore di main ignora la chiave unlit, il bit 6 della vista (StationViewCodec.java:59) e la sezione heavy.
- Ricette del pesante e della stazione e sblocco presenti nelle due disposizioni (recipes con item, recipe con id), uguali a tools/gen_data.py:37-61; modello e texture dell'icona ci sono.
- Lingua: un file solo, 146 chiavi, nessuna doppia e nessuna inutilizzata; le due righe nuove del suggerimento sono in ExoframeItem.java:69-71; scheda creativa in ModCreativeTabs.java:32.
- Mixin della visuale (AbstractClientPlayerFovMixin.java:22): bersaglio giusto nei quattro jar di produzione e terza scrittura del primo float nei quattro jar del gioco, letti con javap.
- Costi: nessun lavoro nuovo a ogni tick sul server; la ricerca allargata gira solo a un clic o a un'uscita, la lettura del registro una volta per entità caricata; AimLog si registra solo con la proprietà di sviluppo (client/AimLog.java:64).
- Client ostile: morti e spettatori fuori (FrameInteractions.java:140), permesso prima di ogni azione (:108), occhi nel riquadro calcolati dal server (FrameEntry.java:403).
- Javadoc e testi toccati da più task riletti contro il codice finale: nessuna frase falsa; il paragrafo della config e quello del pesante nel README combaciano.
- Conti nel sorgente alla testa: 316 test in mondo registrati, 502 metodi di test JUnit.

**Non controllabile leggendo**

- Client con il jar di main su un server nuovo, e il contrario: solo letto. Lo chiude aprire la stazione con un pesante sopra da un client vecchio e guardare che non ci siano errori.
- Mondo, registro e config scritti dal jar di main, aperti con quello nuovo e poi di nuovo con quello di main: solo letti. Lo chiude un giro vero con i due jar sullo stesso mondo.
- Costo con cinquanta giocatori e mille telai piazzati: stimato dal codice, non misurato. Lo chiude un profilo del tick del server con mille telai in chunk caricati.

## nuovo: yes

Le due correzioni reggono anche in sequenza, con un secondo giocatore e in tutto ciò che legge la cella a valle: nessun sospetto è sopravvissuto al tentativo di smentirlo. I tre minori rimandati possono restare, perché il limite di ciascuno è ora scritto in docs/compat.md con il rimedio nel §13.

**Minori rimandati**

- 24: can stay — Vuole insieme la tuta, un cambio di dimensione, il contatto di lato e un ostacolo alto proprio 2 o 3: si finisce sopra e si scende, senza danni. Correggerlo riapre src/ e rifà le quarantotto corse. Il limite è ora in docs/compat.md:472 (commit cd1ae70), con il rimedio nel §13 del design.
- 25: can stay — Con il gioco da solo quasi non succede (portale dell'End di 1.20.1 che scatta dentro un pacchetto di movimento); il rimedio è un mixin nuovo su una classe del server per quattro varianti. Il limite è ora in docs/compat.md:477, con il rimedio nel §13.
- 26: can stay — C'era prima della parte e non perde nulla: conta solo per chi, con la tuta addosso, sta sopra un telaio uguale in un pozzo largo uno con meno di otto posti liberi, e buttando i pezzi con Q ne esce. È scritto in docs/compat.md:471 e nella checklist, riga 34.

**Lasciato cadere**

- Due telai uno dentro l'altro dopo una morte: deciso, la morte non si rifiuta (frame/FrameEntry.java:239); ora da dentro si smontano uno alla volta.
- Il pesante addosso sopra un telaio di oggi, in un pozzo largo uno: lo smontaggio da dentro non vale, perché gli occhi (3,49 accovacciato) stanno sopra il riquadro alto 2,97. Ma da lì la mira prende le pareti e si scava di lato, quindi non si resta chiusi.
- Il clic destro tenuto, anche da dentro il riquadro: lasciato com'è in §12.14, è la domanda 13 di m3c-giocarci.md.
- Un estraneo che cammina dentro un telaio sbloccato e lo indossa a secco: accettato in §12.14, e poteva già smontarlo e prenderselo.
- Il telaio bloccato di un altro in un pozzo: limite dichiarato, docs/compat.md:466.
- Il rifiuto "non c'è posto" in una nicchia bassa: ruling già preso; ora da dentro si smonta tutto finché torna oggetto, quindi se ne esce.
- V premuto fra il cambio di dimensione e il tick che porta sul pavimento: è un tick solo, e con la schermata di caricamento aperta il tasto non conta (client/ExitKey).
- Cambio di dimensione alle stesse coordinate, o verso un chunk non ancora caricato: chi arriva non si solleva, come deciso in §12.14.
- /data merge con l'UUID di un altro telaio, o /tp dell'entità in un'altra dimensione: solo un operatore; dura un tick, poi l'entità si elimina o si riallinea come prima.
- Un'altra mod che legge le entità fuori dal thread del server: la guardia salta la lettura e resta il comportamento di prima, telaio nudo fino al primo tick.
- Un pezzo di un livello senza oggetto renderebbe muto ogni clic da dentro: oggi non si raggiunge, perché si monta solo da un oggetto, e il comando di debug usa solo il Rottame.

**Controllato, giusto**

- frame/FrameEntry.java:143, 378, 403 e frame/FrameInteractions.java:257: V a 0 RE nel pozzo, rientro, smontaggio dell'altro telaio, di nuovo V. Ogni passo rilegge il registro e il telaio sta sempre in una sola delle due raccolte. Nel client vero su 1.21.1-neoforge e 1.20.1-forge i passi 27 e 28 sono tutti OK (task-10a-prove, esiti-due.txt).
- frame/FrameEntry.java:239 e frame/SuitTick.java:142-154, 289: morte, rinascita e uscita dal gioco in quello stato. Il record del tick segue l'oggetto giocatore e riparte da zero, il telaio indossato segue l'UUID.
- frame/SuitTick.java:150-177: un portale subito dopo il rientro. Il record nasce in PLAYER_PRE, in testa a Player.tick sulle quattro varianti [javap: offset 1 su Forge e NeoForge, HEAD nei due jar Fabric di Architectury], prima del codice del portale in baseTick.
- frame/PortalArrival.java:36-52: la connessione fa resetPosition, doTick e poi absMoveTo sull'ultimo posto annotato [javap, 1.20.1-forge e 1.21.1-neoforge], quindi la riga 47 serve e basta.
- frame/SuitTick.java:168: un teletrasporto da blocco comandi nella stessa dimensione, a carponi, non passa da settle; la posa la sceglie il gioco nello stesso tick.
- frame/FrameInteractions.java:102-111 e frame/FrameEntry.java:126-160: due giocatori attorno allo stesso telaio. Chi arriva secondo trova il record che non è più piazzato e non succede nulla; bloccarlo, raccoglierlo o lavorarci alla stazione passa dallo stesso registro, sul thread del server.
- frame/FrameInteractions.java:210: unico chiamante di FrameEntry.enter fuori dai test.
- core/frame/FrameRules.java:177, 215, 289 e frame/SuitTick.java:188: consumo, salto e stato dell'energia reggono la cella che manca, senza accumulare un debito nel contatore.
- client/HudModel.java:133, compat/impl/FrameStateCodec.java:73, frame/DebugEnergy.java:50 e command/ExoframeCommand.java:275: HUD, pacchetto e comandi trattano la cella assente. Negli scatti si leggono "No cell" e "Energy empty".
- frame/CellSwap.java:83, 99, 107: con R e nessuna cella installata entra quella nuova e non si restituisce nulla; nessuna cella persa o doppia.
- frame/SuitTick.java:203-207 e frame/SlotGuard.java:105-121: al rientro a secco il messaggio arriva una volta, senza suono; le luci tornano al tick dopo il cambio di cella.
- client/SuitFov.java:44-86 e mixin/client/AbstractClientPlayerFovMixin.java:22: il terzo STORE è il passo della velocità nei quattro jar. Volo, corsa, pozioni, arco, cannocchiale ed evento dei loader restano del gioco; velocità di cammino zero, NaN e infinito li rimette a 1 il gioco subito dopo; con "Effetti di campo visivo" a 0 % il valore resta 1.
- entity/ExoframeEntity.java:217-221: nei quattro jar l'UUID si legge prima dei dati propri, i chunk rileggono le entità sul thread del server e i modelli di struttura tolgono l'UUID [javap]. Senza record l'entità resta nuda; con il record in un'altra dimensione il primo tick la elimina (righe 123-136).
- gametest/ExoframeGameTests.java:1121, 1842, 3081, 3171: ogni test afferma la premessa e il caso contrario, può fallire per il difetto che nomina e toglie i telai alla fine.
- gametest/HeavyFrameGameTests.java:1093, 1190: il livello del giocatore si ripristina in finally e il telaio si toglie in cleanUp; al test dopo non resta nulla.
- src/ e i file di Gradle sono identici fra 84c7dfc e la testa di adesso (2955447): i commit arrivati nel frattempo toccano solo documenti.

**Non controllabile leggendo**

- Rientro e smontaggio da dentro nel client vero sulle due varianti Fabric: il codice è comune e i test in mondo ci girano, ma le corse della checklist sono su 1.21.1-neoforge e 1.20.1-forge. Lo chiude rifare i passi 27 e 28 su 1.20.1-fabric.
- Due client veri attorno allo stesso telaio: solo letto nel codice. Lo chiude una prova su un server dedicato, con uno dentro il riquadro in fondo a un pozzo mentre l'altro lo indossa, lo smonta e lo apre alla stazione.
- Il tasto R subito dopo un rientro senza cella: letto nel codice e provato per pezzi (CellSwapRuleTest copre la scelta senza cella installata), mai in fila. Lo chiude, al passo 27 dopo "No cell", tenere R con una cella carica nell'inventario e guardare HUD e luci.

## strumenti: with fixes

Le corse in corso restano valide e non vanno rifatte: non ho trovato un modo in cui una sequenza dica OK con un controllo non valutato, e i quattro rilievi sono minori, tutti già su main. Prima dell'unione serve il testo del rimandato 11, che il Task 9 riscrive già; le altre correzioni sono di poche righe e vanno fatte a corse finite, perché bash legge gli script mentre girano.

### strumenti-1 — Dopo l'ultimo comando nessuno guarda più il server: se muore durante i tre scatti finali, o sbaglia a salvare il mondo, l'esecuzione esce con 0 e log-check.txt vuoto

- Dove: `tools/client/client_shot.sh:782`; minor, before_this_piece, varianti: strumento, tutte e quattro, fiducia high
- Scenario: (a) Un errore del mod nel salvare (per esempio "Could not save the frame registry", o un'eccezione nello scrivere un telaio) esce solo alla chiusura, dopo il controllo dei log: in un'esecuzione di pochi minuti è la prima volta che il registro va su disco. La sequenza dice OK, e se ne accorge solo chi gioca, al riavvio del mondo. (b) Il server viene ucciso (memoria finita) dopo l'ultimo comando: back, front e quarter si salvano lo stesso e l'uscita è 0. Vale per tutte le esecuzioni, 25 per variante.
- Prova: client_shot.sh:782 chiama check_log.py sui due log di Gradle, :793 esce con 0, e solo allora cleanup (:479-525) manda stop, TERM e copia i log: dopo nessuno li rilegge. alive (:648-653) guarda $cpid e due righe del log, mai $spid. Alla chiusura il gioco fa saveAll, removeAll, "Saving worlds" e saveAllChunks (bytecode di MinecraftServer.stopServer, 1.21.1-neoforge); il mod salva all'uscita del giocatore (compat/impl/FrameStateAccessImpl.java:353-354) e scrive il suo ERROR in FrameStateSavedData.java:510. Provato con client_shot.sh vero e programmi finti, il banco del Task 8d: una riga ERROR del mod alla chiusura dà uscita 0 e log-check.txt vuoto, mentre check_log.py rifatto dopo sullo stesso log la segnala; un server che esce all'inizio degli scatti finali dà uscita 0 con i tre scatti salvati. A mano non si recupera tutto: dei 318 server.log di corse nel client rimasti, nessuno arriva a "All dimensions are saved", perché il TERM subito dopo stop taglia il log; i 13 latest.log dei server dedicati del Task 9 ci arrivano tutti. README.md:344 ("Uno scatto non si salva se ... il giocatore ha lasciato il server") nel caso (b) è falso, e "Cosa non copre" non nomina la chiusura.
- Provato a smentire: Il salvataggio automatico è ogni 5 minuti e l'esecuzione più lunga di corse-2 dura 242 s, quindi non arriva prima. Un crash del server che passa dal codice del mod, prima dell'ultimo scatto, si vede: alive o check_log.py lo prendono. Il Minor 3 della revisione degli strumenti riguardava un'altra cosa (il codice di uscita di check_log.py e il server.log che manca in m3c). È minore perché i server dedicati del Task 9 salvano e rileggono i due telai piazzati sulle quattro varianti con il log intero, e i test in mondo coprono la scrittura; resta fuori solo la tuta addosso a un giocatore.
- Rimedio: A corse finite (bash legge lo script mentre gira), una riga prima di :782: `checked "save-all flush" || fail "dopo gli scatti il server non risponde o non riesce a salvare il mondo"`. Il comando torna 1 se riesce e lancia se no (bytecode di SaveAllCommand.saveAll, 1.20.1 e 1.21.1), e finisce prima del controllo dei log. Provata su una copia con gli stessi programmi finti: log puliti 0, errore nel salvare 1, server morto 1. In "Cosa non copre" una riga: l'uscita del giocatore e l'arresto non li guarda nessuno. La prova che la tiene: gli stessi due casi, errore nel salvare e server fermo.
- **Secondo lettore: confirmed, minor, prima di main: no.** Il fatto di fondo è vero, il caso (b) è più stretto di come è scritto. Catena: client_shot.sh:782 legge i log, :793 esce con 0, e solo allora cleanup (:479-526) manda stop e TERM; dopo nessuno li rilegge. alive (:648-653) guarda $cpid e due righe del log, mai $spid.
(a) Confermato leggendo, su tutte e quattro. Il registro va su disco solo con il salvataggio del gioco o all'uscita del giocatore (FrameStateSavedData.java:445-466, FrameStateAccessImpl.java:353-357). Nessuna sequenza lancia save-all; il salvataggio automatico arriva a 300 s e l'esecuzione più lunga del Task 9 ne dura 254. Un errore lì non ferma nulla: saveTo (:504-518) non lancia, scrive solo un ERROR. Dei 783 server.log non vuoti rimasti nella cartella di lavoro nessuno arriva a "All dimensions are saved". In più, nelle 25 corse finite di 1.21.1-neoforge le righe della chiusura in gradle-server.log non ci sono proprio, perché il TERM ferma prima il client di Gradle: rifare check_log.py su quel log, come nel banco finto, nella realtà non troverebbe nulla.
(b) A conti fatti vale solo su 1.21.1, dove la schermata di disconnessione ha il panorama sfocato, con molti colori. Su 1.20.1 la ferma la guardia dei 64 colori (:660): sfondo di terra 7 colori, bottone 49, testo 2, 58 in tutto (texture e bytecode), quindi uscita 1. Il banco finto non lo vedeva perché il suo import copia sempre uno scatto buono. check_log.py non nota il server ucciso (provato: 0 righe).
Nessuna decisione scritta vuole la chiusura fuori dai controlli. Resta minore: scrittura e rilettura le coprono i server dedicati del Task 9, con il log intero, e registryFileIsReadBack. I log delle 25 corse finite, ricontrollati, sono puliti fin dove arrivano.
- Sul rimedio: Giusto e piccolo, ma incompleto in due punti.
1) Gara di tempi. Se il registro non si salva, save-all flush risponde lo stesso di sì, perché saveTo non lancia: l'unico segno è la riga ERROR, che deve arrivare in gradle-server.log prima che check_log.py lo legga. Misurato sulle corse in corso: la riga ci mette di solito 62-68 ms, fino a 110. La seconda chiamata RCON di checked (mediana 54 ms, minimo 24) e l'avvio di check_log.py (circa 20) lasciano un margine dello stesso ordine: a volte si perderebbe. Serve "sleep 1" fra le due righe. La prova del primo lettore non lo mostra perché il suo RCON finto aspetta un secondo.
2) Nel caso (b) l'uscita diventa 1, ma i tre scatti sbagliati restano nella cartella e README.md:344 resta falso. Meglio aggiungere in alive la riga che c'è già a :614: kill -0 "$spid" 2>/dev/null || fail "il server si e' fermato prima di $1 ...". Provata sulle funzioni vere con programmi finti: si ferma al primo scatto e non ne salva nessuno.
Che cosa può rompere: nulla negli scatti, il comando viene dopo. Sui server dedicati save-all flush ha preso meno di un secondo (limite RCON 15 s) e non ha dato avvisi fuori elenco. Va fatto a corse finite e provato con un'esecuzione vera per versione del gioco, perché save-all non è mai passato da checked. La riga in "Cosa non copre" (uscita del giocatore e arresto) non costa nulla: può entrare nell'ondata anche da sola.

### strumenti-2 — Con EXO_SHOT_STEPS_ONLY=true rimasta nell'ambiente, m3a, m3b, m3c_rules e m3c2 dicono OK ed escono con 0 senza avviare nulla

- Dove: `tools/client/m3b_shots.sh:50`; minor, before_this_piece, varianti: strumento, fiducia high
- Scenario: Chi prova i passi di una sequenza come dice README.md:87 ed esporta la variabile, poi lancia le sequenze nello stesso terminale: quattro su dodici stampano "OK <variante>: scatti in <cartella>" (m3a otto righe OK) in 0 secondi. Se la cartella ha già gli scatti di una corsa di prima, restano lì e sembrano nuovi, perché client_shot.sh esce prima di toglierli (:380-383). Chi legge solo il codice di uscita, come esiti.txt, le conta per buone.
- Prova: client_shot.sh:281-284 esce con 0 prima di ogni controllo dell'ambiente. Le dodici sequenze lanciate con la variabile e senza EULA: m3a, m3b, m3c_rules e m3c2 escono con 0; m3c e le sette che misurano escono con 1. Le altre variabili EXO_SHOT_* che cambierebbero l'esito le sequenze le tolgono già (m3a:26-33, m3b:43-50, m3c:52-59, m3c_rules:77-80, m3c2:39-46); questa no.
- Provato a smentire: m3c si salva con la guardia del Task 8d su server.log, le sette con gli scatti che mancano. La riga della variabile nel README (328) non parla delle sequenze. Le corse in corso non c'entrano: in diario.txt ogni sequenza dura minuti.
- Rimedio: Aggiungere EXO_SHOT_STEPS_ONLY all'unset che c'è già nelle cinque sequenze senza controlli. Prova: lo stesso giro delle dodici senza EULA deve dare 2 in quelle cinque.
- **Secondo lettore: confirmed, minor, prima di main: no.** Rifatto: le dodici sequenze vere, lanciate con la variabile e senza EULA (non parte nulla). m3a, m3b, m3c_rules e m3c2 escono con 0 e finiscono con OK (m3a con otto righe "OK ... (0 s)"); m3c e le sette che misurano escono con 1. Un back.png vecchio messo prima nella cartella è ancora lì dopo l'OK, perché client_shot.sh:281-284 esce prima di togliere i file (:380-383). Nessuna guardia e nessuna decisione lo copre: le altre variabili ereditate le sequenze le tolgono apposta, con la ragione nel commento (m3b_shots.sh:42-50), questa no.
Attenuanti: sopra l'OK esce "OK passi: N", la durata è 0 s, e la variabile deve essere rimasta esportata. Le corse in corso non c'entrano: durano minuti.
- Sul rimedio: Giusto, completo e piccolo. Provato su una copia: con EXO_SHOT_STEPS_ONLY nell'unset le cinque escono con 2 senza EULA. Le sette che misurano non ne hanno bisogno: gli scatti che mancano danno già FAIL.
Che cosa può rompere: chi usasse apposta la variabile davanti a una sequenza intera per controllarne i passi, con l'EULA accettata, farebbe partire il gioco. Non ho trovato nessun uso così, né nel repository né nelle note: la variabile si usa solo con client_shot.sh e con script di prova a parte. Conviene allungare di mezza riga il commento sopra l'unset e dire a README.md:328 che quelle sequenze la tolgono. Non tocca ciò che le corse fatte hanno provato: può entrare nell'ondata, a corse finite, ma non è una condizione per main.

### strumenti-3 — Se la build fallisce, nella cartella finisce il server.log della corsa di prima, e il README dice il contrario

- Dove: `tools/client/client_shot.sh:523`; minor, before_this_piece, varianti: strumento e documento, fiducia high
- Scenario: Chi cambia il codice e sbaglia una riga ha una build che non compila: uscita 1, giusta. Ma server.log nella cartella è quello, intero e senza errori, dell'ultima corsa su quella variante; su Fabric le righe hanno solo l'ora, quindi nulla dice che è vecchio. Chi cerca la ragione nel log sbagliato perde tempo. Lo stesso per client.log se il client non parte.
- Prova: spid e cpid valgono dal lancio di Gradle (:595, :602), non da quando il gioco parte, e cleanup copia latest.log se sono impostati (:523-524). All'inizio lo script toglie il mondo e i file di config (:389-401), non i due latest.log. README.md:60 dice "li copia solo se in questa esecuzione server e client sono partiti", e il commento a :522 "non quelli rimasti da una precedente". Provato con programmi finti: build fallita, uscita 1, server.log uguale al latest.log di prima.
- Provato a smentire: L'esito resta giusto e il messaggio di errore rimanda a gradle-server.log, che è di questa esecuzione. Nessun OK dipende da questi log: m3c e m4p1, se client_shot.sh è fallito, dicono FAIL comunque.
- Rimedio: Accanto a :389, `rm -f "$sdir/logs/latest.log" "$cdir/logs/latest.log"`: così il README torna vero. Prova: lo stesso caso finto, dove server.log non deve esserci.
- **Secondo lettore: confirmed, minor, prima di main: no.** Rifatto con la vera cleanup estratta dal file e programmi finti: build fallita, uscita 1, e nella cartella server.log è il latest.log della corsa di prima. spid e cpid valgono dal lancio di Gradle (client_shot.sh:595 e :602), le copie (:523-524) guardano solo quelli, e all'inizio si tolgono il mondo e i file di config (:389-392), mai logs/latest.log. Sono quindi falsi il commento a :522 ("non quelli rimasti da una precedente") e README.md:60 ("solo se in questa esecuzione server e client sono partiti").
Il danno è piccolo: l'uscita è giusta, wait_for stampa la coda di gradle-server.log e rimanda a quello, e nessun OK dipende da questi log. Le righe hanno solo l'ora su Fabric e anche su 1.21.1-neoforge; la data c'è su 1.20.1-forge.
- Sul rimedio: Giusto, completo e piccolo: con quel rm -f, sulla stessa prova, server.log non c'è più, e README e commento tornano veri. Il posto va bene: accanto a :389 si è già dopo il lucchetto (:377), quindi non si toglie il log di un'altra esecuzione. C'è un precedente: lo script dei server dedicati del Task 9 (task-9-prove/server.sh:152) fa lo stesso, con la stessa ragione.
Unico effetto: all'avvio il gioco non archivia più il latest.log di prima in logs/*.log.gz. Nessuno script li legge, e una copia è già nella cartella di quella corsa. Non tocca ciò che le corse fatte hanno provato: può entrare nell'ondata, a corse finite, ma non è una condizione per main.

### strumenti-4 — La testata di m3c2_shots.sh dice "sette ricette della mod": sono dieci

- Dove: `tools/client/m3c2_shots.sh:13`; minor, before_this_piece, varianti: documento, fiducia high
- Scenario: Chi legge la testata per sapere che cosa prova la sequenza crede che provi tutte le ricette della mod. Quelle della stazione, del kit e del pesante non le prova: le prendono m4a, m4b e m4p2.
- Prova: m3c2_shots.sh:13-14 "recipe take riesce per ciascuna delle sette ricette della mod"; le sette sono alle righe 74-77. In data/redstone_exoframes/recipes ci sono dieci file (nove su main, più heavy_exoframe.json di questa parte). README.md:125 lo dice giusto: "delle sette ricette della parte 3c-2".
- Provato a smentire: Ho cercato fra le correzioni già in programma: il Task 9 non tocca questa riga, e la correzione sulle dieci ricette riguarda la checklist della tuta, non lo script.
- Rimedio: "delle sette ricette della parte 3c-2 (quelle della stazione, del kit e del pesante le provano m4a, m4b e m4p2)". È un commento: nessuna prova.
- **Secondo lettore: confirmed, minor, prima di main: sì.** m3c2_shots.sh:13-14 dice "ciascuna delle sette ricette della mod". Le ricette sono dieci per versione del gioco (nove su main, più heavy_exoframe.json di questa parte); la sequenza ne prova sette (:74-77). Le altre tre le provano m4a_shots.sh:291 (stazione), m4b_shots.sh:304 (kit) e m4p2_shots.sh:225 (pesante). README.md:125 lo dice giusto. La frase era falsa già prima di questa parte e non è fra le correzioni in programma.
Da sola non blocca nulla, e DataGameTests controlla comunque tutte e dieci le ricette. La segno da correggere prima di main solo perché è un commento falso che costa una riga e nessuna prova.
- Sul rimedio: Testo giusto ed esatto; è un commento, nessuna prova. Va fatto a corse finite, perché bash legge lo script mentre gira e anche un commento sposta le righe.
Nella stessa passata: il commento a :72, "il lingotto di rame sblocca le sette ricette", ha lo stesso equivoco (ne sblocca dieci), basta "queste sette ricette". README.md:125 nomina solo la ricetta della stazione: si può aggiungere che kit e pesante li prendono m4b_shots.sh e m4p2_shots.sh.

**Minori rimandati**

- 11: fix before merge — L'intervallo scritto (da 5263 a 8986, m4p1_shots.sh:395 e README.md:250) è già smentito: 3219 pixel nella corsa di corse-2, 4527 e 4280 in altre. Il Task 9 lo riscrive già (posti 9 e 16 di dove.md): basta che non si salti. Nessun controllo lo legge.
- 13: can stay — Un clear su un inventario vuoto fallisce e fermerebbe le corse buone; un residuo non ha da dove venire e darebbe uno stop visibile, mai un falso OK.
- 14: can stay — Che prima del lingotto la ricetta non si conosca lo afferma il test in mondo aCopperIngotUnlocksEveryRecipe (DataGameTests.java:201), per tutte e dieci.
- 15: can stay — I gradi per pixel li tiene StationLayoutTest; qui un angolo ripetuto è KO e il riquadro di ogni angolo è stampato nella riga.
- 18: can stay — Conta solo per chi rifà "solo controlli" su una cartella interrotta proprio mentre girava check_log.py; se si tocca quella riga per il primo rilievo, conviene scrivere in un file provvisorio e poi rinominarlo.
- 19: can stay — L'esito è giusto (FAIL) e la traccia sta nel file che il messaggio nomina.
- 20: can stay — Le due guardie sono provate fuori dal repo con programmi finti (Task 8d), e nelle prove di adesso reggono; una prova nel repo ha senso insieme ai casi del primo rilievo.

**Lasciato cadere**

- Chiusura forzata dopo 30 s (client_shot.sh:512-519): lascia uscita 0 e una riga su stderr. Farla fallire darebbe falsi KO con la macchina carica: basta il grep fra i comandi a mano.
- Client bloccato ma vivo durante i tre scatti finali: gli scatti sarebbero fermi e l'uscita 0. Il README dice già che OK non vuol dire immagine giusta e che ogni scatto va guardato.
- EXO_SHOT_W, EXO_SHOT_H, EXO_SHOT_SETTLE ed EXO_SHOT_USER ereditate: con un'altra misura della finestra arm_measure.sh rifiuta gli scatti, quindi KO visibile e mai un falso OK; nelle cinque senza misure cambiano solo gli scatti.
- pgrep e pkill non sono fra i programmi controllati all'avvio: senza, la chiusura si regge sull'annullamento della build di Gradle; l'esito non cambia.
- Lingua del sistema con la virgola decimale: arm_measure.sh:63 e gli awk di m4p1 che decidono (:866, :883) forzano LC_ALL=C; gli altri awk al peggio fermano un passo con un errore visibile o cambiano un testo.
- m3a_shots.sh non dice nulla se il montaggio stati-fronte.png non riesce: è una comodità per chi guarda, i quattro scatti ci sono.
- Dopo un kill -9 dello script, Xvfb e Gradle rimasti tengono porta e lucchetto: l'esecuzione dopo esce con 2 e lo dice, senza toccare il mondo dell'altra.
- Tempi delle corse più lunghi di quelli scritti nel README (m3a 662 s): macchina carica; la tabella del Task 9 li segna già come da non contare.
- Un controllo che non regge con la macchina molto carica darebbe un KO visibile, non un falso OK.

**Controllato, giusto**

- Domanda 1, numeri dichiarati e chiamate contate negli script: m3d 14 (m3d_shots.sh:349), m4a 9 (:461), m4b 9 (:459), m4c 17 (:561), m4d 11 (:376), m4p1 16 = 12 in checks + 4 in course_checks (:914-919), m4p2 6 (:391). Coincidono sulle quattro varianti: nessuna funzione dei controlli ha return, exit o un ramo che ne salta uno.
- Domanda 1: non ho trovato un modo di finire con OK con un controllo non valutato. Un errore a metà lascia il conto diverso (measure_lib.sh:144-145), una misura non riuscita diventa KO (:201), scatti o log che mancano sono un problema (measure_lib.sh:130-140, m4p1_shots.sh:915-919).
- Domanda 1, solo controlli: rifatti sulle copie delle sette cartelle di corse-2, in una cartella con uno spazio nel nome: uscita 0, 14/9/9/17/11/16/6 righe ok, uguali a quelle della corsa. Le tre --selftest passano.
- Domanda 2: un comando conta solo se execute store success vale 1 (client_shot.sh:624-633); prima di ogni scatto e passo si guarda che il client sia vivo e il giocatore dentro (:648-653).
- Domanda 2, che cosa prova l'uscita 0 di m3a: gli otto gruppi di comandi accettati, tre scatti ciascuno con almeno 64 colori, log puliti fino all'ultimo scatto. L'aspetto della tuta si vede solo a occhio.
- Domanda 2, che cosa prova l'uscita 0 di m3b, m3c, m3c_rules e m3c2: ogni execute if/unless, recipe take e clear ... 0 è tornato sul server, e i log sono puliti fino all'ultimo scatto; m3c in più nessun 'moved wrongly' in un server.log non vuoto (m3c_shots.sh:139-151). HUD, barre e avanzamenti si vedono solo a occhio.
- Domanda 5: porta e porta+10 provate prima (client_shot.sh:360-363), un lucchetto per variante (:376-377), schermo scelto da Xvfb (:542), percorsi fra virgolette, chiusura solo dei propri processi e del proprio tag (:499-521), 130 e 143 se interrotto.
- Domanda 4: i due README contro gli script (numero di controlli, scatti, passi, soglie, riquadri, variabili, nomi di file, classi e test citati): nessuna frase falsa oltre a quelle dei rilievi e a quelle che riscrive il Task 9.
- A mano, dalla radice del repository, con D=<cartella corse-3>: `sort $D/esiti.txt | uniq -c` deve dare 48 righe diverse con 0; `ls -d $D/*/*-[2-9]` mostra le sequenze rifatte, da guardare.
- A mano: `for f in $D/*-m*.log; do printf '%s ok=%s KO=%s %s\n' "$(basename $f .log)" "$(grep -c '^ok ' $f)" "$(grep -c '^KO' $f)" "$(tail -n 1 $f)"; done`: ok 14/9/9/17/11/16/6, 0 nelle altre cinque, KO 0, ultima riga OK; in m3a otto righe che cominciano con OK.
- A mano: `find $D -name log-check.txt | wc -l` deve dare 100 (25 per variante) e `find $D -name log-check.txt -size +0` niente.
- A mano: `grep -l 'non si chiudono da soli' $D/*.log` deve dare niente (una chiusura forzata non cambia l'uscita).
- A mano, i log dopo la chiusura, per ogni cartella d e variante v: `python3 -I tools/check_log.py client --variant $v $d/client.log $d/server.log` deve uscire con 0 senza righe. Vede qualcosa in più del controllo della corsa, ma non la fine del salvataggio.
- A mano: `grep -rc 'moved wrongly' --include=server.log $D | grep -v ':0$'` deve dare niente (gli script lo guardano solo in m3c e nella C di m4p1).
- A mano: `find $D -name 'gradle-*.log' -exec grep -hE '/(WARN|ERROR|FATAL)\]' {} + | sed -E 's/^.*\/(WARN|ERROR|FATAL)\]/\1/; s/[0-9]+(\.[0-9]+)?/N/g' | sort | uniq -c | sort -rn`: solo righe del gioco e dell'ambiente di sviluppo (comandi ambigui, suoni, modalità offline, moved too quickly).
- A mano: `find versions/*/run-shot-* -path '*crash-reports*' -newermt '2026-12-24 16:09'` deve dare niente.
- A mano: `grep comincia $D/diario.txt`, poi per ogni commit `git diff --stat <commit> HEAD -- src build.gradle.kts tools versions` deve essere vuoto; da 9228bf9 a 2955447 lo è.
- A mano, scatti per sequenza (corse-2; le prime sei uguali su 1.20.1-forge): m3a 25, m3b 18, m3c 10, m3c_rules 5, m3c2 6, m3d 22, m4a 19, m4b 12, m4c 33, m4d 23, m4p1 34, m4p2 16.
- Tutti i comandi a mano su esiti, log e cartelle li ho provati su corse-2 e danno il risultato atteso; le sequenze di 1.20.1-forge finite in corse-3 (m3a, m3b, m3c, m3c_rules, m3c2, m3d) sono a 0, m3d con 14 ok.

**Non controllabile leggendo**

- Il salvataggio con la tuta addosso a un giocatore, che nessuna corsa guarda: lo chiude una sola esecuzione per telaio con `save-all flush` mandato dopo aver indossato la tuta, e check_log.py sul log preso dopo la risposta 'Saved the game'.
- Gli scatti che nessuno misura: tutti quelli di m3a, m3b, m3c, m3c_rules e m3c2, i tre finali di ogni esecuzione, pesante-sulla-stazione di m4p2 e quelli nominati nei paragrafi 'OK non dice' del README. Lo chiude guardarli uno per uno, sulle quattro varianti.
- Se i tre scatti finali con il server morto passino davvero la soglia dei 64 colori nel client vero (la prova con programmi finti usa un'immagine buona): lo chiude uccidere il server dopo l'ultimo comando in un'esecuzione di prova.
- Un'altra macchina: ImageMagick 7, una distribuzione diversa, un sistema in italiano. Lo chiude una volta sola `arm_measure.sh --selftest` e `client_shot.sh --selftest` su quella macchina.
- Le corse che mancavano mentre scrivevo (tutto corse-3 dopo m3d di 1.20.1-forge): valgono i comandi a mano qui sopra.
