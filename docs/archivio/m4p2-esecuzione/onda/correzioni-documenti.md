# Correzioni ai documenti, già controllate da un secondo lettore

Una voce per frase. "Testo" è quello da usare: dove il secondo lettore ha proposto un testo migliore è già il suo. `note_on_top`: va nella nota in testa al file; `replace`: sostituisce la frase; `add`: si aggiunge al posto indicato. Le righe sono quelle di `defac98`.


## README.md (13)

### strumenti-1: riga 11, replace, giusta

- **Oggi**: telaio, pezzi Rottame, cella, caricatore e, dalla parte 4a-1, stazione di manutenzione (dalla parte 4b-1 anche il kit di riparazione) si fabbricano al banco da lavoro con nove ricette che si sbloccano al primo lingotto di rame (la cella esce vuota e va caricata)
- **Perché**: Le ricette sono dieci: manca quella del telaio pesante, che si sblocca come le altre al primo lingotto di rame.
- **Prova**: tools/gen_data.py:53-64 (dieci righe in RECIPES); src/main/resources-mc1.20.1/data/redstone_exoframes/recipes/ e src/main/resources-mc1.21.1/data/redstone_exoframes/recipe/ (dieci file ciascuna); src/main/resources-mc1.20.1/data/redstone_exoframes/advancements/recipes/equipment/heavy_exoframe.json:3-14
- **Testo**: telaio, pezzi Rottame, cella, caricatore e, dalla parte 4a-1, stazione di manutenzione (dalla parte 4b-1 anche il kit di riparazione, dalla 4p-2 anche il telaio pesante) si fabbricano al banco da lavoro con dieci ricette che si sbloccano al primo lingotto di rame (la cella esce vuota e va caricata)
- **Secondo lettore**: Provato a smentirla: `tools/gen_data.py:53-64`, `RECIPES`, ha dieci righe, con `heavy_exoframe` alla :55, e i due alberi dei dati hanno venti ricette, dieci ciascuno, tutte sbloccate dal lingotto di rame (design pesante §12.9). "nove ricette" è falso; la cella che esce vuota resta vera.

### strumenti-2: riga 11, replace, giusta

- **Oggi**: si fabbrica al banco da lavoro (tre lingotti di rame, quattro di ferro, un banco da lavoro e una polvere di redstone)
- **Perché**: La ricetta della stazione è cambiata: al posto del banco da lavoro e della polvere vuole un'incudine intatta e un blocco di redstone. Con gli ingredienti scritti qui non si fabbrica nulla.
- **Prova**: src/main/resources-mc1.20.1/data/redstone_exoframes/recipes/station.json:4-21 (CCC / IAI / IRI, A = minecraft:anvil, R = minecraft:redstone_block), lo stesso in src/main/resources-mc1.21.1/data/redstone_exoframes/recipe/station.json; tools/gen_data.py:36-38, 62
- **Testo**: si fabbrica al banco da lavoro (tre lingotti di rame, quattro di ferro, un'incudine intatta e un blocco di redstone)
- **Secondo lettore**: `tools/gen_data.py:62` è `("station", "misc", ("CCC", "IAI", "IRI"))`, con `A` = `minecraft:anvil` (:48) e `R` = `minecraft:redstone_block` (:45): il banco da lavoro e la polvere non ci sono più. Altrove i documenti dicono "incudine intera" (design pesante §12.9, design M4:95): "intatta" vuol dire lo stesso e va bene.

### strumenti-3: riga 11, replace, giusta

- **Oggi**: e la tuta ha le luci accese (la cella, le spie e il vetro della visiera si vedono accesi anche al buio e di notte).
- **Perché**: Le luci non sono più sempre accese: senza cella o a 0 RE sono spente, nei due telai, indossati e piazzati. Un telaio appena posato è quindi scuro finché non riceve una cella carica.
- **Prova**: src/main/java/com/toxineren/exoframes/compat/SuitSummary.java:45-58; src/main/java/com/toxineren/exoframes/compat/impl/client/SuitRendererImpl.java:255-257; tools/client/m4d_shots.sh:97-101 (spenta-giorno, spenta-buio); docs/superpowers/specs/2026-12-11-exoframe-pesante-design.md:848 (§12.8)
- **Testo**: e la tuta ha le luci accese (la cella, le spie e il vetro della visiera si vedono accesi anche al buio e di notte), dalla parte 4p-2 solo con una cella che ha almeno 1 RE: senza cella o a 0 RE sono spente, di giorno e al buio.
- **Secondo lettore**: `SuitSummary.of` (`compat/SuitSummary.java:58`) accende le luci solo con `cell != null && !cell.isEmpty()`, e `SuitRendererImpl.java:255-257` a luci spente usa la luce del posto e `UNLIT_COLOR`. "Ha le luci accese" senza condizioni è falso. Una parte del fatto torna in strumenti-6 ("salvo le luci"): non si contraddicono, si possono usare tutte e due.

### strumenti-4: riga 11, replace, giusta

- **Oggi**: una seconda corporatura del telaio, alta quasi cinque blocchi, con gli stessi pezzi, la stessa cella e le stesse regole di quello di oggi.
- **Perché**: Le regole non sono più le stesse: il pesante protegge, consuma e rallenta tre volte quanto il telaio di oggi. I pezzi e la cella sì. Il triplo lo dice il brano sulla 4p-2, più avanti nello stesso paragrafo.
- **Prova**: src/main/java/com/toxineren/exoframes/core/frame/FrameRules.java:239-275; src/main/java/com/toxineren/exoframes/core/config/ExoframesConfig.java:161-165; README.md:39 (la sezione heavy, già scritta)
- **Testo**: una seconda corporatura del telaio, alta quasi cinque blocchi, con gli stessi pezzi e la stessa cella di quello di oggi.
- **Secondo lettore**: `FrameRules.java:249`, `:261` e `:273` danno al pesante penalità, protezione e consumi per i moltiplicatori di `heavy` (predefinito 3,0): "le stesse regole di quello di oggi" ora inganna e contraddirebbe il testo di strumenti-6, che dice il per 3. Pezzi e cella restano gli stessi (design pesante §12.5). Va insieme a strumenti-6.

### strumenti-5: riga 11, replace, giusta

- **Oggi**: raccolto vuoto dà l'oggetto **Heavy Exoframe** (senza ricetta, fuori dalla scheda creativa e con l'icona dell'oggetto Telaio), che piazza di nuovo un pesante;
- **Perché**: Tutte e tre le cose fra parentesi sono false: l'oggetto ha la ricetta, sta nella scheda creativa subito dopo Exoframe e ha un'icona sua.
- **Prova**: src/main/resources-mc1.20.1/data/redstone_exoframes/recipes/heavy_exoframe.json:14-18; src/main/java/com/toxineren/exoframes/content/ModCreativeTabs.java:32; src/main/resources/assets/redstone_exoframes/models/item/heavy_exoframe.json:4 e textures/item/heavy_exoframe.png
- **Testo**: raccolto vuoto dà l'oggetto **Heavy Exoframe**, che piazza di nuovo un pesante;
- **Secondo lettore**: Le tre cose della parentesi sono tutte false: la ricetta c'è (`tools/gen_data.py:55`), l'oggetto è nella scheda creativa subito dopo quello di oggi (`ModCreativeTabs.java:32`) e ha un'icona sua (`textures/item/heavy_exoframe.png`, controllo `icona` di `m4p2_shots.sh:322`). Il resto della frase resta vero (`heavyPickUpGivesAHeavyItem`). Quelle tre cose le dice strumenti-6.

### strumenti-6: riga 11, replace, giusta

- **Oggi**: Il telaio di oggi è quello di prima. La ricetta, la scheda creativa e la stazione arrivano con la parte 4p-2, la grafica con la 4p-3; la telecamera più lontana in terza persona, e protezione, consumi e rallentamento tripli, chiesti dal proprietario, in una parte dopo.
- **Perché**: Dà per future cose che la parte 4p-2 ha fatto: ricetta, scheda creativa, stazione e il triplo di protezione, consumi e rallentamento. Il telaio di oggi non è più del tutto quello di prima, perché le sue luci si spengono. Restano da fare solo la grafica (4p-3) e la telecamera più lontana. Il brano nuovo dice anche ciò che nel README manca: l'icona, il suggerimento, i cinque blocchi liberi, l'anteprima, lo smontaggio a mano, la visuale.
- **Prova**: src/main/java/com/toxineren/exoframes/content/ExoframeItem.java:69-71, 137-150 e src/main/resources/assets/redstone_exoframes/lang/en_us.json:126-127 (le due righe); src/main/java/com/toxineren/exoframes/gametest/HeavyFrameGameTests.java:744 (clic fino all'elmo), 822-919 (posa a terra, cinque blocchi, sulla stazione da accovacciati); src/main/java/com/toxineren/exoframes/gametest/StationActionGameTests.java:751-782 (monta, ripara, smonta un pesante); src/main/java/com/toxineren/exoframes/client/BuildLook.java:49-50 (anteprima a 22, la lentezza non stringe); src/main/java/com/toxineren/exoframes/core/frame/FrameRules.java:40-53, 239-275; src/main/java/com/toxineren/exoframes/client/SuitFov.java:44-51; docs/superpowers/specs/2026-12-11-exoframe-pesante-design.md:246 (telecamera), 491 (4p-3), 907-915 (§12.13)
- **Testo**: È fatta poi la parte 4p-2, "fabbricarlo, e la stazione": il pesante si fabbrica al banco da lavoro (sei blocchi di ferro, due di rame e uno di redstone), sta nella scheda creativa subito dopo il telaio di oggi, con un'icona sua e due righe in più nel suggerimento, e si piazza dove ci sono cinque blocchi liberi in altezza, a terra o, da accovacciati, sulla stazione, che nell'anteprima lo mostra intero e ne monta, smonta e ripara i pezzi come sul telaio di oggi; a mano, da terra, se ne smontano tutti i pezzi, elmo compreso. Protegge, consuma e rallenta tre volte quanto il telaio di oggi (la protezione al più 30 punti, il massimo del gioco: con i sei pezzi Rottame 30 invece di 15), con tre moltiplicatori nella config (la sezione `heavy`, qui sotto); la sua lentezza non stringe la visuale, quella del telaio di oggi sì. Il telaio di oggi è quello di prima, salvo le luci, che come quelle del pesante sono spente senza cella o a 0 RE. La grafica del pesante arriva con la parte 4p-3, la telecamera più lontana in terza persona, chiesta dal proprietario, in una parte dopo.
- **Secondo lettore**: Controllata pezzo per pezzo. Ricetta: `tools/gen_data.py:55` (sei blocchi di ferro, due di rame, uno di redstone). Scheda: `ModCreativeTabs.java:32`; due righe: `ExoframeItem.java:69-71`. Cinque blocchi, anche sulla stazione da accovacciati: `HeavyFrameGameTests.java:858` e `:892`. Stazione: `StationActionGameTests.java:751`, e i controlli `anteprima` e `bordi` di `m4p2_shots.sh`. A mano con l'elmo: `HeavyFrameGameTests.java:744` e il passo 8 di `m4p2_shots.sh`. Per 3 con il tetto di 30, 30 contro 15: `FrameRules.java:41`, `:47`, `:261` (design pesante §12.5). La sezione `heavy` è davvero più sotto, in `README.md:39`, che precisa che il rallentamento vale sulla sola penalità di base. Visuale: `SuitFov.java:47`. Ripete in parte strumenti-3 (luci) e completa strumenti-4 e strumenti-5: vanno insieme.

### strumenti-7: riga 11, replace, INCERTA: da guardare nel codice prima di usarla

- **Oggi**: La parte 4p-1 è verificata nel cloud sulle quattro varianti (test in mondo, client senza schermo, con le sequenze delle parti di prima, e server dedicato) e aspetta la conferma sul PC dai jar di produzione con la sua checklist (in "Documenti", qui sotto).
- **Perché**: Con la 4p-2 fatta la frase parla di una parte sola. Il testo nuovo diventa vero solo quando il Task 9 è chiuso (le dodici sequenze e il server dedicato sulle quattro varianti): alle 11:05 UTC del 24/12 erano uscite con 0 le prime sei sequenze di 1.21.1-neoforge. Prima di scriverlo si guarda l'esito.
- **Prova**: docs/superpowers/plans/2026-12-24-m4p2-fabbricarlo-e-la-stazione.md:568-599 (Task 9); .superpowers/sdd/2026-12-24-m4p2-fabbricarlo-e-la-stazione/task-8b-report.md:95-98 (501 JUnit e 312 test in mondo sulle quattro varianti)
- **Testo**: Le parti 4p-1 e 4p-2 sono verificate nel cloud sulle quattro varianti (test in mondo, client senza schermo, con le sequenze delle parti di prima, e server dedicato) e aspettano la conferma sul PC dai jar di produzione con le loro checklist (in "Documenti", qui sotto).
- **Secondo lettore**: Il testo è giusto nella forma e al suo posto, ma promette ciò che nessuno ha ancora visto: alle 11:32 UTC del 24/12 delle quarantotto corse del Task 9 dieci sono finite con 0, tutte di 1.21.1-neoforge (fino a `m4d`); mancano `m4p1` e `m4p2` su quella variante, le altre tre varianti e i server dedicati. I test in mondo invece ci sono (312 su ogni variante). Lo decide il Task 9 (piano, Step 1 e Step 3): quarantotto righe che finiscono con 0 e i quattro server dedicati a posto. Allora si usa così com'è.

### strumenti-8: riga 17, replace, giusta

- **Oggi**: le domande per il proprietario con le sue risposte (§3.12) e i riporti degli spike e della parte 4p-1 (§10, §11).
- **Perché**: L'indice si ferma alla 4p-1. Manca §12, le decisioni della 4p-2, che dove contraddice le sezioni prima vale al loro posto; e §13, i riporti della 4p-2, che scrive il Task 10b. Se §13 non entra nello stesso commit si nomina solo §12.
- **Prova**: docs/superpowers/specs/2026-12-11-exoframe-pesante-design.md:733 (§12) e 743 (le sezioni superate); docs/superpowers/plans/2026-12-24-m4p2-fabbricarlo-e-la-stazione.md:648 (§13)
- **Testo**: le domande per il proprietario con le sue risposte (§3.12), i riporti degli spike e della parte 4p-1 (§10, §11) e le decisioni e i riporti della parte 4p-2 (§12, §13).
- **Secondo lettore**: §12 c'è (design pesante:733, "Le decisioni della 4p-2") e oggi l'indice del README non lo nomina. §13 non c'è ancora: lo scrive il Task 10b nello stesso commit (piano, Task 10b, Step 4). Quindi vale così com'è, purché il commit contenga §13; la stessa condizione hanno design-1 e design-9.

### strumenti-9: riga 35, replace, giusta

- **Oggi**: (oggi 296 test, gli stessi sulle quattro varianti)
- **Perché**: I test in mondo sono 312.
- **Prova**: tools/run_gametests.sh:23 (lo stesso conto, rifatto su HEAD, dà 312); .superpowers/sdd/2026-12-24-m4p2-fabbricarlo-e-la-stazione/task-8b-report.md:98 (312 passati su ognuna delle quattro)
- **Testo**: (oggi 312 test, gli stessi sulle quattro varianti)
- **Secondo lettore**: La formula dello script (`tools/run_gametests.sh:23`, le righe `add(tests,`) dà oggi 312, e i log dei quattro server di prova del 24/12 dicono "All 312 required tests passed". 296 è il numero di `main`.

### strumenti-10: riga 41, replace, giusta

- **Oggi**: per quella della parte 4d (le luci della tuta: di giorno, al buio in una scatola di pietra, dopo F3+T, sul telaio piazzato e di notte all'aperto, con nove controlli sugli scatti e sul log, circa quattro minuti)
- **Perché**: La sequenza ha due esecuzioni e undici controlli, e dura circa sei minuti: la seconda esecuzione prova le luci spente a 0 RE e di nuovo accese.
- **Prova**: tools/client/m4d_shots.sh:40-48 e 241-261 (l'esecuzione B), 287-371 (undici controlli), 115-116 (375 e 376 s)
- **Testo**: per quella della parte 4d (le luci della tuta, in due esecuzioni: di giorno, al buio in una scatola di pietra, dopo F3+T, sul telaio piazzato e di notte all'aperto; poi, di giorno e al buio, spente a 0 RE e di nuovo accese con la cella carica; undici controlli sugli scatti e sul log, circa sei minuti)
- **Secondo lettore**: `tools/client/m4d_shots.sh` fa le esecuzioni A e B (righe 2-7 e 41-50) e undici controlli: giorno, luci, fronte, stati, ossa, prima, ricarica, telaio, notte, spenta-giorno, spenta-buio; la corsa di oggi su 1.21.1-neoforge li stampa tutti e undici `ok`. La durata è nell'intestazione ("circa sei minuti", 375 e 376 s) e in `tools/client/README.md:350`. "nove controlli" e "quattro minuti" sono falsi. Se il Task 9 misura tempi diversi si aggiorna solo la durata.

### strumenti-11: riga 41, replace, giusta

- **Oggi**: per quella della parte 4p-1 (il telaio pesante, in tre esecuzioni: con la mano destra, il pesante indossato con `/exoframe debug wear heavy scrap` e alto 4,95 sul server, lasciato con V del suo tipo, un telaio di oggi nello stesso posto, le due tute indossate viste da dietro, i soffitti a 5 blocchi e sopra un pavimento di tappeti, la cella accesa al buio, il pilota dalla finestra, il braccio in prima persona, la mappa e l'oggetto nel pugno; il braccio da mancino; e in sopravvivenza il percorso della portata, in piedi, accovacciato e a carponi, con la mira letta dal client e l'esito dal server; quattordici controlli sugli scatti e sui log, circa sette minuti e mezzo).
- **Perché**: Due cose nella stessa voce. I due soffitti stanno ora nell'esecuzione in sopravvivenza, che finisce con la visuale; i controlli sono sedici (nuovi: bordo e visuale) e il tempo va da sette a otto minuti (466 s misurati su 1.21.1-neoforge). E dopo questa sequenza manca m4p2_shots.sh, con sei controlli e circa quattro minuti (240 e 237 s misurati). Se il Task 9 misura tempi diversi si prendono i suoi, da tools/client/README.md:350.
- **Prova**: tools/client/m4p1_shots.sh:83-131, 902-907; tools/client/README.md:242-261 (sedici righe nella tabella dei controlli), 267-276 (sei), 350 (i tempi); tools/client/m4p2_shots.sh:2-9, 27-72, 120-124
- **Testo**: per quella della parte 4p-1 (il telaio pesante, in tre esecuzioni: con la mano destra, il pesante indossato con `/exoframe debug wear heavy scrap` e alto 4,95 sul server, lasciato con V del suo tipo, un telaio di oggi nello stesso posto, le due tute indossate viste da dietro, la cella accesa al buio, il pilota dalla finestra, il braccio in prima persona, la mappa e l'oggetto nel pugno; il braccio da mancino; e in sopravvivenza i soffitti a 5 blocchi e sopra un pavimento di tappeti, il percorso della portata, in piedi, accovacciato e a carponi, con la mira letta dal client e l'esito dal server, e la visuale, che il pesante non stringe e il telaio di oggi sì; sedici controlli sugli scatti e sui log, da sette a otto minuti), `EXO_ACCEPT_EULA=true bash tools/client/m4p2_shots.sh <variante> <cartella>` per quella della parte 4p-2 (il telaio pesante al banco e alla stazione: la ricetta sbloccata dal rame, la sua icona, il pesante posato con l'oggetto a terra e, da accovacciati, sulla stazione, le luci spente senza cella e accese con una cella carica, di giorno e al buio, l'anteprima della stazione a quattro angoli e la scelta di un pezzo; e in sopravvivenza i pezzi, la cella e il telaio vuoto presi a mano da terra; sei controlli sugli scatti, circa quattro minuti).
- **Secondo lettore**: `m4p1_shots.sh` ha sedici controlli (righe 703-907, gli ultimi `mosso`, `bordo` e `visuale`), con gallerie, portata e visuale nella C in sopravvivenza (intestazione, righe 2-4), e dura "da sette a otto minuti". `m4p2_shots.sh` ha sei controlli: `icona` (:322), `luci-giorno` e `luci-buio` (:332), `anteprima`, `bordi` (:379), `scelta` (:386); i passi 2-8 sono quelli descritti e dura "circa quattro minuti". La forma è quella delle altre voci di `README.md:41`. Serve anche al controllo del piano (`m4p2_shots` nel README). Se il Task 9 misura tempi diversi si aggiornano solo le durate.

### strumenti-12: riga 63, replace, giusta

- **Oggi**: `m4p1-pesante-dentro-e-fuori.md` (parte 4p-1, il telaio pesante dentro e fuori, con gli scatti di riferimento dal client vero in `m4p1-screenshot/`)
- **Perché**: Manca la checklist della 4p-2. A HEAD il file e la cartella degli scatti non ci sono ancora: li fanno il Task 10a e il Task 9, e i nomi sono quelli del piano.
- **Prova**: docs/superpowers/plans/2026-12-24-m4p2-fabbricarlo-e-la-stazione.md:604 (il nome della checklist), 573 e 593-597 (m4p2-screenshot), 646 (la vuole nel README)
- **Testo**: `m4p1-pesante-dentro-e-fuori.md` (parte 4p-1, il telaio pesante dentro e fuori, con gli scatti di riferimento dal client vero in `m4p1-screenshot/`); `m4p2-pesante-banco-e-stazione.md` (parte 4p-2, il telaio pesante al banco da lavoro e alla stazione, con gli scatti di riferimento dal client vero in `m4p2-screenshot/`)
- **Secondo lettore**: Nomi e forma tornano: design pesante:430 nomina `m4p2-pesante-banco-e-stazione.md`, il piano (Task 9 e Task 10a) la cartella `m4p2-screenshot/`. La checklist è comparsa ora in `docs/test-in-gioco/`, ancora bozza e non committata; la cartella degli scatti non c'è ancora, la fa il Task 9, Step 4. Si usa così com'è, dopo un `ls` che trovi tutte e due nel commit.

### strumenti-13: riga 66, replace, giusta

- **Oggi**: - Piani di implementazione (M1, M2a, M2b, M3a, M3b, M3c-1, M3c-2, M3d, M4a-1, M4c, M4a-2, M4d, M4b-1, M4p-1): `docs/superpowers/plans/`
- **Perché**: L'elenco dei piani non ha quello della 4p-2, che nella cartella c'è.
- **Prova**: docs/superpowers/plans/2026-12-24-m4p2-fabbricarlo-e-la-stazione.md (il file c'è a HEAD)
- **Testo**: - Piani di implementazione (M1, M2a, M2b, M3a, M3b, M3c-1, M3c-2, M3d, M4a-1, M4c, M4a-2, M4d, M4b-1, M4p-1, M4p-2): `docs/superpowers/plans/`
- **Secondo lettore**: `docs/superpowers/plans/2026-12-24-m4p2-fabbricarlo-e-la-stazione.md` c'è, e l'elenco del README si ferma a M4p-1. L'ordine è quello delle parti.


## docs/compat.md (20)

### compat-1: riga 69, replace, giusta

- **Oggi**: i chiamanti di oggi sono `frame/SuitTick` (il consumo di energia a ogni tick) e `frame/SuitDamage.wear` (l'usura dei pezzi a ogni colpo applicato e a ogni caduta annullata), e la sincronizzazione la fa `SuitTick` per tutti e due: subito a un cambio di effetti
- **Perché**: Manca un terzo chiamante di `mutate`: il comando `/exoframe`, che sul telaio indossato cambia sblocco e rinforzo con `mutate` e poi chiama da sé `syncTo`. L'elenco era già incompleto su `main`, non lo ha rotto questa parte. Il resto della frase dopo i due punti resta com'è.
- **Prova**: src/main/java/com/toxineren/exoframes/command/ExoframeCommand.java:399-402 (`mutate`, poi `syncTo`), chiamato alle righe 340 (`setUnlocked`) e 363 (`setReinforced`); src/main/java/com/toxineren/exoframes/frame/SuitDamage.java:158; src/main/java/com/toxineren/exoframes/frame/SuitTick.java:179
- **Testo**: i chiamanti di oggi sono `frame/SuitTick` (il consumo di energia a ogni tick), `frame/SuitDamage.wear` (l'usura dei pezzi a ogni colpo applicato e a ogni caduta annullata) e, sul telaio indossato, `/exoframe unlock`, `lock` e `debug reinforced` (`ExoframeCommand`, che manda subito lo stato con `syncTo`); per i primi due la sincronizzazione la fa `SuitTick`: subito a un cambio di effetti
- **Secondo lettore**: I chiamanti di `mutate` fuori dai test sono tre: `SuitDamage.java:158`, `SuitTick.java:179` ed `ExoframeCommand.java:399`, che alla riga 401 chiama subito `syncTo`; quel ramo vale solo per il telaio indossato (per quello piazzato c'è `updatePlaced`), e lo usano `unlock`, `lock` e `debug reinforced`. "I chiamanti di oggi sono due" e "la sincronizzazione la fa `SuitTick` per tutti e due" erano incompleti già da prima della 4p-2. Il resto della frase ("di stato dell'energia o di condizione…") si lega bene.

### compat-2: riga 86, replace, giusta, con la modifica del secondo lettore

- **Oggi**: salvo su Forge 1.20.1, dove il mondo nasce da `run-gametest/server.properties`, che il task `cleanGameTestWorld` di `build.gradle.kts` riscrive prima di ogni esecuzione.
- **Perché**: La frase è vera ma si ferma al terreno. Dalla correzione chiesta dalla revisione finale il mondo dei test di Forge 1.20.1 ha un'altra differenza, il bioma del vuoto, e il documento elenca le differenze fra le varianti: va detta con la sua ragione. È un'aggiunta in coda alla riga: la frase d'ancora resta uguale.
- **Prova**: build.gradle.kts:117-144 (commento e task `cleanGameTestWorld`: `generator-settings` con gli stessi strati e `"biome":"minecraft:the_void"`); commit 1cfced5; task-10b-contesto.md, voce sulla revisione finale
- **Testo**: salvo su Forge 1.20.1, dove il mondo nasce da `run-gametest/server.properties`, che il task `cleanGameTestWorld` di `build.gradle.kts` riscrive prima di ogni esecuzione. Il bioma no: su Forge 1.20.1 è quello del vuoto (`minecraft:the_void`, in `generator-settings`, con gli stessi strati), dove non nasce nulla. Serve perché lì la nascita delle creature, spenta sulle altre tre varianti, resta accesa, e nella pianura un animale o uno slime vicino a un giocatore finto può far fallire un test a caso.
- **Secondo lettore**: Il fatto è vero e manca: `build.gradle.kts:138` scrive `"biome":"minecraft:the_void"` in `generator-settings`, e il commento del task dice che sulle altre tre varianti la nascita delle creature è spenta e qui resta accesa; `level.dat` controllato nel rapporto del Task 8b, riga 26. Ma "dove non nasce nulla, perché lì la nascita delle creature … resta accesa" si legge al contrario: il "perché" spiega la scelta del bioma, non il fatto che non nasca nulla. Basta spezzare la frase.

### compat-3: riga 108, replace, giusta

- **Oggi**: alla morte il telaio resta piazzato anche dove il suo riquadro non sta, del suo tipo.
- **Perché**: Voce nota del Task 3: la descrizione dell'entità non nomina `FramePlacement.framesTouching`, la ricerca nuova dei telai vicini, che dipende da un comportamento del gioco uguale sulle due versioni. È un'aggiunta: la frase d'ancora resta uguale.
- **Prova**: src/main/java/com/toxineren/exoframes/frame/FramePlacement.java:31-41 (le due costanti, 4,0 e 0,95) e `framesTouching` con il suo Javadoc; chiamanti: FramePlacement.java:64 (`place`), src/main/java/com/toxineren/exoframes/frame/FrameEntry.java:206 (`exit`) e 446 (`standingSpot`); design exoframe pesante §12.12
- **Testo**: alla morte il telaio resta piazzato anche dove il suo riquadro non sta, del suo tipo. Gli altri telai piazzati la posa, l'uscita e il passo fuori li cercano con `FramePlacement.framesTouching` (design exoframe pesante §12.12): il gioco tiene ogni entità nella sezione, alta 16 blocchi, dei suoi piedi, e per un riquadro guarda solo dalla sezione che sta quattro blocchi sotto di lui in su, sulle due versioni; un pesante, alto 4,95, con i piedi nella sezione di sotto non si vedrebbe, quindi la ricerca si allarga in basso di 0,95 e tiene solo i telai che intersecano il riquadro di partenza.
- **Secondo lettore**: `FramePlacement.java:33` (`GAME_SEARCH_DEPTH = 4.0`), `:39-40` (4,95 meno 4, cioè 0,95) e `:87-90` (il riquadro allargato in basso e il filtro `intersects`); la chiamano la posa (`:64`), l'uscita (`FrameEntry.java:206`) e il passo fuori (`FrameEntry.java:446`). La profondità di quattro blocchi è in `EntitySectionStorage`, uguale sulle due versioni. Stessa riga 108 di compat-4, ma due punti diversi: si applicano tutte e due.

### compat-4: riga 108, replace, giusta

- **Oggi**: `heavyEntryNeedsFiveFreeBlocks` (sotto una lastra a 4,5 l'ingresso si rifiuta, sotto un soffitto a 5,0 riesce) e `heavyExitIsRefusedWhereTheHeavyBoxTouchesAFrame` (un telaio 3,5 sopra i piedi rifiuta l'uscita dal pesante, uno a 5,0 no).
- **Perché**: L'elenco dei test in mondo di questa voce non ha i quattro test nuovi della ricerca fra le sezioni e del passo fuori a mezz'aria.
- **Prova**: src/main/java/com/toxineren/exoframes/gametest/HeavyFrameGameTests.java:960 (`placingSeesAHeavyAcrossASection`), 985 (`leavingSeesAHeavyAcrossASection`), 1013 (`steppingOutSeesAHeavyAcrossASection`), 1044 (`steppingOutOfAHeavyInTheAirUsesItsBox`)
- **Testo**: `heavyEntryNeedsFiveFreeBlocks` (sotto una lastra a 4,5 l'ingresso si rifiuta, sotto un soffitto a 5,0 riesce), `heavyExitIsRefusedWhereTheHeavyBoxTouchesAFrame` (un telaio 3,5 sopra i piedi rifiuta l'uscita dal pesante, uno a 5,0 no), `placingSeesAHeavyAcrossASection`, `leavingSeesAHeavyAcrossASection` e `steppingOutSeesAHeavyAcrossASection` (accanto o sopra la testa di un pesante con i piedi nella sezione di sotto: la posa si rifiuta 0,45 sotto la sua cima e riesce 0,05 sopra, l'uscita si rifiuta, il passo fuori va da un'altra parte) e `steppingOutOfAHeavyInTheAirUsesItsBox` (uscendo dal pesante 2,5 blocchi sopra il pavimento, il passo fuori guarda il riquadro del pesante).
- **Secondo lettore**: I quattro test ci sono e fanno ciò che il testo dice: `HeavyFrameGameTests.java:960` (posa rifiutata 0,45 sotto la cima, riuscita 0,05 sopra), `:985` (uscita rifiutata con `FRAME_TAKEN`), `:1013` (il passo va dietro invece che davanti), `:1044` (2,5 blocchi sopra il pavimento, il riquadro del pesante). Stessa riga 108 di compat-3, in un altro punto.

### compat-5: riga 115, replace, giusta

- **Oggi**: I test in mondo (`CellGameTests`) chiamano il metodo neutro `tooltip`: il suggerimento vero, al passaggio del mouse, lo prova la checklist per il PC (`docs/test-in-gioco/m3c-giocarci.md`, passi 58-60: telaio, celle, pezzi; la firma di `getTooltipLines` cambia fra le versioni, e il client senza schermo non porta il puntatore su uno slot).
- **Perché**: Voce nota del Task 2: anche `FrameItemGameTests` chiama `tooltip`, per i due oggetti telaio. In più la ragione in fondo non è più vera: dalla parte 4a lo strumento porta il puntatore dove si vuole e clicca anche sugli slot; quello che manca è una sequenza che fotografi il suggerimento di un oggetto in uno slot. Se la checklist nuova della parte 4p-2 avrà un passo sul suggerimento del pesante, si può nominare qui accanto ai passi 58-60.
- **Prova**: src/main/java/com/toxineren/exoframes/gametest/FrameItemGameTests.java:355; src/main/java/com/toxineren/exoframes/gametest/CellGameTests.java:139-180; tools/client/client_shot.sh:30-36 (`@punta`, `@clic`, `@trascina`); tools/client/m4a_shots.sh:321 e 337 (clic sugli slot)
- **Testo**: I test in mondo (`CellGameTests` e, per l'oggetto telaio, `FrameItemGameTests`) chiamano il metodo neutro `tooltip`: il suggerimento vero, al passaggio del mouse, lo prova la checklist per il PC (`docs/test-in-gioco/m3c-giocarci.md`, passi 58-60: telaio, celle, pezzi; la firma di `getTooltipLines` cambia fra le versioni, e nessuna sequenza del client senza schermo fotografa il suggerimento di un oggetto in uno slot).
- **Secondo lettore**: `FrameItemGameTests.java:355` chiama `tooltip` sull'oggetto telaio (`CellGameTests.java:139-180` sugli altri). La ragione vecchia è falsa: `@punta` esiste (`client_shot.sh:30`) e `m4a_shots.sh:310` ci fotografa il suggerimento del posto del torso, che è del pannello del telaio e non di uno slot. La ragione nuova regge: dopo ogni clic nella schermata il puntatore torna al punto neutro 10,10 (`m4a_shots.sh:284`, `m4b_shots.sh:290`, `m4p2_shots.sh:207`), e dove resta su uno slot, quello è vuoto.

### compat-6: riga 173, replace, giusta

- **Oggi**: Oggi la estende solo [`ChargerItem`](../src/main/java/com/toxineren/exoframes/content/ChargerItem.java), che aggiunge cinque righe grigie (`ChargerItem.TOOLTIP_KEYS`).
- **Perché**: Falso: `CompatBlockItem` la estende anche `StationItem`, l'oggetto della stazione, come dice già la riga 136 dello stesso documento. Era così anche su `main`.
- **Prova**: src/main/java/com/toxineren/exoframes/content/StationItem.java:16 (`extends CompatBlockItem`) e 21-23 (due chiavi); src/main/java/com/toxineren/exoframes/content/ChargerItem.java:13 e 18-23 (cinque chiavi)
- **Testo**: Oggi la estendono [`ChargerItem`](../src/main/java/com/toxineren/exoframes/content/ChargerItem.java), che aggiunge cinque righe grigie (`ChargerItem.TOOLTIP_KEYS`), e [`StationItem`](../src/main/java/com/toxineren/exoframes/content/StationItem.java), l'oggetto della stazione, che ne aggiunge due (`StationItem.TOOLTIP_KEYS`).
- **Secondo lettore**: `StationItem.java:16` e `ChargerItem.java:13` sono le due sole classi che estendono `CompatBlockItem`, con due e cinque chiavi. `docs/compat.md:136` dice già che `StationItem` è un `CompatBlockItem` con due righe: oggi la riga 173 la contraddice.

### compat-7: riga 210, replace, giusta

- **Oggi**: a 0 RE nessun pixel rosso lampada, con la cella di nuovo carica le luci tornano (`spenta-giorno` e `spenta-buio`).
- **Perché**: La voce dice chi prova le luci spente nel client vero, ma solo sulla tuta indossata: per il telaio piazzato c'è ora la sequenza nuova, con un pesante. È un'aggiunta: la frase d'ancora resta uguale. La sequenza finora è passata su 1.21.1-neoforge e 1.20.1-fabric: «sulle quattro varianti» si può scrivere solo quando il Task 9 lo conferma.
- **Prova**: tools/client/m4p2_shots.sh, funzione `checks`, `verdict "luci-$when"` (riga 332) e passo 5 della sequenza; .superpowers/sdd/2026-12-24-m4p2-fabbricarlo-e-la-stazione/task-8-report.md:60-62 (varianti provate)
- **Testo**: a 0 RE nessun pixel rosso lampada, con la cella di nuovo carica le luci tornano (`spenta-giorno` e `spenta-buio`). Sul telaio piazzato, un pesante, le provano i controlli `luci-giorno` e `luci-buio` di `tools/client/m4p2_shots.sh`: senza cella nessun pixel rosso lampada nel riquadro della cella, e con una cella carica, montata a mano, cambia solo la cella.
- **Secondo lettore**: `m4p2_shots.sh`, controlli `luci-$when` (:332): `luci=0` in `CELL_RECT` da spento, e la differenza fra acceso e spento in tutto `HEAVY_RECT` sta tutta dentro `CELL_RECT`; la cella è montata con un clic (:239). La frase vecchia non è falsa, ma lascia credere che le luci spente si guardino solo sulla tuta indossata, mentre ora un controllo c'è anche sul telaio piazzato.

### compat-8: riga 242, replace, giusta

- **Oggi**: misura lo stesso magenta dell'anteprima sulle quattro varianti (1193, nello stesso riquadro)
- **Perché**: Il numero è vecchio: `m4a_shots.sh` misura 18582 sulle quattro varianti, non 1193, che è il valore della prima prova raccontata alla riga 241. Era già così su `main`. Il resto della frase resta vero.
- **Prova**: tools/client/m4a_shots.sh:235 («misurato 18582, nel riquadro 167x198+604+96»); tools/client/README.md:164 («misurati 18582 sulle quattro varianti»); .superpowers/sdd/2026-12-24-m4p2-fabbricarlo-e-la-stazione/task-7-prove/client-vero.txt:7 (`ok anteprima: ritaglio magenta=18582`)
- **Testo**: misura lo stesso magenta dell'anteprima sulle quattro varianti (18582, nello stesso riquadro; i due numeri qui sopra sono della prima prova)
- **Secondo lettore**: `tools/client/README.md:164`: "misurati 18582 sulle quattro varianti, nel riquadro `167x198+604+96`"; la corsa di `m4a_shots.sh` di oggi stampa `ok anteprima: ritaglio magenta=18582 riquadro=167x198+604+96`. 1193 è il numero della prima prova della stazione, come dice la riga 241, e quella riga resta com'è.

### compat-9: riga 259, replace, giusta, con la modifica del secondo lettore

- **Oggi**: `SuitLayer.wearsSuit(giocatore)` è l'unico posto che decide il disegno: vero se `SuitSize.wearsSuit` è vero e il riassunto del segnaposto è leggibile (un segnaposto senza riassunto dà la grandezza reale ma nessuna tuta disegnata), e non lancia mai, perché i mixin del pilota lo chiamano a ogni fotogramma di ogni giocatore.
- **Perché**: Il metodo che decide il disegno, e che i mixin del pilota chiamano, è `SuitLayer.suitView`; `wearsSuit` dice solo se quella vista c'è, e lo leggono i due tasti. Era così anche su `main`. Due righe del documento (224 e la voce di `renderArm`) nominano già `SuitLayer.suitView`.
- **Prova**: src/main/java/com/toxineren/exoframes/client/SuitLayer.java:48, 65-67 e 74; chiamanti di `suitView`: src/main/java/com/toxineren/exoframes/client/PilotPose.java:243, 256, 272, 284 e FirstPersonArm.java:223; chiamanti di `wearsSuit`: ExitKey.java:60 e CellSwapKey.java:53
- **Testo**: `SuitLayer.suitView(giocatore)` è l'unico posto che decide il disegno: dà la vista se `SuitSize.wearsSuit` è vero e il riassunto del segnaposto è leggibile (un segnaposto senza riassunto dà la grandezza reale ma nessuna tuta disegnata), altrimenti null, e non lancia mai, perché i mixin del pilota lo chiamano, con `PilotPose`, a ogni fotogramma di ogni giocatore, e quello del braccio in prima persona con `FirstPersonArm`; `SuitLayer.wearsSuit(giocatore)`, che leggono i due tasti (`ExitKey` e `CellSwapKey`), dice se quella vista c'è.
- **Secondo lettore**: La correzione serve: `SuitLayer.wearsSuit` ora è solo `suitView(player) != null` e la leggono soltanto i due tasti (`ExitKey.java:60`, `CellSwapKey.java:53`), mentre i mixin arrivano a `suitView` da `PilotPose`. Ma "a ogni fotogramma di ogni giocatore (con `PilotPose` e `FirstPersonArm`)" non è esatto: `FirstPersonArm.onHandPrepared` parte da `PlayerRenderer.renderHand` (`PlayerRendererMixin.java:66`), cioè dal braccio in prima persona del solo giocatore locale. Da sistemare insieme: `docs/compat.md:287` dice ancora che `PilotPose` agisce su `SuitLayer.wearsSuit`, e deve dire `SuitLayer.suitView`.

### compat-10: riga 261, replace, giusta

- **Oggi**: La schermata della stazione la chiama con la vista del telaio e l'angolo trascinato (`StationScreen`, qui sotto).
- **Perché**: La voce dà già i 22 pixel per blocco del pesante, ma non dice chi li prova nel client vero. È un'aggiunta: la frase d'ancora resta uguale. I 32 pixel del telaio di oggi, nella stessa voce, sono giusti (`SuitPreview.PIXELS_PER_BLOCK = 32f`): il 34 scritto nelle regole della rilettura è una svista, non va riportato. Per le varianti vale quanto detto per la riga 210.
- **Prova**: tools/client/m4p2_shots.sh, funzione `checks`: `judge anteprima` e `verdict bordi` (riga 379); tools/client/README.md:274; src/main/java/com/toxineren/exoframes/client/SuitPreview.java:31
- **Testo**: La schermata della stazione la chiama con la vista del telaio e l'angolo trascinato (`StationScreen`, qui sotto). I 22 pixel per blocco del pesante li provano nel client vero i controlli `anteprima` e `bordi` di `tools/client/m4p2_shots.sh`: a 0, 21, 90 e 180 gradi la tuta sta nel ritaglio e non ne tocca i bordi.
- **Secondo lettore**: `m4p2_shots.sh`: `anteprima` vuole a 0 gradi il riquadro misurato a 22 pixel per blocco, con due pixel di margine (a 32 sarebbe molto più grande), e `bordi` (:379) vuole a 0, 21, 90 e 180 gradi le strisce del ritaglio uguali al fondo. Il numero è `BuildLook.java:50` (22f), letto in `SuitPreview.java:74`. Dice in parte ciò che dicono compat-11 e compat-17, ma nella voce di `SuitPreview`: non si escludono.

### compat-11: riga 262, replace, giusta

- **Oggi**: Lo provano gli scatti di `tools/client/m4a_shots.sh` (anteprima, rotazione, suggerimento, scelta, smontaggio, montaggio, lucchetto, vista, rinforzato, risposta, inventario).
- **Perché**: Manca la sequenza nuova, che apre la schermata con un pesante sulla stazione.
- **Prova**: tools/client/m4p2_shots.sh, passo 7 della sequenza e funzione `checks` (`anteprima`, `bordi` alla riga 379, `scelta` alla riga 386)
- **Testo**: Lo provano gli scatti di `tools/client/m4a_shots.sh` (anteprima, rotazione, suggerimento, scelta, smontaggio, montaggio, lucchetto, vista, rinforzato, risposta, inventario) e, con un pesante sulla stazione, quelli di `tools/client/m4p2_shots.sh` (anteprima, bordi, scelta).
- **Secondo lettore**: I tre nomi sono i controlli veri di `m4p2_shots.sh` (`anteprima`, `bordi` :379, `scelta` :386), fatti con un pesante sulla stazione (passo 7 dell'intestazione). Stessi fatti di compat-10 e compat-17, in un'altra voce: qui è solo un rimando in più.

### compat-12: riga 269, replace, giusta

- **Oggi**: limite della testa verso il basso, pixel per blocco dell'anteprima della stazione.
- **Perché**: L'elenco delle colonne di `BuildLook` non ha l'ultima, `slownessNarrowsView`, aggiunta da questa parte.
- **Prova**: src/main/java/com/toxineren/exoframes/client/BuildLook.java:27-33; src/test/java/com/toxineren/exoframes/client/BuildLookTest.java:35 e 55
- **Testo**: limite della testa verso il basso, pixel per blocco dell'anteprima della stazione, e se la lentezza della tuta stringe la visuale (`slownessNarrowsView`).
- **Secondo lettore**: `BuildLook.java:33`: il tredicesimo componente è `boolean slownessNarrowsView`, e l'elenco della riga 269 si ferma ai pixel per blocco. Va insieme a compat-13 e compat-14: stessa riga, tre punti diversi.

### compat-13: riga 269, replace, giusta

- **Oggi**: l'anteprima a 22 pixel per blocco, §12.11; il resto da §3.2, §3.5 e §4.5)
- **Perché**: I valori di `BuildLook.HEAVY` sono elencati con il loro paragrafo: manca quello della visuale, che non viene da «il resto».
- **Prova**: src/main/java/com/toxineren/exoframes/client/BuildLook.java:47 («la sua lentezza non stringe la visuale (§12.7)»); docs/superpowers/specs/2026-12-11-exoframe-pesante-design.md:840 (§12.7)
- **Testo**: l'anteprima a 22 pixel per blocco, §12.11; la lentezza che non stringe la visuale, §12.7; il resto da §3.2, §3.5 e §4.5)
- **Secondo lettore**: `BuildLook.java:47-50`: la riga `HEAVY` finisce con `22f, false`, e il suo commento dice "la sua lentezza non stringe la visuale (§12.7)". Senza questa voce il "resto da §3.2, §3.5 e §4.5" sarebbe falso, perché quel dato viene da §12.7. Va insieme a compat-12 e compat-14.

### compat-14: riga 269, replace, giusta

- **Oggi**: `SuitPreview` (i pixel per blocco dell'anteprima) e `SuitRendererImpl` (il limite della testa).
- **Perché**: Fra chi legge `BuildLook` manca `SuitFov`, la classe nuova della visuale.
- **Prova**: src/main/java/com/toxineren/exoframes/client/SuitFov.java:47
- **Testo**: `SuitPreview` (i pixel per blocco dell'anteprima), `SuitRendererImpl` (il limite della testa) e `SuitFov` (se la lentezza stringe la visuale).
- **Secondo lettore**: `SuitFov.java:47` legge `BuildLook.of(build.get()).slownessNarrowsView()`: chi legge la tabella è uno in più, e con `SuitFov` l'elenco è completo. Va insieme a compat-12 e compat-13.

### compat-15: riga 276, replace, giusta

- **Oggi**: `refusedWriteTakesNothingAndSaysSo` con `GameTests.refusePlacedUpdates`, `unmountWithoutAnItemKeepsThePiece`)
- **Perché**: L'elenco dei test di `StationActionGameTests` non ha quello nuovo, con un pesante sulla stazione.
- **Prova**: src/main/java/com/toxineren/exoframes/gametest/StationActionGameTests.java:751 (`heavyIsFittedAndRepairedAtTheStation`)
- **Testo**: `refusedWriteTakesNothingAndSaysSo` con `GameTests.refusePlacedUpdates`, `unmountWithoutAnItemKeepsThePiece`, `heavyIsFittedAndRepairedAtTheStation` (un pesante si monta, si ripara e si smonta, e resta un pesante nel record e nell'entità))
- **Secondo lettore**: `StationActionGameTests.java:751`: monta l'elmo dal cursore, ripara il torso da 60 a 105 con un lingotto, smonta l'elmo, e dopo ogni azione `assertHeavyShows` vuole ancora un pesante nel record e nell'entità. Le parentesi tornano. Stessa riga 276 di compat-16, in un altro punto.

### compat-16: riga 276, replace, giusta

- **Oggi**: le mani restano provate dai test di `ExoframeGameTests`, invariati.
- **Perché**: Per il pesante non basta più: le sue fasce del clic sono cambiate in questa parte (2,1 e 4,2, con l'elmo in coda alla fascia di mezzo), e le provano un test in mondo di `HeavyFrameGameTests` e la sequenza nuova. Per le varianti della sequenza vale quanto detto per la riga 210.
- **Prova**: src/main/java/com/toxineren/exoframes/core/frame/FrameBuild.java:31; src/main/java/com/toxineren/exoframes/gametest/HeavyFrameGameTests.java:744 (`heavyClickBandsReachTheHelmet`); tools/client/m4p2_shots.sh, passo 8 della sequenza (busto, braccia, elmo e cella dalla fascia di mezzo, poi le gambe, poi la testa)
- **Testo**: le mani restano provate dai test di `ExoframeGameTests`, invariati, e per le fasce del pesante (2,1 e 4,2 blocchi sopra i piedi, con l'elmo anche in coda alla fascia di mezzo: design exoframe pesante §12.6) da `heavyClickBandsReachTheHelmet` di `HeavyFrameGameTests` e, nel client vero, da terra e in sopravvivenza, da `tools/client/m4p2_shots.sh`.
- **Secondo lettore**: `FrameBuild.java:31`: `HEAVY` ha 2,1 e 4,2 e la coda `[HELMET]`; lo provano `HeavyFrameGameTests.java:744` e il passo 8 di `m4p2_shots.sh` (in sopravvivenza, da terra). La frase vecchia dice che le mani le provano solo i test di `ExoframeGameTests`, che non conoscono le fasce del pesante. Stessa riga 276 di compat-15.

### compat-17: riga 280, replace, giusta

- **Oggi**: e `risposta` (lo slot occupato e lo sblocco scritti nella riga dei costi, e spariti 60 tick dopo).
- **Perché**: La voce descrive già la corporatura nella vista (`build`, il bit 6), ma fra le prove nel client vero non c'è chi la vede arrivare. È un'aggiunta: la frase d'ancora resta uguale. Per le varianti vale quanto detto per la riga 210.
- **Prova**: tools/client/m4p2_shots.sh, funzione `checks`: `anteprima` (il riquadro a 0 gradi è quello del pesante, `PREVIEW_RECT`) e `scelta` (riga 386: cambiano i pannelli, 0 pixel nel ritaglio)
- **Testo**: e `risposta` (lo slot occupato e lo sblocco scritti nella riga dei costi, e spariti 60 tick dopo). Per la corporatura lo provano `anteprima` e `scelta` di `tools/client/m4p2_shots.sh`: la tuta dell'anteprima è quella del pesante, e lo è ancora dopo il clic che sceglie il torso.
- **Secondo lettore**: `m4p2_shots.sh:386`: `scelta` vuole 0 pixel diversi nel ritaglio dopo il clic sul torso, cioè la stessa tuta del pesante, che `anteprima` ha già riconosciuto. È la prova nel client vero che la vista tiene la corporatura; la predizione del client la prova compat-18. Si sovrappone a compat-10 e compat-11, ma qui la voce è quella della vista del telaio.

### compat-18: riga 281, replace, giusta

- **Oggi**: `viewCarriesThePlayersRights` e `viewForAnotherMenuIsIgnored`, la vista del telaio;
- **Perché**: Voce nota del Task 4: l'elenco per nome dei test della vista non ha `heavyViewCarriesItsBuild`.
- **Prova**: src/main/java/com/toxineren/exoframes/gametest/StationMenuGameTests.java:869
- **Testo**: `viewCarriesThePlayersRights`, `heavyViewCarriesItsBuild` (la corporatura nei dati extra, nel menu del client anche dopo la scelta predetta, e nell'ultima vista mandata) e `viewForAnotherMenuIsIgnored`, la vista del telaio;
- **Secondo lettore**: `StationMenuGameTests.java:869`, `heavyViewCarriesItsBuild`: controlla la corporatura nei dati extra dell'apertura, nel menu del client anche dopo la scelta predetta, e nell'ultima vista mandata (`lastSentView`). Il test c'è e l'elenco della riga 281 non lo nomina.

### compat-19: riga 414, replace, giusta

- **Oggi**: Lo provano `heavyPickUpGivesAHeavyItem` e `heavyItemPlacesAHeavyFrame` di `HeavyFrameGameTests`, `heavyTooltipSaysTheRoomAndTheTradeoff` di `FrameItemGameTests` e, per la ricetta, i test di `DataGameTests`.
- **Perché**: Voce nota del Task 3: mancano i tre test nuovi della posa dall'oggetto; manca anche la prova nel client vero, che c'è da questa parte. Per le varianti della sequenza vale quanto detto per la riga 210.
- **Prova**: src/main/java/com/toxineren/exoframes/gametest/HeavyFrameGameTests.java:858 (`heavyItemNeedsFiveFreeBlocks`), 892 (`heavyItemGoesOnTheStationCrouched`), 927 (`heavyPlacedAgainKeepsOwnerAndFlags`); tools/client/m4p2_shots.sh, passi 3, 4 e 6 della sequenza e `verdict icona` (riga 322)
- **Testo**: Lo provano `heavyPickUpGivesAHeavyItem`, `heavyItemPlacesAHeavyFrame`, `heavyItemNeedsFiveFreeBlocks` (con quattro blocchi liberi, o cinque meno un tappeto, la posa si rifiuta e non consuma nulla), `heavyItemGoesOnTheStationCrouched` (da accovacciati, sulla stazione) e `heavyPlacedAgainKeepsOwnerAndFlags` (posato di nuovo è ancora sbloccato e rinforzato, e del suo proprietario se l'ha raccolto un altro) di `HeavyFrameGameTests`, `heavyTooltipSaysTheRoomAndTheTradeoff` di `FrameItemGameTests`, per la ricetta i test di `DataGameTests` e, nel client vero, `tools/client/m4p2_shots.sh` (l'icona, la posa a terra e, da accovacciati, sulla stazione, e la raccolta).
- **Secondo lettore**: `HeavyFrameGameTests.java:858` (quattro blocchi, e cinque meno un tappeto: rifiutato, la pila intatta), `:892` (sulla stazione, da accovacciati), `:927` (raccolto da B e posato da B resta di A; raccolto da A e posato da B diventa di B; sempre sbloccato e rinforzato). Nel client vero: `m4p2_shots.sh`, controllo `icona` (:322), posa a terra (:233) e sulla stazione (:248), raccolta a mano vuota (passo 6).

### compat-20: riga 449, replace, giusta

- **Oggi**: Nel client vero non è stato provato (lo strumento senza schermo non trascina oggetti nelle schermate): lo prova la checklist della parte 3b.
- **Perché**: La ragione fra parentesi non è più vera dalla parte 4a: lo strumento ha il passo `@trascina`, e `m4a_shots.sh` lo usa nella schermata della stazione con un oggetto sul cursore. Resta vero che nessuna sequenza getta un segnaposto. È una svista vecchia e piccola: se il tempo manca, è la prima da saltare.
- **Prova**: tools/client/client_shot.sh:34-35 (`@trascina`); tools/client/m4a_shots.sh:321 (`@trascina 244 100 100 250`); nessun passo del genere su un segnaposto nelle sequenze di tools/client
- **Testo**: Nel client vero non è stato provato (nessuna sequenza dello strumento senza schermo getta un segnaposto): lo prova la checklist della parte 3b.
- **Secondo lettore**: La ragione vecchia è falsa: `client_shot.sh` ha `@trascina` e `m4a_shots.sh:321` ci porta un oggetto fuori dal suo posto. Quella nuova è vera: nessuna sequenza usa le schermate del gioco base per lanciare un segnaposto, e lo dice anche `tools/client/README.md:362`. La stessa ragione vecchia sta in `docs/test-in-gioco/m3b-entrare-e-uscire.md:95`, fuori da questo elenco: da guardare con la stessa mano.


## docs/superpowers/specs/2026-11-19-m4-stazione-design.md (7)

### design-6: riga 93, replace, giusta

- **Oggi**: servono tre blocchi liberi sopra la stazione.
- **Perché**: Con i jar nuovi sulla stazione si posa anche il pesante, alto 4,95: con quattro blocchi liberi si rifiuta, con cinque si posa. La frase vale ormai solo per il telaio di oggi.
- **Prova**: src/main/java/com/toxineren/exoframes/core/frame/FrameBuild.java:25 e :31 (altezza in piedi 4,95); src/main/java/com/toxineren/exoframes/gametest/HeavyFrameGameTests.java:858 e :892; en_us.json:126 (il suggerimento dell'oggetto)
- **Testo**: servono tre blocchi liberi sopra la stazione, cinque per il pesante (design exoframe pesante §3.3).
- **Secondo lettore**: `HeavyFrameGameTests.java:892`: sulla stazione il clic con quattro blocchi liberi è rifiutato, con cinque riesce; design pesante:167, "Su una stazione servono cinque blocchi liberi sopra il piano". La frase parla di "un telaio", e da questa parte i telai sono due: "tre" da solo inganna.

### design-7: riga 95, replace, giusta

- **Oggi**: entra con la 4p-2 (design exoframe pesante §12.9), e fino ad allora vale `CCC` / `ITI` / `IrI`, con il banco da lavoro (`T`) e una polvere.
- **Perché**: La ricetta nuova è nei dati generati delle due versioni: la vecchia, con il banco da lavoro, non vale più. Lo chiede anche il passo 3 dell'incarico del 10b. La riga 524 (domanda 7: "Entra con la 4p-2") resta vera e non è una voce; se si vuole la stessa forma, lì basta "È entrata".
- **Prova**: tools/gen_data.py:42-48, :55 e :62; task-2-report.md:12; task-10b-brief.md:217
- **Testo**: è entrata con la 4p-2 (design exoframe pesante §12.9); prima era `CCC` / `ITI` / `IrI`, con il banco da lavoro (`T`) e una polvere.
- **Secondo lettore**: `tools/gen_data.py:48` e `:62`: la ricetta nuova è nei dati, quindi "fino ad allora vale" quella vecchia non è più vero. Lo chiede il piano (Task 10b, Step 3: §5.1 dice che la ricetta è entrata con la 4p-2). La riga 524 (domanda 7) può restare: "Entra con la 4p-2" è ancora vero.

### design-8: riga 159, replace, giusta

- **Oggi**: con `s` = 32 pixel dell'interfaccia per blocco (la tuta armata, alta circa 3,09 blocchi, sta nei 116 pixel del ritaglio)
- **Perché**: Il 32 vale ormai solo per il telaio di oggi: la scala dell'anteprima viene dalla corporatura della vista, e per il pesante è 22. Attenzione: le regole della ricerca dicono "22 invece di 34", ma il codice, il design e le misure dicono 32.
- **Prova**: src/main/java/com/toxineren/exoframes/client/SuitPreview.java:29 (PIXELS_PER_BLOCK = 32f) e :74; src/main/java/com/toxineren/exoframes/client/BuildLook.java:39 e :49-50
- **Testo**: con `s` = 32 pixel dell'interfaccia per blocco (la tuta armata, alta circa 3,09 blocchi, sta nei 116 pixel del ritaglio), 22 per il pesante (`BuildLook.previewPxPerBlock`, design exoframe pesante §12.11)
- **Secondo lettore**: `SuitPreview.java:74` prende la scala da `BuildLook.of(view.build()).previewPxPerBlock()`: 32 per il telaio di oggi (`SuitPreview.java:29`) e 22 per il pesante (`BuildLook.java:50`). "`s` = 32" senza condizioni non è più vero. Il nome citato è quello giusto.

### design-9: riga 530, replace, giusta

- **Oggi**: Entra con la 4p-2, per tutti e due i telai, al buio e di giorno (design exoframe pesante §12.8); fino ad allora restano accese.
- **Perché**: La risposta alla domanda 13 è nel codice: le luci si spengono senza cella o a 0 RE. Il "fino ad allora restano accese" descrive i jar di prima.
- **Prova**: src/main/java/com/toxineren/exoframes/compat/SuitSummary.java:50-59; src/main/java/com/toxineren/exoframes/compat/impl/client/SuitRendererImpl.java:255-257; task-6b-report.md:61-71
- **Testo**: È entrata con la 4p-2, per tutti e due i telai, al buio e di giorno (design exoframe pesante §12.8 e §13).
- **Secondo lettore**: "Fino ad allora restano accese" è superato: `compat/SuitSummary.java:58` spegne le luci senza cella o a 0 RE, su tutti e due i telai, e le provano `spenta-giorno` e `spenta-buio` di `m4d_shots.sh` e `luci-giorno` e `luci-buio` di `m4p2_shots.sh`. Le parole "Intanto le luci sono sempre accese" restano, come nelle altre domande: sono la domanda, non lo stato di oggi. Cita §13, che nasce nello stesso commit. Stesso fatto di design-10 e design-11.

### design-10: riga 720, replace, giusta

- **Oggi**: 3. **Le luci sono sempre accese**, anche sul telaio nudo, senza cella o a 0 RE. Domanda 13 al proprietario.
- **Perché**: Falsa con i jar nuovi: le luci seguono la cella. Lo chiede il passo 3 dell'incarico del 10b.
- **Prova**: src/main/java/com/toxineren/exoframes/compat/impl/client/SuitRendererImpl.java:236 e :255-257; src/main/java/com/toxineren/exoframes/compat/SuitSummary.java:50-59; src/main/java/com/toxineren/exoframes/gametest/CellGameTests.java:515-594
- **Testo**: 3. **Le luci sono accese solo se il telaio ha una cella con almeno 1 RE**, anche sul telaio nudo; senza cella o a 0 RE la stessa passata le ridisegna scure, con la luce del posto invece di `FULL_BRIGHT` e un colore scuro invece di quello del renderer (`UNLIT_COLOR`, design exoframe pesante §12.8). Fino alla 4p-1 erano sempre accese; la risposta del proprietario alla domanda 13 (18 dicembre 2026) è entrata con la 4p-2.
- **Secondo lettore**: `SuitRendererImpl.java:255-257`: `lit` sceglie fra `FULL_BRIGHT` e la luce del posto, e fra il colore del renderer e `UNLIT_COLOR`, nella stessa passata; sul telaio nudo con una cella le luci ci sono (`buio-fronte-nudo` di `m4d_shots.sh`, circa 450 pixel). Lo chiedono il piano (Task 10b, Step 3) e design pesante:480. Attenzione a una conseguenza: design pesante:743 elenca "M4 §16, decisione 3" fra le sezioni superate "senza essere riscritte", e con questa correzione non è più vero; va tolta da quell'elenco, o lo dica §13.

### design-11: riga 723, replace, giusta

- **Oggi**: Sono sbagliate le luci spente o nere, di un colore che non è il loro (la cella e le spie non rosse, il vetro non verde scuro)
- **Perché**: È il criterio con cui si guardano le luci sul PC: con i jar nuovi una tuta senza cella o a 0 RE ha le luci spente per scelta, e il criterio la darebbe per sbagliata.
- **Prova**: src/main/java/com/toxineren/exoframes/compat/impl/client/SuitRendererImpl.java:255-257; src/main/java/com/toxineren/exoframes/compat/SuitSummary.java:50-59; src/main/java/com/toxineren/exoframes/gametest/CellGameTests.java:515-594
- **Testo**: Sono sbagliate le luci spente o nere su una tuta con la cella carica (senza cella o a 0 RE sono scure apposta, decisione 3), di un colore che non è il loro (la cella e le spie non rosse, il vetro non verde scuro)
- **Secondo lettore**: Senza la condizione, una tuta spenta apposta (cella assente o a 0 RE, `SuitRendererImpl.java:255-257`) sarebbe un guasto e porterebbe a togliere lo strato da una variante. La decisione 5 vale ancora, perché la prova sul PC non è fatta. Il rimando "decisione 3" è alla stessa lista e regge solo insieme a design-10.

### design-12: riga 977, replace, giusta

- **Oggi**: Restano aperte le voci qui sotto, anche dove la 4b-1 ha cambiato il loro file senza farle (solo le parole del comando di debug e le note in testa alle checklist): si fanno al primo task che tocca il loro file, e un piano che tocca uno di quei file porta la voce nel task che lo tocca.
- **Perché**: Le voci sono chiuse tutte: quelle sugli strumenti e su m4d-grafica.md con la 4p-2, la riga lunga di SuitDraw.java già con la 4p-1. Lo chiede il passo 3 dell'incarico del 10b.
- **Prova**: tools/client/arm_measure.sh:285-287 e :316-322; tools/client/m4d_shots.sh:57-58, :66-68, :80-82, :121-126 e :137; tools/client/README.md:333; docs/test-in-gioco/m4d-grafica.md:90 e :209; commit 5160b71; src/main/java/com/toxineren/exoframes/client/SuitDraw.java senza righe oltre 120 colonne dal commit 3dcd7dc
- **Testo**: Restavano aperte le voci qui sotto, anche dove la 4b-1 aveva cambiato il loro file senza farle (solo le parole del comando di debug e le note in testa alle checklist). Ora sono chiuse tutte: quelle di `m4d_shots.sh`, di `arm_measure.sh`, di `m4d-grafica.md` e di "Dettagliata" con la 4p-2 (design exoframe pesante §12.12), la riga lunga di `SuitDraw.java` già con la 4p-1.
- **Secondo lettore**: Controllata voce per voce, sono davvero chiuse. `m4d_shots.sh`: `unset EXO_SHOT_MAIN_HAND` (:137), variante sconosciuta con uscita 2 e `log-check.txt` controllato anche in "solo controlli", e nell'intestazione dove si misura l'aspetto di giorno, che cosa vede `ossa` e quale valore usa `LUCI_RETRO_MIN`; `tools/client/README.md:333` nomina lo script. `arm_measure.sh`: i tre colori in più in `buio.png`. `m4d-grafica.md`: punto B e passo 15 ("senza il `/fill` se la stanza nuova c'è già"). "Dettagliata" non c'è più in nessuna checklist né in `client_shot.sh`. Il commit è 5160b71, della 4p-2. `SuitDraw.java` non ha più righe oltre 120 colonne dal commit 3dcd7dc, della 4p-1. §12.12 nomina tre delle quattro voci (non "Dettagliata"): non serve cambiare.


## docs/superpowers/specs/2026-12-11-exoframe-pesante-design.md (23)

### design-1: riga 415, replace, giusta

- **Oggi**: **È andata così (24/12): il pacchetto non c'è, lo spike non si fa, e vale il cancello della 4p-2** (§6.2, §12.11).
- **Perché**: Il pacchetto è tornato il 24/12, lo stesso giorno, e il cancello della 4p-2 è passato sulle quattro varianti: letta oggi, la frase dice che il pacchetto manca e lascia il cancello ancora da fare.
- **Prova**: docs/superpowers/specs/2026-12-11-exoframe-pesante-design.md:351-357 (§4.6, il pacchetto è tornato) e :892; .superpowers/sdd/2026-12-24-m4p2-fabbricarlo-e-la-stazione/task-1-report.md:3 e :11-18 (cancello passato sulle quattro varianti); progress.md:181-185
- **Testo**: **È andata così (24/12): il pacchetto non c'era (è tornato lo stesso giorno, a cancello già passato, §4.6), lo spike non si è fatto, e il cancello della 4p-2 è passato** (§6.2, §12.11, §13).
- **Secondo lettore**: §4.6 e §12.11 dicono che il pacchetto non c'era ed è tornato il 24/12 "a cancello già passato", mentre la riga 415 dice ancora "il pacchetto non c'è" e "vale il cancello", come se fosse da fare. Cita §13, che il Task 10b scrive nello stesso commit: stessa condizione di strumenti-8.

### design-2: riga 430, replace, giusta

- **Oggi**: le luci spente senza cella o a 0 RE, sui due telai; lo scheletro comune delle sequenze e `m4p2_shots.sh`
- **Perché**: La riga elenca che cosa porta la 4p-2 e le manca la visuale del pesante, entrata a parte in corso con il Task 8b.
- **Prova**: src/main/java/com/toxineren/exoframes/client/SuitFov.java:44-75; src/main/java/com/toxineren/exoframes/client/BuildLook.java:49-50 (slownessNarrowsView falso nel pesante); commit 5b2eec3
- **Testo**: le luci spente senza cella o a 0 RE, sui due telai; la visuale, che nel pesante la lentezza della tuta non stringe più (§12.7); lo scheletro comune delle sequenze e `m4p2_shots.sh`
- **Secondo lettore**: §12.7 e il commit 5b2eec3: `SuitFov.java:47` con `slownessNarrowsView` a falso nel pesante. La cella "Contenuto" della 4p-2 (riga 430) elenca a una a una le decisioni di §12 e questa, arrivata a parte in corso, manca. La forma è quella delle altre voci, con il punto e virgola.

### design-3: riga 715, replace, giusta, con la modifica del secondo lettore

- **Oggi**: - **Per le parti dopo:**
- **Perché**: Sotto questo titolo, in §11, più voci sono chiuse dalla 4p-2 (lo scheletro delle sequenze, il riquadro del client in movimento, la ricerca dall'alto, il passo fuori, e fra le risposte la ricetta e il per 3): lette da sole sembrano ancora da fare. Un rimando a §13 basta, senza riscrivere le voci.
- **Prova**: tools/client/measure_lib.sh:82-128; tools/client/m4p1_shots.sh (controllo bordo, EDGE_MAX=23.61); src/main/java/com/toxineren/exoframes/frame/FramePlacement.java:34-41 e :87-90; src/main/java/com/toxineren/exoframes/gametest/HeavyFrameGameTests.java:1044; src/main/java/com/toxineren/exoframes/gametest/EnergyGameTests.java:834-883
- **Testo**: - **Per le parti dopo** (la 4p-2 ne ha chiuse alcune: quali, lo dice §13):
- **Secondo lettore**: Il rimando a §13 serve: la riga 715 è proprio questa, e sotto ci sono voci chiuse dalla 4p-2 (716, 718, 719, 720, parte della 727). Ma «quali restano, lo dice §13» promette troppo: due voci che restano in §13 non ci sono, la portata sulle entità quando uno dei due lati è a carponi (riga 728, «coprirlo vorrebbe una regola nuova, che decide il proprietario») e le altre mod sulla stessa mira (riga 730). Basta dire che §13 elenca quelle chiuse (la voce di design-25). Attenzione nell'applicarla: la stessa stringa apre anche la voce di design-26 in §13; si sostituisce solo la riga 715.

### design-4: riga 743, replace, giusta

- **Oggi**: §3.10 e M4 §16, decisione 3, sulle luci sempre accese, e §2.2 e §2.3, sul riassunto visivo che non cambia (§12.8); §4.6, §6.4 e §7, punto 11, dove il pacchetto è ancora nel contenitore e lo spike 5 viene prima della 4p-2 (§12.11).
- **Perché**: L'elenco delle sezioni superate nomina §4.6, che è già stata riscritta quando il pacchetto è tornato e dice giusto; e M4 §16, decisione 3, che si riscrive con questa parte (la voce su docs/superpowers/specs/2026-11-19-m4-stazione-design.md:720). Restano superate senza riscrittura §3.10 (riga 226), §6.4 (riga 503) e §7, punto 11 (riga 519).
- **Prova**: docs/superpowers/specs/2026-12-11-exoframe-pesante-design.md:349-357, :226, :503, :519; commit 880a66b; task-10b-brief.md:217 (M4 §16, decisione 3, da riscrivere)
- **Testo**: §3.10, sulle luci sempre accese (M4 §16, decisione 3, è riscritta), e §2.2 e §2.3, sul riassunto visivo che non cambia (§12.8); §6.4 e §7, punto 11, dove lo spike 5 viene prima della 4p-2 e il pacchetto vive solo nel contenitore (§4.6, §12.11).
- **Secondo lettore**: §4.6 (riga 351) dice già che dal 24/12 l'originale è nel Drive del proprietario, quindi non è più superata; lo sono ancora §3.10 (riga 226, «Le luci sono sempre accese»), §6.4 (riga 503, «lo spike 5 (§5.5) e poi la 4p-2») e §7, punto 11 (riga 519, «Il pacchetto vive solo nel contenitore»). Vale solo se nello stesso lavoro si riscrive davvero la decisione 3 di M4 §16, che oggi dice ancora «Le luci sono sempre accese» (docs/superpowers/specs/2026-11-19-m4-stazione-design.md:720). Si cambia solo questo pezzo della riga 743: il resto dell'elenco resta com'è.

### design-5: riga 854, replace, giusta

- **Oggi**: **Non è provato nel client.** Il compito comincia da qui: gli scatti di giorno e al buio su una variante, guardati da chi coordina. Se l'aspetto non va, il ripiego è saltare la passata: le luci si spengono solo al buio, la checklist lo dice e le prove di giorno si tolgono (§6.2).
- **Perché**: Falsa dal Task 6a: il ridisegno scuro è stato provato nel client vero, su due varianti e non una, il colore è rimasto quello scritto qui (0x383838) e il ripiego non è servito.
- **Prova**: task-6a-report.md:51-74; progress.md:95-96; final-review-rulings.md (Task 6a, aspetto delle luci spente); src/main/java/com/toxineren/exoframes/compat/impl/client/SuitRendererImpl.java:236 e :255-257
- **Testo**: **Provato nel client** (24/12, §13): il compito è cominciato da qui, dagli scatti di giorno e al buio su 1.21.1-neoforge e su 1.20.1-forge, guardati da chi coordina, e il colore è rimasto questo. Il ripiego previsto, saltare la passata e spegnere le luci solo al buio, non è servito.
- **Secondo lettore**: La frase di oggi (riga 854) è falsa: `task-6a-report.md` («Lo sguardo») ha gli scatti dei due telai, di giorno e al buio, su 1.21.1-neoforge e 1.20.1-forge; la decisione di tenere 0x383838 è in `docs/memoria/LEGGIMI.md:24` e nel codice (`SuitRendererImpl.java:236`). È la stessa cosa di design-22, che la dice per esteso in §13: non si contraddicono.

### design-13: riga 915, add, giusta

- **Oggi**:
- **Perché**: §13, voce 1 di 18: titolo e introduzione. Va dopo la riga 915, l'ultima del file, con una riga vuota prima. "In un'unione sola" si conferma al momento dell'unione. "Il codice fa ciò che §12 dice" è l'esito del confronto di §12 con il codice, frase per frase: di §12 non torna solo ciò che correggono le voci sulle righe 743 e 854, più il margine calcolato di 1,7 (misurato 1,5).
- **Prova**: git log main..HEAD; final-review-codice.md:85 e :105; confronto di docs/superpowers/specs/2026-12-11-exoframe-pesante-design.md:733-915 con il codice a 96ee249 (src/ ferma a 5b2eec3)
- **Testo**: ## 13. Riporti della 4p-2

La 4p-2 arriva su `main` in un'unione sola: le due ricette, la scheda creativa, l'icona e il suggerimento; il piazzare dall'oggetto e la ricerca dei telai dall'alto; la stazione con un pesante sopra e la sua anteprima a 22; i clic per corporatura; protezione, consumi e rallentamento per 3, con la sezione `heavy` della config; le luci spente senza cella o a 0 RE, sui due telai; la visuale del pesante; lo scheletro comune delle sequenze e `m4p2_shots.sh`. Il codice fa ciò che §12 dice. Qui stanno ciò che si è misurato, dove l'esecuzione si è staccata dalla lettera e ciò che serve alle parti dopo, dalle carte dell'esecuzione. Dove una riga qui corregge §6.2 o §12, vale questa. Le righe di codice citate in §12, e gli "oggi" detti lì del codice, sono quelli di prima della 4p-2.
- **Secondo lettore**: Le voci elencate sono quelle dei compiti chiusi, e «Il codice fa ciò che §12 dice» è la conclusione della revisione del codice (`final-review-codice.md`, Assessment: «Il codice fa ciò che §12 chiede»). Due cose da ricontrollare quando si scrive: «in un'unione sola» vale se non si usa la divisione in due che il piano ammetteva; e se la rilettura del codice ancora in corso trova uno scostamento da §12, la frase si corregge.

### design-14: riga 915, add, giusta

- **Oggi**:
- **Perché**: §13, voce 2 di 18: apre l'elenco dei fatti misurati e dà l'anteprima ai quattro angoli, con le righe libere sopra l'elmo. §12.11 calcolava 1,7 pixel dell'interfaccia, misurati 1,5.
- **Prova**: task-1-report.md:9-31 e :46-48; docs/superpowers/specs/2026-12-11-exoframe-pesante-design.md:891; il telaio di oggi rimisurato con l'ultimo codice, uguale, nella corsa di m4a_shots.sh del Task 9 su 1.21.1-neoforge (18582 pixel in 167x198+604+96)
- **Testo**: - **Fatti misurati nel client vero** (finestra 960x540, scala 2; riquadri e soglie misurati su 1.21.1-neoforge; una soglia di pixel è la metà del valore misurato, arrotondata per difetto alla decina, e sta in testa allo script con il valore accanto):
  - **l'anteprima a 22** (§12.11), uguale al pixel sulle quattro varianti: il pesante armato e dipinto di magenta sta in `146x216+615+77` a 0 gradi (15 916 pixel), in `147x216+614+77` a 21, dove è più largo (16 612), in `75x216+651+77` a 90 (6835) e in `146x216+615+77` a 180 (11 356). Il ritaglio comincia alla riga 74: sopra l'elmo restano 3 righe dello schermo, cioè 1,5 pixel dell'interfaccia, contro gli 1,7 calcolati in §12.11. A nessun angolo la tuta tocca le righe e le colonne di bordo del ritaglio, quindi il ripiego a 20 non è servito. A 32, il controllo negativo, il pesante occupa `184x219+596+74` e tocca la riga in alto. Il telaio di oggi resta `167x198+604+96`, con le soglie di `m4a_shots.sh`;
- **Secondo lettore**: I numeri sono quelli di `tools/client/m4p2_shots.sh:180-190`, e la corsa del Task 9 su 1.21.1-neoforge li ridà uguali (`ok anteprima`: 15916, 16612, 6835 e 11356, con gli stessi riquadri; `ok bordi`: strisce 0 0 0 0; `m4a_shots.sh`: 18582 in 167x198+604+96). Che le quattro varianti siano uguali al pixel e che sopra l'elmo restino 3 righe lo dice `task-1-report.md` (righe 11, 20, 25). Il pesante a 32 riempie il ritaglio anche in larghezza (`184x219` su `184x232`): la frase nomina solo la riga in alto, ed è vera.

### design-15: riga 915, add, giusta

- **Oggi**:
- **Perché**: §13, voce 3 di 18: riquadri e soglie della sequenza nuova, che la 4p-3 rimisura.
- **Prova**: tools/client/m4p2_shots.sh:160-193; task-8-report.md:36-45 e :151-153
- **Testo**:   - **`m4p2_shots.sh`**: nove passi, tredici scatti, sei controlli (`icona`, `luci-giorno`, `luci-buio`, `anteprima`, `bordi`, `scelta`). Le soglie, con il valore misurato fra parentesi: `ICON_MIN` 450 (912 pixel dell'icona che il posto vuoto non ha), `ICON_DIFF_MIN` 380 (772 diversi dall'icona di oggi), `PREVIEW_MIN` 3410 (6835, il più piccolo dei quattro angoli, di fianco), `ROT_MIN` 4970 (9940, la coppia di angoli che cambia meno, fronte e schiena), `SEL_MIN` 480 (972); `PREVIEW_RECT` è il riquadro a 0 gradi, con 2 pixel di scarto per lato. `CELL_RECT` e `CELL_MIN` sono quelli di `m4p1_shots.sh` (§11): la cella del pesante piazzato dà ancora 600 pixel in `50x12+455+229`;
- **Secondo lettore**: Ogni numero coincide con `tools/client/m4p2_shots.sh`: nove passi (27-72), sei controlli (123), tredici scatti (126), le soglie con il valore misurato accanto (160-195), `CELL_RECT` e `CELL_MIN` presi da `m4p1_shots.sh` (165-170; design, riga 700). La corsa del Task 9 su 1.21.1-neoforge ridà 912, 772, 6835, 9940, 972 e i 600 pixel in `50x12+455+229`.

### design-16: riga 915, add, giusta, con la modifica del secondo lettore

- **Oggi**:
- **Perché**: §13, voce 4 di 18: le luci spente e accese, misurate, e fin dove si può schiarire il colore spento. Misurate su 1.21.1-neoforge e 1.20.1-forge; il pesante anche su 1.20.1-fabric (task 8); le altre con le corse di fine parte.
- **Prova**: task-6a-report.md:59-74; task-6b-report.md:61-71; tools/client/m4d_shots.sh (SPENTA_RECT)
- **Testo**:   - **le luci** (§12.8), di giorno e al buio: spente, la misura `luci` dà 0 sui due telai (per la tuta di oggi contata sotto l'orizzonte, per il pesante piazzato nel riquadro della cella); accese, la tuta di oggi vista da dietro con la vista piatta ne ha 2247 (2248 in una corsa di giorno su 1.21.1-neoforge; 2771 con le opzioni predefinite, M4 §16) e la cella del pesante piazzato 600. Di giorno il rosso della cella passa da (146, 22, 15) a (32, 5, 3). Nessun texel delle due maschere conta acceso fino a 0x3C sui tre canali, da 0x3D sì: un colore spento più chiaro, se servisse, può arrivare a 0x3A (0,23, il limite di §12.8);
- **Secondo lettore**: Due correzioni. (1) Le luci del pesante non si contano sotto l'orizzonte: `m4p2_shots.sh:80-81` le conta «nel riquadro della cella (CELL_RECT)», e la cella sta sopra l'orizzonte (`m4p1_shots.sh:27`: «a circa 22 gradi sopra l'orizzonte»; si vede in `acceso-giorno`): contate sotto darebbero zero anche accese. «Sotto l'orizzonte» vale solo per la tuta di oggi (`m4d_shots.sh:168-169`, `SPENTA_RECT`). (2) 2248 non è il valore di giorno di 1.21.1-neoforge, è di una corsa sola (`task-6b-report.md:66`): in quella del Task 9 sulla stessa variante `ok spenta-giorno` ha `accesa-giorno luci=2247`. Il resto è giusto.

### design-17: riga 915, add, giusta

- **Oggi**:
- **Perché**: §13, voce 5 di 18: i valori misurati della visuale, chiesti da task-10b-contesto.md. La sequenza intera è girata finora solo su 1.21.1-neoforge, sulle altre tre una breve con le stesse righe; dopo il Task 9 vale per la sequenza intera ovunque.
- **Prova**: task-8b-report.md:74-83 e :122; tools/client/m4p1_shots.sh (VIEWS="1.0000 0.9250 1.0000")
- **Testo**:   - **la visuale** (§12.7), cioè il fattore che il gioco applica al campo visivo, 1,0000 senza tuta (la riga `View` di `client/AimLog.java`): nel pesante 1,0000 da fermo, camminando e a 0 RE, 1,1500 di corsa; nel telaio di oggi 0,9250 a cella carica e 1,0525 di corsa. Le righe che legge il controllo `visuale` sono `1.0000 0.9250 1.0000` sulle quattro varianti; con il difetto compaiono 0,7750 e 0,5825, i valori di §6.2. I due valori di corsa sono misurati solo su 1.20.1-fabric;
- **Secondo lettore**: Coincide con `m4p1_shots.sh:255-264` e `:438` (`VIEWS="1.0000 0.9250 1.0000"`); i valori con il difetto sono anche in §6.2 (riga 464); 1,1500 e 1,0525 di corsa, misurati su 1.20.1-fabric, sono in `task-8b-report.md:82` e `:122`. La corsa intera del Task 9 su 1.21.1-neoforge dà la stessa riga: `ok visuale: ... 1.0000 0.9250 1.0000`. La bozza della checklist nuova ha gli stessi numeri (`m4p2-pesante-banco-e-stazione.md:51`).

### design-18: riga 915, add, giusta

- **Oggi**:
- **Perché**: §13, voce 6 di 18: la portata da terra, che nessun test in mondo vede. Dopo le corse di fine parte l'ultima frase diventa "Visto sulle quattro varianti".
- **Prova**: tools/client/m4p2_shots.sh:58-70; task-8-report.md:56-68 e :133-135
- **Testo**:   - **smontare da terra** (§12.6), in sopravvivenza, accovacciati e a mano vuota: a 3,0 dai piedi arrivano il busto, un braccio, l'altro, l'elmo e poi la cella; a 1,0 le due gambe, e il telaio vuoto torna oggetto; a 4,235, con un raggio calcolato di 2,980 sui 3,0 della portata, il solo elmo. Visto su 1.21.1-neoforge e su 1.20.1-fabric;
- **Secondo lettore**: Coincide con il passo 8 di `m4p2_shots.sh` (righe 58-70): fascia di mezzo da 3,0, gambe da 1,0, testa da 4,235 con raggio 2,980, ciascun pezzo letto sul server dopo ogni clic. La sequenza intera è uscita con 0 anche nella corsa del Task 9 su 1.21.1-neoforge. L'ultima frase è vera oggi; a corse finite diventa «Visto sulle quattro varianti».

### design-19: riga 915, add, giusta

- **Oggi**:
- **Perché**: §13, voce 7 di 18: chiude i fatti misurati con i tempi. Da completare con le quarantotto corse del Task 9 (dodici sequenze per variante), nel diario di quelle corse; finora su 1.21.1-neoforge, tutte con uscita 0: m3a 587 s, m3b 129, m3c 127, m3c_rules 102, m3c2 105, m3d 268, m4a 190, m4b 219.
- **Prova**: task-8-report.md:58-63; task-6b-report.md:69; task-8b-report.md:76; diario.txt delle corse del Task 9
- **Testo**:   - **i tempi**, a cache calde: `m4p2_shots.sh` 240 s su 1.21.1-neoforge e 237 s su 1.20.1-fabric; `m4d_shots.sh`, che ora fa due esecuzioni, 375 s su 1.21.1-neoforge e 376 s su 1.20.1-forge; `m4p1_shots.sh` 466 s su 1.21.1-neoforge (A 195, B 89, C 155).
- **Secondo lettore**: I numeri sono nelle testate degli script: 240 e 237 s in `m4p2_shots.sh:120-121`, 375 e 376 s in `m4d_shots.sh:115-116`, 466 s (A 195, B 89, C 155) in `m4p1_shots.sh:301-303`. Sono però di una corsa sola: quelle del Task 9 sulla stessa variante danno 247, 380 e 493 s, quindi quando si completa conviene dare l'intervallo delle quattro varianti. Su 1.21.1-neoforge, finita con dodici uscite 0: m3a 587 s, m3b 129, m3c 127, m3c_rules 102, m3c2 105, m3d 268, m4a 190, m4b 219, m4c 456, m4d 380, m4p1 493, m4p2 247.

### design-20: riga 915, add, giusta

- **Oggi**:
- **Perché**: §13, voce 8 di 18: apre le deviazioni con la seconda esecuzione di m4d_shots.sh (Decisione 6 del piano). §6.2 mette lo spento e il riacceso nella sequenza com'è e dà 2771 luci accese; l'area sotto l'orizzonte e il riflesso del vetro in giorno sono ruling dell'esecuzione.
- **Prova**: docs/superpowers/plans/2026-12-24-m4p2-fabbricarlo-e-la-stazione.md (Decisione 6); tools/client/m4d_shots.sh:40-58, :97-116, :165-201 e :260-261; task-6b-report.md:48-71 e :98-117; final-review-rulings.md:22 e :25; docs/superpowers/specs/2026-12-11-exoframe-pesante-design.md:463
- **Testo**: - **Le deviazioni dalla lettera di §6.2**, ciascuna con la sua ragione:
  - la coppia spenta e accesa della tuta di oggi è una seconda esecuzione di `m4d_shots.sh`, la B, con la vista piatta e gli scatti in `<cartella>/spenta`. A 0 RE il gioco stringe la visuale del telaio di oggi (§12.5): nella stessa esecuzione, con gli effetti sul campo visivo accesi, i due scatti sarebbero inquadrati diversamente. Per questo accesa ne ha 2247 e non i 2771 di §6.2. Le luci della coppia si contano sotto l'orizzonte (`SPENTA_RECT` `960x240+0+200`), perché su 1.20.1-forge una riga dell'orizzonte ne dà 25 qualunque cosa faccia la tuta. E il controllo `giorno` vuole in più il riflesso del vetro della visiera (`36545A`, almeno 10 pixel, misurati 30), che i soli pixel chiari non distinguevano dall'elmo attorno;
- **Secondo lettore**: Verificato in `m4d_shots.sh`: esecuzione B con la vista piatta e scatti in `<cartella>/spenta` (40-58), `SPENTA_RECT` e i 25 dell'orizzonte su 1.20.1-forge (168-169), il riflesso `36545A` almeno 10, misurati 30 (57-66 e 182-186; nella corsa del Task 9 «colore=30»). §6.2 (riga 463) mette la prova nella sequenza com'è e dà 2771: la deviazione è vera. §12.5 è il rimando giusto per la visuale a 0 RE (riga 819: 44 gradi). Facoltativo: nello stesso elenco c'è anche lo sguardo sulle luci (design-22), che si stacca da §12.8 e non da §6.2.

### design-21: riga 915, add, giusta, con la modifica del secondo lettore

- **Oggi**:
- **Perché**: §13, voce 9 di 18: §6.2 chiede che cambino solo pixel in CELL_RECT, senza limitare l'area del confronto, e il piano dava 8 secondi. La ragione dei 20 secondi serve a ogni sequenza che confronta scatti di giorno dopo una scatola buia.
- **Prova**: task-8-report.md:106-113; task-6a-report.md:117-121; final-review-rulings.md:23; tools/client/m4p2_shots.sh:40-43 (passo 5) e HEAVY_RECT; docs/superpowers/specs/2026-12-11-exoframe-pesante-design.md:463
- **Testo**:   - `luci-giorno` e `luci-buio` confrontano i due scatti gemelli nell'area del pesante (`400x400+280+100`), non in tutto lo scatto, e `acceso-giorno` si prende 20 secondi dopo la scatola buia: la vignetta del gioco segue la luce del posto dell'1 % a tick, dopo 8 secondi ne resta un quinto, e lo scarto faceva contare 66 pixel della mano oltre ai 600 della cella. Vale per ogni sequenza che confronta due scatti di giorno dopo una scatola buia;
- **Secondo lettore**: §6.2 (riga 463) non dà nessun numero di secondi, quindi «non 8» non è una deviazione dalla sua lettera: 8 è l'attesa degli altri scatti della stessa sequenza (`m4p2_shots.sh:38-42`, «almeno 8 s dopo ogni cambio ... 20 s dopo, acceso-giorno»). Il resto è vero: l'area del confronto è `HEAVY_RECT` (riga 168), i 66 pixel della mano sono in `task-8-report.md:107`.

### design-22: riga 915, add, giusta

- **Oggi**:
- **Perché**: §13, voce 10 di 18: l'esito dello sguardo sulle luci, che §12.8 lasciava aperto e chiedeva su una variante sola.
- **Prova**: task-6a-report.md:51-76; progress.md:95-96; final-review-rulings.md:21; src/main/java/com/toxineren/exoframes/compat/impl/client/SuitRendererImpl.java:236
- **Testo**:   - lo sguardo sulle luci (§12.8): il ridisegno scuro resta, con 0x383838, per i due telai, di giorno e al buio, e il ripiego non è servito. Si sono guardate due varianti, 1.21.1-neoforge e 1.20.1-forge, e non una, perché nella versione di GeckoLib di 1.20.1 il colore passa per un'altra strada. Di giorno la cella e le spie spente sembrano vetro scuro, e accanto alle accese non si confondono; al buio spariscono. Il vetro della visiera, verde scuro anche acceso, da spento è quasi nero: lì la differenza è piccola;
- **Secondo lettore**: `task-6a-report.md` («Lo sguardo») ha due varianti e due telai, di giorno e al buio; §12.8 (riga 854) ne chiedeva una sola; che il vetro, verde scuro, resti scuro anche acceso è già in M4 §16 (riga 727); la strada diversa del colore su 1.20.1 è in `SuitRendererImpl.java:258-265`. Dice per esteso ciò che design-5 riassume alla riga 854.

### design-23: riga 915, add, giusta, con la modifica del secondo lettore

- **Oggi**:
- **Perché**: §13, voce 11 di 18: le deviazioni dei test in mondo. §6.2 (riga 473) dice "al tick dopo" per la tuta indossata, e non ha il caso che prova quanto in basso arriva la ricerca. Il mondo dei test di Forge 1.20.1 è fuori dal design e cambia ciò che i test di quella variante trovano a terra: la nascita delle creature lì resta accesa, ma nel bioma del vuoto non nasce nulla.
- **Prova**: task-3-report.md:73; src/main/java/com/toxineren/exoframes/gametest/HeavyFrameGameTests.java:952-977; src/main/java/com/toxineren/exoframes/gametest/CellGameTests.java:561-567; task-6a-report.md:94-100; task-6b-report.md:18 e :21-31; task-8b-report.md:17-40; build.gradle.kts:118-145 (commit 9caf819 e 1cfced5)
- **Testo**:   - nei test in mondo la ricerca dall'alto ha un caso in più di §6.2: con il riquadro allargato di 0,1 invece che di 0,95 i casi del design passavano tutti, quindi un secondo pesante ha i piedi 0,02 sotto il multiplo di 16, e un telaio di oggi 4,9 sopra quel multiplo si deve rifiutare. La tuta indossata si spegne nel tick stesso in cui la cella si vuota, non in quello dopo. Fuori dal design, il mondo dei test di Forge 1.20.1 ha ora lo stesso terreno delle altre tre varianti, piatto, con il seme 0 e senza strutture, ma con il bioma del vuoto al posto della pianura, perché lì la nascita delle creature resta accesa e nel vuoto non nasce nulla: prima era un mondo normale con il seme a caso, e tre test della tramoggia potevano fallire per degli oggetti trovati a terra. Restano diverse la modalità, sopravvivenza, e la difficoltà, facile.
- **Secondo lettore**: I fatti reggono: `HeavyFrameGameTests.java:952-977`; `CellGameTests.java:561-567` contro §6.2, riga 473 («al tick dopo»); `build.gradle.kts:118-145`. Ma la frase sul mondo dei test si legge come se il bioma del vuoto fosse di tutte e quattro le varianti: è solo di Forge 1.20.1, le altre hanno la pianura (`build.gradle.kts:124-126`: «con il bioma del vuoto al posto della pianura ... Sulle altre tre varianti la nascita delle creature e' spenta; qui resta accesa»). E con design-24 fuori da questo elenco questa è l'ultima voce, quindi chiude con il punto.

### design-24: riga 915, add, giusta, con la modifica del secondo lettore

- **Oggi**:
- **Perché**: §13, voce 12 di 18: la risposta sulla visuale arrivata a parte in corso e che cosa ha cambiato, chiesta da task-10b-contesto.md e dal passo 4 dell'incarico.
- **Prova**: progress.md:134 e :143-148; docs/superpowers/plans/2026-12-24-m4p2-fabbricarlo-e-la-stazione.md (Decisione 23); src/main/java/com/toxineren/exoframes/client/SuitFov.java:44-56; src/main/java/com/toxineren/exoframes/mixin/client/AbstractClientPlayerFovMixin.java:20-26; final-review-rulings.md (Task 8b)
- **Testo**: - **La visuale del pesante** (§12.7) è entrata a parte in corso: la risposta del proprietario alla domanda 12 è del 24/12, con la parte quasi finita, e il lavoro si è fatto prima delle corse sulle quattro varianti, perché cambia ciò che il client disegna. Che cosa ha cambiato: un mixin client comune alle quattro varianti, un sì o no per corporatura in `client/BuildLook` e la regola per cui senza torso la lentezza rimasta non conta, quindi anche uscendo dal telaio di oggi la visuale si riallarga al più due tick prima. Per il resto il telaio di oggi stringe la visuale come prima.
- **Secondo lettore**: I fatti sono giusti (`SuitFov.java:44-56`, `BuildLook.java:27-39`, `AbstractClientPlayerFovMixin.java:20-26`; «al più due tick prima» è in §12.7, riga 844). Il posto no: l'elenco è «Le deviazioni dalla lettera di §6.2», e §6.2 la visuale ce l'ha già (righe 464, 465, 477 e 486), quindi non è una deviazione. Va come voce a sé, subito dopo quell'elenco e prima delle voci chiuse di §11.

### design-25: riga 915, add, giusta, con la modifica del secondo lettore

- **Oggi**:
- **Perché**: §13, voce 13 di 18: le voci di §11 chiuse. Il punto 8 di §7 (riga 516) parla di ciò che mancava fra la 4p-1 e la 4p-2: l'anteprima e le fasce del clic del pesante, ora fatte.
- **Prova**: tools/client/measure_lib.sh:82-128; task-7-report.md; tools/client/m4p1_shots.sh (EDGE_MIN, EDGE_MAX, controllo bordo); task-5b-report.md:29-35 e :62-94; src/main/java/com/toxineren/exoframes/frame/FramePlacement.java:34-41, :64 e :87-90; src/main/java/com/toxineren/exoframes/frame/FrameEntry.java:206 e :446; src/main/java/com/toxineren/exoframes/gametest/HeavyFrameGameTests.java:822, :858, :892, :927 e :1044
- **Testo**: - **Le voci di §11 chiuse**, e con loro il punto 8 di §7:
  - lo scheletro delle sequenze: l'esecuzione, `close` e il verdetto finale stanno una volta sola in `tools/client/measure_lib.sh`, che ha la sua prova (`--selftest`) e serve le sette sequenze da `m3d_shots.sh` a `m4p2_shots.sh`;
  - il riquadro del client in movimento: le due gallerie di `m4p1_shots.sh` sono nella sua esecuzione C, in sopravvivenza; `client/AimLog.java` scrive la riga `Move`, e il controllo `bordo` la legge al bordo dei tappeti della seconda galleria. Il client giusto si ferma a x 23,6000 esatti; il limite è 23,61, e un client più basso del server lo supera;
  - la ricerca dei telai dall'alto: una sola, `FramePlacement.framesTouching`, per il piazzare, l'uscita e il passo fuori;
  - il riquadro della corporatura nel passo fuori: lo prova `steppingOutOfAHeavyInTheAirUsesItsBox`;
  - fra le risposte del proprietario, la ricetta con più materiali e il per 3; e il piazzare dall'oggetto ha i suoi test in mondo, in `HeavyFrameGameTests`.
- **Secondo lettore**: `bordo` legge una galleria sola: «il pesante in piedi contro i tappeti della seconda galleria» (`m4p1_shots.sh:242-254`, `EDGE_START=22.5000,-60.0000,10.5000` alla riga 432; nella corsa del Task 9: «13 righe Move da pos=22.5000,-60.0000,10.5000 ..., x al massimo 23.6000»). Le gallerie sono due, ma sono dell'esecuzione C (riga 83), non di questo controllo. Il resto è verificato: le sequenze che caricano `measure_lib.sh` sono sette (m3d, m4a, m4b, m4c, m4d, m4p1, m4p2), `framesTouching` ha tre chiamanti (`FramePlacement.java:64`, `FrameEntry.java:206` e `:446`), i test ci sono (`HeavyFrameGameTests.java:822`, `:858`, `:892`, `:927`, `:1044`), e §7, punto 8 (riga 516) dice «la 4p-2 lo chiude».

### design-26: riga 915, add, giusta, con la modifica del secondo lettore

- **Oggi**:
- **Perché**: §13, voce 14 di 18: apre l'elenco per le parti dopo. Il ternario del codec della vista è un ruling della revisione finale del codice, che lo vuole in questo elenco.
- **Prova**: src/main/java/com/toxineren/exoframes/station/StationViewCodec.java:59, :145 e :153-157; src/test/java/com/toxineren/exoframes/station/StationViewCodecTest.java:157-179 e :203-205; src/main/java/com/toxineren/exoframes/content/ModEntities.java:62; src/main/java/com/toxineren/exoframes/frame/Placeholders.java:51-52 e :74; src/main/java/com/toxineren/exoframes/client/HeavyReach.java:121-163; final-review-codice.md:60
- **Testo**: - **Per le parti dopo:**
  - **chi aggiunge una terza corporatura.** Restano le voci di §11: i punti dove la corporatura si sceglie con un ternario o con degli `if` (`ModEntities.buildOf`, `Placeholders`, `HeavyReach`) e `readTrusted`, che sul client non prende l'eccezione dell'id sconosciuto. Se ne aggiunge uno: `StationViewCodec` scrive la corporatura con uno switch, che il compilatore fa completare, ma la legge con un ternario su un bit solo (`BUILD_HEAVY`), che a tre corporature non basta. Il suo test di andata e ritorno nomina le due corporature: va fatto girare su `FrameBuild.values()`;
- **Secondo lettore**: I fatti reggono: `StationViewCodec.java:153-158` scrive con uno switch, `:145` legge con un ternario su `BUILD_HEAVY`; i test nominano le due corporature (`StationViewCodecTest.java:157-179` e `:203-205`); in `src/main` non c'è un altro posto nuovo dove la corporatura si sceglie a mano. Da correggere solo l'italiano dell'ultima frase («il suo andata e ritorno»). Apre con la stessa riga della 715 (design-3).

### design-27: riga 915, add, giusta

- **Oggi**:
- **Perché**: §13, voce 15 di 18: ciò che la 4p-3 deve rifare o guardare, con il margine stretto sopra l'elmo, le soglie misurate sul segnaposto e le luci spente della maschera vera, che nessuno ha ancora visto.
- **Prova**: task-1-report.md:11-20; progress.md:109; final-review-codice.md:91; task-6a-report.md:72; docs/superpowers/specs/2026-12-11-exoframe-pesante-design.md:232-248 e :351-357; docs/memoria/LEGGIMI.md:35
- **Testo**:   - **la 4p-3, l'arte del pesante**, che non aspetta più nulla: il sì alle anteprime c'è dal 18/12 (§3.12; gli occhi rossi si mostrano in un'anteprima prima che la grafica entri) e il pacchetto è tornato (§4.6). Le voci di §11 per lei restano tutte (le facce sullo stesso piano, le due strisce della testa, gli scatti del pugno, `ARM_RECT`, il pixel isolato). In più: rifà il cancello dell'anteprima, perché sopra l'elmo ci sono solo 3 righe dello schermo e basta un modello poco più alto del segnaposto per toccare il bordo (ripiego, 20 pixel per blocco, §5.5); rimisura `PREVIEW_RECT`, `PREVIEW_MIN` e `ROT_MIN` di `m4p2_shots.sh` insieme alle soglie di `m4p1_shots.sh`; riguarda il colore spento sulla maschera vera. Il segnaposto ha accesa solo la cella: il vetro della visiera, le spie e gli occhi rossi del pesante nessuno li ha mai visti spenti. Si guardano accesi e spenti, di fronte e all'altezza della visiera, di giorno e al buio, e si rifà il conto dei texel che la misura `luci` conta ancora accesi;
- **Secondo lettore**: Il sì e gli occhi rossi sono in §3.12 (righe 236-240), il pacchetto tornato in §4.6 (riga 351), le voci della 4p-3 in §11 alle righe 711 e 723-726, il ripiego a 20 in §5.5 (riga 414), le soglie da rifare in §6.3 (riga 498). Che nel segnaposto di acceso ci sia solo la cella lo dice anche la checklist nuova (`m4p2-pesante-banco-e-stazione.md:23`).

### design-28: riga 915, add, giusta, con la modifica del secondo lettore

- **Oggi**:
- **Perché**: §13, voce 16 di 18: ciò che serve a M5 (livelli e strati del renderer) e alla 4b-2 (le copie della vista della tuta con i colori in prova).
- **Prova**: src/main/java/com/toxineren/exoframes/core/frame/FrameRules.java:47, :115 e :258-263; src/main/java/com/toxineren/exoframes/compat/impl/client/SuitRendererImpl.java:255-257; src/main/java/com/toxineren/exoframes/compat/client/SuitView.java:39-46 e :64; src/main/java/com/toxineren/exoframes/client/StationLayout.java:421-429; docs/superpowers/specs/2026-12-11-exoframe-pesante-design.md:750 e :856
- **Testo**:   - **M5 e la 4b-2.** Per M5: i livelli sopra il Rottame non danno punti in più a un pesante intero, già al massimo di 30 (§12.1); si sentono solo con dei pezzi rotti o che mancano, o con un `heavy.protectionMultiplier` sotto 2,0, perché a 2,0 sei pezzi Rottame danno già 30. E uno strato nuovo del renderer va prima di `GlowLayer`, che resta l'ultimo anche quando ridisegna le luci spente (M4 §16, decisione 1, e §18). Per la 4b-2: una copia della vista della tuta, per esempio con i colori in prova, deve tenere corporatura e luci, come fa `SuitView.withBuild`; `new SuitView(pieces)` è il telaio di oggi, acceso (§12.8);
- **Secondo lettore**: Con «più basso» la frase è falsa proprio per il valore più basso di cui si parla, il per 2: «sei pezzi Rottame danno gli stessi 30» (design, riga 751), perché i punti sono il minimo fra 30 e la somma per il moltiplicatore, e la somma di sei pezzi Rottame è 15 (`FrameRules.java:41`, `:47`, `:258-263`; la riduzione a cella vuota viene dopo il tetto, `:115`, e non cambia nulla). Su un pesante intero un livello più alto si sente solo sotto 2,0. Il resto è giusto (`SuitRendererImpl.java:221-223`, `SuitView.java:38-46`).

### design-29: riga 915, add, giusta, con la modifica del secondo lettore

- **Oggi**:
- **Perché**: §13, voce 17 di 18: le questioni aperte e chi le deve prendere. Se il proprietario risponde sui secchi o sulla protezione prima che §13 entri, le due frasi si aggiornano. L'ultima frase riguarda chi torna a un jar di prima con la config nuova.
- **Prova**: docs/superpowers/specs/2026-12-11-exoframe-pesante-design.md:722, :731, :751 e :844-846; progress.md:118; final-review-rulings.md:7; docs/test-in-gioco/m3c-giocarci.md:477 (domanda 7); src/main/java/com/toxineren/exoframes/client/BuildLook.java:36-39; tools/client/m4p1_shots.sh (VIEWS); src/main/java/com/toxineren/exoframes/configfile/ConfigFile.java:41 e :44 (uguale su main); final-review-codice.md:95
- **Testo**:   - **ciò che resta aperto, e di chi è.** Il lampo allo scambio dei torsi (§11): nessuna parte l'ha in carico, e un rimedio sta solo nel client. Secchi, barche, ninfee e bottiglie con il pesante su 1.20.1-fabric (§11): chiesto al proprietario il 22/12 e di nuovo il 24/12, perché il rimedio vuole un mixin in più; senza risposta. La protezione per 2 al posto del per 3 (§12.1): chiesta al proprietario il 24/12, senza risposta; se la preferisce cambia solo `heavy.protectionMultiplier`, a 2,0. La visuale che la lentezza stringe ancora nel telaio di oggi (§12.7): la domanda è la 7 di `docs/test-in-gioco/m3c-giocarci.md`; per toglierla cambiano il sì o no del telaio di oggi in `client/BuildLook`, i suoi JUnit e la premessa del controllo `visuale` (0,9250). La telecamera più lontana: lo spike 6, in una parte dopo (domanda 9). La fonte del modello: prima della pubblicazione (domanda 10). E da sapere, oltre a §2.7: un jar di prima ignora la sezione `heavy` della config, senza riscrivere il file, quindi lì il pesante torna ai valori del telaio di oggi;
- **Secondo lettore**: La domanda sui secchi non è nata il 24/12: `docs/memoria/LEGGIMI.md:34` la chiama «la domanda del 22/12 ancora aperta», e il 24/12 è stata rifatta nel resoconto (`progress.md:118`: «Domande fatte: la stretta della visuale (domanda 12), protezione per 3 o per 2, i secchi su Fabric 1.20.1»). Per la stessa riga la protezione è stata chiesta, non solo detta. Il resto è giusto (`BuildLook.java:36-39`; `ConfigFile.java:41` e `:44`; domande 9 e 10 in §3.12, righe 246-247). Da riguardare quando si scrive, se il proprietario ha risposto.

### design-30: riga 915, add, giusta, con la modifica del secondo lettore

- **Oggi**:
- **Perché**: §13, voce 18 di 18, l'ultima: i limiti delle sequenze, che chi le riapre deve sapere. La checklist della 4p-2 (docs/test-in-gioco/m4p2-pesante-banco-e-stazione.md) non è ancora nel repository a 96ee249: prima di mettere la frase si controlla che guardi davvero l'ordine nella scheda e le quattro viste delle luci spente.
- **Prova**: task-8b-report.md:80-88 e :118-126; task-8b-revisione.md:40; progress.md:165-172, :192 e :196; docs/superpowers/plans/2026-12-24-m4p2-fabbricarlo-e-la-stazione.md (Decisioni 17 e 18); task-6a-report.md:128; final-review-codice.md:89-96
- **Testo**:   - **ciò che le sequenze non vedono**, per chi le riapre o scrive una checklist. `visuale` esce dal pesante una volta sola, e senza la regola del torso assente il salto si vedeva in 2 uscite su 8: può non vederlo tornare, e la scelta in `client/SuitFov.java` non ha un JUnit suo. `anteprima` dice che la vista è cambiata a ogni trascinamento, non di quanti gradi: i gradi per pixel li prova `StationLayoutTest`. La ricetta è provata dopo il lingotto di rame, non prima: che prima non ci sia lo prova il test in mondo `aCopperIngotUnlocksEveryRecipe`. Le luci spente viste di fronte le mostrano i primi scatti di `m3b_shots.sh`, sul telaio di oggi piazzato e di giorno, ma nessun controllo le misura; sulla tuta indossata vista di fronte, nell'inventario, nell'anteprima della stazione e nel braccio in prima persona le guarda solo la checklist della 4p-2, e così l'ordine nella scheda creativa. Un telaio riletto dal disco è nudo e acceso fino al suo primo tick, com'era già per i pezzi. Le cartelle di scatti di `m4p1_shots.sh` fatte prima della 4p-2 danno `KO` a `bordo` e `visuale` in "solo controlli", perché non hanno le righe `Move` e `View`.
- **Secondo lettore**: Tre aggiunte. (1) «Li guarda solo la checklist» non è vero per le luci spente viste di fronte: i primi scatti di `m3b_shots.sh` mostrano il telaio di oggi piazzato, senza cella, di fronte e di giorno (design, riga 478: «nei primi scatti è spento: nessun controllo lo misura»; visto nella corsa del Task 9 su 1.21.1-neoforge). (2) Che prima del lingotto la ricetta non ci sia lo prova già il test in mondo (`DataGameTests.java:203-206`, la premessa). (3) I gradi per pixel li prova `StationLayoutTest.java:231` (`dragTurnsOneAndAHalfDegreesPerPixel`). Le 2 uscite su 8 sono in `task-8b-report.md:81`. La checklist nuova guarda davvero l'ordine nella scheda (passo 6) e le viste delle luci spente (passi 20-22); le sue righe 63 e 232 dicono che il telaio di oggi piazzato e spento nel cloud non si è mai guardato: ora sì, di fronte e di giorno. «Non ha un JUnit suo» è vero oggi (`SuitFovTest` prova solo `withoutSuit`): se `src/` cambia ancora e si aggiunge la prova, la frase si toglie.


## docs/test-in-gioco/m3b-entrare-e-uscire.md (4)

### tuta-4: riga 116, note_on_top, giusta, con la modifica del secondo lettore

- **Oggi**: Prendi gli oggetti dalla scheda creativa passando un momento in creativa (`/gamemode creative`, poi `/gamemode survival`), o con `/give @s redstone_exoframes:exoframe` e simili.
- **Perché**: Parte 4 di 4 della nota nuova dopo la riga 46. Nella scheda creativa ora ci sono due telai uno accanto all'altro, Exoframe e Heavy Exoframe: chi prende il secondo non trova quello che dicono i passi (alto circa tre blocchi, soffitto di due blocchi, fasce del clic del passo 20). La checklist del pesante nominata nel testo ha il nome che le dà il piano (Task 10a); a HEAD il file non c'è ancora.
- **Prova**: src/main/java/com/toxineren/exoframes/content/ModCreativeTabs.java:32 (EXOFRAME, poi HEAVY_EXOFRAME); src/main/resources/assets/redstone_exoframes/lang/en_us.json:2-3; content/ExoframeItem.java (il pesante è un ExoframeItem che piazza la sua corporatura); prove del Task 2, scheda-e-suggerimenti.png.
- **Testo**: (4) L'oggetto "Telaio" di questa checklist è **Exoframe**, il primo della scheda creativa; **Heavy Exoframe**, accanto, è il telaio pesante, alto quasi cinque blocchi, e ha le sue checklist (`m4p1-pesante-dentro-e-fuori.md` e `m4p2-pesante-banco-e-stazione.md`).
- **Secondo lettore**: Le checklist del pesante sono due: la nota della 4p-1 in testa allo stesso file (riga 46) manda già a `m4p1-pesante-dentro-e-fuori.md`, e quella nuova dice di sé che dentro e fuori, la grandezza, il braccio e la portata li prova l'altra (`m4p2-pesante-banco-e-stazione.md:9`). Con «la sua checklist» al singolare le due note si contraddicono. Stessa correzione in tuta-5.

### tuta-1: riga 118, note_on_top, giusta, con la modifica del secondo lettore

- **Oggi**: Il telaio nudo compare in piedi su quel blocco, rivolto verso di te, alto circa tre blocchi; l'oggetto lascia la mano. Riferimento: `m3b-screenshot/1.21.1-neoforge-piazzato.png`.
- **Perché**: Parte 1 di 4 della nota nuova, che va dopo la riga 46 (l'ultima nota in testa); le parti 1-4 si uniscono in un solo paragrafo. Il telaio appena posato non ha la cella: con i jar nuovi le sue luci sono spente, mentre lo scatto di riferimento le mostra accese. Il piano dice che questo scatto non si rifà, quindi serve la nota.
- **Prova**: src/main/java/com/toxineren/exoframes/compat/SuitSummary.java:57-58 (accese solo con una cella non vuota); compat/impl/client/SuitRendererImpl.java:236 e 255-257; gametest/CellGameTests.java:515 (placedFrameLightsFollowTheCell). Corse del Task 9, 1.21.1-neoforge/m3b/01-piazzato.png contro il riferimento: le cinque spie passano da circa (155,26,17) a circa (34,6,4), e fuori dal loro riquadro non cambia nessun pixel oltre la soglia 40. La cella disegnata fa parte dell'osso frameBody, che si disegna sempre. Primo e secondo oggetto della scheda: content/ModCreativeTabs.java:32.
- **Testo**: > **Con i jar della parte 4p-2 e di dopo** (quelli del branch `m4p2-banco` o di `main` dopo l'unione) i passi restano come sono, e vale quanto segue. Per capire quali jar hai: nella scheda creativa "Redstone Exoframes" il secondo oggetto è **Heavy Exoframe**. Le luci del telaio seguono la cella: senza cella, o con la cella a 0 RE, le spie rosse e la cella dietro le sbarre della schiena (il modello la disegna sempre, anche quando nel telaio non c'è) sono di un rosso molto scuro, e il vetro della visiera è quasi nero; con almeno 1 RE sono accesi come prima. (1) Passo 8: il telaio appena posato non ha la cella, quindi le cinque spie davanti (una in testa, due sulle clavicole, una su ogni avambraccio) sono scure; lo scatto `1.21.1-neoforge-piazzato.png` è di prima e le mostra accese. Non è un errore, e il resto dello scatto vale.
- **Secondo lettore**: Verificato sugli scatti: in `1.21.1-neoforge-piazzato.png` le cinque spie davanti sono accese, nella corsa del Task 9 (`m3b/01-piazzato.png`) le stesse cinque sono di un rosso scurissimo e il resto è uguale; la regola è in `SuitSummary.java:57-58`. Il passo 8 è la riga 118. Da cambiare solo la fine: «Il resto dello scatto vale, e non è un errore» si legge come se l'errore potesse essere il resto dello scatto.

### tuta-2: riga 121, note_on_top, giusta

- **Oggi**: il braccio compare da quel lato. Riferimento: `m3b-screenshot/1.20.1-forge-braccio-destro.png`.
- **Perché**: Parte 2 di 4 della nota nuova dopo la riga 46. Al passo 11 il telaio ha l'elmo e un braccio ma non ancora la cella (arriva al passo 13): le luci sono spente, e lo scatto di riferimento le mostra accese. Neanche questo scatto si rifà.
- **Prova**: Corse del Task 9, 1.21.1-neoforge/m3b/03-braccio-destro.png contro m3b-screenshot/1.20.1-forge-braccio-destro.png: spie delle clavicole e dell'avambraccio a destra nell'immagine da (156,26,17) a (34,6,4), vetro della visiera da (17,32,38) a (4,7,8). Codice: compat/SuitSummary.java:57-58, compat/impl/client/SuitRendererImpl.java:255-257.
- **Testo**: (2) Passo 11, per la stessa ragione: le due spie sulle clavicole e quella dell'avambraccio sinistro del telaio (a destra per chi guarda) sono scure, e il vetro della visiera è quasi nero; lo scatto `1.20.1-forge-braccio-destro.png` è di prima e li mostra accesi.
- **Secondo lettore**: Verificato sugli scatti: in `1.20.1-forge-braccio-destro.png` sono accese le due spie sulle clavicole e quella dell'avambraccio sinistro, e il vetro è verde-azzurro; nella corsa del Task 9 (`m3b/03-braccio-destro.png`) le tre spie sono scure e il vetro è quasi nero. L'elmo e il braccio coprono le altre due. Al passo 11 (riga 121) la cella non c'è ancora: entra al passo 13 (riga 123).

### tuta-3: riga 123, note_on_top, giusta

- **Oggi**: Cella di redstone (dalla scheda creativa) in mano, clic destro: la cella entra (da fuori non si vede) e lascia la mano.
- **Perché**: Parte 3 di 4 della nota nuova dopo la riga 46. "Da fuori non si vede" è falso con i jar nuovi: quando entra una cella carica le luci del telaio si accendono, e quando esce si spengono. Lo stesso dice la riga 53 ("Con una **Cella di redstone** carica in mano la cella si inserisce (non si vede da fuori)."): la nota copre tutte e due.
- **Prova**: gametest/CellGameTests.java:515-545 (placedFrameLightsFollowTheCell: accese con la cella, spente quando si toglie, accese quando torna, spente con una vuota). Corse del Task 9, 1.21.1-neoforge/m3b/04-armato.png: subito dopo la cella le spie tornano a (156,26,18) e la visiera a (18,32,38). Da dietro: prove del Task 6a, oggi-dietro-giorno-spento.png e oggi-dietro-giorno-acceso.png.
- **Testo**: (3) Passo 13, e la voce "Armarlo a mano" di "Cosa c'è da vedere": che la cella carica è entrata si vede da fuori, perché le luci del telaio si accendono (le spie, il vetro della visiera e, da dietro, la cella fra le sbarre). Al passo 20 succede il contrario: quando esce la cella si spengono.
- **Secondo lettore**: Le righe 53 («non si vede da fuori») e 123 («da fuori non si vede») con i jar nuovi sono false: `CellGameTests.java:515-545` prova che le luci seguono la cella messa e tolta. Al passo 20 (riga 130) la cella esce per ultima, quando non ci sono più pezzi, e lì le luci si spengono.


## docs/test-in-gioco/m3c-giocarci.md (8)

### tuta-5: riga 7, note_on_top, giusta, con la modifica del secondo lettore

- **Oggi**: Per capire quali jar hai: con quelli nuovi la scheda creativa "Redstone Exoframes" ha in fondo il **Caricatore di celle**.
- **Perché**: Parte 1 di 7 della nota nuova, che va dopo la riga 89 (l'ultima nota in testa); le parti 1-7 si uniscono in un solo paragrafo. Il Caricatore di celle non è più in fondo alla scheda: dopo di lui ci sono la Stazione e il Repair Kit, e accanto a Exoframe c'è Heavy Exoframe. Serve anche dire che i numeri della checklist sono quelli di Exoframe, perché il pesante consuma, protegge e rallenta tre volte tanto. A HEAD la checklist del pesante nominata nel testo non c'è ancora: il nome è quello del piano (Task 10a).
- **Prova**: src/main/java/com/toxineren/exoframes/content/ModCreativeTabs.java:32-38 (dieci oggetti, nell'ordine); prove del Task 2, scheda-e-suggerimenti.png, sulle quattro varianti. Numeri di oggi invariati: gametest/CellGameTests.java:564-578 (armatura 15 e velocità -0,15 con la cella carica, armatura 8 a 0 RE); core/config/ExoframesConfig.java:161-165 (i moltiplicatori sono solo del pesante).
- **Testo**: > **Con i jar della parte 4p-2 e di dopo** (quelli del branch `m4p2-banco` o di `main` dopo l'unione) i passi restano come sono, e vale quanto segue. (1) Per capire quali jar hai: nella scheda creativa "Redstone Exoframes" il secondo oggetto è **Heavy Exoframe**, il telaio pesante. Il Caricatore di celle (Cell Charger) non è più in fondo, come dice l'introduzione: dopo di lui ci sono Maintenance Station e Repair Kit, e gli oggetti sono dieci. L'oggetto "Telaio" di questa checklist è sempre **Exoframe**, il primo: i numeri di consumi, protezione e velocità scritti qui sono i suoi e non cambiano; il pesante ha le sue checklist (`m4p1-pesante-dentro-e-fuori.md` e `m4p2-pesante-banco-e-stazione.md`).
- **Secondo lettore**: L'ordine e il numero degli oggetti sono giusti (`ModCreativeTabs.java:32-38`: dieci, con Maintenance Station e Repair Kit dopo Cell Charger). Da correggere solo la fine, come in tuta-4: le checklist del pesante sono due, e la riga 89 di questo stesso file nomina già `m4p1-pesante-dentro-e-fuori.md`.

### tuta-11: riga 168, note_on_top, giusta

- **Oggi**: - **La riparazione dei pezzi**: un pezzo consumato o rotto resta così (arriva con la stazione, milestone 4).
- **Perché**: Parte 7 di 7 della nota nuova dopo la riga 89. La frase, nella sezione "Cosa non c'è ancora", è falsa con i jar di oggi. Il vuoto non viene da questa parte ma dalla 4b-1, e nessuna nota già in testa al file lo dice: è una riga in più da mettere nella stessa nota, se chi coordina la vuole.
- **Prova**: src/main/resources/assets/redstone_exoframes/lang/en_us.json:139-140 ("Repairs part of the most damaged piece", "Right-click inside the exoframe or on a placed one"); tools/gen_data.py:63 (la ricetta del kit); checklist docs/test-in-gioco/m4b1-riparare.md.
- **Testo**: (7) In "Cosa non c'è ancora" la voce "La riparazione dei pezzi" non vale più, già dai jar della parte 4b-1: un pezzo montato si ripara con il Repair Kit o alla Maintenance Station (checklist `m4b1-riparare.md`).
- **Secondo lettore**: La riga 168 dà ancora per mancante la riparazione, e nessuna delle note in testa (righe 9-89) lo corregge; dalla 4b-1 ci sono il Repair Kit e la riparazione alla stazione (`m4b1-riparare.md`). Il vuoto viene da una parte di prima, ma la nota dice il vero e sta bene in questa.

### tuta-12: riga 192, replace, giusta, con la modifica del secondo lettore

- **Oggi**: | Nessun "moved wrongly" nel log del server (client e server d'accordo sul movimento) | sì |
- **Perché**: La parentesi è falsa: il gioco scrive "moved wrongly" solo quando lo scarto in orizzontale fra la posizione mandata dal client e quella calcolata dal server supera 0,25 blocchi in un tick. La sua assenza non prova che i due siano d'accordo. È la voce del Task 7 in task-10b-contesto.md; script e README degli scatti lo dicono già giusto.
- **Prova**: tools/client/m3c_shots.sh:41-46 (il commento di testa) e 136-144 (il controllo: "uno scarto di oltre un quarto di blocco in un tick"); tools/client/README.md:108 ("La sua assenza non prova che client e server siano d'accordo sul movimento").
- **Testo**: | Nessun "moved wrongly" nel log del server (nessuno scarto in orizzontale di oltre un quarto di blocco, in un tick, fra la posizione mandata dal client e quella del server; non prova che i due siano d'accordo sul movimento, perché la tuta cammina a 0,18 blocchi per tick e corre a 0,24, sotto quella soglia) | sì |
- **Secondo lettore**: Il giudizio è giusto: la riga del gioco non prova l'accordo (`tools/client/m3c_shots.sh:43-47`, `tools/client/README.md:108`). Ma manca «in orizzontale», che lì c'è: il gioco confronta la posizione solo in orizzontale (anche design, riga 718), quindi uno scarto in altezza non la fa scrivere. Il testo qui sotto lo aggiunge e tiene la parentesi, come la riga di oggi della tabella.

### tuta-7: riga 268, note_on_top, giusta

- **Oggi**: Ora la tuta: cammina molto piano (a meno di un terzo della velocità di prima); non scatta; il campo visivo si stringe parecchio (come con la lentezza); la barra dell'armatura sopra la salute si dimezza; salta ancora, e i salti non costano nulla (la carica resta 0, non va sotto).
- **Perché**: Parte 3 di 7 della nota nuova dopo la riga 89. Manca un effetto che ora si vede: a 0 RE la tuta spegne le luci. Riguarda il passo 26 e gli altri in cui la carica arriva a 0 (28, 29 e 43, dove anche il telaio lasciato con V resta spento). Con l'energia bassa (passi 24, 25 e 30) le luci restano accese, e va detto perché non sembri un errore.
- **Prova**: src/main/java/com/toxineren/exoframes/compat/SuitSummary.java:45-58 (accese anche sotto la soglia dell'energia bassa); compat/impl/client/SuitRendererImpl.java:236 e 255-257; gametest/CellGameTests.java:553 (wornTorsoLightsFollowTheCell: accese con 1 RE, spente al tick in cui la cella arriva a 0, accese al tick dopo il cambio di cella); prove del Task 6a, oggi-fronte-giorno-spento.png e oggi-dietro-giorno-spento.png (0 RE); design exoframe pesante §12.8.
- **Testo**: (3) Le luci della tuta e del telaio seguono la cella: con almeno 1 RE sono accese come prima, anche con l'energia bassa (passi 24, 25 e 30); a 0 RE, o senza cella, si spengono: le spie rosse e la cella dietro le sbarre della schiena diventano di un rosso molto scuro, il vetro della visiera quasi nero. Ai passi 26, 28, 29 e 43, con la carica a 0 RE, la tuta ha quindi le luci spente (si vede con F5), e così il telaio lasciato con V; si riaccendono appena la carica torna sopra 0.
- **Secondo lettore**: La regola è «cella presente e non vuota» (`SuitSummary.java:57-58`): accese anche sotto il 10 %, spente a 0 RE. I passi 24, 25 e 30 hanno la carica sopra 0; `/exoframe debug energy 0` compare solo nei passi 26, 28, 29 e 43 (righe 268, 270, 271 e 295). Che la tuta indossata si spenga e si riaccenda lo prova `CellGameTests.java:553-594`.

### tuta-8: riga 273, note_on_top, giusta

- **Oggi**: Scambiala con quella del telaio (clic con la cella in mano) e prova a entrare a mano vuota: "Il telaio ha bisogno di una cella carica (le celle si caricano nel caricatore)".
- **Perché**: Parte 4 di 7 della nota nuova dopo la riga 89. In questi passi il telaio piazzato è senza cella o ha una cella vuota: con i jar nuovi si vede con le luci spente, e il testo non lo dice. Vale anche per i passi 10, 65, 78, 79 e 104. Chi conosce i jar di prima lo segnerebbe come errore.
- **Prova**: gametest/CellGameTests.java:515-545 (placedFrameLightsFollowTheCell: spente senza cella e con una cella vuota); command/ExoframeCommand.java:458-468 (debug place bare non mette la cella, scrap mette una cella carica); compat/SuitSummary.java:57-58; design exoframe pesante §12.8 ("un telaio appena posato dall'oggetto è spento finché non riceve una cella carica").
- **Testo**: (4) Ha le luci spente anche un telaio piazzato senza cella o con una cella vuota: quello appena posato (passi 10, 79 e 104), quello di `/exoframe debug place bare` (passo 65), quello con la cella vuota (passi 31 e 78). Si accendono quando ci entra una cella carica. Non è un errore.
- **Secondo lettore**: `place bare` non mette la cella: `insertCell` sta solo nel ramo `scrap` (`ExoframeCommand.java:458-468`). Gli altri passi nominati hanno davvero un telaio senza cella (10, 79 e 104: righe 244, 396 e 444) o con la cella vuota (31 e 78: righe 273 e 395).

### tuta-9: riga 367, note_on_top, giusta

- **Oggi**: Dopo il primo avvio il file c'è, scritto in JSON indentato, con le sezioni `"energy"`, `"damage"`, `"pieces"`, `"tiers"`, `"modules"`, `"frame"`, `"world"`, `"server"`;
- **Perché**: Parte 5 di 7 della nota nuova dopo la riga 89. L'elenco delle sezioni non è più completo: ci sono anche "station" (della milestone 4) e "heavy" (di questa parte). Gli altri valori citati nel passo non cambiano.
- **Prova**: src/main/java/com/toxineren/exoframes/core/config/ExoframesConfig.java:16-25 (l'ordine delle dieci sezioni), 141-145 (Station), 161-165 (Heavy: tre moltiplicatori a 3.0); il file scritto dal gioco nelle corse del Task 9 su 1.21.1-neoforge ha queste dieci sezioni in quest'ordine.
- **Testo**: (5) Passo 66: le sezioni del file sono dieci: dopo `"server"` ci sono `"station"` (la stazione e la riparazione) e `"heavy"` (i tre moltiplicatori del telaio pesante, ciascuno `3.0`).
- **Secondo lettore**: `ExoframesConfig.java:16-25` ha dieci sezioni, con `station` e `heavy` dopo `server`; i tre moltiplicatori valgono 3.0 (`:161-165`), e il file nuovo si scrive in quest'ordine (`ConfigFile.java:97-107`). Un file scritto da un jar di prima non si riscrive e non avrebbe le due sezioni, ma qui non capita: il passo 2 (riga 218) lo fa cancellare, quindi il passo 66 parte da un file nuovo.

### tuta-6: riga 393, note_on_top, giusta

- **Oggi**: Riapri il ricettario del banco: ora ci sono le **sette** ricette: Telaio, Elmo, Torso, Braccio e Gamba Rottame nella scheda con l'ascia e la spada, Cella di redstone e Caricatore di celle nella scheda con la polvere di redstone (o cercale per nome).
- **Perché**: Parte 2 di 7 della nota nuova dopo la riga 89. Con il primo lingotto di rame si sbloccano dieci ricette, non sette. Lo stesso numero sta alla riga 107 ("Le sette ricette si sbloccano da sole nel ricettario") e alla riga 456 ("76 (il ricettario con le sette ricette)"): la nota le copre tutte e tre. Le sette forme della tabella e i conti dei materiali restano giusti.
- **Prova**: tools/gen_data.py:53-64 (RECIPES: dieci voci; heavy_exoframe e repair_kit in "equipment", station in "misc"); i JSON in src/main/resources-mc1.20.1/data/redstone_exoframes/recipes/ e src/main/resources-mc1.21.1/data/redstone_exoframes/recipe/; gametest/DataGameTests.java:186 e 201 (everyRecipeHasItsUnlockAdvancement, aCopperIngotUnlocksEveryRecipe). Icone delle schede: javap di net.minecraft.client.RecipeBookCategories su 1.20.1 e 1.21.1 (CRAFTING_MISC: secchio di lava e mela; CRAFTING_EQUIPMENT: ascia e spada).
- **Testo**: (2) Passo 76, la voce "Ricette" di "Cosa c'è da vedere" e lo screenshot chiesto in "Cosa riportare": le ricette che si sbloccano con il primo lingotto di rame sono **dieci**, non sette. Oltre alle sette scritte lì ci sono **Heavy Exoframe** e **Repair Kit** nella scheda con l'ascia e la spada, e **Maintenance Station** nella scheda con il secchio di lava e la mela; cercando `exoframe` compare anche Heavy Exoframe. Le sette forme della tabella e i conti dei materiali non cambiano: i passi 77 e 102 si fanno come sono scritti.
- **Secondo lettore**: Le ricette sono dieci, con le categorie di `DataGameTests.java:53-63`: `heavy_exoframe` e `repair_kit` in `equipment` (ascia e spada), `station` in `misc` (secchio di lava e mela); tutte si sbloccano con il primo lingotto di rame (`:197-215`). La nota copre le tre righe che dicono sette (107, 393 e 456). Le sette forme della tabella (righe 111-117) e i conti dei passi 77 e 102 non cambiano.

### tuta-10: riga 477, note_on_top, giusta

- **Oggi**: 7. **Il campo visivo si stringe** con la tuta, molto a energia esaurita (passo 26), come fa il gioco con la lentezza. Dà fastidio?
- **Perché**: Parte 6 di 7 della nota nuova dopo la riga 89. La domanda resta aperta solo per il telaio di oggi: nel pesante la lentezza della tuta non stringe più la visuale. Senza la nota chi risponde non sa di quale telaio si parla.
- **Prova**: src/main/java/com/toxineren/exoframes/client/BuildLook.java:36-39 (STANDARD: slownessNarrowsView vero) e 49-50 (HEAVY: falso); client/SuitFov.java:44-56; mixin/client/AbstractClientPlayerFovMixin.java; design exoframe pesante §12.7 (righe 840-846); misure del Task 8b: pesante 1,0000 anche a 0 RE, telaio di oggi 0,9250 con la cella carica.
- **Testo**: (6) Domanda 7: resta aperta solo per il telaio di oggi (Exoframe), che stringe il campo visivo come dice il passo 26. Dentro il telaio pesante (Heavy Exoframe) la lentezza della tuta non lo stringe più, nemmeno a energia esaurita: lo ha chiesto il proprietario (design exoframe pesante §12.7).
- **Secondo lettore**: La domanda 7 (riga 477) è sul campo visivo che si stringe: nel pesante non succede più (design §12.7, riga 842, risposta del 24/12), nel telaio di oggi sì (`BuildLook.java:36-39`; nella corsa del Task 9 `visuale` dà 1.0000 nel pesante, anche a 0 RE, e 0.9250 nel telaio di oggi).


## docs/test-in-gioco/m4a-stazione.md (5)

### stazione-1: riga 78, note_on_top, giusta

- **Oggi**:
- **Perché**: Manca la nota della 4p-2: è l'apertura della nota nuova, da mettere dopo la riga 78 (la nota della 4p-1), preceduta da una riga vuota; le quattro voci che seguono in questo elenco vanno sotto di lei, in quest'ordine. Al passo 9 (riga 201) "Dalla scheda creativa "Redstone Exoframes" prendi un **Telaio**" ora ha due telai fra cui scegliere: con il pesante non tornano "alto circa tre blocchi", lo spazio da lasciare libero (riga 86), che per il pesante è di cinque blocchi, né gli scatti di riferimento. La checklist nominata la scrive il Task 10a e a HEAD non c'è ancora: il nome è quello del design.
- **Prova**: src/main/java/com/toxineren/exoframes/content/ModCreativeTabs.java:32 (Exoframe e subito dopo Heavy Exoframe); src/main/resources/assets/redstone_exoframes/lang/en_us.json:2-3; docs/superpowers/specs/2026-12-11-exoframe-pesante-design.md:481 (nome della checklist) e 912 (cinque blocchi liberi)
- **Testo**: > **Con i jar della parte 4p-2 e di dopo** (quelli del branch `m4p2-banco` o di `main` dopo l'unione) i passi restano come sono, salvo i materiali del passo 3, e vale quanto segue. Per capire quali jar hai: nella scheda creativa "Redstone Exoframes", subito dopo "Exoframe", c'è "Heavy Exoframe", l'exoframe pesante. Dove un passo dice Telaio prendi "Exoframe", il primo oggetto della scheda: la stazione lavora anche sul pesante, ma quelle prove stanno nella sua checklist, `m4p2-pesante-banco-e-stazione.md`.
>
- **Secondo lettore**: La forma è quella delle note già in testa (righe 68-78), il secondo oggetto della scheda è giusto (`ModCreativeTabs.java:32`), e il rimando regge: la checklist nuova ha la stazione con il pesante ai passi 10 e 11 (`m4p2-pesante-banco-e-stazione.md:145-155`). Il file per ora è una bozza: va committato con questa nota, o prima.

### stazione-2: riga 85, note_on_top, giusta

- **Oggi**: - **La ricetta.** Al banco da lavoro, una stazione per ricetta: in alto tre lingotti di rame; in mezzo lingotto di ferro, banco da lavoro, lingotto di ferro; in basso lingotto di ferro, polvere di redstone, lingotto di ferro (`CCC` / `ITI` / `IrI`: tre lingotti di rame, quattro di ferro, un banco da lavoro, una polvere di redstone).
- **Perché**: La ricetta della stazione è cambiata: al centro un'incudine e in basso al centro un blocco di redstone. La forma vecchia non fabbrica più nulla. Lo sblocco (il primo lingotto di rame) è lo stesso. Voce della nota nuova dopo la riga 78.
- **Prova**: src/main/resources-mc1.20.1/data/redstone_exoframes/recipes/station.json:3-21; src/main/resources-mc1.21.1/data/redstone_exoframes/recipe/station.json:3-21; src/main/java/com/toxineren/exoframes/gametest/DataGameTests.java:62 (forma) e 174-178 (incudine scheggiata, danneggiata e ricetta di prima: nulla); docs/superpowers/specs/2026-12-11-exoframe-pesante-design.md:858 e 871
- **Testo**: > - **La ricetta della stazione.** Al banco da lavoro, una stazione per ricetta: in alto tre lingotti di rame; in mezzo lingotto di ferro, incudine, lingotto di ferro; in basso lingotto di ferro, blocco di redstone, lingotto di ferro (`CCC` / `IAI` / `IRI`: tre lingotti di rame, quattro di ferro, un'incudine, un blocco di redstone). Vale al posto di quella scritta in "Cosa c'è da vedere". L'incudine dev'essere intera: con una scheggiata o una danneggiata non esce nulla. La ricetta compare ancora nel libro con il primo lingotto di rame.
- **Secondo lettore**: Forma e prove negative (incudine scheggiata, danneggiata, ricetta di prima) sono in `DataGameTests.java:62` e `:174-178`, lo sblocco con il lingotto di rame in `:197-215`. È lo stesso testo di stazione-7.

### stazione-3: riga 179, note_on_top, giusta

- **Oggi**: Poi `/give @s minecraft:copper_ingot 2` (con il primo fanno tre), `/give @s minecraft:iron_ingot 4`, `/give @s minecraft:redstone`. Riapri il banco e metti nella griglia: in alto i tre lingotti di rame; in mezzo lingotto di ferro, banco da lavoro, lingotto di ferro; in basso lingotto di ferro, polvere di redstone, lingotto di ferro (oppure clic sulla ricetta nel libro, che li mette da sé).
- **Perché**: I `/give` del passo 3 danno i materiali della ricetta di prima: con i jar nuovi dalla griglia non esce la stazione, e la ricetta nel libro resta su fondo rosso. Servono un'incudine e un blocco di redstone; il secondo banco da lavoro (`/give @s minecraft:crafting_table 2`) non serve più. Voce della nota nuova dopo la riga 78.
- **Prova**: src/main/resources-mc1.20.1/data/redstone_exoframes/recipes/station.json:3-21; src/main/resources-mc1.21.1/data/redstone_exoframes/recipe/station.json:3-21; src/main/java/com/toxineren/exoframes/gametest/DataGameTests.java:177-178
- **Testo**: > - **Passo 3.** Basta un banco da lavoro, quello da posare (`/give @s minecraft:crafting_table`). Al posto di `/give @s minecraft:redstone` scrivi `/give @s minecraft:anvil` e `/give @s minecraft:redstone_block`; i lingotti restano tre di rame e quattro di ferro. Nella griglia l'incudine va al centro, dove il passo dice banco da lavoro, e il blocco di redstone in basso al centro, dove dice polvere di redstone. Con i materiali scritti nel passo non esce nessuna stazione.
- **Secondo lettore**: Con i materiali scritti nel passo 3 (riga 179) non esce più nulla: lo prova `DataGameTests.java:177-178` (banco da lavoro e polvere di redstone). Servono un'incudine e un blocco di redstone, e il secondo banco da lavoro non serve. È lo stesso testo di stazione-8.

### stazione-4: riga 231, note_on_top, giusta

- **Oggi**: L'anteprima mostra il telaio nudo.
- **Perché**: Con i jar nuovi le luci dei telai sono spente senza cella o a 0 RE, anche nell'anteprima della stazione. La persona vede spenti il telaio appena posato (righe 202, 204, 208, 255, 260), l'anteprima quando smonta la cella (231) e finché non rimonta quella carica (239-243), e può scambiarlo per un errore. Gli scatti di riferimento restano validi: la sequenza li fa con una cella carica. Il telaio piazzato di oggi e l'anteprima a luci spente non sono stati visti nel client: li provano il codice e i test. Voce della nota nuova dopo la riga 78.
- **Prova**: src/main/java/com/toxineren/exoframes/compat/SuitSummary.java:57-58; src/main/java/com/toxineren/exoframes/client/StationLayout.java:427; src/main/java/com/toxineren/exoframes/gametest/CellGameTests.java:515 (placedFrameLightsFollowTheCell, nelle due corporature); src/test/java/com/toxineren/exoframes/client/StationLayoutTest.java:283-295; tools/client/m4a_shots.sh:33 e 300 (scatti con cella carica); docs/superpowers/specs/2026-12-11-exoframe-pesante-design.md:848-850; colori: task-6a-report.md e task-6a-prove/scatti-1.21.1-neoforge/oggi-*-giorno-spento.png
- **Testo**: > - **Le luci della tuta.** La cella sulla schiena, le spie e il vetro della visiera sono accesi solo se nel telaio c'è una cella con almeno 1 RE, nel mondo e nell'anteprima della stazione; senza cella o a 0 RE sono spenti: la cella e le spie di un rosso molto scuro, il vetro quasi nero. Quindi un telaio appena posato dall'oggetto (passi 9, 22 e 23) è spento; al passo 9 lo è anche nell'anteprima, e si accende quando ci entra la cella carica; al passo 15 le luci si spengono quando smonti la cella; al passo 16 la tuta resta spenta finché non monti la cella carica, si spegne con quella scarica ("0 / 10000 RE") e si riaccende quando rimetti la carica. Non è un errore. Gli scatti di riferimento sono con una cella carica, e non cambiano.
- **Secondo lettore**: L'anteprima prende le luci dalla cella della vista (`StationLayout.java:427`, `StationLayoutTest.java:283-295`), il mondo da `SuitSummary.java:57-58`. I passi 9, 15, 16, 22 e 23 controllati uno per uno (righe 202-208, 231, 239-243, 255 e 259). Negli scatti di riferimento con la tuta la cella è montata (il suo posto ha il bordo rosso, anche in `smontato`). Vicina a stazione-9, ma i passi sono altri.

### stazione-5: riga 290, note_on_top, giusta

- **Oggi**: 7. **La ricetta della stazione** (passo 3): oggi `CCC` / `ITI` / `IrI`, cioè tre lingotti di rame, quattro di ferro, un banco da lavoro e una polvere di redstone, sbloccata dal primo lingotto di rame come le altre ricette della mod. Ti va bene, o la vuoi più cara, più economica o con altri materiali?
- **Perché**: La domanda descrive come "oggi" una ricetta che non c'è più, e il proprietario ha già risposto ("più complicato", poi "Ricette ok"). Hanno già una risposta in M4 §9 anche la 5, la 11 e quella sui messaggi della stazione (la 14), ma nessuna cambia con questi jar, quindi non hanno una voce. Voce della nota nuova dopo la riga 78.
- **Prova**: docs/superpowers/specs/2026-11-19-m4-stazione-design.md:524 (domanda 7, risposta del 18/12); 522, 528 e 531 per la 5, la 11 e la 14
- **Testo**: > - **La domanda 7 è chiusa.** Il 18 dicembre 2026 il proprietario ha scelto una ricetta più complicata: è quella scritta qui sopra, e la domanda non si fa più.
- **Secondo lettore**: M4 §9, domanda 7 (`2026-11-19-m4-stazione-design.md:524`): «Risposta del proprietario (18 dicembre 2026): "più complicato"», e la proposta `CCC` / `IAI` / `IRI` è «confermata dal proprietario il 18/12 ("Ricette ok")».


## docs/test-in-gioco/m4a1-banco.md (5)

### stazione-6: riga 63, note_on_top, giusta

- **Oggi**:
- **Perché**: Manca la nota della 4p-2: è l'apertura della nota nuova, da mettere dopo la riga 63 (la nota della 4p-1), preceduta da una riga vuota; le quattro voci di questo file che seguono vanno sotto di lei, in quest'ordine. La riga 17 dice già che con i jar dalla 4a-2 in poi si segue m4a-stazione.md, ma il piano vuole la nota anche qui. Ai passi 9 (riga 166) e 15 (riga 181) il Telaio si prende dalla scheda creativa, dove ora i telai sono due.
- **Prova**: src/main/java/com/toxineren/exoframes/content/ModCreativeTabs.java:32; docs/test-in-gioco/m4a1-banco.md:17; .superpowers/sdd/2026-12-24-m4p2-fabbricarlo-e-la-stazione/task-10b-brief.md:210
- **Testo**: > **Con i jar della parte 4p-2 e di dopo** (quelli del branch `m4p2-banco` o di `main` dopo l'unione) i passi restano come sono, salvo i materiali del passo 3, e vale quanto segue (con questi jar si segue `m4a-stazione.md`, come dice la nota della parte 4a-2 qui sopra). Nella scheda creativa, subito dopo "Exoframe", c'è ora "Heavy Exoframe", l'exoframe pesante: dove un passo dice Telaio prendi "Exoframe", il primo oggetto della scheda.
>
- **Secondo lettore**: La riga 17 dice già che con i jar di dopo si segue `m4a-stazione.md`: la nota lo ripete e dà il segno per riconoscere i due telai nella scheda (`ModCreativeTabs.java:32`). Serve ai passi 9 e 15 (righe 166 e 181), dove il Telaio si prende dalla scheda creativa.

### stazione-7: riga 70, note_on_top, giusta, con la modifica del secondo lettore

- **Oggi**: - **La ricetta.** Al banco da lavoro, una stazione per ricetta: in alto tre lingotti di rame; in mezzo lingotto di ferro, banco da lavoro, lingotto di ferro; in basso lingotto di ferro, polvere di redstone, lingotto di ferro (`CCC` / `ITI` / `IrI`: tre lingotti di rame, quattro di ferro, un banco da lavoro, una polvere di redstone).
- **Perché**: La ricetta della stazione è cambiata (incudine al centro, blocco di redstone in basso al centro); la forma vecchia non fabbrica più nulla. Voce della nota nuova dopo la riga 63, uguale a quella di m4a-stazione.md.
- **Prova**: src/main/resources-mc1.20.1/data/redstone_exoframes/recipes/station.json:3-21; src/main/resources-mc1.21.1/data/redstone_exoframes/recipe/station.json:3-21; src/main/java/com/toxineren/exoframes/gametest/DataGameTests.java:62 e 174-178; docs/superpowers/specs/2026-12-11-exoframe-pesante-design.md:858 e 871
- **Testo**: > - **La ricetta della stazione.** Al banco da lavoro, una stazione per ricetta: in alto tre lingotti di rame; in mezzo lingotto di ferro, incudine, lingotto di ferro; in basso lingotto di ferro, blocco di redstone, lingotto di ferro (`CCC` / `IAI` / `IRI`: tre lingotti di rame, quattro di ferro, un'incudine, un blocco di redstone). Vale al posto di quella scritta in "Cosa c'è da vedere". L'incudine dev'essere intera: con una scheggiata o una danneggiata non esce nulla. La ricetta compare ancora nel libro con il primo lingotto di rame. La domanda 1 in fondo, sulla ricetta della stazione, è chiusa: il proprietario ha scelto questa il 18 dicembre 2026.
- **Secondo lettore**: È lo stesso testo di stazione-2, ed è giusto. Manca però la gemella di stazione-5: anche qui in fondo c'è la domanda sulla ricetta della stazione (riga 214, domanda 1: «oggi `CCC` / `ITI` / `IrI` ... Ti va bene»), e nessuna voce la chiude, benché il proprietario abbia risposto (`2026-11-19-m4-stazione-design.md:524`). Basta una frase in coda.

### stazione-8: riga 144, note_on_top, giusta

- **Oggi**: Poi `/give @s minecraft:copper_ingot 2` (con il primo fanno tre), `/give @s minecraft:iron_ingot 4`, `/give @s minecraft:redstone`. Riapri il banco e metti nella griglia: in alto i tre lingotti di rame; in mezzo lingotto di ferro, banco da lavoro, lingotto di ferro; in basso lingotto di ferro, polvere di redstone, lingotto di ferro (oppure clic sulla ricetta nel libro, che li mette da sé).
- **Perché**: I `/give` del passo 3 danno i materiali della ricetta di prima: con i jar nuovi non esce nessuna stazione. Voce della nota nuova dopo la riga 63, uguale a quella di m4a-stazione.md.
- **Prova**: src/main/resources-mc1.20.1/data/redstone_exoframes/recipes/station.json:3-21; src/main/resources-mc1.21.1/data/redstone_exoframes/recipe/station.json:3-21; src/main/java/com/toxineren/exoframes/gametest/DataGameTests.java:177-178
- **Testo**: > - **Passo 3.** Basta un banco da lavoro, quello da posare (`/give @s minecraft:crafting_table`). Al posto di `/give @s minecraft:redstone` scrivi `/give @s minecraft:anvil` e `/give @s minecraft:redstone_block`; i lingotti restano tre di rame e quattro di ferro. Nella griglia l'incudine va al centro, dove il passo dice banco da lavoro, e il blocco di redstone in basso al centro, dove dice polvere di redstone. Con i materiali scritti nel passo non esce nessuna stazione.
- **Secondo lettore**: È lo stesso testo di stazione-3, e vale anche qui: il passo 3 (riga 144) chiede banco da lavoro e polvere di redstone, che non danno più la stazione (`DataGameTests.java:177-178`).

### stazione-9: riga 181, note_on_top, giusta

- **Oggi**: la schermata **si apre**, con tutti i posti e la cella scuri con il bordo grigio, "Elmo: vuoto" ("Helmet: empty") al centro e nell'anteprima il telaio nudo.
- **Perché**: Con i jar nuovi il telaio nudo senza cella ha le luci spente, nel mondo (riga 166, passo 9) e nell'anteprima (riga 181, passo 15). Gli scatti di riferimento restano validi, perché hanno una cella carica. Voce della nota nuova dopo la riga 63.
- **Prova**: src/main/java/com/toxineren/exoframes/compat/SuitSummary.java:57-58; src/main/java/com/toxineren/exoframes/client/StationLayout.java:427; src/main/java/com/toxineren/exoframes/gametest/CellGameTests.java:515; docs/superpowers/specs/2026-12-11-exoframe-pesante-design.md:848-850
- **Testo**: > - **Le luci della tuta.** La cella sulla schiena, le spie e il vetro della visiera sono accesi solo se nel telaio c'è una cella con almeno 1 RE. Quindi ai passi 9 e 15 il telaio nudo appena posato è spento, con la cella e le spie di un rosso molto scuro (al passo 15 anche nell'anteprima); al passo 9 si accende quando ci entra la cella carica. Non è un errore. Gli scatti di riferimento sono con una cella carica, e non cambiano.
- **Secondo lettore**: Al passo 9 (riga 166) e al passo 15 (righe 180-183) i telai sono posati dall'oggetto, senza cella, quindi spenti (`SuitSummary.java:57-58`), anche nell'anteprima (`StationLayout.java:427`); al passo 9 la cella carica entra subito dopo. Negli scatti di riferimento con la tuta il posto della cella ha il bordo rosso, cioè la cella c'è. Vicina a stazione-4, ma i passi sono altri.

### stazione-10: riga 214, note_on_top, giusta, con la modifica del secondo lettore

- **Oggi**: 1. **La ricetta della stazione** (passo 3): oggi `CCC` / `ITI` / `IrI`, cioè tre lingotti di rame, quattro di ferro, un banco da lavoro e una polvere di redstone, sbloccata dal primo lingotto di rame come le altre ricette della mod. Ti va bene, o la vuoi più cara, più economica o con altri materiali?
- **Perché**: Il proprietario ha già risposto, e la ricetta che la domanda chiama di oggi non c'è più. In questo file la domanda ha il numero 1. Voce della nota nuova dopo la riga 63.
- **Prova**: docs/superpowers/specs/2026-11-19-m4-stazione-design.md:524 (domanda 7, risposta del 18/12)
- **Testo**: > - **La domanda 1 è chiusa.** Il 18 dicembre 2026 il proprietario ha scelto una ricetta più complicata, quella di questi jar (`CCC` / `IAI` / `IRI`, con un'incudine intera al centro e un blocco di redstone sotto): la domanda non si fa più.
- **Secondo lettore**: Il fatto è vero: design M4:524, risposta del 18 dicembre 2026 "più complicato", poi "Ricette ok", con `CCC` / `IAI` / `IRI` e solo l'incudine intera. Ma "quella scritta qui sopra" regge solo se nella stessa nota c'è prima la voce del passo 3 con la ricetta; alla riga 70 del documento, più sotto, c'è ancora quella vecchia. Meglio un testo che si regge da solo.


## docs/test-in-gioco/m4b1-riparare.md (1)

### stazione-11: riga 48, note_on_top, giusta

- **Oggi**: - **Le animazioni** della tuta (parte 4e), **i moduli** (milestone 5) e **l'exoframe pesante**.
- **Perché**: In "Cosa non c'è ancora" l'exoframe pesante non vale più: con i jar nuovi si fabbrica, sta nella scheda creativa e si ripara alla stazione e con il kit. È l'unica frase falsa del file; i 25 passi, la ricetta del kit e il suo posto in fondo alla scheda restano veri. Il file non è nominato nel piano del Task 10b. La nota va dopo la riga 13 (la nota della 4p-1), preceduta da una riga vuota.
- **Prova**: src/main/java/com/toxineren/exoframes/content/ModCreativeTabs.java:32 e 38; src/main/resources-mc1.20.1/data/redstone_exoframes/recipes/heavy_exoframe.json:21; src/main/resources-mc1.21.1/data/redstone_exoframes/recipe/heavy_exoframe.json:21; src/main/java/com/toxineren/exoframes/gametest/StationActionGameTests.java:751-785 (heavyIsFittedAndRepairedAtTheStation); docs/superpowers/specs/2026-12-11-exoframe-pesante-design.md:211
- **Testo**: > **Con i jar della parte 4p-2 e di dopo** (quelli del branch `m4p2-banco` o di `main` dopo l'unione) i passi restano come sono, e vale quanto segue. In "Cosa non c'è ancora" l'exoframe pesante non vale più: c'è l'oggetto "Heavy Exoframe", subito dopo "Exoframe" nella scheda creativa, si fabbrica al banco da fabbricazione (la ricetta si sblocca con il primo lingotto di rame, come le altre), e i suoi pezzi si riparano alla stazione e con il kit come quelli del telaio di oggi. La sua checklist è `m4p2-pesante-banco-e-stazione.md`; i passi di questa si fanno con il telaio di oggi.
- **Secondo lettore**: La riga 48 mette l'exoframe pesante fra ciò che non c'è. Ora c'è l'oggetto (ModCreativeTabs.java:32), la ricetta, sbloccata dal lingotto di rame come le altre, e la riparazione alla stazione (`heavyIsFittedAndRepairedAtTheStation`). Per il kit lo dice il codice: RepairKitItem.java:94-166 non guarda la corporatura; un test con il kit su un pesante non c'è. La checklist citata esiste, ancora in bozza. Il posto e la forma sono quelli delle note di quel file.


## docs/test-in-gioco/m4c-hud.md (2)

### stazione-13: riga 70, note_on_top, giusta

- **Oggi**: - **Le azioni della stazione di manutenzione** (parti 4a-2 e 4b): la stazione si apre e mostra il telaio come nella parte 4a-1, ma montare, smontare, riparare e verniciare non ci sono ancora.
- **Perché**: Con i jar nuovi è falsa, ma lo era già da prima di questa parte (montare e smontare dalla 4a-2, riparare dalla 4b-1), e nessuna nota del file la corregge. Se la nota della 4p-2 si scrive, la frase va in fondo alla stessa nota (dopo la riga 46), con la voce del passo 9.
- **Prova**: src/main/java/com/toxineren/exoframes/gametest/StationActionGameTests.java:751-785 (montare, riparare e smontare alla stazione); docs/test-in-gioco/m4b1-riparare.md:15-24
- **Testo**: In "Cosa non c'è ancora" la voce sulle azioni della stazione vale ormai solo per verniciare: montare e smontare ci sono dalla parte 4a-2, riparare dalla 4b-1.
- **Secondo lettore**: La riga 70 dice che montare, smontare, riparare e verniciare "non ci sono ancora", e nessuna nota in testa la corregge. Montare e smontare ci sono dalla 4a-2, riparare dalla 4b-1 (m4b1-riparare.md:7); verniciare arriva con la 4b-2 (m4b1-riparare.md:46). Dice la stessa cosa di stazione-24, che è in m4d-grafica.md.

### stazione-12: riga 148, note_on_top, giusta

- **Oggi**: - con la **cella carica** in mano (premi 3), clic destro sul telaio: la cella entra (da fuori non si vede);
- **Perché**: Con i jar nuovi il telaio posato dall'oggetto è spento, e quando ci entra una cella carica le sue luci si accendono: da fuori si vede. È l'unico passo del file toccato: percentuali, consumo (8 e 20 RE al secondo), sagoma e scatti di riferimento restano veri. Il file non è nominato nel piano del Task 10b. La nota va dopo la riga 46 (la nota della 4p-1), preceduta da una riga vuota.
- **Prova**: src/main/java/com/toxineren/exoframes/compat/SuitSummary.java:57-58; src/main/java/com/toxineren/exoframes/gametest/CellGameTests.java:515 (placedFrameLightsFollowTheCell: spente senza cella, accese con la cella rimessa); docs/superpowers/specs/2026-12-11-exoframe-pesante-design.md:850
- **Testo**: > **Con i jar della parte 4p-2 e di dopo** (quelli del branch `m4p2-banco` o di `main` dopo l'unione) i passi restano come sono, e vale quanto segue. Le luci della tuta (la cella sulla schiena, le spie, il vetro della visiera) sono accese solo se nel telaio c'è una cella con almeno 1 RE. Al passo 9 il telaio appena posato, senza cella, è quindi spento, e quando ci entra la cella carica da fuori si vede: le luci si accendono (la frase "da fuori non si vede" non vale più). L'HUD non cambia.
- **Secondo lettore**: La riga 148 dice "la cella entra (da fuori non si vede)". Ora le luci si accendono con la cella (SuitSummary.java:57-58; `placedFrameLightsFollowTheCell`, CellGameTests.java:515, sulle due corporature), e il telaio nudo, rivolto verso chi lo posa, ha spie davanti: testa, spalle, avambracci (m4d-grafica.md:32). Sul telaio di oggi piazzato l'accensione l'ha vista solo il test in mondo, non il client. La regola è la stessa di stazione-14, in un altro file.


## docs/test-in-gioco/m4d-grafica.md (11)

### stazione-14: riga 26, note_on_top, giusta, con la modifica del secondo lettore

- **Oggi**:
- **Perché**: Manca la nota della 4p-2: è l'apertura della nota nuova, da mettere dopo la riga 26 (la nota della 4p-1), preceduta da una riga vuota; le voci di questo file che seguono vanno sotto di lei, in quest'ordine. La riga 30 ("la tuta ha le luci accese ... anche al buio e di notte") e tutta la checklist danno per scontato che le luci siano sempre accese. Con i comandi di debug che danno la cella carica i passi 2, 3, 4, 7, 9 e 11-17 restano veri, anche nel mondo `telai-4d` salvato con i jar di prima; cambiano 5, 6, 8 e due scene del 10. Le luci spente si sono viste nel client sulla tuta indossata; nell'inventario, nell'anteprima e nel braccio le provano il codice e i test.
- **Prova**: docs/superpowers/specs/2026-12-11-exoframe-pesante-design.md:848-850; src/main/java/com/toxineren/exoframes/compat/SuitSummary.java:57-58; src/main/java/com/toxineren/exoframes/compat/impl/client/SuitRendererImpl.java:236 e 255-257; src/main/java/com/toxineren/exoframes/frame/DebugWear.java:114 (wear: sempre una cella carica); src/main/java/com/toxineren/exoframes/command/ExoframeCommand.java:460-468 (place: la cella solo con scrap); task-6a-report.md e task-6a-prove/
- **Testo**: > **Con i jar della parte 4p-2 e di dopo** (quelli del branch `m4p2-banco` o di `main` dopo l'unione) i passi restano come sono, e vale quanto segue. **Le luci si spengono senza energia** (design exoframe pesante §12.8): la cella, le spie e il vetro della visiera sono accesi solo se nel telaio c'è una cella con almeno 1 RE. Senza cella o a 0 RE sono spenti, di giorno e al buio: la cella e le spie sono di un rosso molto scuro, che al buio non si vede, e il vetro è quasi nero. Vale in ogni disegno della tuta: indossata, piazzata, nell'inventario, nell'anteprima della stazione e nel braccio in prima persona (a luci spente, nel client del cloud si sono guardati solo la tuta di oggi indossata e il pesante piazzato: gli altri disegni li prova `m4p2-pesante-banco-e-stazione.md`). Sotto il 10 % della carica restano accese. `/exoframe debug wear bare`, `/exoframe debug wear scrap` e `/exoframe debug place scrap` danno sempre una cella carica, quindi le loro luci sono accese come scritto nei passi; `/exoframe debug place bare` non dà la cella, e il suo telaio è spento.
>
- **Secondo lettore**: La regola è giusta: SuitSummary.java:57-58, SuitRendererImpl.java:236 e 255-257, `wear` e `place scrap` con la cella carica (DebugWear.java:114, ExoframeCommand.java:467), `place bare` senza. Ma promette per ogni disegno una cosa che nel client si è vista solo sulla tuta di oggi indossata e sul pesante piazzato: task-6a-report:128 e task-6b-report:96 danno per non provati l'inventario, l'anteprima, il braccio e il telaio di oggi piazzato. La checklist nuova li chiede ai passi 21 e 22: va detto. stazione-15, 16 e 17 ne ripetono dei pezzi, ma correggono altre righe.

### stazione-17: riga 33, note_on_top, giusta

- **Oggi**: Nell'inventario e nell'anteprima della stazione la tuta è già disegnata a luce piena: lì le luci hanno la luce del resto della tuta, e la seconda passata ridisegna gli stessi colori.
- **Perché**: A luci spente la seconda passata non ridisegna gli stessi colori: usa la luce del posto e un colore scuro, quindi anche lì la cella, le spie e il vetro sono scuri. Per lo stesso motivo la riga 30 ("la seconda volta solo cella, spie e vetro, a luce piena") e la riga 32 (le spie rosse del telaio nudo) valgono con una cella carica. Provato dal codice e da un test, non visto nel client. Voce della nota nuova dopo la riga 26.
- **Prova**: src/main/java/com/toxineren/exoframes/compat/impl/client/SuitRendererImpl.java:236 e 255-257; src/main/java/com/toxineren/exoframes/client/StationLayout.java:427; src/test/java/com/toxineren/exoframes/client/StationLayoutTest.java:283-295; docs/superpowers/specs/2026-12-11-exoframe-pesante-design.md:852
- **Testo**: > - **Il telaio nudo, l'inventario e l'anteprima della stazione.** Le spie rosse del telaio nudo si vedono accese solo con una cella carica. A luci spente la seconda passata c'è lo stesso, ma disegna la cella, le spie e il vetro scuri e con la luce del posto, non a luce piena: sono quindi scuri anche nell'inventario e nell'anteprima della stazione, dove la frase "la seconda passata ridisegna gli stessi colori" vale solo a luci accese.
- **Secondo lettore**: SuitRendererImpl.java:255-257: accese, piena luce e colore normale; spente, la luce del posto e il colore scuro, nella stessa passata. Quindi le righe 32 e 33 ("la seconda passata ridisegna gli stessi colori") valgono solo a luci accese. Per l'inventario e l'anteprima è una deduzione dal codice, che nel client nessuno ha guardato (task-6a-report:128). Lo dice la frase che aggiungo a stazione-14; se quella non entra, va messa in fondo a questa voce.

### stazione-15: riga 34, note_on_top, giusta

- **Oggi**: - **Sempre accese**, anche sul telaio nudo, senza cella e con la cella a 0 RE (domanda 13).
- **Perché**: È il contrario di ciò che fanno i jar nuovi. Voce della nota nuova dopo la riga 26.
- **Prova**: src/main/java/com/toxineren/exoframes/compat/SuitSummary.java:57-58; src/main/java/com/toxineren/exoframes/gametest/CellGameTests.java:515 e 553; docs/superpowers/specs/2026-12-11-exoframe-pesante-design.md:850
- **Testo**: > - **"Sempre accese"** (in "Cosa c'è da vedere") non vale più: sono accese con almeno 1 RE nella cella, spente senza cella e a 0 RE.
- **Secondo lettore**: La riga 34 dice "Sempre accese, anche sul telaio nudo, senza cella e con la cella a 0 RE": con questi jar è falsa (SuitSummary.java:57-58). Ripete la regola di stazione-14, ma indica la voce che non vale più, come fanno le altre note.

### stazione-16: riga 40, note_on_top, giusta, con la modifica del secondo lettore

- **Oggi**: - **Di giorno non cambia nulla di visibile:** alla luce del sole le luci erano già chiare.
- **Perché**: Vale solo per le luci accese: a luci spente anche di giorno la cella e le spie si vedono molto più scure, perché la seconda passata le ridisegna con un colore scuro. Voce della nota nuova dopo la riga 26.
- **Prova**: src/main/java/com/toxineren/exoframes/compat/impl/client/SuitRendererImpl.java:236 e 255-257; .superpowers/sdd/2026-12-24-m4p2-fabbricarlo-e-la-stazione/task-6a-prove/scatti-1.21.1-neoforge/oggi-dietro-giorno-spento.png accanto a oggi-dietro-giorno-acceso.png
- **Testo**: > - **"Di giorno non cambia nulla di visibile"** vale per le luci accese. Spente si riconoscono anche di giorno dalla cella e dalle spie, che sono di un rosso molto scuro, non più rosso vivo; il vetro, scuro anche acceso, di giorno cambia poco (diventa quasi nero): si guarda meglio al buio.
- **Secondo lettore**: Per la cella e le spie è vero: di giorno la cella passa da rosso vivo a rosso scurissimo (task-6a-report:71 e 74). Per il vetro no: "la differenza c'è ma è piccola, perché è scuro anche acceso" (task-6a-report:74), e il confronto dei due scatti di fronte di giorno lo conferma. Anche la checklist nuova dice che di giorno il vetro spento e quello acceso si somigliano, e di guardarlo di notte. Scritto così, il testo fa cercare di giorno un segno che quasi non si vede.

### stazione-24: riga 44, note_on_top, giusta

- **Oggi**: - **Riparare e verniciare** (parte 4b): la riparazione, il kit da campo, la verniciatura e i preset nella stazione.
- **Perché**: Con i jar nuovi riparare alla stazione e con il kit c'è: la voce è falsa a metà, ma lo era già dalla 4b-1, non per questa parte, e nessuna nota del file la corregge. Voce della nota nuova dopo la riga 26, l'ultima.
- **Prova**: docs/test-in-gioco/m4b1-riparare.md:15-24 e 32; src/main/java/com/toxineren/exoframes/content/ModCreativeTabs.java:38 (il kit nella scheda)
- **Testo**: > - **"Riparare e verniciare"**, in "Cosa non c'è ancora", vale ormai solo per verniciare e per i preset dei colori: riparare alla stazione e con il kit c'è dalla parte 4b-1 (`m4b1-riparare.md`).
- **Secondo lettore**: La riga 44 mette la riparazione e il kit fra ciò che non c'è. Ci sono dalla 4b-1 (m4b1-riparare.md:7), mentre verniciatura e preset arrivano con la 4b-2 (m4b1-riparare.md:46). È la stessa correzione di stazione-13, che è in m4c-hud.md.

### stazione-23: riga 55, note_on_top, giusta

- **Oggi**: Nove controlli fatti da uno script sugli scatti, che contano i pixel rosso lampada (le luci rosse) e i pixel chiari:
- **Perché**: La sezione è datata 4 dicembre, quindi da sola è storia; ma lo script ora ha undici controlli in due esecuzioni, e la nota della 4b-1 in m4a-stazione.md ha già una voce di questo tipo. Finora gli undici controlli sono passati su 1.21.1-neoforge e 1.20.1-forge; le due Fabric escono dalle corse del Task 9: guardare il suo rapporto prima di scrivere "sulle quattro varianti". Voce della nota nuova dopo la riga 26, facoltativa.
- **Prova**: tools/client/m4d_shots.sh:1-110 (le esecuzioni A e B e i controlli); .superpowers/sdd/2026-12-24-m4p2-fabbricarlo-e-la-stazione/task-6b-report.md:16 e 61-69
- **Testo**: > - **"Già verificato".** Con questi jar `m4d_shots.sh` ha undici controlli in due esecuzioni del client: i nove di prima (`giorno` guarda anche il vetro della visiera, di fronte) e, nella seconda, `spenta-giorno` e `spenta-buio`: a 0 RE la tuta indossata, vista da dietro, non ha nessuna luce, di giorno e al buio, e con la cella carica le luci ci sono.
- **Secondo lettore**: La testata di `m4d_shots.sh` dice proprio questo: due esecuzioni (40-48), `giorno` anche sul vetro di fronte (59-66), `spenta-giorno` e `spenta-buio` viste solo da dietro (97-101, 112-113); le righe `verdict` sono undici. È facoltativa: la riga 55 racconta la corsa del 4 dicembre, con nove controlli, e come storia resta vera; chi fa la checklist sul PC non lancia la sequenza. Se si vuole la nota corta, è la prima voce da togliere.

### stazione-18: riga 136, note_on_top, giusta

- **Oggi**: Poi `/exoframe debug energy 0`: in chat "Carica della cella portata a 0 RE" ("Cell charge set to 0 RE"), e le spie restano **accese** (domanda 13). `/exoframe debug energy 10000`.
- **Perché**: Il risultato atteso è rovesciato: a 0 RE le spie si spengono. La prima metà del passo e lo scatto del telaio nudo al buio restano validi, perché `/exoframe debug wear bare` dà una cella carica. Voce della nota nuova dopo la riga 26.
- **Prova**: src/main/java/com/toxineren/exoframes/gametest/CellGameTests.java:553 (wornTorsoLightsFollowTheCell: spente a 0 RE, accese con la cella carica); src/main/java/com/toxineren/exoframes/frame/DebugWear.java:114; task-6a-prove/scatti-1.21.1-neoforge/oggi-fronte-buio-spento.png
- **Testo**: > - **Passo 5.** Dopo `/exoframe debug energy 0` le spie del telaio nudo si **spengono** (al buio non si vedono più); dopo `/exoframe debug energy 10000` si riaccendono.
- **Secondo lettore**: La riga 136 dice che dopo `/exoframe debug energy 0` "le spie restano accese (domanda 13)": ora si spengono. `wornTorsoLightsFollowTheCell` (CellGameTests.java:553) prova spegnere e riaccendere sulla tuta indossata, e negli scatti al buio del Task 6a le luci spente non si vedono. La cella del telaio nudo c'è, perché `wear bare` la mette (DebugWear.java:114).

### stazione-19: riga 137, note_on_top, giusta

- **Oggi**: alla sinistra del primo c'è un telaio nudo, con le sue spie **accese** anche senza cella (domanda 13).
- **Perché**: `/exoframe debug place bare` non mette la cella: con i jar nuovi quel telaio è spento, e in una stanza a luce 0 quasi non si vede. Il telaio armato, e il suo scatto di riferimento, restano come scritto. Voce della nota nuova dopo la riga 26.
- **Prova**: src/main/java/com/toxineren/exoframes/command/ExoframeCommand.java:460-468; src/main/java/com/toxineren/exoframes/compat/SuitSummary.java:57-58; src/main/java/com/toxineren/exoframes/gametest/CellGameTests.java:515
- **Testo**: > - **Passo 6.** Il telaio nudo alla sinistra del primo non ha la cella, quindi le sue spie sono **spente**: al buio se ne vede al più la sagoma scura. Il telaio armato ha le luci accese, come scritto e come nello scatto.
- **Secondo lettore**: La riga 137 chiude con "un telaio nudo, con le sue spie accese anche senza cella (domanda 13)". `place bare` non mette la cella (ExoframeCommand.java:460-468), quindi è spento; `place scrap` la mette carica, quindi il telaio armato resta come nello scatto.

### stazione-20: riga 144, note_on_top, giusta

- **Oggi**: (da dietro: in primo piano la schiena della tuta, con la cella accesa; i due telai stanno dietro la tuta e da qui non si vedono, al più spunta in alto a sinistra, sopra la spalla della tuta, la piccola spia rossa in cima al telaio nudo) e poi F5 due volte (di nuovo la prima persona: i due telai davanti a te, con le loro luci accese, come al passo 6, il telaio nudo a sinistra).
- **Perché**: Il telaio nudo del passo 6 è senza cella, quindi spento: niente spia rossa sopra la spalla e niente luci sue nella vista in prima persona. Per lo stesso motivo sono sbagliate per lui, più avanti nello stesso passo, "le luci della tuta e dei due telai sono **accese** come prima" e "la tuta e i telai sono come prima, con le luci **accese**". Voce della nota nuova dopo la riga 26.
- **Prova**: src/main/java/com/toxineren/exoframes/command/ExoframeCommand.java:460-468; src/main/java/com/toxineren/exoframes/compat/SuitSummary.java:57-58; tools/art/designs/frame.py:70 (brow_lamp, la spia in cima al telaio nudo)
- **Testo**: > - **Passo 8.** Nelle due viste sono accese le luci della tuta e del telaio armato. Il telaio nudo resta spento, prima e dopo ogni ricarica: da dietro, sopra la spalla della tuta, non spunta nessuna spia rossa, e dove il passo dice che dopo la ricarica le luci dei due telai sono accese vale solo per quello armato.
- **Secondo lettore**: La riga 144 cita due volte le luci del telaio nudo: la "piccola spia rossa in cima al telaio nudo" sopra la spalla, vista da dietro, e "le luci della tuta e dei due telai sono accese come prima" dopo la ricarica. Quel telaio viene da `place bare` del passo 6, senza cella: tutte e due le frasi valgono solo per l'armato.

### stazione-21: riga 153, note_on_top, giusta

- **Oggi**: `/effect clear @s`: i due telai tornano, con le luci accese.
- **Perché**: Dei due telai piazzati quello nudo è senza cella e spento: vale anche per "verso i due telai piazzati, a 8 blocchi: li vedi con le luci accese" nella stessa riga e per il puntino rosso della riga 154. Voce della nota nuova dopo la riga 26.
- **Prova**: src/main/java/com/toxineren/exoframes/command/ExoframeCommand.java:460-468; src/main/java/com/toxineren/exoframes/compat/SuitSummary.java:57-58; docs/test-in-gioco/m4d-grafica.md:137 (da dove viene il telaio nudo)
- **Testo**: > - **Passo 10, "La cecità da lontano" e "Il bordo della distanza di disegno".** Dei due telai ha le luci accese solo quello armato, prima dell'effetto e dopo `/effect clear @s`; lo stesso vale per il puntino rosso che può restare un attimo al bordo della distanza di disegno.
- **Secondo lettore**: Le righe 153 e 154 parlano dei "due telai piazzati" con le luci accese, prima dell'effetto, dopo `/effect clear @s` e al bordo della distanza di disegno. Il nudo del passo 6 è senza cella, quindi spento: resta solo l'armato. Le altre scene del passo 10 guardano la tuta indossata, con la cella carica, e non cambiano.

### stazione-22: riga 237, note_on_top, giusta

- **Oggi**: 13. **Le luci senza energia** (passi 5 e 6): oggi le luci sono sempre accese, anche sul telaio nudo, senza cella o con la cella a 0 RE. L'alternativa: spente senza cella o a 0 RE (un lavoro piccolo, ma a parte). Quale preferisci?
- **Perché**: La domanda 13 descrive come "oggi" ciò che i jar nuovi non fanno più, e ha già una risposta, come la 12 della riga 236 (il vetro della visiera si illumina con le altre luci, come ora). Voce della nota nuova dopo la riga 26.
- **Prova**: docs/superpowers/specs/2026-11-19-m4-stazione-design.md:529 (domanda 12) e 530 (domanda 13), risposte del 18/12
- **Testo**: > - **Le domande 12 e 13 sono chiuse.** Il proprietario ha risposto il 18 dicembre 2026: il vetro della visiera si illumina insieme alle altre luci, come ora (12), e le luci sono spente senza cella o a 0 RE (13), come fanno questi jar. Non si chiedono più.
- **Secondo lettore**: Design M4:529 (domanda 12: "si illumina insieme alle luci (come sta ora)") e 530 (domanda 13: "spente senza cella o a 0 RE"), tutte e due del 18 dicembre 2026. Le righe 236-237 le fanno ancora, e la 13 descrive un comportamento che questi jar non hanno più.


## docs/test-in-gioco/m4p1-pesante-dentro-e-fuori.md (23)

### pesante-1: riga 11, note_on_top, giusta, con la modifica del secondo lettore

- **Oggi**:
- **Perché**: Manca la nota per i jar della parte 4p-2. Chi prende l'artefatto da `main` (punto A, riga 90) avrà quelli, e la frase della riga 9 "quegli esiti restano validi, con gli stessi numeri" non vale più per i passi 4, 9, 20 e 26. Tutte le voci `note_on_top` di questo elenco sono i punti numerati di UNA sola nota, un paragrafo `>` da mettere dopo la riga 11, prima di "## Cosa c'è da vedere", in quest'ordine. Il file `m4p2-pesante-banco-e-stazione.md` a HEAD non c'è ancora (Task 10a in corso): prima del commit controllare che il nome sia quello.
- **Prova**: src/main/java/com/toxineren/exoframes/content/ModCreativeTabs.java:32 (HEAVY_EXOFRAME subito dopo EXOFRAME); src/main/resources/assets/redstone_exoframes/lang/en_us.json:21 (nome della scheda); task-10b-brief.md:213; docs/superpowers/specs/2026-12-11-exoframe-pesante-design.md:481 (nome della checklist nuova)
- **Testo**: > **Con i jar della parte 4p-2 e di dopo** (quelli del branch `m4p2-banco` o di `main` dopo l'unione della parte 4p-2) i passi restano come sono, ma ai passi 4, 9, 20, 26 e 27 si fa o si vede qualcosa di diverso da ciò che è scritto sotto, ai passi 12, 13 e 21 si vede qualcosa in più, e vale quanto segue. Per capire quali jar hai: nella scheda creativa "Redstone Exoframes", subito dopo "Exoframe", c'è "Heavy Exoframe" con la sua icona; con i jar della sola parte 4p-1 non c'è. I passi già fatti con i jar di tutta la parte 4p-1 restano validi e non si rifanno (con quelli della sola prima metà vale ciò che è scritto qui sopra); ciò che la parte 4p-2 porta di nuovo si prova con la sua checklist, `m4p2-pesante-banco-e-stazione.md`.
- **Secondo lettore**: L'elenco dei passi regge: riletti i passi 1-27, cambiano il 4 (righe 119-120), il 9 (153, 157), il 20 (208, 212), il 26 (258-259) e il 27, che rifà il 26 (269); al 12, al 13 e al 21 si aggiunge solo la visuale. Il segno dei jar è vero (ModCreativeTabs.java:32). L'ultima frase invece contraddice la riga 9 della stessa checklist: chi ha fatto i passi 1-18 con i jar della sola prima metà della 4p-1 deve rifare 1, 3, 5, 11, 12, 14 e 18. Va limitata ai jar di tutta la parte 4p-1.

### pesante-3: riga 15, note_on_top, giusta

- **Oggi**: - **Il pesante.** Un secondo telaio, lo stesso sistema di quello di oggi (gli stessi pezzi Rottame, la stessa cella, lo stesso HUD, le stesse regole), con un'altra grandezza e un altro disegno. In questa parte lo indossi e lo piazzi con il comando di debug, e l'oggetto che lo piazza lo dà la raccolta di un pesante piazzato (sotto; o `/give`): non si fabbrica e non sta nella scheda creativa.
- **Perché**: Falso in due punti: si fabbrica e sta nella scheda creativa; e "le stesse regole" non basta più, perché protezione, consumi e rallentamento sono per 3. Continua il punto (1).
- **Prova**: src/main/java/com/toxineren/exoframes/content/ModCreativeTabs.java:32; src/main/java/com/toxineren/exoframes/core/config/ExoframesConfig.java:161-164 (i tre moltiplicatori 3.0); src/main/java/com/toxineren/exoframes/core/frame/FrameRules.java:258-275
- **Testo**: Quindi l'oggetto non arriva più solo dalla raccolta di un pesante piazzato o da `/give`; e le regole del pesante sono quelle del telaio di oggi, ma con altri numeri, al punto (2).
- **Secondo lettore**: La riga 15 dice che l'oggetto lo dà solo la raccolta o `/give`, che "non si fabbrica e non sta nella scheda creativa", e che le regole sono le stesse. Con questi jar è falso nelle prime due cose (ricetta e ModCreativeTabs.java:32), e i numeri sono altri (design 796-819). Il rimando al punto (2) è giusto: è pesante-5.

### pesante-4: riga 21, note_on_top, giusta

- **Oggi**: - **Raccoglierlo.** Un pesante vuoto (senza pezzi, senza cella, senza armatura dentro), con Maiusc tenuto e un clic destro a mano vuota, torna oggetto: l'oggetto "Heavy Exoframe", con l'icona dell'oggetto Exoframe e lo stesso suggerimento; usato su un blocco piazza di nuovo un pesante.
- **Perché**: Falso: l'icona è la sua, e il suggerimento ha due righe in più di quello di Exoframe. Continua il punto (1).
- **Prova**: src/main/resources/assets/redstone_exoframes/models/item/heavy_exoframe.json; src/main/java/com/toxineren/exoframes/content/ExoframeItem.java:69-71, 137-138; src/main/java/com/toxineren/exoframes/gametest/FrameItemGameTests.java:287 (heavyTooltipSaysTheRoomAndTheTradeoff)
- **Testo**: Anche l'oggetto che torna raccogliendo un pesante ha la sua icona, e nel suggerimento due righe in più di quello di "Exoframe" (punto 9).
- **Secondo lettore**: La riga 21 dice "con l'icona dell'oggetto Exoframe e lo stesso suggerimento". Ora il modello dell'oggetto usa la sua texture, e il suggerimento ha due righe in più (ExoframeItem.java:129-150, en_us.json:126-127). Ripete in parte pesante-12 e pesante-13, ma corregge un'altra riga del documento; il rimando al punto 9 è giusto.

### pesante-6: riga 30, note_on_top, giusta

- **Oggi**: - **Il telaio di oggi è quello di prima**, in ogni numero, disegno e comportamento.
- **Perché**: Non è più vero per le luci: in tutti e due i telai si spengono senza cella o a 0 RE. Tocca anche la riga 24 ("la cella rossa, accesa anche al buio"), vera solo con una cella carica. Nessun passo dà un esito diverso: i pesanti nudi dei passi 9, 10 e 11 si guardano di fronte, ma chi ci gira attorno vede spento il posto della cella; ai passi 12, 14 e 15 la cella è carica. Punto (3) della nota.
- **Prova**: design exoframe pesante:850; src/main/java/com/toxineren/exoframes/compat/impl/client/SuitRendererImpl.java:236, 255-257; src/main/java/com/toxineren/exoframes/command/ExoframeCommand.java:454-468 (`place bare` senza cella, `place scrap` con una cella carica); src/main/java/com/toxineren/exoframes/frame/DebugWear.java:114 (`wear` mette sempre una cella carica); task-6a-report.md:71 (spenta 32,5,3, accesa 146,22,15); src/main/java/com/toxineren/exoframes/gametest/CellGameTests.java:515
- **Testo**: (3) **Le luci si spengono**, in tutti e due i telai, senza una cella o con la cella a 0 RE, e si riaccendono con almeno 1 RE: in questo anche il telaio di oggi è cambiato. I pesanti nudi dei passi 9, 10 e 11 non hanno la cella, quindi sulla schiena il suo posto è di un rosso scurissimo, spento; ai passi 12, 14 e 15 la cella è carica e resta accesa, come è scritto.
- **Secondo lettore**: SuitSummary.java:57-58: le luci sono accese solo con una cella non vuota, per tutti e due i telai. I pesanti dei passi 9, 10 e 11 vengono da `place heavy bare` o dall'oggetto, senza cella (ExoframeCommand.java:460-468 la mette solo con `scrap`); ai passi 12, 14 e 15 la cella c'è ed è carica. Il segnaposto disegna il posto della cella anche senza cella, rosso scurissimo: visto negli scatti `pesante-nudo-giorno-spento` del Task 6a.

### pesante-2: riga 35, note_on_top, giusta

- **Oggi**: - **La ricetta, il posto nella scheda creativa e l'icona propria** dell'oggetto "Heavy Exoframe": oggi ha l'icona dell'oggetto Exoframe. La ricetta arriva in una parte dopo: al banco da lavoro, sei blocchi di ferro, due blocchi di rame e un blocco di redstone.
- **Perché**: Falso con i jar nuovi: ricetta, posto nella scheda creativa e icona ci sono. Punto (1) della nota.
- **Prova**: src/main/resources-mc1.20.1/data/redstone_exoframes/recipes/heavy_exoframe.json (BKB/BRB/BKB; su 1.21.1 lo stesso in recipe/heavy_exoframe.json); src/main/java/com/toxineren/exoframes/content/ModCreativeTabs.java:32; src/main/resources/assets/redstone_exoframes/models/item/heavy_exoframe.json (layer0 redstone_exoframes:item/heavy_exoframe); aspetto dell'icona: task-2-report.md:81; design exoframe pesante:866-867, 877
- **Testo**: (1) **L'oggetto "Heavy Exoframe"** si fabbrica al banco da lavoro (sei blocchi di ferro nelle due colonne di lato, un blocco di rame al centro in alto e uno al centro in basso, un blocco di redstone in mezzo), sta nella scheda creativa subito dopo "Exoframe" e ha la sua icona: una sagoma larga e tozza, con le spalle alte fino ai bordi e un nucleo rosso.
- **Secondo lettore**: La riga 35 ("La ricetta, il posto nella scheda creativa e l'icona propria") con questi jar è falsa. La ricetta generata è BKB / BRB / BKB, con B blocco di ferro, K blocco di rame e R blocco di redstone (design exoframe pesante 858-873). Il posto è ModCreativeTabs.java:32. L'icona è una texture sua, larga e tozza, con le spalle fino ai bordi e il nucleo rosso. pesante-4, pesante-12 e pesante-22 rimandano a questo punto.

### pesante-5: riga 36, note_on_top, giusta

- **Oggi**: - **Protezione, consumi e rallentamento** del pesante sono quelli del telaio di oggi. Il proprietario li vuole tre volte tanto: arrivano in una parte dopo.
- **Perché**: Falso: il per 3 c'è. Chi fa i passi in sopravvivenza vede la barra dell'armatura piena, il pesante più lento e la cella che cala tre volte più in fretta. Punto (2) della nota.
- **Prova**: src/main/java/com/toxineren/exoframes/core/config/ExoframesConfig.java:35-38 (2, 8, 20, 15), 111 (0,15), 161-164 (per 3); src/main/java/com/toxineren/exoframes/core/frame/FrameRules.java:47 (tetto 30), 98-107, 258-275; design exoframe pesante:747, 750, 755, 798, 803, 806-814; task-5a-report.md
- **Testo**: (2) **Il pesante vale tre volte il telaio di oggi.** Protezione: 30 punti con sei pezzi e la cella carica (il telaio di oggi 15), 15 con la cella vuota; in sopravvivenza (passi 17 e 24-27) la barra dell'armatura sopra la salute è piena, ed è giusto così. Consumi: 6 RE al secondo da fermo, 24 camminando, 60 correndo e 45 per un salto (il telaio di oggi 2, 8, 20 e 15). Passo: 2,4 blocchi al secondo camminando, 3,1 correndo e 0,7 accovacciato (il telaio di oggi 3,7, 4,8 e 1,1).
- **Secondo lettore**: I numeri sono quelli della tabella del design (righe 798-814): 30 e 15 punti, 15 a cella vuota; 6, 24 e 60 RE al secondo e 45 a salto contro 2, 8, 20 e 15; 2,37, 3,09 e 0,71 blocchi al secondo contro 3,67, 4,77 e 1,10. Li danno i predefiniti di ExoframesConfig.java:34-41 e 161-164. La fila dell'armatura è piena già a 20 punti, quindi ai passi 17 e 24-27 è piena.

### pesante-7: riga 37, note_on_top, giusta

- **Oggi**: - **Le fasce del clic del pesante.** Un pesante piazzato si clicca con le fasce del telaio di oggi, misurate dai piedi: gambe sotto 1,1 blocchi, busto e braccia fino a 2,2, testa da 2,2 in su. Su un pesante, quindi, un clic accovacciato sul petto toglie l'elmo, non il torso.
- **Perché**: Falso: il pesante ha le sue fasce, 2,1 e 4,2, e l'elmo anche in coda alla fascia di mezzo. Un clic accovacciato sul petto toglie il torso. Punto (4) della nota.
- **Prova**: src/main/java/com/toxineren/exoframes/core/frame/FrameBuild.java:31; src/main/java/com/toxineren/exoframes/core/frame/ClickZones.java:44-58; src/test/java/com/toxineren/exoframes/core/frame/ClickZonesTest.java:58-76 (1,27 = gambe); src/main/java/com/toxineren/exoframes/gametest/HeavyFrameGameTests.java:744-773; design exoframe pesante:825-838
- **Testo**: (4) **Le fasce del clic di un pesante piazzato**, misurate dai suoi piedi: le gambe sotto 2,1 blocchi, il busto e le braccia da 2,1 a 4,2, la testa da 4,2 in su. Nella fascia di mezzo, tolti il busto e le due braccia, il clic dopo toglie l'elmo, e solo quello dopo ancora la cella. Un clic accovacciato guardando dritto cade a 1,27 blocchi e toglie una gamba: per il busto si guarda in su (punto 11). Il telaio di oggi ha le fasce di prima.
- **Secondo lettore**: `heavyClickBandsReachTheHelmet` (HeavyFrameGameTests.java:744-779): a 2,09 le gambe; a 3,0 busto, un braccio, l'altro, elmo, cella; a 4,2 l'elmo. Il telaio di oggi a 1,6 dà busto, braccia, cella, come prima. La stessa cosa si vede nel client con la sequenza `m4p2_shots.sh` (righe 263-279). La riga 37 del documento descrive le fasce vecchie.

### pesante-8: riga 38, note_on_top, giusta

- **Oggi**: - **L'anteprima della stazione a 22 pixel per blocco.** Fino alla parte 4p-2 la stazione di manutenzione disegna un pesante come un telaio di oggi, a 32 pixel per blocco; il suo record resta un pesante.
- **Perché**: Con i jar nuovi la stazione disegna il pesante come un pesante, a 22 pixel per blocco. Il 32 del telaio di oggi è giusto: il 34 scritto nelle regole di questa lettura non c'è nel codice. Punto (5) della nota.
- **Prova**: src/main/java/com/toxineren/exoframes/client/BuildLook.java:49-50 (22f); src/main/java/com/toxineren/exoframes/client/SuitPreview.java:29 (32f); src/main/java/com/toxineren/exoframes/gametest/StationMenuGameTests.java:869 (heavyViewCarriesItsBuild); task-1-report.md; design exoframe pesante:890
- **Testo**: (5) **La stazione di manutenzione** disegna un pesante come un pesante, intero, a 22 pixel per blocco; il telaio di oggi resta a 32.
- **Secondo lettore**: BuildLook.java:36-50: 22 pixel per blocco il pesante, `SuitPreview.PIXELS_PER_BLOCK`, cioè 32, il telaio di oggi (anche il design, 888-892). Il 34 scritto nelle regole della rilettura è sbagliato: il testo proposto ha il numero giusto. "Intero" lo prova il controllo `bordi` di `m4p2_shots.sh` ai quattro angoli.

### pesante-9: riga 39, note_on_top, giusta, con la modifica del secondo lettore

- **Oggi**: - **Il piazzare dall'oggetto** è provato nel cloud in un caso solo, cinque blocchi liberi sopra il punto: le altre prove arrivano con la parte 4p-2.
- **Perché**: Le altre prove sono arrivate. Punto (6) della nota.
- **Prova**: src/main/java/com/toxineren/exoframes/gametest/HeavyFrameGameTests.java:858, 892, 927, 960; task-3-report.md; tools/client/m4p2_shots.sh (posa a terra e sulla stazione); task-8-report.md
- **Testo**: (6) **Il piazzare dall'oggetto** ha le prove che mancavano: nei test in mondo il rifiuto con meno di cinque blocchi liberi, il pesante posato sulla stazione da accovacciati, il proprietario e le bandierine che restano raccogliendolo e posandolo di nuovo, e il rifiuto di un telaio posato dentro la testa di un pesante con i piedi molto più in basso (`heavyItemNeedsFiveFreeBlocks`, `heavyItemGoesOnTheStationCrouched`, `heavyPlacedAgainKeepsOwnerAndFlags`, `placingSeesAHeavyAcrossASection`); nel client vero la sequenza `m4p2_shots.sh`, a terra e sulla stazione.
- **Secondo lettore**: I nomi dei test e la sequenza sono giusti (HeavyFrameGameTests.java:858, 892, 927; `m4p2_shots.sh` righe 231-235 e 246-248). È sbagliata la descrizione dell'ultimo test: `placingSeesAHeavyAcrossASection` (960-977) rifiuta un telaio di oggi (`FrameBuild.STANDARD`) posato dentro la testa di un pesante con i piedi nella sezione di sotto. Non è un pesante accanto a "un altro pesante": quel caso nel cloud non lo ha provato nessuno, e lo fa a mano il passo 9 della checklist nuova.

### pesante-10: riga 48, note_on_top, giusta

- **Oggi**: sotto un soffitto di vetro a 5 blocchi il pesante passa in piedi, sotto lo stesso soffitto sopra un pavimento di tappeti (4,9375 liberi) si ferma al bordo e passa solo accovacciato; […] Poi quattordici controlli, fatti da uno script sugli scatti e sui log:
- **Perché**: La sequenza che la riga descrive è cambiata: le due gallerie non sono più nelle prime due esecuzioni, in creativa, ma nella terza, in sopravvivenza, e i controlli sono sedici (alla tabella delle righe 50-65 mancano `bordo` e `visuale`). La sezione porta la data del 18 e del 22 dicembre, quindi il testo e i conti (481 JUnit, 296 test in mondo) restano e basta un punto della nota, il (7). "Quattordici mire" è ancora giusto.
- **Prova**: tools/client/m4p1_shots.sh:83, 108-112, 557-571 (gallerie nella C), 242-255 (bordo e visuale), 703-907 (sedici verdetti); task-8b-report.md:76 ("sedici controlli ok"); task-5b-report.md
- **Testo**: (7) **La sequenza `m4p1_shots.sh` è cambiata** dopo le prove scritte sotto, che sono del 18 e del 22 dicembre: sotto i due soffitti il pesante passa ora nella terza esecuzione, quella in sopravvivenza, e i controlli sono sedici. I due nuovi: `bordo` guarda la posizione del client mentre W spinge il pesante contro i tappeti della seconda galleria (ferma a X 23,6 e Y −60; un client con una grandezza sbagliata va avanti e indietro), e `visuale` guarda che la visuale non si stringa nel pesante e si stringa ancora nel telaio di oggi.
- **Secondo lettore**: Nella testata di `m4p1_shots.sh` (righe 83-88) la terza esecuzione, in sopravvivenza, ha le gallerie, la portata e la visuale; le righe `verdict` sono sedici; `bordo` è alle righe 242-254 e `visuale` alle 255-264. La riga 48 del documento racconta la corsa di dicembre (quattordici controlli, soffitti in creativa) e resta com'è: la nota basta, ed è chiesta dai riporti del Task 5b.

### pesante-11: riga 119, note_on_top, giusta

- **Oggi**:   - `/tp @s 22.5 -60 0.5 -90 0` (davanti alla prima, rivolto a est) e tieni premuto W per tre secondi: entri **in piedi** sotto il vetro, alla velocità di sempre, e ne esci dall'altra parte.
- **Perché**: In tre secondi il pesante di adesso arriva appena al bordo d'uscita del vetro: nelle righe `Move` del client delle corse buone della sequenza (1.20.1-fabric e 1.21.1-neoforge, identiche) il riquadro è fuori dopo 60 tick, cioè 3,0 s esatti. Accovacciato, nella seconda galleria, ci vogliono 166 tick, 8,3 s, dal bordo dei tappeti all'uscita. Punto (8) della nota. Le righe 120-122 non dicono tempi e restano vere.
- **Prova**: tools/client/m4p1_shots.sh:108-112, 567 (`@tieni w 5`), 571 (`@tieni shift+w 12`); task-5a-report.md:16; design exoframe pesante:812, 814, 901
- **Testo**: (8) **Passo 4.** Nella prima galleria tieni premuto W per **cinque secondi**, non tre: il pesante cammina a 2,4 blocchi al secondo, sotto il vetro come fuori, e dopo tre secondi sta appena uscendo. Nella seconda, accovacciato, ci mette poco più di otto secondi (prima poco più di cinque): tieni Maiusc e W finché sei fuori.
- **Secondo lettore**: Riga 119: W per tre secondi. A 2,37 blocchi al secondo da X 22,5 si arriva a 29,6, e la galleria finisce a 29: si sta appena uscendo (`m4p1_shots.sh`:108-114 dice lo stesso). Accovacciato 5,8 blocchi a 0,71 fanno 8,2 secondi, prima 5,3. In cinque secondi si arriva a X 34,4, e lì non c'è nulla contro cui sbattere. pesante-19 dice la stessa cosa per i passi 26 e 27.

### pesante-12: riga 153, note_on_top, giusta

- **Oggi**: Tieni premuto Maiusc e, a mano vuota, clic destro sul pesante: sparisce, e nella barra degli oggetti, in una casella che non è quella in mano, c'è un oggetto con l'icona dell'oggetto Exoframe.
- **Perché**: Il risultato atteso cambia: l'icona è quella del pesante. Punto (9) della nota. Il resto del passo 9 è ancora vero: a pesante vuoto il clic accovacciato a 1,27 lo raccoglie.
- **Prova**: src/main/resources/assets/redstone_exoframes/models/item/heavy_exoframe.json; src/main/resources/assets/redstone_exoframes/textures/item/heavy_exoframe.png; task-2-report.md:81
- **Testo**: (9) **Passo 9.** L'oggetto raccolto ha la sua icona (punto 1), non quella dell'oggetto "Exoframe".
- **Secondo lettore**: La riga 153 dice "un oggetto con l'icona dell'oggetto Exoframe": con questi jar è falso, il modello `item/heavy_exoframe` ha la sua texture, e il controllo `icona` di `m4p2_shots.sh` lo prova nella barra degli oggetti. Dice la stessa cosa di pesante-4 (riga 21), ma è l'esito di un passo e serve.

### pesante-13: riga 157, note_on_top, giusta

- **Oggi**: Apri l'inventario (E) e passa il mouse sull'oggetto: il nome "Heavy Exoframe" e sotto quattro righe grigie, "Right-click a block to place it", "Right-click it with pieces and a charged cell to mount them", "Right-click it with an empty hand to get in" e "Sneak and right-click with an empty hand to take things off".
- **Perché**: Le righe grigie sono sei, non quattro: due nuove davanti alle quattro dei comandi. Con la finestra di prova a 960x540, su Forge e NeoForge, due righe dei comandi vanno a capo. Continua il punto (9).
- **Prova**: src/main/resources/assets/redstone_exoframes/lang/en_us.json:126-127; src/main/java/com/toxineren/exoframes/content/ExoframeItem.java:69-71, 137-150; src/main/java/com/toxineren/exoframes/gametest/FrameItemGameTests.java:287; task-2-report.md:110
- **Testo**: Sotto il suo nome le righe grigie sono **sei**: prima "Needs 5 free blocks of height" e "Protects more, but walks slower and uses more energy", poi le quattro scritte nel passo; con una finestra piccola qualcuna può andare a capo.
- **Secondo lettore**: La riga 157 dice "quattro righe grigie". ExoframeItem.java:129-150 mette le due righe del pesante prima delle quattro; i testi sono quelli di en_us.json:126-127. L'ordine è lo stesso del passo 6 della checklist nuova. Che qualche riga vada a capo con una finestra piccola è misurato (task-2-report, riga 110).

### pesante-14: riga 165, note_on_top, giusta

- **Oggi**: Poi `/exoframe debug wear scrap`: in chat "Wearing the scrap exoframe", e la vista si abbassa: ora indossi il telaio di oggi, e il pesante di prima non c'è più (il comando l'ha eliminato, come `wear off`, prima di metterti il telaio di oggi).
- **Perché**: Si vede una cosa in più, che il passo non dice: il pesante non stringe più la visuale e il telaio di oggi sì, quindi al cambio il paesaggio si avvicina di poco. Prima i due la stringevano uguale e il cambio non si notava. Lo stesso al passo 21, riga 219 (`/exoframe debug wear scrap`) e riga 220 (di nuovo il pesante). Il braccio in prima persona non cambia: il gioco lo disegna con un campo visivo suo. Punto (10) della nota; il piano (task-10b-brief.md:213) la vuole nominata.
- **Prova**: design exoframe pesante:819, 842; src/main/java/com/toxineren/exoframes/client/SuitFov.java:44-51; src/main/java/com/toxineren/exoframes/client/BuildLook.java:36-50; task-8b-report.md:76-77 (nel client vero 1.0000 nel pesante, 0.9250 nel telaio di oggi)
- **Testo**: (10) **La visuale** nel pesante non si stringe più: è quella di un giocatore senza tuta. Il telaio di oggi la stringe ancora, quindi ai passi 12 e 21, passando dal pesante al telaio di oggi, il paesaggio si avvicina di poco (da 70 a 65 gradi, con le opzioni predefinite), e tornando al pesante si allontana: non è un errore.
- **Secondo lettore**: Il numero misurato nel client è 1,0000 nel pesante e 0,9250 nel telaio di oggi: 70 per 0,925 fa 64,75 (design:819, "65" e "70"). I passaggi dal pesante al telaio di oggi sono alla riga 165 (passo 12) e nel passo 21; il ritorno al pesante c'è solo nel 21, con la mappa, e la frase vale dove succede.

### pesante-15: riga 173, note_on_top, giusta

- **Oggi**: Quindi **per un attimo**, meno di un secondo, in basso a destra al posto del braccio della tuta compare il tuo braccio e la vista si abbassa un poco, poi tutto torna com'era: sei il pesante, alto come prima.
- **Perché**: [dedotto dal codice, non visto nel client] Nel tick in cui il client ha nel petto il torso del telaio di oggi, la visuale segue la regola di quello, che stringe, ma con la lentezza del pesante (−0,45): il valore scende per un attimo verso 0,775, uno scatto di circa 8 gradi, e torna. Prima restava 0,925 e non si muoveva nulla. I controlli del passo danno lo stesso. Continua il punto (10).
- **Prova**: src/main/java/com/toxineren/exoframes/client/SuitFov.java:44-51 (sceglie dal torso indossato); src/main/java/com/toxineren/exoframes/client/BuildLook.java:36-50; tools/client/m4p1_shots.sh:129; design exoframe pesante:844 (lo stesso scatto di circa 8 gradi, all'uscita)
- **Testo**: Al passo 13, nell'attimo in cui nel petto c'è il torso del telaio di oggi, la visuale può anche stringersi e riallargarsi di scatto: fa parte dello stesso attimo, e nel cloud non è stato guardato. Annota se si nota.
- **Secondo lettore**: SuitSize.java:66-71 legge la corporatura dal segnaposto del petto e SuitFov.java:44-49 la usa: per un tick o due il client ha il torso di oggi con la lentezza del pesante, quindi stringe la visuale. La testata di `m4p1_shots.sh` (127-130) conta una riga in più per lo stesso motivo. Il testo dice onestamente che nel cloud non è stato guardato e chiede di annotare, come fa già il passo.

### pesante-16: riga 208, note_on_top, giusta

- **Oggi**: `/tp @s 140.5 -60 -1.5 0 -13`: sei davanti a lui, a due blocchi. Tieni premuto Maiusc, fai **un solo** clic destro e lascia Maiusc: la piastra marrone del petto sparisce e nella barra degli oggetti, in una casella che non è quella in mano, compare il torso. I controlli: `/clear @s redstone_exoframes:scrap_torso 0`: 1; `/clear @s redstone_exoframes:scrap_arm 0`: la riga rossa (le braccia sono ancora sul pesante).
- **Perché**: NON è nell'elenco del piano (task-10b-brief.md:213), ma con i jar nuovi il passo fallisce come è scritto. Occhi accovacciati a 1,27, faccia del pesante a 1,6 blocchi: con −13 il clic cade a 1,64 dai suoi piedi, che ora è la fascia delle gambe (sotto 2,1). Toglie una gamba, la piastra resta e `scrap_torso` dà la riga rossa. Con −45 cade a 2,87, in mezzo alla fascia del busto; in piedi, con lo stesso −45, il clic senza Maiusc cade a 3,22, sul pesante, e si entra come è scritto. Il testo del passo non si cambia, perché con i jar della sola 4p-1 −45 darebbe l'elmo. Punto (11) della nota.
- **Prova**: src/main/java/com/toxineren/exoframes/core/frame/FrameBuild.java:31 (2.1, 4.2); src/main/java/com/toxineren/exoframes/core/frame/ClickZones.java:46-57; src/main/java/com/toxineren/exoframes/frame/FrameInteractions.java:164, 236; src/test/java/com/toxineren/exoframes/core/frame/ClickZonesTest.java:58-76; src/main/java/com/toxineren/exoframes/gametest/HeavyFrameGameTests.java:750-757; tools/client/m4p2_shots.sh:63-65, 264-275 (lo stesso smontaggio nel client vero)
- **Testo**: (11) **Passo 20.** Al posto di `/tp @s 140.5 -60 -1.5 0 -13`, tutte e due le volte, scrivi `/tp @s 140.5 -60 -1.5 0 -45`. Con −13 il clic accovacciato cade a 1,6 blocchi dai piedi del pesante, dove ora ci sono le gambe: toglierebbe una gamba, e il controllo di `scrap_torso` darebbe la riga rossa. Con −45 cade a 2,9, e il primo clic toglie il torso, come è scritto.
- **Secondo lettore**: Occhi a 1,27 e faccia del pesante a 1,6 blocchi. Con -13 il clic cade a 1,27 + 1,6 per 0,23 = 1,64, sotto 2,1: una gamba. Con -45 cade a 2,87, nella fascia di mezzo, a 2,26 blocchi di distanza (portata 3): il torso. Senza Maiusc, sempre con -45, il clic cade a 3,2, ancora sul pesante, quindi l'ingresso del passo riesce. I due `/tp` da cambiare sono alle righe 208 e 212.

### pesante-17: riga 212, note_on_top, giusta

- **Oggi**: `/tp @s 140.5 -60 -1.5 0 -13`, tieni premuto Maiusc e fai **due** clic destri, il secondo dopo che è arrivato il primo pezzo; poi lascia Maiusc: hai le due braccia nella barra (`/clear @s redstone_exoframes:scrap_arm 0`: 2). Non fare un terzo clic: toglierebbe la cella, e senza una cella carica non si entra.
- **Perché**: Con −13 i due clic toglierebbero le due gambe, non le braccia (lo stesso errore della riga 208). E l'avviso non è più giusto: nel pesante, dopo le braccia, il terzo clic toglie l'elmo e il quarto la cella. Continua il punto (11).
- **Prova**: src/main/java/com/toxineren/exoframes/core/frame/ClickZones.java:53-57; src/main/java/com/toxineren/exoframes/core/frame/FrameBuild.java:31 (l'elmo in coda); src/main/java/com/toxineren/exoframes/gametest/HeavyFrameGameTests.java:750-754; tools/client/m4p2_shots.sh:266-270
- **Testo**: Nella seconda parte del passo, sempre con −45, i due clic tolgono le due braccia, come è scritto; un terzo ora toglierebbe l'elmo e un quarto la cella: non farli.
- **Secondo lettore**: La riga 212 dice "Non fare un terzo clic: toglierebbe la cella". Ora nella fascia di mezzo, tolto il torso, vengono le due braccia, poi l'elmo, poi la cella (HeavyFrameGameTests.java:744-779). I due clic del passo restano giusti, e l'avviso va corretto così. Completa pesante-16.

### pesante-21: riga 239, note_on_top, giusta

- **Oggi**:
- **Perché**: Manca un avviso per i passi 24-27 (righe 239-274), che si fanno di seguito in sopravvivenza con lo stesso pesante: la cella ora dura un terzo, e chi va piano può arrivare sotto il 10 % o a vuoto. A vuoto il pesante cammina a 0,71 blocchi al secondo, e il passo 26 non riesce nemmeno con cinque secondi. Ripetere `debug wear heavy scrap` rimette una cella piena. Punto (13) della nota.
- **Prova**: design exoframe pesante:757, 806-807, 817; src/main/java/com/toxineren/exoframes/core/config/ExoframesConfig.java:34-41; src/main/java/com/toxineren/exoframes/frame/SuitTick.java:175 (in creativa non consuma); src/main/java/com/toxineren/exoframes/frame/DebugWear.java:114 (cella carica a ogni `wear`); src/main/resources/assets/redstone_exoframes/lang/en_us.json:63-64
- **Testo**: (13) **La cella del pesante dura un terzo di prima.** In sopravvivenza una cella piena dura circa 28 minuti da fermo e 7 camminando (prima 83 e 21); in creativa non cala. I passi 24, 25 e 26 si fanno con lo stesso pesante: se la percentuale dell'HUD scende verso 10, o compare "Energy low: no sprinting", ripeti `/exoframe debug wear heavy scrap`, che rimette una cella piena, prima di andare avanti. A cella vuota il pesante cammina a 0,7 blocchi al secondo, le luci si spengono e i tempi del passo 26 non valgono.
- **Secondo lettore**: Design 806-807: 27 min 47 s e 6 min 57 s contro 83 min 20 s e 20 min 50 s; 817: 0,71 a cella vuota. In creativa la cella non cala (SuitTick.java:175). Ripetere `wear heavy scrap` rifà il telaio con una cella carica (DebugWear.java:114). "Energy low: no sprinting" è en_us.json:63. I passi 24, 25 e 26 usano davvero lo stesso pesante (righe 239, 251, 257).

### pesante-18: riga 247, replace, giusta

- **Oggi**: Per vederlo, in un posto dove non hai scavato: `/give @s minecraft:water_bucket`, e premi il numero della casella del secchio, per averlo in mano.
- **Perché**: Manca la risposta attesa in chat, che l'altro `/give` dello stesso passo (riga 239) ha: è la voce del Task 1. È l'unica voce che cambia il testo di un passo; vale con tutti i jar.
- **Prova**: riga 239 dello stesso file (la forma); file della lingua italiana del gioco, uguali nelle due versioni: `commands.give.success.single` = "%3$s ha ricevuto %2$s × %1$s", `item.minecraft.water_bucket` = "Secchio d'acqua"; task-10b-contesto.md:4
- **Testo**: Per vederlo, in un posto dove non hai scavato: `/give @s minecraft:water_bucket` (in chat "<nome> ha ricevuto [Secchio d'acqua] × 1", "Gave 1 [Water Bucket] to <nome>"), e premi il numero della casella del secchio, per averlo in mano.
- **Secondo lettore**: La riga 247 è l'unico `/give` del passo 24 senza la risposta in chat (alla riga 239 c'è, nella stessa forma). La chiave `commands.give.success.single` in italiano è "%3$s ha ricevuto %2$s × %1$s", e il secchio è "Secchio d'acqua": il testo coincide. Il resto della riga non si tocca. Lo chiedono i riporti del Task 1.

### pesante-19: riga 258, note_on_top, giusta

- **Oggi**:   - `/tp @s 22.5 -60 0.5 -90 0` e tieni premuto W per tre secondi: passi in piedi, senza scatti (`/execute if entity @s[x=29.5,y=-61,z=-2,dx=20,dy=3,dz=4]`: quantità 1);
- **Perché**: Il controllo passa solo da X 29,1 in su, e il pesante di adesso ci arriva dopo 57 tick, 2,85 s (misurato nelle righe `Move` del client delle corse buone, su 1.20.1-fabric e 1.21.1-neoforge): con tre secondi contati a mano si rischia la riga rossa senza nessun guasto. Vale anche al passo 27, che ripete il 26. La riga 259 resta vera: contro i tappeti si arriva in mezzo secondo e 23.600 è lo stesso; accovacciati "una decina di secondi" basta (8,3 misurati). Punto (12) della nota.
- **Prova**: tools/client/m4p1_shots.sh:111-112 ("con 3 s e con 8 passerebbe per pochi decimi di blocco"), 567-571; task-5a-report.md:16; design exoframe pesante:812, 901
- **Testo**: (12) **Passi 26 e 27.** Nella prima galleria tieni premuto W per **cinque secondi**: con tre il controllo riesce solo per pochi decimi di blocco. Contro i tappeti tre secondi bastano ancora, e la riga `XYZ:` è la stessa; poi Maiusc e W finché sei fuori, una decina di secondi, come è scritto.
- **Secondo lettore**: Riga 258: con tre secondi si arriva a X 29,6, e il controllo (`x=29.5`) riesce da 29,1: mezzo blocco di margine, come dice `m4p1_shots.sh`:108-114. Contro i tappeti c'è da fare solo 1,1 blocchi, quindi tre secondi bastano. Accovacciato servono 8,2 secondi: "una decina" è ancora giusto, e la "quindicina" del piano non serve. Il passo 27 rifà il 26 (riga 269).

### pesante-20: riga 261, note_on_top, giusta

- **Oggi**: In una prova nel cloud, con un client fatto sbagliare di proposito, la X saltava fra 23.600 e 23.708 e la Y fra −60.00000 e −59.93750, il controllo di quel punto era superato lo stesso e il log non aveva nessuna riga.
- **Perché**: La frase racconta una prova fatta davvero, con il passo di prima, e resta vera; ma con i jar nuovi lo stesso guasto dà altri numeri, e chi cerca 23.708 può scartarlo. Il segno da cercare, la riga che non sta ferma, è lo stesso. Voce facoltativa, in coda al punto (12).
- **Prova**: design exoframe pesante:462 (misurato il 24/12: fino a 23,663, poi fra 23,600 e 23,654, y fra −60 e −59,9375); tools/client/m4p1_shots.sh:242-252; task-5b-report.md
- **Testo**: Con il passo di adesso, nella stessa prova del client sbagliato, la X saltava fra 23.600 e 23.654 (23.663 al primo urto) e la Y come prima: il segno da cercare è lo stesso, la riga che non sta ferma.
- **Secondo lettore**: I valori sono nella testata di `m4p1_shots.sh` (249-252): con il client sbagliato la X fra 23,6000 e 23,6539, 23,6634 al primo urto, e la Y fra -60 e -59,9375. La riga 261 cita 23.708, misurato con il passo di prima. È facoltativa: il segno da cercare non cambia, e il testo lo dice.

### pesante-22: riga 300, note_on_top, giusta

- **Oggi**: 7. **Come si ottiene**: si fabbrica, con sei blocchi di ferro, due blocchi di rame e un blocco di redstone. Arriva in una parte dopo: qui non c'è un passo.
- **Perché**: "Arriva in una parte dopo" non è più vero: la ricetta c'è, con gli stessi ingredienti. Punto (14) della nota.
- **Prova**: src/main/resources-mc1.20.1/data/redstone_exoframes/recipes/heavy_exoframe.json; src/main/java/com/toxineren/exoframes/gametest/DataGameTests.java:135 (everyRecipeCraftsFromItsShape); design exoframe pesante:244, 864-867
- **Testo**: (14) **Le risposte del proprietario, in fondo.** La 7 è fatta: il pesante si fabbrica, con quegli ingredienti (punto 1).
- **Secondo lettore**: La riga 300 dice "Arriva in una parte dopo: qui non c'è un passo". Con questi jar la ricetta c'è, con gli stessi ingredienti (design:244, 858-873). Ripete pesante-2 e vi rimanda: va bene.

### pesante-23: riga 301, note_on_top, giusta

- **Oggi**: 8. **Quanto vale**: protezione, consumi e rallentamento tre volte quelli del telaio di oggi. Arrivano in una parte dopo: qui sono ancora quelli di oggi.
- **Perché**: Falso con i jar nuovi: i tre valori sono per 3. Continua il punto (14). "Nessuna domanda è aperta" (riga 295) resta vero: la domanda 12, sulla visuale, è nata e ha avuto risposta il 24 dicembre. Che i passi stiano nella checklist nuova viene dal piano del Task 10a: da controllare quando il file c'è.
- **Prova**: src/main/java/com/toxineren/exoframes/core/config/ExoframesConfig.java:161-164; design exoframe pesante:245 (risposta 8), 249 (risposta 12), 796-819; task-10a-brief.md:209
- **Testo**: Anche la 8 è fatta: vale il triplo, con i numeri del punto (2). I passi che le provano, con quello della risposta del 24 dicembre sulla visuale del pesante, sono in `m4p2-pesante-banco-e-stazione.md`.
- **Secondo lettore**: La riga 301 dice "qui sono ancora quelli di oggi": non più (design:245, 796-819). La checklist nuova ha i passi: ricetta 2-4, il per 3 14-18, visuale 19. Da sapere: lì, nella sezione 13, c'è anche una domanda aperta, la protezione per 3 o per 2 (design:751). Il testo non la nega, perché manda a quella checklist.


## tools/README.md (1)

### strumenti-14: riga 8, replace, giusta

- **Oggi**: lo strumento di misura
degli scatti, `arm_measure.sh`, e gli aiuti comuni dei controlli, `measure_lib.sh`) in `tools/client/README.md`.
- **Perché**: measure_lib.sh non è più solo l'aiuto dei controlli: ha lo scheletro comune delle sette sequenze che misurano scatti (le esecuzioni, gli scatti che mancano, l'esito finale) e una prova sua. La frase comincia alla riga 7.
- **Prova**: tools/client/measure_lib.sh:2-8 e 15-38; tools/client/README.md:40, 282, 296
- **Testo**: lo strumento di misura
degli scatti, `arm_measure.sh`, e lo scheletro comune delle sequenze che misurano scatti, `measure_lib.sh`, con gli
aiuti dei controlli e la sua prova, `--selftest`) in `tools/client/README.md`.
- **Secondo lettore**: `measure_lib.sh`:2-8 si presenta come "lo scheletro comune delle sequenze del client che controllano gli scatti", con gli aiuti delle misure e `--selftest`; tools/client/README.md:282 e 296 usano le stesse parole. La riga di oggi nomina solo gli aiuti: è rimasta indietro, e i riporti del Task 7 chiedono di correggerla. Le due righe nuove sono di 115 e 78 caratteri, dentro la larghezza del file.


## tools/client/README.md (1)

### strumenti-15: riga 133, replace, giusta

- **Oggi**: Non prova: il clic da accovacciati (la lettura dello stato a mani vuote) e il banco da lavoro, perché lo strumento non clicca con un tasto premuto e non trascina oggetti;
- **Perché**: La ragione è falsa e contraddice le righe 70, 361 e 362 dello stesso file: da questa parte lo strumento clicca da accovacciati (`@click ... maiuscole`, lo usa m4p2_shots.sh) e dentro una schermata sposta oggetti. È questa sequenza che non lo fa. Che cosa non prova resta vero. La stessa ragione sta nella testata di tools/client/m3c2_shots.sh:31-32: chi la corregge qui la corregge anche lì.
- **Prova**: tools/client/client_shot.sh:20-22, 706-719; tools/client/m4p2_shots.sh:210, 248; tools/client/README.md:70, 361, 362
- **Testo**: Non prova: il clic da accovacciati (la lettura dello stato a mani vuote), che lo strumento sa fare (`@click ... maiuscole`) ma questa sequenza non usa; il banco da lavoro, di cui nessuna sequenza riempie la griglia;
- **Secondo lettore**: La ragione scritta alla riga 133 è falsa: client_shot.sh ha `@click destro|sinistro [maiuscole]` (20-22, 706-719) e `@trascina` (34-35, 692-705), e `m4p2_shots.sh` clicca da accovacciato (210, 248). `m3c2_shots.sh` usa solo `@click` senza `maiuscole`, e nessuna sequenza riempie la griglia del banco, come dice già la riga 362 dello stesso README. Il resto della frase, dopo il punto e virgola, resta. La stessa ragione falsa è nella testata di tools/client/m3c2_shots.sh, righe 31-32: è uno script, va corretto a parte.
