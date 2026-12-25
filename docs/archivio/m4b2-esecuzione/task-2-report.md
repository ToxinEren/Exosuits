# Task 2, "Le tinte, le regioni, il piano e le due chiavi": rapporto

**Stato: finito**, salvo la frase del passo 2 su `config_vecchia.py` e `tools/server/prova.sh`, che l'incarico rimanda.

- Copia di lavoro: `<scratchpad>/m4b2/cloni/core`, ramo `m4b2-core`, base `a243f64`.
- Commit: `a420143` "core: le sedici tinte, le due regioni per corporatura, il piano della vernice e le sue due chiavi" (firmato, non spinto).
- JUnit 516 → **554** per variante (+38: 30 del core, 5 della config, 3 guardie), nessun test in più del previsto; in mondo 318, come prima.
- Prove (uscite dei comandi, senza le righe dell'ambiente): `task-2-prove/`.

## 1. Che cosa c'è

Tutto in Java puro; nel gioco non lo chiama ancora nessuno.

**I sei tipi** (`core/station/`), con le firme del design §21.7:

- `DyePalette`: le sedici tinte di §5.9, nome e colore sulla stessa riga; `rgb`, `name`, `nameKey` (`item.minecraft.<nome>_dye`), `byRgb` esatto. Un indice fuori da 0-15 lancia.
- `PaintRegion` (`PRIMARY`, `SECONDARY`) e `PaintRegions.hasSecondary(corporatura, slot)`: falso solo per le gambe di `STANDARD`.
- `Colors`: i due colori di un pezzo; `of`, `get`, `with` (una regione cambia, l'altra resta), `over` (tiene le decalcomanie). Un colore che non è un RGB né `UNPAINTED` lancia, con il messaggio che ha già `Appearance`.
- `ColorPreset`: la coppia di ogni slot, in una copia non modificabile nell'ordine di `PieceSlot`; `EMPTY`. Uno slot assente e una coppia di due colori del livello restano due cose diverse.
- `PaintPlan`: `mounted`, `paint`, `preset`, `check`, `firstMissing`. `paint` e `preset` dicono solo quali colori si vogliono; quali regioni cambiano e quanto costano lo decide un metodo privato solo, `towards`.

**Le due chiavi**: `station.paintDyesPerRegion` e `station.presetDyesPerRegion` (`ExoframesConfig.Station`, dopo `repairUnitFraction`), `ConfigValidation.MAX_DYES_PER_REGION` = 64 e le due righe in `validate`, con i Javadoc delle due classi.

Dove il design non dice, ho scelto così:

- **gli argomenti sbagliati lanciano sempre**, anche dove il risultato sarebbe "nulla": una scelta fuori da 0-7, un colore fuori dai limiti, un costo negativo, un numero di conti diverso da sedici, un conto negativo (`check` li guarda anche in creativa). **Chi chiama deve quindi dare sempre sedici conti**, anche in creativa;
- **`PaintPlan` non ha un tetto a `dyesPerRegion`**: il limite di 64 è della config, e il client usa il numero che gli manda il server. Un totale che non sta in un `int` lancia `ArithmeticException` invece di diventare un altro numero;
- `PaintPlan` rifiuta una lista di costi che non segue la tavolozza, uno per tinta.

**Il lettore della geometria** (`HeavyGeometryTest`, era privato): ho scelto il metodo pubblico accanto al lettore, `HeavyGeometryTest.cubeCounts(FrameBuild)`, che dà quanti cubi ha ogni osso; la classe diventa `public`. Il lettore resta uno solo, i percorsi dei file non escono da lì, e `ruleMatchesTheGeneratedGeometry` sta in `PaintRegionsTest` con la tabella, come vuole il piano. L'altra strada, il conto accanto al lettore, avrebbe messo una prova di `PaintRegions` fra quelle della grafica.

**`docs/compat.md`**: non toccato. Non elenca le chiavi di config: nomina quelle di `station` solo dove spiega chi le usa. La frase di `README.md` sugli interi è di un task dopo.

## 2. TDD

### 2.1 Rosso (passo 4)

`./gradlew --console=plain :1.21.1-neoforge:test`, con i test scritti e nessuna classe né chiave nuova: si ferma `compileTestJava`, `BUILD FAILED`, 100 errori (il tetto del compilatore), fra cui

```
DyePaletteTest.java:43: error: cannot find symbol
  symbol:   variable DyePalette
```

Era atteso: i sei tipi, le due chiavi e `MAX_DYES_PER_REGION` non esistevano. Uscita: `01-rosso-compilazione.txt`.

Poi, con le chiavi dichiarate ma non ancora copiate da `validate` (la trappola di cui parla il design), i due test sui limiti, eseguiti senza Gradle:

```
aWrongKeyLeavesTheOther: station.presetDyesPerRegion ==> expected: <7> but was: <1>
dyesPerRegionStayBetweenZeroAndSixtyFour: station.paintDyesPerRegion ==> expected: <0> but was: <1>
```

### 2.2 Verde (passo 5)

Stesso comando: `BUILD SUCCESSFUL in 11s`, 554 test, 0 falliti, 0 saltati. Uscita: `02-verde-neoforge-1.21.1.txt`. Dopo quella corsa ho rivisto i test (§4) e qualche commento: il contenuto del commit è quello provato in §3.

### 2.3 Le tre guardie (passo 3)

Nate verdi. Poi i due guasti insieme: `COLOR_PRIMARY = "colour_primary"` in `NbtKeys`, e un texel acceso della maschera spostato da (66, 0) a (90, 128), su `pieceTorso_s0_p1`, con il colore che l'atlante ha lì. Su 554 test cadono **solo le tre guardie**: prima di questo commit nessun test avrebbe visto quei due guasti.

```
GlowMaskTest.noLitTexelOnPaintedZonesOfTodaysFrame:
  texels (u, v) of a painted zone that .../exoframe_glowmask.png lights ==> expected: <[]> but was: <[(90, 128)]>
FrameStateCodecTest.paintedRecordWithLiteralKeys:
  expected: <Appearance[primary=3829413, secondary=14277081, decals=[]]> but was: <Appearance[primary=-1, secondary=14277081, decals=[]]>
PieceTagsTest.literalColourKeys:
  expected: <Appearance[primary=3829413, secondary=14277081, decals=[]]> but was: <Appearance[primary=-1, secondary=14277081, decals=[]]>
```

Guasti tolti: `git status` su quei due file è vuoto, e non sono nel commit. Uscita: `03-rosso-tre-guardie.txt`.

### 2.4 Ogni altro test, rosso per il suo errore

La compilazione che si ferma non dice se un test vede davvero il suo errore. Ho quindi piantato 76 errori, uno alla volta e fuori dalla copia: 74 nel codice nuovo e nella config, due nella geometria (un cubo in più nel secondario di una gamba di oggi, il secondario tolto all'elmo del pesante, ciascuno in uno solo dei quattro stati). Le prove girano con `javac --release 17` e JUnit, senza Gradle. Ci sono anche gli errori della colonna "Errore" di `prove.md` §2.1. **Tutti presi, e ognuno degli altri 35 test nuovi cade almeno una volta.** Elenco: `07-errori-piantati.txt`.

## 3. I comandi di fine task

| Comando | Esito |
|---|---|
| `./gradlew --console=plain` build e collectJar delle quattro varianti | `BUILD SUCCESSFUL` |
| il conto dei JUnit | `1.20.1-forge 554`, `1.20.1-fabric 554`, `1.21.1-fabric 554`, `1.21.1-neoforge 554`; 0 falliti, 0 saltati |
| `bash tools/check_sources.sh` | `OK sources` |
| `bash tools/check_jars.sh` | `OK jars` |
| `bash tools/check_data.sh` | `OK data` |
| `bash tools/check_art.sh` | `OK art` |
| `bash tools/client/arm_measure.sh --selftest` | `OK arm_measure` |
| `bash tools/client/client_shot.sh --selftest` | `OK passi` |
| `bash tools/client/measure_lib.sh --selftest` | `OK measure_lib` |
| `python3 -I tools/client/suit_reference.py --selftest` | `OK suit_reference: 49 casi` |

`bash tools/run_gametests.sh`:

```
OK 1.20.1-forge: 318 test obbligatori passati, nessun avviso fuori elenco
OK 1.20.1-fabric: 318 test obbligatori passati, nessun avviso fuori elenco
OK 1.21.1-fabric: 318 test obbligatori passati, nessun avviso fuori elenco
OK 1.21.1-neoforge: 318 test obbligatori passati, nessun avviso fuori elenco
```

La build, il conto, `check_sources.sh` e `check_jars.sh` sono sul contenuto esatto del commit. I test in mondo e gli altri controlli sono di pochi minuti prima: dopo ho cambiato solo due testi in due file di test (un messaggio e un Javadoc), e `src/main` è identico (stessa impronta). Uscite: `04-build-e-conto.txt`, `05-controlli.txt`, `06-in-mondo.txt`.

## 4. Autorevisione

Trovato e corretto prima del commit:

- le mie prove scrivevano di nuovo tre dei sedici colori (lime, blu, rosso): adesso li chiedono a `DyePalette`, e le due guardie sulle chiavi usano colori che non sono tinte. In `src/` i sedici valori stanno solo in `DyePalette` e `DyePaletteTest`;
- la tabella delle regioni rifaceva la regola dentro la prova: adesso i due valori falsi sono scritti per esteso;
- in `ExoframesConfigTest` un mio aiuto ripeteva `Bounded` e `intField`, che c'erano già: uso quelli;
- un Javadoc di `DyePaletteTest` dava per scritto il test in mondo sulle tinte del gioco, che arriva con un task dopo.

## 5. File (19)

- Nuovi, in `core/station/`: `ColorPreset`, `Colors`, `DyePalette`, `PaintPlan`, `PaintRegion`, `PaintRegions`; i test `ColorPresetTest`, `ColorsTest`, `DyePaletteTest`, `PaintPlanTest`, `PaintRegionsTest`.
- Cambiati: `core/config/ConfigValidation`, `core/config/ExoframesConfig`; i test `ExoframesConfigTest`, `ConfigFileTest`, `GlowMaskTest`, `HeavyGeometryTest`, `FrameStateCodecTest`, `PieceTagsTest`.

In `ConfigFileTest`, oltre ai tre test nuovi e ai tre allargati (:151, :171, :210), `nullStationSectionIsOneProblem` prova anche che `null` nelle due chiavi vale 1 senza una riga (design §21.6).

## 6. Da sapere

- **Il grafo del codice (`graphify-out/`) è indietro**: non conosce i sei tipi, le due chiavi e i test nuovi. Non l'ho toccato.
- Il controllo dei limiti di un colore adesso sta in tre posti con lo stesso testo: `Appearance`, `StationView.PieceInfo` e `Colors`. I primi due sono privati e fuori dai file di questo task. Chi tocca `StationView` nel task dopo può usare `Colors.checkColor`, che il package vede.
