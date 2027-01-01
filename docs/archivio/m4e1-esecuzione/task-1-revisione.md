### Conformità alla specifica

- ✅ Conforme. Tutti e cinque i file del task hanno il loro hunk; nessun file di `src/`, `graphify-out/` o `docs/memoria/` nel diff.
  - Passo `@filma`: validazione (`client_shot.sh`, ramo `@filma` del controllo dei passi, al più 30 s), `ffmpeg` richiesto solo con il passo, ritorno a 3 fotogrammi o errore dopo 5 s, fine attesa da un altro `@filma` e prima degli scatti finali, controlli su uscita / `drop_frames` / 58 al secondo, `cleanup` che ferma la ripresa prima di Xvfb, `.mkv` tolti all'avvio.
  - `film.py:1009-1018` (righe del diff): le quattro classi dicono ciò che dice il brief, nel suo ordine (`vuoto`, `dopo`, `prima`, `altro`), con 14 px, un quarto del magenta, metà delle luci, `<centro>`; lettura a tubo, un fotogramma alla volta.
  - `m4e_shots.sh`: passi nell'ordine dello Step 4, un'esecuzione per corporatura, `EXO_SHOT_PLAIN_VIEW=true`, soglie 10 e 5, 26 controlli.
  - Cancello (Step 6): riletto in `step6-neoforge-1.txt` e `step6-fabric-1.txt`. `altri` ≥ 156 in 24 ingressi su 24; `vuoti` 3 (oggi) e 2 (pesante); `altri` nelle uscite 12 e 21. I numeri di `tools/client/README.md` tornano con le righe.
- Scostamenti dal brief, dichiarati e accettabili: le opzioni di ffmpeg in più (la prova è in `step2-opzioni-ffmpeg-*.txt`: con il comando del brief ci sono perdite, con le opzioni nessuna) e il giocatore `Comparsa` (senza, nessun fotogramma poteva essere `prima`). Nessuna soglia allargata.
- ⚠️ Non verificabile dal diff: che una corsa vera non lasci nulla di vivo è provato con un gioco finto (`step2-guasti-ripresa.txt`, "vivi dopo: 0"), non sul gioco; i demoni di Gradle restano per disegno, come prima.

### Punti di forza

- Un passaggio a vuoto non può sembrare verde: `whole()` chiede almeno un `prima` e un `dopo`; un riferimento senza magenta o senza luci è un errore; un film che finisce sul prato dà `misura-non-riuscita`; `val` rende -1 per una voce mancante (controllato in `measure_lib.sh`).
- La perdita di fotogrammi è detta, non taciuta: `end_film` ferma la corsa, la prova con ffmpeg sospeso 0,2 s dà "persi 11 fotogrammi", e `film.py` legge con `passthrough`, con il caso "un buco nel film".
- `fermo` controlla lo strumento stesso (riferimento storto o visto da altrove), ed è provato rosso (`step4-prove-negative.txt`).
- `--selftest` di `film.py` con i limiti dai due lati; 18 guasti piantati, tutti rossi (`step3-guasti-film.txt`); quattordici guasti sulla sequenza, ognuno rosso dove deve.
- Le prove viste (un fotogramma vuoto, uno girato, uno con telaio e tuta insieme, il mosaico delle uscite) mostrano il difetto che la classe dichiara.

### Rilievi

#### Critici
Nessuno.

#### Importanti
Nessuno.

#### Minori

1. `tools/client/m4e_shots.sh` (testa, riga "Rifiuta ... il telaio che compare girato"; diff righe 1315-1316 e 1322-1328) e `tools/client/README.md` (riga `<c>/uscita-<n>` della tabella): nelle uscite le luci non contano (`film.py`, `reach is None`), quindi un telaio nato girato di poco, con i bordi entro 14 px, vale `dopo`. La frase promette più di quanto il controllo fa, e il limite manca da "Non prova". Conta per il task che corregge il telaio appena nato: un verde lì dice solo che i bordi stanno al posto. Rimedio: scrivere il limite.
2. (dal brief) `film.py`, comando `uscita`: il riferimento è l'ultimo fotogramma, quindi "tuta, poi telaio e tuta insieme fino in fondo" dà `prima` + `dopo`, `altri=0`: un doppio che resta passa. Nella sequenza lo prende l'ingresso successivo (nessun `prima`), tranne dopo `uscita-6`. Inoltre `whole()` conta le classi senza guardarne l'ordine: un ritorno `dopo` -> `prima` (uno sfarfallio pulito) passa. Rimedio possibile: in `uscita` confrontare l'ultimo fotogramma con un riferimento del telaio solo, e nel `.csv` non ammettere `prima` dopo il primo `dopo`; decide chi coordina.
3. `tools/client/measure_lib.sh:2-4` e `:456-457`: l'elenco delle sequenze in testa non ha `m4e_shots.sh`, e il commento della prova dice che solo `m4p1` e `m4p3` vogliono numpy; ora anche `m4e`, che vuole pure ffmpeg. Il file non è fra quelli del task; due righe di commento nel prossimo task che lo tocca.
4. `client_shot.sh`, caso di `--selftest` "senza ffmpeg si ferma solo chi filma" (diff righe 559-571): è un controllo nuovo di cui il rapporto non cita il rosso (`step1-rosso-passi.txt` non lo ha). Rimedio: togliere una volta `programs+=(ffmpeg)` e riportare la riga `FAIL:`.
5. `m4e_shots.sh`, `film()` (diff riga 1446): `2>/dev/null` butta la riga `ERRORE:` di `film.py`; resta solo `misura-non-riuscita`, e la ragione (film illeggibile, riferimento senza luci, `.csv` non scrivibile) va ritrovata a mano. È lo schema di `take_measure`, ma qui il messaggio è la diagnosi.
6. `client_shot.sh`, `end_film` (diff riga 816): `wait` senza limite; `-t` si misura sui tempi dei fotogrammi, quindi se x11grab smette di consegnarne la corsa resta ferma. Ipotetico, mai visto nelle prove.

### Controlli fatti fuori dal diff

- Rischio "la riga del README su `measure_lib.sh --selftest` è falsa": letto `measure_lib.sh`; la prova lancia tutte le `m*_shots.sh`, `m4e` compresa. La riga è vera.
- Rischio "un controllo passa su una misura mancante": letti `val`, `verdict`, `run_checks`, `finish`, `logs_read`. Non passa.
- Rischio "il cancello è rosso per la ragione sbagliata": righe stampate, `fotogrammi/` (quattro immagini guardate), righe dei `.csv`.
- Nessun test rilanciato: nessun dubbio che le prove esistenti lascino aperto. Il diff è stato letto in un passaggio; nessun file cambiato riletto a parte.

### Giudizio

**Qualità del task: approvato.**

**Motivo:** lo strumento fa ciò che il brief chiede, ogni controllo dei film può fallire ed è stato visto fallire, e il cancello è rosso sui difetti veri con entrambe le varianti e le corporature. I rilievi sono limiti di copertura delle uscite e rifiniture, da scrivere o chiudere più avanti.
