### Spec Compliance

- ✅ Spec compliant. Confrontato il diff `6048ab8..e69adc2` file per file con l'elenco del brief: tutti i file elencati hanno il loro pezzo.
  - Vista: `PaintInfo` con le firme del piano, copie con `List.copyOf`, rifiuto di 16 conti / 3 preset / negativi; il costruttore a 13 argomenti mette `NONE`; `withSelection`, `withReply`, `withPaint` portano `paint` e `build`; `colours()` non modificabile.
  - Codec: il formato in coda è quello del piano (conti e costi variabili, byte di bandierine bit 0-3, byte degli slot e due `int` per coppia). 19 byte per `NONE`; 80 + 2 + 1 + 147 = 230; 866 asserito in `largestViewStaysWithinItsBudget`. I byte attesi (`NO_PAINT`, `PAINT_BYTES`) sono scritti dal formato, e i byte di prima restano un prefisso.
  - Server: `Payment.countBy` fa un giro solo su `payable`; `DyeStacks.dyeOf` usa `instanceof DyeItem` e `getDyeColor().getId()`, vuoto oltre 15; `StationMenu.viewFor` aggiunge una riga; differenza di versione solo in `compat/impl/GameTestsImpl.java`; `PaintGameTests` registrata dopo `RepairGameTests`.
  - Vincoli: nessun colore dei sedici né conto per regione fuori dal posto loro (i `0x3A6EA5` nei test sono il colore che nessuna tinta fa); nessun array nei record; `NbtKeys`, formato dei telai, disegno della tuta, `graphify-out/` e `docs/memoria/` non compaiono; `docs/compat.md` aggiornato nei due punti chiesti.
- Fuori dall'elenco, giustificati: `RepairGameTests.java` (cinque aiuti spostati, non copiati, come chiede l'incarico). In `viewCarriesDyesAndCosts` c'è un controllo in più sui costi 2 e 3, con la config cambiata e rimessa in un `finally` nello stesso corpo sincrono: si discosta dalla config predefinita dei test in mondo, ma è l'unico che vede le due chiavi scambiate; da tenere.
- ⚠️ Non verificabile dal diff:
  - `GameTestKit.paintButton` e `GameTestKit.assertColours` sono chiesti dal brief ma nessun test di questo diff li usa. Il rapporto dice di averli provati con un test tolto: chi chiude il Task 4 controlli che li usi davvero.
  - La fusione con il ramo dei preset (conflitto sugli import di `RedstoneExoframes.java`, rapporto §6 punto 1) resta da compilare a chi coordina.

### Strengths

- `Payment.count` passa per `countBy` (`frame/Payment.java`): il giro sugli stack resta uno, e la somma è limitata a `Integer.MAX_VALUE` a ogni passo, in `long`.
- La copia privata di `checkColor` in `StationView.PieceInfo` è sparita a favore di `Colors.checkColor`, stesso messaggio.
- `viewCarriesDyesAndCosts` guarda comportamento vero: pila rinominata da un'incudine del gioco, tinte sul cursore, cinque tick senza pacchetti, un pacchetto dopo aver tolto una tinta.
- I test del codec controllano posizione e valore di ogni campo (conti da 1 a 5 byte, tre preset tutti diversi, preset vuoto in mezzo o in testa, bit della sola lettura da solo): un ordine diverso fra chi scrive e chi legge, o un preset con le coppie fuori ordine, non passa.
- Le prove viste rosse sono documentate una per una (`task-3-prove/05-difetti-junit.txt`, `06-difetti-in-mondo.txt`), e le quattro righe di `09-in-mondo.txt` dicono 320 senza avvisi.

### Issues

#### Critical (Must Fix)

Nessuno.

#### Important (Should Fix)

Nessuno.

#### Minor (Nice to Have)

1. `src/main/java/com/toxineren/exoframes/gametest/GameTestKit.java:113-114`: il Javadoc dice ancora che `RepairGameTests` usa `modMessages` ("il banco, `withPieces`, `assertPress` e `modMessages` `RepairGameTests`"). Con `assertAfter` spostato in `GameTestKit`, in `RepairGameTests.java` non c'è più nessuna chiamata (`grep -c modMessages` = 0). Il commento ora dice il falso: togliere `modMessages` da quella frase (arriva a `RepairGameTests` attraverso `assertAfter`).

Controlli fuori dal diff, per rischio nominato:
- ordine delle coppie di `ColorPreset.slots()` (il codec scrive i bit nell'ordine di `PieceSlot` e le coppie nell'ordine della mappa): il costruttore copia con `Colors.copyOf` (`core/station/ColorPreset.java`), e il codice e i test con sei coppie lo confermano;
- altri `new StationView(...)` che perdano `paint`: in `src/main/java` solo `StationView`, `StationViewCodec` e un test in mondo (`StationMenuGameTests.java:938`);
- riferimenti rimasti agli aiuti spostati o rinominati in `RepairGameTests` (la compilazione non li vede nei commenti): è il Minor 1.

Test non rieseguiti: nessun dubbio di lettura che le corse del rapporto non coprano.

### Assessment

**Task quality:** Approved

**Reasoning:** Il diff fa quello che il task chiede, con il formato in coda verificato byte per byte e il conto delle tinte legato agli stessi posti del pagamento. Resta solo una frase di Javadoc superata.
