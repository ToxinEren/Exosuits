# Task 8, `m4p2_shots.sh`: rapporto

Ramo `m4p2-banco`, base `9334e0c`. Prove citate: `task-8-prove/`. Cartelle delle esecuzioni:
`<scratchpad>/m4p2/t8/`.

Stato: FINITO, con la correzione 1 dopo la revisione (§7).

| Commit | Che cosa |
|---|---|
| `d123ae4` | `tools: una CLIENT_SHOT ereditata non cambia piu' il client delle sequenze` |
| `c6051d6` | `tools: la sequenza del pesante al banco e alla stazione nel client vero, e il clic da accovacciati` |
| `c681111` | `tools: la testata di m4p2_shots.sh dice la ragione giusta della vista piatta` (solo commenti) |
| `be96dd8` | `tools: m4p2_shots.sh rifiuta un'anteprima che i trascinamenti non hanno girato` (correzione 1, §7) |

`c6051d6` e' stato chiesto da chi coordina a lavoro in corso: il suo messaggio dice che cosa mancava allora (i controlli
di fine task e la rilettura). Sono fatti, qui sotto.

## 1. La correzione piccola (commit `d123ae4`)

Una `CLIENT_SHOT` rimasta nell'ambiente faceva girare un altro script al posto di `client_shot.sh` anche nelle sequenze
vere. Ora `measure_lib.sh` la toglie quando si carica, e la sua prova la imposta dopo il `source`.

- ROSSO, con il caso nuovo e senza la correzione (`client-shot-rosso.txt`):
  `FAIL: una CLIENT_SHOT ereditata non conta: client_shot.sh di here: uscita 0, attesa 0 / atteso: quello di here /
  trovato: uno.png` (e' girato il client finto). Atteso: il file non toccava la variabile.
- VERDE (`client-shot-verde.txt`): `OK measure_lib`, anche con `CLIENT_SHOT=/bin/false` nell'ambiente.
- I difetti messi apposta del Task 7, piu' questo ("una CLIENT_SHOT ereditata resta"): 53 su 53 visti
  (`client-shot-difetti.txt`).
- Su una sequenza vera, senza EULA accettata cosi' nulla parte (`client-shot-sequenza-vera.txt`): con la base
  `m4a_shots.sh` fa girare lo script finto; con la correzione gira `client_shot.sh`, che si ferma subito con 2.

## 2. Che cosa c'e' di nuovo (commit `c6051d6`)

- `client_shot.sh`: il passo `@click destro|sinistro [maiuscole]`. Con `maiuscole`: Maiusc sinistro giu', 0,5 s, il clic,
  0,2 s, Maiusc su; il tasto sta in `held_key`, quindi un'interruzione lo rilascia.
- `m4p2_shots.sh`: i passi 1-9 e i sei controlli delle sezioni comuni del piano, sullo scheletro di `measure_lib.sh`.
  Tredici scatti, un'esecuzione, `M4P2_SOLO_CONTROLLI=1` per i soli controlli.
- `tools/client/README.md`: "Uso", il passo nuovo, la voce della sequenza con la tabella dei controlli, le sei righe
  `EXO_SHOT_*`, gli errori, la durata, "Cosa non copre" (il clic da accovacciati ora ha un'esecuzione nel client vero), e
  una regola nuova degli scatti misurati (20 s fuori dalla scatola buia, §4 qui sotto).
- `tools/README.md` e la testata di `measure_lib.sh`: l'elenco delle sequenze.

Soglie, tutte misurate su 1.21.1-neoforge: `ICON_MIN` 450 (912), `ICON_DIFF_MIN` 380 (772), `PREVIEW_MIN` 3410 (6835 a 90
gradi, il piu' piccolo dei quattro), `PREVIEW_RECT` `146x216+615+77`, `SEL_MIN` 480 (972). `CELL_MIN` 300 e `CELL_RECT`
sono quelli di `m4p1_shots.sh` (qui 600 pixel in `50x12+455+229`).

## 3. Prove

**Il clic da accovacciati.** ROSSO (`click-rosso.txt`), i casi nuovi senza il passo: `FAIL` sui due giusti,
`"@click destro maiuscole": atteso uscita 0 e "OK passi: 1", avuto uscita 2: ERRORE: passo ... si scrive @click destro
oppure @click sinistro`, e lo stesso per `sinistro`. Atteso: la forma con `maiuscole` non esisteva. VERDE
(`click-verde.txt`): `OK passi`. Che cosa manda, con uno xdotool finto (`click-che-cosa-manda.txt`): `keydown Shift_L` a
0,00 s, `click 3` a 0,51, `keyup` a 0,71. Interrotto nel client vero con TERM a tasto premuto
(`interrotto.txt`): `tasto Shift_L rilasciato`, uscita 143, nessun processo rimasto.

**Le esecuzioni vere.**

| Variante | Esito | Durata |
|---|---|---|
| `1.21.1-neoforge`, soglie provvisorie | `KO` su `anteprima` (riquadro da misurare, atteso) e su `luci-giorno` (non atteso, §4) | 231 s circa |
| `1.21.1-neoforge`, soglie misurate | `OK`, sei controlli su sei; `M4P2_SOLO_CONTROLLI=1`: `OK ... (esecuzione saltata, solo i controlli)` | 240 s |
| `1.20.1-fabric`, soglie non toccate | `OK`, sei su sei, misure uguali al pixel | 237 s |
| `1.21.1-neoforge`, ancora | `OK`, sei su sei, misure uguali al pixel | 242 s |

`log-check.txt` vuoto in tutte. Le righe sono in `esecuzioni.txt`. Gli scatti di una esecuzione per variante li ho
guardati: il pesante intero nel ritaglio a ogni angolo, la cella scura e poi rossa di giorno e al buio, il pesante in
piedi sulla stazione, l'icona diversa da quella di oggi. In `scatti-1.21.1-neoforge/` ci sono quelli dell'ultima
esecuzione, uguali a quelli guardati: 0 pixel diversi in tutti e tredici (in fondo a `esecuzioni.txt`).

**I rossi**, sulla cartella dell'ultima esecuzione (`guasti.sh`, `guasti.txt`, con la riga `KO` di ognuno): 22 su 22
sul controllo giusto, e la cartella buona `OK` (con la correzione 1 sono 29 su 29, §7). Quelli della tabella del piano:

| Copia guastata | `KO` | Perche' |
|---|---|---|
| `icona-oggi` al posto di `icona-pesante` | `icona` | 0 pixel contro l'icona di oggi |
| `icona-vuota` al posto di `icona-pesante` | `icona` | 0 pixel contro il posto vuoto |
| `F800F8` in `SLOT1_RECT` (tutto il posto; a scacchi con il nero) | `icona` | 1024 e 512 magenta |
| `acceso-giorno` al posto di `spento-giorno` | `luci-giorno` | 600 luci nello scatto spento |
| `icona-vuota`, senza pesante, al posto di `spento-giorno` | `luci-giorno` | 0 luci, ma 147911 pixel diversi: lo vede il gemello |
| `spento-buio` al posto di `acceso-buio` | `luci-buio` | 0 pixel di differenza |
| `stazione-aperta` di `m4a_shots.sh` al posto di `anteprima-0` | `anteprima` e `scelta` | riquadro `167x198+604+96`; `scelta` e' una conseguenza: si confronta con `anteprima-0` |
| lo scatto a 32 al posto di `anteprima-90` (di fronte e di fianco) | `bordi` | strisce 368 0 90 90, e 220 0 0 0 |
| `anteprima-0` al posto di `anteprima-scelta` | `scelta` | 0 pixel nei pannelli |
| `scelta-torso` di `m4a_shots.sh` al posto di `anteprima-scelta` | `scelta` | 23031 pixel nel ritaglio |

In piu': la parte grigia al bordo (§4), il pesante spostato di 3 pixel, una cella che non riaccende, un'anteprima vuota,
magenta fuori dal ritaglio, e la texture della schermata che non si legge (`bordi` `KO`, strisce -1).

**L'elmo tolto dalla fascia di mezzo** (`senza-elmo.txt`), su `1.21.1-neoforge`: busto, un braccio e l'altro arrivano, e
al quarto clic `ERRORE: comando rifiutato o non riuscito: "execute store result score #conto exo_shot run clear Exo
redstone_exoframes:scrap_helmet 0"`, `No items were found on player Exo`, `FAIL ... client_shot.sh e' uscito con 1`. Il
difetto l'ho messo in una copia del repository e non nel checkout, perche' altri leggono `src` mentre lavoro: nel ramo
`src` non e' mai cambiato.

**I controlli "non c'e'" sul server** (`controlli-server.txt`), nel client vero su `1.21.1-neoforge` e `1.20.1-fabric`:
"nessuna cella nell'inventario" e "il pesante non e' piu' in P" riescono quando la cosa manca e fermano l'esecuzione
quando c'e'. Senza questa prova un percorso NBT sbagliato li avrebbe resi sempre veri.

**Fine task** (`fine-task.txt`): `OK sources`, `OK data`, `OK art`, `OK arm_measure`, `OK passi`, `OK measure_lib`; vuoti
`git diff --stat main -- tools/log_allowlist.txt ':(glob)**/*.mixins.json'` e `git diff --stat 9334e0c... -- src`. `src`
non e' toccato, quindi niente build, JUnit, `check_jars.sh` e test in mondo: i conti restano 497 JUnit e 312 test in
mondo per variante, non rimisurati qui.

## 4. Dove mi sono scostato dal piano

1. **`acceso-giorno` aspetta 20 s, non 8.** Con 8 s la prima esecuzione ha dato `KO luci-giorno`: 666 pixel, 600 della
   cella e 66 della mano del giocatore, che entra in fondo all'area `400x400+280+100` (`prima-corsa-neoforge.txt`). La
   causa e' la vignetta del gioco: `Gui.updateVignetteBrightness` segue la luce dell'1 % a tick (letto nel bytecode di
   1.20.1 e 1.21.1), quindi 8 s dopo la scatola ne resta il 20 %, e nell'area lo scarto arrivava al 5,49 %, oltre il 4 %
   di `arm_measure.sh`. Con 20 s e' 0,78 % nell'area e 1,57 % in tutto lo scatto. Restringere l'area non bastava: fuori
   dalla mano lo scarto era gia' 3,92 %. Nel Task 6a a 8 s non si vedeva: li' anche lo scatto spento veniva una
   decina di secondi dopo un'altra scatola buia, quindi la vignetta c'era in tutti e due (scarto al piu' 2,35 %). Costa
   12 s.
2. **`bordi` confronta ogni angolo con il fondo senza tuta, non con `anteprima-0`**, come chiede l'incarico. Uno scatto
   della stazione senza tuta non esiste (senza un telaio vicino non si apre), quindi il fondo e' lo sfondo della texture
   della schermata, raddoppiato. Che sia lo stesso l'ho controllato: le quattro strisce sono uguali al pixel ai quattro
   angoli. E' piu' severo della forma del piano. La prova: con una parte grigia al bordo a **tutti** gli angoli, 0
   compreso, `bordi` e' `KO` su ciascuno dei quattro lati, mentre contro `anteprima-0` la differenza e' 0 a 21, 90 e 180
   gradi (in fondo a `guasti.txt`).

## 5. Rilettura

- La testata dava per la vista piatta la ragione del §12.7 di prima (la stretta della visuale). Il design e' cambiato
  oggi (`cd6f579`): corretta nel terzo commit.
- Righe dello script entro 120 caratteri; commenti in italiano con apostrofi ASCII, che citano solo il design; nessun
  nome di persone o di terzi. `m4p2_shots.sh` e' di 375 righe, 130 di testata: fra `m3d_shots.sh` (350) e
  `m4a_shots.sh` (461).
- Fuori dall'elenco dei miei file: `README.md` della radice (riga 41) elenca le sequenze senza `m4p2_shots.sh`. Il piano
  lo da' al Task 10b.

## 6. Dubbi

- `1.20.1-forge` e `1.21.1-fabric` non hanno ancora un'esecuzione di questa sequenza: il piano ne chiede due qui e le
  altre al Task 9. L'anteprima su quelle due l'ha misurata il Task 1, uguale; la portata da terra li' non l'ha ancora
  vista nessuno.
- Il grafo e' indietro di tre commit: c'e' un file nuovo in `tools/client/`.

## 7. Correzione 1, dopo la revisione (commit `be96dd8`)

**Il rilievo** (`task-8-rilievi-1.md`): con `anteprima-0` al posto degli altri tre angoli la sequenza diceva `OK`. Nulla
provava che i tre trascinamenti girassero la vista, e `bordi` avrebbe guardato quattro volte il fronte.

**Che cosa e' cambiato**, solo in `m4p2_shots.sh` e nella riga di `anteprima` in `tools/client/README.md`:

- `anteprima` misura la `differenza` nel ritaglio fra ogni angolo e **tutti** quelli prima: almeno `ROT_MIN` 4970 pixel,
  la meta' della coppia che cambia meno. La riga del controllo scrive le sei misure (`contro anteprima-0 11058`...). I
  controlli restano sei, con i nomi di prima, e i passi non cambiano;
- la testata dice che cosa guarda in piu' e che cosa rifiuta: un trascinamento che non arriva, o una vista che torna a un
  angolo di prima.

| Coppia | 0-21 | 0-90 | 21-90 | 0-180 | 21-180 | 90-180 |
|---|---|---|---|---|---|---|
| pixel diversi, 1.21.1-neoforge (due esecuzioni) e 1.20.1-fabric | 11058 | 16183 | 18519 | 9940 | 18660 | 18918 |

**Piu' della forma chiesta.** Il ruling dice "ogni angolo contro quello prima". Da sola quella forma non da' due dei rossi
chiesti: `anteprima-0` al posto di `anteprima-90` differisce da 21 gradi di 11058 pixel e 180 da lei di 9940, e al posto
di `anteprima-180` differisce da 90 di 16183. L'ho provata in una copia dello script (`giro-solo-precedente.txt`): in quei
due casi dice `OK`. Contro tutti quelli prima, che la comprende, sono `KO`.

**Prove.**

- ROSSO, i casi nuovi con lo script di prima (`giro-rosso.txt`): sette copie con un angolo ripetuto, tutte `OK`. Atteso:
  nessun controllo confrontava gli angoli fra loro.
- VERDE (`giro-verde.txt`), `M4P2_SOLO_CONTROLLI=1 bash tools/client/m4p2_shots.sh <variante> <cartella>`: sei `ok` e
  `OK ... (esecuzione saltata, solo i controlli)` su 1.21.1-neoforge e su 1.20.1-fabric. Nessuna esecuzione nuova del
  client: i passi sono quelli di prima.
- Con il controllo, `KO anteprima` e nessun altro: `anteprima-0` al posto di `anteprima-21`, di `anteprima-90`, di
  `anteprima-180` e di tutti e tre; e in piu' `anteprima-21` al posto di 90 e di 180, `anteprima-90` al posto di 180.
- Tutte le copie guastate (`bash guasti.sh <cartella buona> <cartella di lavoro>`, `guasti.txt`): 29 su 29 sul controllo
  giusto, cartella buona `OK`, `TUTTI I ROSSI SONO GIUSTI`.
- `fine-correzione-1.txt`: `OK sources`, `OK arm_measure`, `OK passi`, `OK measure_lib`; `git diff --stat 9334e0c... --
  src` vuoto.

**Che cosa non vede ancora.** Un trascinamento che gira la vista di un angolo sbagliato, ma non nullo, passa se cambia
almeno 4970 pixel: il controllo dice che la vista e' cambiata, non di quanti gradi. I riquadri del magenta (147 pixel di
larghezza a 21 gradi, 75 a 90) sono nella riga del controllo, da leggere, non misurati. I due rilievi Minor sullo script
non li ho toccati, come chiesto.

**Il grafo del codice** e' indietro di questo commit (`m4p2_shots.sh` e il README di `tools/client` sono cambiati dopo
`9d6eaf7`): non l'ho toccato, lo aggiorna chi coordina.
