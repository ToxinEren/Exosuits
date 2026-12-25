### Spec Compliance

- ✅ Conforme. Task 8, BASE cb09c2c, HEAD 3dda925: i quattro file del diff sono quelli del brief più il commento di `RED` in `suit_reference.py`. Niente in `src/`, `graphify-out/` o `docs/memoria/`.
- ✅ Costanti: ci sono tutte, e i conti tornano.
  - Conteggi: `CELL_MIN` 588/2 = 294 → 290; `PILOT_MIN` 2440/2 = 1220; `MAP_MIN_HALF` 8469/2 = 4234 → 4230; `PREVIEW_MIN` 8009/2 = 4004 → 4000; `ROT_MIN` 12007/2 = 6003 → 6000.
  - Riquadri: `CELL_RECT` = 50x20+455+229 con 8 per lato → 66x36+447+221, nei due script; `WINDOW_RECT` = 58x65+451+308 con 4 per lato → 66x73+447+304, dentro le colonne 435-524; `TORSO_RECT` 66x377+447+0; `SIL_RECT`, `WORN_RECT`, `ARM_RECT`, `PREVIEW_RECT` sono i riquadri misurati.
  - `WORN_RATIO` 93/107 sono quelli della tabella (226/231 = 0,98). `SAME_FACTOR` resta 20.
  - Nessun'altra costante cambia. `CONTROL_MIN`, `ICON_MIN`, `ICON_DIFF_MIN` e `SEL_MIN` tornano ancora con la regola della metà.
- ✅ `cella` (`m4p1_shots.sh:782`): di giorno conta in `CELL_RECT`, al buio su tutto lo scatto, e testata (dal commento "cella" in poi) e README dicono perché (anelli color rame, 78 pixel).
- ✅ Verde e rosso rifatti da me su copie, con `M4P1_SOLO_CONTROLLI=1` e `M4P2_SOLO_CONTROLLI=1`:
  - scatti nuovi: 18 `ok` e 6 `ok`, con gli stessi numeri scritti nei testi;
  - scatti della 4p-2, `m4p1`: cadono `sagoma indossato criteri mancino visuale telecamera`, cioè la lista del brief (cima 120 contro 123; righe 215/522, rapporto 1,33; 249 contro 231 colonne; righe `View` e `Camera` di prima);
  - scatti della 4p-2, `m4p2`: 6 `ok`.
- ✅ Voce di `oggi` (testata, riga del README, "Cosa non copre"): dice che guarda una vista sola, da davanti, di giorno, a pezzi interi, e che non vede né il dietro né la passata delle luci che manca.
- ✅ README: nessuna riga aggiunta, tolta o riordinata; le righe di `m4p3_shots.sh` non sono toccate.
- ⚠️ Non verificabile da qui:
  - le altre tre varianti con la grafica vera non sono misurate: le guarda la corsa finale;
  - le frasi "Rifiuta ..." provate su copie guastate le ho confrontate con le uscite in `task-8-prove/` (15, 16, 17), che coincidono con i testi; i guasti non li ho ricostruiti;
  - `README.md` "Cosa non copre" nomina anche `m4p3_shots.sh`: all'unione con l'altro ramo può esserci un conflitto su quella riga.

### Strengths

- Il rosso e il verde si riproducono alla lettera, e i numeri nei testi sono quelli che gli script stampano.
- Ogni soglia cambiata ha ancora un guasto plausibile che rifiuta: finestra chiusa (0 pixel), braccio solo (0), anteprima vuota o non girata (0), cella spenta, fuori posto o con la maschera di oggi, pesante di un'altra scala o telecamera a un'altra distanza (righe di `indossato`), avambraccio di un'altra larghezza (`criteri`).
- I testi dicono anche i limiti scoperti: `solo-tuta` che può non vedere un braccio dietro la tuta (432 < 903) e il rinvio a `nudo` (1819).
- I numeri calcolati e non osservati sono segnati `[calcolo]`.

### Issues

#### Critical (Must Fix)

Nessuno.

#### Important (Should Fix)

Nessuno.

#### Minor (Nice to Have)

1. `tools/client/m4p1_shots.sh:410-411`, voce `indossato` (imposto dal piano). Con la telecamera a 6 blocchi il rapporto del pesante (0,98) e quello del telaio di oggi al suo posto (1,00) stanno tutti e due fra 93 e 107. Le righe di `WORN_RECT` con `ROW_TOL` 2 vincolano l'altezza più strettamente del rapporto: questo ramo del controllo cade da solo soltanto se cambia l'altezza del telaio di oggi. Il controllo può ancora cadere, e il testo dice che a rifiutare il telaio di oggi sono le righe. Si può lasciare.
2. `tools/client/README.md:268`. "Le misure del pesante scritte qui sono di quella variante" è più larga del vero: nello stesso paragrafo del README, le righe `mosso` e `bordo` (e `mira`) danno misure del pesante nel client prese "sulle quattro varianti". La testata dello script limita bene la frase a "riquadri, rapporti e conti dei pixel": usare la stessa forma.
3. `tools/client/README.md:270`. "da dietro l'avambraccio copre quasi tutto il pugno" ha sostituito la ragione del segnaposto senza una prova nel rapporto. In `pugno-retro` si vede poco degli oggetti, ma davanti ci sono anche gli spallacci e il resto del braccio, e non ho potuto attribuire la copertura al solo avambraccio. Meglio "il braccio della tuta copre quasi tutto il pugno", o togliere la causa.
4. `tools/client/m4p1_shots.sh:313-316`, `m4p2_shots.sh:43`, README:245. "l'interfaccia resta visibile perché lo scatto abbia più colori (ne vuole almeno 64)" fa pensare che senza di essa lo scatto verrebbe rifiutato. Ma fuori dall'interfaccia `cella-buio` ne ha 173 e `spento-buio` 128 (prova 05). Il numero è scritto nella testata di `m4p1`, non in `m4p2`: si può dire che oggi è un margine e non una necessità.

### Assessment

**Task quality:** Approved

**Reasoning:** Le costanti seguono la regola del piano dal misurato, il verde e il rosso si riproducono su copie degli scatti, e ogni controllo toccato può ancora cadere. Restano solo ritocchi di testo.
