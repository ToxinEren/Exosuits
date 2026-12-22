# Task 4u-a: le prove della prima unione — rapporto

Stato: **DONE_WITH_CONCERNS** (tutto verde; le preoccupazioni in fondo, "Da sapere per chi coordina").

- Ramo `m4p1-pesante`, BASE `d5665b891e665148d6ef50828209ed5ae13bf816`, albero pulito all'inizio. Commit: `0ffb0e6` (non spinto; vedi "Step 5").
- Le cartelle delle esecuzioni e le uscite intere stanno nel blocco appunti, mai nel repository: `<scratchpad>/4u-a/` (qui sotto `4u-a/`): cartelle `<sequenza>/<variante>`, uscite in `out/<sequenza>-<variante>.txt`, riepiloghi con uscita e durata di ogni esecuzione in `riepilogo-step1.txt`, `riepilogo-step1b.txt`, `riepilogo-step2.txt`; il server in `server/<variante>/` (`stato.txt`, `gradle-runServer.txt`, `latest.log`, `check_log.txt`). Gli script di servizio (fuori dal repository): `batch.sh` (le sequenze una alla volta, si ferma alla prima uscita diversa da 0 e non riusa una cartella), `server.sh` (il server dedicato), `summarize.sh`, `m3c_values.py`.
- Una sola esecuzione alla volta su tutta la durata (Gradle, client vero o server dedicato). Alla fine resta acceso un demone di Gradle inattivo, quello delle esecuzioni.
- Nessun file di codice, soglia, riquadro o sequenza cambiato; `graphify-out/` non toccato (nessun codice cambiato; i titoli del README non cambiano).

## Step 1: `m4p1_shots.sh` sulle quattro varianti

Comando: `EXO_ACCEPT_EULA=true bash tools/client/m4p1_shots.sh <variante> <cartella>`, cartelle `4u-a/m4p1/<variante>`. Durata: dall'inizio alla fine dello script (fra parentesi i secondi di `client_shot.sh`).

**Un'interruzione della macchina, non della mod.** Alle 00:40 UTC la macchina si è riavviata (uptime 0 minuti dopo), mentre girava `m4p1` su 1.20.1-forge, al secondo 104 dell'esecuzione (subito dopo il `tp` dell'osservatore della cella: ultimo comando riuscito `execute if entity @e[type=redstone_exoframes:heavy_exoframe,x=0.5,y=-60,z=30.5,distance=..0.2]`). Nessun controllo era fallito: l'uscita si ferma a metà, senza riga `ERRORE:`. La cartella interrotta resta com'è (`4u-a/m4p1/1.20.1-forge`, uscita in `out/m4p1-1.20.1-forge.txt`); la variante è stata rifatta da capo in `4u-a/m4p1/1.20.1-forge-2`.

| Variante | Uscita | Riga finale | Durata | `log-check.txt` |
|---|---|---|---|---|
| 1.21.1-neoforge | 0 | `OK 1.21.1-neoforge: scatti in .../4u-a/m4p1/1.21.1-neoforge` | 162 s (157 s) | vuoto (0 byte) |
| 1.20.1-forge | — | interrotta dal riavvio della macchina al secondo 104 (sopra) | — | — |
| 1.20.1-forge, rifatta | 0 | `OK 1.20.1-forge: scatti in .../4u-a/m4p1/1.20.1-forge-2` | 208 s (202 s; la prima esecuzione dopo il riavvio, con i demoni di Gradle freddi) | vuoto (0 byte) |
| 1.20.1-fabric | 0 | `OK 1.20.1-fabric: scatti in .../4u-a/m4p1/1.20.1-fabric` | 160 s (154 s) | vuoto (0 byte) |
| 1.21.1-fabric | 0 | `OK 1.21.1-fabric: scatti in .../4u-a/m4p1/1.21.1-fabric` | 159 s (155 s) | vuoto (0 byte) |

Ogni `execute` è riuscito su tutte e quattro (con un comando rifiutato `client_shot.sh` esce con 1 e scrive `ERRORE:`; nessuna riga `ERRORE:` nelle quattro uscite). Su 1.20.1-fabric il client è partito con la configurazione dei mixin solo di Fabric senza errori nel log. `log-check.txt` vuoto vuol dire anche che il modello dell'oggetto `heavy_exoframe`, caricato all'avvio, c'è (un modello mancante darebbe un avviso con l'id).

I valori dei quattro controlli (le righe `ok` intere):

- **1.21.1-neoforge**
  - `ok sagoma: piazzato-pesante pixel=26430 riquadro=154x226+403+120; piazzato-oggi pixel=12762 riquadro=118x141+421+204; altezze 226 e 141, rapporto 1.60; righe in fondo 345 e 344`
  - `ok indossato: indossato-pesante magenta=20238 riquadro=274x303+343+220; indossato-oggi magenta=20326 riquadro=290x231+335+221; altezze 303 e 231, rapporto 1.31; righe in cima e in fondo del pesante 220 e 522`
  - `ok cella: cella-buio luci=600 riquadro=50x12+455+229; cella-giorno luci=600 riquadro=50x12+455+229`
  - `ok mosso: righe "moved wrongly" in server.log 0`
- **1.20.1-forge** (la cartella `-2`)
  - `ok sagoma: piazzato-pesante pixel=26426 riquadro=154x226+403+120; piazzato-oggi pixel=12762 riquadro=118x141+421+204; altezze 226 e 141, rapporto 1.60; righe in fondo 345 e 344`
  - `ok indossato: indossato-pesante magenta=20361 riquadro=274x303+343+220; indossato-oggi magenta=20386 riquadro=290x231+335+221; altezze 303 e 231, rapporto 1.31; righe in cima e in fondo del pesante 220 e 522`
  - `ok cella: cella-buio luci=600 riquadro=50x12+455+229; cella-giorno luci=600 riquadro=50x12+455+229`
  - `ok mosso: righe "moved wrongly" in server.log 0`
- **1.20.1-fabric**
  - `ok sagoma: piazzato-pesante pixel=26426 riquadro=154x226+403+120; piazzato-oggi pixel=12762 riquadro=118x141+421+204; altezze 226 e 141, rapporto 1.60; righe in fondo 345 e 344`
  - `ok indossato: indossato-pesante magenta=20361 riquadro=274x303+343+220; indossato-oggi magenta=20612 riquadro=290x231+335+221; altezze 303 e 231, rapporto 1.31; righe in cima e in fondo del pesante 220 e 522`
  - `ok cella: cella-buio luci=600 riquadro=50x12+455+229; cella-giorno luci=601 riquadro=218x158+455+229`
  - `ok mosso: righe "moved wrongly" in server.log 0`
- **1.21.1-fabric**
  - `ok sagoma: piazzato-pesante pixel=26430 riquadro=154x226+403+120; piazzato-oggi pixel=12762 riquadro=118x141+421+204; altezze 226 e 141, rapporto 1.60; righe in fondo 345 e 344`
  - `ok indossato: indossato-pesante magenta=20232 riquadro=284x303+333+220; indossato-oggi magenta=20656 riquadro=289x231+336+221; altezze 303 e 231, rapporto 1.31; righe in cima e in fondo del pesante 220 e 522`
  - `ok cella: cella-buio luci=600 riquadro=50x12+455+229; cella-giorno luci=600 riquadro=50x12+455+229`
  - `ok mosso: righe "moved wrongly" in server.log 0`

Confronto con il README (paragrafo di `m4p1_shots.sh`) e con la testa dello script:

- `sagoma`: uguale al README sulle quattro varianti (riquadro `154x226+403+120`, 26430 pixel sulle due 1.21.1 e 26426 sulle due 1.20.1, altezze 226 e 141, rapporto 1,60, righe in fondo 345 e 344).
- `cella`: uguale al README (600 al buio sulle quattro, nel riquadro `50x12+455+229`; di giorno 600, e 601 su 1.20.1-fabric con il pixel del bordo della mano, per cui il riquadro di giorno lì è `218x158+455+229`).
- `mosso`: 0 sulle quattro, come nel README.
- `indossato`: altezze 303 e 231, rapporto 1,31, righe in cima e in fondo 220 e 522 sulle quattro, come nel README. **Diverso**: su 1.21.1-fabric il riquadro del magenta del pesante è `284x303+333+220`, non `274x303+343+220` (il README lo diceva "uguale sulle quattro varianti"): 10 pixel più largo a sinistra per un solo pixel magenta in (333, 319), al bordo esterno del braccio sinistro della tuta (misurato con `arm_measure.sh magenta <scatto> 20x303+323+220`: 1 pixel su 1.21.1-fabric, 0 sulle altre tre). Ingrandito (`4u-a/zoom/left-compare.png`), il braccio sinistro ha sulla spalla un angolo un po' diverso da quello di 1.21.1-neoforge (le braccia oscillano, design exoframe pesante §10.3); il controllo non guarda la larghezza e passa. Il README è corretto per questo (Step 5). I conti del magenta del pesante (20238, 20361, 20361, 20232) sono diversi da quelli della testa dello script (20321 su 1.21.1-neoforge; "da 20238 a 20361" sulle altre, e "lo stesso riquadro sulle altre tre varianti"): 20232 sta 6 pixel sotto quell'intervallo. La testa dello script non cambia in questo task (nessuno script cambia); il README non dà quei conti.
- Durate: il README dice 161, 166, 159 e 153 s (1.21.1-neoforge, 1.20.1-forge, 1.20.1-fabric, 1.21.1-fabric); qui 162, 208 (a freddo, dopo il riavvio), 160 e 159 s.

## Step 2: le dieci sequenze di oggi

Comando: `EXO_ACCEPT_EULA=true bash tools/client/<nome>_shots.sh <variante> <cartella>`, cartelle `4u-a/<nome>/<variante>`, una esecuzione alla volta, nell'ordine delle varianti dello Step 1 e, per variante, `m3a`, `m3b`, `m3c`, `m3c_rules`, `m3c2`, `m3d`, `m4a`, `m4b`, `m4c`, `m4d`. Riepilogo con uscite e durate: `4u-a/riepilogo-step2.txt` (finisce con `ALL DONE 03:11:29`); uscite intere: `4u-a/out/<nome>-<variante>.txt`. **40 esecuzioni su 40 con uscita 0**; gli 80 `log-check.txt` delle loro cartelle (8 in ogni `m3a`, 2 in ogni `m3d`, 3 in ogni `m4c`, 1 nelle altre) sono tutti vuoti. `m3a_shots.sh` non scrive una riga `OK <variante>`: passa con l'uscita 0 e otto righe `OK   <scatto>` sotto `=== riepilogo <variante>`; le altre nove scrivono `OK <variante>: scatti in <cartella>`. Nessuna sequenza si è fermata, quindi nessun caso "innocuo" del README da invocare.

| Sequenza | 1.21.1-neoforge | 1.20.1-forge | 1.20.1-fabric | 1.21.1-fabric |
|---|---|---|---|---|
| m3a (8 × `OK   <scatto>`) | 0, 515 s | 0, 550 s | 0, 502 s | 0, 493 s |
| m3b | 0, `OK`, 120 s | 0, `OK`, 130 s | 0, `OK`, 120 s | 0, `OK`, 122 s |
| m3c | 0, `OK`, 113 s | 0, `OK`, 119 s | 0, `OK`, 113 s | 0, `OK`, 111 s |
| m3c_rules | 0, `OK`, 90 s | 0, `OK`, 95 s | 0, `OK`, 89 s | 0, `OK`, 87 s |
| m3c2 | 0, `OK`, 80 s | 0, `OK`, 88 s | 0, `OK`, 80 s | 0, `OK`, 80 s |
| m3d | 0, `OK`, 206 s | 0, `OK`, 228 s | 0, `OK`, 198 s | 0, `OK`, 206 s |
| m4a | 0, `OK`, 150 s | 0, `OK`, 165 s | 0, `OK`, 152 s | 0, `OK`, 154 s |
| m4b | 0, `OK`, 177 s | 0, `OK`, 187 s | 0, `OK`, 177 s | 0, `OK`, 182 s |
| m4c | 0, `OK`, 384 s | 0, `OK`, 411 s | 0, `OK`, 379 s | 0, `OK`, 373 s |
| m4d | 0, `OK`, 240 s | 0, `OK`, 248 s | 0, `OK`, 237 s | 0, `OK`, 238 s |

(Ogni cella: uscita, riga finale, durata. La riga `OK` intera è `OK <variante>: scatti in <scratchpad>/4u-a/<sequenza>/<variante>`.) Le durate stanno nei "circa" del README.

Le misure stampate (`m3d`, `m4a`, `m4b`, `m4c`, `m4d`), confrontate con i valori "misurati" del README del client; `m3b`, `m3c`, `m3c_rules` e `m3c2` controllano sul server e non stampano misure (per `m3c` e `m3c2` le ho lette da `rcon.log`, sotto):

- 1.21.1-neoforge: `m3d`, `m4a`, `m4b`, `m4c` uguali al README in ogni numero e riquadro stampato; `m4d` uguale salvo le luci del telaio nudo, 448 (il README: 450 su questa variante, "da 445 a 452" da una corsa all'altra).
- 1.20.1-forge: `m3d` uguale (l'anteprima dell'inventario larga 166, "fra 166 e 176 su 1.20.1"); `m4a` uguale (la rotazione 24503, il valore del README per 1.20.1); `m4b` uguale (`kit-telaio` 125243 e `kit-tuta` 67487, i valori del README per 1.20.1-forge, con 714 nel primo posto, 58278 nella mano e gli angoli 1397, 1347 e 3339, nei margini che il README dà); `m4d` uguale salvo il telaio nudo, 449 (il README: 451 su questa variante, "da 445 a 452"), e la notte 2756 nel riquadro `152x125+404+310`, come nel README; **`m4c` diverso nella vignetta** (sotto, punto 4).
- 1.20.1-fabric: `m3d` uguale (l'anteprima dell'inventario larga 170, "fra 166 e 176 su 1.20.1"); `m4a` uguale a 1.20.1-forge; `m4b` uguale (`kit-telaio` 125265 e `kit-tuta` 67412, i valori del README per 1.20.1-fabric, la mano 58203); `m4c` uguale a 1.21.1-neoforge in ogni riga (la vignetta compresa: 3916, 3916, 326, 1961, 10119); **`m4d` diverso di qualche pixel** (sotto, punto 5).
- 1.21.1-fabric: `m3d` uguale a 1.21.1-neoforge (terza persona larga 318, inventario 98); `m4a` uguale a 1.21.1-neoforge; `m4b` uguale (`kit-telaio` 125266 e `kit-tuta` 67409, i valori del README per 1.21.1-fabric, la mano 58204); `m4c` uguale salvo `barra-bassa` 1992, il valore "con l'avviso spento" che il README dà proprio per 1.21.1-fabric; **`m4d` con la notte di 1.20.1** (sotto, punto 5).

## Step 3: il server dedicato

Una variante alla volta, con `4u-a/server.sh <variante>`: `eula=true` in `versions/<v>/run/eula.txt` (la cartella `run/` non c'era: creata, ignorata da git); `rm -rf versions/<v>/run/world` prima dell'avvio (il mondo non c'era); nessun file di config (la cartella `config/` non c'era: i predefiniti); `./gradlew --console=plain :<v>:runServer` fino a `Done (`, poi `stop` sullo standard input (`RunGameTask` di Loom passa `System.in` al gioco); letti dopo l'uscita di Gradle. Lo `stop` è arrivato ogni volta: nel log "Stopping the server", il salvataggio dei mondi, `BUILD SUCCESSFUL`, Gradle uscito con 0.

| Variante | `Done (` | Gradle | `check_log.py client --variant <v> .../latest.log` | `grep -c 'InvalidInjectionException\|Mixin apply'` | in più: `check_log.py` sull'uscita della console | in più: righe WARN/ERROR di `latest.log` che nominano la mod |
|---|---|---|---|---|---|---|
| 1.21.1-neoforge | `Done (6.771s)!`, 20 s dall'avvio | 0, 25 s | nessuna riga, uscita 0 | 0 | nessuna riga, uscita 0 | 0 |
| 1.20.1-forge | `Done (22.859s)!`, 38 s | 0, 45 s | nessuna riga, uscita 0 | 0 | nessuna riga, uscita 0 | 0 |
| 1.20.1-fabric | `Done (22.857s)!`, 34 s | 0, 41 s | nessuna riga, uscita 0 | 0 | nessuna riga, uscita 0 | 2: le due ammesse, `No data fixer registered for exoframe` e `... for heavy_exoframe` |
| 1.21.1-fabric | `Done (8.264s)!`, 20 s | 0, 25 s | nessuna riga, uscita 0 | 0 | nessuna riga, uscita 0 | 2: le stesse due |

La mod è caricata nei quattro server ("Redstone Exoframes init" nel log). Su 1.20.1-forge nessuna riga "Object did not get ID it asked for" (il mondo era nuovo). Le due colonne "in più" non sono del brief: le ho aggiunte per la ragione del punto 1 di "Da sapere per chi coordina".

## Step 4: gli scatti di riferimento

Gli otto file in `docs/test-in-gioco/m4p1-screenshot/`, fatti con il comando del brief (`convert <cartella>/<scatto>.png -strip -define png:exclude-chunks=date,time docs/test-in-gioco/m4p1-screenshot/<variante>-<scatto>.png`) dalle cartelle dello Step 1: `4u-a/m4p1/1.20.1-forge-2` (la forge rifatta) e `4u-a/m4p1/1.21.1-neoforge`. Il controllo dei chunk del brief non stampa nulla (uscita 0); ogni copia è uguale al pixel alla sorgente (`compare -metric AE`: 0 su tutte e otto); tutte 960x540.

Guardati uno per uno (le sorgenti, uguali al pixel alle copie); nessuna riga di chat in nessuno:

- `1.21.1-neoforge-piazzato-pesante.png`: da S, il pesante piazzato in F, intero e grigio (l'elmo piccolo in cima, il busto con la piastra del petto marrone dei pezzi Rottame e le piastre scure ai lati, le braccia grigie, le gambe con le piastre scure), sull'erba, senza strisce di facce complanari; interfaccia nascosta.
- `1.21.1-neoforge-piazzato-oggi.png`: lo stesso posto con il telaio di oggi, Rottame con la sua grafica, molto più basso (cima a riga 204 contro 120) sugli stessi piedi (riga in fondo 344 contro 345); la spia rossa sul petto; interfaccia nascosta.
- `1.21.1-neoforge-indossato-pesante.png`: il pesante indossato e dipinto, da dietro con l'inclinazione 36: telaio grigio intero, pezzi magenta (elmo, le fasce delle braccia, le gambe), la fessura della cella sulla schiena, i piedi dentro lo scatto (riga in fondo 522); interfaccia nascosta.
- `1.21.1-neoforge-cella-buio.png`: nella scatola di pietra chiusa, il pesante piazzato da dietro: accesa solo la cella rossa al centro della schiena (`50x12+455+229`), sopra il mirino; il corpo appena visibile; barra degli oggetti, mirino e mano vuota visibili, come vuole la sequenza.
- `1.20.1-forge-piazzato-pesante.png`: la stessa scena di 1.21.1-neoforge, il pesante intero e grigio in F visto da S, stesso riquadro (`154x226+403+120`), nessuna striscia; sull'orizzonte, ai due lati, puntini marroni e violacei dell'orizzonte di 1.20.1, che ci sono anche nello scatto `vuoto` della stessa cartella (sfondo, fuori dalla differenza che misura i telai); interfaccia nascosta.
- `1.20.1-forge-piazzato-oggi.png`: il telaio di oggi nello stesso posto, più basso, sugli stessi piedi (righe in fondo 344 e 345), con la spia rossa sul petto; gli stessi puntini dell'orizzonte di 1.20.1; interfaccia nascosta.
- `1.20.1-forge-indossato-pesante.png`: il pesante indossato e dipinto da dietro, come su 1.21.1-neoforge: telaio grigio intero, pezzi magenta, la fessura della cella, i piedi dentro lo scatto (riga 522); interfaccia nascosta.
- `1.20.1-forge-cella-buio.png`: nella scatola buia, la sola cella rossa accesa al centro della schiena, sopra il mirino (`50x12+455+229`), con barra degli oggetti, mirino e mano vuota; uguale a vista a quella di 1.21.1-neoforge.

## Valori diversi da quelli dei README

Nessun controllo è fallito; questi sono i valori misurati che non coincidono con quelli scritti nel README del client (`tools/client/README.md`) o nella testa di `m4p1_shots.sh`. Le soglie e i riquadri non sono cambiati.

1. **`m4p1`, `indossato`, il riquadro del magenta del pesante su 1.21.1-fabric**: `284x303+333+220` contro `274x303+343+220` "uguale sulle quattro varianti" del README; la cima e il fondo (220 e 522) e le altezze sono quelle del README, la larghezza cambia per un pixel del braccio sinistro (Step 1). Corretto nel README (Step 5). I conti del magenta del pesante (20238, 20361, 20361, 20232) sono diversi da quelli della testa dello script (20321 su 1.21.1-neoforge; "da 20238 a 20361" sulle altre), e 20232 è fuori di 6 pixel; la testa dello script dice anche "lo stesso riquadro sulle altre tre varianti": non cambiata (niente script in questo task).
2. **`m3c`** (letti da `rcon.log`, `data get entity Exo Pos`; la sequenza non li stampa e controlla con le soglie del README):

   | Variante | avanti (README 7,0-7,2) | sponda X (27,70-27,97) | scalino Z (5,76-5,88) | corsa a 999 RE (7,04-7,22) | a 5000 RE (9,15-9,38) |
   |---|---|---|---|---|---|
   | 1.21.1-neoforge | 7,219 | 27,884 | **5,967** | 7,219 | **9,493** |
   | 1.20.1-forge | 7,090 | 27,700 | 5,884 | 7,119 | 9,384 |
   | 1.20.1-fabric | **7,302** | 27,884 | **5,967** | 7,219 | 9,384 |
   | 1.21.1-fabric | **7,302** | 27,967 | 5,884 | 7,219 | 9,384 |

   In grassetto i valori fuori dagli intervalli "misurati" del README (tutti dentro le soglie; gli altri passi, affondare, Spazio sul fondo, canale e corrente, fermi al centesimo). La velocità a terra è quella di prima (7,219 in 2 s, dentro l'intervallo della corsa a 999 RE; senza il fattore 0,85 sarebbe circa 8,5); gli scarti stanno sotto il cammino di un tick (circa 0,18 blocchi camminando, 0,24 correndo) e cambiano da variante a variante senza un verso, quindi li leggo come un tick in più o in meno di tasto tenuto, non come un cambio della tuta.
3. **`m3c2`**, la carica letta due volte dal caricatore (README "3 117-3 120 e 3 320-3 322 RE"): 3115 e 3317 su 1.21.1-neoforge, 3117 e 3320 su 1.20.1-forge, 3115 e 3320 su 1.20.1-fabric e su 1.21.1-fabric; 2 o 3 RE sotto sono un tick di carica (50 RE al secondo, 2,5 per tick). Il controllo (la seconda maggiore della prima) passa.
4. **`m4c`, `vignetta`, su 1.20.1-forge**: angoli 3804 (riquadro `92x50+0+0`), 3818 (`92x52+868+0`), 328, 1866 (`74x42+886+498`) e 9816 nello schermo intero, contro i valori del README per questa variante (3914-3916, 328, 1937-1961, 10095); soglia 160, il controllo passa. Lo scatto `pieno` è uguale entro il 4 % al riferimento `docs/test-in-gioco/m4c-screenshot/1.20.1-forge-pieno.png` (0 pixel oltre la soglia; 16259 pixel diversi di meno del 4 %, quasi tutti nel cielo); cambia lo scatto `senza-vignetta`, il cui cielo nell'angolo in alto a sinistra è in media 0,2/255 più scuro di quello di 1.21.1-neoforge, e così una parte dei pixel della vignetta, al bordo della soglia del 4 %, non conta più. Il cielo cambia di frazioni di livello da un'esecuzione all'altra anche su 1.21.1-neoforge (12139 pixel diversi di meno del 4 % nelle prime 200 righe di `pieno` contro il suo riferimento), dove questa volta gli angoli sono venuti uguali al pixel. Le altre tre varianti danno i valori del README.
5. **`m4d`**, qualche pixel: le luci del telaio nudo 448 (1.21.1-neoforge, README 450), 449 (1.20.1-forge, README 451), 447 (1.20.1-fabric, README 449), 450 (1.21.1-fabric, README 446), tutte dentro il "da 445 a 452" che il README dà da una corsa all'altra; su 1.20.1-fabric `stati` 161 contro "160 sulle quattro varianti" e `notte` 2765 contro 2756 (stesso riquadro `152x125+404+310`): la differenza con lo stesso scatto di 1.20.1-forge sono puntini sparsi di un pixel sui bordi della tuta, nessuna luce spenta o spostata; su 1.21.1-fabric `notte` 2756 nel riquadro `152x125+404+310`, cioè il valore e il riquadro che il README dà per le due 1.20.1, contro 2745 in `153x125+403+310` per le due 1.21.1.
6. **Durate**: dentro i "circa" del README, salvo `m4p1` su 1.20.1-forge (208 s contro 166 s), la prima esecuzione dopo il riavvio della macchina.

Il README cambia solo per il punto 1 (lo Step 5 lo chiede per i valori dello Step 1); i punti 2-5 riguardano i paragrafi di altre sequenze e restano qui.

## Step 5: il commit

`tools/client/README.md`, paragrafo di `m4p1_shots.sh`, due frasi rese false dal punto 1:

- nella riga `indossato` della tabella: "(`274x303+343+220`, uguale sulle quattro varianti; la larghezza no, perché le braccia oscillano, design exoframe pesante §10.3)" diventa "(`274x303+343+220`; la cima e il fondo uguali sulle quattro varianti, la larghezza no, perché le braccia oscillano, design exoframe pesante §10.3: su 1.21.1-fabric una volta `284x303+333+220`, per un pixel del braccio sinistro in (333, 319))";
- "Le misure sono uguali sulle quattro varianti, salvo qualche pixel nei conti (la sagoma, il magenta delle tute, la mano di giorno su 1.20.1-fabric)" prende in coda "e la larghezza del riquadro del pesante indossato, che segue le braccia".

Commit (non spinto): `git add docs/test-in-gioco/m4p1-screenshot tools/client/README.md`, messaggio del brief con le righe di attribuzione dell'ambiente: **`0ffb0e6` docs: gli scatti di riferimento della prima metà del pesante, dalle prove sulle quattro varianti** (genitore `d5665b8`, firmato dall'ambiente; `git show --stat`: gli otto PNG e `tools/client/README.md`, 2 righe cambiate; albero pulito dopo il commit; il ramo è un commit avanti a `origin/m4p1-pesante`).

**I comandi di fine task dei Global Constraints non li ho rifatti** (le quattro build con `collectJar`, il conto dei JUnit, `check_sources`, `check_jars`, `check_data`, `check_art`, i due `--selftest`, `run_gametests.sh`): lo Step 5 del brief chiede solo il commit, e il commit cambia otto PNG in `docs/` e due frasi del README del client, che nessuno di quei controlli legge (nessuno script `tools/check_*.sh` né `run_gametests.sh` nomina `test-in-gioco` o gli scatti). I conti di partenza, 462 JUnit e 295 test in mondo per variante, sono quelli del brief: non li ho verificati in questo task.

## Da sapere per chi coordina

1. **`check_log.py` non vede le righe con la data dei log di Forge e NeoForge.** `latest.log` di Forge e NeoForge scrive quasi tutte le righe nella forma `[18Dec2026 03:11:57.456] [thread/LIVELLO] [logger/]: ...` (solo le prime 22-27 righe, prima che il caricatore cambi la configurazione del log, sono nella forma `[03:11:49] ...`); la regola `HEAD` di `tools/check_log.py` vuole `^\[[0-9:.]+\]`, quindi quelle righe sono "senza livello" e passano solo dai controlli che valgono a ogni livello (`com.toxineren`, `InvalidInjectionException`, `MixinApplyError`, `Mixin apply ... failed`). Provato su una copia del `latest.log` del server di 1.21.1-neoforge con una riga in più, `[18Dec2026 03:12:01.000] [Server thread/WARN] [Redstone Exoframes/]: Test warning that names the mod`: `check_log.py` non stampa nulla ed esce con 0; la stessa riga nella forma `[03:12:01] ...` è presa (uscita 1) (`4u-a/logtest/`). Per questo il comando del server dedicato del piano (Task 9, Step 3, su `versions/<v>/run/logs/latest.log`) su Forge e NeoForge prova poco più dei mixin e delle tracce. Le esecuzioni del client non ne soffrono: `client_shot.sh` passa a `check_log.py` l'uscita della console di Gradle (`gradle-client.log`, `gradle-server.log`), tutta nella forma breve, e così `run_gametests.sh` (l'uscita di Gradle copiata con `tee` in `versions/<v>/build/gametest/server.log`). Qui ho aggiunto `check_log.py` sull'uscita della console di `runServer` e il conto diretto delle righe WARN/ERROR che nominano la mod nelle due forme: puliti su tutte e quattro. Non ho cambiato lo script (fuori dal task); la correzione (la data facoltativa nella regola, o il controllo sull'uscita della console) è da decidere.
2. La testa di `m4p1_shots.sh` dice ancora "lo stesso riquadro sulle altre tre varianti, con da 20238 a 20361 pixel" per `WORN_RECT`: su 1.21.1-fabric non è più vero (Step 1); il Task 9 riscrive quella testa.
3. I valori dei paragrafi di `m3c`, `m3c2`, `m4c` (vignetta su 1.20.1-forge) e `m4d` del README del client restano come sono (punti 2-5 di "Valori diversi"): il brief fa cambiare solo il paragrafo di `m4p1_shots.sh`.
4. Il riavvio della macchina a metà dello Step 1 (sopra): la forge di `m4p1` è stata rifatta; nessun'altra esecuzione interrotta.
