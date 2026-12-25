# Task 10, seconda metà (Step 3, 4 e 5): il controllo `accovacciato`. Rapporto

Checkout `<scratchpad>/m4p3/accovacciato-b`, ramo `m4p3-accovacciato-b`, BASE `b969fcc352bbb0d589f199f73b34e5ce0c41eead`.
Prove citate qui: `task-10b-prove/`, accanto a questo file (gli scatti in `scatti/`). File temporanei: `<scratchpad>/m4p3/t10b/`. Scatti e log delle corse: `<scratchpad>/m4p3/corse/task10/`.

**Stato: finito.** Due commit, firmati, non spinti; `src/` è come nella BASE (`git diff --stat b969fcc… 25c0fd6 -- src` vuoto):

| Commit | Che cosa |
|---|---|
| `2642db2` | tools, client: il pilota accovacciato non esce dal collo della tuta, visto da dietro e di fronte |
| `25c0fd6` | docs: l'oggetto nel pugno del pesante si guarda anche da accovacciato, non solo a beccheggio 35 |

## Che cosa c'è

- **I passi** della A di `tools/client/m4p1_shots.sh`. Nel 7 le due viste del telaio nudo accovacciato, come nel brief: `china-fronte` dopo il `"$VIS"` che segue `finestra-invisibile`, `china-retro` in coda, guardando 30 gradi in giù, ciascuna anche con il pilota invisibile. In fondo al 10, da guardare: `pugno-spada`, `pugno-piccone`, `china-pugno`, `china-oggi`. Otto nomi nuovi in `shots_a`: gli scatti passano da 25 a 33 (29 della A, 4 della B).
- **Il controllo `accovacciato`**, dopo `torso`, tutto in `TORSO_RECT` (66x377+447+0): da dietro al più `TORSO_MAX` (8) pixel diversi; di fronte ogni lato del riquadro entro `ROW_TOL` (2) da `CROUCH_RECT`. I controlli passano da 18 a 19. `CROUCH_RECT` è 50x47+455+306: misurato sulla corsa verde, uguale al calcolato di design §14.13.
- **I testi**: testata dello script e README dei client, con il controllo, i 33 scatti, che cosa rifiuta ciascuna vista e che cosa no (un pilota che scende e non arretra può passare: lo ferma `PilotPoseTest`), i tempi, e senza le frasi non più vere: "Non prova" (il pilota accovacciato e da dietro, l'oggetto solo a beccheggio 35) e "restare accovacciati" in "Cosa non copre".
- **`docs/compat.md:296`**, una frase: l'oggetto nel pugno si guarda negli scatti `pugno-*` "e da accovacciati in `china-pugno`", invece di "a beccheggio 35", che con i due pugni a −20 non è più vero. Il file è fra quelli del task, e la regola del brief è che la riga la corregge chi la rende falsa.

**Deciso con chi coordina durante il task.** Il brief prendeva `china-oggi` da dietro (`180 15`), e `china-pugno` era previsto dalla vista di `pugno-fronte` (−35). Provate nel client: da dietro, nel telaio di oggi, spada e piccone non si vedono nemmeno in piedi, li coprono gli avambracci e il busto (`scatti/oggi-da-dietro.png`, in alto; in basso, con la testa girata, spunta solo la punta della spada); da `pugno-fronte` un oggetto che non sta nel pugno si sposta quasi lungo la linea di vista, e a occhio non si nota. **Tutti e due si prendono quindi di fronte, dal lato del piccone, con la telecamera di `pugno-piccone` (`90 -20`)**, e lo dicono testata e README, con il perché. La frase dello Step 4 diventa: in `china-oggi` spada e piccone nei pugni come in piedi.

## Rosso e verde nel client vero

Sequenza intera, `1.21.1-neoforge`, ciascuna con `EXO_ACCEPT_EULA=true bash …/modelli/posto.sh bash …/t10b/con-guasto.sh <guasto|-> bash tools/client/m4p1_shots.sh 1.21.1-neoforge <cartella>`; `con-guasto.sh` mette il guasto in `src`, esegue e rimette `src` come `HEAD`.

| Corsa | Atteso dal brief | `china-retro` | `china-fronte` | Esito |
|---|---|---|---|---|
| Rosso 1: `crouchDownPx` e `crouchBackPx` a zero (`01-rosso-numeri-a-zero.txt`) | circa 288 px; circa 42x70+459+261 | **288** px, 30x12+465+259 | 1078 px, **42x70+459+261** | `KO` per tutte e due le viste, uscita 1 |
| Rosso 2: il segno di `crouchBackPx` cambiato (`02-rosso-segno.txt`) | solo di fronte: alto 79 dalla riga 274, largo da 58 a 66 | 0 px | 3941 px, **65x80+448+274** | `KO` per la sola vista di fronte, uscita 1 |
| Verde: i numeri giusti (`03-verde.txt`) | `OK`, 19 controlli | 0 px | 1499 px, **50x47+455+306** | `OK`, 19 `ok`, uscita 0 |

```
rosso 1  KO accovacciato: china-retro pixel=288 riquadro=30x12+465+259; china-fronte pixel=1078 riquadro=42x70+459+261 (atteso in TORSO_RECT 66x377+447+0: …)
         FAIL 1.21.1-neoforge: controlli falliti: accovacciato
rosso 2  KO accovacciato: china-retro pixel=0 riquadro=0x0+0+0; china-fronte pixel=3941 riquadro=65x80+448+274 (atteso in TORSO_RECT 66x377+447+0: …)
         FAIL 1.21.1-neoforge: controlli falliti: accovacciato
verde    ok accovacciato: china-retro pixel=0 riquadro=0x0+0+0; china-fronte pixel=1499 riquadro=50x47+455+306
         OK 1.21.1-neoforge: scatti in …/corse/task10/verde
```

Perché sono i rossi attesi: con i due numeri a zero la testa del pilota resta sopra il collo della tuta scesa; con il segno cambiato il pilota sta davanti al busto, che da dietro lo copre. L'altezza del rosso 2 è 80 e non 79, una riga oltre il calcolo; la riga in cima, 274, è quella.

- **Gli altri diciotto controlli** sono `ok` nelle tre corse. Nella verde quindici righe sono uguali alla lettera a quelle di prima del task (`04-verde-contro-prima.txt`), e nelle altre tre cambia solo ciò che oscilla: `finestra` 2406 pixel invece di 2440, nello stesso riquadro 58x65+451+308; `torso` 0 come prima, con altre braccia nello scatto intero; `indossato` stessi riquadri e righe, qualche pixel di magenta in più o in meno.
- **Passi e testi**: i due rossi e la verde hanno lo stesso passo 7 e lo stesso controllo; il passo 10 dei due rossi era quello prima della decisione. Dopo la verde sono cambiati solo i commenti e il README: nessuna riga di codice, e lo script committato, sui soli controlli di una copia della cartella verde, dà le stesse 19 righe.
- **Scatti sbagliati** (`05-scatti-sbagliati.txt`), con i soli controlli su copie della cartella verde: il pilota che non si disegna di fronte (0 px), Maiusc non tenuto (il riquadro di `finestra`), la coppia da dietro del rosso 1 danno `KO` al solo `accovacciato`, gli altri diciotto `ok`; uno scatto nuovo che manca dà `FAIL … mancano gli scatti: china-oggi`.
- **Le quattro varianti senza client** (`06-passi.txt`, `EXO_SHOT_STEPS_ONLY=true`): passi validi per A, B e C; i 29 nomi della A sono quelli di `shots_a`, nello stesso ordine; contando F5 e F1, ogni scatto ha la vista voluta e l'esecuzione finisce in prima persona con l'interfaccia visibile. Nel client vero ho girato solo 1.21.1-neoforge: le altre tre sono delle corse finali.

## Gli scatti, guardati

- **`china-fronte`**: la tuta china, nella finestra bocca, mento e petto del pilota e sotto le mani e la cintura; niente sopra il collo. La gemella invisibile ha la finestra vuota. In `scatti/confronto-fronte.png`: in alto la verde e la gemella; in basso il rosso 1 (nella finestra il petto e la cintura invece del viso, due spigoli della testa ai lati del collo) e il rosso 2 (il pilota intero davanti al busto, con la testa sul collo della tuta).
- **`china-retro`**: la schiena china con la cella accesa, il collo sgombro, uguale alla gemella tranne le braccia. In `scatti/confronto-retro.png`, stesso ordine: nel rosso 1 due strisce della testa del pilota ai lati del collo, nel rosso 2 nulla.
- **`pugno-spada`, `pugno-piccone`**: di fronte, dal lato della spada e da quello del piccone, il pugno vicino chiuso sull'impugnatura e l'altro visibile.
- **`china-pugno`**: il pesante china, il piccone nel pugno sinistro e la spada nel destro, tenuti come in `pugno-piccone` (`scatti/confronto-pugni.png`, a sinistra in piedi, a destra accovacciato).
- **`china-oggi`**: il telaio di oggi accovacciato, spada e piccone nei pugni come in piedi. In `scatti/oggi-in-piedi-e-china.png`: in piedi e accovacciato nella corsa corta qui sotto, dalla vista specchiata (il suo guasto non tocca il telaio di oggi, che ha lo spostamento a zero), e a destra `china-oggi`. Il pugno vicino è quasi tutto sotto le piastre dell'avambraccio, anche in piedi; la punta in basso del piccone tocca il bordo dello scatto.

**Il rosso di `china-pugno`: l'oggetto con `onBeforeHand` guasto.** In una corsa corta nello stesso client (`corse/task10/esplora`, uscita 0) `PilotPose.onBeforeHand` passava `false` invece di `player.isCrouching()` (`08-oggetto-guasto.diff`): l'oggetto segue il pilota invece del pugno. Dalla vista di `pugno-fronte` non si nota (`scatti/oggetto-guasto-pugno-fronte.png`, per ogni oggetto giusto e guasto affiancati: 12-14 pixel più corti sullo schermo). Con la testa girata sì: il manico del piccone esce dietro il pugno e il pomello della spada dietro l'avambraccio (`scatti/oggetto-guasto-china-pugno.png`, a sinistra `china-pugno` giusto, a destra il guasto). Il guasto non è più nell'albero: `con-guasto.sh` ha rimesso `src` alla fine della corsa.

Una precisazione: quello scatto guasto è preso da `270 -20`, la vista specchiata (quella di `pugno-spada`), perché la corsa è di prima della decisione; nella figura è ribaltato. Vale anche per `90 -20`: lo spostamento è solo in giù e indietro, nel piano di simmetria del giocatore, e le due viste sono una lo specchio dell'altra (il magenta di busto, testa e spallacci coincide al 95 %; fra `pugno-piccone` e `pugno-spada` ribaltato, tutti e due giusti, al 97 %). La stessa prova dalla telecamera definitiva l'avevo messa in coda e l'ho ritirata prima che partisse, per non tenere il posto agli altri: nel client da `90 -20` il guasto non è stato visto.

## Comandi di fine task

Con `src/` uguale alla BASE valgono i comandi dei task che non lo toccano (vincoli del brief): niente build, conto dei JUnit, `check_jars.sh` e test in mondo (514 JUnit e 316 test in mondo per variante sono i numeri dell'incarico, non rifatti qui). Il Task 10 non è nell'elenco di quella regola perché la prima metà `src/` lo toccava; questa no. Uscite in `07-fine-task.txt`:

| Comando | Uscita |
|---|---|
| `bash tools/check_sources.sh` | `OK sources` |
| `bash tools/check_data.sh` | `OK data` |
| `bash tools/check_art.sh` | `OK art` |
| `bash tools/client/arm_measure.sh --selftest` | `OK arm_measure` |
| `bash tools/client/client_shot.sh --selftest` | `OK passi` |
| `bash tools/client/measure_lib.sh --selftest` | `OK measure_lib` |
| `python3 -I tools/client/suit_reference.py --selftest` | `OK suit_reference: 49 casi` |

## File cambiati

`tools/client/m4p1_shots.sh` (passi 7 e 10, `shots_a`, `CROUCH_RECT`, il controllo, il conto 19, la testata), `tools/client/README.md` (la voce della sequenza, la riga della tabella, "OK non dice che…", i tempi, "Cosa non copre") e `docs/compat.md` (una frase, :296). `graphify-out/` non toccato: il grafo è indietro finché non lo si aggiorna.

## Riletto da me

- Corretti prima del commit: quanto sfora il pilota che scende e non arretra, scritto ora come nel design (largo da 54 a 66 pixel, a 54 passa); una frase su F5 che si leggeva al contrario; le righe oltre 120 caratteri. Dopo il primo commit, rileggendo i vincoli: la frase di `docs/compat.md`, nel secondo.
- **Un limite dello strumento, non della mod**: se Maiusc si perdesse nella sola vista da dietro, quella vista passerebbe, perché in piedi da dietro il pilota non si vede comunque (design §14.13: guardando dritto o in giù, solo dalla finestra). Di fronte invece è rifiutato (provato). Nella corsa verde Maiusc era tenuto: in `china-retro` la tuta è china, ed è uno scatto da guardare.
- **I tempi**: la sequenza su 1.21.1-neoforge dura 498 s (244 la A, 85 la B, 152 la C). Testata e README dicono "otto o nove minuti"; gli intervalli sulle quattro varianti restano quelli di prima, dichiarati tali, da rifare nelle corse finali.

## Per chi coordina, fuori dai miei file

- `README.md:43`, alla radice (del Task 13), dice per `m4p1` "sedici controlli … circa otto minuti": era indietro già prima (18), ora sono 19 e otto o nove minuti.
- Design (§14.10, "con un oggetto in mano") e piano (32 scatti, `china-oggi` da dietro con la sola spada): li correggi tu, come hai scritto.
- `docs/compat.md:263` descrive lo spostamento del pilota e cita `PilotPoseTest`, non `accovacciato`: è vera così, l'ho lasciata.
