# 4p-2, revisione finale: area degli strumenti di prova e del codice cambiato dopo

**In breve.** Nessun rilievo Critical né Important. Non ho trovato nulla che renda inutile l'`OK` di una corsa o che costringa a rifarla: le quarantotto corse possono andare avanti. Ci sono tre Minor, tutti difese che mancano negli script e in cui oggi nessuna sequenza cade. Dei sei rimandati della mia area, nessuno va chiuso prima dell'unione.

**Per le corse in corso.**

- `esiti.txt` registra solo il codice di uscita, e il Minor 1 descrive un caso in cui 0 non basterebbe. Per escluderlo si contano le righe `ok` nel log di ogni sequenza (`grep -c '^ok '`): 14 in m3d, 9 in m4a, 9 in m4b, 17 in m4c, 11 in m4d, 16 in m4p1, 6 in m4p2. I numeri vengono dagli script; li ho ritrovati nei log di corse vere per tutte tranne m4b e m4c. Le altre cinque sequenze non hanno righe `ok`: lì un comando che non riesce ferma l'esecuzione.
- I tre Minor toccano solo `tools/client/`, quindi non cambiano né i jar né gli scatti. Vanno corretti a corse ferme, perché bash legge uno script mentre lo esegue e `arm_measure.sh` si rilegge a ogni misura. Dopo basta rifare i controlli sulle cartelle salvate (`*_SOLO_CONTROLLI=1`), senza client.
- `corse-task9.sh` salta le sequenze che hanno già 0 in `esiti.txt`. Se una correzione a `src/` arrivasse a corse fatte, serve una cartella nuova.

**Che cosa ho letto.** Interi i due pacchetti: `tools/` senza i Markdown, da `383a0e4` a `defac98` (`.github` non cambia), e `src/` con `build.gradle.kts`, da `9334e0c` a `defac98`. Con loro il design del pesante (§1.4, §2.6, §3.12, §6.2, §11, §12), il piano, i rapporti e le revisioni dei Task 7, 8 e 8b, i ruling e il rapporto dell'area del codice. Il ramo intanto è a `96ee249`: da `5b2eec3`, il commit su cui girano le corse, `src/`, `tools/` e `build.gradle.kts` non sono cambiati.

**Che cosa non ho fatto.** Nessuna build, nessun test, nessun client. Ho lanciato prove brevi, a bassa priorità, su copie degli script e degli scatti in una cartella temporanea, e dalla radice `check_data.sh` e `check_art.sh`, che non scrivono nel repository. Il checkout è rimasto pulito.

**Fuori dal pacchetto** ho guardato, in sola lettura e per un rischio preciso:

- `DataGameTests`, `StationLayoutTest`, `Handouts` e `FrameRemoval`: i rimandati 13, 14 e 15;
- `SuitSize`: la scelta fra i due telai nella visuale;
- `corse-task9.sh` e i log delle corse già finite di 1.21.1-neoforge.

### Strengths

- Una misura che non riesce non diventa mai uno zero. Un'immagine che manca, vuota, troncata o di un'altra misura fa fallire il controllo che la usa, anche quelli che aspettano 0 o "al più".
- In `m4p2_shots.sh` ogni controllo rifiuta immagini sbagliate ma plausibili: le 29 copie guaste del Task 8 sono tutte rosse sul controllo giusto. Tre scelte chiudono i buchi più sottili: ogni scatto spento ha il suo gemello acceso; ogni angolo dell'anteprima si confronta con tutti quelli prima; `bordi` prende come fondo la texture della schermata, quindi vede anche una parte che tocca il bordo a tutti e quattro gli angoli.
- Lo scheletro comune toglie sei copie della stessa chiusura. Il Task 7 l'ha spostato con 52 difetti messi apposta, tutti visti dalla prova, e 99 confronti fra gli script di prima e quelli nuovi: le differenze sono solo quelle volute e dichiarate nel suo rapporto.
- "Solo controlli" ora rifiuta una cartella senza `log-check.txt`: un'esecuzione interrotta non passa più per buona.
- `bordo` e `visuale` sono stati visti rossi nel client vero, con il difetto dentro il gioco.
- Le soglie stanno accanto ai valori misurati, con le varianti su cui sono stati presi.
- Il codice della visuale è piccolo e prudente: un aggancio solo, uguale sulle quattro varianti; il conto in una funzione pura; la scelta fra i due telai in un dato di `BuildLook`; il valore del gioco se qualcosa va storto. Se l'aggancio non trova il suo punto, il client si ferma all'avvio con un errore chiaro invece di tacere.

### Issues

#### Critical (Must Fix)

Nessuno.

#### Important (Should Fix)

Nessuno.

#### Minor (Nice to Have)

**1. Una sequenza può dire `OK` anche se i suoi controlli si sono fermati a metà** — `tools/client/measure_lib.sh:121-139`, `tools/client/m4p1_shots.sh:912-918`.

- **Che cosa non va.** `finish` guarda i controlli falliti, non quanti ne sono girati. In bash un errore aritmetico dentro una funzione (una parola o un decimale in `$((...))`, una divisione per zero) abbandona la funzione, ma lo script prosegue dalla riga dopo, che qui è `finish`. Provato con lo scheletro vero: un `ok`, l'errore, poi `OK 1.21.1-neoforge: ...` con uscita 0, mentre gli altri due controlli, che sarebbero stati KO, non sono mai girati. Succede lo stesso se il nome dato a `run_checks` è sbagliato.
- **Perché conta.** È il tipo di guasto peggiore per questi strumenti, ma oggi non ci si arriva: in tutte e sette le sequenze i numeri di quelle espressioni vengono da `val`, da `box` o da costanti, e le divisioni hanno la loro guardia. Può nascere da una modifica futura. C'era già prima della parte, in ogni sequenza; ora si chiude in un posto solo.
- **Come si corregge.** La sequenza dichiara quanti controlli ha, e `finish` li conta:

  ```bash
  verdicts=0 expected=0                       # in testa, accanto a failed
  expected=$((expected + ${2:-0}))            # in run_checks, subito prima di "$1"
  verdicts=$((verdicts + 1))                  # in verdict, dopo "local good=$2"
  [ "$expected" -eq 0 ] || [ "$verdicts" -eq "$expected" ] \
      || problems+=("controlli valutati $verdicts, attesi $expected")   # in finish, dopo i controlli falliti
  ```

  Nelle sequenze diventa `run_checks checks 6`, con il numero di ciascuna. In `m4p1_shots.sh` è 16 e comprende i quattro di `course_checks`, che può restare com'è. Conviene renderlo obbligatorio, così una sequenza nuova non lo dimentica.

  Provato su una copia: i casi guasti diventano FAIL, `m4p2_shots.sh` sulla cartella salvata dà gli stessi sei `ok`, e `--selftest` passa. Alla prova dello scheletro va aggiunto un caso che lo tenga fermo.

**2. La prova dello scheletro non tiene fermi gli aiuti che trasformano una misura fallita in un KO** — `tools/client/measure_lib.sh:240-367`; gli aiuti sono alle righe 143, 152, 160, 166, 185, 214 e 222.

- **Che cosa non va.** Su copie ho guastato quei sette punti, uno alla volta: `take_measure` che tace, `val` che dà 0 invece di -1, `box` che lascia i valori di prima, `inside` che accetta un riquadro vuoto, `verdict` senza la sua guardia, `criteria_bc` senza il mirino, `not_base_arm` sempre vero. `--selftest` ha detto `OK measure_lib` tutte e sette le volte. Un guasto di controllo in `finish`, invece, lo vede.
- **Perché conta.** Da quelle righe dipende che un'immagine illeggibile non passi per buona. Oggi sono giuste, ma chi le cambiasse non avrebbe un rosso. È una lacuna del piano, che al Task 7 chiedeva la prova dello scheletro e non quella degli aiuti.
- **Come si corregge.** Bastano due casi, già provati: la copia buona passa e i sette guasti diventano tutti FAIL.

  ```bash
  try "una misura che non riesce, un riquadro vuoto" "" 'm=$(take_measure luci scatti/non-c-e.png); echo "$m"; val "$m" luci
      verdict a 0 "$m" attesa; BL=9 BA=9 BX=9 BY=9; box "$m"; echo "$BL $BA $BX $BY"
      for r in 0x0+0+0 9x9+1+1 9x9+0+1; do box "riquadro=$r"; if inside 9x9+1+1; then echo "$r"; fi; done
      box riquadro=0x0+3+3; if inside 9x9+1+1; then echo vuoto; fi' 0 \
      misura-non-riuscita -1 "KO a: misura-non-riuscita (atteso attesa)" "0 0 0 0" 9x9+1+1
  try "criteria_bc e not_base_arm" "" 'COVER_MIN=300 COVER_MAX=1400 SAME_FACTOR=4
      for m in "0 0 0 3.00" "0 0 0 14.00" "1 0 0 5.00" "0 1 0 5.00" "0 0 1 5.00" "0 0 0 2.99" "0 0 0 14.01"; do
          read -r a b c d <<<"$m"; if criteria_bc "mirino=$a barra=$b hud=$c copertura=$d"; then echo "$m"; fi
      done
      for m in "100 25" "100 26" "0 0"; do
          read -r a b <<<"$m"; if not_base_arm "sagoma=$a uguali=$b"; then echo "$m"; fi
      done
      if criteria_bc misura-non-riuscita || not_base_arm misura-non-riuscita; then echo guasta; fi' 0 \
      "0 0 0 3.00" "0 0 0 14.00" "100 25"
  ```

  La stessa lacuna c'è in `arm_measure.sh --selftest` (righe 272-333): nessuno dei suoi venti casi usa un file che non sia un'immagine. Ne basta uno, `luci` su un file vuoto.

**3. Due log che, se nessuno li legge, valgono come puliti** — `tools/client/m3c_shots.sh:138-139` e `tools/client/client_shot.sh:779-783`.

- **Che cosa non va.** In `m3c_shots.sh`, se `server.log` manca, il conto di "moved wrongly" diventa 0 e la sequenza dice `OK`; la copia di quel log alla chiusura non segnala un errore (`client_shot.sh:522`). In `client_shot.sh` non si guarda il codice di uscita di `check_log.py`: se il programma muore senza scrivere nulla, `log-check.txt` resta vuoto, che vuol dire "nessun avviso".
- **Perché conta.** Poco: tutti e due i casi c'erano prima della parte e sono improbabili. Un log vuoto o assente `check_log.py` lo segnala. Nella corsa di m3c già finita su 1.21.1-neoforge `server.log` c'è, con 42 KB di righe.
- **Come si corregge.** Nel primo, chiedere che il file ci sia, come fa `m4p1_shots.sh:913`. Nel secondo, fallire anche con un codice diverso da 0, e in quel caso togliere il file vuoto, perché "solo controlli" non lo prenda per buono.

### Deferred minors of the task reviews (your area)

I numeri sono quelli di `final-review-rulings.md`.

- **11. L'intervallo informativo di `torso`** (`m4p1_shots.sh:391-394`): **can stay**. È solo testo: nessun controllo lo legge, e il Task 9 lo riscrive. In sette corse di questa parte il valore è andato da 4280 a 9138 e cambia ogni volta. Conviene scrivere "migliaia di pixel" al posto di un intervallo, che la corsa dopo smentirebbe di nuovo.
- **13. Il passo 8 di `m4p2_shots.sh` comincia senza `clear`** (`m4p2_shots.sh:263-264`): **can stay**. Può dare solo un falso stop visibile, mai un falso `OK`, e un residuo non ha da dove venire: il passo 6 finisce con `clear`, e ciò che il passo 7 lascia a terra si può raccogliere dopo 2 s (`Handouts.java:21`), mentre il `kill` arriva dopo mezzo secondo. Il rimedio proposto farebbe danno: `clear` su un inventario vuoto fallisce e fermerebbe le corse buone.
- **14. `recipe take` non è provato prima del lingotto** (`m4p2_shots.sh:224-225`): **can stay**. Che prima del lingotto la ricetta non si conosca lo prova già il test in mondo `aCopperIngotUnlocksEveryRecipe` (`DataGameTests.java:201`), che afferma la premessa per tutte e dieci le ricette. La sequenza aggiunge il giocatore vero.
- **15. `anteprima` non dice di quanti gradi gira la vista** (`m4p2_shots.sh:335-361`): **can stay**. I gradi per pixel li tiene fermi `StationLayoutTest` (riga 230); la sequenza prova che il trascinamento arriva. I riquadri di ogni angolo sono stampati nella riga del controllo, e un angolo ripetuto è KO.
- **16. La scelta in `SuitFov.java:46-50` non ha un test deterministico**: **can stay**. Due dei tre rami li vede `visuale` a ogni corsa, 1,0000 nel pesante e 0,9250 nel telaio di oggi; il terzo l'ha provato il Task 8b con una sequenza usa e getta di otto uscite. Toccare `src/` adesso farebbe rifare le corse: la funzione pura conviene aggiungerla la prima volta che `src/` cambia per altro.
- **17. `visuale` può non vedere un salto uscendo dal pesante**: **can stay**. È scritto nella testata, e il difetto che sfuggirebbe è estetico e dura due tick.

### Verifiche fatte

| Nota dell'incarico | Esito |
| --- | --- |
| Un controllo che passa su un ingresso vuoto o assente | Non con una misura: su un file assente, vuoto, troncato, di testo o di un'altra misura `arm_measure.sh` esce con 2 e il controllo è KO. Un'immagine tutta nera dà `luci=0`: per questo gli scatti spenti hanno il gemello acceso. Restano i Minor 1 e 3. |
| Lo scheletro e le sei sequenze di prima | A posto. Nelle sequenze di prima un controllo "al più" non passa con una misura fallita. Le differenze volute del Task 7 ci sono, e rendono gli script più severi. |
| `m4p2_shots.sh`, i sei controlli | A posto. Ho cercato per ciascuno un'immagine sbagliata che passi; ne ho trovata una sola, la cella accesa di un altro colore, che §6.2 non chiede qui (vedi "Declined to judge"). |
| "Solo controlli" | A posto. Sulla cartella salvata: sei `ok`, valori uguali a quelli scritti accanto alle soglie, 34 s. Con uno scatto troncato: KO di `anteprima` e `bordi`, uscita 1. Su una cartella che non c'è, vuota o senza `log-check.txt`: FAIL. |
| Interruzioni | A posto. Maiusc si rilascia, come ha provato il Task 8 nel client vero, e dal codice anche il pulsante del trascinamento. Con lo scheletro vero e un client finto, Ctrl-C non fa partire la seconda esecuzione e finisce in FAIL. |
| `m4d_shots.sh` | A posto. A luci spente si chiede `luci` 0; il magenta di giorno e il gemello ricaricato provano che la tuta c'è. |
| `m4p1_shots.sh` | A posto. `bordo` vuole le righe `Move` dal punto di partenza alla prima accovacciata, quindi un log senza righe è KO. `visuale` vuole i tre valori esatti, in ordine. |
| `check_jars.sh`, `gen_data.py`, `gen_placeholders.py` | A posto. Le ricette sono quelle di §12.9, il mixin nuovo è cercato nei jar con i nomi di ciascun caricatore, e `check_data.sh` e `check_art.sh` danno OK sulla testa. |
| La visuale nel pesante | A posto. Conto e guardie sono quelli di §12.7. Il telaio di oggi, indossato, tiene il valore del gioco; senza tuta non cambia nulla. Il punto di aggancio è lo stesso nelle quattro varianti [bytecode]. Un'eccezione si scrive nel log una volta e resta il valore del gioco. |
| Il server | Non cambia. Il mixin sta solo nella sezione `client` delle due configurazioni, e il metodo nuovo degli attributi legge soltanto. |
| Il mondo dei test di 1.20.1-forge | A posto. Le quattro chiavi danno gli stessi strati di prima con il bioma del vuoto, letti in `level.dat` da chi l'ha fatto. |
| Testi | Nelle righe aggiunte dei due pacchetti non ci sono percorsi privati, indirizzi, dati personali né nomi di terzi o di strumenti di IA. |

**Scostamenti dal piano.** Cinque, tutti con un ruling o una misura che li giustifica: la soglia di `bordo` a 23,61 invece di 23,65; le luci spente misurate sotto l'orizzonte in `m4d_shots.sh`; `luci-*` di `m4p2_shots.sh` nell'area del pesante e 20 s dopo la scatola buia; il confronto fra gli angoli in `anteprima`; il riflesso del vetro in `giorno`.

### Declined to judge

- **`luci-*` di `m4p2_shots.sh` accetta una cella accesa di un colore qualunque**: §6.2 chiede solo che cambi. Con la faccia della cella dipinta di grigio il controllo resta `ok`. Il rosso lampada lo chiede `cella` di `m4p1_shots.sh`, con la stessa inquadratura.
- **La visuale nel jar di produzione**: le sequenze girano nell'ambiente di sviluppo. Spetta alla checklist del PC; `check_jars.sh` controlla che il mixin ci sia.
- **Un'altra mod che riscrive per intero `getFieldOfViewModifier` ferma il client all'avvio**: ruling del Task 8b.
- **La visuale nel pesante in volo e con le pozioni**: la guarda solo `SuitFovTest`; la corsa l'ha vista anche una sequenza usa e getta su 1.20.1-fabric. §12.7 non chiede altro.
- **Le prove `--selftest` di `measure_lib.sh`, `arm_measure.sh` e `client_shot.sh` non girano in CI**: era già così per le ultime due, e chi coordina al Task 7 l'ha lasciato com'è.
- **Le cartelle di scatti vecchie, senza `log-check.txt` o senza righe `View`, ora falliscono in "solo controlli"**: è voluto (Decisione 9 del piano).
- **`pesante-sulla-stazione` non è misurato**: la testata lo dichiara da guardare a occhio.
- **Chi ferma con `kill` la sola sequenza lascia finire da solo il `client_shot.sh` già partito, e in `m4c_shots.sh` un Ctrl-C nella seconda esecuzione fa partire la terza**: era così prima della parte, e in nessuno dei due casi la sequenza dice `OK`.
- **`m4p2_shots.sh` su 1.20.1-forge e 1.21.1-fabric**: non è ancora girata lì, tocca al Task 9. Una soglia che non regge darebbe un KO visibile.

### Assessment

**Ready to merge:** Yes

**Reasoning:** Oggi l'`OK` di una sequenza vuol dire che i suoi controlli sono girati e valgono, e il codice della visuale fa ciò che §12.7 chiede senza toccare il server. I tre Minor rendono gli script più difficili da rompere in futuro: si possono correggere dopo le corse, senza rifarne nessuna.
