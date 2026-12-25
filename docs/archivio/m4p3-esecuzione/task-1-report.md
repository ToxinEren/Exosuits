# Task 1 — Il controllo dei nomi: rapporto

**Stato: DONE.** Commit `232497f`, "tools: nessun nome di terzi nei generatori e nelle risorse, lo controlla check_art.sh", sul ramo `m4p3-generatore`, BASE `6f5b1f0`. Non pushato. Firmato; `git status --short` vuoto.

Checkout: `<scratchpad>/m4p3/esecuzione` (il percorso vero della cartella temporanea contiene un nome dell'elenco, quindi qui non lo scrivo). Le prove citate sono in `task-1-prove/`.

## Che cosa ho fatto

| File | Che cosa |
|---|---|
| `tools/art/names.py` (nuovo, 191 righe) | `python3 -I tools/art/names.py [--selftest] <cartella o file>…`; solo libreria standard |
| `tools/check_art.sh` | il passo del brief, alla lettera, dopo `selftest.py` e prima di `build.py`; la ragione della forma nel commento; il passo nell'intestazione, al suo posto |
| `tools/README.md` | la riga di `check_art.sh` |
| `tools/art/README.md` | i due comandi, che cosa cerca e come esce, le sue prove |

L'elenco è quello di `docs/memoria/regole.md`: 21 alternative, ancora in ROT13, una per riga. L'ho confrontato con la pagina con uno script: uguale, nello stesso ordine.

**Le scelte che il brief lasciava aperte:**

- **Uscita con un nome e un percorso che manca insieme: 1.** Le righe trovate escono su stdout e il percorso che manca su stderr; 2 vale solo se non è stato trovato nessun nome. È scritto nella docstring.
- **Anche i nomi delle cartelle**, non solo dei file: esce la cartella in cui stanno. Altrimenti `file:riga` avrebbe stampato il nome di una cartella nel registro pubblico.
- **Un nome dentro un percorso stampato diventa `***`.** Serve anche qui: con percorsi assoluti di questa macchina lo script stamperebbe un nome. Così la sua uscita si può copiare in un rapporto.
- **Di un file binario si guarda il nome**, non il contenuto.
- `--selftest` insieme a dei percorsi fa prima le prove e poi la ricerca. Senza argomenti esce con 2.

## TDD

**Rosso** (`01-rosso-prova-senza-script.txt`): la prova c'era già, la ricerca restituiva sempre 0.

```
$ python3 -I tools/art/names.py --selftest
FAIL names: alternativa 1, minuscola: attese uscita 1, righe ['testo.txt:2'], 0 di errore
…
FAIL names: una cartella vuota: attese uscita 2, righe [], 1 di errore
uscita 1
```

46 casi su 47, come atteso: il solo che passa è il file pulito, perché una ricerca che non trova niente non lo può sbagliare. Quel caso l'ho visto rosso con un difetto apposta (sotto, numeri 4, 5 e 6).

**Verde** (`02-verde-primo-giro.txt`, poi a ogni passo): `OK names: 47 casi`, uscita 0. Anche con Python 3.11 e 3.12, quello della CI (`10-versioni-di-python.txt`), e con `LC_ALL=C`.

**Ogni regola vista rossa** (`03-difetti-nella-ricerca.txt`, rifatta sulla versione del commit; lo script è `difetti.py`): 18 difetti, uno alla volta, in copie fuori dal repository; 18 visti. Fra gli altri: le maiuscole contano (cadono le 21 maiuscole), la riga contata da 0, il file Latin-1 saltato in silenzio come fa `grep -I`, di un file si stampa il percorso intero, si stampa il testo della riga, una cartella assente o vuota passa per pulita, un percorso che manca nasconde il nome trovato. In nessuna delle 18 uscite compare un nome: di un caso fallito la prova dice che cosa doveva uscire, non che cosa è uscito.

I casi restano i 47 del brief. Dentro gli ultimi cinque ho messo ricerche in più, senza cambiare il conto, per le regole che il brief chiede e che nessun caso toccava: il binario, la cartella che si salta, il nome di una cartella, il file che non si legge, il nome accanto a un percorso che manca.

**Step 4, il rosso in `check_art.sh`** (`06-rosso-check_art.txt`): un commento con un nome alla riga 38 di `tools/art/swing.py`.

```
$ bash tools/check_art.sh
OK names: 47 casi
tools/art/swing.py:38
FAIL: un nome dell'elenco (file e riga sopra), o il controllo non ha potuto leggere
uscita 1
```

Il nome non è nell'uscita (controllato con lo script stesso). Tolto il commento, `git diff` su quel file è vuoto. Dopo quella corsa sono cambiati solo la prova e i testi, non la ricerca.

**Prove in più, su dati veri:**

- `04-names-contro-grep.txt` (script `contro_grep.py`): su tutto il checkout `names.py` e il `grep` di `regole.md` trovano le stesse 330 righe, e `find` gli stessi 5 nomi di file e cartelle. I file della tabella di RS§4.2 ci sono tutti, con le stesse righe; in `README.md` due sono più in giù di 2, perché il file è cambiato dopo.
- `09-le-quattro-cartelle.txt`: un file provvisorio con un nome in ognuna delle quattro cartelle del passo, una alla volta: uscita 1 ogni volta. Con una cartella scritta sbagliata: uscita 2.
- `05-file-illeggibili.txt`: un file e una cartella con permessi 000, senza il privilegio di root di scavalcarli: uscita 2. Un giro di collegamenti finisce, con un errore.

## Comandi di fine task

Con `nice -n 19`, uno alla volta (`07-verde-check_art.txt`, `08-comandi-di-fine-task.txt`):

| Comando | Uscita |
|---|---|
| `bash tools/check_art.sh` (sui file del commit) | `OK names: 47 casi`, `OK art` |
| `bash tools/check_sources.sh` | `OK sources` |
| `bash tools/check_data.sh` | `OK data` |
| `bash tools/client/arm_measure.sh --selftest` | `OK arm_measure` |
| `bash tools/client/client_shot.sh --selftest` | `OK passi` |
| `bash tools/client/measure_lib.sh --selftest` | `OK measure_lib` |
| `git diff --stat 6f5b1f0 -- src` | vuoto |

`check_art.sh` l'ho rifatto sui file finali; gli altri cinque li ho lanciati prima dell'ultimo ritocco, che riguarda solo la prova di `names.py` e un README: nessuno dei due è letto da quei comandi. `src/` non cambia, quindi niente Gradle: JUnit (502) e test in mondo (316) non li ho rilanciati, e restano quelli di prima.

Costo del passo: 0,04 s la prova, 0,3-0,4 s la ricerca (secondi di CPU).

## Autorevisione

- **Corretto**: la prova dava ai file il nome della prima parola dell'elenco. Se un giorno l'elenco venisse riordinato e per primo ci fosse un pezzo di percorso, avrebbe scritto e cercato fuori dalla sua cartella temporanea. Ora prende la prima parola senza barra, e si ferma con un messaggio se da un'alternativa nuova non sa ricavare una parola. Provato con l'elenco riordinato, guardando con `strace` dove scrive.
- **Corretto**: due ricerche dello stesso caso con la stessa attesa davano lo stesso messaggio; ora sono numerate.
- **Corretto**: i testi promettevano "nessun nome di terzi"; lo script vede solo quelli dell'elenco, e ora lo dicono.
- Righe entro 120 nei file toccati, tranne quelle che c'erano già.

## Da sapere

1. **`check_art.sh` stampa una riga in più**, `OK names: 47 casi`, prima di `OK art`: il passo del brief non nasconde l'uscita della prova. "Nessuna riga dal controllo dei nomi" l'ho letto come nessun `file:riga`.
2. **L'elenco sta in due posti** finché `docs/memoria/regole.md` non chiama lo script, che è di chi coordina. Il comando è `python3 -I tools/art/names.py docs/memoria`: oggi non stampa nulla ed esce con 0.
3. **Il grafo** non conosce ancora `tools/art/names.py`: va aggiornato da chi coordina.
4. **RS§4.2 non è completa**, se un giorno si allarga il controllo a `docs/`: mancano `docs/audit/` (162 righe in un file, e il nome del file), `.gitignore` (righe 33 e 42) e `graphify-out/` (16 righe in 5 file). Per le quattro cartelle di oggi non cambia nulla.
5. Lo script è più lungo delle "circa 110 righe" di RS§4.3: 21 sono l'elenco, 22 la docstring, circa 50 la prova.
