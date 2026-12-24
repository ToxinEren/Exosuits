# Rapporto del Task 8d: tre difese negli script di prova

**Stato: FATTO.** Due commit sul ramo `m4p2-strumenti` del clone `<scratchpad>/m4p2/clone-strumenti`, sopra la BASE `679e296`, non spinti:

- `62ac6d5` "tools: il verdetto di una sequenza conta i controlli girati, e due log mancanti non passano piu' per puliti": i tre punti del task e l'aggiunta di chi coordina (la ragione falsa su `m3c2_shots.sh`).
- `b494746` "tools: anche i log vuoti dell'esecuzione C di m4p1 non passano piu' per puliti": la seconda aggiunta, sulla riga 914 di `m4p1_shots.sh`.

In breve:

- È cambiato solo `tools/client/`. `src/`, `docs/` e `graphify-out/` non sono toccati, quindi i conti JUnit e dei test in mondo non cambiano.
- Non è partito nessun client, server o Gradle.
- Le sette sequenze, in "solo controlli" sulle copie delle corse di 1.21.1-neoforge, danno `OK` e le stesse righe `ok` di prima, carattere per carattere.
- Il grafo in `graphify-out/` è indietro rispetto a questi commit.

Le prove citate sono in `task-8d-prove/`, gli script che le fanno in `task-8d-prove/script/`.

## Fatto dopo: i log vuoti dell'esecuzione C di `m4p1_shots.sh` (`b494746`)

Avevo trovato che la riga 914 (915 dopo il commit) chiedeva che `percorso/server.log` ci fosse, non che avesse contenuto: lo stesso difetto che lo Step 3 chiude in `m3c_shots.sh`. Deciso da chi coordina: `-s` al posto di `-f` per i due log, e "o sono vuoti" nel messaggio.

La testata di `m4p1_shots.sh` e la riga 263 del README dicevano che i controlli della C girano "solo se ci sono" i due log. Con `-s` non basta più, quindi ora dicono "ci sono e non sono vuoti".

Prova con la sequenza vera, in "solo controlli" su copie della corsa di 1.21.1-neoforge (`15-rosso-m4p1-log-vuoti.txt`, `17-verde-m4p1-log-vuoti.txt`; il "prima" del log che manca è in `12-m4p1-che-manca.txt`, quello della copia intatta in `13-solo-controlli-confronto.txt`):

| Copia | Prima (`62ac6d5`) | Dopo (`b494746`) |
|---|---|---|
| `percorso/server.log` vuoto | 16 `ok`, `OK`, uscita 0 | 12 `ok`, `FAIL`, uscita 1 |
| `percorso/client.log` vuoto | `FAIL: controlli falliti: mira bordo visuale`, uscita 1 | 12 `ok`, `FAIL`, uscita 1 |
| `percorso/server.log` che manca | `FAIL`, uscita 1 | 12 `ok`, `FAIL`, uscita 1 |
| intatta | 16 `ok`, `OK`, uscita 0 | 16 `ok`, `OK`, uscita 0 |

Nei tre casi di `FAIL` di dopo la ragione è la stessa: `mancano o sono vuoti i log dell'esecuzione C: .../percorso/client.log e server.log; controlli valutati 12, attesi 16`. Le sedici righe `ok` della copia intatta sono uguali a quelle del log della corsa e a quelle degli script della BASE.

**Altre sequenze con lo stesso difetto: nessuna.** Solo tre delle dodici leggono un log del gioco: `m3c` e `m4p1`, che aspettano zero righe e ora rifiutano un log vuoto, e `m4d`, che aspetta esattamente una riga "Reloaded resource packs" e quindi con `client.log` vuoto dava già `KO ricarica` (provato, `16-m4d-client-vuoto.txt`). `check_log.py`, che legge i log per tutte, su un log vuoto esce già con 1 e lo dice (`19-check_log-vuoti.txt`).

## Da correggere altrove: due testi in `docs/`

Danno ancora la stessa ragione falsa di `m3c2_shots.sh`. Li corregge il task dei documenti (deciso da chi coordina), quindi non li ho toccati.

- `docs/test-in-gioco/m3c-giocarci.md`, riga 213: il banco da lavoro ("lo strumento non trascina oggetti") e il clic da accovacciati ("lo strumento non clicca con un tasto premuto").
- `docs/compat.md`, riga 449: il lancio dei segnaposto su Forge e NeoForge ("lo strumento senza schermo non trascina oggetti nelle schermate").

## Step 1: il verdetto conta i controlli

- `run_checks <funzione> <quanti>`: senza il numero, o con uno che non è un intero positivo, scrive `KO run_checks: il numero dei controlli e' '...' (atteso un intero positivo)`, non chiama la funzione e la sequenza finisce in `FAIL`.
- `verdict` conta ogni riga che scrive. `finish` aggiunge `controlli valutati N, attesi M` se i due numeri sono diversi, in più o in meno.
- I numeri li ho ricontati nel codice e tornano con il piano e con le righe `ok` delle corse: 14, 9, 9, 17, 11, 16 (12 di `checks` e 4 di `course_checks`) e 6 (cinque chiamate, una in un ciclo di due).

Decisioni mie:

- **Scatti che mancano:** il conto non aggiunge una seconda riga, perché la ragione c'è già. Vale anche se la sequenza valuta controlli dopo `run_checks`, come `m4p1_shots.sh`. Lo tengono fermo tre casi.
- **`m4p1_shots.sh` senza i log della C:** qui la seconda ragione resta, perché è vera e chiara: `mancano o sono vuoti i log dell'esecuzione C: ...; controlli valutati 12, attesi 16`.
- **Controlli valutati senza mai chiamare `run_checks`:** falliscono (`controlli valutati 1, attesi 0`). Così una sequenza nuova non può dimenticare il conto.

Le sette sequenze usano solo `set -u`, né `-e` né `pipefail`. I conti reggono anche con `set -euo pipefail`, e un caso lo prova.

**Rosso.** I casi nuovi sullo scheletro della BASE, `bash tools/client/measure_lib.sh --selftest`, uscita 1 (`01-rosso-passo1.txt`):

```
FAIL: un errore aritmetico a meta' dei controlli: uscita 0, attesa 1
  atteso:  ok a: misura
  atteso:  stderr: FAIL 1.21.1-neoforge: controlli valutati 1, attesi 3
  trovato: ok a: misura
  trovato: OK 1.21.1-neoforge: scatti in scatti
```

È il difetto della revisione: la funzione si ferma al primo di tre controlli e l'ultima riga dice `OK`. Falliscono anche i casi "un controllo in piu' di quelli dichiarati", "un controllo senza run_checks" e quello sul numero che manca o è sbagliato. Con lo scheletro nuovo e le sequenze ancora senza numero, tutte e sette danno `KO run_checks` e uscita 1 (`03-rosso-senza-numero.txt`).

**Verde.** `OK measure_lib`, uscita 0.

**Su una sequenza vera** (`10-errore-a-meta.txt`): `m4p2_shots.sh` con `$((0.5 * 2))` prima del quinto controllo. Sulla BASE quattro `ok`, poi `OK` e uscita 0. Ora `FAIL 1.21.1-neoforge: controlli valutati 4, attesi 6`, uscita 1.

## Step 2: la prova degli aiuti

Due casi nuovi in `measure_lib.sh --selftest`, uno in `arm_measure.sh --selftest` (`luci` su un file vuoto). In `arm_measure.sh` la prova ora guarda anche il codice di uscita, perché da quello dipende che `take_measure` veda la misura fallita.

`guasti.py` guasta una copia, un punto alla volta, e scrive una riga per guasto.

| Guasto | Prova di prima | Prova nuova |
|---|---|---|
| `take_measure` che tace | OK, non visto | FAIL |
| `val` che dà 0 invece di −1 | OK, non visto | FAIL |
| `box` che lascia i valori di prima | OK, non visto | FAIL |
| `inside` che accetta un riquadro vuoto | OK, non visto | FAIL |
| `verdict` senza la sua guardia | OK, non visto | FAIL |
| `criteria_bc` senza il mirino | OK, non visto | FAIL |
| `not_base_arm` sempre vero | OK, non visto | FAIL |

Ho guastato anche altri 23 punti: 10 degli stessi aiuti, 9 del conto e 4 di `arm_measure.sh`. La prova nuova li vede tutti (`04-guasti-prova-di-prima.txt`, `05-guasti-prova-nuova.txt`).

## Step 3: i due log

- `m3c_shots.sh`: se `client_shot.sh` è uscito con 0 e `server.log` manca o è vuoto, `FAIL ... server.log manca o e' vuoto, le righe 'moved wrongly' non si possono contare`, uscita 1. Dopo un errore di `client_shot.sh` resta la ragione di prima.
- `client_shot.sh`: se `check_log.py` esce con un codice diverso da 0 senza scrivere nulla, toglie `log-check.txt` ed esce con 1. Se ha scritto qualcosa, il file resta e il messaggio è quello di prima.
- Un `log-check.txt` che manca può ora voler dire anche che il controllo dei log non è riuscito. Perciò "l'esecuzione non e' arrivata al controllo dei log" è diventato "... in fondo al controllo dei log" nel messaggio di `logs_read`, nelle testate delle sette sequenze e nel README. Il rosso di quel messaggio è in `08-rosso-logs_read.txt`.

Prova senza client (`06-log-prima.txt`, `07-log-dopo.txt`): `client_shot.sh` intero con programmi finti al posto di Xvfb, xdotool, `gradlew` e `rcon.py`, e le sequenze con un `client_shot.sh` finto.

| Caso | Prima | Dopo |
|---|---|---|
| `check_log.py` ucciso | uscita 0, "nessun avviso" | uscita 1, `log-check.txt` tolto |
| `check_log.py` esce con 3 senza scrivere | uscita 0, "nessun avviso" | uscita 1, `log-check.txt` tolto |
| log puliti | uscita 0, file vuoto | uguale |
| una riga del mod fuori elenco, o un elenco scritto male | uscita 1, il file resta | uguale |
| `m3c`: `server.log` manca o è vuoto | `OK` | `FAIL`, uscita 1 |
| `m3c`: una riga `moved wrongly`, o `client_shot.sh` che fallisce | `FAIL` | uguale |

**Le cinque sequenze senza controlli** (`m3a`, `m3b`, `m3c`, `m3c_rules`, `m3c2`) non caricano `measure_lib.sh` e non passano da `finish`: il conto non le tocca. Con un `client_shot.sh` finto che riesce danno tutte `OK`, con uno che fallisce tutte `FAIL`.

## L'aggiunta di chi coordina

README (riga 133) e testata di `m3c2_shots.sh`: la ragione nuova per il clic da accovacciati e il banco da lavoro, con il testo ricevuto. L'ho verificato: tra le sequenze `@click ... maiuscole` lo usa solo `m4p2_shots.sh`, e il banco da lavoro lo nomina solo la testata di `m3c2_shots.sh`, per dire che non lo prova.

## Step 4: sulle cartelle già fatte

`<SEQ>_SOLO_CONTROLLI=1` sulle copie, con gli script della BASE e con quelli nuovi (`13-solo-controlli-confronto.txt`). In ogni sequenza le righe `ok` sono le stesse nella corsa, prima e dopo, e l'uscita intera di prima e dopo è uguale.

| Sequenza | Dichiarati | `ok` nella corsa | `ok` prima | `ok` dopo | Ultima riga |
|---|---|---|---|---|---|
| `m3d` | 14 | 14 | 14 | 14 | `OK` |
| `m4a` | 9 | 9 | 9 | 9 | `OK` |
| `m4b` | 9 | 9 | 9 | 9 | `OK` |
| `m4c` | 17 | 17 | 17 | 17 | `OK` |
| `m4d` | 11 | 11 | 11 | 11 | `OK` |
| `m4p1` | 16 | 16 | 16 | 16 | `OK` |
| `m4p2` | 6 | 6 | 6 | 6 | `OK` |

Le cartelle delle corse non sono cambiate: 253 file con lo stesso SHA-256 di quando le ho copiate.

## Comandi di fine task (`11-fine-task.txt`)

```
bash tools/check_sources.sh                     OK sources       uscita 0
bash tools/check_data.sh                        OK data          uscita 0
bash tools/check_art.sh                         OK art           uscita 0
bash tools/client/measure_lib.sh --selftest     OK measure_lib   uscita 0
bash tools/client/arm_measure.sh --selftest     OK arm_measure   uscita 0
bash tools/client/client_shot.sh --selftest     OK passi         uscita 0
git diff --stat 679e296 -- src                  (vuoto)
```

I tre self-test passano anche su un'esportazione pulita di `62ac6d5` (`14-selftest-commit.txt`). Dopo la seconda aggiunta ho rifatto tutti e sette i comandi, con lo stesso esito (`18-fine-task-secondo-commit.txt`).

## File cambiati

`62ac6d5`, 13 file in `tools/client/`: `measure_lib.sh`, `arm_measure.sh`, `client_shot.sh`, `m3c_shots.sh`, `m3d_shots.sh`, `m4a_shots.sh`, `m4b_shots.sh`, `m4c_shots.sh`, `m4d_shots.sh`, `m4p1_shots.sh`, `m4p2_shots.sh`, `README.md`, e `m3c2_shots.sh` (solo la testata, per l'aggiunta).

`b494746`, 2 file: `m4p1_shots.sh` e `README.md`.

## Rilettura del diff

- Nessun nome di variabile nuovo (`verdicts`, `expected`) era già usato da una sequenza, e nessuna valuta un controllo in una sottoshell, dove il conto si perderebbe.
- `run_gametests.sh` guarda già il codice di uscita di `check_log.py`: non ha il difetto di `client_shot.sh`.
- Ho cercato fuori dal mio elenco i testi su `run_checks`, sui due log e sulla ragione corretta. Da correggere ci sono i due detti sopra; i piani e le ricognizioni di allora raccontano il loro momento.
- `shellcheck` non è installato: ho controllato la sintassi con `bash -n`.
- Un limite che resta: `client_shot.sh` nuovo l'ho provato intero ma con programmi finti. Nel client vero lo proveranno le corse del Task 9.
