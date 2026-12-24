# Checklist in gioco: il telaio pesante, parte 4p-2 (fabbricarlo, e la stazione)

Per l'assistente che fa le prove sul PC Windows del proprietario, con i quattro jar di produzione della parte 4p-2 (quelli del branch `m4p2-banco`, o di `main` dopo l'unione della parte 4p-2). Non serve aver seguito il lavoro: qui sotto c'è tutto ciò che occorre sapere. I passi sono numerati da 1; accanto a ciascuno c'è il comando, il tasto o l'etichetta da usare e ciò che deve succedere. Annota l'esito di ogni passo (OK / non OK, con uno screenshot quando non è OK). Dove un passo dice "annota" senza un risultato atteso, il risultato non è noto in anticipo: scrivi che cosa succede.

Per capire quali jar hai: nella scheda creativa della mod, "Redstone Exoframes", il secondo oggetto è **Heavy Exoframe**, subito dopo Exoframe. Con i jar di prima non c'è: allora questa checklist non si fa, e riprendi i jar come al punto A.

**La parte 4p-2 fa del telaio pesante un oggetto da giocatore** (design exoframe pesante, `docs/superpowers/specs/2026-12-11-exoframe-pesante-design.md`, §12): si fabbrica, si posa anche sulla stazione, si smonta tutto a mano, protegge di più e costa di più del telaio di oggi. Nei testi qui sotto "il pesante" è il telaio alto quasi cinque blocchi, "il telaio di oggi" quello alto quasi tre, l'oggetto Exoframe. Dentro e fuori dal pesante, la sua grandezza, il braccio e la portata li prova la checklist della parte 4p-1 (`m4p1-pesante-dentro-e-fuori.md`): qui non si rifanno, salvo ciò che è cambiato dopo: rientrare a cella vuota (passo 27) e smontare un telaio standoci dentro (passo 28).

Le scritte della mod sono solo in inglese, anche con il gioco in italiano (design M4 §19.7): questa checklist le cita come stanno sullo schermo, dal file della lingua della mod (`en_us.json`). Le scritte del gioco base sono scritte in italiano, come le mostra il gioco in italiano, e fra parentesi in inglese, come nel gioco in inglese. Dove una scritta ha dentro il nome del tuo giocatore, qui c'è `<nome>`.

## Cosa c'è da vedere

- **Il pesante si fabbrica.** Al Banco da fabbricazione ("Crafting Table"): sei blocchi di ferro nelle due colonne ai lati, due blocchi di rame in alto e in basso nella colonna di mezzo, un blocco di redstone al centro. La ricetta compare nel ricettario con il primo lingotto di rame, come tutte quelle della mod.
- **La stazione costa di più.** Tre lingotti di rame in alto; in mezzo un'incudine **intera** fra due lingotti di ferro; in basso un blocco di redstone fra due lingotti di ferro. La ricetta di prima, con un Banco da fabbricazione al centro e una Polvere di redstone ("Redstone Dust"), non c'è più.
- **L'oggetto Heavy Exoframe** ha la sua icona e il suo posto nella scheda creativa, e nel suggerimento due righe in più: quanto spazio vuole, e che cosa si guadagna e si paga.
- **Posarlo** chiede cinque blocchi liberi in altezza. Con la stazione si fa da accovacciati: in piedi il clic la apre. Accanto alla testa di un altro pesante, dove i due si toccherebbero, si rifiuta.
- **La stazione** lavora sul pesante come sul telaio di oggi, e nell'anteprima lo disegna un po' più piccolo, così ci sta tutto a ogni angolo.
- **Smontarlo a mano.** Accovacciati e a mano vuota, un clic toglie il pezzo dell'altezza che guardi: sotto 2,1 blocchi le gambe, da lì a 4,2 il busto, le braccia e, finiti quelli, l'elmo; più in alto l'elmo. Quando all'altezza che guardi non c'è più nulla, il clic toglie la cella. Il telaio del tutto vuoto torna oggetto. Vale anche dove il pesante non ci starebbe in piedi, se sopra i suoi piedi ci sono tre blocchi liberi. **Da dentro**, cioè con gli occhi nel posto che il telaio occupa, gli stessi clic lo smontano tutto, gambe comprese, finché torna oggetto, in tutti e due i telai. Serve a chi, con un telaio addosso, scende in un pozzo dove ce n'è già uno uguale: prima non ne usciva più (passo 28).
- **Rientrare anche a secco.** Chi esce con V dove accanto non c'è posto, per esempio in un pozzo largo un blocco, resta con gli occhi dentro il telaio, e da lì il mirino prende solo lui. Adesso un clic a mano vuota lo fa rientrare anche con la cella a 0 RE, o senza cella. Vale per tutti e due i telai; da fuori la cella carica serve come prima.
- **Il per 3.** Il pesante ha tre volte la protezione del telaio di oggi, con un massimo di 30 punti di armatura, e paga tre volte i consumi e il rallentamento. I tre numeri stanno nella config, nella sezione `heavy`.
- **La visuale.** Nel pesante è quella di un giocatore senza tuta: il suo passo lento non la stringe più, nemmeno a cella vuota. Nel telaio di oggi è stretta come prima.
- **Le luci.** La cella, le spie e il vetro della visiera sono accesi solo con una cella che ha almeno 1 RE: senza cella, o a 0 RE, sono spenti, in tutti e due i telai, indossati e piazzati. Nelle parti di prima restavano sempre accesi. **Nel pesante di adesso, che è un segnaposto, di acceso c'è solo la cella, sulla schiena**: la visiera, gli occhi e le spie arrivano con la grafica vera.
- **I portali del Nether.** In un portale nuovo, alto 3 blocchi dentro, il pesante arriva a carponi e con i piedi sul pavimento, anche se il viaggio lo prende mentre salta o vola, e senza perdere vita. (Se accanto al portale un tappeto, una lastra o un gradino gli toglie il posto, arriva un blocco più su.)
- **Da lontano** un telaio piazzato ha subito i suoi pezzi e le sue luci, anche dove la distanza di simulazione del server è più corta di quella a cui si vede. Prima, finché non ti avvicinavi, si vedeva senza pezzi e con le luci accese.
- **Il telaio di oggi** per il resto è quello di prima: numeri, disegno, comandi.

## Cosa non c'è ancora (non è un errore)

- **La grafica vera del pesante:** quello che vedi è un segnaposto fatto di scatole a tinte piatte, e in qualche punto, da vicino, due facce si vedono a strisce. La grafica vera, con gli occhi rossi e la visiera, arriva con la parte 4p-3.
- **La telecamera in terza persona più lontana** per il pesante (F5): oggi sta alla distanza del gioco, 4 blocchi dagli occhi, e la tuta riempie lo schermo. Arriva in una parte dopo.
- **Il pesante e i portali piccoli.** Un portale del Nether nuovo, della misura minima, è alto 3 blocchi dentro: il pesante ne esce, ma in piedi non ci rientra finché non lo rifai alto 5. È così anche nel design (exoframe pesante §3.3); lo provano i passi dal 24 al 26.
- **Una galleria alta 2:** un pesante rimasto lì (per esempio perché ci sei morto dentro) da accanto non si svuota del tutto: vengono via le gambe e la cella, ma busto, braccia ed elmo stanno sopra il soffitto. Mettiti allora nel posto che occupa, perché un telaio non è solido e ci si cammina dentro: da lì gli stessi clic tolgono il resto, finché torna oggetto. Con 3 blocchi basta stare accanto (passo 13). Per indossarlo servono sempre cinque blocchi liberi in altezza.
- **Il telaio bloccato di un altro giocatore** non si smonta, nemmeno da dentro: ogni clic risponde "This exoframe is locked by its owner". Chi ci finisce sopra in un pozzo largo un blocco, da solo, può restarci chiuso: lo libera chiunque scavi la parete di lato, oppure il proprietario o un operatore (`docs/compat.md`, "Limiti noti e rinvii"). Per provarlo servono due giocatori: qui non c'è un passo.
- **Smontare un telaio da dentro con l'inventario quasi pieno.** Servono otto posti liberi, contando la mano. Con meno, l'ultimo pezzo arrivato resta in mano e il clic dopo lo rimonta: fai posto prima (`docs/compat.md`, "Limiti noti e rinvii"). Al passo 28 l'inventario è vuoto.
- **Arrivare in un'altra dimensione accanto a un ostacolo.** Chi ha un telaio addosso e arriva a ridosso di qualcosa alto 2 o 3 blocchi, per esempio un muretto, può ritrovarcisi sopra. Non perde vita, e può scendere (`docs/compat.md`, "Limiti noti e rinvii"). Nei passi dal 24 al 26 accanto ai portali non c'è nulla.
- **Salire posando blocchi sotto di sé, nel pesante, solo su Fabric 1.20.1.** Se salti e provi a posare un blocco intero sotto i piedi il clic non fa nulla: lì il blocco da cliccare è appena fuori portata (design exoframe pesante §12.14). Ci riescono le lastre, e la faccia di lato di un blocco vicino. Sulle altre tre varianti si sale come nel gioco. La portata la prova la checklist della parte 4p-1, qui non c'è un passo.
- **L'anteprima dell'inventario** con il pesante addosso: il gioco la lascia della misura di sempre, e il pesante non ci sta.

## Già verificato nella sessione cloud (24 dicembre 2026)

**JUnit** (502 per variante, tutti verdi sulle quattro varianti). Nuovi di questa parte, ventuno: `StationViewTest`, `StationViewCodecTest` e `StationLayoutTest` (+4: la corporatura del telaio arriva fino all'anteprima della stazione; un pesante con la cella vuota ci si disegna pesante e spento), `ClickZonesTest` (+1: le fasce del clic del pesante, con l'elmo per ultimo), `FrameRulesTest` (+3, e uno riscritto: il pesante cambia solo nei suoi tre numeri; il tetto dei 30 punti; la lentezza che non scende mai sotto quella di oggi; i tre numeri letti dalla config), `ExoframesConfigTest` e `ConfigFileTest` (+3: la sezione `heavy`; un file di prima, senza, prende i predefiniti in silenzio), `EnergyMeterTest` (+1), `SuitSummaryTagsTest` e `SuitViewTest` (+3: le luci seguono la cella), `SuitFovTest` (3: nel pesante la lentezza della tuta non conta per la visuale) e `AimLogTest` (+2: le righe della posizione e della visuale che le prove nel client leggono), `HeavyReachTest` (+1: su Fabric 1.20.1, saltando nel pesante, il blocco sotto i piedi è fuori portata).

**Test in mondo** (GameTest, 316 per variante, tutti verdi sulle quattro varianti). Nuovi di questa parte, venti: gli ingredienti quasi giusti non fabbricano nulla (`nearMissesCraftNothing`); il suggerimento dell'oggetto (`heavyTooltipSaysTheRoomAndTheTradeoff`); l'oggetto rifiutato con quattro blocchi liberi e con 4,9375, posato con cinque, anche sulla stazione da accovacciati, e un pesante raccolto e posato di nuovo che resta del suo proprietario (`heavyItemNeedsFiveFreeBlocks`, `heavyItemGoesOnTheStationCrouched`, `heavyPlacedAgainKeepsOwnerAndFlags`); posare, uscire e fare il passo fuori accanto alla testa di un pesante con i piedi molto più in basso (`placingSeesAHeavyAcrossASection`, `leavingSeesAHeavyAcrossASection`, `steppingOutSeesAHeavyAcrossASection`, `steppingOutOfAHeavyInTheAirUsesItsBox`); smontato tutto a mano da terra (`heavyClickBandsReachTheHelmet`); montato, riparato e smontato alla stazione (`heavyViewCarriesItsBuild`, `heavyIsFittedAndRepairedAtTheStation`); protezione, velocità e consumi (`heavyModifiersAreThreeTimesTodays`, `heavyDrainsThreeTimesTodays`); le luci sui dati, indossate e piazzate (`placedFrameLightsFollowTheCell`, `wornTorsoLightsFollowTheCell`); in un pozzo largo uno, chi esce dall'uno o dall'altro telaio ci rientra con la cella a 0 RE e senza cella, e da fuori no (`deadCellLetsYouBackInFromInsideTheFrame`); in quel pozzo, un telaio che sta dove sta chi ne indossa un altro uguale si smonta tutto con i soli clic da accovacciati, fino all'oggetto, e da un blocco di distanza no (`frameUnderYourFeetComesApartFromInside`); chi arriva da un portale con i piedi sotto il pavimento finisce sopra, subito a carponi, anche con un tappeto accanto (`arrivalInsideTheFloorIsLiftedOntoIt`); un telaio riletto dal disco ha subito i suoi pezzi e le sue luci (`reloadedFrameShowsItsRecordBeforeAnyTick`). Due test di prima provano le ricette nuove: ogni oggetto dalla sua forma (`everyRecipeCraftsFromItsShape`) e il lingotto di rame che le sblocca tutte (`aCopperIngotUnlocksEveryRecipe`).

**Client vero**, sul client di **sviluppo** (non sui jar di produzione), finestra 960×540, scala dell'interfaccia 2, con la sequenza `tools/client/m4p2_shots.sh`, che le corse di chiusura della parte fanno sulle quattro varianti, insieme a tutte le sequenze delle parti di prima. Sei controlli, fatti da uno script sugli scatti:

| Controllo | Che cosa prova |
|---|---|
| `icona` | nella barra degli oggetti l'icona del pesante c'è, e non è quella del telaio di oggi |
| `luci-giorno` | il pesante posato dall'oggetto, senza cella, ha la cella spenta; con una cella carica messa a mano si accende quella, e nient'altro cambia |
| `luci-buio` | lo stesso in una scatola di pietra chiusa |
| `anteprima` | alla stazione il pesante si disegna solo nel suo riquadro, e trascinando gira |
| `bordi` | a 0, 21, 90 e 180 gradi nessuna sua parte tocca il bordo del riquadro |
| `scelta` | un clic su un posto sceglie il pezzo, e nell'anteprima c'è ancora il pesante |

La stessa sequenza prova sul server, con clic veri: l'oggetto posato a terra e, da accovacciati, sulla stazione; il pesante raccolto; e in sopravvivenza, da terra, tutto ciò che un pesante ha addosso tolto a mano, elmo compreso. La sequenza della parte 4d (`m4d_shots.sh`) prova le luci spente e riaccese della tuta di oggi vista da dietro. La visuale è misurata nel client: il numero per cui il gioco allarga o stringe il campo visivo è 1,0000 senza tuta e nel pesante (fermo, camminando e a 0 RE), 1,1500 nel pesante di corsa; nel telaio di oggi 0,9250 fermo o camminando e 1,0525 di corsa.

**I passi di questa checklist**, con gli stessi clic e gli stessi comandi (dati dalla console del server, non scritti in chat; ai passi 4, 5 e 9 gli oggetti con `/item` invece di `/give`), provati nello stesso client con il gioco in italiano, su 1.21.1-neoforge e 1.20.1-forge: il ricettario e la griglia del banco (passi 2, 4 e 5); posare, montare, riparare e smontare il pesante (7-13); il colpo, la strada e l'energia nei due telai (14-16); i punti armatura con i pezzi rotti, con il per 3 e con il per 2 (17 e 18); i bersagli (19); le luci dei due telai indossati e piazzati, dell'inventario e dell'anteprima (20-22; il pesante indossato, visto da dietro con il `/tp` del passo 20, solo su 1.20.1-forge); il portale, con quattro viaggi saltando (24-26); il pozzo (27 e 28); la galleria alta 2 di "Cosa non c'è ancora"; e il clic destro tenuto. I numeri scritti nei passi sono quelli misurati lì. La scheda creativa, l'icona e il suggerimento (passo 6) si sono guardati su tutte e quattro le varianti.

Gli scatti di riferimento sono in `m4p2-screenshot/`, per `1.20.1-forge` e `1.21.1-neoforge`. Il nome è la variante, un trattino e la parola qui sotto, per esempio `m4p2-screenshot/1.20.1-forge-icona-pesante.png`:

- `icona-pesante`: l'icona del pesante, nel secondo posto della barra degli oggetti (passo 6);
- `pesante-sulla-stazione`: il pesante senza pezzi, di spalle, in piedi sulla stazione, con la cella spenta (passo 8);
- `anteprima-0` e `anteprima-90`: la schermata della stazione con il pesante di fronte e di fianco, dipinto di magenta (passo 10);
- `spento-giorno`, `acceso-giorno` e `acceso-buio`: il pesante senza pezzi, da dietro, senza cella e con la cella carica (passo 21);
- `oggi-spenta-giorno` e `oggi-accesa-giorno`: la tuta di oggi indossata, da dietro, dipinta di magenta, a 0 RE e con la cella carica (passo 20).

Sono del client di sviluppo, a 960×540 con la scala dell'interfaccia 2, senza ombre, senza gli effetti di campo visivo e con l'interfaccia visibile. Nel tuo gioco c'è l'ombra sotto il telaio, lo sfondo può essere diverso, e con un'altra finestra o un'altra scala il telaio è più grande o più piccolo. Con il telaio di oggi addosso, poi, la tua visuale è più stretta che negli scatti: al passo 20 la tuta si vede un po' più grande con la cella carica, e 1,7 volte più grande a 0 RE, con le gambe fuori dallo schermo. Non sono errori.

Il cloud non prova: i **jar di produzione** (tutti i passi); le due varianti **Fabric**, per i passi di questa checklist (salvo il 6); una **scheda grafica vera** (nel cloud il disegno è software), e quindi le luci come si vedono sul PC (passi 20-22), anche con le **mod di grafica** del proprietario (passo 23); il gioco **in giocatore singolo**, dove il server sta dentro il client: il viaggio nel portale (passi 24-26) e la config per 2 dopo un riavvio (passo 18), che nel cloud il server aveva dall'inizio; le materie prime (passo 3); che cosa si sente giocando con il per 3 (passi 14-16).

## 0. Preparazione

- [ ] **A.** Procurati i quattro jar di questa parte come nella sezione 0 di `m1-setup.md`: artefatto `redstone-exoframes-jars` dell'ultima esecuzione verde della CI sul branch **`main`** dopo l'unione della parte 4p-2 (prima dell'unione: sul branch `m4p2-banco`), oppure build locale con `collectJar` dallo stesso branch. L'esecuzione giusta è quella del commit `644ba24`, l'ultimo di questa parte che cambia il codice della mod, o di uno dopo. Sono `redstone-exoframes-fabric-0.1.0+mc1.20.1.jar`, `redstone-exoframes-fabric-0.1.0+mc1.21.1.jar`, `redstone-exoframes-forge-0.1.0+mc1.20.1.jar`, `redstone-exoframes-neoforge-0.1.0+mc1.21.1.jar`. Controllali con `bash tools/check_jars.sh <cartella>`: deve stampare `OK jars`.
- [ ] **B.** Usa le quattro istanze client della milestone 1 (tabella dei profili in `m1-setup.md`, sezione 2). Sostituisci nella cartella `mods` il jar vecchio con quello nuovo; nessun altro mod oltre alle dipendenze della tabella (loader API e GeckoLib). **Non avviare ancora il gioco:** prima il punto C.
- [ ] **C.** **Il file di config, prima del primo avvio con i jar nuovi**, in ognuna delle quattro istanze: i numeri dei passi valgono con i valori predefiniti. Da PowerShell, nella cartella dell'istanza: `if (Test-Path config\redstone_exoframes.json) { Move-Item config\redstone_exoframes.json config\redstone_exoframes.json.originale }`. Se il file c'era, ora è da parte (lo rimetti al passo 29), e al primo avvio il gioco ne scrive uno nuovo.
- [ ] **D.** Tieni aperta la cartella `docs/test-in-gioco/m4p2-screenshot/` del repository (scatti di riferimento, citati sotto; vedi in "Già verificato" che cosa mostrano), e accanto la cartella `m4d-screenshot`, che serve ai passi 20 e 21. Per i passi con uno scatto di riferimento usa quello di `1.20.1-forge` sulle due varianti 1.20.1 e quello di `1.21.1-neoforge` sulle due 1.21.1.
- [ ] **E.** Screenshot con F2 (finiscono in `<istanza>\screenshots\`). F1 nasconde e rimostra l'interfaccia. F5 cambia la telecamera: dalla prima persona a da dietro, poi di fronte, poi di nuovo la prima persona. F3 apre e chiude le informazioni di debug, sempre in inglese: a sinistra la riga `XYZ:` dice dove sei; a destra la riga `Display:` dice la misura della finestra del gioco. In "Opzioni..." ("Options...") controlla cinque voci, che i passi presuppongono:
  - il cursore "Campo visivo: Normale" ("FOV: Normal");
  - in "Accessibilità..." (su 1.20.1 "Impostazioni di accessibilità"; in inglese "Accessibility Settings...") il cursore "Effetti di campo visivo: 100%" ("FOV Effects: 100%"): a 0 il passo 19 non mostra nulla;
  - in "Aspetto..." ("Skin Customization...") "Mano principale: Destra" ("Main Hand: Right");
  - in "Grafica..." ("Video Settings...") il cursore "Luminosità" ("Brightness") deve dire "Predefinita" ("Default"), come negli scatti: serve al passo 20;
  - lì accanto la voce "Scala" ("GUI Scale"): lasciala com'è e annotala, con la misura della finestra.
- [ ] **F.** Il mondo di prova, che crei al passo 2: "Giocatore singolo" → "Crea un nuovo mondo" ("Singleplayer" → "Create New World"); nome del mondo `prova-4p2`; nella scheda "Gioco" modalità **"Creativa"** e **"Comandi: Sì"** ("Game" → "Game Mode: Creative", "Allow Cheats: ON"; su 1.21.1 "Allow Commands: ON"); nella scheda "Mondo" **"Tipo: Piatto"** ("World" → "World Type: Superflat") e **"Strutture: No"** ("Generate Structures: OFF"). I comandi attivi ti rendono operatore nel tuo mondo, e servono per tutti i comandi dei passi. Nel mondo piatto l'erba è a Y −61 e si sta in piedi a Y −60. Ogni passo ti porta dove serve con `/tp`, con il punto e la direzione (gli ultimi due numeri: 0 guarda a sud, 180 a nord, 90 a ovest, −90 a est; poi l'inclinazione, in giù se è positiva, in su se è negativa). Dopo un `/tp` non muovere il mouse prima del clic: la mira è già quella giusta.

Fai i passi su ognuna delle quattro varianti, ciascuna nella propria istanza e con il proprio mondo di prova, **nell'ordine**: molti usano ciò che ha lasciato quello prima. Il passo 23 si fa solo dove ci sono le mod di grafica. In creativa non volare: se premi due volte Spazio, tieni premuto Maiusc finché tocchi terra. "A mano vuota" vuol dire che in mano non hai nulla: scegli una casella vuota della barra degli oggetti (i tasti da 1 a 9).

**Un clic destro è un tocco breve.** Se tieni premuto il tasto per più di due decimi di secondo il gioco ripete il clic, e la ripetizione fa la cosa dopo: un telaio posato da accovacciati torna subito nell'inventario (passo 8); in piedi, in sopravvivenza, chi monta a mano un pezzo o la cella si ritrova dentro il telaio, se la cella è carica; in creativa, come al passo 21, la cella resta in mano e a ogni ripetizione ne arriva un'altra nell'inventario; da accovacciati, a mano vuota, i pezzi vengono via uno dopo l'altro. Non si perde nulla, ed è così anche nelle parti di prima (domanda 13 di `m3c-giocarci.md`, ancora aperta).

I passi usano spesso alcuni controlli del server, che rispondono in chat:

- `/execute if entity …` risponde in bianco "Il collaudo è stato superato (quantità: 1)" ("Test passed, count: 1") se trova ciò che cerca; `/execute unless entity …`, che vuole che non ci sia, risponde "Il collaudo è stato superato" ("Test passed"). Un collaudo che non passa risponde in rosso "Il collaudo non è stato superato" ("Test failed"): il passo allora non è OK.
- `/clear @s <oggetto> 0` non toglie nulla: scrive quanti di quegli oggetti hai ("Trovato una corrispondenza di 1 oggetto/i su <nome>", "Found 1 matching item(s) on player <nome>"), e con zero la riga è rossa ("Nessun oggetto trovato in <nome>", "No items were found on player <nome>"). Nei passi, "`/clear …`: 2" vuol dire che ne trova 2, "`/clear …`: riga rossa" che non ne trova. `/clear @s` da solo svuota l'inventario: se è già vuoto la riga è rossa, e non è un errore.
- `/fill` e `/setblock` rispondono "Blocchi piazzati: N" ("Successfully filled N block(s)") e "Cambiato il blocco in X, Y, Z" ("Changed the block at X, Y, Z").

Il log del client è `<istanza>\logs\latest.log`, e ricomincia a ogni avvio del gioco; per cercarci le righe della mod sul disegno della tuta, da PowerShell nella cartella dell'istanza: `Select-String -Path logs\latest.log -Pattern 'Suit rendering failed','Suit geometry has no bones'` (nessuna uscita = nessuna riga).

## 1. Avvio

- [ ] **1.** Avvia il client fino al menu principale con il jar nuovo: nessun crash, nessuna schermata d'errore del loader. Questa parte aggiunge ai jar delle quattro varianti un aggancio alla visuale del gioco (design exoframe pesante §12.7): se non si applicasse, il gioco si chiuderebbe con un crash all'avvio o entrando nel mondo, al passo 2. Da PowerShell, nella cartella dell'istanza:
  - `Select-String -Path config\redstone_exoframes.json -Pattern 'speedPenaltyMultiplier'`: una riga, con `3.0` (il file nuovo ha la sezione `heavy`, con i tre numeri del pesante);
  - `Select-String -Path logs\latest.log -Pattern 'Config file .*redstone_exoframes'`: nessuna uscita (il file si è letto senza problemi);
  - la ricerca delle righe della mod qui sopra: nessuna uscita.

  Lascia il gioco aperto: i passi dal 2 al 17 sono in questa sessione.

## 2. Le ricette, in sopravvivenza

- [ ] **2.** **Con il primo lingotto di rame.** Crea il mondo di prova come in F ed entra. Scrivi `/difficulty peaceful`, `/gamerule doMobSpawning false`, `/gamerule doDaylightCycle false`, `/time set noon` (sempre giorno) e `/gamemode survival` ("Impostato la tua modalità di gioco: Sopravvivenza", "Set own game mode to Survival Mode"). `/tp @s 20.5 -60 0.5 0 30` e `/setblock 20 -60 2 minecraft:crafting_table`: davanti a te c'è un Banco da fabbricazione ("Crafting Table"). `/give @s minecraft:copper_ingot`: in alto a destra compare per qualche secondo l'avviso "Nuove ricette sbloccate!" ("New Recipes Unlocked!").

  Clic destro sul banco: si apre "Fabbricazione" ("Crafting"). Se il ricettario è chiuso aprilo, con il libro verde accanto alla griglia. Passa il mouse sul pulsante in alto a destra nel ricettario: deve dire "Tutte le ricette" ("Showing All"); se dice "Ricette realizzabili" ("Showing Craftable"), un clic lo cambia. Nel campo di ricerca ("Cerca...", "Search...") scrivi, in inglese anche con il gioco in italiano:
  - `heavy`: c'è una sola ricetta, **Heavy Exoframe**. Cliccala: nella griglia compaiono in trasparenza gli ingredienti, sei blocchi di ferro nelle due colonne ai lati, un blocco di rame in alto e uno in basso in mezzo, un blocco di redstone al centro;
  - `station`: una sola ricetta, **Maintenance Station**. Cliccala: tre lingotti di rame in alto, l'incudine al centro fra due lingotti di ferro, un blocco di redstone in basso fra due lingotti di ferro.

  Fai uno screenshot di ciascuna. Esc.
- [ ] **3.** **Le materie prime.** `/give @s minecraft:iron_ingot 89`, `/give @s minecraft:copper_ingot 20` e `/give @s minecraft:redstone 18`: con il lingotto del passo 2 è tutto ciò che serve per il pesante e per la stazione, e non avanza nulla. Al banco fabbrica, nella griglia, **nove** Blocchi di ferro ("Block of Iron", nove lingotti ciascuno), **due** Blocchi di rame ("Block of Copper", nove lingotti ciascuno), **due** Blocchi di redstone ("Block of Redstone", nove polveri ciascuno) e **una** Incudine ("Anvil": tre blocchi di ferro in alto, un lingotto al centro, tre lingotti in basso). Ti restano sei blocchi di ferro, due di rame, due di redstone, un'incudine, quattro lingotti di ferro e tre di rame.
- [ ] **4.** **Il pesante, e tre ricette sbagliate.** `/give @s minecraft:exposed_copper 2` e `/give @s minecraft:waxed_copper_block 2`. Al banco metti i sei blocchi di ferro nelle due colonne ai lati e un blocco di redstone al centro. Nei due posti che restano, in alto e in basso nella colonna di mezzo, prova uno dopo l'altro (i blocchi cerati hanno lo stesso disegno di quelli giusti: li distingue il nome, passandoci sopra il mouse):
  - due blocchi di Rame esposto ("Exposed Copper"): la casella del risultato resta **vuota**;
  - due Blocchi di rame cerati ("Waxed Block of Copper"): **vuota**;
  - due **lingotti** di rame al posto dei blocchi: **vuota**;
  - i due Blocchi di rame: compare **Heavy Exoframe**. Prendilo, e mettilo nella barra degli oggetti.

  Esc. `/clear @s redstone_exoframes:heavy_exoframe 0`: 1. `/clear @s minecraft:iron_block 0`: riga rossa (i blocchi di ferro sono finiti).
- [ ] **5.** **La stazione, e due incudini rovinate.** `/give @s minecraft:chipped_anvil` e `/give @s minecraft:damaged_anvil`. Al banco metti i tre lingotti di rame nella riga in alto, i quattro di ferro ai due lati della riga di mezzo e di quella in basso, e il blocco di redstone in basso al centro. Al centro della griglia prova le tre incudini, che si somigliano (guarda il nome, passandoci sopra il mouse):
  - l'Incudine scheggiata ("Chipped Anvil"): la casella del risultato resta **vuota**;
  - l'Incudine danneggiata ("Damaged Anvil"): **vuota**;
  - l'Incudine intera: compare **Maintenance Station**. Prendila, e mettila nella barra degli oggetti.

  Esc. `/clear @s redstone_exoframes:station 0`: 1. `/clear @s minecraft:iron_ingot 0`, `/clear @s minecraft:copper_ingot 0` e `/clear @s minecraft:redstone 0`: riga rossa tutte e tre (le materie prime sono finite). Tieni i due oggetti: servono ai passi 7 e 8.

## 3. L'oggetto

- [ ] **6.** **La scheda creativa.** `/gamemode creative` e premi E. Apri la scheda della mod, "Redstone Exoframes", che ha per icona la cella rossa: se non c'è fra le schede, è nella pagina dopo (su Forge e NeoForge le frecce `<` e `>` sopra le schede, su Fabric le due frecce piccole a destra del titolo). Nella prima riga, da sinistra: Exoframe, **Heavy Exoframe**, Scrap Helmet, Scrap Torso, Scrap Arm, Scrap Leg, Redstone Cell, Cell Charger, Maintenance Station; nella seconda Repair Kit.
  - **L'icona.** Quella di Exoframe è una figura grigia e sottile, con un trattino rosso nel petto; quella di Heavy Exoframe, accanto, è una figura larga, che riempie tutto il posto, con le spalle enormi e squadrate, le gambe corte e un quadrato rosso nel petto, come in `m4p2-screenshot/1.20.1-forge-icona-pesante.png` (sulle 1.21.1: `m4p2-screenshot/1.21.1-neoforge-icona-pesante.png`). Si distinguono a colpo d'occhio.
  - **Il suggerimento.** Passa il mouse su Heavy Exoframe: sotto il nome sei righe grigie, in quest'ordine: "Needs 5 free blocks of height", "Protects more, but walks slower and uses more energy", "Right-click a block to place it", "Right-click it with pieces and a charged cell to mount them", "Right-click it with an empty hand to get in", "Sneak and right-click with an empty hand to take things off". Con una finestra piccola le righe lunghe possono andare a capo. Su Exoframe ci sono solo le ultime quattro.

  Fai uno screenshot con il suggerimento di Heavy Exoframe aperto. Esc.

## 4. Piazzarlo

- [ ] **7.** **Quattro blocchi liberi, poi cinque.** `/gamemode survival`. Prendi in mano l'oggetto Heavy Exoframe del passo 4. `/fill 39 -56 0 41 -56 2 minecraft:glass`: un soffitto di vetro a 4 blocchi dall'erba. `/tp @s 40.5 -60 -1.5 0 30` (guardi l'erba sotto il vetro) e clic destro: **non** compare nulla, e sulla barra delle azioni (la riga sopra la barra degli oggetti) c'è "There is not enough room for the exoframe here". L'oggetto è ancora in mano: `/clear @s redstone_exoframes:heavy_exoframe 0`: 1.

  `/fill 39 -56 0 41 -56 2 minecraft:air` e `/fill 39 -55 0 41 -55 2 minecraft:glass`: ora i blocchi liberi sono 5. Senza muoverti, clic destro: sotto il vetro compare in piedi il pesante, grigio e senza pezzi, e l'oggetto lascia la mano. Da così vicino, guardando in giù, ne vedi solo le gambe: alza lo sguardo per vederlo tutto. `/execute if entity @e[type=redstone_exoframes:heavy_exoframe,x=40.5,y=-60,z=1.5,distance=..0.2]`: quantità 1.

  **Raccoglilo:** `/tp @s 40.5 -60 -1.5 0 0`, tieni premuto Maiusc e, a mano vuota, clic destro sul pesante: sparisce, e l'oggetto torna nel tuo inventario, in una casella che non è quella in mano. `/clear @s redstone_exoframes:heavy_exoframe 0`: 1.
- [ ] **8.** **Sulla stazione, da accovacciati.** Con la Maintenance Station del passo 5 in mano, `/tp @s 0.5 -60 0.5 0 55` e clic destro: davanti a te c'è la stazione, larga due blocchi. `/setblock 0 -60 3 minecraft:stone` e `/tp @s 0.5 -59 3.5 180 36.5`: sei in piedi su un blocco di pietra, dietro la stazione, e guardi il suo piano. Prendi in mano l'oggetto Heavy Exoframe.
  - **In piedi**, clic destro: il pesante non si posa. Il clic va alla stazione, che non ha un telaio vicino: sulla barra delle azioni "No exoframe nearby: place one on the station or within 2 blocks". L'oggetto è ancora in mano.
  - **Con Maiusc tenuto**, un clic destro **breve**: il pesante è in piedi sulla stazione (se tieni premuto il tasto destro torna subito nell'inventario: riprova). `/execute if entity @e[type=redstone_exoframes:heavy_exoframe,x=0.5,y=-59,z=1.5,distance=..0.2]`: quantità 1.

  `/tp @s 0.5 -60 -5.5 0 0`: lo vedi di spalle, sulla metà sinistra della stazione, con il rettangolo della cella scuro, come in `m4p2-screenshot/1.20.1-forge-pesante-sulla-stazione.png` (sulle 1.21.1: `m4p2-screenshot/1.21.1-neoforge-pesante-sulla-stazione.png`). Fai uno screenshot.
- [ ] **9.** **Su un ripiano, accanto alla testa di un pesante.** `/gamemode creative` (il ripiano è alto: in creativa una caduta non fa male). `/setblock 61 -49 0 minecraft:stone_slab`, `/tp @s 61.2 -48.5 0.5 180 0` e `/exoframe debug place heavy bare`: in chat "Placed a bare heavy exoframe", un pesante su una lastra sospesa. `/fill 57 -45 0 60 -45 0 minecraft:stone` ("Blocchi piazzati: 4"): il ripiano, che arriva accanto alla sua testa. `/give @s redstone_exoframes:heavy_exoframe` e prendilo in mano.
  - `/tp @s 57.5 -44 0.5 -90 28.4`: sei sul ripiano, rivolto alla testa del pesante, e guardi l'ultimo blocco del ripiano. Clic destro: "There is not enough room for the exoframe here", e non compare nulla: il pesante nuovo entrerebbe nella testa dell'altro. `/execute unless entity @e[type=redstone_exoframes:heavy_exoframe,x=60.5,y=-44,z=0.5,distance=..0.2]`: superato.
  - **La controprova.** `/tp @s 57.5 -44 0.5 -90 23` (guardi la testa) e `/exoframe remove`: "Exoframe removed; its contents are on the ground", e il pesante della lastra non c'è più. `/tp @s 57.5 -44 0.5 -90 28.4` e clic destro, nello stesso punto di prima: ora il pesante si posa sul ripiano. Lo stesso controllo con `if` al posto di `unless`: quantità 1.

## 5. La stazione con un pesante sopra

- [ ] **10.** **Montarlo e guardarlo intero.** Ancora in creativa: `/clear @s`, premi E e prendi dalla scheda della mod **una Redstone Cell** (il suggerimento dice "10000 / 10000 RE": quella che dà `/give` è scarica), mettila nella barra ed Esc. `/gamemode survival`, poi `/give @s redstone_exoframes:scrap_helmet`, `/give @s redstone_exoframes:scrap_torso`, `/give @s redstone_exoframes:scrap_arm 2` e `/give @s redstone_exoframes:scrap_leg 2`.

  `/tp @s 0.5 -60 0.5 0 60` e clic destro: si apre la schermata "Maintenance Station". A sinistra i posti dei pezzi, tutti vuoti, visti di fronte: in alto l'elmo; sotto braccio destro, torso, braccio sinistro; poi le due gambe; più in basso la cella. A destra l'**anteprima**: il pesante di fronte, senza pezzi, **intero**, dai piedi sulla pedana alla cima.
  - **Montare.** Clic su un pezzo nel tuo inventario, in basso (lo prendi sul cursore), e clic sul suo posto: il cursore si svuota, il posto prende il bordo verde e il pezzo compare sul pesante dell'anteprima. Fallo con i sei pezzi e, per ultima, con la cella, il cui posto prende un bordo rosso scuro. (Maiusc e clic su un oggetto del tuo inventario non lo monta: lo sposta fra la barra e le tre file.)
  - **Girarlo.** Tieni premuto il tasto sinistro sull'anteprima e trascina piano di lato, per un giro intero: a nessun angolo l'elmo, le mani o i piedi escono dal riquadro o vengono tagliati. Le due viste di fronte e di fianco sono come in `m4p2-screenshot/1.20.1-forge-anteprima-0.png` e `m4p2-screenshot/1.20.1-forge-anteprima-90.png` (sulle 1.21.1 gli stessi nomi con `1.21.1-neoforge`; lì il pesante è dipinto di magenta). Di spalle, la cella è **accesa**, rossa. Fai uno screenshot di spalle.
  - **Smontare.** Maiusc e clic sul posto dell'elmo: il posto si svuota, l'elmo torna nel tuo inventario e sparisce dall'anteprima. Rimontalo. Esc.
- [ ] **11.** **Ripararlo.** A mano vuota, `/tp @s 0.5 -60 0.5 0 0` e clic destro sul pesante: entri, e sei in piedi sulla stazione. `/exoframe debug wear heavy scrap 2` ("Wearing the scrap heavy exoframe"): i sei pezzi diventano quasi rotti, e la figurina dell'HUD, in basso a sinistra, è rossa. Tieni premuto **V** per un secondo: esci, e il pesante resta sulla stazione. `/give @s minecraft:iron_ingot 10`.

  `/tp @s 0.5 -60 0.5 0 60` e clic destro: i sei posti hanno il bordo rosso. Clic sul posto dell'elmo: al centro "Scrap Helmet", "Critical" e "26 / 180". Clic su **"Repair"**: "Damaged", "71 / 180", e i lingotti sono 9. Il pulsante accanto ora dice **"All: 3"**: clic, e l'elmo è "Intact", "180 / 180", con il bordo verde, e i lingotti sono 6. Sono gli stessi prezzi del telaio di oggi. Esc.

## 6. Smontarlo a mano, da terra

- [ ] **12.** **All'aperto, elmo compreso.** Sei in sopravvivenza. `/clear @s`, `/tp @s 80.5 -60 0.5 0 0` e `/exoframe debug place heavy scrap` ("Placed a scrap heavy exoframe"). `/tp @s 80.5 -60 -4.5 0 -15`: lo vedi di spalle, con i sei pezzi e la cella **accesa**.

  I clic che seguono sono clic destri a mano vuota, ciascuno **con Maiusc tenuto** (senza, ti fa entrare): brevi, uno alla volta, aspettando che l'oggetto arrivi nell'inventario.
  - **Guardando dritto:** `/tp @s 80.5 -60 -1.1 0 0`. Il primo clic toglie una gamba, il secondo l'altra, il **terzo la cella**. `/clear @s redstone_exoframes:scrap_leg 0`: 2; `/clear @s redstone_exoframes:redstone_cell 0`: 1. `/tp @s 80.5 -60 -4.5 0 -15`: il rettangolo della cella è **spento**, rosso scurissimo (il segnaposto lo disegna anche senza cella). Torna con `/tp @s 80.5 -60 -1.1 0 0` e fai un quarto clic: non succede nulla. Lascia Maiusc e fai un clic destro: **non entri**, e sulla barra delle azioni c'è "The exoframe needs a charged cell (charge cells in a charger)". Da fuori del telaio la cella carica serve (al passo 27, da dentro, no).
  - **Guardando in su:** `/tp @s 80.5 -60 -1.1 0 -55.25`. Quattro clic: il torso, un braccio, l'altro braccio, l'**elmo**. `/clear @s redstone_exoframes:scrap_torso 0`: 1; `/clear @s redstone_exoframes:scrap_arm 0`: 2; `/clear @s redstone_exoframes:scrap_helmet 0`: 1.
  - **Il telaio vuoto.** Un quinto clic: il pesante sparisce e torna oggetto. `/clear @s redstone_exoframes:heavy_exoframe 0`: 1.
- [ ] **13.** **In una caverna alta 3.** `/clear @s`. `/fill 98 -57 -4 102 -57 4 minecraft:stone` ("Blocchi piazzati: 45"): un soffitto di pietra a 3 blocchi. `/tp @s 100.5 -60 0.5 0 0` e `/exoframe debug wear heavy scrap`: il pesante lì in piedi non ci sta, e il gioco ti mette a carponi. Tieni premuto V: esci, e il pesante resta lì in piedi, con la parte alta dentro e sopra il soffitto. Poi, senza rompere nessun blocco, con gli stessi clic del passo 12 (destro, a mano vuota, con Maiusc tenuto):
  - `/tp @s 100.5 -60 -1.1 0 12.68`, tre clic: una gamba, l'altra, la cella;
  - `/tp @s 100.5 -60 -1.1 0 -47.9` (guardi appena sotto il soffitto), quattro clic: il torso, un braccio, l'altro, l'elmo; e un quinto: il pesante torna oggetto. `/clear @s redstone_exoframes:heavy_exoframe 0`: 1.

## 7. Il per 3, accanto al telaio di oggi

Nei passi da 14 a 18 confronti i due telai. La fila dell'armatura è quella del gioco, sopra i cuori: dieci icone da due punti, quindi è piena già a 20 punti. Se le righe della chat la coprono, aspetta che svaniscano: una decina di secondi. Il numero esatto lo dà `/attribute @s minecraft:generic.armor get` ("Valore dell'attributo Punti armatura dell'entità <nome>: 30.0", "Value of attribute Armor for entity <nome> is 30.0").

- [ ] **14.** **Lo stesso colpo.** Sei in sopravvivenza. `/clear @s`, `/tp @s 120.5 -60 0.5 0 0` (all'aperto) e `/gamerule naturalRegeneration false` (la salute non ricresce da sola: così la leggi con calma). Per ciascuno dei due telai, prima `/exoframe debug wear scrap` (quello di oggi) e poi `/exoframe debug wear heavy scrap` (il pesante): guarda la fila dell'armatura; `/effect give @s minecraft:instant_health 1 4` (dieci cuori); aspetta due secondi; `/damage @s 10 minecraft:cactus` ("Inflitti 10.0 danni a <nome>", "Applied 10.0 damage to <nome>"); guarda i cuori e scrivi `/data get entity @s Health`.

  | | Telaio di oggi | Pesante |
  |---|---|---|
  | Fila dell'armatura | sette icone e mezza | piena, dieci icone |
  | `/attribute …` | 15.0 | 30.0 |
  | Cuori dopo il colpo | sette | nove |
  | `/data get entity @s Health` | `14.0f` | `18.0f` |

- [ ] **15.** **Il passo, e quanto dura la cella.** Per ciascuno dei due telai, con gli stessi due `/exoframe debug wear` del passo 14: `/tp @s 300.5 -60 0.5 -90 0`, `/exoframe debug energy 10000` ("Cell charge set to 10000 RE"), poi tieni premuto W, senza correre, per **un minuto** con l'orologio. Fermati, leggi la X nella riga `XYZ:` di F3, la percentuale nell'HUD in basso a sinistra, e scrivi `/exoframe debug energy`.

  | Dopo un minuto | Telaio di oggi | Pesante |
  |---|---|---|
  | X | circa 521 (220 blocchi) | circa 443 (142 blocchi) |
  | HUD | 95 % circa | 85 % circa |
  | `/exoframe debug energy` | circa 9520 RE | circa 8560 RE |

  A questo passo una cella piena dura 20 minuti e 50 secondi nel telaio di oggi e 6 minuti e 57 nel pesante. Annota i tuoi numeri.
- [ ] **16.** **La corsa a salti.** Per ciascuno dei due telai, di nuovo `/tp @s 300.5 -60 0.5 -90 0` ed `/exoframe debug energy 10000`; poi tieni premuti insieme Ctrl, W e Spazio per **dieci secondi**. Il pesante fa quasi la strada del telaio di oggi (65 blocchi contro 69, circa), ma spende tre volte tanto: l'HUD scende all'86 % circa, contro il 95 %. Che saltando il pesante sia quasi veloce come l'altro è noto e accettato (design exoframe pesante §12.3). Annota i tuoi numeri. `/exoframe debug wear off`.
- [ ] **17.** **Con il busto e una gamba rotti.** Il pesante del passo 11 è ancora sulla stazione. `/gamemode creative` (qui le riparazioni sono gratis). A mano vuota, `/tp @s 0.5 -60 0.5 0 0` e clic destro sul pesante: entri. `/exoframe debug wear heavy scrap 3`: i sei pezzi sono rotti. Tieni premuto V: esci. `/tp @s 0.5 -60 0.5 0 60` e clic destro sulla stazione: clic sul posto dell'elmo e poi su **"All: 4"**; lo stesso per le due braccia e per **una** gamba. Restano rotti, con il bordo grigio, il torso e l'altra gamba. Esc.

  `/tp @s 0.5 -60 0.5 0 0`, a mano vuota, clic destro sul pesante: entri. `/gamemode survival`: la fila dell'armatura è **piena**, e `/attribute @s minecraft:generic.armor get` dice **25.0**. Con il solo torso rotto sarebbero 30: fino a un terzo della protezione si può rompere senza perdere punti. Quando la chat è svanita fai uno screenshot, con la fila dell'armatura in vista. **Resta dove sei**, con il pesante addosso.
- [ ] **18.** **Lo stesso pesante con il per 2.** Guarda le righe `ERROR` e `WARN` del log, come dice "Cosa riportare", perché il log ricomincia. Esc → "Salva ed esci dal mondo" ("Save and Quit to Title") → "Esci dal gioco" ("Quit Game"). Da PowerShell, nella cartella dell'istanza: `Set-Content -Path config\redstone_exoframes.json -Value '{"heavy": {"protectionMultiplier": 2.0}}' -Encoding ascii`. Avvia il gioco ed entra in `prova-4p2`: sei ancora il pesante, sulla stazione, in sopravvivenza.
  - La fila dell'armatura è scesa a **otto icone e mezza**, e `/attribute @s minecraft:generic.armor get` dice **17.0**. Quando la chat è svanita fai uno screenshot, come al passo 17.
  - **Con un pezzo rotto solo.** `/gamemode creative`, tieni premuto V (esci), `/tp @s 0.5 -60 0.5 0 60`, clic destro sulla stazione, clic sul posto della gamba con il bordo grigio e su "All: 4". Esc. `/tp @s 0.5 -60 0.5 0 0`, a mano vuota, clic destro sul pesante (entri) e `/gamemode survival`: con il solo torso rotto la fila è di nuovo **piena**, e il numero è **21.0**. Tieni premuto V: esci, e il pesante resta sulla stazione, dove serve al passo 22.
  - Da PowerShell `Select-String -Path logs\latest.log -Pattern 'Config file .*redstone_exoframes'` non stampa nulla.

  Poi `Remove-Item config\redstone_exoframes.json`: al prossimo avvio il gioco ne scrive uno nuovo, con i valori predefiniti. Fino ad allora la protezione resta per 2, e per i passi che seguono non cambia nulla. `/gamerule naturalRegeneration true`.

## 8. La visuale

- [ ] **19.** **Lo stesso muro, senza tuta e nei due telai.** Prima guarda le due voci del punto E: "Campo visivo: Normale" ed "Effetti di campo visivo: 100%". `/gamemode creative`, `/tp @s 160.5 -60 2.5 0 0` e `/fill 138 -60 12 183 -50 12 minecraft:target` ("Blocchi piazzati: 506"): davanti a te un muro di Bersagli ("Target"), larghi un blocco ciascuno. Per ogni riga della tabella torna lì con lo stesso `/tp`, resta fermo e conta quanti bersagli **interi** ci sono, da un bordo all'altro dello schermo, nella fila del mirino. I numeri valgono per una finestra 16:9 (per esempio 1920×1080 o 854×480); con un'altra forma cambiano, e conta il confronto.

  | | Bersagli interi |
  |---|---|
  | senza tuta | 23 |
  | nel pesante (`/exoframe debug wear heavy scrap`) | 23 |
  | nel pesante a cella vuota (`/exoframe debug energy 0`) | 23 |
  | nel telaio di oggi (`/exoframe debug wear scrap`) | 21 |
  | nel telaio di oggi a cella vuota (`/exoframe debug energy 0`) | 13 |

  Fai uno screenshot di ognuna delle cinque viste. Poi, **in movimento**, ogni volta da `/tp @s 160.5 -60 -20.5 0 0`:
  - nel pesante con la cella carica (`/exoframe debug wear heavy scrap`): cominci a camminare (W) e la visuale **non** cambia; cominci a correre (Ctrl e W) e si **allarga** di colpo;
  - senza tuta (`/exoframe debug wear off`): lo stesso, camminando non cambia e correndo si allarga;
  - nel telaio di oggi (`/exoframe debug wear scrap`): correndo si allarga anche lì, ma parte da più stretta.

## 9. Le luci

"Allinea" vuol dire: scrivi il `/tp`, premi W per un attimo e ripeti lo stesso `/tp`, così il corpo si gira come la testa.

- [ ] **20.** **Indossate, di giorno e di notte.** `/gamemode creative`, `/time set noon` ed `/exoframe debug wear scrap`, poi allinea con `/tp @s 220.5 -60 0.5 180 15`.
  - **Il telaio di oggi, da dietro** (F5 una volta), di giorno: la cella dietro le sue barre e le due spie sopra di lei sono rosse e accese. `/exoframe debug energy 0`: si **spengono** subito, di un rosso scurissimo, come vetro spento; il resto della tuta non cambia (la visuale si stringe, come al passo 19, e la vedi più grande); nell'HUD "0%" in grigio. Come in `m4p2-screenshot/1.20.1-forge-oggi-spenta-giorno.png` (lì la tuta è dipinta di magenta). `/exoframe debug energy 10000`: si riaccendono, come in `m4p2-screenshot/1.20.1-forge-oggi-accesa-giorno.png` (sulle 1.21.1 gli stessi nomi con `1.21.1-neoforge`).
  - **Di fronte** (F5 un'altra volta): le tre barrette rosse sul petto, in basso a destra, si spengono e si riaccendono allo stesso modo con gli stessi due comandi.
  - **Di notte, di fronte.** `/time set midnight`. Con la cella carica sono accese le tre barrette e, nella fessura sotto l'elmo, il **vetro della visiera**, una riga sottile di riquadri verde-azzurri, scuri tranne uno più chiaro, come in `m4d-screenshot/1.20.1-forge-buio-fronte.png` (sulle 1.21.1: `m4d-screenshot/1.21.1-neoforge-buio-fronte.png`; lì è una stanza chiusa). `/exoframe debug energy 0`: tutto spento, e la visiera è **nera**. Fai uno screenshot acceso e uno spento. Di giorno il vetro spento e quello acceso si somigliano: guardalo di notte.
  - **Il pesante, da dietro.** F5 due volte (prima la prima persona, poi da dietro), `/exoframe debug wear heavy scrap` e `/tp @s 220.5 -60 0.5 180 -15` (guardi un po' in su, così la telecamera scende all'altezza della cella): di acceso c'è solo la cella, il rettangolo rosso in basso in mezzo alla schiena. `/exoframe debug energy 0`: si spegne, di un rosso scurissimo; `/exoframe debug energy 10000`: si riaccende. Lo stesso di giorno (`/time set noon`). Di fronte il pesante non ha nessuna luce, né accesa né spenta: è il segnaposto. F5 due volte (la prima persona).
- [ ] **21.** **Piazzati.** `/gamemode creative` e `/time set noon`. Lascia lì i due telai con la cella vuota:
  - `/tp @s 230.5 -60 0.5 180 0`, `/exoframe debug wear scrap`, `/exoframe debug energy 0`, e tieni premuto V;
  - `/tp @s 234.5 -60 0.5 180 0`, `/exoframe debug wear heavy scrap`, `/exoframe debug energy 0`, e tieni premuto V.

  `/tp @s 232.5 -60 8.5 180 -5`: li vedi tutti e due di spalle, a sinistra quello di oggi e a destra il pesante, con le celle **spente** (quella del pesante come in `m4p2-screenshot/1.20.1-forge-spento-giorno.png`; lì il telaio è senza pezzi). `/tp @s 232.5 -60 -7.5 0 -5`: di fronte, a destra quello di oggi, con le tre barrette spente e la visiera scura. Fai uno screenshot di spalle e uno di fronte.

  Premi E, prendi dalla scheda della mod una **Redstone Cell** carica ("10000 / 10000 RE") e tienila in mano. `/tp @s 230.5 -60 3.5 180 0` e un clic destro breve sul telaio di oggi, poi `/tp @s 234.5 -60 3.5 180 0` e un clic destro breve sul pesante: le luci si accendono al clic (della cella del pesante, da così vicino, vedi solo il bordo di sotto, una striscia rossa in cima allo schermo). In creativa la cella ti resta in mano, e quella vuota va nell'inventario. Riguardali dai due punti di prima, di giorno e di notte (`/time set midnight`): accesi. Quello di oggi, di fronte e di notte, è come in `m4d-screenshot/1.20.1-forge-buio-telaio.png`; il pesante, di spalle, come in `m4p2-screenshot/1.20.1-forge-acceso-giorno.png` e `m4p2-screenshot/1.20.1-forge-acceso-buio.png` (sulle 1.21.1 gli stessi nomi con `1.21.1-neoforge`).

  **Il cambio della cella.** Con la cella carica nella barra: `/exoframe debug wear scrap` ed `/exoframe debug energy 0`, F5 (da dietro): spento. Tieni premuto **R** per due secondi: sulla barra delle azioni "Hold to swap the cell… N%", poi l'HUD torna al 100% e le luci si riaccendono. F5 due volte.
- [ ] **22.** **Gli altri disegni della tuta.** Le luci si spengono anche lì. Fai uno screenshot di ognuno dei due, a luci spente.
  - **L'inventario.** Con il telaio di oggi addosso, `/time set noon`, `/gamemode survival` ed `/exoframe debug energy 0`, poi E: nel disegno del tuo personaggio le tre barrette rosse sul petto sono spente, e il vetro della visiera, in cima al disegno, è nero. Esc, `/exoframe debug energy 10000`, E: tutto acceso. Esc.
  - **L'anteprima della stazione.** `/exoframe debug wear off`, `/clear @s` (via le altre celle), `/tp @s 0.5 -60 0.5 0 60` e clic destro: c'è il pesante del passo 18, con la cella. Trascina l'anteprima finché è di spalle: la cella è accesa. Maiusc e clic sul posto della cella: nell'anteprima si spegne subito. Clic sulla cella nel tuo inventario e clic sul suo posto: si riaccende. Esc.

  Il braccio in prima persona non ha luci da guardare: la piccola spia rossa dell'avambraccio, accesa o spenta, resta fuori dallo schermo (provato nel cloud: con i pezzi, da fermo, camminando e dando un colpo; con il telaio nudo, solo su 1.20.1-forge, dando un colpo e con una mappa in due mani).
- [ ] **23.** **Con le mod di grafica del proprietario** (solo se sul PC ci sono; se no annota "non provato"). Una mod che riordina i disegni potrebbe spegnere le luci accese, o lasciare accese quelle spente. Fai come al passo 15 di `m4d-grafica.md`, che dice quali mod, come metterle e che cosa annotare: esci dal gioco (prima guarda le righe `ERROR` e `WARN` del log), mettile tutte insieme nella cartella `mods`, avvia e rientra in `prova-4p2`. Poi, al posto delle prove scritte là, rifai i passi **20** e **21** di questa checklist. Ogni volta, prima del 21, scrivi `/exoframe debug wear off` (dal passo 20 hai addosso il pesante, e dalla sua altezza la mira passa sopra il telaio di oggi) e togli i due telai che ci hai lasciato, se no l'uscita con V si rifiuta ("Another exoframe stands where yours would be left: move first"): `/tp @s 230.5 -60 3.5 180 0` ed `/exoframe remove`, poi `/tp @s 234.5 -60 3.5 180 0` ed `/exoframe remove` ("Exoframe removed; its contents are on the ground"). Se una luce è spenta quando deve essere accesa, o il contrario, rifalli con una mod alla volta, come dice quel passo, e annota quale. Alla fine toglile e, rientrato nel mondo, scrivi `/time set noon` (il passo 21 lascia la mezzanotte). Per risparmiare un riavvio puoi fare prima i passi dal 24 al 28, poi questo, e per ultimo il 29.

## 10. Il portale del Nether

- [ ] **24.** **L'andata, in un portale nuovo.** Un portale alto 5 dentro lascia passare il pesante; quello che il gioco costruisce da solo dall'altra parte è alto 3. In creativa il passaggio è immediato. Prima prepara nel Nether una stanza vuota, così il portale nuovo nasce lì e non accanto alla lava:
  - `/gamemode creative` ed `/execute in minecraft:the_nether run forceload add -6 15 8 33` (in chat "Segnalato 6 chunk …", "Marked 6 chunks …"; sulle due 1.20.1 al posto di 6 il gioco scrive "[-1, 0]"), e aspetta una ventina di secondi;
  - `/execute in minecraft:the_nether run fill -6 4 15 8 12 33 minecraft:glowstone hollow`: "Blocchi piazzati: …" ("Successfully filled … block(s)"). Se risponde in rosso "Questa posizione non è caricata" ("That position is not loaded"), aspetta ancora e ripeti.

  Poi il portale di qua: `/tp @s 2.0 -60 197.5 0 0`, `/fill 0 -61 200 3 -55 200 minecraft:obsidian`, `/fill 1 -60 200 2 -56 200 minecraft:air` e `/setblock 1 -60 200 minecraft:fire`: davanti a te un portale viola, largo 2 e alto 5.

  `/exoframe debug wear heavy scrap`, poi `/tp @s 2.0 -60 200.5 0 0` senza premere altro: sei in mezzo al portale, e dopo qualche secondo cambi mondo. Sei nel Nether, nella stanza di luminite, **dentro** un portale nuovo, basso, largo 2 e alto 3. Guardando dritto, del portale vedi solo le scintille viola: ci sei dentro. Il gioco ti ha messo **a carponi**, perché lì in piedi non ci stai. (Qui non si entra con W: dal bordo del portale nuovo il gioco può spingerti subito fuori, e ti troveresti in piedi lì davanti.) `/execute if entity @s[x=0,y=6.6,z=22,dx=1,dy=0,dz=4]`: quantità 1, ed `/execute unless entity @s[x=0,y=6.7,z=22,dx=1,dy=0,dz=4]`: superato (sei alto 1,65). Fai uno screenshot.

  `/tp @s 1.0 5 20.5 0 0`: lontano dal portale ti rialzi, e la vista sale. Tieni premuto W per tre secondi: arrivi al portale e **ti fermi** contro la sua cornice: in piedi il pesante non ci passa. È il limite noto (design exoframe pesante §3.3).
- [ ] **25.** **Saltando, da un portale più alto.** Il gioco porta chi viaggia all'altezza che aveva nel portale di partenza: chi parte mentre è in aria deve arrivare lo stesso con i piedi sul pavimento (design exoframe pesante §12.14). `/execute in minecraft:overworld run tp @s 2.0 -60 197.5 0 0`: sei di nuovo davanti al portale di partenza. Fallo alto 6: `/fill 0 -61 200 3 -54 200 minecraft:obsidian`, `/fill 1 -60 200 2 -55 200 minecraft:air` e `/setblock 1 -60 200 minecraft:fire`.

  `/gamemode survival` e `/tp @s 2.0 -60 200.5 0 0`: sei dentro il portale. Tieni premuto Spazio, così salti di continuo, e lascialo appena cambi mondo, dopo circa quattro secondi: sei nel portale basso del passo 24, **a carponi, con i piedi sopra il suo pavimento** e non affondati dentro. Nella riga `XYZ:` di F3 la Y (il numero di mezzo) è `5.00000`, e i due `/execute` del passo 24 rispondono allo stesso modo. Fai uno screenshot.
- [ ] **26.** **Il ritorno, rifacendolo alto 5.** `/gamemode creative` e `/tp @s 1.0 5 20.5 0 0`: via dal portale. `/fill -1 4 25 2 10 25 minecraft:obsidian`, `/fill 0 5 25 1 9 25 minecraft:air` e `/setblock 0 5 25 minecraft:fire`: ora il portale davanti a te è alto 5. Tieni premuto W e lascialo appena cambi mondo: sei di nuovo nel mondo piatto, al portale da cui eri partito, **in piedi**. `/execute if entity @s[x=1,y=-55.1,z=198,dx=1,dy=0,dz=8]`: quantità 1 (sei alto 4,95). `/execute in minecraft:the_nether run forceload remove all` ed `/exoframe debug wear off`.

## 11. Un pozzo largo un blocco

- [ ] **27.** **Uscire e rientrare a cella vuota.** Prima, da soli e in sopravvivenza, chi usciva a cella vuota in fondo a un pozzo largo un blocco ci restava chiuso: accanto non c'è posto, il mirino prende sempre il telaio, e il telaio non lo riprendeva (design exoframe pesante §12.14). `/tp @s 260.5 -60 4.5 180 0`, `/fill 259 -60 -1 261 -54 1 minecraft:stone` e `/fill 260 -60 0 260 -54 0 minecraft:air`: davanti a te una torre di pietra alta sette blocchi, con il pozzo dentro. `/gamemode survival`, `/clear @s`, `/exoframe debug wear heavy scrap`, `/tp @s 260.5 -60 0.5 0 0` ed `/exoframe debug energy 0`: sei in fondo al pozzo, nel pesante, e sulla barra delle azioni c'è "Energy empty: the exoframe barely moves".
  - **Con la cella a zero.** Tieni premuto V: esci e resti dov'eri, con il telaio attorno. La vista scende all'altezza di un giocatore, e la figurina dell'HUD sparisce. `/execute if entity @e[type=redstone_exoframes:heavy_exoframe,x=260.5,y=-60,z=0.5,distance=..0.2]`: quantità 1. A mano vuota, un clic destro, dovunque guardi: sei di nuovo nel pesante, la vista risale, e nell'HUD c'è "0%" in grigio.
  - **Senza cella.** Tieni premuto V. Con Maiusc tenuto, **tre** clic destri brevi a mano vuota, dovunque guardi e non di più: le due gambe e la cella (`/clear @s redstone_exoframes:redstone_cell 0`: 1). Da dentro il telaio, a differenza che da fuori, un quarto clic toglierebbe un altro pezzo. Lascia Maiusc e fai un altro clic destro: rientri anche così, e nell'HUD c'è "No cell".
  - **Il telaio di oggi,** nello stesso posto: `/exoframe debug wear scrap`, `/exoframe debug energy 0`, tieni premuto V, un clic destro a mano vuota: rientri.

  `/exoframe debug wear off`.
- [ ] **28.** **Con un telaio addosso, sopra un altro uguale.** Chi indossa un telaio e scende in un pozzo dove ce n'è già uno uguale, per esempio quello in cui è morto scavando, prima non ne usciva più: V si rifiuta, perché il posto è preso, e i clic non arrivavano alle gambe dell'altro (design exoframe pesante §12.14). Sei ancora in fondo al pozzo del passo 27, in sopravvivenza e a piedi. `/clear @s`, `/tp @s 260.5 -60 0.5 0 0`, `/exoframe debug place heavy scrap` ("Placed a scrap heavy exoframe": è attorno a te) ed `/exoframe debug wear heavy scrap`: ne hai addosso un altro uguale.
  - Tieni premuto V: **non** esci, e sulla barra delle azioni c'è "Another exoframe stands where yours would be left: move first".
  - Con Maiusc tenuto, **otto** clic destri brevi a mano vuota, dovunque guardi: il torso, un braccio, l'altro, l'elmo, la cella, una gamba, l'altra e, per ultimo, il telaio vuoto, che torna oggetto. `/clear @s redstone_exoframes:scrap_leg 0`: 2; `/clear @s redstone_exoframes:heavy_exoframe 0`: 1.
  - Lascia Maiusc e tieni premuto V: adesso esci. `/execute if entity @e[type=redstone_exoframes:heavy_exoframe,x=260.5,y=-60,z=0.5,distance=..0.2]`: quantità 1, ed è quello che avevi addosso.

## 12. Alla fine

- [ ] **29.** Da PowerShell la ricerca delle righe della mod (prima del passo 1) non stampa nulla. Guarda le righe `ERROR` e `WARN` di questa sessione, come dice "Cosa riportare". Esc → "Salva ed esci dal mondo" ("Save and Quit to Title") → "Esci dal gioco" ("Quit Game"). Se al punto C avevi messo da parte il file di config, rimettilo: `Move-Item config\redstone_exoframes.json.originale config\redstone_exoframes.json -Force`.

## 13. Cosa riportare

Per ognuna delle quattro varianti:

- [ ] una tabella con i punti A-F e i passi 1-29 per righe e l'esito (OK / non OK / non provato) per colonna, una colonna per variante;
- [ ] per ogni passo non OK: uno screenshot e una riga che dice che cosa si vede di diverso da ciò che è scritto (o dallo scatto di riferimento), con la risposta in chat del controllo che non è passato;
- [ ] gli screenshot chiesti anche quando va tutto bene: passi 2 (due), 6, 8, 10, 17, 18, 19 (cinque), 20 (due), 21 (due), 22 (due), 24 e 25;
- [ ] le annotazioni dei passi 15 e 16 (i numeri dei due telai) e 23 (le mod, con le versioni, e che cosa fanno le luci), anche quando è tutto come scritto;
- [ ] se il client non parte: crash report e ultime cento righe di `latest.log`;
- [ ] tutte le righe `ERROR` e `WARN` del log **di ogni sessione di gioco con i jar nuovi**, ciascuna con la sua traccia: le righe che la seguono senza un livello, cioè che non cominciano con `[` (la riga dell'eccezione, le righe `at ...`, `Caused by: ...` e `... N more`); la traccia finisce alla prima riga che ricomincia con `[`. Tutte, non solo quelle della mod: sulle due varianti Fabric il log non dice quale mod ha scritto una riga, e la stessa regola vale per le quattro varianti. Il log ricomincia a ogni avvio del gioco, quindi guardalo prima di ogni "Esci dal gioco": ai passi 18, 23 e 29. Da PowerShell, nella cartella dell'istanza, `Select-String -Path logs\latest.log -Pattern '/ERROR\]','/WARN\]' -Context 0,30` stampa ogni riga `ERROR` e `WARN` (segnata con `>`) e le 30 righe che la seguono, ciascuna dopo il nome del file e il numero della riga (`logs\latest.log:<numero>:`): la regola del `[` vale per il testo del log che viene dopo questo prefisso. Di queste riporta la traccia; una traccia più lunga di 30 righe leggila per intero in `logs\latest.log`. Cinque righe sono note e innocue: riportale, ma non sono errori. Su tutte e quattro, a ogni avvio, ci sono le due righe `WARN` `Missing sound for event: minecraft:item.goat_horn.play` e `Missing sound for event: minecraft:entity.goat.screaming.horn_break`: due suoni che il gioco base nomina e non ha. Sulle due varianti Fabric ci sono la riga `ERROR` `No data fixer registered for exoframe` e la riga `ERROR` `No data fixer registered for heavy_exoframe`, una volta ciascuna a ogni avvio: il gioco le scrive per i due tipi di entità della mod. Su tutte e quattro può comparire la riga `WARN` `Shader rendertype_entity_translucent_emissive could not find sampler named Sampler2`, un avviso del gioco base a ogni caricamento delle risorse. Di solito i log delle sessioni di prima restano nella cartella `logs`, compressi, con la data nel nome;
- [ ] versioni realmente usate (loader, Java, dipendenze) se diverse dalla tabella di `m1-setup.md`, la lingua del gioco, la misura della finestra e il valore della voce "Scala", e i passi saltati con il motivo;
- [ ] ciò che il proprietario dice guardando i risultati delle sue risposte e la domanda qui sotto.

## 14. Domande per il proprietario

**Una domanda è aperta: la protezione per 3 o per 2?** (design exoframe pesante §12.1.) Il pesante intero ha 30 punti in tutti e due i casi, perché 30 è il massimo. Con il **per 3**, com'è adesso, si può rompere un terzo della protezione (il busto, o due pezzi minori) senza perdere nemmeno un punto: i primi pezzi rotti non si sentono. Con il **per 2** ogni pezzo rotto si sente nei numeri: 26 punti senza un pezzo minore, 21 senza il busto, 17 senza il busto e una gamba. I passi 17 e 18 mostrano lo stesso pesante, con il busto e una gamba rotti, nei due modi. Cambia un numero solo, `heavy.protectionMultiplier`. Fagli vedere i due screenshot e scrivi che cosa sceglie.

**Le sue risposte che questa parte mette in gioco.** Qui c'è ogni risposta con il passo che ne mostra il risultato: se guardandolo vuole cambiarla, scrivi che cosa dice. Dal design del pesante (§3.12, con gli stessi numeri):

- **Domanda 4, l'ingombro** ("fai tu"): resta largo 0,8 e alto 4,95 blocchi. Quindi vuole cinque blocchi liberi per posarlo, in una caverna alta 3 si svuota ma non si indossa, e da un portale nuovo esce a carponi. Passi 7, 13 e dal 24 al 26.
- **Domanda 7, come si ottiene** ("più roba", "Ricette ok"): sei blocchi di ferro, due blocchi di rame e un blocco di redstone. Passi 2-4.
- **Domanda 8, quanto vale** ("molto di più", "il triplo"): protezione, consumi e rallentamento tre volte quelli del telaio di oggi. Passi 14-18, con la domanda qui sopra.
- **Domanda 12, la visuale** ("Togli lo zoom"): nel pesante è quella di un giocatore senza tuta; nel telaio di oggi resta stretta come prima. Passo 19.

E dal design della stazione (`docs/superpowers/specs/2026-11-19-m4-stazione-design.md`, §9):

- **Domanda 7, la ricetta della stazione** ("più complicato", "Ricette ok"): tre lingotti di rame, quattro di ferro, un'incudine intera e un blocco di redstone. Passi 2, 3 e 5.
- **Domanda 13, le luci senza energia**: spente senza cella o a 0 RE, in tutti e due i telai. Passi 10, 12 e 20-23.
