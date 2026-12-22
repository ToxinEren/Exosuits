# Revisione Task 9 - Le sequenze, gli scatti di riferimento e il server dedicato

Intervallo `3cbcdb9..6d34b7b`. Diff letto per intero (file di testo; i PNG verificati a parte). Nessun comando git rieseguito, nessuna suite rieseguita.

### Spec Compliance

- ✅ Spec compliant. Tutti i file dell'elenco hanno il loro hunk: `tools/client/m4p1_shots.sh` (commento di testa con tempi e valori, commento di `WORN_RECT`, valori accanto alle soglie), `tools/client/README.md` (paragrafo di `m4p1_shots.sh`, righe `indossato`, `finestra`, `torso`, "Quanto dura", paragrafo di `measure_lib.sh`), `tools/client/measure_lib.sh` (commento di testa con `m4p1_shots.sh`), `docs/test-in-gioco/m4p1-screenshot/` (24 file: 12 scatti per le due varianti). `m3d_shots.sh` e' toccato solo per lo spostamento, come dice l'incarico. `graphify-out/` non compare nel diff.
- Spostamento degli aiuti (punto 1 dell'incarico): `criteria_bc`, `lower_right`, `lower_left`, `not_base_arm`, `CRITERIA`, `RIGHT`, `LEFT`, `SAME` sono tolti da `m3d_shots.sh:203-226` e da `m4p1_shots.sh` (diff 437-457) e stanno in `measure_lib.sh` (fine file). Corpi uguali al byte; `COVER_MIN`, `COVER_MAX`, `SAME_FACTOR` restano in testa alle due sequenze (`m3d_shots.sh:133`, `m4p1_shots.sh:368`, entrambi prima del `source`). Nessuna soglia cambiata. `m3d_shots.sh` usa `$LEFT` al posto dello stesso testo scritto per esteso: stessa stringa.
- Punto 2 dell'incarico: (a) `piazzato-pesante`, `indossato-pesante`, `cella-buio` rifatti per entrambe le varianti, `piazzato-oggi` uguale al byte (git non lo vede cambiato: coerente con "vista piatta, scena ferma"); (b) il pixel `#320032` e' trattato (non c'e' piu', istogrammi e ricerca sui 75 scatti, spiegazione dichiarata come deduzione); (c) il commento di `WORN_RECT` (`m4p1_shots.sh`, diff 343-350) dice cima 215 / fondo 522, l'elmo fermo a 20 gradi, e la testa senza limite che porta la cima a 220, oltre `ROW_TOL`; (d) la virgola in README fra "provato)" e "un pesante tagliato" c'e'.
- Step 3: il server dedicato e' stato provato sulle quattro varianti (`Done (`, `stop`, `check_log.py client` vuoto, 0 corrispondenze mixin); lo step non cambia file, quindi nessun hunk atteso. L'aggiunta di `rm -rf versions/<v>/run/config` (nessun file di config, come chiede il brief) e' coerente.
- Punto 3: conteggi dopo il task 481 JUnit e 296 test in mondo su tutte e quattro le varianti (`task-9-prove/fine/junit.txt`, `gametests.txt`), con `OK sources/jars/data/art/arm_measure/passi`.
- ⚠️ Cannot verify from diff: (1) i 40 `OK` delle dieci sequenze di oggi e i 14 `ok` per variante di `m4p1_shots.sh` (esecuzioni nel client vero): li ho letti solo nei file di prova in `task-9-prove/sequenze/` e `task-9-prove/m4p1/`, il controllore deve eventualmente rifare `M4P1_SOLO_CONTROLLI=1` su una cartella; (2) la prima `m4d` su 1.20.1-forge uscita con 2 per `Can't open display` (causa non trovata, vedi Minor 2); (3) la causa del pixel `#320032` e' una deduzione dai colori, non riprodotta (vedi Minor 3).

### Strengths

- Lo spostamento e' stato fatto con TDD vero: prova "prima" registrata su copie delle cartelle, RED dello spostamento ingenuo (`SAME_FACTOR: unbound variable` che ferma `m4a_shots.sh` al `source`, `task-9-prove/spostamento/m4a-copia-ingenua.txt`), GREEN con `diff -r prima dopo` uguale (uscita 0) su 19 uscite, comprese le sette copie negative di `m4p1_shots.sh` (i `KO` attesi) e due copie negative di `m3d_shots.sh`. E' la prova giusta per un "solo spostamento": mostra che i controlli possono ancora fallire e scrivono le stesse attese.
- La definizione condizionale di `SAME` in `measure_lib.sh` (fine file) e il commento che dice perche' (`set -u` in `m4a`-`m4d`) sono il cambio minimo necessario; verificato che `m4a`-`m4d` non definiscono nessuno dei quattro aiuti ne' delle quattro stringhe (grep), quindi il caricamento della libreria non sovrascrive nulla di loro.
- I valori nei documenti sono stati rimisurati sulle quattro varianti e scritti accanto alle soglie senza toccare le soglie: `WORN_RECT` con la ragione vera (l'elmo a 20 gradi), rapporto 1,33, `PILOT_MIN` con 8722-8884, torso intero fino a 9376; i tempi con le due serie (cache calde e prima esecuzione dopo il riavvio) invece di sostituire quella vecchia.
- Gli scatti: 24 file, solo `IHDR`/`IDAT`/`IEND` (verificato con una lettura dei chunk), nessun metadato; ogni copia uguale al pixel alla sorgente (`compare -metric AE` 0, `task-9-prove/scatti/controllo-chunk.txt`). Ho guardato `1.21.1-neoforge-indossato-pesante` (pesante magenta da dietro, piedi dentro lo scatto, nessuna riga di chat) e `1.20.1-forge-pugno-tre-quarti` (testa girata, punte degli oggetti a sinistra): corrispondono alla descrizione del rapporto.
- Il rapporto e' onesto sulle cose che non tornano: 14 controlli e non 15, il run fallito per lo schermo, i due valori di altre sequenze che sono andati alla deriva, la spiegazione del pixel dichiarata deduzione.

### Issues

#### Critical (Must Fix)

Nessuno.

#### Important (Should Fix)

Nessuno.

#### Minor (Nice to Have)

1. Due valori documentati restano falsi dopo il task, noti all'implementatore. `m3d_shots.sh` (testa) e `tools/client/README.md` danno 10782 pixel come minimo osservato dell'anteprima dell'inventario sulle due 1.21.1; le esecuzioni del task hanno dato 10779 (`task-9-prove/sequenze/`). E "Quanto dura" di `m4c_shots.sh` dice 343-375 s contro i 433-492 s misurati sulle quattro varianti. Non sono soglie (il controllo dell'anteprima guarda la larghezza), quindi nessuna sequenza ne soffre, ma il README e' il posto dove si legge quanto aspettare, e l'incarico chiedeva di riscrivere "Quanto dura" nello stesso paragrafo. Correzione: due frasi, con la serie nuova accanto alla vecchia come fatto per `m4p1_shots.sh`; oppure annotarlo per il coordinatore.
2. `tools/client/client_shot.sh` (non nel diff): una connessione rifiutata da Xvfb subito dopo l'avvio e' stata riportata come "tasto sconosciuto per xdotool: 'F5'" con uscita 2 (`task-9-prove/sequenze/1.20.1-forge.txt`, in fondo). Il messaggio nasconde la causa vera (`Can't open display`) e l'uscita 2 la presenta come errore d'uso; capitata una volta su 41 esecuzioni, causa non trovata. Non blocca il task, ma una prova dei tasti che distingue "tasto sconosciuto" da "schermo non raggiungibile" (e magari ritenta una volta) risparmierebbe un'indagine alla prossima occorrenza. Fuori da questo task: da segnalare al coordinatore.
3. La spiegazione del pixel `#320032` (task-9-report.md, sezione (b)) e' coerente con i numeri (luce delle entita', campioni dell'atlante accostati senza margine in (0,0), (8,0), (16,0)), ma non riprodotta. Se fosse vera, il segnaposto ha un difetto reale (bordo di una faccia che campiona il texel del campione accanto) che il rapporto rimanda alla scelta di design §4.5. Il rapporto lo dice; basta che il coordinatore lo porti nella checklist sul PC o nel registro delle questioni aperte, perche' non resti solo nel rapporto di un task.

### Assessment

**Task quality:** Approved

**Reasoning:** Il solo cambio di codice (lo spostamento degli aiuti in `measure_lib.sh`) e' fatto con una prova prima/dopo uguale al byte su 19 uscite e con le copie negative, il cambio di forma su `SAME` e' minimo e motivato; le quattro varianti, le dieci sequenze di oggi, il server dedicato e i conteggi 481/296 sono verificati nei file di prova. Restano solo imprecisioni di documentazione su valori di altre sequenze e una causa non trovata di un'intermittenza dello strumento.
