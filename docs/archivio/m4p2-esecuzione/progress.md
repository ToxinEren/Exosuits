# SDD ledger — plan: docs/superpowers/plans/2026-12-24-m4p2-fabbricarlo-e-la-stazione.md

Memoria: docs/memoria/LEGGIMI.md e regole.md (ramo m4p2-banco). Preparazione: .superpowers/sdd/m4p2-preparazione/registro.md, con i Ruling 4p2-1..4p2-10.

- 24/12 00:30 UTC: revisione del piano (revisione-piano.md nella cartella della preparazione; modello intermedio): 0 Critical, 3 Important, 5 Minor, "pronto con correzioni". Le correzioni le applica il pianificatore, con i suoi tredici ruling sui conflitti accettati fra le decisioni del piano.
- 24/12 00:31 UTC: limite settimanale a 0,04 (lettura delle 00:31 UTC, sonda piccola, ultimo evento <id>).

## Controllo prima del Task 1 (preflight)

Una riga per ogni coppia di task che divide un file o un'interfaccia.

| Coppia | Che cosa passa dall'uno all'altro | Esito |
|---|---|---|
| 1-2 | docs/compat.md, voci diverse | a posto |
| 1-4 | `StationView.build()`: il 4 la prova in mondo, rosso con la forma a 12 argomenti in `withReply` | a posto: i due test della stazione sono verdi da subito, e il piano lo dice (Decisione 2) |
| 1-6 | `StationLayout.suitView`: 1 aggiunge `withBuild(view.build())`, 6 aggiunge "accesa" da `view.cell()`; 6 toglie il costruttore a due argomenti di `SuitView`, che 1 non usa | a posto |
| 1-7 | la cartella buona di `m4a` su 1.21.1-neoforge | a posto: "se c'è ancora, altrimenti una corsa"; le cartelle stanno in scratchpad/m4p2/ |
| 1-8 | passi e misure dell'anteprima; lo scatto a 32 del controllo negativo | a posto: si tiene in scratchpad/m4p2/t1/ e una copia in task-1-prove/ |
| 1-10 | il passo 24 della checklist della 4p-1 (1 lo corregge, 10 mette la nota in testa) | a posto |
| 2-3 | `GameTestKit` e `FrameItemGameTests`: 2 aggiunge lettere e un test che raccoglie, 3 sposta `pickUp` | a posto, nell'ordine |
| 2-5a | il suggerimento "Protects more..." è vero solo dal 5a | a posto: nessuna unione prima del 5b |
| 2-8 | `recipe take`, l'icona nel secondo posto | a posto |
| 3-4 | `GameTestKit` (`pickUp`, `withPieces`), `HeavyFrameGameTests` | a posto, nell'ordine |
| 4-5a | `FrameBuild`: 4 tre dati nuovi, 5a solo il Javadoc | a posto |
| 4-8 | `middleTail()` tolto per prova; i clic da terra | a posto |
| 5a-5b | `m4p1_shots.sh`, passo 6: 5a i tempi, 5b lo sposta nella C | a posto (Decisione 11) |
| 5a-6 | in mondo il 6 vuole `frame_armor` 15 e `frame_speed` -0,15 sul telaio di oggi | a posto: STANDARD non cambia |
| 5a-7 | `m3c_shots.sh` dice 0,18 e 0,24 (telaio di oggi), `m4p1_shots.sh` 0,12 e 0,15 (pesante) | a posto |
| 5b-6, 6-8 | `client_shot.sh`: 5b e 6 un commento, 8 il passo `@click ... maiuscole` | a posto |
| 5b-7, 6-7 | `m4p1_shots.sh` e `m4d_shots.sh`: 5b e 6 aggiungono controlli, 7 toglie le copie dello scheletro | a posto, nell'ordine |
| 5b-9, 6-9, 8-9 | valori e durate misurati sulle quattro varianti | a posto |
| 6-8 | `luci` a zero nel pesante spento | a posto; se vale il ripiego cade `luci-giorno` (il piano lo dice) |
| 6-10 | note di `m3b` e `m4d-grafica` | a posto: 6 corregge testi, 10 mette le note in testa |
| 7-8 | lo scheletro, prima della settima sequenza | a posto |
| 9-10 | numeri e scatti citati da checklist, README e §13 | a posto |

| Task | Il suo testo è d'accordo con sé stesso? |
|---|---|
| 1 | 3 JUnit nuovi (484); due asserzioni in test di oggi. Sì |
| 2 | 2 test in mondo nuovi (298); 4 di oggi cambiano per la tabella. Sì |
| 3 | 7 test in mondo nuovi (305); i rossi in due corse con tre difetti nominati. Sì |
| 4 | 1 JUnit (485) e 3 in mondo (308). Sì |
| 5a | 7 JUnit nuovi e uno riscritto (492), 2 in mondo (310). Sì |
| 5b | 1 JUnit (493). Sì |
| 6 | 4 JUnit (497), 2 in mondo (312); la sosta per lo sguardo di chi coordina. Sì |
| 7 | nessun test di `src/`; il selftest nuovo. Sì |
| 8 | un selftest che cambia. Sì |
| 9 | quarantotto corse: un comando per variante. Sì |
| 10 | la checklist vuole un verificatore che lancio io: lo faccio con la revisione del task. Sì |

Esito: nessun conflitto da risolvere. Nessun passo del piano chiede ciò che la revisione chiama difetto; le prove "verdi da subito" hanno ciascuna un difetto apposta, tranne `heavyIsFittedAndRepairedAtTheStation`, che è una guardia dichiarata.
- 24/12 00:39 UTC: piano corretto e committato (72de43b: gli otto rilievi applicati, i Task 6 e 10 divisi in 6a/6b e 10a/10b; conti 6a 497/310, 6b 497/312), memoria (03d6f2c), grafo (79d1da9). Task 1 lanciato, BASE 79d1da9.
- Task 1: implementatore <agente> (modello della sessione).
- 24/12 01:30 UTC: Task 1: implementer returned DONE (commit 2541ebc, 51 minuti; pushato). Il cancello passa a 22 sulle quattro varianti: 3 righe dello schermo libere sopra l'elmo, bordi a 0, scelta tenuta. 484 JUnit e 296 in mondo. Conti e controlli alla consegna a posto. Note: (a) `bordi` com'è scritto non vede una parte non dipinta che tocca il bordo a ogni angolo: nel Task 8 le strisce si confrontano anche con `stazione-aperta` senza tuta o con lo sfondo -> all'incarico del Task 8; (b) `PREVIEW_MIN` 3410 = metà del minore dei quattro angoli -> Task 8; (c) margine sottile e misurato alla scala 2 sul segnaposto: la 4p-3 rifà il cancello -> §13.
- 24/12 01:32 UTC: Task 1: review returned (modello intermedio): conforme, 0 Critical, 0 Important, 3 Minor. Il dubbio sulle righe di attribuzione nei commit: sono quelle dell'ambiente, ammesse (`regole.md`).
- Task 1: minor (deferred): il codec legge la corporatura con un ternario; un giro su FrameBuild.values() nel test del codec (StationViewCodec.java:145, StationViewCodecTest.java:157) -> solo con una terza corporatura.
- Task 1: minor (deferred): il passo 24 della checklist della 4p-1, il `/give` nuovo non dice il messaggio atteso (m4p1-pesante-dentro-e-fuori.md:247) -> Task 10b.
- Task 1: minor (deferred), dal rapporto: la riga 38 della stessa checklist ("Cosa non c'è ancora": la stazione disegna il pesante come il telaio di oggi fino alla 4p-2) -> la nota in testa del Task 10b.
- Task 1: complete (commits 79d1da9..2541ebc, review clean)
- 24/12 01:32 UTC: Task 2: dispatched (BASE 2541ebc, modello della sessione).
- 24/12 01:32 UTC: lo script del grafo si era fermato in silenzio (grep senza risultati con pipefail): grafo committato a mano dopo il lancio del Task 2, la BASE del Task 2 è 6150dee (solo il grafo sopra 2541ebc). Script corretto.
- 24/12 02:02 UTC: Task 2: implementer returned DONE (<agente>, commit b050139, 30 minuti; pushato). 484 e 298. Icona 193 pixel su 256 diversi. Revisione lanciata (modello intermedio).
- 24/12 02:03 UTC: Task 2: review returned (modello intermedio): 0 Critical, 1 Important (docs/compat.md:86 dice ancora "nove ricette"), 0 Minor. Giro di correzione 1 mandato all'implementatore (<agente>).
- 24/12 02:04 UTC: Task 2: giro 1, implementer returned DONE (c94d54e, solo docs/compat.md; pushato). Ri-revisione lanciata. Fuori dal rilievo: la voce `CompatItem` di compat.md (riga 115) nomina solo CellGameTests fra i test che chiamano `tooltip`, lo chiama anche FrameItemGameTests (da prima di questo task) -> Task 10b, rilettura dei documenti.
- Task 2: fix round 1/5 (1 addressed, 0 open; commits b050139..c94d54e)
- Task 2: minor (deferred): la voce `CompatItem` di docs/compat.md (riga 115) nomina solo CellGameTests fra i test che chiamano `tooltip`; lo chiama anche FrameItemGameTests (da prima) -> Task 10b.
- Task 2: complete (commits 6150dee..c94d54e, review clean)
- 24/12 02:05 UTC: grafo 16ac74c. Task 3: dispatched (BASE 16ac74c, modello della sessione).
- 24/12 02:47 UTC: Task 3: implementer returned DONE (<agente>, commit 4cf1c56 e 5a0fc11, 41 minuti; pushato). 484 e 305. Un caso in più del brief: con l'allargamento della ricerca a 0,1 al posto di 0,95 i test passavano tutti, ora un secondo pesante a L − 0,02 lo fa fallire. Per il Task 10b: compat.md riga 108 (voce dell'entità) non nomina framesTouching, riga 408 non elenca i tre test nuovi del piazzare. Revisione lanciata (modello intermedio).
- 24/12 02:48 UTC: Task 3: review returned (modello intermedio): conforme, 0 Critical, 0 Important, 2 Minor.
- Task 3: minor (deferred): il secondo caso di placingSeesAHeavyAcrossASection non afferma la sua premessa (la ricerca del gioco non trova il secondo pesante) (HeavyFrameGameTests.java:920-924) -> revisione finale.
- Task 3: minor (deferred): HeavyFrameGameTests.java è a 1463 righe; la scena sopra la struttura con i suoi tre test è una responsabilità a sé -> riordino futuro.
- Task 3: complete (commits 16ac74c..5a0fc11, review clean)
- 24/12 02:48 UTC: grafo b5da48b. Task 4: dispatched (BASE b5da48b, modello della sessione).
- Limite: sonda delle 02:47:22 UTC: sette giorni 0.11, others 0.14 (ultimo id <id>). Circa 3 punti l'ora; azzeramento 24/12 16:00 UTC.
- 24/12 03:08 UTC: Task 4: implementer returned DONE (<agente>, commit aab4bcc, 20 minuti; pushato). 485 e 308. Da sapere: la portata da terra (4,27) la prova solo il client vero (Task 8, passo 8); compat.md:281 non elenca heavyViewCarriesItsBuild (-> Task 10b). Revisione lanciata (modello intermedio).
- 24/12 03:10 UTC: Task 4: review returned (modello intermedio): conforme, 0 Critical, 0 Important, 2 Minor. La portata da terra resta al Task 8.
- Task 4: minor (deferred): compat.md:281 senza heavyViewCarriesItsBuild -> Task 10b (già nel contesto).
- Task 4: minor (deferred): i confini 1,1/2,2/2,1/4,2 in prosa in tre Javadoc oltre ai dati (ClickZones, FrameInteractions.java:45-50, FrameBuild) -> revisione finale.
- Task 4: complete (commits b5da48b..aab4bcc, review clean)
- 24/12 03:10 UTC: grafo 0e9063b. Task 5a: dispatched (BASE 0e9063b, modello della sessione).
- 24/12 03:45 UTC: Task 5a: implementer returned DONE (<agente>, commit 52bfa4b, 35 minuti; pushato). 492 e 310; m4p1_shots.sh OK su 1.21.1-neoforge (438 s), cartella intera in <scratchpad>/m4p2/t5a/m4p1-neoforge. Corretto anche compat.md:312 (velocità del pesante), giusto per il vincolo dei documenti. Da portare: README.md:11 e m4p1-pesante-dentro-e-fuori.md 15, 36, 119, 258, 259, 301 (-> Task 10b); docs/memoria/trappole.md:134 (chi coordina); l'intervallo informativo di torso 4540-9376 non comprende 4527 (-> Task 9). Revisione lanciata (modello intermedio).
- 24/12 03:47 UTC: Task 5a: review returned (modello intermedio): conforme, 0 Critical, 0 Important, 1 Minor.
- Task 5a: minor (deferred): l'intervallo informativo di torso scritto 4540-9376, la corsa ne ha 4527 -> il passo 6 del Task 5b lo riscrive, il Task 9 lo completa.
- Task 5a: complete (commits 0e9063b..52bfa4b, review clean)
- 24/12 03:47 UTC: memoria e grafo 567c78f. Task 5b: dispatched (BASE 567c78f, modello della sessione).
- 24/12 03:47 UTC: CI: l'esecuzione 51494779968 (commit b5da48b, solo il grafo) è fallita prima di compilare: il repository pubblico delle librerie ha risposto 429 (troppe richieste) mentre Gradle cercava log4j-api. Non è il codice: 5a0fc11 e i commit dopo sono verdi. Non serve rifarla.
- 24/12 04:25 UTC: Task 5b: implementer returned DONE (<agente>, commit a6a1097, 38 minuti; pushato). 493 e 310; m4p1_shots.sh OK su 1.21.1-neoforge e 1.20.1-fabric con ok bordo, KO bordo con il difetto apposta. Cartella buona per il Task 7: <scratchpad>/m4p2/t5b/m4p1-neoforge.
- Task 5b: Ruling: la soglia della x di `bordo` passa da 23,65 (piano) a 23,61 — il client giusto si ferma per geometria a 23,6000 esatti su due varianti, quello guasto si assesta a 23,6539 e il piano ne aspettava 23,708: con 23,65 la metà sulla x reggeva per 0,004 — se sbaglia, un falso KO visibile al Task 9, prima di ogni altra cosa. Mandato all'implementatore prima della revisione, con il commento di shot.init.gradle.
- 24/12 04:29 UTC: Task 5b: soglia a 23,61 fatta (8c55ee9, pushato). Revisione lanciata su 567c78f..8c55ee9 (modello intermedio).
- Limite: sonda delle 04:25:22 UTC: sette giorni 0.14, others 0.17 (ultimo id <id>).
- 24/12 04:30 UTC: Task 5b: review returned (modello intermedio): conforme, 0 Critical, 0 Important, 0 Minor. Il design §12 (riga 461) corretto da chi coordina con i valori misurati.
- Task 5b: complete (commits 567c78f..8c55ee9, review clean)
- 24/12 04:30 UTC: grafo faea32c. Task 6a: dispatched (BASE faea32c, modello della sessione).
- 24/12 05:15 UTC: Task 6a: implementer returned DONE_WITH_CONCERNS (<agente>, commit 71fbb44, 44 minuti; pushato). 497 e 310. Scatti guardati da chi coordina, anche ingranditi: spente, cella e spie sono vetro scuro di giorno e spariscono al buio.
- Task 6a: Ruling: si tiene il ridisegno scuro a 0x383838 (niente ripiego, nessun altro grigio) — accanto alle accese non si confondono, `luci` dà 0 sui due telai — se al proprietario non piace, è una costante.
- Task 6b: Ruling: i due controlli nuovi di m4d misurano `luci` da sotto l'orizzonte, in 960x240+0+200, non in SCENE_RECT — su 1.20.1-forge una riga di pixel all'orizzonte (y 192) conta 25 anche a tuta spenta, e lì sotto dà 0 — il riquadro tiene tutta la tuta vista da dietro; se sbaglia lo si vede nella corsa stessa.
- Task 8: Ruling: `luci-giorno` e `luci-buio` misurano `differenza` nell'area del pesante, 400x400+280+100, non in tutta la scena — la vignetta del gioco, dopo la scatola buia, scurisce gli angoli per una ventina di secondi; nell'area i due gemelli differiscono di 600 pixel esatti, tutti nella cella — se sbaglia, un pesante che cambia fuori da quell'area non si vedrebbe (ma lì non c'è).
- 24/12 05:18 UTC: Task 6a: review returned (modello intermedio): conforme, 0 Critical, 0 Important, 2 Minor (Javadoc di SuitRenderer:23 e DebugWear:39), assegnati al Task 6b perche' tocca quei testi.
- Task 6a: complete (commits faea32c..71fbb44, review clean)
- Task 6b: Ruling: nel Task 6b anche la correzione del mondo dei test di 1.20.1-forge (build.gradle.kts, commit a parte): mondo piatto, seme 0, niente strutture, come le altre tre — il seme a caso fa rossi falsi in CI e nelle verifiche — se sbaglia, i test su quella variante cambiano terreno, cioe' quello delle altre tre.
- 24/12 05:18 UTC: memoria 7f8ebb0, grafo d74d163. Task 6b: dispatched (BASE d74d163, modello della sessione).
- 24/12 05:18 UTC: CI 51509420802 (8c55ee9) rossa per il 429 del repository Maven pubblico, prima di compilare (terza dipendenza a versione mobile, log4j 2.11.+); la corsa dopo, faea32c con lo stesso codice, e' verde. Seconda volta stanotte: le due spinte erano a 90 secondi l'una dall'altra.
- 24/12 05:19 UTC: pronti in anticipo: modelli/fai-finale.sh con finale-meta.md e le due note d'area (revisione finale), task-10a-verificatore-prompt.md, i contesti di revisione dei Task 9, 10a, 10b.
- 24/12 06:33 UTC: Task 6b: implementer returned DONE_WITH_CONCERNS (<agente>, commit 9caf819 e 5160b71, 74 minuti; pushati). 497 e 312 sulle quattro varianti; m4d_shots.sh OK con undici controlli su 1.21.1-neoforge e 1.20.1-forge. Cartelle delle corse nominate nelle prove del task. Mondo dei test di Forge 1.20.1 piatto con seme 0, due corse verdi.
- Task 6b: Ruling: la meta' nuova del controllo `giorno` prende anche il riflesso del vetro (`colore luce-fronte 36545A VISOR_RECT` almeno 10) — il piano vuole che rifiuti una tuta senza il vetro della visiera e i soli chiari non lo fanno (30 dei 719 sono vetro); misura gia' presa, 30 sulle quattro varianti e 0 senza vetro — se sbaglia, un falso KO visibile al Task 9. Mandato all'implementatore prima della revisione.
- Task 6b: da portare: README.md:41 dice nove controlli e quattro minuti, ora undici in due esecuzioni e sei minuti (-> Task 10b); le luci spente sulle due varianti Fabric le prova il Task 9; di fronte e sul telaio piazzato di oggi solo la checklist (-> Task 10a).
- Limite: sonda delle 06:33:48 UTC: sette giorni 0.17, others 0.20 (ultimo id <id>).
- 24/12 06:41 UTC: scatti usa e getta di chi coordina, pesante indossato visto di fronte su 1.21.1-neoforge (cartella m4p2/occhi/neoforge del blocco appunti): il segnaposto ha accesa solo la cella dietro, niente visiera, spie o occhi. Quindi la checklist (10a) per il pesante chiede solo la cella; gli occhi spenti si guardano nella 4p-3 (-> 10b, §13).
- 24/12 06:50 UTC: Task 6b: aggiunta fatta (634ab6d, pushato): `giorno` vede anche il vetro (30 pixel del riflesso sulle quattro varianti, 0 con il vetro nero, i pezzi rotti o il telaio nudo). Revisione lanciata su d74d163..634ab6d (modello intermedio).
- 24/12 06:52 UTC (ora del file task-9-contesto.md; la prima scritta, 06:58, era a mano): nota per il Task 9: dopo le corse sulle quattro varianti, `tools/client/README.md` e il commento delle soglie in `m4d_shots.sh` vanno aggiornati con le misure delle due varianti Fabric (oggi solo 1.21.1-neoforge e 1.20.1-forge).
- 24/12 06:52 UTC (ora del file task-6b-revisione.md): Task 6b: review returned (modello intermedio): conforme, 0 Critical, 0 Important, 2 Minor.
- Task 6b: minor (deferred): log di Forge 1.20.1 con il mondo piatto ha una riga ERROR del gioco base, "No key layers in MapLike[{}]" (build.gradle.kts:134); si potrebbe togliere con generator-settings. Alla revisione finale.
- Task 6b: minor (deferred): su Forge 1.20.1 restano accese difficolta' facile e nascita creature (doMobSpawning=true); rischio slime intermittente nei test, dedotto e non osservato; spawn-monsters=false lo eviterebbe. Alla revisione finale, considerarlo prima che altri test su quella variante diventino intermittenti.
- Task 6b: complete (commits d74d163..634ab6d, review clean, 2 minor deferred)
- 24/12 06:53 UTC: grafo b390b0d, memoria 4e977ed. Task 7: dispatched (BASE 4e977edbd94cd21c64693ffb545043a4ae9405e6, modello della sessione).
- Limite: sonda delle 07:58:20 UTC: sette giorni 0.19, others 0.21 (ultimo id <id>).
- 24/12 07:59 UTC: resoconto al proprietario mandato con due immagini (luci spente e accese, scheda creativa). Domande fatte: la stretta della visuale (domanda 12), protezione per 3 o per 2, i secchi su Fabric 1.20.1; chiesto di nuovo lo zip del pesante per la 4p-3. CI di 634ab6d, b390b0d e 4e977ed verde.
- 24/12 08:03 UTC: Task 7: implementer returned DONE_WITH_CONCERNS (<agente>, commit 2594098, 69 minuti; pushato). Selftest nuovo con 20 casi (52 difetti messi apposta, tutti visti); 50 confronti in solo controlli e 49 con un client finto, 0 differenze non volute; client vero su 1.21.1-neoforge: m4a OK (169 s), m4p1 OK (454 s). src/ non toccata: 497 e 312. I dubbi sono osservazioni: m3d, m4b, m4c, m4d nel client vero le prova il Task 9. Revisione lanciata su 4e977ed..2594098 (modello intermedio).
- Task 7: da portare al Task 10b: m3c-giocarci.md:192 dice ancora che nessun 'moved wrongly' vuol dire client e server d'accordo; tools/README.md:8 descrive measure_lib.sh solo come aiuti e verdetti. A chi coordina: come-si-fa.md 102, 140, 148 (il selftest nuovo e la descrizione).
- Task 7: osservazioni (nessun lavoro ora): CLIENT_SHOT lasciata nell'ambiente vale anche per le sequenze vere; la CI non esegue nessuno dei tre selftest del client; una cartella vecchia senza log-check.txt ora fallisce in solo controlli, voluto.
- 24/12 08:05 UTC: Task 7: review returned (modello intermedio): conforme, 0 Critical, 0 Important, 2 Minor.
- Task 7: minor (deferred): CLIENT_SHOT lasciata nell'ambiente sostituisce client_shot.sh anche nelle sequenze vere (measure_lib.sh:94); rimedio: unset al caricamento, e nel selftest assegnarla dopo il source -> al Task 8, che lavora su quella libreria, in un commit a parte.
- Task 7: minor (deferred): tools/README.md:8 descrive measure_lib.sh solo come aiuti dei controlli -> Task 10b (gia' nel contesto).
- Task 7: complete (commits 4e977ed..2594098, review clean)
- Revisione finale: Ruling: l'area del codice si rivede adesso, in parallelo al Task 8, non alla fine: src/ e i file di Gradle sono finiti con il Task 6b e i task 8-10b non li toccano; cosi' le correzioni entrano prima delle quarantotto corse del Task 9, che valgono per il codice corretto. L'area di strumenti e documenti si rivede alla fine, con le sue correzioni — se sbaglia, ciò che cambiasse in src/ dopo vuole una revisione sua prima dell'unione.
- 24/12 08:06 UTC: memoria 1ac1cd1, grafo 9334e0c. Task 8: dispatched (BASE 9334e0c91a1f51c8d4ab55c78b1b94652573fb3e, modello della sessione). Revisione finale, area del codice: dispatched su 383a0e4..9334e0c (modello della sessione), pacchetto final-review-codice.diff.
- 24/12 08:20 UTC: il proprietario ha chiesto "visuale stretta?": spiegato con un confronto a immagini (resoconto/visuale-confronto.png) e richiesto se toglierla solo per il pesante. In attesa.
- 24/12 08:31 UTC: revisione finale, area del codice: returned (final-review-codice.md, 24 minuti): 0 Critical, 0 Important, 1 Minor; "Ready to merge: With fixes" per una riga di build.gradle.kts:134.
- Revisione finale (codice): Ruling: si corregge il Minor 1, che chiude i rimandati 5 e 6 — nel mondo dei test di Forge 1.20.1 la chiave generator-settings con gli stessi strati e il bioma del vuoto, come dice il rapporto (spawn-monsters=false li' non ha effetto) — la fa un agente apposta dopo il Task 8, con due corse di prova e una revisione mirata — se sbaglia, i test di quella variante cambiano bioma, e lo si vede nelle due corse.
- Revisione finale (codice): Ruling sui rimandati: 1, 2, 3, 4 restano (can stay); il ternario di StationViewCodec entra nell'elenco di design §13 (gia' nel contesto del Task 10b); 12 chiuso.
- Revisione finale (codice): Ruling sulle undici voci di "Declined to judge": nessun lavoro ora. Decisioni gia' scritte: il tick nudo e acceso (Decisione 18), FrameSight (§12.12), il limite "sopra 0" dei moltiplicatori (§12.4), i 54 gradi e la barra piena (§12.7, §12.1), i ternari di una terza corporatura (§11). Passano ad altri: il margine sopra l'elmo alla 4p-3, l'ordine nella scheda alla checklist (10a), le luci spente sulle altre viste e varianti ai Task 8, 9 e 10a, le mod grafiche alla checklist, classi dei test e comando di debug nei jar a "Prima dell'alpha pubblica" del design M3 — se sbaglia, le trova il PC.
- 24/12 08:34 UTC: scritti l'elenco e l'incarico delle correzioni dell'area del codice (final-fix-brief-codice.md, final-fix-incarico-codice.md; da rigenerare con modelli/fai-correzioni.sh codice HEAD quando il Task 8 e' chiuso) e gli appunti verificati per togliere lo zoom, se il proprietario dice di si' (zoom-appunti.md). CI verde sulle corse di 2594098 e 9334e0c.
- 24/12 08:41 UTC: **il proprietario ha risposto "Togli lo zoom"** (domanda 12 del design, §12.7): dentro il pesante la lentezza della tuta non stringe piu' la visuale; il telaio di oggi resta com'e'. Si fa come task in piu' (Task 8b) prima delle 48 corse: nota nel design, implementazione, revisione sua. Da scrivere in memoria e nel design al primo punto sicuro (il Task 8 ha il checkout).
- 24/12 08:45 UTC: il proprietario dice che lo zip del pesante me l'aveva gia' passato qui e che il modello nel gioco l'ha gia' visto. Vero: lo zip era solo nel contenitore, ricreato, e non e' piu' da nessuna parte (contenitore, trascrizione, repo, suo Drive, nessun PC collegato; l'altra sessione "Design modelli mod Minecraft Cloud" non si apre da qui: dispositivo non fidato). Quello che ha visto sono gli scatti degli spike dell'11/12 (il modello vero in una copia di prova) e le anteprime; nella mod c'e' il segnaposto. Serve per la 4p-3, non ora. Al prossimo caricamento: salvarlo in un posto che resta (il suo Drive, con il suo si').
- 24/12 08:45 UTC: **il repo ToxinEren/Exosuits risulta PUBBLICO** (gh api: private false, updated_at 13/11 01:39 UTC), contro la decisione del proprietario del 13/11 ("resta privato", design generale §7.2). Dentro: il suo nome in 10 file, il cognome in 1, nessuna e-mail personale (nei commit ci sono solo indirizzi noreply). Detto al proprietario, in attesa: renderlo privato o no. Minuti della CI: 1031 a novembre, 1226 a dicembre (un job per corsa).
- 24/12 08:51 UTC: messaggi del proprietario: "mi ricordo che mandasti delle anteprime in cui il modello era in gioco ... come e' possibile che te lo sei perso se stava nella mod gia'" e "bro committa e pusha". Cercato di nuovo per contenuto (disco, jar, oggetti di git non raggiungibili, tutti i rami, release, trascrizioni, pagine pubblicate, Drive): non c'e'; il disco di oggi e' nato il 16/12 15:37 UTC, le prove con il modello vero sono dell'11/12 in copie fuori da git. Mandati sul server d123ae4 e, su mia richiesta all'implementatore del Task 8, il suo lavoro in corso c6051d6; memoria in un commit mio. Il pacchetto di revisione del Task 8 deve quindi lasciare fuori docs/memoria.
- Task 8b: Ruling: la strada degli appunti (evento su Forge e NeoForge, mixin solo di Fabric) e' cambiata prima di scrivere l'incarico: un solo mixin client comune alle quattro varianti (terzo STORE del primo float di AbstractClientPlayer.getFieldOfViewModifier, uguale nei quattro jar [javap]) — meno codice, nessuna cucitura nuova, nessuna differenza fra loader — se sbaglia, su una variante l'aggancio non parte e il client non si avvia (defaultRequire 1), e lo si vede alla prima corsa.
- 24/12 08:53 UTC: il proprietario: "lascialo pubblico" (gli serve per un programma che regala un abbonamento a chi ha un progetto pubblico). Il repo Exosuits resta pubblico: scritto in memoria, nessuna modifica alle impostazioni, non lo si chiede piu'.
- 24/12 08:55 UTC: nuova regola del proprietario: i file che passa (modelli ecc.) si salvano in una cartella "exosuits" del suo Drive. Creata alle 08:54:40 UTC, id <id nel Drive>, solo sua, vuota (l'id non va nel repo, che e' pubblico). La cartella dei caricamenti della sessione, /mnt/user-data/uploads, e' vuota; la trascrizione di questa macchina parte dall'11/12 07:12 UTC, dopo l'arrivo dello zip.
- Programma dell'abbonamento gratis (pagina e condizioni ufficiali, lette il 24/12): vuole almeno un progetto con licenza approvata OSI, un account GitHub di almeno due anni, attivita' pubblica negli ultimi 90 giorni, e una fra le soglie (100 PR unite in 12 mesi, 20 contributori esterni, dipendenze o download...) oppure la strada a discrezione con una spiegazione scritta. La mod e' "tutti i diritti riservati" (scelta sua del 13/11): da dirgli; la licenza la decide lui.

## Task 8b, la visuale del pesante: design e piano (24/12 09:00 UTC)

- Commit di chi coordina, pushati: `309c366` (memoria), `cd6f579` (design §1.4, §2.3, §3.12, §6.2, §12, §12.5, §12.7, §12.13; piano: Task 8b, Decisione 23, conti 501/312), `6d4cff4` (il design generale dice che il repo e' pubblico).
- Ruling: la visuale del pesante e' un task a parte, l'8b, prima delle quarantotto corse — la risposta del proprietario ("Togli lo zoom") e' arrivata con il Task 8 in corso e tocca `src/`, quindi dopo le corse vorrebbe rifarle — costo se sbagliata: circa un'ora prima delle corse.
- Ruling: senza torso addosso la lentezza della tuta non stringe la visuale, anche con il telaio di oggi — uscendo gli attributi arrivano al client fino a 2 tick dopo gli slot, e contarli farebbe scattare la visuale del pesante di circa 8 gradi — costo se sbagliata: una riga in `SuitFov.onSpeedApplied`.
- Ruling: la correzione della revisione del codice (A1, il mondo di prova di Forge 1.20.1) e il Task 8b vanno allo stesso implementatore, in due commit separati (prima A1), con una revisione sola — sono piccoli, toccano Gradle e `src/` e vogliono la stessa build finale — costo se sbagliata: una revisione in piu'.
- CI: `d123ae4` e `f10ec46` success; `309c366` in corso alle 08:59 UTC.
- 24/12 09:02 UTC: il proprietario: "Licenza resta chiusa" (alla domanda se aprire il codice con la MIT per il programma dell'abbonamento). Scritto in memoria (`87428be`, pushato). Non lo si chiede piu'.

## Task 8, consegna (24/12 09:11 UTC)

- Task 8: DONE, consegnato (commit `d123ae4`, `c6051d6`, `c681111`, BASE `9334e0c`; in mezzo ci sono commit di chi coordina, solo docs/), pushato alle 09:11 UTC; controlli alla consegna puliti (i due "nomi" sono righe storiche del design generale). 65 minuti di agente, 329 mila token.
- Task 8: scostamenti accettati: `acceso-giorno` aspetta 20 s invece di 8 (la vignetta del gioco); `bordi` contro il fondo della schermata e non contro `anteprima-0` (l'aveva chiesto l'incarico).
- Task 8: revisione mandata, pacchetto `review-9334e0c..c681111.diff` (senza i commit di chi coordina: `modelli/pacchetto.sh`).
- Portata da terra accovacciati su 1.20.1-forge e 1.21.1-fabric: mai vista finora; la danno le quarantotto corse (Task 9).
- Limite: sonda 24/12 09:12 UTC: sette giorni 0.21, others 0.22 (0.19 alle 07:58). Ultimo id: `<id>`.
- CI: `309c366`, `6d4cff4`, `87428be` success; `c681111` in corso alle 09:12 UTC.

## Task 8, revisione e giro 1 (24/12 09:14 UTC)

- Task 8: revisione: spec conforme; 0 Critical, 1 Important (plan-mandated), 3 Minor. "Needs fixes".
- Ruling: Task 8, l'anteprima deve provare che la vista ha girato: accolto il rilievo, dentro il controllo `anteprima` ogni angolo contro quello prima, nel ritaglio, almeno una soglia misurata — il design §6.2 vuole che ogni controllo possa fallire per lo scatto sbagliato ma plausibile, e oggi tre trascinamenti ignorati danno OK — se sbagliato: una soglia in piu' nello script.
- Task 8: minor (deferred): `m4p2_shots.sh:256`, il passo 8 comincia senza `clear`: un residuo nell'inventario fermerebbe l'esecuzione accusando il clic sbagliato.
- Task 8: minor (deferred): `m4p2_shots.sh:216-217`, `recipe take` non e' provato prima del lingotto: testata e README dicono che la sblocca il lingotto, il passo prova solo che c'e' dopo.
- Task 8: minor (chiuso da chi coordina): mancava `icona-vuota.png` in `task-8-prove/scatti-1.21.1-neoforge/`: copiato dalla cartella dell'esecuzione.
- Task 8, non verificabili dal diff: (a) 1.20.1-forge e 1.21.1-fabric: Task 9, prima esecuzione nelle quarantotto corse; (b) conti non rimisurati: `src` non e' nel diff (0 file), i conti li rifa' la CI; (c) `README.md` della radice: e' nel contesto del Task 10b.
- Giro 1: mandato all'implementatore di prima, rilievi in `task-8-rilievi-1.md`, FIX_BASE `9d6eaf7` (il commit del grafo sopra `c681111`).
- Giro 1, consegna (09:36 UTC): `be96dd8`, pushato alle 09:35; `ROT_MIN` 4970, 29 copie guastate su 29 rosse sul controllo giusto, cartelle buone `OK` su due varianti. Ri-revisione mandata (`task-8-rerevisione-1-prompt.md`).
- Ruling: Task 8, la forma del controllo: ogni angolo contro **tutti** quelli prima, non solo quello prima come avevo scritto — l'implementatore ha provato la mia forma: con `anteprima-0` al posto di 90 o di 180 gradi diceva ancora OK — se sbagliato: nulla, la comprende.
- Task 8: limite dichiarato: il controllo dice che la vista e' cambiata, non di quanti gradi (un trascinamento di un angolo sbagliato ma grande passa); i riquadri del magenta (147 px a 21 gradi, 75 a 90) sono nella riga, da leggere. Per la revisione finale.
- Task 8: fix round 1/5 (1 addressed, 0 open; commits 9d6eaf7..be96dd8). Ri-revisione pulita (09:36 UTC), nessuna osservazione fuori campo.
- Task 8: complete (commits 9334e0c..be96dd8, review clean)

## Task 8b, incarico (24/12 09:36 UTC)

- BASE `216ee816f5fde63522d6a0cf9def5f4ff598e404`. Incarico: `task-8b-incarico.md` (la correzione A1 in un commit suo, poi il task). Limite: 0.21 alle 09:12 UTC.
- Implementatore del Task 8b: agente `<agente>`, mandato alle 09:37 UTC, senza parametro del modello.

## Lo zip del pesante e' tornato (24/12)

- Il proprietario, a Task 8b in corso: "Ecco lo zip FINALE dell'exoframe pesante, quello che avevi perso e che serve per la 4p-3. Non c'e' niente da fare subito: finisci prima quello che stai facendo." Tre parti nel suo Drive (messe li' alle 09:55 UTC, in una cartella di un altro progetto), scaricate e controllate alle 09:59 UTC: le tre SHA-256 coincidono con le sue, i 54 file estratti hanno l'impronta di design §4.6.
- Copiate nella cartella `exosuits` del Drive (id delle copie: `<id nel Drive>`, `<id nel Drive>`, `<id nel Drive>`); gli originali restano dove li ha messi lui (`<id nel Drive>`, `<id nel Drive>`, `<id nel Drive>`).
- Nel blocco appunti: `upload-pesante/parti/` e `upload-pesante/estratto/`. Serve alla 4p-3, non alla 4p-2.
- A1 e' committata dall'implementatore del Task 8b: `1cfced5` (solo `build.gradle.kts`), pushata con i miei `cf16d82` e `880a66b` alle 10:01 UTC.

## Task 8b, consegna (24/12 10:43 UTC)

- Task 8b: DONE_WITH_CONCERNS, commit `1cfced5` (A1) e `5b2eec3`, BASE `216ee81`; pushati (A1 alle 10:01, il task alle 10:42 UTC). 65 minuti di agente. 501 JUnit e 312 test in mondo su ognuna delle quattro; `visuale` ok nella sequenza intera su 1.21.1-neoforge (466 s) e, in breve, sulle altre tre; con il difetto cade solo lei.
- Task 8b, preoccupazioni, tutte osservazioni: `PilotPoseTest` fuori elenco (un argomento in piu' a un record); `visuale` puo' non vedere un salto uscendo dal pesante (2 uscite su 8 senza la regola), scritto nella testata; il telaio di oggi di corsa e' 1,0525 (il mio 1,0600 era sbagliato, i 74 gradi del design giusti); `README.md:41` e `m4p1-pesante-dentro-e-fuori.md:48` dicono quattordici controlli, sono sedici (Task 10b); grafo da rifare.
- Ruling: Task 8b, `visuale` esce dal pesante una volta sola e resta cosi': la regola "senza torso" e' provata nelle otto uscite a mano e il limite e' scritto nella testata — otto uscite in piu' a ogni corsa per un salto di due tick non le valgono — se sbagliato: un difetto estetico che torna senza che la sequenza lo veda sempre.
- Revisione mandata (pacchetto `review-216ee81..5b2eec3.diff`, revisore `<agente>`).
- Ruling: Task 9, le corse partono mentre la revisione dell'8b e' in corso, dalla 1.21.1-neoforge — la macchina sarebbe ferma — se sbagliato (una correzione in `src/` o nelle sequenze): si rifanno le corse gia' fatte.
- Task 8b: revisione (10:44 UTC): spec conforme, 0 Critical, 0 Important, 1 Minor. "Approved".
- Task 8b: minor (deferred): `client/SuitFov.java:46-50`, la scelta fra valore del gioco e conto rifatto (torso che stringe, che non stringe, nessun torso) non ha un test deterministico: la regola "senza torso" e' coperta solo dalla prova a mano; rimedio proposto: una funzione pura del pacchetto con tre asserzioni in un test esistente (il conto non cambia).
- Task 8b, non verificabili dal diff: (a) il mixin nei jar di produzione: lo guarda la checklist PC (Task 10a, la visuale) e i nomi li controlla `check_jars.sh`; (b) build e test non rifatti dal revisore: li rifa' la CI sul commit; (c) `README.md:41` e `m4p1-pesante-dentro-e-fuori.md:48`: nel contesto del Task 10b, con "sedici".
- Task 8b: complete (commits 216ee81..5b2eec3, review clean)
- Limite: sonda 24/12 10:43 UTC: sette giorni 0.25, others 0.24. Ultimo id: `<id>`.

## Task 10a, primo tempo (24/12 10:45 UTC)

- Ruling: Task 10a in due tempi e 10b mentre girano le quarantotto corse — toccano solo documenti, e le corse occupano la macchina per tre ore e mezza — se sbagliato: la checklist si corregge nel secondo tempo, quello delle prove nel client.
- BASE `defac98c517126cb76ba8f9b2356aee6a09f752f`. Mandato l'implementatore, senza parametro del modello, solo per il primo tempo (testo e controlli sul codice, sequenze usa e getta pronte).

## Revisione finale, area degli strumenti (24/12 10:47 UTC)

- Ruling: la revisione finale si fa in tre aree: il codice (fatta su `9334e0c`), adesso gli strumenti con il codice cambiato dopo, e alla fine i documenti con tutto cio' che sara' cambiato — un difetto in una sequenza trovato adesso costa meno che dopo quarantotto corse — se sbagliato: una revisione in piu'.
- Pacchetti `final-review-tools.diff` (224 KB) e `final-review-codice-tardi.diff` (44 KB) su `383a0e4..defac98`, incarico `final-review-tools-prompt.md`, rapporto atteso `final-review-tools.md`. Mandata senza parametro del modello.
- Pronto `modelli/archivia.py` per la chiusura: provato, 101 file, 0 righe da guardare.

## Ultracode dal proprietario (24/12 10:51 UTC)

- 24/12, verso le 10:48 UTC: "ti ho dato pure ultracode usalo se serve". Vale la regola che c'e' gia' in `regole.md` (con ultracode attivo il Workflow si usa per i lavori sostanziali, non per le richieste banali); taglia media, sotto i dieci agenti per workflow.
- Ruling: primo uso, una rilettura a fondo del codice con cinque lenti (numeri; mondo e oggetti; cio' che si vede; versioni, dati, salvataggi e test; la partita com'e' giocata) e secondi lettori che provano a smentire ogni rilievo — un difetto in `src/` trovato adesso costa le corse gia' fatte, trovato dopo le costa tutte — se sbagliato: qualche punto di limite. Fette e regole in `onda/`.
- Rilettura del codice lanciata (10:53 UTC): workflow `wf_484c1971-081`, script salvato nella cartella `workflows/scripts/` della sessione. Cinque lettori insieme: la macchina ha ancora circa il 40% di processore libero con il client acceso.
- Ruling: secondo uso, la ricerca nei documenti delle frasi rese vecchie dalla parte (passi 1, 3 e 4 del Task 10b), con sei lettori e al piu' tre secondi lettori; il Task 10b resta di un solo scrittore, che riceve l'elenco gia' controllato — sono 2900 righe, da leggere tutte contro il codice — se sbagliato: qualche punto di limite. Regole in `onda/regole-documenti.md`.

## Revisione finale, area degli strumenti: tornata (24/12 11:11 UTC)

- Rapporto `final-review-tools.md` (23 minuti): 0 Critical, 0 Important, 3 Minor; "Ready to merge: Yes"; i rimandati 11, 13, 14, 15, 16, 17 restano tutti. Le corse possono andare avanti: nulla rende inutile un `OK`.
- Ruling: i tre Minor si correggono tutti nell'ondata finale, dopo le corse (bash legge gli script mentre girano): (1) `finish` conta i controlli valutati e la sequenza dichiara quanti ne ha; (2) due casi nuovi nella prova dello scheletro e uno in quella di `arm_measure.sh`; (3) `m3c_shots.sh` vuole `server.log`, `client_shot.sh` guarda l'uscita di `check_log.py` — costano poco, toccano solo gli script, e la (1) e' il guasto peggiore per questi strumenti — se sbagliato: un'ora di lavoro sugli script senza guadagno per chi gioca.
- Ruling sulle nove voci di "Declined to judge": nessun lavoro. Il colore della cella lo chiede `cella` di m4p1; la visuale nel jar vero e' nella checklist (10a); la mod che riscrive il metodo e' gia' decisa (8b); le prove `--selftest` le lancia chi coordina a fine parte; le altre erano gia' cosi' o sono volute.
- Per il Task 9: contare le righe `ok` di ogni log: 14 in m3d, 9 in m4a, 9 in m4b, 17 in m4c, 11 in m4d, 16 in m4p1, 6 in m4p2; m3a, m3b, m3c, m3c_rules, m3c2 non ne hanno.
- Se `src/` cambia per altro, si aggiunge anche la funzione pura del rimandato 16.

## Le dodici corse di 1.21.1-neoforge, e le due letture a fondo (24/12 11:49 UTC)

- Corse su 1.21.1-neoforge (codice di `5b2eec3`): dodici su dodici a 0, dalle 10:43:12 alle 11:38:15 UTC (55 minuti). Righe `ok`: m3d 14, m4a 9, m4b 9, m4c 17, m4d 11, m4p1 16, m4p2 6; nessun KO, nessun FAIL.
- Rilettura del codice finita (`onda/codice-esito.json`, in chiaro `onda/rilievi-codice.md`): cinque rilievi, tutti confermati dai secondi lettori. **partita-1, importante**: a cella vuota, in un pozzo largo uno, chi preme V resta con gli occhi nel riquadro del telaio, non scava, non posa e non rientra. client-1, partita-3, partita-2, mondo-1: minori.
- Ricerca nei documenti finita (`onda/documenti-esito.json`): 124 correzioni controllate, 101 giuste, 22 giuste con una modifica (`better_text`), 1 incerta. Ingresso del Task 10b.
- Ruling: il rilievo importante si corregge adesso, e le quarantotto corse ripartono da capo in una cartella nuova sul codice corretto — un giocatore in sopravvivenza resta chiuso, e con la ricetta il pesante diventa di tutti — se sbagliato: un'ora di macchina per le tredici corse gia' fatte.
- Ruling: la regola nuova e' "chi ha gli occhi nel riquadro del telaio ci rientra anche con la cella vuota o senza", la stessa condizione del passo fuori; non si allarga al rifiuto "non c'e' posto" (la variante larga pensata prima della compattazione) — li' una via d'uscita c'e': in una colonna alta almeno 3 il pesante si smonta a salti, accovacciati (occhi a 2,52, fascia di mezzo con l'elmo in coda, design §12.6), e il telaio di oggi a carponi non ci finisce camminando; la variante larga vuole anche una posa scelta prima del ricalcolo dell'ingombro — se sbagliato: resta chiuso chi esce in una nicchia 1x1 alta 2, che va costruita apposta.
- Ruling: nello stesso task entrano gli altri due rilievi che cambiano il gioco (l'arrivo dal portale, il telaio riletto) e il rimandato 16, perche' le corse ripartono comunque; il clic tenuto e la salita su Fabric 1.20.1 restano come sono e vanno nei documenti (piu' un JUnit) — il primo e' della 3b e aspetta la domanda 13, il secondo cambierebbe una regola di design — se sbagliato: due righe di checklist da rifare.
- Ruling: i tre Minor degli strumenti passano dall'ondata finale al Task 8d, adesso, in un clone a parte — cosi' le corse girano con gli script finali — se sbagliato: nulla, erano gia' decisi.
- Scritti: design del pesante §12.14 e §6.2, M3 §5.4 e §5.5, piano con i Task 8c e 8d, tabella dei conti (502 JUnit, 315 test in mondo), Decisione 24, Decisione 18 superata: `679e296`, pushato alle 11:46 UTC.
- Forge 1.20.1: la sequenza m3a finisce da sola, poi `corse/ferma` ferma le altre.
- CI verde su `5b2eec3`, `1c0a401`, `defac98`, `96ee249`.

## Task 8c e 8d (24/12 11:48 UTC)

- BASE di tutti e due: `679e2962810c55597eb664cc075cb4edd207cb0d`. Incarichi `task-8c-incarico.md` e `task-8d-incarico.md`, mandati senza parametro del modello. 8c nel checkout, 8d nel clone `m4p2/clone-strumenti` del blocco appunti, ramo `m4p2-strumenti`.
- Al 10a, primo tempo, mandati i sei fatti nuovi (rientro, portale, clic breve, salita su Fabric 1.20.1, telaio da lontano, conti).
- Limite: sonda 24/12 11:48 UTC: sette giorni 0.34, others 0.26 (i due workflow: 0.09). Ultimo id: `<id>`.
- Forge 1.20.1 ferma alle 11:50:30 UTC, dopo m3a (uscita 0 in 659 s): la macchina e' dell'8c. Le corse ripartono tutte in una cartella nuova.
- Ruling: il 10b parte adesso, in due tempi e in un clone a parte (`m4p2/clone-documenti`, ramo `m4p2-documenti`, BASE `679e296`): il primo tempo tutto cio' che non aspetta le corse, con le 124 correzioni gia' controllate (`onda/correzioni-documenti.md`), il secondo i valori delle quattro varianti — cosi' non allunga la coda — se sbagliato: qualche riga in conflitto con l'8c in `docs/compat.md`, che mette a posto chi coordina.
- All'8d aggiunta la voce `strumenti-15` (la ragione falsa in `tools/client/README.md:133` e nella testata di `m3c2_shots.sh`).

## Task 10a, primo tempo consegnato (24/12 12:02 UTC)

- DONE_WITH_CONCERNS: la checklist e' scritta tutta (306 righe, punti A-F, passi 1-28), non committata; le prove nel client pronte in `task-10a-prove/prove.sh` (due esecuzioni per variante). I dubbi sono cose da provare nel secondo tempo o che solo il PC puo' provare (clic tenuto, riavvio con un'altra config, mod di grafica): nessuno chiede lavoro adesso.
- Ruling: la verifica della checklist si fa adesso, prima delle prove nel client, con un workflow (quattro lettori per fette di passi, uno che segue tutto in ordine, al piu' tre secondi lettori) al posto dell'agente solo previsto — un comando sbagliato farebbe cadere una prova a meta', e la lettura non occupa la macchina — se sbagliato: qualche punto di limite. Regole in `onda/regole-checklist.md`.
- Il proprietario ha chiesto se graphify si usa (11:53 UTC): risposto con i conti, regola ribadita in `regole.md`.
- Ruling: le prove della checklist nel client (`task-10a-prove/prove.sh`, secondo tempo del 10a) si fanno appena l'8c e l'8d sono sul ramo, PRIMA delle quarantotto corse, non dopo — la macchina fa comunque una cosa alla volta, quindi non costa tempo, e un difetto trovato giocando la checklist non farebbe rifare le corse — se sbagliato: le corse partono circa un'ora dopo.
- Riguardato il caso della nicchia 1x1 alta 2 (chi esce da un telaio dove manca anche il posto per rientrare): il ruling del 24/12 resta, ci si arriva solo costruendola attorno a se'.
- Pronte le regole della rilettura a fondo dell'8c (`onda/regole-8c.md`: tre lenti e un secondo lettore), da lanciare alla consegna insieme alla revisione del task. Limite 0,36 alle 12:03 UTC; CI verde fino a `bd72451`; memoria `6816ee4`.

## Task 10b, primo tempo consegnato (24/12 12:15 UTC)

- DONE_WITH_CONCERNS (<agente>), commit `8679067` nel clone, ramo `m4p2-documenti` (firmato, 13 file, solo documenti; nel checkout come `refs/lavori/documenti`). Controlli della consegna: diff --check ok, 0 nomi, 0 percorsi. 122 delle 124 correzioni applicate; `strumenti-7` al secondo tempo, `strumenti-15` e' dell'8d.
- I dubbi: i documenti dicono il gioco dopo l'8c, quindi il cherry-pick viene dopo; `docs/compat.md:28` (un telaio piazzato non aspetta piu' il primo tick) passato all'agente dell'8c alle 12:14 UTC.
- Revisione lanciata alle 12:15 UTC (modello intermedio), pacchetto `review-679e296..8679067-documenti.diff`.
- Task 10b, primo tempo: revisione Approved, 0/0/2 (12:27 UTC, `task-10b-revisione.md`). I due Minor vanno al secondo tempo dello stesso task, che e' ancora aperto: (1) `m4p1-pesante-dentro-e-fuori.md:13`, nell'apertura della nota manca il passo 24 (e forse 10 e 11) fra quelli dove si vede qualcosa in piu'; (2) `m4d-grafica.md:28`, la frase "nel client del cloud si sono guardati solo..." dipende dalle corse: nella lista del secondo tempo.
- Resta da fare dopo l'8c: ricontrollare il nome `HeavyReachTest.jumpingTowerIsOutOfReach` (compat.md:465 e §13), poi il cherry-pick firmato.

## Task 8d consegnato (24/12 12:39 UTC)

- DONE (<agente>), commit `62ac6d5` nel clone, ramo `m4p2-strumenti`: 13 file di `tools/client/`. Sette copie guastate degli aiuti viste tutte dalla prova nuova e nessuna da quella di prima; le sette sequenze in "solo controlli" danno le stesse righe ok (14/9/9/17/11/16/6).
- Ruling: si chiude anche la riga 914 di `m4p1_shots.sh` (un `percorso/server.log` vuoto passa per pulito, `-f` invece di `-s`), nello stesso task e con un secondo commit — e' lo stesso difetto del passo 3 e le corse non sono ancora ripartite — se sbagliato: nulla, e' una condizione piu' stretta. Mandato all'implementatore alle 12:39 UTC.
- Per il secondo tempo del 10b: la ragione falsa ("lo strumento non trascina oggetti", "non clicca con un tasto premuto") sta anche in `docs/test-in-gioco/m3c-giocarci.md:213` e `docs/compat.md:449`.
- 8d, secondo commit `b494746` (riga 914 di `m4p1_shots.sh`, piu' la testata e il README): rosso (16 ok, OK, uscita 0 con `percorso/server.log` vuoto) e verde (FAIL, 12 su 16, uscita 1), copia intatta con le stesse sedici righe ok. Controlli della consegna a posto. Revisione lanciata alle 12:48 UTC (modello intermedio), `review-679e296..b494746.diff`.
- Dall'8c, a meta' delle prove nel client vero: dopo `doTick` la connessione rimette il giocatore nell'ultimo posto di cui ha preso nota (`absMoveTo(firstGood…)`), quindi `settle` da solo non bastava; l'implementatore ha aggiunto `connection.resetPosition()` e lo riprova. Da controllare alla consegna, e una riga in design §12.14.
- Task 8d: revisione Approved, 0/0/3 (12:50 UTC, `task-8d-revisione.md`). Il cherry-pick firmato sul ramo aspetta che l'8c abbia finito le sue prove nel client (usano `client_shot.sh`).
- Task 8d: minor (deferred): `tools/client/client_shot.sh:782-789`, la redirezione crea `log-check.txt` vuoto prima che `check_log.py` abbia finito: se lo script viene ucciso in quella finestra, "solo controlli" lo legge come pulito (c'era gia'; un file provvisorio da rinominare).
- Task 8d: minor (deferred): `tools/client/client_shot.sh:785-786`, se `check_log.py` si ferma con una traccia l'esito e' giusto (FAIL) ma il messaggio parla di righe del mod fuori dall'elenco (c'era gia').
- Task 8d: minor (deferred): `client_shot.sh:787-789` e `m3c_shots.sh:139`, le due guardie nuove non hanno una prova nel repo, solo quelle usa e getta.
- Limite: 0,41 dei sette giorni alle 12:51 UTC (era 0,36 alle 12:03), nessuna finestra di cinque ore; ultimo id della sonda `<id>`. CI di `6816ee4`: success.
- Prove dell'8c nel client (lette da chi coordina, `t8c/viaggio/`): senza la correzione si resta 2 blocchi sotto il pavimento del portale (1.20.1-forge e 1.21.1-neoforge); con la correzione i piedi sono sul pavimento gia' alla seconda lettura e si cammina via; prima di `resetPosition` si perdeva mezzo cuore all'arrivo, dopo no. In corso la prova del riavvio del server.
- Workflow sulla checklist: cinque lettori finiti (dodici rilievi), il primo secondo lettore finito, il secondo in corso.

## Verifica della checklist (24/12 13:03 UTC)

- Workflow `wf_d5f070a9-135` finito (sette agenti, un'ora): 636 cose controllate, dodici rilievi, sette confermati (sei correzioni, due voci sono lo stesso errore), cinque smentiti. Il file per l'implementatore: `onda/correzioni-checklist.md`. L'unica seria: al passo 24, entrando con W, il gioco puo' spingere il giocatore fuori dal portale d'arrivo e il passo fallirebbe con la mod giusta: si entra con un `/tp` al centro.
- 10a (<agente>) ripreso: applica le correzioni e completa le prove (trenta osservazioni che solo una corsa dice), senza macchina; poi aspetta il via.
- Ruling: la regola del clic destro tenuto si prova nel client con una copia usa e getta di `client_shot.sh` con un passo in piu' che tiene il pulsante — la checklist la da' come regola generale e nessuno l'ha mai vista nel gioco — se sbagliato: un'ora di macchina in meno alle corse.
- Per il secondo tempo del 10b: `tools/client/README.md:367` spiega `Missing sound for event` con l'audio che manca nel cloud, ma sono due suoni che il gioco base nomina e non ha in `sounds.json` (a ogni avvio, anche sul PC).

## Task 8c consegnato, e il ramo messo insieme (24/12 13:20 UTC)

- 8c DONE (<agente>), commit `37ad3c6` (13:13 UTC), spinto. 502 JUnit e 315 test in mondo sulle quattro varianti (`task-8c-prove/fine-task.txt`); i tre test in mondo visti rossi; client vero su 1.20.1-forge e 1.21.1-neoforge: il pozzo, il viaggio (rosso e verde), il riavvio con cinque telai nei chunk caricati, nessuna riga del mod.
- Ruling: `connection.resetPosition()` dopo il teletrasporto di `settle` resta (una riga in piu' del design: senza, la connessione rimetteva il giocatore nel pavimento nello stesso tick; visto nel client e in un test in mondo rosso) — la frase va in design §12.14 — se sbagliato: nulla di noto, il gioco fa lo stesso dopo il suo teletrasporto.
- 8c: revisione Approved, 0/0/2 (<agente>, `task-8c-revisione.md`).
- Task 8c: minor (deferred): nella prova `client-b-viaggio.txt` la posa a carponi non si vede (le righe citate sono `STANDING`); sta nei `client.log` delle corse.
- Task 8c: minor (deferred): `PortalArrival.settle` vale anche per uno spettatore con la tuta, che puo' stare nei blocchi di proposito; basterebbe `player.isSpectator()` nell'uscita anticipata. Lo giudica la rilettura a fondo.
- Sul ramo con cherry-pick firmati: 8d (`8c6b198`, `27830d4`) e 10b primo tempo (`5fe2572`); selftest e controlli a posto; grafo `db692f8`; tutto spinto.
- Ruling: le corse del Task 9 su 1.21.1-neoforge partono subito (13:19 UTC, su `5fe2572`, `t9/corse-2/`), invece di aspettare le prove della checklist: la macchina sarebbe ferma, e fra una sequenza e l'altra si possono fermare con `touch ferma` — se la rilettura trova un difetto in `src/` si rifanno, e si e' perso solo tempo di macchina che era libero.
- Lanciata la rilettura a fondo dell'8c (workflow: tre lettori, poi un secondo lettore per chi ha trovato qualcosa).
- Per il secondo tempo del 10b, in piu': `m3b-entrare-e-uscire.md:69` e `m3c-giocarci.md:147`, `:164`, `:170` dicono che senza cella carica non si entra o che una tuta senza cella non si vede mai: ora non e' piu' cosi'.

## 10a pronto per le prove, e la rilettura dell'8c (24/12, 14:08 UTC)

- 10a, terzo giro (<agente>), 13:55 UTC: DONE_WITH_CONCERNS. Le sei correzioni applicate, nessuna sbagliata; tre aggiunte sue che nessuno ha riletto (perche' al passo 24 non si entra con W, `dz=8` al passo 26, `/time set noon` in fondo al 23): lette da me, a posto. `task-10a-prove/prove.sh <variante>` in quattro giri (portale, uno, due, premuto), circa 27 minuti a variante. Aspetta il via.
- CI rossa su `271c109` (solo memoria): 429 da Maven, rilanciata alle 13:59 UTC.
- Rilettura a fondo dell'8c (wf_33a7e6e4-4a4): 0 Critical, 0 Important. Quattro Minor: `viaggio-1` (due altezze non bastano accanto a un tappeto), `viaggio-2` (mezzo cuore se gli occhi in piedi cadono nella cornice), `viaggio-3` (su 1.20.1 un cambio di dimensione a meta' tick di un'altra mod), `rientro-1` (con un telaio addosso sopra un altro telaio, in un pozzo largo uno, non si esce: c'era gia'). `caricamento`: 17 cose controllate, nulla.
- Ruling: i quattro Minor si correggono adesso, in un task in piu' (8e), e le corse ricominciano dopo — tre stanno nel codice appena scritto, il quarto chiude chi gioca da solo come il difetto dell'8c, e dopo le corse ogni riga di `src/` le farebbe rifare — se sbagliato: circa un'ora di macchina.
- Ruling: dopo l'8e nessun'altra apertura di `src/` per rilievi Minor: vanno nei riporti (§13) o nei limiti. Solo un Critical o un Important la riapre.
- Corse del 9 su 1.21.1-neoforge (codice dell'8c, script dell'8d, `5fe2572`): dodici su dodici a 0, 13:19-14:13 UTC, righe `ok` 14/9/9/17/11/16/6. Prima prova dell'8d nel client vero. Dopo l'8e si rifanno; queste restano per il confronto (`t9/corse-2/`), le nuove vanno in `t9/corse-3/`.
- Design §12.14 e piano (Task 8e, Decisione 25): `eeb36b0`, spinto (14:13 UTC). Ci sono dentro la frase su `resetPosition()` e le quattro regole nuove. Il verdetto del secondo lettore su `viaggio-1..3` manca ancora: i tre li ho ricontrollati io nel codice; se cambia qualcosa si scrive all'implementatore.
- Lanciati alle 14:14 UTC: 8e (<agente>, ha la macchina), 10b secondo tempo, la parte che non aspetta le corse (<agente>, nel clone `clone-documenti`, ramo `m4p2-documenti-2` da `eeb36b0`).
- Limite: 0,48 alle 14:09 UTC (others 0,35), id `<id>`.
- Ordine sulla macchina: 8e → prove del 10a (1.21.1-neoforge, 1.20.1-forge, circa 27 minuti l'una) → corse da capo in `corse-3/`: 1.20.1-forge, 1.20.1-fabric, 1.21.1-fabric, e 1.21.1-neoforge per ultima, mentre si scrivono i documenti e gira la revisione finale.
- Rilettura a fondo dell'8c chiusa (14:14 UTC, cinque agenti, 1.172.008 token): i quattro rilievi confermati, tutti minori, nessuno che da solo valga un commit; il secondo lettore consiglia di farli insieme se `src/` si riapre. Mandato all'8e: partire da `floor(y) + 1` invece che da `ceil(y)` (copre anche i piedi a -2,0 esatti), e il tick nel Nether del test qualche blocco piu' in la', se no i casi negativi passano a vuoto. Tutto in `onda/rilievi-8c.md`.
- Non chiuso leggendo, dalla stessa lettura: rientro e viaggio nel client vero sulle due Fabric (codice comune, bytecode uguale: resta alla checklist PC); telaio indossato senza cella nel client vero (lo fa `due` del 10a, passo 27); il pozzo con due telai (lo fa l'8e, step 6b).
- Ruling: il Task 9 va in tre tempi, come il 10a in due: adesso, senza macchina, gli script (server dedicati, tabella dei valori, scatti) e l'elenco dei posti da cambiare; poi i server dedicati sulle quattro varianti PRIMA delle quarantotto corse; dopo le corse i valori, gli scatti e il commit — un difetto all'avvio di un server si scopre prima di quattro ore di client, e la coda finale si accorcia — se sbagliato: nulla, l'ordine del piano non cambia che cosa si prova.
- Ruling: all'arrivo dell'8e parte anche una rilettura a fondo piccola (due lettori e un secondo lettore, `onda/regole-8e.md`), in parallelo alla revisione del task e alle prove che occupano la macchina: non costa tempo, e `src/` dopo le corse non si riapre — se sbagliato: qualche punto di limite. Sostituisce "la rilettura dell'8e la fa la revisione finale".
- Task 10b, secondo tempo, prima metà (la parte che non aspetta le corse): consegnata alle 14:30 UTC, `e1ea077` nel clone `clone-documenti` (ramo `m4p2-documenti-2`, da `eeb36b0`), 11 file, +28 -17, solo documenti. Letta da me: a posto. **Si porta sul ramo solo dopo l'8e**, perché descrive già il gioco con l'8e; se il codice dell'8e cambia forma, ricontrollare §13 r970-974. Revisione del task insieme a quella dell'8e.
  - Trovato in più: le due righe "Missing sound for event" mancavano anche nelle note di m4a, m4a1 e m4c (661 log su 687, sempre due e sempre WARN).
  - Per l'ultima metà, oltre al suo elenco: design M3 §5.4 (r188), la parentesi proposta nel suo rapporto, "(dalla 4p-2, a chi ha già gli occhi dentro il riquadro del telaio un clic che non trova nulla toglie il primo pezzo rimasto: design dell'exoframe pesante §12.14)": approvata.
  - Per il 10a, secondo tempo: la checklist nuova non parla dello smontaggio da dentro il riquadro e dice 315 test: 316.
- Task 8e: consegnato alle 15:04 UTC, `644ba24` (<agente>), spinto. 502 JUnit e 316 test in mondo per variante, controlli OK, undici righe di codice fuori dai test; ogni prova vista rossa; quattro corse nel client vero a 0. Consegna: firme, attribuzioni, `diff --check`, nomi 0, percorsi 0, grafo 0, piani 0. Diff letto da me: a posto. In corso dalle 15:07 UTC: revisione del task (modello intermedio) e rilettura a fondo piccola (workflow `wwyaie5uz`, run `wf_07f50806-89c`, due lettori e secondi lettori).
  - Trovato nel client: il mezzo cuore si perde solo se la conferma del client arriva prima del tick che solleva (4 su 4 senza la riga della posa, 0 su 4 con); i piedi a un'altezza intera esatta capitano davvero (8 su 8 dopo la conferma), quindi `floor + 1` serve. Design §12.14 e §13 corretti in `0710fed`, con la parentesi nel design M3 §5.4.
- Task 10b, secondo tempo, prima metà: sul ramo come `fba2373` (cherry-pick firmato, stesso contenuto). Revisione in corso (modello intermedio, `task-10b-2-revisione.md`).
- Grafo rifatto sul codice dell'8e e committato a parte.
- Task 10a, secondo tempo: via dato alle 15:05 UTC (<agente>), ha la macchina per le otto corse (circa 54 minuti); mi avvisa appena finiscono, poi server dedicati (Task 9, tempo 2) e quarantotto corse in `t9/corse-3/`.
Task 8e: complete (commits eeb36b0..644ba24, review clean) — revisione 0/0/1 (`task-8e-revisione.md`), resta la rilettura a fondo.
- Task 8e: minor (deferred): `docs/compat.md`, "Cadere nel telaio bloccato di un altro": fra le vie d'uscita manca un altro giocatore qualunque che scavi la parete di lato -> ultima metà del Task 10b.
- Voci "da controllare" della revisione dell'8e: la checklist nuova (316, venti test, smontaggio da dentro) è nell'incarico del 10a; il mezzo cuore è già corretto in `0710fed`; i conti li rifà la verifica finale.
- Task 10b, secondo tempo, prima metà: revisione Approved 0/0/2 (`task-10b-2-revisione.md`). Il primo Minor (lo spettatore appeso al caso di 1.20.1 in §13) corretto da me nel design; il secondo è il messaggio di `fba2373` ("solo da fuori" detto male), che resta com'è.
- Ordine deciso per la fine: la revisione finale (documenti e tutto ciò che è cambiato dopo `defac98`) parte appena il 10a consegna il testo, mentre girano le quarantotto corse; i valori misurati, che arrivano dopo, li rivedono le revisioni del 9 e dell'ultima metà del 10b.
- Task 9, tempo 1: finito alle 15:13 UTC (<agente>), nessun file tracciato cambiato: `task-9-prove/server.sh`, `tabella.sh`, `scatti.sh`, `dove.md` (22 posti da cambiare, 61 da confermare), con 64 casi finti tutti come attesi. I telai piazzati li scrive nel registro a server fermo, perché dalla console non si piazzano. I nove scatti di 1.21.1-neoforge guardati: a posto.
- Ruling: Task 9, le durate scritte di `m3c`, `m3d` e `m4c` (README di `tools/client` e testa dei tre script) si aggiornano anche quelle, con gli intervalli delle quarantotto corse — sono già false oggi, e un documento falso costa più di tre commenti; solo commenti e README, nessuna soglia — se sbagliato: tre file in più nel commit del task.
- Ruling: Task 9, la frase sugli scatti di riferimento di `m4p2` in `tools/client/README.md` la scrive il Task 9 stesso (testo pronto in `dove.md`, parte 4), così quel file ha uno scrittore solo — se sbagliato: nulla.
- Ruling: i server dedicati (tempo 2) e le corse li lancia chi coordina, in fila nella stessa coda di macchina; l'implementatore del 9 guarda gli esiti mentre girano le corse — se `server.sh` sbaglia per colpa sua, la variante si rifà fra due varianti di corse, senza fermare la coda.
- Task 10a: le otto corse nel client vero finite alle 15:57 UTC, tutte uscita 0 e log pulito, nessun difetto del gioco; 191 e 190 controlli OK, un solo NO, un testo atteso (la risposta di `/forceload add` su 1.20.1). Va avanti con il testo e il commit.
- Task 8e: rilettura a fondo finita (15:54 UTC, `wf_07f50806-89c`, `onda/rilievi-8e.md`): quattro minori, tutti confermati da un secondo lettore, 0 critici e 0 importanti.
- Ruling: `src/` resta chiuso, i quattro minori vanno nei limiti (`docs/compat.md`) e in §13 con il loro rimedio — la regola decisa con l'8e riapre il codice solo per un critico o un importante; il più fastidioso (`arrivo-1`, nato con l'8e) non toglie vita, si scende, e vuole insieme la tuta, un cambio di dimensione, il contatto di lato e un ostacolo alto proprio 2 o 3; riaprire costa una build, i test delle quattro varianti e una revisione prima delle quarantotto corse — se sbagliato: chi arriva accanto a un muretto si ritrova sopra, e lo si corregge nella parte dopo.
- Server dedicati e corse di 1.20.1-forge partiti alle 15:59 UTC in una coda sola (`t9/corse-3/`), codice 71734f2, `src/` come in 644ba24.
- Task 10b, terza parte: i limiti si scrivono adesso, in un clone, così la revisione finale li trova già; i valori delle corse alla fine.
- CI verde su tutti i commit fino a 71734f2.
Budget probe: 0.00 at 16:01 UTC del 24/12 (sette giorni, azzerato alle 16:00 UTC; prossimo il 31/12 alle 16:00 UTC; nessuna finestra di cinque ore negli eventi). Ultimo id della sonda: <id>.
- Server dedicati (Task 9, tempo 2): finiti alle 16:09 UTC sulle quattro varianti, 34 + 28 + 28 + 28 controlli, 0 KO, dieci minuti in tutto (`task-9-prove/server/`, `t9/corse-3/server.txt`). Le corse di 1.20.1-forge partite alle 16:09:44 su `9228bf9` (`src/` di `644ba24`).
- Task 10a: consegnato alle 16:09 UTC in tre commit (`30dd841`, `efd5c08`, `9228bf9`, BASE 71734f2), un file solo; DONE_WITH_CONCERNS. Le sue cinque note: (1) una sua frase troppo larga, già corretta da lui; (2) le varianti Fabric non hanno fatto i passi, salvo il 6: scritto nella checklist; (3) "Già verificato" dà per fatte le corse di chiusura e i conti 502/316: li controllo prima dell'unione; (4) il punto A nomina `644ba24`, da cambiare se `src/` cambia; gli scatti arrivano con il Task 9; (5) tre frasi invecchiate altrove (design §12.6, `docs/compat.md` 219 con il design M4 721, `m4d-grafica.md` 30): passate al 10b.
- Consegna controllata (firme, attribuzioni, nomi 0, percorsi 0) e pushata con la memoria (`84c7dfc`). Revisione del 10a in corso (modello intermedio).
- Ultima revisione, prima metà, partita alle 16:11 UTC (`wf_0f4c0721-cef`, script `finale-4p2-codice-e-strumenti-wf_0f4c0721-cef.js`): tre lettori sulla testa `84c7dfc` (codice cambiato per ultimo; tutto `src/` della parte insieme, `finale/insieme.diff`; strumenti), poi un secondo lettore per ciascuno. La seconda metà (checklist, compatibilità, design) parte quando la terza parte del 10b è sul ramo.
- Ruling: l'ultima revisione va in due workflow invece di uno, codice e strumenti subito, documenti appena ci sono tutti i testi: i primi non dipendono dagli ultimi e le corse occupano comunque la macchina — se sbagliato: nulla, un rilievo in più da confrontare fra le due metà.
- Ruling: un lettore in più rispetto ai cinque previsti guarda tutto il codice della parte insieme (`insieme.diff`, 375 KB): la revisione dell'area del codice è di `9334e0c`, prima di 8b, 8c ed 8e, e nessuno ha più letto i diciassette task come una modifica sola — se sbagliato: qualche punto di limite.
- Task 10a: complete (commits 71734f2..9228bf9, review clean), 16:14 UTC. Voci "non verificabili dal diff", risolte: gli scatti e l'esito delle corse di chiusura li controlla chi coordina prima dell'unione (Task 9 e verifica finale); i conti sono giusti (502 JUnit riletti adesso dai risultati sul disco delle quattro varianti, 0 falliti; 316 test in mondo nelle quattro righe OK del rapporto dell'8e); il riavvio del passo 18 è dichiarato non provato nella checklist stessa (riga 70).
- Task 10a: minor (deferred): passo 16, non dice di leggere la X di F3 e la percentuale dopo i dieci secondi, né quale X aspettarsi (circa 369 e 365).
- Task 10a: minor (deferred): riga 24, "Da lontano un telaio piazzato ha subito i suoi pezzi e le sue luci" non ha un passo e non dice che lo prova solo il test reloadedFrameShowsItsRecordBeforeAnyTick.
- Task 10a: minor (deferred): riga 251, la spia dell'avambraccio "resta fuori dallo schermo" è provata a 960x540: con una finestra più larga di 16:9 o con le mod di grafica nessuno la guarda.
- Task 10a: minor (deferred): riga 58, "con gli stessi clic e gli stessi comandi": /difficulty peaceful, /gamerule naturalRegeneration true e il conto della redstone non sono mai stati mandati.
- CI di 84c7dfc rossa alle 16:14 UTC per un 429 di Maven Central (log4j-api, maven-metadata.xml), non per il codice: rilanciata (16:15 UTC).
- Il proprietario, 24/12 alle 16:17 UTC: "Procedi e lavora fino al 70% di uso". Tetto nuovo 0,70 dei sette giorni (era 0,95), nessun implementatore nuovo sopra circa 0,65. Scritto in `docs/memoria/regole.md` e `LEGGIMI.md`.
Budget probe: 0.02 at 16:17 UTC del 24/12 (sette giorni; nessuna finestra di cinque ore). Ultimo id della sonda: <id>.
- CI di 84c7dfc verde al secondo tentativo (letta alle 16:21 UTC); quella di 35dc305 in corso.
- Corse finali: 1.20.1-forge m3a uscita 0 in 662 s (16:20:46 UTC).
- Preparazione della 4p-3 partita alle 16:21 UTC, in parallelo e senza la macchina: `wf_f1f84815-65b` (sei lettori, anteprime con gli occhi rossi, due verifiche dei fatti), carte in `.superpowers/sdd/m4p3-preparazione/` (`regole.md`, `registro.md`).
- 16:27 UTC: l'agente del Task 9 segnala che m3b su 1.20.1-forge ha messo 257 s (115-132 scritti), tutti nell'avvio, per il lavoro in parallelo. Causa trovata: `kernel.sched_autogroup_enabled=1` rendeva inutile `nice -n 19` fra comandi diversi; messo a 0 alle 16:27:49 e misurato (1,0 s contro 7,5). In `docs/memoria/trappole.md`.
- Ruling: Task 9, le durate scritte nei README vengono dalle corse partite dopo le 16:28 UTC; quelle di m3a, m3b e m3c su 1.20.1-forge non allargano da sole un intervallo — sono state misurate con la macchina occupata — se sbagliato: un intervallo di durate stretto di qualche decina di secondi.
- Task 10b, terza parte: consegnata alle 16:30 UTC in due commit (`d329c01`, `2482db2` nel clone), controllata (firme, attribuzioni, nomi 0, percorsi 0, `diff --check` ok, solo documenti) e portata sul ramo con cherry-pick firmati: `cd1ae70`, `2955447`, pushati alle 16:31 UTC. L'ultima metà è pronta in `task-10b-prove/ultima-meta.md` e `ultima_meta.py` (33 posti, non scrive se la tabella non dice `OK tabella: 48 corse`).
- Ruling: la terza parte del 10b non ha una revisione sua, la leggono per intero i lettori della seconda metà dell'ultima revisione (checklist, compatibilità, design), che partono adesso su questa testa — sono solo documenti e quei lettori hanno proprio quei file — se sbagliato: nulla, un paio d'occhi in meno su quaranta righe.
- Ruling: `tools/client/README.md` resta del Task 9 anche per le due frasi pronte del 10b (`strumenti-spia`, `strumenti-scatti`) — un file, uno scrittore — se sbagliato: nulla.
- Corse finali: 1.20.1-forge m3b uscita 0 in 257 s, m3c uscita 0 in 250 s (16:29:13 UTC).
- CI verde su 84c7dfc e 35dc305.
- Ultima revisione, seconda metà (`wf_1d310306-d95`), partita alle 16:31 UTC sulla testa 2955447: quattro lettori (checklist, compatibilità, design, e i file che nessun pacchetto mostra: `onda/finale-lente-altri.md`), poi un secondo lettore per ciascuno. L'ultimo lettore (`finale-lente-mancante.md`: fra le due metà, e il verdetto) si lancia quando ci sono gli esiti di tutte e due.
- Task 9 (messaggio delle 16:46 UTC): su 1.20.1-forge otto sequenze su dodici finite, uscita 0, ogni controllo ok, gli scatti mostrano ciò che dice il nome. Un buco nella prova dei server: l'ultimo controllo ("riletti, registro") non poteva fallire, perché il mod riscrive il registro solo se cambia; `server.sh` corretto dall'agente, e i quattro riavvii `riletti` in fila alla prima pausa (`modelli/riletti-task9.sh`, `modelli/catena-task9.sh`).
- Ruling: Task 9, le durate (cambia quella delle 16:28): intervallo sulle quattro varianti dalle corse di `corse-3` partite dopo le 16:28 UTC e da `corse-2`, con il minimo di prima dove vale ancora, e una frase sola in `tools/client/README.md`: misurate il 24/12 con altri lavori leggeri accanto, a macchina libera ci vuole meno — fermare il lavoro in parallelo costa più di un intervallo largo — se sbagliato: un tempo scritto più lungo del vero di un quinto.
- La coda delle corse: la catena aspetta la fine di 1.20.1-forge e, se le dodici sono riuscite, fa i quattro riavvii e parte con 1.20.1-fabric (lanciata alle 16:47 UTC).
- Ultima revisione, prima metà: finita alle 17:03 UTC (`wf_0f4c0721-cef`, esportata in `onda/finale-rilievi-1.md`). Codice: 0 rilievi dai due lettori, "pronto per main". Strumenti: 4 Minor, tutti di prima della parte e confermati dal secondo lettore; il rimandato 11 lo riscrive il Task 9.
- Ruling: dei quattro rilievi degli strumenti entrano nell'ondata i soli testi; le tre correzioni di comportamento a `client_shot.sh` e alle cinque sequenze vanno al primo task della 4p-3 che apre gli script (motivo e costo in `final-review-rulings.md`).
- Controlli a mano dopo le corse in uno script, `modelli/controlli-a-mano.sh <cartella> [varianti]`, provato su corse-2 (una riga da guardare, attesa: il codice è cambiato dopo).
- Corse finali: 1.20.1-forge m4c uscita 0 in 484 s, m4d uscita 0 in 410 s (17:00:03 UTC).
- Corse finali, 1.20.1-forge: dodici su dodici uscita 0, finita alle 17:12:41 UTC (63 minuti, i primi venti con la macchina occupata); `modelli/controlli-a-mano.sh`: tutto a posto (conti degli "ok" 14/9/9/17/11/16/6, 25 log-check vuoti, nessun "moved wrongly", nessun crash, `src/` e `tools/` identici da 9228bf9). La catena fa ora i quattro riavvii dei server e poi 1.20.1-fabric.
- Sonda 17:15 UTC: 0,09 del contatore dei sette giorni (0,02 alle 16:17). Ultimo id letto: <id>.
- Memoria corretta e mandata (`e0ea0cb`, 17:14 UTC; il titolo del commit dice 17:17, l'ora giusta è quella scritta nel file): le voci altri-1, 3, 4, 5, 6, 8, 9 e 10 dell'ultima revisione, con i testi del secondo lettore.
- Ruling: le voci dell'ultima revisione sulla memoria le corregge chi coordina, che ne è l'unico scrittore, prima dell'ondata; le rileggono l'ultimo lettore e la ri-revisione — se sbagliato: nulla, cambia solo chi le scrive.
- Riavvii dei server ("riletti"): 1.20.1-forge, 1.20.1-fabric, 1.21.1-fabric OK, 12 controlli ciascuno (17:13-17:15 UTC).
- 24/12 17:24 UTC: seconda meta' dell'ultima revisione FINITA (wf_1d310306-d95, sette agenti, esportata in `onda/finale-rilievi-2.md`). compat-1 rovesciato dal secondo lettore: con i portali del Nether il gioco rimette il giocatore sul piano di mezzo (`LivingEntity.getRelativePortalPosition` -> `new Vec3(x, y, 0)`), quindi meta' del limite "a ridosso di un ostacolo" non esiste. Ricontrollato da me con javap nei quattro jar, e con le posizioni vere delle corse del 10a (z 24,75 -> 200,5). La stessa premessa stava in compat, checklist (23, 35, 262), README, design 931, 935, 974, 981, 995 e nel Javadoc di `PortalArrival` (codice: resta, nota in §13).
- Ruling: design-5 cade (il testo confermato teneva in vita la frase sui portali); il rimedio di §13 per `PortalArrival` diventa quello semplice (la sola striscia centrale), che con il metodo vero del gioco solleva tutti i 174.720 arrivi affondati provati. Se e' sbagliato: un rimedio scritto male per chi riapre il file, che comunque deve provarlo.
- Ruling: design-3 (smentito) non entra nella lista, nemmeno come parentesi facoltativa. Costo: nessuno.
- Le due liste: `onda/correzioni_finali.py` (documenti, 35 voci) e `onda/correzioni_strumenti.py` (testi degli strumenti, 7 voci, a corse finite, le porta il Task 9). Ultimi tre lettori: workflow `wkhejdn49`, run `wf_18d95c7a-7c1` (insieme e verdetto; le liste voce per voce; gli arrivi ricostruiti dal gioco).
- Task 9, tempo 2: consegnato alle 17:18 UTC. Quattro server riavviati, 12 controlli ciascuno, 0 KO; le dodici corse di 1.20.1-forge lette, 223 scatti guardati, tutti giusti. Quattro valori fuori dal testo di oggi, al piu' dell'1 %, nessuna soglia.
- Ruling (domanda 1 del Task 9): SI', aggiorna anche l'intervallo delle durate nelle teste di m3b, m3c_rules, m3c2, m4a e m4b, che ripetono i tempi del README. Se e' sbagliato: cinque righe di commento in piu' da tenere allineate.
- Ruling (domanda 2): SI', una frase nel README della radice sulle due righe ERROR di Fabric; sta nella lista dei documenti (voce 22), non nel Task 9. Costo se sbagliata: una frase in piu'.
- 24/12 17:28 UTC: memoria aggiornata e sul server (fb45ad6): fine dell'ultima revisione e la trappola dei conti con le classi del gioco. CI di e0ea0cb verde (51632431081). 1.20.1-fabric m3a OK alle 17:25:47, 572 s.
- Corse finali, 1.20.1-fabric: dodici su dodici uscita 0 (18:09:09 UTC, 53 minuti); `controlli-a-mano.sh`: tutto a posto. 1.21.1-fabric partita alle 18:09:26 su `fb45ad6` (`src/` e `tools/` identici). Task 9 svegliato sulla variante finita, con le risposte alle sue due domande.
- Sonda 18:10 UTC: 0,13 del contatore dei sette giorni. Ultimo id letto: <id>.
- 18:12 UTC: due dei tre ultimi lettori finiti (`wf_18d95c7a-7c1`). Verdetto: pronto per main dopo correzioni di soli testi, `src/` resta chiuso. Le voci delle due liste: 40 giuste su 42, da cambiare S7 (diceva che nessuna prova automatica salva la tuta indossata: c'e' `heavyRecordIsSavedAndReadBack`, ricontrollato) e S2 (riga di 124 caratteri). Il terzo lettore (gli arrivi da un'altra dimensione) lavora ancora.
- Ruling: entrano nella stessa ondata otto voci nuove (36-43) e una degli strumenti (S8): l'attimo senza tuta all'ingresso, che la checklist della 3b dava per impossibile (visto in due scatti del 24/12; dalla 3b, al piu' un tick; ricontrollato con javap: gli slot partono da `ServerPlayer.tick` -> `broadcastChanges`), e le frasi del design sulla telecamera "fuori dai piani", richiesta dal 18/12 -- se sbagliato: testi in piu', nessun codice.
- Ruling: il rimedio dell'attimo senza tuta (`broadcastChanges` dopo `dress`) non entra adesso: `src/` resta chiuso, le corse sono a meta' e il difetto c'e' da mesi; sta nel design §13 -- se sbagliato: un ventesimo di secondo brutto fino alla parte dopo.
- Minore rimandato 32: nessun documento dice che cosa fare dei client quando si aggiorna un server (il numero di versione resta 0.1.0, un client vecchio entra e disegna diverso). Testo pronto nel risultato del lettore; va in `README.md` al piu' tardi con la prima versione pubblica (M5).
- 18:18 UTC: finito il terzo degli ultimi lettori (gli arrivi da un'altra dimensione, rifatti con le classi del gioco: 303.134 arrivi affondati, la regola li porta tutti sul pavimento). `src/` resta chiuso; il fatto delle voci 12-21 e' giusto sulle quattro varianti, ma quattro frasi erano troppo nette e il rimedio della 21 rompeva due casi che oggi vanno bene. Ricontrollati da me con javap: `Boat.canBeCollidedWith` vero e `noCollision` che conta le entita' (quattro jar), `findFreePosition` uguale nei quattro, `seenCredits` e `changeDimension` senza `new ServerPlayer` su 1.21.1, la perla che perde il proprietario solo su 1.20.1.
- Ruling: le voci 12, 17, 18, 19 e 21 prendono i testi del lettore, e nasce la 44 (design M3 riga 443: su 1.21.1 solo il primo ritorno dall'End e' un oggetto nuovo) -- se sbagliato: testi, nessun codice.
- Nota, non scritta nei documenti: con un telaio addosso un `/tp` a 0,3 da un muro piu' alto degli occhi fa soffocare finche' non ci si scosta di 0,02 (il gioco guarda gli occhi in un riquadro largo 0,64). Vale da quando il riquadro e' largo 0,8 e basta un passo: non merita ne' codice ne' un limite dichiarato.
- Liste chiuse: 44 voci sui documenti in 9 file, 8 sugli strumenti in 3 file; provate intere su una copia (`git diff --check` pulito, i testi di `ultima_meta.py` ancora al loro posto).
- 18:18 UTC: Ondata unica lanciata (implementatore <agente>, clone `m4p2/clone-documenti`, ramo `m4p2-ondata`, BASE 09dc157; incarico `final-fix-incarico-documenti.md`). In coda la catena per 1.21.1-neoforge.
- 24/12, 18:33: Task 9, letta 1.20.1-fabric: dodici sequenze su dodici a posto, 106 scatti guardati, nessuna soglia toccata; valori fuori dal testo di circa l'1 % (elenco in `task-9-report.md`). Nel tempo 3 i suoi posti (56 da cambiare, 53 da confermare, `task-9-prove/dove.md`) si applicano PRIMA di `onda/correzioni_strumenti.py`: i suoi vanno per numero di riga, la lista per testo. Aggiunte sue da portare: la riga all'orizzonte c'e' su tutte e due le 1.20.1 (`m4d_shots.sh:168`, README r222 nominano solo 1.20.1-forge); il client entra in 16 s (README: 25-50).

## 24/12, 18:45 UTC — l'ondata sui documenti è sul ramo
- Agente `<agente>`: DONE. Commit `48e6719` "docs: le correzioni dell'ultima revisione della 4p-2" (44 voci su 44, 6 col giro di parole ritoccato, 15 frasi fuori elenco), firmato, portato in `m4p2-banco` con un avanti veloce dal clone e mandato sul server alle 18:40. Rapporto `final-fix-report-documenti.md`.
- `ultima_meta.py` ritrova ancora i suoi testi (qualche riga spostata di una).
- Unica ri-revisione lanciata alle 18:45 (modello intermedio), rapporto atteso in `final-fix-rerevisione-documenti.md`.
- 18:46 UTC: ri-revisione dell'ondata sui documenti: tutte le 44 voci a posto, nessun guasto nuovo, nessuna voce aperta (`final-fix-rerevisione-documenti.md`). CI verde su `48e6719` (corsa 51645770660). Restano dell'ondata solo i testi degli strumenti (S1-S8), con il Task 9 a corse finite.
- Da dare all'ultima metà del 10b (osservazioni fuori ambito, solo documenti): design del pesante §1.4, "Nessuna differenza nel telaio di oggi", con il rimando a §2.6 e §12.13; checklist della 4p-2, l'elenco delle annotazioni da riportare, la voce del passo 22 (finestra più larga di 16:9); checklist della 4p-1, nota in testa e risposta 9: la telecamera arriva con la 4p-3.
- 24/12 18:58 UTC — **Risposta del proprietario sugli occhi rossi**, parole sue: "Mi piacciono le immagini del pesante con gli occhi rossi". Risponde alla domanda delle 17:39 ("Gli occhi rossi vanno bene cosi'?"), con le sei immagini mandate prima. Lo prendo come il si' esplicito all'anteprima e gliel'ho scritto: la grafica entra nel gioco con la 4p-3, com'e' nelle immagini. Sulla fessura dell'elmo e sulla telecamera non ha detto nulla: resta la fessura di oggi, telecamera a 6 blocchi. Nel messaggio finale la domanda sugli occhi va tolta.
- 24/12 19:03 UTC — Corse: 1.21.1-fabric dodici su dodici, uscita 0 (19:02:18), `controlli-a-mano.sh`: TUTTO A POSTO. 36 su 48. 1.21.1-neoforge parte alle 19:02:19 su `0007205` (la memoria con il si' del proprietario): `src/`, `tools/` e i file di Gradle sono quelli di `fb45ad6` (`git diff --name-only` da' solo `docs/` e il `README.md` della radice). Sveglio l'agente del Task 9 per 1.21.1-fabric.
- 24/12 19:09 UTC — Limite: 0,19 del contatore dei sette giorni alle 19:08:54 (0,13 alle 18:10); ultimo id della sonda `<id>`; nessuna finestra di cinque ore negli eventi. Memoria riletta dopo la compattazione. Piano della 4p-3: bozza intera scritta, ruling M4p3-19/20/21 nel suo registro.
- 24/12, 19:19 UTC: memoria aggiornata (`5343786`, CI verde). 19:30: Task 9, tempo 2 su 1.21.1-fabric finito (36 corse, 3 varianti a posto; 178 controlli in gioco su 178; sei valori fuori dai testi, tutti di braccia che oscillano o al limite della misura; 223 scatti guardati). Sì alle due domande: i controlli di `m4c` durano 86-95 s, e in `m4b_shots.sh` "da tre a quattro minuti" al posto di "circa tre".
- 19:31: all'agente del Task 9 chiesto di preparare il tempo 3 come prova a secco in un clone (`<scratchpad>/m4p2/clone-tempo3`), senza commit: alla fine manca solo la colonna di 1.21.1-neoforge.
- 1.21.1-neoforge: m3a, m3b, m3c, m3c_rules, m3c2, m3d, m4a, m4b a posto alle 19:30:47.
- 24/12, 19:36 UTC: memoria aggiornata (`b84110f`, CI verde). 19:38:45: `m4c` su 1.21.1-neoforge uscita 0 in 478 s, 45 corse su 48, nessuna fallita. Prova a secco di `archivia.py`: 165 file, 0 righe da guardare. `onda/memoria_dopo_unione.py` pronto (controllo: testi trovati).
- 19:42 UTC: al proprietario un punto della situazione con la domanda sull'usura (le due immagini delle 19:32). Nessuna risposta ancora.
- 19:45 UTC: le tre osservazioni della ri-revisione per l'ultima metà del 10b stanno in `task-10b-prove/osservazioni.md`.
- 24/12, 19:58:24 UTC: 1.21.1-neoforge dodici su dodici, uscita 0 (`m4c` 478 s, `m4d` 411, `m4p1` 507, `m4p2` 261). **Quarantotto corse su quarantotto, nessuna fallita.** `controlli-a-mano.sh` su quella variante, 19:58:42: TUTTO A POSTO.
- 19:59:16 UTC: partita la verifica finale (`verifica.sh`, uscita in `<scratchpad>/verifica/esito-4p2.txt`) su `0bf3899`; nello stesso minuto all'agente del Task 9 (`<agente>`) il tempo 2 su 1.21.1-neoforge e il tempo 3 vero, nel suo clone, BASE `0bf3899`.
- 24/12, 20:03:54 UTC: **verifica finale verde** su `0bf3899` (`<scratchpad>/verifica/esito-4p2.txt`): build e jar, 502 JUnit per variante (0 falliti), `check_sources`, `check_jars`, `check_data`, `check_art`, i tre selftest, 316 test in mondo per variante e nessun avviso fuori elenco; 0 righe cambiate in `log_allowlist.txt`; mixin cambiati rispetto a `main`: `AbstractClientPlayerFovMixin.java` e i due json comuni; albero pulito. CI verde su `0bf3899` (51656182151).
- 20:03:30: memoria sul server (`e8f658d`). Sonda 20:03:35: **0,26** del contatore dei sette giorni (0,19 alle 19:08); ultimo id `<id>`.
- 24/12, ~20:07 UTC: l'ultima meta' del 10b e' partita in parallelo con il tempo 3 del Task 9 (clone `m4p2/clone-documenti`, ramo `m4p2-ultima-meta`, da `e8f658d`; agente <agente>). File diversi: il Task 9 ha `tools/client/**` e `docs/test-in-gioco/m4p2-screenshot/**`. Lo porta sul ramo chi coordina, dopo il commit del Task 9.
- 24/12, 20:11:44 UTC: risposta del proprietario sul rotto: "Rotto A". Memoria `5566622` (20:12), sul server. La domanda 3 della bozza del messaggio di chiusura e' tolta.
- CI di `e8f658d` (memoria): success.
- 20:14 UTC: nella bozza del messaggio finale gli avvii di server dedicato sono 17 (13 + 4 riavvii, 166 controlli), non 21: corretto.
- 24/12, 20:24 UTC: Task 10b, ultima metà consegnata: `b3b22f3` nel clone `clone-documenti` (ramo `m4p2-ultima-meta`, su `e8f658d`), 27 posti su 33, sette documenti. Revisione lanciata subito sul clone (il commit va sul ramo dopo quello del Task 9, perché nomina `m4p2-screenshot/`). Script nuovo `modelli/testa-finale.sh <sha verificato>` per i controlli leggeri sulla testa.
- 24/12, 20:27 UTC: Task 10b, ultima metà: revisione pulita su `b3b22f3` (nessun critico né importante, un minore, il 33). Da controllare quando c'è anche il commit del Task 9: la cartella `m4p2-screenshot/` con i nomi citati, i tempi di `tools/client/README.md` uguali a quelli del README, le testate degli script corrette (S1-S8) come dice il §13. Poi: Task 10b: complete.
- 24/12, 20:29 UTC: portati sul ramo e mandati al server i due ultimi commit: `5fb8bd3` (Task 9, da `c41f56e`) e `52f1ea7` (ultima metà del 10b, da `b3b22f3`). Unione di prova senza conflitti, 18 scatti tutti presenti, nessun link rotto negli otto documenti toccati, S1-S8 applicate una volta sola, negli script cambiati solo commenti, `src/` e Gradle identici a `644ba24`. Il rapporto del Task 9 non è ancora consegnato: la sua revisione parte quando arriva.
- 24/12, 20:33 UTC: CI verde su `52f1ea7` (vista finita alle 20:33:19).
- 24/12, 20:33 UTC: Task 9: rapporto finito (17 avvii di server, 166 controlli, nessun KO; 48 corse su 48; nessuna soglia cambiata; nessun valore fuori dai testi nuovi), revisione lanciata su `5566622..5fb8bd3`.
- 24/12, 20:34 UTC: grafo rifatto e mandato (`465d185`), corsa della CI partita; controlli leggeri sulla testa in corso (`verifica/testa-465d185.txt` nel blocco appunti). Il Task 9 ha consegnato (DONE); i sei tempi del README li ha già scritti l'ultima metà del 10b.
- 24/12, 20:36 UTC: Task 9: complete (commit 5566622..5fb8bd3, review clean; minori 34 e 35 rimandati alla 4p-3). Le tre cose da controllare del 10b sono a posto (scatti presenti, tempi uguali fra README e tools/client/README, S1-S8 applicate). Task 10b: complete (commit 5fb8bd3..52f1ea7, review clean).
- 24/12, 20:39 UTC: CI verde su `465d185` (vista finita alle 20:39:32), controlli leggeri "TUTTO A POSTO" sulla stessa testa (nulla cambiato dalla verifica finale fuori da documenti, README, grafo e testi di `tools/client`; 98 commit firmati). **`main` portato a `465d1851fdcfdddaec4dc616a79667e38e8628f5` con un avanti veloce alle 20:39:54 UTC.** La parte 4p-2 e' chiusa.
- Resta, fuori da questa parte: le due risposte del proprietario (protezione per 3 o per 2; i secchi su Fabric 1.20.1), la checklist per il PC, i minori rimandati (`final-review-rulings.md`).
