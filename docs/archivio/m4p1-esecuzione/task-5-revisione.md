### Spec Compliance

- ❌ Problemi trovati (Task 5, 9212c74..e1c7a9e):
  - **Manca in parte il punto 1 dell'incarico (design §4.5, riga 318: "il segnaposto intero segue la stessa
    regola").** La faccia dietro (z 2) di `pieceRightArm_s*_p2` sotto il polso (y 12,75..14) sta sullo stesso piano
    della faccia dietro di `frameRightLeg` (z 2, x da -6,25) e la copre in parte, 0,625 px² per braccio (le uscite
    dell'implementatore: `coplanari/coplanar-dopo.txt`, `exposed-dopo.txt`, `visible-dopo.txt`, riga
    `z max = 2.0000: pieceRightArm_s0_p2 frameRightLeg ... 0.625`), ma non rientra: `tools/art/heavy_placeholder.py:240-245`
    (in `arm()` la zona fino al polso e' tagliata da `PIECE_FOREARM`, z fino a 2, senza `d`), con la ragione nel
    commento `:124-128`; il test la vuole cosi' (`HeavyPlaceholderGeometryTest.java:584-589`, `inPieceForearm`: sotto
    `WRIST_Y` vale `PIECE_FOREARM`, z 2). Nel client vero quella coppia si vede a strisce: Important 1.
  - Tutto il resto corrisponde: i quattro test del piano (`HeavyPlaceholderGeometryTest.java:381`, `:428`, `:468`;
    `PilotPoseTest.java:89`); la forma intera nel generatore (abitacolo in ogni osso, finestra solo in `frameBody`,
    mano di 12 cubi dritti nel telaio e vuota nei pezzi, avambraccio del telaio e spazio dei pezzi; verificato sui cubi
    del JSON: `frameRightArm` 14 cubi, `pieceRightArm_s0_p1` 2, `_p2` 15, `_n` 1; 86 ossa, 303 cubi); il rientro
    dell'avambraccio dal polso al gomito (x -5,8, z 1,95, gradino a 17,8) con l'eccezione nominata nel generatore e nel
    test (`COPLANAR_FOREARM`, `COPLANAR_FOREARM_SPACE`, `HeavyPlaceholderGeometryTest.java:159-161`); il punto 2
    (nessun controllo `mosso`; con `M4P1_SOLO_CONTROLLI=1` un `log-check.txt` che manca e' un problema,
    `m4p1_shots.sh:304-307`, righe non toccate dal diff); il punto 3 (a) e (b) (sotto, Punti di forza); il punto 4
    (DEC-23: `PilotPose.java:80-105` legge solo `view.build()`, e la vista viene dal segnaposto del torso, controllo
    (a)); il passo e i due controlli del pilota (`m4p1_shots.sh:268-273`, `:412-442`) con `WINDOW_RECT`, `PILOT_MIN`,
    `TORSO_MAX` misurati e scritti con il valore accanto (`:197-209`); 466 JUnit e 295 test in mondo sulle quattro
    varianti, `OK` di tutti i controlli, `log-check.txt` vuoto nelle due esecuzioni (`task-5-prove/fine/`,
    `task-5-prove/client/*/log-check.txt`, 0 byte); `graphify-out/` assente dal diff (9 file); nessun file di oggi
    toccato oltre la lista del brief; il ramo `STANDARD` di `hiddenParts` identico alla regola di prima.
- ⚠️ Non verificabile dal diff:
  - **Design §4.5 non descrive piu' la forma** (non e' fra i file del task: lo decide e lo scrive chi coordina):
    "in quattro piani" (ora anche i tre dell'avambraccio); "0,75 px² per braccio a x ±9,5" (sparita: sotto il gomito
    il telaio del braccio non arriva piu' a x -9,5); le pareti dell'abitacolo fra `frameBody`, `p1` e `p2` (come il
    tunnel, rientrare solo `p2` non basta; mai visibili con `p2` montato, perche' il torso chiude la cavita':
    `visible-dopo.txt` 0); le coppie non `p2` che la regola non copre: il gradino del gomito telaio/`p1` a y 17,75
    (3,875 px² per braccio visibili senza torso, 0,891 con tutti i pezzi, da sotto), `p1` del braccio contro il telaio
    della gamba a z 2 (0,375), la quarta colonna di dita contro il fianco del telaio della gamba a x ±6,25 (3,06 nel
    file), la cima del telaio della gamba contro `p1` a y 15 (1,31). Negli scatti da dietro a riposo che ho guardato
    (`cella-giorno`, gomiti e incavo) non vedo strisce nuove oltre a quella di Important 1.
  - La coppia a x ±6,25 "nel gioco no, perche' il renderer delle armature sposta le gambe di 0,1 px" viene dai
    sorgenti della libreria (`GeoArmorRenderer.applyBaseTransformations`), che non ho letto: da confermare se la
    regola dovra' coprire anche le coppie telaio/telaio.
  - Il passo del pilota ha girato su 1.21.1-neoforge e 1.20.1-forge, come chiede il piano; le due Fabric no, e i conti
    Fabric accanto a `SIL_RECT`/`WORN_RECT` e nel README mancano: alla fine della parte.
  - Riportati dall'implementatore e non verificati: la checklist `docs/test-in-gioco/m4p1-pesante-dentro-e-fuori.md`
    (righe 27 e 30, testi della forma del cancello e della regola di oggi) e gli scatti di riferimento
    `docs/test-in-gioco/m4p1-screenshot/*-piazzato-pesante.png`, `*-indossato-pesante.png`, ora vecchi.
- Controlli fatti (il diff letto intero in tre passate; del JSON solo i cubi del braccio). Il diff taglia a meta' due
  punti da giudicare, letti nel file: `HeavyPlaceholderGeometryTest.java:90-104` (`COPLANAR_FACES`,
  `COPLANAR_INSET`) e `:291-331` (il corpo di `everyBoneFillsItsEnvelopeExceptTheVoids`). Fuori dal diff, uno per
  rischio: (a) DEC-23 al chiamante: `PilotPose.java:221-228` (`onModelPrepared` -> `SuitLayer.suitView`) e
  `SuitLayer.java:110-115` (`decode`: corporatura da `Placeholders.torsoBuild(stack)`); (b) facce `p2` complanari non
  rientrate: le uscite di `coplanar.py`, `exposed.py`, `visible.py` in `task-5-prove/coplanari/` e i cubi del braccio
  letti dal JSON con `python3 -I`; (c) strisce nel client vero: gli scatti completi delle due esecuzioni
  (`<scratchpad>/m4p1/<variante>/cella-giorno.png`, `cella-buio.png`) e quello di riferimento del cancello, ritagliati
  e letti pixel per pixel con `convert`; (d) che `rect_of` esista (`m4p1_shots.sh:330`). Nessuna build, nessun test,
  nessun client lanciato.

### Strengths

- `PilotPose.hiddenParts` (`PilotPose.java:80-105`): uno `switch` esaustivo sulla corporatura (una terza corporatura
  non compila senza la sua regola), il ramo `STANDARD` riga per riga quello di prima, il pesante in tre righe;
  Javadoc della classe e del metodo che citano design §3.2 e la domanda 6. I test di oggi di `PilotPoseTest` non
  cambiano; il nuovo copre i cinque casi del piano, compreso il controllo che `STANDARD` resti com'era
  (`PilotPoseTest.java:83-105`).
- La prova del riempimento (`everyBoneFillsItsEnvelopeExceptTheVoids`, `assertFillsItsShape`, `wanted`,
  `HeavyPlaceholderGeometryTest.java:291-589`) e' esatta e indipendente dal generatore nella logica (tabelle dal
  design, predicato per riga), e l'implementatore l'ha provata con tre mutazioni del generatore che la fanno fallire
  da sola, con messaggi che dicono osso e punto (`task-5-prove/tdd/mutazione-{a,b,c}.txt`). Copre il Minor 3 del 1b
  (un buco non voluto) e un cubo doppio.
- Stato statico: niente `@BeforeAll`, tutte le collezioni `static final` costruite una volta e non modificabili
  (`:62-84`, `:176-185`, `List.of`, `Set.of`, `Stream.toList()`, `unmodifiableMap`), con l'identificatore controllato
  anche sulla geometria di oggi.
- Il generatore resta leggibile: `clip`, `arm`, `voids` piccole e documentate, i vuoti tolti con la sottrazione
  generale di prima, la guardia di `MIN_THICKNESS` che fallisce prima di scrivere; le due PNG uguali byte per byte.
- Nel client vero: `WINDOW_RECT` misurato fuori dalle colonne delle braccia (la differenza delle braccia finisce alla
  369 e riprende alla 590, `client/misure/diff-finestra-finestra-invisibile.png`), `PILOT_MIN` come vuole la regola
  (8871 / 2 alla decina), le due prove negative (`client/negativi/`), `m3a_shots.sh` otto su otto. Le due `F1` aggiunte
  al passo del piano sono giuste: le viste di fronte vogliono l'interfaccia nascosta (Global Constraints) e dopo la
  cella era visibile.
- Il rapporto e' franco sui limiti: elenca le coppie complanari che restano con tre strumenti, riscrive il "rifiuta"
  del controllo `torso` per quello che prova davvero, dice che la sequenza non distingue le due regole.

### Issues

#### Critical (Must Fix)

Nessuno.

#### Important (Should Fix)

1. **La faccia dietro di `p2` sotto il polso non rientra, e nel client vero fa le strisce che la regola di design
   §4.5 esiste per evitare.**
   - Dove: `tools/art/heavy_placeholder.py:240-245` (zona fino al polso di `arm()`) e `:124-128`; nella geometria i
     cubi di `pieceRightArm_s<k>_p2` che finiscono a z 2 sotto y 14 (fra gli altri `[-6,12.75,1.25]->[-5.75,13.75,2]`,
     `[-6,13.75,-2.25]->[-5.75,14,2]`, `[-6.5,12.75,1.25]->[-6,13.25,2]`, `[-6.5,13.25,1.25]->[-6,13.75,2]`,
     `[-6.5,13.75,1.75]->[-6,14,2]`; a sinistra lo specchio); il test che la fissa, `HeavyPlaceholderGeometryTest.java:584-589`.
   - Che cosa: per x -6,25..-5,75 e y 12,75..14 la faccia di `p2` e quella di `frameRightLeg` stanno sullo stesso
     piano z 2 con la stessa normale. Prova nel client vero, 1.21.1-neoforge, `cella-giorno.png` e `cella-buio.png`
     (il pesante piazzato, a riposo, da dietro): alla mano destra, colonne 563-566, righe 305-319, le righe alternano il
     grigio del telaio della gamba (`#505050`) e il grigio scuro di `p2` (`#26292C`) (scure le righe 307, 312,
     316-318, grigie le altre): il pettine di due facce che si contendono la profondita', uguale nei due scatti (stessa
     telecamera). Subito sopra (righe 298-301, y 14..14,25, dove `p2` e' rientrato a z 1,95) il bordo e' netto, e
     alle righe 296-297 comincia il marrone di `p1` (y da 14,25): la posizione combacia con la sola zona non rientrata.
     Su 1.20.1-forge lo stesso punto ha un bordo netto (la profondita' decide uguale su ogni riga), a sinistra anche
     su 1.21.1-neoforge; nello scatto di riferimento del cancello
     (`docs/test-in-gioco/m4p1-screenshot/1.21.1-neoforge-cella-buio.png`) lo stesso riquadro e' uniforme: e' nuovo.
     Per rifarlo: `convert <cartella>/cella-giorno.png -crop 30x36+548+292 +repage -filter point -resize 1600% z.png`.
     Il "nessuna striscia nuova" del rapporto non vale per questa vista: le viste guardate per l'avambraccio sono
     `piazzato-pesante`, `torso` e `indossato-pesante`, non la mano da dietro a riposo.
   - Perche' conta: e' il difetto che la regola previene, in uno scatto che la sequenza fa gia', e a riposo stanno il
     telaio piazzato e l'anteprima della stazione; l'incarico chiedeva di rientrare le facce di `p2` che la regola
     copre e di riportare le altre. Il conflitto con `MIN_THICKNESS` riguarda solo lo spessore dietro il polso: dietro
     il palmo `p2` e' spesso 0,75 (z 1,25..2) e accanto al polso, per x -6..-5,75, e' pieno (z -2,25..2). Lo scalino
     di 0,05 px al polso (problema 4 del rapporto, la riga chiara in `indossato-pesante`) e' un effetto dello stesso
     rientro a meta'.
   - Come: rientrare a z 1,95 anche la zona sotto il polso, tranne le due scatole spesse 0,25 dietro il polso
     (`[-8.5,13.75,1.75]->[-6.5,14,2]` e `[-6.5,13.75,1.75]->[-6,14,2]`), che restano a z 2: la coppia scende a
     0,0625 px² (x -6,25..-6, y 13,75..14) e lo scalino in z al polso resta solo li'; poi allargare `COPLANAR_FOREARM_SPACE`
     / `inPieceForearm` alla nuova forma e riguardare lo scatto. In alternativa, se chi coordina accetta la coppia,
     nominarla in design §4.5 con la ragione, come il tunnel.

#### Minor (Nice to Have)

1. **Il controllo `torso` (voluto dal piano) puo' fallire solo con due guasti insieme, e la sequenza non mostra mai
   un caso in cui le due regole differiscono.** Con il torso la regola del pesante nasconde tutto il pilota, e
   l'abitacolo chiuso lo racchiude anche se fosse disegnato: una regola sbagliata da sola, una finestra aperta da
   sola, o l'esempio del piano (il sollevamento di 48) lasciano `torso` uguale a `torso-invisibile`; la prova negativa
   (`client/negativi/pilota-col-torso.txt`) mette al posto della coppia quella della finestra, cioe' i due guasti
   insieme. L'implementatore lo scrive onestamente (`m4p1_shots.sh:91-98`, la riga `torso` del README); e con il
   telaio nudo e con tutti i pezzi le due regole nascondono le stesse parti (problema 5 del rapporto), quindi la regola
   del pesante, nel client vero, e' provata solo dove coincide con quella di oggi. Chi coordina decide se tenerlo come
   controllo di buon senso, aggiungere un passo con elmo e braccia senza torso (`debug wear heavy` offre solo `bare` e
   `scrap`) o lasciarlo alla checklist PC.
2. **La griglia di `assertFillsItsShape` non contiene i piani rientrati di `COPLANAR_FACES`**
   (`HeavyPlaceholderGeometryTest.java:508-511`: entra l'ingombro, non la forma rientrata calcolata in `wanted`):
   un cubo che arrivasse alla faccia non rientrata passerebbe la prova del riempimento, e lo ferma solo l'asserzione
   dei sei lati che la precede (`:318-328`). Il test nel suo insieme e' esatto, ma il Javadoc di `assertFillsItsShape`
   (`:491-496`) dice che la griglia da sola lo e'. Basta aggiungere a `bounds` l'ingombro rientrato.
3. **Due affermazioni del rapporto non tengono:** "nessuna striscia nuova" (Important 1); "righe entro 120 colonne":
   `HeavyPlaceholderGeometryTest.java:163` ha 122 caratteri e `:554` ne ha 121 (nessuna regola del repository lo
   impone e altri test lo superano: solo una nota).

### Assessment

**Task quality:** Needs fixes

**Reasoning:** Il task fa cio' che il brief chiede, con test esatti e provati da mutazioni e un passo del pilota
misurato e capace di fallire; ma una faccia di `p2` che la regola di design §4.5 copre resta complanare, e gli scatti
del client vero mostrano proprio le strisce che la regola deve evitare, contro l'affermazione del rapporto.
