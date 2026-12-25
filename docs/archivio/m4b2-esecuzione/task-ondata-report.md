# Ondata di correzioni, prima metà: i rilievi 1 e 2

Stato: DONE, verifica di fine task a posto. Checkout `<scratchpad>/m4b2/cloni/ondata`, ramo `m4b2-ondata`, base `b79b401`, nulla spinto.

| Commit | Che cosa |
|---|---|
| `2391eaf` | client: il suggerimento di un widget non copre la riga dei costi della stazione |
| `7e12385` | station: il test in mondo del telaio senza pezzi prova anche una tinta e "applica" |
| `c0cd447` | tools: m4b_shots.sh guarda che il suggerimento di "applica" non copra la riga dei costi |

Le prove stanno in `task-ondata-prove/`, accanto a questo file.

## Rilievo 1: il suggerimento non copre più la riga dei costi

**Codice.** `StationLayout.tooltipY(mouseY, lines)` rende l'ordinata da dare a `renderComponentTooltip`: quella del mouse, o più in alto quanto basta perché il fondo del riquadro non passi la cima di `COST_ROW` (y 205). `StationScreen.renderContent` la usa per ogni suggerimento, senza un caso a parte per "applica".

**Da dove vengono i numeri.** Letti con `javap` nei quattro jar, uguali: il testo comincia 12 pixel sopra l'ordinata, è alto 10 per riga (8 se la riga è una sola), il riquadro ne esce di 4. Lo scatto rosso li conferma al pixel: con il puntatore a y 194 e tre righe il riquadro finisce a y 216, 11 righe dentro la riga dei costi.

**JUnit** (uno in più, da 588 a 589): `StationLayoutTest.tooltipsNeverCoverTheCostRow`. Prova ogni ordinata della schermata, quindi anche quelle dei tre "applica" e dei tre "salva", da 1 a 13 righe: il fondo è quello del gioco, o 205 se lo passerebbe. È un metodo solo perché la regola è una.

**Sequenza.** Il preset 3 del file di partenza è blu con il secondario ciano. Nel passo 17, dopo `colore-livello` e con zero tinte, due scatti con il puntatore su "applica" della riga 3: `tinte-mancanti` a cursore vuoto e `tinte-mancanti-cursore` con una farina d'ossa sul cursore, che poi `clear` toglie. Il controllo nuovo `tinte-mancanti` vuole nella riga dei costi almeno 420 pixel rossi (misurati 840) e 0 pixel diversi fra i due scatti. Scatti e controlli sono 21 e 21 (erano 19 e 20); i numeri dei passi non cambiano.

**Due differenze da "Deciso".**
- Due colori e non tre nel preset 3. `preset_file.py` scrive una coppia sola per preset: il terzo colore voleva una grammatica nuova, con il suo selftest. Con due colori "applica" vuole lo stesso dieci tinte, la riga dice "Dyes: 10, you lack 10" e il codice di prima fa cadere il controllo. In cambio, sul codice di prima il riquadro sfiora l'ultima cifra e non la nasconde: il caso esatto del rilievo ("you lack 1") non è in uno scatto.
- Il controllo guarda tutta la riga dei costi (`COST_RECT`, 260x38+518+448), che lo script ha già, e non la sola vaschetta: è un poco più severo.

## Rilievo 2: il telaio senza pezzi

`PresetGameTests.bareFrameDoesNotSave` ha tre menu nello stesso tick, con sette lime, sette blu e il preset 1 pieno: 100 (salva), "All" e 37 (lime sul primario), 96 (applica). Tutti `REFUSED`; preset, tinte e telaio restano, nessuna risposta e nessun suono. Nessun metodo nuovo: 353. Il nome del test resta, perché `docs/compat.md:289` lo cita.

## Il rosso e il verde

| Prova | Rosso | Verde |
|---|---|---|
| JUnit, `./gradlew :1.21.1-neoforge:test --tests '*StationLayoutTest'` | con `tooltipY` che rendeva `mouseY`, cioè il comportamento di prima: `the bottom with the mouse at y 84 and 13 lines ==> expected: <205> but was: <206>` (24 test, 1 fallito) | 24 su 24 |
| `m4b_shots.sh 1.21.1-neoforge` intera | stesso codice: cade solo `tinte-mancanti`, 1200 pixel diversi in 58x22+720+448, gli altri 20 ok | 21 ok |
| In mondo, 37 su un telaio senza pezzi | difetto messo in `StationPaint.paint`: `button 37 of test-mock-player gave DONE, expected REFUSED` | 353 su 353 |
| In mondo, 96 su un telaio senza pezzi | difetto messo in `StationPaint.applyPreset`: `button 96 of test-mock-player gave DONE, expected REFUSED` | 353 su 353 |

I due difetti servivano perché il server rifiutava già. Sono tolti: `git diff` su `StationPaint.java` è vuoto.

**Le corse intere del client**, 21 controlli ok e uscita 0:

| Variante | Durata | Di cui l'esecuzione |
|---|---|---|
| 1.21.1-neoforge | 245 s | 201 s |
| 1.20.1-forge | 267 s | 219 s |

Le due corse sono di prima dei commit: dopo sono cambiati solo commenti e documenti. Le durate cadono negli intervalli già scritti (232-268 e 194-243 s), che quindi restano. I due scatti nuovi li ho guardati a grandezza piena sulle due varianti: dentro la schermata sono uguali al pixel, il riquadro finisce sopra la riga dei costi e "Dyes: 10, you lack 10" si legge intero. Fra prima e dopo la correzione, nella schermata cambia solo `tinte-mancanti` (`prima-e-dopo.txt`).

**Scatti falsi** (`falsi-ondata.sh`, esiti in `falsi.txt`), ognuno fa cadere solo `tinte-mancanti`:

| Scatto falso | Misura |
|---|---|
| quello del codice di prima | 1200 pixel diversi |
| la riga dei costi vuota in tutti e due | rosso 0 |
| la riga vuota solo con l'oggetto sul cursore | 1196 pixel diversi |
| la riga di tinte che bastano (da `preset-prova`) in tutti e due | rosso 0 |
| riquadro più basso di un pixel della schermata | 116 pixel diversi |

`preset-file`, rimisurato con il preset nuovo: 960 pixel blu, come prima, soglia 480 invariata. Le sue quattro prove false del task 10, rifatte sulla corsa nuova, fanno cadere ancora solo lui (`falsi-preset-file.txt`). Le altre prove false di quel compito non le ho rifatte: quei controlli non sono cambiati.

## Verifica di fine task

`posto.sh bash verifica.sh <checkout> <cartella> 589 353` su `c0cd447`, albero pulito prima e dopo: **VERIFICA A POSTO** (`verifica.txt`).

- Build e `collectJar` delle quattro varianti: uscita 0.
- JUnit: 589 test su ognuna delle quattro varianti, 0 falliti, in errore o saltati.
- In mondo:
  - `OK 1.20.1-forge: 353 test obbligatori passati, nessun avviso fuori elenco`
  - `OK 1.20.1-fabric: 353 test obbligatori passati, nessun avviso fuori elenco`
  - `OK 1.21.1-fabric: 353 test obbligatori passati, nessun avviso fuori elenco`
  - `OK 1.21.1-neoforge: 353 test obbligatori passati, nessun avviso fuori elenco`
- `check_sources`, `check_jars`, `check_data`, `check_art` e i selftest di `arm_measure`, `client_shot`, `measure_lib` e `suit_reference`: tutti uscita 0.
- `python3 -I tools/client/preset_file.py --selftest`: `OK preset_file: 34 casi`.

Le due righe `fatal: bad revision 'origin/main..HEAD'` sono quelle attese in un clone.

## File cambiati

- `src/main/java/com/toxineren/exoframes/client/StationLayout.java`, `StationScreen.java`
- `src/main/java/com/toxineren/exoframes/gametest/PresetGameTests.java`
- `src/test/java/com/toxineren/exoframes/client/StationLayoutTest.java`
- `tools/client/m4b_shots.sh`, `tools/client/README.md`
- `docs/superpowers/specs/2026-11-19-m4-stazione-design.md`: una frase in §21.4, punto 6, e i numeri di §21.9

Nessun file in `src/main/resources/` o `tools/art/`, e nessuna classe del disegno della tuta.

## Limiti e cose viste, lasciate come sono

- `m4b_shots.sh` è girata su 1.21.1-neoforge e 1.20.1-forge, come chiesto. Sulle due Fabric la sequenza nuova non è mai girata: lì la regola del riquadro è letta solo nel bytecode.
- Nella schermata degli scatti di riferimento della stazione la riga del preset 3 adesso è blu e ciano: rifacendoli, ogni scatto con la schermata aperta cambia lì.
- Su Forge e NeoForge il gioco manda a capo una riga più larga dello spazio che ha (circa 243 pixel con l'interfaccia a 320x240). `tooltipY` conta le righe prima di quel taglio. Nessun testo inglese dei widget vicini alla riga dei costi ci arriva (al più circa 190 pixel); una traduzione molto più lunga potrebbe.
- Il nome di un oggetto sotto il puntatore, nella barra della schermata, può ancora coprire per poco una risposta della stazione: è il suggerimento degli slot, che disegna il gioco e non `renderContent`. L'ho dedotto dalle coordinate, non provato.
- `README.md:43`, nella radice, descrive ancora `m4b_shots.sh` della parte 4b-1 ("nove controlli", "da tre a quattro minuti"). Il piano della parte dice ancora 588 JUnit, diciannove scatti e venti controlli. Sono fuori dal mio elenco.
- Il grafo del codice è indietro: mancano `StationLayout.tooltipY` e il test nuovo.


# Ondata di correzioni, seconda metà: i rilievi da 3 a 9, sugli strumenti

Stato: DONE. Stesso checkout e stesso ramo, sopra `c0cd447`, nulla spinto. `src/` non è cambiata.

| Commit | Rilievo | Che cosa |
|---|---|---|
| `72f3759` | 7 | tools: client_shot.sh non perde il file di config o di preferenze di una corsa di prima |
| `813e2a5` | 9 | tools: la prova di measure_lib.sh non eredita `<SEQUENZA>_SOLO_CONTROLLI` |
| `27ae03a` | 4 | tools: server.sh non prende un server che si e' fermato da solo per uno fermato da "stop" |
| `51ba7ab` | 6 | tools: un Ctrl-C su quattro.sh non fa partire la variante dopo |
| `0fd72f6` | 8 | tools: costo e regioni di m4b_shots.sh guardano anche il colore |
| `51f31b2` | 3 | tools: la vernice si misura pezzo per pezzo, nell'anteprima, nel mondo e sul pesante |
| `289a125` | 5 | tools: m4b_shots.sh guarda che la tuta dipinta alla stazione resti dipinta addosso |
| `2449975` | 3 e 5 | tools: la durata di m4b_shots.sh con i controlli pezzo per pezzo (solo parole) |

`m4b_shots.sh` ha 21 scatti e 22 controlli, `m4p2_shots.sh` sempre 7 controlli, `prova.sh` 55 casi. Le prove stanno in `task-ondata-prove/seconda/`.

## Rilievo 3: la vernice si misura pezzo per pezzo

**Di chi è ogni pixel.** L'ho chiesto al gioco, con due corse di misura fuori dalle sequenze su 1.21.1-neoforge (`strumenti/misura-pezzi.sh` e `strumenti/misura-secondario.sh`; i numeri nei tre `pezzi-*.txt`):
- la tinta in prova con un pezzo scelto alla volta, sul telaio di oggi, sul suo secondario e sul pesante;
- un telaio dipinto davvero tranne un pezzo alla volta, nell'anteprima e nel mondo.

I pezzi non si sovrappongono mai e insieme fanno il totale. `mappa-dei-pezzi.png` li mostra colorati, con i riquadri dei controlli sopra.

**I controlli.** `by_piece`, nuovo in `measure_lib.sh` e con il suo caso nella selftest, misura il riquadro di ogni pezzo e lo confronta con il suo minimo, metà della misura. Lo usano `prova-colore` (sei pezzi), `regioni` (i quattro che hanno un secondario), `mondo` (sei) e `prova-pesante` (sei). Nessun riquadro prende un pixel di un altro pezzo. `mondo` vuole anche un riquadro di almeno 175x210, e `PRESET_MIN` passa da 480 a 810: queste soglie non sono la metà della misura, e lo script dice perché.

Quanti insiemi di pezzi rimasti com'erano passano, a calcolo sulle maschere dei pezzi (`insiemi.txt`):

| Controllo | Insiemi possibili | Passavano | Passano |
|---|---|---|---|
| `prova-colore` | 63 | 31 | 0 |
| `regioni` | 15 | 7 | 0 |
| `mondo` | 63 | 31 | 0 |
| `prova-pesante` | 63 | 29 | 0 |

**Differenze da "Deciso" e dai numeri dei lettori**, tutte misurate:
- **`regioni`, le braccia.** I due riquadri del secondo lettore (34x19+609+111 e 34x19+733+111) stanno sulle spalle, che sono del torso: hanno 382 e 371 pixel suoi e nessuno delle braccia. Con quelli passerebbe ancora un braccio, o tutti e due. Il secondario delle braccia sta più in basso: 34x85+611+152 e 34x85+731+152, 480 pixel ciascuno.
- **`mondo`, sei riquadri e non tre.** Con i tre proposti passerebbe ancora un braccio, o tutti e due. In più i due delle gambe prendono 236 pixel del torso ciascuno.
- **`prova-colore`.** I riquadri del primo lettore prendono pixel del torso: 651 e 630 quelli delle gambe, 31 quello del braccio a sinistra (il secondo lettore ne contava 14, nel solo braccio). Li ho rifatti con i soli pixel del pezzo.
- **Il torso da solo cadeva già**, al contrario di quanto dice il primo lettore: 6097 pixel contro 7370 nell'anteprima, 3100 contro 3670 nel mondo.

## Rilievo 4: il server che si ferma da solo

In `ferma`, con uscita 0, la console deve avere `Stopping the server`; se manca è KO "il server si e' fermato da solo". Nelle 22 console vere archiviate, contate da me, la riga c'è sempre, una volta sola. Il server finto ha il difetto `crolla`, solo nel primo avvio. Dopo quel KO la corsa si ferma, e il caso di `prova.sh` si aspetta solo quello, come avverte il secondo lettore.

## Rilievo 5: la tuta dipinta addosso

`addosso` vuole in `front.png` almeno 8940 pixel del colore 497211. Guarda tutto lo scatto, che ha l'interfaccia nascosta: da una corsa all'altra il numero cambia meno che sopra la barra. Misurati da 17893 a 18605 in undici corse sulle quattro varianti, 0 con una tuta non dipinta (`addosso.txt`). Vede la tuta tornata bruna, non un pezzo solo: lo dicono la testa dello script e il README, e per questo `back`, `front` e `quarter` sono adesso fra gli scatti da guardare.

## Rilievo 6: Ctrl-C su `quattro.sh`

Se `server.sh` esce con 130 o 143, `quattro.sh` scrive "interrotto" ed esce con lo stesso codice. Il caso di `prova.sh` manda SIGINT a un gruppo suo, con SIGINT rimesso al predefinito: l'avvertenza del secondo lettore era già rispettata. Le uscite sono in testa a `quattro.sh`, e il README degli strumenti lo dice.

## Rilievi 7, 8 e 9

- **7.** `client_shot.sh` rifiuta con uscita 2, prima di avviare, un `EXO_SHOT_SERVER_CONFIG` o un `EXO_SHOT_CLIENT_PREFS` che toglierebbe, e il file resta. I casi nuovi nella selftest sono tre e non due, perché la config sta in due cartelle di esecuzione.
- **8.** `costo` vuole 0 pixel FF5555 in `tinta-prova`. `regioni` vuole il colore della lime anche in `prova-secondario`: almeno 830, misurati 1675.
- **9.** La selftest di `measure_lib.sh` toglie ogni variabile che finisce in `_SOLO_CONTROLLI` prima di far partire le sequenze, quindi anche quelle che verranno.

## Il rosso e il verde

| Rilievo | Rosso, con gli script di prima | Verde |
|---|---|---|
| 4 | `prova.sh`: `KO crolla, 1.21.1-neoforge: uscita 0 e non 1`; lo script finiva con `OK 1.21.1-neoforge: 34 controlli` | `ok crolla`, uscita 1 |
| 6 | `prova.sh`: `uscita 1, e la variante dopo e' partita, e non dice di essere stato interrotto` | uscita 130, in `server.txt` una variante e "interrotto" |
| 7 | `client_shot.sh --selftest`: tre `FAIL`, "file sparito" | `OK passi` |
| 9 | `measure_lib.sh --selftest` con `M4B_`, `M3D_` o `M4P2_SOLO_CONTROLLI=1`: `FAIL: … non chiama client_shot.sh` | `OK measure_lib` |
| 3, `by_piece` | tre difetti messi in una copia (non guarda il minimo, vuole più del minimo, legge il nome sbagliato): `FAIL: by_piece` (`by_piece-difetti.txt`) | `OK measure_lib` |

`prova.sh` intera: `OK server.sh: 55 casi, tutti come attesi`, 335 s (`prova-sh.txt`).

**Scatti falsi** per i rilievi 3, 5 e 8 (`falsi-8.txt`, `falsi-35.txt`, `falsi-35p.txt`): copie di una corsa buona di 1.21.1-neoforge, rifatte con i soli controlli di prima e di adesso. Dove la colonna di mezzo dice "nessuno", lo script di prima usciva con 0.

| Falso | Cadevano | Cadono |
|---|---|---|
| la corsa buona | nessuno | nessuno |
| le gambe non dipinte; le gambe e un braccio | nessuno | `prova-colore`, `mondo` |
| un pezzo solo non dipinto: elmo, ogni braccio, ogni gamba | nessuno | `prova-colore`, `mondo` |
| il torso solo non dipinto | `prova-colore`, `regioni`, `mondo` | gli stessi |
| solo nel mondo, con l'anteprima buona: elmo, ogni braccio, ogni gamba, le due braccia, dipinto il solo torso | nessuno | `mondo` |
| solo nel mondo: il torso | `mondo` | `mondo` |
| solo nel mondo: i piedi, o i due lati, dove cade la sola grandezza del riquadro | nessuno | `mondo` |
| tre caselle spente nelle righe 1 e 3 dei preset | nessuno | `preset-salva`, `preset-file` |
| una casella lime spenta; una casella blu spenta | nessuno | `preset-salva`; `preset-file` |
| il secondario senza l'elmo, un braccio, l'altro, tutti e due | nessuno | `regioni` |
| il secondario senza il torso | `regioni` | `regioni` |
| il secondario in un'altra tinta | nessuno | `regioni` |
| la riga dei costi di chi non ha tinte; il conto in rosso | nessuno | `costo` |
| `front` di una tuta non dipinta | nessuno | `addosso` |
| pesante: le due gambe; ognuno dei sei pezzi | nessuno | `prova-pesante` |

## Le corse intere del client

| Sequenza | Variante | Durata | Di cui l'esecuzione | Controlli |
|---|---|---|---|---|
| `m4b_shots.sh` | 1.21.1-neoforge | 273 s | 204 s | 22 ok, uscita 0 |
| `m4b_shots.sh` | 1.20.1-forge | 281 s | 209 s | 22 ok, uscita 0 |
| `m4p2_shots.sh` | 1.21.1-neoforge | 237 s | 218 s | 7 ok, uscita 0 |
| `m4p2_shots.sh` | 1.20.1-forge | 238 s | 215 s | 7 ok, uscita 0 |

- Tre delle quattro corse sono partite prima dei commit dei rilievi 3 e 5, dallo stesso albero: dopo sono cambiati solo commenti e documenti (confrontato, tolti i commenti).
- I ventuno scatti di `m4b_shots.sh` sono uguali al pixel a quelli delle corse buone di prima, sulle due varianti (`corse/confronto.txt`).
- `back`, `front` e `quarter` li ho guardati a grandezza piena sulle due varianti: la tuta indossata è in lime, tutta. Ho guardato anche `prova-pesante` sulle due varianti e, su forge, `dipinto-nel-mondo` e le schermate della vernice.
- I soli controlli di `m4b_shots.sh` durano 60 s; con quelli di prima erano 41-44 s, nelle corse di chi coordina sulle due Fabric.

**Le due Fabric.** Controlli nuovi rifatti su copie delle cartelle di chi coordina, più quelle di neoforge e forge (`varianti.txt`): 22 ok e 7 ok su tutte e quattro. Le dodici righe della vernice e quella di `prova-pesante`, con i numeri di ogni pezzo, sono identiche sulle quattro varianti. Fa eccezione `addosso`, che cambia da una corsa all'altra.

## Verifica di fine task

Su `2449975`, albero pulito prima e dopo (`fine-task.txt`): `check_sources`, `check_data`, `check_art` e le selftest di `arm_measure`, `client_shot`, `measure_lib`, `suit_reference` (49 casi) e `preset_file` (34 casi), tutte uscita 0. `git diff --stat c0cd447 -- src` è vuoto. La build delle quattro varianti non l'ho rifatta: è di chi coordina.

## File cambiati

- `tools/client/client_shot.sh`, `measure_lib.sh`, `m4b_shots.sh`, `m4p2_shots.sh`, `README.md`
- `tools/server/server.sh`, `quattro.sh`, `server_finto.py`, `prova.sh`
- `tools/README.md`: la frase su Ctrl-C in "Server dedicato"
- `docs/superpowers/specs/2026-11-19-m4-stazione-design.md`: i conti di §21.9 e una frase sulla misura pezzo per pezzo

## Limiti e cose viste, lasciate come sono

- Le maschere dei pezzi vengono da 1.21.1-neoforge. Per le altre tre varianti valgono perché nell'anteprima gli scatti sono uguali al pixel, e nel mondo lo sono i numeri di ogni riquadro.
- I minimi per pezzo vedono un pezzo che non si dipinge, non uno dipinto a metà: se nell'anteprima restassero com'erano le sole spalle, o le sole anche, del torso, `prova-colore` passerebbe.
- La durata scritta per `m4b_shots.sh`, 232-281 s sulle quattro varianti, sulle due Fabric viene dalle corse di chi coordina, che avevano ancora i controlli di prima.
- Un TERM mandato al solo `quattro.sh` lo ferma, ma `server.sh` va avanti fino alla fine della sua variante. Il rilievo parla del Ctrl-C, che il terminale manda a tutti e due.
- Un crollo del server mentre salva, dopo "stop", resta fuori da `server.sh`, come nota il secondo lettore.
- Il grafo del codice è indietro: manca `by_piece`.
