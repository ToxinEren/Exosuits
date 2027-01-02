# Milestone 5, prima parte: i moduli — progetto

Data: 1 gennaio 2027. Stato: **approvato dal proprietario** l'1 gennaio 2027, verso le 18:07 UTC ("Sì, un posto in più"). Ramo `m5-moduli`.

**Da dove vengono le cose.** GIOCO è il documento di gioco del 4 novembre, GEN il design generale del 12 novembre, M4 quello della stazione, HP quello del pesante. Le tre ricognizioni di oggi stanno in `ricognizioni/2027-01-01-m5-moduli/`: RS (`stazione.md`), RG (`gioco.md`), RD (`disegno.md`). I fatti sul gioco, sui loader e sul codice, con file e riga, stanno lì: qui ci sono le decisioni. Una scelta senza segno è di chi coordina, e si può correggere; **[proprietario]** è una sua decisione.

## 1. Intento

Oggi la tuta protegge, ma non fa fare nulla che non si farebbe senza. Con i moduli diventa un motivo per indossarla: si vola per qualche secondo, si atterra addosso ai nemici, si vede al buio, si colpisce più forte, si cammina più svelti. Ogni modulo si costruisce alla stazione, si monta su un pezzo con il mouse e **si vede sulla tuta**, sui due telai e per tutti i giocatori.

## 2. Che cosa ha deciso il proprietario

| Quando (1/1/2027, UTC) | Decisione |
|---|---|
| verso le 14:09 | La milestone 5 comincia dai moduli: jetpack, onda d'urto, visore notturno, lama idraulica, servomotori |
| verso le 14:25 | Si vedono montati sulla tuta tutti e cinque. Il resto della proposta era "se ti torna, rispondi solo a questa": si costruiscono alla stazione con i materiali dell'inventario; si montano e si smontano con il mouse; servomotori sempre accesi; visore con N; lama +6; jetpack tenendo Spazio in aria, quattro secondi, anche nel pesante ma più piano; onda d'urto oltre 6 blocchi, senza rompere blocchi; un'icona per modulo in alto a destra; niente menu con G per ora; due pezzi |
| verso le 14:26 | Modelli e texture li fa la sessione di design, dall'incarico `2027-01-01-m5-moduli-grafica-incarico.md` |
| verso le 18:07 | Sì a questo progetto, con i costi di §6; il telaio rinforzato dà un posto in più per i moduli su ogni pezzo (§14) |
| verso le 22:20 | La grafica dei moduli e una mano nuova per il pesante, fatte dalla sessione di design e approvate da lui. Nei suoi giri di anteprime ha voluto: il visore **integrato nell'elmo**, che cambia solo colore in verde ("lo voglio integrato e cambia solo il colore in verde"); la custodia della lama più piccola ("troppo grosso"), e quindi una lama più corta; l'onda d'urto del pesante incastrata nel vuoto del tallone; mani del pesante che si aprono e si chiudono ("le vedo errate", quelle di prima) |

Da prima, e valgono: sotto il 10 % di energia e con il pezzo rotto i moduli sono spenti; nel pesante ogni consumo è per tre; i testi della mod sono solo in inglese; la grafica entra nel gioco solo dopo il suo sì.

## 3. Obiettivi, non obiettivi, anti-obiettivi

**Obiettivi.** (1) Cinque oggetti modulo, costruiti alla stazione. (2) Montarli e toglierli dalla schermata della stazione. (3) I cinque effetti, sui due telai e sulle quattro varianti, in giocatore singolo e su server dedicato. (4) Il tasto N e le icone sullo schermo. (5) I moduli disegnati sulla tuta: indossata, piazzata, nell'anteprima della stazione, in prima persona per la lama. (6) L'effetto del telaio rinforzato (§14).

**Non obiettivi.** Gli altri cinque moduli del documento di gioco e il menu con G (M7). I pezzi dei livelli 2-5: sono la parte dopo, ma la pagina della stazione, i numeri dei pulsanti e il formato dei costi nascono già per loro. Ricette da data pack. Decalcomanie.

**Anti-obiettivi.** Nessun modulo pagato si perde o si duplica. Nessun server caccia chi usa il jetpack, e il rimedio non diventa un volo gratis per un client truccato. Nessun modulo funziona senza pagare energia. Nessun blocco si rompe. Le grafiche approvate delle due tute non cambiano di un byte.

## 4. Le strade, e quella scelta

| Questione | Strade | Scelta, e perché |
|---|---|---|
| Da dove vengono i costi | tabella nella config; un tipo di ricetta del gioco; file di dati nostri | **Config**, dietro un tipo puro (`BuildCost`). Una ricetta del gioco chiede due cuciture fra le versioni e non sa contare gli ingredienti; il tipo puro lascia aperta la strada dei dati (RS §3) |
| Dove si costruisce, nella schermata | A: una pagina "Craft" nel pannello del pezzo; B: al posto dei preset; C: una seconda schermata | **A**. Non aspetta disegni nuovi, non sposta nulla di approvato, e servirà anche ai pezzi dei livelli 2-5 (RS §2) |
| Come si vede al buio | effetto dato dal server; effetto locale sul client; mixin nella luce; gamma | **Effetto locale**. Quello del server rovina una pozione vera; un mixin nella luce probabilmente non lo vedono gli shader (RG §3) |
| La lama | attributo del gioco; evento del danno | **Attributo**: carica, critici, striscio e armi funzionano come sempre, sulle quattro varianti con lo stesso codice (RG §4) |
| Il volo | spinge il client e il server rifà la stessa spinta; effetto Levitazione; velocità mandate dal server | **La prima**: le altre si sentono male appena c'è ritardo (RG §5.2) |
| Il disegno | un secondo renderer chiamato dopo quello della tuta; uno strato dentro quello di oggi; le ossa dei moduli fuse nei file della tuta | **Il secondo renderer**. Uno strato con un'altra geometria non prende la posa della tuta; fondere i file cambia la grafica approvata. Se si rompe, la tuta è già disegnata (RD §2) |

## 5. Le regole comuni

**5.1 I posti.** Un pezzo ha i posti di base (elmo 1, torso 2, braccio 1, gamba 1), più quelli del suo livello, più uno se il telaio è rinforzato (§14). **Un modulo oltre i posti resta montato e spento**, e si può togliere: succede con una config cambiata, o con un pezzo spostato da un telaio rinforzato a uno normale.

**5.2 Il server non butta più nulla.** Oggi al caricamento scarta i moduli che la sua config non ammette (`FrameStateCodec`, RS §5). Da quando un modulo è un oggetto pagato si tengono tutti, come fa già il client; per le regole decide 5.1.

**5.3 Le gambe vanno in coppia.** Onda d'urto e servomotori vogliono un modulo per gamba, e con una gamba sola, o una rotta, non vanno. Per l'onda d'urto è già così; per i servomotori oggi ne basta uno e il secondo non serve a nulla: chi ne costruisce due ne butterebbe uno, e la grafica li disegna su tutte e due.

**5.4 Chi decide.** Solo il server. Calcola due insiemi, i moduli **accesi** adesso (`FrameEffects.enabledModules`) e quelli **usabili** adesso (`canActivate`), e li manda al client con lo stato del telaio. Il client non valuta mai le regole con la sua config.

**5.5 Che cosa viaggia**

| Che cosa | Da chi a chi | Quando |
|---|---|---|
| `frame_state_sync`, con i due insiemi in più | server, al proprietario della tuta | come oggi: a ogni cambio, altrimenti al più ogni 5 tick |
| `client_rules`, con `jetpackMaxSeconds` in più | server, a chi entra | come oggi |
| `module_toggle` | client, al server | N |
| `jet_input`, "sto spingendo" o no | client, al server | a ogni cambio, e ogni 10 tick finché spinge |
| riassunto visivo della tuta, con i moduli di ogni pezzo, quali funzionano, e il visore acceso | server, a tutti, con il segnaposto del torso | a ogni cambio |
| `module_signal`: getto, lama, atterraggio con il raggio dell'onda | server, ai vicini | a ogni evento; il getto anche ogni 10 tick |
| dati d'apertura della stazione, con i costi | server, a chi apre | una volta |
| `station_view`, con posti, moduli e conti | server, a chi ha la schermata aperta | come oggi |

**5.6 Gli agganci nel gioco.** Tre punti nuovi, con la stessa firma sulle quattro varianti (RG §1): l'inizio della caduta (`Player.causeFallDamage`), il colpo andato a segno (`Player.attack`, la chiamata a `setLastHurtMob`), il conto del volo (`ServerGamePacketListenerImpl.tick`). Vanno aggiunti a `check_jars.sh`.

**5.7 Che cosa succede quando**

| | Servomotori | Visore | Lama | Jetpack | Onda d'urto |
|---|---|---|---|---|---|
| il pezzo si rompe | via | spento, resta acceso nell'intenzione | via, salvo l'altra lama | spento, si scende senza danno | quella che rompe la gamba parte ancora |
| energia sotto il 10 % | via | tre secondi di coda, poi buio | via | spento | non parte e non si paga |
| cella cambiata | tornano | torna da solo | torna | torna, anche in volo | torna |
| uscita, morte, altra dimensione, rientro | col telaio | l'intenzione resta nel telaio | col telaio | si spegne; il conto riparte da zero in aria, pieno da terra | — |
| creativa | gratis | gratis | gratis | gratis, con i quattro secondi | gratis |
| spettatore | — | spento | — | no | no |

## 6. Oggetti e costi

Cinque oggetti, uno per tipo: `module_servos`, `module_night_vision`, `module_hydraulic_blade`, `module_jetpack`, `module_shockwave`. Pila da 16, nessun dato dentro, nella scheda creativa dopo i pezzi. Due righe di suggerimento, senza numeri: dove va e che cosa fa. Si montano **solo alla stazione**: con un modulo in mano, il clic sul telaio lo dice. Il suggerimento di un pezzo elenca i moduli che ha dentro.

| Modulo | Costo |
|---|---|
| Servomotori, per gamba (ne servono due) | 4 ferro, 4 rame, 2 pistoni, 4 redstone |
| Visore notturno | 6 ferro, 4 rame, 1 cannocchiale, 4 polvere di luminite |
| Lama idraulica | 12 ferro, 4 rame, 2 pistoni, 3 diamanti |
| Jetpack | 20 ferro, 8 rame, 4 verghe di blaze, 2 blocchi di redstone |
| Onda d'urto, per gamba (ne servono due) | 10 ferro, 4 rame, 2 pistoni, 2 TNT |

Tutti e cinque fanno 66 ferro e 32 rame, più i materiali speciali: quanto due tute (una ne vuole 34 e 12). RS §4 proponeva circa la metà; il 18/12 il proprietario ha voluto "più roba" nella ricetta del pesante e "più complicato" per la stazione, e qui si segue quel gusto. I materiali speciali mettono un ordine: servomotori subito, poi visore, lama, onda d'urto, jetpack.

La tabella sta in `station.buildCosts`, una voce per ogni cosa che si costruisce alla stazione: i moduli, il telaio rinforzato, domani i pezzi dei livelli 2-5. **Nel file nasce vuota, e una voce che manca vale il costo della mod**: il file si scrive una volta sola, e con i numeri dentro chi ha provato l'alpha terrebbe per sempre quelli vecchi. Al più quattro materiali per voce, da 1 a 64 l'uno; una voce con la lista vuota vuol dire gratis; un id sbagliato fa tornare la voce al costo della mod, con un avviso nel log.

## 7. La stazione

**7.1 La schermata.** Bozze in `ricognizioni/2027-01-01-m5-moduli/schermata-striscia.png` e `schermata-craft.png`; coordinate in RS §2, A.

- In fondo al pannello del pezzo, nello spazio che M4 aveva riservato, una striscia con i posti del pezzo scelto e il pulsante **Craft**, spento con la cella scelta, e con "All" finché non c'è il rinforzo (§14).
- "Craft" apre una pagina sopra riparazione e vernice: una riga per ogni modulo che va su quel pezzo, con i materiali, quanti ne mancano in rosso, e **Build**. Nome, striscia, preset, anteprima e inventario restano. La pagina ha quattro righe fisse: ai moduli di questa parte ne bastano due per pezzo; con i pezzi dei livelli 2 e 3 la gamba arriva giusta a quattro, e oltre si aggiungeranno due schede.
- Montare: il modulo sul mouse, clic su un posto della striscia o sul pezzo nella sagoma. Togliere: clic a mano vuota sul modulo, che va nell'inventario.
- Ogni rifiuto ha la sua frase nella riga dei costi: pezzo sbagliato, nessun posto libero, già montato, livello troppo basso, manca un materiale. Un modulo per le gambe montato da un lato solo dice "Needs one on each leg".
- Nessun disegno nuovo nello sfondo.

**7.2 I pulsanti.** Numeri liberi di `StationAction`: 49-58 costruisce un modulo, 81-90 toglie un modulo **per tipo** e non per posto, 103-108 monta il modulo del mouse su un pezzo, 111 rinforza il telaio; 112-127 restano per i pezzi dei livelli 2-5.

**7.3 Il server.** In creativa non si paga, come per riparazione e vernice. Costruire usa ciò che c'è: conto e prelievo dall'inventario (`Payment`), consegna (`Handouts`), una scrittura per tick, risposta "You need". Montare e togliere stanno in `FrameFitting`, accanto ai pezzi, con i permessi dei pezzi. Nel core mancano due cose: togliere **un** modulo, e chiedere se si può montare senza scrivere.

**7.4 Che cosa viaggia.** I costi con i dati d'apertura, una volta. Nella vista, per ogni pezzo, posti, moduli e quali funzionano, e quanto si possiede di ogni materiale: resta sotto il kilobyte.

## 8. Il tasto N e lo schermo

**N** accende e spegne il visore: un pacchetto `module_toggle` con il tipo del modulo, come il cambio della cella; decide il server. Senza visore montato lo dice sulla barra, e la riga dei tasti che compare entrando nomina N. L'accensione è un'intenzione e si salva con il telaio: sotto il 10 % il visore si spegne, con una cella nuova torna da solo.

**Le icone**: cinque riquadri da 18, in alto a destra dove M4 li ha riservati, allineati a destra, uno per tipo montato. Si vedono con un elmo che funziona, come la sagoma dei pezzi.

| Stato | Disegno |
|---|---|
| acceso, o pronto | icona piena, bordo verde |
| spento con N | a metà, bordo scuro |
| energia bassa o finita | a metà, bordo rosso |
| pezzo rotto, gamba senza la sua coppia, oltre i posti | a metà, bordo grigio |
| jetpack in ricarica | bordo giallo e una barretta in fondo |

Il consumo in numeri, che GIOCO voleva accanto alle icone, non c'è: a 18 pixel non si legge, e la barra dell'energia dice già la stessa cosa. Il punteggio laterale del gioco, da 7-9 righe in su e con l'interfaccia grande, ci passa sopra: accettato, e H nasconde il nostro schermo.

**I suoni**, del gioco base, da confermare a orecchio sul PC: cannocchiale per il visore, pistone per la lama, palla di fuoco per l'accensione del getto e poi un ciclo, il ruggito del devastatore per l'onda d'urto.

## 9. Servomotori

Le regole ci sono già: ×1,20 sulla velocità dopo la penalità del telaio. Cambia una cosa sola: **consumano solo quando ci si muove**. Oggi pagherebbero anche da fermi, e una cella durerebbe 21 minuti invece di 75 (nel pesante 7 invece di 25) per un modulo che in quel momento non fa nulla.

| Blocchi al secondo | Cammino | Corsa |
|---|---|---|
| senza tuta | 4,32 | 5,61 |
| telaio di oggi, senza e con | 3,67 → 4,40 | 4,77 → 5,72 |
| pesante, senza e con | 2,37 → 2,85 | 3,09 → 3,70 |

In aria non contano: lì il gioco usa una spinta fissa.

## 10. Visore notturno

Un effetto di visione notturna **locale** sul client, infinito, senza icona né particelle, che c'è finché il server dice che il visore è acceso. Se c'è già quello di una pozione non si tocca; quando finisce, si rimette il nostro. Si toglie solo il nostro, riconosciuto per identità. Quando l'energia scende sotto il 10 % resta una coda di tre secondi, che il gioco fa sfarfallare da sé: il buio di colpo in una grotta è brusco. Costa 3 RE al secondo, di giorno come di notte.

## 11. Lama idraulica

+6 all'attributo del danno d'attacco, finché il modulo è usabile; si paga **solo il colpo che va a segno** (10 RE, 30 nel pesante), all'unico punto in cui il gioco lo sa: parati, a vuoto o su chi è invulnerabile non costano. Con carica piena: mano nuda da 1 a 7, spada di ferro da 6 a 12. Vale da qualunque braccio; due lame non si sommano, e la seconda è di scorta se un braccio si rompe. Una cella dà circa 900 colpi, 300 nel pesante.

## 12. Jetpack

- **Quando parte**: Spazio tenuto in aria, appena si smette di salire; oppure ripremuto in aria, subito. Un salto corto resta un salto. Lo decide il client, che conosce il tasto, e al server dice "sto spingendo", non "ho il tasto premuto": così un salto qualunque non paga nulla.
- **Quanto spinge** (numeri in `FrameBuild`, perché server e client devono avere gli stessi): telaio di oggi 6 blocchi al secondo, circa 25 in quattro secondi; pesante 4 al secondo, circa 17. Di fianco ci si muove come in aria oggi. Sono i due numeri da provare in mano.
- **Il conto**: quattro secondi (`modules.jetpackMaxSeconds`); a terra un secondo di ricarica per ogni secondo di volo. Una regola pura sola, sui due lati, ciascuno con il suo conto; il massimo lo manda il server.
- **Il server**: riceve "sto spingendo" o no a ogni cambio e ogni dieci tick; controlla se vale, toglie l'energia, **rifà la stessa spinta**, azzera la caduta, scala il conto. Senza rifare la spinta, un colpo in volo scaglierebbe il giocatore a terra, perché il server crederebbe che sta cadendo.
- **Il controllo del volo.** Un server dedicato caccia chi resta in aria più di 80 tick, e un volo intero ne dura 117. Per ogni tick di spinta pagata si tolgono 2 tick dal conto del gioco: basta a chi gioca onestamente, e a un client truccato regala al più 12 secondi. Azzerare il conto ne regalerebbe cinque minuti. Su Forge e NeoForge il gioco conta anche chi cade, e con la tuta, che non si fa male, le cadute lunghe capiteranno: per chi la indossa, un tick in cui è sceso davvero non conta, come succede già su Fabric. La ricarica la verifica il server, con un blocco sotto i piedi.
- **Non si accende** in acqua, in lava, su una scala a pioli, su un veicolo, nel volo della creativa, da spettatore.
- **Gli altri** vedono fiamma e fumo e sentono il getto: un pacchetto ai vicini a ogni cambio e ogni dieci tick.
- **Dopo un volo, V non conta finché non si tocca terra** (o acqua, o una scala): chi lo tenesse premuto subito dopo la spinta uscirebbe a una quindicina di blocchi da terra, e morirebbe. Lo dice un messaggio sulla barra. È una cortesia del client, non una regola del server.
- Un volo intero costa circa 300 RE, 900 nel pesante: 30 voli per cella, o 10.

## 13. Onda d'urto

Atterrando da **più di 6 blocchi** con il modulo su tutte e due le gambe: 200 RE (600 nel pesante), una volta per atterraggio, anche se intorno non c'è nessuno.

| | Danno | Raggio | Spinta |
|---|---|---|---|
| telaio di oggi | 6 | 4 blocchi | circa 5 blocchi |
| pesante | 9 | 6 blocchi | circa 7 blocchi |

- **Chi**: le creature attorno ai piedi, da un blocco sotto a due sopra (tre nel pesante), se nessun muro le copre. Mai chi la indossa, i suoi animali, la sua squadra, gli spettatori, i supporti per armature. Oggetti a terra, cornici e telai piazzati non c'entrano. I villici sì, come con ogni altro attacco del gioco.
- **Giocatori**: solo con il PvP acceso; lo controlla il gioco, perché il danno ha un autore.
- **Terreni protetti da altre mod**: si spinge solo chi è stato ferito davvero.
- Un tipo di danno nostro, `redstone_exoframes:shockwave`, con il suo messaggio: "%1$s was flattened by %2$s".
- Atterrare con il getto acceso non la fa partire: si spegne in alto e ci si lascia cadere. Con il jetpack fanno circa 32 onde per cella, 9 o 10 nel pesante.
- **Si vede** un anello di polvere del blocco su cui si cade, largo quanto il raggio vero, che viaggia nel pacchetto.
- Le gambe si consumano per la caduta come oggi.
- Danno, raggio e spinta sono chiavi di config; per il pesante un moltiplicatore, 1,5.

## 14. Il telaio rinforzato

Il telaio sa già di essere rinforzato: lo conserva, lo mostra con uno scudo nella schermata e nel suggerimento dell'oggetto, e oggi non fa nulla. GIOCO diceva "aumenta la durabilità base"; il 18/12 il proprietario l'ha rimandato ai moduli. **[proprietario]**, 1/1/2027: ogni pezzo montato su un telaio rinforzato ha **un posto in più**.

Perché: con i pezzi Rottame ogni gamba ha un posto solo, e lo vogliono sia l'onda d'urto sia i servomotori. Senza il rinforzo si sceglie; con il rinforzo ci stanno tutti e cinque. Con i livelli 2 e 3, che danno già posti in più, il rinforzo resta utile quando arriveranno gli altri moduli.

- **Come si ha**: alla stazione, con "All" scelto, la pagina Craft ha una riga sola, "Reinforce frame": 4 blocchi di ferro e 4 blocchi di rame. Un clic, e vale per sempre, anche se il telaio si raccoglie e si ripiazza. Vale per i due telai; lo può fare chi può usare il telaio.
- **Spostare un pezzo** con due moduli su un telaio normale non li perde: il secondo resta montato e spento (5.1). Conta l'ordine in cui sono stati montati.

## 15. Il disegno sulla tuta

**15.1 Un secondo renderer**, chiamato subito dopo quello della tuta e solo se la tuta ha moduli. Legge le geometrie, gli atlanti e le maschere dell'incarico, nella stessa posa, alla stessa scala, con la stessa apertura. Ripete il limite della testa del pesante (20 gradi), o il visore si staccherebbe dall'elmo.

**15.2 Prima, una base comune ai due renderer.** È il primo lavoro. Oggi metà del tempo del disegno va nella passata delle luci, che ridisegna tutta la tuta per 64 facce accese, e un quarto o più in una ricerca della libreria ripetuta a ogni osso. Con una base comune (un dato per osso, tenuto da parte; nella seconda passata solo i cubi con texel accesi) **tuta e moduli insieme costano meno della tuta di oggi** (RD §9, misurato sul processore). Tocca un disegno approvato, quindi si fa e si confronta **prima** di toccare la schermata della stazione, con due prove: senza gioco, la prima passata uguale vertice per vertice e la seconda uguale sui cubi accesi, sulle due versioni della libreria; nel client, uguali al byte gli scatti che da una corsa all'altra lo sono già (la fila, il buio, la stazione, le anteprime). La tuta indossata ondeggia da sé e non viene mai uguale: lì vale la prima prova. Se una delle due cade, la tuta resta com'è e la base la usano solo i moduli.

**15.3 Che cosa arriva agli altri.** Ciò che dura va nel riassunto visivo della tuta, quello che il gioco manda già a tutti, anche a chi arriva dopo: i moduli di ogni pezzo, quali di loro funzionano (pezzo intero, posto, coppia, energia), se il visore è acceso. Ciò che dura un attimo va in un pacchetto solo ai vicini, `module_signal`: getto acceso o spento (ripetuto ogni dieci tick), lama, atterraggio.

**15.4 Che cosa si muove.** Una posa dei moduli accanto a quella dell'apertura, passata da chi disegna; gli orologi stanno in un posto solo e contano i tick del giocatore.

| Parte | Movimento |
|---|---|
| fiamma | compare in 3 tick, oscilla, sparisce in 3 |
| lama | al colpo andato a segno: fuori in 2 tick, resta 8, rientra in 4; se le lame sono due, quella della mano che colpisce. La corsa è 5,5 unità nel telaio di oggi, 3,5 più 3,5 nel pesante |
| visore | non si muove: le lastrine verdi dentro la fessura dell'elmo si mostrano a visore acceso e si nascondono a visore spento |
| martelli | giù in 1 tick, fermi 3, su in 5; 0,75 unità nel telaio di oggi, 1,25 nel pesante |
| ruote dei servomotori | girano con il passo |

Chi comincia a guardare vede tutto già al suo posto; si animano solo i cambi. Sui telai piazzati e nell'anteprima della stazione tutto è a riposo, visore spento.

**15.5 Luci e usura.** Le spie sono accese quando **quel** modulo funziona, come la sua icona sullo schermo, la lente quando il visore è acceso, le fiamme sempre. Lente e fiamme si disegnano a colore pieno: nel gioco la "piena luce" vale solo fra 0,40 e 0,74 sulle facce che non guardano in su, e sembrerebbero spente. Il modulo si scurisce con il suo pezzo, quanto il pezzo: 0,77, 0,56 e 0,31 dell'integro nel telaio di oggi, 0,80, 0,59 e 0,45 nel pesante; con il pezzo rotto si spegne.

**15.6 Il resto.** Fumo e qualche fiammella del gioco dagli ugelli, creati dal client a fine tick. Le particelle sono del gioco e non aspettano la grafica: si vedono subito anche su `main`. In prima persona, a mano vuota, si vedono custodia e lama del proprio braccio; con un'arma in mano il gioco non disegna il braccio, e la lama la dicono suono e icona. Il riquadro oltre il quale la tuta non si disegna si allarga: 1,0 invece di 0,5 blocchi, 1,6 invece di 0,8 nel pesante.

**15.7 La grafica.** È arrivata l'1 gennaio, la sera, prima che servissero modelli provvisori: nel jar entrano subito i file veri, con il loro generatore in `tools/art/`, e il sì definitivo del proprietario si chiede sulle immagini dal gioco, prima di `main`. Con loro entra la mano nuova del pesante (progetto del pesante, §16), con l'impugnatura (1,125; 1; −0,125) e non quella del pacchetto, (1,125; −0,875; 1,875): la posa con cui il gioco disegna un oggetto impugnato ne sposta il manico 4 pixel in avanti e mezzo in su, e con i numeri del pacchetto usciva dall'avambraccio invece che dal pugno. Ciò che segue era il piano senza di loro.

*Com'era previsto.* Nel jar stanno solo i file approvati. Finché non ci sono, gli stessi file hanno tutte le ossa e nessun cubo, e **un modulo senza cubi non si disegna**: l'interruttore è la grafica stessa, modulo per modulo, senza costanti nel codice. Per costruire e provare, uno script fa modelli provvisori con le stesse ossa e gli stessi posti (c'è già, da allungare con il secondo segmento della lama del pesante: `ricognizioni/2027-01-01-m5-moduli/segnaposto.py`), in un pacchetto di risorse di prova che caricano solo le sequenze nel client, e che aggiunge ai file veri i moduli che ancora mancano. Le icone degli oggetti sono provvisorie fino ad allora, come fu per gli oggetti delle milestone prima. Quando arriva la grafica vera si cambiano i file, la tabella delle corse e le impronte: nessuna logica.

## 16. Le prove

**Prove da buttare, prima di costruire**

| | Che cosa deve dimostrare | Prima di |
|---|---|---|
| P1 | il secondo renderer, con i cubi della tuta stessa al posto dei moduli: con e senza, zero pixel diversi; due telai, tuta che si apre, buio, anteprima, contorno luminoso; una 1.20.1 e una 1.21.1 | 5a-1 |
| P2 | il visore con l'effetto locale: pozione vera bevuta sopra e lasciata finire, cambio di dimensione, luce misurata in una scatola chiusa; una 1.20.1 e una 1.21.1 | 5a-1 |
| P3 | il jetpack su un server dedicato, sulle quattro varianti: senza il rimedio si viene cacciati, con il rimedio mai, nemmeno cadendo da 200 blocchi; un colpo in volo non scaglia a terra; altezza e durata giuste | 5a-2 |
| P4 | un atterraggio vero su pietra, slime, fieno e letto, con mob attorno e uno dietro un muro | 5a-2 |

**Poi, per ogni parte**: JUnit sulle regole pure; prove in mondo sulle quattro varianti; una sequenza nel client vero (costruire, montare, togliere, N, le icone nei cinque stati, ogni effetto); quattro server dedicati; checklist per il PC. Restano al PC: come si sente il volo, i suoni, due giocatori veri, gli shader con il visore.

Un ramo `/exoframe debug module` mette e toglie un modulo sul telaio, e tiene ferma una parte mobile a una percentuale: serve a provare effetti e icone prima della schermata, e a ripetere gli scatti.

## 17. I pezzi, e l'ordine

| Pezzo | Che cosa contiene | È finito quando |
|---|---|---|
| **5a-1** | la base comune del disegno; regole comuni, oggetti e costi, stazione, N, icone; servomotori, visore, lama, e il loro disegno con modelli provvisori | un giocatore costruisce i tre moduli, li monta e li usa, sulle quattro varianti; la base comune non ha cambiato il disegno della tuta (§15.2) |
| **5a-2** | jetpack, onda d'urto, telaio rinforzato, e il loro disegno con modelli provvisori | come sopra, e nessun server caccia chi vola |
| ~~5a-3~~ | la grafica vera: arrivata l'1 gennaio, entra nella 5a-1 con la mano nuova del pesante | il proprietario ha detto sì alle immagini dal gioco |

Ogni pezzo arriva su `main` da solo. Dopo vengono i livelli 2 e 3, le decalcomanie e la pubblicazione.

## 18. Che cosa decide il proprietario

Le due domande hanno avuto risposta l'1/1/2027, verso le 18:07 UTC: "Sì, un posto in più".

| # | Domanda | Risposta |
|---|---|---|
| 1 | **Il telaio rinforzato**: un posto in più per i moduli su ogni pezzo, oppure pezzi che si consumano più lentamente, come diceva il documento di gioco? | un posto in più |
| 2 | I costi di §6 vanno bene? | sì, con tutto il progetto |

Le altre scelte di questo documento sono di chi coordina. Quelle che si notano di più giocando, e che si possono cambiare senza rifare nulla: l'altezza del volo (25 e 17 blocchi), la ricarica (un secondo per secondo), la forza dell'onda d'urto e che ferisca i villici, la lama che esce solo sul colpo a segno.

## 19. Che cosa correggono questi fatti negli altri documenti

1. M4 §16: "uno strato nuovo (moduli e decalcomanie) va aggiunto prima" di quello delle luci. Non vale per una seconda geometria (§15.1).
2. M3 e il Javadoc di `SuitSummary`: "i moduli non si mandano agli altri". Ora quelli montati sì (§15.3).
3. GIOCO: i servomotori "annullano il malus del telaio". È vero nel telaio di oggi; nel pesante si resta più lenti di chi non ha la tuta (§9).
4. GIOCO: "consumano energia solo quando sono attivi". Con i servomotori pagati solo in movimento torna vero (§9).
5. `docs/compat.md`: `module_toggle` è di M5; la voce sui moduli scartati al caricamento si chiude (5.2).
6. Il messaggio dell'energia bassa parla solo dello scatto: va detto che si spengono anche i moduli.
7. `modules.jetpackMaxSeconds`, `shockwaveMinFallBlocks` e `bladeBonusDamage` erano nella config e nessuno le leggeva.
