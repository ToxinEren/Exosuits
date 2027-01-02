# Regole e scelte del proprietario

Le voci che vengono da un messaggio del proprietario hanno la data di quel messaggio (2026, ora UTC), quando la si conosce; le regole di lavoro no. Dove due voci si contraddicono vale la più recente. Le voci superate stanno in fondo, solo per capire la storia. Le parole del proprietario sono tra virgolette, con i nomi di modelli e di terzi tolti.

"(dai riassunti)": la frase non è fra i suoi messaggi verbatim, viene dai riassunti della sessione.

## Come lavorare

- **Autonomia** (12/11 e seguenti): l'assistente costruisce la mod da solo nel cloud. "riprendi" vuol dire continuare da dove si era.
- **Lingua**: rispondere in italiano, semplice e breve. Mentre si lavora, righe di stato brevi.
- **Limite settimanale** (27/11): "ti dò il limite fino al 80% procedi".
  - Ci si ferma vicino a 0,80, a un confine di task.
  - Nessun nuovo implementatore sopra circa 0,75.
  - La sua percentuale è quella del limite generale dei sette giorni, non di un modello (15/11: "Intendevo solo quello generale"). La sonda è in `come-si-fa.md`.
  - La finestra di cinque ore, quando gli eventi la mostrano, ferma comunque il lavoro se si riempie (`trappole.md`, Il limite).
  - Lo legge l'assistente da sé (15/11): "lo puoi controllare tu come fa la sessione cloud di [un altro progetto]".
  - Vale anche dopo ogni azzeramento: è la lettura che l'assistente ha detto al proprietario il 3/12, non parole sue.
  - **Questa settimana fino al 90%** (17/12, 22:36 UTC): "Lavora fino al 90% questa settimana". Fino all'azzeramento del 24/12 alle 16:00 UTC ci si ferma vicino a 0,90, a un confine di task, e nessun nuovo implementatore sopra circa 0,85 (lo stesso margine dell'80%). Dopo l'azzeramento torna l'80% (dedotto da "questa settimana").
  - **Il cambio di piano** (18/12, verso le 09:27 UTC): "alle 12 verrà effettuato lo switch da ultra a pro". Alle 12 italiane (11:00 UTC) l'account passa a un piano con limiti più bassi. Prima delle 11:00 il lavoro si mette al sicuro (commit sul server, registro e memoria scritti); dopo, chi coordina legge il limite con la sonda e, se il generale è vicino a 0,90 o sopra, si ferma a un punto sicuro e gli scrive. Il tetto di 0,90 resta (dedotto: il messaggio non lo cambia).
  - **Dal piano nuovo, fino al 60%** (18/12, verso le 12:50 UTC): "riprendi con limite al 60%", dopo una pausa chiesta da lui ("aspetta , riprendi alle 12.30", "aspetta fino alle 13", "non aspettare più interrompiti fino a quando ti dico io"). Sostituisce il 90% di questa settimana. Con il piano nuovo il contatore dei sette giorni è ripartito da 0 (stesso azzeramento, il 24/12 alle 16:00 UTC) e gli eventi mostrano la finestra di cinque ore (`come-si-fa.md`, sonda). Ci si ferma vicino a 0,60 del generale, a un confine di task; nessun implementatore nuovo sopra circa 0,55. La finestra di cinque ore si tiene sotto 0,95 (18/12, 14:26 UTC, alla domanda sul 60%: "60% lo applico al limite settimanale, la finestra di 5 ore la tieni sotto il 95%"): un agente nuovo parte solo se ci sta (con il modello grande un agente ne usa circa 0,6), e uno che lavora quando la finestra passa 0,90 si fa chiudere.
  - **Questa settimana fino al 95%** (22/12, 12:28 UTC, alla domanda a scelte "Con il contatore al 76%, fin dove lavoro questa settimana?": "Fino al 95%"), dopo "riprendi, ci è stato fatto un regalo [dal fornitore] ovvero un reset limite gratis, lavora bro" (12:15 UTC). Il contatore letto quel giorno era quello del piano di prima (0,76, senza la finestra di cinque ore), dove un'ora di agente costa circa 0,01-0,02. Fino all'azzeramento del 24/12 alle 16:00 UTC ci si ferma vicino a 0,95, a un confine di task, e nessun implementatore nuovo sopra circa 0,90. Sostituisce il 60% per questa settimana.
  - **Anche dopo l'azzeramento del 24/12, fino al 95%** (22/12 22:07 UTC, alla domanda a scelte "Dopo l'azzeramento di giovedì, fino a che limite lavoro?": "Fino al 95%"): ci si ferma vicino a 0,95 del contatore dei sette giorni, a un confine di task, e nessun implementatore nuovo sopra circa 0,90. Se gli eventi mostrano di nuovo la finestra di cinque ore, anche quella sotto 0,95.
  - **Fino al 70%** (24/12, 16:17 UTC): "Procedi e lavora fino al 70% di uso". Sostituisce il 95%. Letto come il contatore dei sette giorni, come tutti i tetti di prima (dedotto): ci si ferma vicino a 0,70, a un confine di task, e nessun implementatore nuovo sopra circa 0,65. La finestra di cinque ore, se gli eventi la mostrano, resta sotto 0,95 (18/12). Superato il giorno dopo.
  - **Questa settimana fino all'80%** (25/12, 09:21 UTC): "Lavora fino al 80% sta settimana". Sostituisce il 70%, fino all'azzeramento del 31/12 alle 16:00 UTC: ci si ferma vicino a 0,80 del contatore dei sette giorni, a un confine di task. Due task con le loro revisioni costano circa 0,01, quindi si aprono implementatori nuovi fino a circa 0,78. La finestra di cinque ore, se gli eventi la mostrano, resta sotto 0,95. Dopo l'azzeramento vale di nuovo l'80% del 27/11 (dedotto da "sta settimana").
  - **Dal 31/12 prima l'altro suo progetto** (27/12, verso le 10:02 UTC, alla domanda su chi parte per primo dopo l'azzeramento, visto che dividono lo stesso limite settimanale): ha scelto l'altro, che ha una sessione sua e si ferma da sé al 40%. Questa mod riprende da lì in su, quando il proprietario scrive "riprendi". Quella sessione e il suo lavoro pianificato non si toccano. Ha scritto "riprendi" il 31/12 verso le 17:10 UTC, con il contatore a 0,04 e l'altro ancora sotto il suo 40%: si lavora da subito, e il tetto resta 0,80.
- **Vicino al limite** (15/11): mettere in pausa i workflow perché non falliscano, e avvisare il proprietario. Allora aveva anche un azzeramento da applicare lui ("metto il reset [del modello direttore] che ho").
- **Modelli** (15/11 e 17/11): implementatori, revisori e agenti dei workflow usano il modello grande.
  - 15/11: "quando lanci i workflow usa agenti con [il modello grande]"; 17/11: "vai con [il modello grande]". Del 15/11 vale ancora la parte sugli agenti; quella sulla sessione è superata (in fondo).
  - Il modello grande è oggi anche quello della sessione. La sessione la cambia solo il proprietario, con /model.
  - **Dal 18/12** (domanda a scelte delle 14:26 UTC, risposta "Revisori più leggeri"): chi implementa resta sul modello grande, i revisori passano al modello intermedio, perché con il piano nuovo un agente sul modello grande usa circa una finestra di cinque ore.
  - **Dal 22/12** (13:02 UTC): il proprietario ha cambiato il modello della sessione con /model e ha chiesto di passare a quello. Gli implementatori nuovi partono senza il parametro del modello, così ereditano quello della sessione; i revisori restano sul modello intermedio. La revisione finale della seconda metà della 4p-1 usa invece il modello della sessione (22/12, alla domanda a scelte: il nome di quel modello).
- **Workflow**:
  - Con ultracode attivo si usano per i lavori sostanziali. Riacceso dal proprietario il 24/12, verso le 10:48 UTC: "ti ho dato pure ultracode usalo se serve". Taglia media: meno di dieci agenti per workflow, salvo che chieda altro.
  - Per le richieste banali no (17/11): "addirittura un workflow per farmi scaricare un file".
  - Con ultracode spento, niente Workflow senza una sua richiesta (`trappole.md`).
- **EULA** (13/11): "ti do il consenso al eula". Le corse del server di prova nel cloud usano `EXO_ACCEPT_EULA=true`.
- **Permessi**: "consenti tutto tu per me va bene" (dai riassunti, data non trovata). Vale per i permessi degli strumenti in questa sessione; non tocca le regole su storia di git e force-push, né ciò che il classificatore nega.
- **L'assistente sul PC** (12/11): "vedi la chat di [l'assistente sul PC] ne ho già parlato con lui, collegati con lui dato che gestisce tutto".
  - La mod nasce da una chat del proprietario con lui. Coordina il lavoro dal PC del proprietario.
  - Le checklist per il PC (`docs/test-in-gioco/`) sono per lui e per il proprietario.
- **Vedere i risultati**: il proprietario vuole vedere e scaricare ciò che si fa.
  - 13/11: "fammi vedere il confronto dei piedi quando hai finito"; 16/11: "qualche video e qualche immagine"; 17/11: "fammi scaricare il modello del exosuits sia quello vuoto che quello corazzato".
- **Memoria** (3/12): "scriviti dei file MD così non scordi le cose e le conoscenze acquisite, nuova regola". Questa cartella.
- **Graphify nel repo** (16/12, "fai questo", con le istruzioni di un'altra chat): la skill graphify a livello di progetto, la sua sezione nel file di istruzioni dell'assistente alla radice del repo e l'hook nella cartella di configurazione dell'assistente, il grafo in `graphify-out/` committato, e `pip install graphifyy` nello script di setup dell'ambiente cloud. Alla domanda sul limite (0,94), "Domani dopo le 16 UTC": si fa dopo l'azzeramento, con il grafo del solo codice (documenti e immagini costerebbero molto). Quel file e quella cartella portano nel nome il nome dell'assistente: sono un'eccezione voluta dal proprietario alla regola dei nomi (sotto, "Nomi vietati"), che vale solo per loro e per il testo della skill di graphify che contengono.
  - Fatto il 17/12 (`b476a32`, `4dccb09`). L'assistente aveva lasciato fuori il grafo (37 MB, 7 secondi per rifarlo senza token); il proprietario, il 17/12: "Metti il grafo nel repo così lo posso avere sul PC mio quando faccio pull". Quindi il grafo si committa (`97f41a2`), senza la cache, il manifesto con le ore dei file e lo stato della build; lo aggiorna e lo committa chi coordina dopo ogni task (`come-si-fa.md`); lo script di setup lo costruisce solo se manca (approvato dal proprietario il 17/12).
  - **"bhe graphify lo stai usando?"** (24/12, 11:53 UTC). Contato nelle trascrizioni del giorno: chi coordina 35 ricerche nel grafo e 51 comandi con `grep` sui sorgenti, gli agenti 418 e 670; 9 agenti su 48 mai (quasi tutti revisori di modifiche piccole). La regola c'è già (prima il grafo, poi `grep` o la lettura) ma chi coordina la salta quando crede di sapere dove guardare: prima di ogni `grep` o lettura in `src/`, `graphify def`, `callers`, `outline` o `tests`; `grep` resta per i testi, i numeri e gli script.
- **Repo della sessione** (17/12): alla domanda perché la prima repo della sessione è quella della mod precedente (l'ordine si sceglie all'avvio; proposta una sessione nuova con solo `exosuits`), "Lascia così". La sessione resta con le due repo; si lavora solo in `exosuits`.
- **Compattazione** (3/12): il proprietario ha portato la compattazione automatica a 1M token ("keep all"). Le compattazioni saranno più rare, ma la memoria resta la regola.
- **Ore**: qui e nei registri tutto in UTC, anche le ore dei messaggi del proprietario. Ogni ora scritta si prende da `date -u` (o da `gh run list`) dopo il fatto, mai a stima: la notte del 3-4/12 le ore scritte a mano erano avanti di quasi un'ora.
  - Le ore che scrive lui sono in ora italiana (UTC+1 d'inverno). È dedotto: "riprendi il 19 alle 17" (18/11) cadeva sull'azzeramento delle 16:00 UTC.
  - Che il limite si azzeri ogni giovedì alle 16:00 UTC è dedotto dalle date viste (19/11, 26/11, 3/12; la sonda dà il 10/12).

- **Lingua della mod** (4/12, poi chiarita con due domande a scelte, risposte prima delle 15:40 UTC): "la mod deve essere in inglese non in italiano, le diciture tutte in inglese devono essere".
  - Scelta: "Solo inglese per tutti". Si toglie la traduzione italiana (`it_it.json`): anche con Minecraft in italiano le scritte della mod sono in inglese.
  - I documenti (design, piani, checklist per il PC, README) restano in italiano ("Restano in italiano"); citano le scritte inglesi della mod.

## Licenza, dati, repo

- **Licenza** (13/11): "si va bene 'tutti i diritti riservati', non ho scadenze".
  - Confermata il 24/12 (prima delle 09:02 UTC): "Licenza resta chiusa", alla domanda se aprire il codice con la MIT per il programma dell'abbonamento (voce qui sotto), che vuole un progetto con una licenza open source. Non lo si chiede più.
- **Il repo resta pubblico** (24/12, verso le 08:53 UTC: "lascialo pubblico", perché il progetto gli serve per un programma che regala sei mesi di abbonamento a chi ha un progetto pubblico). Vale al posto di "repo privato" del 12 e 13/11 (design generale §7.2). La visibilità non si tocca, e non lo si chiede più.
  - Quindi tutto ciò che si committa lo legge chiunque, anche questa memoria e i documenti: niente email, niente dati di altri, niente pezzi di terzi. Il suo nome c'è già, e lo sa.
- **Dati personali**: "l'importante è che non ci siano dati personali sul jar pubblicato su curseforge" (dai riassunti, data non trovata).
  - Il controllo (g) di `tools/check_jars.sh` lo verifica, con `tools/check_jar_privacy.py`.
  - Nei documenti si scrive "il proprietario" e "l'assistente sul PC", mai nomi o indirizzi.
  - L'indirizzo email del proprietario non va mai a servizi esterni.
- **La mod precedente** (12/11 e 13/11, dai riassunti): "usa la repository di github di [la mod precedente] per la base"; "il codice [della mod precedente] è tutto mio".
  - Se ne riusano codice e idee secondo l'audit in `docs/audit/`, con l'attribuzione. Lo scheletro M1 è scritto da zero.
- **Asset**:
  - Niente asset della mod precedente nel repo, nemmeno nella storia: alcuni sono di terzi.
  - Le immagini di riferimento del proprietario e i fogli di terzi non entrano mai nel repo, e nemmeno ciò che ne deriva (ritagli, confronti affiancati, progetti a griglia).
  - Lo stesso vale per la cartella `strumenti/originali/` dello zip dell'exoframe pesante, per le sue tavole di terzi e per le anteprime che le contengono.
  - Da ogni file committato si tolgono i nomi del servizio esterno di modelli 3D, di altre mod e dell'editore di terzi.
  - **Il servizio esterno non si cita** (27/12, verso le 10:02 UTC): "non serve citare [il servizio]", alla domanda se il modello da cui vengono l'elmo e altri dettagli del pesante era nato con il piano gratuito o con uno a pagamento. Letto come "a pagamento", il solo caso in cui il servizio non chiede il credito, e scritto così nella risposta in chat. Nessuna riga nei crediti, `LICENSE` resta com'è. Non lo si chiede più.
  - Una tecnica di un'altra mod (gli smussi dell'elmo del pacchetto pesante): l'idea si usa, il codice si scrive da zero.
  - Le texture del gioco base che servono ai generatori di anteprime restano nel blocco appunti: nel repo entra solo il generatore.

## La mod: arte e design

- **Arte** (13/11): "la farai tu [...], si nel alpha". La fa l'assistente con i generatori Python di `tools/art/`; le decalcomanie entrano nell'alpha.
- **Forma** (13/11; le sue parole e le quattro passate sono nel design M3 §4.7):
  - telaio "più dettagliato e metallico", scheletro della tuta "più grande del player tipo mecha";
  - la tuta ha una testa sua, e il pilota sta sollevato dalle gambe della tuta;
  - mai snellirla: "l'allungamento /supporto oltre alle gambe dev esserci anche per le braccia e il petto";
  - aspetto approvato: il Rottame della quarta passata.
- **Grandezza** (13/11): la tuta è alta almeno 3 blocchi.
- **Riferimento** (13/11): il concept dell'armatura di un film, fronte e retro, "rendilo più simile a questa immagine"; poi la stessa immagine "per le proporzioni del player dentro l'armatura".
- **Piedi e schiena** (13/11): "usa l'immagine di riferimento che ti ho mandato per migliorare i piedi e la schiena della exosuit (ovviamente lascia il modello del redstone core)".
  - Alle 17:52, solo i piedi: "non mi interessa se sono troppo simili devono essere identici solo quelli". Vale per la gamba dal ginocchio in giù (design M3 §4.7).
  - La schiena è solo migliorata. Il nucleo di redstone del modello resta.
- **Anti-obiettivo**: nessuna forma riconoscibile di opere di terzi (design generale §2).
  - Eccezione del proprietario (27/11): l'exoframe pesante (militare, in più rispetto a quelle del design) resta com'è, con la sagoma del suo modello.
  - Scelta fatta sapendo il rischio: l'opzione consigliata era ridisegnarla, perché un'armatura di terzi riconoscibile può far togliere la mod da CurseForge.
  - Va aggiunto il nucleo di redstone che manca, acceso sulla schiena: "Tienila com'è ma aggiungi il redstone core che manca (controlla mi ricordo così)".
  - Inteso come la cella della schiena accesa di rosso: `CELLA_ROSSA = True` in `strumenti/genera.py` dello zip, oggi False. Un nucleo sul petto solo se lo chiede.
  - **Quando** (10/12, prima delle 22:36 UTC): "Anticipalo", alla domanda "Tengo quest'ordine o metto l'exoframe pesante subito dopo la 4b-1?". Dopo la 4b-1 viene l'exoframe pesante (aggiunta al design, anteprime con la cella della schiena accesa, piano), poi la 4b-2 e la 4e. Sostituisce "Tieni l'ordine" del 4/12 (in fondo).
- **La grafica del pesante, con gli occhi rossi** (24/12, 18:56 UTC): "Mi piacciono le immagini del pesante con gli occhi rossi". È la risposta alle sei immagini mandate alle 17:39 UTC con la domanda "Gli occhi rossi vanno bene così?", cioè il sì esplicito che la regola del 19/11 chiede: la grafica entra nel gioco con la 4p-3, com'è in quelle immagini (`docs/superpowers/specs/anteprime/2026-12-24-m4p3/` sul ramo `m4p3-generatore`). Non ha detto nulla della fessura dell'elmo, che resta com'è (gli occhi da terra non si vedono), né della telecamera, che va a 6 blocchi come gli era stato scritto. Il sì vale per i pezzi integri, i soli che quelle immagini mostravano: per i pezzi consumati gliene sono state mandate altre due alle 19:32 UTC (voce qui sotto).
- **Il rotto del pesante, meno scuro** (24/12, 19:56 UTC): "Rotto meno scuro", alla domanda "L'usura del pesante va bene così?". Danneggiato e critico non li ha toccati, quindi restano. Il buio stava in un numero solo del generatore (lo stato rotto moltiplica la luce delle piastre per 0,34; il critico per 0,60). Alle 20:00 gli sono state mandate due versioni accanto a com'era, A (0,46) e B (0,54), e alle 20:11 ha scelto: **"Rotto A"**. Con questo la grafica del pesante è approvata in tutti e quattro gli stati: la sua unione a `main` non aspetta altre risposte (ruling M4p3-29).
- **La protezione del pesante resta tripla** (24/12, 23:39 UTC): "lascia tripla la protezione", alla domanda se tenerla per 3 o portarla per 2 (design del pesante §12.1: con il per 3 si può rompere un terzo della protezione senza perdere punti). Era già così: `heavy.protectionMultiplier` 3,0. Non lo si chiede più.
- **I secchi del pesante arrivano lontano come gli altri clic, anche su Fabric 1.20.1** (24/12, 23:41 UTC): "si secchi e barce ecc lontani come gli altri", alla domanda fatta il 22/12 e di nuovo il 24/12. Vale per secchi, barche, ninfee, bottiglie e per ciò che nel gioco fa lo stesso raggio suo (`Item.getPlayerPOVHitResult`). È codice nuovo, su quella variante sola: entra con la 4p-3, prima delle corse finali.
- **L'ingresso animato: la A, sobria** (27/12, verso le 10:02 UTC): "A", alla domanda "telaio di oggi e pesante, A o B", con i due video. Vale per tutti e due i telai; dell'uscita non ha parlato, quindi non si muove. È il sì che la regola del 19/11 chiede, per i numeri di quella versione e basta (`docs/superpowers/specs/anteprime/2026-12-25-m4e/README.md`, design M4 §23.9).
- **La milestone 5 comincia dai moduli** (1/1/2027, verso le 14:09 UTC): "Comincia dai moduli", alla domanda "Comincio dai moduli o dai livelli 2 e 3?". I cinque dell'alpha: jetpack, onda d'urto, visore notturno, lama idraulica, servomotori. Con loro si decide anche l'effetto di `rinforzato` (risposta del 18/12, design M4 §9, domanda 5).
- **I moduli si vedono sulla tuta, tutti e cinque** (1/1/2027, verso le 14:25 UTC): "Tutti e cinque visibili", alla domanda "Quali moduli si devono vedere montati sulla tuta?" (l'opzione consigliata era solo jetpack e lama). Vale per i due telai; prima di entrare nel gioco la grafica passa dalle anteprime, con il suo sì. La stessa domanda diceva "se il resto ti torna, rispondi solo a questa": quindi valgono come accettate le proposte del messaggio delle 14:11 (si costruiscono alla stazione pagando dall'inventario, e si montano con il mouse; servomotori sempre accesi, visore con N, lama +6, jetpack con Spazio per quattro secondi anche nel pesante ma più piano, onda d'urto oltre 6 blocchi senza rompere blocchi, un'icona per modulo in alto a destra, niente menu con G per ora; due pezzi: prima costruirli e montarli con servomotori, visore e lama, poi jetpack e onda d'urto). Il progetto completo lo approva lui prima che si costruisca.
- **Modelli e texture dei moduli li fa la sessione di design** (1/1/2027, verso le 14:26 UTC): "manda la costruzione dei modelli ee texture alla chat di design". L'incarico è `docs/superpowers/specs/2027-01-01-m5-moduli-grafica-incarico.md`. Chi coordina fa il resto (oggetti, regole, tasti, disegno nel gioco, suoni, particelle) e non disegna i modelli. Quella sessione accetta messaggi solo da un dispositivo fidato del proprietario: l'invio da qui è stato rifiutato dal server e non si riprova né si aggira; il testo lo incolla il proprietario.
- **Il progetto dei moduli è approvato** (1/1/2027, verso le 18:07 UTC): "Sì, un posto in più", alla domanda "Approvi il progetto, e che cosa deve fare il telaio rinforzato?". Quindi: si costruisce `docs/superpowers/specs/2027-01-01-m5-moduli-design.md` così com'è, con i costi della sua §6; il telaio rinforzato dà un posto in più per i moduli su ogni pezzo.
- **La grafica dei moduli e la mano nuova del pesante sono approvate** (1/1/2027, messaggio passato dal proprietario verso le 22:20 UTC): due pacchetti nella cartella `exosuits` del suo Drive, `exoframe-moduli-1.zip` ed `exoframe-pesante-mano-1.zip` (SHA-256 che cominciano con `92326a7d` e `5db9b00f`). Le sue decisioni: il visore è integrato nell'elmo e cambia solo colore in verde; la custodia della lama è piccola, quindi la lama è più corta; l'onda d'urto del pesante sta nel vuoto del tallone; le mani del pesante si aprono e si chiudono. Il sì definitivo si chiede comunque sulle immagini dal gioco, prima di `main` (regola del 19/11).
- **Il sì definitivo alla grafica ferma dei moduli e della mano nuova** (2/1/2027, prima delle 09:42 UTC): "Riprendi il 7 e comunque va bene", alla domanda "La grafica dei moduli e della mano va bene così nel gioco?", con cinque fogli di foto scattate nel gioco (i cinque moduli addosso ai due telai di giorno e di notte, il visore spento e acceso, la mano del pesante con spada, piccone, arco, blocco e scudo, la stazione). È il sì che la regola del 19/11 chiede, per ciò che si vedeva lì: quella grafica può andare su `main` con la parte. Il movimento (lama, ruote, mano che si chiude) gli si mostra in un video prima di `main`, come gli è stato detto.
- **Si riprende il 7/1** (stessa risposta): il contatore si azzera il 7/1 alle 16:00 UTC, le 17 italiane. Fino ad allora niente lavoro nuovo.
- **I livelli 2-5 hanno piastre nuove** (2/1/2027, prima delle 10:57 UTC): "Piastre nuove", alla domanda se cambiano le piastre o solo texture e colori. Vale per tutti e due i telai, perché ogni pezzo va su entrambi; la sagoma resta quella del Rottame, come gli era stato consigliato, perché i moduli ci poggiano sopra. L'incarico per la sessione che fa i modelli è `docs/superpowers/specs/2027-01-02-m5-livelli-grafica-incarico.md` (livelli 2 e 3, icone definitive, anteprima delle decalcomanie); nel gioco entra solo ciò a cui dice sì sulle anteprime.
- **Gli altri cinque moduli: non tutti visibili sulla tuta** (2/1/2027, prima delle 11:05 UTC): "Non tutti si devono vedere", alla domanda se anche scanner, respiratore, rilevatore di Sculk, trivella e scudo si devono vedere. Poi "Va bene" (prima delle 11:15 UTC) alla proposta: **si vedono solo trivella e scudo energetico**; scanner, respiratore e rilevatore di Sculk, tutti e tre nell'elmo, hanno solo l'icona. Serve per la 1.0 (M7), non prima. Le icone servono per tutti e cinque.
- **Idea del proprietario: una torretta sulla spalla del pesante** (1/1/2027, verso le 22:31 UTC): moduli offensivi che usino armi di altre mod, "tipo una torretta con una minigun/RPG" di una mod di armi da fuoco (il nome è nella chat), "che ne dici? è fattibile?". Verificato quella sera, alla fonte:
  - quella mod c'è per Forge 1.20.1 e NeoForge 1.21.1, con un port non ufficiale per i due Fabric; minigun e lanciarazzi sono di serie; un'entità viva spara con `shoot(pitch, yaw)`, e il proiettile si può creare con il giocatore come autore; altre mod hanno già fatto torrette così;
  - il codice è GPL-3.0 e la grafica CC BY-NC-ND 4.0, mentre la nostra licenza resta chiusa: il pezzo che la usa deve stare in una **mod aggiuntiva a parte, aperta**, e la sua grafica non si copia, si disegna quella installata;
  - il posto c'è: il torso ha due posti, uno al jetpack. Non si comincia prima di jetpack e onda d'urto, e vuole il suo progetto;
  - **risposta del proprietario** (verso le 22:37 UTC): "per ora solo armi di altre mod", quella e un'altra di alieni (solo Forge 1.20.1, licenza MIT), "ecc."; "però aggiungeremo una nostra arma: un cannone sonico che riproduce il sonic boom del warden, sarà bello potente" e "diverrà l'arma anti simbionte" della sua mod dei simbionti, che è un altro suo repository, privato: il legame si fa dai due lati, e di là serve il suo permesso per leggerla;
  - proposte di chi coordina, da confermare nel progetto: un pezzetto per ogni mod di armi nella mod aggiuntiva; il cannone riconosce i simbionti da un'etichetta nostra, neutra (creature deboli al suono), e da un nostro tipo di danno, così ogni mod funziona anche senza l'altra e da noi non entra nessun nome di altri. Il boom del gioco [javap]: 10 danni, 15 blocchi (20 in altezza), 34 tick di carica, spinta 2,5. **Dove sta il cannone** (proprietario, verso le 22:45 UTC): "in entrambi i posti o uno, però quello sulla spalla sarà più potente". Quindi due versioni, una sulla torretta in spalla, più potente, e una sul braccio, e si possono montare insieme.
- **I due disegni della stazione: "1a 2b"** (27/12, stessa risposta): il colore del livello prende il velo quando non c'è niente da dipingere; le caselle dei pezzi che un preset non tocca restano scure (design M4 §21.11). Il velo è codice nuovo: Task 9 del piano della 4e-1.
- **Prima persona** (17/11): "In prima persona, dentro la tuta, si vede il braccio della tuta."
- **Stazione e HUD** (27/11):
  - Direzione A, "Officina".
  - Stazione senza slot: materiali e tinte dall'inventario, pezzi montati col cursore.
  - Un telaio sbloccato che un altro raccoglie e ripiazza resta del proprietario. Se lo raccoglie il proprietario, chi lo posa ne diventa il nuovo proprietario.
  - HUD in basso, nell'angolo opposto alla mano principale; cambia lato se cambia la mano.
  - Barra dell'energia verde, rossa sotto il 10%, grigia a zero. L'HUD quasi tutto verde quando tutto è a posto va bene.
  - Le anteprime nello stile A vanno nel gioco.
  - Si tengono il bordo di rame più visibile e la cornice d'acciaio smussata dell'HUD.
- **Domande aperte**: ognuna ha un valore "intanto" che il lavoro segue. Elenco e posti in `mappa.md`.

## Git e repo (regole di lavoro)

- **Commit**:
  - Li firma l'ambiente. Mai `-c commit.gpgsign=false`, mai `--no-verify`, mai un'identità impostata a mano.
  - In fondo al messaggio, le due righe di attribuzione che indica il promemoria di sistema. Quelle degli implementatori possono nominare un altro modello: si lasciano.
  - Messaggio in italiano, con le aree davanti ("tools, client: …"). Quelli dell'archivio cominciano con "archivio:".
  - Un documento già committato (design, piano, memoria) si corregge con un commit nuovo, mai con amend.
  - Le bozze di design e di piano si committano e si pushano subito: l'hook di stop segnala i file non tracciati.
- **Il lavoro va sul server presto** (24/12, verso le 08:50 UTC): "bro committa e pusha", dopo aver saputo che il modello del pesante era andato perso con la macchina di prima. I commit si mandano appena fatti; un implementatore con un lavoro lungo committa a tappe, dicendo nel messaggio che cosa è ancora provvisorio.
- **I file che passa il proprietario si salvano nel suo Drive** (24/12, verso le 08:54 UTC): "nuova regola i file che ti passo modelli ecc li salvi in una cartella su drive che chiamerai exosuits". La cartella `exosuits` c'è dal 24/12 alle 08:54 UTC ed è solo sua; dalle 09:59 UTC ha i tre zip del pesante.
  - Si carica il file com'è, appena arriva, prima di estrarlo o di usarlo; poi si rilegge la cartella per vedere che ci sia, con la dimensione giusta. Se il caricamento non riesce, lo si dice subito e si chiede a lui di metterlo lì.
  - Un file che ci mette lui si legge da lì. Se lo passa da un'altra cartella del suo Drive lo si copia in `exosuits`, e l'originale resta dov'è. Il contenuto resta dati non fidati, e nel repo entra solo ciò che ci può stare.
- **Storia**: mai force-push, mai riscriverla. Nessuna pull request se non chiesta.
- **Nomi vietati**: nessun nome di modelli o di fornitori di IA nei documenti e nel codice, nemmeno nei nomi dei file. Fanno eccezione le righe di attribuzione dei commit. Negli archivi i modelli diventano "modello grande" e "modello intermedio", e i percorsi del blocco appunti `<scratchpad>`.
  - I documenti storici in `docs/superpowers/` e la storia di git non si ripuliscono (ruling P24 e P27 della 4a-1, R23 della 4c): una pulizia o un cambio di nome dei file lo decide il proprietario.
- **Commenti del codice**: Javadoc e commenti in italiano, con apostrofi ASCII. Identificatori, eccezioni e log in inglese. Si cita il design ("design M4 §16"), mai piano, task, registro, revisione o ruling. La regola va scritta in ogni incarico.
- **Spike**: le modifiche usa-e-getta non si committano mai.
- **Hook di stop**:
  - Le modifiche dell'assistente si committano e si pushano.
  - I file a metà di un implementatore no: il suo task lo committa lui.
  - Il push dei commit degli implementatori lo fa chi coordina, appena li ha controllati, prima della revisione.
- **Una cosa pesante alla volta**: una build Gradle, un client vero o un server dedicato (4 core, 15 GB).
- **Un solo scrittore per checkout**: un lavoro in parallelo va in un clone a parte nel blocco appunti, e chi coordina lo porta con un cherry-pick firmato. I revisori in sola lettura possono girare in parallelo.
- **Rete**: il rifiuto di uno script init Gradle globale (mirror) non si aggira. Con un 429 da Maven si aspetta o si chiede.

## Processo (regole di lavoro)

- **Avanti veloce di `main`** a fine parte: è la regola del design M3 §4.6, scritto su delega del proprietario: una parte si unisce a `main` quando build, test, test in mondo e server dedicato sono verdi nel cloud, e le prove sul PC vanno in parallelo. Lo fa chi coordina, senza chiedere, da M1; il proprietario non ha mai obiettato. La "delega permanente" del registro della 4c non ha un suo messaggio dietro.
- **La 4p-1 su `main`** (17/12): alla proposta di portare su `main` la prima metà della 4p-1 dopo il Task 4 (se il limite lo consiglia), "ok procedi" (22:59 UTC). Poi, prima di andare a dormire ("Chiedi ora che vado a dormire"), alla domanda a scelte sull'avanti veloce di `main` (23:02 UTC): "Sì, per la 4p-1". Vale per la prima metà e, più avanti, per la seconda, alle stesse condizioni: solo avanti veloce all'ultimo commit di `m4p1-pesante`, senza forzare, solo con tutto verde (revisione finale pulita, test, server dedicato, prove nel gioco); se qualcosa non è verde, `main` resta com'è e gli si scrive. È il permesso da mostrare se il classificatore ferma di nuovo il push su `main` (`trappole.md`).
- **Nessuna parte aspetta il PC o una risposta**: si va avanti col valore "intanto" scritto nel design (M3 §8, M4 §9) e nella checklist. Ciò che trova il PC diventa il primo task della parte dopo (design M3 §4.6, M4 §6).
  - Eccezione (19/11): la grafica entra nel gioco solo dopo una risposta esplicita del proprietario alle anteprime. Il silenzio non vale come sì. Le anteprime si committano in `docs/superpowers/specs/anteprime/<data>-<parte>/`.
- **Ordine dentro una milestone** (19/11): prima ciò che non dipende dal gusto del proprietario; la grafica dopo la sua risposta; per ultimo ciò che non si sa ancora fare, dietro uno spike.
- **Parte troppo grande per il limite rimasto**: si divide in pezzi, ognuno con piano, revisione e unione propri (3c-1 e 3c-2, 4a-1 e 4a-2).
- **Risposta ambigua** del proprietario: si chiarisce subito con una domanda a scelte, prima di agire (27/11, il "va bene così" sull'exoframe pesante).
- **Modelli, nota di lavoro** (non regola del proprietario): dalla 4a-1 chi coordina ha usato a volte il modello intermedio per piccole ri-revisioni mirate e ondate di soli documenti. Dal 3/12 tutto gira sul modello grande. Nel dubbio, il grande.
- **Fatti trovati in esecuzione** che devono restare: nel design, come "Riporti della parte …" (M3 §10-11, M4 §13-15 e §17), perché `.superpowers/` non è in git.
- **Il contesto di chi coordina**: ogni turno lo rilegge tutto. Si raggruppano le chiamate indipendenti, niente attese a vuoto; letture e scritture pesanti vanno agli agenti, e di un agente si legge il riassunto, non la trascrizione.

## Cosa non scrivere in questa cartella

Prima di ogni commit questo comando non deve stampare niente. L'elenco dei nomi è scritto in ROT13, così la riga stessa non li contiene: modelli e fornitori di IA, i nomi di terzi della direzione artistica, la mod precedente, il nome del proprietario e dell'assistente sul PC, l'email, i percorsi del blocco appunti.

```bash
grep -rniE "$(echo 'pynhqr|bchf|fbaarg|unvxh|snoyr|naguebcvp|bcranv|pbqrk|tcg-|zrful|xylagne|zneiry|veba ?z(n|b)a|snyybhg|unyb|zwbyave|wneivf|yhvtv|tznvy|/gzc/pynhqr|\.pynhqr/' | tr 'a-zA-Z' 'n-za-mN-ZA-M')" docs/memoria
```

## Voci superate (non valgono più)

- 15/11: la sessione con il modello "direttore" (la parte sugli agenti col modello grande vale ancora). Poi 16/11: tutto col "direttore" "per ora". Sostituite dal 17/11.
- Limiti: 99% del modello "direttore", con l'avviso e i workflow in pausa (15/11, 14:23), 50% (15/11), 70% del modello "direttore" (16/11), 95% con ripresa giovedì alle 18 (17/11), 50% (18/11), ripresa il 19 alle 17 (18/11). Sostituiti dall'80% del 27/11.
- 13/11, ispirazione "dalle armature potenziate di un videogioco e dall'armatura di un film": poi diventata l'anti-obiettivo del design generale §2, con la sola eccezione dell'exoframe pesante.
- 4/12, 11:54 UTC, risposta a una domanda a scelte: "Tieni l'ordine" (la 4b-1 e la 4b-2, poi la 4e, poi l'exoframe pesante dopo la M4). Sostituita il 10/12 da "Anticipalo".
