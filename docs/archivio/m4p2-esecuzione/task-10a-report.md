# Task 10a — La checklist: rapporto

- **Stato: fatta** (24/12/2026). Le otto corse nel client vero sono finite e guardate scatto per scatto, e la checklist dice quello che hanno mostrato.
- Ramo `m4p2-banco`. Un file solo, `docs/test-in-gioco/m4p2-pesante-banco-e-stazione.md` (nuovo, 314 righe, punti A-F e passi 1-29), in tre commit, BASE `71734f2`:
  - `30dd841` "docs: la checklist del pesante al banco e alla stazione";
  - `efd5c08`: i due limiti trovati rileggendo il codice, e quello del telaio bloccato completato (lo libera chiunque scavi la parete di lato);
  - `9228bf9`: che cosa ha provato davvero il cloud. "Già verificato" diceva "con gli stessi comandi" sulle due varianti, e non era del tutto vero (vedi "Controlli").
- Prove usa e getta, con esiti, misure e scatti: `task-10a-prove/` accanto a questo file.
- **Nessun difetto del gioco** trovato nelle corse.

## Le otto corse

`EXO_ACCEPT_EULA=true bash prove.sh <variante>`, client di sviluppo in italiano, server dedicato locale, 960×540, scala 2. I controlli (`OK`/`NO`) li fa `compagno.py` con una sua connessione al server; `log-check.txt` è l'elenco delle righe del log fuori elenco. L'uscita è quella di `client_shot.sh`.

| Corsa | Che cosa prova | 1.21.1-neoforge | 1.20.1-forge |
|---|---|---|---|
| `portale` | 24, 25 (quattro viaggi), 26 | uscita 0, 274 s, 38 OK, 0 NO | uscita 0, 249 s, 37 OK, 1 NO (falso, qui sotto) |
| `uno` | 2, 4, 5, 7-13, 18, l'anteprima del 22, il giro intero del 10; server con il per 2 | uscita 0, 434 s, 78 OK, 0 NO | uscita 0, 445 s, 78 OK, 0 NO |
| `due` | 14-17, 19-23, 27, 28, la galleria alta 2 | uscita 0, 636 s, 57 OK, 0 NO | uscita 0, 670 s, 57 OK, 0 NO |
| `premuto` | il clic destro tenuto, anche per smontare da dentro | uscita 0, 159 s, 18 OK, 0 NO | uscita 0, 170 s, 18 OK, 0 NO |

`log-check.txt` vuoto in tutte. L'unico `NO`: su 1.20.1 la risposta di `/forceload add` di più chunk dice "Marked [-1, 0] chunks" al posto di "Marked 6 chunks". È del gioco base: nella sua classe della 1.20.1, uguale sui due loader, il primo argomento del messaggio è il chunk e non il conto [javap]; sulle 1.21.1 è il conto. La checklist adesso lo dice al passo 24.

**Le misure** (per il confronto con i numeri scritti nei passi):

| Passo | Checklist | 1.21.1-neoforge | 1.20.1-forge |
|---|---|---|---|
| 14 | 15 e 30 punti; 14 e 18 di salute | 15.0, 30.0; 14.0, 18.0 | uguale |
| 15 | X 521 e 443; 9520 e 8560 RE | 520,6 e 443,0; 9519 e 8557 | 520,6 e 442,8; 9519 e 8556 |
| 16 | 69 e 65 blocchi, 95 e 86 % | 68,5 e 64,7; 9544 e 8632 RE | 68,8 e 64,7; 9543 e 8632 RE |
| 17, 18 | 25; con il per 2: 17, poi 21 | 25.0; 17.0, 21.0 | uguale |
| 19 | 23, 23, 23, 21, 13 bersagli | 23, 23, 23, 21, 13 | uguale |
| 19 | in movimento | pesante e senza tuta 1,0000 / 1,0000 / 1,1500; oggi 0,9250 / 0,9250 / 1,0525 | uguale |
| 20 | a 0 RE la tuta di oggi 1,7 volte più grande che nello scatto | dalla cella carica alla cella vuota cresce 1,574 volte; per 1/0,925 fa 1,70 [calcolo] | 1,574 volte |
| 10 | nessun angolo tocca il bordo | 25 angoli; il meno libero, a sinistra, destra, sopra e sotto: 14, 14, 3, 12 pixel | uguale |
| 24 | cambia mondo dopo qualche secondo | 3,06 s | 1,41 s |
| 25 | quattro secondi; Y 5,00000; nessuna vita persa | 4,08-4,10 s; 5.0 in tutti e quattro, al più 0,04 s dopo l'arrivo; salute sempre 20 | 4,08-4,10 s; 5.0 in tutti e quattro, al più 0,03 s; salute sempre 20 |
| 26 | in piedi al portale di partenza | dopo 2,00 s, z 200,85 | dopo 1,91 s, z 201,09 |

## Che cosa le corse hanno corretto

| Passo | Prima | Adesso | Da che cosa |
|---|---|---|---|
| 4, 5 | niente sui blocchi che si somigliano | il rame cerato ha lo stesso disegno di quello giusto, e le tre incudini si somigliano: li distingue il nome | `uno` `banco-rame-cerato`, `banco-incudine-*` |
| 7 | il pesante compare "rivolto verso di te" | da così vicino, guardando in giù, se ne vedono solo le gambe: alza lo sguardo | `uno` `cinque-liberi` |
| 14, 17, 18 | lo screenshot subito dopo il comando | quando la chat è svanita: copre la fila dell'armatura per una decina di secondi | `uno` `per2-due-rotti`, `quasi-rotto-hud` |
| 20 | il vetro della visiera, di notte, "una fila di riquadri verde-azzurri" | una riga sottile, scuri tranne uno più chiaro | `due` `oggi-notte-accesa` |
| 20 | il pesante da dietro guardando in giù di 15 gradi, come la tuta di oggi | `/tp … 180 -15`: guardando in su la telecamera scende e la cella si vede intera (2476 pixel accesi). In giù se ne vede una riga in fondo all'incavo | `due` su 1.20.1-forge, `pesante-riga` contro `pesante-notte-*` e `pesante-giorno-*` |
| 21 | niente su che cosa si vede montando la cella sul pesante | da lì solo il bordo di sotto, una striscia rossa in cima allo schermo | `due` `monta-pesante-*` |
| 22 | l'inventario: le tre barrette spente | anche il vetro della visiera, in cima al disegno, nero | `due` `inventario-*` |
| 22 | "annota se in qualche posa vedi la spia dell'avambraccio" | non si chiede più: la spia non entra mai nello schermo. Nessun pixel rosso fuori dall'HUD in 24 scatti, a spia accesa e spenta: tuta intera da fermo, camminando e con un colpo (sei per variante); telaio nudo con la mappa in due mani e in cinque momenti del colpo (dodici, solo su 1.20.1-forge). La stessa regola ne trova 230 e 225 sulle barrette del petto accese di notte, e zero su quelle spente. Il passo lo dice in una riga | `due` `braccio-*` sulle due varianti, `spia-*` su 1.20.1-forge |
| 24 | cambia mondo "dopo un attimo"; "Marked 6 chunks" ovunque | "dopo qualche secondo" (1,4 e 3,1 s); su 1.20.1 il gioco scrive "[-1, 0]"; all'arrivo del portale si vedono solo le scintille | `portale` `arrivo`, `esiti-portale.txt` |
| già verificato | "Il cloud non prova" il ricettario, l'inventario, il portale, il pozzo… | un paragrafo dice quali passi il cloud ha provato, come e su quali varianti; "non prova" elenca ciò che resta: jar di produzione, Fabric, scheda grafica vera e mod di grafica, giocatore singolo, materie prime, che cosa si sente | tutte le corse |

## Le novità del gioco dopo la bozza (design §12.14, `644ba24`)

- **Smontare da dentro**: in "Cosa c'è da vedere", nella regola del clic breve, in "Cosa non c'è ancora" (la galleria alta 2, riscritta), al passo 27 (tre clic e non di più) e nel **passo 28**, nuovo: con un pesante addosso sopra un altro uguale, V rifiutato, otto clic, V riesce. Costa mezzo minuto nella corsa `due`, che lo mostra clic per clic, quindi è un passo e non una prova a parte. `premuto` lo fa con il tasto tenuto: tutto smontato in 1,98 e 1,94 secondi.
- **Il telaio bloccato di un altro** non si smonta: in "Cosa non c'è ancora", senza un passo (servono due giocatori).
- **L'arrivo dal portale**: a carponi da subito e senza perdere vita; un blocco più su se accanto al portale qualcosa gli toglie il posto.
- **I conti**: 502 JUnit e 316 test in mondo, venti nuovi in questa parte, tutti nominati.
- L'ultimo passo è diventato il 29, con i rimandi.

## Le promesse, passo per passo

`J` = `src/main/java/com/toxineren/exoframes/`, `GT` = `J/gametest/`, `P<n>` = `task-<n>-prove/` accanto a questo file; `portale`, `uno`, `due` e `premuto` sono le corse di qui sopra, e il nome che segue è lo scatto in `task-10a-prove/<variante>/<corsa>/`. Righe del codice a `644ba24`. Dove non è detto altro, le due varianti danno lo stesso.

| Passo | Promessa | Che cosa la prova |
|---|---|---|
| testa, 6 | Heavy Exoframe è il secondo oggetto della scheda, poi gli altri nell'ordine scritto | `J/content/ModCreativeTabs.java:32-38`; `P2/scheda-e-suggerimenti.png` |
| A | i quattro nomi dei jar, `OK jars`; il commit | `tools/check_jars.sh`; `git log -1 -- src` dà `644ba24` |
| C, 1 | senza file il gioco scrive i predefiniti, con `heavy` e `speedPenaltyMultiplier` 3.0 | `J/configfile/ConfigFile.java:66`, `:97`; `J/core/config/ExoframesConfig.java:161-165` |
| 1, 18 | nessuna riga `Config file …` nel log | `J/RedstoneExoframes.java:69-73`; 0 righe nel log del server in ogni corsa, anche in `uno`, che parte con il file del per 2 |
| 1 | l'aggancio della visuale che non si applica ferma il gioco | `redstone_exoframes.mixins.json:15,18` dei due alberi (`defaultRequire` 1); `P8b/aggancio-mancante.txt`. Nel jar di produzione solo sul PC |
| E | le etichette delle opzioni | i file di lingua, più la schermata delle opzioni [javap]: la 1.20.1 usa `options.accessibility.title`, la 1.21.1 `options.accessibility`, che in italiano sono scritte diverse |
| F | a tasto tenuto il clic si ripete | `J/frame/FrameInteractions.java:152-168`; `J/frame/FrameFitting.java:107` (la cella in creativa); `premuto`: posato da accovacciati, il telaio resta circa due decimi di secondo e torna oggetto, in un'altra casella; con un pezzo o con la cella si è dentro dopo 0,19-0,22 s; in creativa le celle diventano quattro in mezzo secondo; da dentro, tutto smontato in meno di due secondi |
| F | le risposte di `/execute`, `/clear`, `/fill`, `/setblock` | le chiavi del gioco in italiano e in inglese, uguali nelle due versioni; ogni controllo delle corse le riceve |
| 2 | con il lingotto di rame l'avviso delle ricette | `GT/DataGameTests.java:201`; `uno` `ricette-avviso` |
| 2 | `heavy` e `station` trovano una ricetta sola, e le due forme in trasparenza | `uno` `ricettario-filtro`, `ricettario-heavy`, `ricettario-heavy-forma`, `ricettario-station`, `ricettario-station-forma` |
| 3 | 89 lingotti di ferro, 21 di rame e 18 polveri bastano, e non avanza nulla | le ricette del gioco nei due jar (blocchi, incudine) e la somma [calcolo] |
| 4 | rame esposto, cerato e lingotti: vuota; blocchi: Heavy Exoframe | `GT/DataGameTests.java:135`, `:163`; `uno` `banco-rame-esposto`, `banco-rame-cerato`, `banco-lingotti`, `banco-pesante` |
| 5 | incudine scheggiata e danneggiata: vuota; intera: Maintenance Station | `GT/DataGameTests.java:135`, `:163`; `uno` `banco-incudine-scheggiata`, `banco-incudine-danneggiata`, `banco-stazione` |
| 6 | l'icona accanto a quella di oggi | `P2/icona-confronto.png`, `P2/icone-nella-barra.png`; controllo `icona` di `m4p2_shots.sh` |
| 6 | le due righe grigie sopra le quattro dei comandi | `J/content/ExoframeItem.java:69`, `:148`; `GT/FrameItemGameTests.java:287`; `P2/scheda-e-suggerimenti.png` |
| 7 | con quattro blocchi il messaggio e l'oggetto in mano, con cinque si posa; raccolto, torna in una casella che non è quella in mano | `J/frame/FramePlacement.java:59-64`; `GT/HeavyFrameGameTests.java:861`; `J/frame/Handouts.java:34`; `uno` `quattro-liberi`, `cinque-liberi`, sette controlli (casella 1, in mano c'è la 0) |
| 8 | in piedi il clic va alla stazione, con il messaggio; accovacciati si posa, di spalle a sinistra, con la cella scura | `J/content/StationBlock.java:234`, `:252`; `J/station/StationFinder.java:84`; `GT/HeavyFrameGameTests.java:895`; `uno` `stazione-in-piedi`, `sulla-stazione` |
| 9 | sul ripiano accanto alla testa si rifiuta; senza l'altro pesante si posa | `J/frame/FramePlacement.java:87`; `J/frame/FrameSight.java:38`; `GT/HeavyFrameGameTests.java:963`; `uno` `ripiano-rifiuto`, `ripiano-posato` |
| 10 | intero nell'anteprima a ogni angolo | controlli `anteprima` e `bordi` di `m4p2_shots.sh`; `uno` `giro-00`-`giro-24`, ogni 15 gradi: nessun angolo tocca il bordo |
| 10 | montare dal cursore, i bordi, smontare con Maiusc | `J/station/StationActions.java:120-122`; `J/client/StationLayout.java:286-296`, `:623`; `GT/StationActionGameTests.java:751`; `uno` `stazione-nudo`, `montato-fronte`, `montato-schiena`, `elmo-tolto` |
| 11 | 26/180, poi 71/180 con un lingotto, poi "All: 3" fino a 180/180 | `J/core/station/RepairRule.java:119`, `:148`; `J/core/config/ExoframesConfig.java:144`; `uno` `quasi-rotto-hud`, `ripara-prima`, `ripara-uno`, `ripara-tutto`; 9 e poi 6 lingotti |
| 12 | dritto: gamba, gamba, cella, poi nulla; in su: busto, braccia, elmo; poi l'oggetto | `J/core/frame/ClickZones.java:44`; `J/core/frame/FrameBuild.java:31`; `J/frame/FrameInteractions.java:223-261`; `GT/HeavyFrameGameTests.java:747`; `uno`, un conto a ogni clic |
| 12 | tolta la cella, il suo rettangolo si spegne; da fuori, senza cella, non si entra | `J/frame/FrameEntry.java:143-144`; `uno` `mano-cella-accesa`, `mano-cella-tolta`, `mano-senza-cella` |
| 13 | in una caverna alta 3: a carponi, V, e si svuota senza scavare | design §12.6; `uno` `caverna-carponi`, `caverna-mira`, un conto a ogni clic |
| 14 | 15 e 30 punti; un colpo da 10 lascia 14 e 18 di salute | `J/core/frame/FrameRules.java:109-115`, `:261`; `GT/EnergyGameTests.java:834`; `due` `colpo-oggi`, `colpo-pesante`, quattro controlli |
| 15, 16 | la strada e l'energia | `J/core/config/ExoframesConfig.java:35-38`; `GT/EnergyGameTests.java:875`; design §12.3, §12.5; `due`, le misure qui sopra |
| 17 | rotti il busto e una gamba: fila piena, 25 | design §12.1, §12.5; `due` `rotti-torso-e-gamba`, `per3-due-rotti`. Il 25 lo dà il server sulle due varianti; la fila piena si vede solo su 1.20.1-forge, perché su 1.21.1-neoforge la chat la copre |
| 18 | con il per 2: 17, poi 21 | `J/compat/impl/FrameAttributesImpl.java:131` (i modificatori si rifanno dalla config a ogni avvio); `J/core/frame/FrameRules.java:261`; `uno` `per2-due-rotti`, `per2-un-rotto`, con la config data al server dall'inizio; il gioco riavviato con un'altra config solo sul PC |
| 19 | 23 bersagli senza tuta e nel pesante, anche a 0 RE; 21 e 13 nel telaio di oggi; correndo si allarga | `P8b/visuale-tre-varianti-e-corsa.txt`; `due` `muro-*` e le righe `View fov=`, le misure qui sopra |
| 20 | il telaio di oggi, luci spente e riaccese da dietro e di fronte, di giorno e di notte | `J/compat/SuitSummary.java:25`; controlli di `m4d_shots.sh`; `due` `cresce-*`, `oggi-dietro-*`, `oggi-fronte-*`, `oggi-notte-*` |
| 20 | il pesante da dietro: la cella accesa e spenta | `due`, su 1.20.1-forge, `pesante-notte-*`, `pesante-giorno-*` con il `/tp` del passo; `pesante-riga` con quello di prima |
| 21 | i due telai piazzati spenti, e accesi con la cella | `GT/CellGameTests.java:515`; `due` `piazzati-*`, `monta-*`; tre celle nell'inventario |
| 21 | R: il messaggio, 100 %, luci accese | `J/frame/CellSwap.java:71`; `GT/CellGameTests.java:553`; `due` `cambio-prima`, `cambio-durante`, `cambio-dopo` |
| 22 | le luci spente nell'inventario, nel braccio e nell'anteprima | `due` `inventario-*`, `braccio-*`, `spia-*` (queste solo su 1.20.1-forge); `uno` `anteprima-cella`, `anteprima-senza-cella`, `anteprima-cella-rimessa` |
| 23 | tolti i due telai il passo 21 si rifà; altrimenti "Another exoframe stands…" | `J/frame/FrameEntry.java:214-215`; `due`, due controlli. Le mod di grafica solo sul PC |
| 24 | con il `/tp` in mezzo al portale: arrivo a carponi (1,65) dentro un portale nuovo alto 3, a x 0-1, y 5-7, z 25; in piedi non ci si rientra | design §3.3; `portale` `partenza`, `arrivo`, `di-la-in-piedi`, `di-la-cornice` e dodici controlli |
| 25 | saltando da un portale alto 6: Y 5,00000 e a carponi, senza perdere vita | design §12.14; `J/frame/PortalArrival.java:36-52`, chiamato da `J/frame/SuitTick.java:174-176`; `GT/HeavyFrameGameTests.java:1093`; `portale`, quattro viaggi per variante, `saltando-F3`, `saltando` |
| 26 | rifatto alto 5 (a z 25), si torna in piedi | `portale` `di-la-alto-5`, `ritorno`, e un secondo ritorno con W tenuta |
| 27 | nel pozzo: V, un clic, di nuovo dentro; a 0 RE, senza cella, e nel telaio di oggi | design §12.14; `J/frame/FrameEntry.java:143`, `:403-405`; `GT/ExoframeGameTests.java:3081`; `due` `pozzo-*` |
| 28 | con un pesante addosso sopra un altro: V rifiutato, otto clic lo smontano fino all'oggetto, V riesce | design §12.14; `J/frame/FrameInteractions.java:257-259`; `GT/ExoframeGameTests.java:3171`; `due` `due-rifiuto`, `due-dopo-otto`, `due-uscito`, un conto a ogni clic |
| non c'è ancora | in una galleria alta 2 da accanto vengono via gambe e cella, da dentro tutto | `J/frame/FrameInteractions.java:257-259`; `due` `galleria-carponi`, `galleria-dentro`, dieci controlli |
| non c'è ancora | il telaio bloccato di un altro non si smonta, nemmeno da dentro | `J/frame/FrameInteractions.java:108-110`; `docs/compat.md`, "Limiti noti e rinvii"; serve un secondo giocatore, non provato |
| non c'è ancora | da dentro servono otto posti liberi; chi arriva accanto a un ostacolo alto 2 o 3 può finirci sopra | `onda/rilievi-8e.md`, `smontaggio-1` e `arrivo-1` (due letture ciascuno); `J/frame/Handouts.java:34`, `J/frame/PortalArrival.java:36-52`; non provati |
| 29, riportare | la regola del log, le cinque righe note | come `m4d-grafica.md` e il passo 28 di `m4p1-pesante-dentro-e-fuori.md`; le due dei suoni sono in ogni log di client archiviato |
| domande | risposte 4, 7, 8, 12 del pesante, 7 e 13 di M4; 26, 21 e 17 punti con il per 2 | design §3.12, §12.1, §12.5; M4 §9 |

## Le sequenze usa e getta

- `prove.sh` ha avuto tre versioni. `portale` e `uno` sono uguali in tutte.

| Versione | Corse | Che cosa cambia |
|---|---|---|
| prima | 1.21.1-neoforge `portale`, `uno` | |
| seconda | 1.21.1-neoforge `due`, `premuto` | il passo 28 e la galleria alta 2 in `due`, lo smontaggio da dentro a tasto tenuto in `premuto` |
| terza | 1.20.1-forge, tutte e quattro | solo in `due`: il pesante da dietro anche con `180 -15`, la spia dell'avambraccio con il telaio nudo, `per3-due-rotti` a chat svanita |

- La terza l'ho messa al suo posto per rinomina mentre finiva `premuto` di 1.21.1-neoforge, che è arrivata in fondo con il testo della seconda.
- Quindi il `/tp` di adesso del passo 20 e gli scatti `spia-*` ci sono **solo per 1.20.1-forge**. Su 1.21.1-neoforge il pesante da dietro è guardando in giù di 15 gradi: la cella accesa e spenta si distingue, ma per una riga sola. Non ho chiesto un'altra corsa per questo, e la checklist lo dice.
- `src/` e `tools/` non li ho toccati. Delle mie corse non resta acceso nulla, salvo un daemon di Gradle (pid 13975), che le corse di chi coordina stanno già usando.

## Controlli

Solo documenti: niente TDD, e i test JUnit e in mondo non li ho rilanciati. I conti dei test, 502 e 316, sono quelli del Task 8e; ho controllato che i venti test in mondo nuovi e i due di prima nominati nella checklist esistano, ciascuno in una classe sola.

| Comando | Esito | Rifatto prima di |
|---|---|---|
| `bash tools/check_sources.sh` | `OK sources` | ogni commit |
| `bash tools/check_data.sh` | `OK data` | `30dd841`, `efd5c08` |
| `bash tools/check_art.sh` | `OK art` | `30dd841`, `efd5c08` |
| `bash tools/client/arm_measure.sh --selftest` | `OK arm_measure` | `30dd841` |
| `bash tools/client/client_shot.sh --selftest` | `OK passi` | `30dd841` |
| `bash tools/client/measure_lib.sh --selftest` | `OK measure_lib` | `30dd841` |
| `git diff --stat 71734f2 HEAD -- src tools` | vuoto | dopo `9228bf9` |
| `git diff --check 71734f2 HEAD` | vuoto | dopo `9228bf9` |
| la firma nei tre commit | c'è | dopo `9228bf9` |

**I comandi dei passi contro i registri delle corse**, controllo fatto dopo `efd5c08`: su 202 fra comandi e menzioni, 174 sono stati mandati uguali sulle due varianti. Gli altri:

- le menzioni generiche ("/tp", "/clear …") e i controlli `/execute if entity` dei passi 24 e 26, che manda `compagno.py`;
- le materie prime del passo 3, già scritte fra le cose non provate;
- gli oggetti dei passi 4, 5 e 9, messi nella barra con `/item` invece che con `/give`;
- `/difficulty peaceful` (2), il conto della redstone (5) e `/gamerule naturalRegeneration true` (18), mai mandati: sono del gioco, e il server delle corse è già in pacifica;
- `/tp … 180 -15` (20), solo su 1.20.1-forge.

Inoltre i comandi li dava la console del server, non la chat. Da qui il commit `9228bf9`.

Sul testo: ogni scritta fra virgolette cercata nei file di lingua (103 trovate; le altre sono etichette composte, viste chiave per chiave, numeri e parole del testo); passi da 1 a 29 senza buchi, e ogni rimando riletto; nessuno spazio in coda; nessun nome di terzi, di modelli o di fornitori; i file citati ci sono tutti, salvo gli scatti di `m4p2-screenshot/`.

## Per chi coordina

1. **La checklist dà per fatte** le corse di chiusura: `m4p2_shots.sh` e le sequenze di prima sulle quattro varianti ("Già verificato", "Client vero"). Se una non passa, quella frase va corretta. Lo stesso per i conti 502 e 316 e per la data.
2. **Il commit dei jar** al punto A è `644ba24`: se `src/` cambia ancora, va cambiato.
3. **Gli scatti di `m4p2-screenshot/`** (i diciotto del Task 9, citati per nome) non sono ancora sul ramo: la checklist serve insieme a loro.
4. **Tre frasi di altri documenti** che le corse hanno superato, e che non ho toccato:
   - design exoframe pesante §12.6, riga 841: "in una galleria alta 2 no". Da accanto è vero, da dentro il pesante si svuota tutto (`due`, le due varianti);
   - `docs/compat.md:219` e il design M4, riga 721, lasciano a una checklist se la spia dell'avambraccio si vede in qualche posa: nel client del cloud in nessuna;
   - `m4d-grafica.md`, riga 30: "nel client del cloud si sono guardati solo la tuta di oggi indossata e il pesante piazzato". Adesso anche quella piazzata, l'inventario, l'anteprima e il braccio.

## Limiti

- Nessun comando è stato scritto in chat: le corse non provano i permessi. `/exoframe debug` chiede il livello 2 (`J/command/ExoframeCommand.java:154`, `:157`), quello dei comandi del gioco usati qui, e il punto F fa creare il mondo con i comandi attivi.
- Su Fabric i passi non li ha fatti nessuno, tranne il 6. I comandi sono del gioco e della mod, uguali sulle quattro varianti; l'unica risposta diversa trovata, quella di `forceload`, dipende dalla versione del gioco e non dal loader.
- Il server delle corse è dedicato: in giocatore singolo il viaggio nel portale (24-26) e il gioco riavviato con un'altra config (18) li prova solo il PC.
- Le righe di PowerShell sono nella forma delle checklist di prima, e qui non si possono provare.
- Non provati, e scritti come limiti con il rimando a `docs/compat.md`: il telaio bloccato di un altro, lo smontaggio con meno di otto posti liberi, l'arrivo accanto a un ostacolo.

## Prima delle corse

La bozza è passata da una verifica passo per passo. Sei correzioni applicate, dopo averle rifatte da me: il `/tp` in mezzo al portale (24 e 26), la didascalia degli scatti di riferimento e il richiamo alla visuale (20), come togliere i due telai (23), le cinque righe note del log (13), la regola del clic breve, "Già verificato". Tre aggiunte mie: perché al 24 non si entra con W, `dz=8` al 26, il mezzogiorno alla fine del 23; le ultime due le hanno provate le corse.

## File

- `docs/test-in-gioco/m4p2-pesante-banco-e-stazione.md`, nei commit `30dd841`, `efd5c08` e `9228bf9`.
- Fuori da git: questo rapporto e `task-10a-prove/`: `prove.sh`, `compagno.py`, `misura.py`, `copia_premuto.py`; per variante `esiti-<corsa>.txt`, `misure-<corsa>.txt` e una cartella di scatti per corsa.
