# Task 8e, l'arrivo dal portale precisato e lo smontaggio da dentro il riquadro: rapporto

Ramo `m4p2-banco`, BASE `eeb36b0dd01f26ae9f9a322189af74b829264532`. Prove citate: `task-8e-prove/`. Cartelle delle
esecuzioni: `<scratchpad>/m4p2/t8e/`.

Stato: FINITO. Le quattro correzioni sono rimaste piccole: fuori dai test cambiano undici righe di codice, il resto è
Javadoc.

| Commit | Che cosa |
|---|---|
| `644ba24` | `fix: dal portale si arriva sul pavimento anche accanto a un gradino e senza danno, e un telaio si smonta tutto da dentro il suo riquadro` |

Fra la BASE e il commit c'è solo `27c8252`, di chi coordina, su `docs/memoria/LEGGIMI.md`.

In breve: il pesante che arriva affondato accanto a un tappeto o a un gradino finisce sopra e non resta piantato; chi è
sollevato è subito a carponi e non perde mezzo cuore; uno spettatore, e chi ha ancora le coordinate del tick prima, non si
muove; un telaio si smonta tutto da dentro il suo riquadro, in otto clic. Tutto visto rosso nei test in mondo; il mezzo
cuore e lo smontaggio visti anche nel client vero.

## 1. Che cosa c'è

- **Tre altezze (`frame/PortalArrival`, viaggio-1).** `settle` prova `Math.floor(y) + 1`, quella dopo e quella dopo
  ancora. Con i piedi su un'altezza intera `Math.ceil` avrebbe riprovato il posto dove il giocatore non entra.
- **A carponi da subito (`frame/PortalArrival`, viaggio-2).** Dopo `resetPosition()`, `setPose(SWIMMING)`. In fondo allo
  stesso tick la posa la sceglie il gioco: dove c'è posto il pesante è di nuovo in piedi.
- **Chi non si sposta (viaggio-3).** `SuitTick.tick` chiama `settle` solo se la posizione non è quella del tick prima;
  `settle` lascia stare uno spettatore.
- **Smontare da dentro (`frame/FrameInteractions`, rientro-1).** In fondo a `unmount`, dove il clic finiva muto con dei
  pezzi rimasti, chi ha gli occhi nel riquadro toglie il primo. L'ordine di prima non cambia. `FrameEntry.eyesInside` è
  ora visibile nel package, e nient'altro.
- **Test in mondo.** `arrivalInsideTheFloorIsLiftedOntoIt` esteso; `frameUnderYourFeetComesApartFromInside` nuovo, per le
  due corporature, con la controprova da un blocco di distanza. Le pareti del pozzo, che servono anche al test dell'8c,
  stanno in `digShaft`.
- **`docs/compat.md`**: un limite nuovo, chi cade nel telaio bloccato di un altro dove accanto non c'è posto, con le vie
  d'uscita. Nel resto del file non c'era nulla di diventato falso.
- **In coda alla prova dell'8c** (`task-8c-prove/client-b-viaggio.txt`): le righe `Move pose=SWIMMING` delle due varianti.

## 2. Le premesse, ricontrollate

Tutte vere: i rossi di §3 per i test, e di nuovo il bytecode per ciò che un test non mostra (l'ordine di `isInWall` e
`updatePlayerPose` nel tick; `ServerPlayer.teleportTo` verso un altro livello, che su 1.20.1 non chiama
`resetPosition`). Il client vero ha aggiunto due cose, che nei rilievi erano fra quelle "non chiuse leggendo":

- **Quando si perde il mezzo cuore.** Solo se la conferma del client arriva prima del tick che solleva: fino ad allora il
  giocatore è invulnerabile. Con un server dedicato sulla stessa macchina, il portale d'arrivo già pronto e i chunk tenuti
  carichi, il tick arriva sempre prima: nessun danno nemmeno senza la riga, 9 viaggi su 9. Con la conferma prima il danno
  c'è 4 volte su 4 senza la riga, e 0 su 4 con la riga (§4). Nell'8c, dove il portale d'arrivo era ancora da costruire, era
  successo da solo in una corsa. In giocatore singolo non l'ho provato. Il Javadoc di `settle` lo dice.
- **L'altezza intera capita davvero.** Appena confermato, il client dentro il pavimento scende fino alla faccia del
  blocco sotto: quando `settle` ha letto la posizione dopo la conferma i piedi erano a 69,0000 esatti, 8 volte su 8, con il
  pavimento a 70. Con un arrivo alto 3 è il caso a −2,0: nelle corse rosse dell'8c i piedi erano a 36,0000 con il
  pavimento a 38. Partire da `floor + 1` quindi serve.

L'uscita con sabbia o ghiaia vale **solo con addosso un telaio della stessa corporatura**: l'ho rifatta con i numeri del
salto (1,2522). A piedi gli occhi arrivano a 2,872, sotto i 2,97 del telaio di oggi, e con il telaio di oggi dentro un
pesante non escono mai. In `compat.md` è scritto così.

## 3. Rosso e verde

`bash tools/run_gametests.sh 1.20.1-forge`, un difetto alla volta (`rosso-test-in-mondo.txt`). Ogni volta uscita 1 e un
solo test rosso, due la prima:

| Il codice | Il messaggio | Perché era atteso |
|---|---|---|
| di prima, con i soli test nuovi | `as soon as he is lifted the heavy is not crawling with his eyes out of the ceiling: pose=STANDING … in a wall true` | nessuno tocca la posa |
| lo stesso | `STANDARD: after 20 sneaking clicks from inside it the frame below has [HELMET, LEFT_LEG, RIGHT_LEG] and the cell null, and the player has 4 items, expected six pieces, the cell and the frame after 8` | da lì la fascia delle gambe non si raggiunge |
| con la posa e lo smontaggio | `arrived with the feet -1.95 from the floor at (75.3, -57.0, 29.6) beside a carpet, the player is at (75.3, -58.95, 29.6), expected one block above the floor` | due altezze non bastano |
| tre altezze da `Math.ceil(y)` | `arrived with the feet -2.0 … beside a carpet, the player is at (75.3, -59.0, 29.6), expected one block above the floor` | la prima è il posto dov'è già |
| tre altezze da `Math.floor(y) + 1` | `a change of dimension at the coordinates of the tick before moved the player from (75.3, -58.95, 29.6) to (75.3, -57.0, 29.6)` | `SuitTick` non guardava le coordinate |
| con le coordinate in `SuitTick` | `a spectator inside the floor was moved from (75.3, -58.95, 29.6) to (75.3, -57.0, 29.6)` | `settle` non guardava la modalità |

Verde con il codice intero: `OK 1.20.1-forge: 316 test obbligatori passati, nessun avviso fuori elenco`.

**Controprove** (`controprove-test-in-mondo.txt`), sei corse con uno o due difetti messi apposta. Ogni difetto fa fallire
il test che lo riguarda: `settle` senza il controllo "entra già" (rosso a 0,0 e a 0,4), con quattro altezze (rosso a
−3,95), senza `resetPosition()`; `unmount` che toglie il pezzo a chiunque (rossi il test nuovo e
`unmountTakesTheClickedArmThenTheCell`), e con il riquadro del telaio di oggi per tutti (rosso con il pesante). Tolti i
difetti, i file sono stati confrontati con le copie giuste.

Il tick nel Nether del test sta ora a quattro blocchi dall'arrivo per tutti i casi, tranne quello nuovo delle stesse
coordinate: i casi "non si muove" passano davvero da `settle`, e le controprove lo mostrano.

## 4. Nel client vero

`log-check.txt` vuoto e uscita 0 in tutte e quattro le corse.

- **(a) Dal portale alto 6 a uno alto 4 dentro, 1.20.1-forge** (`client-a-portale-alto-4.txt`). Una lettura per tick del
  server di piedi, riquadro e salute, senza toccare `src/`: un datapack usa e getta che scrive in chat.

  | | viaggi utili | piedi, dal tick dell'arrivo | salute |
  |---|---|---|---|
  | il codice del commit | 1 | 69,7452, poi 70,0000 a carponi | non scende |
  | senza la riga della posa | 9 | da 69,05 a 69,75, poi 70,0000 a carponi | non scende |
  | senza la riga, conferma del client prima | 4 | 69,0000, poi 70,0000 a carponi | mezzo cuore in meno in quel tick, 4 su 4 |
  | con la riga, conferma del client prima | 4 | 69,0000, poi 70,0000 a carponi | non scende, 4 su 4 |

  "Utile" è un viaggio scattato a mezz'aria e sollevato da in piedi: gli altri arrivano già sul pavimento o già a carponi.
  Le ultime due righe, e quattro dei nove viaggi della seconda, vengono da una terza corsa, in più rispetto alle due
  chieste, con codice di sola prova: il tick dell'arrivo dura 400 ms in più, così la conferma arriva sempre prima. Senza
  quella corsa la prova (a) non avrebbe mai mostrato il danno. Il codice di prova è stato tolto, e i file confrontati con
  le copie giuste.
- **(b) Due pesanti in un pozzo, 1.21.1-neoforge, in sopravvivenza** (`client-b-due-pesanti.txt`, tre `.png`). V è
  rifiutato con "Another exoframe stands where yours would be left: move first". Otto clic accovacciati a mano vuota, senza
  muovere la visuale: busto, due braccia, elmo, cella, due gambe, telaio, uno per clic. Poi V riesce e il giocatore è a
  piedi nel pozzo, con tutto nell'inventario.

Dopo le corse è cambiato solo il Javadoc di `settle`.

## 5. Fine task (`fine-task.txt`), sui sorgenti del commit

- Le quattro `build` e i quattro `collectJar`: `BUILD SUCCESSFUL`.
- JUnit: 1.20.1-forge 502, 1.20.1-fabric 502, 1.21.1-fabric 502, 1.21.1-neoforge 502; nessun fallito, errore o saltato.
- `OK sources`, `OK jars`, `OK data`, `OK art`, `OK arm_measure`, `OK passi`, `OK measure_lib`.
- `bash tools/run_gametests.sh`, uscita 0:

  ```
  OK 1.20.1-forge: 316 test obbligatori passati, nessun avviso fuori elenco
  OK 1.20.1-fabric: 316 test obbligatori passati, nessun avviso fuori elenco
  OK 1.21.1-fabric: 316 test obbligatori passati, nessun avviso fuori elenco
  OK 1.21.1-neoforge: 316 test obbligatori passati, nessun avviso fuori elenco
  ```

## 6. File cambiati e autorevisione

Sette, tutti nell'elenco del task: `docs/compat.md`; `frame/FrameEntry`, `frame/FrameInteractions`,
`frame/PortalArrival`, `frame/SuitTick`; `gametest/ExoframeGameTests`, `gametest/HeavyFrameGameTests`. `tools/` e
`graphify-out/` non hanno differenze; `tools/log_allowlist.txt` è uguale a `main`.

- `unmount` arriva alla riga nuova solo con almeno un pezzo: con il telaio vuoto esce prima in ogni ramo, anche quando il
  registro non lo toglie.
- Corretta una parola del Javadoc di `settle` che veniva dall'8c: dentro il pavimento chi arriva "resterebbe", non
  "soffocherebbe", fino alla conferma del client, perché di solito fino ad allora è invulnerabile.
- Una lettura della prova (a) sembrava smentire il resto: un arrivo a 69,62, dentro il pavimento, già a carponi. È il
  gioco: il viaggio è scattato nel primo tick del salto, il server ha portato il giocatore 0,42 più su per la durata del
  tick, ha scelto lì la posa e poi lo ha rimesso a posto. Quel viaggio non è fra quelli utili.

## 7. Da sapere

1. **Si può salire fino a 3 blocchi**, prima meno di 2, e vale per ogni cambio di dimensione in cui chi indossa la tuta
   non entra nemmeno a carponi, non solo per i portali.
2. **Chi cambia dimensione restando alle stesse coordinate** e finisce nel pavimento, per esempio con
   `/execute in … run tp @s ~ ~ ~`, non è più sollevato. È voluto (§12.14), ed era così prima dell'8c.
3. **Il clic accovacciato tenuto premuto da dentro il riquadro** smonta ora il telaio fino all'oggetto, in meno di due
   secondi; prima si fermava alle gambe. Non si perde nulla, ma tocca la domanda già aperta sul clic tenuto.
4. **Non coperto**, come già deciso: un ostacolo più alto di un blocco accanto a un arrivo alto 3.
5. **La scheda `m4p2-pesante-banco-e-stazione.md`**, non tracciata e non mia: alla riga 42 dice 315 test per variante e
   diciannove nuovi, ora sono 316 e venti (`frameUnderYourFeetComesApartFromInside`). Alla riga 20, sullo smontaggio a
   mano, manca il caso di chi ha gli occhi nel riquadro. Nelle altre schede non ho trovato nulla di diventato falso.
6. Il §12.14 dice che in piedi il gioco "gli toglierebbe mezzo cuore": è vero solo con la conferma del client già
   arrivata. Se lo si vuole esatto basta mezza frase.
7. Nel client vero ogni prova è stata fatta sulla sola variante chiesta; per il resto ci sono i test in mondo, sulle
   quattro.
8. Il grafo è indietro rispetto al codice: i test nuovi, `digShaft` e la chiamata da `unmount` a `eyesInside`.
9. In `versions/<variante>/run-shot-server/world` di 1.20.1-forge e 1.21.1-neoforge resta il mondo di prova, sulla prima
   con il datapack `diario`; la prossima corsa di `client_shot.sh` lo rifà.
