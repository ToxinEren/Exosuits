# Rapporto del Task 3: piazzarlo dall'oggetto, e la ricerca dei telai dall'alto

**Stato: DONE.** BASE `16ac74c`, ramo `m4p2-banco`, due commit, non spinti:

- `4cf1c56` "frame, gametest: un telaio non si posa piu' dentro la testa di un pesante, e le prove del piazzare dall'oggetto"
- `5a0fc11` "gametest: quanto in basso arriva la ricerca dei telai"

Per variante: 484 JUnit (come prima), 305 test in mondo (erano 298). Le prove citate stanno in `task-3-prove/`.

## Che cosa c'è di nuovo

- **La ricerca comune** (`FramePlacement.framesTouching(ServerLevel, AABB)`, design exoframe pesante §12.12). Dà i telai il cui riquadro interseca quello dato. Il gioco guarda solo dalla sezione che sta 4 blocchi sotto il riquadro in su, quindi il riquadro cercato si allarga in basso di `max(0, altezza in piedi più alta fra FrameBuild.values() − 4)`, cioè 0,95, e il filtro `AABB.intersects` tiene solo i telai che toccano quello di partenza. Il "4 blocchi sotto" l'ho riletto con `javap` in `EntitySectionStorage.forEachAccessibleNonEmptySection`: uguale nei jar del gioco delle quattro varianti.
- **Chi la usa**: `FramePlacement.place`, `FrameEntry.exit` e `FrameEntry.standingSpot`. Le tre regole non cambiano, e nemmeno i loro Javadoc. `FrameSight` resta com'è.
- **Gli aiuti comuni**: `pickUp`, `removeFramesAndDrops` e `sixScrapPieces` stanno in `GameTestKit`; i due `pickUp` privati non ci sono più.
- **Sette test in mondo** in `HeavyFrameGameTests`: tre sul piazzare dall'oggetto, tre dall'alto, uno sul passo fuori. I tre dall'alto lavorano sopra la struttura con una classe privata, `HeavyUnderABorder`: calcola il posto, piazza il pesante, afferma la premessa e alla fine toglie telai (per identità) e pietre.

## Passo 1, gli aiuti spostati

`bash tools/run_gametests.sh 1.21.1-neoforge` → `OK 1.21.1-neoforge: 298 test obbligatori passati, nessun avviso fuori elenco` (`passo1-298.txt`).

## Prima il rosso

**Corsa 1**, con i tre difetti dei passi 2 e 4 messi insieme (`difetti-corsa1.diff`) e la ricerca di prima: uscita 1, 10 rossi, i sette nuovi e tre di oggi (`rosso-corsa1.txt`).

| Test | Messaggio | Perché |
|---|---|---|
| `heavyItemNeedsFiveFreeBlocks` | `refused use reported CONSUME` | `place` con il riquadro di oggi, `standingBox(feet)` |
| `heavyItemGoesOnTheStationCrouched` | `the click with four free blocks above the station reported CONSUME` | lo stesso |
| `heavyPlacedAgainKeepsOwnerAndFlags` | `after the pick-up the player has 0 redstone_exoframes:heavy_exoframe and 1 redstone_exoframes:exoframe, expected one and none` | `ModItems.EXOFRAME` in `pickedUp` |
| `placingSeesAHeavyAcrossASection` | `a frame was placed inside the head of a heavy, 0.45 below its top` | la ricerca di prima |
| `leavingSeesAHeavyAcrossASection` | `exit accepted: the frame was left inside the head of a heavy` | la ricerca di prima |
| `steppingOutSeesAHeavyAcrossASection` | `the player stepped out to (1.26353959E7, -44.0, …), expected (1.26353939E7, -44.0, …) behind; … in front is inside the head of a heavy` | la ricerca di prima |
| `steppingOutOfAHeavyInTheAirUsesItsBox` | `the player is at (…, -57.0, …), expected (…, -59.5, …) on the floor in front of the heavy` | `FrameBuild.STANDARD` in `stepOut`: il giocatore resta in aria |

I tre di oggi, attesi dal brief: `debugPlaceHeavyBareAndScrap` guarda il riquadro, `heavyPickUpGivesAHeavyItem` e `heavyTooltipSaysTheRoomAndTheTradeoff` l'oggetto raccolto.

**Corsa 2**, tolti i tre difetti (`git diff` vuoto in `frame/` e `content/`): uscita 1, `3 required tests failed`, solo i tre dall'alto, con gli stessi messaggi (`rosso-corsa2.txt`).

**Corsa 3**, con `framesTouching` ma senza il filtro `intersects` (`filtro-tolto.diff`): un solo rosso, `placingSeesAHeavyAcrossASection`, sul caso a `L` + 4,5: `a frame was refused above the head of a heavy, 0.05 above its top` (`rosso-filtro.txt`). Il filtro è stato rimesso.

## Poi il verde: i comandi di fine task

Sull'albero del secondo commit (`fine-task.txt`); sul primo gli stessi esiti:

- `./gradlew --console=plain` con i quattro `build` e i quattro `collectJar`: `BUILD SUCCESSFUL in 33s`.
- JUnit, nessun fallito né errore:

```
1.20.1-forge 484
1.20.1-fabric 484
1.21.1-fabric 484
1.21.1-neoforge 484
```

- `bash tools/run_gametests.sh`:

```
OK 1.20.1-forge: 305 test obbligatori passati, nessun avviso fuori elenco
OK 1.20.1-fabric: 305 test obbligatori passati, nessun avviso fuori elenco
OK 1.21.1-fabric: 305 test obbligatori passati, nessun avviso fuori elenco
OK 1.21.1-neoforge: 305 test obbligatori passati, nessun avviso fuori elenco
```

- `check_sources.sh` → `OK sources`; `check_jars.sh` → `OK jars`; `check_data.sh` → `OK data`; `check_art.sh` → `OK art`; `arm_measure.sh --selftest` → `OK arm_measure`; `client_shot.sh --selftest` → `OK passi`.

## Altri difetti messi apposta

Sei, uno alla volta, sul codice nuovo e poi tolti (`difetti.txt`, lo script è `difetti.py`). Servono a due cose:

- ogni test dall'alto sorveglia il suo posto: con la ricerca di prima rimessa solo in `place`, solo nell'uscita o solo nel passo fuori diventa rosso solo il suo;
- i passi dei test dell'oggetto che le tre corse non distinguono mordono da soli: con un riquadro alto 4,93 è rosso il passo del tappeto; con un oggetto che porta sempre il proprietario, la seconda metà di `heavyPlacedAgainKeepsOwnerAndFlags`; con un oggetto che perde le bandierine, la prima.

**Quanto in basso arriva la ricerca** (`allargamento.txt`). Con un allargamento di 0,1 al posto di 0,95 i 305 test passavano tutti: con i numeri del brief (pesante a `L` − 0,5, riquadro a `L` + 4) basta allargare di un niente. Per questo `placingSeesAHeavyAcrossASection` ha un caso in più, che il brief non chiede: un secondo pesante a `L` − 0,02 e un telaio di oggi a `L` + 4,9, 0,03 sotto la sua cima. Con 0,89 è rosso: `a frame was placed inside the head of the second heavy, 0.03 below its top`. Con 0,95 passa.

La pulizia lassù l'ho controllata con un'asserzione messa in fondo a `HeavyUnderABorder.cleanUp` e poi tolta: nessun record, nessuna entità e nessun blocco attorno al confine (`pulizia-dall-alto.txt`). Vale per i test finali, verdi, con il secondo pesante, e per i tre test rossi della corsa 2, rifatti con lo stesso controllo prima di aggiungerlo.

## File cambiati

Radice `src/main/java/com/toxineren/exoframes/`:

- `frame/FramePlacement.java`, `frame/FrameEntry.java`
- `gametest/GameTestKit.java`, `gametest/FrameItemGameTests.java`, `gametest/HeavyFrameGameTests.java`

## Rilettura del diff

- `grep -rn "getEntitiesOfClass(ExoframeEntity" src/main/java --include=*.java | grep -v gametest`: solo `framesTouching` e la ricerca di `FrameSight`.
- `git diff --stat main -- tools/log_allowlist.txt ':(glob)**/*.mixins.json'`: vuoto. Nessuna registrazione nuova in `init()`, nessun `if` sul pesante, nessuna direttiva di Stonecutter.
- Le altre ricerche di entità della mod: la stazione cerca nel registro, non per riquadro, quindi un pesante dall'alto lo vede già; quella dei carrelli del passo fuori non riguarda i telai.

## Da sapere

- **Il grafo è indietro rispetto al codice**: non ho toccato `graphify-out/` (identico all'inizio, per sha256). Mancano `framesTouching`, `HeavyUnderABorder` e i sette test, e i tre aiuti risultano ancora in `HeavyFrameGameTests`.
- **Il pavimento di `steppingOutOfAHeavyInTheAirUsesItsBox`** sono due lastre basse, non pietre. Con le pietre il pesante a 2,5 blocchi da terra finirebbe a 8,45, dentro il soffitto di barriere che 1.21.1 mette sopra la struttura; con le lastre finisce a 7,95.
- **Il Javadoc di `pickUp`** è quello di `FrameItemGameTests`, non quello di `HeavyFrameGameTests`: diceva "come i test dell'oggetto telaio di oggi", che ora usano lo stesso aiuto.
- **Documenti**: nessuna riga di `docs/compat.md`, `tools/README.md` e `tools/client/README.md` è diventata falsa. Per il Task 10b: `docs/compat.md` non nomina `framesTouching` (la voce dell'entità, riga 108), e fra le prove dell'oggetto per corporatura (riga 408) mancano i tre test nuovi del piazzare.
