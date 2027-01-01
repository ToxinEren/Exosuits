# SDD ledger — plan: docs/superpowers/plans/2026-12-25-m4e1-primo-istante.md

Memoria di chi coordina: docs/memoria/LEGGIMI.md e regole.md. La preparazione sta in ../m4e-preparazione/ e nel repo, docs/superpowers/specs/ricognizioni/2026-12-25-m4e/. Ore in UTC, da `date -u`. Spec: docs/superpowers/specs/2026-11-19-m4-stazione-design.md §23 (e §21.4, §21.11 per il Task 9); design del pesante §12.14 e §13.

## Dove si lavora
- Il ramo del pezzo è `m4e-primo-istante`, nel checkout /home/user/exosuits (solo chi coordina), nato da `m4b2-verniciare` a `db465a4` il 31/12 alle 17:16. Ogni task ha un clone suo in `<scratchpad>/m4e1/cloni/` (git clone del checkout, più una copia di `.gradle`); i commit tornano sul ramo con un cherry-pick firmato, appena controllati, e si pushano.
- Il posto pesante: `modelli/posto.sh` (lucchetto `<scratchpad>/m4e1/posto.lock`).
- Il proprietario, 31/12 verso le 17:10: "riprendi". Tetto 0,80 del contatore dei sette giorni (regola del 27/11, vale dopo ogni azzeramento), implementatori nuovi fino a circa 0,75. Azzerato il 31/12 alle 16:00, il prossimo il 7/1 alle 16:00. L'altro suo progetto si ferma da sé al 40% dello stesso contatore: non era ancora arrivato quando ha scritto "riprendi".
- Ultracode è spento dal 27/12: agenti singoli, niente Workflow senza una sua richiesta.

## Controllo prima di partire (pre-flight)
- I Task 1-8 li hanno provati due verificatori e un ri-revisore il 25/12 (corse `wf_080d76f9-bec` e `wf_d1c29a13-3fa`): quindici rilievi più quattro, tutti corretti nel piano (`3a92bf1`, `ba3af6c`).
- Il Task 9 è nato dopo (`f69c654`, 27/12), controllato da chi coordina:

| Coppia o task | Che cosa dà il primo, che cosa usa il secondo | Trovato |
|---|---|---|
| 9-1 | `tools/client/README.md`: il 1 i passi e la sequenza nuova, il 9 le righe di `m4b_shots.sh` | conflitti di solo testo: vanno insieme, in due cloni (ruling P1) |
| 9-7 | il 7 rifà `m4b` sulle quattro varianti, con lo scatto e il controllo nuovi | d'accordo |
| 9-8 | la checklist `m4b-riparare-verniciare.md` la cambia il 9, non l'8 | d'accordo |
| 9 | il confronto fra cella scelta e pezzo scelto dà 0 sul codice di oggi: i colori del livello sono gli stessi (senza pezzi scelti si usa il primo montato) | torna |
| 9 | `film.py --selftest` fra i comandi di fine task, e nel suo clone non c'è | detto nell'incarico: si salta |

Ruling P1: il Task 9 parte insieme al Task 1, anche se la tabella del piano lo mette con i 2-6 — non condividono altro che un README — se sbagliato: un conflitto di testo.

## Diario
- Budget probe: 0.04 at 17:11 UTC (31/12).
- 17:18 UTC: lanciati Task 9 (clone `velo`, ramo `m4e-velo`, agente <agente>) e Task 1 (clone `strumenti`, ramo `m4e-strumenti`, agente <agente>), BASE `db465a4`.
- 17:56 UTC: Task 9 consegnato, `478b803` nel clone, `5bfce01` sul ramo (firma, nomi, percorsi: a posto; codice letto; lo scatto è uguale al riquadro A approvato). 589 / 353 sulle quattro varianti; `velo-livello` 0 pixel sul codice di prima, 320 e 320 dopo (soglia 160). 17:56: in revisione (`review-db465a4..478b803.diff`).
- Nota per il Task 7: dopo le corse sulle quattro varianti si aggiornano le tre frasi che dicono `velo-livello` provato solo su 1.21.1-neoforge (testa di `m4b_shots.sh`, README del client, checklist 4b); se `cella-scelta` diventa uno scatto di riferimento si aggiunge agli elenchi della checklist e del README.
Ruling P2: il Task 6 parte prima del 2, e prima che il cancello si chiuda — non condivide file con l'1 e il 2, è un rimedio della 4p-2 che vale da sé, e il posto delle build è libero mentre l'1 scrive gli script — se sbagliato: un conflitto di testo in `docs/compat.md`, e un rimedio in più su `main` anche se il resto si ferma.
- 17:57 UTC: revisione del Task 9 pulita (nessun Critico, Importante o Minore). ⚠️ risolti: le tre varianti che mancano le fa il Task 7 (nota qui sopra, con le durate dei controlli da rileggere: 76 s misurati contro 38-45 scritti); la corsa rossa con il nome vecchio del controllo ha le stesse misure; le prove con il difetto piantato hanno le immagini e i numeri nel rapporto.
Task 9: complete (commits 478b803 nel clone, 5bfce01 sul ramo; review clean)
- 17:57 UTC: Task 6 lanciato (clone `portale`, ramo `m4e-portale`), BASE `9058edb`; attesi 589 / 355.
- 18:03:57 UTC: la macchina si è riavviata da sola; i due agenti hanno continuato, l'1 ha rifatto da capo la corsa interrotta.
- 18:44 UTC: Task 1 consegnato con riserve, `7af4351..317bcad` nel clone, `cc0e9e2..d046082` sul ramo. **Cancello passato** alla prima corsa sulle due varianti (52 film, 0 fotogrammi persi): ingressi storti 12 su 12 e 12 su 12, vuoti 3 e 2, uscite `altri` 12 e 21; `fermo` tutto `dopo`, centro entro 1 pixel. In revisione dalle 18:46.
Ruling P3: il telaio appena nato, che il gioco disegna girato fino al primo tick (`Entity.recreateFromPacket` non tocca `yRotO`; 10 uscite su 24), si corregge nel Task 2, in `ExoframeEntity`, con un test in mondo in più (357 dopo il 2, 369 alla fine) e le uscite filmate già lì — verificato nel bytecode e nei fotogrammi — se sbagliato: un metodo ridefinito di tre righe da togliere.
Ruling P4: accettate le tre differenze del Task 1 dal brief (le opzioni di ffmpeg, il giocatore `Comparsa`, i controlli in più): senza, la ripresa perde fotogrammi e i capelli rossi contano come luci — se sbagliato: nulla, gli esiti sono nel rapporto.
- 18:47 UTC: Task 6 consegnato, `5c704de` nel clone, sul ramo 70a2880; 589 / 355 sulle quattro varianti. In revisione. Task 2 lanciato alle 18:47 (clone `slot`, ramo `m4e-slot`, BASE `c539448`); attesi 589 / 357.
- Task 6: minor (deferred): il Javadoc di `compat/FrameAttributes.java:14` ha la stessa imprecisione sul ritorno dall'End corretta in `SuitTick` (su 1.21.1 solo il primo è un oggetto nuovo).
- 18:48 UTC: revisione del Task 1 approvata (nessun Critico né Importante, sei Minori). ⚠️ "una corsa vera non lascia nulla di vivo": lo provano gli stati d'uscita e i processi guardati con un gioco finto, e le corse vere di `client_shot.sh` usano la stessa `cleanup` da sempre: basta.
Task 1: complete (commits 7af4351..317bcad nel clone, cc0e9e2..d046082 sul ramo; review clean)
- Task 1: minor (deferred → Task 7): nelle uscite le luci non contano, quindi un telaio nato girato di poco vale `dopo`: scrivere il limite in testa a `m4e_shots.sh` e nel README ("Non prova").
- Task 1: minor (deferred → Task 7): il riferimento di `uscita` è l'ultimo fotogramma (un doppio che resta fino in fondo passa dopo `uscita-6`), e `whole()` non guarda l'ordine: un `prima` dopo il primo `dopo` passa. Rimedio: un riferimento del telaio solo, e nessun `prima` dopo il primo `dopo`.
- Task 1: minor (→ Task 2, detto all'agente): i due commenti di `measure_lib.sh` (testa e :456-457).
- Task 1: minor (deferred → Task 7): il caso di `--selftest` "senza ffmpeg si ferma solo chi filma" senza un rosso citato; `film()` in `m4e_shots.sh` butta la riga ERRORE di `film.py` (2>/dev/null); `wait` senza limite in `end_film`.
- Budget probe: 0.10 at 18:47 UTC.
Ruling P5: anche il Task 5 parte prima del 2 e del 3 — tocca `unmount` in `FrameInteractions`, il 3 vi tocca `clientResult` ed `enter` — se sbagliato: un conflitto di testo.
- 18:48 UTC: Task 5 lanciato (clone `smonta`, ramo `m4e-smonta`), BASE `8376c5d`; attesi 589 / 358. Gli passa anche il Javadoc di `compat/FrameAttributes.java:14`.
- 18:49 UTC: revisione del Task 6 approvata (nessun Critico né Importante, quattro Minori di testo). ⚠️ risolti: `film.py --selftest` girato sul ramo dopo l'unione (OK film, 18:46); i testi in comune con il Task 5 li unisce chi coordina; il Javadoc di `FrameAttributes` è passato al Task 5.
Task 6: complete (commits 5c704de nel clone, 70a2880 sul ramo; review clean)
- Task 6: minor (deferred → Task 8), quattro frasi: (1) checklist `m4p2-…:54`, design del pesante §12.14 e `compat.md` "Restano due casi": su un tappeto o uno strato di neve si sale di 1/16 anche con posto di lato; (2) la stessa voce della checklist apra con "Con i jar di prima della parte 4e-1"; (3) lo 0,4 è per asse, in un angolo lo spostamento può essere maggiore (§12.14 e checklist); (4) §13 "Nel gioco lo provano i test in mondo … con gli stessi numeri": nominare i casi provati (colonna, muro, tappeto, affondato, barca).
- 19:32 UTC: Task 2 consegnato, `baf2031..8cc9d40` nel clone, `d04be16..d64d204` sul ramo; 589 / 357 (sul ramo, con il Task 6, 359). Uscite pulite 24 su 24 (1.21.1-neoforge e, in più, 1.20.1-fabric); negli ingressi nessun vuoto. Codice letto. In revisione.
- 19:33 UTC: Task 3 lanciato (clone `annuncio`, ramo `m4e-annuncio`), BASE `6b09437`; attesi 596 / 366.
- Task 2: minor (deferred → Task 8): passo 14 di `m3b-entrare-e-uscire.md` (riga 126) e design del pesante :1001, l'attimo senza tuta: già nell'elenco del Task 8.
- 19:35 UTC: revisione del Task 2 approvata (nessun Critico né Importante, tre Minori). ⚠️ risolti: che il telaio nasca da `recreateFromPacket` anche su 1.20.1-forge e 1.21.1-fabric lo dicono il bytecode dei quattro jar e i test sugli ordini, e lo filma il Task 7; i due testi vecchi sono già nell'elenco del Task 8.
Task 2: complete (commits baf2031..8cc9d40 nel clone, d04be16..d64d204 sul ramo; review clean)
- Task 2: minor (deferred → Task 7): il commento di `m3b_shots.sh:18-20` dice ancora che gli slot arrivano al tick dopo.
- Task 2: minor (chiuso dal Task 3): nessun EQUIPMENT per un ingresso rifiutato lo controlla `refusedEnterAnnouncesNothing`; per un'uscita rifiutata si guarda alla revisione finale.
- Task 2: minor (→ Task 3, nell'incarico): il Javadoc di `GameTestKit` senza `SuitMotionGameTests`.
- 19:36 UTC: Task 5 consegnato con riserve (`11a29dd`, `18c2212`, `202bf48` nel clone), 589 / 358; codice letto. La riserva: ciò che cade ai piedi si riprende dopo 2 s e, se la mano è l'unico posto, torna in mano; con clic più lenti di circa quattro al secondo non si finisce mai [simulato].
Ruling P6: a ciò che cade smontando da dentro (`Room.NOT_THE_HAND`) un ritardo di raccolta di 200 tick, non 40; da fuori e alla stazione resta 40 — chi gioca fa clic brevi, e senza il rimedio vale solo per chi tiene premuto — se sbagliato: dieci secondi d'attesa per riprendere i pezzi, una costante da cambiare. Design M4 §23.3 aggiornato. Rimandato allo stesso implementatore.
- Task 5: note per il Task 8: `README.md:11` dice ancora "servono otto posti liberi nell'inventario, mano compresa"; un passo della checklist nuova sullo smontaggio da dentro dice di lasciare il tasto quando il telaio è in mano.
- 19:50 UTC: Task 5 completato con il ritardo di raccolta (`b2f1e0a`; rosso con 40 tick al passo di dieci), quattro commit sul ramo; 589 / 358 (sul ramo, con 2 e 6, 362). In revisione. Il limite vero, misurato: con la sola mano libera dieci secondi in tutto dal primo oggetto caduto, cioè 1,2 s a clic con l'armatura custodita, 1,4 senza.
- Budget probe: 0.16 at 19:50 UTC.
- 19:52 UTC: revisione del Task 5: un Importante (nessun test fissa i 200 tick), tre Minori di testo. Giro 1 mandato allo stesso implementatore (FIX_BASE `b2f1e0a`). ⚠️: `README.md:11` è già fra le note del Task 8; i passi a clic lenti di `compat.md` vengono da simulazioni, detto nel testo.
- Task 5: minor (deferred → Task 8), `docs/compat.md`: (:534) ciò che resta a terra sparisce dopo cinque minuti, e ora con l'inventario pieno ai piedi restano fino a dieci oggetti; (:534) in creativa, passati i dieci secondi, il primo oggetto va in mano e gli altri calpestati si cancellano; (:531) "chi ha la tuta addosso" → "chi non può indossarlo", perché vale anche a piedi con lo slot occupato.
- 20:04 UTC: Task 5, giro 1 consegnato (`679c851` nel clone, `3789d71` sul ramo): il test vuole i 200 tick esatti, rosso con 100 e con 1000; 358 sulle quattro varianti. In ri-revisione dalle 20:04.
Task 5: fix round 1/5 (1 addressed, 0 open; commits b2f1e0a..679c851)
Task 5: complete (commits 11a29dd..679c851 nel clone, 655452a..3789d71 sul ramo; review clean dopo il giro 1)
Ruling P7: il Task 4 parte sopra il commit di codice del 3 (`36992f7`), mentre girano i suoi filmati — del 3 usa solo `sinceEntry` — se sbagliato: un commit da riportare avanti nel clone del 4.
- 20:06 UTC: Task 4 pronto nel clone `mani` (ramo `m4e-mani`), BASE `f3abfe8` (il ramo a `3789d71` più `36992f7`); attesi 600 / 369.
- 20:07 UTC: Task 4 lanciato (agente <agente>).
- 20:30 UTC: Task 3 consegnato, `36992f7` e `b7bc706` nel clone; sul ramo con conflitti zero; 596 / 366 nel clone (sul ramo 596 / 369). Filmati puliti 26 su 26 su 1.21.1-neoforge, 1.20.1-fabric e, in più, 1.21.1-fabric: 36 ingressi e 36 uscite senza un fotogramma sbagliato. 19 difetti messi apposta, tutti presi. Codice letto. In revisione.
- Task 3: note per il Task 8: `m3b-entrare-e-uscire.md` righe 93 e 126 (la tuta di lato per un attimo); per la checklist: ciò che vede un altro giocatore non l'ha guardato nessuno.
- 20:33 UTC: revisione del Task 3 approvata (nessun Critico né Importante, due Minori). ⚠️ risolti: ciò che vede un altro giocatore va alla checklist; `suit_motion` su 1.20.1-forge lo filma il Task 7.
Task 3: complete (commits 36992f7..b7bc706 nel clone, 68354c1..ef6d8d3 sul ramo; review clean)
- Task 3: minor (deferred → ondata finale): nessun test prova che il conto vero non sopravviva a una rinascita (`SuitMotion.ENTRIES`, chiavi per identità): in mondo, `accept` su un finto, `respawn`, `sinceEntry` infinito; anche dentro un test che c'è già.
- Task 3: minor (deferred → Task 8): fra i limiti noti di `compat.md`, un server dedicato con `entity-broadcast-range-percentage` sopra 100: oltre 160 blocchi si vede il telaio ma non arriva l'annuncio, e chi entra scivola come prima.
- 21:27 UTC: Task 4 consegnato con riserve, `0cfc133`, `b924c88`, `2aac9c2` nel clone; sul ramo senza conflitti; 600 / 369. `m4e_shots.sh` 28 su 28 su 1.21.1-neoforge e 1.20.1-fabric. Codice letto. In revisione.
Ruling P8: accettate le scelte del Task 4 sulla misura (ingresso in prima persona da tre blocchi, clic un secondo dopo l'inizio, finestra [100, 200) ms, soglia minima su `riposo`) — il gioco rialza la mano 250 ms dopo il primo tick e il primo fotogramma senza telaio può essere già di un tick dopo — se sbagliato: un controllo che può cadere per un fotogramma in ritardo; il `.csv` lo dice.
- La riga con un nome segnalata alla consegna è una frase vecchia del design M3, ritoccata altrove: lasciata com'è (i documenti storici non si ripuliscono).
- 21:28 UTC: partono insieme la revisione del Task 4 e l'ultima revisione, in due (codice: `finale/codice.diff`, 416 kB; strumenti: `finale/strumenti.diff`, 260 kB), da `9e1bc38` a `97c6d34`, sul modello della sessione. I rilievi di tutte e tre vanno in una sola ondata.
- 21:30 UTC: revisione del Task 4 approvata (nessun Critico né Importante, due Minori). ⚠️ risolti: i film delle mani sulle altre due varianti li fa il Task 7; schermata, morte e uscita dal mondo durante il conto lette nel codice (anche da chi coordina), e vanno in una voce della checklist; `m3b_shots.sh:18-20` è già nell'elenco del Task 7.
Task 4: complete (commits 0cfc133..2aac9c2 nel clone, sul ramo fino a 97c6d34; review clean)
- Task 4: minor (→ ondata finale): nessuna prova copre l'uso di `gameHand` in `onHandPrepared`: nel film, fra la scomparsa del telaio e +50 ms, zero pixel magenta nel riquadro del braccio (la tuta è dipinta, la mano no), visto rosso senza la condizione.
- Task 4: minor (nota per il Task 7): se `mani-ingresso` cade per pochi pixel a 183 ms è un client in ritardo: si guarda il `.csv` prima del codice.
- 21:31 UTC: Budget probe 0.23 at 21:28 UTC. Video prima/adesso (codice di `db465a4` contro il ramo) mandato al proprietario; script e filmati in `<scratchpad>/m4e1/presentazione/`.
- 21:55 UTC: ultima revisione del codice: nessun Critico né Importante, un Minore nuovo, "pronto per l'unione: sì". Il Minore (chi entra nuotando compare coricato per 0,65 s, già prima) è un limite: design M4 §23.8 e §23.4 aggiornati, il rimedio va alla 4e-2; una riga in `compat.md` e una nella checklist al Task 8.
- Per l'ondata, dal triage del revisore del codice: (a) `SuitMotion.ENTRIES` dopo una rinascita, dentro `announcedPlayerStandsStraightInTheFrame` (`accept`, `GameTests.respawn`, `sinceEntry` infinito); (b) se si tocca la classe, nessun EQUIPMENT in un'uscita rifiutata; (c) `film.py uscita`/`whole()`: il riferimento e l'ordine, prima delle corse. Superati: Javadoc di `FrameAttributes` e di `GameTestKit`, commenti di `measure_lib.sh`.
- Per il Task 8, in una voce sola di `compat.md`: il nuoto, `entity-broadcast-range-percentage` sopra 100, il caso di 1.21.1-fabric con più tick insieme. Nella checklist: le due mani con lo scudo.
- 22:23 UTC: ultima revisione degli strumenti: nessun Critico, quattro Importanti (la misura di `film.py` passa cinque film sbagliati e boccia circa un ingresso giusto del pesante su 37; il primo tick delle mani; il posto non lo guarda nessuno), tre Minori. Tutti accettati.
Ruling P9: una sola ondata con i dieci punti di `finale/ondata-incarico.md`, che comprende il Task 7, Step 1 (l'ingresso da una barca), perché tocca gli stessi file e la corsa finale li vuole insieme — se sbagliato: un'ondata un po' più lunga.
Ruling P10: le altre sequenze del Task 7 (m3b, m4b, m3c, m3c_rules, m3d, m4p1) e i quattro server partono adesso da `61c83e7`, mentre si fa l'ondata — l'ondata in `src/` tocca solo un test in mondo, e in `measure_lib.sh` solo il modo "solo controlli" — se sbagliato: si rifanno quelle che cambiano.
- 22:25 UTC: ondata lanciata (clone `ondata`, ramo `m4e-ondata`, BASE `61c83e7`, agente <agente>). Corse partite dal clone `corse` (`modelli/corse-4e1.sh`, diario in `<scratchpad>/m4e1/corse/diario.txt`): prima 1.21.1-neoforge e 1.20.1-forge.
- 22:26 UTC: Task 8 lanciato in anticipo, in parallelo con l'ondata e le corse (clone `documenti`, ramo `m4e-documenti`), BASE `2bb744b`; i numeri delle corse finali li prende in un secondo giro.
- 23:53 UTC: Task 8, primo giro consegnato (`18ca06b`, `e1f36a6`, `69c9df5`, `f04390e` nel clone `documenti`, da `2bb744b`): checklist `m4e-animazioni.md` (17 passi), documenti, 19 `@@` in 10 posti per i numeri delle corse finali. I passi 1-14 provati nel client vero su 1.21.1-neoforge e 1.20.1-forge. Tre fatti corretti: un solo strato di neve non è un ostacolo (il tappeto sì), le cose ai piedi sono fino a undici, le uscite sbagliate di prima 16 su 24 (con due pixel di tolleranza). Da riprendere (SendMessage a <agente>) con i numeri e con ciò che cambia l'ondata; la revisione dopo.
- Corse finali, prima metà (diario): 1.21.1-neoforge tutta a 0 (m3b, m4b 23, m3c, m3c_rules, m3d 14, m4p1 19, server 34 controlli), 22:25-23:23 UTC.
- 23:54 UTC: Budget probe 0.30 (others 0.16); last id <id>.
- 00:09 UTC: ondata consegnata (`b0079ec`, `6213a45`, `ea6b303`, `71af68a` nel clone; sul ramo `67e3677..e960372`, grafo `6c7ae22`): i dieci punti, `m4e_shots.sh` 30 su 30 su 1.21.1-neoforge e 1.20.1-fabric (349 s l'una), un giro corto pulito sulle altre due; 600 / 369. Diff letto. Resta dichiarato: nove decimi della vernice non vedono un braccio solo che manca (0,95 lo vedrebbe) → lo prende il Task 5 della 4e-2, che riapre `film.py`.
- 00:19 UTC: ri-revisione dell'ondata: dieci rilievi su dieci risolti, nessuna rottura nuova, cinque scelte dell'implementatore tenute.
Ondata finale: complete (commits b0079ec..71af68a nel clone, 67e3677..e960372 sul ramo; re-review clean)
- Nota per il secondo giro del Task 8: al design §23.7 mancano le due aggiunte del punto 9 (la rinascita non eredita il conto; un'uscita rifiutata non manda slot).
- 00:11 UTC: la catena delle corse era partita con il limite di due ore: finita m3c_rules su 1.20.1-forge l'ho fermata (00:12:54, uscita 143, voluta) e `modelli/staffetta.sh` continua: m3d, m4p1 e server su 1.20.1-forge, poi `m4e` sulle quattro varianti dal clone `corse-m4e` (`e960372`). Dopo: 1.21.1-fabric e 1.20.1-fabric.
- 00:53 UTC: corse finali, `m4e` sulle quattro varianti dal commit `e960372`: 30 controlli su 30 ognuna (346, 360, 342, 349 s; 1,3 GB l'una): 56 ingressi, 8 dalla barca, e 48 uscite senza un fotogramma sbagliato; mani a posto su tutte e quattro. 1.20.1-forge tutta a 0: m3b, m4b 23, m3c, m3c_rules, m3d 14, m4p1 19, server 28 controlli. `m4b` dura 325 e 266 s; `velo-livello` 320 pixel sulle due varianti fatte.
- 00:53 UTC: partita la terza variante, 1.21.1-fabric (sei sequenze e server, clone `corse`, `61c83e7`). Poi 1.20.1-fabric.
- 01:00 UTC: Task 8, secondo giro consegnato (`0a4be9c` nel clone; un merge per allinearsi, che non va sul ramo): nessun `@@`, i testi dicono già "quattro varianti" (si uniscono quando sono passate anche le ultime due). In revisione (modello intermedio) dalle 01:01.
- 01:06 UTC: revisione del Task 8 approvata (nessun Critico né Importante, tre Minori di testo: "da quattro a sei minuti" in due posti, come si rifà il passo 15, una frase del passo 2). Li fa chi coordina in un commit suo, all'unione, dopo le ultime due varianti.
- 01:30 UTC: corse finali, 1.21.1-fabric tutta a 0 (m3b, m4b 23, m3c, m3c_rules, m3d, m4p1, server); partita 1.20.1-fabric, l'ultima.
- 01:37 UTC: i tre scatti di riferimento della 3b sostituiti, guardati, senza metadati (`dc052b5`).
- 02:09 UTC: corse finali finite: 32 su 32 a 0 (sette sequenze e il server sulle quattro varianti); m4b 257-325 s, `velo-livello` 320 e 320 su tutte; server 34, 28, 28, 28 controlli.
Task 7: complete (corse-4e1.sh, scatti `dc052b5`)
- 02:10 UTC: documenti sul ramo (`f2f1917..a0ff660`) con i tre ritocchi della revisione (`85d05b9`), grafo `83ef076`. Verifica finale in corso su `83ef076`.
Task 8: complete (commits 18ca06b..0a4be9c nel clone, f2f1917..85d05b9 sul ramo; review clean, tre Minori corretti da chi coordina)
- 02:26 UTC: verifica finale a posto su `83ef076` (600 / 369, tutti i controlli), CI verde (53073924952); **`main` portato avanti a `83ef076`** (74 commit, tutti firmati).
