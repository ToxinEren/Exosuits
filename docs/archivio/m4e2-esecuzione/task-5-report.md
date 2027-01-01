# Task 5 — Gli ingressi filmati: rapporto

**Stato: finito. `m4e_shots.sh` intera passa sulle due varianti, 48 controlli su 48**, con i limiti di sotto di `ms` più bassi di
quelli del piano (sotto, "Dove mi scosto"). Clone `<scratchpad>/m4e2/cloni/film`, ramo `m4e2-film`, BASE
`3627c59`. Prove in `task-5-prove/`; corse, conti e copie di lavoro in `<scratchpad>/m4e2/t5/`.

| Commit | |
|---|---|
| `5aa87c1` | tools: la tuta che si apre, nei film di m4e_shots.sh |
| `428d272` | tools: film.py, la prova che un'uscita non si apre |
| `02c24b0` | tools: m4e_shots.sh, cento millisecondi per parte alla durata dell'apertura |
| `359ec8c` | docs: i film della tuta che si apre, che cosa guardano e che cosa li fa cadere |
| `c18be20` | tools: m4e_shots.sh, i tempi e le misure della sequenza intera |
| `5289395` | tools: film.py, le prove dell'apertura dicono quale parte non si muove |
| `58f9a59` | docs: i film di prima della tuta che si apre, riletti con la misura finale |

## L'esito

| | 1.21.1-neoforge | 1.20.1-forge | Atteso |
|---|---|---|---|
| **S7** ingressi, tutti e 14 | nessun vuoto, nessun altro | lo stesso | lo stesso |
| `ms`, oggi e pesante | 567-616, 534-584 | 533-617, 550-600 | 490-690, 470-670 |
| `largo`, oggi e pesante | 89-107, 63-77 | 89-107, 64-78 | tre quarti dello scatto a 100: 68-77, 50-57 |
| **S9** le mani | `vernice=0 giu=0` | lo stesso | 0, soglie della 4e-1 |
| **S10** `debug wear`, ritorno dal Nether | dal primo `dopo` tutti `dopo` | lo stesso | lo stesso |
| la sequenza intera | 637 s | 657 s | |

Con le prime corse intere e due di soli ingressi sono **124 ingressi giusti**, senza un fotogramma vuoto né un altro
(`step2-124-ingressi.txt`). Che cosa si vede, con la classe sopra ogni fotogramma: `ingresso-oggi.png`, `ingresso-pesante.png`,
`senza-ingresso.png`.

## Dove mi scosto dal piano, e perché

1. **I limiti di sotto di `ms` sono 490 e 470, non 540 e 520.** Quelli del piano bocciano il codice giusto: nella prima corsa intera
   `pesante/ingresso-1` durava 500 ms, e nell'ultima su forge un ingresso di oggi 533. Sarebbero cadute **due corse intere su
   quattro**. La tuta si può vedere la prima volta un tick intero dopo l'inizio del conto (50), e l'ultima volta con l'elmo su un
   disegno del gioco prima della fine (33), più i 17 di un fotogramma del film: cento in meno del calcolato, non 50. I limiti di
   sopra sono quelli del piano. Una corsa di 8 tick o di 18 resta fuori comunque. Una di 10 passerebbe in tre ingressi su dieci (37
   dei 124 misurati, accorciati di 100 ms: il 23 % di oggi, il 37 % del pesante), e quindi quasi mai in tutti e 14 quelli di una
   corsa; e quei numeri li confronta un JUnit.
2. **`largo` si misura dentro il film**, dal fotogramma più stretto con la tuta, e non dallo scatto a riposo. Le braccia ondeggiano di
   16-17 pixel in larghezza, e uno scatto le prende dove capita: nel pesante, che si allarga di 62, a seconda del momento un ingresso
   giusto sarebbe caduto [simulato: 6 su mille]. Lo scatto a 100 si confronta allo stesso modo, con il più stretto di `fermo`.
3. **`apre` chiede due cose in più**, perché non passi ciò che prima era rifiutato: i due lati in fuori di altrettanto (14 pixel), e la
   vernice di una tuta larga così. Aprendosi la tuta di oggi mostra un sesto di vernice in più: senza elmo ne avrebbe ancora quanta
   da chiusa. Nei 124 ingressi i lati differiscono al più di 8, e la vernice è almeno 0,988 dell'attesa.
4. **La cima si legge da 450 ms**, non da 400: nei 56 ingressi della 4e-1 la telecamera si ferma fra 350 e 450. La ragione è in testa
   a `film.py`. Per questo in S10 si vuole `ms` sotto 490 e non 0.

## Che cosa c'è

- **`film.py ingresso <film> <riferimento> <aperta> <centro>`**: la classe `apre`, una volta sola, dopo un `dopo`, mai nell'ultimo mezzo
  secondo; in fondo alla riga `apre`, `largo`, `ms`; un `dopo` vuole 95 centesimi della vernice (nei 124, almeno 0,979). Il `.csv` ha
  anche i millisecondi e la cima. Le uscite e le mani non cambiano.
- **`m4e_shots.sh`**: lo scatto `aperta` nelle due corporature, e poi la prova si toglie; S7 su ogni ingresso; `oggi/indossa` e
  `oggi/ritorno`. Il ritorno arriva rivolto a sud: per il client chi cambia dimensione è un giocatore nuovo, con il corpo a imbardata
  0, e verso nord sarebbe storto. La tuta si vede 200-400 ms dopo il viaggio, quindi un'apertura si vedrebbe.
- L'avanzo in testa a `measure_lib.sh`, e il README.

## Rosso e poi verde

**La misura**, `python3 -I tools/client/film.py --selftest`:

- rosso, con le prove nuove e le classi di prima (`step1-selftest-rosso.txt`): 15 casi su 133, per esempio `una tuta che si apre e si
  richiude`, atteso `altri=0 apre=6 largo=60 ms=550`, trovato `altri=6 apre=0`. Era atteso: un fotogramma aperto era `altro`;
- verde: `OK film`. Trenta difetti messi nel codice nuovo, 30 presi (`step1-difetti-selftest.txt`); due al primo giro non li prendeva
  nessuna prova, e ne ho aggiunte due.
- **Sui film della 4e-1** (`step1-film-della-4e1.txt`): 56 ingressi, 8 `fermo` e 48 uscite con gli stessi conti di prima, riga per
  riga. Gli ingressi hanno `apre=0`, `largo` 14-17, `ms=0` (uno 450): con S7 sono tutti rossi.
- **Montati con fotogrammi veri** (`step2-ingressi-montati.txt`): 17 ingressi sbagliati per corporatura e 5 `indossa`, e cadono tutti
  tranne uno, il pesante senza elmo finché è aperto: l'elmo ha 4 centesimi della vernice. È scritto fra ciò che i film non provano.

**La sequenza**, nel client vero su 1.21.1-neoforge, un difetto alla volta in una copia, con due giri (`step4-rosso-cinque-difetti.txt`):

| Difetto | Cade | Misura |
|---|---|---|
| la curva della B | tutti gli ingressi | `ms` 833-883 |
| l'orologio quattro tick prima | tutti gli ingressi, e `mani-ingresso` | 11-17 `altri`, `ms=0`; `vernice=38341` |
| `SuitLayer` che passa `REST` | `fermo`, perché `aperta` non lo è, e tutti gli ingressi | `apre=0`, `largo` 16-17, `ms=0` |
| `debug wear` che annuncia | `indossa` | 22 fotogrammi aperti dopo il primo `dopo`, `ms=583` |
| in più: chi non è entrato si apre al primo disegno | `ritorno` | 27 fotogrammi aperti |

Il quinto non era nel piano: dice che il film del ritorno non passa a vuoto, e che prende un difetto che `indossa` non vede. In quella
corsa cade anche il resto, perché `riferimento` è preso mentre la tuta si apre; contro gli scatti di una corsa giusta cade solo lui.

**Verde**: `bash tools/client/m4e_shots.sh <variante> <cartella>` da un clone pulito a `02c24b0`, e gli stessi film con i controlli
dell'ultimo commit, che da lì cambia solo prove, commenti e README (`step5-sequenza-intera-*.txt`, con anche la prima corsa rossa).

## Comandi di fine task

Su `58f9a59` (`step5-fine-task.txt`): `OK sources`, `OK data`, `OK art`, `OK arm_measure`, `OK passi`, `OK measure_lib`, `OK
suit_reference: 96 casi`, `OK film`. `src/` non cambia: è lo stesso albero che il Task 4 ha costruito e provato (`a218bfd`), quindi
restano **621** JUnit e **375** test in mondo per variante, e build, `check_jars.sh` e test in mondo non li ho rifatti.

## File cambiati

`tools/client/film.py`, `tools/client/m4e_shots.sh`, `tools/client/README.md`, e le righe di testa di `tools/client/measure_lib.sh`.

## Da sapere

1. **Le due varianti Fabric non le ho provate**: le prova il Task 7, con le stesse soglie.
2. Un ingresso giusto può ancora cadere se proprio lì un disegno del gioco dura più di un tick: la tuta compare già un po' aperta, ed è
   `altro`. In 124 non è successo; il `.csv` lo fa vedere, e si rifà la corsa. È scritto nel README.
3. Per il Task 8: il `README.md` della radice, riga 43, e `docs/test-in-gioco/m4e-animazioni.md:46` descrivono ancora la sequenza della
   4e-1 (trenta controlli, sei minuti). Il piano dice ancora 540 e 520.
4. Il grafo è indietro: in `film.py` `intact`, `ajar`, `may_open`, `course` e `timed`, in `m4e_shots.sh` `wider` e `appears_check`, e i
   capoversi del README.
5. I film delle due corse finali (2,8 GB) sono in `t5/intera/`, se servono alla revisione; poi si possono buttare.

## Correzioni, giro 1

Rilievi in `task-5-rilievi-1.md`. Nessun film nuovo; `film.py` non cambia; i Minori 3 e 4 della revisione non li ho toccati.

| Commit | |
|---|---|
| `dc42a95` | tools: m4e_shots.sh, chi compare gia' vestito non deve comparire nemmeno aperto |
| `5b7f040` | tools: m4e_shots.sh, la soglia dello scatto aperta e' la meta' del misurato |

**1. Chi compare già aperto e si richiude.** Era vero, e in tutti e due i film. Adesso `indossa` vuole `altri=0`, e tutti e due
`muove=0`: nessun fotogramma, nemmeno prima del primo `dopo`, con una tuta al suo posto che non è a riposo. Per `ritorno` il `.csv` lo
dice da sé, con le luci della schiena: nel Nether visto dall'alto e nella schermata di caricamento sono al più 56 in dieci film, contro
le 3258 della tuta; la soglia è la metà. Visto sui montaggi con fotogrammi veri, sulle due varianti (`giro1-montaggi.txt`):

| Montaggio | Con `58f9a59` | Adesso |
|---|---|---|
| compare aperta di quattro tick, o tutta, e si richiude | **passa**: `indossa` sulle due varianti, `ritorno` su forge | cade, `muove` 13-17 |
| compare con le braccia che si chiudono | **passa** dappertutto | cade, `muove` 4-5 |
| un telaio di fronte per quattro fotogrammi, prima di `indossa` | **passa** | cade per il solo `altri=0`, con `muove=0` |
| compare chiusa e si apre | cade | cade |
| compare con il solo elmo ancora su | passa | passa: scritto fra ciò che i film non provano, in testa allo script e nel README |
| la sequenza intera, con `indossa` e `ritorno` del primo caso | su forge **`OK`, 48 su 48** | 46 su 48, e cadono quei due soli |

Su neoforge `ritorno` cadeva già nel primo caso, ma per fortuna: lì la schermata di caricamento è `altro`, e `ms` conta da quella.

**2. Le due soglie** sono 50 e 30, la metà dei 100 e dei 75 misurati su 1.21.1-neoforge, arrotondata per difetto alla decina.

**3. La misura che non riesce.** Questo non si avverava: `verdict`, in `measure_lib.sh`, fa cadere ogni riga che dice
`misura-non-riuscita`. Provato con lo script di `58f9a59`, un film che non si legge e accanto il `.csv` di una misura riuscita: è già
`KO` (`giro1-montaggi.txt`). La condizione nuova adesso cade anche da sé, perché conta i `dopo` dalla riga della misura.

**Dieci tick.** Ho rifatto il conto: tre ingressi su dieci, non due su tre. Il numero del revisore viene da un difetto della mia prova:
`step2-124-ingressi.txt` chiamava `ms` un elenco che andava un fotogramma più in là della misura, e su quello sono davvero 79 su 124.
Ho corretto i nomi nel file, aggiunto il conto, e reso più precisa la frase qui sopra. Nei file committati quella frase non c'è.

**Comandi.** `M4E_SOLO_CONTROLLI=1 bash tools/client/m4e_shots.sh <variante> t5/intera/<variante>`, sui film delle due corse intere:
`OK 1.21.1-neoforge` e `OK 1.20.1-forge`, **48 su 48** (`giro1-corse-intere.txt`). Fine task su `5b7f040` a cartella pulita: gli otto
controlli `OK`, compreso `OK film` (`giro1-fine-task.txt`); `src/` non cambia, restano 621 e 375.
