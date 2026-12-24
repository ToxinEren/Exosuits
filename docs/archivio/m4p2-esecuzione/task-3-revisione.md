### Spec Compliance

- ✅ Spec compliant. Base `src/main/java/com/toxineren/exoframes/`.
  - `framesTouching` (`frame/FramePlacement.java:87-90`) con la profondita' derivata da `FrameBuild.values()` (`:40-41`, 4,95 - 4 = 0,95) e il filtro `intersects`; la usano `place` (`:64`), `FrameEntry.exit` (`frame/FrameEntry.java:206`) e il passo fuori (`:446`). Le regole dei tre posti non cambiano; `FrameSight` non e' toccato.
  - Aiuti portati in `gametest/GameTestKit.java` (`removeFramesAndDrops`, `sixScrapPieces`, `pickUp`) con Javadoc; nessuna copia rimasta (grep sulle tre firme: una definizione ciascuna).
  - I sette test ci sono, registrati, con i numeri del brief (`gametest/HeavyFrameGameTests.java:810-1020`); 298 + 7 = 305.
  - Aggiunta non chiesta: il secondo pesante in `placingSeesAHeavyAcrossASection` (`:920-924`). E' giustificata: senza, un allargamento di 0,1 passava (`task-3-prove/allargamento.txt`); con i suoi numeri serve piu' di 0,9. Non e' over-engineering.
  - Nel diff: nessun mixin, pacchetto, evento, riga di log, `if` sul pesante, ne' file di `graphify-out/`. Commenti in italiano con citazioni del solo design.
- ⚠️ Da questo diff non si verifica (letto nelle prove, non rieseguito):
  - Conti e controlli di fine task: `task-3-prove/fine-task.txt` riporta 484 JUnit per variante senza falliti, 305 test in mondo per variante "nessun avviso fuori elenco", i sei controlli OK.
  - Rossi: `rosso-corsa1.txt` (i sette nuovi fra i 10 rossi), `rosso-corsa2.txt` (i soli tre dall'alto), `rosso-filtro.txt` (il caso a L + 4,5). Ogni messaggio corrisponde al difetto che il test nomina.
  - La profondita' di 4 blocchi della ricerca del gioco: il diff non la mostra, ma la premessa di `placeHeavy` (`:1407-1418`) afferma che la ricerca non allargata non trova il pesante, ed e' verde sulle quattro varianti.
  - `docs/compat.md:408` non nomina i tre test nuovi del piazzare e `:108` non nomina `framesTouching`: nessuna riga letta e' diventata falsa; il completamento e' da dare al task dei documenti.

### Strengths

- Correzione minima e in un posto solo; il filtro sul riquadro di partenza evita che l'allargamento diventi un rifiuto in piu', e il caso a L + 4,5 lo tiene fermo (visto rosso senza filtro).
- I test dall'alto possono fallire per il difetto che nominano: la premessa prova che il riquadro tocca il pesante e che il gioco non lo vede; i numeri mettono davvero il telaio o il giocatore dentro la sua testa (0,45; 0,3; 0,1); ogni test sorveglia il proprio posto di ricerca (`difetti.txt`).
- Nel mondo condiviso non resta nulla: `HeavyUnderABorder` registra ogni telaio e pietra appena li crea e li toglie per identita' in `finally` (`:1449-1460`), anche quando il test fallisce; il controllo temporaneo sui residui e' pulito nei casi verdi e rossi (`pulizia-dall-alto.txt`).
- I test del piazzare controllano l'esito intero (mano, messaggi contati, record ed entita', corporatura, proprietario, bandierine); il caso sulla stazione passa dal clic vero del gioco (`clickBlock` usa `gameMode.useItemOn`).

### Issues

#### Critical (Must Fix)

Nessuno.

#### Important (Should Fix)

Nessuno.

#### Minor (Nice to Have)

- `gametest/HeavyFrameGameTests.java:920-924`: il secondo caso non afferma la sua premessa (i due riquadri si toccano e la ricerca del gioco non lo trova), che `placeHeavy` afferma solo per il primo. Oggi vale per aritmetica; se le altezze cambiassero e il caso non fosse piu' a cavallo del confine, resterebbe verde senza provare piu' quanto in basso arriva la ricerca. Si rimedia affermando che `getEntitiesOfClass` sul riquadro del telaio a `scene.at(2.5, 4.9)` e' vuoto.
- `gametest/HeavyFrameGameTests.java:1372-1462`: il file arriva a 1463 righe, circa 340 aggiunte da questo task; la scena sopra la struttura con i suoi tre test e' una responsabilita' a se'. Il piano vuole le classi di oggi (nessuna registrazione nuova): da considerare solo in un riordino futuro.

### Controlli fuori dal diff

- Rischio "resta una quarta ricerca di telai per riquadro": grep di `getEntities(OfClass)` in `src/main/java` senza `gametest/`: solo `framesTouching`, `FrameSight.java:40` e quella dei carrelli.
- Rischio "i test nuovi non passano dal percorso vero o gli aiuti spostati hanno doppioni": letti `useExoframeItem` e `clickBlock` di `GameTestKit` (parti non nel diff) e cercate le firme dei tre aiuti.
- Rischio "documenti diventati falsi": grep mirato su `docs/compat.md`, `tools/README.md`, `tools/client/README.md`.

### Assessment

**Task quality:** Approved

**Reasoning:** Il difetto e' corretto nei tre posti richiesti con una sola ricerca condivisa, e i test nuovi sono stati visti rossi per i difetti giusti senza lasciare residui nel mondo. Restano solo due rilievi minori.
