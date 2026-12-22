### Finding Verdicts

- **La faccia dietro di `p2` sotto il polso non rientra, e nel client vero fa le strisce che la regola di design §4.5
  esiste per evitare** — ADDRESSED.
  - Generatore: `tools/art/heavy_placeholder.py:253-259` (`inset_back`), applicata in `boxes()` dopo i vuoti
    (`:291-292`) a ogni scatola di `pieceRightArm_s*_p2` che finisce a z 2 e resta spessa almeno `MIN_THICKNESS`;
    la zona dal polso al gomito di `arm()` non toglie piu' 0,05 in z (`:248`), e la scatola che ne esce e' la stessa
    di prima (`[-9.45,14,-2.25]->[-5.8,17.8,1.95]`). Commento della regola riscritto (`:124-132`).
  - Geometria (letta dal JSON di HEAD con `python3 -I`): dei 15 cubi di `pieceRightArm_s<k>_p2`, uguali nei quattro
    stati e specchiati a sinistra, sotto il polso finiscono a z 2 solo `[-8.5,13.75,1.75]->[-6.5,14,2]` e
    `[-6.5,13.75,1.75]->[-6,14,2]`, le due scatole spesse 0,25 che il "Come" teneva; gli altri quattro cubi citati dal
    rilievo (`[-6,12.75,1.25]`, `[-6,13.75,-2.25]`, `[-6.5,12.75,1.25]`, `[-6.5,13.25,1.25]`) e
    `[-9.45,12.75,-2.25]`, `[-8.5,12.75,1.25]` finiscono a 1,95. Nel diff del JSON cambiano solo 48 `size` in z
    (6 cubi per 8 ossa), nient'altro; nessun cubo sotto 0,25 px; 86 ossa, 303 cubi. Il generatore rilanciato in una
    cartella del blocco appunti da' i tre file identici byte per byte a quelli committati (`cmp`).
  - Facce complanari, ricalcolate da me (stessa normale, stesso piano, sovrapposte; telai e stato 0): l'unica coppia
    di `p2` del braccio con un altro osso su z 2 e' `pieceRightArm_s0_p2` / `frameRightLeg`, 0,0625 px² (prima
    0,625), cioe' x -6,25..-6, y 13,75..14; nessuna coppia nuova (a z 1,95 non c'e' nessun'altra faccia). Concorda con
    `task-5-prove/coplanari/*-correzione-1.txt` (il `diff` con `*-dopo.txt` cambia solo quella riga per lato).
  - Test: `HeavyPlaceholderGeometryTest.java:164-165` (`COPLANAR_HAND_SPACE`, z fino a 1,95 sotto il polso),
    `:167-173` (`BEHIND_THE_WRIST`, con il Javadoc che nomina cio' che resta: 0,0625 px² per braccio contro il dietro
    del telaio della gamba), `:598-602` (`inPieceForearm` per p2 a ogni y), `:521-522` (i confini nuovi nella griglia,
    quindi la cella z 1,95..2 si prova). RED (`task-5-prove/correzione-1/red.txt`): fallisce solo
    `everyBoneFillsItsEnvelopeExceptTheVoids` in `pieceRightArm_s0_p2 at [-8.975, 13.0, 1.975]` (p2 ancora a z 2 sotto
    il polso), la ragione giusta; GREEN dopo il generatore (`green.txt`, `build-neo.txt`); su disco
    `TEST-...HeavyPlaceholderGeometryTest.xml` 9 test, 0 fallimenti, e 466 JUnit su 1.21.1-neoforge.
  - Client vero (letti da me pixel per pixel gli scatti interi di `task-5-prove/client/prima/` e
    `dopo-correzione-1/`, il riquadro del rilievo e il suo specchio): su 1.21.1-neoforge, mano destra, `cella-giorno`
    e `cella-buio`, prima il pettine (righe 307 e 312 scure dalla colonna 563, 316-318 dalla 564, le altre dalla 567);
    dopo, righe 305-317 scure dalla colonna 569 e 318-319 dalla 570, su ogni riga, il telaio della gamba (z 2) davanti
    a `p2` (z 1,95). Lo stesso su 1.20.1-forge a destra e, specchiato, a sinistra sulle due varianti (scuro fino alla
    colonna 390 nelle righe 305-317 e alla 389 nelle 318-319), di giorno e al buio.
  - La lastra che resta (x -6,25..-6, y 13,75..14): righe 302-303 scure dalla colonna 566 e 304 dalla 567 (a
    sinistra fino alla 393 e alla 392), uguale sulle due varianti e specchiata: si legge come un bordo, non come righe
    alterne; e' l'eccezione che chi coordina ha chiesto di tenere e nominare, ed e' nominata nel test.
    `run.log` delle due esecuzioni nuove: `OK 1.21.1-neoforge`, `OK 1.20.1-forge`, `log-check.txt` vuoti.

### New Breakage in the Fix Diff

- **Minor** — `indossato-pesante` di 1.21.1-neoforge dopo la correzione: un pixel `#320032` in (354, 414), tre righe
  sotto il tratto chiaro della faccia di sopra della lastra (riga 411, colonne 354-358), dentro il dietro magenta
  (`#830083`). E' l'unico pixel di quel colore nello scatto; non ce n'e' negli scatti di prima delle due varianti ne'
  in quello di dopo di 1.20.1-forge; le braccia non sono nella stessa posa fra un'esecuzione e l'altra. La causa non
  e' determinata (e' piu' scuro di ogni faccia illuminata di `p1`/`p2` negli scatti, il cui magenta piu' scuro e'
  `#570057`/`#580058`). Un pixel, non strisce; non chiede un'esecuzione del client: da guardare insieme alla lastra
  quando chi coordina riscrive design §4.5.
- **Minor** — `tools/art/heavy_placeholder.py:277-279`: il docstring di `boxes()` elenca i passi (ingombro con
  `COPLANAR_FACES`, `arm()`, vuoti, cella) ma non il passo nuovo `inset_back()`, che il codice fa a `:291-292`
  (lo dicono il commento di `COPLANAR_FOREARM` e il docstring di `arm()`). Solo testo.

Nient'altro: le righe nuove stanno entro 120 caratteri (restano le due di `fda5f15`,
`HeavyPlaceholderGeometryTest.java:175` e `:566`, Minor gia' registrato), commenti in italiano con apostrofi ASCII,
nessun nome vietato; in `m4p1_shots.sh` cambiano solo commenti. I conti nuovi accanto a `WORN_RECT`, `WINDOW_RECT`,
`TORSO_MAX` e nelle righe `indossato`, `finestra`, `torso` di `tools/client/README.md` corrispondono ai log delle due
esecuzioni di prima (`task-5-prove/client/<variante>/run.log`: 22382 in `295x303+331+220`, 21932 in
`285x303+338+220`, 8871 e 8765 in `91x121+434+314`, 4540 e 5985) e delle due di dopo
(`dopo-correzione-1/<variante>/run.log`: 22051 in `289x303+335+220`, 22296 in `294x303+332+220`, 8780 e 8881 in
`92x121+434+314`, 4756 e 8574); riquadri e soglie invariati. `tools/art/README.md` dice il rientro com'e' nel codice.

### Out-of-Scope Observations

- Per la riscrittura di design §4.5: oltre alle coppie della tabella del rapporto c'e' una coppia di `p2` sepolta,
  `y min = 14` fra `frameRightArm` e `pieceRightArm_s0_p2` (6 px² per braccio, il fondo dell'avambraccio del telaio e
  quello della zona dal polso al gomito di `p2`), gia' presente prima del fix e mai visibile (sotto ci sono il polso
  del telaio e la zona della mano di `p2`; `visible-correzione-1.txt`: 0). Non chiede un rientro; solo perche' l'elenco
  delle coppie che restano sia completo.

### Verdict

**Fix round:** All findings addressed, no new Critical/Important breakage.

Controlli fatti: il diff letto intero (JSON in una passata, codice e testi in un'altra); il JSON di HEAD letto con
`python3 -I` (cubi di `p2` del braccio, quattro stati e specchio, spessori); le coppie complanari ricalcolate con uno
script mio; il generatore rilanciato in una cartella del blocco appunti e confrontato con `cmp`; gli scatti di prima e
di dopo delle due varianti letti pixel per pixel con `convert` (mani da dietro, giorno e buio; polsi di
`indossato-pesante`); i `run.log` delle quattro esecuzioni e le prove di `task-5-prove/correzione-1/`; i rapporti XML
dei JUnit su disco. Nessuna build, nessun test, nessun client o server lanciato; il checkout e' rimasto pulito
(`git status`).
