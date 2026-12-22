# Revisione finale della seconda metà della 4p-1: strumenti e documenti

Base `8594e14` (`main`), punta `62fe37b`. Pacchetto `final-review-strumenti-2.diff`, 21 file.

**Come ho letto.** In cinque passate: `m4p1_shots.sh` con `measure_lib.sh`; `client_shot.sh`, `shot.init.gradle` e le dieci sequenze; il generatore del segnaposto; `docs/compat.md`, `README.md` e i tre README degli strumenti (con un diff per parole, perché le righe sono lunghe); la checklist, solo per ciò che incrocia l'area.

**Fuori dal pacchetto ho aperto, ciascuno per un rischio preciso:**

- `arm_measure.sh`, `FirstPersonArm.java` e la geometria generata: se `solo-tuta` e `criteri` rifiutano davvero ciò che dichiarano;
- `ServerGamePacketListenerImpl` e `LocalPlayer` del gioco (javap, 1.20.1 e 1.21.1) e la penalità di velocità in `FrameRules.java`: che cosa può provare la riga "moved wrongly" (Important 1);
- `HeavyReach.java`, `AimLog.java`, `FrameAttributesImpl.java`, `check_log.py`: le frasi di `docs/compat.md` e di `tools/README.md` che li descrivono;
- `HeavyPlaceholderGeometryTest.java`: se generatore e test dicono la stessa forma con costanti proprie;
- `final-review-codice-2.md` e i ruling F2-1, F2-2 e F2-3: per non ripetere e non contraddire l'altra area.

**Prove mirate.** Nessuna suite, nessuna build, nessun avvio del client. Tutto nel blocco appunti della sessione, cartella `revfin/`; checkout, indice, HEAD e rami sono com'erano.

- I soli controlli di `m4p1_shots.sh` all'HEAD su tre copie della cartella di 1.21.1-neoforge del Task 9: intatta (`OK`), con le due braccia disegnate insieme (`KO nudo` e `KO solo-tuta`), senza l'esecuzione C (`FAIL`).
- Un calcolo del braccio in prima persona, raggi contro scatole, che ridà le sagome misurate (18075 pixel esatti; 28777 e 21177 a un pixel).
- La prova dei tasti di `client_shot.sh` ripetuta migliaia di volte su un Xvfb mio.
- Il segnaposto rigenerato fuori dal repository, con ingombri e facce sullo stesso piano ricontati da uno script mio.

**Aderenza al piano.** C'è tutto ciò che i Task 5-10 chiedono in quest'area: le tre esecuzioni con quattordici controlli, gli aiuti comuni, il segnaposto intero, gli scatti di riferimento, la checklist di tutta la parte e gli indici. Gli scostamenti sono dichiarati e giusti: la portata sulle entità a 4,5 (risposta del proprietario), il caso a carponi con due `tp` (la prima riga dopo un cambio di posa ha il colpo degli occhi di prima, misurato) e l'oggetto nel pugno guardato e non misurato.

### Strengths

1. **`mira` è un controllo forte.** Prova la portata e gli scarti, e in più la grandezza del client da fermo. Con gli occhi del telaio di oggi il raggio del bersaglio vicino cade nella cella z −2 invece di −3 [calcolo]; un client che sotto le lastre restasse in piedi non scriverebbe nessuna riga `CROUCHING`.
2. **`criteri` è sensibile quanto serve.** Il rifiuto segnato [stima], il pesante con i numeri di oggi, è vero: copertura 0,71 % e riquadro `140x42+718+498`. Basta togliere la z del palmo, un ottavo di pixel del modello, perché fallisca (barra 18, bordo sinistro fuori di 3).
3. **Lo spostamento degli aiuti in `measure_lib.sh` non cambia nulla.** Le funzioni sono uguali al byte. `m4a`-`m4d` non usano nessuno dei nomi nuovi, e `SAME` condizionata è il cambio minimo che non le ferma con `set -u`.
4. **Le due variabili nuove** fermano lo script con uscita 2 prima di creare la cartella (riprovato con tre valori sbagliati). Nelle dieci sequenze cambia solo la riga `unset`, e in `m3d_shots.sh` gli aiuti spostati.
5. **Il segnaposto.** Il generatore ridà i tre file byte per byte. Dagli ingombri di design §4.5 si scosta solo dove dichiara di farlo, e il test dice la stessa forma con costanti sue.
6. **I numeri dei documenti sono veri.** 481 JUnit per variante negli XML su disco e 296 righe `add(tests,`. Ho rimisurato otto cartelle salvate, due per variante: magenta, pilota, torso intero e larghezze stanno negli intervalli scritti, e i tempi tornano. I 24 scatti di riferimento sono uguali al pixel alle loro esecuzioni e senza metadati.

### Issues

#### Critical (Must Fix)

Nessuno.

#### Important (Should Fix)

**1. "moved wrongly" non può comparire per il motivo che i testi danno, nemmeno in sopravvivenza, e il passo 26 della checklist ci si appoggia.**

- **Dove:** `docs/test-in-gioco/m4p1-pesante-dentro-e-fuori.md:252`, `:256` e `:264`; `tools/client/m4p1_shots.sh:217-221`; `tools/client/README.md:255` e `:259`; `docs/compat.md:312`; design §11, riga 678.
- **Che cosa dicono.** Il passo 26: "in sopravvivenza lo scrive nel log", e "Se stampa una riga il passo non è OK (client e server non danno al pesante la stessa grandezza)". La testa dello script: la riga direbbe un client con un altro riquadro, che si sposta per uscire da sotto le lastre [stima].
- **Che cosa fa il gioco** [javap, `handleMovePlayer`]. A ogni pacchetto il server muove il suo riquadro, e scrive la riga solo se lo scarto orizzontale supera 0,25 blocchi. Il pesante cammina a 0,18 blocchi per tick e corre a 0,24 [calcolo: la velocità del gioco per 0,85].
  - Un client con il riquadro più basso, che entra sotto il soffitto dei tappeti, non produce la riga. Il server lo rimanda indietro in silenzio, come in creativa.
  - Se il riquadro più grande è quello del client, il server accetta lo spostamento.
  - Nell'esecuzione C il client da sé non si muove quasi mai: le lastre non spingono fuori nessuno, e la pietra spinge di 0,1 per tick.
- **Perché conta.** È l'Important 1 della prima metà, tornato. Quella revisione avvertiva [stima] che forse la riga non sarebbe comparsa nemmeno in sopravvivenza. L'avvertenza si è persa, e la riga è diventata il criterio di un passo da fare con i jar di produzione. Al passo 27, su un server con latenza, chi vede la vista tornare indietro e non trova la riga può dare la colpa alla rete e segnare OK proprio il guasto che il passo cerca. Design §11 chiede poi di portare quel percorso nella sequenza "con una prova negativa vera", che non riuscirebbe.
- **Fin dove arriva.** Non è un difetto della mod. Il passo 26 chiede anche che la vista non torni indietro di scatto, e quello il guasto lo mostra. Da fermo, la grandezza del client la prova già `mira`.
- **Come correggere** (solo testi, nessuna esecuzione):
  - **Passi 26 e 27:** il segno è sullo schermo. Al bordo dei tappeti la X di F3 si ferma (23,6 [calcolo]) e la vista non torna indietro; se succede lì, non è la latenza. La ricerca nel log resta, ma da sola non prova nulla.
  - **Script, README e `compat.md`:** `mosso` resta com'è, detto per quello che è, una guardia su uno scarto grosso. La grandezza del client la prova `mira`.
  - **Design §11:** un controllo vero confronta la posizione del client, per esempio con una riga del suo log, con quella del server mentre W è tenuto.

#### Minor (Nice to Have)

1. **`tools/art/heavy_placeholder.py:103-104`** dice che l'avambraccio non è più largo di quello vero, "cosi' il braccio in prima persona non e' piu' grosso". È falso: 249 pixel contro 231. Vale solo per il bordo verso la barra, come dice ora design §4.5. È la frase che l'altra area corregge in `HeavyPlaceholderGeometryTest`: vanno corrette insieme.
2. **`tools/art/README.md:361`** dice ancora "Finche' il proprietario non dice si'". Il sì c'è dal 18/12, e questo file manca dall'elenco dei testi vecchi del Task 10. Nello stesso paragrafo mancano le facce davanti dell'avambraccio (`n` −2, `p1` −1,95, `p2` −1,75) e l'eccezione di `n`, che non tocca più il suo ingombro.
3. **`tools/client/README.md:259`**: fra `indossato-*` e `cella-*` manca la virgola, perché la "e" di prima è stata tolta.
4. **`tools/client/measure_lib.sh:91`**: `CRITERIA` scrive a mano "3.00 e 14.00", mentre `criteria_bc` legge `COVER_MIN` e `COVER_MAX` della sequenza. Oggi coincidono; in una libreria comune una sequenza con altre soglie stamperebbe un'attesa falsa. Si fa come `SAME`. Può aspettare.
5. **`solo-tuta` passa di poco** (`tools/client/m4p1_shots.sh:192`, `:368`; README `:250`). La prova negativa scritta toglie il braccio della tuta, che non è il guasto dichiarato. Con le due braccia insieme il braccio del gioco resta visibile in 976 pixel, contro i 903 della soglia: `KO`, ma per 73 pixel. Lo stesso guasto lo vede bene `nudo` (7003). Basta scrivere il numero accanto a `SAME_FACTOR` e rimisurarlo nella 4p-3. Può aspettare.
6. **`docs/compat.md:312`** elenca i passi delle checklist che provano i mixin nei jar, ma mancano quelli del mixin della mira: i passi 1, 24 e 25 di quella del pesante. Non dice nemmeno che nel client di sviluppo lo prova `mira` su 1.20.1-fabric. Una frase, nel file che F2-1 riapre comunque.

### Deferred minors of the task reviews (your area)

| Minor rimandato | Verdetto | Ragione |
|---|---|---|
| Task 9: `client_shot.sh` riporta "Can't open display" come tasto sconosciuto | **fix before merge** | Causa trovata, basta una parola: vedi sotto la tabella. |
| Task 10: il passo 14 elenca cinque strisce, §11 quattro | **fix before merge** | Va tolta la quinta. Il pesante del passo ha il torso, che copre tutta la cima della gamba (0 px² scoperti): non si può vedere. In design §4.5 (riga 333) aggiungere "solo senza il pezzo del torso". |
| Task 10: `tools/client/README.md:335` nomina solo `exoframe` | **fix before merge** | È falso: su Fabric le righe sono due per log, come dicono `tools/README.md` e `log_allowlist.txt`. |
| Task 10: testi vecchi (`heavy_placeholder.py:4`, design §4.5, `m3d_shots.sh:88`, `m4c_shots.sh:130`) | **fix before merge** | Tutti e quattro: sono righe di testo, e i due script contraddicono il README già corretto (10779; "da sei a otto minuti"). Con loro `tools/art/README.md:361` (Minor 2). `PilotPose.java` è dell'altra area. |
| Task 10: passo 22, "la spada esce dal pugno destro" | **fix before merge** | Ho guardato lo scatto: la spada spunta a sinistra, dal pugno lontano, e in basso c'è un pezzo del piccone. Mezza riga evita una segnalazione falsa, e il file si riapre comunque. |
| Task 10: passo 21, il clic "guardando lontano" | can stay | Il `/tp` del passo mette l'inclinazione 15: il raggio tocca terra a 17 blocchi, oltre ogni portata. |
| Task 8: `mosso` debole, e gli `execute` della C mai fatti fallire | can stay | `mosso` non costa nulla, ma il suo testo va corretto (Important 1). Gli `execute` passano dallo stesso meccanismo di tutte le sequenze, che ferma l'esecuzione. |
| Task 5: il controllo `torso` fallisce solo con due guasti insieme | can stay | Lo script e il README lo dicono; il caso che separa le regole è il passo 20 della checklist. |
| Task 8: `compat.md`, "a priorità uguale il primo applicato" | obsolete | Ristretto in `cba5995`. L'ultima frase di `:449` però è falsa, e la cambia F2-1 (sotto). |
| Task 9: i conti del pilota sulle due Fabric e gli scatti da rifare | obsolete | Fatto in `8b1a427` e `6d34b7b`; rimisurati. |
| Task 9: due valori del README dei client | obsolete | Corretti in `cba5995`; restano i due commenti negli script (sopra). |
| Task 9 e Task 5: il pixel `#320032` | obsolete | Assente nelle quattro varianti; la spiegazione è in design §11 per la 4p-3. |
| Task 10: checklist, righe 27 e 30, e il pilota con elmo o braccia senza torso | obsolete | Passi 19 e 20. |
| Task 10: il polso da dietro e il gomito da sotto | obsolete | Le ultime due viste del passo 14. |
| Task 10: `compat.md:310`, "moved wrongly" in creativa | obsolete | Riscritto in `cba5995`; la frase nuova rientra nell'Important 1. |
| Task 5: il docstring di `boxes()` | obsolete | Ora nomina `arm()`, `voids()` e `inset_back()`. |
| Task 6: "non prova la testa" | obsolete | Tolto in `56e0eed` e `c90f849`. |
| Task 6: il rifiuto di `criteri` mai provato | obsolete | Il testo dà quello provato (barra 804) e segna l'altro [stima]; il calcolo lo conferma. |
| Task 6: i conti della sagoma | obsolete | 25822 e 25818, nello script e nel README. |
| Task 8: la virgola nella riga di `indossato` | obsolete | Rimessa in `8b1a427`; ne manca un'altra alla riga 259 (Minor 3). |

Gli altri Minor rimandati sono di file dell'altra area, che li ha già giudicati.

**"Can't open display", la causa.** `client_shot.sh:525` avvia Xvfb senza `-noreset`, quindi Xvfb si rigenera ogni volta che l'ultimo programma si scollega. La prova dei tasti (`:548-551`) si collega e si scollega due volte per tasto, e una connessione che arriva in quel momento cade.

| Xvfb | Macchina libera | Un processore occupato |
|---|---|---|
| come oggi | 0 errori in 1000 giri | **16 errori in 900 giri**, con lo stesso testo |
| con `-noreset` | 0 in 1000 | 0 in 2000 |

Torna con il caso visto, che è partito mentre si chiudevano i processi di `m4c_shots.sh`. Correzione: `-noreset` alla riga 525, e alla riga 550 un messaggio suo per lo schermo che non risponde. La prova nel client è `m4p1_shots.sh 1.20.1-fabric`, che l'ondata rifà comunque.

### Testi dell'area che le correzioni già decise rendono vecchi

- **F2-1, l'aggancio che si concatena e la priorità 1500:** `docs/compat.md:303` (l'annotazione), `:448` ("uguale a uno dei nostri agganci"), `:449` (tutto il punto: a parità di priorità perde la mod con l'id che viene dopo, quindi noi quando l'altro id viene prima), `:450` (il 5,75 ora resta) e la frase finale sulla politica. `check_jars.sh` (e3) non cambia: guarda metodo e classe, non l'annotazione. Per la prova: nell'ambiente di sviluppo il loader di Fabric mescola l'ordine delle mod a ogni avvio, salvo la proprietà `fabric.debug.disableModShuffle` [javap], quindi un avvio solo senza quella proprietà prova un ordine a caso.
- **F2-2, secchi e simili su 1.20.1-fabric:** oltre a `compat.md`, §11 e passo 24, anche la voce "La portata" della checklist (`:29`), che spiega le differenze di quella variante, e "Non prova" in `m4p1_shots.sh:241` e nel README (`:259`).
- **F2-3, la mira oltre 4,5:** le mire diventano quattordici. Cambiano la testa di `m4p1_shots.sh` (passo 2 e tabella degli esiti), il README (`:238`, "i sette bersagli", e la riga `mira`), la checklist (`:48`, "tredici mire") e design §11 (riga 669).

### Ruling dell'area

D'accordo con T5-0, T5-2, T5-4, T6-1, T6-2, T6-3 e T7-1. Per T6-2 ho ricontato i tasti dell'esecuzione A: F1 sei volte e F5 quindici, quindi finisce in prima persona con l'interfaccia visibile. D'accordo anche con T5-1 e T5-3, con una precisazione: la cima della gamba (1,31 px²) è scoperta solo senza il pezzo del torso.

### Declined to judge

- L'aggancio sulla costante 9,0 e i secchi su 1.20.1-fabric: sono dell'altra area e già decisi. Ho elencato solo i testi che cambiano.
- `m3c_shots.sh:135` cerca la stessa riga "moved wrongly" per il telaio di oggi, che cammina alla stessa velocità: ha lo stesso limite, ma è di prima di questo ramo. Vale una riga in design §11.
- Lo scheletro delle sequenze copiato in sei file: design §11 lo lascia alla parte che le riapre.
- Gli stessi fatti scritti nella testa degli script e nel README: è lo stile del repository, ma è anche la causa di due dei testi vecchi qui sopra.
- I tempi delle altre sequenze il 22/12, più lunghi di "Quanto dura": macchina appena riavviata, e nessuna soglia ci si appoggia.
- Una misura della finestra diversa ereditata dall'ambiente fa fallire i controlli con "misura-non-riuscita": succede in tutte le sequenze, da prima.
- Una coppia di facce che design §4.5 non elenca, il fondo di `p1` e `p2` dell'elmo (y 24,25): si vede solo da un altro pesante, con la testa dritta in su, per 42 pixel [calcolo]. L'arte della 4p-3 la sostituisce.
- I passi 18 e 27 della checklist: nel cloud non si provano, e la checklist lo dice.
- Il braccio accanto alla barra con altre finestre o scale dell'interfaccia: design §10.4 lo dà per non provato.

### Per l'ondata, file per file (questa area)

| File | Che cosa |
|---|---|
| `docs/test-in-gioco/m4p1-pesante-dentro-e-fuori.md` | passi 26 e 27 (Important 1); passo 14, quattro posti; passo 22, mezza riga; F2-2 e F2-3 |
| `tools/client/m4p1_shots.sh` | testo di `mosso` (Important 1); F2-2 e F2-3; il numero di `solo-tuta`, se si vuole |
| `tools/client/client_shot.sh` | `-noreset` e il messaggio |
| `tools/client/README.md` | righe 255 e 259 (Important 1 e la virgola), 335, 238 |
| `docs/compat.md` | righe 312, 303 e 448-452, il limite dei secchi |
| `tools/art/heavy_placeholder.py`, `tools/art/README.md` | righe 4 e 104; riga 361. Solo testi: i tre file generati non cambiano |
| `tools/client/m3d_shots.sh`, `m4c_shots.sh` | righe 88 e 130 |
| design §4.5 e §11 | "fino al sì"; la cima della gamba; righe 669 e 678 |

### Assessment

**Ready to merge:** With fixes

**Reasoning:** Gli strumenti fanno ciò che design e piano chiedono, i controlli rifiutano i guasti che dichiarano e i numeri dei documenti sono veri. Prima dell'unione va corretto ciò che la checklist fa provare alla riga "moved wrongly", insieme ai cinque ritocchi rimandati: sono testi, più una parola in `client_shot.sh`.
