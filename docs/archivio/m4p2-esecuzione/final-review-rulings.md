# Ruling di chi coordina e Minor rimandati della 4p-2

I ruling della preparazione (4p2-1 … 4p2-10) sono anche nel design del pesante §12, con i valori; quelli del piano nelle sue 22 "Decisioni del piano". Qui, in ordine, con il motivo e il costo se sbagliati.

## Ruling della preparazione

- **4p2-1, protezione**: per 3 alla lettera della risposta del proprietario, con il tetto a 30 (il massimo dell'attributo del gioco) nelle regole prima della riduzione a cella vuota: 30 e 15. Il rovescio: la rottura del busto, o di due pezzi minori, non si vede. L'alternativa per 2 è stata detta al proprietario (24/12, senza risposta finora) — se sbagliato: un numero di config.
- **4p2-2, config**: i tre moltiplicatori in una sezione nuova `heavy`; un file scritto prima prende i predefiniti — se sbagliato: una sezione di config in più.
- **4p2-3, rallentamento**: il per 3 solo sulla penalità di base, `min(base × m, max(base, 0,75))`; gambe rotte e cella vuota moltiplicano come oggi — se sbagliato: un pesante più lento o più veloce, un numero.
- **4p2-4, elmo**: in coda alla fascia di mezzo di un pesante piazzato, perché da terra accovacciati si mira al più a 4,27; le fasce restano 2,1 e 4,2 — se sbagliato: una riga nei dati della corporatura.
- **4p2-5, campo visivo**: da 70 a 54 gradi sempre, accettato per ora (domanda 12 del design, chiesta al proprietario il 24/12) — se sbagliato: un pesante scomodo finché non risponde. **Superato il 24/12**: il proprietario ha risposto "Togli lo zoom", solo nel pesante; lo fa il Task 8b.
- **4p2-6, luci spente**: dentro la 4p-2, per tutti e due i telai, di giorno e al buio, ridisegnando la maschera con la luce del posto e un colore scuro — se sbagliato: il telaio di oggi cambia in una parte che lo lascia com'è.
- **4p2-7, ricetta della stazione**: solo l'incudine intera — se sbagliato: chi ne ha una rovinata ne fabbrica un'altra.
- **4p2-8, suggerimento**: due righe in inglese, senza numeri — se sbagliato: due righe di testo.
- **4p2-9**: niente spike 5 (il pacchetto del pesante non c'è): basta il cancello del primo task — se sbagliato: l'anteprima si rimisura con l'arte vera, cosa che la 4p-3 fa comunque.
- **4p2-10**: dentro la 4p-2 anche la ricerca dei telai dall'alto e i rimandi della 4p-1 sui file che si aprono, scheletro delle sequenze compreso — se sbagliato: un task in più.

## Ruling dell'esecuzione

- **Task 5b, soglia di `bordo`**: la x a 23,61 invece dei 23,65 del piano: il client giusto si ferma per geometria a 23,6000, quello guasto si assesta a 23,6539 — se sbagliato: un falso KO visibile nelle corse sulle quattro varianti.
- **Task 6a, aspetto delle luci spente**: si tiene il ridisegno scuro a 0x383838, senza ripiego: accanto alle accese non si confondono, `luci` dà 0 sui due telai — se sbagliato: una costante.
- **Task 6b, dove si misura lo spento**: `960x240+0+200`, sotto l'orizzonte, non `SCENE_RECT`: su 1.20.1-forge una riga di pixel all'orizzonte conta 25 come `luci` anche a tuta spenta — se sbagliato: lo si vede nella corsa stessa.
- **Task 8, dove si misura la differenza**: `luci-giorno` e `luci-buio` in `400x400+280+100`, non in tutta la scena: la vignetta del gioco scurisce gli angoli per una ventina di secondi dopo la scatola buia — se sbagliato: un pesante che cambia fuori da quell'area non si vedrebbe, ma lì non c'è.
- **Task 6b, il mondo dei test di Forge 1.20.1**: corretto dentro il Task 6b, in un commit a parte: piatto, seme 0, niente strutture, come le altre tre varianti — se sbagliato: i test su quella variante cambiano terreno, cioè quello delle altre tre.
- **Task 6b, il controllo `giorno`**: vuole anche il riflesso del vetro della visiera (almeno 10 pixel; 30 misurati sulle quattro varianti, 0 senza vetro) — se sbagliato: un falso KO visibile nelle corse sulle quattro varianti.
- **Revisione finale, l'ordine**: l'area del codice si rivede adesso, prima dei Task 9 e 10, perché `src/` e i file di Gradle sono finiti con il Task 6b e i task che restano non li toccano: così le correzioni entrano prima delle quarantotto corse nel client vero, che valgono per il codice corretto. L'area degli strumenti e dei documenti si rivede alla fine — se sbagliato: ciò che cambiasse in `src/` dopo vuole una revisione sua prima dell'unione.

- **Revisione finale del codice, il mondo dei test di Forge 1.20.1**: `generator-settings` con gli stessi strati e il bioma del vuoto, non `spawn-monsters=false`, che il server dei test non legge: chiude i rimandati 5 e 6 — se sbagliato: i test di quella variante hanno un bioma diverso, che nessuno di loro nomina.
- **Revisione finale del codice, i rimandati 1-4**: restano; il ternario del codec si nomina nell'elenco di §13 (Task 10b) — se sbagliato: lo ferma il compilatore con una terza corporatura.
- **Revisione finale del codice, "Declined to judge"**: nessuna delle undici voci chiede lavoro ora: sono scelte già scritte nel design o spettano ai Task 8, 9, 10a, alla 4p-3 e alla checklist — se sbagliato: lo trova il PC.

- **Task 8b, un task in più**: la visuale del pesante si fa in questa parte, prima delle quarantotto corse, perché tocca `src/` e le corse valgono per l'ultimo codice — se sbagliato: circa un'ora prima delle corse.
- **Task 8b, un solo mixin comune alle quattro varianti** sul terzo `STORE` di `AbstractClientPlayer.getFieldOfViewModifier`, al posto dell'evento su Forge e NeoForge con un mixin solo di Fabric — se sbagliato: un'altra mod che riscrive quel metodo per intero ferma il client all'avvio, come per la portata su Fabric 1.20.1.
- **Task 8b, senza torso addosso la lentezza rimasta non stringe la visuale**, anche con il telaio di oggi: uscendo gli attributi arrivano al client fino a due tick dopo gli slot — se sbagliato: una riga in `SuitFov`.
- **Task 8b e la correzione della revisione del codice (A1)** allo stesso implementatore, in due commit separati, con una revisione sola — se sbagliato: una revisione in più.

- **Task 8, l'anteprima deve provare che la vista ha girato**, dentro il controllo `anteprima`: ogni angolo contro tutti quelli prima, almeno 4970 pixel diversi nel ritaglio (la coppia giusta più piccola ne misura 9940) — se sbagliato: una soglia in più nello script.
- **Task 8b, `visuale` esce dal pesante una volta sola**: la regola "senza torso" è provata nelle otto uscite a mano, e il limite è scritto nella testata — se sbagliato: un difetto estetico di due tick che torna senza che la sequenza lo veda sempre.
- **Task 9, le quarantotto corse le lancia chi coordina**, una variante dopo l'altra, e sono partite mentre la revisione dell'8b era in corso (poi pulita) — se sbagliato: si rifanno le corse già fatte.
- **Task 10a in due tempi**, prima il testo e poi le prove nel client, e il 10b mentre girano le corse: toccano solo documenti — se sbagliato: la checklist si corregge nel secondo tempo.
- **Revisione finale in tre aree**: il codice (fatta su `9334e0c`), gli strumenti con il codice cambiato dopo, mentre girano le corse, e alla fine i documenti con tutto ciò che sarà cambiato: un difetto in una sequenza trovato adesso costa meno che dopo quarantotto corse — se sbagliato: una revisione in più.

- **La rilettura a fondo del codice** (24/12, con ultracode): cinque rilievi veri, uno importante. Si correggono adesso i tre che cambiano il gioco (Task 8c, design §12.14) e le quarantotto corse ripartono sul codice corretto; gli altri due, il clic destro tenuto e la salita su Fabric 1.20.1, vanno nei documenti — se sbagliato: un'ora di macchina per le tredici corse già fatte, e due righe di checklist.
- **Rientrare a cella vuota**: basta avere gli occhi nel riquadro del telaio, la stessa condizione del passo fuori; il rifiuto "non c'è posto" resta — se sbagliato: chi esce in una nicchia larga uno e alta due, costruita apposta, resta chiuso.
- **I tre Minor degli strumenti** nel Task 8d, prima delle corse, non nell'ondata finale — se sbagliato: nulla.
- **Il 10b in due tempi e in un clone a parte**, con le 124 correzioni già controllate — se sbagliato: qualche riga in conflitto in `docs/compat.md`.

- **Task 8c, `connection.resetPosition()`** dopo lo spostamento di chi arriva da un portale: una riga in più del design, trovata con il client vero (senza, la connessione rimetteva il giocatore nel pavimento nello stesso tick); ora è in §12.14 — se sbagliato: nulla di noto, il gioco fa lo stesso dopo il suo teletrasporto.
- **Le prove della checklist nel client prima delle quarantotto corse**: un difetto trovato giocandola non farebbe rifare le corse — se sbagliato: le corse partono circa un'ora dopo.
- **La riga 914 di `m4p1_shots.sh`** (un `server.log` vuoto passava per pulito) chiusa nello stesso Task 8d — se sbagliato: nulla, è una condizione più stretta.
- **La seconda rilettura, del solo 8c, apre il Task 8e**: quattro Minor, tre nell'arrivo dal portale e uno di prima (con un telaio addosso sopra un altro telaio, in un pozzo largo uno, non si usciva), corretti prima che le corse ricomincino — se sbagliato: circa un'ora di macchina.
- **Dopo il Task 8e `src/` si riapre solo per un difetto critico o importante**: un Minor va nei riporti (§13) o nei limiti — se sbagliato: un difetto piccolo arriva alla parte dopo, scritto.

- **Task 9 in tre tempi**: gli script senza la macchina; i server dedicati sulle quattro varianti prima delle quarantotto corse; dopo le corse i valori, gli scatti e il commit. Un difetto all'avvio di un server farebbe rifare le corse, quindi si cerca prima — se sbagliato: nulla.
- **Una rilettura a fondo piccola del solo 8e**, in parallelo alla sua revisione e alle prove nel client: quattro minori, tutti confermati — se sbagliato: qualche punto di limite.
- **I quattro minori dell'8e non si correggono nel codice** (24-27 qui sotto): vanno nei limiti di `docs/compat.md` e in §13, con il rimedio già pronto. Il più fastidioso, `arrivo-1`, è nato con l'8e: chi arriva da un'altra dimensione accanto a un ostacolo alto 2 o 3 ci finisce sopra; non toglie vita, si scende, e vuole insieme la tuta, un cambio di dimensione, il contatto di lato e proprio quell'altezza — se sbagliato: lo si corregge nella parte dopo.
- **Task 9, i tempi di `m3c`, `m3d` e `m4c`** si aggiornano anch'essi nel README di `tools/client` e nella testa dei tre script (solo commenti): sono già falsi oggi — se sbagliato: tre file in più nel commit.
- **Task 9, la frase sugli scatti di riferimento di `m4p2`** la scrive il Task 9, così `tools/client/README.md` ha uno scrittore solo — se sbagliato: nulla.
- **La revisione finale dei documenti parte mentre girano le corse**, appena i testi sono sul ramo; i valori che arrivano dopo li rivedono le revisioni del Task 9 e dell'ultima metà del 10b — se sbagliato: una frase sui valori sfugge alla vista d'insieme.
- **La revisione finale si fa con più lettori** (cinque, uno per materia, con secondi lettori che provano a smentire e uno che cerca ciò che manca) al posto di uno solo: i documenti della parte sono più di 700 KB di differenze — se sbagliato: qualche punto di limite.
- **L'ultima revisione va in due workflow**: codice e strumenti subito, i documenti appena ci sono tutti i testi — se sbagliato: un rilievo in più da confrontare fra le due metà.
- **Un lettore in più guarda tutto il codice della parte come una modifica sola**, perché l'area del codice era stata rivista su `9334e0c`, prima di 8b, 8c ed 8e — se sbagliato: qualche punto di limite.

- **Task 9, l'ultimo avvio dei server si rifà** sulle quattro varianti nella prima pausa delle corse: il controllo "riletti, registro" non poteva fallire (il mod riscrive il registro solo se cambia) — se sbagliato: cinque minuti di macchina.
- **Task 9, le durate** scritte sono l'intervallo delle quattro varianti dalle corse partite dopo le 16:28 UTC e da quelle della mattina, con una frase che dice che accanto girava altro lavoro — se sbagliato: un tempo scritto più lungo del vero di un quinto.
- **La terza parte del 10b non ha una revisione sua**: la leggono per intero i lettori della seconda metà dell'ultima revisione — se sbagliato: un paio d'occhi in meno su quaranta righe di documenti.
- **L'ultima revisione, prima metà** (codice e strumenti): il codice non ha nessun rilievo, i due lettori dicono "pronto". Dei quattro Minor degli script, tutti di prima della parte, entrano nell'ondata solo i testi: la testata e un commento di `m3c2_shots.sh` (strumenti-4), e nel README degli strumenti le due frasi false (righe 60 e 344) con ciò che nessuno guarda, la chiusura. Le tre correzioni di comportamento (`save-all flush` prima di leggere i log e il server vivo a ogni scatto; `EXO_SHOT_STEPS_ONLY` tolta dalle cinque sequenze senza controlli; i `latest.log` di prima tolti all'avvio) vanno al primo task della 4p-3 che apre le sequenze, con il rimedio già provato in `onda/finale-rilievi-1.md`: cambiare adesso `client_shot.sh` vorrebbe dire unire uno script che le quarantotto corse non hanno provato — se sbagliato: fino ad allora un server che si ferma dopo l'ultimo comando può passare inosservato in una sequenza.

- **L'ultima revisione, seconda metà** (checklist, compatibilità, design, altri documenti): solo frasi superate. Le voci sulla memoria le corregge chi coordina, che ne è l'unico scrittore — se sbagliato: nulla.
- **Il limite dei portali del Nether esce dai documenti** (compat-1, rovesciato dal secondo lettore): il gioco rimette il giocatore sul piano di mezzo del portale, quindi "a ridosso di un ostacolo" vale solo per chi arriva con un teletrasporto. `src/` non si apre per questo: il Javadoc di `frame/PortalArrival.java:24-26` dà ancora la ragione sbagliata della terza altezza, ed è scritto in design §13 per chi riapre il file — se sbagliato: chi legge quel commento crede a un motivo falso.
- **Il rimedio di §13 per `PortalArrival` è quello semplice** (la sola striscia centrale), al posto della doppia condizione di design-5 — se sbagliato: un rimedio scritto male per chi riapre il file, che comunque deve provarlo.
- **design-3 (smentito) non entra nella lista** — se sbagliato: nulla.
- **I tre difetti di comportamento degli script di prova sono scritti in design §13**, perché questo registro non è in git — se sbagliato: nulla.
- **Una frase nel README della radice sulle due righe ERROR di Fabric**, innocue, che chiunque vede all'avvio — se sbagliato: una frase in più.
- **Task 9, le durate anche nelle teste di `m3b`, `m3c_rules`, `m3c2`, `m4a` e `m4b`**, che ripetono i tempi del README — se sbagliato: cinque righe di commento in più da tenere allineate.
- **L'ultima lettura la fanno tre lettori** (l'insieme e il verdetto; le due liste voce per voce; gli arrivi da un'altra dimensione ricostruiti dal gioco) al posto di uno: sui portali i documenti avevano già sbagliato più di una volta — se sbagliato: qualche punto di limite.

## Minor rimandati delle revisioni dei task

Area del codice (`src/` e Gradle):

1. **Task 1**: il codec legge la corporatura con un ternario, e il suo test non gira su `FrameBuild.values()` (`station/StationViewCodec.java:145`, `StationViewCodecTest.java:157`): conta solo con una terza corporatura.
2. **Task 3**: il secondo caso di `placingSeesAHeavyAcrossASection` non afferma la sua premessa, cioè che la ricerca del gioco non trova il secondo pesante (`gametest/HeavyFrameGameTests.java:920-924`).
3. **Task 3**: `HeavyFrameGameTests.java` è a 1463 righe; la scena sopra la struttura con i suoi tre test è una responsabilità a sé.
4. **Task 4**: i confini 1,1/2,2/2,1/4,2 sono scritti in prosa in tre Javadoc oltre che nei dati (`core/frame/ClickZones`, `frame/FrameInteractions.java:45-50`, `core/frame/FrameBuild`).
5. **Task 6b**: con il mondo piatto il log dei test di Forge 1.20.1 ha una riga ERROR del gioco base, "No key layers in MapLike[{}]" (`build.gradle.kts:134`); `generator-settings` potrebbe toglierla.
6. **Task 6b**: su Forge 1.20.1 il mondo dei test ha ancora difficoltà facile e nascita delle creature: slime intermittenti possibili nei test, dedotto e non osservato; `spawn-monsters=false` lo eviterebbe (`build.gradle.kts`).

Area degli strumenti e dei documenti (chi li chiude è scritto accanto):

7. **Task 1**: il passo 24 della checklist della 4p-1, il `/give` nuovo non dice il messaggio atteso (Task 10b).
8. **Task 1**: la riga 38 della stessa checklist promette che fino alla 4p-2 la stazione disegna il pesante come il telaio di oggi (nota in testa, Task 10b).
9. **Task 2**: la voce `CompatItem` di `docs/compat.md` nomina solo `CellGameTests` fra i test che chiamano `tooltip` (Task 10b).
10. **Task 4**: `docs/compat.md:281` senza `heavyViewCarriesItsBuild` (Task 10b).
11. **Task 5a**: l'intervallo informativo di `torso` in `m4p1_shots.sh` non comprende una corsa a 4527 (Task 9).
12. **Task 6a**: due Javadoc sulle luci (`SuitRenderer`, `DebugWear`): chiusi nel Task 6b.
13. **Task 8**: il passo 8 di `m4p2_shots.sh` comincia senza `clear`: un residuo nell'inventario fermerebbe l'esecuzione accusando il clic sbagliato (`tools/client/m4p2_shots.sh`, il passo "da terra, in sopravvivenza").
14. **Task 8**: `recipe take` non è provato prima del lingotto: testata e README dicono che la ricetta la sblocca il lingotto, il passo prova solo che dopo c'è (`tools/client/m4p2_shots.sh`).
15. **Task 8**: `anteprima` dice che la vista è cambiata a ogni trascinamento, non di quanti gradi (dichiarato nel rapporto, §7).

Codice cambiato dopo la revisione dell'area del codice (lo rivede chi rivede gli strumenti):

16. (Chiuso dal Task 8c, passo 4.) **Task 8b**: la scelta fra valore del gioco e conto rifatto in `client/SuitFov.java:46-50` (torso che stringe, che non stringe, nessun torso) non ha un test deterministico; il rimedio proposto è una funzione pura del pacchetto con tre asserzioni in un test che c'è già.
17. **Task 8b**: `visuale` può non vedere un salto della visuale uscendo dal pesante (2 uscite su 8 senza la regola "senza torso"): scritto nella testata di `m4p1_shots.sh` e nel README.

Dalle revisioni dei Task 8c, 8d e 8e:

18. **Task 8d**: `client_shot.sh:782-789`, la redirezione crea `log-check.txt` vuoto prima che `check_log.py` abbia finito: se lo script viene ucciso in quella finestra, "solo controlli" lo legge come pulito (c'era già).
19. **Task 8d**: `client_shot.sh:785-786`, se `check_log.py` si ferma con una traccia l'esito è giusto (FAIL) ma il messaggio parla di righe della mod fuori dall'elenco (c'era già).
20. **Task 8d**: `client_shot.sh:787-789` e `m3c_shots.sh:139`, le due guardie nuove non hanno una prova nel repo.
21. (Chiuso dal Task 8e.) **Task 8c**: nella prova `client-b-viaggio.txt` la posa a carponi non si vede.
22. (Chiuso dal Task 8e.) **Task 8c**: `PortalArrival.settle` valeva anche per uno spettatore.
23. **Task 8e**: `docs/compat.md`, il limite del telaio bloccato di un altro non nomina l'uscita più semplice, un altro giocatore che scava di lato (ultima metà del Task 10b).

Dalla rilettura a fondo dell'8e (`onda/rilievi-8e.md`), quattro minori confermati, nessuno corretto nel codice; vanno nei limiti (Task 10b, terza parte):

24. **Task 8e, `arrivo-1`**: chi arriva da un'altra dimensione con i piedi sul pavimento e tocca di lato un ostacolo alto 2 o 3 (o sta sotto un soffitto alto 2 e spesso 1) finisce 2 o 3 blocchi più su. È nato con l'8e: prima saliva al più di 1. `frame/PortalArrival.java:43-44`. Rimedio pronto: le altezze nuove solo a chi ha dentro un blocco la striscia centrale del corpo (`inflate(-0.3, 0.0, -0.3)`), agli altri il limite di prima.
25. **Task 8c, `arrivo-2`**: chi cambia dimensione dentro un pacchetto di movimento (portale dell'End su 1.20.1, portali di altre mod che scattano al tocco) può essere sollevato nel posto sbagliato e restarci. `frame/SuitTick.java:174`. Rimedio pronto: un accessor su `awaitingPositionFromClient`.
26. **Prima della 4p-2, `smontaggio-1`**: con meno di otto posti liberi lo smontaggio da dentro il riquadro gira in tondo: il pezzo resta in mano e il clic dopo lo rimonta. `frame/Handouts.java:96-103`. Rimedio pronto: da dentro il riquadro, quando l'unico posto è la mano, il pezzo va a terra (`dropStill`).
27. **Task 8e, `smontaggio-2`**: `docs/compat.md` non nomina il secchio d'acqua (a piedi, fuori dal Nether) fra le uscite dal telaio bloccato di un altro. Con la 23.

Dalla revisione del Task 10a (la checklist nuova, `docs/test-in-gioco/m4p2-pesante-banco-e-stazione.md`):

28. **Task 10a**: passo 16, non dice di leggere la `X` di F3 e la percentuale dopo i dieci secondi, né quale X aspettarsi (circa 369 nel telaio di oggi e 365 nel pesante).
29. **Task 10a**: riga 24, "Da lontano un telaio piazzato ha subito i suoi pezzi e le sue luci" non ha un passo, e non dice che la prova è solo il test `reloadedFrameShowsItsRecordBeforeAnyTick`.
30. **Task 10a**: riga 251, "la piccola spia rossa dell'avambraccio … resta fuori dallo schermo" è provato a 960x540: con una finestra più larga di 16:9 o con le mod di grafica nessuno la guarda; al più "se la vedi, annota se è accesa".
31. **Task 10a**: riga 58, "con gli stessi clic e gli stessi comandi" dice un po' più del vero: `/difficulty peaceful`, `/gamerule naturalRegeneration true` e il conto della redstone non sono mai stati mandati nelle corse.

## Dopo gli ultimi tre lettori (18:12 UTC del 24/12)

- Ruling: otto voci nuove nella lista dei documenti (36-43) e una in quella degli strumenti (S8): l'attimo senza tuta all'ingresso e la telecamera richiesta. Costo se sbagliato: testi in piu'.
- Ruling: il rimedio dell'attimo senza tuta va alla parte che riapre `FrameEntry.enter` (design §13). Costo: un ventesimo di secondo brutto fino ad allora.
- Minore 32 (rimandato, M5): dire nel README che cosa fare dei client quando si aggiorna un server.
- Ruling: le voci 12, 17, 18, 19 e 21 della lista prendono i testi dell'ultimo lettore (barca nel portale d'arrivo, ritorno dall'End e perla su 1.21.1, rimedio con `findFreePosition`), piu' la voce 44 sul design della M3. Costo se sbagliato: testi.
33. (Task 10b, ultima metà) design del pesante §13, riga delle luci: "Per questo accesa ne ha 2247 e non i 2771 di §6.2" mentre due punti sopra si dice "da 2247 a 2249, secondo la variante e la corsa". Rimedio: lo stesso intervallo anche lì. Va con i documenti della 4p-3 (Task 13).
34. **Task 9**: `tools/client/README.md:212` (riga `vignetta`): su 1.21.1-fabric l'angolo in basso a destra ha dato 1958 (totale 10116), la riga presenta 1961 con le sole eccezioni di 1.20.1-forge. Rimedio: "e 1958 in una corsa su 1.21.1-fabric". Va con il Task 12 della 4p-3, che riscrive i valori.
35. **Task 9**: `tools/client/README.md:350`: gli intervalli delle durate non contano tre corse di 1.20.1-forge fatte sotto carico pesante (`m3a` 662 s, `m3b` 257, `m3c` 250), e il paragrafo non lo dice. Rimedio: mezza frase. Va con il Task 12 della 4p-3.
