### Spec Compliance

- ✅ Spec compliant (Step 1 finale e Step 2-5). Nessuna mancanza e nessun extra che pesi. Il diff tocca solo `tools/client/m4p3_shots.sh` e `tools/client/README.md`.
  1. Cinque controlli `ok` sulle due varianti: rifatti da me con `M4P3_SOLO_CONTROLLI=1` su copie degli scatti, `OK` con uscita 0; 15/23 pixel (1.21.1-neoforge) e 16/24 (1.20.1-forge). Misurato contro calcolato: 99980 e 96592 identici; luci 82 attese/83 viste e 230/231, `fuori=0` (le due in piu' spiegate, 10-luci-tuta-per-tuta.txt); occhi 184/184; pixel sbagliati 15/23 contro i 6/5 dello studio, con la causa (04, 11).
  2. Pixel diversi sparsi: ricalcolata la maschera con `suit_reference.py` sulle quattro viste: 15, 23, 16, 24 pixel, nessuno con un vicino sbagliato fra gli otto (distanza minima 2). Nelle prove 03 e 19, i pixel di bordo o di toppa stanno a non piu' di 0,51/256 (neoforge) e 0,66/256 (forge) di pixel dallo spigolo; gli altri casi comprendono (189;381) e (770;381), pari di z fra facce che si incrociano.
  3. Dieci righe di RP §2.4: ognuna fa cadere dei controlli, con i numeri (06). Rosso nel client: `fronte` 11048, `retro` 11327, `luci-fronte`, `occhi` cadono, `luci-retro` resta (13). File giusti rimessi: il diff non ha nulla sotto `src`, `check_art.sh` `OK` (18).
  4. Testata e README: nessun "segnaposto" rimasto nello script ne' nella parte del README su questa sequenza; "Da guardare, non misurati:" prima delle regole degli scatti; `ROW_Y`, `ROW_Z`, `ROW_YAW` usati in `ROW`, `stand`, `placed`; tempi 144/149 s e 137/142 s come in 16-corse-verdi.txt.
  5. `suit_reference.py` non aperto: nulla da verificare.
  6. README: cambiati solo il paragrafo, le righe e la frase dei tempi di `m4p3_shots.sh`; nessuna rifluitura o rinumerazione. `m4p1_shots.sh:383` resta `REF_MAX=20`.
- **`REF_MAX` 20 -> 30: sostenuto.** Lo permettono design §14.9, RP §9 e Step 2 (fino a 35, pixel sparsi e senza gruppo), e le prove lo mostrano. 30 sta sopra il misurato (15-24) e sotto il guasto piu' piccolo che `fronte` deve vedere (C accesa: 35 e 36; con 35 sulla 1.21.1 `fronte` diceva `ok`: 12-una-tuta-spenta-accesa.txt). Dei cubi del telaio nessuno passa (minimo 143, 05).
- **Ordine delle due viste vuote: sostenuto.** 14-orizzonte-forge.txt e 15-orizzonte.png (guardata): riga di chunk mancante in `vuota-fronte` sulla 1.20.1, 130 pixel = 16 + 114; non si riempie aspettando, si' passando dal posto dietro; con l'ordine nuovo 0 pixel diversi da ognuno dei quattro chunk di nascita, scatti di giorno identici su neoforge (17), corsa verde su forge (16).
- ⚠️ Cannot verify from diff:
  - La sequenza intera non e' girata su `a80fe13`: le due corse verdi sono su `094a8ba` con modifiche non committate (16). Dopo, a detta del rapporto, solo soglia e testi; i soli controlli con la soglia finale sono `ok` (rifatti anche da me). L'ordine dei passi nei log delle corse coincide con quello del diff: basta.
  - La tabella comune del piano (`Nomi, numeri e testi comuni`) dice ancora 20 per `m4p3_shots.sh`: la aggiorna il coordinatore.
  - L'effetto dell'orizzonte della 1.20.1 sulle altre sequenze che confrontano scatti interi non e' stato controllato (fuori dal compito).

### Strengths

- La soglia e' scelta fra due misure (arrotondamenti e guasto piu' piccolo), e il primo valore (35) e' stato corretto quando le prove hanno mostrato che nascondeva C accesa.
- Ogni pixel diverso ha una causa (03, 19); i guasti sono provati anche al contrario (scatti alterati, 08 e 12).
- Il `KO` su forge e' stato indagato fino alla causa e corretto senza attese piu' lunghe, passi in piu' o soglie allargate.
- Il commento sopra `REF_MAX` (`m4p3_shots.sh`, righe 119-127) dice perche' 30 e non di piu'; il README riporta cio' che succede davvero con i file rotti al loro posto (cade solo `occhi`), non cio' che il brief prevedeva.

### Issues

#### Critical (Must Fix)

Nessuno.

#### Important (Should Fix)

Nessuno.

#### Minor (Nice to Have)

1. `tools/client/m4p3_shots.sh:119-127` e `tools/client/README.md:297` ("pixel isolati, ognuno sul bordo di una faccia, sono arrotondamenti ... o un pixel dentro una faccia, e' un difetto"): due dei pixel di arrotondamento misurati, (189;381) e (770;381), su tutte e due le varianti, non stanno su un bordo: sono dove due facce si incrociano, a piu' di 500/256 di pixel da ogni spigolo (03, 19). Chi indaga un `KO` con quella regola li prende per un difetto. Aggiungere "o dove due facce si incrociano" (e "sparsi sugli spigoli" di conseguenza).
2. `tools/client/m4p3_shots.sh`, stesso commento: "calcolati ... al piu' 30" e' il massimo di 200 prove a caso per vista (11-arrotondamenti-possibili.txt), non un limite, e coincide con la soglia. "in 200 prove per vista al piu' 30" lo direbbe per quello che e'. Il margine sugli scatti veri (23-24) resta.
3. Il titolo di `094a8ba` dice 35 e il valore finale e' 30: dichiarato nel rapporto e spiegato dal commit seguente; nessuna riscrittura.

### Assessment

**Task quality:** Approved

**Reasoning:** I due cambiamenti oltre il previsto (soglia 30, ordine delle viste vuote) hanno prove che reggono, e i controlli rifatti sugli scatti salvati danno i numeri del rapporto. Restano solo due precisazioni di testo.
