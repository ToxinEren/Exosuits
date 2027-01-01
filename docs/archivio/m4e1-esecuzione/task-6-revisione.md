### Spec Compliance

- ✅ Spec compliant.
  - L'espressione e' quella del §13, parola per parola, margini compresi: `box.deflate(1.0E-7)`, `AABB.ofSize(center, w, 0.0, w).expandTowards(0.0, 3.0, 0.0).inflate(1.0E-6)`, `findFreePosition(player, ..., center, w, h, w)` (`frame/PortalArrival.java`, `settle`). I piedi stanno in `free.y - h / 2.0`; poi `teleportTo`, `resetPosition()` e la posa, come prima. Se la ricerca non trova nulla non succede nulla.
  - Chi non doveva muoversi non si muove: restano la guardia dello spettatore, quella delle coordinate del tick prima (`SuitTick.java`, `!pos.equals(r.lastPos)`) e la guardia con il margine. Chi ha solo una barca addosso viene "teletrasportato" nello stesso punto e prende la posa, come dice il §13.
  - `SuitTick.java`: `r.lastPos = player.position()` dopo `settle`; quando `settle` non si chiama il valore e' quello di prima.
  - File per file: i sei elencati dal brief hanno il loro pezzo; `equals` resta solo dove non ci si deve muovere; ogni posto che esce da `settle` si confronta con `distanceTo < 1e-6`.
  - Niente di extra di rilievo: il caso della barca dentro `arrivalInsideTheFloorIsLiftedOntoIt` prova una frase del §13 e non aggiunge test. Nessun cambio a `src/main/resources*`, `tools/log_allowlist.txt`, `graphify-out/`, `docs/memoria/`.
- ⚠️ Non verificabile dal diff:
  - `tools/client/film.py --selftest` non girato (il file non c'e' in quel checkout, come previsto dall'incarico): va girato dopo l'unione.
  - `docs/compat.md` e il paragrafo "chi riapre..." del §13 li tocca anche il lavoro su `Handouts`: l'unione dei testi e' di chi coordina.
  - Il rapporto segnala che il Javadoc di `compat/FrameAttributes.java:14` ha la stessa imprecisione sul ritorno dall'End corretta in `SuitTick`: file fuori dall'elenco, non controllato qui; decide chi coordina.

### Strengths

- I due test nuovi hanno un aiuto comune (`assertArrivesAside`), girano con le due corporature e controllano posto, posa, occhi, consumo da fermo (la riga di `lastPos`) e tick del gioco.
- Il rosso c'e' ed e' leggibile in `task-6-prove/`: con il codice di prima cadono i tre test (tappeto, barca, colonna +2, stanza +3); con `r.lastPos = pos` cadono i due nuovi per gli RE consumati; senza la posa, e con la posa negata a chi non cambia posto, cadono i casi attesi. Le asserzioni allentate a `distanceTo` non sono quelle che portano la prova.
- `fine-task.txt`: 589 JUnit e 355 test in mondo sulle quattro varianti, script `OK`, nessun avviso.
- `w` e `h` letti dal riquadro evitano una condizione di versione fuori da `compat/`; l'arrotondamento a coordinate lontane resta molto sotto i due margini.

Controlli fatti fuori dal diff, per rischio nominato:
- il contatore che porta il resto da una corporatura all'altra falserebbe i consumi attesi: il record si scarta quando il telaio si toglie (`SuitTick.java:290`, `DebugWear.wear` chiama `remove` al cambio di corporatura); i 600/1800 millesimi del commento tornano con la finestra di `ActivityRule` (4);
- la premessa del viaggio: `returnFromTheNether` (`HeavyFrameGameTests.java:1316`) controlla che il tick nel Nether non sposti nessuno;
- frasi vecchie rimaste altrove ("tre altezze", "altezza intera", "tira fuori dal pavimento") in `src`, `tools`, `docs/compat.md`, `docs/test-in-gioco`, `README.md`: nessuna;
- "scala a pioli" in `docs/compat.md`, non coperta dai test in mondo: e' fra i casi di `task-6-prove/calcolo/` sulle due versioni del gioco.

### Issues

#### Critical (Must Fix)
Nessuno.

#### Important (Should Fix)
Nessuno.

#### Minor (Nice to Have)

1. `docs/test-in-gioco/m4p2-pesante-banco-e-stazione.md:54`, design del pesante §12.14 ("Ora ci finisce solo dove di lato non c'e' posto") e `docs/compat.md` ("Restano due casi"): l'assoluto non vale per cio' che e' piu' basso dello scostamento (tappeto, uno strato di neve), dove si sale di 1/16 anche con posto di lato. Il §12.14 lo dice una frase prima; negli altri due testi manca. Effetto nel gioco trascurabile. Rimedio: "salvo su un tappeto e simili".
2. Stessa voce della checklist: le prime frasi descrivono ancora il comportamento vecchio al presente, senza dire di quali jar, e solo l'ultima lo limita. Chi legge in ordine trova una contraddizione. Rimedio: aprire con "Con i jar di prima della parte 4e-1".
3. Design del pesante §12.14, "resta sul pavimento, al piu' 0,4 piu' in la'": lo 0,4 e' per asse (la zona di ricerca e' un quadrato), in un angolo lo spostamento puo' essere maggiore. Lo stesso vale per "al piu' di 0,4 blocchi" nella checklist. `docs/compat.md` dice "di lato", che va bene.
4. Design del pesante §13, "Nel gioco lo provano i test in mondo, sulle quattro varianti, con gli stessi numeri": segue una frase che parla anche dei 276.480 arrivi provati, che i test in mondo non rifanno. I test provano colonna, muro, tappeto, affondato e barca. Rimedio: nominare quei casi.

### Assessment

**Task quality:** Approved

**Reasoning:** il codice e' l'espressione del design senza scarti, con la riga di `lastPos` al posto giusto, e i test nuovi e cambiati sono stati visti rossi sul codice di prima e con difetti apposta. Restano solo ritocchi di testo.
