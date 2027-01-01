# Task 1 — Filmare, misurare, e vedere rosso il codice di oggi (il cancello): rapporto

**Stato: finito, con un rilievo per i task dopo (sotto, "Rilievi", punto 1).** Il cancello è passato alla prima corsa su
tutte e due le varianti. Clone `<scratchpad>/m4e1/cloni/strumenti`, ramo `m4e-strumenti`, BASE
`db465a4a5f0bae277e908e2fca2296be3ca33c51`. Prove in `task-1-prove/`, film in
`<scratchpad>/m4e1/t1/corse/` (`neoforge-1` e `fabric-1`, 1 GB l'una; `prima`, 200 MB).

| Commit | |
|---|---|
| `7af4351` | tools: il passo @filma di client_shot.sh riprende lo schermo in un film |
| `18e83a3` | tools: film.py misura un film di @filma un fotogramma alla volta |
| `6ca5ae7` | tools: m4e_shots.sh filma sei ingressi e sei uscite, con i due telai |
| `317bcad` | tools: perche' m4e_shots.sh toglie l'interfaccia, e che cosa la prova rifiuta (solo parole) |

## Il cancello (Step 6)

`m4e_shots.sh` sul codice di oggi, una corsa per variante, 52 film da 179-180 fotogrammi (240 `fermo`), nessun
fotogramma perso, log puliti; esce con 1 (`FAIL`), come deve. Le righe intere sono in `step6-neoforge-1.txt` e
`step6-fabric-1.txt`, i `.csv` in `csv/`.

| | neoforge oggi | fabric oggi | **oggi** | neoforge pesante | fabric pesante | **pesante** |
|---|---|---|---|---|---|---|
| ingressi, `altri` in ognuno dei sei | 156-163 | 158-164 | **≥ 156 in 12 su 12** | 160-165 | 156-162 | **≥ 156 in 12 su 12** |
| ingressi, somma dei `vuoti` | 3 | 0 | **3** | 0 | 2 | **2** |
| uscite, somma degli `altri` | 8 | 4 | **12** | 13 | 8 | **21** |
| di cui con telaio e tuta insieme | 3 | 4 | **7, in 4 uscite** | 8 | 2 | **10, in 4 uscite** |

Le tre condizioni valgono per tutte e due le corporature, quindi nessuna corsa rifatta. I fotogrammi li ho guardati a
grandezza intera, e le classi dicono il vero (`fotogrammi/`): il giocatore solo sull'erba (`vuoto-*`); la tuta girata di 90
gradi o più con il braccio alzato (`girata-*`); la stessa in fondo al film, storta di 12 gradi (`storta-*`: centro a 458,9
in dodici ingressi su dodici, 469,2-470,0 nel pesante); telaio e tuta fianco a fianco (`insieme-*`).

## Le soglie (Step 5)

Film `fermo`, 4 s, un'ondeggiata intera: 240 fotogrammi su 240 `dopo` nelle quattro esecuzioni. I bordi si spostano di 10
pixel al più (331-338 e 621-631; pesante 361-368 e 590-600), il centro delle luci sta fra 478,9 e 479,0 (pesante
479,0-479,8). Confermate così come le dà il piano; nessuna spostata.

## Che cosa c'è

- **`client_shot.sh`**: il passo `@filma`. Una ripresa alla volta; la fine la aspettano un altro `@filma` e i tre scatti
  finali (e quindi la chiusura, che viene dopo), e controllano uscita di ffmpeg, `drop_frames` 0, almeno 58 al secondo.
  `cleanup` lo ferma prima di Xvfb. `add_shot_name` prende anche l'estensione, così all'avvio si toglie `<nome>.mkv` e non un
  `<nome>.png` che lo script non scrive. L'uscita di ffmpeg va in `ffmpeg.log`.
- **`film.py`**: `ingresso`, `uscita`, `--selftest`, con le classi del piano nel loro ordine, e il `.csv`.
- **`m4e_shots.sh`**: due esecuzioni (`oggi`, `pesante`), 26 controlli. Un ingresso o un'uscita vale se ha almeno un `prima` e
  un `dopo`, `vuoti` 0 e `altri` 0: senza le prime due un clic a vuoto passerebbe. In più `fermo`, il controllo dello
  strumento: tutto `dopo`, e il centro entro 3 pixel dal mezzo dello schermo, perché un riferimento storto darebbe per buona
  una tuta storta. `M4E_SOLO_CONTROLLI=1` rifà i soli controlli: sulle due cartelle dà le stesse 26 righe e gli stessi `.csv`.
- `tools/client/README.md` e `tools/README.md`.

## Dove mi sono scostato dal brief, e perché

1. **Il comando di ffmpeg ha delle opzioni in più: senza due di loro il controllo `drop_frames` 0 fermerebbe quasi ogni
   corsa.** Com'è scritto nel brief ogni film comincia con un buco di 34-100 ms dopo il terzo fotogramma: ffmpeg ne legge tre
   per indovinare quanti sono al secondo (e spesso indovina 59,94), poi apre il film e intanto non riprende. Film che perdono
   fotogrammi: 10 su 10 con un altro client in funzione, 10 su 12 con un carico finto, 2 su 12 a macchina calma
   (`step2-opzioni-ffmpeg-*.txt`). Con `-fpsprobesize 0` e `-thread_queue_size 64` nessuno: 0 su 24 in quelle prove, 0 su 57
   nelle corse vere. `-draw_mouse 0` toglie il puntatore, che negli scatti di `import` non c'è; `-stats_period 0.1` fa tornare
   il passo dopo un paio di decimi invece che dopo mezzo secondo; `-hide_banner -nostats` accorciano il log. Il resto
   (`x11grab`, 60, `ffv1`, `-t`) è come nel brief.
2. **Il giocatore si chiama `Comparsa` e non `Exo`.** È il caso di cui avvertiva il contesto, una classe "altro" per la
   ragione sbagliata. Il gioco sceglie dal nome la pelle di un giocatore offline; quella di `Exo` ha i capelli rosso lampada:
   di spalle davanti al telaio contava 2459 pixel di luci, più della metà dei 3338 della tuta (e molti più dei 362 del
   pesante), e nessun fotogramma era `prima`: `ingresso-1 fotogrammi=179 prima=0 dopo=0 vuoti=0 altri=179`
   (`step5-prima-corsa.txt`, `fotogrammi/exo-capelli-*`). Sul codice di oggi il cancello sarebbe passato lo stesso, e con il
   codice giusto non sarebbe mai diventato verde. Non ho toccato le soglie: la pelle di `Comparsa` ha zero texel di quel
   rosso, e il primo fotogramma ne conta 72, quanti il disegno. **Chi aggiunge passi a `m4e_shots.sh` usa `$u`, non `Exo`.**

## Rilievi

1. **Dopo il Task 2 le uscite non diventeranno verdi da sole.** In 7 uscite su 24 (16 fotogrammi) gli `altri` non sono il
   doppio: la tuta non c'è già più, e il telaio appena nato è disegnato **girato**, per un fotogramma del gioco
   (`fotogrammi/neonato-girato-*`); in altre 3 è girato accanto alla tuta. Le 15 uscite con degli `altri` stanno tutte in
   `fotogrammi/uscite-tutti-gli-altri.png`.
   - Ragione, letta nel bytecode delle due versioni: `Entity.recreateFromPacket` chiama `moveTo(x, y, z)` quando lo yaw è
     ancora 0, e solo dopo `setYRot`; `yRotO` resta 0 fino al primo tick dell'entità, e fino ad allora il gioco la disegna fra
     0 e il suo yaw. I numeri del fotogramma 75 di `oggi/uscita-1` tornano con un telaio disegnato a 230 gradi invece che a
     180 [calcolo]. Per la stessa ragione deve capitare a ogni telaio che compare (morte, `debug place`, uno che entra in
     vista) [dedotto]. Nei documenti non l'ho trovato.
   - Conseguenza: "`altri` 0 in tutte le uscite" del Task 3, Step 6, cadrebbe in circa due uscite su cinque (10 su 24 qui).
   - Il rimedio più piccolo che vedo, **non provato**: in `ExoframeEntity`, codice comune e senza mixin, ridefinire
     `recreateFromPacket` e dopo `super` mettere `yRotO` uguale a `getYRot()`. Decide chi coordina; io `src/` non l'ho toccato.
2. **Un pesante esattamente al contrario vale `prima`** [calcolo]: i suoi bordi stanno a 12 pixel da quelli del telaio visto
   di fronte, dentro i 14, e ha poche luci. Se durasse, il controllo cadrebbe (nessun `dopo`); un solo fotogramma così
   passerebbe. Il telaio di oggi al contrario ha i bordi a 40 pixel e si vede. Scritto in testa allo script e nel README.
3. Con le regole del piano passa una tuta storta di 5 gradi, e di 8 nel pesante [calcolo]; anche questo è scritto.
4. `measure_lib.sh` non è fra i file del task: il suo commento di testa elenca le sequenze che lo usano, e lì manca
   `m4e_shots.sh`. Il README invece è aggiornato.
5. Il grafo è indietro rispetto a `film.py`, `m4e_shots.sh` e alle funzioni nuove di `client_shot.sh`.

## Le prove, rosso e poi verde

- **Step 1.** `bash tools/client/client_shot.sh --selftest` prima del passo: uscita 1, `FAIL: "@filma a 2": atteso uscita 0 e
  "OK passi: 1", avuto uscita 2: ERRORE: passo sconosciuto "@filma a 2"`, e così gli altri dodici casi nuovi
  (`step1-rosso-passi.txt`). Dopo: `OK passi`. Oltre ai casi del brief: 30 secondi giusti, 30.5 e un argomento di troppo
  sbagliati, `@scatto a` prima di `@filma a`, due film diversi di seguito, e senza ffmpeg si ferma solo chi ha un passo `@filma`.
- **Step 2.** Il passo è provato con lo script vero, Xvfb e ffmpeg veri, e un gioco finto (`step2-guasti-ripresa.txt`): ffmpeg
  ucciso → `ffmpeg e' uscito con 137`; fermato 0,2 s → `persi 11 fotogrammi`; a 50 al secondo → `100 fotogrammi in 2 s, meno di
  58 al secondo`, anche quando lo vedono gli scatti finali; che non parte o esce subito → errore entro 5 s. Con una ripresa in
  corso un passo che fallisce, un TERM e un Ctrl-C escono con 1, 143 e 130, e non resta vivo né ffmpeg né Xvfb.
- **Step 3.** `python3 -I tools/client/film.py --selftest` con la misura ancora vuota: `36 casi su 36 diversi dagli attesi`
  (`step3-rosso-film.txt`). Dopo: `OK film`. Poi 18 guasti messi uno alla volta in una copia, tutti rossi
  (`step3-guasti-film.txt`); uno, il centro preso a metà del riquadro invece che come media, all'inizio passava, e ho aggiunto
  il caso. Su sei scatti veri magenta, bordi e luci sono quelli di `arm_measure.sh`, al pixel.
- **Step 4.** Ingressi e uscite rossi sul codice di oggi (sopra). Perché siano anche capaci di diventare verdi: su film corti
  fatti con fotogrammi veri nell'ordine del codice giusto, `OK`, 26 su 26; poi quattordici guasti uno alla volta, ognuno rosso
  dove deve (`step4-prove-negative.txt`).

## Comandi di fine task

`src/` non cambia (`git diff --stat db465a4 -- src` vuoto): build, conto dei JUnit (589), `check_jars.sh` e test in mondo (353)
saltati, come dicono i vincoli. Gli altri (`step7-fine-task.txt`): `OK sources`, `OK data`, `OK art`, `OK arm_measure`,
`OK passi`, `OK measure_lib`, `OK suit_reference: 49 casi`, `OK film`. Prima dell'ultimo commit, di sole parole, ho rifatto
`OK measure_lib`, `OK passi`, `OK film` e il controllo dei nomi. `log_allowlist.txt` e le risorse non cambiano.

## File cambiati

`tools/client/client_shot.sh`, `tools/client/film.py` (nuovo), `tools/client/m4e_shots.sh` (nuovo), `tools/client/README.md`,
`tools/README.md`. Nel README non ho toccato le righe su `m4b_shots.sh`; i tempi stanno in un capoverso a parte, per non
scontrarsi con l'altro clone.

## Per rifarlo

`EXO_ACCEPT_EULA=true bash tools/client/m4e_shots.sh <variante> <cartella>`: circa sei minuti (349 e 350 s) e 1 GB di film.
Alle 18:03 UTC la macchina si è riavviata a metà della prima corsa intera, che ho rilanciato da capo: quella interrotta non è
fra i numeri.
