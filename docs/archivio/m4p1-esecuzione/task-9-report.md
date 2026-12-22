# Task 9 — Le sequenze, gli scatti di riferimento e il server dedicato: rapporto

Stato: DONE_WITH_CONCERNS. BASE `3cbcdb9`, HEAD `6d34b7b`, ramo `m4p1-pesante`, checkout `/home/user/exosuits`;
non spinto.

## Commit

- `50c4ef3` tools: gli aiuti del braccio in prima persona in measure_lib.sh, comuni a m3d_shots.sh e m4p1_shots.sh
- `8b1a427` tools: m4p1_shots.sh e il README dei client, i valori e i tempi sulle quattro varianti e gli aiuti in measure_lib.sh
- `6d34b7b` docs: gli scatti di riferimento del pesante, dodici per 1.20.1-forge e 1.21.1-neoforge

## Avanzamento

- [x] Prima dello Step 1: gli aiuti del braccio spostati in `measure_lib.sh` (`50c4ef3`, dopo lo Step 1 verde)
- [x] Step 1: `m4p1_shots.sh` sulle quattro varianti
- [x] Step 2: le dieci sequenze di oggi sulle quattro varianti
- [x] Step 3: il server dedicato sulle quattro varianti (nessun file cambiato)
- [x] Step 4: gli scatti di riferimento (`6d34b7b`)
- [x] Step 5: i documenti (`8b1a427`), i comandi di fine task (verdi sull'HEAD `6d34b7b`); niente da committare
  dopo: l'albero e' pulito

## Note di lavoro

- La macchina e' ripartita alle 12:16 UTC del 22/12 (uptime 3 minuti alle 12:19): demoni di Gradle freddi.
- Cartelle delle esecuzioni nel blocco appunti, sotto `t9/`; le prove citate in `task-9-prove/`.
- `m4p1_shots.sh` ha 14 controlli, non 15 come dicono l'incarico e il rapporto del Task 8: 12 sugli scatti (sagoma,
  indossato, cella, finestra, torso, controllo, criteri, nudo, solo-tuta, mappa, mancino-controllo, mancino) e 2 sui
  log della C (mira, mosso). Le righe del Task 8 (`task-8-prove/client/*/esecuzione.txt`) ne hanno 14 `ok`.

## Prima dello Step 1: gli aiuti del braccio in `measure_lib.sh`

Spostati da `m3d_shots.sh` e `m4p1_shots.sh` in `measure_lib.sh`, in coda, con il commento di testa che li descrive:
`criteria_bc`, `lower_right`, `lower_left`, `not_base_arm` e le attese `CRITERIA`, `RIGHT`, `LEFT`, `SAME`. Nessuna
soglia spostata o cambiata: `COVER_MIN`, `COVER_MAX` e `SAME_FACTOR` restano in testa alle due sequenze, e gli aiuti le
leggono quando si chiamano.

Un adattamento, non una copia: `SAME="uguali x $SAME_FACTOR <= sagoma"` si espande quando il file si carica, e
`m4a_shots.sh`, `m4b_shots.sh`, `m4c_shots.sh` e `m4d_shots.sh`, che caricano la stessa libreria con `set -u`, non hanno
`SAME_FACTOR`: la riga copiata cosi' com'e' le avrebbe fermate al `source` (provato: `NOPE: unbound variable`, uscita
1, in una prova di due righe, e `m4a_shots.sh` fermo con `SAME_FACTOR: unbound variable`: sotto, TDD). Nella libreria `SAME` si definisce solo se `SAME_FACTOR` c'e' (`if [ -n "${SAME_FACTOR:-}" ]; then ... fi`, che
esce con 0 anche quando non c'e', cosi' `source ... || exit 2` non scatta); le due sequenze che lo usano impostano
`SAME_FACTOR` prima del `source`, come oggi. `m3d_shots.sh` scriveva `LEFT` per esteso nell'attesa di `mancino`: ora
usa `$LEFT`, lo stesso testo.

La prova, senza client, prima e dopo lo spostamento, sulle stesse copie delle cartelle (`task-9-prove/spostamento/`,
script `controlli.sh`): i controlli soli di `m4p1_shots.sh` sulle cartelle del Task 8 delle quattro varianti (14 `ok`,
`OK`), di `m3d_shots.sh` sulle cartelle del Task 6 delle quattro varianti (14 `ok`, `OK`), di `m4a`, `m4b`, `m4c` e
`m4d` su una cartella ciascuna (9, 9, 17 e 9 `ok`: la libreria si carica ancora con `set -u`), e di `m4p1_shots.sh` sulle
sette copie negative del Task 6 (controllo, criteri con la geometria di prima, nudo con i pezzi, solo-tuta con il
braccio del gioco, mappa con un braccio, mancino-controllo e mancino con gli scatti della destra: i `KO` attesi). Le 19
uscite sono uguali byte per byte (`diff -r prima dopo`: uscita 0). In piu', due copie negative di `m3d_shots.sh`
(il mancino con gli scatti della destra; il braccio del gioco al posto della tuta) con lo script della BASE e con
quello nuovo: uscite uguali (`cmp`), con le attese `CRITERIA`, `RIGHT`, `LEFT` e `SAME` scritte nei `KO` (`neg-m3d/`).

## Step 1: `m4p1_shots.sh` sulle quattro varianti

`EXO_ACCEPT_EULA=true bash tools/client/m4p1_shots.sh <variante> <cartella>`, una alla volta, con gli aiuti gia' in
`measure_lib.sh`: `OK <variante>` su tutte e quattro, 14 controlli `ok` ciascuna, ogni `execute` riuscito,
`log-check.txt` vuoto (0 byte) nelle tre cartelle di ogni variante. Righe intere in `task-9-prove/m4p1/<variante>.txt`.

| Variante | A, B, C (s) | In tutto | sagoma | indossato | finestra | torso (intero) | cella buio/giorno |
|---|---|---|---|---|---|---|---|
| 1.21.1-neoforge | 489, 109, 136 | 764 s (la prima dopo il riavvio: demoni freddi, compilazione) | 25822 | `291x308+334+215`, 22781 | 8883 | 0 (9376) | 600 / 600 |
| 1.20.1-forge | 277, 118, 150 | 576 s (compilazione della variante) | 25818 | `295x308+331+215`, 23153 | 8866 | 0 (9068) | 600 / 600 |
| 1.20.1-fabric | 250, 93, 128 | 497 s (compilazione della variante) | 25818 | `294x308+332+215`, 23135 | 8884 | 0 (9256) | 600 / 601 |
| 1.21.1-fabric | 246, 104, 134 | 514 s (compilazione della variante) | 25822 | `292x308+333+215`, 22831 | 8875 | 0 (8433) | 600 / 600 |

Le misure sono quelle di prima (le cartelle del Task 8, `task-8-prove/client/*/esecuzione.txt`): `SIL_RECT`
`154x226+403+120` con 25822 sulle due 1.21.1 e 25818 sulle due 1.20.1, il telaio di oggi `118x141+421+204` (12762),
rapporto 1,60, fondi 345 e 344; `indossato` cima 215 e fondo 522 su tutte, rapporto 1,33 (308 su 231), la larghezza
che segue le braccia; luci 600 al buio, 601 di giorno su 1.20.1-fabric (il pixel del bordo della mano); finestra in
`92x121+434+314`; `controllo` 18075 in `161x149+677+391`; `criteri` 28777, copertura 5,55, `249x170+670+370`; `nudo`
21177, copertura 4,09, `190x170+670+370`; `solo-tuta` 0 su 18075; `mappa` 11542 e 12290; `mancino-controllo` 18075 in
`161x149+122+391`; `mancino` 28777 e 21863, il 100 %, lo specchio esatto; `mira` come attesa (su 1.20.1-fabric `MISS`
per mezzo, lontano, alto, pulsante e carponi; sulle altre `BLOCK` tranne il lontano in piedi); `mosso` 0. Uguali al
pixel sulle quattro varianti il braccio in prima persona, la mappa e il mancino; cambiano di qualche unita' i conti
che seguono le braccia (indossato, finestra, torso nello scatto intero). Nessuna soglia cambiata.

### (b) Il pixel `#320032` di `indossato-pesante`

Non c'e' piu'. Negli `indossato-pesante` nuovi delle quattro varianti i magenta puri sono solo le facce illuminate dei
pezzi (istogrammi in `task-9-prove/m4p1/<variante>.txt`): su 1.21.1-neoforge `#830083` (11855 pixel), `#B100B1`
(6578), `#9C009C` (2418), `#840084` (952), `#810081` (834), `#580058` (80), `#570057` (64); nessuno piu' scuro di
`#570057`, e in (354, 414) c'e' `#840084`, il dietro del pezzo. Fra i 75 `indossato-pesante` del blocco appunti e di
`.superpowers` dal 17/12 il pixel c'e' in uno solo, quello del giro di correzioni del Task 5 su 1.21.1-neoforge
(`m4p1-fix1/1.21.1-neoforge`, 18/12 07:59), e nelle sue due copie (`task-6-prove/.../indossato-pesante-prima-del-limite.png`
e la copia negativa `t8/neg/testa`): mai in un'altra esecuzione, di nessuna variante.

Che cosa e' [deduzione dai colori, non riprodotto: la posa delle braccia di quell'esecuzione non si rifa']: un pixel
isolato, magenta a 50/255, dentro il dietro del pezzo (`#830083`) tre righe sotto il tratto chiaro della faccia di sopra
della lastra (`#B100B1`, riga 411). Le facce dei pezzi prendono il texel `B4B4B4` del campione (8, 0) e la tinta del
pezzo; con la luce delle entita' del gioco (ambiente 0,4 piu' 0,6 per le due luci, per la luce del posto, qui circa
0,98: la faccia di sopra viene `#B100B1` = 180 x 0,98, il dietro `#830083` = 180 x 0,74 x 0,98, i fianchi
`#570057`/`#580058` = 180 x 0,50 x 0,98) una faccia di un pezzo non scende sotto 180 x 0,4 x 0,98 = 71 (`#470047`):
50 non e' una faccia del pezzo illuminata. E' la tinta del pezzo su un texel piu' scuro di `B4B4B4`: uno dei due
campioni accanto nell'atlante, senza margine fra loro, `6E6E6E` del telaio in (0, 0) (110 x 0,46 x 0,98 = 50) o
`3C3C3C` delle zone `n` in (16, 0) (60 x 0,85 x 0,98 = 50), preso al bordo di una faccia vista di taglio, dove il
campionamento cade appena fuori dagli 8 x 8 texel del campione. Le ossa `n` e quelle del telaio sono neutre
(`SuitBoneRules.rgb` da' il bianco), quindi un loro pixel sarebbe grigio, non magenta: il magenta scuro vuole la tinta
di un pezzo su un texel di un altro campione. Con le braccia che oscillano (design exoframe pesante §10.3) la faccia
vista di taglio cambia a ogni esecuzione, e il pixel non torna. Non tocca nessun controllo (`arm_measure.sh` conta
magenta solo con r > 0,2, e 50/255 = 0,196) ne' la grafica vera (un atlante disegnato, non campioni accostati); se il
segnaposto dovesse restare a lungo, un margine di un texel attorno ai campioni lo toglierebbe (decisione di design
§4.5, non di questo task).

### (c) e (d), e i valori sulle quattro varianti nei documenti

- `m4p1_shots.sh`, il commento accanto a `WORN_RECT` riscritto con i valori e la ragione di oggi: il riquadro misurato
  su 1.21.1-neoforge (`288x308+336+215`, 22706), nelle esecuzioni dopo sulle quattro varianti la cima 215 e il fondo
  522 sempre, larghezze da 285 a 295 e da 22630 a 23153 pixel (Task 6, Task 8 e queste), quelle dell'ultima per
  variante; la cima e' l'elmo, fermo a 20 gradi con il limite della testa (design exoframe pesante §3.2), e una testa
  senza il limite porta la cima a 220, che `indossato` rifiuta. Tolta la storia di prima del segnaposto intero e del
  limite (`274x303+343+220`, `284x303+333+220`, le larghezze 289-295 e 285-294), che non e' piu' vera.
- Accanto alle altre soglie, i valori sulle quattro varianti dove sono cambiati: il rapporto indossato 1,33 (308 su
  231) con il limite; il pilota in `WINDOW_RECT` da 8722 a 8884 pixel; lo scatto intero del torso da 4540 a 9376. Le
  altre misure sono quelle scritte (uguali al pixel o gia' per variante).
- I tempi, nel commento di testa e in "Quanto dura" del README: quelli a cache calde del Task 8 (426 e 419 s) e
  quelli di queste esecuzioni, la prima di ogni variante dopo il riavvio, con la compilazione (764, 576, 497, 514 s);
  i controlli circa 30 s.
- `tools/client/README.md`: la riga di `indossato` con i valori di oggi e la virgola che mancava fra "provato)" e "un
  pesante tagliato" (d); le righe `finestra` e `torso` con i conti sulle quattro varianti; il paragrafo di
  `measure_lib.sh` con gli aiuti del braccio.

## Step 2: le dieci sequenze di oggi sulle quattro varianti

`EXO_ACCEPT_EULA=true bash tools/client/<sequenza>_shots.sh <variante> <cartella>`, una esecuzione alla volta, nell'ordine
`m3a`, `m3b`, `m3c`, `m3c_rules`, `m3c2`, `m3d`, `m4a`, `m4b`, `m4c`, `m4d` (script `t9/step2.sh`), con gli aiuti del
braccio gia' in `measure_lib.sh`. Le righe (verdetto, controlli, durata, i `log-check.txt`) in
`task-9-prove/sequenze/<variante>.txt`. Gli scatti di riferimento di queste sequenze non si rifanno.

| Sequenza | 1.21.1-neoforge | 1.20.1-forge | 1.20.1-fabric | 1.21.1-fabric |
|---|---|---|---|---|
| m3a | otto `OK`, uscita 0, 708 s | otto `OK`, uscita 0, 771 s | otto `OK`, uscita 0, 625 s | otto `OK`, uscita 0, 642 s |
| m3b | `OK`, 148 s | `OK`, 159 s | `OK`, 146 s | `OK`, 141 s |
| m3c | `OK`, 144 s | `OK`, 149 s | `OK`, 133 s | `OK`, 129 s |
| m3c_rules | `OK`, 114 s | `OK`, 118 s | `OK`, 103 s | `OK`, 106 s |
| m3c2 | `OK`, 105 s | `OK`, 116 s | `OK`, 95 s | `OK`, 95 s |
| m3d | `OK`, 14 `ok`, 271 s | `OK`, 14 `ok`, 282 s | `OK`, 14 `ok`, 235 s | `OK`, 14 `ok`, 246 s |
| m4a | `OK`, 9 `ok`, 196 s | `OK`, 9 `ok`, 197 s | `OK`, 9 `ok`, 169 s | `OK`, 9 `ok`, 183 s |
| m4b | `OK`, 9 `ok`, 231 s | `OK`, 9 `ok`, 221 s | `OK`, 9 `ok`, 196 s | `OK`, 9 `ok`, 238 s |
| m4c | `OK`, 17 `ok`, 488 s | `OK`, 17 `ok`, 486 s | `OK`, 17 `ok`, 433 s | `OK`, 17 `ok`, 492 s |
| m4d | `OK`, 9 `ok`, 273 s | `OK`, 9 `ok`, 274 s (rifatta: vedi sotto) | `OK`, 9 `ok`, 261 s | `OK`, 9 `ok`, 273 s |

Tutte e 40 `OK` (una rifatta, sotto), con le soglie di oggi: 58 controlli `ok` per variante (14 di `m3d`, 9 di
`m4a`, 9 di `m4b`, 17 di `m4c`, 9 di `m4d`; `m3a`, `m3b`, `m3c`, `m3c_rules` e `m3c2` controllano durante
l'esecuzione), nessun `KO`; i `log-check.txt` vuoti in tutte le cartelle (20 per variante). `m3d_shots.sh` con le
misure di oggi su tutte e quattro (design exoframe pesante §10.4): `criteri` `286x205+674+335` (45442, copertura
8,77), `nudo` `260x205+700+335` (40026, 7,72); le altre uguali alle cartelle del Task 6, salvo la terza persona
(23356, 23221, 23696, 23388: dentro 23147-23745) e l'anteprima dell'inventario: su 1.20.1-forge 18820 in
`176x202+318+66` e su 1.20.1-fabric 18799 in `170x202+321+66` (dentro i valori scritti), sulle due 1.21.1 10779 in
`98x140+356+120`, tre pixel sotto il 10782 scritto come minimo osservato nella testa di `m3d_shots.sh` e nel
README (non e' una soglia: il controllo vuole la larghezza >= 70; quei due testi non li ho cambiati, sono fuori
da cio' che il task chiede di `m3d_shots.sh`). `m4c_shots.sh` dura di piu' di quanto dice il README (433-492 s
contro 343-375 s): non cambiato.

**Una esecuzione rifatta.** `m4d_shots.sh` su 1.20.1-forge, partita subito dopo la fine di `m4c_shots.sh`, si e'
fermata in 3 s, prima di server e client: `client_shot.sh` ha avviato Xvfb (`schermo :0 960x540, llvmpipe`), poi la
prova dei tasti dei passi (`xdotool keydown F5`) ha avuto `Error: Can't open display: (null)`, e lo script e' uscito
con 2 ("tasto sconosciuto per xdotool: 'F5'"); `xvfb.log` non ha errori oltre agli avvisi di `xkbcomp`. Un intoppo
dello strumento all'avvio (lo schermo che rifiuta una connessione subito dopo `getdisplaygeometry` e `glxinfo`), non
della mod: rifatta subito, `OK` in 274 s. Il log della prima in `task-9-prove/sequenze/1.20.1-forge.txt`, in fondo.
Una volta su 41 esecuzioni delle sequenze di questo step; causa non trovata.

## Step 3: il server dedicato

Una variante alla volta con `t9/server.sh <variante>` (lo script del Task 4u-a, con in piu' `rm -rf
versions/<v>/run/config` prima dell'avvio, perche' la cartella c'era, con i file scritti dalle esecuzioni di prima:
cosi' nessun file di config, i predefiniti): `eula=true` in `versions/<v>/run/eula.txt`, `rm -rf versions/<v>/run/world`,
`./gradlew --console=plain :<v>:runServer` fino a `Done (`, poi `stop` sullo standard input; letti dopo l'uscita di
Gradle. Le righe in `task-9-prove/server/<variante>.txt`.

| Variante | `Done (` | Gradle | `check_log.py client --variant <v> .../latest.log` | `grep -c 'InvalidInjectionException\|Mixin apply'` | in piu': `check_log.py` sull'uscita della console | in piu': righe WARN/ERROR di `latest.log` che nominano la mod |
|---|---|---|---|---|---|---|
| 1.20.1-forge | `Done (49.005s)!`, 73 s dall'avvio | 0, 82 s | nessuna riga, uscita 0 | 0 | nessuna riga, uscita 0 | 0 |
| 1.20.1-fabric | `Done (34.396s)!`, 54 s | 0, 61 s | nessuna riga, uscita 0 | 0 | nessuna riga, uscita 0 | 2: le due ammesse, `No data fixer registered for exoframe` e `... for heavy_exoframe` |
| 1.21.1-fabric | `Done (13.287s)!`, 33 s | 0, 38 s | nessuna riga, uscita 0 | 0 | nessuna riga, uscita 0 | 2: le stesse due |
| 1.21.1-neoforge | `Done (13.064s)!`, 34 s | 0, 39 s | nessuna riga, uscita 0 | 0 | nessuna riga, uscita 0 | 0 |

La mod e' caricata nei quattro server (`Redstone Exoframes init (redstone_exoframes)` nel log), ogni server si e'
fermato con `stop` ("Stopping the server"). Lo step non cambia file del repository (`versions/<v>/run/` e' ignorata da
git): nessun commit.

## Step 4: gli scatti di riferimento

Dalle cartelle dello Step 1 di 1.20.1-forge e 1.21.1-neoforge, con `convert <sorgente>.png -strip -define
png:exclude-chunks=date,time docs/test-in-gioco/m4p1-screenshot/<variante>-<scatto>.png`: i dodici scatti per variante
(`piazzato-pesante`, `piazzato-oggi`, `indossato-pesante`, `cella-buio`, `finestra`, `torso`, `braccio-pesante`,
`mappa`, `pugno-retro`, `pugno-fronte`, `pugno-tre-quarti` e, dall'esecuzione B, `braccio-mancino`), 24 file, tutti
960x540. Il controllo dei chunk di `docs/memoria/come-si-fa.md` (quello del piano della 3d) non stampa nulla ed esce con
0; ogni file ha solo `IHDR`, `IDAT`, `IEND` (e `PLTE` dove la palette c'e'); ogni copia e' uguale al pixel alla sua
sorgente (`compare -metric AE`: 0 su tutti e 24). Righe in `task-9-prove/scatti/controllo-chunk.txt`. I quattro scatti
della prima meta' sono rifatti (a): `piazzato-pesante`, `indossato-pesante` e `cella-buio` cambiano, `piazzato-oggi`
esce uguale al byte a quello di prima (la stessa scena, ferma, con la vista piatta), quindi git non lo vede cambiato.

Guardati uno per uno, le sorgenti delle due varianti (uguali al pixel alle copie), nessuna riga di chat in nessuno:
- `piazzato-pesante`: il pesante piazzato visto da S, di spalle, grigio e intero, con i pezzi Rottame (la piastra
  marrone, le piastre scure ai lati), in piedi sull'erba al centro.
- `piazzato-oggi`: il telaio di oggi nello stesso posto, piu' basso, con la sua grafica.
- `indossato-pesante`: il pesante dipinto di magenta da dietro, dall'alto (inclinazione 36): l'elmo, le spalle, la
  schiena grigia con l'incavo della cella, i piedi dentro lo scatto.
- `cella-buio`: nella scatola di pietra chiusa, la cella rossa accesa al centro della schiena, sopra il mirino, con
  barra degli oggetti e mano vuota; il resto quasi nero.
- `finestra`: di fronte, il pesante nudo con il pilota nella finestra (testa e busto), il resto del telaio grigio.
- `torso`: di fronte, con il torso: la finestra chiusa, nessun pezzo del pilota fuori.
- `braccio-pesante`: in prima persona il pugno magenta del pesante in basso a destra, accanto alla barra, l'HUD in
  basso a sinistra, la vignetta del casco negli angoli in alto; in fondo il pesante lasciato in F2.
- `mappa`: la mappa a due mani, le due braccia del pesante ai lati in basso.
- `pugno-retro`: da dietro, inclinazione 35: il busto pieno copre quasi tutto il pugno, come scritto nel README.
- `pugno-fronte`: di fronte, la spada nel pugno destro e il piccone nel sinistro ai lati in basso.
- `pugno-tre-quarti`: la testa girata di 90 gradi, il pesante di tre quarti; dei due oggetti nei pugni sporgono
  solo le punte, a sinistra del busto.
- `braccio-mancino`: lo specchio di `braccio-pesante`, il pugno in basso a sinistra e l'HUD in basso a destra.

Commit `6d34b7b` (22 file: 16 nuovi, 6 cambiati).

## TDD

Il task non ha codice Java nuovo; la sola modifica di codice e' lo spostamento degli aiuti, che non deve cambiare
nulla. Le prove:
- **Prima** (la specifica): le uscite dei controlli soli delle sei sequenze che caricano `measure_lib.sh`, sulle
  stesse copie di cartelle, registrate prima di toccare i file (`task-9-prove/spostamento/prima/`, 19 file).
- **RED** dello spostamento ingenuo: la riga `SAME="uguali x $SAME_FACTOR <= sagoma"` copiata cosi' com'e' nella
  libreria ferma `m4a_shots.sh` al `source` (`measure_lib.sh: line 94: SAME_FACTOR: unbound variable`, uscita 1;
  `task-9-prove/spostamento/m4a-copia-ingenua.txt`, su una copia degli script). Atteso: `m4a`-`m4d` hanno `set -u` e
  non impostano `SAME_FACTOR`.
- **GREEN**: con `SAME` definita solo se `SAME_FACTOR` c'e', le 19 uscite sono uguali byte per byte a quelle di prima
  (`diff -r prima dopo`: uscita 0), `m4a` compreso (9 `ok`, `OK`); i `KO` delle copie negative scrivono le stesse
  attese; poi lo Step 1 (le quattro varianti nel client vero, le stesse misure) e lo Step 2 (`m3d` 14 `ok` con
  `286x205+674+335` e `260x205+700+335`, `m4a`-`m4d` verdi sulle quattro).

## I comandi di fine task, sull'HEAD `6d34b7b`

Script `t9/fine.sh`, uscite in `task-9-prove/fine/`:
- `./gradlew --console=plain :1.20.1-forge:build :1.20.1-fabric:build :1.21.1-fabric:build :1.21.1-neoforge:build
  :1.20.1-forge:collectJar :1.20.1-fabric:collectJar :1.21.1-fabric:collectJar :1.21.1-neoforge:collectJar` →
  `BUILD SUCCESSFUL in 5s` (52 compiti tutti aggiornati: nessun sorgente Java cambiato). Perche' i JUnit fossero di
  oggi li ho rifatti con `:<v>:test --rerun` sulle quattro varianti: `BUILD SUCCESSFUL in 40s`.
- JUnit: `1.20.1-forge 481`, `1.20.1-fabric 481`, `1.21.1-fabric 481`, `1.21.1-neoforge 481`; fallimenti ed errori 0;
  gli XML delle 16:21-16:22 UTC del 22/12.
- `bash tools/check_sources.sh` → `OK sources`; `check_jars.sh` → `OK jars`; `check_data.sh` → `OK data`;
  `check_art.sh` → `OK art`; `bash tools/client/arm_measure.sh --selftest` → `OK arm_measure`;
  `bash tools/client/client_shot.sh --selftest` → `OK passi`.
- `bash tools/run_gametests.sh` → `OK 1.20.1-forge: 296 test obbligatori passati, nessun avviso fuori elenco`, e lo
  stesso per 1.20.1-fabric, 1.21.1-fabric e 1.21.1-neoforge (uscita 0).
- In piu', sull'HEAD: `M4P1_SOLO_CONTROLLI=1` sulla cartella dello Step 1 di 1.21.1-neoforge → `OK` (il commit dei
  documenti cambia in `m4p1_shots.sh` solo righe di commento: 0 righe di codice).

## File cambiati (dalla BASE)

`tools/client/measure_lib.sh`, `tools/client/m3d_shots.sh`, `tools/client/m4p1_shots.sh`, `tools/client/README.md`,
`docs/test-in-gioco/m4p1-screenshot/` (16 file nuovi, 6 cambiati; i due `piazzato-oggi` usciti uguali al byte). Nulla in
`graphify-out/` ne' in `.superpowers/` committato. Il grafo e' indietro: i quattro aiuti ora stanno in
`measure_lib.sh` e non piu' in `m3d_shots.sh` e `m4p1_shots.sh` (lo aggiorna chi coordina).

## Revisione mia

- Riletto il diff dalla BASE: solo i file dell'elenco (con `m3d_shots.sh` per lo spostamento); `git diff --check`
  pulito; righe entro 120 colonne negli script; nessun nome di modelli o fornitori, di persone o di terzi, nessun
  riferimento a piano, task, revisione o ruling nelle righe aggiunte (cercato); commenti in italiano con apostrofi
  ASCII; i tre commit firmati dall'ambiente (`gpgsig`), con le righe di attribuzione.
- Lo spostamento: le funzioni e le stringhe uguali al byte a quelle tolte; l'unico cambio di forma e' la condizione
  su `SAME`, spiegata nel commento della libreria e provata (RED e GREEN sopra). `m3d_shots.sh` usa `$LEFT` al posto
  dello stesso testo scritto per esteso: uscita uguale (le copie negative di `m3d`).
- Il commento di `WORN_RECT` e la riga di `indossato` dicono la stessa cosa (cima 215 dall'elmo fermo a 20 gradi, fondo
  522, larghezza che segue le braccia, la testa senza limite rifiutata a 220), con gli stessi numeri.
- Nessuna soglia cambiata; nessun riquadro cambiato.

## Dubbi e cose da sapere

1. **La prima `m4d` su 1.20.1-forge e' uscita con 2** per un intoppo di Xvfb/xdotool all'avvio (`Can't open display`
   subito dopo che lo schermo aveva risposto), prima di server e client; rifatta subito, `OK`. Una volta su 41
   esecuzioni delle sequenze dello Step 2 (e nessuna nelle 4 dello Step 1); causa non trovata.
2. **Due valori scritti nei documenti di altre sequenze non tornano piu' al pixel**, e non li ho cambiati perche' il
   task chiede solo il paragrafo di `m4p1_shots.sh`: l'anteprima dell'inventario di `m3d_shots.sh` sulle due 1.21.1 fa
   10779 pixel magenta, tre sotto il minimo scritto (10782, nella testa di `m3d_shots.sh` e nel README; non e' una
   soglia, il controllo e' sulla larghezza); `m4c_shots.sh` dura 433-492 s contro i 343-375 s di "Quanto dura".
3. **`m4p1_shots.sh` ha 14 controlli**, non 15 come dicono l'incarico e il rapporto del Task 8.
4. **Il pixel `#320032`** (b): non c'e' piu'; la spiegazione (la tinta di un pezzo su un texel del campione accanto
   nell'atlante del segnaposto, al bordo di una faccia vista di taglio) e' una deduzione dai colori, non riprodotta.
5. **I tempi** di `m4p1_shots.sh` misurati qui sono tutti della prima esecuzione di ogni variante dopo il riavvio della
   macchina (con la compilazione): li ho scritti accanto a quelli a cache calde del Task 8, che restano.
6. Il grafo e' indietro rispetto agli script (sopra).
