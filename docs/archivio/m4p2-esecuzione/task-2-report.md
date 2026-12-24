# Rapporto del Task 2: le due ricette, la scheda, l'icona e il suggerimento

**Stato: DONE**, con la correzione della revisione (in fondo). BASE `6150dee`, ramo `m4p2-banco`, due commit, non spinti:

- `b050139` "data, content: le ricette del pesante e della stazione, la scheda creativa, l'icona e il suggerimento"
- `c94d54e` "docs: le dieci ricette e le griglie quasi giuste nella voce dei test in gioco"

Per variante: 484 JUnit (come prima), 298 test in mondo (erano 296). Le prove citate stanno in `task-2-prove/`.

## Che cosa c'è di nuovo

- **Ricette** (`tools/gen_data.py`, design exoframe pesante §12.9). Il pesante è `BKB` / `BRB` / `BKB`: quattro blocchi di ferro, due di rame, uno di redstone. La stazione è `CCC` / `IAI` / `IRI`: l'incudine intera (`minecraft:anvil`, non il tag) al posto del banco da lavoro e il blocco di redstone al posto della polvere. `C` resta il lingotto di rame; il blocco è `K`. La lettera `T` non c'è più, né nel generatore né in `craftingGrid`. I file generati sono 46, 23 per albero: quattro nuovi, due cambiati.
- **Sblocco.** Il pesante ha il suo avanzamento, con lo stesso criterio delle altre nove ricette: un lingotto di rame nell'inventario.
- **Scheda creativa.** `heavy_exoframe` sta subito dopo `exoframe`.
- **Icona.** `textures/item/heavy_exoframe.png`, dalla griglia `HEAVY_EXOFRAME` di `tools/gen_placeholders.py`, disegnata qui con i soli colori di `SPRITE_COLORS`. Il modello dell'oggetto la nomina.
- **Suggerimento.** Due righe grigie dopo quelle delle bandierine e prima dei quattro comandi, scelte da uno `switch` esaustivo su `FrameBuild` (`ExoframeItem.ownTooltipKeys`); per il telaio di oggi nessuna. I due testi sono solo in `en_us.json`, e le chiavi sono in `ExoframeItem.TEXT_KEYS`.
- **Controlli e documenti.** `tools/check_jars.sh` (f3) pretende la ricetta e lo sblocco del pesante in ogni jar. Aggiornati `tools/README.md` e `docs/compat.md`; in quest'ultimo, oltre a "dieci ricette", la frase che diceva il pesante senza ricetta, senza scheda e con l'icona di oggi, perché sarebbe diventata falsa.

## Prima il rosso

`bash tools/run_gametests.sh 1.21.1-neoforge`, con i test nuovi e il codice della BASE: uscita 1, `6 required tests failed`. Sono i sei che il brief nomina (`rosso.txt`):

| Test | Perché era rosso |
|---|---|
| `everyRecipeIsFoundByKey` | `no recipe with the key redstone_exoframes:heavy_exoframe` |
| `everyRecipeCraftsFromItsShape` | la forma del pesante non dà nulla |
| `nearMissesCraftNothing` | `premise: the shape of heavy_exoframe crafts 0 minecraft:air, not one heavy_exoframe` |
| `everyRecipeHasItsUnlockAdvancement` | `no unlock advancement redstone_exoframes:recipes/equipment/heavy_exoframe` |
| `aCopperIngotUnlocksEveryRecipe` | `a copper ingot did not unlock redstone_exoframes:heavy_exoframe` |
| `heavyTooltipSaysTheRoomAndTheTradeoff` | il pesante mostrava solo le quattro righe dei comandi |

Prima dei file nuovi erano rossi anche i tre controlli: `check_jars.sh` sui jar della BASE (otto "manca", due per jar), `check_data.sh` (quattro mancanti, due diversi), `check_art.sh` (manca l'icona). Uscita 1 tutti e tre (`check_*-rosso.txt`).

## Poi il verde: i comandi di fine task

- `./gradlew --console=plain` con i quattro `build` e i quattro `collectJar`: `BUILD SUCCESSFUL in 39s`.
- JUnit (`junit.txt`), nessun fallito, errore o saltato:

```
1.20.1-forge 484
1.20.1-fabric 484
1.21.1-fabric 484
1.21.1-neoforge 484
```

- `bash tools/run_gametests.sh` (`test-in-mondo.txt`):

```
OK 1.20.1-forge: 298 test obbligatori passati, nessun avviso fuori elenco
OK 1.20.1-fabric: 298 test obbligatori passati, nessun avviso fuori elenco
OK 1.21.1-fabric: 298 test obbligatori passati, nessun avviso fuori elenco
OK 1.21.1-neoforge: 298 test obbligatori passati, nessun avviso fuori elenco
```

- `check_sources.sh` → `OK sources`; `check_jars.sh` → `OK jars`; `check_data.sh` → `OK data`; `check_art.sh` → `OK art`; `arm_measure.sh --selftest` → `OK arm_measure`; `client_shot.sh --selftest` → `OK passi` (`controlli.txt`).
- `git diff --stat main -- tools/log_allowlist.txt ':(glob)**/*.mixins.json'`: vuoto.

## Difetti messi apposta

Undici difetti, uno alla volta, su 1.21.1-neoforge, poi tolti (`difetti.txt`, lo script è `difetti.py`). Ognuno ha fatto diventare rosso almeno un test, per la ragione giusta:

| Difetto | Test rosso |
|---|---|
| `K` è il lingotto di rame (la trappola delle due `C`) | `everyRecipeCraftsFromItsShape`, e `nearMissesCraftNothing` sulla premessa |
| `K` prende anche il lingotto | `nearMissesCraftNothing`, due lingotti |
| solo il posto 7 prende anche il lingotto | `nearMissesCraftNothing`, un lingotto |
| `K` prende anche il rame ossidato / cerato | `nearMissesCraftNothing`, ciascuno sul suo caso |
| `A` è il tag `minecraft:anvil` | `nearMissesCraftNothing`, incudine scheggiata |
| `A` prende anche l'incudine danneggiata | `nearMissesCraftNothing`, incudine danneggiata |
| la ricetta di prima della stazione c'è ancora | `nearMissesCraftNothing`, banco da lavoro e polvere |
| le righe del pesante dopo i comandi | `heavyTooltipSaysTheRoomAndTheTradeoff` |
| le due righe anche sul telaio di oggi | `tooltipsTeachTheControls`, `frameTooltipShowsTheFlagsNeverTheOwner` |
| un testo tolto da `en_us.json` | `everyItemAndBlockHasAnEnglishName` |

## L'icona

Confronto ingrandito: `icona-confronto.png` (a sinistra `exoframe.png`, a destra `heavy_exoframe.png`; sotto, a grandezza doppia).

- **193 pixel su 256 diversi** (ne servivano almeno 60), 90 dei quali nella sagoma, cioè opachi in uno solo dei due (`icona-conto.txt`).
- Il telaio di oggi è uno scheletro sottile: testa in cima, sopra le spalle, vuoti fra braccia e corpo, 150 pixel opachi, largo al massimo 14.
- Il pesante è largo e tozzo: spalle alte che arrivano ai bordi, testa piccola incassata fra loro, braccia e gambe grosse, nucleo rosso due per due. 228 pixel opachi, largo 16 per nove righe di fila.

## Nel client vero

Nessun controllo automatico vede il modello dell'oggetto né l'ordine della scheda, quindi li ho guardati nel client delle quattro varianti (`scheda-e-suggerimenti.png`, una riga per variante: Forge 1.20.1, Fabric 1.20.1, Fabric 1.21.1, NeoForge 1.21.1; `icone-nella-barra.png`; lo script usa e getta è `scheda.sh`). In tutte e quattro:

- il pesante è il secondo oggetto della scheda, con la sua icona;
- il suo suggerimento ha le due righe nuove prima dei quattro comandi, quello di oggi è rimasto com'era;
- nessun avviso o errore della mod nei log.

Sono prove a occhio, non ripetute da nessun test. Tre esecuzioni sono andate rifatte per errori dello script, non della mod: su NeoForge un comando `clear` rifiutato perché l'inventario era già vuoto e, sulle due varianti 1.20.1, il clic sulla scheda sbagliata (in sviluppo la prima della seconda pagina è quella d'esempio di una libreria).

## File cambiati

- `tools/gen_data.py`, `tools/gen_placeholders.py`, `tools/check_jars.sh`, `tools/README.md`, `docs/compat.md`
- `content/ExoframeItem.java`, `content/ModCreativeTabs.java`, `content/ModItems.java` (Javadoc)
- `gametest/DataGameTests.java`, `gametest/FrameItemGameTests.java`, `gametest/GameTestKit.java`
- `lang/en_us.json`, `models/item/heavy_exoframe.json`, `textures/item/heavy_exoframe.png` (nuovo)
- nei due alberi dei dati: `heavy_exoframe.json` della ricetta e dello sblocco (nuovi), `station.json` della ricetta

## Rilettura del diff

- Tutti i punti dei sette passi ci sono, e nessun file fuori dalla lista del task.
- L'aiuto `assertTooltip` di `FrameItemGameTests` prende ora le righe grigie attese e chiama il `tooltip` dell'oggetto nella pila, non più quello fisso di `EXOFRAME`: serviva per provare il pesante, e le tre chiamate di prima controllano le stesse righe.
- Durante la rilettura ho semplificato il metodo che sceglie le righe del pesante, prima dei difetti e dei comandi di fine task: le prove di fine task, i difetti e gli sguardi nel client sono sul codice committato.

## Da sapere

- **Il grafo è indietro rispetto al codice**: non ho lanciato `graphify update .`, e `graphify-out/` è identico a com'era all'inizio.
- Con la finestra di prova a 960x540, su Forge e NeoForge due righe dei comandi del pesante vanno a capo; su Fabric nessuna, e il riquadro si sposta a sinistra. La mod dà solo le righe, l'impaginazione è del gioco. Le due righe nuove ci stanno intere in tutti e due i casi.
- Nessun problema aperto.

## Correzione dopo la revisione

Un rilievo, giusto: nella voce di `GameTests` di `docs/compat.md` (riga 86) era rimasto "le nove ricette per chiave e per forma". Commit `c94d54e`, solo quel file.

- **Perché mi era sfuggito.** La ricerca fatta prima di scrivere l'aveva trovata, ma l'uscita era tagliata a 240 caratteri per riga e la voce è una riga lunghissima: si vedeva il numero di riga, non la frase, e non l'ho aperta.
- **Che cosa è cambiato.** Una frase sola. "nove" è diventato "dieci"; e fra le cose che `DataGameTests` chiede al server con `recipeResult`, `craft` e `hasAdvancement` ora ci sono anche, per il pesante e la stazione, le griglie quasi giuste che non danno nulla (`nearMissesCraftNothing`, che passa da `craft`).
- **Che cosa ho lasciato.** Il resto della voce è ancora vero. Il test del suggerimento del pesante non usa nessuno di questi aiuti e non ci entra: lo dice già la riga 408.
- **Controlli.** `git diff --check`: nessuna riga, uscita 0. `grep -rn -i -E '(nove|9) (ricette|sblocchi|avanzamenti)' docs/compat.md tools src`: nessun risultato. Ho riletto uno per uno anche gli altri "nove" di quei percorsi: parlano d'altro (interfacce, posti della griglia, scatti). È solo un documento, quindi niente build né test.
- **Visto e non toccato, da prima di questo task.** La voce di `CompatItem` (riga 115) nomina solo `CellGameTests` fra i test che chiamano `tooltip`; lo chiama anche `FrameItemGameTests`, già nella BASE.
