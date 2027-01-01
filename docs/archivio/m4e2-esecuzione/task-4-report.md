# Task 4 — L'ingresso: rapporto

**Stato: finito.** Clone `<scratchpad>/m4e2/cloni/ingresso`, ramo `m4e2-ingresso`, BASE
`c053ddc3b66d3837af0bdeb9716742303055c168`. Prove in `task-4-prove/`; copie di lavoro, filmati e log in
`<scratchpad>/m4e2/t4/`.

| Commit | |
|---|---|
| `fda9d7c` | frame: la tuta si apre e si richiude attorno a chi entra in un telaio |
| `e650710` | client: il colpo della tuta che si richiude addosso a chi e' entrato |
| `7a08ba1` | client: l'oggetto nell'altra mano segue il braccio del pesante che si apre |
| `3a352c5` | frame: chi entra in un telaio nuotando compare in piedi |
| `e363721` | docs: la tuta che si apre e l'ingresso a nuoto, visti nel client vero |

Ognuno dei primi quattro compila da solo e passa i JUnit dei package che tocca (provato in una copia).

## Che cosa si vede, nel client vero

Filmato da dietro su **1.21.1-neoforge** e **1.20.1-forge**, tuta dipinta. I numeri (`step6-ingressi-misure.txt`) dal primo
fotogramma con la tuta:

| | larga da chiusa → al massimo | la cima torna a posto dopo | ultimo secondo | centro delle luci |
|---|---|---|---|---|
| oggi | 283 → 389-390 px | 600 ms, le due varianti | bordi entro 1 px | 479,4 |
| pesante | 235-238 → 288-291 px | 550 e 583 ms | bordi entro 3-6 px (le braccia ondeggiano) | 479,5 |

- **Una volta sola, al suo posto, e poi ferma**: `oggi-ingresso-*.png`, `pesante-ingresso-*.png`.
- **Lo scudo nell'altra mano**: nel pesante segue il braccio e torna con lui; nel telaio di oggi resta dov'è mentre le piastre si
  aprono (`pesante-ingresso-con-lo-scudo-*.png`, `scudo-fermo-0-e-100-*.png`).
- **A nuoto**, nella vasca della checklist, le due corporature: in piedi dal primo fotogramma, e nei primi dieci il centro delle
  luci sta fra 479,0 e 480,3 (`a-nuoto-*.png`, `step5-nuoto-dieci-fotogrammi.txt`). Prima era coricata per mezzo secondo
  (`a-nuoto-prima-4e1-*.png`, della 4e-1).
- **Il colpo di chiusura, contato** su 1.21.1-neoforge (qui non si sente): una copia scrive una riga dove suona. Dieci casi, quattro
  colpi, ognuno al suo
  tick (`step3-colpi-contati.txt`): ingresso vero e `play` a 12, pesante armato a 12, pesante nudo a 11. Nessuno con `debug wear`, con
  la tuta tolta o morendo a metà, rimessa dopo, nel telaio di oggi nudo, tenuta aperta e poi spenta.
- `film.py ingresso` di oggi dà rossi questi ingressi, com'è atteso (`altri=23` e `13`).

## Che cosa c'è

- **L'orologio**: `SuitMotion.opening` (la prova, se c'è, altrimenti il tempo dall'annuncio) è la riga di `SuitLayer`. `play` sulla
  propria tuta passa da `SuitMotion.replay`; su un telaio piazzato è com'era.
- **Il riquadro**: `SuitMotion.mayBeOpen`, chiesto da `SuitSize.cullingBox`. Ho ricontato i margini con lo script del verificatore:
  tutta aperta, a braccia giù, 1,80 e 2,20 blocchi dal centro.
- **Il colpo**: `SuitClosing` tiene il conto del tick prima di **ogni** giocatore, anche senza tuta: così chi se la toglie e la rimette
  dopo non fa il colpo.
- **L'oggetto**: `PilotPose.afterHandTransform` prende la corporatura e la posa, e applica il `Move` di `OpeningBones` fra la scala e
  l'impugnatura. Se il braccio sta fermo non tocca la posa.
- **Il nuoto**: `SwimPose`, due `@Shadow` in `LivingEntityCullingMixin`, e la posa nel gestore.
- **`check_jars.sh`** guarda tutti e due i campi, non solo `swimAmount`, e mette il nome Mojang fra quelli vietati fuori da NeoForge.
- **`docs/compat.md`**: il nuoto, i suoni, e le righe che diventavano false (i due canali, il riquadro, i mixin "senza logica", i nomi
  nei jar).

## Rosso e poi verde

| | Rosso, con le firme nuove e i corpi di prima | Verde |
|---|---|---|
| JUnit | `step1-4-junit-rosso.txt`: 5 caduti degli 8 nuovi (`expected: <OptionalInt[12]> but was: <OptionalInt.empty>`, `expected: <0.0> but was: <10.85…>` pixel dalla mano…). Gli altri tre vogliono che non succeda niente, e cadono con i difetti qui sotto | 621 sulle quattro varianti |
| in mondo, `bash tools/run_gametests.sh 1.21.1-neoforge` | `step1-5-mondo-rosso.txt`: `4 required tests failed`, il nuovo e i tre allungati | `OK 1.21.1-neoforge: 375 test obbligatori passati` |
| `check_jars.sh` | `step5-check-jars.txt`: rosso con i jar di prima, con un nome sbagliato nella tabella, e con un jar in cui il campo non è rimappato | `OK jars`; `javap` del mixin nei quattro jar |

Il rosso e i difetti dei JUnit li ho visti senza Gradle, come nel Task 2; il verde che conta è quello di Gradle.

**I difetti messi apposta**, in una copia: 23 sui JUnit, 23 presi (`step1-4-guasti-junit.txt`), e 12 in mondo in sei giri, 12 presi
(`step1-5-guasti-mondo.txt`). Fra questi: un conto infinito che vale come passato, chi si vede la prima volta che parte da zero, in
pausa che si ripete, l'ordine fra spostare e girare, il perno sbagliato, il riquadro largo un tick in più, la prova che non passa
davanti all'ingresso, la posa del nuoto tolta solo a chi guarda o solo a chi entra.

## Comandi di fine task

Sul commit finale `e363721`, a cartella pulita (`step6-fine-task.txt`):

- Build e `collectJar` delle quattro varianti: `BUILD SUCCESSFUL`. JUnit: **621** su ognuna, 0 falliti (613 + 8).
- `bash tools/run_gametests.sh`: `OK 1.20.1-forge`, `OK 1.20.1-fabric`, `OK 1.21.1-fabric`, `OK 1.21.1-neoforge`, **375** `test
  obbligatori passati, nessun avviso fuori elenco` (374 + 1).
- `OK sources`, `OK jars`, `OK data`, `OK art`, `OK arm_measure`, `OK passi`, `OK measure_lib`, `OK suit_reference: 96 casi`,
  `OK film`.
- Sotto le risorse non cambia niente; nemmeno `log_allowlist.txt`, gli elenchi dei mixin e `graphify-out/`.

## File cambiati

Quelli dell'elenco, e nessun altro. Nuovi: `client/SuitClosing.java`, `frame/SwimPose.java`, `client/SuitClosingTest.java`.

## Autorevisione

- **La posa del nuoto si prova da terra.** Il test parte da una barca, e sul server scendere da una barca mette in piedi da sé
  (`Boat.getDismountLocationForPassenger`, letto nel bytecode); sul client no. Lì il test sarebbe passato a vuoto, quindi la posa si
  prova con un secondo annuncio, nello stesso test, e anche per chi entra.
- **I due campi in mondo non si provano**: il mixin è del client. Li provano i filmati, e i nomi `check_jars.sh`.
- Riletto il diff intero: corretti un commento ambiguo e il modo del file di `check_jars.sh` prima di portare i commit sul ramo.

## Da sapere

1. **Chi filma vuole la macchina per sé.** Il primo giro su 1.20.1-forge si è fermato perché ffmpeg ha perso un fotogramma mentre
   giravano i miei script di controllo, anche a priorità minima. Rifatto da solo, pulito.
2. **`play` in prima persona** rifà anche il primo tick dell'ingresso: per un attimo si vede la mano del pilota che scende, e poi
   risale il braccio della tuta. È l'ingresso com'è; chi fa la checklist non lo prenda per un difetto.
3. Il comando di prova vince sempre: una tuta tenuta a una percentuale ci resta anche uscendo e rientrando, e il colpo cade lo
   stesso al suo tick. `off` a metà di un `play` non lo ferma. Riguarda solo chi prova.
4. **Non provato qui**: la pausa vera (il server è sempre dedicato), che cosa vede un altro giocatore (Task 6), come suona il colpo.
5. Per il Task 8: il Javadoc di `FrameSounds` dice che i suoni sono "tutti dal server", ed è vero per quelli della sua tabella; il
   colpo di chiusura non c'è. Non era nell'elenco, non l'ho toccato.
6. Il grafo è indietro: `SuitClosing`, `SwimPose`, `opening`, `mayBeOpen`, `replay`, `closesAt`, `openingMargin`, e le firme di
   `afterHandTransform` e `onScale`.
