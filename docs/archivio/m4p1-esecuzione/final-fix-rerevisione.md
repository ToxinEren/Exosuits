# Ri-revisione dell'ondata di correzioni della prima unione della 4p-1

Intervallo `32c0f7c..8c3dada` sul ramo `m4p1-pesante`, due commit: `52caa32` (codice e strumenti, C1-C2 e T1-T5) e `8c3dada` (documenti, D1-D3). Il checkout è più avanti di `8c3dada` di due commit di chi coordina:
- `504ea2c`, che tocca solo `graphify-out/`;
- `8594e14`, che tocca solo `docs/memoria/LEGGIMI.md`.

Nessuno dei due tocca i dieci file del diff: `git diff --quiet 8c3dada HEAD` su quei file è muto. Le righe citate qui valgono quindi per `8c3dada`. I percorsi Java sono relativi alla radice dei package della mod, sotto `src/main/java/`.

Revisione in sola lettura: albero di lavoro, indice, HEAD e rami non toccati da questa revisione. `git status --short` è vuoto prima e dopo. HEAD era `504ea2c` al primo controllo e `8594e14` all'ultimo, per quel commit di chi coordina. Nessun `graphify update`, nessuna build, nessun client.

**Che cosa ho letto.**

- L'elenco (`final-fix-brief.md`) e le sezioni dei tre rapporti che cita.
- Il rapporto dell'implementatore e il diff per intero.
- Fuori dal diff, ciascuno per un dubbio preciso:
  - `readBuild` del codec, i chiamanti di `read`, `PieceTags.readPiece`: la verità dei Javadoc di C1;
  - `ExoframeEntity.alignToRecord`, `FrameRealign.check`, `FramePlacement.spawnView`: C2;
  - i chiamanti di `check_log.py` (`tools/run_gametests.sh:46`, `tools/client/client_shot.sh:719`): T1;
  - `heavy_placeholder.py` e `tools/check_art.sh`: T4;
  - `task-1c-report.md`: T5;
  - `FrameEntry.stepOut` e `standingSpot`: D3 (b);
  - design §2.3, §2.7, §6, §10.2: i rimandi e le frasi lasciate fuori.

**Controlli fatti da me.**

- `git diff --check 32c0f7c 8c3dada`: muto. `git diff --stat`: i dieci file dell'elenco.
- Il comando dei nomi di `docs/memoria/regole.md` ("Cosa non scrivere") sulle righe aggiunte: niente.
- Nelle righe aggiunte, nessun apostrofo o virgoletta tipografica.
- Nei quattro file di Java, Python e bash:
  - nelle righe aggiunte l'unico carattere non ASCII è `§`;
  - nessuna riga supera i 120 caratteri. `tools/client/m4p1_shots.sh:4` ha 120 caratteri e 121 byte, per `§`.
- `bash -n tools/client/m4p1_shots.sh`: pulito.

**Le prove dell'implementatore**, trattate come affermazioni da verificare:

- **Ci sono, salvate nel blocco appunti, e coincidono con il rapporto:**
  - `<scratchpad>/final-fix/t1/prove.sh` e `prove.out`;
  - `<scratchpad>/final-fix/t2/solo-controlli.out` e `negativa.out`;
  - `<scratchpad>/final-fix/build-neoforge.log`.
- **Sono venute dopo l'ultima modifica dei file provati:**

  | File | Ultima modifica | Prove |
  |---|---|---|
  | `check_log.py` | 05:32:59 | 05:33-05:34 |
  | `m4p1_shots.sh` | 05:36:23 | 05:37 |
  | i due Java | 05:31 | build alle 05:41:36 |

  Nei risultati XML di quella build ci sono 462 JUnit, 0 fallimenti e 0 errori.
- **Le copie della BASE usate per confronto** sono identiche a quelle di `32c0f7c`: `check_log.py`, `log_allowlist.txt`, `m4p1_shots.sh`, `measure_lib.sh` e `arm_measure.sh`.
- **Il log "pulito" di 1.20.1-forge** è identico al `latest.log` del server dedicato del 4u-a.
- **Le stampe del rapporto sono quelle del codice:** `check_log.py:154`, `:168`, `:173`; `m4p1_shots.sh:256`.
- **Il caso con un `log-check.txt` pieno non ha l'uscita salvata in un file.** Il rapporto la riporta per esteso.

Ho fatto due prove mie, per un dubbio che nessuna corsa copriva: la data con uno spazio (Minor 1, sotto). Tutte e due girano su copie nel blocco appunti:
- il `check_log.py` del repository, su due copie del log pulito;
- un'espressione più larga, su una copia dello strumento.

### Finding Verdicts

**C1** — ADDRESSED.
- **I due `@throws`:** `compat/impl/FrameStateCodec.java:105-107` (`@throws IllegalArgumentException` su `read`) e `:123-125` (su `readTrusted`, "come `read`").
- **La frase di prima, riscritta** (`:116-121`): "cosi' i moduli di un tag corrotto non fanno lanciare `restoreModules`. Una corporatura che non si legge, invece, fa lanciare anche questa lettura".
- **Vero nel codice:**
  - `readBuild` (`:204-213`) lancia `IllegalArgumentException` per un id sconosciuto e per un valore che non è una stringa, prima che lo stato nasca (`:132`);
  - l'unico chiamante di produzione di `read` è il registro (`compat/impl/FrameStateSavedData.java:353`, `FrameStateCodec::read`), quindi "il registro conserva la voce grezza" è giusto, come dicono design §2.3 e §2.7;
  - gli id sconosciuti di slot, livello e modulo si saltano davvero (`:137-139`; `compat/impl/PieceTags.java:45-47`, `:133-136`).

**C2** — ADDRESSED. Il Javadoc della classe, `frame/FrameRealign.java:30-32`, ora nomina anche l'entità del tipo sbagliato per il suo record. È vero nel codice:
- `entity/ExoframeEntity.java:123-128` (`alignToRecord`) elimina al primo tick un'entità il cui tipo non è `ModEntities.type` della corporatura del record;
- `FrameRealign.check` (`:84-93`) la trova mancante e alla verifica consecutiva la ricrea con `FramePlacement.spawnView`, che prende il tipo dal record (`frame/FramePlacement.java:112`).

Il rimando a design §2.7 è giusto: la riga "entità" di quella tabella dice che il riallineamento la ricrea dal record.

**T1** — ADDRESSED.
- **`tools/check_log.py:50`**: `HEAD` ha `(?:[^\]\s]+ )?` davanti all'ora; il resto della regola è com'era.
- **`:54`, `LEVEL_LIKE`**: l'espressione dell'elenco, alla lettera. In `check` (`:152-156`) dà un problema per riga, poi `continue`.
- **La docstring** dice le due forme a `:11-18` e la guardia a `:29-31`. È vera sui log salvati, i `latest.log` del server dedicato del 4u-a:

  | Variante | Righe senza data | Righe datate |
  |---|---|---|
  | 1.20.1-forge | 32, in testa (fino alla riga 32) | 85, dalla riga 33 |
  | 1.21.1-neoforge | 22, in testa (fino alla riga 30) | 47, dalla riga 31 |
  | 1.20.1-fabric, 1.21.1-fabric | tutte | 0 |
- **Le prove dell'elenco ci sono tutte**, con i comandi e le uscite (rapporto, `:61-142`).
  - Falliscono con lo strumento nuovo e passano in silenzio con quello della BASE:
    - il WARN della mod datato in inglese, francese e tedesco;
    - la riga solo di Fabric datata, per il conteggio esatto `forge=0`/`neoforge=0`;
    - le due forme sconosciute.
  - Passano senza stampa:
    - i quattro `latest.log` puliti;
    - i quattro `server.log` dei test in mondo;
    - le quattro console del server dedicato;
    - i 170 `gradle-client.log`/`gradle-server.log` del 4u-a. Su questi lo strumento nuovo ha la stessa uscita e la stessa stampa di quello della BASE.
- **In più dell'elenco, `:175-177`**: il messaggio della guardia `recognised == 0` dice anche "con o senza la data davanti all'ora". È giusto e coerente con `HEAD`, e il comportamento non cambia. D'accordo.

**T2** — ADDRESSED. Il file è `tools/client/m4p1_shots.sh`.
- **`mosso` tolto** dalla testa, dal blocco in `checks` e dalla variabile `moved` fra i `local` (`:299`). Al suo posto, in testa (`:77-78`), la riga: il riquadro del client in movimento non ha ancora un controllo che possa fallire, e il perché.
  - Senza `mosso` lo script non legge più `server.log`. Le frasi che lo dicevano sono corrette: `:3`, `:60`, `:104-105` e la riga di sezione `:262`.
  - In testa non c'era un conto dei controlli in numero.
- **Solo controlli**: il problema nuovo per il `log-check.txt` che manca sta a `:253-256`, prima del ramo del file non vuoto, che resta (`:257-259`). La testa lo dice (`:105-106`).
- **Le frasi corrette:**
  - `:45-46`: "34 e' la prima delle inclinazioni provate (30, 32, 34)";
  - `:86-88`: il pixel della mano di giorno su 1.20.1-fabric, con il rimando a `CELL_MIN`;
  - `:97-99`: "uguali sulle quattro varianti in cio' che i controlli ne leggono";
  - `:144-147` (`WORN_RECT`): da 20232 a 20361 pixel, una volta `284x303+333+220` su 1.21.1-fabric, letta solo la riga in cima e quella in fondo.

  I numeri sono quelli delle righe `ok indossato` delle quattro cartelle del 4u-a: 20238, 20361, 20361, 20232.
- **Le prove:**
  - i soli controlli sulle quattro cartelle (1.20.1-forge da `1.20.1-forge-2`) danno `OK <variante>` e uscita 0;
  - sulla copia senza `log-check.txt` danno il problema nuovo e uscita 1. Lo script della BASE sulla stessa copia esce con 0 e stampa anche `ok mosso`.

**T3** — ADDRESSED. Il file è `tools/client/README.md`.
- **`:238`**: tolto "e su `server.log`"; c'è il pixel della mano; "34 è la prima delle inclinazioni provate (30, 32, 34)".
- **La tabella `:240-244`** non ha più la riga `mosso`.
- **`:246`**: tolto "e sul `server.log`".
- Nella sezione non c'era un conto dei controlli in numero, e non restano né `mosso` né `server.log`.
- **In più dell'elenco:**
  - `:246` dice anche il `log-check.txt` mancante: è il comportamento nuovo di T2. D'accordo.
  - `:248` mette il riquadro del client in movimento fra ciò che "La sequenza non prova". È giusto nel merito: è la stessa riga della testa dello script, e dice un limite, non una prova. È coerente con l'Important 1 della revisione degli strumenti, secondo il javap che quella revisione ha letto: in creativa la riga "moved wrongly" non si scrive, e un client che urta torna indietro con `teleport`. D'accordo.

**T4** — ADDRESSED. Il file è `tools/art/README.md`.
- **`:364-367`**: le quattro facce di `p2` rientrate di 0,05 px, cioè il davanti e il dietro del torso, il fianco esterno del braccio e la suola della gamba. Sono le facce di `COPLANAR_FACES` (`tools/art/heavy_placeholder.py:87-91`, con `COPLANAR_INSET = 0.05` a `:86`), come nella docstring del generatore (`:9-12`) e in design §4.5.
- **`:380-382`**: la riga su `python3 -I` e numpy.
  - È vera su `tools/check_art.sh`: `build.py` gira senza `-I` (`:38`), `heavy_placeholder.py` con `-I` (`:66`).
  - "In un ambiente virtuale" è giusto: `-I` toglie i pacchetti dell'utente, non quelli dell'interprete del venv.

**T5** — ADDRESSED. `docs/compat.md:306` dice "Sette difetti piantati" e mette in coda il manifest del jar di 1.20.1-forge con la riga spezzata a 72 byte. È la settima prova, `e3-manifest-forge`, di `task-1c-report.md:154-159`, e anche questa (e2) non la vede.

**D1** — ADDRESSED. Il file è `docs/test-in-gioco/m4p1-pesante-dentro-e-fuori.md`.
- **Passo 12, `:143`**: "premi W per un attimo e ripeti lo stesso `/tp`", in testa al passo e quindi prima di F5 (`:147`), con le parole del passo 3 (`:86`).
  - Il `/tp` ripetuto riporta il giocatore in x 100,5, quindi i due `execute` del passo (`:144`) restano validi.
  - I due `debug wear` che seguono non girano il giocatore: la sequenza fa lo stesso (`tools/client/m4p1_shots.sh:204-206`), e il suo `indossato-oggi` viene dritto.
- **Passo 1, `:78`**: su 1.21.1-fabric la configurazione solo di Fabric c'è, vuota; nei jar di Forge e NeoForge non c'è.
- **Punto D, `:71`**: la riga `Display:` a destra in F3 e il volume acceso per il pistone del passo 6 (`:114`), come `m4b1-riparare.md:104`.
- **La portata, `:29`**: "(in sopravvivenza; in creativa il gioco arriva un po' più lontano)".
- **Passo 8, `:123`**: la cima del pesante sta sopra il tetto della galleria.
  - La pietra a −57 va da 3,0 a 4,0 sopra i piedi, e il pesante arriva a 4,95.
  - "che da qui non si vede" regge, con il conto rifatto. Gli occhi sono in (32,5; −58,38). La linea verso la cima (x 26,1-26,9, y −55,05) incontra la faccia est della pietra, a x 29, fra −56,6 e −56,3: dentro la pietra, che lì va da −57 a −56.
- **"Già verificato", `:43`**: "Tre controlli fatti da uno script sugli scatti"; la tabella `:45-49` non ha più `mosso`.
  - Nessuna riga della sezione dice che il cloud ha provato l'accordo di client e server sulla grandezza in movimento.
  - "si ferma al bordo" (`:43`) è la posizione del server, che gli `execute` provano.
  - `:53`, lo scambio dei torsi, parla di un attimo da fermo.
- **In più dell'elenco, `:64` ("Il cloud non prova")**: giusto nel merito. Dice all'assistente sul PC che quel punto lo prova lui. Il sintomo che nomina, "tu torneresti indietro a scatti", è quello che il passo 4 già chiede di annotare (`:102`). D'accordo.

**D2** — ADDRESSED. Due frasi di `README.md`:
- `:11`: "e dove è più basso di 4,125 non passa nemmeno accovacciato";
- `:41`: "tre controlli sugli scatti", senza "e sul log del server".

**D3** — ADDRESSED. Il file è `docs/superpowers/specs/2026-12-11-exoframe-pesante-design.md`, §11.
- **I fatti misurati:**
  - `:641` non ha più la frase "nessuna riga "moved wrongly" nel log del server";
  - `:642` dice "nessuno rosso lampada tranne, di giorno su 1.20.1-fabric, un pixel del bordo della mano".
- **"Per le parti dopo", `:649-653`**: le cinque righe (a)-(e). `:648` ora finisce con il punto e virgola.
- **Le cose dette sono quelle dei rapporti:**
  - (b): la ricerca delle entità come la descrive la revisione del codice. Cerca nelle sezioni da `minY − 4` a `maxY`, e un'entità sta nella sezione dei suoi piedi. Seguono il rimedio e la prova.
  - (d): rimanda a §6, dove sta la regola (`:403`).
  - (e): nomina il passo 13 della checklist.
- **Gli scostamenti dalla lettera:**
  - (b): la prova è scritta per esteso al posto del rimando a `final-review-codice.md`. È giusto: quel file sta in `.superpowers/sdd/`, che `.gitignore` esclude, e le regole non lasciano al design citare revisioni. La prova scritta coincide con quella del revisore (Minor 1, "La prova"). D'accordo.
  - (c): "nella seconda metà, la prima volta che si rigirano i test in mondo" al posto di "nel primo task della seconda metà che rigira i test in mondo". È lo stesso momento, senza la parola "task", che il design non usa. D'accordo.
- **Una frase di (b) è imprecisa** (Minor 2, sotto). Viene alla lettera dall'elenco e non cambia il rimedio.

### New Breakage in the Fix Diff

Nessuna Critical o Important. Due Minor, non bloccanti.

**Minor 1. `tools/check_log.py:48-49`: la data non è "una parola senza spazi in qualunque lingua".**
- **Che cosa.** Con il formato `ddMMMyyyy HH:mm:ss.SSS` la data di due lingue della JVM ha uno spazio: in catalano `18de des.2026`, in vietnamita `18thg 122026`. L'ho provato con `SimpleDateFormat` della JVM della macchina; che il log del gioco scriva lo stesso è dedotto, perché prende i nomi dei mesi dalla stessa JVM.
- **La prova.** Ho preso due copie del `latest.log` pulito di 1.20.1-forge e ho aggiunto in fondo il WARN della mod con quelle due date. Il `check_log.py` del repository esce con 1 su tutte e due, con la riga della guardia: "riga con livello in una forma che il controllo non legge".
- **Perché è solo Minor.**
  - Il fallimento è rumoroso, mai un passaggio in silenzio: la guardia fa il suo lavoro, e T1 resta chiuso.
  - Con una JVM in quelle lingue fallirebbe anche un log pulito, a ogni riga datata. Ma lo strumento gira solo nel cloud, dove la JVM parla inglese.
  - L'espressione è quella che suggerisce l'elenco.
- **Se si vuole correggere**, due strade:
  - il commento: "una parola senza spazi; una data con uno spazio va alla guardia";
  - `(?:[^\]]* )?` al posto di `(?:[^\]\s]+ )?`. Provato su una copia di `check_log.py` nel blocco appunti, con `log_allowlist.txt` accanto:
    - le due righe catalana e vietnamita si leggono ("riga non ammessa", uscita 1);
    - la forma con la virgola (`[2026-12-18 03:12:01,000]`) va ancora alla guardia;
    - i quattro `latest.log` puliti e i quattro `server.log` dei test in mondo passano senza stampa.

**Minor 2. Design `:650`, la riga (b): per `standingSpot` non si posa un telaio.**
- **Che cosa.** La riga dice: "in `FramePlacement.place`, nel controllo `FRAME_TAKEN` dell'uscita e in `standingSpot` del passo fuori un telaio potrebbe posarsi dentro la cima del pesante". In `standingSpot` il riquadro cercato è quello di un giocatore in piedi (`frame/FrameEntry.java:431-448`). Una ricerca che manca il pesante porta il giocatore, con il passo fuori, dentro la cima del pesante, e il clic dopo prenderebbe il pesante: lo dice il Javadoc di `standingSpot` (`:427`).
- **Perché è solo Minor.** La frase è quella dell'elenco, alla lettera. Il rimedio e la prova della stessa riga restano giusti: la ricerca comune serve a tutti e tre i posti.
- **Se si vuole correggere:** "(in `standingSpot`, il giocatore potrebbe fare il passo dentro la cima del pesante)".

**Controllati, senza problemi.**

- **`check_log.py`, i log puliti di ogni chiamante.** I chiamanti sono tre:
  - `tools/run_gametests.sh:46`: l'uscita di Gradle dei test in mondo, ambito `gametest`;
  - `tools/client/client_shot.sh:719`: `gradle-client.log` e `gradle-server.log`, ambito `client`;
  - a mano: il `latest.log` del server dedicato.

  Tutti e tre i tipi di log sono nelle prove dell'implementatore: 182 log veri, tutti con uscita 0 e senza stampa. `tools/log_allowlist.txt` non cambia. Le righe datate che `HEAD` legge in più seguono le regole di ogni altra riga con livello: è ciò che l'elenco voleva.
- **La guardia non scatta su una riga normale, per costruzione.**
  - Una riga arriva alla guardia solo se `HEAD` non la legge (`level is None`) e `LEVEL_LIKE` sì.
  - `LEVEL_LIKE` è `HEAD` senza due vincoli. Quindi la differenza è solo una prima parentesi che non è `[ora]` né `[parola ora]`, o nessuno spazio dopo `[thread/LIVELLO]` (la forma `...]: messaggio`).
  - I formati dei chiamanti li legge tutti `HEAD`: `[ora] [thread/LIVELLO] [logger/]: `, `[ora] [thread/LIVELLO] (logger) ` e la data di Forge e NeoForge.
  - Una riga che comincia con `[` non è mai una riga di traccia: `TRACE` (`:56`) vuole spazi, `Caused by`, `Suppressed` o un nome di classe. Quindi la guardia vede sempre una riga sola, la stampa (fino a 400 caratteri) e con `continue` non perde nulla: un `ALWAYS` sulla stessa riga avrebbe stampato la stessa riga.
  - Sui 182 log veri la guardia non ha scritto nessuna riga.
- **`m4p1_shots.sh`, i controlli che restano e le uscite.**
  - `sagoma`, `indossato` e `cella` (`:301-359`) non cambiano. Da `local` è tolto solo `moved` (`:299`), e non resta nessun `$moved`, che con `set -u` fermerebbe lo script.
  - L'uso e la variante (`:121-135`, uscita 2) e il verdetto (`:362-379`, uscita 0 o 1) stanno fuori da ogni riga cambiata.
  - Il ramo nuovo (`:253-256`) aggiunge solo un problema. Se mancano sia il file sia degli scatti, la riga `FAIL` dice solo il file e non "mancano gli scatti" (`:365`). È lo stesso di prima con un `log-check.txt` pieno, e l'uscita è 1 lo stesso.
  - In modalità "solo controlli" lo script non cancella nulla (i `rm -f` stanno nel ramo dell'esecuzione, `:235-236`), quindi le cartelle del 4u-a restano com'erano.
  - Le corse dopo la correzione danno 0 sulle quattro cartelle e 1 senza `log-check.txt`. Danno 1 anche con un `log-check.txt` pieno, secondo il rapporto.

### Out-of-Scope Observations

- **`docs/compat.md:310` e design §10.2 (`:535`): il diff non li rende falsi.**
  - In `docs/compat.md:310`, "il server non segnala "moved wrongly"" vale anche per le esecuzioni di `client_shot.sh`, che mettono il giocatore in creativa. Resta vero alla lettera, ma per quelle esecuzioni non è una prova, come nota già il rapporto.
  - Design §10.2 dice "nessun "moved wrongly"" per lo spike 2, che la riga stessa dice fatto in sopravvivenza. Lì il rilievo su `mosso` non vale così com'è: in sopravvivenza il gioco può scrivere la riga. Quanto valga come prova resta aperto: la revisione degli strumenti non lo giudica, perché anche in sopravvivenza la riga compare solo se lo scarto di un pacchetto supera 0,25 blocchi. In più, una parte di §10.2 parla di prove in creativa.
  - Sono da guardare quando la seconda metà riapre la sequenza (design §11, riga (a)).
- **Il Javadoc della classe `FrameRealign`** non nomina l'entità con il record in un'altra dimensione. Anche quella `alignToRecord` la elimina al primo tick (`entity/ExoframeEntity.java:125`). La mancanza c'era prima della 4p-1, e l'elenco chiedeva solo il tipo sbagliato; lo nota il rapporto.
- **Il piano della 4p-1 prescrive ancora `mosso`** (`docs/superpowers/plans/2026-12-11-m4p1-pesante-dentro-e-fuori.md:338`). È un documento storico.

### Verdict

**Fix round:** All findings addressed, no new Critical/Important breakage. Nessuna voce aperta; due Minor non bloccanti:
- `tools/check_log.py:48-49`, il commento sulla data "in qualunque lingua";
- design `:650`, la frase di (b) su `standingSpot`.
