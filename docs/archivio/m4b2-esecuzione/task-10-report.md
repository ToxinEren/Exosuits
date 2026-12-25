# Task 10, "Le sequenze": rapporto

**Stato: finito.** Quattro commit sul ramo `m4b2-sequenze` (clone `cloni/sequenze`, base `9ad5ca1`), non spinti. Le tre sequenze
della stazione sono `OK` su 1.21.1-neoforge e su 1.20.1-forge, e ognuno dei controlli nuovi si è visto fallire. `src/` non è
toccato: i conti restano 588 JUnit e 353 test in mondo.

| Commit | Che cosa |
|---|---|
| `7f6f754` | `tools: il server dedicato dice in italiano da quale byte cambia un file di config` (resti 4 e 5) |
| `850b8ef` | `tools: un file dei preset che client_shot.sh toglierebbe si rifiuta, e preset_file.py ha la sua prova` (resti 1 e 3) |
| `d3bddf8` | `tools: le sequenze della stazione provano la vernice e i preset` (le tre sequenze e il resto 2) |
| `b79b401` | `tools: m4b_shots.sh dice quale cartella non riesce a creare, e m4a_shots.sh dura anche 160 s` (dalla rilettura) |

Le prove stanno in `task-10-prove/`, accanto a questo file; le cartelle intere delle corse in
`<scratchpad>/m4b2/t10/`.

## Che cosa c'è di nuovo

**`tools/client/m4b_shots.sh`** è la sequenza della 4b intera: diciannove scatti e venti controlli, in una corsa sola.
- Il mondo nasce con il file dei preset che la sequenza scrive (`3:3C44AA/-`). Una tinta lime si dà e si toglie al passo 2.
- Passi 11-22: "All" e "Max: 19" con i sei pezzi, tinte in prova e pagate, "Secondary", "save" e "apply" del preset 1, il
  colore del livello senza tinte, il telaio dipinto nel mondo e poi addosso.
- Undici controlli nuovi. `vernice` guarda anche la riga dei costi: 0 pixel fra `dipinto` e `tinta-prima`, perché chi
  dipinge non scrive nulla.

**`tools/client/m4a_shots.sh`**: `anteprima` vuole anche la tinta lime accesa in `stazione-aperta`. Sempre nove controlli.

**`tools/client/m4p2_shots.sh`**: lo scatto `prova-pesante` e il suo controllo. Quattordici scatti, sette controlli.

**I cinque resti piccoli**, ognuno con il suo caso:
1. `client_shot.sh` rifiuta un `EXO_SHOT_PRESET_FILE` che sta nel mondo della corsa di prima: uscita 2, prima di avviare, e
   il file resta dov'è.
2. Le dodici sequenze che non lo impostano tolgono `EXO_SHOT_PRESET_FILE`. Il caso, in `measure_lib.sh --selftest`, fa
   partire le tredici vere in una copia con un `client_shot.sh` finto: vale anche per una sequenza che verrà.
3. `preset_file.py --selftest`, 34 casi.
4. `quattro.sh`: tre casi in `prova.sh`. Con una cartella che non si crea adesso dice perché; prima parlava solo `mkdir`.
5. `server.sh`: il KO di un file di config cambiato dice in italiano da quale byte, quanti byte ha e quanti ne aveva, oppure
   che il file non c'è più.

**Testi**: "All: N" è diventato "Max: N" in tutti i commenti. `tools/client/README.md` e `tools/README.md` descrivono ciò che
gli script fanno ora, durate comprese. La frase del README su `stazione-aperta` con le righe dei preset è vera: l'ho
confrontata con lo scatto delle due varianti.

## Le corse

| Sequenza | Variante | Esito | Tempo (di cui il client) | Log |
|---|---|---|---|---|
| `m4b_shots.sh` | 1.21.1-neoforge | `OK`, 20 controlli | 232 s (194) | `m4b-neoforge-2.log` |
| `m4b_shots.sh` | 1.20.1-forge | `OK`, 20 controlli | 243 s (202) | `m4b-forge-2.log` |
| `m4p2_shots.sh` | 1.21.1-neoforge | `OK`, 7 controlli | 244 s (218) | `m4p2-neoforge-2.log` |
| `m4p2_shots.sh` | 1.20.1-forge | `OK`, 7 controlli | 243 s (224) | `m4p2-forge-1.log` |
| `m4a_shots.sh` | 1.21.1-neoforge | `OK`, 9 controlli | 160 s (145) | `m4a-neoforge-2.log` |
| `m4a_shots.sh` | 1.20.1-forge | `OK`, 9 controlli | 175 s (157) | `m4a-forge-1.log` |

- Dopo queste corse il codice degli script è cambiato in un punto solo, la riga di `m4b_shots.sh` che crea la cartella
  (`b79b401`). L'ho provata con i soli passi (`OK passi: 94`) e con il client finto di `measure_lib.sh --selftest`.
- Ho guardato a grandezza piena ogni scatto nuovo di 1.21.1-neoforge prima di scriverne il controllo.
- Fra le due varianti le dodici schermate di `m4b` che ho confrontato, da `rotto` a `preset-applicato`, sono uguali al
  pixel, e lo è `prova-pesante`. In `dipinto-nel-mondo` cambiano 1283 pixel, tutti nella metà bassa dello scatto; la misura
  del telaio è la stessa.

## Calcolato e misurato

La soglia è la metà del misurato su 1.21.1-neoforge, arrotondata per difetto alla decina. Su 1.20.1-forge i valori sono gli
stessi.

| Controllo | RP§3.5 | Misurato | Soglia |
|---|---|---|---|
| `tavolozza` | 240, e 0 in `dipinto` | 240, e 0 in `colore-livello` | 120, e 0 |
| `prova-colore`, pixel cambiati | 14689 | 14747 | 7370 |
| `prova-colore`, `538214` | 6044-6143 | 6293 | 3140 |
| `prova-colore`, via il puntatore | 0 | 0 | 0 |
| `regioni` | 3903 | 3926 | 1960, e meno di metà del primario |
| `costo` | due righe | 1060 pixel, alti 34 | 530, alti almeno 30 |
| `vernice`, `predefinito`, `preset-prova`, `preset-applica` | 0 | 0 | 0 |
| `preset-salva` | 960 | 960, nella riga 1 | 480 |
| `mondo` | 7341 | 7341 | 3670 |
| `preset-file` | 960 | 960, nella riga 3 | 480 |
| `prova-pesante`, pixel cambiati | 9154 | 9168 | 4580 |
| `prova-pesante`, `619717` | 2506-2582 | 2519 | 1250 |
| lime in `stazione-aperta` | 240 | 240 | 120 |

**Un valore di RP§3.5 è sbagliato**, come diceva l'incarico. In `dipinto` la lime resta accesa (240 pixel), perché le regioni
scelte ce l'hanno già. Lo zero di `tavolozza` si guarda quindi in `colore-livello`, dove le tinte sono finite e la tuta non è
più lime. Per la stessa ragione è cambiato il suo scatto falso: con `dipinto` al posto di `tinta-prima` non sarebbe caduto.
Gli altri scarti stanno entro il 3 %.

## Ogni controllo sa fallire

Uno scatto falso alla volta, in una copia della cartella buona, con i soli controlli (`falsi-m4b.sh`, `falsi-m4a-m4p2.sh`; i
messaggi interi in `falsi-m4b.txt` e `falsi-m4a-m4p2.txt`). La copia senza scatti falsi dà tutti ok.

| Controllo | Scatto falso | Cadono anche |
|---|---|---|
| `tavolozza` | `tinta-prima` ← `colore-livello` | `prova-colore` |
| `prova-colore` | `tinta-prova` ← `tinta-prima` | `regioni`, `costo`, `vernice` |
| `regioni` | `prova-secondario` ← `tinta-prova` | nessuno |
| `costo` | `tinta-prova` ← `tinta-via` | `prova-colore`, `regioni`, `vernice` |
| `vernice` | `dipinto` ← `tinta-via` | `preset-prova`, `preset-applica` |
| `predefinito` | `colore-livello` ← `dipinto` | `tavolozza` |
| `preset-salva` | `preset-salvato` ← `dipinto` | nessuno |
| `preset-prova` | `preset-prova` ← `colore-livello` | nessuno |
| `preset-applica` | `preset-applicato` ← `colore-livello` | nessuno |
| `mondo` | `dipinto-nel-mondo` ← `kit-telaio-dopo` | nessuno |
| `preset-file` | il file finale ← quello di partenza | nessuno |
| `prova-pesante` (m4p2) | `prova-pesante` ← `anteprima-scelta` | nessuno |
| `prova-pesante` (m4p2) | `prova-pesante` ← `tinta-prova` di m4b, il telaio di oggi | nessuno |
| `anteprima` (m4a) | in `stazione-aperta` la tavolozza spenta di `rotto` di m4b | `rotazione` |

Quelli che cadono insieme guardano lo stesso scatto falso. `costo` e `tavolozza` cadono anche da soli, con i casi qui sotto.

Dieci casi in più per le altre metà dei controlli; in ognuno cade solo il controllo nominato:

| Controllo | Che cosa si è messo |
|---|---|
| `tavolozza` | la lime accesa anche in `colore-livello` |
| `prova-colore` | il colore che resta via il puntatore |
| `regioni` | "Secondary" che non prova nulla |
| `costo` | la riga vuota; una riga sola (372 pixel, alti 16) |
| `vernice` | una risposta nella riga dei costi (1484 pixel) |
| `preset-salva` | la lime nella riga 2 |
| `preset-file` | il file finale senza il preset 3; il file che manca; la riga 3 vuota in `rotto` |

## Le quattro cose viste solo dai JUnit

Due corse mie su 1.21.1-neoforge, non nei commit. **Tutto come dice il design.** Script `occhiata-pesante.sh` e
`occhiata-sola-lettura.sh`, scatti e log in `scatti/`.

**1. Il pesante, la creativa e un colore che nessuna tinta fa** (`scatti/occhiata-pesante/`). Preset 1 lime e blu, preset 2
`3A6EA5`. Uscita 0, log pulito, file dei preset invariato alla fine.

| Scatto | Che cosa si vede |
|---|---|
| `pesante-prima` | il pesante con i suoi colori, le tinte sotto il velo, le strisce dei preset 1 e 2, la 3 "empty"; "apply" spenti, "save" accesi |
| `applica-1-sopravvivenza` | suggerimento "Apply preset 1", "6 × Lime Dye" e "6 × Blue Dye" in rosso; "Preset 1" e "Dyes: 12, you lack 12" in rosso; il pesante intero in prova, secondario delle gambe compreso |
| `applica-2-sopravvivenza` | "The preset has a color no dye makes"; riga dei costi vuota; il pesante in prova in quel colore |
| `applica-1-creativa` | "Preset 1" e "Free in creative"; "apply" 1 e 2 accesi; l'anteprima uguale al pixel a quella in sopravvivenza |
| `applica-2-creativa` | "Apply preset 2", "Preset 2" e "Free in creative" |
| `applicato-creativa` | dopo il clic il pesante intero è lime con il secondario blu, gambe comprese, uguale al pixel alla prova; "apply" 1 spento |
| `nel-mondo-davanti`, `nel-mondo-dietro` | lo stesso sul pesante nel mondo |

**2. I preset in sola lettura** (`scatti/occhiata-sola-lettura/`). File con `schema: 2`. `client_shot.sh` esce con 1, come
atteso, per una riga sola: `Color presets saved with schema 2 (known: 1): read-only this session, the file is not written`.

| Scatto | Che cosa si vede |
|---|---|
| `sola-lettura` | tre righe "empty", "apply" e "save" spenti |
| `sola-lettura-applica`, `sola-lettura-salva` | su tutti e due il suggerimento "Presets are read-only on this server" |
| `sola-lettura-dopo-il-clic` | un clic su "save" non cambia nulla: scatto uguale, file uguale byte per byte |

## Rosso e verde

Le uscite intere sono in `rosso-1.txt` … `rosso-5.txt` e `verde-1.txt` … `verde-5.txt`. I controlli delle sequenze si sono
visti rossi con gli scatti falsi, qui sopra.

**1. File dei preset nel mondo della corsa** (`bash tools/client/client_shot.sh --selftest`)
- Rosso sul codice di prima, perché il file spariva con il mondo prima della copia: `FAIL: EXO_SHOT_PRESET_FILE in
  radice/versions/1.21.1-neoforge/run-shot-server/world/data: atteso uscita 2, una riga ERRORE: che dice di copiarlo altrove
  e il file ancora li', avuto uscita 2: cp: cannot stat '…': No such file or directory, file sparito`
- Verde: `OK passi`

**2. `EXO_SHOT_PRESET_FILE` di chi chiama** (`bash tools/client/measure_lib.sh --selftest`)
- Rosso con le sequenze di prima: dodici righe `FAIL: m3a_shots.sh da' a client_shot.sh l'EXO_SHOT_PRESET_FILE di chi la
  chiama`, una per sequenza, tutte salvo `m4b_shots.sh`.
- Verde: `OK measure_lib`

**3. `python3 -I tools/client/preset_file.py --selftest`**
- Rosso: `ERRORE: uso: …`, uscita 2, perché l'opzione non c'era.
- Verde: `OK preset_file: 34 casi`
- Sette difetti messi apposta in una copia, tutti rossi (`leftover-3-difetti.txt`): uno slot con un altro nome 5 casi, un
  altro UUID 4, lo schema non guardato 1, le voci in più accettate 4, un colore oltre 24 bit 1, uno di otto cifre 2, un file
  guasto che dà un traceback 12.

**4. Le uscite di `quattro.sh`** (`SOLO=quattro bash tools/server/prova.sh <cartella>`)
- Rosso sul codice di prima: `KO quattro.sh, la cartella delle prove che non si crea: manca /non riesco a creare …/`.
- Le uscite 1 e 2 c'erano già, quindi i loro casi si sono visti rossi con tre difetti messi apposta (`quattro_rosso.sh`):
  conta solo l'ultima variante, `uscita 0 e non 1`; si ferma alla prima, `e quella dopo non va bene`; senza il controllo
  dell'argomento, `manca /bash tools/server/quattro.sh/`.
- Verde: `OK server.sh: 3 casi (solo quattro), tutti come attesi`

**5. Il KO del file di config** (`SOLO="config-cambiata config-riscritta config-tronca config-tolta config-temporaneo"`)
- Rosso: `FAIL server.sh: 4 casi su 5`, con il testo di `cmp` al posto di quello atteso (`KO vecchia, config-file: cmp: EOF
  on …`).
- Verde: `KO vecchia, config-file: non e' piu' config-4b1.json: cambia dal byte 1658 (1955 byte, prima 1955)` e `non c'e'
  piu'`, come i casi li vogliono.

## Fine task

`git diff --stat 9ad5ca1 -- src` è vuoto, quindi niente build, conto dei JUnit, `check_jars.sh` e test in mondo. Uscite in
`fine-task.txt` e `prova-server.txt`.

| Comando | Uscita |
|---|---|
| `bash tools/check_sources.sh` | `OK sources` |
| `bash tools/check_data.sh` | `OK data` |
| `bash tools/check_art.sh` | `OK art` |
| `bash tools/client/arm_measure.sh --selftest` | `OK arm_measure` |
| `bash tools/client/client_shot.sh --selftest` | `OK passi` |
| `bash tools/client/measure_lib.sh --selftest` | `OK measure_lib` |
| `python3 -I tools/client/suit_reference.py --selftest` | `OK suit_reference: 49 casi` |
| `python3 -I tools/client/preset_file.py --selftest` | `OK preset_file: 34 casi` |
| `bash tools/server/prova.sh <cartella nuova>` | `OK server.sh: 53 casi, tutti come attesi`, in 4 min 39 s |

## File cambiati

- `tools/client/`: `m4b_shots.sh`, `m4a_shots.sh`, `m4p2_shots.sh`, `client_shot.sh`, `measure_lib.sh`, `preset_file.py`,
  `README.md`; la sola riga che toglie la variabile in `m3a`, `m3b`, `m3c`, `m3c2`, `m3c_rules`, `m3d`, `m4c`, `m4d`, `m4p1`,
  `m4p3` (`_shots.sh`).
- `tools/server/`: `server.sh`, `quattro.sh`, `prova.sh`, `server_finto.py`.
- `tools/README.md`.

## Rilettura del mio diff

- `m4b_shots.sh` adesso crea la cartella da sé, per scriverci il file dei preset. Se non ci riusciva usciva con 2 e la sola
  riga inglese di `mkdir`: adesso dice `ERRORE: non riesco a creare la cartella …` (`b79b401`, prima e dopo in
  `cartella-che-non-si-crea.txt`).
- Corretta una frase dei commenti di `m4b_shots.sh` che non si capiva.
- `m4p2_shots.sh` diceva "il puntatore nel punto neutro con la schermata aperta": non è più vero in `prova-pesante`, e adesso
  lo dice.
- `measure_lib.sh --selftest` fa partire anche `m4p1_shots.sh` e `m4p3_shots.sh`, che vogliono numpy: senza numpy adesso
  fallisce. Lo dicono il commento e il README.

## Da sapere per i task dopo

1. **Le misure della vernice sono di due varianti.** In testa a `m4b_shots.sh` e nel README c'è scritto "su 1.21.1-neoforge e
   1.20.1-forge", per i valori e per la durata (232-268 s). Quando girano anche le due Fabric quelle frasi vanno aggiornate.
2. **La checklist citata non c'è ancora.** `m4b_shots.sh` e il README rimandano a
   `docs/test-in-gioco/m4b-riparare-verniciare.md` (design M4 §21.9), che crea il Task 12.
3. **Gli scatti di riferimento** che il README elenca per `m4b-screenshot/` sono quelli di oggi: il Task 11, che ne aggiunge,
   deve aggiornare la frase.
4. **Lo stesso difetto del resto 1 c'è in due variabili vicine**, e non l'ho toccato perché non era chiesto: un
   `EXO_SHOT_SERVER_CONFIG` o un `EXO_SHOT_CLIENT_PREFS` che punta al file dentro `run-shot-server/config/` o
   `run-shot-client/config/` viene tolto prima della copia (`client_shot.sh`, righe 460-472). La corsa si ferma con un
   errore, ma il file è perso.
5. Il grafo è indietro rispetto a questi script: non l'ho aggiornato, come da regola.
