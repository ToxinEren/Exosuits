# Task 5b - Il riquadro del client in movimento: rapporto

**Stato: DONE.** Commit `a6a1097` e `8c55ee9` sul ramo `m4p2-banco`, sopra la base `567c78f`, firmati, non inviati. Il secondo sposta il limite di `bordo` sulla x (sezione in fondo); il resto del rapporto e' del primo. Le prove citate stanno in `task-5b-prove/`.

## Che cosa c'e' di nuovo

- **`AimLog`**: con la stessa proprieta' di sviluppo il client scrive, accanto alla riga `Aim`, la riga `Move pose=<POSA> pos=<x>,<y>,<z>` (quattro decimali, `Locale.ROOT`) a ogni tick in cui la posa o la posizione cambiano. La riga `Aim` non cambia.
- **`m4p1_shots.sh`**: i tre `fill` e i passi delle due gallerie lasciano la A (creativa) e stanno nella C (sopravvivenza), subito dopo la preparazione e prima dei bersagli, con lo stesso pesante addosso, gli stessi tempi del Task 5a e gli stessi controlli `execute if|unless`. Testata e commenti dei passi rinumerati (la A ha 11 passi, la C 6).
- **Il controllo `bordo`** (i controlli sono ora 15): legge `percorso/client.log` dalla riga `Move` del `tp` della seconda galleria alla prima `CROUCHING`, estremi compresi, con i criteri del brief. Le quattro costanti (`EDGE_*`) stanno accanto alle altre soglie.
- **I testi**: la frase "Il riquadro del client in movimento non ha un controllo che possa fallire" non c'e' piu', ne' nello script ne' nel README; `mosso` rimanda a `bordo`; riga di `bordo` nella tabella del README; riga `Move` in `EXO_SHOT_AIM_LOG` (README e `client_shot.sh`); durate e intervallo di `torso` nuovi.

## TDD

**JUnit, rosso** (`rosso-1-compilazione.txt`): `./gradlew --console=plain :1.21.1-neoforge:build` con il test nuovo e senza `AimLog.move`:

```
> Task :1.21.1-neoforge:compileTestJava FAILED
AimLogTest.java:49: error: cannot find symbol
  symbol:   method move(String,double,double,double)
BUILD FAILED
```

Atteso: il metodo non esisteva. **Verde**: stesso comando con `AimLog.move`, `BUILD SUCCESSFUL`, 493 JUnit (erano 492).

**`bordo`, rosso senza la riga** (`rosso-2-senza-riga-move.txt`): lo script nuovo, con `M4P1_SOLO_CONTROLLI=1`, su una copia della cartella buona del Task 5a, che non ha righe `Move`: 14 `ok`, `KO bordo: nessuna riga Move con pos=22.5000,-60.0000,10.5000`, uscita 1.

**La logica su dodici log finti** (`bordo-log-finti.txt`): due buoni (prefissi di NeoForge e di Fabric) e dieci guasti (senza partenza, senza arrivo, mai arrivato al bordo, x oltre 23,65, y diversa...): dodici esiti giusti.

**Nel client vero**, `EXO_ACCEPT_EULA=true bash tools/client/m4p1_shots.sh <variante> <cartella>`:

| Corsa | Esito | `bordo` | Durata (A, B, C) |
|---|---|---|---|
| 1.21.1-neoforge (`verde-neoforge.txt`) | uscita 0, 15 `ok` | `ok`: 13 righe, x al massimo 23.6000, y -60.0000 | 426 s (195, 81, 132) |
| 1.20.1-fabric con il difetto (`rosso-3-difetto-fabric.txt`, `difetto.diff`) | uscita 1, `KO mira` e `KO bordo` | `KO`: 62 righe, x al massimo 23.6634, y -60.0000 e -59.9375 | 393 s, la C si ferma prima |
| 1.20.1-fabric, tolto il difetto (`verde-fabric.txt`) | uscita 0, 15 `ok` | `ok`: 13 righe, x al massimo 23.6000, y -60.0000 | 430 s (194, 82, 130) |

Con il difetto il controllo sul server allo stesso bordo passa e `mosso` e' `ok`: e' il guasto che finora non si vedeva. Il percorso si ferma piu' avanti, al coniglio da accovacciati (il client resta `STANDING` sotto le lastre e mira a terra), come il brief prevedeva; per questo cade anche `mira`. Il difetto e' tolto: `SuitSize` non e' nel commit.

**Copie guaste della cartella buona** di 1.21.1-neoforge (`copie-guaste.txt`): senza righe `Move`, e con `Move pose=STANDING pos=23.7080,-59.9375,10.5000` prima di `CROUCHING`: uscita 1, `KO` solo `bordo`, tutte e due. La copia non toccata: uscita 0.

Gli scatti delle due corse buone li ho guardati (`scatti-*.jpg`): come li descrive il README. Le gallerie non si vedono piu' negli scatti della A; si vedono sullo sfondo di uno dei tre scatti finali della C, che nessun controllo misura.

## Comandi di fine task (`fine-task.txt`)

- Le quattro `build` e i quattro `collectJar`: `BUILD SUCCESSFUL`. JUnit 493 per variante, 0 falliti, errori o saltati.
- `check_sources.sh` `OK sources`; `check_jars.sh` `OK jars`; `check_data.sh` `OK data`; `check_art.sh` `OK art`; `arm_measure.sh --selftest` `OK arm_measure`; `client_shot.sh --selftest` `OK passi`.
- `run_gametests.sh`:

```
OK 1.20.1-forge: 310 test obbligatori passati, nessun avviso fuori elenco
OK 1.20.1-fabric: 310 test obbligatori passati, nessun avviso fuori elenco
OK 1.21.1-fabric: 310 test obbligatori passati, nessun avviso fuori elenco
OK 1.21.1-neoforge: 310 test obbligatori passati, nessun avviso fuori elenco
```

- `tools/log_allowlist.txt` e le configurazioni dei mixin come su `main`. `graphify-out/` non toccato (stesse somme dell'inizio).

## File cambiati

`client/AimLog.java`, `client/AimLogTest.java`, `tools/client/m4p1_shots.sh`, `tools/client/client_shot.sh` (solo il commento), `tools/client/README.md`, e **`docs/compat.md`, che non e' nell'elenco del task**: due frasi che il task rendeva false o incomplete (che cosa aggancia `AimLog.register()`; chi prova la grandezza del pesante in movimento, che era solo la checklist).

## Da sapere

1. **(Chiuso da `8c55ee9`, vedi in fondo.) La soglia sulla x e' stretta; il controllo regge sulla y.** Il piano aspettava un client guasto che salta fino a 23,708. Qui, dopo il primo urto a 23,6634, il ciclo e' 23,6000, 23,6196, 23,6539: solo 0,004 oltre la soglia di 23,65. La y pero' lo vede sempre, perche' oltre 23,6 il client ci arriva solo salendo sul tappeto (-59,9375). Ho tenuto il 23,65 del piano e l'ho scritto nella testata e nel README. Se si vuole che anche la x regga da sola, 23,61 basterebbe: un client giusto si ferma a 23,6000 esatti sulle due varianti misurate. Decide chi coordina.
2. **`bordo` guarda solo il pesante in piedi.** Accovacciato e a carponi la grandezza del client la prova `mira`, da fermo. E' scritto nella testata e nel README.
3. **Misurate due varianti su quattro**: 1.20.1-forge e 1.21.1-fabric le fa il Task 9, che completa anche durate e intervallo di `torso`. Quell'intervallo ora dice da 5263 a 8986, i valori delle due corse di questo task; il conto cambia da una corsa all'altra (4527 nel Task 5a, sempre su 1.21.1-neoforge).
4. **Dopo la corsa su 1.21.1-neoforge nei due script sono cambiati solo commenti** (confrontati senza le righe di commento: uguali); i controlli rifatti con lo script finale su una copia danno le stesse righe.
5. **Testi rimasti indietro, di altri task (10a e 10b), non toccati**: `README.md` riga 41 (i soffitti nell'esecuzione con la mano destra, "quattordici controlli", "circa sette minuti e mezzo") e `docs/test-in-gioco/m4p1-pesante-dentro-e-fuori.md` riga 48 (i soffitti fra le esecuzioni in creativa, "quattordici controlli").
6. (Chiuso da `8c55ee9`.) Il commento di `tools/client/shot.init.gradle` (riga 7) nomina solo la riga `Aim`: vero ma incompleto, fuori dall'elenco, non toccato.
7. **Il grafo e' indietro rispetto al codice**: `AimLog` ha due metodi nuovi (`move`, `write`) e il campo `last` e' diventato `lastAim` e `lastMove`.

## Per il Task 7

La cartella intera della corsa verde su 1.21.1-neoforge: `<scratchpad>/m4p2/t5b/m4p1-neoforge` (con `mancino/` e `percorso/`). Non l'ho modificata: le prove guaste sono su copie.

## Aggiunta: il limite sulla x a 23,61 (commit `8c55ee9`)

Decisione di chi coordina, dopo il primo rapporto. Cambiano `tools/client/m4p1_shots.sh` (una riga di codice, `EDGE_MAX=23.61`, e i suoi commenti), la riga di `bordo` in `tools/client/README.md` e il commento di `tools/client/shot.init.gradle`, che ora nomina anche la riga `Move`.

**Perche' 23,61.** Il client giusto si ferma a 23,6000 per geometria (24 meno meta' di 0,8), misurato nelle due corse buone. Il client guasto, al primo passo sul tappeto, e' gia' a 23,6196, poi a 23,6539 (23,6634 al primo urto): 23,61 sta a meta' fra 23,6000 e 23,6196. I testi lo dicono con questi valori.

**Prove, senza corse nuove del client**, con `M4P1_SOLO_CONTROLLI=1` su copie (le tre cartelle delle corse vere non sono cambiate, compresa quella per il Task 7):

| Cartella | Limite 23,65 (le prime tre dalle corse vere, le altre in `limite-prima.txt`) | Limite 23,61 (`limite-dopo.txt`) |
|---|---|---|
| Buona, 1.21.1-neoforge | `ok` | `OK`, 15 `ok`, `ok bordo` |
| Buona, 1.20.1-fabric | `ok` | `OK`, 15 `ok`, `ok bordo` |
| Difetto, 1.20.1-fabric | `KO bordo` | `KO bordo` |
| Difetto, ogni y riscritta a -60.0000 (solo la x) | `KO`, per 0,0134 al primo urto e 0,0039 nel ciclo | `KO` |
| Difetto, la x fermata a 23.6000 (solo la y) | `KO` | `KO` |

Nelle copie del difetto cade anche `mira`, come nella corsa vera, perche' il percorso si era fermato.

Sul log vero, quindi, anche il limite di prima dava `KO` sulla sola x, ma di poco: 18 righe su 62 lo passavano, ora 34. La differenza la mostrano i log finti, che ho portato a quindici casi: con x al massimo 23.6196 (il client rimandato indietro gia' dopo il primo passo) e y -60.0000 il limite di prima diceva `ok`, quello nuovo dice `KO`; lo stesso a 23.6101; a 23.6100 e' `ok`. Con il limite nuovo quindici esiti giusti su quindici, con quello di prima due sbagliati.

**Comandi:** `check_sources.sh` `OK sources`; `client_shot.sh --selftest` `OK passi`; `git diff --check` pulito. Niente build ne' test in mondo: sotto `src/` non cambia nulla.

**Resta indietro, non toccato:** il design dell'exoframe pesante, riga 461 (§12), dice ancora 23,65 e il salto fino a 23,708. E' un testo dei Task 10a e 10b.
