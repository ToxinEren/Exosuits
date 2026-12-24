# Task 10b, primo tempo: note, README, documenti e riporti (rapporto)

Stato: **primo tempo finito**. Il secondo tempo, prima metà, è in fondo. Clone `<scratchpad>/m4p2/clone-documenti`, ramo `m4p2-documenti`, BASE `679e2962810c55597eb664cc075cb4edd207cb0d`. Solo documenti: niente Gradle, client o server.

Commit: `8679067` "docs: le note sulle checklist di prima, gli indici e i riporti della 4p-2" (13 file, 144 righe in più e 41 in meno, firmato, non pushato). Dopo la BASE i commit di `m4p2-banco` non hanno toccato nessuno di questi file.

I documenti descrivono il gioco **come sarà dopo i Task 8c e 8d** (502 JUnit, 315 test in mondo, §12.14): non vanno su `main` senza quei due.

## Che cosa è fatto

I numeri di riga, qui e sotto, sono quelli del commit `8679067`.

- **`README.md`**: "Stato" (r11) con la 4p-2, la ricetta nuova della stazione, dieci ricette, le luci che seguono la cella e il rientro a cella vuota; r17 (i § del design); r35 (315 test); r41 (`m4p2_shots.sh`; `m4d_shots.sh` a undici controlli in due esecuzioni; `m4p1_shots.sh` a sedici, con le gallerie in sopravvivenza); r63 (la checklist nuova); r66.
- **`docs/compat.md`**: le voci compat-1…-20, più r287 (`PilotPose` legge `SuitLayer.suitView`), r312 (`SuitFovTest`) e il limite nuovo a r465, salire posando blocchi con il pesante su Fabric 1.20.1.
- **Design M4**: §5.1 (due frasi), §5.4, §9 (le domande 7 e 13: "È entrata"), §16 (due punti), §20.
- **Design del pesante**: una frase vecchia ciascuna in §5.5, §6, §11, §12 e §12.8, e il nuovo **§13 "Riporti della 4p-2"** (r940-983).
- **Note in testa** "Con i jar della parte 4p-2 e di dopo": `m3b-entrare-e-uscire.md` r48, `m3c-giocarci.md` r91, `m4a-stazione.md` r80, `m4a1-banco.md` r65, `m4b1-riparare.md` r15, `m4c-hud.md` r48, `m4d-grafica.md` r28, `m4p1-pesante-dentro-e-fuori.md` r13 (sedici punti). I passi non sono rinumerati.
- **Testi cambiati fuori dalle note**, perché valgono con ogni jar: in `m3c-giocarci.md` r194 (che "moved wrongly" manchi non prova nulla) e la domanda 13 a r485 (caricatore e telaio, una regola sola); in `m4p1-pesante-dentro-e-fuori.md` r266, la risposta attesa del `/give` del passo 24.
- **`tools/README.md`** r8-9: `measure_lib.sh` ha anche lo scheletro delle sequenze e `--selftest`.

I minori rimandati dell'incarico sono tutti lavorati, nelle note, in `docs/compat.md`, nel README o in §13. `tools/client/README.md` non è toccato (Task 8d).

## Il grep del passo 1

`grep -ln 'heavy\|luci\|spie\|[Rr]icett\|Stazione' docs/test-in-gioco/*.md` dà undici file.

- **Otto hanno la nota**: m3b, m3c, m4a, m4a1, m4b1, m4c, m4d, m4p1.
- **Tre no, e non serve**:
  - `m3a-vedere-il-telaio.md`: le luci sono in "Quattro stati" (r95), fatto con `/exoframe debug wear scrap`, che dà una cella carica; r91 parla delle luci del paesaggio; r7 e r24 sono note di prima.
  - `m3c1-consumare.md`: r5 rimanda a `m3c-giocarci.md`, che ha la nota.
  - `m3d-braccio.md`: r92 è l'avviso delle ricette del gioco base.

Per ciò che §12.14 ha cambiato ho cercato in tutte le checklist anche: entrare senza cella carica, portali, salire sui blocchi, clic destro con Maiusc. Ne vengono i passi nominati nelle note: 3b 12, 13, 20 e 37; 3c 28, 31, 43, 78 e 104; 4a 9 e 21; 4a-1 9; 4p-1 20 e 24. Nessun passo di prima porta la tuta in un portale.

## Prove

Uscite in `task-10b-prove/comandi-di-fine-task.txt`, sul commit `8679067` con l'albero pulito:

- `grep -c '296 test\|nove ricette\|senza ricetta' README.md`: 0 (atteso 0);
- `grep -c 'm4p2_shots\|315 test\|m4p2-pesante-banco-e-stazione' README.md`: 3 (atteso almeno 3);
- `bash tools/check_sources.sh`: `OK sources`; `bash tools/check_data.sh`: `OK data`; `bash tools/check_art.sh`: `OK art`;
- `git diff --stat <BASE> -- src`: vuoto;
- `git diff origin/main -- tools/log_allowlist.txt ':(glob)**/*.mixins.json'`: solo `client.AbstractClientPlayerFovMixin` nelle due configurazioni comuni (nel clone `main` c'è solo come `origin/main`).

Non fatti, come dice l'incarico: le build, `check_jars.sh`, `run_gametests.sh`. I conti 502 e 315 sono quelli dell'incarico, non misurati da me. TDD: non applicabile, il task è di soli documenti.

## Le 124 voci delle correzioni

93 sono nei file alla lettera (contate con uno script). Altre 17, tutte `pesante-*`, cambiano solo la numerazione, perché la nota della 4p-1 è un elenco numerato e non un paragrafo unico; due di queste (-5 e -20) dicono "velocità" al posto di "passo", che lì si confondeva con i passi della checklist. Le quattordici che restano:

| Voce | Che cosa ho fatto | Perché |
|---|---|---|
| strumenti-7 | non applicata | è vera solo dopo le corse e i server dedicati: secondo tempo |
| strumenti-15 | non applicata | è in `tools/client/README.md`, del Task 8d |
| strumenti-2 | "un'incudine intera" | una scheggiata o danneggiata non va bene |
| strumenti-6 | allungata | "il telaio di oggi è quello di prima" ha due eccezioni, le luci e il rientro |
| strumenti-9 | 315 al posto di 312 | §12.14 |
| strumenti-12 | senza `m4p2-screenshot/` | la cartella non c'è ancora |
| compat-5 | nomina anche la checklist nuova | è lei che prova il suggerimento del pesante |
| design-2 | con le tre correzioni di §12.14 | sono nate dopo la lettura |
| design-13 | senza l'unione su `main` | non c'è ancora stata |
| design-17 | nomina la riga `View fov=` | è la terza riga di `AimLog` |
| design-27 | i 3 pixel di schermo detti anche in pixel dell'interfaccia | lo chiede l'incarico |
| design-29 | riscritta in otto punti aperti | la salita, il clic tenuto e i jar di prima mancavano |
| design-30 | via due frasi non più vere, dentro `SuitFovTest` e §12.14 | cambiate dopo la lettura |
| stazione-7 | senza l'ultima frase | ripeteva stazione-10 |

**Aggiunte che nessuna voce chiedeva**: in §13 i punti "La rilettura del codice finito" e "Tre difese in più negli strumenti di prova"; nelle note il rientro a cella vuota (3b, 3c, 4c, 4p-1), il clic breve (3b, 3c, 4a, 4a-1, 4p-1) e la salita su Fabric 1.20.1 (4p-1); `docs/compat.md` r287 e r312; design M4 r524.

**Deviazione dalla scheda.** Per il passo 26 la scheda voleva "accovacciati una quindicina" di secondi: la nota lascia "una decina", perché nelle corse buone sono 8,3 s.

**Lasciata com'è**: `m3b-entrare-e-uscire.md` r97, "lo strumento non clicca tenendo premuto un tasto". Oggi lo sa fare, ma la riga sta sotto "Già verificato nella sessione cloud (14 novembre 2026)" ed è il racconto di quel giorno.

## Che cosa deve riempire il secondo tempo

- `README.md`
  - r11, la frase "La parte 4p-1 è verificata nel cloud sulle quattro varianti…": diventa strumenti-7, per la 4p-1 e la 4p-2.
  - r41, i tempi. Contro le misure del Task 9 su 1.21.1-neoforge non tornano `m3d` ("circa tre minuti e mezzo", 268 s), `m4p1` ("da sette a otto minuti", 493 s) e `m3a` ("8,5-10 minuti", 587 s, ma 659 s su 1.20.1-forge). Al limite `m4b` ("poco più di tre minuti", 219 s). Gli altri tornano.
  - r63, la cartella `m4p2-screenshot/`, quando c'è.
- Design del pesante, §13
  - r942: l'unione su `main`; e "Il codice fa ciò che §12 dice", da riconfermare dopo i Task 8c e 8d.
  - r947: su quali varianti si sono misurate le luci. Finora la tuta di oggi su 1.21.1-neoforge e 1.20.1-forge, il pesante anche su 1.20.1-fabric.
  - r948: "sulle quattro varianti" viene dalla sequenza intera su 1.21.1-neoforge e da una breve sulle altre tre: da riconfermare con le corse.
  - r949: "Visto su 1.21.1-neoforge e su 1.20.1-fabric" diventa "sulle quattro varianti", se passano.
  - r950: i tempi come intervalli delle quattro varianti.
  - r957-963: la "coda", se l'ultima revisione aggiunge qualcosa.
  - r976, r978 e r979: le risposte del proprietario, se arrivano (secchi su Fabric 1.20.1, clic tenuto, protezione per 2).
- `docs/compat.md` r210, r261, r262, r276, r280 e r414: possono dire "sulle quattro varianti" per `m4p2_shots.sh`.
- `m4d-grafica.md` r38: lo stesso per gli undici controlli di `m4d_shots.sh`.
- I conti finali, se cambiano: 315 sta in `README.md` r35; 502 non è scritto in nessuno di questi file.

## Rilettura del mio diff

- Nelle righe aggiunte nessun nome di modello o di fornitore, nessun dato personale, nessun rimando nuovo a task, piano, registro o revisioni.
- Nessun documento dice che il pacchetto della grafica del pesante manca. Il design §7, punto 11, dice ancora che vive solo nel contenitore, ma §12 (r746) lo elenca fra le frasi superate.
- Ricontrollati nel codice e nei dati: le due ricette, i test nominati, le scritte in inglese, il conto dei controlli di `m4p1_shots.sh`, le soglie di `m4p2_shots.sh`, che cosa toglie un clic accovacciato ripetuto (`FrameInteractions.unmount`). La regola del rientro coincide con il codice che il Task 8c sta scrivendo, guardato in sola lettura.
- Rileggendo ho aggiunto il clic breve al passo 37 della 3b e al passo 21 della 4a: lì un clic lungo toglie anche la cella, o un pezzo.

## Dubbi e avvisi

- **Il grafo è indietro**: non conosce §13 né le note nuove. Lo aggiorna chi coordina.
- **La checklist nuova non è su questo ramo**: README, note e `docs/compat.md` nominano `m4p2-pesante-banco-e-stazione.md`, che arriva con il Task 10a. Le note le affidano le luci spente nell'inventario, nell'anteprima e nel braccio, e la scritta "No cell": nella bozza ci sono (passi 21, 22 e 27). Se quei passi cambiano, vanno riguardate `m4c-hud.md` r48 e `m4d-grafica.md` r28.
- **Per il Task 8c**: `docs/compat.md` r28 dice che un salvataggio di prima "si legge acceso e lo corregge il primo tick". Vale per la tuta indossata; per il telaio piazzato, dopo §12.14, non più. Non l'ho toccata.
- **Un test non ancora committato**: `docs/compat.md` r465 e §13 r977 nominano `HeavyReachTest.jumpingTowerIsOutOfReach`, che è nell'albero di lavoro del Task 8c. Se cambia nome, vanno cambiati lì.
- **Letto, non visto**: il clic tenuto e la salita su Fabric 1.20.1 vengono dal codice e dal gioco [javap], non da una prova nel client. §12.14 e `docs/compat.md` lo dicono; le note delle checklist no.

---

# Secondo tempo, prima metà: le note dopo le correzioni al codice

Stato: **finito**, con gli avvisi in fondo; l'ultima metà aspetta le corse. Stesso clone, ramo `m4p2-documenti-2`, BASE `eeb36b0dd01f26ae9f9a322189af74b829264532`. Solo documenti: niente Gradle, client o server.

Commit: `e1ea077` "docs: le note sulle checklist dopo le correzioni al codice" (11 file, 28 righe in più e 17 in meno, firmato, non pushato). I numeri di riga qui sotto sono quelli di questo commit.

## Le sette richieste

1. **Frasi rese false dal Task 8c.**
   - `m3b` r48: c'era già tutto (punto 5: i passi 12 e 37, la voce "Entrare", la riga della tabella). Non cambiata.
   - `m3c` r91, punto 8: c'erano già i passi 28, 31, 43, 78 e 104 e la voce "Una tuta senza cella". Aggiunte la riga "entrare in un telaio senza cella, o con una cella vuota" della tabella e la risposta "dentro una tuta senza cella", che prima si chiamava solo "l'ultima risposta".
2. **Clic accovacciati da dentro il riquadro (Task 8e): niente da cambiare.** Cercati per contenuto in tutte le checklist di prima. Ogni clic accovacciato su un telaio parte da fuori: 3b 20, 37 e 38; 3c 50, 51, 59, 78 e 79; 4a 21-23; 4p-1 9 e 20. I due soli passi che portano dentro il riquadro di un telaio piazzato (3b 21, 3c 65) non cliccano accovacciati.
3. **`m4p1` r13**: aggiunti 24, 10 e 11, e anche 17 e 25, che i punti 2 e 13 nominano. Ai passi 10 e 11 i pesanti guardano il giocatore, e la cella spenta sta sulla schiena: per questo la frase dice "c'è qualcosa in più da sapere" e non più "si vede". Il 14 e il 15 restano fuori: lì non cambia nulla.
4. **Perché il cloud non prova certe cose.**
   - `m3b` r48, punto 7, e `m3c` r91, punto 10: lo strumento sa trascinare e cliccare da accovacciato, ma nessuna sequenza lo fa ancora su quelle cose. Corretto nelle note, perché r97 e r215 stanno sotto "Già verificato", con la data.
   - `docs/compat.md` r449: dà già il motivo vero dal primo tempo ("nessuna sequenza dello strumento senza schermo getta un segnaposto"). Non toccata.
   - In `m3c` r215 "lo strumento clicca in un istante: passo 113" è ancora vero, quindi resta. Nel repository nessun'altra frase nega che lo strumento trascini o clicchi con Maiusc.
5. **"Missing sound for event".** `tools/client/README.md` r367-368, e le note di `m4b1` r13, `m4d` r26 e `m4p1` r31 (punto 17). Le prove sono qui sotto.
6. **Design del pesante, §13**: la testa (r949, con le due frasi), il rimando in r964, il punto nuovo "La seconda rilettura" con i quattro rilievi (r970-974) e la frase su ciò che le sequenze non vedono (r995). Due rilievi c'erano già prima e due sono nati con la correzione del portale, e così è scritto. Nessun conto di test.
7. **`HeavyReachTest.jumpingTowerIsOutOfReach` esiste**: `src/test/java/com/toxineren/exoframes/client/HeavyReachTest.java:72`, entrato con `37ad3c6`. Prova ciò che dicono `docs/compat.md` r465 e §13 r989: con i piedi a 1,0013 e a 1,0244 dal pavimento il blocco è fuori portata, a 0,99 no, con gli occhi in piedi e accovacciati.

## Aggiunte che la richiesta non nominava

- **`m4a` r74, `m4a1` r61 e `m4c` r44** ripetono nelle loro note lo stesso elenco di righe innocue, con la stessa mancanza. Ora sono "Quattro righe", e "cinque" con quella del pesante (r78, r63 e r46). La bozza della checklist nuova dice già "Cinque righe".
- **`README.md` r11**: fra ciò che cambia nel telaio di oggi c'è anche smontarlo da dentro il riquadro. Senza, il Task 8e rendeva falsa la frase.
- **Design del pesante, §6, riga della 4p-2** (scritta da me nel primo tempo): elencava le cose di §12.14 senza quella nuova.

## Prove

In `task-10b-prove/`:

- `comandi-secondo-tempo-1.txt`, sul commit con l'albero pulito: `check_sources.sh`, `check_data.sh` e `check_art.sh` danno `OK`; i due `grep -c` su `README.md` danno 0 e 3, come attesi; `git diff --stat <BASE> -- src` è vuoto; `graphify-out/`, `docs/memoria/`, `docs/compat.md` e la checklist nuova non sono toccati.
- `due_suoni.txt` (lo rifà `due_suoni.py`), su 687 `client.log`:
  - 661 hanno le due righe, sempre queste due e sempre `WARN`, su tutte e quattro le varianti;
  - ce n'è una coppia per caricamento delle risorse: una nei 617 log senza F3+T, due nei 44 con un F3+T;
  - vengono sempre prima di `Error starting SoundSystem`;
  - dei 26 log senza, 21 sono finti o vuoti, fatti per provare gli strumenti, e 5 sono di client fermi durante l'avvio;
  - le due voci mancano nel `sounds.json` di 1.20.1 e in quello di 1.21.1.
- `due_suoni_bytecode.txt`: in `SoundEngine.reload()` l'avviso viene prima di `loadLibrary()`, sulle quattro varianti e senza condizioni sull'audio. "Anche su un PC" viene da qui: nessun log di un PC l'ha mostrato.

Uno script ha controllato le righe aggiunte: marcatura pari, niente spazi in coda, nessun nome di modello, fornitore o persona, nessun rimando a task, piano o revisioni. Non fatti, come dice l'incarico: le build, `check_jars.sh`, `run_gametests.sh`.

## Avvisi

- **I documenti descrivono il gioco con il Task 8e dentro** (§13, §6 e `README.md` r11): non vanno su `main` senza. Le frasi combaciano con il suo codice in corso, guardato in sola lettura (`PortalArrival.settle`, `SuitTick`, `FrameInteractions.unmount`); se cambia ancora, vanno riguardate §13 r970-974.
- **Design M3 §5.4** (`2026-11-13-m3-telaio-design.md` r188, "accovacciato a mano vuota"): dopo il Task 8e la regola è incompleta. La riga sopra ha già la parentesi sul rientro, questa no. Il file non era fra quelli chiesti, quindi non l'ho toccato. Testo proposto: "(dalla 4p-2, a chi ha già gli occhi dentro il riquadro del telaio un clic che non trova nulla toglie il primo pezzo rimasto: design dell'exoframe pesante §12.14)".
- **La checklist nuova** (bozza delle 13:16) parla del rientro (r21 e passo 27) ma non dello smontaggio da dentro, e a r42 dice 315 test.
- **Il messaggio del commit** dice che nella 3c anche la risposta "dentro una tuta senza cella" vale "solo da fuori". È detto male: quella risposta ora si può vedere, come dice la nota.
- **Il grafo**: questo commit non aggiunge titoli.

## Che cosa resta per l'ultima metà

Sostituisce l'elenco del primo tempo, con i numeri di riga di adesso.

- `README.md`: r11, la frase di verifica della 4p-1 e della 4p-2; r35, il conto dei test (315, da rivedere con il Task 8e); r41, i tempi di `m3d`, `m4p1`, `m3a` e `m4b`; r63, la cartella `m4p2-screenshot/`.
- Design del pesante, §13: r949, l'unione su `main`, e "Il codice fa ciò che §12 dice" da riconfermare; r954 le luci, r955 la visuale, r956 lo smontaggio da terra, "sulle quattro varianti" se passano; r957, i tempi come intervalli; dopo r974, ciò che aggiunge l'ultima revisione; r988, r990 e r991, le risposte del proprietario.
- `docs/compat.md` r210, r261, r262, r276, r280 e r414: "sulle quattro varianti" per `m4p2_shots.sh`. Il Task 8e cambia il file, quindi i numeri possono spostarsi.
- `m4d-grafica.md`: r30, la parentesi su ciò che si è guardato nel cloud a luci spente; r40, gli undici controlli di `m4d_shots.sh`.
- Ciò che cambiano le prove nel client della checklist nuova.

---

# Terza parte: i limiti adesso, i valori dopo le corse

Stato: **la prima metà è finita, l'ultima è pronta da riempire**. Stesso clone, ramo `m4p2-documenti-3`, portato in avanti da `71734f2` a `84c7dfc` prima di cominciare (la checklist nuova e la memoria, nessuno dei miei file). Solo documenti: niente Gradle, client o server. Non pushato.

Due commit, firmati, da portare sul ramo tutti e due, in quest'ordine:

- `d329c01` "docs: i limiti trovati dall'ultima rilettura del codice";
- `2482db2` "docs: i test in mondo sono 316, e i limiti nuovi detti con più precisione".

Insieme cambiano cinque file, 40 righe in più e 16 in meno: `README.md`, `docs/compat.md`, il design M4, il design del pesante, `docs/test-in-gioco/m4d-grafica.md`. I numeri di riga qui sotto sono quelli di `2482db2`.

## Le sette richieste

1. **`docs/compat.md` r466, "Cadere nel telaio bloccato di un altro"**: le uscite sono complete, con chiunque scavi la parete di lato e, a piedi, il secchio d'acqua. L'inizio ora dice "può restarci chiuso", l'acqua si versa "più in alto che si può, perché si nuota solo fin dove arriva", la frase finale è rimasta.
2. **Gli otto posti** (r471). Il modo sicuro è fare posto prima, o buttare con Q ciò che resta in mano. I due tasti tenuti insieme: "nei conti basta sempre… ma nessuno l'ha provato".
3. **Arrivare a ridosso di un ostacolo** (r472): le altezze, i due casi (teletrasporto con le due corporature, portali del Nether con il pesante) e quando non ci si muove.
4. **Il portale che cambia dimensione al tocco** (r477): "Letto nel bytecode del gioco, non visto giocando", con la stima del secondo lettore.
5. **§12.14 del design del pesante**: "Chi non si sposta" dice che la guardia copre una strada sola; il punto nuovo "Sposta anche chi tocca solo di fianco"; "Non copre" rimanda alle uscite; il punto nuovo "Vuole otto posti liberi". Le regole non cambiano.
6. **§13**: "La terza rilettura" (r978-982), ogni rilievo con la voce di `docs/compat.md` dove sta il limite; in "Per le parti dopo" (r994-997) i tre rimedi, con ciò che lasciano fuori e perché le due varianti più semplici sono peggiori.
7. **Altre frasi rese false dai rilievi**: `arrivo-1` vale anche per il telaio di oggi, quindi era incompleto "il telaio di oggi è quello di prima, salvo…" in `README.md` r11 e in §12.13. Corrette tutte e due, e in r11 ci sono anche gli otto posti. Le note delle checklist di prima restano vere.

Ricontrollato da me, oltre a leggere il codice citato: nel bytecode dei quattro jar `EndPortalBlock.entityInside` cambia dimensione subito solo sulle due 1.20.1, e `awaitingPositionFromClient` c'è in tutti; i sei pezzi, la cella e il telaio hanno `stacksTo(1)`; i numeri di `arrivo-1` tornano con un modello mio (`task-10b-prove/arrivo_conti.py`).

## Le tre frasi superate dalle prove nel client

1. **§12.6** (r841): da accanto, in una galleria alta 2, vengono via solo le gambe e la cella; chi entra nel riquadro lo smonta tutto. §3.3 dice ancora il vecchio limite di 4,2, ma è fra le sezioni superate: la riga che le elenca (r746) ora rimanda anche a §12.14, e nomina §1.3, che dice la stessa cosa.
2. **La spia dell'avambraccio**: `docs/compat.md` r210 e r219, design M4 r721 e r734, §13 del pesante (r1007), e una voce nuova nella nota di `m4d-grafica.md` (r37). È l'unica checklist di prima che la chiede. Dicono anche il limite della prova: 960×540, e con una finestra più larga di 16:9 nessuno l'ha guardata.
3. **`m4d-grafica.md` r30**: a luci spente si sono guardati tutti i disegni, sulle due varianti.

Dalle stesse prove, in §13: i due valori di corsa della visuale sono misurati su tre varianti e non su una (r957). E dai server dedicati una riga sui quattro (r960).

**Il secondo commit** corregge cose mie: `README.md` r35 contava ancora 315 test in mondo (sono 316); senza otto posti può restare in mano anche la cella, non solo un pezzo; il file di config dei server dedicati è quello di prima della 4p-2, ricostruito uguale byte per byte, non "scritto prima".

## Prove

`task-10b-prove/comandi-terza-parte.txt`, prima e dopo ciascun commit: `check_sources.sh`, `check_data.sh` e `check_art.sh` danno `OK`; `git diff --check` è pulito; `src/`, `tools/`, `graphify-out/` e `docs/memoria/` non sono toccati; l'albero è pulito; le due firme ci sono. `controlla_diff.py`, sulle righe aggiunte, segna due righe: sono `Done (` e `add(tests,` fra accenti gravi, con la parentesi aperta apposta. Non fatti, come dice l'incarico: le build, `check_jars.sh`, `run_gametests.sh`.

## L'ultima metà

In `task-10b-prove/`, senza commit:

- **`ultima-meta.md`** sostituisce l'elenco "Che cosa resta per l'ultima metà". Ha trentatré posti, ognuno con la riga, il testo di oggi, quello nuovo e la condizione; ciò che manca è segnato `⟦così⟧`, con la fonte. Poi ciò che è solo da confermare, che cosa fare se una corsa non passa, e il messaggio del commit.
- **`ultima_meta.py`** lo legge, dice se ogni testo di oggi c'è ancora, prende i secondi dalla tabella del Task 9 e scrive. Non scrive nulla se la tabella non dice `OK tabella: 48 corse`, se un testo è cambiato o se manca un valore.

Provato su una copia, con una tabella finta di quarantotto corse: scrive i posti giusti, rifiuta la tabella di dodici corse, la cartella degli scatti che manca e un testo cambiato, e rifatto non cambia nulla. La prova ha trovato un errore mio: la seconda volta una frase si aggiungeva di nuovo. Oggi tutti i testi sono al loro posto.

## La checklist nuova

Letta tutta: nessun passo contraddice i quattro rilievi. Ha già gli otto posti, l'ostacolo accanto all'arrivo e chi scava di lato; al passo 28 l'inventario è vuoto, e ai passi 24-26 si arriva sul piano di mezzo del portale, senza nulla accanto. Il limite dei portali che scattano al tocco non c'è, e non serve: nessun passo ne usa uno.

## Avvisi

- **I tempi delle prime corse finali non valgono.** `m3b` e `m3c` su 1.20.1-forge hanno preso 257 e 250 s, il doppio delle altre volte, per il `nice` che non aveva effetto; durante `m3b` girava anche il mio secondo `check_art.sh`. `ultima-meta.md` esclude dai tempi `m3a`, `m3b` e `m3c` di quella variante, e per tutti gli altri propone il testo e non lo scrive da solo.
- **Due frasi in `tools/client/README.md`, che non è fra i miei file.** r240 manda alla checklist della 4d anche la spia dell'avambraccio, che la checklist non chiede più; a r280 manca la frase sugli scatti di riferimento (`dove.md`, parte 4). I testi sono pronti: `strumenti-spia` e `strumenti-scatti`. Serve sapere chi li scrive.
- **Il grafo**: nessun titolo nuovo in questi due commit.

# Ultima metà: i valori delle quarantotto corse

**Stato: fatto.** Un commit solo, solo documenti, firmato: `b3b22f3` sul ramo `m4p2-ultima-meta` del clone, su `e8f658d`. Non pushato. `origin/m4p2-banco` nel frattempo è andato a `5566622`, che tocca solo `docs/memoria/`: nessun file in comune, l'unione di prova riesce senza conflitti.

File: `README.md`, `docs/compat.md`, il design del pesante, `m3b-entrare-e-uscire.md`, `m4d-grafica.md`, `m4p1-pesante-dentro-e-fuori.md`, `m4p2-pesante-banco-e-stazione.md`. Nessun titolo nuovo.

## Le tre osservazioni

1. **§1.4 del design del pesante** (r40): "sono un difetto, salvo le differenze scritte in §2.6 e §12.13". Scritte e non "decise": fra quelle di §12.13 c'è l'arrivo a ridosso di un ostacolo, che per §12.14 "non era voluto" ed è un limite.
2. **Passo 22**: chiede un'annotazione, ma solo a una condizione. "Cosa riportare" (r296) ora la nomina: la spia dell'avambraccio, solo se con una finestra più larga di 16:9 la si vede. Gli altri passi che chiedono di annotare c'erano già tutti.
3. **Checklist della 4p-1** (r54 e r322): la telecamera "arriva con la 4p-3". Nel design la domanda 9 (r246) e §11 (r730) dicono "in una parte dopo la 4p-1": è vero e datato, e §5.6 nomina già la 4p-3. Lasciati.

## I posti di `ultima-meta.md`

Ventisette applicati su trentatré:

- `README.md` r11 (verificata nel cloud), r65 (la cartella degli scatti), r43 (i dodici tempi: sei cambiano, sei restano con le stesse parole);
- `docs/compat.md` r210, r261, r262, r276, r280, r414;
- design §13: r951 (un'unione sola), r953, r956, r958, r959 (i tempi), r983 (l'ultima revisione, con la frase di chi coordina);
- `m4d-grafica.md` r41.

I tempi sono quelli di `durate.py`, la regola in comune con il Task 9. Cambiano: `m3c2` da uno e mezzo a due minuti, `m3d` da quattro a cinque, `m4b` da tre a quattro, `m4c` da sette a otto, `m4d` da sei a sette, `m4p1` circa otto. In §13: `m4p2` 237-261 s, `m4d` 375-411, `m4p1` 466-507.

Sei lasciati:

- `d13-secchi`, `d13-salita`, `d13-clic`, `d13-protezione`: il proprietario non ha risposto (la sua risposta delle 20:11 UTC è sulla grafica della 4p-3);
- `strumenti-spia` e `strumenti-scatti`: sono in `tools/client/README.md`, del Task 9, che ha già i due testi in `dove.md`.

**Un testo preparato era sbagliato** e l'ho stretto prima del commit: `d13-finestra` diceva "uguali al pixel sulle altre tre varianti" di tutto il punto, ma il controllo negativo a 32 (`184x219+596+74`) è misurato solo su 1.21.1-neoforge. Ora dice "nelle corse finali uguali al pixel".

## "Già verificato" e le frasi gemelle

- **Checklist della 4p-2**, r45: le corse di chiusura sono un fatto. r56: i due numeri della visuale di corsa sono misurati su tre varianti, gli altri su quattro. r58, nuovo: le undici sequenze di prima passano con le soglie di prima, quarantotto corse in tutto sul codice di `644ba24`; il server dedicato, che le altre checklist nominano e questa no. 502, 316, ventuno e venti test nuovi, la data e il commit dei jar erano già giusti: li conferma la verifica finale.
- "Con le soglie di prima" l'ho controllato confrontando le costanti di ogni sequenza con quelle di `main`: nessuna soglia cambiata; soglie nuove solo in `m4d` e `m4p1`, che hanno due controlli in più ciascuna.
- Il codice delle corse: i quattro commit su cui sono girate non differiscono da `644ba24` fuori da documenti, grafo e `tools/client/README.md`.
- **Nota della 4p-1**, r21: i sedici controlli passati sulle quattro varianti, come la frase gemella della 4d.

## Valori fuori posto

Nessuno fa cadere un controllo. Scritti nei documenti:

- le luci della coppia spenta e accesa: 2249 su 1.20.1-fabric, 2247 sulle altre (§13, r956: "da 2247 a 2249"); con le opzioni predefinite 2770 su 1.20.1-fabric, 2771 sulle altre;
- la riga dell'orizzonte con 25 luci c'è su tutte e due le 1.20.1, non solo su Forge (r962);
- il rosso della cella è 145 sulle due 1.20.1 e 146 sulle due 1.21.1 (r956): non era nella tabella, l'ho misurato sugli scatti;
- l'attimo senza tuta all'ingresso si vede in tre scatti del 24/12, su tre varianti, e non in due: c'è anche 1.21.1-fabric (§13 r1001, `m3b-entrare-e-uscire.md` r93).

Lasciati, perché dove sono scritti sono misure con la loro data:

- `m4d` su 1.20.1-fabric: 208 e non 209 (`fronte`), 162 e non 160 (`stati`); nel design M4 §16 e nella tabella di `m4d-grafica.md`;
- `m4p1` `indossato`: larghezza da 284 a 295 e magenta da 22 444 a 23 178 (scritti 285-295 e 22 630-23 153); `finestra`: fino a 8890 (scritto 8884). Nel design del pesante §11, r709 e r710. Nelle testate degli script li aggiorna il Task 9.

## Prove

`task-10b-prove/comandi-ultima-meta.txt`: `check_sources.sh`, `check_data.sh` e `check_art.sh` danno `OK`; `git diff --check` è pulito; `src/`, `tools/`, `graphify-out/`, `docs/memoria/` e il piano non sono toccati; la firma c'è e l'albero è pulito. `controlla_diff.py` segna due righe, tutte e due a posto: `Done (` fra accenti gravi, e l'intervallo `[0, 360)` di `docs/compat.md` r262, che c'era già. `ultima_meta.py` rifatto non cambia nulla. Il diff l'ho riletto per intero; nelle righe aggiunte nessun nome vietato e nessun percorso di questa macchina. Non fatti, come dice l'incarico: Gradle, client, server.

## Avvisi

- **La cartella `m4p2-screenshot/`** è nominata nel `README.md` e nella checklist, ma arriva con il commit del Task 9: i due commit vanno su `main` insieme. I nomi citati nei documenti ci sono tutti fra i diciotto file già pronti nel suo clone (`clone-tempo3`); i nove di 1.20.1-forge li ho guardati, e mostrano ciò che la checklist dice.
- Nel clone resta la cartella vuota `docs/test-in-gioco/m4p2-screenshot`, che git non vede.
