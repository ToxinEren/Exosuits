# Task 6 — Chi arriva da un'altra dimensione: rapporto

Checkout: `<scratchpad>/m4e1/cloni/portale`, ramo `m4e-portale`, BASE `9058edba8bee4c8bece3100c5390ef4fcc251571`.
Prove: `/home/user/exosuits/.superpowers/sdd/2026-12-25-m4e1-primo-istante/task-6-prove/`.

**Stato: DONE.** Un commit, `5c704de` "frame: chi arriva da un'altra dimensione a ridosso di un ostacolo si scosta e non ci sale sopra", firmato, non mandato. Albero pulito.

## Che cosa c'è

- **`frame/PortalArrival.settle`**: al posto delle tre altezze intere, l'espressione del design del pesante §13, parola per parola, con i suoi due margini (`deflate(1.0E-7)` sulla guardia, `inflate(1.0E-6)` sulla zona in cui si cerca). `w` e `h` si leggono dal riquadro (`getXsize`, `getYsize`), perché in `EntityDimensions` sono un campo su 1.20.1 e un metodo su 1.21.1. Il punto che torna è il centro, i piedi stanno `h / 2` più sotto. Se non trova nulla si resta dove si è.
- **`frame/SuitTick`**: `lastPos` si prende dopo `settle`, dal posto nuovo.
- **I Javadoc**: i due chiesti (`settle`, senza le tre altezze e senza il tappeto accanto al portale; `SuitTick`, "ritorno dall'End, su 1.21.1 solo il primo"), e tre testi lì accanto che il codice nuovo rendeva falsi: la classe `PortalArrival`, il metodo `SuitTick.tick` ("tira fuori dal pavimento") e il commento accanto a `settle` ("cambia solo l'altezza").
- **I test** (`gametest/HeavyFrameGameTests`): i due nuovi; le due misure con il tappeto; `distanceTo(…) < 1e-6` per ogni posto che esce da `settle`. `equals` resta dove non ci si deve muovere.
- **I documenti**: design del pesante §12.14 e §13, `docs/compat.md`, `docs/test-in-gioco/m4p2-pesante-banco-e-stazione.md:54`.

I numeri del design tornano tutti, senza toccare una tolleranza.

## Che cosa provano i test

I due nuovi hanno un aiuto comune, `assertArrivesAside`, e girano con le due corporature. Chi arriva dal Nether in piedi, con i piedi sul pavimento e un ostacolo a 0,3:

1. finisce 0,1 più in là, alla stessa altezza;
2. è subito a carponi, con gli occhi fuori dai blocchi;
3. nei quattro tick dopo, da fermo, consuma come chi sta fermo (0 RE con il telaio di oggi, 1 con il pesante): è la prova della riga di `lastPos`;
4. dopo il tick del gioco è ancora lì, in piedi accanto alla colonna e a carponi nella stanza bassa, con gli occhi fuori dai blocchi.

**Un caso in più**, dentro `arrivalInsideTheFloorIsLiftedOntoIt`, senza un test in più: la barca rimasta nel portale d'arrivo, da 1,95 sotto e con i piedi già sul pavimento. Il design lo dice in una parentesi ("anche quando è il posto dov'era già"), e `docs/compat.md` diceva il contrario ("ci si ritrova sopra"): cambiandolo ho voluto una prova.

## TDD

Tutto il rosso è su `1.21.1-neoforge`, con `bash .../modelli/posto.sh bash tools/run_gametests.sh 1.21.1-neoforge`.

**Rosso sul codice di prima** (`rosso-1.21.1-neoforge.txt`): `3 required tests failed`, come atteso.

| Test | Messaggio (in breve) |
|---|---|
| `arrivalInsideTheFloorIsLiftedOntoIt` | `arrived with the feet -1.95 from the floor … beside a carpet, the player is at (…, -56.0, …), expected on the floor, 0.1 away from the carpet` (pavimento a −57) |
| `arrivalBesideAColumnStaysOnTheFloor` | `STANDARD arrived with the feet on the floor at (…, -59.0, …), 0.3 from an obstacle: the player is at (…, -57.0, …)`: in cima alla colonna |
| `arrivalAgainstTheWallOfALowRoomStaysInside` | lo stesso, `the player is at (…, -56.0, …)`: sul tetto |

**Rosso con le due corporature e con un difetto alla volta** (`rosso-difetti-1.21.1-neoforge.txt`). Un test si ferma al primo errore, quindi per queste corse uno script (`patch_prova.py`) glieli faceva raccogliere tutti; poi i sorgenti sono tornati com'erano, con le impronte uguali.

| Difetto | Che cosa cade |
|---|---|
| codice di prima | colonna +2 e stanza +3, STANDARD e HEAVY; tappeto +1 da −1,95 e da −2; barca +1 da −1,95 e da 0 |
| `r.lastPos = pos` dopo `settle` | i due nuovi: `STANDARD drained 1 RE standing still where he arrived: the move aside was counted as walking`, `HEAVY drained 5 RE …` (attesi 0 e 1) |
| senza `setPose(SWIMMING)` | tutti e tre: `pose=STANDING … in a wall true` nella stanza bassa con il telaio di oggi, e sotto il soffitto del portale |
| chi non cambia posto non prende la posa | la sola barca, piedi già sul pavimento: `in STANDING and after the game's tick: pose=STANDING … in a wall true` |

**Verde** sull'albero del commit, sotto.

## Il calcolo fuori dal gioco

Mentre il posto era occupato ho rifatto i conti con le classi di collisione del gioco e un mondo finto (`calcolo/`), questa volta anche con quelle di 1.20.1:

- i casi del design (colonna, stanza, tappeto, affondato) danno gli stessi numeri nelle due versioni, vicino all'origine e a x 14 547 990, dove il server di test mette le strutture;
- 184 800 arrivi da portali del Nether per versione, con blocchi a caso accanto: 58 300 spostati, tutti dove li metteva la regola di prima (scarto massimo 6e-14);
- `findFreePosition` ha lo stesso bytecode nei quattro jar.

## Fine task

Sull'albero del commit, con la stessa impronta (`fine-task.txt`):

- build e `collectJar` delle quattro varianti: `BUILD SUCCESSFUL`;
- JUnit: 589 su ognuna delle quattro varianti, 0 falliti;
- `OK sources`, `OK jars`, `OK data`, `OK art`, `OK arm_measure`, `OK passi`, `OK measure_lib`, `OK suit_reference: 49 casi`;
- `tools/client/film.py --selftest`: **saltato**, il file in questo checkout non c'è ancora;
- `bash tools/run_gametests.sh`:

      OK 1.20.1-forge: 355 test obbligatori passati, nessun avviso fuori elenco
      OK 1.20.1-fabric: 355 test obbligatori passati, nessun avviso fuori elenco
      OK 1.21.1-fabric: 355 test obbligatori passati, nessun avviso fuori elenco
      OK 1.21.1-neoforge: 355 test obbligatori passati, nessun avviso fuori elenco

I JUnit sono girati alle 18:30-18:31; nell'ultima build Gradle non li ha rifatti, perché dopo erano cambiati solo commenti. Conto: 353 + 2 = 355, come atteso. `src/main/resources`, `tools/log_allowlist.txt` e `graphify-out/` non cambiano.

## File cambiati

`frame/PortalArrival.java`, `frame/SuitTick.java`, `gametest/HeavyFrameGameTests.java`, `docs/superpowers/specs/2026-12-11-exoframe-pesante-design.md`, `docs/compat.md`, `docs/test-in-gioco/m4p2-pesante-banco-e-stazione.md`. Il grafo in `graphify-out/` è indietro rispetto a questi file: lo aggiorna chi coordina.

## Da sapere

- **`docs/compat.md`, per chi unisce i testi.** La voce di `PortalArrival` si accorcia e cambia coda nel titolo: "… a ridosso di un ostacolo — che cosa resta". Ho toccato anche due frasi della voce dopo ("Un portale che cambia dimensione appena lo si tocca"): descrivevano dove la regola trova posto, e ora cerca anche di lato. La stima dello 0,2 % che sta lì è di prima e non l'ho rifatta: lo dice.
- **Che cosa resta**, scritto in `docs/compat.md` [calcolo], e non è nuovo: dove di lato non c'è posto si finisce ancora sopra, entro tre blocchi. Il caso meno ovvio è il pesante che arriva a mezz'aria in una stanza alta 2, con i piedi a più di 0,35 dal pavimento: va sul tetto, perché la ricerca non guarda mai in giù. È l'espressione del design, e non l'ho cambiata.
- **Design del pesante §13**: l'inizio di "chi riapre `PortalArrival`, `SuitTick` o `Handouts`" ora dice che il primo rimedio è fatto. Il Task 5 tocca lo stesso paragrafo.
- **Fuori dal mio elenco, non toccato**: il Javadoc di `compat/FrameAttributes.java:14` ha la stessa imprecisione corretta in `SuitTick` (ogni ritorno dall'End fra gli oggetti nuovi; su 1.21.1 solo il primo).
- Il viaggio dal portale nel client vero non si è rifatto, come dice il brief.
