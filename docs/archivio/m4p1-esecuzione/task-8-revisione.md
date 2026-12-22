# Revisione del Task 8: il percorso nel client vero

Intervallo `7c9b72f..e65ee3b`, senza il commit di memoria `8c14ab5`. Passate fatte: Javadoc e logica di `AimLog`, `client_shot.sh` e `shot.init.gradle`, le dieci sequenze, `m4p1_shots.sh` (passi, tabella `AIM_TARGETS`, `course_checks`, commento di testa), `tools/client/README.md`, `docs/compat.md`, poi le prove in `task-8-prove/`. Non ho rieseguito nulla.

### Spec Compliance

- ✅ Spec compliant. Ogni file dell'elenco del brief ha il suo hunk (`AimLog`, `AimLogTest`, `RedstoneExoframesClient`, `client_shot.sh`, `shot.init.gradle`, le dieci sequenze, `m4p1_shots.sh`, README, `docs/compat.md`). `graphify-out/` non compare nel diff (18 file, nessuno sotto `graphify-out/`).
  - `AimLog.register()` aggancia `ClientTickEvent.CLIENT_POST` solo con `Boolean.getBoolean("redstone_exoframes.aim_log")` (`AimLog.java:46-50`). Il colpo si legge dal tipo (`getType()`), non dalla classe (`:84-95`). Il formato è `%.4f` con `Locale.ROOT` (`:62-64`), e `AimLogTest` prova la lingua con `Locale.ITALY` e le due righe del brief.
  - `client_shot.sh`: le due variabili valgono `false` di default, un altro valore esce con 2 prima di creare nulla (`client_shot.sh` hunk `@@ -288,20 +302,32`), `spawn-animals=$spawn_animals`, `-Pexo.shot.aimlog=true` solo se `aim_log=true`. `shot.init.gradle` dà la proprietà al solo client.
  - Le dieci sequenze hanno la stessa riga `unset EXO_SHOT_SPAWN_ANIMALS EXO_SHOT_AIM_LOG` (10 volte, identica) e nient'altro: soglie e passi di oggi invariati.
  - Esecuzione C: i passi 1-5 del brief ci sono, con gli `execute` del brief. Su Fabric 1.20.1 i `miss_floor` stanno dove il brief li vuole. Le 13 righe di `AIM_TARGETS` corrispondono alla tabella del brief, salvo il coniglio in piedi (vedi sotto). `mosso` anche su `percorso/server.log`. `M4P1_SOLO_CONTROLLI=1` ha `logs_read C`, e un `log-check.txt` mancante è un problema (`m4p1_shots.sh` hunk `@@ -223,21 +300,22` e quello del `else`). Nessun controllo `mosso` in creativa.
  - Il coniglio in piedi: la portata sulle entità è 4,5, quindi 4,241 è dentro. L'atteso passa a `ENTITY minecraft:rabbit` e a `{Health:2.0f}` su tutte e quattro le varianti, con `data merge ... {Health:3.0f}` come ripristino reale (cambia 2 in 3). Il ricalcolo è giusto. Gli altri raggi entità (3,361, 3,723, 3,156) erano già dentro 3,85, quindi non cambiano. I blocchi non cambiano.
  - Il caso a carponi con due `tp` e `@attendi 1` dopo il clic: differenze dichiarate e motivate (riga `Aim` del tick in cui cambia la posa), con la misura in `solo-c-1.20.1-fabric/aim.txt` e `1.21.1-neoforge`. Percorso, posti, rotazioni ed esiti non cambiano.
  - Correzioni (a), (b), (c): (a) il commento di testa e il README non dicono più che la sequenza non prova il limite della testa. Il testo ora dice che `indossato` lo rifiuta, e la prova negativa è `negativi/testa-senza-limite-esiti.txt` (`KO indossato`, solo la cima, riga 220). (b) la riga di `criteri` e il commento di testa nominano barra 804 e `261x170+658+370`. (c) 25822, 25818, 25818, 25822 accanto a `SIL_RECT` e nella riga `sagoma` del README; `grep` di 25846 e 25842 in `tools` e `docs` non trova più nulla.
  - Step 5: l'esito è in `docs/compat.md`, nulla del clone nel repository (`e65ee3b` tocca solo `docs/compat.md`). Il caso `@ModifyConstant` e quello `@ModifyVariable` sono provati, più due priorità in più (`composizione/costante-esiti.txt`, `variabile-esito.txt`).
  - Conti: 481 JUnit e 296 test in mondo su tutte e quattro (`fine/`); `OK <variante>` con 15 controlli `ok` su tutte e quattro (`client/*/esecuzione.txt`).
- ⚠️ Cannot verify from diff:
  - Il testo di design §10.2 (`docs/superpowers/specs/2026-12-11-exoframe-pesante-design.md`, riga 570) dice ancora che il coniglio in piedi non si colpisce "oltre 3,85", mentre lo script e il README dicono "colpito" con 4,5. Il design non è nel diff, quindi non è una difetto di questo task. Chi coordina deve riallineare il §10.2 al §11, o il prossimo che legge il design vedrà due esiti diversi per la stessa riga.
  - Le righe `Aim`, gli `rcon.log` e i tempi delle quattro corse stanno solo nelle prove: li ho letti (`ok mira` e `ok mosso` su tutte e quattro, esito `OK`), ma non li ho rigenerati.
  - La barriera di ingresso è il processo, non il codice: il lavoro è in quattro commit del task, non uno. Non incide sul codice, ma il commit unico del brief non c'è.
  - Nessuna WARN o ERROR nuova nei log: `log-check.txt` vuoto in tutte e tre le cartelle di tutte e quattro le varianti, per quanto riportato. Non l'ho rieseguito.

### Strengths

- La riga `Aim` è la lettura giusta del problema: legge il tipo del colpo e non la classe (un `BlockHitResult` di tipo `MISS` non diventa `BLOCK`), si scrive solo se cambia, e dopo un rientro nel mondo la prima riga si riscrive (`last = null`). La prima eccezione va nel log una volta sola.
- `course_checks` cerca la prima riga con posa e rotazione del `tp`, con la rotazione riscritta da `awk` con `LC_ALL=C` e `%.4f`: è lo stesso formato dell'`AimLog`, e il `AimLogTest` con `Locale.ITALY` copre proprio la mutazione che romperebbe il confronto (la prova `junit-mutazione-locale.log` la mostra).
- Le prove negative sono su copie delle cartelle e coprono sei modi diversi di sbagliare (scarti spenti, modificatori assenti, portata 3,85, nessuna riga, riga `moved wrongly`, testa senza limite), ciascuna con la sua riga `KO` attesa e quelle sbagliate nominate: il controllo `mira` ha davvero modo di fallire, e `modificatori-assenti` e `portata-385` isolano le due metà del mixin.
- Il caso a carponi: la differenza dal brief è stata trovata misurando (javap di `Minecraft.tick`, ordine di `pick` e `handleKeybinds`), non indovinata, ed è scritta nel commento di testa con la ragione.
- La prova della composizione è completa e onesta: il caso `@ModifyVariable` (silenzioso, vince l'ultimo) è stato trovato leggendo la classe esportata, scritto in `compat.md` come incompatibilità nota e non coperto da una promessa che il codice non mantiene. Il caso della costante è provato con tre priorità.
- `unset` uguale nelle dieci sequenze, e le variabili dell'esecuzione C passate a ogni `run` (non ereditate): un valore dell'ambiente non cambia A e B.

### Issues

#### Critical (Must Fix)

Nessuno.

#### Important (Should Fix)

Nessuno.

#### Minor (Nice to Have)

1. `src/main/java/com/toxineren/exoframes/client/AimLog.java:27`: il Javadoc cita "DEC-39", un numero di decisione di un registro. Il vincolo dice che commenti e Javadoc citano il design, mai un registro, una decisione o un piano. `HeavyReach.java:37` dice la stessa regola ("Chiamati a ogni fotogramma, non lanciano: ...") senza il numero, e `DEC-39` non è definito in `docs/` né in `docs/compat.md`. Il brief stesso chiedeva "DEC-39 per il tick", quindi è un testo che il piano ha messo in bocca all'implementatore. Correggere togliendo "(DEC-39)" e lasciando la regola.

2. `tools/client/README.md`, riga `indossato` (diff riga 251): manca una virgola, "... con il disegno di oggi al posto del pesante 1,00, provato) un pesante tagliato dal bordo ..." (prima c'era "e un pesante tagliato"). Ora la frase ha tre elementi senza separatore fra il secondo e il terzo. Rimettere ", " dopo "provato)".

3. `tools/client/m4p1_shots.sh`, controllo `mosso` (`course_checks`, riga `moved=$(grep -c 'moved wrongly' ...)`): in questo percorso il giocatore si muove solo con i `tp` e i cambi di posa, quindi non c'è una situazione che lo faccia fallire in una corsa vera. La sua prova negativa è una riga `Exo moved wrongly!` aggiunta a mano a una copia del log (`negativi/mosso-server-coda.txt`), che prova il confronto, non il fatto che il client e il server possano divergere qui. Il commento di testa e il README lo dicono chiaramente e segnano l'esempio [stima], ed è il controllo che il brief chiede, quindi lo segno Minor (debole, dichiarato, mandato dal piano). Stessa limitazione, dichiarata dal rapporto, per i controlli `execute` della C: non sono stati fatti fallire in un client con la portata o gli scarti cambiati.

4. `docs/compat.md`, voce di `GameRenderer.pick` (riga 448 del diff, secondo punto): "a priorità uguale il primo applicato" è scritto come regola di Mixin, ma la corsa a 1000 ha solo la configurazione di prova elencata dopo le due della mod, nello stesso mod id. Per un'altra mod l'ordine dipende da come il caricatore ordina le configurazioni, non dall'ordine in `fabric.mod.json`. È marcato [dedotto] solo per l'ultima frase del punto. Scrivere "misurato con la configurazione di prova elencata dopo le nostre" o marcare [dedotto] anche quella frase.

### Assessment

**Task quality:** Approved

**Reasoning:** Il diff rispetta il brief e gli ordini di chi coordina (portata 4,5 ricalcolata e dichiarata, le tre correzioni (a), (b), (c), il caso a carponi misurato, prove negative su copie delle cartelle, nulla del clone nel repository), con evidenza di corse reali verdi sulle quattro varianti e conti 481/296. Restano solo quattro finezze: una citazione di decisione nel Javadoc, una virgola, un controllo debole dichiarato e una regola di priorità scritta più certa di quanto sia provata; più il §10.2 del design, fuori dal diff, che dice ancora 3,85 per il coniglio.
