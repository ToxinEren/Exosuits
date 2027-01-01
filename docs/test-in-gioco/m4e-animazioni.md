# Checklist in gioco: milestone 4, parte 4e-1 (il primo istante)

Per l'assistente che fa le prove sul PC Windows del proprietario, con i quattro jar di produzione della parte 4e-1 (quelli del branch `m4e-primo-istante`, o di `main` dopo l'unione della parte 4e-1). Non serve aver seguito il lavoro: qui sotto c'è tutto ciò che occorre sapere. I passi sono numerati da 1; accanto a ciascuno c'è il comando, il tasto o l'etichetta da usare e ciò che si deve vedere. Annota l'esito di ogni passo (OK / non OK, con uno screenshot quando non è OK). Dove un passo dice "annota" senza un risultato atteso, il risultato non è noto in anticipo: scrivi che cosa succede.

Per capire quali jar hai: nel mondo di prova, in prima persona e a mano vuota, scrivi `/exoframe debug wear scrap` e tieni premuto R per un secondo. Con i jar nuovi, finché si vede la percentuale, il braccio della tuta esce dallo schermo, in basso. Con i jar di prima resta dov'è: allora questa checklist non si fa, e riprendi i jar come al punto A.

**La parte 4e-1 cura un solo istante**: quello in cui si entra in un telaio, se ne esce o ci si muore dentro (design M4, `docs/superpowers/specs/2026-11-19-m4-stazione-design.md`, §23). Il telaio e la tuta sono due cose diverse per il gioco: quando entri il primo sparisce e la seconda ti compare addosso. Prima lo scambio aveva una sbavatura, lunga al più un ventesimo di secondo ma visibile: adesso i due si danno il cambio nello stesso istante. Con questa parte arrivano anche il gesto delle mani in prima persona e quattro correzioni più piccole. Nei testi qui sotto "il telaio di oggi" è quello alto quasi tre blocchi, l'oggetto Exoframe; "il pesante" è quello alto quasi cinque, Heavy Exoframe; "la tuta" è un telaio quando lo hai addosso.

> **Il passo più importante è il 15, con un secondo giocatore.** Che cosa si vede quando a entrare è **un altro** non l'ha ancora visto nessuno, e nel cloud nessuna prova può mostrarlo, perché lì il giocatore è uno solo. Bastano dieci minuti con due giocatori: se si può, organizzalo subito.

> **Qui si guardano cose che durano un ventesimo di secondo.** Se il PC può registrare lo schermo (in Windows Win+Alt+R comincia e finisce la registrazione), registra i passi 2-6 e il 15, e riguarda al rallentatore i punti dubbi. Uno screenshot arriva quasi sempre tardi.

Le scritte della mod sono solo in inglese, anche con il gioco in italiano (design M4 §19.7): questa checklist le cita come stanno sullo schermo, dal file della lingua della mod (`en_us.json`). Le scritte del gioco base sono scritte in italiano, come le mostra il gioco in italiano, e fra parentesi in inglese, come nel gioco in inglese.

## Cosa c'è da vedere

- **Entrare**, visto da fuori: al posto del telaio c'è subito la tuta, dritta come lui, ferma e con le braccia giù. Prima la tuta compariva sempre storta, di lato o al contrario, con un braccio alzato, e a volte per un attimo al posto del telaio c'era il tuo personaggio alla sua misura. Vale da ogni lato, di corsa e scendendo da una barca, con i due telai.
- **Uscire** con V, e **morire**: la tuta resta in piedi dov'era, ed è di nuovo il telaio; tu sei fuori, alla tua misura. Prima, per un attimo, si potevano vedere due tute, o il telaio girato da un'altra parte.
- **Il clic d'ingresso non muove più il braccio**, nemmeno quando l'ingresso è rifiutato. Montare un pezzo, mettere la cella e smontare lo muovono come prima.
- **Le mani, in prima persona.** Entrando scende la tua mano e sale il braccio della tuta, in meno di mezzo secondo; prima il braccio compariva di colpo. Mentre tieni premuto R le mani restano giù finché si vede la percentuale, e risalgono quando sparisce, anche se tieni ancora premuto. Scende e risale anche ciò che tieni nell'altra mano. Non è un disegno nuovo: è il gesto con cui il gioco cambia l'oggetto in mano.
- **Le braccia del pilota.** Nel telaio di oggi senza il pezzo del torso, fra le sbarre del petto si vedono tutte e due le braccia del tuo personaggio. Prima mancava quello dalla parte dove la tuta ha il suo braccio corazzato.
- **Smontare un telaio da dentro con l'inventario pieno.** Chi sta nel posto che un telaio occupa, e ha libera solo la mano, lo smonta tutto: ciò che non trova posto cade ai suoi piedi, e la mano resta vuota per il clic dopo. Prima il pezzo finiva in mano, il clic dopo lo rimontava, e non si finiva mai.
- **Arrivare in un'altra dimensione accanto a un muro**, con la tuta addosso: ci si scosta di quel poco che serve e si resta a terra. Prima ci si ritrovava in cima al muro.
- **Alla stazione**, con la cella scelta, anche la casella più grande della tavolozza, quella del colore del livello, ha il velo scuro a righe, come le sedici tinte.

## Cosa non c'è ancora (non è un errore)

- **La tuta che si apre e si richiude** quando ci entri: è la parte 4e-2, quella dopo. Qui la tuta compare già chiusa.
- **La visuale che gira e sale.** Entrando guardi di colpo dove guardava il telaio, e in circa un quarto di secondo la visuale sale agli occhi della tuta; uscendo scende allo stesso modo. È così da sempre. Nel pesante, in terza persona, la telecamera passa anche da 4 a 6 blocchi, e da 6 a 4 (`m4p3-grafica-pesante.md`, passo 3).
- **Chi entra nuotando**, o a carponi da un cunicolo, compare coricato, e la tuta si rialza in poco più di mezzo secondo. È un limite noto, c'era anche prima, e lo corregge la parte 4e-2 (passo 11).
- **Chi entra da una barca muovendo il mouse** può vedere la visuale tornare indietro per un attimo: è il gioco, che riporta al suo posto chi scende da un veicolo, e succedeva anche prima (passo 6).
- **Le mani non scendono uscendo**: al posto del braccio della tuta torna di colpo la tua mano, come prima.
- **Uscendo mentre guardi di lato** la tuta si gira di colpo verso dove guardi: il telaio prende la direzione dello sguardo, non quella del corpo. È così da sempre.
- **Il tasto destro tenuto premuto.** Il gioco ripete il clic cinque volte al secondo: dopo l'ingresso il clic dopo usa ciò che hai davanti o nell'altra mano, e uno scudo si alza. È così da sempre (domanda 13 di `m3c-giocarci.md`). In questi passi un clic destro è un tocco breve, salvo dove è scritto il contrario.
- **Su Fabric 1.21.1, con una rete che va a singhiozzo**, chi è appena entrato e ha già fatto qualche passo può tornare per un attimo al posto del telaio, sullo schermo di chi guarda. È raro, ed è scritto fra i limiti noti con gli altri casi (`docs/compat.md`, "Limiti noti e rinvii", alla voce "Il primo istante: che cosa resta").

## Già verificato nella sessione cloud (31 dicembre 2026 e 1° gennaio 2027)

**JUnit** (600 per variante, tutti verdi sulle quattro varianti). Nuovi di questa parte, undici: `EntryClockTest` (5: da quanto tempo uno è entrato, contato dal momento giusto), `SuitMotionPacketTest` (2: il messaggio che annuncia un ingresso), `SuitHandsTest` (3: quando le mani stanno giù, e quale mano si vede) e `PilotPoseTest` (+1: il braccio del pilota si spegne solo se ci sono il suo pezzo e il torso).

**Test in mondo** (GameTest, 369 per variante, tutti verdi sulle quattro varianti). Nuovi di questa parte, sedici:

- `SuitMotionGameTests` (11): entrando, uscendo e morendo ciò che compare parte prima di ciò che sparisce, nello stesso istante, una volta sola (`enterSendsTheSuitBeforeTheFrameGoes`, `exitSendsTheFrameBeforeTheSlots`, `deathSendsTheFrameBeforeTheSlots`); il telaio che ricompare è dritto (`newbornFrameStandsStraight`); l'annuncio di un ingresso arriva a chi sta entro 160 blocchi, e a nessuno se l'ingresso è rifiutato, con il comando di debug o quando la mod rimette a posto uno slot (`enterAnnouncesOnceWithinRange`, `refusedEnterAnnouncesNothing`, `debugWearAnnouncesNothing`, `slotRepairAnnouncesNothing`); chi è annunciato sta al posto del telaio, dritto e fermo, anche se era in una barca e in corsa (`announcedPlayerStandsStraightInTheFrame`, `announcedLocalPlayerMovesOnlyFromAVehicle`); il clic d'ingresso non muove il braccio (`enterClickDoesNotSwing`).
- in `HeavyFrameGameTests` (5): smontare da dentro con la sola mano libera, a clic brevi e tenendo premuto, e ciò che cade si raccoglie dopo dieci secondi esatti (`unmountFromInsideSparesTheHand`); prima si riempiono gli altri posti (`unmountFromInsideFillsTheOtherSlotsFirst`); da fuori e alla stazione non è cambiato nulla (`outsideAndStationStillUseTheHand`); chi arriva da un'altra dimensione accanto a una colonna o al muro di una stanza bassa resta a terra (`arrivalBesideAColumnStaysOnTheFloor`, `arrivalAgainstTheWallOfALowRoomStaysInside`).

**Client vero**, sul client di **sviluppo** di ognuna delle quattro varianti (non sui jar di produzione), finestra 960×540, scala dell'interfaccia 2. La sequenza nuova, `tools/client/m4e_shots.sh`, registra lo schermo a 60 fotogrammi al secondo, con i due telai e la telecamera alle spalle, e poi uno script guarda ogni fotogramma. Trenta controlli, quattordici per telaio e due per le mani, passati tutti sulle quattro varianti il 1° gennaio 2027: in tutto 56 ingressi e 48 uscite, senza un fotogramma sbagliato.

| Controllo | Che cosa prova |
|---|---|
| `fermo` | la misura stessa: una tuta ferma e dritta dà la stessa risposta in ogni fotogramma |
| `ingresso-1` … `ingresso-6` | sei ingressi da davanti, per ciascun telaio: ogni fotogramma mostra il telaio o la tuta dritta, mai nessuno dei due, mai altro; e sul server chi è entrato sta al posto del telaio |
| `ingresso-barca` | un ingresso da una barca, per ciascun telaio: lo stesso, e sul server la barca è vuota |
| `uscita-1` … `uscita-6` | sei uscite, per ciascun telaio: la tuta, poi il telaio fermo al suo posto con il giocatore accanto; mai due tute, mai il telaio girato |
| `mani-ingresso` | in prima persona, con il telaio di oggi: la mano scende, per un attimo non si vede nulla, e poi sale il braccio della tuta; mai il braccio che compare di colpo al posto della mano |
| `mani-r` | tenendo R: compare la percentuale, il braccio scende, e finché la percentuale si vede non ce n'è più un pixel; poi torna, con R ancora premuto |

Sul codice di prima, su due varianti, erano sbagliati tutti e ventiquattro gli ingressi filmati e sedici uscite su ventiquattro. Le sequenze delle parti di prima che entrano in un telaio o tengono R (`m3b_shots.sh`, `m3c_shots.sh`, `m3c_rules_shots.sh`, `m3d_shots.sh`, `m4b_shots.sh`, `m4p1_shots.sh`) sono state rifatte sulle quattro varianti, e sono passate tutte. Passa anche il **server dedicato** di ogni variante, in ambiente di sviluppo: parte, legge i file di config delle parti di prima e dopo un riavvio ritrova un telaio di oggi e uno pesante, con i loro pezzi e colori.

**I passi di questa checklist**, dall'1 al 14, sono stati provati nel client di sviluppo di **1.21.1-neoforge** e di **1.20.1-forge**, nell'ordine della pagina e con gli stessi comandi scritti in chat, e riguardati fotogramma per fotogramma dove conta un istante. La vasca del passo 11 e la fine del 12, corrette dopo, sono state riprovate da sole su 1.21.1-neoforge. Dove un passo dice come si vede una cosa, è ciò che si è visto lì.

Il cloud non prova: i **jar di produzione** (tutti i passi); **che cosa vede un altro giocatore** (passo 15); i **suoni** (passi 1, 2, 4 e 15); quanto è **fluido** il cambio su una scheda grafica vera (2-4), perché lì il gioco disegna 30 fotogrammi al secondo senza scheda; una **rete vera**, con il suo ritardo (15); le **altre mod** (16).

## 0. Preparazione

- [ ] **A.** Procurati i quattro jar di questa parte come nella sezione 0 di `m1-setup.md`: artefatto `redstone-exoframes-jars` dell'ultima esecuzione verde della CI sul branch **`main`** dopo l'unione della parte 4e-1 (prima dell'unione: sul branch `m4e-primo-istante`), oppure build locale con `collectJar` dallo stesso branch. Sono `redstone-exoframes-fabric-0.1.0+mc1.20.1.jar`, `redstone-exoframes-fabric-0.1.0+mc1.21.1.jar`, `redstone-exoframes-forge-0.1.0+mc1.20.1.jar`, `redstone-exoframes-neoforge-0.1.0+mc1.21.1.jar`. Controllali con `bash tools/check_jars.sh <cartella>`: deve stampare `OK jars`.
- [ ] **B.** Usa le quattro istanze client della milestone 1 (tabella dei profili in `m1-setup.md`, sezione 2). Sostituisci nella cartella `mods` il jar vecchio con quello nuovo; nessun altro mod oltre alle dipendenze della tabella (loader API e GeckoLib).
- [ ] **C.** Il file di config: i passi valgono con i valori predefiniti. Da PowerShell, nella cartella dell'istanza, prima di avviare il gioco: `if (Test-Path config\redstone_exoframes.json) { Move-Item config\redstone_exoframes.json config\redstone_exoframes.json.originale }`. Se il file c'era, ora è da parte (lo rimetti al passo 17), e al primo avvio il gioco ne scrive uno nuovo.
- [ ] **D.** Tieni aperta la cartella `docs/test-in-gioco/m3b-screenshot/` del repository, sullo stesso branch dei jar: due scatti di riferimento, citati ai passi 2 e 10, sono stati rifatti con questa parte.
- [ ] **E.** Screenshot con F2 (finiscono in `<istanza>\screenshots\`). F1 nasconde e rimostra l'interfaccia. F5 cambia la telecamera: dalla prima persona a **da dietro**, poi **di fronte**, poi di nuovo la prima persona; i passi dicono ogni volta quando premerlo e che cosa si vede dopo. F3 apre e chiude le informazioni di debug, sempre in inglese: a sinistra la riga `XYZ:` dice dove sei. In "Opzioni..." → "Aspetto..." ("Options..." → "Skin Customization...") il pulsante deve dire "Mano principale: Destra" ("Main Hand: Right"). Tieni il volume acceso.
- [ ] **F.** Il mondo di prova, che crei al passo 1: "Giocatore singolo" → "Crea un nuovo mondo" ("Singleplayer" → "Create New World"); nome del mondo `prova-4e1`; nella scheda "Gioco" modalità **"Creativa"** e **"Comandi: Sì"** ("Game" → "Game Mode: Creative", "Allow Cheats: ON"; su 1.21.1 "Allow Commands: ON"); nella scheda "Mondo" **"Tipo: Piatto"** ("World" → "World Type: Superflat") e **"Strutture: No"** ("Generate Structures: OFF"). Nel mondo piatto si sta in piedi sull'erba a Y −60. Ogni passo ti porta dove serve con `/tp`, con il punto e la direzione (gli ultimi due numeri: 0 guarda a sud, 180 a nord, 90 a ovest; poi l'inclinazione, in giù se è positiva). Dopo un `/tp` non muovere il mouse, salvo dove è scritto: la mira è già giusta, anche in terza persona, dove il mirino non si vede.

Fai i passi **nell'ordine**: ognuno comincia da come il precedente ha lasciato il gioco, telecamera compresa. "A mano vuota" vuol dire che in mano non hai nulla: è così all'inizio, e la casella 1 della barra degli oggetti resta quella scelta. "Tieni premuto V" vuol dire per più di un secondo, finché esci. Se premi due volte Spazio in creativa cominci a volare: tieni premuto Maiusc finché tocchi terra.

| Passi | Dove | Quanto |
|---|---|---|
| 1-9 e 17 | su ognuna delle quattro varianti, ciascuna nella propria istanza e con il proprio mondo di prova | circa dodici minuti |
| 10-14 | su una variante 1.20.1 e su una 1.21.1, subito dopo il 9; per la 1.21.1 meglio NeoForge, perché su Fabric c'è già il 15 | circa otto minuti in più |
| 15 | con un secondo giocatore, almeno su una variante: la più utile è **Fabric 1.21.1**, dove l'annuncio dell'ingresso fa un giro diverso dalle altre tre. Se potete, anche su una variante 1.20.1 | dieci minuti |
| 16 | solo se il proprietario usa una mod di quel tipo | |

Il log del client è `<istanza>\logs\latest.log`, e ricomincia a ogni avvio del gioco; per cercarci le righe della mod che non devono esserci, da PowerShell nella cartella dell'istanza: `Select-String -Path logs\latest.log -Pattern 'Suit rendering failed','Could not leave the frame','Exoframe tick failed','Cannot unmount','frame registry'` (nessuna uscita = nessuna riga).

## 1. Avvio

- [ ] **1.** Avvia il client fino al menu principale con il jar nuovo: nessun crash, nessuna schermata d'errore del loader. Crea il mondo di prova come in F ed entra. Scrivi `/difficulty peaceful`, `/gamerule doMobSpawning false`, `/gamerule doDaylightCycle false`, `/gamerule doWeatherCycle false`, `/time set noon` e `/weather clear`: niente mostri, sempre giorno, sempre sereno.
  - **I jar.** `/exoframe debug wear scrap` ("Wearing the scrap exoframe") e tieni premuto R per un secondo: sopra la barra degli oggetti "Hold to swap the cell… N%", e il braccio della tuta, in basso a destra, non si vede più. Lascia R: risale.
  - **I due suoni da riconoscere.** `/playsound minecraft:block.piston.contract master @s`, il pistone che si ritrae, è l'ingresso. `/playsound minecraft:block.piston.extend master @s`, il pistone che si allunga, è l'uscita.

## 2. Entrare e uscire, visti da fuori

- [ ] **2.** **Da davanti.** `/tp @s 0.5 -60 0.5 180 0` e tieni premuto V: esci, e la tuta resta in piedi. È il telaio di questo passo e del prossimo. Poi `/tp @s 0.5 -60 -1.5 0 10` e F5 (da dietro): vedi le tue spalle e, oltre, il telaio di fronte.
  - **L'ingresso.** A mano vuota, clic destro, senza staccare gli occhi dal telaio. Nello stesso istante al suo posto c'è la tuta, vista di spalle: dritta, ferma, con le braccia giù, come in `m3b-screenshot/1.21.1-neoforge-entrato-subito.png` (lì la tuta ha solo l'elmo e un braccio). Insieme si sente il pistone che si ritrae. La prima volta che entri in un telaio, da quando sei entrato nel mondo, compare in chat "Hold V to leave the exoframe, R to swap cells; H hides the HUD".
  - **Sono difetti**, anche se durano un lampo: un attimo senza né telaio né tuta, o con il tuo personaggio alla sua misura al loro posto; la tuta di lato, di traverso o al contrario; un braccio alzato; la tuta che scivola fin lì da dove hai cliccato.
  - **Il posto.** F3: la riga `XYZ:` dice `0.500 / -60.00000 / 0.500`, il punto esatto del telaio. F3 di nuovo.
  - **L'uscita.** F5 (di fronte) e tieni premuto V: la tuta resta dov'è, ed è di nuovo il telaio; il tuo personaggio compare un passo davanti a lei, alla sua misura. Il pistone che si allunga si sente nel momento in cui esci. Sono difetti due tute, anche per un attimo, e il telaio che compare girato da un'altra parte. F5 (la prima persona).

  Annota se il cambio ti sembra fluido, e se i due suoni cadono al momento giusto o in ritardo.
- [ ] **3.** **Di lato e di corsa.** `/tp @s 3.5 -60 0.5 90 10` e F5 (da dietro): il telaio è a tre blocchi, di profilo. Clic destro: la tuta compare al suo posto, **rivolta come il telaio** e non come te, e subito dritta. Tieni premuto V.
  - **Di corsa.** `/tp @s 0.5 -60 -12.5 0 0`: il telaio è in fondo, dritto davanti a te. Corri verso di lui (Ctrl e W) e, quando sei a due o tre blocchi, fai il clic destro senza fermarti, muovendo un poco il mouse; poi lascia W. La tuta compare al posto del telaio, dritta e con le gambe ferme: non corre, e non arriva scivolando. Se tieni ancora W la tuta si mette in cammino dalla parte opposta, perché la visuale si è girata: è giusto. Resta nella tuta: il passo dopo te la cambia da sé.
- [ ] **4.** **Il pesante.** Sempre da dietro: `/tp @s 20.5 -60 0.5 180 0`, `/exoframe debug wear heavy scrap` ("Wearing the scrap heavy exoframe") e tieni premuto V: resta in piedi un pesante. Entraci tre volte, ogni volta con un clic destro e poi V per uscire:
  - da davanti, con `/tp @s 20.5 -60 -1.5 0 0`;
  - di lato, con `/tp @s 23.5 -60 0.5 90 0`;
  - di corsa, con `/tp @s 20.5 -60 -12.5 0 0`. Questa volta, prima di uscire, premi F5 (di fronte): poi tieni premuto V e guarda l'uscita.

  Si vede ciò che è scritto ai passi 2 e 3, con la tuta più grande; in più la telecamera si allontana di colpo, una volta sola, e uscendo si avvicina. Annota se il cambio sembra fluido anche qui, e se il suono cade al momento giusto.
- [ ] **5.** **Morire, visto di fronte.** La telecamera è ancora di fronte. `/tp @s 30.5 -60 0.5 180 0`, `/exoframe debug wear scrap` e `/kill @s`: la visuale ha un sussulto e lo schermo si fa rosso, come sempre. La tuta resta in piedi dov'era, ed è di nuovo il telaio; il tuo personaggio, alla sua misura e senza tuta, cade di fianco ai suoi piedi, e dopo un secondo sparisce. Una tuta sola, mai due. Fai uno screenshot. "Rinasci" ("Respawn") e F5 (la prima persona).
- [ ] **6.** **Da una barca.** `/tp @s 40.5 -60 0.5 180 0`, `/exoframe debug place scrap` ("Placed a scrap exoframe") e `/summon minecraft:boat 40.5 -60 -2.5`: un telaio e, tre blocchi davanti a lui, una barca. `/tp @s 40.5 -60 -4.5 0 0` e `/ride @s mount @e[type=minecraft:boat,limit=1,sort=nearest]`: sei seduto nella barca, e guardi il telaio. F5 (da dietro). Muovi piano il mouse di lato e intanto, con il telaio ancora davanti, clic destro.
  - La tuta compare al posto del telaio, dritta, come se fossi arrivato a piedi. F3: la riga `XYZ:` dice `40.500 / -60.00000 / 0.500`. F3 di nuovo.
  - F5 due volte (la prima persona) e abbassa lo sguardo: la barca è dov'era, tre blocchi davanti a te, vuota.
  - Nel momento del cambio la visuale può tornare indietro di poco, come se il mouse non si fosse mosso: è il gioco, e succedeva anche prima. Annota se lo vedi, e quanto si nota.

## 3. Le mani, in prima persona

- [ ] **7.** **Entrando, con qualcosa nell'altra mano.** Tieni premuto V, poi `/kill @e[type=minecraft:boat]` e `/item replace entity @s weapon.offhand with minecraft:torch`. `/tp @s 40.5 -60 -2.5 0 15`: sei a tre blocchi dal telaio, con la tua mano in basso a destra e la torcia a sinistra. Clic destro: **tutte e due** le mani scendono fuori dallo schermo, e in meno di mezzo secondo risalgono insieme, a destra il braccio della tuta, a sinistra la torcia. Una volta sola. Nel primo attimo mano e torcia scivolano anche di lato: è il gioco, perché la visuale gira di colpo.
  - **Con lo scudo.** Tieni premuto V, `/item replace entity @s weapon.offhand with minecraft:shield` e di nuovo `/tp @s 40.5 -60 -2.5 0 15`. Clic destro, breve: lo stesso, con lo scudo, che non si alza a parare.
  - Sono difetti: il braccio della tuta che compare di colpo al posto della mano; una mano che resta giù, che scende due volte o che non si muove.

  Annota se il gesto dà fastidio: è una domanda per il proprietario.
- [ ] **8.** **Tenendo R.** Sei nella tuta, con lo scudo nell'altra mano.
  - **Fino in fondo.** Tieni premuto R per quattro secondi. Per i primi due si vede "Hold to swap the cell… N%", e braccio e scudo stanno fuori dallo schermo. Poi la percentuale sparisce, compare "No cell in your inventory holds more energy" (non hai celle) e le mani risalgono, **anche se tieni ancora R**.
  - **Lasciato a metà.** Tieni R per un secondo e lascialo: la percentuale sparisce e le mani risalgono.
  - **Con una schermata.** Tieni premuto R e dopo un secondo, senza lasciarlo, premi E: si apre l'inventario, e dietro, nel mondo scurito, le mani risalgono. Chiudilo con E: se tieni ancora R il conto ricomincia da zero e le mani riscendono; lascia R, e risalgono.
- [ ] **9.** **Morire mentre R conta.** `/gamemode survival`, `/gamerule naturalRegeneration false` e `/effect give @s minecraft:wither 30 2`: l'Avvizzimento ("Wither") fa diventare neri i cuori e te ne toglie uno al secondo. Quando te ne restano due tieni premuto R, e muori mentre la percentuale sale. La percentuale sparisce; dietro la schermata rossa, dopo un attimo in cui vedi l'interno del telaio, in basso a destra c'è la tua mano, **su**. "Rinasci" ("Respawn"): la mano è al suo posto. Un difetto è una mano che manca. (Se la percentuale è arrivata in fondo prima, la prova non vale: scrivi `/exoframe debug wear scrap` e di nuovo il comando dell'Avvizzimento, e premi R un po' più tardi.)

  Alla fine `/gamemode creative` e `/gamerule naturalRegeneration true`. Sulle varianti dove non fai i passi 10-14 vai al 15, se è quella del secondo giocatore, o al 17.

## 4. Le correzioni più piccole

- [ ] **10.** **Le braccia del pilota.** `/tp @s 50.5 -60 0.5 180 0`, `/exoframe debug wear scrap` e tieni premuto V. `/tp @s 50.5 -60 -1.5 0 0`, tieni premuto Maiusc e fai **due** clic destri brevi: dal telaio vengono via il torso e poi un braccio, che vanno nel tuo inventario. Lascia Maiusc e clic destro: entri. F5 due volte (di fronte), F1 (senza interfaccia) e `/tp @s 50.5 -60 0.5 180 10`: nella finestra del petto, dietro le sbarre, c'è il tuo personaggio, con il busto e, ai due lati, **tutte e due le braccia**, anche dalla parte dove la tuta ha ancora il suo braccio corazzato. Prima da quella parte mancava. Fai uno screenshot. In `m3b-screenshot/1.20.1-fabric-dentro-davanti.png` c'è la stessa finestra, in parte coperta dall'interfaccia. F1 e F5 (la prima persona).
- [ ] **11.** **Nuotando: è un limite noto.** `/exoframe debug wear off`, poi una vasca d'acqua con le pareti di vetro: `/fill 60 -61 -12 68 -54 14 minecraft:glass hollow` e `/fill 61 -60 -11 67 -55 13 minecraft:water`. `/tp @s 64.5 -60 -2.5 0 0` e `/exoframe debug place scrap`: un telaio sul fondo. `/tp @s 64.5 -58.5 6.5 180 0` e F5 (da dietro): sei sott'acqua, e il telaio è davanti a te. Nuota verso di lui (Ctrl e W: il tuo personaggio si distende) e, quando sei a due o tre blocchi, clic destro.
  - La tuta compare al posto del telaio, ma **coricata**, e si rialza in poco più di mezzo secondo. È un difetto che si conosce, e lo corregge la parte dopo: qui guarda solo se è come è scritto. Non è OK se resta coricata, se compare in un altro posto o se ci mette più di un secondo.
  - Sulla barra delle azioni c'è "The exoframe sinks: walk out, or hold the exit key to leave it", come sempre la prima volta che una tuta tocca l'acqua.

  F5 due volte (la prima persona).
- [ ] **12.** **Smontare un telaio da dentro, con l'inventario pieno.** `/tp @s 80.5 -60 0.5 180 0`, `/exoframe debug wear scrap` e tieni premuto V. Poi `/gamemode survival`, `/clear @s`, `/give @s minecraft:cobblestone 2304` (riempie tutte le trentasei caselle) e `/item replace entity @s weapon.mainhand with minecraft:air` (si libera la sola mano). `/tp @s 80.5 -60 0.5 180 0`: sei nel posto che il telaio occupa, e ne vedi l'interno, quasi tutto scuro.
  - **A clic brevi.** Tieni premuto Maiusc e fai otto clic destri brevi, circa due al secondo. Dopo ognuno la mano è ancora vuota. All'ottavo il telaio sparisce, e lo hai in mano come oggetto. Lascia Maiusc e guarda dritto in basso: ai tuoi piedi c'è un mucchietto di oggetti, uno dentro l'altro, che da sopra sembra una stella di righe scure.
  - **I dieci secondi.** Scrivi subito `/clear @s minecraft:cobblestone`: ora il posto c'è, ma gli oggetti restano a terra. Ognuno ti entra nell'inventario dieci secondi dopo che è caduto, quindi uno dopo l'altro; alla fine nella barra, accanto al telaio, ci sono i sei pezzi e la cella: non manca nulla. (Se ci hai messo più di dieci secondi, entrano subito.)
  - **Tenendo premuto.** `/clear @s`, `/exoframe debug wear scrap` e tieni premuto V; poi di nuovo `/give @s minecraft:cobblestone 2304`, `/item replace entity @s weapon.mainhand with minecraft:air` e `/tp @s 80.5 -60 0.5 180 0`. Tieni premuto Maiusc, poi tieni premuto il tasto destro: in un secondo e mezzo esce tutto. **Lascialo quando hai il telaio in mano.** Poi `/clear @s minecraft:cobblestone`: dopo dieci secondi hai di nuovo i sei pezzi e la cella. (Con lo sguardo su un blocco vicino, il tasto tenuto più a lungo poserebbe di nuovo il telaio, vuoto: è un limite noto.)

  Alla fine `/clear @s`, `/kill @e[type=minecraft:item]` e `/gamemode creative`.
- [ ] **13.** **In un'altra dimensione, accanto a un ostacolo.** `/fill 90 -60 0 90 -59 0 minecraft:stone` ("Blocchi piazzati: 2", "Successfully filled 2 block(s)"): una colonna alta due blocchi. `/execute in minecraft:the_nether run tp @s 0.5 128 0.5`: dopo qualche secondo sei nel Nether, in piedi sopra il suo soffitto di roccia. `/exoframe debug wear scrap`, poi `/execute in minecraft:overworld run tp @s 91.3 -60 0.5 90 0`: torni nel mondo di prova, attaccato alla colonna. F3: `XYZ:` dice `91.400 / -60.00000 / 0.500`. Sei a terra, un decimo di blocco più in là di dove ti ha mandato il comando, perché la tuta è larga 0,8 e lì non ci stava. Con i jar di prima ti ritrovavi in cima alla colonna, a −58. F3 di nuovo.
  - **Con il pesante** lo stesso, con gli stessi numeri: `/execute in minecraft:the_nether run tp @s 0.5 128 0.5`, `/exoframe debug wear heavy scrap` e `/execute in minecraft:overworld run tp @s 91.3 -60 0.5 90 0`.
- [ ] **14.** **Alla stazione, il velo sul colore del livello.** `/exoframe debug wear off`, `/clear @s`, `/give @s redstone_exoframes:station` e premi 1, per averla in mano. `/tp @s 120.5 -60 0.5 0 55` e clic destro sull'erba: la stazione si posa. `/tp @s 120.5 -59 1.5 0 0` (in piedi sulla stazione) ed `/exoframe debug place scrap`. `/clear @s`, `/tp @s 120.5 -60 0.5 0 60` e, a mano vuota, clic destro: si apre la schermata "Maintenance Station". In creativa le sedici tinte e la casella più grande, a destra di loro, metà marrone e metà grigia, sono accese.
  - Clic sulla cella, a sinistra sotto i sei pezzi, e togli il mouse dalla tavolozza: le sedici tinte prendono il velo scuro a righe, e ora **ce l'ha anche la casella più grande**, su tutte e due le metà. Fai uno screenshot.
  - Clic sull'elmo, in alto a sinistra: si riaccende tutto. Esc.

## 5. Un secondo giocatore, e le altre mod

- [ ] **15.** **Guardare un altro che entra: è il passo più importante.** Serve un secondo giocatore con il suo computer, la stessa variante e gli stessi jar; se non c'è, annota "non provato". Nel tuo mondo: Esc → "Rete locale..." → "Comandi: Sì" → "Apri il mondo in rete locale" ("Open to LAN" → "Allow Cheats: ON", su 1.21.1 "Allow Commands: ON" → "Start LAN World"); lui entra dalla sua istanza, con un altro account, da "Multigiocatore" ("Multiplayer"). **Tu guardi, lui entra**: i comandi li scrivi tutti tu, con il suo nome al posto di `<secondo>`, e gli esiti che contano sono quelli che vedi sul tuo schermo.
  - **Preparate.** `/tp <secondo> 0.5 -60 40.5 180 0` e `/execute as <secondo> run exoframe debug wear scrap`; lui tiene premuto V, e il suo telaio resta lì. Tu, in prima persona e senza tuta (`/exoframe debug wear off` se ce l'hai), mettiti di lato, a sei blocchi: `/tp @s 6.5 -60 40.5 90 5`.
  - **Lui entra di corsa.** `/tp <secondo> 0.5 -60 30.5 0 0`: il telaio è dieci blocchi davanti a lui. Lui corre (Ctrl e W), clicca a due o tre blocchi muovendo il mouse, e lascia W. Tu devi vederlo sparire da dove ha cliccato e, **nello stesso istante**, vedere la tuta al posto del telaio: dritta, girata come il telaio (verso la tua destra, da dove lui è arrivato), con le gambe ferme e le braccia giù. **Sono difetti**: lui, o la tuta, che **scivola** da dove ha cliccato fino al telaio; le gambe che corrono ancora; il suo personaggio senza tuta al posto del telaio; la tuta girata male, anche per un attimo; un attimo senza né telaio né tuta. Rifatelo tre o quattro volte, e se puoi registra lo schermo: ogni volta lui, senza muovere il mouse, tiene premuto V, così il telaio resta girato come prima, e tu ridai `/tp <secondo> 0.5 -60 30.5 0 0`.
  - **Esce e rientra da fermo.** Tiene premuto V: la tuta resta lì, ed è il telaio; lui compare un passo più in là. Mai due tute, mai il telaio girato. Poi `/tp <secondo> 0.5 -60 38.5 0 10`, rientra con un clic, e tu guardi da fermo.
  - **Tiene R.** Sul tuo schermo non succede nulla: la sua tuta non si muove. Le mani che scendono le vede solo lui.
  - **Muore.** `/kill <secondo>`: la tuta resta in piedi, ed è il telaio; lui cade ai suoi piedi, senza tuta. Una tuta sola. Lui fa "Rinasci" ("Respawn").
  - **Il pesante.** `/tp <secondo> 0.5 -60 60.5 180 0` e `/execute as <secondo> run exoframe debug wear heavy scrap`; lui tiene premuto V. Tu `/tp @s 8.5 -60 60.5 90 0`. Lui, da `/tp <secondo> 0.5 -60 50.5 0 0`, entra di corsa, esce e rientra: lo stesso.
  - **I suoni.** Il pistone si sente anche da dove sei tu, nell'istante in cui la tuta compare o il telaio torna.

  Poi, se volete, scambiatevi i ruoli: lui guarda, tu entri. Annota se siete nella stessa casa o collegati da lontano, e per ogni difetto quante volte su quante lo hai visto.
- [ ] **16.** **Con una mod che disegna il corpo in prima persona, o che cambia le animazioni del giocatore** (solo se il proprietario ne usa una; se no annota "non provato"). Aggiungila alla cartella `mods` di un'istanza con le sue dipendenze, avvia il gioco e rifai i passi 2, 3, 7 e 8. Il cloud non l'ha provato. Il gesto delle mani passa dal gioco base, quindi dovrebbe andare d'accordo; una mod che disegna le mani da sé può non mostrarlo, o tenere fermo il braccio, e una che anima il corpo può far comparire la tuta di traverso per un attimo. Annota il nome e la versione della mod, e che cosa si vede. Se il gioco non parte conserva il crash report. Alla fine toglila.

## 6. Alla fine

- [ ] **17.** Da PowerShell la ricerca delle righe della mod (prima del passo 1) non stampa nulla. Guarda le righe `ERROR` e `WARN` di questa sessione, come dice "Cosa riportare". Esc → "Salva ed esci dal mondo" ("Save and Quit to Title") → "Esci dal gioco" ("Quit Game"). Se al punto C avevi messo da parte il file di config, rimettilo: `Move-Item config\redstone_exoframes.json.originale config\redstone_exoframes.json -Force`.

## 7. Cosa riportare

Per ognuna delle quattro varianti:

- [ ] una tabella con i punti A-F e i passi 1-17 per righe e l'esito (OK / non OK / non provato) per colonna, una colonna per variante; "n.d." per i passi non fatti su quella variante;
- [ ] per ogni passo non OK: uno screenshot, o meglio il pezzo di registrazione, e una riga che dice che cosa si vede di diverso da ciò che è scritto, quanto dura e quante volte su quante;
- [ ] gli screenshot chiesti anche quando va tutto bene: passi 5, 10 e 14;
- [ ] le annotazioni dei passi 2, 3 e 4 (se il cambio è fluido, se i suoni cadono al momento giusto), 6 (se la visuale torna indietro), 7 e 8 (se il gesto dà fastidio), 11 (quanto ci mette la tuta a rialzarsi), 15 (tutto ciò che hai visto, e la rete) e 16 (la mod, con la versione), anche quando è tutto come scritto;
- [ ] se il client non parte: crash report e ultime cento righe di `latest.log`;
- [ ] tutte le righe `ERROR` e `WARN` del log **di ogni sessione di gioco con i jar nuovi**, ciascuna con la sua traccia: le righe che la seguono senza un livello, cioè che non cominciano con `[` (la riga dell'eccezione, le righe `at ...`, `Caused by: ...` e `... N more`); la traccia finisce alla prima riga che ricomincia con `[`. Tutte, non solo quelle della mod: sulle due varianti Fabric il log non dice quale mod ha scritto una riga. Il log ricomincia a ogni avvio del gioco, quindi guardalo prima di ogni "Esci dal gioco". Da PowerShell, nella cartella dell'istanza, `Select-String -Path logs\latest.log -Pattern '/ERROR\]','/WARN\]' -Context 0,30` stampa ogni riga `ERROR` e `WARN` (segnata con `>`) e le 30 righe che la seguono, ciascuna dopo il nome del file e il numero della riga (`logs\latest.log:<numero>:`): la regola del `[` vale per il testo del log che viene dopo questo prefisso. Cinque righe sono note e innocue: riportale, ma non sono errori. Su tutte e quattro, a ogni avvio, i due `WARN` `Missing sound for event: minecraft:item.goat_horn.play` e `Missing sound for event: minecraft:entity.goat.screaming.horn_break`, due suoni che il gioco base nomina e non ha. Sulle due varianti Fabric i due `ERROR` `No data fixer registered for exoframe` e `No data fixer registered for heavy_exoframe`, che il gioco scrive per i due tipi di entità della mod. Su tutte e quattro può comparire il `WARN` `Shader rendertype_entity_translucent_emissive could not find sampler named Sampler2`, del gioco base;
- [ ] versioni realmente usate (loader, Java, dipendenze) se diverse dalla tabella di `m1-setup.md`, la lingua del gioco, i fotogrammi al secondo che fa di solito il PC, e i passi saltati con il motivo;
- [ ] le risposte del proprietario alle domande qui sotto.

## 8. Domande per il proprietario

Nessuna blocca il lavoro: per ognuna c'è scritto che cosa fa la mod adesso, e se non rispondi resta così. Stanno anche nel design della milestone 4 (§9, domande 17 e 18).

1. **Le mani giù** (passi 7, 8 e 9). Entrando nella tuta, e per i due secondi in cui tieni R, le mani scendono fuori dallo schermo e poi risalgono. Danno fastidio? Adesso è così. Si possono togliere in tutti e due i casi, o in uno solo.
2. **Il colpo di braccio che non c'è più** (passi 2 e 15). Cliccando su un telaio per entrare il braccio non si muove più, né il tuo né quello che gli altri vedono: era lui a far comparire la tuta con un braccio alzato. Ti manca? Adesso non c'è.

Una cosa da sapere, senza domanda: con un braccio montato e il torso no, fra le sbarre del petto si vede di nuovo il braccio del pilota (passo 10). E la tuta che si apre quando ci entri, nella versione che hai scelto il 27 dicembre, è la parte dopo questa.
