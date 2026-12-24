# Task 6a — Le luci spente senza cella o a 0 RE: i dati, la passata e lo sguardo

**Stato: fatto.** Commit `71fbb44` "client, compat: le luci spente senza cella o a 0 RE, da guardare", sopra BASE `faea32c`, ramo `m4p2-banco`, non spinto. Resta a chi coordina la decisione sugli scatti (ultima parte di "Lo sguardo").

Le prove stanno in `/home/user/exosuits/.superpowers/sdd/2026-12-24-m4p2-fabbricarlo-e-la-stazione/task-6a-prove/`; qui sotto i nomi dei file sono relativi a quella cartella.

## Da decidere e da sapere

1. **Gli scatti da guardare**: `foglio-spente-accanto-ad-accese.png`, ogni spento accanto al suo acceso. A mio parere va bene così (0x383838).
2. **Il 6b, controllo `spenta-giorno` su `1.20.1-forge`**: `luci` in tutta la scena non dà 0 ma 25. Sono pixel dell'orizzonte, non della tuta. Serve un riquadro che parta sotto l'orizzonte (da y 200 dà 0).
3. **Il Task 8, controllo `luci-giorno`**: con le attese scritte nel piano `differenza acceso-giorno spento-giorno` esce da `CELL_RECT`, per la vignetta del gioco. Servono almeno 20 s dopo aver tolto la scatola, oppure la misura nel solo riquadro del pesante.
4. **I test in mondo di `1.20.1-forge` ogni tanto falliscono per il mondo di prova**, non per il codice: succede anche su BASE. Dettagli in "Il primo giro rosso di 1.20.1-forge".

## Che cosa c'è

**I dati**

- `compat/SuitSummary`: secondo componente `lit`. `of(state)` lo calcola da `cell() != null && !cell().isEmpty()`; `new SuitSummary(pieces)` e `BARE` sono accesi.
- `compat/NbtKeys.UNLIT` = `"unlit"`, dentro `visual`, scritta solo a luci spente: un telaio acceso resta scritto com'era.
- `compat/impl/SuitSummaryTags`: `write` aggiunge `unlit` solo se serve; `read` dà luci accese se la chiave manca, è falsa o non è un numero.
- `compat/client/SuitView`: terzo componente `lit`. `of` lo copia dal riassunto, `withBuild` lo tiene, `new SuitView(pieces)` è accesa. Il costruttore a due argomenti non c'è più.
- `client/StationLayout.suitView`: accesa solo se `view.cell()` ha almeno 1 RE.

**La passata** (`compat/impl/client/SuitRendererImpl.GlowLayer`): legge `lit()` dalla vista del disegno in corso del suo renderer. Accesa, è quella di prima. Spenta, ridisegna la maschera con `packedLight` e con `UNLIT_COLOR` = `Color.ofOpaque(0x383838)`. Il resto non cambia. Il Javadoc dice i due casi e perché spenta si disegna lo stesso; ho corretto anche la frase del Javadoc della classe che sarebbe diventata falsa.

**Perché non servono altri file.** Ho seguito ogni punto che cambia solo la cella: a mano e dalla stazione (`FrameFitting.insertCell` e `removeCell`) finiscono in `FramePlacement.refreshView`; per la tuta indossata `SlotGuard.tick` confronta il riassunto a ogni tick e riscrive il segnaposto se è cambiato.

## Prove rosse e verdi

| Prova | Comando | Esito | File |
| --- | --- | --- | --- |
| Rosso di compilazione, prima dei dati | `./gradlew --console=plain :1.21.1-neoforge:build` | la compilazione si ferma: `cannot find symbol … method lit()`, `UNLIT`, il riassunto a due argomenti | `rosso-1-compilazione.txt` |
| Verde | lo stesso | 497 JUnit, 0 falliti | |
| I quattro difetti del piano, insieme | `./gradlew --console=plain :1.21.1-neoforge:test` | 497 eseguiti, 5 falliti: gli attesi | `rosso-2-difetti.diff`, `rosso-2-quattro-difetti.txt` |
| Altri tre difetti, aggiunti da me | lo stesso | 3 falliti | `rosso-3-difetti.diff`, `rosso-3-altri-tre-difetti.txt` |
| Le luci che tornano accese, aggiunta da me | lo stesso | 1 fallito | `rosso-4-luci-che-tornano.txt` |

I messaggi dei quattro difetti del piano, nel loro ordine:

- `SuitSummary.of` che finisce con `new SuitSummary(pieces)`: `lightsFollowTheCellOfTheState` "STANDARD: off at 0 RE ==> expected: <SuitSummary[… lit=false]> but was: <SuitSummary[… lit=true]>", e `ofFrameStateCopiesTierConditionAndAppearance` "expected: <SuitSummary[pieces={}, lit=false]> but was: <SuitSummary[pieces={}, lit=true]>".
- `SuitView.withBuild` che passa `lit` vero: `lightsSurviveEveryCopy` "unlit view on STANDARD ==> expected: <false> but was: <true>".
- `StationLayout.suitView` che passa `lit` vero: `previewOfAHeavyWithAnEmptyCellIsHeavyAndOff` "off at 0 RE ==> expected: <false> but was: <true>".
- `SuitSummaryTags.read` che ignora `unlit`: `unlitIsWrittenOnlyWithTheLightsOff` "expected: <Optional[SuitSummary[… lit=false]]> but was: <Optional[SuitSummary[… lit=true]]>".

Gli altri tre difetti: `SuitView.of` che dimentica le luci ("view of an unlit summary"), l'anteprima accesa senza cella ("off without a cell"), `write` che scrive sempre la chiave ("keys of a lit visual ==> expected: <[pieces]> but was: <[pieces, unlit]>").

L'ultima prova è un'asserzione in più in `unlitIsWrittenOnlyWithTheLightsOff`: un telaio ricaricato perde di nuovo la chiave. La prima stesura non diventava rossa, perché confrontava il compound con sé stesso; ora guarda le chiavi e con il difetto dà "keys once lit again ==> expected: <[pieces]> but was: <[pieces, unlit]>".

Ogni volta i difetti sono stati tolti e i file confrontati con quelli buoni, identici.

## Lo sguardo

Due corse di `client_shot.sh` con `EXO_SHOT_PLAIN_VIEW=true` e i passi di `sguardo.sh`: `1.21.1-neoforge` (260 s), quella del piano, e `1.20.1-forge` (269 s), aggiunta perché lì `reRender` prende il colore in un altro modo e quel ramo l'ho cambiato. Tutte e due uscite con 0 e con `log-check.txt` vuoto.

- Foglio: `foglio-spente-accanto-ad-accese.png` (`1.21.1-neoforge`, ritagli 1:1).
- Scatti interi, 960x540: `scatti-1.21.1-neoforge/` e `scatti-1.20.1-forge/`, sedici per cartella, con il nome `<telaio>-<vista>-<luogo>-<luci>.png`.
- Misure complete: `misure-1.21.1-neoforge.txt` e `misure-1.20.1-forge.txt`.

`luci` nella scena (`960x440+0+0`), spento e acceso:

| Scatti | `1.21.1-neoforge`, giorno | buio | `1.20.1-forge`, giorno | buio |
| --- | --- | --- | --- | --- |
| `oggi-dietro-*` (0 RE / 10 000 RE) | 0 / 2247 | 0 / 2247 | 25 / 2272 | 0 / 2247 |
| `oggi-fronte-*` (0 RE / 10 000 RE) | 0 / 185 | 0 / 185 | 0 / 185 | 0 / 185 |
| `pesante-nudo-*` (senza cella / cella carica) | 0 / 600 | 0 / 600 | 0 / 600 | 0 / 600 |
| `pesante-armato-*` (0 RE / cella carica) | 0 / 600 | 0 / 600 | 0 / 600 | 0 / 600 |

- I 25 di `1.20.1-forge` stanno in una riga alta un pixel all'orizzonte (y 192), uguale nello spento e nell'acceso; sotto l'orizzonte lo spento dà 0.
- Al buio la tuta spenta non ha nemmeno pixel chiari (`chiari` 0). I 68 degli scatti del pesante sono il mirino.
- Nell'area del pesante (`400x400+280+100`, di giorno, `1.21.1-neoforge`) i due gemelli differiscono di 600 pixel esatti, nel riquadro della cella `50x12+455+229`: cambia solo la luce.
- Il colore di giorno della cella del pesante: spenta (32, 5, 3), accesa (146, 22, 15), cioè il fattore 0,22.
- Sulle texture vere delle due maschere nessun texel conta come rosso lampada fino a 0x3C (0,235); da 0x3D (0,239) ne tornano 158 (`colore-spento-sulle-maschere.txt`). Un altro grigio, se serve, può arrivare a 0x3A, il limite 0,23 del piano.

**Come li leggo io.** Di giorno la cella e le spie spente sono di un rosso scurissimo, da vetro spento, e accanto alle accese non ci si confonde. Al buio spariscono. Il vetro della visiera diventa quasi nero: la differenza c'è ma è piccola, perché è scuro anche acceso.

**Più del piano**: il pesante ha i due gemelli esatti (lo stesso telaio nudo senza cella e con la cella messa a mano; lo stesso armato a 0 RE e carico), perché fra `debug place heavy bare` e `debug place heavy scrap` cambiano anche i pezzi. Una prima corsa su `1.21.1-neoforge` è stata scartata: la scatola buia lasciava il pavimento di pietra e i due scatti di giorno del pesante nudo avevano terreni diversi.

## I comandi di fine task

Uscita completa in `fine-task.txt`.

- Quattro `build` e quattro `collectJar`: `BUILD SUCCESSFUL`.
- JUnit: 497 su ciascuna delle quattro varianti, 0 falliti, errori o saltati.
- `OK sources`, `OK jars`, `OK data`, `OK art`, `OK arm_measure`, `OK passi`.
- `bash tools/run_gametests.sh`:
  - `OK 1.20.1-forge: 310 test obbligatori passati, nessun avviso fuori elenco`
  - `OK 1.20.1-fabric: 310 test obbligatori passati, nessun avviso fuori elenco`
  - `OK 1.21.1-fabric: 310 test obbligatori passati, nessun avviso fuori elenco`
  - `OK 1.21.1-neoforge: 310 test obbligatori passati, nessun avviso fuori elenco`
- `git diff --stat main -- tools/log_allowlist.txt ':(glob)**/*.mixins.json'`: vuoto.

Dopo questo giro è cambiata una riga di `SuitSummaryTagsTest` (l'asserzione descritta sopra): ho rifatto tutto tranne i test in mondo, che non leggono `src/test`. `src/main` del commit è identico a quello degli scatti e dei test in mondo.

### Il primo giro rosso di 1.20.1-forge

Al primo giro `1.20.1-forge` è uscito con 1: `hopper_at_the_side_adds_dust_to_a_non_empty_slot`, `hopper_below_takes_only_a_full_cell` e `full_hopper_below_neither_loses_nor_duplicates_the_cell`, tutti per oggetti `Rail` (e una `Torch`) a terra vicino alla tramoggia. Le altre tre varianti erano verdi.

- **La causa**: solo su `1.20.1-forge` il mondo dei test è un mondo normale, con un seme a caso e le strutture accese (`level.dat`: seme -1534502362290643702, `minecraft:noise`, `generate_features` 1). Le altre tre hanno il mondo piatto con seme 0 e senza strutture. Binari e torce fanno pensare a una miniera abbandonata che attraversa i posti dei test [dedotto dagli oggetti, non cercata nel mondo].
- **La prova che non è questo task**: con lo stesso seme il codice di BASE, senza le modifiche, dà gli stessi rossi (due dei tre). Con altri semi il codice nuovo passa: 310 in due giri su due.
- Tutto in `forge120-seme-del-mondo.txt`. Non ho corretto nulla, è fuori dal task: basterebbe dare a quella variante un seme fisso o il mondo piatto nel `server.properties` di `run-gametest`.

## File cambiati

- `src/main/java/com/toxineren/exoframes/`: `compat/SuitSummary.java`, `compat/NbtKeys.java`, `compat/impl/SuitSummaryTags.java`, `compat/client/SuitView.java`, `client/StationLayout.java`, `compat/impl/client/SuitRendererImpl.java`.
- `src/test/java/com/toxineren/exoframes/`: `compat/impl/SuitSummaryTagsTest.java`, `compat/client/SuitViewTest.java`, `client/StationLayoutTest.java`, `client/PilotPoseTest.java`.

Sono i dieci file dell'elenco. `graphify-out/` non è toccato: il grafo è indietro di questo commit.

## Dettagli per i task dopo

**6b**

- *`spenta-giorno` su `1.20.1-forge`*: vedi il punto 2 in alto. Misurato `luci … 960x240+0+200` = 0 sulle due varianti, da dietro e di fronte.
- *Le luci accese con la vista piatta*: misurate 2247, il piano calcolava circa 2270. Sopra `LUCI_RETRO_MIN` (1380).
- *Due commenti fuori dal mio elenco non sono più del tutto veri*: `compat/client/SuitRenderer.java:23` ("con cella, spie e vetro della visiera accesi anche al buio") e `frame/DebugWear.java:39` (il riassunto dello stato è "esattamente `summary`", vero solo per un riassunto acceso, perché mette sempre una cella carica).

**Task 8, `luci-giorno`**

- La vignetta del gioco segue la luce del posto dell'1 % a tick (`Gui.updateVignetteBrightness`, letto nel bytecode di 1.21.1). A 8 s dalla scatola gli angoli in alto distano ancora fino a 39 su 255 da quelli a regime, contro i 10 della soglia di `differenza`.
- Nei miei scatti del pesante nudo, con l'acceso preso 8 s dopo la scatola come nel piano, `differenza` sull'intera scena dà 24561 pixel nel riquadro `960x241+0+0` invece dei 600 della cella.
- A 20 s lo scarto scende a 3,5 [calcolo]. `luci` in `CELL_RECT` non ne risente.

## Rilettura del mio diff

- Nessuna condizione di Stonecutter nuova; GeckoLib resta nominato solo in `compat/impl/`; nessun mixin, pacchetto o evento nuovo.
- Nessuna attesa di oggi è cambiata, tranne quella prevista dal piano in `ofFrameStateCopiesTierConditionAndAppearance`.

**Non provato**: le luci spente nel client su `1.20.1-fabric` e `1.21.1-fabric` (lì solo build, JUnit e test in mondo); nell'inventario, nell'anteprima della stazione e nel braccio in prima persona (l'anteprima ha il suo JUnit); con mod di grafica.
