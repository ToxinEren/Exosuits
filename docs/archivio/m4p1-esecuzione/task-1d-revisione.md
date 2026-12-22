### Spec Compliance

- ✅ **Conforme alla specifica, con le decisioni D1-D5.**
  - **I file.** I 18 file del diff sono quelli degli Step 1-4 del brief, più i tre di D4 e il design.
    - I tre di D4: `tools/art/heavy_placeholder.py`, `geo/exoframe_heavy.geo.json`, `test/art/HeavyPlaceholderGeometryTest.java`.
    - Il design viene da `a3167ea`, il commit di chi coordina, e qui non lo giudico.
    - Niente sotto `graphify-out/`.
  - **Step 1, `EXO_SHOT_PLAIN_VIEW`** (`tools/client/client_shot.sh`):
    - `:291-297`: il predefinito è `false`. Un valore diverso da `true` e `false` passa da `fatal`, che scrive `ERRORE: ...` ed esce con 2 (`:155`). Il controllo viene prima di `mkdir` (`:328`) e di ogni avvio.
    - `:421-426`: con `true` le tre righe `entityShadows:false`, `bobView:false` e `fovEffectScale:0.0` vanno in fondo a `options.txt`.
      - Il file si riscrive con `cat >` a ogni esecuzione (`:399`): un'esecuzione con `false` dopo una con `true` non le eredita.
      - Il heredoc (`:399-420`) non ha già quelle chiavi: nessun doppione.
    - Commento di testa (`:56-58`), elenco delle variabili con il perché (`:86-92`), uscite (`:97-99`), tutti con design exoframe pesante §10.1.
    - **Le dieci sequenze.** Due righe ciascuna, il commento del brief e `unset EXO_SHOT_PLAIN_VIEW`, dopo l'ultimo `unset`:
      - `m3a_shots.sh:29-30`, `m3b_shots.sh:46-47`, `m3c_shots.sh:51-52`, `m3c2_shots.sh:42-43`, `m3d_shots.sh:98-99`;
      - `m4a_shots.sh:208-209`, `m4b_shots.sh:173-174`, `m4c_shots.sh:146-147`, `m4d_shots.sh:100-101`;
      - `m3c_rules_shots.sh:76-77`, subito prima della chiamata (`:78`).

      Nessun'altra riga cambia.
  - **Step 2, `tools/client/m4p1_shots.sh`, con D1-D3:**
    - **I passi.**
      - I passi 1-6 (`:181-213`) sono quelli del brief alla lettera, ogni `execute if|unless` compreso. Cambia solo l'inclinazione 36 dei due scatti indossati (`:202`, D2).
      - Il passo 7 (`:217-221`) ha `$F1` prima del `tp`, quindi i due scatti della cella hanno l'interfaccia visibile, e l'inclinazione `180 -15` (D1).
      - Il passo 8 (`:223`) non ha più `$F1`. F1 scatta due volte in tutto (`:181`, `:219`), F5 sempre a coppie fino alla prima persona (`:203-204`). L'esecuzione finisce quindi in prima persona con l'interfaccia visibile.
      - Fuori dalle decisioni cambia un solo passo, `@attendi 8` (Minor 1).
      - Gli scatti sono sette (`:225`).
    - **I controlli.**
      - `sagoma` (`:296-315`): righe in fondo entro `SIL_BOTTOM_TOL`=4 (`:165`, D3); rapporto 154-168 (`:157-158`); ogni lato entro 2 da `SIL_RECT` (`:306-310`).
      - `indossato` (`:318-337`), come vuole D2: rapporto 126-145 (`:159-160`); riga in fondo al più `WORN_BOTTOM_MAX`=537 (`:163`, `:326`); cima e fondo entro 2 da `WORN_RECT` (`:328-331`), la larghezza no.
      - `cella` (`:340-353`): almeno `CELL_MIN` al buio; al più un ventesimo di distanza dal giorno (`:275-278`); il riquadro dentro `CELL_RECT`.
      - `mosso` (`:356-360`).
    - **Riquadri e soglie** (`:137-169`), ciascuno con il valore misurato accanto:
      - `CELL_MIN`=300 è la metà dei 600 misurati.
      - `CELL_RECT` è `50x12+455+229` allargato di 8 pixel per lato.
      - Con un riquadro vuoto, `judge` (`:282-290`) dà KO "da misurare" con il riquadro misurato. Lo mostra la prima esecuzione su 1.21.1-neoforge (`task-1d-prove/cancello/neoforge.txt:105-107`).
    - **La forma delle sequenze.**
      - Il commento di testa (`:1-110`) ha posti, passi, controlli, l'immagine sbagliata che ciascuno rifiuta, cosa non prova, durata e uscite.
      - `M4P1_SOLO_CONTROLLI` (`:229`, `:251-253`, `:371-372`).
      - Una variante sconosciuta esce con 2 prima di tutto (`:126-134`).
      - `EXO_SHOT_SERVER_CONFIG` ed `EXO_SHOT_CLIENT_PREFS` sono tolte (`:112-115`). `EXO_SHOT_MAIN_HAND` ed `EXO_SHOT_PLAIN_VIEW` passano all'esecuzione (`:240`, `:250`).
    - **Le prove negative del rapporto** hanno ciascuna il suo ramo nel codice:
      - il rapporto 1,00 sta sotto 154 e sotto 126 (`:304`, `:325`);
      - la riga in fondo 539 supera 537 (`:326`);
      - 0 luci stanno sotto 300 (`:344`);
      - il riquadro `50x12+455+263` esce da `CELL_RECT`, perché 263+12 > 221+28 (`inside`, `:346`);
      - una riga `moved wrongly` fa fallire `mosso` (`:359`).
  - **D4.**
    - **Il generatore.**
      - `tools/art/heavy_placeholder.py:82-91`: la tabella `COPLANAR_FACES` con le quattro facce di D4; il lato sinistro viene per specchio.
      - `inset` (`:155-164`) si applica all'ingombro prima di togliere il tunnel (`:200-202`).
      - Il tunnel si calcola ancora sull'ingombro intero (`:146`), quindi resta aperto fino alla faccia dietro.
    - **La geometria rigenerata.** Ho ricavato dagli hunk ogni cubo cambiato: sono 36 cubi in 20 ossa, cioè le cinque righe `p2` per i quattro stati. Ognuno rientra di 0,05 solo sulle facce nominate:
      - torso: z min da -5 a -4,95 (20 cubi) e z max da 4,75 a 4,70 (16 cubi; il cubo davanti al tunnel finisce a 2,75);
      - braccio destro: x min da -9,5 a -9,45; braccio sinistro: x max da 9,5 a 9,45;
      - gambe: y min da 0 a 0,05.

      Nessun altro cubo cambia. Atlante e maschera non sono nel diff.
    - **Gli estremi del modello restano.** L'altro osso tocca ancora ciascun piano: p1 a z -5, `frameBody` a z 4,75, `frameRightArm` a x -9,5, `frameRightLeg` a y 0 (`heavy_placeholder.py:63-65,69`).
    - **Il test** (`test/art/HeavyPlaceholderGeometryTest.java`):
      - `:86-100`: l'eccezione con nome;
      - `:263-272`: per quelle facce vuole un rientro di esattamente `COPLANAR_INSET`, per le altre il contatto di prima;
      - `:334-349`: x min e x max si scambiano a sinistra;
      - Javadoc (`:36-39`, `:232-233`) con design exoframe pesante §4.5.

      Il diff non aggiunge né toglie nessun `@Test`.
    - I commenti citano design exoframe pesante §4.5. Il commit ha il messaggio suggerito da D4.
    - La verifica nel client chiesta da D4 è nel rapporto, righe 241-250.
  - **Step 4.**
    - `tools/client/README.md`:
      - la riga d'uso (`:36`);
      - il paragrafo, con la tabella dei controlli e i valori delle quattro varianti, che cosa guardare e che cosa non prova (`:238-249`);
      - `measure_lib.sh` (`:251`);
      - le variabili, con `EXO_SHOT_PLAIN_VIEW` e le dieci sequenze che la tolgono (`:285-288`);
      - "Errori" (`:294`) e "Quanto dura" (`:302`).
    - `tools/README.md`: `heavy_placeholder.py` e `m4p1_shots.sh` (`:3-8`), (e3) (`:13`), il segnaposto in `check_art.sh` (`:15`).
  - **Step 5 e vincoli globali.**
    - Il messaggio del commit `381e2ff` è quello del brief.
    - Righe aggiunte dei file `.sh`, `.py` e `.java`: l'unico carattere non ASCII è "§" (13 volte); nessun apostrofo tipografico; nessuna riga oltre 120 caratteri.
    - Righe aggiunte di tutti i file (577, cercate con `grep`): nessuna cita piano, task, decisioni, revisioni o il registro ("piano" compare solo come "stesso piano", in geometria); nessuna contiene nomi di modelli o di fornitori, né un indirizzo email.
    - Identificatori e messaggi in inglese: il messaggio della nuova asserzione Java è in inglese (`test/art/HeavyPlaceholderGeometryTest.java:267-268`). I messaggi degli script (`ERRORE: ...`, `ok`/`KO`, `FAIL`) sono in italiano come quelli di oggi degli strumenti: è la convenzione di `tools/`, come registra la revisione del Task 1c.
    - Le righe di attribuzione dell'ambiente nei messaggi di commit sono le stesse del commit di chi coordina, `a3167ea`, nello stesso pacchetto.
    - Dimensioni:
      - `m4p1_shots.sh` nasce con 380 righe, 110 delle quali di commento di testa, nella misura delle sorelle (da 303 a 578 righe: `m4d`, `m3d`, `m4b`, `m4a`, `m4c`);
      - per il resto crescite piccole: `heavy_placeholder.py` +30/-4, il test +48/-6, `client_shot.sh` +26/-4, `tools/client/README.md` +21/-6, `tools/README.md` +8/-7.
  - **Extra giustificati, non rilievi.**
    - `run()` con mano, vista piatta e cartella come parametri (`:237-249`): è la forma di `m3d_shots.sh` e `m4c_shots.sh`, pronta per le esecuzioni B e C.
    - La costante `FIRST_WAIT` (`:169`).
    - F1 spostato dal passo 8 al passo 7: lo vuole D1.
  - **Da portare al Task 8.** `EXO_SHOT_SPAWN_ANIMALS` ed `EXO_SHOT_AIM_LOG` non passano all'esecuzione perché `client_shot.sh` non le ha ancora (`spawn-animals=false` fisso, `:378`). Il Task 8 le aggiunge a `run` (`:240`).
- ⚠️ **Non verificabile dal diff:**
  - **Il cancello sulle quattro varianti e l'ordine di D5.**
    - Su 1.20.1-fabric, 1.20.1-forge e 1.21.1-fabric le uscite salvate finiscono con `OK <variante>` (`task-1d-prove/cancello/*.txt:109`). I quattro `log-check.txt` sono vuoti.
    - Per 1.21.1-neoforge è salvata solo la prima esecuzione (`neoforge.txt:109`, FAIL "da misurare"), non la riga `OK` dei soli controlli. L'ho rifatta su una copia, ed è OK (sotto).
    - Dal diff non si vedono l'ordine delle esecuzioni né che abbiano girato con lo script committato.
  - **Il contenuto di ogni commit.** Il pacchetto è cumulativo: se ne vedono solo l'elenco dei commit e i messaggi. Non posso verificare che D4 sia un commit a sé prima delle esecuzioni, che `c1e0731` sia intatto, né le firme.
  - **La configurazione dei mixin applicata su 1.20.1-fabric.** La mostrano le tre righe di `cancello/mixin-1.20.1-fabric.txt`: `Selecting`, `Preparing`, `Mixing GameRendererReachMixin ... into ...GameRenderer`. I nomi dei gestori nella classe esportata, citati dal rapporto, non sono in quel file.
  - **Conti e controlli di fine task.** 458 JUnit, 286 test in mondo e `OK sources`, `OK jars`, `OK data`, `OK art`, `OK arm_measure`, `OK passi` vengono da `fine-task.txt` e `gametests.txt`; non li ho rilanciati. In `fine-build.txt` e `rerun-120.txt` non c'è nessun avviso.
  - **I rifiuti per stima.**
    - Il pesante disegnato a 2,75 (rapporti 1,48 e circa 1,20) non è mai stato provato.
    - Il pesante senza strato delle luci, o con la maschera di oggi, è provato dipingendo di nero la cella su una copia degli scatti, non con un client senza lo strato.

    I rami del codice che li rifiutano ci sono.
  - **Le prove a vista.** Ho aperto una sola immagine, `dopo-D4/z-suole-a-prima-dopo.png`: strisce a sinistra, suola uniforme a destra. Le altre viste di D4 e gli scatti del cancello non li ho guardati.
  - **Le facce complanari rimaste** (le pareti del tunnel, la zona `n` del braccio). Le ha decise chi coordina in `07107e3`, fuori dal diff; non le ho verificate.
  - **`m3a_shots.sh` e `m4d_shots.sh` "come prima".** Visto solo sulle uscite salvate, non rilanciate.
    - `m3a_shots.sh`: 8 scatti su 8 `OK` su ogni variante (`sequenze-di-oggi/m3a-*.txt:103-111`).
    - `m4d_shots.sh`: OK sulle quattro varianti.
    - Su 1.21.1-fabric però `notte` dà 2756, nel riquadro `152x125+404+310` delle due 1.20.1 (`sequenze-di-oggi/m4d-fabric121.txt:122`). `tools/client/README.md:232` documenta 2745 per le due 1.21.1.
    - Il controllo passa, e il diff non può averlo causato:
      - tocca `m4d_shots.sh` solo con l'`unset`;
      - il cambio di `client_shot.sh` non fa nulla con il `false` predefinito;
      - D4 tocca solo la geometria del pesante.
    - Chi coordina decide se aggiornare la riga del README.
- **Controlli fuori dal diff e comandi** (per ciascuno, il rischio e che cosa ho guardato):
  - **Come ho letto il diff.** In cinque passate: righe 1-400, 400-850, 850-1250, 1250-1670 e 1670-2085 del file. Nessun hunk da giudicare era tagliato a metà funzione. I numeri di riga vengono dalle intestazioni degli hunk.
  - **`client_shot.sh`**, file cambiato, letto solo con `grep` e `sed` sulle righe fuori dagli hunk (`:155`, `:328`, `:378`, `:399-420`). I rischi:
    - che `fatal` non esca con 2;
    - che il controllo venga dopo la creazione delle cartelle;
    - che `options.txt` si apra in aggiunta ed erediti le tre opzioni da un'esecuzione precedente, o abbia chiavi doppie.
  - **`measure_lib.sh:20-58`.** Rischio: una misura non riuscita che dà un OK falso, o che rompe lo script (`close` con un valore vuoto). Risultato:
    - `val` dà -1 e `box` dà zeri;
    - `verdict` fa fallire ogni riga con `misura-non-riuscita`.

    Ne viene un KO, mai un OK falso né un errore aritmetico.
  - **Le sequenze sorelle.** Rischio: duplicazione, forma e dimensioni. Guardati `m4d_shots.sh:208-212`, `m3d_shots.sh:205-224`, `m4c_shots.sh:330-346`, `m4a_shots.sh:356-375,479-496` e `m4b_shots.sh:477-494`, con un `diff` della coda contro `m4a` e contro `m4b`, e `wc -l` delle cinque (Important 1).
  - **`tools/art/README.md:358-369` e `measure_lib.sh:2-3`.** Rischio: documenti resi vecchi dal task (Minor 4).
  - **"GeckoLib" nel commento di testa (`m4p1_shots.sh:5`).** Rischio: la regola "GeckoLib nominato solo in `compat/impl/`". La parola è già in sei file di `tools/`, e la regola riguarda i sorgenti Java.
  - **`arm_measure.sh:93-94`.** Rischio: scrivere nel repository rifacendo i controlli. Usa una cartella temporanea sua, che toglie alla fine.
  - **L'unico comando lanciato.** `M4P1_SOLO_CONTROLLI=1 bash tools/client/m4p1_shots.sh 1.21.1-neoforge` su una copia di `cancello/1.21.1-neoforge`, nel blocco appunti, fuori dal repository.
    - Righe `ok` per `sagoma`, `indossato`, `cella` e `mosso`, con gli stessi valori della tabella del rapporto.
    - Poi `OK 1.21.1-neoforge: scatti in <cartella> (esecuzione saltata, solo i controlli)`, uscita 0.

### Strengths

- **Fedeltà al brief.** Lo script segue il brief passo per passo. D1-D3 sono applicate dove dicono e solo lì, con il valore misurato accanto a ogni soglia e a ogni riquadro. I commenti spiegano le due scelte nuove citando solo il design:
  - nella cella l'interfaccia visibile, perché senza lo scatto ha 21 colori e `client_shot.sh` ne vuole 64;
  - negli scatti indossati l'inclinazione 36, perché tiene i piedi nello scatto.
- **`judge` (`:282-290`) rende esplicito il flusso dello Step 3** (misura, scrivi, rifai i controlli). Un riquadro vuoto dà KO con il riquadro misurato e lo stato del resto del controllo. Per la cella stampa già il riquadro allargato.
- **Ogni controllo ha il suo caso sbagliato ma plausibile,** nel commento e nel README. Il rapporto prova i rifiuti su copie degli scatti. Lo scatto a 30 gradi ha il rapporto 1,38, dentro l'intervallo, ma la riga in fondo 539: la riga in fondo di D2 serve davvero.
- **D4 in TDD.** Prima la regola del test (RED: `expected: <-4.95> but was: <-5.0>`), poi il generatore.
  - Il test vuole il rientro esatto: togliere la correzione, o cambiarne la misura, lo fa fallire.
  - Il rientro si applica prima della sottrazione del tunnel, che resta quello del design.
- **Il perimetro di D4 è rispettato.** Le facce complanari che la decisione non nomina sono misurate (aree esposte) e portate a chi coordina, invece di allargare la correzione da sé.
- **La configurazione dei mixin di Fabric** è provata nel client vero con il log di Mixin. È più del "nessun errore nel log" che il brief chiedeva.
- **Le dieci sequenze** sono toccate in modo uniforme: due righe ciascuna, lo stesso commento.

### Issues

#### Critical (Must Fix)

Nessuno.

#### Important (Should Fix)

1. **(Imposto dal piano) Lo scheletro delle sequenze è copiato una sesta volta.**
   - **Che cosa si ripete:**
     - il verdetto finale, `tools/client/m4p1_shots.sh:363-380`: identico a `m4a_shots.sh:479-496` e a `m4b_shots.sh:477-494` salvo il nome della variabile, verificato con `diff` su tutti e due;
     - `run()` (`:237-249`): è quello di `m3d_shots.sh:212-224` e di `m4c_shots.sh:334-346`, con un'altra variabile d'ambiente;
     - `close()` (`:274-278`): è `m4d_shots.sh:208-212` riga per riga.
   - **Perché conta.** Un cambio nel modo di riportare un'esecuzione fallita o il verdetto, per esempio una nuova uscita di `client_shot.sh`, va fatto in sei file. Le copie già divergono: il messaggio "esecuzione saltata, solo i controlli" c'è in `m4a`, `m4b` e `m4p1`, non in `m3d`, `m4c` e `m4d`.
   - **Perché è del piano.** Il brief vuole `m4p1_shots.sh` "nella forma di `m3d_shots.sh`" e non mette fra i file del task `measure_lib.sh`, la casa degli aiuti comuni. L'implementatore non poteva fattorizzare senza uscire dall'elenco.
   - **Come sistemare** (decide chi coordina), in un task che apra `measure_lib.sh` e le sequenze:
     - spostare in `measure_lib.sh` `close`, il verdetto finale (con il nome della variabile dei soli controlli come argomento) ed eventualmente l'esecuzione con il riporto dei problemi;
     - oppure tenere la convenzione e scriverla nella memoria del progetto.

     Non blocca questo task.

#### Minor (Nice to Have)

1. **`tools/client/m4p1_shots.sh:219`: `@attendi 8` prima di `cella-giorno`, dove il brief aveva `@attendi 3`.**
   - D1 non lo dice; il rapporto (riga 54) lo attribuisce a D1.
   - Nel merito è giusto: con l'interfaccia visibile, la riga in chat di `debug wear` e il messaggio dell'uscita starebbero nello scatto (commento a `:52-53`). Nessun controllo si allenta.
   - Va ratificato, sapendo che è una scelta dell'implementatore.
2. **`tools/client/m4p1_shots.sh:340-346`: le luci della cella si misurano su tutto lo scatto, con la mano e la barra visibili (D1).**
   - Il riquadro di `box "$dark"` comprende ogni pixel rosso lampada dello scatto.
   - Di giorno su 1.20.1-fabric un pixel del bordo della mano è rosso lampada (`cancello/fabric120.txt:107`, riquadro `218x158+455+229`). Un pixel così al buio porterebbe il riquadro fuori da `CELL_RECT` e farebbe fallire il cancello senza un difetto.
   - Fallisce dal lato sicuro. Basta saperlo, o escludere dalla misura le righe della mano.
3. **Due affermazioni più forti delle misure.**
   - `:45-46` e `tools/client/README.md:238` dicono che 34 è "la prima inclinazione" con i piedi dentro. Il rapporto (righe 221-223) dice che sono state provate 30, 32 e 34, non 33. Meglio "la prima fra quelle provate (30, 32, 34)".
   - `:86-87` e `tools/client/README.md:238` dicono che barra, mano e mirino non sono rosso lampada. `:151-152` e `README.md:244` dicono invece che di giorno, su 1.20.1-fabric, lo è un pixel del bordo della mano.
4. **Documenti resi vecchi, fuori dai file del task** (li dichiara l'implementatore):
   - `tools/art/README.md:363-365` descrive la geometria del segnaposto come "le scatole del suo ingombro, tolto il tunnel della cella", senza il rientro di 0,05 di design §4.5, e `tools/README.md:3-5` vi rimanda;
   - `tools/client/measure_lib.sh:2-3` elenca chi lo carica senza `m4p1_shots.sh`.

   Basta una frase ciascuno, quando chi coordina apre quei file.
5. **`tools/README.md:13`: la riga di `check_jars.sh` mette (e3) a metà dell'elenco.** Così "risorse, dati della sola versione del jar, privacy" si legge come parte di (e3). Meglio mettere (e3) in fondo, o separarlo con un punto e virgola.

### Assessment

**Task quality:** Approved

**Reasoning:** Il diff fa il brief con D1-D4 (salvo l'`@attendi 8` del Minor 1): D4 tocca solo le facce nominate, 36 cubi verificati sugli hunk, con un test che esige il rientro; il cancello ha l'`OK` salvato su tre varianti, e sulla quarta l'ho ottenuto io rifacendo i soli controlli. L'unico Important è imposto dal piano e lo decide chi coordina: la correzione tocca `measure_lib.sh` e sequenze che il task non può cambiare oltre all'`unset`, quindi non è un lavoro per l'implementatore.
